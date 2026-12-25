package juniar.nicolas.fauna.`in`.app.domain.usecase

import juniar.nicolas.fauna.`in`.app.domain.model.AppLanguage
import juniar.nicolas.fauna.`in`.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class ManageLanguageUseCase(
    private val settingsRepository: SettingsRepository,
) {
    fun observeLanguage(): Flow<AppLanguage> = settingsRepository.observeLanguage()

    fun observeHasSelectedLanguage(): Flow<Boolean> =
        settingsRepository.observeHasSelectedLanguage()

    suspend fun selectLanguage(language: AppLanguage) {
        settingsRepository.selectLanguage(language)
    }
}
