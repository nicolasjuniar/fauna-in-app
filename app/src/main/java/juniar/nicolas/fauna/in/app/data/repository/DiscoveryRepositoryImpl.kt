package juniar.nicolas.fauna.`in`.app.data.repository

import juniar.nicolas.fauna.`in`.app.data.datasource.DiscoveryLocalDataSource
import juniar.nicolas.fauna.`in`.app.domain.repository.DiscoveryRepository
import kotlinx.coroutines.flow.Flow

class DiscoveryRepositoryImpl(
    private val localDataSource: DiscoveryLocalDataSource,
) : DiscoveryRepository {
    override fun observeDiscoveredIds(): Flow<Set<String>> =
        localDataSource.observeDiscoveredIds()

    override suspend fun markDiscovered(animalId: String) {
        localDataSource.markDiscovered(animalId)
    }

    override suspend fun clearAll() {
        localDataSource.clearAll()
    }
}
