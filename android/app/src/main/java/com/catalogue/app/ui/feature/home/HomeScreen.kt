package com.catalogue.app.ui.feature.home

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.catalogue.designsystem.components.ClarityCategoryChip
import com.catalogue.designsystem.components.ClarityErrorView
import com.catalogue.designsystem.components.ClarityFeaturedProductRowCard
import com.catalogue.designsystem.components.ClarityLoadingView
import com.catalogue.designsystem.components.ClarityProductGridCard
import com.catalogue.designsystem.components.ClaritySearchBar
import com.catalogue.designsystem.components.ClaritySectionHeader
import com.catalogue.designsystem.tokens.ClarityColors
import com.catalogue.designsystem.tokens.ClaritySpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeRoute(
    onNavigateToCategory: (String) -> Unit,
    onNavigateToSearch: (String) -> Unit,
    onNavigateToProduct: (Int) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is HomeEffect.NavigateToCategory -> onNavigateToCategory(effect.category)
                is HomeEffect.NavigateToSearch -> onNavigateToSearch(effect.query)
                is HomeEffect.NavigateToProduct -> onNavigateToProduct(effect.productId)
                is HomeEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    Scaffold(
        containerColor = ClarityColors.CanvasBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Product Catalogue", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Curated essentials & top-rated picks",
                            style = MaterialTheme.typography.labelMedium,
                            color = ClarityColors.TextOnDark.copy(alpha = 0.8f),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ClarityColors.HeaderSlate,
                    titleContentColor = ClarityColors.TextOnDark,
                ),
            )
        },
    ) { padding ->
        HomeScreen(
            state = state,
            onIntent = viewModel::onIntent,
            modifier = Modifier.padding(padding),
        )
    }
}

@Composable
fun HomeScreen(
    state: HomeState,
    onIntent: (HomeIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        state.isLoading -> ClarityLoadingView(modifier)
        state.errorMessage != null -> ClarityErrorView(
            message = state.errorMessage,
            onRetry = { onIntent(HomeIntent.Load) },
            modifier = modifier,
        )
        else -> {
            val heroProduct = state.featuredTopRated.firstOrNull()
            val gridProducts = state.featuredTopRated.drop(1).chunked(2)

            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(ClarityColors.CanvasBackground),
            ) {
                ClaritySearchBar(
                    query = state.searchQuery,
                    onQueryChange = { onIntent(HomeIntent.SearchQueryChanged(it)) },
                    onSearchClick = { onIntent(HomeIntent.SearchClicked) },
                    modifier = Modifier.padding(
                        horizontal = ClaritySpacing.md,
                        vertical = ClaritySpacing.sm,
                    ),
                )

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = ClaritySpacing.md,
                        vertical = ClaritySpacing.xs,
                    ),
                    verticalArrangement = Arrangement.spacedBy(ClaritySpacing.sm),
                ) {
                    if (state.categories.isNotEmpty()) {
                        item {
                            ClaritySectionHeader(
                                title = "Shop by Category",
                                subtitle = "Explore curated departments",
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(ClaritySpacing.xs),
                                contentPadding = PaddingValues(vertical = ClaritySpacing.xxs),
                            ) {
                                items(state.categories, key = { it }) { category ->
                                    ClarityCategoryChip(
                                        label = category,
                                        onClick = { onIntent(HomeIntent.CategoryClicked(category)) },
                                    )
                                }
                            }
                        }
                    }

                    item {
                        ClaritySectionHeader(
                            title = "Top Rated Featured",
                            subtitle = "${state.featuredTopRated.size} highest-rated items",
                        )
                    }

                    if (heroProduct != null) {
                        item(key = "hero_${heroProduct.id}") {
                            ClarityFeaturedProductRowCard(
                                title = heroProduct.title,
                                price = heroProduct.price,
                                category = heroProduct.category,
                                imageUrl = heroProduct.imageUrl,
                                ratingRate = heroProduct.rating.rate,
                                ratingCount = heroProduct.rating.count,
                                badgeText = "#1 TOP RATED",
                                onClick = { onIntent(HomeIntent.ProductClicked(heroProduct.id)) },
                            )
                        }
                    }

                    items(gridProducts) { rowItems ->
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
                                    badgeText = "Top Rated",
                                    onClick = { onIntent(HomeIntent.ProductClicked(product.id)) },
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
