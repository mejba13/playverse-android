package com.playverse.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.playverse.app.data.model.Game
import com.playverse.app.data.model.GameRating
import com.playverse.app.ui.theme.PlayVerseShapes
import com.playverse.app.ui.theme.PlayVerseTheme
import java.util.Locale

/**
 * Square cover card for Store horizontal rows. Optional bottom-strip badge
 * ("Free trial", "Pre-order now") rides over a gradient scrim so the cover
 * art stays visible. Title + optional price render below the cover.
 *
 * Default `cardWidth` of 156dp produces ~2.4 visible cards on a 380dp screen
 * so the next card peeks. The whole card scales on press without ripple.
 */
@Composable
fun GameCard(
    game: Game,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
    showPrice: Boolean = false,
    cardWidth: Dp = 156.dp,
) {
    Column(
        modifier = modifier
            .width(cardWidth)
            .pressableScale(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(PlayVerseShapes.medium)
                .background(PlayVerseTheme.colors.surfaceElevated),
        ) {
            BrandedAsyncImage(
                model = game.coverUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            if (badge != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(34.dp)
                        .background(PlayVerseTheme.brushes.cardBadgeScrim),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = game.title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (showPrice) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = String.format(Locale.US, "$%.2f", game.price),
                style = MaterialTheme.typography.bodyMedium,
                color = PlayVerseTheme.colors.textSecondary,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0714, widthDp = 200)
@Composable
private fun GameCardPreview() {
    PlayVerseTheme {
        GameCard(
            game = Game(
                id = "preview", title = "Cyber Ninja Reboot", subtitle = "Action Stealth",
                price = 29.99,
                coverUrl = "https://picsum.photos/seed/preview-card/300/300",
                heroUrl = "", rating = GameRating.MATURE, ratingDescriptor = "Violence",
                description = "",
            ),
            onClick = {},
            badge = "Free trial",
            showPrice = false,
            modifier = Modifier.padding(8.dp),
        )
    }
}
