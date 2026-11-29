package es.dudek.zakwasek.ui

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import es.dudek.zakwasek.model.Exercise
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private object ImageCache {
    val cache = object : LruCache<String, ImageBitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: ImageBitmap) = value.width * value.height * 4
    }

    suspend fun load(ctx: Context, path: String): ImageBitmap? {
        cache.get(path)?.let { return it }
        return withContext(Dispatchers.IO) {
            runCatching { ctx.assets.open(path).use { BitmapFactory.decodeStream(it).asImageBitmap() } }
                .getOrNull()?.also { cache.put(path, it) }
        }
    }
}

@Composable
fun AssetImage(path: String, contentDescription: String?, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val bmp by produceState<ImageBitmap?>(ImageCache.cache.get(path), path) { value = ImageCache.load(ctx, path) }
    Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant)) {
        bmp?.let { Image(it, contentDescription, Modifier.matchParentSize(), contentScale = ContentScale.Crop) }
    }
}

/** Dwie klatki (start/koniec) przełączane co ~1 s. */
@Composable
fun ExerciseAnimation(ex: Exercise, modifier: Modifier = Modifier, intervalMs: Long = 1000) {
    var frame by remember(ex.id) { mutableIntStateOf(0) }
    LaunchedEffect(ex.id) {
        while (true) { delay(intervalMs); frame = (frame + 1) % ex.images.size }
    }
    // Obie klatki zostają w drzewie (przełączamy alpha), żeby nie migało przy dekodowaniu.
    Box(modifier) {
        ex.images.forEachIndexed { i, p ->
            AssetImage(p, if (i == frame) ex.namePl else null, Modifier.matchParentSize().alpha(if (i == frame) 1f else 0f))
        }
    }
}
