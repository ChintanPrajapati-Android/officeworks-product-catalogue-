package com.catalogue.app.ui.feature.search

import com.catalogue.domain.model.Product

data class SearchState(
    val query: String = "",
    val activeQuery: String = "",
    val isLoading: Boolean = false,
    val results: List<Product> = emptyList(),
    val hasSearched: Boolean = false,
    val errorMessage: String? = null,
)

sealed interface SearchIntent {
    data class QueryChanged(val query: String) : SearchIntent
    data object SearchClicked : SearchIntent
    data class ProductClicked(val productId: Int) : SearchIntent
    data object BackClicked : SearchIntent
}

sealed interface SearchEffect {
    data class NavigateToProduct(val productId: Int) : SearchEffect
    data object NavigateBack : SearchEffect
}
