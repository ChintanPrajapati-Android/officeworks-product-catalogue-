package com.catalogue.app

import com.catalogue.app.ui.feature.home.HomeEffect
import com.catalogue.app.ui.feature.home.HomeIntent
import com.catalogue.app.ui.feature.home.HomeViewModel
import com.catalogue.domain.usecase.GetHomeCatalogUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `loads 5 featured top rated products and categories on init`() = runTest {
        val viewModel = HomeViewModel(GetHomeCatalogUseCase(FakeCatalogRepository()))

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals(5, state.featuredTopRated.size)
        assertEquals(listOf("electronics", "men's clothing", "home office"), state.categories)
    }

    @Test
    fun `search click with non-blank query emits NavigateToSearch effect`() = runTest {
        val viewModel = HomeViewModel(GetHomeCatalogUseCase(FakeCatalogRepository()))

        viewModel.onIntent(HomeIntent.SearchQueryChanged("  mouse  "))
        viewModel.onIntent(HomeIntent.SearchClicked)

        val effect = viewModel.effects.first()
        assertEquals(HomeEffect.NavigateToSearch("mouse"), effect)
    }

    @Test
    fun `search click with blank query emits ShowMessage effect`() = runTest {
        val viewModel = HomeViewModel(GetHomeCatalogUseCase(FakeCatalogRepository()))

        viewModel.onIntent(HomeIntent.SearchQueryChanged("   "))
        viewModel.onIntent(HomeIntent.SearchClicked)

        val effect = viewModel.effects.first()
        assertEquals(HomeEffect.ShowMessage("Please enter a search term."), effect)
    }

    @Test
    fun `retry recovers from network failure`() = runTest {
        val repo = FakeCatalogRepository(shouldFail = true)
        val viewModel = HomeViewModel(GetHomeCatalogUseCase(repo))

        assertEquals(0, viewModel.state.value.featuredTopRated.size)
        assertEquals(
            "Unable to connect to the server. Check your connection and try again.",
            viewModel.state.value.errorMessage,
        )

        repo.shouldFail = false
        viewModel.onIntent(HomeIntent.Load)

        assertNull(viewModel.state.value.errorMessage)
        assertEquals(5, viewModel.state.value.featuredTopRated.size)
    }
}
