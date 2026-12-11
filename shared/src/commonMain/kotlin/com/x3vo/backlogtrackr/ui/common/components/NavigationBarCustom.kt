package com.x3vo.backlogtrackr.ui.common.components

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import backlogtrackr.shared.generated.resources.Res
import backlogtrackr.shared.generated.resources.search_24px
import backlogtrackr.shared.generated.resources.sports_esports_24px
import com.x3vo.backlogtrackr.navigation.NavigationScreen
import org.jetbrains.compose.resources.painterResource

@Composable
fun NavigationBarCustom(
    currentDestination: NavigationScreen,
    handleNavBarNavigation: (NavigationScreen) -> Unit
) {

    val libraryScreen = NavigationScreen.navBarRoutes[0]
    val searchScreen = NavigationScreen.navBarRoutes[1]
    val menuScreen = NavigationScreen.navBarRoutes[2]


    var isMenuSelected = false //todo: make sure the menu item is selected when in one of these screens
    var popupExpanded by rememberSaveable{ mutableStateOf(false) }

    NavigationBar(
        windowInsets = NavigationBarDefaults.windowInsets
    ) {

        NavigationBarItem(
            selected = libraryScreen == currentDestination,
            onClick = { handleNavBarNavigation(libraryScreen) },
            icon = {
                val icon = Res.drawable.sports_esports_24px
                Icon(painter = painterResource(icon), contentDescription = null)
            },
            label = {
                var navBarText = "Library"
                Text(navBarText)
            }
        )



        NavigationBarItem(
            selected = isMenuSelected,
            onClick = { popupExpanded = !popupExpanded },
            icon = {
                NavBarMenu(
                    popupExpanded = popupExpanded,
                    onPopupExpandedChange = {
                        popupExpanded = it
                    }
                )
            },
            label = {
                var navBarText = ""
                Text(navBarText)
            }
        )


        NavigationBarItem(
            selected = searchScreen == currentDestination,
            onClick = { handleNavBarNavigation(searchScreen) },
            icon = {
                val icon = Res.drawable.search_24px
                Icon(painter = painterResource(icon), contentDescription = null)
            },
            label = {
                var navBarText = "Add Games"
                Text(navBarText)
            }
        )



    }
}