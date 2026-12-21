package com.x3vo.backlogtrackr.ui.ratings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import backlogtrackr.shared.generated.resources.Res
import backlogtrackr.shared.generated.resources.ic_broken_image
import backlogtrackr.shared.generated.resources.loading_img
import backlogtrackr.shared.generated.resources.star
import coil3.compose.AsyncImage
import com.x3vo.backlogtrackr.domain.model.RatedGameModel
import com.x3vo.backlogtrackr.utils.AppColors
import com.x3vo.backlogtrackr.utils.AppDimensions
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun RatedGameCard(game: RatedGameModel, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(AppDimensions.paddingSmall),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppDimensions.paddingSmall)
        ) {
            AsyncImage(
                model = game.coverUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                placeholder = painterResource(Res.drawable.loading_img),
                error = painterResource(Res.drawable.ic_broken_image),
                modifier = Modifier.width(AppDimensions.ratedGameCoverWidth)
                    .aspectRatio(0.75f)
                    .clip(MaterialTheme.shapes.small)
            )
            Text(
                text = game.name,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            Icon(
                painter = painterResource(Res.drawable.star),
                contentDescription = "Rating",
                tint = AppColors.selectedStar
            )
            Text(text = "${game.rating}/10", style = MaterialTheme.typography.labelLarge)
        }
    }
}
