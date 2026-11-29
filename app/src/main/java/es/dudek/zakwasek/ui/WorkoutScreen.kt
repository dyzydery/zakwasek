package es.dudek.zakwasek.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import es.dudek.zakwasek.ZakwasekApp
import es.dudek.zakwasek.timer.RestTimer
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(app: ZakwasekApp, sessionId: String, onFinished: (String) -> Unit, onExit: () -> Unit) {
    val vm: WorkoutViewModel = viewModel(key = sessionId) { WorkoutViewModel(app, sessionId) }
    val ui by vm.ui.collectAsState()
    val current by vm.current.collectAsState()
    var confirmFinish by remember { mutableStateOf(false) }
    var confirmDiscard by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }

    BackHandler { onExit() }
    if (!ui.loaded || ui.items.isEmpty()) return
    val idx = current.coerceIn(0, ui.items.lastIndex)
    val item = ui.items[idx]
    val elapsed by produceState(0L, ui.session?.startedAt) {
        while (true) { value = System.currentTimeMillis() - (ui.session?.startedAt ?: System.currentTimeMillis()); delay(1000) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { IconButton(onClick = onExit) { Icon(Icons.Default.Close, "Wyjdź (trening zostanie zapisany)") } },
                title = {
                    Column {
                        Text("Ćwiczenie ${idx + 1} z ${ui.items.size}", style = MaterialTheme.typography.titleMedium)
                        Text("⏱ " + Fmt.clock((elapsed / 1000).toInt()), style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                actions = {
                    TextButton(onClick = { confirmFinish = true }) { Text("Zakończ") }
                    Box {
                        IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, "Więcej") }
                        DropdownMenu(menu, { menu = false }) {
                            DropdownMenuItem(text = { Text("Porzuć trening") }, onClick = { menu = false; confirmDiscard = true })
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        bottomBar = {
            Column(Modifier.background(MaterialTheme.colorScheme.background).navigationBarsPadding()) {
                RestBanner(app.restTimer)
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { vm.current.value = idx - 1 }, enabled = idx > 0, modifier = Modifier.height(52.dp)) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Poprzednie")
                    }
                    if (idx < ui.items.lastIndex) {
                        Button(onClick = { vm.current.value = idx + 1 }, modifier = Modifier.weight(1f).height(52.dp)) {
                            Text(if (item.done) "Następne ćwiczenie" else "Dalej", style = MaterialTheme.typography.titleSmall)
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null)
                        }
                    } else {
                        Button(onClick = { confirmFinish = true }, modifier = Modifier.weight(1f).height(52.dp)) {
                            Icon(Icons.Default.Check, null); Spacer(Modifier.width(6.dp))
                            Text("Zakończ trening", style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
        },
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ProgressSegments(ui, idx) { vm.current.value = it }
            ExerciseHeader(item)
            SetsCard(item, vm)
            RpeCard(item) { vm.setRpe(item, it) }
            TextButton(onClick = { vm.toggleSkip(item) }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text(if (item.entity.skipped) "Przywróć ćwiczenie" else "Pomiń to ćwiczenie",
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    if (confirmFinish) {
        val notDone = ui.items.count { it.sets.isEmpty() && !it.entity.skipped }
        AlertDialog(
            onDismissRequest = { confirmFinish = false },
            title = { Text("Zakończyć trening?") },
            text = { Text(if (notDone > 0) "Ćwiczenia bez żadnej serii ($notDone) zapiszę jako pominięte." else "Świetna robota — zapisuję trening.") },
            confirmButton = { Button(onClick = { confirmFinish = false; vm.finish { onFinished(sessionId) } }) { Text("Zakończ") } },
            dismissButton = { TextButton(onClick = { confirmFinish = false }) { Text("Jeszcze nie") } },
        )
    }
    if (confirmDiscard) {
        AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            title = { Text("Porzucić trening?") },
            text = { Text("Wszystkie zapisane serie z tego treningu zostaną usunięte.") },
            confirmButton = { TextButton(onClick = { confirmDiscard = false; vm.discard(onExit) }) { Text("Usuń", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { confirmDiscard = false }) { Text("Anuluj") } },
        )
    }
}

@Composable
private fun ProgressSegments(ui: WorkoutUi, idx: Int, onSelect: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        ui.items.forEachIndexed { i, it ->
            val c = PatternColors.of(it.entity.pattern)
            val fill = when {
                it.entity.skipped -> MaterialTheme.colorScheme.outlineVariant
                it.done -> c
                it.sets.isNotEmpty() -> c.copy(alpha = 0.5f)
                else -> c.copy(alpha = 0.15f)
            }
            Box(
                Modifier.weight(1f).height(if (i == idx) 10.dp else 6.dp).clip(CircleShape).background(fill)
                    .clickable { onSelect(i) },
            )
        }
    }
}

@Composable
private fun ExerciseHeader(item: ExerciseUi) {
    val ex = item.ex
    var showCue by remember(item.entity.id) { mutableStateOf(true) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (ex != null) {
            Box(Modifier.fillMaxWidth().aspectRatio(1.7f).clip(MaterialTheme.shapes.large).alpha(if (item.entity.skipped) 0.4f else 1f)) {
                var frame by remember(ex.id) { mutableStateOf(0) }
                LaunchedEffect(ex.id) { while (true) { delay(1000); frame = (frame + 1) % ex.images.size } }
                ex.images.forEachIndexed { i, p -> AssetImage(p, null, Modifier.fillMaxSize().alpha(if (i == frame) 1f else 0f)) }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            PatternPill(item.entity.pattern)
            if (item.entity.skipped) { Spacer(Modifier.width(6.dp)); InfoPill("pominięte") }
        }
        Text(ex?.namePl ?: item.entity.exerciseId, style = MaterialTheme.typography.headlineSmall)
        ex?.let { Text(it.nameEn, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        if (ex != null) {
            Card(
                onClick = { showCue = !showCue },
                colors = CardDefaults.cardColors(containerColor = PatternColors.of(item.entity.pattern).copy(alpha = 0.10f)),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().animateContentSize(),
            ) {
                Text(
                    if (showCue) "💡 " + ex.cue else "💡 Pokaż wskazówkę",
                    Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        item.entity.note?.let { Text("📝 $it", style = MaterialTheme.typography.bodyMedium) }
    }
}

@Composable
private fun SetsCard(item: ExerciseUi, vm: WorkoutViewModel) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        shape = MaterialTheme.shapes.large, elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Cel", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(Fmt.target(item.entity, item.ex), style = MaterialTheme.typography.titleMedium)
                    item.entity.tempo?.let { Text("tempo $it", style = MaterialTheme.typography.labelMedium) }
                }
                Text("przerwa ${item.entity.restSec}s", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item.last?.let { last ->
                Text(
                    "Ostatnio: " + Fmt.sets(last.sets) + (last.exercise.rpe?.let { " · RPE $it" } ?: ""),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Medium,
                )
            } ?: Text(
                if (item.showLoad) "Pierwszy raz — dobierz ciężar, by zostały ~3 powtórzenia w zapasie."
                else "Pierwszy raz — zapisz, ile faktycznie zrobisz.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            item.drafts.forEachIndexed { i, d ->
                val logged = item.sets.getOrNull(i)
                SetRow(
                    number = i + 1, draft = d, logged = logged, isNext = i == item.sets.size,
                    isTime = item.isTime, showLoad = item.showLoad, canUndo = logged != null && i == item.sets.lastIndex,
                    onChange = { vm.updateDraft(item.entity.id, i, it) },
                    onLog = { vm.logSet(item) }, onUndo = { vm.undoLast(item) },
                )
            }
            if (item.sets.size >= item.drafts.size) {
                TextButton(onClick = { vm.addSet(item.entity.id) }) {
                    Icon(Icons.Default.Add, null, Modifier.size(18.dp)); Spacer(Modifier.width(4.dp)); Text("Dodatkowa seria")
                }
            }
        }
    }
}

@Composable
private fun SetRow(
    number: Int, draft: SetDraft, logged: es.dudek.zakwasek.data.db.SetEntity?, isNext: Boolean,
    isTime: Boolean, showLoad: Boolean, canUndo: Boolean,
    onChange: (SetDraft) -> Unit, onLog: () -> Unit, onUndo: () -> Unit,
) {
    val ok = MaterialTheme.colorScheme.secondary
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().alpha(if (logged == null && !isNext) 0.55f else 1f)) {
        Box(
            Modifier.size(32.dp).clip(CircleShape)
                .background(if (logged != null) ok else if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            if (logged != null) Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
            else Text("$number", color = if (isNext) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        if (logged != null) {
            val text = (logged.durationSec?.let { "$it s" } ?: "${logged.reps ?: "?"} powt.") + (Fmt.kg(logged.loadKg)?.let { "  ×  $it" } ?: "")
            Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            if (canUndo) IconButton(onClick = onUndo) { Icon(Icons.Default.Refresh, "Cofnij serię", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isTime) Stepper(draft.duration, "sek.", 5.0, Modifier.weight(1f)) { onChange(draft.copy(duration = it)) }
                else Stepper(draft.reps, "powt.", 1.0, Modifier.weight(1f)) { onChange(draft.copy(reps = it)) }
                if (showLoad) Stepper(draft.load, "kg", 2.5, Modifier.weight(1f), decimal = true) { onChange(draft.copy(load = it)) }
            }
            Spacer(Modifier.width(8.dp))
            FilledIconButton(
                onClick = onLog, enabled = isNext, modifier = Modifier.size(48.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = ok),
            ) { Icon(Icons.Default.Check, "Zapisz serię", tint = Color.White) }
        }
    }
}

@Composable
private fun Stepper(value: String, unit: String, step: Double, modifier: Modifier, decimal: Boolean = false, onChange: (String) -> Unit) {
    fun bump(dir: Int) {
        val v = value.replace(',', '.').toDoubleOrNull() ?: 0.0
        val n = (v + dir * step).coerceAtLeast(0.0)
        onChange(if (!decimal || n % 1.0 == 0.0) n.toInt().toString() else "%.1f".format(n).replace('.', ','))
    }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surfaceContainer),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("−", Modifier.clickable { bump(-1) }.padding(horizontal = 10.dp, vertical = 8.dp),
                style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            BasicTextField(
                value = value,
                onValueChange = { s -> onChange(s.filter { it.isDigit() || (decimal && (it == ',' || it == '.')) }.take(5)) },
                singleLine = true,
                textStyle = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface),
                keyboardOptions = KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
            Text("+", Modifier.clickable { bump(1) }.padding(horizontal = 10.dp, vertical = 8.dp),
                style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
        Text(unit, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun RpeCard(item: ExerciseUi, onSelect: (Int) -> Unit) {
    val rpe = item.entity.rpe
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text("Jak ciężko? (RPE)", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(rpe?.let { "$it · ${Fmt.rpeHints[it]}" } ?: (item.entity.targetRpe?.let { "cel: $it" } ?: ""),
                    style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                (1..10).forEach { v ->
                    val c = lerp(Color(0xFF3FA36B), Color(0xFFD8342C), (v - 1) / 9f)
                    val sel = rpe == v
                    Box(
                        Modifier.weight(1f).height(40.dp).clip(RoundedCornerShape(10.dp))
                            .background(if (sel) c else c.copy(alpha = 0.14f)).clickable { onSelect(v) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("$v", fontWeight = FontWeight.Bold, color = if (sel) Color.White else c)
                    }
                }
            }
        }
    }
}

@Composable
private fun RestBanner(timer: RestTimer) {
    val state by timer.state.collectAsState()
    val finishedAt by timer.finishedAt.collectAsState()
    val now by produceState(System.currentTimeMillis(), state, finishedAt) {
        while (true) { value = System.currentTimeMillis(); delay(250) }
    }
    val justFinished = state == null && now - finishedAt < 4000
    AnimatedVisibility(state != null || justFinished, enter = slideInVertically { it }, exit = slideOutVertically { it }) {
        Surface(
            color = if (justFinished) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        ) {
            val s = state
            if (s == null) {
                Text("Koniec przerwy — do roboty! 💪", Modifier.fillMaxWidth().padding(20.dp),
                    style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSecondary, textAlign = TextAlign.Center)
            } else {
                val rem = s.remainingSec(now)
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Przerwa", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text(Fmt.clock(rem), fontSize = 40.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        FilledTonalButton(onClick = { timer.add(30) }) { Text("+30 s") }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = { timer.cancel() }) { Text("Pomiń") }
                    }
                    if (s.label.isNotBlank()) Text("Dalej: ${s.label}", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { 1f - rem / s.totalSec.toFloat().coerceAtLeast(1f) },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                    )
                }
            }
        }
    }
}
