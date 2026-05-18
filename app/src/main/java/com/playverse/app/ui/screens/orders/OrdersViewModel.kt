package com.playverse.app.ui.screens.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.playverse.app.data.model.Order
import com.playverse.app.data.repo.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class OrdersUiState(val orders: List<Order> = emptyList())

class OrdersViewModel(
    private val repository: GameRepository = GameRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(OrdersUiState())
    val state: StateFlow<OrdersUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.orders.collect { _state.value = OrdersUiState(orders = it) }
        }
    }
}
