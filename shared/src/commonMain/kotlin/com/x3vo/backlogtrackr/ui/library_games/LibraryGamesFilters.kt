package com.x3vo.backlogtrackr.ui.library_games

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.x3vo.backlogtrackr.room.game_attribute_settings.GameAttributeRepository
import com.x3vo.backlogtrackr.room.game_attribute_settings.GameAttributeRepository.SortOptions
import com.x3vo.backlogtrackr.room.game_attribute_settings.GameAttributeRepository.SortOptions.NAME
import com.x3vo.backlogtrackr.room.game_attribute_settings.GameProgressModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PCStoreModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PlatformModel
import com.x3vo.backlogtrackr.utils.AppDimensions

@Composable
fun LibraryGamesFilters(
    availablePlatforms: Set<PlatformModel> = setOf(),
    availablePcStores: Set<PCStoreModel> = setOf(),
    availableProgressStates: Set<GameProgressModel> = setOf(),
    selectedPlatformFilters: Set<PlatformModel> = setOf(),
    selectedPcStoreFilters: Set<PCStoreModel> = setOf(),
    selectedProgressFilters: Set<GameProgressModel> = setOf(),
    handlePlatformFilterSelection: (PlatformModel) -> Unit = {},
    handlePCStoreFilterSelection: (PCStoreModel) -> Unit = {},
    handleProgressFilterSelection: (GameProgressModel) -> Unit = {},
    isPcSelected: (PlatformModel) -> Boolean = { _ -> false },
    isPcSelectedSet: (Set<PlatformModel>) -> Boolean = { _ -> false },
    availableSortOptions: Set<SortOptions> = setOf(),
    selectedSortOption: SortOptions = NAME,
    availableOrderOptions: Set<GameAttributeRepository.OrderOptions> = setOf(),
    selectedOrderOption: GameAttributeRepository.OrderOptions = GameAttributeRepository.OrderOptions.ASC,
    handleSortOptionSelection: (SortOptions) -> Unit = {},
    handleOrderOptionSelection: (GameAttributeRepository.OrderOptions) -> Unit = {},
    modifier: Modifier = Modifier
) {


    Column(modifier = modifier) {
        LazyRow(
            verticalAlignment = Alignment.CenterVertically,
            contentPadding = PaddingValues(horizontal = AppDimensions.paddingSmall),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                Text(
                    text = "Platforms",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(end = AppDimensions.paddingSmall)
                )
            }

            availablePlatforms.forEach { platform ->
                item(key = platform.platformName) {
                    FilterChip(
                        selected = selectedPlatformFilters.contains(platform),
                        onClick = {
                            handlePlatformFilterSelection(platform)
                        },
                        label = {
                            Text(text = platform.platformName)
                        },
                        modifier = Modifier.padding(end = AppDimensions.paddingSmall)
                    )
                }

                val pcStoresAvailable =
                    isPcSelected(platform) && availablePcStores.isNotEmpty()

                if (pcStoresAvailable) {

                    val isPcSelected = isPcSelectedSet(selectedPlatformFilters)

                    item(key = "PCDividerStart") {
                        AnimatedVisibility(
                            visible = isPcSelected,
                            enter = expandHorizontally(expandFrom = Alignment.Start) + fadeIn(),
                            exit = shrinkHorizontally(shrinkTowards = Alignment.Start) + fadeOut()
                        ) {
                            VerticalDivider(
                                modifier = Modifier
                                    .height(20.dp)
                                    .padding(end = 8.dp),
                                thickness = 1.dp
                            )
                        }
                    }

                    items(
                        items = availablePcStores.toList(),
                        key = { pcStore -> "store.${pcStore.pcStoreName}" }
                    ) { pcStore ->
                        AnimatedVisibility(
                            visible = isPcSelected,
                            enter = expandHorizontally(expandFrom = Alignment.Start) + fadeIn(),
                            exit = shrinkHorizontally(shrinkTowards = Alignment.Start) + fadeOut()
                        ) {
                            FilterChip(
                                selected = selectedPcStoreFilters.contains(pcStore),
                                onClick = {
                                    handlePCStoreFilterSelection(pcStore)
                                },
                                label = {
                                    Text(text = pcStore.pcStoreName)
                                },
                                modifier = Modifier.padding(end = AppDimensions.paddingSmall)

                            )
                        }
                    }

                    item(key = "PCDividerEnd") {
                        AnimatedVisibility(
                            visible = isPcSelected,
                            enter = expandHorizontally(expandFrom = Alignment.Start) + fadeIn(),
                            exit = shrinkHorizontally(shrinkTowards = Alignment.Start) + fadeOut()
                        ) {
                            VerticalDivider(
                                modifier = Modifier
                                    .height(20.dp)
                                    .padding(end = 8.dp),
                                thickness = 1.dp
                            )
                        }
                    }
                }

            }

        }
        LazyRow(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppDimensions.paddingSmall),
            contentPadding = PaddingValues(horizontal = AppDimensions.paddingSmall),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                Text(
                    text = "Progress",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            items(
                items = availableProgressStates.toList(),
                key = { progress ->
                    progress.progressName
                }
            ) { progress ->
                FilterChip(
                    selected = selectedProgressFilters.contains(progress),
                    onClick = {
                        handleProgressFilterSelection(progress)
                    },
                    label = {
                        Text(text = progress.progressName)
                    }
                )
            }

        }
        LazyRow(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppDimensions.paddingSmall),
            contentPadding = PaddingValues(horizontal = AppDimensions.paddingSmall),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                Text(
                    text = "Sort By",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(
                items = availableSortOptions.toList(),
                key = { test -> test.name}
            ) { sortOption ->
                FilterChip(
                    selected = sortOption == selectedSortOption,
                    onClick = { handleSortOptionSelection(sortOption) },
                    label = { Text(sortOption.sortName) }
                )
            }
            item(key = "SortDivider") {
                VerticalDivider(
                    modifier = Modifier
                        .height(20.dp)
                        .padding(end = 8.dp),
                    thickness = 1.dp
                )
            }

            items(
                items = availableOrderOptions.toList(),
                key = { order -> order.name}
            ) { orderOption ->
                FilterChip(
                    selected = orderOption == selectedOrderOption,
                    onClick = { handleOrderOptionSelection(orderOption) },
                    label = { Text(orderOption.name) }
                )
            }

        }

    }

}