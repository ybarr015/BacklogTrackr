package com.x3vo.backlogtrackr.ui.ratings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import backlogtrackr.shared.generated.resources.star
import com.x3vo.backlogtrackr.domain.model.RatedGameModel
import com.x3vo.backlogtrackr.ui.common.screen.ScreenWithScaffold
import com.x3vo.backlogtrackr.utils.AppDimensions
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RatingsScreen(
    onGameClick: (Long) -> Unit,
    viewModel: RatingsViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    RatingsScreenContent(
        uiState = uiState,
        onSortSelected = viewModel::updateSortOption,
        onGameClick = onGameClick,
        modifier = modifier
    )
}

@Composable
private fun RatingsScreenContent(
    uiState: RatingsUiState,
    onSortSelected: (RatingSortOption) -> Unit,
    onGameClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    ScreenWithScaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Ratings") },
                actions = {
                    if (uiState.games.isNotEmpty()) {
                        RatingSortMenu(uiState.selectedSortOption, onSortSelected)
                    }
                }
            )
        }
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            when {
                uiState.isLoading -> CircularProgressIndicator()
                uiState.games.isEmpty() -> Text(
                    text = "No ratings yet. Open a game in your Library, select a star, and tap Save Changes.",
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(AppDimensions.paddingMedium)
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(AppDimensions.paddingSmall),
                    verticalArrangement = Arrangement.spacedBy(AppDimensions.paddingSmall)
                ) {
                    items(uiState.games, key = { it.gameId }) { game ->
                        RatedGameCard(game, onClick = { onGameClick(game.gameId) })
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun RatingsScreenPreview() {
    RatingsScreenContent(
        uiState = RatingsUiState(
            games = listOf(RatedGameModel(1L, "Hollow Knight", "", 9, 0L)),
            isLoading = false
        ),
        onSortSelected = {},
        onGameClick = {}
    )
}
