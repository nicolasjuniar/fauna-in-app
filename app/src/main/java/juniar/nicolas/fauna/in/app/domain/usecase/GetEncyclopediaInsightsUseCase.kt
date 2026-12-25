package juniar.nicolas.fauna.`in`.app.domain.usecase

import juniar.nicolas.fauna.`in`.app.domain.model.ConservationBreakdownItem
import juniar.nicolas.fauna.`in`.app.domain.model.ConservationStatus
import juniar.nicolas.fauna.`in`.app.domain.model.EncyclopediaInsights
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonProgressItem
import juniar.nicolas.fauna.`in`.app.domain.repository.BookmarkRepository
import juniar.nicolas.fauna.`in`.app.domain.repository.DiscoveryRepository
import juniar.nicolas.fauna.`in`.app.domain.repository.FaunaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class GetEncyclopediaInsightsUseCase(
    private val faunaRepository: FaunaRepository,
    private val bookmarkRepository: BookmarkRepository,
    private val discoveryRepository: DiscoveryRepository,
) {
    operator fun invoke(): Flow<EncyclopediaInsights> = combine(
        faunaRepository.observeAllAnimals(),
        bookmarkRepository.observeBookmarkedIds(),
        discoveryRepository.observeDiscoveredIds(),
    ) { animals, bookmarkedIds, discoveredIds ->
        val total = animals.size
        val validIds = animals.mapTo(hashSetOf()) { it.id }
        val validDiscovered = discoveredIds.intersect(validIds)
        val validBookmarks = bookmarkedIds.intersect(validIds)

        val conservationBreakdown = ConservationStatus.entries
            .sortedByDescending { it.severity }
            .map { status ->
                val count = animals.count { it.conservationStatus == status }
                ConservationBreakdownItem(
                    status = status,
                    count = count,
                    percentage = if (total == 0) 0f else count.toFloat() / total.toFloat(),
                )
            }

        val phylumProgress = animals
            .groupBy { it.taxonomy.phylum }
            .map { (phylum, members) ->
                TaxonProgressItem(
                    name = phylum,
                    phylum = phylum,
                    totalCount = members.size,
                    discoveredCount = members.count { it.id in validDiscovered },
                    accentHex = phylumAccent(phylum, members.first().accentHex),
                )
            }
            .sortedByDescending { it.totalCount }

        val topClassProgress = animals
            .groupBy { it.taxonomy.animalClass }
            .map { (className, members) ->
                val sample = members.first()
                TaxonProgressItem(
                    name = className,
                    phylum = sample.taxonomy.phylum,
                    totalCount = members.size,
                    discoveredCount = members.count { it.id in validDiscovered },
                    accentHex = sample.accentHex,
                )
            }
            .sortedByDescending { it.totalCount }
            .take(8)

        val endemics = animals.filter { it.isIndonesianEndemic }

        EncyclopediaInsights(
            totalSpecies = total,
            totalPhyla = animals.map { it.taxonomy.phylum }.distinct().size,
            totalClasses = animals.map { it.taxonomy.animalClass }.distinct().size,
            totalOrders = animals.map { it.taxonomy.order }.distinct().size,
            totalFamilies = animals.map { it.taxonomy.family }.distinct().size,
            discoveredCount = validDiscovered.size,
            bookmarkedCount = validBookmarks.size,
            threatenedCount = animals.count { it.conservationStatus.isThreatened },
            endemicTotalCount = endemics.size,
            endemicDiscoveredCount = endemics.count { it.id in validDiscovered },
            conservationBreakdown = conservationBreakdown,
            phylumProgress = phylumProgress,
            topClassProgress = topClassProgress,
        )
    }

    private fun phylumAccent(name: String, fallback: Long): Long = when (name) {
        "Chordata" -> 0xFF1B4D3E
        "Arthropoda" -> 0xFFB86B1D
        "Mollusca" -> 0xFF2B5B84
        "Cnidaria" -> 0xFF5D5C99
        "Echinodermata" -> 0xFF7E4A6B
        "Porifera" -> 0xFF9C545E
        "Annelida" -> 0xFF8C4238
        "Ctenophora" -> 0xFF3E9EB8
        "Platyhelminthes" -> 0xFFB84C82
        else -> fallback
    }
}
