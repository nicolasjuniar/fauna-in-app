package juniar.nicolas.fauna.`in`.app.data.datasource

import juniar.nicolas.fauna.`in`.app.data.dto.AnimalDto
import kotlinx.coroutines.flow.Flow

interface FaunaLocalDataSource {
    fun observeAnimals(): Flow<List<AnimalDto>>
}
