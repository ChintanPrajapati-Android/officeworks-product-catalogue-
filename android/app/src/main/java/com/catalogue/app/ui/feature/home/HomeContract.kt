package com.catalogue.app.ui.feature.home

import com.catalogue.domain.model.Product

data class HomeState(
    val isLoading: Boolean = true,
    val featuredTopRated: List<Product> = emptyList(),
    val categories: List<String> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
)

sealed interface HomeIntent {
    data object Load : HomeIntent
    data class SearchQueryChanged(val query: String) : HomeIntent
    data object SearchClicked : HomeIntent
    data class CategoryClicked(val category: String) : HomeIntent
    data class ProductClicked(val productId: Int) : HomeIntent
}

sealed interface HomeEffect {
    data class NavigateToSearch(val query: String) : HomeEffect
    data class NavigateToCategory(val category: String) : HomeEffect
    data class NavigateToProduct(val productId: Int) : HomeEffect
    data class ShowMessage(val message: String) : HomeEffect
}
