package juniar.nicolas.fauna.`in`.app.domain.model

data class EncyclopediaStats(
    val totalSpecies: Int,
    val totalPhyla: Int,
    val totalClasses: Int,
    val totalOrders: Int,
    val totalFamilies: Int,
    val threatenedCount: Int,
    val endemicCount: Int,
    val bookmarkedCount: Int,
)

data class EncyclopediaOverview(
    val stats: EncyclopediaStats,
    val featuredAnimals: List<Animal>,
    val endemicSpotlight: List<Animal>,
    val phylumEntries: List<TaxonomyNode>,
    val classEntries: List<TaxonomyNode>,
)

data class AnimalDetail(
    val animal: Animal,
    val isBookmarked: Boolean,
    val relatedSpecies: List<Animal>,
)
