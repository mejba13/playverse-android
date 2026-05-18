package com.playverse.app.ui.screens.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.playverse.app.data.model.CartLine
import com.playverse.app.data.model.Game
import com.playverse.app.data.repo.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Row presented in the Cart screen — joins a [CartLine] (the price snapshot
 * + when-added) against the live [Game] so the UI always renders the latest
 * title/cover for that game.
 */
data class CartRow(val line: CartLine, val game: Game)

data class CartUiState(
    val rows: List<CartRow> = emptyList(),
    val subtotal: Double = 0.0,
    val itemCount: Int = 0,
)

class CartViewModel(
    private val repository: GameRepository = GameRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(CartUiState())
    val state: StateFlow<CartUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                repository.cart,
                repository.games,
            ) { lines: List<CartLine>, games: List<Game> ->
                val byId = games.associateBy { it.id }
                val rows = lines.mapNotNull { l ->
                    byId[l.gameId]?.let { CartRow(l, it) }
                }
                CartUiState(
                    rows      = rows,
                    subtotal  = rows.sumOf { it.line.priceAtAdd },
                    itemCount = rows.size,
                )
            }.collect { _state.value = it }
        }
    }

    fun remove(gameId: String) = repository.removeFromCart(gameId)
}
