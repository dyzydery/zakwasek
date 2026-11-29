package es.dudek.zakwasek

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import es.dudek.zakwasek.ui.ZakwasekTheme
import java.io.File
import java.time.LocalDateTime

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { ZakwasekTheme { ProbeScreen() } }
    }
}

/** Etap 1: pusty ekran + test ścieżek wymiany plików. */
@Composable
private fun ProbeScreen() {
    val ctx = LocalContext.current
    var report by remember { mutableStateOf(probe(ctx)) }
    Scaffold { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Zakwasek", style = MaterialTheme.typography.headlineLarge)
            Text("Etap 1 — szkielet. Test wymiany plików:", style = MaterialTheme.typography.titleMedium)
            Text(report, style = MaterialTheme.typography.bodyMedium)
            Button(onClick = { report = probe(ctx) }) { Text("Odśwież") }
        }
    }
}

private fun probe(ctx: android.content.Context): String = buildString {
    val stamp = LocalDateTime.now().toString()
    listOf("external" to CoachFiles.externalDir(ctx), "internal" to CoachFiles.internalDir(ctx)).forEach { (name, dir) ->
        if (dir == null) { appendLine("$name: brak katalogu"); return@forEach }
        val w = runCatching { File(dir, "probe.txt").writeText("zakwasek $name $stamp\n") }
        appendLine("$name: zapis probe.txt ${if (w.isSuccess) "OK" else "BŁĄD ${w.exceptionOrNull()?.message}"}")
        val ping = File(dir, "ping.txt")
        appendLine("$name: ping.txt ${if (ping.exists()) "= \"${ping.readText().trim()}\"" else "brak"}")
    }
}
