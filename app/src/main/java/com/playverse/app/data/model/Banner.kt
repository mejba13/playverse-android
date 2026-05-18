package com.playverse.app.data.model

/** Featured-carousel item. Tagline renders bold/uppercase over the image. */
data class Banner(
    val id: String,
    val badge: String,
    val tagline: String,
    val imageUrl: String,
    val linkedGameId: String? = null,
)
