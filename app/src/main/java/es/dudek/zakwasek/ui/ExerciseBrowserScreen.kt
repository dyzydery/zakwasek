package es.dudek.zakwasek.ui

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.HorizontalDivider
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

@OptIn(ExperimentalMaterial3Api::class)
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
            title = { Text("Ćwiczenia (${filtered.size})") },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Wstecz") } },
        )
    }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                placeholder = { Text("Szukaj (PL lub EN)") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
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
                    FilterChip(pattern == id, { pattern = if (pattern == id) null else id }, { Text(label) })
                }
            }
            HorizontalDivider()
            LazyColumn(Modifier.fillMaxSize()) {
                items(filtered, key = { it.id }) { ex -> ExerciseRow(ex) { onOpen(ex.id) } }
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
private fun ExerciseRow(ex: Exercise, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AssetImage(ex.images[0], null, Modifier.size(64.dp).clip(RoundedCornerShape(8.dp)))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(ex.namePl, style = MaterialTheme.typography.titleSmall)
            Text(ex.nameEn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                Labels.pattern(ex.pattern) + (if (ex.role == "accessory") " · akcesoryjne" else "") +
                    " · " + ex.equipment.joinToString(", ") { Labels.equipmentGroup(it) },
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

private fun String.fold(): String =
    Normalizer.normalize(lowercase().replace('ł', 'l'), Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "").trim()

