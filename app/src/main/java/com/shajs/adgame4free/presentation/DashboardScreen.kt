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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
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
    onTargetPackageChange: (String) -> Unit,
    onSafeCloseChange: (Boolean) -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onStartCapture: () -> Unit,
    onStopCapture: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("AD GAME4FREE", style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Text("Gaming4Free", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Asistente de observación y cierre seguro", style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Estado del sistema", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    AssistChip(onClick = {}, label = { Text("Fase 3 · Interacción") })
                }
                Text(if (state.status == AssistantStatus.PAUSED) "En pausa" else "Asistente",
                    style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Text(state.statusMessage, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Card {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Aplicación objetivo", style = MaterialTheme.typography.titleMedium)
                Text("Escribe el nombre de paquete de Gaming4Free. El servicio no actuará fuera de ese paquete.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = targetPackage,
                    onValueChange = onTargetPackageChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Paquete Android") },
                    placeholder = { Text("ej. com.ejemplo.app") }
                )
                OutlinedButton(onClick = onOpenAccessibilitySettings, modifier = Modifier.fillMaxWidth()) {
                    Text("Configurar servicio de accesibilidad")
                }
                Text(accessibilitySummary, style = MaterialTheme.typography.bodySmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Cierre asistido seguro", style = MaterialTheme.typography.titleSmall)
                        Text("Solo controles explícitos de cierre y señales de anuncio.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = safeCloseEnabled, onCheckedChange = onSafeCloseChange)
                }
            }
        }
        Card {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Reglas de interacción", style = MaterialTheme.typography.titleMedium)
                CapabilityRow("Paquete objetivo obligatorio", "Sí")
                CapabilityRow("Señales de anuncio en pantalla", "Obligatorio")
                CapabilityRow("Botón Cerrar/X accesible y visible", "Obligatorio")
                CapabilityRow("Clic en creatividades o enlaces", "Nunca")
                CapabilityRow("Reintentos automáticos", "Desactivados")
                CapabilityRow("Atrás global", "No automatizado")
            }
        }
        Card {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Última observación visual", style = MaterialTheme.typography.titleMedium)
                Text(observationSummary, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Card {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Captura visual", style = MaterialTheme.typography.titleMedium)
                Text("Android solicitará permiso para compartir la pantalla. Los fotogramas se procesan localmente y no se guardan.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = onStartCapture, modifier = Modifier.weight(1f)) { Text("Observar") }
                    OutlinedButton(onClick = onStopCapture, modifier = Modifier.weight(1f)) { Text("Detener") }
                }
            }
        }
        Text("Si no se identifica un cierre inequívoco, el asistente espera y no pulsa nada.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun CapabilityRow(name: String, status: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(status, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
