package com.x3vo.backlogtrackr.ui.up_next

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.x3vo.backlogtrackr.utils.AppDimensions

@Composable
internal fun QueueActions(
    canShuffle: Boolean,
    canAddRandom: Boolean,
    onShuffle: () -> Unit,
    onAddRandom: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppDimensions.paddingSmall)
    ) {
        OutlinedButton(
            onClick = onShuffle,
            enabled = canShuffle,
            modifier = Modifier.weight(1f)
        ) { Text("Shuffle") }
        Button(
            onClick = onAddRandom,
            enabled = canAddRandom,
            modifier = Modifier.weight(1f)
        ) { Text("Add random") }
    }
}
