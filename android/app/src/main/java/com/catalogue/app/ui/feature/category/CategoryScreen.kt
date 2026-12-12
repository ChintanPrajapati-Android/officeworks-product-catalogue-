package com.catalogue.app.ui.feature.category

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import com.catalogue.designsystem.components.ClarityFeaturedProductRowCard
import com.catalogue.designsystem.components.ClarityLoadingView
import com.catalogue.designsystem.components.ClarityProductGridCard
import com.catalogue.designsystem.components.ClaritySectionHeader
import com.catalogue.designsystem.tokens.ClarityColors
import com.catalogue.designsystem.tokens.ClaritySpacing
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryRoute(
    onNavigateBack: () -> Unit,
    onNavigateToProduct: (Int) -> Unit,
    viewModel: CategoryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is CategoryEffect.NavigateBack -> onNavigateBack()
                is CategoryEffect.NavigateToProduct -> onNavigateToProduct(effect.productId)
            }
        }
    }

    val title = state.category.replaceFirstChar { it.titlecase(Locale.getDefault()) }

    Scaffold(
        containerColor = ClarityColors.CanvasBackground,
        topBar = {
            TopAppBar(
                title = { Text(title.ifBlank { "Category" }) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.onIntent(CategoryIntent.BackClicked) }) {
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
        CategoryScreen(
            state = state,
            onIntent = viewModel::onIntent,
            modifier = Modifier.padding(padding),
        )
    }
}

@Composable
fun CategoryScreen(
    state: CategoryState,
    onIntent: (CategoryIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        state.isLoading -> ClarityLoadingView(modifier)
        state.errorMessage != null -> ClarityErrorView(
            message = state.errorMessage,
            onRetry = { onIntent(CategoryIntent.Load) },
            modifier = modifier,
        )
        state.topRated.isEmpty() && state.additional.isEmpty() -> ClarityEmptyView(
            message = "No products available in this category.",
            modifier = modifier,
        )
        else -> {
            val additionalRows = state.additional.chunked(2)
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .background(ClarityColors.CanvasBackground),
                contentPadding = PaddingValues(ClaritySpacing.md),
                verticalArrangement = Arrangement.spacedBy(ClaritySpacing.sm),
            ) {
                if (state.topRated.isNotEmpty()) {
                    item {
                        ClaritySectionHeader(
                            title = "Top Rated in Category",
                            subtitle = "Best-reviewed picks",
                        )
                    }
                    items(state.topRated, key = { "top_${it.id}" }) { product ->
                        ClarityFeaturedProductRowCard(
                            title = product.title,
                            price = product.price,
                            category = product.category,
                            imageUrl = product.imageUrl,
                            ratingRate = product.rating.rate,
                            ratingCount = product.rating.count,
                            badgeText = "TOP RATED",
                            onClick = { onIntent(CategoryIntent.ProductClicked(product.id)) },
                        )
                    }
                }

                if (state.additional.isNotEmpty()) {
                    item {
                        ClaritySectionHeader(
                            title = "More in ${state.category.replaceFirstChar { it.titlecase(Locale.getDefault()) }}",
                            subtitle = "${state.additional.size} additional products",
                        )
                    }
                    items(additionalRows) { rowItems ->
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
                                    onClick = { onIntent(CategoryIntent.ProductClicked(product.id)) },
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
