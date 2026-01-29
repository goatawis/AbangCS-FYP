package org.example.mykmpapp.ui.components

import android.media.MediaPlayer
import android.net.Uri
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Android-specific implementation of a video background player.
 * Plays a video from raw resources in a loop with no sound.
 */
@Composable
actual fun VideoBackground(
    modifier: Modifier
) {
    val context = LocalContext.current
    var mediaPlayer: MediaPlayer? by remember { mutableStateOf(null) }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.release()
            mediaPlayer = null
        }
    }

    AndroidView(
        factory = { ctx ->
            SurfaceView(ctx).apply {
                holder.addCallback(object : SurfaceHolder.Callback {
                    override fun surfaceCreated(holder: SurfaceHolder) {
                        try {
                            mediaPlayer?.release()

                            // Get the resource ID dynamically
                            val videoResId = ctx.resources.getIdentifier("matrix_bg", "raw", ctx.packageName)

                            if (videoResId != 0) {
                                val mp = MediaPlayer().apply {
                                    setDataSource(ctx, Uri.parse("android.resource://${ctx.packageName}/$videoResId"))
                                    setSurface(holder.surface)
                                    isLooping = true
                                    setVolume(0f, 0f) // Mute the video
                                    prepare()
                                    start()
                                }
                                mediaPlayer = mp
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
                        // No action needed
                    }

                    override fun surfaceDestroyed(holder: SurfaceHolder) {
                        mediaPlayer?.release()
                        mediaPlayer = null
                    }
                })
            }
        },
        modifier = modifier.fillMaxSize()
    )
}
