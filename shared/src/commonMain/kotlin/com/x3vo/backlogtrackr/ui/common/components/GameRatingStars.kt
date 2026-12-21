package com.x3vo.backlogtrackr.ui.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import backlogtrackr.shared.generated.resources.Res
import backlogtrackr.shared.generated.resources.star
import com.x3vo.backlogtrackr.utils.AppColors
import com.x3vo.backlogtrackr.utils.AppDimensions
import org.jetbrains.compose.resources.painterResource

@Composable
fun GameRatingStars(
    rating: Int?,
    onRatingSelected: (Int?) -> Unit
) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth().height(AppDimensions.ratingRowHeight)
        ) {
            Text(
                text = "Your Rating",
                style = MaterialTheme.typography.bodyLarge
            )
            if (rating != null) {
                TextButton(onClick = { onRatingSelected(null) }) {
                    Text("Clear Rating")
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth().selectableGroup()) {
            for (star in 1..10) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(AppDimensions.ratingRowHeight)
                        .selectable(
                            selected = rating == star,
                            role = Role.RadioButton,
                            onClick = { onRatingSelected(star) }
                        )
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.star),
                        contentDescription = "$star out of 10",
                        tint = if (star <= (rating ?: 0)) {
                            AppColors.selectedStar
                        } else {
                            AppColors.unselectedStar
                        },
                        modifier = Modifier.size(AppDimensions.ratingStarSize)
                    )
                }
            }
        }
    }
}
