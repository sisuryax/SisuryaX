package com.sisuryax.ui.screens

import android.graphics.Color as AndroidColor
import android.net.Uri
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.sisuryax.R
import kotlinx.coroutines.delay
import kotlin.math.max

/**
 * Splash screen memutar video penuh layar dengan suara.
 *
 * VideoView di dalam FrameLayout diukur ulang sesuai rasio video asli,
 * jadi seluruh frame kelihatan (letterbox) dan tidak terpotong atas/bawah.
 */
@Composable
fun SplashScreen(
    onAnimationComplete: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { ctx ->
                FrameLayout(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setBackgroundColor(AndroidColor.BLACK)

                    val video = VideoView(ctx)
                    addView(
                        video,
                        FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            Gravity.CENTER
                        )
                    )

                    video.setVideoURI(
                        Uri.parse("android.resource://${ctx.packageName}/${R.raw.splash}")
                    )

                    video.setOnPreparedListener { mp ->
                        val vw = mp.videoWidth
                        val vh = mp.videoHeight

                        post {
                            val pw = width
                            val ph = height
                            if (vw > 0 && vh > 0 && pw > 0 && ph > 0) {
                                // Cover penuh + zoom 6% supaya tepi video tidak terlihat.
                                val scale = max(pw.toFloat() / vw, ph.toFloat() / vh) * 1.06f
                                val targetW = (vw * scale).toInt()
                                val targetH = (vh * scale).toInt()
                                video.layoutParams = FrameLayout.LayoutParams(
                                    targetW,
                                    targetH,
                                    Gravity.CENTER
                                )
                                video.requestLayout()
                            }
                            try {
                                mp.setVideoScalingMode(
                                    android.media.MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT
                                )
                            } catch (_: Exception) {}
                            video.start()
                        }
                    }

                    video.setOnCompletionListener { onAnimationComplete() }
                    video.setOnErrorListener { _, _, _ ->
                        onAnimationComplete()
                        true
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }

    LaunchedEffect(Unit) {
        delay(20_000)
        onAnimationComplete()
    }
}
