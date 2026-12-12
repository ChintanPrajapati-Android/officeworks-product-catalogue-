package com.catalogue.app.ui.feature.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.catalogue.designsystem.components.ClarityEmptyView
import com.catalogue.designsystem.components.ClarityErrorView
import com.catalogue.designsystem.components.ClarityLoadingView
import com.catalogue.designsystem.components.ClarityProductGridCard
import com.catalogue.designsystem.components.ClaritySearchBar
import com.catalogue.designsystem.components.ClaritySectionHeader
import com.catalogue.designsystem.tokens.ClarityColors
import com.catalogue.designsystem.tokens.ClaritySpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchRoute(
    onNavigateBack: () -> Unit,
    onNavigateToProduct: (Int) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SearchEffect.NavigateBack -> onNavigateBack()
                is SearchEffect.NavigateToProduct -> onNavigateToProduct(effect.productId)
            }
        }
    }

    Scaffold(
        containerColor = ClarityColors.CanvasBackground,
        topBar = {
            TopAppBar(
                title = { Text("Search Catalogue") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.onIntent(SearchIntent.BackClicked) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ClarityColors.HeaderSlate,
                    titleContentColor = ClarityColors.TextOnDark,
                    navigationIconContentColor = ClarityColors.TextOnDark,
                ),
            )
        },
    ) { padding ->
        SearchScreen(
            state = state,
            onIntent = viewModel::onIntent,
            modifier = Modifier.padding(padding),
        )
    }
}

@Composable
fun SearchScreen(
    state: SearchState,
    onIntent: (SearchIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ClarityColors.CanvasBackground),
    ) {
        ClaritySearchBar(
            query = state.query,
            onQueryChange = { onIntent(SearchIntent.QueryChanged(it)) },
            onSearchClick = { onIntent(SearchIntent.SearchClicked) },
            modifier = Modifier.padding(
                horizontal = ClaritySpacing.md,
                vertical = ClaritySpacing.sm,
            ),
        )

        when {
            state.isLoading -> ClarityLoadingView()
            state.errorMessage != null -> ClarityErrorView(
                message = state.errorMessage,
                onRetry = { onIntent(SearchIntent.SearchClicked) },
            )
            state.hasSearched && state.results.isEmpty() -> ClarityEmptyView(
                message = "No products matched \"${state.activeQuery}\". Try another keyword.",
            )
            else -> {
                val resultRows = state.results.chunked(2)
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = ClaritySpacing.md,
                        vertical = ClaritySpacing.xs,
                    ),
                    verticalArrangement = Arrangement.spacedBy(ClaritySpacing.sm),
                ) {
                    if (state.hasSearched) {
                        item {
                            ClaritySectionHeader(
                                title = "Search Results",
                                subtitle = "${state.results.size} matches for \"${state.activeQuery}\"",
                            )
                        }
                    }

                    items(resultRows) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(ClaritySpacing.sm),
                        ) {
                            rowItems.forEach { product ->
                                ClarityProductGridCard(
                                    title = product.title,
                                    price = product.price,
                                    category = product.category,
                                    imageUrl = product.imageUrl,
                                    ratingRate = product.rating.rate,
                                    ratingCount = product.rating.count,
                                    onClick = { onIntent(SearchIntent.ProductClicked(product.id)) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
