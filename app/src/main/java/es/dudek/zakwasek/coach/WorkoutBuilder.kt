package es.dudek.zakwasek.coach

import es.dudek.zakwasek.model.Exercise
import es.dudek.zakwasek.model.LocationProfile
import kotlin.random.Random

/** Slot treningu — ten sam kształt co slot w plan.json (etap 5). */
data class Slot(
    val slotId: String,
    val priority: Int,              // 1 = najważniejszy
    val pattern: String,
    val exerciseId: String,
    val alternatives: List<String> = emptyList(),
    val sets: Int,
    val repsMin: Int? = null,
    val repsMax: Int? = null,
    val durationSec: Int? = null,
    val loadKg: Double? = null,
    val targetRpe: Int? = null,
    val restSec: Int,
    val tempo: String? = null,
    val note: String? = null,
)

object WorkoutBuilder {
    private const val TRANSITION_SEC = 60

    /** Szacowany czas slotu w sekundach. */
    fun estimateSec(s: Slot, ex: Exercise?): Int {
        val reps = ((s.repsMin ?: 10) + (s.repsMax ?: s.repsMin ?: 10)) / 2
        var work = s.durationSec ?: (reps * 3 + 10)
        if (ex?.unilateral == true) work *= 2
        return TRANSITION_SEC + s.sets * work + (s.sets - 1).coerceAtLeast(0) * s.restSec
    }

    /** Wybiera sloty wg priorytetu, aż zmieszczą się w czasie; zachowuje kolejność szablonu. */
    fun fitToTime(slots: List<Slot>, minutes: Int, exById: (String) -> Exercise?): List<Slot> {
        val budget = minutes * 60
        var used = 0
        val chosen = mutableSetOf<String>()
        for (s in slots.sortedBy { it.priority }) {
            val t = estimateSec(s, exById(s.exerciseId))
            if (used + t <= budget || chosen.isEmpty()) { chosen += s.slotId; used += t }
        }
        return slots.filter { it.slotId in chosen }
    }

    /** Jak "poważne" obciążenie daje sprzęt — przy wyborze ćwiczenia głównego wolimy wolne ciężary. */
    private val EQUIPMENT_RANK = mapOf(
        "barbell" to 6, "dumbbell" to 5, "kettlebell" to 5, "ez_bar" to 4, "machine" to 4, "cable" to 4,
        "pullup_bar" to 5, "dip_bars" to 5, "bands" to 2, "bodyweight" to 1,
    )

    /** Warianty dla zaawansowanych — generator nie daje ich domyślnie (trener może w planie). */
    private val ADVANCED = setOf("Weighted_Pull_Ups", "Single-Arm_Push-Up", "One-Arm_Kettlebell_Jerk", "Plyo_Push-up")

    private data class Spec(val pattern: String, val priority: Int, val fallbackPattern: String? = null)

    private val fallbackTemplate = listOf(
        Spec("mobility", 1),
        Spec("squat", 1),
        Spec("push_horizontal", 1),
        Spec("hinge", 1),
        Spec("pull_horizontal", 1),
        Spec("lunge", 2),
        Spec("push_vertical", 2),
        Spec("pull_vertical", 2, fallbackPattern = "pull_horizontal"),
        Spec("core", 2),
        Spec("carry", 3, fallbackPattern = "core"),
        Spec("conditioning", 3),
    )

    /**
     * Generator awaryjny (gdy brak planu): zrównoważony po wzorcach ruchu,
     * wybiera dostępne ćwiczenia główne, które były robione najdawniej.
     */
    fun fallback(
        catalog: List<Exercise>,
        location: String,
        loc: LocationProfile,
        minutes: Int,
        lastDone: Map<String, Long>,
        now: Long = System.currentTimeMillis(),
        random: Random = Random.Default,
    ): List<Slot> {
        val have = loc.equipment.toSet()
        val used = mutableSetOf<String>()
        val slots = mutableListOf<Slot>()

        fun pick(pattern: String): Exercise? {
            val candidates = catalog.filter {
                it.pattern == pattern && it.availableWith(have) && it.id !in used &&
                    (it.role == "main" || pattern == "mobility") &&
                    // rozgrzewka: tylko dynamiczne (na powtórzenia), bez rolowania i statycznego rozciągania
                    (pattern != "mobility" || it.mode == "reps")
            }
            return candidates.maxByOrNull { ex ->
                val days = lastDone[ex.id]?.let { ((now - it) / 86_400_000L).toInt().coerceAtMost(30) } ?: 30
                val rank = ex.equipment.flatMap { it.split('/') }.filter { it in have }.maxOfOrNull { EQUIPMENT_RANK[it] ?: 1 } ?: 0
                days + rank * 3 + random.nextInt(8) - (if (ex.level == "expert" || ex.id in ADVANCED) 12 else 0)
            }
        }

        fallbackTemplate.forEachIndexed { i, spec ->
            val ex = pick(spec.pattern) ?: spec.fallbackPattern?.let { pick(it) } ?: return@forEachIndexed
            used += ex.id
            slots += defaults(ex, "fb-${i + 1}", spec.priority, minutes, loc)
        }
        return fitToTime(slots, minutes) { id -> catalog.firstOrNull { it.id == id } }
    }

    private fun defaults(ex: Exercise, slotId: String, priority: Int, minutes: Int, loc: LocationProfile): Slot {
        val short = minutes <= 15
        val kb = loc.kettlebellsKg.firstOrNull()
        val load = if (ex.equipment.any { g -> "kettlebell" in g.split('/') } && kb != null) kb else null
        return when {
            ex.pattern == "mobility" -> Slot(slotId, priority, ex.pattern, ex.id, sets = if (minutes <= 30) 1 else 2,
                durationSec = if (ex.mode == "time") 40 else null, repsMin = if (ex.mode == "reps") 8 else null,
                repsMax = if (ex.mode == "reps") 10 else null, restSec = 15)
            ex.pattern == "conditioning" -> Slot(slotId, priority, ex.pattern, ex.id, sets = 4,
                durationSec = if (ex.mode == "time") 30 else null, repsMin = if (ex.mode == "reps") 10 else null,
                repsMax = if (ex.mode == "reps") 15 else null, loadKg = load, targetRpe = 8, restSec = 30)
            ex.pattern == "carry" -> Slot(slotId, priority, ex.pattern, ex.id, sets = 3, durationSec = 40,
                loadKg = load, targetRpe = 7, restSec = 60)
            ex.mode == "time" -> Slot(slotId, priority, ex.pattern, ex.id, sets = if (short) 2 else 3,
                durationSec = 30, targetRpe = 7, restSec = 45)
            ex.pattern == "core" -> Slot(slotId, priority, ex.pattern, ex.id, sets = if (short) 2 else 3,
                repsMin = 10, repsMax = 15, loadKg = load, targetRpe = 7, restSec = 45)
            else -> Slot(slotId, priority, ex.pattern, ex.id, sets = if (short) 2 else 3,
                repsMin = 8, repsMax = 12, loadKg = load, targetRpe = 7, restSec = if (short) 60 else 90)
        }
    }
}
