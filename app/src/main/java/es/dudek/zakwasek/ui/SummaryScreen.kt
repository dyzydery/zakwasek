package es.dudek.zakwasek.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import es.dudek.zakwasek.ZakwasekApp
import es.dudek.zakwasek.data.db.SessionEntity
import es.dudek.zakwasek.data.db.SessionExerciseEntity
import es.dudek.zakwasek.data.db.SetEntity

private data class Summary(val s: SessionEntity, val ex: List<SessionExerciseEntity>, val sets: Map<Long, List<SetEntity>>)

@Composable
fun SummaryScreen(app: ZakwasekApp, sessionId: String, onDone: () -> Unit) {
    val data by produceState<Summary?>(null, sessionId) {
        val dao = app.workouts.dao
        val s = dao.session(sessionId) ?: return@produceState
        value = Summary(s, dao.exercises(sessionId), dao.sets(sessionId).groupBy { it.sessionExerciseId })
    }
    val d = data ?: return
    val allSets = d.sets.values.flatten()
    val volume = allSets.sumOf { (it.reps ?: 0) * (it.loadKg ?: 0.0) }
    val rpes = d.ex.mapNotNull { it.rpe }
    val duration = (d.s.endedAt ?: System.currentTimeMillis()) - d.s.startedAt

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState())) {
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                .background(Brush.linearGradient(listOf(Brand.Teal, Color(0xFF2F9E9A), Brand.Mustard)))
                .statusBarsPadding().padding(24.dp),
        ) {
            Column {
                Text("🎉", style = MaterialTheme.typography.displaySmall)
                Text("Trening zaliczony!", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                Text("${Labels.locations[d.s.location]} · ${Fmt.duration(duration)}", style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.9f))
            }
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Stat("${d.ex.count { !it.skipped }}", "ćwiczeń", Modifier.weight(1f))
                Stat("${allSets.size}", "serii", Modifier.weight(1f))
                Stat(if (volume > 0) "%,d".format(volume.toInt()).replace(',', ' ') else "—", "kg łącznie", Modifier.weight(1f))
                Stat(if (rpes.isNotEmpty()) "%.1f".format(rpes.average()).replace('.', ',') else "—", "śr. RPE", Modifier.weight(1f))
            }
            d.ex.forEach { e ->
                val ex = app.exercises[e.exerciseId]
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth().alpha(if (e.skipped) 0.5f else 1f),
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(10.dp).clip(RoundedCornerShape(50)).background(PatternColors.of(e.pattern)))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(ex?.namePl ?: e.exerciseId, style = MaterialTheme.typography.titleSmall)
                            Text(if (e.skipped) "pominięte" else Fmt.sets(d.sets[e.id].orEmpty()),
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        e.rpe?.let { InfoPill("RPE $it") }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Button(onClick = onDone, modifier = Modifier.fillMaxWidth().height(56.dp).navigationBarsPadding()) { Text("Gotowe") }
        }
    }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), shape = MaterialTheme.shapes.medium) {
        Column(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
