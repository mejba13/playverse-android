package com.playverse.app.ui.screens.checkout

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.playverse.app.ui.components.BrandedAsyncImage
import com.playverse.app.R
import com.playverse.app.data.model.PaymentMethod
import com.playverse.app.ui.screens.cart.CartRow
import com.playverse.app.ui.theme.PillShape
import com.playverse.app.ui.theme.PlayVerseShapes
import com.playverse.app.ui.theme.PlayVerseTheme
import java.util.Locale

/**
 * Checkout screen — payment-method picker + order summary + place-order CTA.
 * On success the caller's [onConfirmed] receives the new order id and is
 * responsible for navigating to the confirmation page.
 */
@Composable
fun CheckoutScreen(
    onBack: () -> Unit,
    onConfirmed: (orderId: String) -> Unit,
    contentBottomPadding: PaddingValues = PaddingValues(0.dp),
    viewModel: CheckoutViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        CheckoutHeader(onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Section(title = stringResource(R.string.checkout_section_payment)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PaymentMethod.entries.forEach { method ->
                        PaymentRow(
                            method = method,
                            selected = state.selectedMethod == method,
                            onClick = { viewModel.selectMethod(method) },
                        )
                    }
                }
            }

            Section(title = stringResource(R.string.checkout_section_summary)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(PlayVerseShapes.medium)
                        .background(PlayVerseTheme.colors.surfaceElevated)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    state.rows.forEach { row -> CheckoutLine(row) }
                    Spacer(Modifier.height(2.dp))
                    TotalsRow(label = stringResource(R.string.cart_subtotal),
                        value = String.format(Locale.US, "$%.2f", state.subtotal))
                    TotalsRow(label = stringResource(R.string.cart_taxes),
                        value = stringResource(R.string.cart_taxes_value), muted = true)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.cart_total),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = String.format(Locale.US, "$%.2f", state.subtotal),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
        }

        PlaceOrderBar(
            total = state.subtotal,
            isPlacing = state.isPlacing,
            onPlace = { viewModel.placeOrder(onConfirmed) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .padding(contentBottomPadding),
        )
    }
}

@Composable
private fun CheckoutHeader(onBack: () -> Unit) {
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
            text = stringResource(R.string.checkout_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        content()
    }
}

@Composable
private fun PaymentRow(
    method: PaymentMethod,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val icon: ImageVector = when (method) {
        PaymentMethod.Card        -> Icons.Outlined.CreditCard
        PaymentMethod.PayPal      -> Icons.Outlined.AccountBalanceWallet
        PaymentMethod.StoreCredit -> Icons.Outlined.Wallet
    }
    val border = if (selected) MaterialTheme.colorScheme.primary
                 else PlayVerseTheme.colors.divider
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(PlayVerseShapes.medium)
            .background(PlayVerseTheme.colors.surfaceElevated)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(PlayVerseTheme.colors.surfaceHigh),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
        ) {
            Text(
                text = method.label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.size(2.dp))
            Text(
                text = method.masked,
                style = MaterialTheme.typography.bodyMedium,
                color = PlayVerseTheme.colors.textMuted,
            )
        }
        Icon(
            imageVector = if (selected) Icons.Filled.CheckCircle
                          else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (selected) MaterialTheme.colorScheme.primary else border,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun CheckoutLine(row: CartRow) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        BrandedAsyncImage(
            model = row.game.coverUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(44.dp)
                .clip(PlayVerseShapes.small)
                .background(PlayVerseTheme.colors.surfaceHigh),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
        ) {
            Text(
                text = row.game.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = row.game.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = PlayVerseTheme.colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = String.format(Locale.US, "$%.2f", row.line.priceAtAdd),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun TotalsRow(label: String, value: String, muted: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (muted) PlayVerseTheme.colors.textMuted
                    else PlayVerseTheme.colors.textSecondary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = if (muted) PlayVerseTheme.colors.textMuted
                    else MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun PlaceOrderBar(
    total: Double,
    isPlacing: Boolean,
    onPlace: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onPlace,
        shape = PillShape,
        enabled = !isPlacing && total > 0,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor   = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = PlayVerseTheme.colors.surfaceHigh,
        ),
        modifier = modifier.height(56.dp),
    ) {
        if (isPlacing) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.size(10.dp))
            Text(
                text = stringResource(R.string.checkout_processing),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            )
        } else {
            Text(
                text = "${stringResource(R.string.checkout_place_order)}   ·   " +
                       String.format(Locale.US, "$%.2f", total),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0714, widthDp = 380, heightDp = 800)
@Composable
private fun CheckoutScreenPreview() {
    PlayVerseTheme { CheckoutScreen(onBack = {}, onConfirmed = {}) }
}
