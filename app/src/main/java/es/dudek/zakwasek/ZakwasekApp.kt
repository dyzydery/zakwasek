package es.dudek.zakwasek

import android.app.Application
import es.dudek.zakwasek.data.ExerciseRepository
import es.dudek.zakwasek.data.ProfileRepository
import es.dudek.zakwasek.data.WorkoutRepository
import es.dudek.zakwasek.data.db.AppDatabase
import es.dudek.zakwasek.timer.RestTimer

class ZakwasekApp : Application() {
    val exercises by lazy { ExerciseRepository(this) }
    val profiles by lazy { ProfileRepository(this) }
    val db by lazy { AppDatabase.create(this) }
    val workouts by lazy { WorkoutRepository(db.workouts()) }
    val restTimer by lazy { RestTimer(this) }
}
