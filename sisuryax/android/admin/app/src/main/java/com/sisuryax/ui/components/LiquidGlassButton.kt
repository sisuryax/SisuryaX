package com.sisuryax.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sisuryax.ui.theme.TextPrimary

/**
 * iOS 27 Liquid Glass Button - Pure Frosted Blur Aesthetic
 * Features:
 * - Neutral translucent frosted glass surface
 * - Specular optical highlight rim
 * - Internal curved top reflection
 * - Dynamic subtle light shimmer
 * - Tactile spring compression on press
 */
@Composable
fun LiquidGlassButton(
    text: String = "Masuk",
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    shape: Shape = CircleShape,
    height: Dp = 54.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1.0f,
        animationSpec = tween(durationMillis = 120),
        label = "btnScale"
    )

    // Subtle continuous light sweep
    val infiniteTransition = rememberInfiniteTransition(label = "glassShimmer")
    val shimmerTranslate by infiniteTransition.animateFloat(
        initialValue = -1.0f,
        targetValue = 2.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerTranslate"
    )

    // Pure neutral frosted glass surface (iOS 27 Liquid Glass)
    val glassBrush = Brush.verticalGradient(
        0.0f to Color(0x40FFFFFF),
        0.4f to Color(0x22FFFFFF),
        1.0f to Color(0x18FFFFFF)
    )

    val borderBrush = Brush.linearGradient(
        0.0f to Color.White.copy(alpha = 0.65f),
        0.4f to Color.White.copy(alpha = 0.35f),
        1.0f to Color.White.copy(alpha = 0.12f),
        start = Offset(0f, 0f),
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
    )

    Box(
        modifier = modifier
            .scale(scale)
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(glassBrush, shape)
            .border(1.2.dp, borderBrush, shape)
            .clickable(
                enabled = enabled && !isLoading,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .drawWithContent {
                drawContent()

                // Internal top curved refraction sheen
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color(0x30FFFFFF),
                        0.5f to Color(0x06FFFFFF),
                        1f to Color.Transparent,
                        startY = 0f,
                        endY = size.height * 0.55f
                    )
                )

                // Angled gloss shimmer light sweep
                val width = size.width
                val startX = width * shimmerTranslate
                drawRect(
                    brush = Brush.linearGradient(
                        0f to Color.Transparent,
                        0.45f to Color.White.copy(alpha = 0.04f),
                        0.5f to Color.White.copy(alpha = 0.18f),
                        0.55f to Color.White.copy(alpha = 0.04f),
                        1f to Color.Transparent,
                        start = Offset(startX - 120f, 0f),
                        end = Offset(startX + 120f, size.height)
                    )
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.width(12.dp))
            }

            Text(
                text = if (isLoading) "Sedang masuk..." else text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 15.sp,
                    letterSpacing = 1.sp
                ),
                color = TextPrimary
            )
        }
    }
}
