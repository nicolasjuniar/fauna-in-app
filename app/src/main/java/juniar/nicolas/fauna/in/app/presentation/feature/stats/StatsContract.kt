package juniar.nicolas.fauna.`in`.app.presentation.feature.stats

import juniar.nicolas.fauna.`in`.app.domain.model.EncyclopediaInsights

data class StatsUiState(
    val isLoading: Boolean = true,
    val insights: EncyclopediaInsights? = null,
    val showResetConfirmDialog: Boolean = false,
)

sealed interface StatsUiEvent {
    data class OnPhylumClick(val phylum: String) : StatsUiEvent
    data class OnClassClick(val phylum: String, val animalClass: String) : StatsUiEvent
    data object OnRequestResetProgress : StatsUiEvent
    data object OnDismissResetDialog : StatsUiEvent
    data object OnConfirmResetProgress : StatsUiEvent
}

sealed interface StatsUiEffect {
    data class NavigateToTaxonomy(val phylum: String, val animalClass: String? = null) : StatsUiEffect
}
