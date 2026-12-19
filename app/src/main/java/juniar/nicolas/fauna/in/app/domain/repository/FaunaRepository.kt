package juniar.nicolas.fauna.`in`.app.domain.repository

import juniar.nicolas.fauna.`in`.app.domain.model.Animal
import juniar.nicolas.fauna.`in`.app.domain.model.AnimalSortOrder
import juniar.nicolas.fauna.`in`.app.domain.model.ConservationStatus
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomyNode
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomySelection
import kotlinx.coroutines.flow.Flow

interface FaunaRepository {
    fun observeAllAnimals(): Flow<List<Animal>>

    fun observeAnimalById(id: String): Flow<Animal?>

    fun observeTaxonomyNodes(path: List<TaxonomySelection>): Flow<List<TaxonomyNode>>

    fun observeAnimalsByTaxonomy(path: List<TaxonomySelection>): Flow<List<Animal>>

    fun observeFilteredAnimals(
        query: String = "",
        taxonomyFilter: TaxonomySelection? = null,
        statusFilter: ConservationStatus? = null,
        onlyIndonesianEndemic: Boolean = false,
        sortOrder: AnimalSortOrder = AnimalSortOrder.NAME_ASC,
    ): Flow<List<Animal>>

    fun observeRelatedAnimals(animal: Animal, limit: Int = 6): Flow<List<Animal>>
}
