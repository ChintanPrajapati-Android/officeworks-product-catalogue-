package com.catalogue.app.ui.feature.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.catalogue.core.mvi.MviViewModel
import com.catalogue.domain.usecase.SearchProductsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class SearchViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val searchProducts: SearchProductsUseCase,
) : MviViewModel<SearchState, SearchIntent, SearchEffect>(
    SearchState(query = savedStateHandle.get<String>("query").orEmpty()),
) {

    init {
        if (currentState.query.isNotBlank()) {
            executeSearch(currentState.query)
        }
    }

    override fun onIntent(intent: SearchIntent) {
        when (intent) {
            is SearchIntent.QueryChanged -> updateState { copy(query = intent.query) }
            is SearchIntent.SearchClicked -> executeSearch(currentState.query)
            is SearchIntent.ProductClicked -> sendEffect(SearchEffect.NavigateToProduct(intent.productId))
            is SearchIntent.BackClicked -> sendEffect(SearchEffect.NavigateBack)
        }
    }

    private fun executeSearch(rawQuery: String) {
        viewModelScope.launch {
            updateState { copy(isLoading = true, errorMessage = null) }
            searchProducts(rawQuery)
                .onSuccess { products ->
                    updateState {
                        copy(
                            isLoading = false,
                            activeQuery = rawQuery.trim(),
                            results = products,
                            hasSearched = true,
                            errorMessage = null,
                        )
                    }
                }
                .onFailure { error ->
                    updateState {
                        copy(
                            isLoading = false,
                            hasSearched = true,
                            errorMessage = error.message ?: "Search failed.",
                        )
                    }
                }
        }
    }
}
