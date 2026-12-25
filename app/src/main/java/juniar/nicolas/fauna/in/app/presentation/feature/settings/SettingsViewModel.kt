package juniar.nicolas.fauna.`in`.app.presentation.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import juniar.nicolas.fauna.`in`.app.domain.usecase.GetEncyclopediaInsightsUseCase
import juniar.nicolas.fauna.`in`.app.domain.usecase.ManageLanguageUseCase
import juniar.nicolas.fauna.`in`.app.domain.usecase.MarkSpeciesDiscoveredUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val manageLanguageUseCase: ManageLanguageUseCase,
    getEncyclopediaInsightsUseCase: GetEncyclopediaInsightsUseCase,
    private val markSpeciesDiscoveredUseCase: MarkSpeciesDiscoveredUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<SettingsUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<SettingsUiEffect> = _uiEffect.receiveAsFlow()

    init {
        combine(
            manageLanguageUseCase.observeLanguage(),
            getEncyclopediaInsightsUseCase(),
        ) { language, insights ->
            language to insights
        }.onEach { (language, insights) ->
            _uiState.update { state ->
                state.copy(
                    selectedLanguage = language,
                    totalSpecies = insights.totalSpecies,
                    totalPhyla = insights.totalPhyla,
                    discoveredCount = insights.discoveredCount,
                    bookmarkedCount = insights.bookmarkedCount,
                )
            }
        }.launchIn(viewModelScope)
    }

    fun onEvent(event: SettingsUiEvent) {
        when (event) {
            SettingsUiEvent.OnBackClick -> emitEffect(SettingsUiEffect.NavigateBack)
            is SettingsUiEvent.OnLanguageSelect -> viewModelScope.launch {
                manageLanguageUseCase.selectLanguage(event.language)
            }
            SettingsUiEvent.OnRequestResetProgress -> {
                _uiState.update { it.copy(showResetConfirmDialog = true) }
            }
            SettingsUiEvent.OnDismissResetDialog -> {
                _uiState.update { it.copy(showResetConfirmDialog = false) }
            }
            SettingsUiEvent.OnConfirmResetProgress -> {
                _uiState.update { it.copy(showResetConfirmDialog = false) }
                viewModelScope.launch {
                    markSpeciesDiscoveredUseCase.clearAll()
                    _uiEffect.send(SettingsUiEffect.ShowProgressResetMessage)
                }
            }
        }
    }

    private fun emitEffect(effect: SettingsUiEffect) {
        viewModelScope.launch {
            _uiEffect.send(effect)
        }
    }
}
