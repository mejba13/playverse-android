package com.playverse.app.ui.screens.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.playverse.app.data.model.Game
import com.playverse.app.data.repo.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

enum class LibraryTab(val labelRes: Int) {
    Wishlist(com.playverse.app.R.string.library_tab_wishlist),
    Owned(com.playverse.app.R.string.library_tab_owned),
}

data class LibraryUiState(
    val selectedTab: LibraryTab = LibraryTab.Wishlist,
    val wishlist: List<Game> = emptyList(),
    val owned: List<Game> = emptyList(),
)

class LibraryViewModel(
    private val repository: GameRepository = GameRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(LibraryUiState())
    val state: StateFlow<LibraryUiState> = _state.asStateFlow()

    init {
        // The lists rebuild whenever favorites/ownership/catalog change, so
        // toggling a heart on Detail instantly updates the wishlist tab.
        viewModelScope.launch {
            combine(
                repository.games,
                repository.favorites,
                repository.ownedIds,
            ) { games, favs, owned ->
                val wishlist = games.filter { it.id in favs }
                val ownedGames = games.filter { it.id in owned }
                wishlist to ownedGames
            }.collect { (wishlist, owned) ->
                _state.value = _state.value.copy(wishlist = wishlist, owned = owned)
            }
        }
    }

    fun selectTab(tab: LibraryTab) {
        _state.value = _state.value.copy(selectedTab = tab)
    }
}
