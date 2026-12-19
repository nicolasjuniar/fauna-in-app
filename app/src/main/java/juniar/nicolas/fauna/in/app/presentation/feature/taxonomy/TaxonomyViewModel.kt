package juniar.nicolas.fauna.`in`.app.presentation.feature.taxonomy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomyRank
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomySelection
import juniar.nicolas.fauna.`in`.app.domain.usecase.GetBookmarksUseCase
import juniar.nicolas.fauna.`in`.app.domain.usecase.GetTaxonomyChildrenUseCase
import juniar.nicolas.fauna.`in`.app.domain.usecase.ToggleBookmarkUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class TaxonomyViewModel(
    private val getTaxonomyChildrenUseCase: GetTaxonomyChildrenUseCase,
    getBookmarksUseCase: GetBookmarksUseCase,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase,
    initialPath: List<TaxonomySelection> = listOf(TaxonomySelection(TaxonomyRank.KINGDOM, "Animalia")),
) : ViewModel() {

    private val currentPath = MutableStateFlow(
        initialPath.ifEmpty { listOf(TaxonomySelection(TaxonomyRank.KINGDOM, "Animalia")) },
    )

    private val _uiState = MutableStateFlow(TaxonomyUiState(path = currentPath.value))
    val uiState: StateFlow<TaxonomyUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<TaxonomyUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<TaxonomyUiEffect> = _uiEffect.receiveAsFlow()

    init {
        combine(
            currentPath.flatMapLatest { path -> getTaxonomyChildrenUseCase(path) },
            getBookmarksUseCase.observeIds(),
        ) { levelResult, bookmarkedIds ->
            levelResult to bookmarkedIds
        }.onEach { (result, bookmarkedIds) ->
            val atLeaf = result.childRank == null ||
                result.childRank == TaxonomyRank.SPECIES ||
                result.childNodes.isEmpty()

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    path = result.path,
                    childRank = result.childRank,
                    childNodes = result.childNodes,
                    speciesInScope = result.speciesInScope,
                    bookmarkedIds = bookmarkedIds,
                    showSpeciesList = if (atLeaf) true else state.showSpeciesList,
                )
            }
        }.launchIn(viewModelScope)
    }

    fun onEvent(event: TaxonomyUiEvent) {
        when (event) {
            is TaxonomyUiEvent.OnSelectNode -> {
                if (event.node.rank == TaxonomyRank.SPECIES) {
                    val animal = _uiState.value.speciesInScope.find {
                        it.taxonomy.species.equals(event.node.name, ignoreCase = true)
                    }
                    if (animal != null) {
                        emitEffect(TaxonomyUiEffect.NavigateToDetail(animal.id))
                    }
                } else {
                    _uiState.update { it.copy(showSpeciesList = false) }
                    currentPath.update { it + TaxonomySelection(event.node.rank, event.node.name) }
                }
            }

            is TaxonomyUiEvent.OnBreadcrumbClick -> {
                val safeIndex = event.index.coerceIn(0, currentPath.value.lastIndex)
                _uiState.update { it.copy(showSpeciesList = false) }
                currentPath.update { it.take(safeIndex + 1) }
            }

            TaxonomyUiEvent.OnNavigateUp -> {
                if (currentPath.value.size > 1) {
                    _uiState.update { it.copy(showSpeciesList = false) }
                    currentPath.update { it.dropLast(1) }
                }
            }

            TaxonomyUiEvent.OnResetToRoot -> {
                _uiState.update { it.copy(showSpeciesList = false) }
                currentPath.value = listOf(TaxonomySelection(TaxonomyRank.KINGDOM, "Animalia"))
            }

            is TaxonomyUiEvent.OnToggleSpeciesView -> {
                _uiState.update { it.copy(showSpeciesList = event.showSpecies) }
            }

            is TaxonomyUiEvent.OnAnimalClick -> {
                emitEffect(TaxonomyUiEffect.NavigateToDetail(event.animalId))
            }

            is TaxonomyUiEvent.OnBookmarkToggle -> viewModelScope.launch {
                toggleBookmarkUseCase(event.animalId)
            }

            is TaxonomyUiEvent.OnJumpToPath -> {
                val normalized = event.path.ifEmpty {
                    listOf(TaxonomySelection(TaxonomyRank.KINGDOM, "Animalia"))
                }
                _uiState.update { it.copy(showSpeciesList = false) }
                currentPath.value = normalized
            }
        }
    }

    private fun emitEffect(effect: TaxonomyUiEffect) {
        viewModelScope.launch {
            _uiEffect.send(effect)
        }
    }
}
