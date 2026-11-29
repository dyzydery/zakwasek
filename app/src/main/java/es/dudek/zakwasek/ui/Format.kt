package es.dudek.zakwasek.ui

import es.dudek.zakwasek.coach.Slot
import es.dudek.zakwasek.data.db.SessionExerciseEntity
import es.dudek.zakwasek.data.db.SetEntity
import es.dudek.zakwasek.model.Exercise

object Fmt {
    fun kg(v: Double?): String? = v?.let { if (it % 1.0 == 0.0) "${it.toInt()} kg" else "${"%.1f".format(it).replace('.', ',')} kg" }
    fun num(v: Double?): String = v?.let { if (it % 1.0 == 0.0) "${it.toInt()}" else "%.1f".format(it).replace('.', ',') } ?: ""

    fun target(sets: Int, repsMin: Int?, repsMax: Int?, durationSec: Int?, loadKg: Double?, rpe: Int?, unilateral: Boolean): String {
        val work = when {
            durationSec != null -> "${durationSec} s"
            repsMin != null && repsMax != null && repsMax != repsMin -> "$repsMin–$repsMax"
            repsMin != null -> "$repsMin"
            else -> "?"
        }
        return buildString {
            append("$sets × $work")
            if (unilateral) append(" /str.")
            kg(loadKg)?.let { append(" · $it") }
            rpe?.let { append(" · RPE $it") }
        }
    }

    fun target(s: Slot, ex: Exercise?) = target(s.sets, s.repsMin, s.repsMax, s.durationSec, s.loadKg, s.targetRpe, ex?.unilateral == true)
    fun target(e: SessionExerciseEntity, ex: Exercise?) = target(e.targetSets, e.repsMin, e.repsMax, e.durationSec, e.loadKg, e.targetRpe, ex?.unilateral == true)

    fun sets(sets: List<SetEntity>): String {
        if (sets.isEmpty()) return "—"
        val loads = sets.map { it.loadKg }.distinct()
        val work = sets.joinToString(", ") { s -> s.durationSec?.let { "${it}s" } ?: "${s.reps ?: "?"}" }
        return if (loads.size == 1) work + (kg(loads[0])?.let { " × $it" } ?: "")
        else sets.joinToString(", ") { s -> (s.durationSec?.let { "${it}s" } ?: "${s.reps}") + (kg(s.loadKg)?.let { "×${it.removeSuffix(" kg")}" } ?: "") } + " kg"
    }

    fun clock(sec: Int) = "%d:%02d".format(sec / 60, sec % 60)
    fun duration(ms: Long): String { val m = (ms / 60000).toInt(); return if (m < 60) "$m min" else "${m / 60} h ${m % 60} min" }

    val rpeHints = mapOf(
        1 to "bardzo lekko", 2 to "bardzo lekko", 3 to "lekko", 4 to "lekko", 5 to "umiarkowanie",
        6 to "4+ powt. w zapasie", 7 to "3 powt. w zapasie", 8 to "2 powt. w zapasie",
        9 to "1 powt. w zapasie", 10 to "do upadku",
    )
}
