package com.x3vo.backlogtrackr.ui.game_search.search_games

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.x3vo.backlogtrackr.domain.model.GameSearchObject
import com.x3vo.backlogtrackr.network.BacklogAPIRepository
import com.x3vo.backlogtrackr.network.igdb_model.Game
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

data class GameSearchUiState(
    val searchQuery: String = "",
    val hasPressedSearchButton: Boolean = false
)


class GameSearchViewModel(
    private val backlogAPIRepository: BacklogAPIRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(GameSearchUiState())
    val uiState = _uiState.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    val searchResults: Flow<PagingData<GameSearchObject>> = _uiState
        .debounce { state ->
            if (state.hasPressedSearchButton || state.searchQuery.isBlank()) 0L else 1000L
        }
        .map { it.searchQuery.trim() }
        .distinctUntilChanged()
        .flatMapLatest { query ->
            if (query.isEmpty()) {
                flowOf(PagingData.empty<Game>(
                    sourceLoadStates = LoadStates (
                        refresh = LoadState.NotLoading(false),
                        prepend = LoadState.NotLoading(false),
                        append = LoadState.NotLoading(false)
                    )
                ))
            } else {
                backlogAPIRepository.gameSearchByNamePaged(query)
            }
        }.map { pagingData ->
            pagingData.map { game ->
                GameSearchObject(
                    id = game.id,
                    name = game.name,
                    coverURL = game.cover?.url ?: "",
                    summary = game.summary?: "No Summary Available"
                )
            }
        }
        .cachedIn(viewModelScope)

    fun clearSearch () {
        _uiState.value = GameSearchUiState()
    }

    fun onQueryChange(searchTerm: String) {
        _uiState.update {
            it.copy(
                searchQuery = searchTerm,
                hasPressedSearchButton = false
            )
        }
    }

    fun handleSearchRequest() {
        _uiState.update {
            it.copy(hasPressedSearchButton = true)
        }
    }
}
