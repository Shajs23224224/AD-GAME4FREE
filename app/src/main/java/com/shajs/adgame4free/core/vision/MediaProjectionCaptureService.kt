package com.shajs.adgame4free.core.vision

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import com.shajs.adgame4free.core.learning.AdaptiveLearningStore
import com.shajs.adgame4free.core.diagnostics.LocalStatsStore
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Captures frames only after Android's MediaProjection consent dialog.
 * Frames are analyzed in memory and immediately discarded; no screenshots are saved.
 */
class MediaProjectionCaptureService : Service() {
    private var projection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var worker: HandlerThread? = null
    private var workerHandler: Handler? = null
    private var analyzer: AdScreenAnalyzer? = null
    private val analyzing = AtomicBoolean(false)
    private var lastFrameAt = 0L

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopCapture()
            return START_NOT_STICKY
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, buildNotification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
        } else {
            startForeground(NOTIFICATION_ID, buildNotification())
        }
        val resultCode = intent?.getIntExtra(EXTRA_RESULT_CODE, 0) ?: 0
        val data = if (Build.VERSION.SDK_INT >= 33) {
            intent?.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent?.getParcelableExtra(EXTRA_RESULT_DATA)
        }
        if (data == null || projection != null) {
            if (projection == null) stopSelf()
            return START_NOT_STICKY
        }
        startCapture(resultCode, data)
        return START_NOT_STICKY
    }

    private fun startCapture(resultCode: Int, data: Intent) {
        val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        projection = manager.getMediaProjection(resultCode, data)
        val metrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        (getSystemService(Context.WINDOW_SERVICE) as WindowManager).defaultDisplay.getRealMetrics(metrics)
        val width = metrics.widthPixels.coerceAtLeast(1)
        val height = metrics.heightPixels.coerceAtLeast(1)
        val density = metrics.densityDpi

        worker = HandlerThread("ad-screen-analysis").also { it.start() }
        workerHandler = Handler(worker!!.looper)
        analyzer = AdScreenAnalyzer().also { it.attachLearningStore(AdaptiveLearningStore(this)) }
        imageReader = ImageReader.newInstance(width, height, android.graphics.PixelFormat.RGBA_8888, 2)
        imageReader?.setOnImageAvailableListener({ reader -> processLatestFrame(reader) }, workerHandler)

        projection?.registerCallback(object : MediaProjection.Callback() {
            override fun onStop() {
                stopCapture()
            }
        }, workerHandler)
        virtualDisplay = projection?.createVirtualDisplay(
            "AD-GAME4FREE-screen-observer", width, height, density,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            imageReader?.surface, null, workerHandler
        )
        sendObservation("Captura autorizada. Analizando la pantalla localmente.")
    }

    private fun processLatestFrame(reader: ImageReader) {
        val now = System.currentTimeMillis()
        if (now - lastFrameAt < FRAME_INTERVAL_MS || !analyzing.compareAndSet(false, true)) return
        lastFrameAt = now
        var image: Image? = null
        try {
            image = reader.acquireLatestImage()
            if (image == null) { analyzing.set(false); return }
            val bitmap = imageToBitmap(image!!)
            if (bitmap == null) { image?.close(); analyzing.set(false); return }
            image.close()
            image = null
            analyzer?.analyze(bitmap) { observation ->
                bitmap.recycle()
                sendObservation(
                    observation.summary,
                    observation.kind.name,
                    observation.confidence,
                    observation.closeControlCandidates,
                    observation.skipTextDetected
                )
                analyzing.set(false)
            }
        } catch (_: Throwable) {
            image?.close()
            analyzing.set(false)
        }
    }

    private fun imageToBitmap(image: Image): Bitmap? {
        val plane = image.planes.firstOrNull() ?: return null
        val buffer = plane.buffer
        val pixelStride = plane.pixelStride
        val rowStride = plane.rowStride
        val rowPadding = rowStride - pixelStride * image.width
        val paddedWidth = image.width + rowPadding / pixelStride
        val padded = Bitmap.createBitmap(paddedWidth, image.height, Bitmap.Config.ARGB_8888)
        padded.copyPixelsFromBuffer(buffer)
        val cropped = Bitmap.createBitmap(padded, 0, 0, image.width, image.height)
        padded.recycle()
        return cropped
    }

    private fun sendObservation(
        summary: String,
        kind: String = "UNKNOWN",
        confidence: Float = 0f,
        closeCandidates: Int = 0,
        skipDetected: Boolean = false
    ) {
        val prefs = getSharedPreferences("ad_game4free_settings", MODE_PRIVATE)
        val signature = AdaptiveLearningStore(this).signature(kind, closeCandidates, skipDetected)
        LocalStatsStore(this).recordObservation(kind, confidence)
        prefs.edit()
            .putString("last_visual_kind", kind)
            .putFloat("last_visual_confidence", confidence)
            .putString("last_visual_signature", signature)
            .putLong("last_visual_at", System.currentTimeMillis())
            .apply()
        sendBroadcast(Intent(ACTION_OBSERVATION).setPackage(packageName).apply {
            putExtra(EXTRA_SUMMARY, summary)
            putExtra(EXTRA_KIND, kind)
            putExtra(EXTRA_CONFIDENCE, confidence)
            putExtra(EXTRA_CLOSE_CANDIDATES, closeCandidates)
            putExtra(EXTRA_SKIP_DETECTED, skipDetected)
        })
    }

    private fun buildNotification(): Notification {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(
            CHANNEL_ID, "Observación de pantalla", NotificationManager.IMPORTANCE_LOW
        ))
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setContentTitle("AD-GAME4FREE está observando")
            .setContentText("Análisis visual local activo. No realiza toques.")
            .setOngoing(true)
            .build()
    }

    private fun stopCapture() {
        virtualDisplay?.release()
        virtualDisplay = null
        imageReader?.close()
        imageReader = null
        analyzer?.close()
        analyzer = null
        val activeProjection = projection
        projection = null
        activeProjection?.stop()
        worker?.quitSafely()
        worker = null
        workerHandler = null
        analyzing.set(false)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        if (projection != null) stopCapture()
        super.onDestroy()
    }

    companion object {
        const val ACTION_OBSERVATION = "com.shajs.adgame4free.SCREEN_OBSERVATION"
        const val ACTION_STOP = "com.shajs.adgame4free.STOP_CAPTURE"
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_RESULT_DATA = "result_data"
        const val EXTRA_SUMMARY = "summary"
        const val EXTRA_KIND = "kind"
        const val EXTRA_CONFIDENCE = "confidence"
        const val EXTRA_CLOSE_CANDIDATES = "close_candidates"
        const val EXTRA_SKIP_DETECTED = "skip_detected"
        private const val CHANNEL_ID = "screen_observation"
        private const val NOTIFICATION_ID = 2402
        private const val FRAME_INTERVAL_MS = 1400L
    }
}
