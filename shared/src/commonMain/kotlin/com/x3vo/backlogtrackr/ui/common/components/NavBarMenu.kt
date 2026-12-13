package com.x3vo.backlogtrackr.ui.common.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import backlogtrackr.shared.generated.resources.Res
import backlogtrackr.shared.generated.resources.menu
import com.x3vo.backlogtrackr.navigation.NavigationScreen
import com.x3vo.backlogtrackr.ui.up_next.UpNextScreen
import com.x3vo.backlogtrackr.utils.AppDimensions
import org.jetbrains.compose.resources.painterResource

@Composable
fun NavBarMenu(
    popupExpanded: Boolean,
    handleMenuNavigation: (NavigationScreen) -> Unit,
    onPopupExpandedChange: (Boolean) -> Unit
) {
    Box(contentAlignment = Alignment.Center){
        val icon = Res.drawable.menu
        Icon(painter = painterResource(icon), contentDescription = null)
        if (popupExpanded) {
            Popup(
                alignment = Alignment.TopCenter,
                offset = IntOffset(x = 0, y = with(LocalDensity.current) {(-70).dp.roundToPx()}),
                onDismissRequest = { onPopupExpandedChange(false) },
                properties = PopupProperties(focusable = true)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    shadowElevation = 6.dp,
                    tonalElevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier.padding(AppDimensions.paddingSmall),
                        verticalArrangement = Arrangement.spacedBy(AppDimensions.paddingSmall)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onPopupExpandedChange(false)
                                    handleMenuNavigation(NavigationScreen.UpNextScreen)
                                }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "Up Next"
                            )
                        }

                    }
                }
            }

        }
    }
}