package juniar.nicolas.fauna.`in`.app.presentation.feature.onboarding

import juniar.nicolas.fauna.`in`.app.domain.model.AppLanguage

data class LanguageOnboardingUiState(
    val selectedLanguage: AppLanguage = AppLanguage.ENGLISH,
)

sealed interface LanguageOnboardingUiEvent {
    data class OnLanguageSelect(val language: AppLanguage) : LanguageOnboardingUiEvent
    data object OnContinueClick : LanguageOnboardingUiEvent
}

sealed interface LanguageOnboardingUiEffect {
    data object Completed : LanguageOnboardingUiEffect
}
