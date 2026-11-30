package com.sisuryax.ui.components

import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.view.Surface
import android.view.TextureView
import android.widget.ImageView
import androidx.annotation.RawRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.sisuryax.R
import com.sisuryax.data.BackgroundCustomizer
import com.sisuryax.ui.theme.DeepSpaceBlack
import java.io.File

/**
 * Animated video / custom local media background with
 * custom loop interval and light vignette overlay.
 * Automatically respects user's selected background from BackgroundCustomizer.
 */
@Composable
fun AmbientLiquidBackground(
    modifier: Modifier = Modifier,
    @RawRes videoResId: Int = R.raw.background_login,
    loopEndMs: Int = 10000,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val customizer = remember { BackgroundCustomizer.getInstance(context) }
    val customPath by customizer.customBgFlow.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepSpaceBlack)
    ) {
        val currentFile = customPath?.let { File(it) }
        val isCustomValid = currentFile != null && currentFile.exists() && currentFile.isFile && currentFile.length() > 0

        if (isCustomValid && currentFile != null) {
            val ext = currentFile.extension.lowercase()
            val isVideo = ext in setOf("mp4", "mkv", "webm")

            if (isVideo) {
                // Play local custom video
                key(currentFile.absolutePath) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                        TextureView(ctx).apply {
                            surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                                private var player: MediaPlayer? = null

                                override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
                                    try {
                                        player = MediaPlayer().apply {
                                            setSurface(Surface(surface))
                                            setDataSource(currentFile.absolutePath)
                                            isLooping = true
                                            setVolume(0f, 0f)
                                            prepareAsync()
                                            setOnPreparedListener { mp ->
                                                mp.start()
                                                adjustAspectRatio(width, height, mp.videoWidth, mp.videoHeight)
                                            }
                                        }
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                }

                                override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
                                    player?.let { mp ->
                                        adjustAspectRatio(width, height, mp.videoWidth, mp.videoHeight)
                                    }
                                }

                                override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                                    player?.apply {
                                        stop()
                                        release()
                                    }
                                    player = null
                                    return true
                                }

                                override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {}

                                private fun adjustAspectRatio(viewWidth: Int, viewHeight: Int, videoWidth: Int, videoHeight: Int) {
                                    if (viewWidth == 0 || viewHeight == 0 || videoWidth == 0 || videoHeight == 0) return
                                    val viewAspect = viewWidth.toDouble() / viewHeight
                                    val videoAspect = videoWidth.toDouble() / videoHeight
                                    val matrix = Matrix()
                                    var scaleX = 1.0f
                                    var scaleY = 1.0f

                                    if (viewAspect > videoAspect) {
                                        scaleY = (viewAspect / videoAspect).toFloat()
                                    } else {
                                        scaleX = (videoAspect / viewAspect).toFloat()
                                    }

                                    matrix.setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
                                    setTransform(matrix)
                                }
                            }
                        }
                    }
                    )
                }
            } else {
                // Show local custom image (png/jpg/webp)
                key(currentFile.absolutePath) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            ImageView(ctx).apply {
                                scaleType = ImageView.ScaleType.CENTER_CROP
                                try {
                                    val bmp = BitmapFactory.decodeFile(currentFile.absolutePath)
                                    setImageBitmap(bmp)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }
                        }
                    )
                }
            }
        } else {
            // Default: Fullscreen Center-Crop Video Player (R.raw.background_login)
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    TextureView(ctx).apply {
                        val mainHandler = Handler(Looper.getMainLooper())
                        var loopRunnable: Runnable? = null

                        surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                            private var player: MediaPlayer? = null

                            override fun onSurfaceTextureAvailable(
                                surface: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                try {
                                    player = MediaPlayer().apply {
                                        setSurface(Surface(surface))
                                        val afd = ctx.resources.openRawResourceFd(videoResId)
                                        setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                                        afd.close()
                                        isLooping = false // Custom 10s loop handler
                                        setVolume(0f, 0f)
                                        prepareAsync()
                                        setOnPreparedListener { mp ->
                                            mp.start()
                                            adjustAspectRatio(width, height, mp.videoWidth, mp.videoHeight)

                                            // Precise 10-second loop checker
                                            loopRunnable = object : Runnable {
                                                override fun run() {
                                                    val currentMp = player
                                                    if (currentMp != null) {
                                                        try {
                                                            if (currentMp.currentPosition >= loopEndMs) {
                                                                currentMp.seekTo(0)
                                                            }
                                                        } catch (_: Exception) {}
                                                        mainHandler.postDelayed(this, 25)
                                                    }
                                                }
                                            }
                                            loopRunnable?.let { mainHandler.post(it) }
                                        }

                                        setOnCompletionListener { mp ->
                                            mp.seekTo(0)
                                            mp.start()
                                        }
                                    }
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }

                            override fun onSurfaceTextureSizeChanged(
                                surface: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                player?.let { mp ->
                                    adjustAspectRatio(width, height, mp.videoWidth, mp.videoHeight)
                                }
                            }

                            override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                                loopRunnable?.let { mainHandler.removeCallbacks(it) }
                                player?.apply {
                                    stop()
                                    release()
                                }
                                player = null
                                return true
                            }

                            override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {}

                            private fun adjustAspectRatio(
                                viewWidth: Int,
                                viewHeight: Int,
                                videoWidth: Int,
                                videoHeight: Int
                            ) {
                                if (viewWidth == 0 || viewHeight == 0 || videoWidth == 0 || videoHeight == 0) return
                                val viewAspect = viewWidth.toDouble() / viewHeight
                                val videoAspect = videoWidth.toDouble() / videoHeight
                                val matrix = Matrix()
                                var scaleX = 1.0f
                                var scaleY = 1.0f

                                if (viewAspect > videoAspect) {
                                    scaleY = (viewAspect / videoAspect).toFloat()
                                } else {
                                    scaleX = (videoAspect / viewAspect).toFloat()
                                }

                                matrix.setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
                                setTransform(matrix)
                            }
                        }
                    }
                }
            )
        }

        // Light translucent tint so the video details and sky shine through brightly
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x30000000),
                        0.5f to Color(0x18000000),
                        1.0f to Color(0x45000000)
                    )
                )
        )

        content()
    }
}
