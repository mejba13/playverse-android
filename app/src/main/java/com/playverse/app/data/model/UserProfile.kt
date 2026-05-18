package com.playverse.app.data.model

/**
 * Lightweight user profile model used by the Profile screen. The current
 * repository hard-codes a single mock user; replace [UserProfileSource] when
 * wiring auth.
 */
data class UserProfile(
    val displayName: String,
    val handle:      String,
    val avatarUrl:   String,
    val level:       Int,
    val xp:          Int,
    val xpToNext:    Int,
    val achievements:Int,
    val hoursPlayed: Int,
)
