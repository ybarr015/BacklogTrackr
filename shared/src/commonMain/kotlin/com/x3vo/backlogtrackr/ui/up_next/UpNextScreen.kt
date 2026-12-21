package com.x3vo.backlogtrackr.ui.up_next

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.x3vo.backlogtrackr.domain.model.LibraryGameDetailModel
import com.x3vo.backlogtrackr.ui.common.screen.ScreenWithBackNav
import com.x3vo.backlogtrackr.utils.AppDimensions
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.viewmodel.koinViewModel
import sh.calvin.reorderable.rememberReorderableLazyListState


@Composable
fun UpNextScreen(
    viewModel: UpNextViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.messages.collectLatest { message ->
            val result = snackbarHostState.showSnackbar(
                message = message.text,
                actionLabel = message.undo?.let { "Undo" },
                duration = androidx.compose.material3.SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                message.undo?.invoke()
            }
        }
    }

    UpNextScreenContent(
        uiState = uiState,
        onMoveQueueGame = viewModel::moveQueueGame,
        onMoveCurrentlyPlayingGame = viewModel::moveCurrentlyPlayingGame,
        onMoveFromCurrentlyPlayingToQueue = viewModel::moveFromCurrentlyPlayingToQueue,
        onMoveFromQueueToCurrentlyPlaying = viewModel::moveFromQueueToCurrentlyPlaying,
        onRemove = viewModel::removeFromQueue,
        onShuffle = viewModel::shuffleQueue,
        onAddRandom = viewModel::addRandomGame,
        snackbarHostState = snackbarHostState,
        modifier = modifier
    )
}

@Composable
private fun UpNextScreenContent(
    uiState: UpNextUiState,
    onMoveQueueGame: (gameId: Long, oldPosition: Int, newPosition: Int) -> Unit,
    onMoveCurrentlyPlayingGame: (gameId: Long, oldPosition: Int, newPosition: Int) -> Unit,
    onMoveFromCurrentlyPlayingToQueue: (game: LibraryGameDetailModel, position: Int) -> Unit,
    onMoveFromQueueToCurrentlyPlaying: (game: LibraryGameDetailModel, position: Int) -> Unit,
    onRemove: (LibraryGameDetailModel) -> Unit,
    onShuffle: () -> Unit,
    onAddRandom: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val lazyListState = rememberLazyListState()

    val dragState = rememberUpNextDragState(
        databaseCurrentlyPlayingGames = uiState.currentlyPlayingGames,
        databaseQueueGames = uiState.queueGames
    )

    val reorderableLazyListState = rememberReorderableLazyListState(lazyListState) { draggedItem, targetItem ->
        //grab where the target is
        dragState.previewMove(draggedItem.key, targetItem.key)
    }

    val onDragStopped = {
        dragState.finishDrag(
            onMoveQueueGame = onMoveQueueGame,
            onMoveCurrentlyPlayingGame = onMoveCurrentlyPlayingGame,
            onMoveFromCurrentlyPlayingToQueue = onMoveFromCurrentlyPlayingToQueue,
            onMoveFromQueueToCurrentlyPlaying = onMoveFromQueueToCurrentlyPlaying
        )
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
        } else {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(AppDimensions.paddingSmall),
                verticalArrangement = Arrangement.spacedBy(AppDimensions.paddingSmall)
            ) {
                currentlyPlayingSection(
                    games = dragState.uiCurrentlyPlayingGames,
                    hasQueuedGames = uiState.queueGames.isNotEmpty(),
                    wasEmpty = uiState.currentlyPlayingGames.isEmpty(),
                    reorderableLazyListState = reorderableLazyListState,
                    isDragging = dragState.isDragging,
                    onDragStart = dragState::startDrag,
                    onDragStopped = onDragStopped
                )

                queueSection(
                    games = dragState.uiQueueGames,
                    uiState = uiState,
                    reorderableLazyListState = reorderableLazyListState,
                    draggedGameId = dragState.draggedGameId,
                    onDragStart = dragState::startDrag,
                    onDragStopped = onDragStopped,
                    onRemove = onRemove,
                    onShuffle = onShuffle,
                    onAddRandom = onAddRandom
                )
            }
        }
    }
}

@Composable
@PreviewScreenSizes
private fun UpNextScreenPreview() {
    UpNextScreenContent(
        uiState = UpNextUiState(
            currentlyPlayingGames = listOf(LibraryGameDetailModel(gameId = 1, name = "Hollow Knight")),
            queueGames = listOf(
                LibraryGameDetailModel(gameId = 2, name = "The Witcher 3"),
                LibraryGameDetailModel(gameId = 3, name = "Persona 5")
            ),
            hasLibraryGames = true,
            canAddRandom = true,
            isLoading = false
        ),
        onMoveQueueGame = { _, _, _ -> },
        onMoveCurrentlyPlayingGame = { _, _, _ -> },
        onMoveFromCurrentlyPlayingToQueue = { _, _ -> },
        onMoveFromQueueToCurrentlyPlaying = { _, _ -> },
        onRemove = {},
        onShuffle = {},
        onAddRandom = {},
        snackbarHostState = remember { SnackbarHostState() }
    )
}
