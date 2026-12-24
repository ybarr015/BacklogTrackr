package com.x3vo.backlogtrackr.ui.game_search.search_games

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import backlogtrackr.shared.generated.resources.Res
import backlogtrackr.shared.generated.resources.cancel_24px
import com.x3vo.backlogtrackr.ui.common.components.BasicListUIState
import com.x3vo.backlogtrackr.ui.common.components.GameSearchCard
import com.x3vo.backlogtrackr.ui.common.screen.ScreenWithBackNav
import com.x3vo.backlogtrackr.ui.common.screen.StatefulContent
import com.x3vo.backlogtrackr.domain.model.GameSearchObject
import com.x3vo.backlogtrackr.utils.AppDimensions
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun GameSearchScreen(
    handleGameSelection: (String) -> Unit,
    viewModel: GameSearchViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    GameSearchScreenContent(
        uiState = uiState,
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
    handleSearchRequest: (String) -> Unit = {},
    handleGameSelection: (String) -> Unit = {},
    onClearSearch: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()
    var expanded by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf(uiState.submittedQuery) }
    val results = uiState.results

    LaunchedEffect(results.isLoading) {
        if (results.isLoading) listState.requestScrollToItem(0)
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
                        query = query,
                        onQueryChange = {
                            query = it
                            if (it.isEmpty()) {
                                onClearSearch()
                            }
                        },
                        placeholder = { Text("Search games") },
                        onSearch = {
                            handleSearchRequest(it)
                            focusManager.clearFocus()
                        },
                        expanded = expanded,
                        onExpandedChange = { expanded = it },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        onClearSearch()
                                        query = ""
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

                StatefulContent(isLoading = results.isLoading, error = results.error) {
                    if (results.data.isEmpty() && uiState.submittedQuery.isNotEmpty()) {
                        Text(
                            text = "No games found for “${uiState.submittedQuery}”",
                            modifier = Modifier.padding(AppDimensions.paddingSmall)
                        )
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(AppDimensions.paddingSmall),
                        ) {
                            items(
                                items = results.data,
                                key = { it.id.toString() }
                            ) { game ->
                                GameSearchCard(
                                    game.name,
                                    game.summary,
                                    imageURI = game.coverURL,
                                    Modifier.fillMaxWidth()
                                        .clickable(onClick = {
                                            handleGameSelection(game.id.toString())
                                            query = game.name
                                            expanded = false
                                        })
                                )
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
    GameSearchScreenContent(
        uiState = GameSearchUiState(
            submittedQuery = "test",
            results = BasicListUIState(
                data = listOf(GameSearchObject(id = 212UL, name = "test", coverURL = "", summary = "summary"))
            )
        )
    )
}
