package juniar.nicolas.fauna.`in`.app.domain.usecase

import juniar.nicolas.fauna.`in`.app.domain.repository.BookmarkRepository

class ToggleBookmarkUseCase(
    private val bookmarkRepository: BookmarkRepository,
) {
    suspend operator fun invoke(animalId: String) {
        bookmarkRepository.toggleBookmark(animalId)
    }

    suspend fun set(animalId: String, bookmarked: Boolean) {
        bookmarkRepository.setBookmark(animalId, bookmarked)
    }
}
