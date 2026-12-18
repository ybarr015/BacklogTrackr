package com.x3vo.backlogtrackr.ui.up_next

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.x3vo.backlogtrackr.domain.model.LibraryGameDetailModel
import com.x3vo.backlogtrackr.room.BacklogTrackrDBRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UpNextUiState(
    val upNextGames: List<LibraryGameDetailModel> = emptyList(),
    val hasLibraryGames: Boolean = false,
    val canAddRandom: Boolean = false,
    val isLoading: Boolean = true
)

class UpNextViewModel(
    private val dbRepository: BacklogTrackrDBRepository
) : ViewModel() {

    val uiState: StateFlow<UpNextUiState> = combine(
        dbRepository.upNextGames,
        dbRepository.hasLibraryGames,
        dbRepository.canAddRandom
    ) { upNextList, hasLibraryGames, canAddRandom ->
        UpNextUiState(
            upNextGames = upNextList,
            hasLibraryGames = hasLibraryGames,
            canAddRandom = canAddRandom,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UpNextUiState()
    )

    private val _randomPickEvent = MutableSharedFlow<String>()
    val randomPickEvent = _randomPickEvent.asSharedFlow()

    fun addRandomGame() {
        viewModelScope.launch {
            val gameName = dbRepository.addRandomUpNextGame()
            if (gameName != null) {
                _randomPickEvent.emit("Added $gameName to Up Next")
            } else {
                _randomPickEvent.emit("No more games to add from your library")
            }
        }
    }

    fun shuffleUpNext() {
        val games = uiState.value.upNextGames
        if (games.size < 2) return

        val shuffled = games.toMutableList()
        do {
            shuffled.shuffle()
        } while (shuffled == games)
        onOrderChanged(shuffled)
    }

    fun onOrderChanged(reorderedList: List<LibraryGameDetailModel>) {
        viewModelScope.launch {
            dbRepository.updateUpNextOrder(reorderedList.map { it.gameId })
        }
    }

}
