package com.x3vo.backlogtrackr.ui.library_games.game_history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.x3vo.backlogtrackr.domain.model.GameHistoryModel
import com.x3vo.backlogtrackr.utils.AppDimensions

@Composable
fun GameHistorySection(
    gameHistory: List<GameHistoryModel>,
    historyListState: LazyListState
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.paddingSmall)) {
        Text(
            text = "Game History",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.semantics { heading() }
        )
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            if (gameHistory.isEmpty()) {
                Text(
                    text = "No history yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(AppDimensions.paddingMedium)
                )
            } else {
                LazyColumn(
                    state = historyListState,
                    modifier = Modifier.fillMaxWidth().heightIn(max = AppDimensions.gameHistoryMaxHeight),
                    contentPadding = PaddingValues(AppDimensions.paddingMedium),
                    verticalArrangement = Arrangement.spacedBy(AppDimensions.paddingMedium)
                ) {
                    items(gameHistory, key = { it.historyId }) { entry ->
                        GameHistoryItem(entry)
                    }
                }
            }
        }
    }
}
