package juniar.nicolas.fauna.`in`.app.presentation.feature.stats

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import juniar.nicolas.fauna.`in`.app.domain.model.ConservationBreakdownItem
import juniar.nicolas.fauna.`in`.app.domain.model.EncyclopediaInsights
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonProgressItem
import juniar.nicolas.fauna.`in`.app.presentation.components.ConservationBadge
import juniar.nicolas.fauna.`in`.app.presentation.components.conservationColor

@Composable
fun StatsRoute(
    viewModel: StatsViewModel,
    onNavigateToTaxonomy: (phylum: String, animalClass: String?) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is StatsUiEffect.NavigateToTaxonomy -> onNavigateToTaxonomy(
                    effect.phylum,
                    effect.animalClass,
                )
            }
        }
    }

    StatsScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}

@Composable
fun StatsScreen(
    uiState: StatsUiState,
    onEvent: (StatsUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val insights = uiState.insights

    if (uiState.showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { onEvent(StatsUiEvent.OnDismissResetDialog) },
            title = { Text("Reset Reading Progress?") },
            text = {
                Text(
                    "This clears your explored species progress. Your saved bookmarks will remain untouched.",
                )
            },
            confirmButton = {
                TextButton(onClick = { onEvent(StatsUiEvent.OnConfirmResetProgress) }) {
                    Text("Reset", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(StatsUiEvent.OnDismissResetDialog) }) {
                    Text("Cancel")
                }
            },
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Stats & Progress",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Track your reading progress and explore biodiversity insights",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (insights != null) {
            item {
                ProgressHeroCard(
                    insights = insights,
                    onResetClick = { onEvent(StatsUiEvent.OnRequestResetProgress) },
                )
            }

            item {
                SummaryMetricsGrid(insights = insights)
            }

            item {
                StatsSectionCard(
                    title = "IUCN Conservation Status",
                    subtitle = "${insights.threatenedCount} of ${insights.totalSpecies} species face elevated extinction risk",
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        insights.conservationBreakdown.forEach { item ->
                            ConservationBarRow(item = item)
                        }
                    }
                }
            }

            item {
                StatsSectionCard(
                    title = "Progress by Phylum",
                    subtitle = "Tap any phylum to explore it inside the Taxonomy Tree",
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        insights.phylumProgress.forEach { taxon ->
                            TaxonProgressRow(
                                item = taxon,
                                onClick = { onEvent(StatsUiEvent.OnPhylumClick(taxon.name)) },
                            )
                        }
                    }
                }
            }

            item {
                StatsSectionCard(
                    title = "Largest Classes",
                    subtitle = "Reading progress across top taxonomic classes",
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        insights.topClassProgress.forEach { taxon ->
                            TaxonProgressRow(
                                item = taxon,
                                onClick = {
                                    onEvent(StatsUiEvent.OnClassClick(taxon.phylum, taxon.name))
                                },
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ProgressHeroCard(
    insights: EncyclopediaInsights,
    onResetClick: () -> Unit,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = insights.completionFraction,
        animationSpec = tween(durationMillis = 450),
        label = "exploration_progress",
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "EXPLORATION PROGRESS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                )
                if (insights.discoveredCount > 0) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onResetClick)
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = "Reset progress",
                            tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Reset",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = "${insights.discoveredCount} / ${insights.totalSpecies}",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                Text(
                    text = "${insights.completionPercent}%",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(100.dp))
                        .background(MaterialTheme.colorScheme.onPrimary),
                )
            }

            Text(
                text = "Open any species profile to record it as read. Endemics read: ${insights.endemicDiscoveredCount}/${insights.endemicTotalCount}.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.86f),
            )
        }
    }
}

@Composable
private fun SummaryMetricsGrid(insights: EncyclopediaInsights) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MetricTile(value = insights.totalPhyla.toString(), label = "Phyla", modifier = Modifier.weight(1f))
            MetricTile(value = insights.totalClasses.toString(), label = "Classes", modifier = Modifier.weight(1f))
            MetricTile(value = insights.totalOrders.toString(), label = "Orders", modifier = Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MetricTile(value = insights.totalFamilies.toString(), label = "Families", modifier = Modifier.weight(1f))
            MetricTile(value = insights.endemicTotalCount.toString(), label = "ID Endemics", modifier = Modifier.weight(1f))
            MetricTile(value = insights.bookmarkedCount.toString(), label = "Saved", modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun MetricTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun StatsSectionCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            content()
        }
    }
}

@Composable
private fun ConservationBarRow(item: ConservationBreakdownItem) {
    val accent = conservationColor(item.status)
    val percentInt = (item.percentage * 100f).toInt()

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ConservationBadge(status = item.status)
            Text(
                text = "${item.count} ($percentInt%)",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(100.dp))
                .background(accent.copy(alpha = 0.14f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(item.percentage.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(100.dp))
                    .background(accent),
            )
        }
    }
}

@Composable
private fun TaxonProgressRow(
    item: TaxonProgressItem,
    onClick: () -> Unit,
) {
    val accent = Color(item.accentHex)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = "${item.discoveredCount}/${item.totalCount} read",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = accent,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(100.dp))
                .background(accent.copy(alpha = 0.14f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(item.progress.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(100.dp))
                    .background(accent),
            )
        }
    }
}
