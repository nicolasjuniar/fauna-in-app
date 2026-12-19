package juniar.nicolas.fauna.`in`.app.domain.usecase

import juniar.nicolas.fauna.`in`.app.domain.model.EncyclopediaOverview
import juniar.nicolas.fauna.`in`.app.domain.model.EncyclopediaStats
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomyNode
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomyRank
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomySelection
import juniar.nicolas.fauna.`in`.app.domain.repository.BookmarkRepository
import juniar.nicolas.fauna.`in`.app.domain.repository.FaunaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class GetEncyclopediaOverviewUseCase(
    private val faunaRepository: FaunaRepository,
    private val bookmarkRepository: BookmarkRepository,
) {
    operator fun invoke(): Flow<EncyclopediaOverview> = combine(
        faunaRepository.observeAllAnimals(),
        faunaRepository.observeTaxonomyNodes(
            path = listOf(TaxonomySelection(TaxonomyRank.KINGDOM, "Animalia")),
        ),
        bookmarkRepository.observeBookmarkedIds(),
    ) { animals, phyla, bookmarkedIds ->
        val stats = EncyclopediaStats(
            totalSpecies = animals.size,
            totalPhyla = animals.map { it.taxonomy.phylum }.distinct().size,
            totalClasses = animals.map { it.taxonomy.animalClass }.distinct().size,
            totalOrders = animals.map { it.taxonomy.order }.distinct().size,
            totalFamilies = animals.map { it.taxonomy.family }.distinct().size,
            threatenedCount = animals.count { it.conservationStatus.isThreatened },
            endemicCount = animals.count { it.isIndonesianEndemic },
            bookmarkedCount = bookmarkedIds.size,
        )

        val featuredIds = listOf(
            "komodo-dragon",
            "sumatran-tiger",
            "snow-leopard",
            "blue-whale",
            "king-bird-of-paradise",
            "peacock-mantis-shrimp",
            "blue-ringed-octopus",
            "reef-manta-ray",
        )
        val featured = featuredIds
            .mapNotNull { id -> animals.find { it.id == id } }
            .ifEmpty { animals.take(6) }

        val endemicSpotlight = animals
            .filter { it.isIndonesianEndemic }
            .sortedByDescending { it.conservationStatus.severity }

        val classEntries = animals
            .groupBy { it.taxonomy.animalClass }
            .map { (className, members) ->
                val sample = members.first()
                TaxonomyNode(
                    rank = TaxonomyRank.CLASS,
                    name = className,
                    subtitle = sample.taxonomy.phylum,
                    speciesCount = members.size,
                    childGroupCount = members.map { it.taxonomy.order }.distinct().size,
                    accentHex = sample.accentHex,
                    categoryIconKey = sample.iconKey,
                    sampleCommonNames = members.take(3).map { it.commonName },
                )
            }
            .sortedByDescending { it.speciesCount }

        EncyclopediaOverview(
            stats = stats,
            featuredAnimals = featured,
            endemicSpotlight = endemicSpotlight,
            phylumEntries = phyla,
            classEntries = classEntries,
        )
    }
}
