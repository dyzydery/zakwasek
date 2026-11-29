package es.dudek.zakwasek.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(exerciseCount: Int, profileError: String?, onExercises: () -> Unit) {
    Scaffold { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Zakwasek", style = MaterialTheme.typography.headlineLarge)
            profileError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("Trening — etap 3") }
            OutlinedButton(onClick = onExercises, modifier = Modifier.fillMaxWidth()) { Text("Ćwiczenia ($exerciseCount)") }
        }
    }
}
