package com.playverse.app.data.model

/** Payment methods exposed in the checkout sheet. */
enum class PaymentMethod(val label: String, val masked: String) {
    Card("Visa", "•••• 4242"),
    PayPal("PayPal", "alex.riven@example.com"),
    StoreCredit("PlayVerse Credit", "$48.20 available"),
}

/** Lifecycle status of an order — drives the colored status pill on the row. */
enum class OrderStatus { Completed, Refunded, Processing }

/**
 * A line snapshot inside an [Order]. We capture title/cover/price at the time
 * of purchase so the receipt is stable even after the catalog changes.
 */
data class OrderLine(
    val gameId: String,
    val title: String,
    val coverUrl: String,
    val price: Double,
)

data class Order(
    val id: String,
    val lines: List<OrderLine>,
    val total: Double,
    val paymentMethod: PaymentMethod,
    val placedAtMs: Long,
    val status: OrderStatus = OrderStatus.Completed,
)
