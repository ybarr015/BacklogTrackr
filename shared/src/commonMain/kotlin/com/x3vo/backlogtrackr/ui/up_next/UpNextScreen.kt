package com.x3vo.backlogtrackr.ui.up_next

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.x3vo.backlogtrackr.domain.model.LibraryGameDetailModel
import com.x3vo.backlogtrackr.ui.common.components.DraggableGameCard
import com.x3vo.backlogtrackr.ui.common.components.GameCard
import com.x3vo.backlogtrackr.ui.common.screen.ScreenWithBackNav
import com.x3vo.backlogtrackr.ui.library_games.LibraryGamesViewModel
import com.x3vo.backlogtrackr.utils.AppDimensions
import org.koin.compose.viewmodel.koinViewModel
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState


@Composable
fun UpNextScreen(
    viewModel: UpNextViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {

    val upNextGames by viewModel.upNextStateFlow.collectAsStateWithLifecycle()

    UpNextScreenContent(
        gameList = upNextGames,
        handleListUpdate = viewModel::onOrderChanged,
        modifier
    )
}

@Composable
private fun UpNextScreenContent(
    gameList: List<LibraryGameDetailModel>,
    handleListUpdate: (List<LibraryGameDetailModel>) -> Unit,
    modifier: Modifier = Modifier
) {
    val lazyListState = rememberLazyListState()
    var uiGameList by rememberSaveable{ mutableStateOf(gameList) }
    var isDragging by rememberSaveable{ mutableStateOf(false) }

    LaunchedEffect(gameList, isDragging ) {
        if (!isDragging) {
            uiGameList = gameList
        }
    }

    val reorderableLazyListState = rememberReorderableLazyListState(
        lazyListState
    ) { from, to ->
        isDragging = true
        uiGameList = uiGameList.toMutableList().apply {
            add(to.index, removeAt(from.index))
        }
    }


    ScreenWithBackNav(
        title = "Up Next",
        canNavBack = false,
        navButtonEnabled = false,
        modifier = modifier
    ) {

        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .fillMaxSize(),
            contentPadding = PaddingValues(AppDimensions.paddingSmall),

            verticalArrangement = Arrangement.spacedBy(AppDimensions.paddingSmall)
        ) {
            items(uiGameList, key = { it.gameId }) { game ->
                ReorderableItem(
                    state = reorderableLazyListState,
                    key = game.gameId
                ) {
                    val interactionSource = remember{ MutableInteractionSource() }
                    DraggableGameCard(
                        game.coverUrl,
                        name = game.name,
                        scope = this,
                        interactionSource = interactionSource,
                        onDragStart = {
                            isDragging = true
                        },
                        onDragStopped = {
                            isDragging = false
                            handleListUpdate(uiGameList)
                        }
                    )
                }


            }

        }

    }
}

@Composable
@PreviewScreenSizes
private fun UpNextScreenPreview() {
    UpNextScreenContent(
        gameList = listOf(
            LibraryGameDetailModel(
                gameId = 0,
                name = "gameName1",
                timeToBeat = "1h",
                summary = "gameSummary",
                isOwned = true,
                coverUrl = "",
                platforms = emptySet(),
                pcStores = emptySet(),
                addedAt = 0
            ),
            LibraryGameDetailModel(
                gameId = 1,
                name = "gameName2",
                timeToBeat = "1h",
                summary = "gameSummary",
                isOwned = true,
                coverUrl = "",
                platforms = emptySet(),
                pcStores = emptySet(),
                addedAt = 0
            )
        ),
        handleListUpdate = {},
    )
}