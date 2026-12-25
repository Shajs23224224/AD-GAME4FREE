package com.shajs.adgame4free.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
    onStartCapture: () -> Unit,
    onStopCapture: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("AD GAME4FREE", style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Text("Gaming4Free", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Asistente de observación visual", style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Estado del sistema", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    AssistChip(onClick = {}, label = { Text("Fase 2 · Visión") })
                }
                Text(if (state.status == AssistantStatus.PAUSED) "En pausa" else "Observación visual",
                    style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Text(state.statusMessage, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Card {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("Capacidades", style = MaterialTheme.typography.titleMedium)
                CapabilityRow("Captura con permiso Android", "Disponible")
                CapabilityRow("OCR local (ML Kit)", "Disponible")
                CapabilityRow("Clasificación de pantalla", "Heurística")
                CapabilityRow("Candidato de cierre", "Solo detección")
                CapabilityRow("Toques y navegación", "Desactivados")
            }
        }
        Card {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Última observación", style = MaterialTheme.typography.titleMedium)
                Text(observationSummary, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Spacer(Modifier.height(2.dp))
        Text("Solo observa. No toca ni cierra anuncios.", style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary)
        Text("Android solicitará permiso explícito para compartir la pantalla. Las imágenes se procesan en memoria y no se guardan ni se envían.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onStartCapture, modifier = Modifier.weight(1f)) { Text("Iniciar observación") }
            OutlinedButton(onClick = onStopCapture, modifier = Modifier.weight(1f)) { Text("Detener") }
        }
    }
}

@Composable
private fun CapabilityRow(name: String, status: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(status, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
