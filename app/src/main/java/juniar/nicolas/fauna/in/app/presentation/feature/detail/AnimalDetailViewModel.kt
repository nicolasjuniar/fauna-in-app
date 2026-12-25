package juniar.nicolas.fauna.`in`.app.presentation.feature.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomyRank
import juniar.nicolas.fauna.`in`.app.domain.usecase.GetAnimalDetailUseCase
import juniar.nicolas.fauna.`in`.app.domain.usecase.MarkSpeciesDiscoveredUseCase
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

class AnimalDetailViewModel(
    private val animalId: String,
    getAnimalDetailUseCase: GetAnimalDetailUseCase,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase,
    private val markSpeciesDiscoveredUseCase: MarkSpeciesDiscoveredUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnimalDetailUiState())
    val uiState: StateFlow<AnimalDetailUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<AnimalDetailUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<AnimalDetailUiEffect> = _uiEffect.receiveAsFlow()

    init {
        getAnimalDetailUseCase(animalId)
            .onEach { detail ->
                if (detail != null) {
                    viewModelScope.launch {
                        markSpeciesDiscoveredUseCase(detail.animal.id)
                    }
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        animal = detail?.animal,
                        isBookmarked = detail?.isBookmarked ?: false,
                        relatedSpecies = detail?.relatedSpecies.orEmpty(),
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: AnimalDetailUiEvent) {
        when (event) {
            AnimalDetailUiEvent.OnBackClick -> emitEffect(AnimalDetailUiEffect.NavigateBack)
            AnimalDetailUiEvent.OnBookmarkToggle -> viewModelScope.launch {
                toggleBookmarkUseCase(animalId)
            }
            is AnimalDetailUiEvent.OnTaxonomyRankClick -> {
                val animal = _uiState.value.animal ?: return
                val targetRank = if (event.rank == TaxonomyRank.SPECIES) {
                    TaxonomyRank.GENUS
                } else {
                    event.rank
                }
                emitEffect(
                    AnimalDetailUiEffect.NavigateToTaxonomyPath(
                        animal.taxonomy.pathUpTo(targetRank),
                    ),
                )
            }
            is AnimalDetailUiEvent.OnRelatedAnimalClick -> emitEffect(
                AnimalDetailUiEffect.NavigateToDetail(event.animalId),
            )
        }
    }

    private fun emitEffect(effect: AnimalDetailUiEffect) {
        viewModelScope.launch {
            _uiEffect.send(effect)
        }
    }
}
