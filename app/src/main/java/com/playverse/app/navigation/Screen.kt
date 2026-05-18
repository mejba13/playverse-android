package com.playverse.app.navigation

import com.playverse.app.ui.components.BottomNavTab

/**
 * Routes used by [PlayVerseNavHost].
 *
 * Each top-level tab has both a *graph* route (the parent ID we navigate to
 * from the bottom bar, so back-stack reset works correctly) and a *start*
 * route (the screen rendered first inside that graph). Detail lives inside
 * the Home graph so navigating to it preserves the Home tab as selected.
 *
 * Cart / Checkout / Confirmation / Orders live at the *root* (peers to the
 * tab graphs) so they slide in over the bottom nav and aren't tied to any
 * tab's back stack.
 */
sealed class Screen(val route: String) {
    object HomeGraph    : Screen("home_graph")
    object Home         : Screen("home")
    object Detail       : Screen("detail/{gameId}") {
        const val ARG_GAME_ID = "gameId"
        fun build(gameId: String) = "detail/$gameId"
    }

    object StoreGraph   : Screen("store_graph")
    object Store        : Screen("store")

    object SearchGraph  : Screen("search_graph")
    object Search       : Screen("search")

    object LibraryGraph : Screen("library_graph")
    object Library      : Screen("library")

    object ProfileGraph : Screen("profile_graph")
    object Profile      : Screen("profile")

    // Root-level overlays (bottom nav hides on these).
    object Cart         : Screen("cart")
    object Checkout     : Screen("checkout")
    object Confirmation : Screen("confirmation/{orderId}") {
        const val ARG_ORDER_ID = "orderId"
        fun build(orderId: String) = "confirmation/$orderId"
    }
    object Orders       : Screen("orders")
}

/** Routes that hide the bottom navigation while active. */
internal val FullScreenRoutes: Set<String> = setOf(
    Screen.Cart.route,
    Screen.Checkout.route,
    Screen.Confirmation.route,
    Screen.Orders.route,
)

internal fun BottomNavTab.graphRoute(): String = when (this) {
    BottomNavTab.Home    -> Screen.HomeGraph.route
    BottomNavTab.Store   -> Screen.StoreGraph.route
    BottomNavTab.Search  -> Screen.SearchGraph.route
    BottomNavTab.Library -> Screen.LibraryGraph.route
    BottomNavTab.Profile -> Screen.ProfileGraph.route
}

internal fun routeToTab(parentRoute: String?): BottomNavTab = when (parentRoute) {
    Screen.StoreGraph.route   -> BottomNavTab.Store
    Screen.SearchGraph.route  -> BottomNavTab.Search
    Screen.LibraryGraph.route -> BottomNavTab.Library
    Screen.ProfileGraph.route -> BottomNavTab.Profile
    else                       -> BottomNavTab.Home
}
