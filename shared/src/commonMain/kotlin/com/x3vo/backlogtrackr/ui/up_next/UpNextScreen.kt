package com.x3vo.backlogtrackr.ui.up_next

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import backlogtrackr.shared.generated.resources.Res
import backlogtrackr.shared.generated.resources.search_24px
import com.x3vo.backlogtrackr.domain.model.LibraryGameDetailModel
import com.x3vo.backlogtrackr.ui.common.components.DraggableGameCard
import com.x3vo.backlogtrackr.ui.common.screen.ScreenWithBackNav
import com.x3vo.backlogtrackr.utils.AppDimensions
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState


@Composable
fun UpNextScreen(
    handleNavToSearchScreen: () -> Unit = {},
    handleNavToLibraryScreen: () -> Unit = {},
    viewModel: UpNextViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.randomPickEvent.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    UpNextScreenContent(
        uiState = uiState,
        handleListUpdate = viewModel::onOrderChanged,
        onShuffle = viewModel::shuffleUpNext,
        onAddRandom = viewModel::addRandomGame,
        handleNavToSearchScreen = handleNavToSearchScreen,
        handleNavToLibraryScreen = handleNavToLibraryScreen,
        snackbarHostState = snackbarHostState,
        modifier = modifier
    )
}

@Composable
private fun UpNextScreenContent(
    uiState: UpNextUiState,
    handleListUpdate: (List<LibraryGameDetailModel>) -> Unit,
    onShuffle: () -> Unit,
    onAddRandom: () -> Unit,
    handleNavToSearchScreen: () -> Unit = {},
    handleNavToLibraryScreen: () -> Unit = {},
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val lazyListState = rememberLazyListState()
    var uiGameList by remember { mutableStateOf(uiState.upNextGames) }
    var isDragging by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.upNextGames, isDragging) {
        if (!isDragging) {
            uiGameList = uiState.upNextGames
        }
    }

    val reorderableLazyListState = rememberReorderableLazyListState(
        lazyListState
    ) { from, to ->
        isDragging = true
        uiGameList = uiGameList.toMutableList().apply {
            add(to.index, removeAt(from.index))
        }
    }

    ScreenWithBackNav(
        title = "Up Next",
        canNavBack = false,
        navButtonEnabled = false,
        snackBarHostState = snackbarHostState,
        modifier = modifier
    ) {
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (uiState.upNextGames.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(AppDimensions.paddingMedium),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppDimensions.paddingMedium, Alignment.CenterVertically)
            ) {
                if (uiState.hasLibraryGames) {
                    Text(
                        text = "No games in Up Next!\nMark games as 'In Progress' in your library to see them here.",
                        textAlign = TextAlign.Center
                    )
                    if (uiState.canAddRandom) {
                        Button(onClick = onAddRandom) { Text("Add random") }
                    }
                    OutlinedButton(onClick = handleNavToLibraryScreen) { Text("Go to Library") }
                } else {
                    Text(
                        text = "Your library is empty. Add games to start building your Up Next list!",
                        textAlign = TextAlign.Center
                    )
                    Button(onClick = handleNavToSearchScreen) {
                        Icon(
                            painter = painterResource(Res.drawable.search_24px),
                            contentDescription = null,
                            modifier = Modifier.padding(end = AppDimensions.paddingSmall)
                        )
                        Text("Add a game")
                    }
                }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = AppDimensions.paddingSmall),
                    horizontalArrangement = Arrangement.spacedBy(AppDimensions.paddingSmall)
                ) {
                    OutlinedButton(
                        onClick = onShuffle,
                        enabled = !isDragging && uiState.upNextGames.size > 1,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Shuffle")
                    }
                    Button(
                        onClick = onAddRandom,
                        enabled = !isDragging && uiState.canAddRandom,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Add random")
                    }
                }

                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(AppDimensions.paddingSmall),
                    verticalArrangement = Arrangement.spacedBy(AppDimensions.paddingSmall)
                ) {
                    items(uiGameList, key = { it.gameId }) { game ->
                        ReorderableItem(
                            state = reorderableLazyListState,
                            key = game.gameId
                        ) {
                            val interactionSource = remember { MutableInteractionSource() }
                            DraggableGameCard(
                                game.coverUrl,
                                name = game.name,
                                scope = this,
                                interactionSource = interactionSource,
                                onDragStart = {
                                    isDragging = true
                                },
                                onDragStopped = {
                                    isDragging = false
                                    handleListUpdate(uiGameList)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
@PreviewScreenSizes
private fun UpNextScreenPreview() {
    UpNextScreenContent(
        uiState = UpNextUiState(
            upNextGames = listOf(
                LibraryGameDetailModel(
                    gameId = 0,
                    name = "gameName1",
                    timeToBeat = "1h",
                    summary = "gameSummary",
                    isOwned = true,
                    coverUrl = "",
                    platforms = emptySet(),
                    pcStores = emptySet(),
                    addedAt = 0
                ),
                LibraryGameDetailModel(
                    gameId = 1,
                    name = "gameName2",
                    timeToBeat = "1h",
                    summary = "gameSummary",
                    isOwned = true,
                    coverUrl = "",
                    platforms = emptySet(),
                    pcStores = emptySet(),
                    addedAt = 0
                )
            ),
            hasLibraryGames = true,
            canAddRandom = true,
            isLoading = false
        ),
        handleListUpdate = {},
        onShuffle = {},
        onAddRandom = {},
        snackbarHostState = remember { SnackbarHostState() }
    )
}
