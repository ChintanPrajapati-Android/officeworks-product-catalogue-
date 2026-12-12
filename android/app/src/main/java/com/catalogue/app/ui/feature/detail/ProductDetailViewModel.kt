package com.catalogue.app.ui.feature.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.catalogue.core.mvi.MviViewModel
import com.catalogue.domain.usecase.GetProductDetailsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getProductDetails: GetProductDetailsUseCase,
) : MviViewModel<ProductDetailState, ProductDetailIntent, ProductDetailEffect>(
    ProductDetailState(productId = savedStateHandle.get<Int>("productId") ?: 0),
) {

    init {
        onIntent(ProductDetailIntent.Load)
    }

    override fun onIntent(intent: ProductDetailIntent) {
        when (intent) {
            is ProductDetailIntent.Load -> loadProduct()
            is ProductDetailIntent.EnquireClicked -> {
                val product = currentState.product ?: return
                sendEffect(ProductDetailEffect.NavigateToEnquiry(product.id, product.title))
            }
            is ProductDetailIntent.BackClicked -> sendEffect(ProductDetailEffect.NavigateBack)
        }
    }

    private fun loadProduct() {
        val productId = currentState.productId
        viewModelScope.launch {
            updateState { copy(isLoading = true, errorMessage = null) }
            getProductDetails(productId)
                .onSuccess { product ->
                    updateState {
                        copy(
                            isLoading = false,
                            product = product,
                            errorMessage = null,
                        )
                    }
                }
                .onFailure { error ->
                    updateState {
                        copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Unable to load product details.",
                        )
                    }
                }
        }
    }
}
