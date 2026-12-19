package juniar.nicolas.fauna.`in`.app.presentation.feature.saved

import juniar.nicolas.fauna.`in`.app.domain.model.Animal

data class SavedUiState(
    val isLoading: Boolean = true,
    val savedAnimals: List<Animal> = emptyList(),
)

sealed interface SavedUiEvent {
    data class OnAnimalClick(val animalId: String) : SavedUiEvent
    data class OnRemoveBookmark(val animal: Animal) : SavedUiEvent
    data class OnUndoRemove(val animalId: String) : SavedUiEvent
    data object OnExploreClick : SavedUiEvent
}

sealed interface SavedUiEffect {
    data class NavigateToDetail(val animalId: String) : SavedUiEffect
    data object NavigateToTaxonomy : SavedUiEffect
    data class ShowUndoRemoveSnackbar(val animalId: String, val commonName: String) : SavedUiEffect
}
