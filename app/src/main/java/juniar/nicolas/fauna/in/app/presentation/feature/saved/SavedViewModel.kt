package juniar.nicolas.fauna.`in`.app.presentation.feature.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import juniar.nicolas.fauna.`in`.app.domain.usecase.GetBookmarksUseCase
import juniar.nicolas.fauna.`in`.app.domain.usecase.ToggleBookmarkUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SavedViewModel(
    getBookmarksUseCase: GetBookmarksUseCase,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavedUiState())
    val uiState: StateFlow<SavedUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<SavedUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<SavedUiEffect> = _uiEffect.receiveAsFlow()

    init {
        getBookmarksUseCase()
            .onEach { animals ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        savedAnimals = animals,
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: SavedUiEvent) {
        when (event) {
            is SavedUiEvent.OnAnimalClick -> viewModelScope.launch {
                _uiEffect.send(SavedUiEffect.NavigateToDetail(event.animalId))
            }
            is SavedUiEvent.OnRemoveBookmark -> viewModelScope.launch {
                toggleBookmarkUseCase.set(event.animal.id, bookmarked = false)
                _uiEffect.send(
                    SavedUiEffect.ShowUndoRemoveSnackbar(
                        animalId = event.animal.id,
                        commonName = event.animal.commonName,
                    ),
                )
            }
            is SavedUiEvent.OnUndoRemove -> viewModelScope.launch {
                toggleBookmarkUseCase.set(event.animalId, bookmarked = true)
            }
            SavedUiEvent.OnExploreClick -> viewModelScope.launch {
                _uiEffect.send(SavedUiEffect.NavigateToTaxonomy)
            }
        }
    }
}
