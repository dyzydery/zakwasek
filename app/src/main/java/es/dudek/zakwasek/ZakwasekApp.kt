package es.dudek.zakwasek

import android.app.Application
import es.dudek.zakwasek.data.ExerciseRepository
import es.dudek.zakwasek.data.ProfileRepository

class ZakwasekApp : Application() {
    val exercises by lazy { ExerciseRepository(this) }
    val profiles by lazy { ProfileRepository(this) }
}
