package com.playverse.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.playverse.app.R
import com.playverse.app.ui.theme.PillShape
import com.playverse.app.ui.theme.PlayVerseTheme
import java.util.Locale

/**
 * Small pill in the Home "Most popular" rows.
 *
 * Uses `surfaceElevated` so it recedes against the brighter primary CTAs on
 * Detail — the visual story is "browse" vs. "commit". Price is rendered bold,
 * the "Buy now" sub-label as a muted span on the same line, for a single
 * compact target. Press-scale gives tactile feedback without ripple.
 */
@Composable
fun PriceTag(
    price: Double,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val priceLabel = String.format(Locale.US, "%.2f", price)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .background(PlayVerseTheme.colors.surfaceElevated, PillShape)
            .pressableScale(pressedScale = 0.96f, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                )) {
                    append("$")
                    append(priceLabel)
                }
                withStyle(SpanStyle(color = PlayVerseTheme.colors.textMuted)) {
                    append("   ")
                    append(stringResource(R.string.buy_now_short))
                }
            },
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0714)
@Composable
private fun PriceTagPreview() {
    PlayVerseTheme { PriceTag(price = 19.99, onClick = {}) }
}
