package com.playverse.app.data.model

/**
 * A line item in the user's cart. Joined against the live games catalog at
 * render time, so the row always reflects the current title/cover even if
 * the game's metadata changes after it's been added.
 *
 * `priceAtAdd` captures the price *as displayed when the user added the line*,
 * so promo expirations between add and checkout don't change the bill out
 * from under them. The Cart screen still shows the live price for context.
 */
data class CartLine(
    val gameId: String,
    val priceAtAdd: Double,
    val addedAtMs: Long,
)
