package com.v2ray.ang.ui.mobile.compose

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.v2ray.ang.AppConfig
import com.v2ray.ang.handler.AppNotificationManager
import com.v2ray.ang.handler.MmkvManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// ---------------------------------------------------------------------------------------
// V2rayNG flagship dark palette: deep obsidian/midnight surfaces with cyan/indigo accents
// and an emerald "connected" state. This is the app's brand identity now, so it replaces
// Material You dynamic color rather than sitting alongside it (see ThemeManager below) —
// a wallpaper-derived palette would otherwise wash out the deliberate obsidian/neon look.
// ---------------------------------------------------------------------------------------

private val ObsidianBackground = Color(0xFF070B14)
private val SlateSurface = Color(0xFF101726)
private val SlateSurfaceElevated = Color(0xFF151D30)
private val SlateSurfaceHigh = Color(0xFF1B2538)
private val SlateSurfaceHighest = Color(0xFF212C42)
private val HairlineBorder = Color(0x14FFFFFF) // rgba(255,255,255,0.08)

private val ElectricCyan = Color(0xFF00E5FF)
private val ElectricIndigo = Color(0xFF6366F1)
private val EmeraldConnected = Color(0xFF10B981)
private val OnDarkPrimary = Color(0xFF00141A)
private val OnDarkSecondary = Color(0xFF13123B)

private val DarkColor = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = OnDarkPrimary,
    primaryContainer = Color(0xFF00424D),
    onPrimaryContainer = Color(0xFFB8F5FF),
    secondary = ElectricIndigo,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF2E2D7A),
    onSecondaryContainer = Color(0xFFE0E0FF),
    tertiary = EmeraldConnected,
    onTertiary = Color(0xFF002B1C),
    tertiaryContainer = Color(0xFF065F3F),
    onTertiaryContainer = Color(0xFFA7F3D0),
    error = Color(0xFFFF5470),
    errorContainer = Color(0xFF5C0A1E),
    onError = Color(0xFF2B0008),
    onErrorContainer = Color(0xFFFFD9DE),
    background = ObsidianBackground,
    onBackground = Color(0xFFE7ECF7),
    surface = ObsidianBackground,
    onSurface = Color(0xFFE7ECF7),
    surfaceVariant = SlateSurface,
    onSurfaceVariant = Color(0xFFAAB4C8),
    outline = HairlineBorder,
    outlineVariant = Color(0x0AFFFFFF), // rgba(255,255,255,0.04)
    inverseSurface = Color(0xFFE7ECF7),
    inverseOnSurface = ObsidianBackground,
    inversePrimary = Color(0xFF006876),
    scrim = Color(0xFF000000),
    surfaceTint = ElectricCyan,
    surfaceContainerLowest = Color(0xFF02040A),
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateSurfaceElevated,
    surfaceContainerHigh = SlateSurfaceHigh,
    surfaceContainerHighest = SlateSurfaceHighest,
)

// Light mode keeps the same brand hues, lifted onto bright surfaces, for users who
// prefer a light system theme (resolved via resolveDarkTheme() below).
private val LightColor = lightColorScheme(
    primary = Color(0xFF007A8A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFBDF4FF),
    onPrimaryContainer = Color(0xFF002024),
    secondary = Color(0xFF4A48C4),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE3E1FF),
    onSecondaryContainer = Color(0xFF0E0B52),
    tertiary = Color(0xFF057A55),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFA7F3D0),
    onTertiaryContainer = Color(0xFF00210F),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    onError = Color(0xFFFFFFFF),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF1A1C1E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFE7EEF1),
    onSurfaceVariant = Color(0xFF454A4D),
    outline = Color(0xFF75797C),
    outlineVariant = Color(0xFFC5CBCE),
    inverseSurface = Color(0xFF2E3133),
    inverseOnSurface = Color(0xFFF0F1F3),
    inversePrimary = ElectricCyan,
    scrim = Color(0xFF000000),
    surfaceTint = Color(0xFF007A8A),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF5F8F9),
    surfaceContainer = Color(0xFFEFF2F3),
    surfaceContainerHigh = Color(0xFFE9ECEE),
    surfaceContainerHighest = Color(0xFFE3E6E8),
)

// Semantic Colors (renamed usages across the app keep working: same identifiers, new hues)
val colorPing = EmeraldConnected // was green; now the brand "connected" emerald
val colorPingRed = Color(0xFFFF5470) // latency/error red, matches the new error hue
val colorConfigType = ElectricIndigo // protocol/type tag accent
val colorFabActive = EmeraldConnected // connect button, connected state
val colorFabInactiveLight = Color(0xFF9CA6B5)
val colorFabInactiveDark = Color(0xFF3A4458)
val dividerColorLight = Color(0xFFE3E6E8)
val dividerColorDark = HairlineBorder

/** 1dp hairline border color for glassmorphism cards, independent of theme (always subtle white). */
val glassBorderColor = HairlineBorder

object ThemeManager {
    private val _themeMode = MutableStateFlow(
        MmkvManager.decodeSettingsString(AppConfig.PREF_UI_MODE_NIGHT, "0") ?: "0"
    )
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    // Dynamic Color (Material You) is retained as a persisted setting so the Settings
    // screen toggle and MmkvManager key keep working, but the brand palette above is
    // always used for rendering (see AppTheme) — a wallpaper-derived scheme would
    // undercut the obsidian/cyan/emerald identity this redesign establishes.
    private val _dynamicColorEnabled = MutableStateFlow(
        MmkvManager.decodeSettingsBool(AppConfig.PREF_DYNAMIC_COLOR, true)
    )
    val dynamicColorEnabled: StateFlow<Boolean> = _dynamicColorEnabled.asStateFlow()

    fun setThemeMode(mode: String) {
        MmkvManager.encodeSettings(AppConfig.PREF_UI_MODE_NIGHT, mode)
        _themeMode.value = mode
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        MmkvManager.encodeSettings(AppConfig.PREF_DYNAMIC_COLOR, enabled)
        _dynamicColorEnabled.value = enabled
    }

    fun refresh() {
        _themeMode.value =
            MmkvManager.decodeSettingsString(AppConfig.PREF_UI_MODE_NIGHT, "0") ?: "0"
        _dynamicColorEnabled.value =
            MmkvManager.decodeSettingsBool(AppConfig.PREF_DYNAMIC_COLOR, true)
    }
}

@Composable
fun resolveDarkTheme(): Boolean {
    val mode by ThemeManager.themeMode.collectAsState()
    return when (mode) {
        "1" -> false
        "2" -> true
        else -> isSystemInDarkTheme()
    }
}

val LocalDarkTheme = compositionLocalOf { false }

@Composable
fun AppTheme(
    darkTheme: Boolean = resolveDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColor else LightColor
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            val window = activity.window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalDarkTheme provides darkTheme,
        LocalAppNotification provides AppNotificationManager
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = v2rayNgTypography()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AppNotificationBridge()
                content()
            }
        }
    }
}
