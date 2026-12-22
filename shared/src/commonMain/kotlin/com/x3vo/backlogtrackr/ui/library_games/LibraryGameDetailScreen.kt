package com.x3vo.backlogtrackr.ui.library_games

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import backlogtrackr.shared.generated.resources.Res
import backlogtrackr.shared.generated.resources.ic_broken_image
import backlogtrackr.shared.generated.resources.loading_img
import coil3.compose.AsyncImage
import com.x3vo.backlogtrackr.domain.model.GameHistoryModel
import com.x3vo.backlogtrackr.domain.model.LibraryGameDetailModel
import com.x3vo.backlogtrackr.domain.model.LibraryGameSelections
import com.x3vo.backlogtrackr.room.game_attribute_settings.GameProgressModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PCStoreModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PlatformModel
import com.x3vo.backlogtrackr.ui.common.components.GameRatingStars
import com.x3vo.backlogtrackr.ui.common.screen.ScreenWithBackNav
import com.x3vo.backlogtrackr.ui.library_games.game_history.GameHistorySection
import com.x3vo.backlogtrackr.utils.AppDimensions
import kotlinx.coroutines.flow.collectLatest
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.time.Instant

@Composable
fun LibraryGameDetailScreen(
    gameId: Long,
    handleBackNav: () -> Unit,
    viewModel: LibraryGameDetailViewModel = koinViewModel(
        parameters = { parametersOf(gameId) }
    ),
    modifier: Modifier = Modifier
) {
    val libraryGame: LibraryGameDetailModel by viewModel.libraryGame.collectAsStateWithLifecycle()
    val gameOptions: LibraryGameDetailOptions by viewModel.libraryGameOptions.collectAsStateWithLifecycle()
    val gameHistory by viewModel.gameHistory.collectAsStateWithLifecycle(initialValue = emptyList())
    val snackbarHostState = remember { SnackbarHostState() }

    var showDiscardDialog by rememberSaveable(gameId) { mutableStateOf(false) }
    val onBack: () -> Unit = {
        if (gameOptions.hasUnsavedChanges) {
            showDiscardDialog = true
        } else {
            handleBackNav()
        }
    }

    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = gameOptions.hasUnsavedChanges,
        onBackCompleted = onBack
    )

    if (showDiscardDialog) {
        UnsavedChangesDialog(
            onConfirm = {
                showDiscardDialog = false
                handleBackNav()
            },
            onDismiss = { showDiscardDialog = false }
        )
    }

    LaunchedEffect(Unit) {
        viewModel.editGameEvent.collectLatest { event ->
            snackbarHostState.showSnackbar(
                message = event
            )
        }
    }

    LibraryGameDetailScreenContent(
        libraryGame = libraryGame,
        libraryGameOptions = gameOptions,
        gameHistory = gameHistory,
        onOwnershipUpdate = viewModel::updateOwnershipSelection,
        onPlatformSelection = viewModel::updatePlatformSelection,
        onPcStoreSelection = viewModel::updatePcStoreSelection,
        onProgressSelection = viewModel::updateProgressSelection,
        onRatingSelection = viewModel::updateRatingSelection,
        onNotesUpdate = viewModel::updateNotes,
        onQueueSelection = viewModel::updateQueueSelection,
        isPcSelected = viewModel::isPcSelected,
        onGameDelete = {
            viewModel.deleteGame(it)
            handleBackNav()
        },
        onGameEdit = viewModel::updateGameDetails,
        handleBackNav = onBack,
        snackbarHostState = snackbarHostState,
        modifier = modifier
    )

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LibraryGameDetailScreenContent(
    libraryGame: LibraryGameDetailModel = LibraryGameDetailModel(),
    libraryGameOptions: LibraryGameDetailOptions = LibraryGameDetailOptions(),
    gameHistory: List<GameHistoryModel> = emptyList(),
    onOwnershipUpdate: (Boolean) -> Unit = {},
    onPlatformSelection: (PlatformModel, Boolean) -> Unit = { _, _ -> },
    onPcStoreSelection: (PCStoreModel, Boolean) -> Unit = { _, _ -> },
    onRatingSelection: (Int?) -> Unit = {},
    onNotesUpdate: (String) -> Unit = {},
    onQueueSelection: (Boolean) -> Unit = {},
    onProgressSelection: (GameProgressModel) -> Unit = {},
    isPcSelected: (Set<PlatformModel>) -> Boolean = { _ -> false},
    onGameDelete: (Long) -> Unit = {},
    onGameEdit: () -> Unit = {},
    handleBackNav: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    modifier: Modifier = Modifier
) {
    val selections = libraryGameOptions.selections
    val historyListState = rememberLazyListState()

    LaunchedEffect(gameHistory.firstOrNull()?.historyId) {
        if (gameHistory.isNotEmpty()) {
            historyListState.scrollToItem(0)
        }
    }

    var expanded by rememberSaveable { mutableStateOf(false) }

    var showClearNotesDialog by rememberSaveable { mutableStateOf(false) }

    if (showClearNotesDialog) {
        ClearNotesDialog(
            onConfirm = {
                onNotesUpdate("")
                showClearNotesDialog = false
            },
            onDismiss = { showClearNotesDialog = false }
        )
    }

    ScreenWithBackNav(
        title = libraryGame.name,
        canNavBack = true,
        onNavigateBack = handleBackNav,
        navButtonEnabled = true,
        snackBarHostState = snackbarHostState,
        modifier = modifier
    ) {
        if (!libraryGameOptions.gameDetailsLoaded) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@ScreenWithBackNav
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(AppDimensions.paddingSmall),
            horizontalAlignment = Alignment.Start,
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDimensions.paddingSmall)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = libraryGame.coverUrl,
                        contentDescription = "network image",
                        modifier = Modifier.size(
                            height = AppDimensions.gameDetailCoverHeight,
                            width = AppDimensions.gameDetailCoverWidth
                        ),
                        contentScale = ContentScale.Crop,
                        error = painterResource(Res.drawable.ic_broken_image),
                        placeholder = painterResource(Res.drawable.loading_img)
                    )

                    val timeInstant = Instant.fromEpochMilliseconds(libraryGame.addedAt)
                    val localTime =
                        timeInstant.toLocalDateTime(TimeZone.currentSystemDefault()).date

                    Column(Modifier.padding(AppDimensions.paddingSmall)) {
                        Text(
                            text = libraryGame.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Added on: ${localTime.month.number}-${localTime.day}-${localTime.year}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Time to beat: ${libraryGame.timeToBeat}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = libraryGame.summary,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                }
            }

            item {
                Column {
                    Text(
                        text = "Ownership Status",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SegmentedButton(
                            selected = selections.isOwned,
                            onClick = { onOwnershipUpdate(true) },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                        ) {
                            Text("Own it")
                        }
                        SegmentedButton(
                            selected = !selections.isOwned,
                            onClick = { onOwnershipUpdate(false) },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                        ) {
                            Text("Wishlist")
                        }
                    }
                }
            }

            if (selections.isOwned) {
                if (libraryGameOptions.availablePlatforms.isNotEmpty()) {
                    item {
                        Text(
                            text = "Platforms owned on:",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(AppDimensions.paddingSmall)
                        ) {
                            libraryGameOptions.availablePlatforms.forEach { platform ->
                                val isSelected =
                                    selections.platforms.contains(platform)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onPlatformSelection(platform, !isSelected) },
                                    label = { Text(platform.platformName) }
                                )
                            }
                        }
                    }
                }

                if (libraryGameOptions.availablePcStores.isNotEmpty() && isPcSelected(selections.platforms)) {
                    item {
                        Text(
                            text = "PC stores owned on:",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(AppDimensions.paddingSmall),
                        ) {
                            libraryGameOptions.availablePcStores.forEach { store ->
                                val isSelected = selections.stores.contains(store)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onPcStoreSelection(store, !isSelected) },
                                    label = { Text(store.pcStoreName) }
                                )
                            }
                        }
                    }
                }


                item {
                    Text(
                        text = "Game Progress:",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = it }
                    ) {
                        TextField(
                            value = selections.progress.progressName,
                            onValueChange = {},
                            readOnly = true,
                            enabled = false,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor(
                                ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                                true
                            ).fillMaxWidth(),
                            colors = ExposedDropdownMenuDefaults.textFieldColors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                disabledIndicatorColor = MaterialTheme.colorScheme.onSurface,
                                disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            libraryGameOptions.availableProgressOptions.forEach { selectionOption ->
                                DropdownMenuItem(
                                    text = { Text(selectionOption.progressName) },
                                    onClick = {
                                        onProgressSelection(selectionOption)
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            item {
                GameRatingStars(
                    rating = selections.rating,
                    onRatingSelected = onRatingSelection
                )
            }

            if (selections.showQueueOption) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().toggleable(
                            value = selections.isQueued,
                            role = Role.Checkbox,
                            onValueChange = onQueueSelection
                        ).padding(vertical = AppDimensions.paddingSmall),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = selections.isQueued, onCheckedChange = null)
                        Text(
                            text = "Include in Up Next queue",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = AppDimensions.paddingSmall)
                        )
                    }
                }
            }

            item(key = "notes") {
                Column(horizontalAlignment = Alignment.End) {
                    TextField(
                        value = selections.notes,
                        onValueChange = onNotesUpdate,
                        label = { Text("Notes") },
                        placeholder = { Text("Write notes or a review") },
                        minLines = 3,
                        maxLines = 8,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (selections.notes.isNotEmpty()) {
                        TextButton(onClick = { showClearNotesDialog = true }) {
                            Text("Clear Notes")
                        }
                    }
                }
            }

            item(key = "history") {
                GameHistorySection(gameHistory, historyListState)
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Button(onClick = {
                        historyListState.requestScrollToItem(0)
                        onGameEdit()
                    }) {
                        Text("Save Changes")
                    }
                    Spacer(
                        modifier = Modifier.width(AppDimensions.paddingSmall)
                    )
                    Button(
                        onClick = { onGameDelete(libraryGame.gameId) }
                    ) {
                        Text("Delete Game")
                    }

                }
            }
        }
    }
}

@Composable
@Preview
fun LibraryGameDetailScreenPreview() {
    LibraryGameDetailScreenContent(
        libraryGame = LibraryGameDetailModel(
            gameId = 0L,
            name = "GameName",
            coverUrl = "",
            timeToBeat = "10h",
            summary = "test summary",
            isOwned = true,
            platforms = emptySet(),
            pcStores = emptySet(),
            addedAt = 1789186669L
        ),
        libraryGameOptions = LibraryGameDetailOptions(
            selections = LibraryGameSelections(
                progress = GameProgressModel("Started"),
                notes = "Finished the main story. Come back for the side quests.",
                isQueued = true
            ),
            gameDetailsLoaded = true
        )
    )
}