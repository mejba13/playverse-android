package com.playverse.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Brand tokens that don't map cleanly onto Material 3's [androidx.compose.material3.ColorScheme]
 * (elevation tiers, muted text, divider strengths). Access via `PlayVerseTheme.colors`.
 */
data class PlayVerseColors(
    val surfaceElevated: Color,
    val surfaceHigh:     Color,
    val textSecondary:   Color,
    val textMuted:       Color,
    val divider:         Color,
    val dividerStrong:   Color,
    val accentRed:       Color,
    val accentAmber:     Color,
    val primaryBright:   Color,
    val primaryDeep:     Color,
    val primaryPressed:  Color,
    val magenta:         Color,
    val cyan:            Color,
    val scrim:           Color,
)

/**
 * Brand gradients — reach for these for hero artwork, banner scrims, and
 * elevated card sheens. Keeping them in the theme means a marketing color
 * change is a one-line edit.
 */
class PlayVerseBrushes(colors: PlayVerseColors) {
    /** Primary CTA: violet → deep violet, top-left to bottom-right. */
    val brandPrimary: Brush = Brush.linearGradient(
        colors = listOf(colors.primaryBright, colors.primaryDeep),
    )

    /** Marketing accent: violet → magenta, used for highlight halos. */
    val brandAccent: Brush = Brush.linearGradient(
        colors = listOf(colors.primaryBright, colors.magenta),
    )

    /** Top-edge tint for hero artwork, fades toward bg. */
    val heroTopScrim: Brush = Brush.verticalGradient(
        colors = listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent),
    )

    /** Bottom-edge scrim so titles read against bright artwork. */
    val heroBottomScrim: Brush = Brush.verticalGradient(
        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f)),
    )

    /** Cover-card bottom badge strip. */
    val cardBadgeScrim: Brush = Brush.verticalGradient(
        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f)),
    )
}

private val LocalPlayVerseColors  = staticCompositionLocalOf<PlayVerseColors>  {
    error("PlayVerseColors not provided — wrap content in PlayVerseTheme.")
}
private val LocalPlayVerseBrushes = staticCompositionLocalOf<PlayVerseBrushes> {
    error("PlayVerseBrushes not provided — wrap content in PlayVerseTheme.")
}

object PlayVerseTheme {
    val colors:  PlayVerseColors  @Composable get() = LocalPlayVerseColors.current
    val brushes: PlayVerseBrushes @Composable get() = LocalPlayVerseBrushes.current
}

private val DarkColors = darkColorScheme(
    primary           = PlayVersePalette.Primary,
    onPrimary         = PlayVersePalette.TextPrimary,
    primaryContainer  = PlayVersePalette.PrimaryDeep,
    onPrimaryContainer= PlayVersePalette.TextPrimary,
    secondary         = PlayVersePalette.PrimaryBright,
    onSecondary       = PlayVersePalette.TextPrimary,
    tertiary          = PlayVersePalette.Magenta,
    onTertiary        = PlayVersePalette.TextPrimary,
    background        = PlayVersePalette.Background,
    onBackground      = PlayVersePalette.TextPrimary,
    surface           = PlayVersePalette.Surface,
    onSurface         = PlayVersePalette.TextPrimary,
    surfaceVariant    = PlayVersePalette.SurfaceElevated,
    onSurfaceVariant  = PlayVersePalette.TextSecondary,
    surfaceContainer  = PlayVersePalette.SurfaceElevated,
    surfaceContainerHigh = PlayVersePalette.SurfaceHigh,
    outline           = PlayVersePalette.Divider,
    outlineVariant    = PlayVersePalette.DividerStrong,
    error             = PlayVersePalette.AccentRed,
    onError           = PlayVersePalette.TextPrimary,
    scrim             = PlayVersePalette.Scrim,
)

private val ExtendedColors = PlayVerseColors(
    surfaceElevated = PlayVersePalette.SurfaceElevated,
    surfaceHigh     = PlayVersePalette.SurfaceHigh,
    textSecondary   = PlayVersePalette.TextSecondary,
    textMuted       = PlayVersePalette.TextMuted,
    divider         = PlayVersePalette.Divider,
    dividerStrong   = PlayVersePalette.DividerStrong,
    accentRed       = PlayVersePalette.AccentRed,
    accentAmber     = PlayVersePalette.AccentAmber,
    primaryBright   = PlayVersePalette.PrimaryBright,
    primaryDeep     = PlayVersePalette.PrimaryDeep,
    primaryPressed  = PlayVersePalette.PrimaryPressed,
    magenta         = PlayVersePalette.Magenta,
    cyan            = PlayVersePalette.Cyan,
    scrim           = PlayVersePalette.Scrim,
)

private val ExtendedBrushes = PlayVerseBrushes(ExtendedColors)

/**
 * App theme. Always dark — system light mode is intentionally ignored to
 * preserve the brand. The status/nav bars are configured edge-to-edge in
 * [com.playverse.app.MainActivity]; this composable owns only the palette,
 * typography, and shape surface.
 */
@Composable
fun PlayVerseTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalPlayVerseColors  provides ExtendedColors,
        LocalPlayVerseBrushes provides ExtendedBrushes,
    ) {
        MaterialTheme(
            colorScheme = DarkColors,
            typography  = PlayVerseTypography,
            shapes      = PlayVerseShapes,
            content     = content,
        )
    }
}
