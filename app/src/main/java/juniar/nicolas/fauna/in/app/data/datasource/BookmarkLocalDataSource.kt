package juniar.nicolas.fauna.`in`.app.data.datasource

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface BookmarkLocalDataSource {
    fun observeBookmarkedIds(): Flow<Set<String>>
    suspend fun toggleBookmark(animalId: String)
    suspend fun setBookmark(animalId: String, bookmarked: Boolean)
}

class InMemoryBookmarkLocalDataSource(
    initialIds: Set<String> = emptySet(),
) : BookmarkLocalDataSource {
    private val bookmarkedIds = MutableStateFlow(initialIds)

    override fun observeBookmarkedIds(): Flow<Set<String>> = bookmarkedIds.asStateFlow()

    override suspend fun toggleBookmark(animalId: String) {
        bookmarkedIds.update { current ->
            if (animalId in current) current - animalId else current + animalId
        }
    }

    override suspend fun setBookmark(animalId: String, bookmarked: Boolean) {
        bookmarkedIds.update { current ->
            if (bookmarked) current + animalId else current - animalId
        }
    }
}
