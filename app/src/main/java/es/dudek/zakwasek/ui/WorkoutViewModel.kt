package es.dudek.zakwasek.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.dudek.zakwasek.ZakwasekApp
import es.dudek.zakwasek.data.LastPerformance
import es.dudek.zakwasek.data.db.SessionEntity
import es.dudek.zakwasek.data.db.SessionExerciseEntity
import es.dudek.zakwasek.data.db.SetEntity
import es.dudek.zakwasek.model.Exercise
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SetDraft(val reps: String = "", val load: String = "", val duration: String = "")

data class ExerciseUi(
    val entity: SessionExerciseEntity,
    val ex: Exercise?,
    val sets: List<SetEntity>,
    val drafts: List<SetDraft>,
    val last: LastPerformance?,
    val showLoad: Boolean,
) {
    val isTime get() = entity.durationSec != null
    val done get() = entity.skipped || sets.size >= entity.targetSets
}

data class WorkoutUi(val session: SessionEntity? = null, val items: List<ExerciseUi> = emptyList(), val loaded: Boolean = false)

private val LOADED_EQUIPMENT = setOf("kettlebell", "dumbbell", "barbell", "ez_bar", "cable", "machine", "medicine_ball", "sled")

class WorkoutViewModel(private val app: ZakwasekApp, val sessionId: String) : ViewModel() {
    private val repo = app.workouts
    private val dao = repo.dao
    /** Stan lokalny (szkice serii, ostatnie wykonania, flaga załadowania) — jeden flow, bez gubienia emisji. */
    private data class Local(
        val drafts: Map<Long, List<SetDraft>> = emptyMap(),
        val lasts: Map<String, LastPerformance?> = emptyMap(),
        val loaded: Boolean = false,
    )
    private val local = MutableStateFlow(Local())
    val current = MutableStateFlow(0)

    val ui: StateFlow<WorkoutUi> = combine(
        dao.sessionFlow(sessionId), dao.exercisesFlow(sessionId), dao.setsFlow(sessionId), local,
    ) { session, exercises, sets, loc ->
        val d = loc.drafts
        val l = loc.lasts
        val bySe = sets.groupBy { it.sessionExerciseId }
        WorkoutUi(session, exercises.map { e ->
            val ex = app.exercises[e.exerciseId]
            val draftList = d[e.id].orEmpty()
            ExerciseUi(
                entity = e, ex = ex, sets = bySe[e.id].orEmpty().sortedBy { it.setIndex }, drafts = draftList,
                last = l[e.exerciseId],
                showLoad = e.loadKg != null || draftList.any { it.load.isNotBlank() } ||
                    ex?.equipment?.any { g -> g.split('/').any { it in LOADED_EQUIPMENT } && g.split('/').none { it == "bodyweight" } } == true,
            )
        }, loaded = loc.loaded)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, WorkoutUi())

    init {
        viewModelScope.launch {
            val exercises = dao.exercises(sessionId)
            val sets = dao.sets(sessionId).groupBy { it.sessionExerciseId }
            val l = exercises.map { it.exerciseId }.distinct().associateWith { repo.lastPerformance(it) }
            current.value = exercises.indexOfFirst { e -> !e.skipped && (sets[e.id]?.size ?: 0) < e.targetSets }
                .takeIf { it >= 0 } ?: (exercises.size - 1).coerceAtLeast(0)
            local.value = Local(
                drafts = exercises.associate { e -> e.id to initialDrafts(e, l[e.exerciseId], sets[e.id].orEmpty()) },
                lasts = l,
                loaded = true,
            )
        }
    }

    private fun initialDrafts(e: SessionExerciseEntity, last: LastPerformance?, logged: List<SetEntity>): List<SetDraft> {
        val n = maxOf(e.targetSets, logged.size)
        return (0 until n).map { i ->
            val prev = last?.sets?.getOrNull(i) ?: last?.sets?.lastOrNull()
            SetDraft(
                reps = (prev?.reps ?: e.repsMin)?.toString().orEmpty(),
                load = Fmt.num(prev?.loadKg ?: e.loadKg),
                duration = (prev?.durationSec ?: e.durationSec)?.toString().orEmpty(),
            )
        }
    }

    private fun updateDrafts(f: (Map<Long, List<SetDraft>>) -> Map<Long, List<SetDraft>>) =
        local.update { it.copy(drafts = f(it.drafts)) }

    fun updateDraft(seId: Long, index: Int, draft: SetDraft) = updateDrafts { m ->
        m + (seId to m[seId].orEmpty().toMutableList().also { if (index in it.indices) it[index] = draft })
    }

    fun addSet(seId: Long) = updateDrafts { m ->
        val list = m[seId].orEmpty()
        m + (seId to list + (list.lastOrNull() ?: SetDraft()))
    }

    fun logSet(item: ExerciseUi) = viewModelScope.launch {
        val idx = item.sets.size
        val d = item.drafts.getOrNull(idx) ?: return@launch
        val load = d.load.replace(',', '.').toDoubleOrNull()
        repo.logSet(item.entity.id, idx + 1, d.reps.toIntOrNull(), load, d.duration.toIntOrNull())
        // Kolejne niezalogowane serie dziedziczą ciężar z właśnie zrobionej.
        updateDrafts { m ->
            m + (item.entity.id to m[item.entity.id].orEmpty().mapIndexed { i, s -> if (i > idx) s.copy(load = d.load) else s })
        }
        // Timer przerwy
        val items = ui.value.items
        val pos = items.indexOfFirst { it.entity.id == item.entity.id }
        val moreSets = idx + 1 < item.drafts.size
        val label = if (moreSets) "${item.ex?.namePl ?: ""} — seria ${idx + 2}"
            else items.drop(pos + 1).firstOrNull { !it.entity.skipped }?.ex?.namePl
        if (label != null) app.restTimer.start(item.entity.restSec, label)
    }

    fun undoLast(item: ExerciseUi) = viewModelScope.launch {
        item.sets.lastOrNull()?.let { repo.deleteSet(it.id) }
        app.restTimer.cancel()
    }

    fun setRpe(item: ExerciseUi, rpe: Int) = viewModelScope.launch {
        repo.updateExercise(item.entity.id) { it.copy(rpe = if (it.rpe == rpe) null else rpe) }
    }

    fun toggleSkip(item: ExerciseUi) = viewModelScope.launch {
        repo.updateExercise(item.entity.id) { it.copy(skipped = !it.skipped) }
    }

    fun finish(onDone: () -> Unit) = viewModelScope.launch {
        app.restTimer.cancel()
        ui.value.items.filter { it.sets.isEmpty() && !it.entity.skipped }.forEach { item ->
            repo.updateExercise(item.entity.id) { it.copy(skipped = true) }
        }
        repo.finish(sessionId)
        onDone()
    }

    fun discard(onDone: () -> Unit) = viewModelScope.launch {
        app.restTimer.cancel()
        repo.discard(sessionId)
        onDone()
    }
}
