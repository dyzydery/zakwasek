package es.dudek.zakwasek.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import es.dudek.zakwasek.data.ExerciseRepository
import es.dudek.zakwasek.data.ProfileRepository
import es.dudek.zakwasek.model.Exercise
import es.dudek.zakwasek.model.Locations
import java.text.Normalizer

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ExerciseBrowserScreen(
    repo: ExerciseRepository,
    profiles: ProfileRepository,
    onOpen: (String) -> Unit,
    onBack: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf<String?>(null) }
    var pattern by rememberSaveable { mutableStateOf<String?>(null) }

    val filtered = remember(query, location, pattern) {
        val q = query.fold()
        val have = location?.let { profiles.equipmentAt(it) }
        repo.all.filter { ex ->
            (pattern == null || ex.pattern == pattern) &&
                (have == null || ex.availableWith(have)) &&
                (q.isEmpty() || ex.namePl.fold().contains(q) || ex.nameEn.fold().contains(q))
        }.sortedWith(compareBy({ Labels.patterns.keys.indexOf(it.pattern) }, { it.role != "main" }, { it.namePl }))
    }

    Scaffold(topBar = {
        TopAppBar(
            title = {
                Column {
                    Text("Atlas ćwiczeń")
                    Text("${filtered.size} z ${repo.all.size}", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Wstecz") } },
        )
    }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                placeholder = { Text("Szukaj (PL lub EN)") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                shape = RoundedCornerShape(50),
                trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Default.Clear, "Wyczyść") } },
                singleLine = true,
            )
            ChipRow {
                FilterChip(location == null, { location = null }, { Text("Wszędzie") })
                Locations.ids.forEach { id ->
                    FilterChip(location == id, { location = if (location == id) null else id }, { Text(Labels.locations[id]!!) })
                }
            }
            ChipRow {
                FilterChip(pattern == null, { pattern = null }, { Text("Wszystkie wzorce") })
                Labels.patterns.forEach { (id, label) ->
                    val c = PatternColors.of(id)
                    FilterChip(
                        pattern == id, { pattern = if (pattern == id) null else id }, { Text(label) },
                        leadingIcon = { Box(Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(c)) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = c.copy(alpha = 0.18f), selectedLabelColor = c),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            if (filtered.isEmpty()) {
                Text("Nic nie pasuje do filtrów 🤷", Modifier.padding(32.dp).align(Alignment.CenterHorizontally),
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
                filtered.groupBy { it.pattern }.forEach { (p, list) ->
                    stickyHeader(key = "h_$p") { SectionHeader(p, list.size) }
                    items(list, key = { it.id }) { ex -> ExerciseRow(ex) { onOpen(ex.id) } }
                }
            }
        }
    }
}

@Composable
private fun ChipRow(content: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) { content() }
}

@Composable
private fun SectionHeader(pattern: String, count: Int) {
    Row(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(width = 4.dp, height = 18.dp).clip(RoundedCornerShape(2.dp)).background(PatternColors.of(pattern)))
        Spacer(Modifier.width(10.dp))
        Text(Labels.pattern(pattern), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Text("$count", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ExerciseRow(ex: Exercise, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            AssetImage(ex.images[0], null, Modifier.size(76.dp).clip(RoundedCornerShape(14.dp)))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(ex.namePl, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(ex.nameEn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    PatternPill(ex.pattern, label = if (ex.role == "main") "główne" else "akcesoryjne")
                    Text(
                        ex.equipment.joinToString(" + ") { Labels.equipmentGroup(it) },
                        style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private fun String.fold(): String =
    Normalizer.normalize(lowercase().replace('ł', 'l'), Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "").trim()

