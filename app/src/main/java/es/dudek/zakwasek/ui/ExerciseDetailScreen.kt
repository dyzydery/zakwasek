package es.dudek.zakwasek.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import es.dudek.zakwasek.data.ProfileRepository
import es.dudek.zakwasek.model.Exercise
import es.dudek.zakwasek.model.Locations
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseDetailScreen(ex: Exercise, profiles: ProfileRepository, onBack: () -> Unit) {
    val accent = PatternColors.of(ex.pattern)
    var frame by remember(ex.id) { mutableIntStateOf(0) }
    LaunchedEffect(ex.id) { while (true) { delay(1000); frame = (frame + 1) % ex.images.size } }

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()).navigationBarsPadding(),
    ) {
        // --- zdjęcie z animacją ---
        Box(Modifier.fillMaxWidth().aspectRatio(1.05f).clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))) {
            ex.images.forEachIndexed { i, p ->
                AssetImage(p, if (i == frame) ex.namePl else null, Modifier.matchParentSize().alpha(if (i == frame) 1f else 0f))
            }
            Box(Modifier.matchParentSize().background(
                Brush.verticalGradient(0f to Color.Black.copy(alpha = 0.35f), 0.25f to Color.Transparent,
                    0.6f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.55f))))
            FilledTonalIconButton(
                onClick = onBack,
                modifier = Modifier.statusBarsPadding().padding(12.dp),
                colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = Color.White.copy(alpha = 0.85f)),
            ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Wstecz", tint = Color.Black) }
            Row(
                Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf("start", "koniec").forEachIndexed { i, label ->
                    val active = i == frame
                    val w by animateDpAsState(if (active) 28.dp else 8.dp, label = "dot")
                    val c by animateColorAsState(if (active) Color.White else Color.White.copy(alpha = 0.5f), label = "dotc")
                    Box(Modifier.height(8.dp).width(w).clip(CircleShape).background(c))
                }
            }
        }

        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PatternPill(ex.pattern)
                Text(ex.namePl, style = MaterialTheme.typography.headlineMedium)
                Text(ex.nameEn, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                InfoPill(if (ex.role == "main") "💪 główne" else "🎯 akcesoryjne")
                InfoPill(if (ex.mode == "time") "⏱ na czas" else "🔁 na powtórzenia")
                if (ex.unilateral) InfoPill("↔ jednostronne")
                InfoPill("📈 " + (Labels.levels[ex.level] ?: ex.level))
            }

            // --- wskazówka ---
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.10f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(Modifier.padding(18.dp)) {
                    Box(Modifier.size(36.dp).clip(CircleShape).background(accent), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Info, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Column(Modifier.padding(start = 14.dp)) {
                        Text("Technika", style = MaterialTheme.typography.labelLarge, color = accent)
                        Spacer(Modifier.height(2.dp))
                        Text(ex.cue, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            Section("Sprzęt") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ex.equipment.forEach { InfoPill(Labels.equipmentGroup(it)) }
                }
            }
            Section("Mięśnie") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ex.primaryMuscles.forEach { InfoPill(Labels.muscles[it] ?: it) }
                }
            }
            Section("Gdzie zrobisz") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Locations.ids.forEach { id ->
                        val ok = ex.availableWith(profiles.equipmentAt(id))
                        LocationBadge(Labels.locations[id]!!, ok, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        content()
    }
}

@Composable
private fun LocationBadge(name: String, ok: Boolean, modifier: Modifier) {
    val bg = if (ok) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer
    val fg = if (ok) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.outline
    Row(
        modifier.clip(MaterialTheme.shapes.small).background(bg).padding(vertical = 10.dp, horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
    ) {
        Icon(if (ok) Icons.Default.Check else Icons.Default.Close, null, tint = fg, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(name, style = MaterialTheme.typography.labelLarge, color = fg)
    }
}
