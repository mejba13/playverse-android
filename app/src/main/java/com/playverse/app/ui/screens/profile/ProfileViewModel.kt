package com.playverse.app.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.playverse.app.data.model.Game
import com.playverse.app.data.model.Order
import com.playverse.app.data.model.Subscription
import com.playverse.app.data.model.UserProfile
import com.playverse.app.data.repo.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * State for the customer dashboard surface. Aggregates identity, subscription,
 * ownership, orders, and recommendations into a single read for the screen.
 */
data class ProfileUiState(
    val profile: UserProfile? = null,
    val subscription: Subscription? = null,
    val ownedCount: Int = 0,
    val wishlistCount: Int = 0,
    val continuePlaying: List<Game> = emptyList(),
    val recentOrders: List<Order> = emptyList(),
    val recommendations: List<Game> = emptyList(),
)

private const val RECENT_ORDERS_PREVIEW = 3
private const val RECOMMENDATIONS_LIMIT = 6

class ProfileViewModel(
    private val repository: GameRepository = GameRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            // Five-flow combine — every change collapses into a single
            // recomposition for the dashboard. Recommendations are recomputed
            // off the same triggers (owned + recently-viewed feed the algorithm).
            combine(
                repository.profile,
                repository.subscription,
                repository.ownedIds,
                repository.favorites,
                repository.orders,
            ) { profile: UserProfile, subscription: Subscription,
                owned: Set<String>, favs: Set<String>, orders: List<Order> ->
                val games = repository.games.value
                ProfileUiState(
                    profile         = profile,
                    subscription    = subscription,
                    ownedCount      = owned.size,
                    wishlistCount   = favs.size,
                    continuePlaying = games.filter { it.id in owned },
                    recentOrders    = orders.take(RECENT_ORDERS_PREVIEW),
                    recommendations = repository.recommendations(RECOMMENDATIONS_LIMIT),
                )
            }.collect { _state.value = it }
        }
    }
}
