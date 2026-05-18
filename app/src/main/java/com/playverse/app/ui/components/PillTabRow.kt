package com.playverse.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.playverse.app.ui.theme.PillShape
import com.playverse.app.ui.theme.PlayVerseTheme

/**
 * Single-select horizontal pill row keyed by index. Visually identical to
 * [FilterChipRow] but works on `List<String>` so callers don't need to mint
 * a Category model just to render tabs (Store, Library, etc.).
 */
@Composable
fun PillTabRow(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp),
) {
    LazyRow(
        modifier = modifier,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        itemsIndexed(labels) { index, label ->
            PillTab(
                label = label,
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
            )
        }
    }
}

@Composable
private fun PillTab(label: String, selected: Boolean, onClick: () -> Unit) {
    val spec = spring<Color>(dampingRatio = Spring.DampingRatioNoBouncy)

    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary
                      else PlayVerseTheme.colors.surfaceElevated.copy(alpha = 0.55f),
        animationSpec = spec, label = "tab-bg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary
                      else MaterialTheme.colorScheme.onBackground,
        animationSpec = spec, label = "tab-fg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) Color.Transparent else PlayVerseTheme.colors.divider,
        animationSpec = spec, label = "tab-border",
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(bg, PillShape)
            .border(BorderStroke(1.dp, borderColor), PillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
    ) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = fg)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0714, widthDp = 380)
@Composable
private fun PillTabRowPreview() {
    PlayVerseTheme {
        PillTabRow(
            labels = listOf("Latest", "Curated collections", "Exclusive offers"),
            selectedIndex = 0,
            onSelect = {},
            modifier = Modifier.padding(vertical = 8.dp),
        )
    }
}
