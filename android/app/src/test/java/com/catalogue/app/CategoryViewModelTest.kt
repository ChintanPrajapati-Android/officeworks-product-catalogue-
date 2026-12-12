package com.catalogue.app

import androidx.lifecycle.SavedStateHandle
import com.catalogue.app.ui.feature.category.CategoryViewModel
import com.catalogue.domain.usecase.GetCategoryCatalogUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class CategoryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `loads top rated and additional products for category`() = runTest {
        val viewModel = CategoryViewModel(
            savedStateHandle = SavedStateHandle(mapOf("category" to "electronics")),
            getCategoryCatalog = GetCategoryCatalogUseCase(FakeCatalogRepository()),
        )

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertEquals("electronics", state.category)
        assertEquals(2, state.topRated.size)
        assertEquals(1, state.additional.size)
    }
}
