package com.catalogue.app.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.catalogue.app.ui.feature.category.CategoryRoute
import com.catalogue.app.ui.feature.detail.ProductDetailRoute
import com.catalogue.app.ui.feature.enquiry.EnquiryRoute
import com.catalogue.app.ui.feature.home.HomeRoute
import com.catalogue.app.ui.feature.search.SearchRoute

private object Routes {
    const val HOME = "home"
    const val CATEGORY = "category/{category}"
    const val SEARCH = "search?query={query}"
    const val PRODUCT_DETAIL = "product/{productId}"
    const val ENQUIRY = "enquiry/{productId}?title={title}"

    fun category(category: String): String = "category/${Uri.encode(category)}"
    fun search(query: String): String = "search?query=${Uri.encode(query)}"
    fun productDetail(productId: Int): String = "product/$productId"
    fun enquiry(productId: Int, title: String): String =
        "enquiry/$productId?title=${Uri.encode(title)}"
}

@Composable
fun CatalogueNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
    ) {
        composable(Routes.HOME) {
            HomeRoute(
                onNavigateToCategory = { category ->
                    navController.navigate(Routes.category(category))
                },
                onNavigateToSearch = { query ->
                    navController.navigate(Routes.search(query))
                },
                onNavigateToProduct = { productId ->
                    navController.navigate(Routes.productDetail(productId))
                },
            )
        }

        composable(
            route = Routes.CATEGORY,
            arguments = listOf(navArgument("category") { type = NavType.StringType }),
        ) {
            CategoryRoute(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToProduct = { productId ->
                    navController.navigate(Routes.productDetail(productId))
                },
            )
        }

        composable(
            route = Routes.SEARCH,
            arguments = listOf(
                navArgument("query") {
                    type = NavType.StringType
                    defaultValue = ""
                },
            ),
        ) {
            SearchRoute(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToProduct = { productId ->
                    navController.navigate(Routes.productDetail(productId))
                },
            )
        }

        composable(
            route = Routes.PRODUCT_DETAIL,
            arguments = listOf(navArgument("productId") { type = NavType.IntType }),
        ) {
            ProductDetailRoute(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEnquiry = { productId, title ->
                    navController.navigate(Routes.enquiry(productId, title))
                },
            )
        }

        composable(
            route = Routes.ENQUIRY,
            arguments = listOf(
                navArgument("productId") { type = NavType.IntType },
                navArgument("title") {
                    type = NavType.StringType
                    defaultValue = ""
                },
            ),
        ) {
            EnquiryRoute(
                onNavigateBack = { navController.popBackStack() },
                onNavigateHome = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                },
            )
        }
    }
}
