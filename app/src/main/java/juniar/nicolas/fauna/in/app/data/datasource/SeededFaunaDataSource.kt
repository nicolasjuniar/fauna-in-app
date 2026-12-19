package juniar.nicolas.fauna.`in`.app.data.datasource

import juniar.nicolas.fauna.`in`.app.data.database.seed.FaunaSeedData
import juniar.nicolas.fauna.`in`.app.data.dto.AnimalDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class SeededFaunaDataSource(
    private val animals: List<AnimalDto> = FaunaSeedData.allAnimals,
) : FaunaLocalDataSource {
    override fun observeAnimals(): Flow<List<AnimalDto>> = flowOf(animals)
}
