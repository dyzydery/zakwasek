package es.dudek.zakwasek

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import es.dudek.zakwasek.ui.ExerciseBrowserScreen
import es.dudek.zakwasek.ui.ExerciseDetailScreen
import es.dudek.zakwasek.ui.HomeScreen
import es.dudek.zakwasek.ui.ZakwasekTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as ZakwasekApp
        setContent {
            ZakwasekTheme {
                val nav = rememberNavController()
                NavHost(nav, startDestination = "home") {
                    composable("home") {
                        HomeScreen(app.exercises.all.size, app.profiles.loadError) { nav.navigate("exercises") }
                    }
                    composable("exercises") {
                        ExerciseBrowserScreen(app.exercises, app.profiles,
                            onOpen = { nav.navigate("exercise/$it") }, onBack = { nav.popBackStack() })
                    }
                    composable("exercise/{id}") { entry ->
                        val ex = app.exercises[entry.arguments?.getString("id").orEmpty()]
                        if (ex != null) ExerciseDetailScreen(ex, app.profiles) { nav.popBackStack() }
                    }
                }
            }
        }
    }
}
