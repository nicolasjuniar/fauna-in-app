package juniar.nicolas.fauna.`in`.app.domain.model

data class Animal(
    val id: String,
    val commonName: String,
    val scientificName: String,
    val taxonomy: TaxonomyInfo,
    val conservationStatus: ConservationStatus,
    val habitat: String,
    val diet: String,
    val lifespan: String,
    val averageWeight: String,
    val region: String,
    val isIndonesianEndemic: Boolean,
    val summary: String,
    val description: String,
    val funFacts: List<String>,
    val accentHex: Long,
    val iconKey: String,
)

enum class AnimalSortOrder(val label: String) {
    NAME_ASC("Name A–Z"),
    TAXONOMY("Taxonomic Order"),
    CONSERVATION_DESC("Most Threatened"),
}
