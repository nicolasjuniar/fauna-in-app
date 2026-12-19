package juniar.nicolas.fauna.`in`.app.domain.model

enum class TaxonomyRank(
    val displayLabel: String,
    val orderIndex: Int,
) {
    KINGDOM("Kingdom", 0),
    PHYLUM("Phylum", 1),
    CLASS("Class", 2),
    ORDER("Order", 3),
    FAMILY("Family", 4),
    GENUS("Genus", 5),
    SPECIES("Species", 6),
    ;

    fun nextRank(): TaxonomyRank? = entries.getOrNull(orderIndex + 1)

    fun previousRank(): TaxonomyRank? = entries.getOrNull(orderIndex - 1)
}

data class TaxonomyInfo(
    val kingdom: String,
    val phylum: String,
    val animalClass: String,
    val order: String,
    val family: String,
    val genus: String,
    val species: String,
) {
    fun valueOf(rank: TaxonomyRank): String = when (rank) {
        TaxonomyRank.KINGDOM -> kingdom
        TaxonomyRank.PHYLUM -> phylum
        TaxonomyRank.CLASS -> animalClass
        TaxonomyRank.ORDER -> order
        TaxonomyRank.FAMILY -> family
        TaxonomyRank.GENUS -> genus
        TaxonomyRank.SPECIES -> species
    }

    fun pathUpTo(rank: TaxonomyRank): List<TaxonomySelection> =
        TaxonomyRank.entries
            .take(rank.orderIndex + 1)
            .map { current -> TaxonomySelection(rank = current, name = valueOf(current)) }

    fun asPairs(): List<Pair<TaxonomyRank, String>> =
        TaxonomyRank.entries.map { rank -> rank to valueOf(rank) }

    fun matches(path: List<TaxonomySelection>): Boolean =
        path.all { selection -> valueOf(selection.rank).equals(selection.name, ignoreCase = true) }
}

data class TaxonomySelection(
    val rank: TaxonomyRank,
    val name: String,
)

data class TaxonomyNode(
    val rank: TaxonomyRank,
    val name: String,
    val subtitle: String,
    val speciesCount: Int,
    val childGroupCount: Int,
    val accentHex: Long,
    val categoryIconKey: String,
    val sampleCommonNames: List<String>,
)
