package com.catalogue.app.ui.feature.category

import com.catalogue.domain.model.Product

data class CategoryState(
    val category: String = "",
    val isLoading: Boolean = true,
    val topRated: List<Product> = emptyList(),
    val additional: List<Product> = emptyList(),
    val errorMessage: String? = null,
)

sealed interface CategoryIntent {
    data object Load : CategoryIntent
    data class ProductClicked(val productId: Int) : CategoryIntent
    data object BackClicked : CategoryIntent
}

sealed interface CategoryEffect {
    data class NavigateToProduct(val productId: Int) : CategoryEffect
    data object NavigateBack : CategoryEffect
}
