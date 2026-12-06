package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.v2ray.ang.R
import com.v2ray.ang.ui.mobile.compose.glassBorderColor

private val BAR_MAX_WIDTH = 480.dp

/**
 * The four primary destinations surfaced as bottom-nav tabs. Everything else that used to live
 * in [MainDrawerContent] (Promotion, Logcat, Check Update, Backup/Restore, About, User Assets,
 * Per-App Proxy) is reachable from the Settings tab's own screen, which keeps a link to each —
 * see [MainDestination] for the full destination list and how MainActivity still opens each one
 * as its own Activity.
 */
internal enum class BottomNavTab(
    val destination: MainDestination?,
    val iconRes: Int,
    val labelRes: Int
) {
    Home(destination = null, iconRes = R.drawable.ic_home_24dp, labelRes = R.string.title_server),
    Servers(destination = null, iconRes = R.drawable.ic_subscriptions_24dp, labelRes = R.string.title_sub_setting),
    Routing(destination = MainDestination.Routing, iconRes = R.drawable.ic_routing_24dp, labelRes = R.string.routing_settings_title),
    Settings(destination = MainDestination.Settings, iconRes = R.drawable.ic_settings_24dp, labelRes = R.string.title_settings)
}

/**
 * Floating glass pill bottom navigation bar, replacing the hamburger drawer as the app's primary
 * navigation. Home and Servers are in-screen tabs handled by [onSelectTab] (both already render
 * inside MainScreen's Scaffold body); Routing and Settings open their existing Activities via
 * [onNavigate], exactly like the old drawer items did — so MainActivity.navigateTo and its
 * Intent-launch/restart-service logic are reused unchanged.
 */
@Composable
internal fun FloatingBottomNav(
    selectedTab: BottomNavTab,
    onSelectTab: (BottomNavTab) -> Unit,
    onNavigate: (MainDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .widthIn(max = BAR_MAX_WIDTH)
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, glassBorderColor),
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BottomNavTab.entries.forEach { tab ->
                    BottomNavItem(
                        tab = tab,
                        selected = tab == selectedTab,
                        onClick = {
                            val destination = tab.destination
                            if (destination != null) {
                                onNavigate(destination)
                            } else {
                                onSelectTab(tab)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    tab: BottomNavTab,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(tab.labelRes)
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) colors.primary.copy(alpha = 0.14f) else androidx.compose.ui.graphics.Color.Transparent)
            .clickable(onClick = onClick)
            .semantics {
                this.role = Role.Tab
                this.selected = selected
                contentDescription = label
            }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(tab.iconRes),
            contentDescription = null,
            tint = if (selected) colors.primary else colors.onSurfaceVariant,
            modifier = Modifier.clip(CircleShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) colors.primary else colors.onSurfaceVariant,
            maxLines = 1
        )
    }
}
