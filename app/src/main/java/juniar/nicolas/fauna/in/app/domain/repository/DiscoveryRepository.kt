package juniar.nicolas.fauna.`in`.app.domain.repository

import kotlinx.coroutines.flow.Flow

interface DiscoveryRepository {
    fun observeDiscoveredIds(): Flow<Set<String>>
    suspend fun markDiscovered(animalId: String)
    suspend fun clearAll()
}
