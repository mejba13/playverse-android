package com.playverse.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.playverse.app.data.model.Review
import com.playverse.app.data.model.ReviewSummary
import com.playverse.app.ui.theme.PillShape
import com.playverse.app.ui.theme.PlayVerseShapes
import com.playverse.app.ui.theme.PlayVerseTheme

/**
 * Reviews summary card — left column shows the big aggregate score and a
 * five-star row at the matching width; right column is the distribution
 * histogram (5★ → 1★ bars). The bars use brand primary so they read as a
 * design signature rather than a generic gray.
 */
@Composable
fun ReviewSummaryCard(
    summary: ReviewSummary,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(PlayVerseShapes.medium)
            .background(PlayVerseTheme.colors.surfaceElevated)
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        ScoreColumn(summary)
        Spacer(Modifier.size(20.dp))
        DistributionColumn(summary, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ScoreColumn(summary: ReviewSummary) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                )) {
                    append(String.format(java.util.Locale.US, "%.1f", summary.average))
                }
                withStyle(SpanStyle(
                    fontWeight = FontWeight.Medium,
                    color = PlayVerseTheme.colors.textMuted,
                )) {
                    append(" / 5")
                }
            },
            style = MaterialTheme.typography.displaySmall,
        )
        Spacer(Modifier.size(4.dp))
        StarRow(rating = summary.average.toFloat(), size = 14)
        Spacer(Modifier.size(6.dp))
        Text(
            text = if (summary.total == 1) "1 review"
                   else "${summary.total} reviews",
            style = MaterialTheme.typography.labelMedium,
            color = PlayVerseTheme.colors.textMuted,
        )
    }
}

@Composable
private fun DistributionColumn(summary: ReviewSummary, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        (5 downTo 1).forEach { star ->
            DistributionRow(star = star, ratio = summary.bucketRatio(star))
        }
    }
}

@Composable
private fun DistributionRow(star: Int, ratio: Float) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "$star",
            style = MaterialTheme.typography.labelMedium,
            color = PlayVerseTheme.colors.textMuted,
            modifier = Modifier.size(width = 12.dp, height = 14.dp),
        )
        Spacer(Modifier.size(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(PillShape)
                .background(PlayVerseTheme.colors.surfaceHigh),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio.coerceIn(0f, 1f))
                    .height(6.dp)
                    .clip(PillShape)
                    .background(PlayVerseTheme.brushes.brandPrimary),
            )
        }
    }
}

/**
 * Five filled/unfilled stars rendered to the target [rating] (e.g. 4.3 →
 * four filled, one unfilled — rounded down). Kept compact via [size] in dp.
 */
@Composable
fun StarRow(rating: Float, modifier: Modifier = Modifier, size: Int = 14) {
    Row(modifier = modifier) {
        val filled = rating.toInt().coerceIn(0, 5)
        repeat(5) { index ->
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = if (index < filled) MaterialTheme.colorScheme.primary
                       else PlayVerseTheme.colors.surfaceHigh,
                modifier = Modifier.size(size.dp),
            )
        }
    }
}

/**
 * One review card: avatar + author/timestamp/stars header, then title and
 * body, then a "helpful" affordance with the vote count.
 */
@Composable
fun ReviewCard(
    review: Review,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(PlayVerseShapes.medium)
            .background(PlayVerseTheme.colors.surfaceElevated)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BrandedAsyncImage(
                model = review.avatarUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(PlayVerseTheme.colors.surfaceHigh),
            )
            Spacer(Modifier.size(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = review.author,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.size(2.dp))
                Text(
                    text = relativePosted(review.postedDaysAgo),
                    style = MaterialTheme.typography.labelMedium,
                    color = PlayVerseTheme.colors.textMuted,
                )
            }
            StarRow(rating = review.rating.toFloat(), size = 12)
        }
        Text(
            text = review.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = review.body,
            style = MaterialTheme.typography.bodyMedium,
            color = PlayVerseTheme.colors.textSecondary,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.ThumbUp,
                contentDescription = null,
                tint = PlayVerseTheme.colors.textMuted,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.size(6.dp))
            Text(
                text = "${review.helpfulVotes} found this helpful",
                style = MaterialTheme.typography.labelMedium,
                color = PlayVerseTheme.colors.textMuted,
            )
        }
    }
}

private fun relativePosted(daysAgo: Int): String = when {
    daysAgo <= 0  -> "Today"
    daysAgo == 1  -> "Yesterday"
    daysAgo < 7   -> "$daysAgo days ago"
    daysAgo < 30  -> "${daysAgo / 7} ${if (daysAgo / 7 == 1) "week" else "weeks"} ago"
    daysAgo < 365 -> "${daysAgo / 30} ${if (daysAgo / 30 == 1) "month" else "months"} ago"
    else          -> "${daysAgo / 365} ${if (daysAgo / 365 == 1) "year" else "years"} ago"
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0714, widthDp = 360)
@Composable
private fun ReviewSummaryCardPreview() {
    PlayVerseTheme {
        ReviewSummaryCard(
            summary = ReviewSummary(
                average = 4.3,
                total = 187,
                distribution = mapOf(5 to 102, 4 to 51, 3 to 22, 2 to 8, 1 to 4),
            ),
            modifier = Modifier.padding(20.dp),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0714, widthDp = 360)
@Composable
private fun ReviewCardPreview() {
    PlayVerseTheme {
        ReviewCard(
            review = Review(
                id = "p", author = "Mira",
                avatarUrl = "https://picsum.photos/seed/p/100/100",
                rating = 5, title = "A modern fantasy classic",
                body = "The combat is electric and the lore weaves through every dungeon. " +
                    "I've already started a second playthrough.",
                helpfulVotes = 312, postedDaysAgo = 4,
            ),
            modifier = Modifier.padding(20.dp),
        )
    }
}
