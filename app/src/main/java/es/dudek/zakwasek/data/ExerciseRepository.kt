package es.dudek.zakwasek.data

import android.content.Context
import es.dudek.zakwasek.model.Exercise
import es.dudek.zakwasek.model.ExerciseCatalog

class ExerciseRepository(ctx: Context) {
    val all: List<Exercise> = ctx.assets.open("exercises.json").use {
        AppJson.decodeFromString<ExerciseCatalog>(it.readBytes().decodeToString()).exercises
    }
    private val byId = all.associateBy { it.id }

    operator fun get(id: String): Exercise? = byId[id]
}
