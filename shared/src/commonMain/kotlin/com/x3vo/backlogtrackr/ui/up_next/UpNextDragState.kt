package com.x3vo.backlogtrackr.ui.up_next

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import com.x3vo.backlogtrackr.domain.model.LibraryGameDetailModel

@Composable
internal fun rememberUpNextDragState(
    databaseCurrentlyPlayingGames: List<LibraryGameDetailModel>,
    databaseQueueGames: List<LibraryGameDetailModel>
): UpNextDragState {
    // keep a local copy in the ui, reset both ui previews together if Room changes either list during a drag.
    return remember(databaseCurrentlyPlayingGames, databaseQueueGames) {
        UpNextDragState(databaseCurrentlyPlayingGames, databaseQueueGames)
    }
}

internal class UpNextDragState(
    // store the lists from the viewmodel
    private val databaseCurrentlyPlayingGames: List<LibraryGameDetailModel>,
    private val databaseQueueGames: List<LibraryGameDetailModel>
) {
    val uiCurrentlyPlayingGames = databaseCurrentlyPlayingGames.toMutableStateList()
    val uiQueueGames = databaseQueueGames.toMutableStateList()

    //stores the game that is being dragged
    var draggedGameId by mutableStateOf<Long?>(null)
        private set

    val isDragging: Boolean
        get() = draggedGameId != null

    fun startDrag(gameId: Long) {
        draggedGameId = gameId
    }

    //move games in the ui lists
    private fun moveCurrentlyPlayingGame(from: Int, to: Int) {
        uiCurrentlyPlayingGames.add(to, uiCurrentlyPlayingGames.removeAt(from))
    }
    private fun moveQueueGame(from: Int, to: Int) {
        uiQueueGames.add(to, uiQueueGames.removeAt(from))
    }

    //move games across lists in the ui
    private fun moveFromQueueToCurrentlyPlaying(from: Int, to: Int) {
        val game = uiQueueGames.removeAt(from)
        uiCurrentlyPlayingGames.add(to, game)
    }

    private fun moveFromCurrentlyPlayingToQueue(from: Int, to: Int) {
        val game = uiCurrentlyPlayingGames.removeAt(from)
        uiQueueGames.add(to, game)
    }

    fun previewMove(draggedItemKey: Any, targetKey: Any) {
        //grab the game id being dragged
        val gameId = draggedGameId ?: return
        //verify the item being dragged has the correct game id of the one we are being targeting
        //and that the game is not being dragged on top of itself, if it is do nothing
        if (draggedItemKey != gameId || targetKey == gameId) return

        // find which list contains the dragged item only one will have an index and the other will be -1
        val draggedQueueIndex = uiQueueGames.indexOfFirst { it.gameId == gameId }
        val draggedPlayingIndex = uiCurrentlyPlayingGames.indexOfFirst { it.gameId == gameId }

        // find which list contains the target location, only one will have a target index and the other will be -1
        val targetQueueIndex = uiQueueGames.indexOfFirst { it.gameId == targetKey }
        val targetPlayingIndex = uiCurrentlyPlayingGames.indexOfFirst { it.gameId == targetKey }

        when { //using the index determine which preview should be shown when dragging

            // if moving within the queue list
            draggedQueueIndex >= 0 && targetQueueIndex >= 0 ->
                moveQueueGame(draggedQueueIndex, targetQueueIndex)

            // if moving within the currently playing list
            draggedPlayingIndex >= 0 && targetPlayingIndex >= 0 ->
                moveCurrentlyPlayingGame(draggedPlayingIndex, targetPlayingIndex)

            // Crossing the Queue header reaches the two slots between the lists.
            draggedQueueIndex >= 0 && targetKey == QUEUE_BOUNDARY ->
                moveFromQueueToCurrentlyPlaying(draggedQueueIndex, uiCurrentlyPlayingGames.size)

            draggedPlayingIndex >= 0 && targetKey == QUEUE_BOUNDARY ->
                moveFromCurrentlyPlayingToQueue(draggedPlayingIndex, 0)

            //if the drag source index is from queue list and moving into the list for the currently playing
            draggedQueueIndex >= 0 && targetPlayingIndex >= 0 ->
                moveFromQueueToCurrentlyPlaying(draggedQueueIndex, targetPlayingIndex)

            //if the drag source index id from currently playing list and moving into the queue list
            draggedPlayingIndex >= 0 && targetQueueIndex >= 0 ->
                moveFromCurrentlyPlayingToQueue(draggedPlayingIndex, targetQueueIndex + 1)

            //if trying to move from queue list into an empty currently playing list
            draggedQueueIndex >= 0 && targetKey == EMPTY_CURRENTLY_PLAYING && uiCurrentlyPlayingGames.isEmpty() ->
                moveFromQueueToCurrentlyPlaying(draggedQueueIndex, 0)
            //if trying to move from currently playing list into an empty queuq list
            draggedPlayingIndex >= 0 && targetKey == EMPTY_QUEUE && uiQueueGames.isEmpty() ->
                moveFromCurrentlyPlayingToQueue(draggedPlayingIndex, 0)
        }
    }

    fun finishDrag(
        onMoveQueueGame: (gameId: Long, oldPosition: Int, newPosition: Int) -> Unit,
        onMoveCurrentlyPlayingGame: (gameId: Long, oldPosition: Int, newPosition: Int) -> Unit,
        onMoveFromCurrentlyPlayingToQueue: (game: LibraryGameDetailModel, position: Int) -> Unit,
        onMoveFromQueueToCurrentlyPlaying: (game: LibraryGameDetailModel, position: Int) -> Unit,
    ) {
        //get the game id from the item that was being dragged, then delete it so its no longer considered being dragged
        val id = draggedGameId ?: return
        draggedGameId = null

        // Find the original position in the saved lists.
        val oldQueueIndex = databaseQueueGames.indexOfFirst { it.gameId == id }
        val oldPlayingIndex = databaseCurrentlyPlayingGames.indexOfFirst { it.gameId == id }

        // Find the final position in the UI lists.
        val newQueueIndex = uiQueueGames.indexOfFirst { it.gameId == id }
        val newPlayingIndex = uiCurrentlyPlayingGames.indexOfFirst { it.gameId == id }

        when {
            //if the move was in the queue list
            oldQueueIndex >= 0 && newQueueIndex >= 0 && oldQueueIndex != newQueueIndex ->
                onMoveQueueGame(id, oldQueueIndex, newQueueIndex)

            //if the move was in the currently playing list
            oldPlayingIndex >= 0 && newPlayingIndex >= 0 && oldPlayingIndex != newPlayingIndex ->
                onMoveCurrentlyPlayingGame(id, oldPlayingIndex, newPlayingIndex)

            //if the move was from queue to currently playing list
            oldQueueIndex >= 0 && newPlayingIndex >= 0 ->
                onMoveFromQueueToCurrentlyPlaying(databaseQueueGames[oldQueueIndex], newPlayingIndex)

            //if the move was from current playing to queue list
            oldPlayingIndex >= 0 && newQueueIndex >= 0 ->
                onMoveFromCurrentlyPlayingToQueue(databaseCurrentlyPlayingGames[oldPlayingIndex], newQueueIndex)
        }
    }
}
