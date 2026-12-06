package com.v2ray.ang.ui.mobile.compose

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A translucent "glass" card: a slightly-elevated dark surface tint with a crisp 1dp hairline
 * border ([glassBorderColor], rgba(255,255,255,0.08)) and rounded corners. Used across the Home
 * hero dashboard, server cards, and the floating bottom navigation to give the new design its
 * glassmorphism identity on top of Material 3's existing surface tones.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    fillWidth: Boolean = true,
    tonalElevationLevel: Dp = 1.dp,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = if (fillWidth) modifier.fillMaxWidth() else modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, glassBorderColor),
        tonalElevation = tonalElevationLevel,
        content = { content() }
    )
}
