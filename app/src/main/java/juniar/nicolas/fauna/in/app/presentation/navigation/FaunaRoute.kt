package juniar.nicolas.fauna.`in`.app.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.ui.graphics.vector.ImageVector
import juniar.nicolas.fauna.`in`.app.presentation.i18n.FaunaStrings

sealed class FaunaDestination(val route: String) {
    data object Home : FaunaDestination("home")
    data object Taxonomy : FaunaDestination("taxonomy")
    data object Search : FaunaDestination("search")
    data object Saved : FaunaDestination("saved")
    data object Stats : FaunaDestination("stats")
    data object Settings : FaunaDestination("settings")
    data object Detail : FaunaDestination("detail/{animalId}") {
        const val ARG_ANIMAL_ID = "animalId"
        fun createRoute(animalId: String): String = "detail/$animalId"
    }
}

enum class BottomNavTab(
    val route: String,
    val icon: ImageVector,
) {
    HOME(
        route = FaunaDestination.Home.route,
        icon = Icons.Rounded.Home,
    ),
    TAXONOMY(
        route = FaunaDestination.Taxonomy.route,
        icon = Icons.Rounded.AccountTree,
    ),
    SEARCH(
        route = FaunaDestination.Search.route,
        icon = Icons.Rounded.Search,
    ),
    SAVED(
        route = FaunaDestination.Saved.route,
        icon = Icons.Rounded.Bookmark,
    ),
    STATS(
        route = FaunaDestination.Stats.route,
        icon = Icons.Rounded.BarChart,
    ),
    ;

    fun label(strings: FaunaStrings): String = when (this) {
        HOME -> strings.navHome
        TAXONOMY -> strings.navTaxonomy
        SEARCH -> strings.navSearch
        SAVED -> strings.navSaved
        STATS -> strings.navStats
    }
}
