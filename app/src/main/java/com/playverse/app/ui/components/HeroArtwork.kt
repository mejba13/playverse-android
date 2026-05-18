package com.playverse.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import com.playverse.app.ui.theme.PlayVerseTheme
import kotlin.math.abs
import kotlin.random.Random

/**
 * Hero image slot for the Detail screen.
 *
 * Renders a cinematic, brand-aware "poster backdrop" *underneath* the network
 * image at all times. The backdrop is a layered composition — angular brand
 * gradient, drifting radial halo, projector-light beams, film grain, ghosted
 * monogram of the title, vignette — chosen deterministically from [seed] so
 * each game has its own signature artwork.
 *
 * Why this layered approach: pollinations.ai (the source for `heroUrl`) often
 * needs 5–30s to generate a fresh image on first request. With a plain
 * `AsyncImage`, that window leaves the user staring at a blank rectangle or a
 * lonely placeholder glyph and reading the page as broken. The poster
 * backdrop fills that window with intentional, branded art, and stays put if
 * the request ultimately fails — there is no failure state, only a stylized
 * default.
 */
@Composable
fun HeroArtwork(
    imageUrl: String,
    title: String,
    seed: Int,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
) {
    val palette = remember(seed) { HeroPalettes[abs(seed) % HeroPalettes.size] }
    val monogram = remember(title) {
        title.firstOrNull { it.isLetterOrDigit() }?.uppercaseChar() ?: 'P'
    }
    val grainPoints = remember(seed) { generateGrainPoints(seed) }

    Box(modifier = modifier) {
        PosterBackdrop(
            palette     = palette,
            monogram    = monogram,
            grainPoints = grainPoints,
        )
        SubcomposeAsyncImage(
            model              = imageUrl,
            contentDescription = contentDescription,
            contentScale       = ContentScale.Crop,
            modifier           = Modifier.fillMaxSize(),
            loading = {},   // backdrop shows through
            error   = {},   // backdrop is the deliberate fallback
            success = { SubcomposeAsyncImageContent() },
        )
    }
}

// ── Backdrop composition ───────────────────────────────────────────────────

@Composable
private fun PosterBackdrop(
    palette: HeroPalette,
    monogram: Char,
    grainPoints: List<GrainPoint>,
) {
    // Slow drift on the radial halo so the poster never feels frozen. ~12s
    // round trip; the eye doesn't pick it up consciously but the surface
    // breathes.
    val transition = rememberInfiniteTransition(label = "hero-drift")
    val phase by transition.animateFloat(
        initialValue  = 0f,
        targetValue   = 1f,
        animationSpec = infiniteRepeatable(
            animation  = tween(12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hero-phase",
    )

    Box(modifier = Modifier
        .fillMaxSize()
        .background(palette.base)
    ) {
        // ─ Layer 1: angular brand gradient ──────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colorStops = arrayOf(
                            0.00f to palette.deep,
                            0.45f to palette.primary,
                            0.85f to palette.accent.copy(alpha = 0.45f),
                            1.00f to palette.base,
                        ),
                        start = Offset(0f, 0f),
                        end   = Offset(900f, 1800f),
                    )
                )
        )

        // ─ Layer 2: drifting radial halo (the "light source") ───────────
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width  * (0.62f + (phase - 0.5f) * 0.10f)
            val cy = size.height * (0.32f + (phase - 0.5f) * 0.06f)
            val radius = size.minDimension * 0.95f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.glow.copy(alpha = 0.55f),
                        palette.glow.copy(alpha = 0.10f),
                        Color.Transparent,
                    ),
                    center = Offset(cx, cy),
                    radius = radius,
                ),
                center = Offset(cx, cy),
                radius = radius,
            )
        }

        // ─ Layer 3: cinematic projector-light beams ────────────────────
        Canvas(modifier = Modifier.fillMaxSize()) {
            val beamCount = 6
            val gap = size.width / (beamCount - 1)
            for (i in 0 until beamCount) {
                val x = -size.width * 0.25f + gap * i
                drawLine(
                    color       = Color.White.copy(alpha = 0.022f),
                    start       = Offset(x, 0f),
                    end         = Offset(x + size.height * 0.45f, size.height),
                    strokeWidth = 90f,
                )
            }
        }

        // ─ Layer 4: ghosted monogram — the focal element ───────────────
        Text(
            text = monogram.toString(),
            style = TextStyle(
                fontWeight    = FontWeight.Black,
                fontSize      = 260.sp,
                letterSpacing = (-12).sp,
                color         = Color.White.copy(alpha = 0.085f),
            ),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 32.dp),
        )

        // ─ Layer 5: film grain ─────────────────────────────────────────
        Canvas(modifier = Modifier.fillMaxSize()) {
            grainPoints.forEach { p ->
                drawCircle(
                    color  = Color.White.copy(alpha = p.alpha),
                    radius = p.radius,
                    center = Offset(p.x * size.width, p.y * size.height),
                )
            }
        }

        // ─ Layer 6: vignette ───────────────────────────────────────────
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.55f),
                    ),
                    center = Offset(size.width / 2f, size.height * 0.42f),
                    radius = size.maxDimension * 0.85f,
                )
            )
        }
    }
}

