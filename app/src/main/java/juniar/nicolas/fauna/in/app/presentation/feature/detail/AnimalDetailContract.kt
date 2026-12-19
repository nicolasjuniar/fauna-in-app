package juniar.nicolas.fauna.`in`.app.presentation.feature.detail

import juniar.nicolas.fauna.`in`.app.domain.model.Animal
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomyRank
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomySelection

data class AnimalDetailUiState(
    val isLoading: Boolean = true,
    val animal: Animal? = null,
    val isBookmarked: Boolean = false,
    val relatedSpecies: List<Animal> = emptyList(),
)

sealed interface AnimalDetailUiEvent {
    data object OnBackClick : AnimalDetailUiEvent
    data object OnBookmarkToggle : AnimalDetailUiEvent
    data class OnTaxonomyRankClick(val rank: TaxonomyRank) : AnimalDetailUiEvent
    data class OnRelatedAnimalClick(val animalId: String) : AnimalDetailUiEvent
}

sealed interface AnimalDetailUiEffect {
    data object NavigateBack : AnimalDetailUiEffect
    data class NavigateToDetail(val animalId: String) : AnimalDetailUiEffect
    data class NavigateToTaxonomyPath(val path: List<TaxonomySelection>) : AnimalDetailUiEffect
}
