package juniar.nicolas.fauna.`in`.app

import juniar.nicolas.fauna.`in`.app.data.datasource.InMemoryBookmarkLocalDataSource
import juniar.nicolas.fauna.`in`.app.data.datasource.InMemoryDiscoveryLocalDataSource
import juniar.nicolas.fauna.`in`.app.data.datasource.SeededFaunaDataSource
import juniar.nicolas.fauna.`in`.app.data.repository.BookmarkRepositoryImpl
import juniar.nicolas.fauna.`in`.app.data.repository.DiscoveryRepositoryImpl
import juniar.nicolas.fauna.`in`.app.data.repository.FaunaRepositoryImpl
import juniar.nicolas.fauna.`in`.app.domain.usecase.GetEncyclopediaInsightsUseCase
import juniar.nicolas.fauna.`in`.app.domain.usecase.MarkSpeciesDiscoveredUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FaunaInsightsTest {

    private lateinit var getInsights: GetEncyclopediaInsightsUseCase
    private lateinit var markDiscovered: MarkSpeciesDiscoveredUseCase

    @Before
    fun setUp() {
        val faunaRepo = FaunaRepositoryImpl(SeededFaunaDataSource())
        val bookmarkRepo = BookmarkRepositoryImpl(InMemoryBookmarkLocalDataSource(setOf("komodo-dragon", "blue-whale")))
        val discoveryRepo = DiscoveryRepositoryImpl(InMemoryDiscoveryLocalDataSource())

        getInsights = GetEncyclopediaInsightsUseCase(faunaRepo, bookmarkRepo, discoveryRepo)
        markDiscovered = MarkSpeciesDiscoveredUseCase(discoveryRepo)
    }

    @Test
    fun `conservation and phylum breakdowns sum accurately to total species`() = runBlocking {
        val insights = getInsights().first()

        assertEquals(213, insights.totalSpecies)
        assertEquals(9, insights.totalPhyla)
        assertEquals(2, insights.bookmarkedCount)
        assertEquals(0, insights.discoveredCount)
        assertEquals(
            insights.totalSpecies,
            insights.conservationBreakdown.sumOf { it.count },
        )
        assertEquals(
            insights.totalSpecies,
            insights.phylumProgress.sumOf { it.totalCount },
        )
    }

    @Test
    fun `marking species discovered updates totals phylum progress endemic count and resets cleanly`() = runBlocking {
        markDiscovered("komodo-dragon") // Chordata, Indonesian endemic
        markDiscovered("sumatran-tiger") // Chordata, Indonesian endemic
        markDiscovered("blue-ringed-octopus") // Mollusca, not endemic
        markDiscovered("unknown-species-id") // ignored by valid ID intersection

        val afterMark = getInsights().first()
        assertEquals(3, afterMark.discoveredCount)
        assertEquals(2, afterMark.endemicDiscoveredCount)
        assertEquals(2, afterMark.phylumProgress.first { it.name == "Chordata" }.discoveredCount)
        assertEquals(1, afterMark.phylumProgress.first { it.name == "Mollusca" }.discoveredCount)
        assertTrue(afterMark.completionFraction > 0f)

        markDiscovered.clearAll()

        val afterReset = getInsights().first()
        assertEquals(0, afterReset.discoveredCount)
        assertEquals(0, afterReset.endemicDiscoveredCount)
        assertEquals(2, afterReset.bookmarkedCount) // bookmarks stay untouched!
    }
}
