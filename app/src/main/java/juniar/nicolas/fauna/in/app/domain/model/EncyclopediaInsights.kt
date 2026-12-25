package juniar.nicolas.fauna.`in`.app.domain.model

data class ConservationBreakdownItem(
    val status: ConservationStatus,
    val count: Int,
    val percentage: Float,
)

data class TaxonProgressItem(
    val name: String,
    val phylum: String,
    val totalCount: Int,
    val discoveredCount: Int,
    val accentHex: Long,
) {
    val progress: Float
        get() = if (totalCount == 0) 0f else discoveredCount.toFloat() / totalCount.toFloat()
}

data class EncyclopediaInsights(
    val totalSpecies: Int,
    val totalPhyla: Int,
    val totalClasses: Int,
    val totalOrders: Int,
    val totalFamilies: Int,
    val discoveredCount: Int,
    val bookmarkedCount: Int,
    val threatenedCount: Int,
    val endemicTotalCount: Int,
    val endemicDiscoveredCount: Int,
    val conservationBreakdown: List<ConservationBreakdownItem>,
    val phylumProgress: List<TaxonProgressItem>,
    val topClassProgress: List<TaxonProgressItem>,
) {
    val completionFraction: Float
        get() = if (totalSpecies == 0) 0f else discoveredCount.toFloat() / totalSpecies.toFloat()

    val completionPercent: Int
        get() = (completionFraction * 100f).toInt()
}
