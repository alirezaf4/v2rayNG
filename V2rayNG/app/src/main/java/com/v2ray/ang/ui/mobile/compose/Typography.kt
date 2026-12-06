package com.v2ray.ang.ui.mobile.compose

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.v2ray.ang.R

/**
 * App-wide display face: Vazirmatn across all weights used by Material 3's default type
 * scale. Vazirmatn ships a full Latin glyph set itself, so the same family renders both
 * English/numerals and Persian/Arabic text without a fallback chain — avoiding the
 * mixed-metrics look of pairing two unrelated faces for LTR vs. RTL runs.
 */
val V2rayNgFontFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
)

/**
 * Material 3's default type scale (sizes, line heights, letter spacing) is kept as-is —
 * only the font family is swapped to [V2rayNgFontFamily] on every style. This keeps the
 * redesign's new layouts (which were sized against the default scale) correct, while
 * replacing every piece of rendered text, English and Persian alike, with the new face.
 */
@Composable
fun v2rayNgTypography(): Typography {
    val base = Typography()
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = V2rayNgFontFamily),
        displayMedium = base.displayMedium.copy(fontFamily = V2rayNgFontFamily),
        displaySmall = base.displaySmall.copy(fontFamily = V2rayNgFontFamily),
        headlineLarge = base.headlineLarge.copy(fontFamily = V2rayNgFontFamily),
        headlineMedium = base.headlineMedium.copy(fontFamily = V2rayNgFontFamily),
        headlineSmall = base.headlineSmall.copy(fontFamily = V2rayNgFontFamily),
        titleLarge = base.titleLarge.copy(fontFamily = V2rayNgFontFamily),
        titleMedium = base.titleMedium.copy(fontFamily = V2rayNgFontFamily),
        titleSmall = base.titleSmall.copy(fontFamily = V2rayNgFontFamily),
        bodyLarge = base.bodyLarge.copy(fontFamily = V2rayNgFontFamily),
        bodyMedium = base.bodyMedium.copy(fontFamily = V2rayNgFontFamily),
        bodySmall = base.bodySmall.copy(fontFamily = V2rayNgFontFamily),
        labelLarge = base.labelLarge.copy(fontFamily = V2rayNgFontFamily),
        labelMedium = base.labelMedium.copy(fontFamily = V2rayNgFontFamily),
        labelSmall = base.labelSmall.copy(fontFamily = V2rayNgFontFamily),
    )
}
