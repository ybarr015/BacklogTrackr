package com.x3vo.backlogtrackr.ui.game_search.search_games

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.x3vo.backlogtrackr.domain.model.GameSearchObject
import com.x3vo.backlogtrackr.network.BacklogAPIRepository
import com.x3vo.backlogtrackr.network.utils.Resource
import com.x3vo.backlogtrackr.ui.common.components.BasicListUIState
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

data class GameSearchUiState(
    val searchQuery: String = "",
    val hasSearched: Boolean = false,
    val results: BasicListUIState<GameSearchObject> = BasicListUIState()
)

@OptIn(FlowPreview::class)
class GameSearchViewModel(
    private val backlogAPIRepository: BacklogAPIRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(GameSearchUiState())
    val uiState = _uiState.asStateFlow()
    private var searchJob: Job? = null

    private var lastRequestedQuery = ""

    init {
        viewModelScope.launch {
            _uiState
                .map { it.searchQuery }
                .distinctUntilChanged()
                .debounce(1000L.milliseconds)
                .collect {
                    if (it.trim() != lastRequestedQuery)
                        handleSearchRequest()
                }
        }
    }

    fun clearSearch () {
        searchJob?.cancel()
        _uiState.value = GameSearchUiState()
        lastRequestedQuery = ""
    }

    fun onQueryChange(searchTerm: String) {
        searchJob?.cancel()
        _uiState.update {
            it.copy(
                searchQuery = searchTerm,
                results = BasicListUIState(),
                hasSearched = false,
            )
        }
        lastRequestedQuery = ""
    }

    fun handleSearchRequest() {

        val query = _uiState.value.searchQuery.trim()
        if (query.isEmpty()) return

        lastRequestedQuery = query

        searchJob?.cancel()
        _uiState.update {
            it.copy(results = BasicListUIState(isLoading = true))
        }
        searchJob = viewModelScope.launch {
            val response = backlogAPIRepository.gameSearchByName(query)
            ensureActive()
            val results: BasicListUIState<GameSearchObject> = when (response) {
                is Resource.Success -> BasicListUIState(
                    data = response.data.map { game ->
                        GameSearchObject(
                            id = game.id,
                            name = game.name,
                            coverURL = game.cover?.url ?: "",
                            summary = game.summary ?: "No Summary Available"
                        )
                    }
                )
                is Resource.Error -> BasicListUIState(error = response.message)
                Resource.Loading -> BasicListUIState(isLoading = true)
            }
            _uiState.update { it.copy(results = results, hasSearched = response is Resource.Success) }

        }
    }
}
