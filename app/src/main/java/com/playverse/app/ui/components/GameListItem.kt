package com.playverse.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.playverse.app.data.model.Game
import com.playverse.app.data.model.GameRating
import com.playverse.app.ui.theme.PlayVerseShapes
import com.playverse.app.ui.theme.PlayVerseTheme

/**
 * "Most popular" list row.
 *
 * Layout: 56dp rounded thumb · two-line title block (bold title + muted
 * subtitle inline-separated by a middle dot) over a price pill that taps
 * straight into Buy. The entire row is its own tap target via `pressableScale`
 * — no Material ripple, so the cover artwork stays clean.
 *
 * Min row height is 72dp which exceeds the 48dp accessibility target.
 */
@Composable
fun GameListItem(
    game: Game,
    onClick: () -> Unit,
    onBuyClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .pressableScale(pressedScale = 0.98f, onClick = onClick)
            .padding(vertical = 10.dp),
    ) {
        BrandedAsyncImage(
            model = game.coverUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(56.dp)
                .clip(PlayVerseShapes.small)
                .background(PlayVerseTheme.colors.surfaceElevated),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground)) {
                        append(game.title)
                    }
                    if (game.subtitle.isNotEmpty()) {
                        withStyle(SpanStyle(color = PlayVerseTheme.colors.textMuted)) {
                            append("  ·  ")
                            append(game.subtitle)
                        }
                    }
                },
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            PriceTag(price = game.price, onClick = onBuyClick)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0714, widthDp = 380)
@Composable
private fun GameListItemPreview() {
    PlayVerseTheme {
        GameListItem(
            game = Game(
                id = "p", title = "Dragon Quest Legend", subtitle = "RPG · Fantasy",
                price = 19.99,
                coverUrl = "https://picsum.photos/seed/preview/200/200",
                heroUrl = "",
                rating = GameRating.TEEN, ratingDescriptor = "Mild Violence",
                description = "",
            ),
            onClick = {}, onBuyClick = {},
            modifier = Modifier.padding(20.dp),
        )
    }
}

