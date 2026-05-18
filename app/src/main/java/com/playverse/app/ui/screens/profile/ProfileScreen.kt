package com.playverse.app.ui.screens.profile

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Help
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.playverse.app.data.model.Game
import com.playverse.app.data.model.Order
import com.playverse.app.data.model.OrderStatus
import com.playverse.app.data.model.Subscription
import com.playverse.app.data.model.UserProfile
import com.playverse.app.ui.components.GameCard
import com.playverse.app.ui.components.SectionHeader
import com.playverse.app.ui.theme.PillShape
import com.playverse.app.ui.theme.PlayVerseShapes
import com.playverse.app.ui.theme.PlayVerseTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Customer dashboard.
 *
 * Sections (top → bottom): time-of-day greeting, identity card with XP,
 * stat tiles, active subscription card, Continue playing rail, recent orders
 * preview, Recommended for you, then the Account / Preferences / Support
 * settings groups and sign-out.
 *
 * Every section is sourced from a [ProfileViewModel] flow that aggregates the
 * repository — favorite a game on Detail and the wishlist count updates here
 * without re-entering the tab.
 */
@Composable
fun ProfileScreen(
    onGameClick: (Game) -> Unit = {},
    onOrdersClick: () -> Unit = {},
    contentBottomPadding: PaddingValues = PaddingValues(0.dp),
    viewModel: ProfileViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    val profile = state.profile ?: return
    val dateFormat = remember { SimpleDateFormat("d MMM yyyy", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = contentBottomPadding,
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        // ── Greeting ────────────────────────────────────────────────────
        item {
            Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp)) {
                Text(
                    text = greetingResource(),
                    style = MaterialTheme.typography.labelLarge,
                    color = PlayVerseTheme.colors.textMuted,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = profile.displayName,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
        item { Spacer(Modifier.height(20.dp)) }

        // ── Identity card ───────────────────────────────────────────────
        item { IdentityCard(profile) }
        item { Spacer(Modifier.height(20.dp)) }

        // ── Stats ───────────────────────────────────────────────────────
        item {
            StatsRow(
                owned = state.ownedCount,
                achievements = profile.achievements,
                hours = profile.hoursPlayed,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        item { Spacer(Modifier.height(28.dp)) }

        // ── Membership ──────────────────────────────────────────────────
        state.subscription?.let { sub ->
            item { DashboardSectionHeader(stringResource(R.string.dashboard_section_subscription)) }
            item { Spacer(Modifier.height(10.dp)) }
            item {
                SubscriptionCard(
                    sub = sub,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            item { Spacer(Modifier.height(28.dp)) }
        }

        // ── Continue playing ────────────────────────────────────────────
        if (state.continuePlaying.isNotEmpty()) {
            item { DashboardSectionHeader(stringResource(R.string.dashboard_section_continue)) }
            item { Spacer(Modifier.height(12.dp)) }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(items = state.continuePlaying, key = { "p-continue-${it.id}" }) { game ->
                        GameCard(
                            game = game,
                            onClick = { onGameClick(game) },
                            badge = stringResource(R.string.cta_play),
                            showPrice = false,
                            cardWidth = 132.dp,
                        )
                    }
                }
            }
            item { Spacer(Modifier.height(28.dp)) }
        }

        // ── Recent orders preview ───────────────────────────────────────
        if (state.recentOrders.isNotEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    SectionHeader(
                        title = stringResource(R.string.dashboard_section_recent_orders),
                        onSeeAllClick = onOrdersClick,
                    )
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
            state.recentOrders.forEach { order ->
                item {
                    OrderPreviewRow(
                        order = order,
                        formattedDate = dateFormat.format(Date(order.placedAtMs)),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                    )
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }

        // ── Recommended for you ─────────────────────────────────────────
        if (state.recommendations.isNotEmpty()) {
            item { DashboardSectionHeader(stringResource(R.string.dashboard_section_recommended)) }
            item { Spacer(Modifier.height(12.dp)) }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(items = state.recommendations, key = { "p-rec-${it.id}" }) { game ->
                        GameCard(
                            game = game,
                            onClick = { onGameClick(game) },
                            badge = null,
                            showPrice = true,
                            cardWidth = 148.dp,
                        )
                    }
                }
            }
            item { Spacer(Modifier.height(28.dp)) }
        }

        // ── Settings groups ─────────────────────────────────────────────
        item { SettingsGroupTitle(stringResource(R.string.profile_section_account)) }
        item { ProfileRow(Icons.Outlined.Receipt,       stringResource(R.string.profile_row_orders),
            onClick = onOrdersClick) }
        item { ProfileRow(Icons.Outlined.CreditCard,    stringResource(R.string.profile_row_payment)) }
        item { ProfileRow(Icons.Outlined.Subscriptions, stringResource(R.string.profile_row_subscriptions)) }
        item { Spacer(Modifier.height(20.dp)) }

        item { SettingsGroupTitle(stringResource(R.string.profile_section_preferences)) }
        item { ProfileRow(Icons.Outlined.Notifications, stringResource(R.string.profile_row_notifications)) }
        item { ProfileRow(Icons.Outlined.DarkMode,      stringResource(R.string.profile_row_appearance)) }
        item { ProfileRow(Icons.Outlined.Translate,     stringResource(R.string.profile_row_language)) }
        item { Spacer(Modifier.height(20.dp)) }

        item { SettingsGroupTitle(stringResource(R.string.profile_section_support)) }
        item { ProfileRow(Icons.AutoMirrored.Outlined.Help, stringResource(R.string.profile_row_help)) }
        item { ProfileRow(Icons.Outlined.ChatBubbleOutline, stringResource(R.string.profile_row_contact)) }
        item { Spacer(Modifier.height(24.dp)) }

        item {
            SignOutRow(modifier = Modifier.padding(horizontal = 20.dp))
        }
        item { Spacer(Modifier.height(32.dp)) }
    }
}

// ──────────────────────────────────────────────────────────────────────
// Identity + stats
// ──────────────────────────────────────────────────────────────────────

@Composable
private fun IdentityCard(profile: UserProfile) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(PlayVerseShapes.medium)
            .background(PlayVerseTheme.colors.surfaceElevated)
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        BrandedAsyncImage(
            model = profile.avatarUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(PlayVerseTheme.colors.surfaceHigh),
        )
        Spacer(Modifier.size(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = profile.handle,
                style = MaterialTheme.typography.bodyMedium,
                color = PlayVerseTheme.colors.textMuted,
            )
            Spacer(Modifier.size(6.dp))
            XpBar(xp = profile.xp, target = profile.xpToNext, level = profile.level)
        }
    }
}

@Composable
private fun XpBar(xp: Int, target: Int, level: Int) {
    val progress = (xp.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.profile_level_format, level),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.profile_xp_format, xp, target),
                style = MaterialTheme.typography.labelMedium,
                color = PlayVerseTheme.colors.textMuted,
            )
        }
        Spacer(Modifier.size(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(PillShape)
                .background(PlayVerseTheme.colors.surfaceHigh),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(6.dp)
                    .clip(PillShape)
                    .background(PlayVerseTheme.brushes.brandPrimary),
            )
        }
    }
}

