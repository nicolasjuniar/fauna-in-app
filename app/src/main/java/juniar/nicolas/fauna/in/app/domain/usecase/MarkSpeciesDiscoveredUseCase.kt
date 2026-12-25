package juniar.nicolas.fauna.`in`.app.domain.usecase

import juniar.nicolas.fauna.`in`.app.domain.repository.DiscoveryRepository
import kotlinx.coroutines.flow.Flow

class MarkSpeciesDiscoveredUseCase(
    private val discoveryRepository: DiscoveryRepository,
) {
    fun observeDiscoveredIds(): Flow<Set<String>> = discoveryRepository.observeDiscoveredIds()

    suspend operator fun invoke(animalId: String) {
        if (animalId.isNotBlank()) {
            discoveryRepository.markDiscovered(animalId)
        }
    }

    suspend fun clearAll() {
        discoveryRepository.clearAll()
    }
}
