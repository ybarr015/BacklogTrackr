package com.x3vo.backlogtrackr.ui.library_games.game_history

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.x3vo.backlogtrackr.domain.model.GameHistoryModel

@Composable
fun GameHistoryItem(entry: GameHistoryModel) {
    Column {
        Text(
            text = "${entry.formattedDate} · ${entry.formattedTime}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        entry.changes.forEach { change ->
            Text(text = change, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