@Composable
private fun StatsRow(
    owned: Int,
    achievements: Int,
    hours: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StatTile(stringResource(R.string.profile_stat_owned), owned.toString(),
            modifier = Modifier.weight(1f))
        StatTile(stringResource(R.string.profile_stat_achievements), achievements.toString(),
            modifier = Modifier.weight(1f))
        StatTile(stringResource(R.string.profile_stat_hours), hours.toString(),
            modifier = Modifier.weight(1f))
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(PlayVerseShapes.medium)
            .background(PlayVerseTheme.colors.surfaceElevated)
            .padding(horizontal = 12.dp, vertical = 14.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.size(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = PlayVerseTheme.colors.textMuted,
        )
    }
}

// ──────────────────────────────────────────────────────────────────────
// Subscription
// ──────────────────────────────────────────────────────────────────────

@Composable
private fun SubscriptionCard(sub: Subscription, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(PlayVerseShapes.medium)
            .background(PlayVerseTheme.brushes.brandPrimary)
            .padding(horizontal = 18.dp, vertical = 18.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f)),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WorkspacePremium,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.size(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = sub.tier,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                    Spacer(Modifier.size(2.dp))
                    Text(
                        text = stringResource(R.string.dashboard_subscription_active, sub.renewalDateLabel),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.82f),
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = sub.priceLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                    )
                    Spacer(Modifier.size(2.dp))
                    Text(
                        text = stringResource(R.string.dashboard_subscription_perks, sub.perksCount),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.76f),
                    )
                }
                Text(
                    text = stringResource(R.string.dashboard_subscription_manage),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                    modifier = Modifier
                        .clip(PillShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable { /* manage subscription */ }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }
    }
}

