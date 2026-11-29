package es.dudek.zakwasek.coach

import es.dudek.zakwasek.data.AppJson
import es.dudek.zakwasek.model.ExerciseCatalog
import es.dudek.zakwasek.model.Profile
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class WorkoutBuilderTest {
    private val assets = File("src/main/assets")
    private val catalog = AppJson.decodeFromString<ExerciseCatalog>(File(assets, "exercises.json").readText()).exercises
    private val profile = AppJson.decodeFromString<Profile>(File(assets, "profile.default.json").readText())

    @Test
    fun fallbackFitsTimeAndEquipment() {
        for ((locId, loc) in profile.locations) for (min in listOf(15, 30, 45, 60)) repeat(20) { seed ->
            val slots = WorkoutBuilder.fallback(catalog, locId, loc, min, emptyMap(), random = Random(seed))
            val est = slots.sumOf { s -> WorkoutBuilder.estimateSec(s, catalog.first { it.id == s.exerciseId }) }
            assertTrue("$locId/$min: pusty", slots.isNotEmpty())
            assertTrue("$locId/$min: ${est / 60} min > budżet", est <= min * 60)
            assertTrue("$locId/$min: duplikaty", slots.map { it.exerciseId }.toSet().size == slots.size)
            slots.forEach { s ->
                val ex = catalog.first { it.id == s.exerciseId }
                assertTrue("$locId: ${ex.id} niedostępne", ex.availableWith(loc.equipment.toSet()))
            }
            if (seed == 0) println("$locId $min min (${est / 60}): " + slots.joinToString { "${it.pattern}=${it.exerciseId}" })
        }
    }
}
