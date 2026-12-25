package juniar.nicolas.fauna.`in`.app

import juniar.nicolas.fauna.`in`.app.data.database.seed.FaunaSeedData
import juniar.nicolas.fauna.`in`.app.data.datasource.SeededFaunaDataSource
import juniar.nicolas.fauna.`in`.app.data.mapper.toDomain
import juniar.nicolas.fauna.`in`.app.data.repository.FaunaRepositoryImpl
import juniar.nicolas.fauna.`in`.app.domain.model.AnimalSortOrder
import juniar.nicolas.fauna.`in`.app.domain.model.ConservationStatus
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomyRank
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomySelection
import juniar.nicolas.fauna.`in`.app.presentation.components.sprite.SpriteResolver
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
    fun `seed dataset has over 200 unique species valid conservation codes and valid starter bookmarks`() {
        val animals = FaunaSeedData.allAnimals
        val ids = animals.map { it.id }
        assertTrue("Expected at least 200 seeded species, got ${animals.size}", animals.size >= 200)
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
    fun `every seeded species resolves to a valid handcrafted pixel sprite matrix`() {
        val validKeys = SpriteResolver.availableTemplates()
        assertTrue("Expected 40+ sprite templates", validKeys.size >= 40)

        FaunaSeedData.allAnimals.forEach { dto ->
            val animal = dto.toDomain()
            val key = SpriteResolver.resolveTemplateKey(animal)
            assertTrue("Species ${animal.id} resolved unknown template $key", key in validKeys)
            val matrix = SpriteResolver.resolveMatrix(animal)
            assertEquals("Sprite $key height mismatch", 16, matrix.size)
            matrix.forEachIndexed { rowIdx, row ->
                assertEquals("Sprite $key row $rowIdx width mismatch", 16, row.length)
            }
        }
    }

    @Test
    fun `observeTaxonomyNodes at root returns all nine phyla sorted by count`() = runBlocking {
        val nodes = repository.observeTaxonomyNodes(
            path = listOf(TaxonomySelection(TaxonomyRank.KINGDOM, "Animalia")),
        ).first()

        assertEquals(9, nodes.size)
        assertEquals("Chordata", nodes.first().name)
        val names = nodes.map { it.name }.toSet()
        assertTrue(
            names.containsAll(
                setOf(
                    "Chordata",
                    "Arthropoda",
                    "Mollusca",
                    "Cnidaria",
                    "Echinodermata",
                    "Porifera",
                    "Annelida",
                    "Ctenophora",
                    "Platyhelminthes",
                ),
            ),
        )
        assertTrue(nodes.all { it.rank == TaxonomyRank.PHYLUM })
    }

    @Test
    fun `drilling down through Carnivora returns Felidae with expanded big cats`() = runBlocking {
        val path = listOf(
            TaxonomySelection(TaxonomyRank.KINGDOM, "Animalia"),
            TaxonomySelection(TaxonomyRank.PHYLUM, "Chordata"),
            TaxonomySelection(TaxonomyRank.CLASS, "Mammalia"),
            TaxonomySelection(TaxonomyRank.ORDER, "Carnivora"),
            TaxonomySelection(TaxonomyRank.FAMILY, "Felidae"),
        )
        val species = repository.observeAnimalsByTaxonomy(path).first()
        assertEquals(9, species.size)
        assertTrue(species.any { it.id == "sumatran-tiger" })
        assertTrue(species.any { it.id == "bengal-tiger" })
        assertTrue(species.any { it.id == "snow-leopard" })
        assertTrue(species.any { it.id == "caracal" })
    }

    @Test
    fun `observeFilteredAnimals matches scientific name and taxonomy family`() = runBlocking {
        val pantheraResults = repository.observeFilteredAnimals(query = "panthera").first()
        assertEquals(6, pantheraResults.size)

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

        assertTrue(endemics.size >= 12)
        assertTrue(endemics.all { it.isIndonesianEndemic })
        assertEquals(ConservationStatus.CRITICALLY_ENDANGERED, endemics.first().conservationStatus)
    }

    @Test
    fun `observeRelatedAnimals prioritizes same genus and family before broader taxa`() = runBlocking {
        val tiger = repository.observeAnimalById("sumatran-tiger").first()
        assertNotNull(tiger)

        val related = repository.observeRelatedAnimals(tiger!!, limit = 5).first()
        assertEquals(5, related.size)
        assertFalse(related.any { it.id == tiger.id })
        assertTrue(related.all { it.taxonomy.genus == "Panthera" })
    }
}
