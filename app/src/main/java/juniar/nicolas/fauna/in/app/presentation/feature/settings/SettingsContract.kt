package juniar.nicolas.fauna.`in`.app.presentation.feature.settings

import juniar.nicolas.fauna.`in`.app.domain.model.AppLanguage

data class SettingsUiState(
    val selectedLanguage: AppLanguage = AppLanguage.ENGLISH,
    val totalSpecies: Int = 0,
    val totalPhyla: Int = 0,
    val discoveredCount: Int = 0,
    val bookmarkedCount: Int = 0,
    val showResetConfirmDialog: Boolean = false,
)

sealed interface SettingsUiEvent {
    data object OnBackClick : SettingsUiEvent
    data class OnLanguageSelect(val language: AppLanguage) : SettingsUiEvent
    data object OnRequestResetProgress : SettingsUiEvent
    data object OnDismissResetDialog : SettingsUiEvent
    data object OnConfirmResetProgress : SettingsUiEvent
}

sealed interface SettingsUiEffect {
    data object NavigateBack : SettingsUiEffect
    data object ShowProgressResetMessage : SettingsUiEffect
}
