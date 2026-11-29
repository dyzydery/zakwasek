package es.dudek.zakwasek

import android.content.Context
import java.io.File

/**
 * Katalog wymiany plików z laptopem (adb push/pull):
 *   /sdcard/Android/data/es.dudek.zakwasek/files/coach/
 * Zapas: pamięć wewnętrzna files/coach/ (dostęp przez `adb exec-out run-as`).
 */
object CoachFiles {
    fun externalDir(ctx: Context): File? =
        ctx.getExternalFilesDir(null)?.let { File(it, "coach").apply { mkdirs() } }

    fun internalDir(ctx: Context): File = File(ctx.filesDir, "coach").apply { mkdirs() }
}
