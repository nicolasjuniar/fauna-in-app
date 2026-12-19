package juniar.nicolas.fauna.`in`.app.domain.usecase

import juniar.nicolas.fauna.`in`.app.domain.model.Animal
import juniar.nicolas.fauna.`in`.app.domain.model.AnimalSortOrder
import juniar.nicolas.fauna.`in`.app.domain.model.ConservationStatus
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomySelection
import juniar.nicolas.fauna.`in`.app.domain.repository.FaunaRepository
import kotlinx.coroutines.flow.Flow

class GetAnimalListUseCase(
    private val faunaRepository: FaunaRepository,
) {
    operator fun invoke(
        query: String = "",
        taxonomyFilter: TaxonomySelection? = null,
        statusFilter: ConservationStatus? = null,
        onlyIndonesianEndemic: Boolean = false,
        sortOrder: AnimalSortOrder = AnimalSortOrder.NAME_ASC,
    ): Flow<List<Animal>> = faunaRepository.observeFilteredAnimals(
        query = query.trim(),
        taxonomyFilter = taxonomyFilter,
        statusFilter = statusFilter,
        onlyIndonesianEndemic = onlyIndonesianEndemic,
        sortOrder = sortOrder,
    )
}
