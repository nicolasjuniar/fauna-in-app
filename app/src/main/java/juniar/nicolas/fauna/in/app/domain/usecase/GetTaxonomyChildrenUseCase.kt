package juniar.nicolas.fauna.`in`.app.domain.usecase

import juniar.nicolas.fauna.`in`.app.domain.model.Animal
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomyNode
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomyRank
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomySelection
import juniar.nicolas.fauna.`in`.app.domain.repository.FaunaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class TaxonomyLevelResult(
    val path: List<TaxonomySelection>,
    val childRank: TaxonomyRank?,
    val childNodes: List<TaxonomyNode>,
    val speciesInScope: List<Animal>,
)

class GetTaxonomyChildrenUseCase(
    private val faunaRepository: FaunaRepository,
) {
    operator fun invoke(path: List<TaxonomySelection>): Flow<TaxonomyLevelResult> {
        val normalizedPath = path.ifEmpty {
            listOf(TaxonomySelection(TaxonomyRank.KINGDOM, "Animalia"))
        }
        val currentRank = normalizedPath.last().rank
        val childRank = currentRank.nextRank()

        return combine(
            faunaRepository.observeTaxonomyNodes(normalizedPath),
            faunaRepository.observeAnimalsByTaxonomy(normalizedPath),
        ) { childNodes, species ->
            TaxonomyLevelResult(
                path = normalizedPath,
                childRank = childRank,
                childNodes = childNodes,
                speciesInScope = species,
            )
        }
    }
}
