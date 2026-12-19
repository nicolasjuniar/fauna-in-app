package juniar.nicolas.fauna.`in`.app.data.datasource

import juniar.nicolas.fauna.`in`.app.data.database.FaunaDatabaseContract.Animals
import juniar.nicolas.fauna.`in`.app.data.database.FaunaDatabaseContract.FunFacts
import juniar.nicolas.fauna.`in`.app.data.database.FaunaDatabaseHelper
import juniar.nicolas.fauna.`in`.app.data.dto.AnimalDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class SqliteFaunaLocalDataSource(
    private val databaseHelper: FaunaDatabaseHelper,
) : FaunaLocalDataSource {

    override fun observeAnimals(): Flow<List<AnimalDto>> = flow {
        emit(loadAllAnimals())
    }.flowOn(Dispatchers.IO)

    private fun loadAllAnimals(): List<AnimalDto> {
        val db = databaseHelper.readableDatabase

        val factsByAnimalId = mutableMapOf<String, MutableList<String>>()
        db.rawQuery(
            """
                SELECT ${FunFacts.COL_ANIMAL_ID}, ${FunFacts.COL_FACT_TEXT}
                FROM ${FunFacts.TABLE}
                ORDER BY ${FunFacts.COL_ANIMAL_ID} ASC, ${FunFacts.COL_FACT_ORDER} ASC
            """.trimIndent(),
            null,
        ).use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(FunFacts.COL_ANIMAL_ID)
            val textIdx = cursor.getColumnIndexOrThrow(FunFacts.COL_FACT_TEXT)
            while (cursor.moveToNext()) {
                factsByAnimalId
                    .getOrPut(cursor.getString(idIdx)) { mutableListOf() }
                    .add(cursor.getString(textIdx))
            }
        }

        val animals = mutableListOf<AnimalDto>()
        db.rawQuery(
            """
                SELECT * FROM ${Animals.TABLE}
                ORDER BY ${Animals.COL_COMMON_NAME} ASC
            """.trimIndent(),
            null,
        ).use { c ->
            val idIdx = c.getColumnIndexOrThrow(Animals.COL_ID)
            val commonIdx = c.getColumnIndexOrThrow(Animals.COL_COMMON_NAME)
            val scientificIdx = c.getColumnIndexOrThrow(Animals.COL_SCIENTIFIC_NAME)
            val kingdomIdx = c.getColumnIndexOrThrow(Animals.COL_KINGDOM)
            val phylumIdx = c.getColumnIndexOrThrow(Animals.COL_PHYLUM)
            val classIdx = c.getColumnIndexOrThrow(Animals.COL_CLASS)
            val orderIdx = c.getColumnIndexOrThrow(Animals.COL_ORDER)
            val familyIdx = c.getColumnIndexOrThrow(Animals.COL_FAMILY)
            val genusIdx = c.getColumnIndexOrThrow(Animals.COL_GENUS)
            val speciesIdx = c.getColumnIndexOrThrow(Animals.COL_SPECIES)
            val codeIdx = c.getColumnIndexOrThrow(Animals.COL_CONSERVATION_CODE)
            val habitatIdx = c.getColumnIndexOrThrow(Animals.COL_HABITAT)
            val dietIdx = c.getColumnIndexOrThrow(Animals.COL_DIET)
            val lifespanIdx = c.getColumnIndexOrThrow(Animals.COL_LIFESPAN)
            val weightIdx = c.getColumnIndexOrThrow(Animals.COL_AVERAGE_WEIGHT)
            val regionIdx = c.getColumnIndexOrThrow(Animals.COL_REGION)
            val endemicIdx = c.getColumnIndexOrThrow(Animals.COL_IS_INDONESIAN_ENDEMIC)
            val summaryIdx = c.getColumnIndexOrThrow(Animals.COL_SUMMARY)
            val descIdx = c.getColumnIndexOrThrow(Animals.COL_DESCRIPTION)
            val accentIdx = c.getColumnIndexOrThrow(Animals.COL_ACCENT_HEX)
            val iconIdx = c.getColumnIndexOrThrow(Animals.COL_ICON_KEY)

            while (c.moveToNext()) {
                val id = c.getString(idIdx)
                animals.add(
                    AnimalDto(
                        id = id,
                        commonName = c.getString(commonIdx),
                        scientificName = c.getString(scientificIdx),
                        kingdom = c.getString(kingdomIdx),
                        phylum = c.getString(phylumIdx),
                        animalClass = c.getString(classIdx),
                        order = c.getString(orderIdx),
                        family = c.getString(familyIdx),
                        genus = c.getString(genusIdx),
                        species = c.getString(speciesIdx),
                        conservationCode = c.getString(codeIdx),
                        habitat = c.getString(habitatIdx),
                        diet = c.getString(dietIdx),
                        lifespan = c.getString(lifespanIdx),
                        averageWeight = c.getString(weightIdx),
                        region = c.getString(regionIdx),
                        isIndonesianEndemic = c.getInt(endemicIdx) == 1,
                        summary = c.getString(summaryIdx),
                        description = c.getString(descIdx),
                        funFacts = factsByAnimalId[id].orEmpty(),
                        accentHex = c.getLong(accentIdx),
                        iconKey = c.getString(iconIdx),
                    ),
                )
            }
        }
        return animals
    }
}
