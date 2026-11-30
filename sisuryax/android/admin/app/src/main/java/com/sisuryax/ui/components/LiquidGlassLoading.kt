package com.sisuryax.ui.components

import android.content.Context
import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.os.Build
import android.widget.ImageView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sisuryax.R
import kotlinx.coroutines.delay

/**
 * AndroidView wrapper to render animated GIF from R.raw.loading using native ImageDecoder / Movie.
 */
@Composable
fun GifImage(
    modifier: Modifier = Modifier,
    rawResId: Int = R.raw.loading
) {
    val context = LocalContext.current
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            ImageView(ctx).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                adjustViewBounds = true
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        val source = ImageDecoder.createSource(ctx.resources, rawResId)
                        val drawable = ImageDecoder.decodeDrawable(source)
                        setImageDrawable(drawable)
                        if (drawable is AnimatedImageDrawable) {
                            drawable.repeatCount = AnimatedImageDrawable.REPEAT_INFINITE
                            drawable.start()
                        }
                    } else {
                        // Fallback on older versions
                        setImageResource(rawResId)
                    }
                } catch (e: Exception) {
                    android.util.Log.e("GifImage", "Error loading gif", e)
                }
            }
        }
    )
}

/**
 * Animated "Tunggu" text with cycling dots:
 * "Tunggu." -> "Tunggu.." -> "Tunggu..."
 */
@Composable
fun AnimatedTungguText(
    modifier: Modifier = Modifier,
    prefix: String = "Tunggu",
    color: Color = Color.White
) {
    var dotCount by remember { mutableIntStateOf(1) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(500)
            dotCount = (dotCount % 3) + 1
        }
    }

    val dots = ".".repeat(dotCount)

    Text(
        text = "$prefix$dots",
        style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            letterSpacing = 0.5.sp
        ),
        color = color,
        modifier = modifier
    )
}

/**
 * Standalone Liquid Glass Loading Card with the animated character GIF and cycling "Tunggu..." text.
 */
@Composable
fun LiquidGlassLoadingContent(
    modifier: Modifier = Modifier,
    messagePrefix: String = "Tunggu",
    subMessage: String? = null
) {
    LiquidGlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(26.dp),
        borderWidth = 1.2.dp
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 28.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Character GIF with subtle ambient glow ring
            Box(
                modifier = Modifier
                    .size(115.dp),
                contentAlignment = Alignment.Center
            ) {
                // Subtle glowing background behind character
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0x554DD0E1),
                                    Color(0x20BA68C8),
                                    Color.Transparent
                                )
                            )
                        )
                )

                GifImage(
                    modifier = Modifier.size(110.dp),
                    rawResId = R.raw.loading
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Animated "Tunggu." -> "Tunggu.." -> "Tunggu..."
            AnimatedTungguText(
                prefix = messagePrefix,
                color = Color.White
            )

            if (!subMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subMessage,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp
                    ),
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        }
    }
}

/**
 * Fullscreen or modal Liquid Glass Loading Dialog.
 */
@Composable
fun LiquidGlassLoadingDialog(
    onDismissRequest: () -> Unit = {},
    messagePrefix: String = "Tunggu",
    subMessage: String? = null
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassLoadingContent(
                messagePrefix = messagePrefix,
                subMessage = subMessage
            )
        }
    }
}
