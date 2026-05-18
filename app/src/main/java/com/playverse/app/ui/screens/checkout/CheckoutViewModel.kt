package com.playverse.app.ui.screens.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.playverse.app.data.model.CartLine
import com.playverse.app.data.model.Game
import com.playverse.app.data.model.Order
import com.playverse.app.data.model.PaymentMethod
import com.playverse.app.data.repo.GameRepository
import com.playverse.app.ui.screens.cart.CartRow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class CheckoutUiState(
    val rows: List<CartRow> = emptyList(),
    val subtotal: Double = 0.0,
    val selectedMethod: PaymentMethod = PaymentMethod.Card,
    val isPlacing: Boolean = false,
)

/**
 * Drives the Checkout screen — reflects the live cart, lets the user pick a
 * payment method, and finalizes the order via the repository. The placement
 * is intentionally a 600ms simulated round-trip so the loading state has time
 * to render; replace with a real network call when one exists.
 */
class CheckoutViewModel(
    private val repository: GameRepository = GameRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(CheckoutUiState())
    val state: StateFlow<CheckoutUiState> = _state.asStateFlow()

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
                rows
            }.collect { rows ->
                _state.value = _state.value.copy(
                    rows     = rows,
                    subtotal = rows.sumOf { it.line.priceAtAdd },
                )
            }
        }
    }

    fun selectMethod(method: PaymentMethod) {
        if (_state.value.isPlacing) return
        _state.value = _state.value.copy(selectedMethod = method)
    }

    /**
     * Places the order with the currently selected method and invokes
     * [onConfirmed] with the resulting receipt id. Re-entrant calls while
     * [CheckoutUiState.isPlacing] is true are ignored.
     */
    fun placeOrder(onConfirmed: (orderId: String) -> Unit) {
        if (_state.value.isPlacing || _state.value.rows.isEmpty()) return
        _state.value = _state.value.copy(isPlacing = true)
        viewModelScope.launch {
            delay(600) // tactile delay so the "Processing…" state is visible
            val order: Order = repository.placeOrder(_state.value.selectedMethod)
            onConfirmed(order.id)
            // Don't flip isPlacing back — the screen unmounts on navigation.
        }
    }
}
