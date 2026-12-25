package juniar.nicolas.fauna.`in`.app.data.repository

import juniar.nicolas.fauna.`in`.app.data.datasource.SettingsLocalDataSource
import juniar.nicolas.fauna.`in`.app.domain.model.AppLanguage
import juniar.nicolas.fauna.`in`.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class SettingsRepositoryImpl(
    private val localDataSource: SettingsLocalDataSource,
) : SettingsRepository {
    override fun observeLanguage(): Flow<AppLanguage> = localDataSource.observeLanguage()

    override fun observeHasSelectedLanguage(): Flow<Boolean> =
        localDataSource.observeHasSelectedLanguage()

    override suspend fun selectLanguage(language: AppLanguage) {
        localDataSource.selectLanguage(language)
    }
}
