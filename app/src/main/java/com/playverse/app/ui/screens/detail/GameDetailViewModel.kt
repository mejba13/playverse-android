package com.playverse.app.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.playverse.app.data.model.CartLine
import com.playverse.app.data.model.Game
import com.playverse.app.data.model.Review
import com.playverse.app.data.model.ReviewFilter
import com.playverse.app.data.model.ReviewSummary
import com.playverse.app.data.repo.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class GameDetailUiState(
    val game: Game? = null,
    val isFavorite: Boolean = false,
    val isOwned: Boolean = false,
    val isInCart: Boolean = false,
    val reviewSummary: ReviewSummary = ReviewSummary.Empty,
    val reviews: List<Review> = emptyList(),
    val reviewFilter: ReviewFilter = ReviewFilter.MostHelpful,
)

class GameDetailViewModel(
    private val gameId: String,
    private val repository: GameRepository = GameRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(initialState())
    val state: StateFlow<GameDetailUiState> = _state.asStateFlow()

    init {
        repository.markViewed(gameId)

        viewModelScope.launch {
            combine(
                repository.favorites,
                repository.ownedIds,
                repository.cart,
            ) { favs: Set<String>, owned: Set<String>, cart: List<CartLine> ->
                Triple(
                    gameId in favs,
                    gameId in owned,
                    cart.any { it.gameId == gameId },
                )
            }.collect { (fav, owned, inCart) ->
                _state.value = _state.value.copy(
                    isFavorite = fav,
                    isOwned    = owned,
                    isInCart   = inCart,
                )
            }
        }
    }

    private fun initialState(): GameDetailUiState {
        val filter = ReviewFilter.MostHelpful
        return GameDetailUiState(
            game          = repository.gameById(gameId),
            isFavorite    = gameId in repository.favorites.value,
            isOwned       = gameId in repository.ownedIds.value,
            isInCart      = repository.isInCart(gameId),
            reviewSummary = repository.reviewSummaryFor(gameId),
            reviews       = repository.reviewsFor(gameId, filter),
            reviewFilter  = filter,
        )
    }

    fun toggleFavorite() = repository.toggleFavorite(gameId)

    /**
     * Owned → no-op (UI shows Play). Otherwise toggle cart membership. The
     * boolean return tells the screen whether a haptic should fire for the
     * "added to cart" affordance.
     */
    fun toggleCart(): Boolean {
        if (_state.value.isOwned) return false
        return if (_state.value.isInCart) {
            repository.removeFromCart(gameId); false
        } else {
            repository.addToCart(gameId); true
        }
    }

    fun setReviewFilter(filter: ReviewFilter) {
        _state.value = _state.value.copy(
            reviewFilter = filter,
            reviews      = repository.reviewsFor(gameId, filter),
        )
    }

    companion object {
        const val ARG_GAME_ID = "gameId"

        fun factory(gameId: String): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>,
                    extras: CreationExtras,
                ): T = GameDetailViewModel(gameId = gameId) as T
            }
    }
}
