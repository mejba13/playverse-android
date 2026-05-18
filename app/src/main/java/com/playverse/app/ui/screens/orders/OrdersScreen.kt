package com.playverse.app.ui.screens.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.playverse.app.ui.components.BrandedAsyncImage
import com.playverse.app.R
import com.playverse.app.data.model.Order
import com.playverse.app.data.model.OrderStatus
import com.playverse.app.ui.theme.PillShape
import com.playverse.app.ui.theme.PlayVerseShapes
import com.playverse.app.ui.theme.PlayVerseTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Full purchase history. Each row summarizes one order — receipt id, placed
 * date, status pill (Completed / Refunded / Processing), item count + total,
 * and a strip of cover thumbnails. Tapping a row could later open an order
 * detail screen; for now the row is tappable but no-ops.
 */
@Composable
fun OrdersScreen(
    onBack: () -> Unit,
    contentBottomPadding: PaddingValues = PaddingValues(0.dp),
    viewModel: OrdersViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    val dateFormat = remember { SimpleDateFormat("d MMM yyyy", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        OrdersHeader(onBack = onBack)

        if (state.orders.isEmpty()) {
            EmptyOrders(modifier = Modifier
                .weight(1f)
                .padding(contentBottomPadding))
            return@Column
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp, end = 20.dp, top = 4.dp,
                bottom = 24.dp + contentBottomPadding.calculateBottomPadding(),
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items = state.orders, key = { it.id }) { order ->
                OrderRow(order = order, formattedDate = dateFormat.format(Date(order.placedAtMs)))
            }
        }
    }
}

@Composable
private fun OrdersHeader(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
        Spacer(Modifier.size(4.dp))
        Text(
            text = stringResource(R.string.orders_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun OrderRow(order: Order, formattedDate: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(PlayVerseShapes.medium)
            .background(PlayVerseTheme.colors.surfaceElevated)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = order.id,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.size(2.dp))
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.labelMedium,
                    color = PlayVerseTheme.colors.textMuted,
                )
            }
            StatusPill(status = order.status)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            CoverStrip(covers = order.lines.map { it.coverUrl })
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(R.string.orders_lines_format, order.lines.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = PlayVerseTheme.colors.textMuted,
                )
                Spacer(Modifier.size(2.dp))
                Text(
                    text = String.format(Locale.US, "$%.2f", order.total),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
    }
}

@Composable
private fun CoverStrip(covers: List<String>) {
    Row(horizontalArrangement = Arrangement.spacedBy(-10.dp)) {
        covers.take(3).forEach { url ->
            BrandedAsyncImage(
                model = url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(PlayVerseTheme.colors.surfaceHigh),
            )
        }
        if (covers.size > 3) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(PlayVerseTheme.colors.surfaceHigh),
            ) {
                Text(
                    text = "+${covers.size - 3}",
                    style = MaterialTheme.typography.labelSmall,
                    color = PlayVerseTheme.colors.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun StatusPill(status: OrderStatus) {
    val (label, fg, bg) = when (status) {
        OrderStatus.Completed -> Triple(
            stringResource(R.string.orders_status_completed),
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
        )
        OrderStatus.Refunded -> Triple(
            stringResource(R.string.orders_status_refunded),
            PlayVerseTheme.colors.accentRed,
            PlayVerseTheme.colors.accentRed.copy(alpha = 0.16f),
        )
        OrderStatus.Processing -> Triple(
            stringResource(R.string.orders_status_processing),
            PlayVerseTheme.colors.accentAmber,
            PlayVerseTheme.colors.accentAmber.copy(alpha = 0.16f),
        )
    }
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = fg,
        modifier = Modifier
            .clip(PillShape)
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
private fun EmptyOrders(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(PlayVerseTheme.colors.surfaceElevated),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Receipt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp),
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.orders_empty_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.orders_empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = PlayVerseTheme.colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0714, widthDp = 380, heightDp = 800)
@Composable
private fun OrdersScreenPreview() {
    PlayVerseTheme { OrdersScreen(onBack = {}) }
}
