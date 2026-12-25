package com.shajs.adgame4free

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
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
import com.shajs.adgame4free.core.vision.MediaProjectionCaptureService
import com.shajs.adgame4free.presentation.DashboardScreen
import com.shajs.adgame4free.presentation.DashboardViewModel
import com.shajs.adgame4free.presentation.theme.AdAssistantTheme

class MainActivity : ComponentActivity() {
    private var observationSummary by mutableStateOf("Aún no hay observaciones.")
    private val capturePermission = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            val serviceIntent = Intent(this, MediaProjectionCaptureService::class.java).apply {
                putExtra(MediaProjectionCaptureService.EXTRA_RESULT_CODE, result.resultCode)
                putExtra(MediaProjectionCaptureService.EXTRA_RESULT_DATA, result.data)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(serviceIntent) else startService(serviceIntent)
            observationSummary = "Permiso concedido. Iniciando análisis visual local…"
        } else {
            observationSummary = "Permiso de captura denegado. No se está observando la pantalla."
        }
    }

    private val observationReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != MediaProjectionCaptureService.ACTION_OBSERVATION) return
            val summary = intent.getStringExtra(MediaProjectionCaptureService.EXTRA_SUMMARY).orEmpty()
            val kind = intent.getStringExtra(MediaProjectionCaptureService.EXTRA_KIND).orEmpty()
            val confidence = intent.getFloatExtra(MediaProjectionCaptureService.EXTRA_CONFIDENCE, 0f)
            val candidates = intent.getIntExtra(MediaProjectionCaptureService.EXTRA_CLOSE_CANDIDATES, 0)
            val skip = intent.getBooleanExtra(MediaProjectionCaptureService.EXTRA_SKIP_DETECTED, false)
            observationSummary = "$summary\nTipo: $kind · Confianza: ${(confidence * 100).toInt()}% · Candidatos de cierre: $candidates · Omitir: ${if (skip) "sí" else "no"}"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AdAssistantTheme {
                val vm: DashboardViewModel = viewModel()
                val state by vm.uiState.collectAsState()
                Surface(color = MaterialTheme.colorScheme.background) {
                    DashboardScreen(state, observationSummary, ::requestCapturePermission, ::stopCapture)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter(MediaProjectionCaptureService.ACTION_OBSERVATION)
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(observationReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        else {
            @Suppress("DEPRECATION")
            registerReceiver(observationReceiver, filter)
        }
    }

    override fun onStop() {
        try { unregisterReceiver(observationReceiver) } catch (_: IllegalArgumentException) { }
        super.onStop()
    }

    private fun requestCapturePermission() {
        val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        capturePermission.launch(manager.createScreenCaptureIntent())
    }

    private fun stopCapture() {
        stopService(Intent(this, MediaProjectionCaptureService::class.java))
        observationSummary = "Observación detenida por el usuario."
    }
}
