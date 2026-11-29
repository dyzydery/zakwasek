package es.dudek.zakwasek.data

import android.content.Context
import java.io.File

/**
 * Katalog wymiany plików z laptopem (adb push/pull) — przetestowany na MIUI 14:
 *   /sdcard/Android/data/es.dudek.zakwasek/files/coach/
 * Zapas: pamięć wewnętrzna files/coach/ (dostęp przez `adb exec-out run-as`).
 */
object CoachFiles {
    fun dir(ctx: Context): File =
        (ctx.getExternalFilesDir(null)?.let { File(it, "coach") } ?: File(ctx.filesDir, "coach"))
            .apply { mkdirs() }

    fun profile(ctx: Context) = File(dir(ctx), "profile.json")
}
