package com.x3vo.backlogtrackr.ui.ratings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.x3vo.backlogtrackr.domain.model.RatedGameModel
import com.x3vo.backlogtrackr.room.BacklogTrackrDBRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class RatingsViewModel(
    repository: BacklogTrackrDBRepository
) : ViewModel() {

    private val selectedSortOption = MutableStateFlow(RatingSortOption.RECENTLY_RATED)

    val uiState = combine(
        repository.ratedGamesFlow,
        selectedSortOption
    ) { games, sortOption ->
        val sortedGames = when (sortOption) {
            RatingSortOption.RECENTLY_RATED -> games.sortedByDescending { it.ratedAt }
            RatingSortOption.HIGHEST_RATED -> games.sortedByDescending { it.rating }
            RatingSortOption.LOWEST_RATED -> games.sortedBy { it.rating }
            RatingSortOption.ALPHABETICAL -> games.sortedBy { it.name.lowercase() }
        }

        RatingsUiState(
            games = sortedGames,
            selectedSortOption = sortOption,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RatingsUiState()
    )

    fun updateSortOption(sortOption: RatingSortOption) {
        selectedSortOption.value = sortOption
    }
}

data class RatingsUiState(
    val games: List<RatedGameModel> = emptyList(),
    val selectedSortOption: RatingSortOption = RatingSortOption.RECENTLY_RATED,
    val isLoading: Boolean = true
)

enum class RatingSortOption(val label: String) {
    RECENTLY_RATED("Recently rated"),
    HIGHEST_RATED("Highest rated"),
    LOWEST_RATED("Lowest rated"),
    ALPHABETICAL("Alphabetical")
}
