package es.dudek.zakwasek.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class LastDone(val exerciseId: String, val lastAt: Long)

@Dao
interface WorkoutDao {
    @Insert suspend fun insertSession(s: SessionEntity)
    @Insert suspend fun insertExercises(list: List<SessionExerciseEntity>): List<Long>
    @Insert suspend fun insertSet(s: SetEntity): Long
    @Update suspend fun updateExercise(e: SessionExerciseEntity)
    @Update suspend fun updateSession(s: SessionEntity)

    @Query("DELETE FROM sets WHERE id = :id") suspend fun deleteSet(id: Long)
    @Query("DELETE FROM sessions WHERE id = :id") suspend fun deleteSession(id: String)

    @Query("SELECT * FROM sessions WHERE id = :id") fun sessionFlow(id: String): Flow<SessionEntity?>
    @Query("SELECT * FROM sessions WHERE id = :id") suspend fun session(id: String): SessionEntity?
    @Query("SELECT * FROM session_exercises WHERE sessionId = :sessionId ORDER BY position")
    fun exercisesFlow(sessionId: String): Flow<List<SessionExerciseEntity>>
    @Query("SELECT * FROM session_exercises WHERE sessionId = :sessionId ORDER BY position")
    suspend fun exercises(sessionId: String): List<SessionExerciseEntity>
    @Query("SELECT * FROM session_exercises WHERE id = :id") suspend fun exercise(id: Long): SessionExerciseEntity?
    @Query("SELECT s.* FROM sets s JOIN session_exercises e ON s.sessionExerciseId = e.id WHERE e.sessionId = :sessionId ORDER BY s.setIndex")
    fun setsFlow(sessionId: String): Flow<List<SetEntity>>
    @Query("SELECT s.* FROM sets s JOIN session_exercises e ON s.sessionExerciseId = e.id WHERE e.sessionId = :sessionId ORDER BY s.setIndex")
    suspend fun sets(sessionId: String): List<SetEntity>

    @Query("SELECT * FROM sessions WHERE endedAt IS NULL ORDER BY startedAt DESC LIMIT 1")
    fun unfinishedFlow(): Flow<SessionEntity?>
    @Query("SELECT * FROM sessions WHERE endedAt IS NOT NULL ORDER BY startedAt DESC LIMIT 1")
    fun lastFinishedFlow(): Flow<SessionEntity?>
    @Query("SELECT COUNT(*) FROM sessions WHERE endedAt IS NOT NULL AND startedAt >= :since")
    fun finishedSinceFlow(since: Long): Flow<Int>

    /** Ostatnie ukończone wykonanie danego ćwiczenia (z co najmniej jedną serią). */
    @Query("""
        SELECT e.* FROM session_exercises e JOIN sessions s ON e.sessionId = s.id
        WHERE e.exerciseId = :exerciseId AND s.endedAt IS NOT NULL
          AND EXISTS (SELECT 1 FROM sets x WHERE x.sessionExerciseId = e.id)
        ORDER BY s.startedAt DESC LIMIT 1""")
    suspend fun lastPerformance(exerciseId: String): SessionExerciseEntity?
    @Query("SELECT * FROM sets WHERE sessionExerciseId = :seId ORDER BY setIndex")
    suspend fun setsFor(seId: Long): List<SetEntity>

    @Query("""
        SELECT e.exerciseId AS exerciseId, MAX(s.startedAt) AS lastAt FROM session_exercises e
        JOIN sessions s ON e.sessionId = s.id WHERE s.endedAt IS NOT NULL AND e.skipped = 0
        GROUP BY e.exerciseId""")
    suspend fun lastDone(): List<LastDone>

    @Transaction
    suspend fun createSession(s: SessionEntity, items: List<SessionExerciseEntity>) {
        insertSession(s); insertExercises(items)
    }
}
