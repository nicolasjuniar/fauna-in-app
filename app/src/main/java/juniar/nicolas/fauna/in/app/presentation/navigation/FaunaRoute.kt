package juniar.nicolas.fauna.`in`.app.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.ui.graphics.vector.ImageVector

sealed class FaunaDestination(val route: String) {
    data object Home : FaunaDestination("home")
    data object Taxonomy : FaunaDestination("taxonomy")
    data object Search : FaunaDestination("search")
    data object Saved : FaunaDestination("saved")
    data object Stats : FaunaDestination("stats")
    data object Detail : FaunaDestination("detail/{animalId}") {
        const val ARG_ANIMAL_ID = "animalId"
        fun createRoute(animalId: String): String = "detail/$animalId"
    }
}

enum class BottomNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    HOME(
        route = FaunaDestination.Home.route,
        label = "Home",
        icon = Icons.Rounded.Home,
    ),
    TAXONOMY(
        route = FaunaDestination.Taxonomy.route,
        label = "Taxonomy",
        icon = Icons.Rounded.AccountTree,
    ),
    SEARCH(
        route = FaunaDestination.Search.route,
        label = "Search",
        icon = Icons.Rounded.Search,
    ),
    SAVED(
        route = FaunaDestination.Saved.route,
        label = "Saved",
        icon = Icons.Rounded.Bookmark,
    ),
    STATS(
        route = FaunaDestination.Stats.route,
        label = "Stats",
        icon = Icons.Rounded.BarChart,
    ),
}
