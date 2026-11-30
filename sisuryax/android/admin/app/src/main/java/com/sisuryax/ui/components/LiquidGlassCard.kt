package com.sisuryax.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Premium Frosted Liquid Glass Card with High Text Legibility.
 * Combines:
 * - Smoky translucent diffuser base for maximum text contrast
 * - Bright frosted glass gradient sheen (iOS 27 glassmorphism)
 * - Sharp multi-stop specular white highlight rim
 * - Internal top curvature reflection sheen
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(32.dp),
    borderWidth: Dp = 1.2.dp,
    showInternalSheen: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val specularBorder = Brush.linearGradient(
        0.0f to Color.White.copy(alpha = 0.85f),
        0.35f to Color.White.copy(alpha = 0.45f),
        0.75f to Color.White.copy(alpha = 0.20f),
        1.0f to Color.White.copy(alpha = 0.45f),
        start = Offset(0f, 0f),
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
    )

    // Dual-layer smoky frosted glass: deep smoky base + bright frosted white sheen
    val frostedGlassBrush = Brush.verticalGradient(
        0.0f to Color(0x60121622),
        0.4f to Color(0x55141926),
        1.0f to Color(0x6A0E121C)
    )

    Box(
        modifier = modifier
            .clip(shape)
            // Smoky frosted base for contrast
            .background(frostedGlassBrush, shape)
            // Frosted white glass glaze
            .background(Color(0x2BFFFFFF), shape)
            .border(borderWidth, specularBorder, shape)
            .drawWithContent {
                if (showInternalSheen) {
                    // Refractive curved specular sheen across upper portion (drawn under content)
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to Color(0x38FFFFFF),
                            0.35f to Color(0x10FFFFFF),
                            1f to Color.Transparent,
                            startY = 0f,
                            endY = size.height * 0.45f
                        )
                    )
                }
                drawContent()
            },
        content = content
    )
}
