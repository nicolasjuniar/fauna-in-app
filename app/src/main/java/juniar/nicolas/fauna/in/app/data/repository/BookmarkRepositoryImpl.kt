package juniar.nicolas.fauna.`in`.app.data.repository

import juniar.nicolas.fauna.`in`.app.data.datasource.BookmarkLocalDataSource
import juniar.nicolas.fauna.`in`.app.domain.repository.BookmarkRepository
import kotlinx.coroutines.flow.Flow

class BookmarkRepositoryImpl(
    private val bookmarkLocalDataSource: BookmarkLocalDataSource,
) : BookmarkRepository {

    override fun observeBookmarkedIds(): Flow<Set<String>> =
        bookmarkLocalDataSource.observeBookmarkedIds()

    override suspend fun toggleBookmark(animalId: String) {
        bookmarkLocalDataSource.toggleBookmark(animalId)
    }

    override suspend fun setBookmark(animalId: String, bookmarked: Boolean) {
        bookmarkLocalDataSource.setBookmark(animalId, bookmarked)
    }
}
