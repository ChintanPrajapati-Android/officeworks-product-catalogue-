package com.catalogue.app

import androidx.lifecycle.SavedStateHandle
import com.catalogue.app.ui.feature.search.SearchIntent
import com.catalogue.app.ui.feature.search.SearchViewModel
import com.catalogue.domain.usecase.SearchProductsUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `initial query executes search and populates matching products`() = runTest {
        val viewModel = SearchViewModel(
            savedStateHandle = SavedStateHandle(mapOf("query" to "keyboard")),
            searchProducts = SearchProductsUseCase(FakeCatalogRepository()),
        )

        val state = viewModel.state.value
        assertTrue(state.hasSearched)
        assertNull(state.errorMessage)
        assertEquals(1, state.results.size)
        assertEquals("Mechanical Keyboard", state.results.first().title)
    }

    @Test
    fun `empty search shows validation message`() = runTest {
        val viewModel = SearchViewModel(
            savedStateHandle = SavedStateHandle(),
            searchProducts = SearchProductsUseCase(FakeCatalogRepository()),
        )

        viewModel.onIntent(SearchIntent.QueryChanged("   "))
        viewModel.onIntent(SearchIntent.SearchClicked)

        assertEquals("Please enter a search term.", viewModel.state.value.errorMessage)
    }
}
