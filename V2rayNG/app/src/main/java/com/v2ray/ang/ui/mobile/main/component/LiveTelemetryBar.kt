package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.v2ray.ang.AppConfig
import com.v2ray.ang.R
import com.v2ray.ang.core.CoreServiceManager
import com.v2ray.ang.extension.toSpeedString
import com.v2ray.ang.ui.mobile.compose.GlassSurface
import com.v2ray.ang.ui.mobile.compose.colorPing
import kotlinx.coroutines.delay

private const val TRAFFIC_POLL_INTERVAL_MS = 2000L

/**
 * Live telemetry bar: download/upload speed, connection duration, and (when a real-delay probe
 * result is already in [MainUiState.status]) a ping badge.
 *
 * Download/Upload are wired to real traffic, not placeholders: [CoreServiceManager]
 * .queryAllOutboundTrafficStats() is polled on a fixed interval while the tunnel is running,
 * exactly the same call [com.v2ray.ang.handler.NotificationManager] already polls to drive the
 * speed notification — each call returns the byte delta since the previous call (see that
 * manager's own doc comment), so dividing by the poll interval gives bytes/sec directly, no
 * extra diffing needed here. Polling stops (and the bar reports zero) the moment the tunnel
 * disconnects, so no stale reading lingers after disconnect.
 */
@Composable
fun LiveTelemetryBar(
    isRunning: Boolean,
    pingLabel: String?,
    modifier: Modifier = Modifier
) {
    var downloadBytesPerSec by remember { mutableLongStateOf(0L) }
    var uploadBytesPerSec by remember { mutableLongStateOf(0L) }
    var connectedElapsedSeconds by remember { mutableLongStateOf(0L) }

    // Traffic polling: real data from the native core, reset to zero as soon as isRunning flips off.
    LaunchedEffect(isRunning) {
        if (!isRunning) {
            downloadBytesPerSec = 0L
            uploadBytesPerSec = 0L
            return@LaunchedEffect
        }
        while (true) {
            val stats = CoreServiceManager.queryAllOutboundTrafficStats()
            var uplinkBytes = 0L
            var downlinkBytes = 0L
            stats.forEach { stat ->
                if (stat.tag == AppConfig.TAG_BLOCKED) return@forEach
                when (stat.direction) {
                    AppConfig.UPLINK -> uplinkBytes += stat.value
                    AppConfig.DOWNLINK -> downlinkBytes += stat.value
                }
            }
            val intervalSeconds = TRAFFIC_POLL_INTERVAL_MS / 1000.0
            uploadBytesPerSec = (uplinkBytes / intervalSeconds).toLong()
            downloadBytesPerSec = (downlinkBytes / intervalSeconds).toLong()
            delay(TRAFFIC_POLL_INTERVAL_MS)
        }
    }

    // Local connection-duration timer: MainUiState carries no start-time field, so this is a
    // plain UI-side clock keyed on isRunning (the one real signal already in state).
    LaunchedEffect(isRunning) {
        if (!isRunning) {
            connectedElapsedSeconds = 0L
            return@LaunchedEffect
        }
        connectedElapsedSeconds = 0L
        while (true) {
            delay(1000L)
            connectedElapsedSeconds += 1
        }
    }

    GlassSurface(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TelemetryStat(
                iconRes = R.drawable.ic_cloud_download_24dp,
                label = stringResource(R.string.telemetry_download),
                value = downloadBytesPerSec.toSpeedString()
            )
            TelemetryStat(
                iconRes = R.drawable.ic_cloud_upload_24dp,
                label = stringResource(R.string.telemetry_upload),
                value = uploadBytesPerSec.toSpeedString()
            )
            TelemetryStat(
                iconRes = R.drawable.ic_stopwatch_24dp,
                label = stringResource(R.string.telemetry_duration),
                value = formatDuration(connectedElapsedSeconds)
            )
            if (pingLabel != null) {
                TelemetryStat(
                    iconRes = R.drawable.ic_flash_on_24dp,
                    label = stringResource(R.string.telemetry_ping),
                    value = pingLabel,
                    valueColor = colorPing
                )
            }
        }
    }
}

@Composable
private fun TelemetryStat(
    iconRes: Int,
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 2.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = valueColor
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun formatDuration(totalSeconds: Long): String {
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        "%02d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}
