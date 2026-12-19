package juniar.nicolas.fauna.`in`.app.data.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import juniar.nicolas.fauna.`in`.app.data.database.FaunaDatabaseContract.Animals
import juniar.nicolas.fauna.`in`.app.data.database.FaunaDatabaseContract.Bookmarks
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
        db.execSQL(Animals.CREATE_TABLE)
        Animals.CREATE_INDEXES.forEach(db::execSQL)
        db.execSQL(FunFacts.CREATE_TABLE)
        db.execSQL(FunFacts.CREATE_INDEX)
        db.execSQL(Bookmarks.CREATE_TABLE)

        seedDatabase(db, FaunaSeedData.allAnimals, FaunaSeedData.starterBookmarkIds)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS ${Bookmarks.TABLE}")
        db.execSQL("DROP TABLE IF EXISTS ${FunFacts.TABLE}")
        db.execSQL("DROP TABLE IF EXISTS ${Animals.TABLE}")
        onCreate(db)
    }

    private fun seedDatabase(
        db: SQLiteDatabase,
        animals: List<AnimalDto>,
        starterBookmarkIds: List<String>,
    ) {
        val validIds = animals.mapTo(hashSetOf()) { it.id }
        val now = System.currentTimeMillis()

        db.beginTransaction()
        try {
            val animalValues = ContentValues()
            val factValues = ContentValues()

            animals.forEach { animal ->
                animalValues.clear()
                animalValues.put(Animals.COL_ID, animal.id)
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
                db.insertOrThrow(Animals.TABLE, null, animalValues)

                animal.funFacts.forEachIndexed { index, fact ->
                    factValues.clear()
                    factValues.put(FunFacts.COL_ANIMAL_ID, animal.id)
                    factValues.put(FunFacts.COL_FACT_ORDER, index)
                    factValues.put(FunFacts.COL_FACT_TEXT, fact)
                    db.insertOrThrow(FunFacts.TABLE, null, factValues)
                }
            }

            val bookmarkValues = ContentValues()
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
