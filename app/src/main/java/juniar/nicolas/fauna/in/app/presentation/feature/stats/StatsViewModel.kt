package juniar.nicolas.fauna.`in`.app.presentation.feature.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import juniar.nicolas.fauna.`in`.app.domain.usecase.GetEncyclopediaInsightsUseCase
import juniar.nicolas.fauna.`in`.app.domain.usecase.MarkSpeciesDiscoveredUseCase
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

class StatsViewModel(
    getEncyclopediaInsightsUseCase: GetEncyclopediaInsightsUseCase,
    private val markSpeciesDiscoveredUseCase: MarkSpeciesDiscoveredUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<StatsUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<StatsUiEffect> = _uiEffect.receiveAsFlow()

    init {
        getEncyclopediaInsightsUseCase()
            .onEach { insights ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        insights = insights,
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: StatsUiEvent) {
        when (event) {
            is StatsUiEvent.OnPhylumClick -> emitEffect(
                StatsUiEffect.NavigateToTaxonomy(phylum = event.phylum),
            )
            is StatsUiEvent.OnClassClick -> emitEffect(
                StatsUiEffect.NavigateToTaxonomy(
                    phylum = event.phylum,
                    animalClass = event.animalClass,
                ),
            )
            StatsUiEvent.OnRequestResetProgress -> {
                _uiState.update { it.copy(showResetConfirmDialog = true) }
            }
            StatsUiEvent.OnDismissResetDialog -> {
                _uiState.update { it.copy(showResetConfirmDialog = false) }
            }
            StatsUiEvent.OnConfirmResetProgress -> {
                _uiState.update { it.copy(showResetConfirmDialog = false) }
                viewModelScope.launch {
                    markSpeciesDiscoveredUseCase.clearAll()
                }
            }
        }
    }

    private fun emitEffect(effect: StatsUiEffect) {
        viewModelScope.launch {
            _uiEffect.send(effect)
        }
    }
}
