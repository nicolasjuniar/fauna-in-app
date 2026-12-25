package juniar.nicolas.fauna.`in`.app.presentation.feature.saved

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import juniar.nicolas.fauna.`in`.app.presentation.components.AnimalCard
import juniar.nicolas.fauna.`in`.app.presentation.components.EmptyStateView
import juniar.nicolas.fauna.`in`.app.presentation.i18n.LocalFaunaStrings

@Composable
fun SavedRoute(
    viewModel: SavedViewModel,
    onNavigateToDetail: (String) -> Unit,
    onNavigateToTaxonomy: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val strings = LocalFaunaStrings.current

    LaunchedEffect(viewModel, strings) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is SavedUiEffect.NavigateToDetail -> onNavigateToDetail(effect.animalId)
                SavedUiEffect.NavigateToTaxonomy -> onNavigateToTaxonomy()
                is SavedUiEffect.ShowUndoRemoveSnackbar -> {
                    val result = snackbarHostState.showSnackbar(
                        message = strings.savedRemovedMessage(effect.commonName),
                        actionLabel = strings.savedUndo,
                        duration = SnackbarDuration.Short,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.onEvent(SavedUiEvent.OnUndoRemove(effect.animalId))
                    }
                }
            }
        }
    }

    SavedScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
    )
}

@Composable
fun SavedScreen(
    uiState: SavedUiState,
    snackbarHostState: SnackbarHostState,
    onEvent: (SavedUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalFaunaStrings.current
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(
                    text = strings.savedTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = strings.savedSubtitle(uiState.savedAnimals.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (uiState.savedAnimals.isEmpty() && !uiState.isLoading) {
                    item {
                        EmptyStateView(
                            icon = Icons.Rounded.BookmarkBorder,
                            title = strings.savedEmptyTitle,
                            message = strings.savedEmptyMessage,
                            actionLabel = strings.savedExploreAction,
                            onActionClick = { onEvent(SavedUiEvent.OnExploreClick) },
                        )
                    }
                } else {
                    items(uiState.savedAnimals, key = { it.id }) { animal ->
                        AnimalCard(
                            animal = animal,
                            isBookmarked = true,
                            onClick = { onEvent(SavedUiEvent.OnAnimalClick(animal.id)) },
                            onBookmarkClick = { onEvent(SavedUiEvent.OnRemoveBookmark(animal)) },
                        )
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}
