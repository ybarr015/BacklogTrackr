package com.x3vo.backlogtrackr.ui.up_next

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.x3vo.backlogtrackr.domain.model.LibraryGameDetailModel
import com.x3vo.backlogtrackr.room.BacklogTrackrDBRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class UpNextViewModel(
    private val dbRepository: BacklogTrackrDBRepository
) : ViewModel() {
    val upNextStateFlow: StateFlow<List<LibraryGameDetailModel>> =
        dbRepository.upNextGames.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onOrderChanged(reorderedList: List<LibraryGameDetailModel>) {
        viewModelScope.launch {
            dbRepository.updateUpNextOrder(reorderedList.map { it.gameId })
        }
    }

}