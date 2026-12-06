package com.baverika.r_watch.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.baverika.r_watch.RWatchApplication
import com.baverika.r_watch.ui.screens.details.DetailsViewModel
import com.baverika.r_watch.ui.screens.details.MovieDetailsScreen
import com.baverika.r_watch.ui.screens.details.SeriesDetailsScreen
import com.baverika.r_watch.ui.screens.home.HomeScreen
import com.baverika.r_watch.ui.screens.home.HomeViewModel
import com.baverika.r_watch.ui.screens.library.LibraryScreen
import com.baverika.r_watch.ui.screens.library.LibraryViewModel
import com.baverika.r_watch.ui.screens.search.SearchAddScreen
import com.baverika.r_watch.ui.screens.search.SearchViewModel
import com.baverika.r_watch.ui.screens.settings.SettingsScreen
import com.baverika.r_watch.ui.screens.settings.SettingsViewModel
import com.baverika.r_watch.ui.screens.statistics.StatisticsScreen
import com.baverika.r_watch.ui.screens.statistics.StatisticsViewModel
import com.baverika.r_watch.ui.theme.DarkBg
import com.baverika.r_watch.ui.theme.PrimaryGold
import com.baverika.r_watch.ui.theme.SurfaceCardBorder
import com.baverika.r_watch.ui.theme.SurfaceDark
import com.baverika.r_watch.ui.theme.TextMuted
import com.baverika.r_watch.ui.theme.TextSecondary

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Library : Screen("library", "Library", Icons.Default.Movie)
    object Search : Screen("search", "Search", Icons.Default.Search)
    object Statistics : Screen("statistics", "Stats", Icons.Default.BarChart)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

val bottomNavItems = listOf(
    Screen.Home,
    Screen.Library,
    Screen.Search,
    Screen.Statistics,
    Screen.Settings
)

@Composable
fun RWatchApp() {
    val navController = rememberNavController()
    val context = LocalContext.current.applicationContext as RWatchApplication

    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.Factory(context.userMediaRepository, context.episodeRepository)
    )
    val libraryViewModel: LibraryViewModel = viewModel(
        factory = LibraryViewModel.Factory(context.userMediaRepository)
    )
    val searchViewModel: SearchViewModel = viewModel(
        factory = SearchViewModel.Factory(context.mediaRepository, context.userMediaRepository)
    )
    val statisticsViewModel: StatisticsViewModel = viewModel(
        factory = StatisticsViewModel.Factory(context.statisticsRepository)
    )
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.Factory(context.backupRepository, context.mediaRepository)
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

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomNavItems.map { it.route }) {
                NavigationBar(
                    containerColor = SurfaceDark,
                    contentColor = PrimaryGold,
                    tonalElevation = 8.dp,
                    modifier = Modifier.background(SurfaceDark)
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            icon = { Icon(imageVector = item.icon, contentDescription = item.title, modifier = Modifier.size(20.dp)) },
                            label = {
                                Text(
                                    text = item.title,
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal
                                )
                            },
                            selected = selected,
                            onClick = { navigateToTab(item.route) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PrimaryGold,
                                selectedTextColor = PrimaryGold,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted,
                                indicatorColor = Color(0xFF3B2E0A)
                            )
                        )
                    }
                }
            }
        },
        containerColor = DarkBg
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = homeViewModel,
                    onNavigateToMediaDetails = { mediaId ->
                        if (mediaId.contains("_movie_")) {
                            navController.navigate("movie_details/$mediaId")
                        } else {
                            navController.navigate("series_details/$mediaId")
                        }
                    },
                    onNavigateToSearch = { navigateToTab(Screen.Search.route) }
                )
            }

            composable(Screen.Library.route) {
                LibraryScreen(
                    viewModel = libraryViewModel,
                    onNavigateToMediaDetails = { mediaId ->
                        if (mediaId.contains("_movie_")) {
                            navController.navigate("movie_details/$mediaId")
                        } else {
                            navController.navigate("series_details/$mediaId")
                        }
                    }
                )
            }

            composable(Screen.Search.route) {
                SearchAddScreen(
                    viewModel = searchViewModel,
                    onNavigateToMediaDetails = { mediaId ->
                        if (mediaId.contains("_movie_")) {
                            navController.navigate("movie_details/$mediaId")
                        } else {
                            navController.navigate("series_details/$mediaId")
                        }
                    }
                )
            }

            composable(Screen.Statistics.route) {
                StatisticsScreen(viewModel = statisticsViewModel)
            }

            composable(Screen.Settings.route) {
                SettingsScreen(viewModel = settingsViewModel)
            }

            composable(
                route = "movie_details/{mediaId}",
                arguments = listOf(navArgument("mediaId") { type = NavType.StringType })
            ) { backStackEntry ->
                val mediaId = backStackEntry.arguments?.getString("mediaId") ?: ""
                val detailsViewModel: DetailsViewModel = viewModel(
                    viewModelStoreOwner = backStackEntry,
                    factory = DetailsViewModel.Factory(
                        context.mediaRepository,
                        context.userMediaRepository,
                        context.episodeRepository
                    )
                )
                MovieDetailsScreen(
                    mediaId = mediaId,
                    viewModel = detailsViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = "series_details/{mediaId}",
                arguments = listOf(navArgument("mediaId") { type = NavType.StringType })
            ) { backStackEntry ->
                val mediaId = backStackEntry.arguments?.getString("mediaId") ?: ""
                val detailsViewModel: DetailsViewModel = viewModel(
                    viewModelStoreOwner = backStackEntry,
                    factory = DetailsViewModel.Factory(
                        context.mediaRepository,
                        context.userMediaRepository,
                        context.episodeRepository
                    )
                )
                SeriesDetailsScreen(
                    mediaId = mediaId,
                    viewModel = detailsViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
