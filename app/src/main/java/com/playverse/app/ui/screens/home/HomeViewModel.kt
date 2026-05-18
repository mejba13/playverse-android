package com.playverse.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.playverse.app.data.model.Banner
import com.playverse.app.data.model.CartLine
import com.playverse.app.data.model.Category
import com.playverse.app.data.model.Game
import com.playverse.app.data.repo.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class HomeUiState(
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: String = "popular",
    val banners: List<Banner> = emptyList(),
    val popular: List<Game> = emptyList(),
    val recentlyViewed: List<Game> = emptyList(),
    val continuePlaying: List<Game> = emptyList(),
    val cartCount: Int = 0,
)

/**
 * No constructor params — `viewModel()` uses reflection on a no-arg constructor,
 * and Kotlin default-value params don't generate one. Pull from [GameRepository]
 * directly; it's a singleton `object`. When Hilt arrives, the repo becomes a
 * constructor dependency.
 */
class HomeViewModel(
    private val repository: GameRepository = GameRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(
        HomeUiState(
            categories         = repository.categories.value,
            selectedCategoryId = "popular",
            banners            = repository.banners.value,
            popular            = repository.gamesByCategory("popular"),
            recentlyViewed     = resolve(repository.recentlyViewed.value),
            continuePlaying    = resolveOwned(repository.ownedIds.value),
            cartCount          = repository.cart.value.size,
        )
    )
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        // Live-track the personal rails + cart badge so the screen reflects
        // any change from Detail / Cart / Library immediately on return.
        viewModelScope.launch {
            combine(
                repository.games,
                repository.recentlyViewed,
                repository.ownedIds,
                repository.cart,
            ) { games: List<Game>, recentIds: List<String>, ownedIds: Set<String>, cart: List<CartLine> ->
                Snapshot(
                    recent  = resolveFrom(games, recentIds),
                    owned   = games.filter { it.id in ownedIds },
                    cartSize = cart.size,
                )
            }.collect { snap ->
                _state.value = _state.value.copy(
                    recentlyViewed  = snap.recent,
                    continuePlaying = snap.owned,
                    cartCount       = snap.cartSize,
                )
            }
        }
    }

    fun selectCategory(category: Category) {
        _state.value = _state.value.copy(
            selectedCategoryId = category.id,
            popular            = repository.gamesByCategory(category.id),
        )
    }

    private fun resolve(ids: List<String>): List<Game> =
        ids.mapNotNull { repository.gameById(it) }

    private fun resolveFrom(games: List<Game>, ids: List<String>): List<Game> {
        val byId = games.associateBy { it.id }
        return ids.mapNotNull { byId[it] }
    }

    private fun resolveOwned(ids: Set<String>): List<Game> =
        repository.games.value.filter { it.id in ids }

    private data class Snapshot(
        val recent: List<Game>,
        val owned: List<Game>,
        val cartSize: Int,
    )
}
