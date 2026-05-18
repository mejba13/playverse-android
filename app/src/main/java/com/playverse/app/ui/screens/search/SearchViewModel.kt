package com.playverse.app.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.playverse.app.data.model.Game
import com.playverse.app.data.repo.GameRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/** Discovery filters surfaced above search results. */
enum class SearchFilter(val labelRes: Int) {
    All       (com.playverse.app.R.string.search_filter_all),
    Free      (com.playverse.app.R.string.search_filter_free),
    Under20   (com.playverse.app.R.string.search_filter_under20),
    PreOrder  (com.playverse.app.R.string.search_filter_preorder),
    Rpg       (com.playverse.app.R.string.search_filter_rpg),
    Indie     (com.playverse.app.R.string.search_filter_indie);

    fun apply(games: List<Game>): List<Game> = when (this) {
        All      -> games
        Free     -> games.filter { it.price == 0.0 }
        Under20  -> games.filter { it.price in 0.01..19.99 }
        PreOrder -> games.filter { "pre-order" in it.tags }
        Rpg      -> games.filter { "rpg" in it.tags }
        Indie    -> games.filter { "indie" in it.tags || "retro" in it.tags }
    }
}

data class SearchUiState(
    val query: String = "",
    val filter: SearchFilter = SearchFilter.All,
    val results: List<Game> = emptyList(),
    val trending: List<Game> = emptyList(),
    val isSearching: Boolean = false,
) {
    /** Empty-state "Search the catalog" panel is shown only when no signal at all. */
    val showTrending: Boolean get() = query.isEmpty() && filter == SearchFilter.All
}

@OptIn(FlowPreview::class)
class SearchViewModel(
    private val repository: GameRepository = GameRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(
        SearchUiState(trending = repository.games.value.take(4))
    )
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    private val queryFlow = MutableStateFlow("")

    init {
        viewModelScope.launch {
            queryFlow
                .debounce(200)
                .distinctUntilChanged()
                .collect { _ -> recomputeResults() }
        }
    }

    fun onQueryChanged(query: String) {
        _state.value = _state.value.copy(
            query = query,
            isSearching = query.isNotEmpty(),
        )
        queryFlow.value = query
    }

    fun setFilter(filter: SearchFilter) {
        _state.value = _state.value.copy(filter = filter)
        recomputeResults()
    }

    fun clear() = onQueryChanged("")

    /**
     * Recombines [SearchUiState.query] + [SearchUiState.filter] against the
     * repository. When the query is non-empty we search; otherwise we filter
     * the full catalog. The "All" + empty-query combo keeps `results` empty
     * so the trending panel takes over.
     */
    private fun recomputeResults() {
        val s = _state.value
        val base = if (s.query.isNotEmpty()) {
            repository.search(s.query)
        } else if (s.filter != SearchFilter.All) {
            repository.games.value
        } else {
            emptyList()
        }
        _state.value = s.copy(
            results     = s.filter.apply(base),
            isSearching = false,
        )
    }
}
