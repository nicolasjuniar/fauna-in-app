package juniar.nicolas.fauna.`in`.app.domain.usecase

import juniar.nicolas.fauna.`in`.app.domain.model.Animal
import juniar.nicolas.fauna.`in`.app.domain.repository.BookmarkRepository
import juniar.nicolas.fauna.`in`.app.domain.repository.FaunaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class GetBookmarksUseCase(
    private val faunaRepository: FaunaRepository,
    private val bookmarkRepository: BookmarkRepository,
) {
    operator fun invoke(): Flow<List<Animal>> = combine(
        faunaRepository.observeAllAnimals(),
        bookmarkRepository.observeBookmarkedIds(),
    ) { animals, ids ->
        animals
            .filter { it.id in ids }
            .sortedBy { it.commonName }
    }

    fun observeIds(): Flow<Set<String>> = bookmarkRepository.observeBookmarkedIds()
}
