package com.playverse.app.data.model

/** User review on a game's detail page. `rating` is a 1–5 integer score. */
data class Review(
    val id: String,
    val author: String,
    val avatarUrl: String,
    val rating: Int,
    val title: String,
    val body: String,
    val helpfulVotes: Int,
    val postedDaysAgo: Int,
)

/**
 * Pre-computed aggregate snapshot rendered by the Detail reviews card —
 * average score, total count, and a histogram by star bucket (5 → 1).
 *
 * The repository memoizes this per game so the UI never has to re-fold a
 * list it doesn't own.
 */
data class ReviewSummary(
    val average: Double,
    val total: Int,
    /** Counts keyed by star (5 → 1). Missing keys are treated as zero. */
    val distribution: Map<Int, Int>,
) {
    fun bucketRatio(star: Int): Float {
        if (total == 0) return 0f
        return (distribution[star] ?: 0).toFloat() / total
    }

    companion object {
        val Empty = ReviewSummary(average = 0.0, total = 0, distribution = emptyMap())
    }
}

/** Filter tabs above the reviews list. */
enum class ReviewFilter { MostHelpful, Recent, Critical }
