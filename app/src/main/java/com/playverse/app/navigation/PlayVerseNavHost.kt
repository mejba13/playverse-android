package com.playverse.app.navigation

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.playverse.app.ui.components.BottomNav
import com.playverse.app.ui.components.BottomNavTab
import com.playverse.app.ui.screens.cart.CartScreen
import com.playverse.app.ui.screens.checkout.CheckoutScreen
import com.playverse.app.ui.screens.checkout.OrderConfirmationScreen
import com.playverse.app.ui.screens.detail.GameDetailScreen
import com.playverse.app.ui.screens.home.HomeScreen
import com.playverse.app.ui.screens.library.LibraryScreen
import com.playverse.app.ui.screens.orders.OrdersScreen
import com.playverse.app.ui.screens.profile.ProfileScreen
import com.playverse.app.ui.screens.search.SearchScreen
import com.playverse.app.ui.screens.store.StoreScreen

@Composable
fun PlayVerseNavHost(
    navController: NavHostController = rememberNavController(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val parentRoute = backStackEntry?.destination?.parent?.route
    val currentRoute = backStackEntry?.destination?.route
    val selectedTab = routeToTab(parentRoute)
    val showBottomBar = currentRoute !in FullScreenRoutes

    Scaffold(
        bottomBar = {
            // AnimatedVisibility keeps the scaffold from jumping when the bar
            // appears/disappears — the content inset animates smoothly.
            AnimatedVisibility(
                visible = showBottomBar,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
                exit  = fadeOut() + slideOutVertically(targetOffsetY = { it }),
            ) {
                BottomNav(
                    selected = selectedTab,
                    onSelect = { tab -> navController.switchTab(tab) },
                )
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = Screen.HomeGraph.route,
            ) {
                homeGraph(navController, innerPadding)
                storeGraph(navController, innerPadding)
                searchGraph(navController, innerPadding)
                libraryGraph(navController, innerPadding)
                profileGraph(navController, innerPadding)

                // Root-level commerce flow + customer dashboard sub-screen.
                composable(
                    route = Screen.Cart.route,
                    enterTransition = { slideIntoContainer(SlideDirection.Up, tween(280)) },
                    exitTransition  = { slideOutOfContainer(SlideDirection.Down, tween(220)) },
                ) {
                    CartScreen(
                        onBack = { navController.popBackStack() },
                        onCheckout = { navController.navigate(Screen.Checkout.route) },
                        contentBottomPadding = innerPadding,
                    )
                }
                composable(
                    route = Screen.Checkout.route,
                    enterTransition = { slideIntoContainer(SlideDirection.Start, tween(280)) + fadeIn() },
                    exitTransition  = { slideOutOfContainer(SlideDirection.Start, tween(220)) + fadeOut() },
                    popEnterTransition = { slideIntoContainer(SlideDirection.End, tween(280)) + fadeIn() },
                    popExitTransition  = { slideOutOfContainer(SlideDirection.End, tween(220)) + fadeOut() },
                ) {
                    CheckoutScreen(
                        onBack = { navController.popBackStack() },
                        onConfirmed = { orderId ->
                            // Clear the cart/checkout pair off the back stack so back from
                            // Confirmation lands on Home rather than the empty cart.
                            navController.navigate(Screen.Confirmation.build(orderId)) {
                                popUpTo(Screen.Cart.route) { inclusive = true }
                            }
                        },
                        contentBottomPadding = innerPadding,
                    )
                }
                composable(
                    route = Screen.Confirmation.route,
                    arguments = listOf(navArgument(Screen.Confirmation.ARG_ORDER_ID) {
                        type = NavType.StringType
                    }),
                    enterTransition = { fadeIn(tween(220)) },
                    exitTransition  = { fadeOut(tween(180)) },
                ) { entry ->
                    val id = entry.arguments?.getString(Screen.Confirmation.ARG_ORDER_ID).orEmpty()
                    OrderConfirmationScreen(
                        orderId = id,
                        onBackHome = {
                            navController.navigate(Screen.HomeGraph.route) {
                                popUpTo(navController.graph.startDestinationId) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        onViewOrders = {
                            navController.navigate(Screen.Orders.route)
                        },
                        contentBottomPadding = innerPadding,
                    )
                }
                composable(
                    route = Screen.Orders.route,
                    enterTransition = { slideIntoContainer(SlideDirection.Start, tween(280)) + fadeIn() },
                    exitTransition  = { slideOutOfContainer(SlideDirection.Start, tween(220)) + fadeOut() },
                    popEnterTransition = { slideIntoContainer(SlideDirection.End, tween(280)) + fadeIn() },
                    popExitTransition  = { slideOutOfContainer(SlideDirection.End, tween(220)) + fadeOut() },
                ) {
                    OrdersScreen(
                        onBack = { navController.popBackStack() },
                        contentBottomPadding = innerPadding,
                    )
                }
            }
        }
    }
}

/** Bottom-tab navigation: saveState+restoreState keeps each tab's scroll/back-stack. */
private fun NavHostController.switchTab(tab: BottomNavTab) {
    navigate(tab.graphRoute()) {
        popUpTo(graph.startDestinationId) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private fun NavGraphBuilder.homeGraph(
    navController: NavHostController,
    innerPadding: PaddingValues,
) {
    navigation(route = Screen.HomeGraph.route, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) {
            HomeScreen(
                onGameClick       = { game -> navController.navigate(Screen.Detail.build(game.id)) },
                onSearchClick     = { navController.switchTab(BottomNavTab.Search) },
                onFavoritesClick  = { navController.switchTab(BottomNavTab.Library) },
                onCartClick       = { navController.navigate(Screen.Cart.route) },
                onBannerClick     = { gameId ->
                    if (gameId != null) navController.navigate(Screen.Detail.build(gameId))
                },
                contentBottomPadding = innerPadding,
            )
        }
        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument(Screen.Detail.ARG_GAME_ID) { type = NavType.StringType }),
            enterTransition = {
                slideIntoContainer(SlideDirection.Start, animationSpec = tween(300)) + fadeIn()
            },
            exitTransition = {
                slideOutOfContainer(SlideDirection.Start, animationSpec = tween(300)) + fadeOut()
            },
            popEnterTransition = {
                slideIntoContainer(SlideDirection.End, animationSpec = tween(300)) + fadeIn()
            },
            popExitTransition = {
                slideOutOfContainer(SlideDirection.End, animationSpec = tween(300)) + fadeOut()
            },
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString(Screen.Detail.ARG_GAME_ID).orEmpty()
            GameDetailScreen(
                gameId = id,
                onBack = { navController.popBackStack() },
                onOpenCart = { navController.navigate(Screen.Cart.route) },
                contentBottomPadding = innerPadding,
            )
        }
    }
}

private fun NavGraphBuilder.storeGraph(
    navController: NavHostController,
    innerPadding: PaddingValues,
) {
    navigation(route = Screen.StoreGraph.route, startDestination = Screen.Store.route) {
        composable(Screen.Store.route) {
            StoreScreen(
                onGameClick = { game -> navController.navigate(Screen.Detail.build(game.id)) },
                onCartClick = { navController.navigate(Screen.Cart.route) },
                contentBottomPadding = innerPadding,
            )
        }
    }
}

private fun NavGraphBuilder.searchGraph(
    navController: NavHostController,
    innerPadding: PaddingValues,
) {
    navigation(route = Screen.SearchGraph.route, startDestination = Screen.Search.route) {
        composable(Screen.Search.route) {
            SearchScreen(
                onGameClick = { game -> navController.navigate(Screen.Detail.build(game.id)) },
                contentBottomPadding = innerPadding,
            )
        }
    }
}

private fun NavGraphBuilder.libraryGraph(
    navController: NavHostController,
    innerPadding: PaddingValues,
) {
    navigation(route = Screen.LibraryGraph.route, startDestination = Screen.Library.route) {
        composable(Screen.Library.route) {
            LibraryScreen(
                onGameClick = { game -> navController.navigate(Screen.Detail.build(game.id)) },
                contentBottomPadding = innerPadding,
            )
        }
    }
}

private fun NavGraphBuilder.profileGraph(
    navController: NavHostController,
    innerPadding: PaddingValues,
) {
    navigation(route = Screen.ProfileGraph.route, startDestination = Screen.Profile.route) {
        composable(Screen.Profile.route) {
            ProfileScreen(
                onGameClick  = { game -> navController.navigate(Screen.Detail.build(game.id)) },
                onOrdersClick = { navController.navigate(Screen.Orders.route) },
                contentBottomPadding = innerPadding,
            )
        }
    }
}
