package com.x3vo.backlogtrackr.ui.up_next

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.x3vo.backlogtrackr.domain.model.LibraryGameDetailModel
import com.x3vo.backlogtrackr.ui.common.components.DraggableGameCard
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.ReorderableLazyListState

//controls the reorderable games in the up next feature
internal fun LazyListScope.draggableGameItems(
    games: List<LibraryGameDetailModel>,
    reorderableLazyListState: ReorderableLazyListState,
    onDragStart: (Long) -> Unit,
    onDragStopped: () -> Unit,
    onRemove: ((LibraryGameDetailModel) -> Unit)? = null,
    progressLabel: (LibraryGameDetailModel) -> String? = { null }
) {
    items(games, key = { it.gameId }) { game ->
        ReorderableItem(state = reorderableLazyListState, key = game.gameId) {
            //uses remember updated state to read updated values even when there isn't a recomp therefore preventing state data
            val startDrag by rememberUpdatedState(onDragStart)
            val finishDrag by rememberUpdatedState(onDragStopped)
            QueueSwipeContainer(enabled = onRemove != null, onRemove = { onRemove?.invoke(game) }) {
                DraggableGameCard(
                    coverURL = game.coverUrl,
                    name = game.name,
                    progress = progressLabel(game),
                    scope = this,
                    interactionSource = remember { MutableInteractionSource() },
                    onDragStart = { startDrag(game.gameId) },
                    onDragStopped = { finishDrag() }
                )
            }
        }
    }
}
