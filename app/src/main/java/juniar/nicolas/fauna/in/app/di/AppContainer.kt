package juniar.nicolas.fauna.`in`.app.di

import android.content.Context
import juniar.nicolas.fauna.`in`.app.data.database.FaunaDatabaseHelper
import juniar.nicolas.fauna.`in`.app.data.datasource.BookmarkLocalDataSource
import juniar.nicolas.fauna.`in`.app.data.datasource.DiscoveryLocalDataSource
import juniar.nicolas.fauna.`in`.app.data.datasource.FaunaLocalDataSource
import juniar.nicolas.fauna.`in`.app.data.datasource.SettingsLocalDataSource
import juniar.nicolas.fauna.`in`.app.data.datasource.SharedPreferencesSettingsLocalDataSource
import juniar.nicolas.fauna.`in`.app.data.datasource.SqliteBookmarkLocalDataSource
import juniar.nicolas.fauna.`in`.app.data.datasource.SqliteDiscoveryLocalDataSource
import juniar.nicolas.fauna.`in`.app.data.datasource.SqliteFaunaLocalDataSource
import juniar.nicolas.fauna.`in`.app.data.repository.BookmarkRepositoryImpl
import juniar.nicolas.fauna.`in`.app.data.repository.DiscoveryRepositoryImpl
import juniar.nicolas.fauna.`in`.app.data.repository.FaunaRepositoryImpl
import juniar.nicolas.fauna.`in`.app.data.repository.SettingsRepositoryImpl
import juniar.nicolas.fauna.`in`.app.domain.repository.BookmarkRepository
import juniar.nicolas.fauna.`in`.app.domain.repository.DiscoveryRepository
import juniar.nicolas.fauna.`in`.app.domain.repository.FaunaRepository
import juniar.nicolas.fauna.`in`.app.domain.repository.SettingsRepository
import juniar.nicolas.fauna.`in`.app.domain.usecase.GetAnimalDetailUseCase
import juniar.nicolas.fauna.`in`.app.domain.usecase.GetAnimalListUseCase
import juniar.nicolas.fauna.`in`.app.domain.usecase.GetBookmarksUseCase
import juniar.nicolas.fauna.`in`.app.domain.usecase.GetEncyclopediaInsightsUseCase
import juniar.nicolas.fauna.`in`.app.domain.usecase.GetEncyclopediaOverviewUseCase
import juniar.nicolas.fauna.`in`.app.domain.usecase.GetTaxonomyChildrenUseCase
import juniar.nicolas.fauna.`in`.app.domain.usecase.ManageLanguageUseCase
import juniar.nicolas.fauna.`in`.app.domain.usecase.MarkSpeciesDiscoveredUseCase
import juniar.nicolas.fauna.`in`.app.domain.usecase.ToggleBookmarkUseCase

class AppContainer(context: Context) {

    private val databaseHelper: FaunaDatabaseHelper by lazy {
        FaunaDatabaseHelper(context.applicationContext)
    }

    private val faunaLocalDataSource: FaunaLocalDataSource by lazy {
        SqliteFaunaLocalDataSource(databaseHelper)
    }

    private val bookmarkLocalDataSource: BookmarkLocalDataSource by lazy {
        SqliteBookmarkLocalDataSource(databaseHelper)
    }

    private val discoveryLocalDataSource: DiscoveryLocalDataSource by lazy {
        SqliteDiscoveryLocalDataSource(databaseHelper)
    }

    private val settingsLocalDataSource: SettingsLocalDataSource by lazy {
        SharedPreferencesSettingsLocalDataSource(context.applicationContext)
    }

    val faunaRepository: FaunaRepository by lazy {
        FaunaRepositoryImpl(faunaLocalDataSource)
    }

    val bookmarkRepository: BookmarkRepository by lazy {
        BookmarkRepositoryImpl(bookmarkLocalDataSource)
    }

    val discoveryRepository: DiscoveryRepository by lazy {
        DiscoveryRepositoryImpl(discoveryLocalDataSource)
    }

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepositoryImpl(settingsLocalDataSource)
    }

    val manageLanguageUseCase: ManageLanguageUseCase by lazy {
        ManageLanguageUseCase(settingsRepository = settingsRepository)
    }

    val getEncyclopediaOverviewUseCase: GetEncyclopediaOverviewUseCase by lazy {
        GetEncyclopediaOverviewUseCase(
            faunaRepository = faunaRepository,
            bookmarkRepository = bookmarkRepository,
        )
    }

    val getEncyclopediaInsightsUseCase: GetEncyclopediaInsightsUseCase by lazy {
        GetEncyclopediaInsightsUseCase(
            faunaRepository = faunaRepository,
            bookmarkRepository = bookmarkRepository,
            discoveryRepository = discoveryRepository,
        )
    }

    val markSpeciesDiscoveredUseCase: MarkSpeciesDiscoveredUseCase by lazy {
        MarkSpeciesDiscoveredUseCase(discoveryRepository = discoveryRepository)
    }

    val getTaxonomyChildrenUseCase: GetTaxonomyChildrenUseCase by lazy {
        GetTaxonomyChildrenUseCase(faunaRepository = faunaRepository)
    }

    val getAnimalListUseCase: GetAnimalListUseCase by lazy {
        GetAnimalListUseCase(faunaRepository = faunaRepository)
    }

    val getAnimalDetailUseCase: GetAnimalDetailUseCase by lazy {
        GetAnimalDetailUseCase(
            faunaRepository = faunaRepository,
            bookmarkRepository = bookmarkRepository,
        )
    }

    val getBookmarksUseCase: GetBookmarksUseCase by lazy {
        GetBookmarksUseCase(
            faunaRepository = faunaRepository,
            bookmarkRepository = bookmarkRepository,
        )
    }

    val toggleBookmarkUseCase: ToggleBookmarkUseCase by lazy {
        ToggleBookmarkUseCase(bookmarkRepository = bookmarkRepository)
    }
}
