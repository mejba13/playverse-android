package com.playverse.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
 * Top-bar cart button with a live count badge that animates in/out with a
 * spring. When the cart is empty the badge fades out; the icon itself stays
 * tappable so a user can land on an explicit empty-cart state if they want.
 *
 * Used by Home and Store top bars; bound to the repository's cart flow so a
 * "Add to cart" from Detail updates the badge here without manual plumbing.
 */
@Composable
fun CartIconButton(
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.size(40.dp)) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = Icons.Outlined.ShoppingBag,
                contentDescription = stringResource(R.string.cd_cart),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
        AnimatedVisibility(
            visible = count > 0,
            enter = scaleIn(spring(Spring.DampingRatioMediumBouncy)),
            exit = scaleOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 2.dp, end = 2.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                    .padding(horizontal = 5.dp, vertical = 2.dp),
            ) {
                Text(
                    text = if (count > 9) "9+" else count.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0714, widthDp = 80, heightDp = 80)
@Composable
private fun CartIconButtonPreview() {
    PlayVerseTheme { CartIconButton(count = 3, onClick = {}) }
}
