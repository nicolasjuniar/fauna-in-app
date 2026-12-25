package juniar.nicolas.fauna.`in`.app.presentation.feature.taxonomy

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomyNode
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomyRank
import juniar.nicolas.fauna.`in`.app.presentation.components.AnimalCard
import juniar.nicolas.fauna.`in`.app.presentation.components.EmptyStateView
import juniar.nicolas.fauna.`in`.app.presentation.components.TaxonomyBreadcrumbs
import juniar.nicolas.fauna.`in`.app.presentation.components.TaxonomyRankChip
import juniar.nicolas.fauna.`in`.app.presentation.components.animalIconFor
import juniar.nicolas.fauna.`in`.app.presentation.i18n.LocalFaunaStrings

@Composable
fun TaxonomyRoute(
    viewModel: TaxonomyViewModel,
    onNavigateToDetail: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = uiState.canNavigateUp) {
        viewModel.onEvent(TaxonomyUiEvent.OnNavigateUp)
    }

    LaunchedEffect(viewModel) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is TaxonomyUiEffect.NavigateToDetail -> onNavigateToDetail(effect.animalId)
            }
        }
    }

    TaxonomyScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}

@Composable
fun TaxonomyScreen(
    uiState: TaxonomyUiState,
    onEvent: (TaxonomyUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val current = uiState.currentSelection
    val nextRank = uiState.childRank
    val strings = LocalFaunaStrings.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(top = 12.dp, bottom = 10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (uiState.canNavigateUp) {
                    IconButton(onClick = { onEvent(TaxonomyUiEvent.OnNavigateUp) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.taxonomyUpOneRank,
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.taxonomyTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = strings.taxonomySubtitle(
                            strings.rankLabel(current.rank),
                            current.name,
                            uiState.speciesInScope.size,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (uiState.canNavigateUp) {
                    IconButton(onClick = { onEvent(TaxonomyUiEvent.OnResetToRoot) }) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = strings.taxonomyResetRoot,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            TaxonomyBreadcrumbs(
                path = uiState.path,
                onCrumbClick = { index -> onEvent(TaxonomyUiEvent.OnBreadcrumbClick(index)) },
            )

            if (nextRank != null && nextRank != TaxonomyRank.SPECIES && uiState.childNodes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = !uiState.showSpeciesList,
                        onClick = { onEvent(TaxonomyUiEvent.OnToggleSpeciesView(false)) },
                        label = {
                            Text("${strings.rankLabel(nextRank)} (${uiState.childNodes.size})")
                        },
                    )
                    FilterChip(
                        selected = uiState.showSpeciesList,
                        onClick = { onEvent(TaxonomyUiEvent.OnToggleSpeciesView(true)) },
                        label = {
                            Text(strings.taxonomyAllSpecies(uiState.speciesInScope.size))
                        },
                    )
                }
            }
        }

        // Content list
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!uiState.showSpeciesList && uiState.childNodes.isNotEmpty() && nextRank != TaxonomyRank.SPECIES) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (nextRank != null) {
                            TaxonomyRankChip(rank = nextRank)
                        }
                        Text(
                            text = strings.taxonomyDrillHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(uiState.childNodes, key = { "${it.rank.name}-${it.name}" }) { node ->
                    TaxonomyNodeCard(
                        node = node,
                        onClick = { onEvent(TaxonomyUiEvent.OnSelectNode(node)) },
                    )
                }
            } else if (uiState.speciesInScope.isNotEmpty()) {
                items(uiState.speciesInScope, key = { it.id }) { animal ->
                    AnimalCard(
                        animal = animal,
                        isBookmarked = animal.id in uiState.bookmarkedIds,
                        onClick = { onEvent(TaxonomyUiEvent.OnAnimalClick(animal.id)) },
                        onBookmarkClick = { onEvent(TaxonomyUiEvent.OnBookmarkToggle(animal.id)) },
                    )
                }
            } else if (!uiState.isLoading) {
                item {
                    EmptyStateView(
                        icon = Icons.Rounded.AccountTree,
                        title = strings.taxonomyEmptyTitle,
                        message = strings.taxonomyEmptyMessage,
                        actionLabel = strings.taxonomyBackToRoot,
                        onActionClick = { onEvent(TaxonomyUiEvent.OnResetToRoot) },
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun TaxonomyNodeCard(
    node: TaxonomyNode,
    onClick: () -> Unit,
) {
    val accent = Color(node.accentHex)
    val strings = LocalFaunaStrings.current
    val childLabel = node.rank.nextRank()?.let { strings.rankLabel(it).lowercase() }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = animalIconFor(node.categoryIconKey),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(25.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = node.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    TaxonomyRankChip(rank = node.rank)
                }

                Text(
                    text = strings.localizedTaxonSubtitle(node.rank, node.name, node.subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                val metaText = buildString {
                    append(strings.taxonomySpeciesCount(node.speciesCount))
                    if (node.childGroupCount > 0 && childLabel != null) {
                        append(" · ${node.childGroupCount} $childLabel")
                    }
                    if (node.sampleCommonNames.isNotEmpty()) {
                        append(" · ${node.sampleCommonNames.joinToString(", ")}")
                    }
                }
                Text(
                    text = metaText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = strings.taxonomyOpenNode(node.name),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