// ──────────────────────────────────────────────────────────────────────
// Orders preview
// ──────────────────────────────────────────────────────────────────────

@Composable
private fun OrderPreviewRow(
    order: Order,
    formattedDate: String,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(PlayVerseShapes.medium)
            .background(PlayVerseTheme.colors.surfaceElevated)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        val firstCover = order.lines.firstOrNull()?.coverUrl
        if (firstCover != null) {
            BrandedAsyncImage(
                model = firstCover,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(44.dp)
                    .clip(PlayVerseShapes.small)
                    .background(PlayVerseTheme.colors.surfaceHigh),
            )
            Spacer(Modifier.size(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = order.id,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.size(2.dp))
            Text(
                text = "$formattedDate · " +
                    stringResource(R.string.orders_lines_format, order.lines.size),
                style = MaterialTheme.typography.labelMedium,
                color = PlayVerseTheme.colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = String.format(Locale.US, "$%.2f", order.total),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.size(4.dp))
            OrderStatusPill(status = order.status)
        }
    }
}

@Composable
private fun OrderStatusPill(status: OrderStatus) {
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
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = fg,
        modifier = Modifier
            .clip(PillShape)
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

// ──────────────────────────────────────────────────────────────────────
// Settings rows
// ──────────────────────────────────────────────────────────────────────

@Composable
private fun DashboardSectionHeader(title: String) {
    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
        SectionHeader(title = title)
    }
}

@Composable
private fun SettingsGroupTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = PlayVerseTheme.colors.textMuted,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 10.dp),
    )
}

@Composable
private fun ProfileRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit = {},
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .clip(PlayVerseShapes.small)
                .background(PlayVerseTheme.colors.surfaceElevated),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.size(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
            contentDescription = null,
            tint = PlayVerseTheme.colors.textMuted,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun SignOutRow(modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(PlayVerseShapes.medium)
            .background(PlayVerseTheme.colors.surfaceElevated)
            .clickable { /* hook up logout */ }
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.Logout,
            contentDescription = null,
            tint = PlayVerseTheme.colors.accentRed,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.size(14.dp))
        Text(
            text = stringResource(R.string.profile_row_logout),
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
            color = PlayVerseTheme.colors.accentRed,
        )
    }
}

// ──────────────────────────────────────────────────────────────────────
// Helpers
// ──────────────────────────────────────────────────────────────────────

@Composable
private fun greetingResource(): String {
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val resId = when (hour) {
        in 5..11  -> R.string.dashboard_greeting_morning
        in 12..17 -> R.string.dashboard_greeting_afternoon
        else      -> R.string.dashboard_greeting_evening
    }
    return stringResource(resId)
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0714, widthDp = 380, heightDp = 800)
@Composable
private fun ProfileScreenPreview() {
    PlayVerseTheme { ProfileScreen() }
}
