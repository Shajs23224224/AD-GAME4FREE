package com.shajs.adgame4free

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ComponentName
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shajs.adgame4free.core.accessibility.AdDismissAccessibilityService
import com.shajs.adgame4free.core.diagnostics.LocalStatsStore
import com.shajs.adgame4free.core.vision.MediaProjectionCaptureService
import com.shajs.adgame4free.presentation.DashboardScreen
import com.shajs.adgame4free.presentation.DashboardViewModel
import com.shajs.adgame4free.presentation.theme.AdAssistantTheme

class MainActivity : ComponentActivity() {
    private val prefs by lazy {
        getSharedPreferences(AdDismissAccessibilityService.PREFS, MODE_PRIVATE)
    }
    private var observationSummary by mutableStateOf("Aún no hay observaciones.")
    private var accessibilitySummary by mutableStateOf("Activa el servicio desde Ajustes de Android.")
    private var targetPackage by mutableStateOf("")
    private var safeCloseEnabled by mutableStateOf(false)
    private var captureActive by mutableStateOf(false)
    private var totalObservations by mutableStateOf(0)
    private var adDetections by mutableStateOf(0)
    private var closeAttempts by mutableStateOf(0)
    private var verifiedCloses by mutableStateOf(0)
    private var unverifiedCloses by mutableStateOf(0)
    private var recentEvents by mutableStateOf(emptyList<String>())
    private var accessibilityEnabled by mutableStateOf(false)

    private val capturePermission = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            val serviceIntent = Intent(this, MediaProjectionCaptureService::class.java).apply {
                putExtra(MediaProjectionCaptureService.EXTRA_RESULT_CODE, result.resultCode)
                putExtra(MediaProjectionCaptureService.EXTRA_RESULT_DATA, result.data)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(serviceIntent)
            else startService(serviceIntent)
            captureActive = true
            observationSummary = "Permiso concedido. Iniciando análisis visual local…"
        } else {
            observationSummary = "Permiso de captura denegado. No se está observando la pantalla."
        }
    }

    private val statusReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                MediaProjectionCaptureService.ACTION_OBSERVATION -> {
                    val summary = intent.getStringExtra(MediaProjectionCaptureService.EXTRA_SUMMARY).orEmpty()
                    val kind = intent.getStringExtra(MediaProjectionCaptureService.EXTRA_KIND).orEmpty()
                    val confidence = intent.getFloatExtra(MediaProjectionCaptureService.EXTRA_CONFIDENCE, 0f)
                    val candidates = intent.getIntExtra(MediaProjectionCaptureService.EXTRA_CLOSE_CANDIDATES, 0)
                    val skip = intent.getBooleanExtra(MediaProjectionCaptureService.EXTRA_SKIP_DETECTED, false)
                    observationSummary = "$summary\nTipo: $kind · Confianza: ${(confidence * 100).toInt()}% · Candidatos de cierre: $candidates · Omitir: ${if (skip) "sí" else "no"}"
                    refreshDiagnostics()
                }
                AdDismissAccessibilityService.ACTION_STATUS -> {
                    accessibilitySummary = intent.getStringExtra(AdDismissAccessibilityService.EXTRA_MESSAGE).orEmpty()
                    refreshDiagnostics()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        targetPackage = prefs.getString(AdDismissAccessibilityService.KEY_TARGET_PACKAGE, "").orEmpty()
        safeCloseEnabled = prefs.getBoolean(AdDismissAccessibilityService.KEY_ENABLED, false)
        refreshDiagnostics()
        enableEdgeToEdge()
        setContent {
            AdAssistantTheme {
                val vm: DashboardViewModel = viewModel()
                val state by vm.uiState.collectAsState()
                Surface(color = MaterialTheme.colorScheme.background) {
                    DashboardScreen(
                        state = state,
                        observationSummary = observationSummary,
                        accessibilitySummary = accessibilitySummary,
                        targetPackage = targetPackage,
                        safeCloseEnabled = safeCloseEnabled,
                        captureActive = captureActive,
                        accessibilityEnabled = accessibilityEnabled,
                        totalObservations = totalObservations,
                        adDetections = adDetections,
                        closeAttempts = closeAttempts,
                        verifiedCloses = verifiedCloses,
                        unverifiedCloses = unverifiedCloses,
                        recentEvents = recentEvents,
                        onTargetPackageChange = ::saveTargetPackage,
                        onSafeCloseChange = ::saveSafeCloseEnabled,
                        onOpenAccessibilitySettings = { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                        onStartCapture = ::requestCapturePermission,
                        onStopCapture = ::stopCapture
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        targetPackage = prefs.getString(AdDismissAccessibilityService.KEY_TARGET_PACKAGE, "").orEmpty()
        safeCloseEnabled = prefs.getBoolean(AdDismissAccessibilityService.KEY_ENABLED, false)
        refreshDiagnostics()
        val filter = IntentFilter().apply {
            addAction(MediaProjectionCaptureService.ACTION_OBSERVATION)
            addAction(AdDismissAccessibilityService.ACTION_STATUS)
        }
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(statusReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        else {
            @Suppress("DEPRECATION")
            registerReceiver(statusReceiver, filter)
        }
    }

    override fun onStop() {
        try { unregisterReceiver(statusReceiver) } catch (_: IllegalArgumentException) { }
        super.onStop()
    }

    private fun saveTargetPackage(value: String) {
        targetPackage = value.trim()
        prefs.edit().putString(AdDismissAccessibilityService.KEY_TARGET_PACKAGE, targetPackage).apply()
    }

    private fun saveSafeCloseEnabled(enabled: Boolean) {
        safeCloseEnabled = enabled
        prefs.edit().putBoolean(AdDismissAccessibilityService.KEY_ENABLED, enabled).apply()
    }

    private fun refreshDiagnostics() {
        val stats = LocalStatsStore(this)
        totalObservations = stats.observations()
        adDetections = stats.detections()
        closeAttempts = stats.attempts()
        verifiedCloses = stats.verified()
        unverifiedCloses = stats.failed()
        recentEvents = stats.recentEvents().map { it.substringAfter("|") }
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
        val component = ComponentName(this, AdDismissAccessibilityService::class.java).flattenToString()
        accessibilityEnabled = enabled.split(":").any { it.equals(component, ignoreCase = true) }
    }

    private fun requestCapturePermission() {
        val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        capturePermission.launch(manager.createScreenCaptureIntent())
    }

    private fun stopCapture() {
        stopService(Intent(this, MediaProjectionCaptureService::class.java))
        captureActive = false
        observationSummary = "Observación detenida por el usuario."
    }
}
