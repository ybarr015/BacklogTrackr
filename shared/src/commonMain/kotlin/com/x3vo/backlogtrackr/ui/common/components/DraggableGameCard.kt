package com.x3vo.backlogtrackr.ui.common.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import backlogtrackr.shared.generated.resources.Res
import backlogtrackr.shared.generated.resources.drag_handle
import backlogtrackr.shared.generated.resources.ic_broken_image
import backlogtrackr.shared.generated.resources.loading_img
import coil3.compose.AsyncImage
import com.x3vo.backlogtrackr.App
import com.x3vo.backlogtrackr.utils.AppDimensions
import org.jetbrains.compose.resources.painterResource
import sh.calvin.reorderable.DragGestureDetector
import sh.calvin.reorderable.ReorderableCollectionItemScope

@Composable
fun DraggableGameCard(
    coverURL: String = "",
    name: String = "name",
    scope: ReorderableCollectionItemScope,
    interactionSource: MutableInteractionSource,
    onDragStart: () -> Unit = {},
    onDragStopped: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(AppDimensions.paddingSmall),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppDimensions.paddingSmall)
        ){
            AsyncImage(
                model = coverURL,
                contentDescription = "networkImage",
                modifier = Modifier
                    .width(90.dp)
                    .aspectRatio(0.75f)
                    .clip(RoundedCornerShape(AppDimensions.paddingSmall)),
                contentScale = ContentScale.Crop,
                error = painterResource(Res.drawable.ic_broken_image),
                placeholder = painterResource(Res.drawable.loading_img)
            )
            Text(
                text = name,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {},
                modifier = with(scope) {
                    Modifier.draggableHandle(
                        interactionSource = interactionSource,
                        onDragStarted = {
                            onDragStart()
                        },
                        onDragStopped = {
                            onDragStopped()
                        }
                    )
                }
            ) {
                Icon(painter = painterResource(Res.drawable.drag_handle), contentDescription = "reorder item")
            }
        }

    }
}

private val previewReorderableScope = object : ReorderableCollectionItemScope {
    override fun Modifier.draggableHandle(
        enabled: Boolean,
        interactionSource: MutableInteractionSource?,
        onDragStarted: (startedPosition: Offset) -> Unit,
        onDragStopped: () -> Unit,
        dragGestureDetector: DragGestureDetector
    ): Modifier = this

    override fun Modifier.longPressDraggableHandle(
        enabled: Boolean,
        interactionSource: MutableInteractionSource?,
        onDragStarted: (startedPosition: Offset) -> Unit,
        onDragStopped: () -> Unit
    ): Modifier = this

}

@PreviewScreenSizes
@Composable
private fun DraggableGameCardPreview() {
    DraggableGameCard(
        coverURL = "",
        name = "GameName",
        scope = previewReorderableScope,
        interactionSource = remember { MutableInteractionSource() }
    )
}