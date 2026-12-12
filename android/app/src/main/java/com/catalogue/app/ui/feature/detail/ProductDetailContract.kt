package com.catalogue.app.ui.feature.detail

import com.catalogue.domain.model.Product

data class ProductDetailState(
    val productId: Int = 0,
    val isLoading: Boolean = true,
    val product: Product? = null,
    val errorMessage: String? = null,
)

sealed interface ProductDetailIntent {
    data object Load : ProductDetailIntent
    data object EnquireClicked : ProductDetailIntent
    data object BackClicked : ProductDetailIntent
}

sealed interface ProductDetailEffect {
    data class NavigateToEnquiry(val productId: Int, val productTitle: String) : ProductDetailEffect
    data object NavigateBack : ProductDetailEffect
}
