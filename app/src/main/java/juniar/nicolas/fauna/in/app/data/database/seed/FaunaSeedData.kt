package juniar.nicolas.fauna.`in`.app.data.database.seed

import juniar.nicolas.fauna.`in`.app.data.dto.AnimalDto

object FaunaSeedData {
    val allAnimals: List<AnimalDto> by lazy {
        MammaliaSeed.animals +
            MammaliaExpansionSeed.animals +
            AvesSeed.animals +
            ReptiliaAmphibiaSeed.animals +
            AquaticVertebratesSeed.animals +
            VertebratesExpansionSeed.animals +
            ArthropodaSeed.animals +
            InvertebratesSeed.animals +
            InvertebratesExpansionSeed.animals
    }

    val starterBookmarkIds: List<String> = listOf(
        "komodo-dragon",
        "snow-leopard",
        "blue-whale",
        "peacock-mantis-shrimp",
        "blue-ringed-octopus",
        "wilsons-bird-of-paradise",
    )
}
