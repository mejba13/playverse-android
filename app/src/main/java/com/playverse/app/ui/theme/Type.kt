package com.playverse.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * PlayVerse type system.
 *
 * Uses the platform default sans (Roboto Flex on modern Android), with tight
 * letter-spacing and ExtraBold display weights to deliver the modern-classic
 * editorial feel of the brand. Headline → label scale is roughly 30 → 11sp
 * over twelve roles, so any UI surface has a precise role to reach for.
 *
 * Avoid hard-coding TextStyle in screens — every text element should pick
 * from `MaterialTheme.typography.*` so the scale changes once and propagates.
 */
private val Display: FontFamily = FontFamily.Default
private val Body:    FontFamily = FontFamily.Default

private fun style(
    family: FontFamily,
    weight: FontWeight,
    size: Int,
    line: Int,
    tracking: Float = 0f,
) = TextStyle(
    fontFamily    = family,
    fontWeight    = weight,
    fontStyle     = FontStyle.Normal,
    fontSize      = size.sp,
    lineHeight    = line.sp,
    letterSpacing = tracking.sp,
)

val PlayVerseTypography = Typography(
    // Editorial hero — Home's "Find your perfect game".
    displayLarge   = style(Display, FontWeight.ExtraBold, size = 30, line = 36, tracking = -0.6f),
    displayMedium  = style(Display, FontWeight.ExtraBold, size = 26, line = 32, tracking = -0.5f),
    displaySmall   = style(Display, FontWeight.Bold,      size = 22, line = 28, tracking = -0.4f),

    // Detail-page game title, banner tagline.
    headlineLarge  = style(Display, FontWeight.ExtraBold, size = 26, line = 32, tracking = -0.4f),
    headlineMedium = style(Display, FontWeight.Bold,      size = 22, line = 28, tracking = -0.3f),
    headlineSmall  = style(Display, FontWeight.Bold,      size = 19, line = 24, tracking = -0.2f),

    // Section headers, list-item titles.
    titleLarge     = style(Display, FontWeight.Bold,      size = 18, line = 24, tracking = -0.2f),
    titleMedium    = style(Display, FontWeight.SemiBold,  size = 15, line = 20, tracking = -0.1f),
    titleSmall     = style(Display, FontWeight.SemiBold,  size = 13, line = 18, tracking = 0.0f),

    // Long-form body copy.
    bodyLarge      = style(Body, FontWeight.Normal,       size = 14, line = 22, tracking = 0.1f),
    bodyMedium     = style(Body, FontWeight.Normal,       size = 13, line = 20, tracking = 0.1f),
    bodySmall      = style(Body, FontWeight.Normal,       size = 12, line = 17, tracking = 0.15f),

    // Buttons, chips, badges, captions.
    labelLarge     = style(Body, FontWeight.SemiBold,     size = 14, line = 18, tracking = 0.0f),
    labelMedium    = style(Body, FontWeight.Medium,       size = 12, line = 16, tracking = 0.2f),
    labelSmall     = style(Body, FontWeight.Medium,       size = 11, line = 14, tracking = 0.6f),
)
