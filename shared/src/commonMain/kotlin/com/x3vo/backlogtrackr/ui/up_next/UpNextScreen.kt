package com.x3vo.backlogtrackr.ui.up_next

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.x3vo.backlogtrackr.ui.common.screen.ScreenWithBackNav
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun UpNextScreen(
    viewModel: UpNextViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    UpNextScreenContent(modifier)
}

@Composable
private fun UpNextScreenContent(
    modifier: Modifier = Modifier
) {
    ScreenWithBackNav(
        title = "Up Next",
        canNavBack = false,
        navButtonEnabled = false,
        modifier = modifier
    ) {

    }
}