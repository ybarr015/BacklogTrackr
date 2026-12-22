package com.x3vo.backlogtrackr.room.game_history

import com.x3vo.backlogtrackr.domain.model.LibraryGameSelections

internal fun getGameHistoryChanges(
    saved: LibraryGameSelections,
    updated: LibraryGameSelections
): List<GameHistoryChange> = buildList {
    if (saved.progress != updated.progress) {
        add(
            GameHistoryChange(
                changeType = GameHistoryChangeType.PROGRESS_CHANGED,
                previousValue = saved.progress.progressName,
                newValue = updated.progress.progressName
            )
        )
    }

    if (saved.isOwned != updated.isOwned) {
        add(
            GameHistoryChange(
                changeType = GameHistoryChangeType.OWNERSHIP_CHANGED,
                previousValue = saved.isOwned.toString(),
                newValue = updated.isOwned.toString()
            )
        )
    }

    val addedPlatforms = updated.platforms - saved.platforms
    val removedPlatforms = saved.platforms - updated.platforms

    for (platform in addedPlatforms) {
        add(
            GameHistoryChange(
                changeType = GameHistoryChangeType.PLATFORM_ADDED,
                newValue = platform.platformName
            )
        )
    }

    for (platform in removedPlatforms) {
        add(
            GameHistoryChange(
                changeType = GameHistoryChangeType.PLATFORM_REMOVED,
                previousValue = platform.platformName
            )
        )
    }

    val addedPcStores = updated.stores - saved.stores
    val removedPcStores = saved.stores - updated.stores

    for (store in addedPcStores) {
        add(
            GameHistoryChange(
                changeType = GameHistoryChangeType.PC_STORE_ADDED,
                newValue = store.pcStoreName
            )
        )
    }

    for (store in removedPcStores) {
        add(
            GameHistoryChange(
                changeType = GameHistoryChangeType.PC_STORE_REMOVED,
                previousValue = store.pcStoreName
            )
        )
    }

    if (saved.rating != updated.rating) {
        val ratingChange = when {
            saved.rating == null -> GameHistoryChangeType.RATING_ADDED
            updated.rating == null -> GameHistoryChangeType.RATING_REMOVED
            else -> GameHistoryChangeType.RATING_CHANGED
        }
        add(
            GameHistoryChange(
                changeType = ratingChange,
                previousValue = saved.rating?.toString(),
                newValue = updated.rating?.toString()
            )
        )
    }

    if (saved.notes != updated.notes) {
        when {
            saved.notes.isBlank() && updated.notes.isBlank() -> Unit
            saved.notes.isBlank() -> add(GameHistoryChange(GameHistoryChangeType.NOTES_ADDED))
            updated.notes.isBlank() -> add(GameHistoryChange(GameHistoryChangeType.NOTES_REMOVED))
            else -> add(GameHistoryChange(GameHistoryChangeType.NOTES_UPDATED))
        }
    }

    // The game is queued only if the queue option is selected and progress is not In Progress.
    // Switching to In Progress removes the game even if the checkbox is still selected.
    val willBeQueued = updated.isQueued && updated.showQueueOption

    // Record an addition if the game went from unqueued to queued, or a removal for the reverse.
    // Skip queue history if membership stayed the same.
    if (saved.isQueued != willBeQueued) {
        val queueChange = if (willBeQueued) {
            GameHistoryChangeType.QUEUE_ADDED
        } else {
            GameHistoryChangeType.QUEUE_REMOVED
        }
        add(GameHistoryChange(queueChange))
    }
}
