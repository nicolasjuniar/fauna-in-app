package juniar.nicolas.fauna.`in`.app.data.datasource

import android.content.Context
import juniar.nicolas.fauna.`in`.app.domain.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

interface SettingsLocalDataSource {
    fun observeLanguage(): Flow<AppLanguage>
    fun observeHasSelectedLanguage(): Flow<Boolean>
    suspend fun selectLanguage(language: AppLanguage)
}

class InMemorySettingsLocalDataSource(
    initialLanguage: AppLanguage = AppLanguage.ENGLISH,
    initialHasSelected: Boolean = false,
) : SettingsLocalDataSource {
    private val languageFlow = MutableStateFlow(initialLanguage)
    private val hasSelectedFlow = MutableStateFlow(initialHasSelected)

    override fun observeLanguage(): Flow<AppLanguage> = languageFlow.asStateFlow()

    override fun observeHasSelectedLanguage(): Flow<Boolean> = hasSelectedFlow.asStateFlow()

    override suspend fun selectLanguage(language: AppLanguage) {
        languageFlow.value = language
        hasSelectedFlow.value = true
    }
}

class SharedPreferencesSettingsLocalDataSource(
    context: Context,
) : SettingsLocalDataSource {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val languageFlow = MutableStateFlow(
        AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, null)),
    )
    private val hasSelectedFlow = MutableStateFlow(
        prefs.getBoolean(KEY_HAS_SELECTED_LANGUAGE, false),
    )

    override fun observeLanguage(): Flow<AppLanguage> = languageFlow.asStateFlow()

    override fun observeHasSelectedLanguage(): Flow<Boolean> = hasSelectedFlow.asStateFlow()

    override suspend fun selectLanguage(language: AppLanguage) {
        prefs.edit()
            .putString(KEY_LANGUAGE, language.code)
            .putBoolean(KEY_HAS_SELECTED_LANGUAGE, true)
            .apply()
        languageFlow.value = language
        hasSelectedFlow.value = true
    }

    private companion object {
        const val PREFS_NAME = "fauna_settings_prefs"
        const val KEY_LANGUAGE = "app_language"
        const val KEY_HAS_SELECTED_LANGUAGE = "has_selected_language"
    }
}
