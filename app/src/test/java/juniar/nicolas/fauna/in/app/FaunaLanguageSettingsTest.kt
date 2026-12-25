package juniar.nicolas.fauna.`in`.app

import juniar.nicolas.fauna.`in`.app.data.datasource.InMemorySettingsLocalDataSource
import juniar.nicolas.fauna.`in`.app.data.repository.SettingsRepositoryImpl
import juniar.nicolas.fauna.`in`.app.domain.model.AnimalSortOrder
import juniar.nicolas.fauna.`in`.app.domain.model.AppLanguage
import juniar.nicolas.fauna.`in`.app.domain.model.ConservationStatus
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomyRank
import juniar.nicolas.fauna.`in`.app.domain.usecase.ManageLanguageUseCase
import juniar.nicolas.fauna.`in`.app.presentation.i18n.stringsFor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FaunaLanguageSettingsTest {

    @Test
    fun `first launch defaults to unselected language and selecting updates preference reactively`() = runBlocking {
        val useCase = ManageLanguageUseCase(
            SettingsRepositoryImpl(InMemorySettingsLocalDataSource()),
        )

        assertFalse(useCase.observeHasSelectedLanguage().first())
        assertEquals(AppLanguage.ENGLISH, useCase.observeLanguage().first())

        useCase.selectLanguage(AppLanguage.INDONESIAN)

        assertTrue(useCase.observeHasSelectedLanguage().first())
        assertEquals(AppLanguage.INDONESIAN, useCase.observeLanguage().first())

        useCase.selectLanguage(AppLanguage.ENGLISH)

        assertTrue(useCase.observeHasSelectedLanguage().first())
        assertEquals(AppLanguage.ENGLISH, useCase.observeLanguage().first())
    }

    @Test
    fun `fromCode falls back safely to English for unknown codes`() {
        assertEquals(AppLanguage.INDONESIAN, AppLanguage.fromCode("id"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("en"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("jp"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode(null))
    }

    @Test
    fun `both English and Indonesian string bundles cover all enums completely`() {
        AppLanguage.entries.forEach { lang ->
            val strings = stringsFor(lang)
            ConservationStatus.entries.forEach { status ->
                assertTrue("Missing status label for $status in $lang", strings.statusLabel(status).isNotBlank())
                assertTrue("Missing status desc for $status in $lang", strings.statusDescription(status).isNotBlank())
            }
            TaxonomyRank.entries.forEach { rank ->
                assertTrue("Missing rank label for $rank in $lang", strings.rankLabel(rank).isNotBlank())
            }
            AnimalSortOrder.entries.forEach { order ->
                assertTrue("Missing sort label for $order in $lang", strings.sortLabel(order).isNotBlank())
            }
        }
    }
}
