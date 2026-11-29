package es.dudek.zakwasek.data

import android.content.Context
import es.dudek.zakwasek.model.Profile

/**
 * profile.json leży w katalogu wymiany (edytowany na laptopie, wysyłany push-profile.sh).
 * Przy pierwszym uruchomieniu kopiujemy domyślny z assets.
 */
class ProfileRepository(private val ctx: Context) {
    var profile: Profile = load()
        private set
    var loadError: String? = null
        private set

    fun reload() { profile = load() }

    private fun load(): Profile {
        val f = CoachFiles.profile(ctx)
        val default = ctx.assets.open("profile.default.json").use { it.readBytes().decodeToString() }
        if (!f.exists()) f.writeText(default)
        return runCatching { AppJson.decodeFromString<Profile>(f.readText()) }
            .onSuccess { loadError = null }
            .getOrElse {
                loadError = "Błąd w profile.json — używam domyślnego. (${it.message?.take(200)})"
                AppJson.decodeFromString<Profile>(default)
            }
    }

    fun equipmentAt(location: String): Set<String> =
        profile.locations[location]?.equipment?.toSet() ?: setOf("bodyweight")
}
