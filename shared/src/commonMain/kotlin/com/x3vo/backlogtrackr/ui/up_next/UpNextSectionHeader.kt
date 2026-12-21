package com.x3vo.backlogtrackr.ui.up_next

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.x3vo.backlogtrackr.utils.AppDimensions

@Composable
internal fun UpNextSectionHeader(title: String, count: Int) {
    Text(
        text = "$title ($count)",
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(vertical = AppDimensions.paddingSmall)
            .semantics { heading() }
    )
}
