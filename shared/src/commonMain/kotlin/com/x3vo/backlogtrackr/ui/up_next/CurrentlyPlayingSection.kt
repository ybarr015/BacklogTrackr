package com.x3vo.backlogtrackr.ui.up_next

import androidx.compose.foundation.lazy.LazyListScope
import com.x3vo.backlogtrackr.domain.model.LibraryGameDetailModel
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.ReorderableLazyListState

internal const val EMPTY_CURRENTLY_PLAYING = "empty-currently-playing"

internal fun LazyListScope.currentlyPlayingSection(
    games: List<LibraryGameDetailModel>,
    hasQueuedGames: Boolean,
    wasEmpty: Boolean,
    reorderableLazyListState: ReorderableLazyListState,
    isDragging: Boolean,
    onDragStart: (Long) -> Unit,
    onDragStopped: () -> Unit
) {
    item(key = "playingHeader") {
        UpNextSectionHeader("In Progress", games.size)
    }

    // Avoid inserting a placeholder above the dragged card when the last game leaves.
    if (games.isEmpty() && (!isDragging || wasEmpty)) {
        item(key = EMPTY_CURRENTLY_PLAYING) {
            ReorderableItem(state = reorderableLazyListState, key = EMPTY_CURRENTLY_PLAYING) {
                if (isDragging) {
                    UpNextDropTarget("Drop here to start playing")
                } else {
                    UpNextEmptySection(
                        message = if (hasQueuedGames) "Drag a game here from your queue to start playing."
                            else "No games in progress. Set a game to In Progress in your library to see it here."
                    )
                }
            }
        }
    }

    draggableGameItems(
        games = games,
        reorderableLazyListState = reorderableLazyListState,
        onDragStart = onDragStart,
        onDragStopped = onDragStopped
    )
}
