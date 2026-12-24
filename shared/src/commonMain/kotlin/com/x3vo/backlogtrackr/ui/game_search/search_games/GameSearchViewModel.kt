package com.x3vo.backlogtrackr.ui.game_search.search_games

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.x3vo.backlogtrackr.network.BacklogAPIRepository
import com.x3vo.backlogtrackr.network.utils.Resource
import com.x3vo.backlogtrackr.ui.common.components.BasicListUIState
import com.x3vo.backlogtrackr.domain.model.GameSearchObject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

data class GameSearchUiState(
    val submittedQuery: String = "",
    val results: BasicListUIState<GameSearchObject> = BasicListUIState()
)

class GameSearchViewModel(
    private val backlogAPIRepository: BacklogAPIRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(GameSearchUiState())
    val uiState = _uiState.asStateFlow()
    private var searchJob: Job? = null

    fun clearSearch () {
        searchJob?.cancel()
        _uiState.value = GameSearchUiState()
    }

    fun handleSearchRequest(searchTerm: String) {
        val query = searchTerm.trim()
        if (query.isEmpty()) return

        searchJob?.cancel()
        _uiState.value = GameSearchUiState(query, BasicListUIState(isLoading = true))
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
            _uiState.value = GameSearchUiState(query, results)
        }
    }
}
