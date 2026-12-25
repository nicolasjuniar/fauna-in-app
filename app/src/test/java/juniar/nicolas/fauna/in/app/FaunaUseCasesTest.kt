package juniar.nicolas.fauna.`in`.app

import juniar.nicolas.fauna.`in`.app.data.datasource.InMemoryBookmarkLocalDataSource
import juniar.nicolas.fauna.`in`.app.data.datasource.SeededFaunaDataSource
import juniar.nicolas.fauna.`in`.app.data.repository.BookmarkRepositoryImpl
import juniar.nicolas.fauna.`in`.app.data.repository.FaunaRepositoryImpl
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomyRank
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomySelection
import juniar.nicolas.fauna.`in`.app.domain.usecase.GetAnimalDetailUseCase
import juniar.nicolas.fauna.`in`.app.domain.usecase.GetBookmarksUseCase
import juniar.nicolas.fauna.`in`.app.domain.usecase.GetEncyclopediaOverviewUseCase
import juniar.nicolas.fauna.`in`.app.domain.usecase.GetTaxonomyChildrenUseCase
import juniar.nicolas.fauna.`in`.app.domain.usecase.ToggleBookmarkUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FaunaUseCasesTest {

    private lateinit var getOverview: GetEncyclopediaOverviewUseCase
    private lateinit var getTaxonomyChildren: GetTaxonomyChildrenUseCase
    private lateinit var getAnimalDetail: GetAnimalDetailUseCase
    private lateinit var getBookmarks: GetBookmarksUseCase
    private lateinit var toggleBookmark: ToggleBookmarkUseCase

    @Before
    fun setUp() {
        val faunaRepo = FaunaRepositoryImpl(SeededFaunaDataSource())
        val bookmarkRepo = BookmarkRepositoryImpl(InMemoryBookmarkLocalDataSource())

        getOverview = GetEncyclopediaOverviewUseCase(faunaRepo, bookmarkRepo)
        getTaxonomyChildren = GetTaxonomyChildrenUseCase(faunaRepo)
        getAnimalDetail = GetAnimalDetailUseCase(faunaRepo, bookmarkRepo)
        getBookmarks = GetBookmarksUseCase(faunaRepo, bookmarkRepo)
        toggleBookmark = ToggleBookmarkUseCase(bookmarkRepo)
    }

    @Test
    fun `toggleBookmark updates detail state bookmarks list and overview stats`() = runBlocking {
        assertFalse(getAnimalDetail("komodo-dragon").first()!!.isBookmarked)
        assertEquals(0, getOverview().first().stats.bookmarkedCount)

        toggleBookmark("komodo-dragon")

        val detailAfterSave = getAnimalDetail("komodo-dragon").first()
        assertNotNull(detailAfterSave)
        assertTrue(detailAfterSave!!.isBookmarked)
        assertEquals(listOf("komodo-dragon"), getBookmarks().first().map { it.id })
        assertEquals(1, getOverview().first().stats.bookmarkedCount)

        toggleBookmark("komodo-dragon")
        assertFalse(getAnimalDetail("komodo-dragon").first()!!.isBookmarked)
        assertTrue(getBookmarks().first().isEmpty())
    }

    @Test
    fun `getTaxonomyChildren exposes child rank and matching species`() = runBlocking {
        val result = getTaxonomyChildren(
            listOf(
                TaxonomySelection(TaxonomyRank.KINGDOM, "Animalia"),
                TaxonomySelection(TaxonomyRank.PHYLUM, "Chordata"),
                TaxonomySelection(TaxonomyRank.CLASS, "Aves"),
            ),
        ).first()

        assertEquals(TaxonomyRank.ORDER, result.childRank)
        assertTrue(result.childNodes.any { it.name == "Passeriformes" })
        assertTrue(result.childNodes.any { it.name == "Psittaciformes" })
        assertEquals(30, result.speciesInScope.size)
    }

    @Test
    fun `overview exposes populated stats featured endemic phyla and classes`() = runBlocking {
        val overview = getOverview().first()

        assertTrue(overview.stats.totalSpecies >= 200)
        assertEquals(9, overview.stats.totalPhyla)
        assertTrue(overview.stats.totalClasses >= 25)
        assertEquals(8, overview.featuredAnimals.size)
        assertTrue(overview.endemicSpotlight.isNotEmpty())
        assertEquals(9, overview.phylumEntries.size)
        assertTrue(overview.classEntries.size >= 25)
    }
}
