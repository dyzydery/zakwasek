package es.dudek.zakwasek.ui

object Labels {
    val patterns = linkedMapOf(
        "squat" to "Przysiad",
        "hinge" to "Zawias biodrowy",
        "lunge" to "Wykrok / jednonóż",
        "push_horizontal" to "Pchanie poziome",
        "push_vertical" to "Pchanie pionowe",
        "pull_horizontal" to "Przyciąganie poziome",
        "pull_vertical" to "Przyciąganie pionowe",
        "core" to "Core",
        "carry" to "Noszenie",
        "conditioning" to "Kondycja",
        "mobility" to "Mobilność",
    )
    val equipment = mapOf(
        "bodyweight" to "masa ciała", "kettlebell" to "kettlebell", "bands" to "gumy",
        "dumbbell" to "hantle", "barbell" to "sztanga", "ez_bar" to "sztanga łamana",
        "cable" to "wyciąg", "machine" to "maszyna", "pullup_bar" to "drążek",
        "dip_bars" to "poręcze", "bench" to "ławka", "box" to "skrzynia",
        "medicine_ball" to "piłka lekarska", "exercise_ball" to "piłka gimnastyczna",
        "foam_roll" to "wałek", "sled" to "sanie", "cardio_machine" to "cardio",
        "battle_rope" to "liny", "jump_rope" to "skakanka",
    )
    val muscles = mapOf(
        "abdominals" to "brzuch", "abductors" to "odwodziciele", "adductors" to "przywodziciele",
        "biceps" to "biceps", "calves" to "łydki", "chest" to "klatka", "forearms" to "przedramiona",
        "glutes" to "pośladki", "hamstrings" to "dwugłowe ud", "lats" to "najszerszy grzbietu",
        "lower back" to "dolny odcinek pleców", "middle back" to "środek pleców", "neck" to "szyja",
        "quadriceps" to "czworogłowe", "shoulders" to "barki", "traps" to "czworoboczne",
        "triceps" to "triceps",
    )
    val levels = mapOf("beginner" to "początkujący", "intermediate" to "średni", "expert" to "zaawansowany")
    val locations = mapOf("home" to "Dom", "gym" to "Siłownia", "hotel" to "Hotel")

    fun pattern(p: String) = patterns[p] ?: p
    fun equipmentGroup(g: String) = g.split('/').joinToString(" lub ") { equipment[it] ?: it }
}
