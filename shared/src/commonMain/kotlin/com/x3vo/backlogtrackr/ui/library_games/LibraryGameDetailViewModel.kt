package com.x3vo.backlogtrackr.ui.library_games

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.x3vo.backlogtrackr.domain.model.LibraryGameDetailModel
import com.x3vo.backlogtrackr.room.BacklogTrackrDBRepository
import com.x3vo.backlogtrackr.room.game_attribute_settings.DefaultGameProgress
import com.x3vo.backlogtrackr.room.game_attribute_settings.GameAttributeRepository
import com.x3vo.backlogtrackr.room.game_attribute_settings.GameProgressModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PCStoreModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PlatformModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.toGameProgressModel
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LibraryGameDetailViewModel (
    private val gameId: Long,
    private val gameAttributeRepository: GameAttributeRepository,
    private val backlogTrackrDBRepository: BacklogTrackrDBRepository
): ViewModel()
{
    private val _libraryGame = MutableStateFlow(LibraryGameDetailModel())
    val libraryGame: StateFlow<LibraryGameDetailModel> = _libraryGame.asStateFlow()

    private val _libraryGameOptions = MutableStateFlow(LibraryGameDetailOptions())
    val libraryGameOptions: StateFlow<LibraryGameDetailOptions> = _libraryGameOptions.asStateFlow()

    private val _editGameEvent = MutableSharedFlow<String>()
    val editGameEvent = _editGameEvent.asSharedFlow()

    init {
        loadGameDetails()
        observePlatforms()
        observePcStores()
        observeProgressOptions()
    }

    private fun loadGameDetails() {
        viewModelScope.launch {
            val game = backlogTrackrDBRepository.getLibraryGame(gameId)
            val rating = backlogTrackrDBRepository.getGameRating(gameId)
            val notes = backlogTrackrDBRepository.getGameNotes(gameId).orEmpty()
            val queued = backlogTrackrDBRepository.isQueued(gameId).first()
            _libraryGame.update {
                game
            }
            _libraryGameOptions.update {
                it.copy(
                    isOwned = _libraryGame.value.isOwned,
                    selectedPlatforms = _libraryGame.value.platforms,
                    selectedStores = _libraryGame.value.pcStores,
                    selectedProgressOption = game.progressOption,
                    selectedRating = rating,
                    notes = notes,
                    isQueued = queued,
                    gameDetailsLoaded = true
                )
            }
        }
    }

    private fun observePlatforms() {
        viewModelScope.launch {
            gameAttributeRepository.allAvailablePlatforms.collect { platforms ->
                _libraryGameOptions.update { it.copy(availablePlatforms = platforms) }
            }
        }
    }
    private fun observePcStores() {
        viewModelScope.launch {
            gameAttributeRepository.allAvailablePCStores.collect { stores ->
                _libraryGameOptions.update { it.copy(availablePcStores = stores) }
            }
        }
    }
    private fun observeProgressOptions() {
        viewModelScope.launch {
            gameAttributeRepository.allAvailableProgressStates.collect { progressOptions ->
                _libraryGameOptions.update { it.copy(availableProgressOptions = progressOptions) }
            }
        }
    }

    fun updateOwnershipSelection(owned: Boolean) {
        _libraryGameOptions.update { current ->
            current.copy(isOwned = owned)
        }
    }

    fun updatePlatformSelection(platform: PlatformModel, selected: Boolean) {
        _libraryGameOptions.update { state ->
            val updatedPlatformSelections = if(selected) {
                state.selectedPlatforms + platform
            } else {
                state.selectedPlatforms - platform
            }
            val pcStores = if (gameAttributeRepository.isPCPlatform(updatedPlatformSelections))
                state.selectedStores else emptySet()
            state.copy(selectedPlatforms = updatedPlatformSelections, selectedStores = pcStores)
        }
    }

    fun isPcSelected(platforms: Set<PlatformModel>) : Boolean = gameAttributeRepository.isPCPlatform(platforms)

    fun updatePcStoreSelection(store: PCStoreModel, selected: Boolean) {
        _libraryGameOptions.update { state ->
            val updatedStoreSelections = if (selected) {
                state.selectedStores + store
            } else {
                state.selectedStores - store
            }
            state.copy(selectedStores = updatedStoreSelections)
        }
    }

    fun updateQueueSelection(queued: Boolean) {
        _libraryGameOptions.update { state ->
            state.copy(isQueued = queued)
        }
    }

    fun updateProgressSelection(progress: GameProgressModel) {
        _libraryGameOptions.update { state ->
            state.copy(selectedProgressOption = progress)
        }
    }


    fun updateRatingSelection(rating: Int?) {
        _libraryGameOptions.update { state ->
            state.copy(selectedRating = rating)
        }
    }

    fun updateNotes(notes: String) {
        _libraryGameOptions.update { state ->
            state.copy(notes = notes)
        }
    }

    fun deleteGame(gameId: Long) {
        viewModelScope.launch {
            backlogTrackrDBRepository.deleteLibraryGame(gameId)
        }
    }

    fun updateGameDetails() {
        viewModelScope.launch {
            withContext(NonCancellable) {
                val gameData = _libraryGame.value
                val newGameSelections = _libraryGameOptions.value
                val updated = backlogTrackrDBRepository.editLibraryGame(
                    gameId = gameData.gameId,
                    newOwnershipState = newGameSelections.isOwned,
                    newProgressState = newGameSelections.selectedProgressOption,
                    newPlatforms = newGameSelections.selectedPlatforms.toList(),
                    newStores = newGameSelections.selectedStores.toList(),
                    newRating = newGameSelections.selectedRating,
                    isQueued = newGameSelections.isQueued,
                    newNotes = newGameSelections.notes
                )
                if (updated) {
                    loadGameDetails()
                    _editGameEvent.emit("Game Updated")
                } else {
                    _editGameEvent.emit("Error in database, game not updated")
                }
            }



        }
    }

}

data class LibraryGameDetailOptions(
    val availablePlatforms: Set<PlatformModel> = emptySet(),
    val availablePcStores: Set<PCStoreModel> = emptySet(),
    val availableProgressOptions: Set<GameProgressModel> = emptySet(),
    val isOwned: Boolean = true,
    val selectedPlatforms: Set<PlatformModel> = emptySet(),
    val selectedStores: Set<PCStoreModel> = emptySet(),
    val selectedRating: Int? = null,
    val notes: String = "",
    val isQueued: Boolean = false,
    val gameDetailsLoaded: Boolean = false,
    val selectedProgressOption: GameProgressModel = DefaultGameProgress.IN_PROGRESS.toGameProgressModel()
) {
    val showQueueOption: Boolean
        get() = selectedProgressOption.progressName != DefaultGameProgress.IN_PROGRESS.progressName
}
