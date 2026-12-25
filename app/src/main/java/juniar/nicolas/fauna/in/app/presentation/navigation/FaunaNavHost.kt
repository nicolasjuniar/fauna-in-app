package juniar.nicolas.fauna.`in`.app.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import juniar.nicolas.fauna.`in`.app.di.AppContainer
import juniar.nicolas.fauna.`in`.app.domain.model.AppLanguage
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomyRank
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomySelection
import juniar.nicolas.fauna.`in`.app.presentation.common.viewModelFactory
import juniar.nicolas.fauna.`in`.app.presentation.feature.detail.AnimalDetailRoute
import juniar.nicolas.fauna.`in`.app.presentation.feature.detail.AnimalDetailViewModel
import juniar.nicolas.fauna.`in`.app.presentation.feature.home.HomeRoute
import juniar.nicolas.fauna.`in`.app.presentation.feature.home.HomeViewModel
import juniar.nicolas.fauna.`in`.app.presentation.feature.onboarding.LanguageOnboardingRoute
import juniar.nicolas.fauna.`in`.app.presentation.feature.onboarding.LanguageOnboardingViewModel
import juniar.nicolas.fauna.`in`.app.presentation.feature.saved.SavedRoute
import juniar.nicolas.fauna.`in`.app.presentation.feature.saved.SavedViewModel
import juniar.nicolas.fauna.`in`.app.presentation.feature.search.SearchRoute
import juniar.nicolas.fauna.`in`.app.presentation.feature.search.SearchViewModel
import juniar.nicolas.fauna.`in`.app.presentation.feature.settings.SettingsRoute
import juniar.nicolas.fauna.`in`.app.presentation.feature.settings.SettingsViewModel
import juniar.nicolas.fauna.`in`.app.presentation.feature.stats.StatsRoute
import juniar.nicolas.fauna.`in`.app.presentation.feature.stats.StatsViewModel
import juniar.nicolas.fauna.`in`.app.presentation.feature.taxonomy.TaxonomyRoute
import juniar.nicolas.fauna.`in`.app.presentation.feature.taxonomy.TaxonomyUiEvent
import juniar.nicolas.fauna.`in`.app.presentation.feature.taxonomy.TaxonomyViewModel
import juniar.nicolas.fauna.`in`.app.presentation.i18n.LocalFaunaStrings
import juniar.nicolas.fauna.`in`.app.presentation.i18n.stringsFor

