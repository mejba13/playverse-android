package com.playverse.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * PlayVerse palette — the single source of truth for brand color values.
 *
 * Do not reference hex literals elsewhere; route through MaterialTheme.colorScheme
 * for Material roles or [PlayVerseTheme.colors] / [PlayVerseTheme.brushes] for
 * brand-only tokens.
 */
internal object PlayVersePalette {
    // Base canvas — deeper than the mockup's flat dark to give artwork its glow.
    val Background       = Color(0xFF0A0714)
    val Surface          = Color(0xFF14102A)
    val SurfaceElevated  = Color(0xFF1E1839)
    val SurfaceHigh      = Color(0xFF2A2350)

    // Brand spine.
    val Primary          = Color(0xFFA78BFA)
    val PrimaryBright    = Color(0xFFC4B0FF)
    val PrimaryDeep      = Color(0xFF7C3AED)
    val PrimaryPressed   = Color(0xFF8B5CF6)

    // Accents for gradients and glow halos.
    val Magenta          = Color(0xFFE879F9)
    val Cyan             = Color(0xFF67E8F9)
    val AccentRed        = Color(0xFFF87171)
    val AccentAmber      = Color(0xFFFBBF24)

    // Text scale — cool-tinted neutrals over the violet base.
    val TextPrimary      = Color(0xFFFFFFFF)
    val TextSecondary    = Color(0xFFB6B3CF)
    val TextMuted        = Color(0xFF7A7795)

    val Divider          = Color(0xFF272042)
    val DividerStrong    = Color(0xFF362E58)

    val Scrim            = Color(0xCC000000)
}
