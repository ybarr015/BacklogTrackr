package com.x3vo.backlogtrackr.ui.up_next

import androidx.lifecycle.ViewModel
import com.x3vo.backlogtrackr.domain.model.LibraryGameDetailModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class UpNextViewModel() : ViewModel() {
    private val _upNextStateFlow: MutableStateFlow<List<LibraryGameDetailModel>> =
        MutableStateFlow(
            listOf(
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
            )
        )
    val upNextStateFlow = _upNextStateFlow.asStateFlow()

    fun onOrderChanged(reorderedList: List<LibraryGameDetailModel>) {
        _upNextStateFlow.value = reorderedList
    }

}