package com.x3vo.backlogtrackr.ui.up_next

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.x3vo.backlogtrackr.utils.AppDimensions

@Composable
internal fun UpNextEmptySection(message: String) {
    Text(
        text = message,
        modifier = Modifier.fillMaxWidth().padding(AppDimensions.paddingMedium),
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
internal fun UpNextDropTarget(message: String) {
    Text(
        text = message,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.medium)
            .padding(vertical = AppDimensions.paddingMedium)
    )
}