// ── Data: palettes + grain ─────────────────────────────────────────────────

private data class HeroPalette(
    val deep:    Color,
    val primary: Color,
    val accent:  Color,
    val glow:    Color,
    val base:    Color,
)

/**
 * Six brand-cohesive palettes. Picked deterministically by `seed % size` so
 * the same game always renders the same artwork, but adjacent titles read
 * as distinct rather than a wall of identical violet rectangles.
 */
private val HeroPalettes: List<HeroPalette> = listOf(
    // Brand violet — the canonical PlayVerse mood.
    HeroPalette(
        deep    = Color(0xFF1A0F3D),
        primary = Color(0xFF6B2BC9),
        accent  = Color(0xFFE879F9),
        glow    = Color(0xFFC4B0FF),
        base    = Color(0xFF0A0714),
    ),
    // Cool cyan + indigo — sci-fi / space.
    HeroPalette(
        deep    = Color(0xFF0F1F4F),
        primary = Color(0xFF3B5AE8),
        accent  = Color(0xFF67E8F9),
        glow    = Color(0xFF7DD3FC),
        base    = Color(0xFF080816),
    ),
    // Crimson dusk — vampire / horror / dark fantasy.
    HeroPalette(
        deep    = Color(0xFF3A0F1F),
        primary = Color(0xFFB23556),
        accent  = Color(0xFFFFA94D),
        glow    = Color(0xFFF87171),
        base    = Color(0xFF0F0714),
    ),
    // Verdant — cozy / sim / nature.
    HeroPalette(
        deep    = Color(0xFF0F2D2A),
        primary = Color(0xFF1F8F7A),
        accent  = Color(0xFFA7F3D0),
        glow    = Color(0xFF6EE7B7),
        base    = Color(0xFF071411),
    ),
    // Amber gold — retro / pixel / racing.
    HeroPalette(
        deep    = Color(0xFF3D2410),
        primary = Color(0xFFB45309),
        accent  = Color(0xFFFBBF24),
        glow    = Color(0xFFFCD34D),
        base    = Color(0xFF14100A),
    ),
    // Magenta-violet — anime / JRPG / vibrant.
    HeroPalette(
        deep    = Color(0xFF2A0F40),
        primary = Color(0xFF9333EA),
        accent  = Color(0xFFE879F9),
        glow    = Color(0xFFF0ABFC),
        base    = Color(0xFF0E0718),
    ),
)

private data class GrainPoint(
    val x:      Float,
    val y:      Float,
    val radius: Float,
    val alpha:  Float,
)

private fun generateGrainPoints(seed: Int): List<GrainPoint> {
    // Stable Random so the grain pattern is identical between recompositions
    // for the same game — otherwise it would "shimmer" every frame.
    val rng = Random(seed * 31 + 7)
    return List(180) {
        GrainPoint(
            x      = rng.nextFloat(),
            y      = rng.nextFloat(),
            radius = rng.nextFloat() * 1.3f + 0.4f,
            alpha  = rng.nextFloat() * 0.05f + 0.015f,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0714, widthDp = 380, heightDp = 520)
@Composable
private fun HeroArtworkPreview() {
    PlayVerseTheme {
        HeroArtwork(
            imageUrl = "https://invalid.example/will-fail.png",
            title    = "Mystic Valley",
            seed     = 12345,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
