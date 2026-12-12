package com.catalogue.app.ui.feature.category

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.catalogue.core.mvi.MviViewModel
import com.catalogue.domain.usecase.GetCategoryCatalogUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class CategoryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCategoryCatalog: GetCategoryCatalogUseCase,
) : MviViewModel<CategoryState, CategoryIntent, CategoryEffect>(
    CategoryState(category = savedStateHandle.get<String>("category").orEmpty()),
) {

    init {
        onIntent(CategoryIntent.Load)
    }

    override fun onIntent(intent: CategoryIntent) {
        when (intent) {
            is CategoryIntent.Load -> loadCategory()
            is CategoryIntent.ProductClicked -> sendEffect(CategoryEffect.NavigateToProduct(intent.productId))
            is CategoryIntent.BackClicked -> sendEffect(CategoryEffect.NavigateBack)
        }
    }

    private fun loadCategory() {
        val category = currentState.category
        viewModelScope.launch {
            updateState { copy(isLoading = true, errorMessage = null) }
            getCategoryCatalog(category)
                .onSuccess { catalog ->
                    updateState {
                        copy(
                            category = catalog.category,
                            isLoading = false,
                            topRated = catalog.topRated,
                            additional = catalog.additional,
                            errorMessage = null,
                        )
                    }
                }
                .onFailure { error ->
                    updateState {
                        copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Failed to load category products.",
                        )
                    }
                }
        }
    }
}
