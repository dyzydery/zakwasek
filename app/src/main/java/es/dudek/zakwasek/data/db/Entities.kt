package es.dudek.zakwasek.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey val id: String,              // UUID
    val startedAt: Long,
    val endedAt: Long? = null,
    val location: String,                    // home | gym | hotel
    val plannedMinutes: Int,
    val planId: String? = null,
    val source: String,                      // plan | fallback
    /** ID eksportu, który plan od trenera potwierdził (etap 5). null = jeszcze nieprzetworzona. */
    val ackedByExportId: String? = null,
    val note: String? = null,
)

@Entity(
    tableName = "session_exercises",
    foreignKeys = [ForeignKey(SessionEntity::class, ["id"], ["sessionId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("sessionId"), Index("exerciseId")],
)
data class SessionExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: String,
    val position: Int,
    val slotId: String? = null,
    val pattern: String,
    val plannedExerciseId: String,
    val exerciseId: String,
    val swapped: Boolean = false,
    val swapReason: String? = null,          // busy | pain | no_equipment | dont_want
    val targetSets: Int,
    val repsMin: Int? = null,
    val repsMax: Int? = null,
    val durationSec: Int? = null,
    val loadKg: Double? = null,
    val targetRpe: Int? = null,
    val restSec: Int,
    val tempo: String? = null,
    val note: String? = null,
    val rpe: Int? = null,
    val skipped: Boolean = false,
)

@Entity(
    tableName = "sets",
    foreignKeys = [ForeignKey(SessionExerciseEntity::class, ["id"], ["sessionExerciseId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("sessionExerciseId")],
)
data class SetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionExerciseId: Long,
    val setIndex: Int,                       // od 1
    val reps: Int? = null,
    val loadKg: Double? = null,
    val durationSec: Int? = null,
    val completedAt: Long,
)
