package com.playverse.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.playverse.app.ui.theme.PlayVerseTheme

/**
 * Small dark pill — used as the "Hot Picks" overlay on the featured banner
 * and the "Free trial" / "Pre-order now" overlays on store cards.
 *
 * Default styling matches the mockup's translucent dark chip; override
 * `background` for variants like the bright purple price tag.
 */
@Composable
fun BadgeLabel(
    text: String,
    modifier: Modifier = Modifier,
    background: Color = Color.Black.copy(alpha = 0.55f),
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = contentColor,
        modifier = modifier
            .background(background, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0E0B1A)
@Composable
private fun BadgeLabelPreview() {
    PlayVerseTheme { BadgeLabel(text = "Hot Picks") }
}
