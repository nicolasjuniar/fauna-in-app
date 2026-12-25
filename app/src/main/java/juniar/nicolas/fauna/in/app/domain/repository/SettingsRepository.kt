package juniar.nicolas.fauna.`in`.app.domain.repository

import juniar.nicolas.fauna.`in`.app.domain.model.AppLanguage
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeLanguage(): Flow<AppLanguage>
    fun observeHasSelectedLanguage(): Flow<Boolean>
    suspend fun selectLanguage(language: AppLanguage)
}
