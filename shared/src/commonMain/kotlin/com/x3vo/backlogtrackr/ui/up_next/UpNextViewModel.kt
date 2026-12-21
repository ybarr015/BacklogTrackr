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
    val currentlyPlayingGames: List<LibraryGameDetailModel> = emptyList(),
    val queueGames: List<LibraryGameDetailModel> = emptyList(),
    val hasLibraryGames: Boolean = false,
    val canAddRandom: Boolean = false,
    val isLoading: Boolean = true
)

data class UpNextMessage(
    val text: String,
    val undo: (() -> Unit)? = null
)

class UpNextViewModel(
    private val dbRepository: BacklogTrackrDBRepository
) : ViewModel() {

    val uiState: StateFlow<UpNextUiState> = combine(
        dbRepository.currentlyPlayingGames,
        dbRepository.queueGames,
        dbRepository.hasLibraryGames,
        dbRepository.canAddRandom
    ) { currentlyPlayingList, queueGames, hasLibraryGames, canAddRandom ->
        val currentlyPlayingIds = currentlyPlayingList.mapTo(mutableSetOf()) { it.gameId }
        UpNextUiState(
            currentlyPlayingGames = currentlyPlayingList,
            queueGames = queueGames.filterNot { it.gameId in currentlyPlayingIds },
            hasLibraryGames = hasLibraryGames,
            canAddRandom = canAddRandom,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UpNextUiState()
    )

    private val _messages = MutableSharedFlow<UpNextMessage>()
    val messages = _messages.asSharedFlow()

    fun addRandomGame() {
        viewModelScope.launch {
            val gameName = dbRepository.addRandomQueueGame()
            if (gameName != null) {
                _messages.emit(UpNextMessage("Added $gameName to Queue"))
            } else {
                _messages.emit(UpNextMessage("No more games to add from your library"))
            }
        }
    }

    fun moveFromCurrentlyPlayingToQueue(game: LibraryGameDetailModel, position: Int) {
        viewModelScope.launch {
            if (dbRepository.moveFromCurrentlyPlayingToQueue(game.gameId, position)) {
                _messages.emit(UpNextMessage("Paused ${game.name} and moved it to Queue"))
            }
        }
    }

    fun moveFromQueueToCurrentlyPlaying(game: LibraryGameDetailModel, position: Int) {
        viewModelScope.launch {
            if (dbRepository.moveFromQueueToCurrentlyPlaying(game.gameId, position)) {
                _messages.emit(UpNextMessage("Moved ${game.name} to In Progress"))
            }
        }
    }

    fun removeFromQueue(game: LibraryGameDetailModel) {
        viewModelScope.launch {
            val index = dbRepository.removeFromQueue(game.gameId) ?: return@launch
            _messages.emit(UpNextMessage("Removed ${game.name} from Queue") {
                viewModelScope.launch { dbRepository.addToQueue(game.gameId, index) }
            })
        }
    }

    fun shuffleQueue() {
        viewModelScope.launch { dbRepository.shuffleQueue() }
    }

    fun moveQueueGame(gameId: Long, oldPosition: Int, newPosition: Int) {
        viewModelScope.launch {
            dbRepository.moveQueueGame(gameId, oldPosition, newPosition)
        }
    }

    fun moveCurrentlyPlayingGame(gameId: Long, oldPosition: Int, newPosition: Int) {
        viewModelScope.launch {
            dbRepository.moveCurrentlyPlayingGame(gameId, oldPosition, newPosition)
        }
    }
}