@Composable
fun FaunaApp(
    appContainer: AppContainer,
    modifier: Modifier = Modifier,
) {
    val language by appContainer.manageLanguageUseCase
        .observeLanguage()
        .collectAsStateWithLifecycle(initialValue = AppLanguage.ENGLISH)
    val hasSelectedLanguage by appContainer.manageLanguageUseCase
        .observeHasSelectedLanguage()
        .collectAsStateWithLifecycle(initialValue = null)

    val strings = remember(language) { stringsFor(language) }

    CompositionLocalProvider(LocalFaunaStrings provides strings) {
        when (hasSelectedLanguage) {
            null -> Unit
            false -> {
                val onboardingViewModel: LanguageOnboardingViewModel = viewModel(
                    factory = remember(appContainer) {
                        viewModelFactory {
                            LanguageOnboardingViewModel(
                                manageLanguageUseCase = appContainer.manageLanguageUseCase,
                            )
                        }
                    },
                )
                LanguageOnboardingRoute(
                    viewModel = onboardingViewModel,
                    onCompleted = {},
                )
            }
            true -> FaunaMainContent(
                appContainer = appContainer,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun FaunaMainContent(
    appContainer: AppContainer,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val strings = LocalFaunaStrings.current

    val showBottomBar = BottomNavTab.entries.any { it.route == currentRoute }

    // Shared TaxonomyViewModel scoped to the app host so jumps from Home/Detail/Stats preserve & update the tree cleanly.
    val taxonomyViewModel: TaxonomyViewModel = viewModel(
        factory = remember(appContainer) {
            viewModelFactory {
                TaxonomyViewModel(
                    getTaxonomyChildrenUseCase = appContainer.getTaxonomyChildrenUseCase,
                    getBookmarksUseCase = appContainer.getBookmarksUseCase,
                    toggleBookmarkUseCase = appContainer.toggleBookmarkUseCase,
                )
            }
        },
    )

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ) {
                    BottomNavTab.entries.forEach { tab ->
                        val selected = currentRoute == tab.route
                        val tabLabel = tab.label(strings)
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(tab.route) },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tabLabel,
                                )
                            },
                            label = {
                                Text(
                                    text = tabLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = FaunaDestination.Home.route,
            modifier = if (showBottomBar) Modifier.padding(innerPadding) else Modifier,
        ) {
            composable(FaunaDestination.Home.route) {
                val homeViewModel: HomeViewModel = viewModel(
                    factory = remember(appContainer) {
                        viewModelFactory {
                            HomeViewModel(
                                getAnimalListUseCase = appContainer.getAnimalListUseCase,
                                getBookmarksUseCase = appContainer.getBookmarksUseCase,
                                toggleBookmarkUseCase = appContainer.toggleBookmarkUseCase,
                            )
                        }
                    },
                )
                HomeRoute(
                    viewModel = homeViewModel,
                    onNavigateToDetail = { animalId ->
                        navController.navigate(FaunaDestination.Detail.createRoute(animalId))
                    },
                    onNavigateToTaxonomy = { phylum, animalClass ->
                        val path = buildList {
                            add(TaxonomySelection(TaxonomyRank.KINGDOM, "Animalia"))
                            if (!phylum.isNullOrBlank()) {
                                add(TaxonomySelection(TaxonomyRank.PHYLUM, phylum))
                            }
                            if (!animalClass.isNullOrBlank()) {
                                add(TaxonomySelection(TaxonomyRank.CLASS, animalClass))
                            }
                        }
                        taxonomyViewModel.onEvent(TaxonomyUiEvent.OnJumpToPath(path))
                        navigateToTab(FaunaDestination.Taxonomy.route)
                    },
                    onNavigateToSearch = { navigateToTab(FaunaDestination.Search.route) },
                    onNavigateToSettings = {
                        navController.navigate(FaunaDestination.Settings.route)
                    },
                )
            }

            composable(FaunaDestination.Taxonomy.route) {
                TaxonomyRoute(
                    viewModel = taxonomyViewModel,
                    onNavigateToDetail = { animalId ->
                        navController.navigate(FaunaDestination.Detail.createRoute(animalId))
                    },
                )
            }

            composable(FaunaDestination.Search.route) {
                val searchViewModel: SearchViewModel = viewModel(
                    factory = remember(appContainer) {
                        viewModelFactory {
                            SearchViewModel(
                                getAnimalListUseCase = appContainer.getAnimalListUseCase,
                                getBookmarksUseCase = appContainer.getBookmarksUseCase,
                                toggleBookmarkUseCase = appContainer.toggleBookmarkUseCase,
                            )
                        }
                    },
                )
                SearchRoute(
                    viewModel = searchViewModel,
                    onNavigateToDetail = { animalId ->
                        navController.navigate(FaunaDestination.Detail.createRoute(animalId))
                    },
                )
            }

            composable(FaunaDestination.Saved.route) {
                val savedViewModel: SavedViewModel = viewModel(
                    factory = remember(appContainer) {
                        viewModelFactory {
                            SavedViewModel(
                                getBookmarksUseCase = appContainer.getBookmarksUseCase,
                                toggleBookmarkUseCase = appContainer.toggleBookmarkUseCase,
                            )
                        }
                    },
                )
                SavedRoute(
                    viewModel = savedViewModel,
                    onNavigateToDetail = { animalId ->
                        navController.navigate(FaunaDestination.Detail.createRoute(animalId))
                    },
                    onNavigateToTaxonomy = {
                        taxonomyViewModel.onEvent(TaxonomyUiEvent.OnResetToRoot)
                        navigateToTab(FaunaDestination.Taxonomy.route)
                    },
                )
            }

            composable(FaunaDestination.Stats.route) {
                val statsViewModel: StatsViewModel = viewModel(
                    factory = remember(appContainer) {
                        viewModelFactory {
                            StatsViewModel(
                                getEncyclopediaInsightsUseCase = appContainer.getEncyclopediaInsightsUseCase,
                                markSpeciesDiscoveredUseCase = appContainer.markSpeciesDiscoveredUseCase,
                            )
                        }
                    },
                )
                StatsRoute(
                    viewModel = statsViewModel,
                    onNavigateToTaxonomy = { phylum, animalClass ->
                        val path = buildList {
                            add(TaxonomySelection(TaxonomyRank.KINGDOM, "Animalia"))
                            add(TaxonomySelection(TaxonomyRank.PHYLUM, phylum))
                            if (!animalClass.isNullOrBlank()) {
                                add(TaxonomySelection(TaxonomyRank.CLASS, animalClass))
                            }
                        }
                        taxonomyViewModel.onEvent(TaxonomyUiEvent.OnJumpToPath(path))
                        navigateToTab(FaunaDestination.Taxonomy.route)
                    },
                )
            }

            composable(FaunaDestination.Settings.route) {
                val settingsViewModel: SettingsViewModel = viewModel(
                    factory = remember(appContainer) {
                        viewModelFactory {
                            SettingsViewModel(
                                manageLanguageUseCase = appContainer.manageLanguageUseCase,
                                getEncyclopediaInsightsUseCase = appContainer.getEncyclopediaInsightsUseCase,
                                markSpeciesDiscoveredUseCase = appContainer.markSpeciesDiscoveredUseCase,
                            )
                        }
                    },
                )
                SettingsRoute(
                    viewModel = settingsViewModel,
                    onNavigateBack = { navController.popBackStack() },
                )
            }

            composable(
                route = FaunaDestination.Detail.route,
                arguments = listOf(
                    navArgument(FaunaDestination.Detail.ARG_ANIMAL_ID) {
                        type = NavType.StringType
                    },
                ),
            ) { entry ->
                val animalId = entry.arguments?.getString(FaunaDestination.Detail.ARG_ANIMAL_ID).orEmpty()
                val detailViewModel: AnimalDetailViewModel = viewModel(
                    key = "detail-$animalId",
                    factory = remember(appContainer, animalId) {
                        viewModelFactory {
                            AnimalDetailViewModel(
                                animalId = animalId,
                                getAnimalDetailUseCase = appContainer.getAnimalDetailUseCase,
                                toggleBookmarkUseCase = appContainer.toggleBookmarkUseCase,
                                markSpeciesDiscoveredUseCase = appContainer.markSpeciesDiscoveredUseCase,
                            )
                        }
                    },
                )
                AnimalDetailRoute(
                    viewModel = detailViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToDetail = { relatedId ->
                        navController.navigate(FaunaDestination.Detail.createRoute(relatedId))
                    },
                    onNavigateToTaxonomyPath = { path ->
                        taxonomyViewModel.onEvent(TaxonomyUiEvent.OnJumpToPath(path))
                        navigateToTab(FaunaDestination.Taxonomy.route)
                    },
                )
            }
        }
    }
}
