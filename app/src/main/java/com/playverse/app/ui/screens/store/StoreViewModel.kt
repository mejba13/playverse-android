package com.playverse.app.ui.screens.store

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.playverse.app.data.model.Game
import com.playverse.app.data.repo.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class StoreTab(val labelRes: Int) {
    Latest(com.playverse.app.R.string.store_tab_latest),
    Curated(com.playverse.app.R.string.store_tab_curated),
    Exclusive(com.playverse.app.R.string.store_tab_exclusive),
}

data class StoreUiState(
    val selectedTab: StoreTab = StoreTab.Latest,
    val brandNew: List<Game> = emptyList(),
    val reserveUpcoming: List<Game> = emptyList(),
    val tryBeforeBuy: List<Game> = emptyList(),
    val cartCount: Int = 0,
)

class StoreViewModel(
    private val repository: GameRepository = GameRepository,
) : ViewModel() {

    private val all = repository.games.value

    private val _state = MutableStateFlow(
        StoreUiState(
            // Mock split of the catalog by tag — each row pulls from a
            // dedicated marker tag so seed authors can re-target a game by
            // editing tags only, no view-model code change required.
            brandNew        = all.filter { "free-trial" in it.tags },
            reserveUpcoming = all.filter { "pre-order"  in it.tags },
            tryBeforeBuy    = all.filter { "try-demo"   in it.tags },
            cartCount       = repository.cart.value.size,
        )
    )
    val state: StateFlow<StoreUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.cart.collect { lines ->
                _state.value = _state.value.copy(cartCount = lines.size)
            }
        }
    }

    fun selectTab(tab: StoreTab) {
        _state.value = _state.value.copy(selectedTab = tab)
    }
}
