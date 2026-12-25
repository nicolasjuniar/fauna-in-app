package juniar.nicolas.fauna.`in`.app.data.datasource

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import juniar.nicolas.fauna.`in`.app.data.database.FaunaDatabaseContract.DiscoveredSpecies
import juniar.nicolas.fauna.`in`.app.data.database.FaunaDatabaseHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

interface DiscoveryLocalDataSource {
    fun observeDiscoveredIds(): Flow<Set<String>>
    suspend fun markDiscovered(animalId: String)
    suspend fun clearAll()
}

class InMemoryDiscoveryLocalDataSource(
    initialIds: Set<String> = emptySet(),
) : DiscoveryLocalDataSource {
    private val discoveredIds = MutableStateFlow(initialIds)

    override fun observeDiscoveredIds(): Flow<Set<String>> = discoveredIds.asStateFlow()

    override suspend fun markDiscovered(animalId: String) {
        discoveredIds.update { it + animalId }
    }

    override suspend fun clearAll() {
        discoveredIds.value = emptySet()
    }
}

class SqliteDiscoveryLocalDataSource(
    private val databaseHelper: FaunaDatabaseHelper,
) : DiscoveryLocalDataSource {

    private val discoveredIds = MutableStateFlow(readAllDiscoveredIds())

    override fun observeDiscoveredIds(): Flow<Set<String>> = discoveredIds.asStateFlow()

    override suspend fun markDiscovered(animalId: String) {
        if (animalId in discoveredIds.value) return
        withContext(Dispatchers.IO) {
            val values = ContentValues().apply {
                put(DiscoveredSpecies.COL_ANIMAL_ID, animalId)
                put(DiscoveredSpecies.COL_DISCOVERED_AT, System.currentTimeMillis())
            }
            databaseHelper.writableDatabase.insertWithOnConflict(
                DiscoveredSpecies.TABLE,
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE,
            )
            discoveredIds.value = readAllDiscoveredIds()
        }
    }

    override suspend fun clearAll() {
        withContext(Dispatchers.IO) {
            databaseHelper.writableDatabase.delete(DiscoveredSpecies.TABLE, null, null)
            discoveredIds.value = emptySet()
        }
    }

    private fun readAllDiscoveredIds(): Set<String> {
        val result = linkedSetOf<String>()
        databaseHelper.readableDatabase.rawQuery(
            "SELECT ${DiscoveredSpecies.COL_ANIMAL_ID} FROM ${DiscoveredSpecies.TABLE}",
            null,
        ).use { cursor ->
            val idx = cursor.getColumnIndexOrThrow(DiscoveredSpecies.COL_ANIMAL_ID)
            while (cursor.moveToNext()) {
                result.add(cursor.getString(idx))
            }
        }
        return result
    }
}
