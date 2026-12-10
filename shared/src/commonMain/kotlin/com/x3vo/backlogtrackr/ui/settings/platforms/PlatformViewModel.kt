package com.x3vo.backlogtrackr.ui.settings.platforms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.x3vo.backlogtrackr.room.BacklogTrackrDBRepository
import com.x3vo.backlogtrackr.room.game_attribute_settings.GameAttributeRepository
import com.x3vo.backlogtrackr.room.game_attribute_settings.PlatformModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlatformViewModel(
    private val gameAttributeRepository: GameAttributeRepository,
    private val repository: BacklogTrackrDBRepository
) : ViewModel() {

    val platforms: StateFlow<Set<PlatformModel>> = gameAttributeRepository.customPlatforms
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = setOf()
        )

    fun addPlatform(name: String) {
        if (name.isBlank())
            return
        viewModelScope.launch {
            repository.addPlatform(name)
        }
    }

    fun deletePlatform(name: String) {
        if (name.isBlank())
            return
        viewModelScope.launch {
            repository.deletePlatform(name)
        }
    }

    fun resetPlatforms() {
        viewModelScope.launch {
            repository.resetPlatforms()
        }
    }

}
