package juniar.nicolas.fauna.`in`.app.domain.repository

import kotlinx.coroutines.flow.Flow

interface BookmarkRepository {
    fun observeBookmarkedIds(): Flow<Set<String>>

    suspend fun toggleBookmark(animalId: String)

    suspend fun setBookmark(animalId: String, bookmarked: Boolean)
}
