package juniar.nicolas.fauna.`in`.app.presentation.feature.taxonomy

import juniar.nicolas.fauna.`in`.app.domain.model.Animal
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomyNode
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomyRank
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomySelection

data class TaxonomyUiState(
    val isLoading: Boolean = true,
    val path: List<TaxonomySelection> = listOf(TaxonomySelection(TaxonomyRank.KINGDOM, "Animalia")),
    val childRank: TaxonomyRank? = TaxonomyRank.PHYLUM,
    val childNodes: List<TaxonomyNode> = emptyList(),
    val speciesInScope: List<Animal> = emptyList(),
    val bookmarkedIds: Set<String> = emptySet(),
    val showSpeciesList: Boolean = false,
) {
    val currentSelection: TaxonomySelection
        get() = path.last()

    val canNavigateUp: Boolean
        get() = path.size > 1
}

sealed interface TaxonomyUiEvent {
    data class OnSelectNode(val node: TaxonomyNode) : TaxonomyUiEvent
    data class OnBreadcrumbClick(val index: Int) : TaxonomyUiEvent
    data object OnNavigateUp : TaxonomyUiEvent
    data object OnResetToRoot : TaxonomyUiEvent
    data class OnToggleSpeciesView(val showSpecies: Boolean) : TaxonomyUiEvent
    data class OnAnimalClick(val animalId: String) : TaxonomyUiEvent
    data class OnBookmarkToggle(val animalId: String) : TaxonomyUiEvent
    data class OnJumpToPath(val path: List<TaxonomySelection>) : TaxonomyUiEvent
}

sealed interface TaxonomyUiEffect {
    data class NavigateToDetail(val animalId: String) : TaxonomyUiEffect
}
