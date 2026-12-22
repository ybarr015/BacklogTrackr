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

    private fun loadGameDetails(submitted: LibraryGameSelections? = null) {
        viewModelScope.launch {
            val game = backlogTrackrDBRepository.getLibraryGame(gameId)
            val rating = backlogTrackrDBRepository.getGameRating(gameId)
            val notes = backlogTrackrDBRepository.getGameNotes(gameId).orEmpty()
            val queued = backlogTrackrDBRepository.isQueued(gameId).first()
            _libraryGame.update {
                game
            }
            val loaded = LibraryGameSelections(
                isOwned = game.isOwned,
                platforms = game.platforms,
                stores = game.pcStores,
                progress = game.progressOption,
                rating = rating,
                notes = notes,
                isQueued = queued
            )
            _libraryGameOptions.update { current ->
                val editedDuringSave = submitted != null && current.selections != submitted
                current.copy(
                    selections = if (editedDuringSave) current.selections else loaded,
                    savedSelections = loaded,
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

    private fun updateSelections(transform: (LibraryGameSelections) -> LibraryGameSelections) {
        _libraryGameOptions.update { state ->
            state.copy(selections = transform(state.selections))
        }
    }

    fun updateOwnershipSelection(owned: Boolean) {
        updateSelections { current ->
            current.copy(isOwned = owned)
        }
    }

    fun updatePlatformSelection(platform: PlatformModel, selected: Boolean) {
        updateSelections { state ->
            val updatedPlatformSelections = if(selected) {
                state.platforms + platform
            } else {
                state.platforms - platform
            }
            val pcStores = if (gameAttributeRepository.isPCPlatform(updatedPlatformSelections))
                state.stores else emptySet()
            state.copy(platforms = updatedPlatformSelections, stores = pcStores)
        }
    }

    fun isPcSelected(platforms: Set<PlatformModel>) : Boolean = gameAttributeRepository.isPCPlatform(platforms)

    fun updatePcStoreSelection(store: PCStoreModel, selected: Boolean) {
        updateSelections { state ->
            val updatedStoreSelections = if (selected) {
                state.stores + store
            } else {
                state.stores - store
            }
            state.copy(stores = updatedStoreSelections)
        }
    }

    fun updateQueueSelection(queued: Boolean) {
        updateSelections { state ->
            state.copy(isQueued = queued)
        }
    }

    fun updateProgressSelection(progress: GameProgressModel) {
        updateSelections { state ->
            state.copy(progress = progress)
        }
    }


    fun updateRatingSelection(rating: Int?) {
        updateSelections { state ->
            state.copy(rating = rating)
        }
    }

    fun updateNotes(notes: String) {
        updateSelections { state ->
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
                val newGameSelections = _libraryGameOptions.value.selections
                val updated = backlogTrackrDBRepository.editLibraryGame(
                    gameId = gameData.gameId,
                    newOwnershipState = newGameSelections.isOwned,
                    newProgressState = newGameSelections.progress,
                    newPlatforms = newGameSelections.platforms.toList(),
                    newStores = newGameSelections.stores.toList(),
                    newRating = newGameSelections.rating,
                    isQueued = newGameSelections.isQueued,
                    newNotes = newGameSelections.notes
                )
                if (updated) {
                    loadGameDetails(newGameSelections)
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
    val selections: LibraryGameSelections = LibraryGameSelections(),
    val savedSelections: LibraryGameSelections? = null,
    val gameDetailsLoaded: Boolean = false
) {
    val hasUnsavedChanges: Boolean
        get() {
            if (savedSelections == null) return false
            // In-progress games cannot be queued, even if the checkbox was previously selected.
            val effectiveSelections = if (selections.isQueued && !selections.showQueueOption) {
                selections.copy(isQueued = false)
            } else {
                selections
            }
            return effectiveSelections != savedSelections
        }
}

data class LibraryGameSelections(
    val isOwned: Boolean = true,
    val platforms: Set<PlatformModel> = emptySet(),
    val stores: Set<PCStoreModel> = emptySet(),
    val progress: GameProgressModel = DefaultGameProgress.IN_PROGRESS.toGameProgressModel(),
    val rating: Int? = null,
    val notes: String = "",
    val isQueued: Boolean = false
) {
    val showQueueOption: Boolean
        get() = progress.progressName != DefaultGameProgress.IN_PROGRESS.progressName
}
