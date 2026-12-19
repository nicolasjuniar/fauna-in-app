package juniar.nicolas.fauna.`in`.app

import juniar.nicolas.fauna.`in`.app.data.database.seed.FaunaSeedData
import juniar.nicolas.fauna.`in`.app.data.datasource.SeededFaunaDataSource
import juniar.nicolas.fauna.`in`.app.data.repository.FaunaRepositoryImpl
import juniar.nicolas.fauna.`in`.app.domain.model.AnimalSortOrder
import juniar.nicolas.fauna.`in`.app.domain.model.ConservationStatus
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomyRank
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomySelection
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FaunaRepositoryImplTest {

    private lateinit var repository: FaunaRepositoryImpl

    @Before
    fun setUp() {
        repository = FaunaRepositoryImpl(SeededFaunaDataSource())
    }

    @Test
    fun `seed dataset has unique ids valid conservation codes and valid starter bookmarks`() {
        val animals = FaunaSeedData.allAnimals
        val ids = animals.map { it.id }
        assertTrue("Expected at least 120 seeded species, got ${animals.size}", animals.size >= 120)
        assertEquals("Duplicate animal IDs detected", ids.size, ids.toSet().size)

        val validCodes = ConservationStatus.entries.map { it.code }.toSet()
        animals.forEach { dto ->
            assertTrue("Invalid conservation code ${dto.conservationCode} on ${dto.id}", dto.conservationCode in validCodes)
            assertTrue("Blank commonName on ${dto.id}", dto.commonName.isNotBlank())
            assertTrue("Blank scientificName on ${dto.id}", dto.scientificName.isNotBlank())
            assertTrue("Missing funFacts on ${dto.id}", dto.funFacts.isNotEmpty())
        }

        val idSet = ids.toSet()
        assertTrue(FaunaSeedData.starterBookmarkIds.isNotEmpty())
        assertTrue(FaunaSeedData.starterBookmarkIds.all { it in idSet })
    }

    @Test
    fun `observeTaxonomyNodes at root returns all seven phyla sorted by count`() = runBlocking {
        val nodes = repository.observeTaxonomyNodes(
            path = listOf(TaxonomySelection(TaxonomyRank.KINGDOM, "Animalia")),
        ).first()

        assertEquals(7, nodes.size)
        assertEquals("Chordata", nodes.first().name)
        val names = nodes.map { it.name }.toSet()
        assertTrue(names.containsAll(setOf("Chordata", "Arthropoda", "Mollusca", "Cnidaria", "Echinodermata", "Porifera", "Annelida")))
        assertTrue(nodes.all { it.rank == TaxonomyRank.PHYLUM })
    }

    @Test
    fun `drilling down through Carnivora returns Felidae with all six seeded cats`() = runBlocking {
        val path = listOf(
            TaxonomySelection(TaxonomyRank.KINGDOM, "Animalia"),
            TaxonomySelection(TaxonomyRank.PHYLUM, "Chordata"),
            TaxonomySelection(TaxonomyRank.CLASS, "Mammalia"),
            TaxonomySelection(TaxonomyRank.ORDER, "Carnivora"),
            TaxonomySelection(TaxonomyRank.FAMILY, "Felidae"),
        )
        val species = repository.observeAnimalsByTaxonomy(path).first()
        assertEquals(6, species.size)
        assertTrue(species.any { it.id == "sumatran-tiger" })
        assertTrue(species.any { it.id == "snow-leopard" })
        assertTrue(species.any { it.id == "cheetah" })
    }

    @Test
    fun `observeFilteredAnimals matches scientific name and taxonomy family`() = runBlocking {
        val pantheraResults = repository.observeFilteredAnimals(query = "panthera").first()
        assertEquals(4, pantheraResults.size)

        val varanidaeResults = repository.observeFilteredAnimals(query = "Varanidae").first()
        assertEquals(1, varanidaeResults.size)
        assertEquals("komodo-dragon", varanidaeResults.first().id)
    }

    @Test
    fun `observeFilteredAnimals supports endemic filter and conservation sorting`() = runBlocking {
        val endemics = repository.observeFilteredAnimals(
            onlyIndonesianEndemic = true,
            sortOrder = AnimalSortOrder.CONSERVATION_DESC,
        ).first()

        assertTrue(endemics.size >= 8)
        assertTrue(endemics.all { it.isIndonesianEndemic })
        assertEquals(ConservationStatus.CRITICALLY_ENDANGERED, endemics.first().conservationStatus)
    }

    @Test
    fun `observeRelatedAnimals prioritizes same genus and family before broader taxa`() = runBlocking {
        val tiger = repository.observeAnimalById("sumatran-tiger").first()
        assertNotNull(tiger)

        val related = repository.observeRelatedAnimals(tiger!!, limit = 4).first()
        assertEquals(4, related.size)
        assertFalse(related.any { it.id == tiger.id })
        assertTrue(related.take(3).all { it.taxonomy.genus == "Panthera" })
        assertTrue(related.all { it.taxonomy.family == "Felidae" })
    }
}
