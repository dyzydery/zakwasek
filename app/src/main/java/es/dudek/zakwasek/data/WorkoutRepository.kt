package es.dudek.zakwasek.data

import es.dudek.zakwasek.coach.Slot
import es.dudek.zakwasek.data.db.SessionEntity
import es.dudek.zakwasek.data.db.SessionExerciseEntity
import es.dudek.zakwasek.data.db.SetEntity
import es.dudek.zakwasek.data.db.WorkoutDao
import java.util.UUID

data class LastPerformance(val exercise: SessionExerciseEntity, val sets: List<SetEntity>)

class WorkoutRepository(val dao: WorkoutDao) {

    suspend fun lastDoneMap(): Map<String, Long> = dao.lastDone().associate { it.exerciseId to it.lastAt }

    suspend fun createSession(location: String, minutes: Int, slots: List<Slot>, source: String, planId: String?): String {
        val id = UUID.randomUUID().toString()
        val session = SessionEntity(id = id, startedAt = System.currentTimeMillis(), location = location,
            plannedMinutes = minutes, planId = planId, source = source)
        val items = slots.mapIndexed { i, s ->
            SessionExerciseEntity(
                sessionId = id, position = i, slotId = s.slotId, pattern = s.pattern,
                plannedExerciseId = s.exerciseId, exerciseId = s.exerciseId,
                targetSets = s.sets, repsMin = s.repsMin, repsMax = s.repsMax, durationSec = s.durationSec,
                loadKg = s.loadKg, targetRpe = s.targetRpe, restSec = s.restSec, tempo = s.tempo, note = s.note,
            )
        }
        dao.createSession(session, items)
        return id
    }

    suspend fun lastPerformance(exerciseId: String): LastPerformance? =
        dao.lastPerformance(exerciseId)?.let { LastPerformance(it, dao.setsFor(it.id)) }

    suspend fun logSet(seId: Long, index: Int, reps: Int?, loadKg: Double?, durationSec: Int?) =
        dao.insertSet(SetEntity(sessionExerciseId = seId, setIndex = index, reps = reps, loadKg = loadKg,
            durationSec = durationSec, completedAt = System.currentTimeMillis()))

    suspend fun deleteSet(id: Long) = dao.deleteSet(id)

    suspend fun updateExercise(seId: Long, f: (SessionExerciseEntity) -> SessionExerciseEntity) {
        dao.exercise(seId)?.let { dao.updateExercise(f(it)) }
    }

    suspend fun finish(sessionId: String) {
        dao.session(sessionId)?.let { dao.updateSession(it.copy(endedAt = System.currentTimeMillis())) }
    }

    suspend fun discard(sessionId: String) = dao.deleteSession(sessionId)
}
