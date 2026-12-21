package com.x3vo.backlogtrackr.ui.common.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import backlogtrackr.shared.generated.resources.Res
import backlogtrackr.shared.generated.resources.menu
import com.x3vo.backlogtrackr.navigation.NavigationScreen
import com.x3vo.backlogtrackr.utils.AppDimensions
import org.jetbrains.compose.resources.painterResource

@Composable
fun NavBarMenu(
    popupExpanded: Boolean,
    handleMenuNavigation: (NavigationScreen) -> Unit,
    onPopupExpandedChange: (Boolean) -> Unit
) {
    Box {
        Icon(
            painter = painterResource(Res.drawable.menu),
            contentDescription = "Menu",
            modifier = Modifier.size(AppDimensions.navMenuIconSize)
        )
        DropdownMenu(
            expanded = popupExpanded,
            modifier = Modifier.width(AppDimensions.navMenuWidth),
            shape = RoundedCornerShape(AppDimensions.navMenuCornerRadius),
            offset = DpOffset(
                x = (AppDimensions.navMenuIconSize - AppDimensions.navMenuWidth) / 2,
                y = AppDimensions.paddingMedium
            ),
            onDismissRequest = { onPopupExpandedChange(false) }
        ) {
            DropdownMenuItem(
                text = {
                    Text(
                        text = "Up Next",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                },
                onClick = {
                    onPopupExpandedChange(false)
                    handleMenuNavigation(NavigationScreen.UpNextScreen)
                }
            )
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = AppDimensions.paddingMedium)
            )
            DropdownMenuItem(
                text = {
                    Text(
                        text = "Ratings",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                },
                onClick = {
                    onPopupExpandedChange(false)
                    handleMenuNavigation(NavigationScreen.RatingsScreen)
                }
            )
        }
    }
}
