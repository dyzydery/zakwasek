package es.dudek.zakwasek

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import es.dudek.zakwasek.ui.ExerciseBrowserScreen
import es.dudek.zakwasek.ui.ExerciseDetailScreen
import es.dudek.zakwasek.ui.HomeScreen
import es.dudek.zakwasek.ui.StartWorkoutScreen
import es.dudek.zakwasek.ui.SummaryScreen
import es.dudek.zakwasek.ui.WorkoutScreen
import es.dudek.zakwasek.ui.ZakwasekTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as ZakwasekApp
        setContent {
            ZakwasekTheme {
                val nav = rememberNavController()
                // Tylko build debug: `adb shell am start -n es.dudek.zakwasek/.MainActivity --es route "workout/<id>"`
                val debugRoute = remember { intent.getStringExtra("route")?.takeIf { BuildConfig.DEBUG } }
                LaunchedEffect(debugRoute) { debugRoute?.let { nav.navigate(it) } }
                NavHost(nav, startDestination = "home") {
                    composable("home") {
                        HomeScreen(
                            app.exercises, app.profiles, app.workouts,
                            onStart = { nav.navigate("start") },
                            onResume = { nav.navigate("workout/$it") },
                            onExercises = { nav.navigate("exercises") },
                        )
                    }
                    composable("start") {
                        StartWorkoutScreen(app, onStarted = { id ->
                            nav.navigate("workout/$id") { popUpTo("home") }
                        }, onBack = { nav.popBackStack() })
                    }
                    composable("workout/{id}") { e ->
                        val id = e.arguments?.getString("id").orEmpty()
                        WorkoutScreen(app, id,
                            onFinished = { nav.navigate("summary/$it") { popUpTo("home") } },
                            onExit = { nav.popBackStack("home", inclusive = false) })
                    }
                    composable("summary/{id}") { e ->
                        SummaryScreen(app, e.arguments?.getString("id").orEmpty()) { nav.popBackStack("home", inclusive = false) }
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
