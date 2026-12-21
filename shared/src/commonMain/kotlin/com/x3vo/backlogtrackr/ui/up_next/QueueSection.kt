package com.x3vo.backlogtrackr.ui.up_next

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyListScope
import com.x3vo.backlogtrackr.utils.AppDimensions
import androidx.compose.foundation.layout.Arrangement
import com.x3vo.backlogtrackr.domain.model.LibraryGameDetailModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.DefaultGameProgress
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.ReorderableLazyListState

internal const val QUEUE_BOUNDARY = "queueHeader"
internal const val EMPTY_QUEUE = "empty-queue"

internal fun LazyListScope.queueSection(
    games: List<LibraryGameDetailModel>,
    uiState: UpNextUiState,
    reorderableLazyListState: ReorderableLazyListState,
    draggedGameId: Long?,
    onDragStart: (Long) -> Unit,
    onDragStopped: () -> Unit,
    onRemove: (LibraryGameDetailModel) -> Unit,
    onShuffle: () -> Unit,
    onAddRandom: () -> Unit
) {
    val isDragging = draggedGameId != null
    // Acts as a boundary that can be used as a drop target when dragging across lists
    item(key = QUEUE_BOUNDARY) {
        ReorderableItem(state = reorderableLazyListState, key = QUEUE_BOUNDARY) {
            Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.paddingSmall)) {
                UpNextSectionHeader("Queue", games.size)
                QueueActions(
                    canShuffle = !isDragging && games.size > 1,
                    canAddRandom = !isDragging && uiState.canAddRandom,
                    onShuffle = onShuffle,
                    onAddRandom = onAddRandom
                )
            }
        }
    }

    if (games.isEmpty() && (!isDragging || uiState.queueGames.isEmpty())) {
        item(key = EMPTY_QUEUE) {
            ReorderableItem(state = reorderableLazyListState, key = EMPTY_QUEUE) {
                if (isDragging) {
                    UpNextDropTarget("Drop here to pause and queue")
                } else {
                    val message = when {
                        !uiState.hasLibraryGames -> "Add a game to your library to start your queue."
                        uiState.canAddRandom -> "In your library, check “Include in Up Next queue” and save, or tap “Add random” here."
                        else -> "Drag a game here to pause it and add it to your queue."
                    }
                    UpNextEmptySection(message)
                }
            }
        }
    }

    draggableGameItems(
        games = games,
        reorderableLazyListState = reorderableLazyListState,
        onDragStart = onDragStart,
        onDragStopped = onDragStopped,
        onRemove = if (isDragging) null else onRemove,
        progressLabel = { game ->
            val movingFromPlaying = game.gameId == draggedGameId &&
                uiState.currentlyPlayingGames.any { it.gameId == game.gameId }
            if (movingFromPlaying) DefaultGameProgress.PAUSED.progressName else game.progressOption.progressName
        }
    )
}
