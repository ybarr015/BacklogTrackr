package com.x3vo.backlogtrackr.ui.up_next

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import com.x3vo.backlogtrackr.utils.AppDimensions

@Composable
internal fun QueueSwipeContainer(
    enabled: Boolean,
    onRemove: () -> Unit,
    content: @Composable () -> Unit
) {
    // Keep the handle composed during transfers. Undo must get a fresh, settled card.
    val state = remember { //keeps the state of the swipe to delete
        SwipeToDismissBoxState(
            initialValue = SwipeToDismissBoxValue.Settled,
            //threshold to delete is 35 %
            positionalThreshold = { width -> width * 0.35f }
        )
    }

    //tracks the device right to left orientation
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    SwipeToDismissBox(
        state = state,
        gesturesEnabled = enabled,
        //makes sure the drag is always right to left
        enableDismissFromStartToEnd = enabled && rtl,
        enableDismissFromEndToStart = enabled && !rtl,
        modifier = Modifier.semantics {
            if (enabled) { // accessibility action if user cant swipe
                customActions = listOf(CustomAccessibilityAction("Remove from Queue") {
                    onRemove()
                    true
                })
            }
        },
        onDismiss = { if (enabled) onRemove() },
        backgroundContent = {
            if (state.dismissDirection != SwipeToDismissBoxValue.Settled) {
                Box(
                    modifier = Modifier.fillMaxSize()
                        .background(MaterialTheme.colorScheme.errorContainer, MaterialTheme.shapes.medium)
                        .padding(horizontal = AppDimensions.paddingMedium),
                    contentAlignment = AbsoluteAlignment.CenterRight
                ) {
                    Text("Remove", color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
        }
    ) {
        content()
    }
}
