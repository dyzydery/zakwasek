package es.dudek.zakwasek.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import es.dudek.zakwasek.R
import es.dudek.zakwasek.data.ExerciseRepository
import es.dudek.zakwasek.data.ProfileRepository
import es.dudek.zakwasek.data.WorkoutRepository
import es.dudek.zakwasek.data.db.SessionEntity
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import es.dudek.zakwasek.model.Locations
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    exercises: ExerciseRepository,
    profiles: ProfileRepository,
    workouts: WorkoutRepository,
    onStart: () -> Unit,
    onResume: (String) -> Unit,
    onExercises: () -> Unit,
) {
    val unfinished by workouts.dao.unfinishedFlow().collectAsState(null)
    val last by workouts.dao.lastFinishedFlow().collectAsState(null)
    val weekStart = remember {
        LocalDate.now().with(java.time.DayOfWeek.MONDAY).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
    val thisWeek by workouts.dao.finishedSinceFlow(weekStart).collectAsState(0)
    var confirmDiscard by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()),
    ) {
        Hero()
        Column(
            Modifier.padding(horizontal = 20.dp).offset(y = (-28).dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            profiles.loadError?.let { ErrorCard(it) }
            val u = unfinished
            if (u != null) ResumeCard(u, { onResume(u.id) }, { confirmDiscard = u.id }) else StartCard(onStart)
            Text(
                buildString {
                    append(if (thisWeek == 0) "W tym tygodniu jeszcze nic — dziś dobry dzień." else "W tym tygodniu: $thisWeek ${plTrening(thisWeek)}.")
                    last?.let { append(" Ostatnio: ${ago(it.startedAt)}.") }
                },
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            BrowseCard(exercises.all.size, onExercises)
            Spacer(Modifier.height(6.dp))
            Text("Twoje miejsca", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Locations.ids.forEach { id ->
                    val have = profiles.equipmentAt(id)
                    LocationTile(
                        emoji = mapOf("home" to "🏠", "gym" to "🏋️", "hotel" to "🧳")[id]!!,
                        name = Labels.locations[id]!!,
                        count = exercises.all.count { it.availableWith(have) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Text(
                "Sprzęt zmieniasz w profile.json (przez laptopa).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    confirmDiscard?.let { id ->
        AlertDialog(
            onDismissRequest = { confirmDiscard = null },
            title = { Text("Porzucić trening?") },
            text = { Text("Zapisane serie z tego treningu zostaną usunięte.") },
            confirmButton = { TextButton(onClick = { confirmDiscard = null; scope.launch { workouts.discard(id) } }) {
                Text("Usuń", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { confirmDiscard = null }) { Text("Anuluj") } },
        )
    }
}

@Composable
private fun Hero() {
    val hour = LocalTime.now().hour
    val greeting = when (hour) { in 5..10 -> "Dzień dobry"; in 11..17 -> "Cześć"; else -> "Dobry wieczór" }
    val date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.forLanguageTag("pl")))
    Box(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
            .background(Brush.linearGradient(listOf(Brand.OrangeDeep, Brand.Orange, Brand.Mustard)))
            .statusBarsPadding()
            .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 56.dp),
    ) {
        Image(
            painterResource(R.drawable.ic_launcher_foreground), null,
            Modifier.size(180.dp).align(Alignment.TopEnd).offset(x = 50.dp, y = (-20).dp).alpha(0.18f),
        )
        Column {
            Text(date.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.85f))
            Spacer(Modifier.height(4.dp))
            Text("$greeting!", style = MaterialTheme.typography.displaySmall, color = Color.White)
            Spacer(Modifier.height(4.dp))
            Text("Zakwasek · Twój trener w kieszeni", style = MaterialTheme.typography.titleMedium, color = Color.White.copy(alpha = 0.9f))
        }
    }
}

@Composable
private fun StartCard(onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(56.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Brand.OrangeDeep, Brand.Orange))),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Default.PlayArrow, null, tint = Color.White, modifier = Modifier.size(32.dp)) }
            Column(Modifier.padding(start = 16.dp).weight(1f)) {
                Text("Zacznij trening", style = MaterialTheme.typography.titleLarge)
                Text("Wybierz miejsce i czas", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ResumeCard(s: SessionEntity, onResume: () -> Unit, onDiscard: () -> Unit) {
    Card(
        onClick = onResume,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp)) {
            Text("Trening w toku", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text("${Labels.locations[s.location]} · zaczęty ${ago(s.startedAt)}", style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onResume) { Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(4.dp)); Text("Wznów") }
                TextButton(onClick = onDiscard) { Text("Porzuć") }
            }
        }
    }
}

private fun plTrening(n: Int) = when {
    n == 1 -> "trening"
    n % 10 in 2..4 && n % 100 !in 12..14 -> "treningi"
    else -> "treningów"
}

private fun ago(t: Long): String {
    val min = (System.currentTimeMillis() - t) / 60000
    return when {
        min < 2 -> "przed chwilą"
        min < 60 -> "$min min temu"
        min < 24 * 60 -> "${min / 60} h temu"
        min < 48 * 60 -> "wczoraj"
        else -> "${min / (24 * 60)} dni temu"
    }
}

@Composable
private fun BrowseCard(count: Int, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Atlas ćwiczeń", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
                Text("$count ćwiczeń z animacją i wskazówkami", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f))
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Labels.patterns.keys.forEach { p ->
                        Box(Modifier.size(10.dp).clip(CircleShape).background(PatternColors.of(p)))
                    }
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
        }
    }
}

@Composable
private fun LocationTile(emoji: String, name: String, count: Int, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(emoji, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(6.dp))
            Text(name, style = MaterialTheme.typography.titleMedium)
            Text("$count ćwiczeń", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ErrorCard(msg: String) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.onErrorContainer)
            Text(msg, Modifier.padding(start = 12.dp), color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        }
    }
}
