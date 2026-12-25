package juniar.nicolas.fauna.`in`.app.presentation.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import juniar.nicolas.fauna.`in`.app.domain.usecase.ManageLanguageUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LanguageOnboardingViewModel(
    private val manageLanguageUseCase: ManageLanguageUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LanguageOnboardingUiState())
    val uiState: StateFlow<LanguageOnboardingUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<LanguageOnboardingUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<LanguageOnboardingUiEffect> = _uiEffect.receiveAsFlow()

    fun onEvent(event: LanguageOnboardingUiEvent) {
        when (event) {
            is LanguageOnboardingUiEvent.OnLanguageSelect -> {
                _uiState.update { it.copy(selectedLanguage = event.language) }
            }
            LanguageOnboardingUiEvent.OnContinueClick -> viewModelScope.launch {
                manageLanguageUseCase.selectLanguage(_uiState.value.selectedLanguage)
                _uiEffect.send(LanguageOnboardingUiEffect.Completed)
            }
        }
    }
}
