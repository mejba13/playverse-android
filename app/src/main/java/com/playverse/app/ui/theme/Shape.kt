package com.playverse.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Shape scale tuned for the PlayVerse silhouette:
 *  - chips / badges → `extraSmall` (rounded but readable at 12sp)
 *  - cards / pills  → `medium` / `large` (the dominant card radius is 18dp,
 *    inspired by the mockup's pronounced cover corners)
 *  - hero artwork   → `extraLarge` (22dp matches the banner's softer feel)
 */
val PlayVerseShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small      = RoundedCornerShape(12.dp),
    medium     = RoundedCornerShape(18.dp),
    large      = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** Full-pill geometry — chips, primary CTAs, price tags. */
val PillShape = RoundedCornerShape(percent = 50)
