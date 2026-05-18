package com.playverse.app.data.model

/**
 * Mock subscription record surfaced on the customer dashboard. Real impl
 * would back this with billing-platform receipts.
 */
data class Subscription(
    val tier: String,
    val isActive: Boolean,
    val renewalDateLabel: String,
    val priceLabel: String,
    val perksCount: Int,
)
