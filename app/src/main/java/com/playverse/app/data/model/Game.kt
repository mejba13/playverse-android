package com.playverse.app.data.model

data class Game(
    val id: String,
    val title: String,
    val subtitle: String,
    val price: Double,
    val coverUrl: String,
    val heroUrl: String,
    val rating: GameRating,
    val ratingDescriptor: String,
    val description: String,
    /** Epoch millis when the limited-time offer expires. Null = no countdown. */
    val expiresAt: Long? = null,
    val tags: List<String> = emptyList(),
    /** In-game screenshots — driven by the Detail-screen gallery. */
    val screenshots: List<String> = emptyList(),
)
