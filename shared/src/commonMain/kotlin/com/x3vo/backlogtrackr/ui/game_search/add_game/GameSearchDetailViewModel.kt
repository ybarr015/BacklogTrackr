package com.x3vo.backlogtrackr.ui.game_search.add_game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.x3vo.backlogtrackr.domain.model.GameSearchObject
import com.x3vo.backlogtrackr.network.BacklogAPIRepository
import com.x3vo.backlogtrackr.network.utils.Resource
import com.x3vo.backlogtrackr.room.BacklogTrackrDBRepository
import com.x3vo.backlogtrackr.room.LibraryGame.LibraryGameEntity
import com.x3vo.backlogtrackr.room.game_attribute_settings.DefaultGameProgress
import com.x3vo.backlogtrackr.room.game_attribute_settings.GameAttributeRepository
import com.x3vo.backlogtrackr.room.game_attribute_settings.GameProgressModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PCStoreModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PlatformModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.toGameProgressModel
import com.x3vo.backlogtrackr.ui.common.components.BasicDataUiState
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

class GameSearchDetailViewModel(
    private val gameId: String,
    private val backlogAPIRepository: BacklogAPIRepository,
    private val gameAttributeRepository: GameAttributeRepository,
    private val backlogTrackrDBRepository: BacklogTrackrDBRepository
): ViewModel() {
    private val _gameAddEvent = MutableSharedFlow<GameAddEvent>()
    val gameAddEvent = _gameAddEvent.asSharedFlow()

    //this flow contains the data about the game fetch from the server
    private val _gameDetailState = MutableStateFlow(BasicDataUiState<GameSearchObject>())
    val gameDetailState: StateFlow<BasicDataUiState<GameSearchObject>> = _gameDetailState.asStateFlow()

    //this flow contains the user selections made on the screen and sources the options from the database
    private val _selectionsState = MutableStateFlow(UserSelectionsState())
    val selectionsState: StateFlow<UserSelectionsState> = _selectionsState.asStateFlow()

    init {
        loadGameDetails()
        observePlatforms()
        observePcStores()
        observeGameProgressOptions()
    }

    private fun loadGameDetails() {
        viewModelScope.launch {
            println("GameSearchViewModel: Starting search for $gameId")
            _gameDetailState.update { it.copy(isLoading = true) }

            val gameDeferred = async { backlogAPIRepository.gameSearchById(gameId) }
            val timeToBeatDeferred = async { backlogAPIRepository.getTimeToBeat(gameId) }

            val gameResponse = gameDeferred.await()
            val timeResponse = timeToBeatDeferred.await()

            if (gameResponse is Resource.Success) {
                val game = gameResponse.data.firstOrNull()
                val timeData = if (timeResponse is Resource.Success) timeResponse.data.firstOrNull() else null

                if (game != null) {
                    _gameDetailState.update {
                        it.copy(
                            isLoading = false,
                            data = GameSearchObject(
                                id = game.id,
                                name = game.name,
                                coverURL = game.cover?.url ?: "",
                                summary = game.summary ?: "No Summary Available",
                                timeToBeat = timeData?.normally?.let { seconds -> "${seconds / 3600}h" } ?: "N/A"
                            )
                        )
                    }
                } else {
                    _gameDetailState.update { it.copy(isLoading = false, error = "Game not found") }
                }
            } else if (gameResponse is Resource.Error) {
                _gameDetailState.update { it.copy(isLoading = false, error = gameResponse.message) }
            }
        }
    }

    private fun observePlatforms() {
        viewModelScope.launch {
            gameAttributeRepository.allAvailablePlatforms.collect { platforms ->
                _selectionsState.update { it.copy(availablePlatforms = platforms) }
            }
        }
    }

    private fun observePcStores() {
        viewModelScope.launch {
            gameAttributeRepository.allAvailablePCStores.collect { stores ->
                _selectionsState.update { it.copy(availablePcStores = stores) }
            }
        }
    }

    private fun observeGameProgressOptions() {
        viewModelScope.launch {
            gameAttributeRepository.allAvailableProgressStates.collect { progressOptions ->
                _selectionsState.update { state ->
                    state.copy(
                        availableProgressOptions = progressOptions,
                        // If nothing is selected yet, pick the first available option
                        selectedProgressOption = state.selectedProgressOption
                    )
                }
            }
        }
    }

    fun updateOwnership(owned: Boolean) {
        _selectionsState.update { it.copy(isOwned = owned) }
    }

    fun updatePlatformSelections(platform: PlatformModel, selected: Boolean) {
        _selectionsState.update { state ->
            val updatedPlatformSelections:Set<PlatformModel> = if (selected) {
                state.selectedPlatforms + platform
            } else {
                state.selectedPlatforms - platform
            }
            // If PC is not selected, then the pc stores list should be empty
            val pcStores = if (gameAttributeRepository.isPCPlatform(updatedPlatformSelections))
                state.selectedStores else emptySet()
            state.copy(selectedPlatforms = updatedPlatformSelections, selectedStores = pcStores)
        }
    }

    fun isPcPlatform(platformModels: Set<PlatformModel>): Boolean = gameAttributeRepository.isPCPlatform(platformModels)

    fun updatePcStoreSelections(store: PCStoreModel, selected: Boolean) {
        _selectionsState.update { state ->
            val updatedStoreSelections = if (selected) {
                state.selectedStores + store
            } else {
                state.selectedStores - store
            }
            state.copy(selectedStores = updatedStoreSelections)
        }
    }

    fun updateProgressSelection(progress: GameProgressModel) {
        _selectionsState.update { state ->
            state.copy(selectedProgressOption = progress)
        }
    }

    fun addNewGame() {
        viewModelScope.launch {
            val gameSearchVal = _gameDetailState.value.data ?: return@launch

            val userSelections = _selectionsState.value

            val currentTime = Clock.System.now()

            val gameEntity: LibraryGameEntity = LibraryGameEntity(
                gameId = gameSearchVal.id.toLong(),
                name = gameSearchVal.name,
                timeToBeat = gameSearchVal.timeToBeat ?: "0h",
                summary = gameSearchVal.summary,
                coverUrl = gameSearchVal.coverURL,
                isOwned = userSelections.isOwned,
                gameProgress = userSelections.selectedProgressOption.progressName,
                addedAt = currentTime.toEpochMilliseconds()
            )

            val platformsList = userSelections.selectedPlatforms.toList()
            val storesList = if(gameAttributeRepository.isPCPlatform(userSelections.selectedPlatforms)) userSelections.selectedStores.toList() else emptyList()
            if (backlogTrackrDBRepository.checkIfGameExistsInLibrary(gameEntity.gameId)) {
                _gameAddEvent.emit(GameAddEvent(message = "Game already exists in library"))
            } else {
                backlogTrackrDBRepository.addLibraryGame(
                    game = gameEntity,
                    platforms = platformsList.map { it.platformName },
                    stores = storesList.map { it.pcStoreName }
                )
                _gameAddEvent.emit(GameAddEvent(message = "Game added to library"))
            }
        }
    }
}

data class UserSelectionsState(
    val availablePlatforms: Set<PlatformModel> = emptySet(),
    val availablePcStores: Set<PCStoreModel> = emptySet(),
    val availableProgressOptions: Set<GameProgressModel> = emptySet(),
    val isOwned: Boolean = true,
    val selectedPlatforms: Set<PlatformModel> = emptySet(),
    val selectedStores: Set<PCStoreModel> = emptySet(),
    val selectedProgressOption: GameProgressModel = DefaultGameProgress.NOT_STARTED.toGameProgressModel()
)

data class GameAddEvent (
    val message: String = ""
)
