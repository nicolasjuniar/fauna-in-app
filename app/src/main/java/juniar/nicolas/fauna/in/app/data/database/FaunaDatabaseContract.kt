package juniar.nicolas.fauna.`in`.app.data.database

object FaunaDatabaseContract {
    const val DATABASE_NAME = "fauna_encyclopedia.db"
    const val DATABASE_VERSION = 3

    object Animals {
        const val TABLE = "animals"
        const val COL_ID = "id"
        const val COL_COMMON_NAME = "common_name"
        const val COL_SCIENTIFIC_NAME = "scientific_name"
        const val COL_KINGDOM = "kingdom"
        const val COL_PHYLUM = "phylum"
        const val COL_CLASS = "animal_class"
        const val COL_ORDER = "animal_order"
        const val COL_FAMILY = "family"
        const val COL_GENUS = "genus"
        const val COL_SPECIES = "species"
        const val COL_CONSERVATION_CODE = "conservation_code"
        const val COL_HABITAT = "habitat"
        const val COL_DIET = "diet"
        const val COL_LIFESPAN = "lifespan"
        const val COL_AVERAGE_WEIGHT = "average_weight"
        const val COL_REGION = "region"
        const val COL_IS_INDONESIAN_ENDEMIC = "is_indonesian_endemic"
        const val COL_SUMMARY = "summary"
        const val COL_DESCRIPTION = "description"
        const val COL_ACCENT_HEX = "accent_hex"
        const val COL_ICON_KEY = "icon_key"

        val CREATE_TABLE = """
            CREATE TABLE $TABLE (
                $COL_ID TEXT PRIMARY KEY NOT NULL,
                $COL_COMMON_NAME TEXT NOT NULL,
                $COL_SCIENTIFIC_NAME TEXT NOT NULL,
                $COL_KINGDOM TEXT NOT NULL,
                $COL_PHYLUM TEXT NOT NULL,
                $COL_CLASS TEXT NOT NULL,
                $COL_ORDER TEXT NOT NULL,
                $COL_FAMILY TEXT NOT NULL,
                $COL_GENUS TEXT NOT NULL,
                $COL_SPECIES TEXT NOT NULL,
                $COL_CONSERVATION_CODE TEXT NOT NULL,
                $COL_HABITAT TEXT NOT NULL,
                $COL_DIET TEXT NOT NULL,
                $COL_LIFESPAN TEXT NOT NULL,
                $COL_AVERAGE_WEIGHT TEXT NOT NULL,
                $COL_REGION TEXT NOT NULL,
                $COL_IS_INDONESIAN_ENDEMIC INTEGER NOT NULL DEFAULT 0,
                $COL_SUMMARY TEXT NOT NULL,
                $COL_DESCRIPTION TEXT NOT NULL,
                $COL_ACCENT_HEX INTEGER NOT NULL,
                $COL_ICON_KEY TEXT NOT NULL
            )
        """.trimIndent()

        val CREATE_INDEXES = listOf(
            "CREATE INDEX idx_animals_phylum ON $TABLE ($COL_PHYLUM)",
            "CREATE INDEX idx_animals_class ON $TABLE ($COL_CLASS)",
            "CREATE INDEX idx_animals_order ON $TABLE ($COL_ORDER)",
            "CREATE INDEX idx_animals_family ON $TABLE ($COL_FAMILY)",
            "CREATE INDEX idx_animals_genus ON $TABLE ($COL_GENUS)",
            "CREATE INDEX idx_animals_status ON $TABLE ($COL_CONSERVATION_CODE)",
            "CREATE INDEX idx_animals_endemic ON $TABLE ($COL_IS_INDONESIAN_ENDEMIC)",
        )
    }

    object FunFacts {
        const val TABLE = "animal_fun_facts"
        const val COL_ID = "id"
        const val COL_ANIMAL_ID = "animal_id"
        const val COL_FACT_ORDER = "fact_order"
        const val COL_FACT_TEXT = "fact_text"

        val CREATE_TABLE = """
            CREATE TABLE $TABLE (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_ANIMAL_ID TEXT NOT NULL,
                $COL_FACT_ORDER INTEGER NOT NULL,
                $COL_FACT_TEXT TEXT NOT NULL,
                FOREIGN KEY ($COL_ANIMAL_ID) REFERENCES ${Animals.TABLE}(${Animals.COL_ID}) ON DELETE CASCADE
            )
        """.trimIndent()

        const val CREATE_INDEX =
            "CREATE INDEX idx_fun_facts_animal_id ON $TABLE ($COL_ANIMAL_ID, $COL_FACT_ORDER)"
    }

    object Bookmarks {
        const val TABLE = "bookmarks"
        const val COL_ANIMAL_ID = "animal_id"
        const val COL_CREATED_AT = "created_at"

        val CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS $TABLE (
                $COL_ANIMAL_ID TEXT PRIMARY KEY NOT NULL,
                $COL_CREATED_AT INTEGER NOT NULL,
                FOREIGN KEY ($COL_ANIMAL_ID) REFERENCES ${Animals.TABLE}(${Animals.COL_ID}) ON DELETE CASCADE
            )
        """.trimIndent()
    }

    object DiscoveredSpecies {
        const val TABLE = "discovered_species"
        const val COL_ANIMAL_ID = "animal_id"
        const val COL_DISCOVERED_AT = "discovered_at"

        val CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS $TABLE (
                $COL_ANIMAL_ID TEXT PRIMARY KEY NOT NULL,
                $COL_DISCOVERED_AT INTEGER NOT NULL,
                FOREIGN KEY ($COL_ANIMAL_ID) REFERENCES ${Animals.TABLE}(${Animals.COL_ID}) ON DELETE CASCADE
            )
        """.trimIndent()
    }
}
