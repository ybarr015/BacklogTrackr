package com.x3vo.backlogtrackr.ui.game_search.search_games

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import backlogtrackr.shared.generated.resources.Res
import backlogtrackr.shared.generated.resources.cancel_24px
import com.x3vo.backlogtrackr.domain.model.GameSearchObject
import com.x3vo.backlogtrackr.ui.common.components.GameSearchCard
import com.x3vo.backlogtrackr.ui.common.screen.ScreenWithBackNav
import com.x3vo.backlogtrackr.ui.common.screen.StatefulContent
import com.x3vo.backlogtrackr.utils.AppDimensions
import kotlinx.coroutines.flow.MutableStateFlow
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun GameSearchScreen(
    handleGameSelection: (String) -> Unit,
    viewModel: GameSearchViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchResults = viewModel.searchResults.collectAsLazyPagingItems()
    GameSearchScreenContent(
        uiState = uiState,
        searchResults = searchResults,
        updateSearchQuery = viewModel::onQueryChange,
        handleSearchRequest = viewModel::handleSearchRequest,
        onClearSearch = viewModel::clearSearch,
        handleGameSelection = handleGameSelection,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GameSearchScreenContent(
    uiState: GameSearchUiState,
    searchResults: LazyPagingItems<GameSearchObject>,
    updateSearchQuery: (String) -> Unit = {},
    handleSearchRequest: () -> Unit = {},
    handleGameSelection: (String) -> Unit = {},
    onClearSearch: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()
    var expanded by rememberSaveable { mutableStateOf(false) }

    val refreshState = searchResults.loadState.refresh
    val isLoading = refreshState is LoadState.Loading
    val error = (refreshState as? LoadState.Error)?.error?.message

    val appendState = searchResults.loadState.append

    LaunchedEffect(isLoading) {
        if (isLoading) listState.requestScrollToItem(0)
    }

    LaunchedEffect(listState.isScrollInProgress) {
        if(listState.isScrollInProgress) {
            focusManager.clearFocus()
        }
    }

    ScreenWithBackNav(
        title = "Game Search",
        canNavBack = false,
        navButtonEnabled = false,
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxSize()) {

            SearchBar(
                inputField = {
                    SearchBarDefaults.InputField(
                        query = uiState.searchQuery,
                        onQueryChange = {
                            if (it.isEmpty()) {
                                onClearSearch()
                            } else {
                                updateSearchQuery(it)
                            }
                        },
                        placeholder = { Text("Search games") },
                        onSearch = {
                            if(refreshState is LoadState.Error) {
                                searchResults.retry()
                            } else {
                                handleSearchRequest()
                            }
                            focusManager.clearFocus()
                        },
                        expanded = expanded,
                        onExpandedChange = { expanded = it },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        onClearSearch()
                                    }
                                ) {
                                    Icon(
                                        painter = painterResource(Res.drawable.cancel_24px),
                                        contentDescription = "cancel text input"
                                    )
                                }
                            }
                        }

                    )
                },
                expanded = expanded,
                onExpandedChange = { expanded = it },
                modifier = Modifier.align(Alignment.TopCenter),

            ) {

                StatefulContent(isLoading = isLoading, error = error) {
                    if ( uiState.searchQuery.isNotBlank() &&
                        refreshState is LoadState.NotLoading &&
                        searchResults.itemCount == 0 &&
                        searchResults.loadState.append.endOfPaginationReached
                    ) {
                        Text(
                            text = "No games found for “${uiState.searchQuery}”",
                            modifier = Modifier.padding(AppDimensions.paddingSmall)
                        )
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(AppDimensions.paddingSmall),
                        ) {
                            items(
                                count = searchResults.itemCount,
                                key = searchResults.itemKey { it.id.toString() }
                            ) { index ->
                                val game = searchResults[index]
                                if (game != null) {
                                    GameSearchCard(
                                        game.name,
                                        game.summary,
                                        imageURI = game.coverURL,
                                        Modifier.fillMaxWidth()
                                            .clickable(onClick = {
                                                handleGameSelection(game.id.toString())
                                                expanded = false
                                            })
                                    )
                                }

                            }
                            if (appendState is LoadState.Loading) {
                                item {
                                    Box(
                                        modifier = Modifier.fillMaxWidth()
                                            .padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator()

                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@PreviewScreenSizes
@Composable
private fun GameSearchScreenPreview() {
    val games = remember {
        val samples = listOf(
            GameSearchObject(
                id = 1UL,
                name = "Super Mario Odyssey",
                coverURL = "",
                summary = "Explore new kingdoms and collect Power Moons with Cappy."
            ),
            GameSearchObject(
                id = 2UL,
                name = "Mario Kart 8 Deluxe",
                coverURL = "",
                summary = "Race friends on tracks across the Mushroom Kingdom."
            )
        )
        MutableStateFlow(PagingData.from(samples))
    }

    GameSearchScreenContent(
        uiState = GameSearchUiState(searchQuery = "Mario"),
        searchResults = games.collectAsLazyPagingItems()
    )
}
