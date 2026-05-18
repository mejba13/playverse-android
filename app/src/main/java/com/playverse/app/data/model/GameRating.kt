package com.playverse.app.data.model

/** ESRB age rating. `descriptor` is a short content note shown next to the badge. */
enum class GameRating(val label: String) {
    EVERYONE("E"),
    EVERYONE_10("E10+"),
    TEEN("T"),
    MATURE("M"),
    ADULTS_ONLY("AO"),
}
