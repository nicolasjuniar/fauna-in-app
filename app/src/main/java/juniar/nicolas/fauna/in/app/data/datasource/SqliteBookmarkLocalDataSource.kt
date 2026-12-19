package juniar.nicolas.fauna.`in`.app.data.datasource

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import juniar.nicolas.fauna.`in`.app.data.database.FaunaDatabaseContract.Bookmarks
import juniar.nicolas.fauna.`in`.app.data.database.FaunaDatabaseHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class SqliteBookmarkLocalDataSource(
    private val databaseHelper: FaunaDatabaseHelper,
) : BookmarkLocalDataSource {

    private val bookmarkedIds = MutableStateFlow(readAllBookmarkIds())

    override fun observeBookmarkedIds(): Flow<Set<String>> = bookmarkedIds.asStateFlow()

    override suspend fun toggleBookmark(animalId: String) {
        val shouldBookmark = animalId !in bookmarkedIds.value
        setBookmark(animalId, shouldBookmark)
    }

    override suspend fun setBookmark(animalId: String, bookmarked: Boolean) {
        withContext(Dispatchers.IO) {
            val db = databaseHelper.writableDatabase
            if (bookmarked) {
                val values = ContentValues().apply {
                    put(Bookmarks.COL_ANIMAL_ID, animalId)
                    put(Bookmarks.COL_CREATED_AT, System.currentTimeMillis())
                }
                db.insertWithOnConflict(
                    Bookmarks.TABLE,
                    null,
                    values,
                    SQLiteDatabase.CONFLICT_REPLACE,
                )
            } else {
                db.delete(
                    Bookmarks.TABLE,
                    "${Bookmarks.COL_ANIMAL_ID} = ?",
                    arrayOf(animalId),
                )
            }
            bookmarkedIds.value = readAllBookmarkIds()
        }
    }

    private fun readAllBookmarkIds(): Set<String> {
        val result = linkedSetOf<String>()
        databaseHelper.readableDatabase.rawQuery(
            "SELECT ${Bookmarks.COL_ANIMAL_ID} FROM ${Bookmarks.TABLE} ORDER BY ${Bookmarks.COL_CREATED_AT} DESC",
            null,
        ).use { cursor ->
            val idx = cursor.getColumnIndexOrThrow(Bookmarks.COL_ANIMAL_ID)
            while (cursor.moveToNext()) {
                result.add(cursor.getString(idx))
            }
        }
        return result
    }
}
