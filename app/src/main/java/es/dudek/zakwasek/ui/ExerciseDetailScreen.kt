package es.dudek.zakwasek.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import es.dudek.zakwasek.data.ProfileRepository
import es.dudek.zakwasek.model.Exercise
import es.dudek.zakwasek.model.Locations

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(ex: Exercise, profiles: ProfileRepository, onBack: () -> Unit) {
    Scaffold(topBar = {
        TopAppBar(
            title = { Text(Labels.pattern(ex.pattern)) },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Wstecz") } },
        )
    }) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ExerciseAnimation(ex, Modifier.fillMaxWidth().aspectRatio(1.4f).clip(RoundedCornerShape(16.dp)))
            Column {
                Text(ex.namePl, style = MaterialTheme.typography.headlineSmall)
                Text(ex.nameEn, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Card(Modifier.fillMaxWidth()) {
                Text(ex.cue, Modifier.padding(16.dp), style = MaterialTheme.typography.bodyLarge)
            }
            Info("Sprzęt", ex.equipment.joinToString(" + ") { Labels.equipmentGroup(it) })
            Info("Gdzie", Locations.ids.filter { ex.availableWith(profiles.equipmentAt(it)) }
                .joinToString(", ") { Labels.locations[it]!! }.ifEmpty { "brak sprzętu w profilu" })
            Info("Mięśnie", ex.primaryMuscles.joinToString(", ") { Labels.muscles[it] ?: it })
            Info("Rodzaj", buildList {
                add(if (ex.role == "main") "główne" else "akcesoryjne")
                add(if (ex.mode == "time") "na czas" else "na powtórzenia")
                if (ex.unilateral) add("jednostronne")
                add("poziom: " + (Labels.levels[ex.level] ?: ex.level))
            }.joinToString(" · "))
        }
    }
}

@Composable
private fun Info(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
