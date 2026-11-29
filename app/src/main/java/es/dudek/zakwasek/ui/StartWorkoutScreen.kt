package es.dudek.zakwasek.ui

import android.Manifest
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import es.dudek.zakwasek.ZakwasekApp
import es.dudek.zakwasek.coach.Slot
import es.dudek.zakwasek.coach.WorkoutBuilder
import es.dudek.zakwasek.model.Locations
import kotlinx.coroutines.launch
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StartWorkoutScreen(app: ZakwasekApp, onStarted: (String) -> Unit, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("start", Context.MODE_PRIVATE) }
    var location by rememberSaveable { mutableStateOf(prefs.getString("location", "home")!!) }
    var minutes by rememberSaveable { mutableIntStateOf(prefs.getInt("minutes", 30)) }
    var seed by rememberSaveable { mutableIntStateOf(Random.nextInt()) }
    var slots by remember { mutableStateOf<List<Slot>>(emptyList()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(location, minutes, seed) {
        val loc = app.profiles.profile.locations[location] ?: return@LaunchedEffect
        slots = WorkoutBuilder.fallback(app.exercises.all, location, loc, minutes, app.workouts.lastDoneMap(), random = Random(seed))
    }

    fun start() = scope.launch {
        prefs.edit().putString("location", location).putInt("minutes", minutes).apply()
        val id = app.workouts.createSession(location, minutes, slots, source = "fallback", planId = null)
        onStarted(id)
    }
    val notifPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { start() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nowy trening") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Wstecz") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        bottomBar = {
            val est = slots.sumOf { WorkoutBuilder.estimateSec(it, app.exercises[it.exerciseId]) } / 60
            Box(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).navigationBarsPadding().padding(16.dp)) {
                Button(
                    onClick = { notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS) },
                    enabled = slots.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape = RoundedCornerShape(20.dp),
                ) {
                    Icon(Icons.Default.PlayArrow, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Start · ok. $est min", style = MaterialTheme.typography.titleMedium)
                }
            }
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { Label("Gdzie ćwiczysz?") }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Locations.ids.forEach { id ->
                        SelectTile(
                            selected = location == id,
                            onClick = { location = id },
                            top = mapOf("home" to "🏠", "gym" to "🏋️", "hotel" to "🧳")[id]!!,
                            bottom = Labels.locations[id]!!,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            item { Label("Ile masz czasu?") }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(15, 30, 45, 60).forEach { m ->
                        SelectTile(minutes == m, { minutes = m }, "$m", "min", Modifier.weight(1f), big = true)
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Label("Twój trening")
                        Text("Generator awaryjny — plan od trenera pojawi się w etapie 5",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { seed = Random.nextInt() }) {
                        Icon(Icons.Default.Refresh, null, Modifier.size(18.dp)); Spacer(Modifier.width(4.dp)); Text("Losuj")
                    }
                }
            }
            itemsIndexed(slots, key = { _, s -> s.slotId + s.exerciseId }) { i, s ->
                val ex = app.exercises[s.exerciseId]
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(contentAlignment = Alignment.TopStart) {
                            ex?.let { AssetImage(it.images[0], null, Modifier.size(64.dp).clip(RoundedCornerShape(12.dp))) }
                            Box(
                                Modifier.padding(4.dp).size(22.dp).clip(RoundedCornerShape(50)).background(PatternColors.of(s.pattern)),
                                contentAlignment = Alignment.Center,
                            ) { Text("${i + 1}", style = MaterialTheme.typography.labelSmall, color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.Bold) }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(ex?.namePl ?: s.exerciseId, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(Fmt.target(s, ex), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            PatternPill(s.pattern)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun Label(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun SelectTile(selected: Boolean, onClick: () -> Unit, top: String, bottom: String, modifier: Modifier, big: Boolean = false) {
    val bg by animateColorAsState(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer, label = "bg")
    val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    Card(
        onClick = onClick, modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = bg, contentColor = fg),
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(top, style = if (big) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineSmall)
            Text(bottom, style = MaterialTheme.typography.labelLarge)
        }
    }
}
