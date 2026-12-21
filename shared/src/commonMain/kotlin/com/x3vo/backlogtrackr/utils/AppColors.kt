package com.x3vo.backlogtrackr.utils

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object AppColors {
    val selectedStar = Color(0xFFFFD700)
    val unselectedStar: Color
        @Composable get() = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
}
