package juniar.nicolas.fauna.`in`.app.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.FlutterDash
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Phishing
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import juniar.nicolas.fauna.`in`.app.domain.model.ConservationStatus
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomyRank
import juniar.nicolas.fauna.`in`.app.presentation.theme.StatusCR
import juniar.nicolas.fauna.`in`.app.presentation.theme.StatusEN
import juniar.nicolas.fauna.`in`.app.presentation.theme.StatusLC
import juniar.nicolas.fauna.`in`.app.presentation.theme.StatusNT
import juniar.nicolas.fauna.`in`.app.presentation.theme.StatusVU

fun animalIconFor(iconKey: String): ImageVector = when (iconKey) {
    "mammal_cat" -> Icons.Rounded.Pets
    "mammal_primate" -> Icons.Rounded.Forest
    "mammal_marine" -> Icons.Rounded.Waves
    "mammal_herbivore" -> Icons.Rounded.Grass
    "bird" -> Icons.Rounded.FlutterDash
    "reptile" -> Icons.Rounded.Eco
    "amphibian" -> Icons.Rounded.Water
    "fish" -> Icons.Rounded.Phishing
    "insect", "arachnid" -> Icons.Rounded.BugReport
    "mollusc", "cnidaria" -> Icons.Rounded.Waves
    else -> Icons.Rounded.Pets
}

fun conservationColor(status: ConservationStatus): Color = when (status) {
    ConservationStatus.LEAST_CONCERN -> StatusLC
    ConservationStatus.NEAR_THREATENED -> StatusNT
    ConservationStatus.VULNERABLE -> StatusVU
    ConservationStatus.ENDANGERED -> StatusEN
    ConservationStatus.CRITICALLY_ENDANGERED -> StatusCR
}

fun rankAccentColor(rank: TaxonomyRank): Color = when (rank) {
    TaxonomyRank.KINGDOM -> Color(0xFF1B4D3E)
    TaxonomyRank.PHYLUM -> Color(0xFF2B5B84)
    TaxonomyRank.CLASS -> Color(0xFF4E6E5D)
    TaxonomyRank.ORDER -> Color(0xFF9E6B24)
    TaxonomyRank.FAMILY -> Color(0xFFB45B38)
    TaxonomyRank.GENUS -> Color(0xFF6B4E71)
    TaxonomyRank.SPECIES -> Color(0xFF2D6A4F)
}
