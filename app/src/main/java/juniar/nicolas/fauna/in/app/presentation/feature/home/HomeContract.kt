package juniar.nicolas.fauna.`in`.app.presentation.feature.home

import juniar.nicolas.fauna.`in`.app.domain.model.Animal
import juniar.nicolas.fauna.`in`.app.domain.model.AnimalSortOrder

data class ClassFilterOption(
    val name: String,
    val phylum: String,
    val count: Int,
)

data class HomeUiState(
    val isLoading: Boolean = true,
    val species: List<Animal> = emptyList(),
    val totalSpeciesCount: Int = 0,
    val selectedClass: String? = null,
    val selectedClassPhylum: String? = null,
    val sortOrder: AnimalSortOrder = AnimalSortOrder.NAME_ASC,
    val classFilters: List<ClassFilterOption> = emptyList(),
    val bookmarkedIds: Set<String> = emptySet(),
)

sealed interface HomeUiEvent {
    data class OnAnimalClick(val animalId: String) : HomeUiEvent
    data class OnBookmarkToggle(val animalId: String) : HomeUiEvent
    data class OnClassFilterClick(val className: String?) : HomeUiEvent
    data class OnSortOrderChange(val sortOrder: AnimalSortOrder) : HomeUiEvent
    data object OnOpenTaxonomyClick : HomeUiEvent
    data object OnSearchClick : HomeUiEvent
    data object OnSettingsClick : HomeUiEvent
}

sealed interface HomeUiEffect {
    data class NavigateToDetail(val animalId: String) : HomeUiEffect
    data class NavigateToTaxonomy(val phylum: String? = null, val animalClass: String? = null) : HomeUiEffect
    data object NavigateToSearch : HomeUiEffect
    data object NavigateToSettings : HomeUiEffect
}
