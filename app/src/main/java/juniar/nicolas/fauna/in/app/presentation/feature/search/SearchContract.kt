package juniar.nicolas.fauna.`in`.app.presentation.feature.search

import juniar.nicolas.fauna.`in`.app.domain.model.Animal
import juniar.nicolas.fauna.`in`.app.domain.model.AnimalSortOrder
import juniar.nicolas.fauna.`in`.app.domain.model.ConservationStatus

data class SearchUiState(
    val query: String = "",
    val selectedClass: String? = null,
    val selectedStatus: ConservationStatus? = null,
    val onlyEndemic: Boolean = false,
    val sortOrder: AnimalSortOrder = AnimalSortOrder.NAME_ASC,
    val availableClasses: List<String> = emptyList(),
    val results: List<Animal> = emptyList(),
    val bookmarkedIds: Set<String> = emptySet(),
    val isLoading: Boolean = true,
) {
    val hasActiveFilters: Boolean
        get() = query.isNotBlank() ||
            selectedClass != null ||
            selectedStatus != null ||
            onlyEndemic ||
            sortOrder != AnimalSortOrder.NAME_ASC
}

sealed interface SearchUiEvent {
    data class OnQueryChange(val query: String) : SearchUiEvent
    data class OnClassSelected(val className: String?) : SearchUiEvent
    data class OnStatusSelected(val status: ConservationStatus?) : SearchUiEvent
    data class OnEndemicToggle(val enabled: Boolean) : SearchUiEvent
    data class OnSortOrderChange(val sortOrder: AnimalSortOrder) : SearchUiEvent
    data object OnResetFilters : SearchUiEvent
    data class OnAnimalClick(val animalId: String) : SearchUiEvent
    data class OnBookmarkToggle(val animalId: String) : SearchUiEvent
}

sealed interface SearchUiEffect {
    data class NavigateToDetail(val animalId: String) : SearchUiEffect
}
