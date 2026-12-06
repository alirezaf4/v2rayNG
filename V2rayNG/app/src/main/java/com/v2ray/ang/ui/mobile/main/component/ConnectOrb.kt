package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.v2ray.ang.R
import com.v2ray.ang.ui.mobile.compose.colorFabActive
import com.v2ray.ang.ui.mobile.compose.colorFabInactiveDark
import com.v2ray.ang.ui.mobile.compose.colorFabInactiveLight

private val ORB_SIZE = 148.dp
private val ORB_GLOW_SIZE = 200.dp

/**
 * The Home hero's large connect/disconnect orb. Tapping it fires exactly the same
 * [com.v2ray.ang.ui.mobile.main.MainAction.ToggleService] action as the old small FAB in
 * MainBottomBar — this is a pure visual replacement, zero change to connect/disconnect logic.
 *
 * Three states, driven directly by the real [MainUiState]: disconnected (muted gray, no pulse),
 * connecting (amber, fast pulse, derived from [MainStatus.Testing]/[MainStatus.TestProgress]
 * while a connection attempt is in flight), connected (emerald, slow steady pulse).
 */
@Composable
fun ConnectOrb(
    isRunning: Boolean,
    isConnecting: Boolean,
    isDarkTheme: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val baseColor = when {
        isRunning -> colorFabActive
        isConnecting -> MaterialTheme.colorScheme.secondary
        isDarkTheme -> colorFabInactiveDark
        else -> colorFabInactiveLight
    }

    val pulseDurationMs = if (isConnecting) 900 else 2200
    val transition = rememberInfiniteTransition(label = "connectOrbPulse")
    val pulseScale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = pulseDurationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = pulseDurationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val statusLabel = stringResource(
        if (isRunning) R.string.acc_stop else R.string.acc_start
    )

    Box(
        modifier = modifier.size(ORB_GLOW_SIZE),
        contentAlignment = Alignment.Center
    ) {
        // Radial pulse ring: only animates while running or connecting, otherwise static/idle.
        if (isRunning || isConnecting) {
            Box(
                modifier = Modifier
                    .size(ORB_SIZE)
                    .scale(pulseScale)
                    .background(baseColor.copy(alpha = pulseAlpha), CircleShape)
            )
        }
        Box(
            modifier = Modifier
                .size(ORB_SIZE)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(baseColor, baseColor.copy(alpha = 0.75f)),
                        radius = ORB_SIZE.value * 1.1f
                    ),
                    shape = CircleShape
                )
                .clickable(onClick = onClick)
                .semantics { contentDescription = statusLabel },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = if (isRunning) painterResource(R.drawable.ic_stop_24dp)
                else painterResource(R.drawable.ic_play_24dp),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(56.dp)
            )
        }
    }
}
