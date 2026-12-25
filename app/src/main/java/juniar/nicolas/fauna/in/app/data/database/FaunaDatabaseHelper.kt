package juniar.nicolas.fauna.`in`.app.data.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import juniar.nicolas.fauna.`in`.app.data.database.FaunaDatabaseContract.Animals
import juniar.nicolas.fauna.`in`.app.data.database.FaunaDatabaseContract.Bookmarks
import juniar.nicolas.fauna.`in`.app.data.database.FaunaDatabaseContract.DiscoveredSpecies
import juniar.nicolas.fauna.`in`.app.data.database.FaunaDatabaseContract.FunFacts
import juniar.nicolas.fauna.`in`.app.data.database.seed.FaunaSeedData
import juniar.nicolas.fauna.`in`.app.data.dto.AnimalDto

class FaunaDatabaseHelper(
    context: Context,
) : SQLiteOpenHelper(
    context.applicationContext,
    FaunaDatabaseContract.DATABASE_NAME,
    null,
    FaunaDatabaseContract.DATABASE_VERSION,
) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        createSchemaIfMissing(db)
        upsertAnimalsAndFacts(db, FaunaSeedData.allAnimals)
        seedStarterBookmarks(db, FaunaSeedData.allAnimals, FaunaSeedData.starterBookmarkIds)
    }

    /**
     * Non-destructive migration:
     * - Ensures new tables/indexes exist (e.g., `discovered_species` added in v3).
     * - Upserts catalog rows using UPDATE + INSERT IGNORE so foreign-key `ON DELETE CASCADE`
     *   never wipes existing user `bookmarks` or `discovered_species`.
     * - Removes only catalog species that no longer exist in the seed.
     */
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        createSchemaIfMissing(db)
        upsertAnimalsAndFacts(db, FaunaSeedData.allAnimals)
    }

    private fun createSchemaIfMissing(db: SQLiteDatabase) {
        db.execSQL(Animals.CREATE_TABLE.replace("CREATE TABLE ", "CREATE TABLE IF NOT EXISTS "))
        Animals.CREATE_INDEXES.forEach { sql ->
            db.execSQL(sql.replace("CREATE INDEX ", "CREATE INDEX IF NOT EXISTS "))
        }
        db.execSQL(FunFacts.CREATE_TABLE.replace("CREATE TABLE ", "CREATE TABLE IF NOT EXISTS "))
        db.execSQL(FunFacts.CREATE_INDEX.replace("CREATE INDEX ", "CREATE INDEX IF NOT EXISTS "))
        db.execSQL(Bookmarks.CREATE_TABLE)
        db.execSQL(DiscoveredSpecies.CREATE_TABLE)
    }

    private fun upsertAnimalsAndFacts(
        db: SQLiteDatabase,
        animals: List<AnimalDto>,
    ) {
        val validIds = animals.mapTo(hashSetOf()) { it.id }

        db.beginTransaction()
        try {
            val animalValues = ContentValues()
            val factValues = ContentValues()

            animals.forEach { animal ->
                animalValues.clear()
                animalValues.put(Animals.COL_COMMON_NAME, animal.commonName)
                animalValues.put(Animals.COL_SCIENTIFIC_NAME, animal.scientificName)
                animalValues.put(Animals.COL_KINGDOM, animal.kingdom)
                animalValues.put(Animals.COL_PHYLUM, animal.phylum)
                animalValues.put(Animals.COL_CLASS, animal.animalClass)
                animalValues.put(Animals.COL_ORDER, animal.order)
                animalValues.put(Animals.COL_FAMILY, animal.family)
                animalValues.put(Animals.COL_GENUS, animal.genus)
                animalValues.put(Animals.COL_SPECIES, animal.species)
                animalValues.put(Animals.COL_CONSERVATION_CODE, animal.conservationCode)
                animalValues.put(Animals.COL_HABITAT, animal.habitat)
                animalValues.put(Animals.COL_DIET, animal.diet)
                animalValues.put(Animals.COL_LIFESPAN, animal.lifespan)
                animalValues.put(Animals.COL_AVERAGE_WEIGHT, animal.averageWeight)
                animalValues.put(Animals.COL_REGION, animal.region)
                animalValues.put(Animals.COL_IS_INDONESIAN_ENDEMIC, if (animal.isIndonesianEndemic) 1 else 0)
                animalValues.put(Animals.COL_SUMMARY, animal.summary)
                animalValues.put(Animals.COL_DESCRIPTION, animal.description)
                animalValues.put(Animals.COL_ACCENT_HEX, animal.accentHex)
                animalValues.put(Animals.COL_ICON_KEY, animal.iconKey)

                // UPDATE existing row first so we never trigger ON DELETE CASCADE on child tables.
                val updated = db.update(
                    Animals.TABLE,
                    animalValues,
                    "${Animals.COL_ID} = ?",
                    arrayOf(animal.id),
                )
                if (updated == 0) {
                    animalValues.put(Animals.COL_ID, animal.id)
                    db.insertWithOnConflict(
                        Animals.TABLE,
                        null,
                        animalValues,
                        SQLiteDatabase.CONFLICT_IGNORE,
                    )
                }

                // Refresh fun facts safely for this species.
                db.delete(
                    FunFacts.TABLE,
                    "${FunFacts.COL_ANIMAL_ID} = ?",
                    arrayOf(animal.id),
                )
                animal.funFacts.forEachIndexed { index, fact ->
                    factValues.clear()
                    factValues.put(FunFacts.COL_ANIMAL_ID, animal.id)
                    factValues.put(FunFacts.COL_FACT_ORDER, index)
                    factValues.put(FunFacts.COL_FACT_TEXT, fact)
                    db.insertOrThrow(FunFacts.TABLE, null, factValues)
                }
            }

            // Prune any obsolete catalog species no longer in the seed (and their orphan rows cascade cleanly).
            val existingIds = mutableListOf<String>()
            db.rawQuery("SELECT ${Animals.COL_ID} FROM ${Animals.TABLE}", null).use { cursor ->
                val idx = cursor.getColumnIndexOrThrow(Animals.COL_ID)
                while (cursor.moveToNext()) {
                    existingIds.add(cursor.getString(idx))
                }
            }
            existingIds
                .filterNot { it in validIds }
                .forEach { obsoleteId ->
                    db.delete(
                        Animals.TABLE,
                        "${Animals.COL_ID} = ?",
                        arrayOf(obsoleteId),
                    )
                }

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun seedStarterBookmarks(
        db: SQLiteDatabase,
        animals: List<AnimalDto>,
        starterBookmarkIds: List<String>,
    ) {
        val validIds = animals.mapTo(hashSetOf()) { it.id }
        val now = System.currentTimeMillis()
        val bookmarkValues = ContentValues()

        db.beginTransaction()
        try {
            starterBookmarkIds
                .filter { it in validIds }
                .forEachIndexed { idx, animalId ->
                    bookmarkValues.clear()
                    bookmarkValues.put(Bookmarks.COL_ANIMAL_ID, animalId)
                    bookmarkValues.put(Bookmarks.COL_CREATED_AT, now - idx * 1_000L)
                    db.insertWithOnConflict(
                        Bookmarks.TABLE,
                        null,
                        bookmarkValues,
                        SQLiteDatabase.CONFLICT_IGNORE,
                    )
                }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}
