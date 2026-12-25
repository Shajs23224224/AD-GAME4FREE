package com.shajs.adgame4free.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shajs.adgame4free.core.model.AssistantState
import com.shajs.adgame4free.core.model.AssistantStatus

@Composable
fun DashboardScreen(
    state: AssistantState,
    observationSummary: String,
    accessibilitySummary: String,
    targetPackage: String,
    safeCloseEnabled: Boolean,
    captureActive: Boolean,
    accessibilityEnabled: Boolean,
    totalObservations: Int,
    adDetections: Int,
    closeAttempts: Int,
    verifiedCloses: Int,
    unverifiedCloses: Int,
    recentEvents: List<String>,
    onTargetPackageChange: (String) -> Unit,
    onSafeCloseChange: (Boolean) -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onStartCapture: () -> Unit,
    onStopCapture: () -> Unit
) {
    val validPackage = targetPackage.matches(Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+$"))
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("AD GAME4FREE", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text("Panel de control", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Asistente local para Gaming4Free", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            AssistChip(onClick = {}, label = { Text("v0.1.0-dev") })
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Estado general", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    AssistChip(onClick = {}, label = { Text(if (captureActive) "Observando" else "En espera") })
                }
                Text(if (state.status == AssistantStatus.PAUSED) "Pausado" else if (captureActive) "Análisis visual activo" else "Listo para iniciar",
                    style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Text(state.statusMessage, style = MaterialTheme.typography.bodyMedium)
                Text("Captura: ${if (captureActive) "activa" else "detenida"} · Accesibilidad: ${if (accessibilityEnabled) "conectada" else "no conectada"}",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Card {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Aplicación objetivo", style = MaterialTheme.typography.titleMedium)
                Text("Introduce el paquete Android exacto. La automatización queda limitada a esta aplicación.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = targetPackage,
                    onValueChange = onTargetPackageChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Paquete Android") },
                    placeholder = { Text("com.ejemplo.aplicacion") },
                    isError = targetPackage.isNotBlank() && !validPackage
                )
                Text(
                    when {
                        targetPackage.isBlank() -> "Falta configurar la aplicación objetivo."
                        !validPackage -> "El formato del paquete no parece válido."
                        else -> "Formato correcto. Comprueba que corresponde a Gaming4Free."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (validPackage && targetPackage.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
                OutlinedButton(onClick = onOpenAccessibilitySettings, modifier = Modifier.fillMaxWidth()) {
                    Text("Abrir ajustes de accesibilidad")
                }
                Text(accessibilitySummary, style = MaterialTheme.typography.bodySmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Cierre asistido seguro", style = MaterialTheme.typography.titleSmall)
                        Text("Solo controles inequívocos de cierre; nunca creatividades ni enlaces.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = safeCloseEnabled, onCheckedChange = onSafeCloseChange, enabled = validPackage)
                }
            }
        }

        Card {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Captura y análisis visual", style = MaterialTheme.typography.titleMedium)
                Text("Android solicita permiso de captura. Los fotogramas se analizan en el dispositivo y se descartan.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = onStartCapture, modifier = Modifier.weight(1f), enabled = !captureActive) { Text("Iniciar") }
                    OutlinedButton(onClick = onStopCapture, modifier = Modifier.weight(1f), enabled = captureActive) { Text("Detener") }
                }
                Text(observationSummary, style = MaterialTheme.typography.bodyMedium)
            }
        }

        Card {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Estadísticas locales", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Metric("Análisis", totalObservations, Modifier.weight(1f))
                    Metric("Señales", adDetections, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Metric("Intentos", closeAttempts, Modifier.weight(1f))
                    Metric("Verificados", verifiedCloses, Modifier.weight(1f))
                    Metric("No verificados", unverifiedCloses, Modifier.weight(1f))
                }
                Text("Los contadores se guardan localmente; no representan impresiones ni recompensas publicitarias.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Card {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Historial reciente", style = MaterialTheme.typography.titleMedium)
                if (recentEvents.isEmpty()) {
                    Text("Todavía no hay eventos registrados.", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    recentEvents.forEach { event ->
                        Text("• $event", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        Card {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Diagnóstico", style = MaterialTheme.typography.titleMedium)
                DiagnosticRow("Paquete objetivo", if (validPackage) "Formato válido" else "Pendiente")
                DiagnosticRow("Servicio de accesibilidad", if (accessibilityEnabled) "Activado" else "Desactivado")
                DiagnosticRow("Permiso de captura", if (captureActive) "Sesión activa" else "No iniciado")
                DiagnosticRow("Cierre seguro", if (safeCloseEnabled) "Activado" else "Desactivado")
                Text("Si un control no está expuesto por la aplicación como elemento accesible, AD GAME4FREE esperará; no tocará coordenadas a ciegas.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Text("Privacidad primero · Sin root · Sin clics en anuncios · Sin reintentos automáticos",
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun Metric(label: String, value: Int, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(value.toString(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DiagnosticRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
