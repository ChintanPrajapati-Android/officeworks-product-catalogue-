package com.catalogue.app.ui.feature.home

import androidx.lifecycle.viewModelScope
import com.catalogue.core.mvi.MviViewModel
import com.catalogue.domain.usecase.GetHomeCatalogUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getHomeCatalog: GetHomeCatalogUseCase,
) : MviViewModel<HomeState, HomeIntent, HomeEffect>(HomeState()) {

    init {
        onIntent(HomeIntent.Load)
    }

    override fun onIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.Load -> loadCatalog()
            is HomeIntent.SearchQueryChanged -> updateState { copy(searchQuery = intent.query) }
            is HomeIntent.SearchClicked -> submitSearch()
            is HomeIntent.CategoryClicked -> sendEffect(HomeEffect.NavigateToCategory(intent.category))
            is HomeIntent.ProductClicked -> sendEffect(HomeEffect.NavigateToProduct(intent.productId))
        }
    }

    private fun loadCatalog() {
        viewModelScope.launch {
            updateState { copy(isLoading = true, errorMessage = null) }
            getHomeCatalog()
                .onSuccess { catalog ->
                    updateState {
                        copy(
                            isLoading = false,
                            featuredTopRated = catalog.featuredTopRated,
                            categories = catalog.categories,
                            errorMessage = null,
                        )
                    }
                }
                .onFailure { error ->
                    updateState {
                        copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Failed to load catalogue.",
                        )
                    }
                }
        }
    }

    private fun submitSearch() {
        val cleanQuery = currentState.searchQuery.trim()
        if (cleanQuery.isEmpty()) {
            sendEffect(HomeEffect.ShowMessage("Please enter a search term."))
            return
        }
        sendEffect(HomeEffect.NavigateToSearch(cleanQuery))
    }
}
