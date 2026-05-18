package com.playverse.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.playverse.app.R
import com.playverse.app.ui.theme.PlayVerseTheme

/**
 * Section title with an optional trailing "See all" affordance.
 *
 * Used by Home ("Most popular") and Store ("Brand new adventures", etc.).
 * The trailing label is muted/secondary in the mockup; only the tap is
 * interactive, the title itself is not clickable. A subtle chevron icon
 * provides the visual hint of forward navigation.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    onSeeAllClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        if (onSeeAllClick != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable(onClick = onSeeAllClick)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
            ) {
                Text(
                    text = stringResource(R.string.see_all),
                    style = MaterialTheme.typography.labelLarge,
                    color = PlayVerseTheme.colors.textSecondary,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = null,
                    tint = PlayVerseTheme.colors.textSecondary,
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .size(14.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0714, widthDp = 360)
@Composable
private fun SectionHeaderPreview() {
    PlayVerseTheme {
        SectionHeader(title = "Most popular", onSeeAllClick = {})
    }
}
