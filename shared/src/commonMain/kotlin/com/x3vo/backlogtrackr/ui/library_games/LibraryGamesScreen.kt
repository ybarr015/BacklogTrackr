package com.x3vo.backlogtrackr.ui.library_games

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import backlogtrackr.shared.generated.resources.Res
import backlogtrackr.shared.generated.resources.search_24px
import com.x3vo.backlogtrackr.domain.model.LibraryGameDetailModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.GameAttributeRepository
import com.x3vo.backlogtrackr.room.game_attribute_settings.GameProgressModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.GameProgressPreviewSet
import com.x3vo.backlogtrackr.room.game_attribute_settings.PCStoreModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PlatformModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PlatformPreviewSet
import com.x3vo.backlogtrackr.ui.common.components.GameCard
import com.x3vo.backlogtrackr.ui.common.screen.ScreenWithOptionsAndSettings
import com.x3vo.backlogtrackr.utils.AppDimensions
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LibraryGamesScreen(
    handleNavToSearchScreen: () -> Unit = {},
    handleNavToSettingsScreen: () -> Unit = {},
    handleNavToLibraryGameDetailScreen: (Long) -> Unit = {},
    viewModel: LibraryGamesViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val searchKeyword by viewModel.searchKeyword.collectAsStateWithLifecycle()
    val libraryGames by viewModel.filteredLibraryGames.collectAsStateWithLifecycle()
    val filterUiState by viewModel.filterUiState.collectAsStateWithLifecycle()
    LibraryGamesScreenContent(
        searchKeyword = searchKeyword,
        onSearchKeywordUpdate = { viewModel.updateSearchKeyword(it) },
        libraryGames = libraryGames,
        filterUiState = filterUiState,
        handlePlatformFilterSelection = { viewModel.onPlatformFilterSelected(it) },
        handleProgressFilterSelection = { viewModel.onProgressFilterSelected(it) },
        handlePCStoreFilterSelection = { viewModel.onPcStoreFilterSelected(it)},
        isPcSelected = viewModel::isPcSelected,
        isPcSelectedSet = viewModel::isPcSelectedSet,
        handleSortOptionSelection = { viewModel.onSortOptionSelected(sortOption = it) },
        handleOrderOptionSelection = { viewModel.onOrderOptionSelected(orderOption = it) },
        handleNavToSearchScreen = handleNavToSearchScreen,
        handleNavToSettingsScreen = handleNavToSettingsScreen,
        handleNavToLibraryGameDetailScreen = handleNavToLibraryGameDetailScreen,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LibraryGamesScreenContent(
    searchKeyword: String = "",
    onSearchKeywordUpdate: (String) -> Unit = {},
    libraryGames: List<LibraryGameDetailModel>,
    filterUiState: FilterUiState = FilterUiState(),
    handlePlatformFilterSelection: (PlatformModel) -> Unit = {},
    handleProgressFilterSelection: (GameProgressModel) -> Unit = {},
    handlePCStoreFilterSelection: (PCStoreModel) -> Unit = {},
    isPcSelected: (PlatformModel) -> Boolean = {_ -> false},
    isPcSelectedSet: (Set<PlatformModel>) -> Boolean = { _ -> false},
    handleSortOptionSelection: (GameAttributeRepository.SortOptions) -> Unit = {},
    handleOrderOptionSelection: (GameAttributeRepository.OrderOptions) -> Unit = {},
    handleNavToSearchScreen: () -> Unit = {},
    handleNavToSettingsScreen: () -> Unit = {},
    handleNavToLibraryGameDetailScreen: (gameId: Long) -> Unit = {},
    modifier: Modifier = Modifier
) {

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showBottomSheet by rememberSaveable{ mutableStateOf(false) }

    val focusManager = LocalFocusManager.current



    val isFilterActive = filterUiState.selectedPlatformFilters.isNotEmpty() ||
            filterUiState.selectedProgressStateFilters.isNotEmpty() ||
            filterUiState.selectedPcStoreFilters.isNotEmpty()

    ScreenWithOptionsAndSettings(
        title = "Your Games",
        isFilterActive = isFilterActive,
        onFilterButtonClicked = { showBottomSheet = !showBottomSheet },
        onSettingsButtonClicked = handleNavToSettingsScreen,
        modifier = modifier
    ) {

        if (filterUiState.availablePlatforms.isEmpty() || filterUiState.availableProgressStates.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = {
                            focusManager.clearFocus()
                        })
                    }
            ) {
                TextField(
                    value = searchKeyword,
                    onValueChange = onSearchKeywordUpdate,
                    singleLine = true,
                    label = {
                        Text("Search your library games")
                    },
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = AppDimensions.paddingSmall),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            focusManager.clearFocus()
                        }
                    )
                )

                if (libraryGames.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Button(
                            onClick = handleNavToSearchScreen
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(AppDimensions.paddingSmall)
                            ) {
                                Icon(painter = painterResource(Res.drawable.search_24px), contentDescription = "Add Game")
                                Text("Add a game")
                            }
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        verticalArrangement = Arrangement.spacedBy(AppDimensions.paddingSmall),
                        horizontalArrangement = Arrangement.spacedBy(AppDimensions.paddingSmall),
                        columns = GridCells.Adaptive(125.dp),
                        contentPadding = PaddingValues(AppDimensions.paddingSmall)
                    ) {

                        items(items = libraryGames, key = {
                            it.gameId
                        }) { game ->
                            GameCard(
                                coverURL = game.coverUrl,
                                name = game.name,
                                modifier = Modifier.clickable(
                                    onClick = {
                                        handleNavToLibraryGameDetailScreen(game.gameId)
                                    }
                                )
                            )
                        }

                    }
                }
            }
        }

        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState,
                modifier = Modifier.fillMaxWidth()
            ) {
                LibraryGamesFilters(
                    availablePlatforms = filterUiState.availablePlatforms,
                    availablePcStores = filterUiState.availablePcStores,
                    availableProgressStates = filterUiState.availableProgressStates,
                    selectedPlatformFilters = filterUiState.selectedPlatformFilters,
                    selectedPcStoreFilters = filterUiState.selectedPcStoreFilters,
                    selectedProgressFilters = filterUiState.selectedProgressStateFilters,
                    handlePlatformFilterSelection = handlePlatformFilterSelection,
                    handleProgressFilterSelection = handleProgressFilterSelection,
                    handlePCStoreFilterSelection = handlePCStoreFilterSelection,
                    isPcSelected = isPcSelected,
                    isPcSelectedSet = isPcSelectedSet,
                    availableSortOptions = filterUiState.availableSortOptions,
                    availableOrderOptions = filterUiState.availableOrderOptions,
                    selectedSortOption = filterUiState.selectedSortOption,
                    selectedOrderOption = filterUiState.selectedOrderOption,
                    handleSortOptionSelection = handleSortOptionSelection,
                    handleOrderOptionSelection = handleOrderOptionSelection,
                    modifier = Modifier.padding(vertical = AppDimensions.paddingSmall)
                )
            }
        }




    }

}

@Composable
@PreviewScreenSizes
private fun LibraryGamesScreenPreview() {
    LibraryGamesScreenContent(
        libraryGames = listOf(
            LibraryGameDetailModel(
                gameId = 0,
                name = "gameName",
                timeToBeat = "1h",
                summary = "gameSummary",
                isOwned = true,
                coverUrl = "",
                platforms = emptySet(),
                pcStores = emptySet(),
                addedAt = 0
            )
        ),
        filterUiState = FilterUiState(
            availablePlatforms = PlatformPreviewSet,
            availablePcStores = emptySet(),
            availableProgressStates = GameProgressPreviewSet,
            selectedPlatformFilters = emptySet()
        )
    )
}