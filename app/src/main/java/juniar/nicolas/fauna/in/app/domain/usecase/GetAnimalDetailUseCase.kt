package juniar.nicolas.fauna.`in`.app.domain.usecase

import juniar.nicolas.fauna.`in`.app.domain.model.AnimalDetail
import juniar.nicolas.fauna.`in`.app.domain.repository.BookmarkRepository
import juniar.nicolas.fauna.`in`.app.domain.repository.FaunaRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalCoroutinesApi::class)
class GetAnimalDetailUseCase(
    private val faunaRepository: FaunaRepository,
    private val bookmarkRepository: BookmarkRepository,
) {
    operator fun invoke(animalId: String): Flow<AnimalDetail?> =
        faunaRepository.observeAnimalById(animalId).flatMapLatest { animal ->
            if (animal == null) {
                flowOf(null)
            } else {
                combine(
                    bookmarkRepository.observeBookmarkedIds(),
                    faunaRepository.observeRelatedAnimals(animal, limit = 6),
                ) { bookmarkedIds, related ->
                    AnimalDetail(
                        animal = animal,
                        isBookmarked = animal.id in bookmarkedIds,
                        relatedSpecies = related,
                    )
                }
            }
        }
}
