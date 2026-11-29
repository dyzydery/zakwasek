package es.dudek.zakwasek.model

import kotlinx.serialization.Serializable

@Serializable
data class ExerciseCatalog(val schemaVersion: Int, val source: String, val exercises: List<Exercise>)

@Serializable
data class Exercise(
    val id: String,
    val namePl: String,
    val nameEn: String,
    val pattern: String,
    val role: String,          // main | accessory
    val mode: String,          // reps | time
    val unilateral: Boolean,
    /** Wymagany sprzęt: każda pozycja musi być dostępna; "a/b" = wystarczy a lub b. */
    val equipment: List<String>,
    val cue: String,
    val primaryMuscles: List<String>,
    val level: String,
    val images: List<String>,
) {
    fun availableWith(have: Set<String>): Boolean =
        equipment.all { group -> group.split('/').any { it in have } }
}

@Serializable
data class Profile(
    val schemaVersion: Int,
    val locations: Map<String, LocationProfile>,
    val goal: String = "",
    val level: String = "",
    val notes: String = "",
)

@Serializable
data class LocationProfile(
    val label: String,
    val equipment: List<String>,
    val kettlebellsKg: List<Double> = emptyList(),
    val dumbbellsKg: List<Double> = emptyList(),
)

object Locations {
    val ids = listOf("home", "gym", "hotel")
}
