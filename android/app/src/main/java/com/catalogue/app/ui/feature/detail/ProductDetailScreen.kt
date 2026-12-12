package com.catalogue.app.ui.feature.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.catalogue.designsystem.components.ClarityBadge
import com.catalogue.designsystem.components.ClarityErrorView
import com.catalogue.designsystem.components.ClarityLoadingView
import com.catalogue.designsystem.components.ClarityRatingBadge
import com.catalogue.designsystem.components.ClaritySectionHeader
import com.catalogue.designsystem.components.ClaritySpecTable
import com.catalogue.designsystem.tokens.ClarityColors
import com.catalogue.designsystem.tokens.ClarityRadius
import com.catalogue.designsystem.tokens.ClaritySpacing
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailRoute(
    onNavigateBack: () -> Unit,
    onNavigateToEnquiry: (productId: Int, productTitle: String) -> Unit,
    viewModel: ProductDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ProductDetailEffect.NavigateBack -> onNavigateBack()
                is ProductDetailEffect.NavigateToEnquiry ->
                    onNavigateToEnquiry(effect.productId, effect.productTitle)
            }
        }
    }

    Scaffold(
        containerColor = ClarityColors.CanvasBackground,
        topBar = {
            TopAppBar(
                title = { Text("Product Details") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.onIntent(ProductDetailIntent.BackClicked) }) {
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
        bottomBar = {
            val product = state.product
            if (product != null && !state.isLoading && state.errorMessage == null) {
                Surface(
                    color = ClarityColors.SurfaceWhite,
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.dp, ClarityColors.BorderHairline),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = ClaritySpacing.md, vertical = ClaritySpacing.sm),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Price",
                                style = MaterialTheme.typography.labelSmall,
                                color = ClarityColors.TextSecondary,
                            )
                            Text(
                                text = "$${String.format(Locale.US, "%.2f", product.price)}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = ClarityColors.HeaderSlate,
                            )
                        }
                        Button(
                            onClick = { viewModel.onIntent(ProductDetailIntent.EnquireClicked) },
                            shape = RoundedCornerShape(ClarityRadius.md),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ClarityColors.ActionBlue,
                                contentColor = ClarityColors.TextOnDark,
                            ),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Icon(imageVector = Icons.Outlined.MailOutline, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Enquire", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        },
    ) { padding ->
        ProductDetailScreen(
            state = state,
            onIntent = viewModel::onIntent,
            modifier = Modifier.padding(padding),
        )
    }
}

@Composable
fun ProductDetailScreen(
    state: ProductDetailState,
    onIntent: (ProductDetailIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        state.isLoading -> ClarityLoadingView(modifier)
        state.errorMessage != null -> ClarityErrorView(
            message = state.errorMessage,
            onRetry = { onIntent(ProductDetailIntent.Load) },
            modifier = modifier,
        )
        state.product != null -> {
            val product = state.product
            val formattedCategory = product.category.replaceFirstChar { it.titlecase(Locale.getDefault()) }

            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(ClarityColors.CanvasBackground)
                    .verticalScroll(rememberScrollState())
                    .padding(ClaritySpacing.md),
                verticalArrangement = Arrangement.spacedBy(ClaritySpacing.sm),
            ) {
                Surface(
                    shape = RoundedCornerShape(ClarityRadius.lg),
                    color = ClarityColors.SurfaceWhite,
                    border = BorderStroke(1.dp, ClarityColors.BorderHairline),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(270.dp)
                            .padding(ClaritySpacing.lg),
                    ) {
                        AsyncImage(
                            model = product.imageUrl,
                            contentDescription = product.title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize(),
                        )
                        ClarityBadge(
                            text = formattedCategory.uppercase(Locale.US),
                            containerColor = ClarityColors.ActionBlueSubtle,
                            contentColor = ClarityColors.HeaderSlate,
                            modifier = Modifier.align(Alignment.TopStart),
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(ClarityRadius.md),
                    color = ClarityColors.SurfaceWhite,
                    border = BorderStroke(1.dp, ClarityColors.BorderHairline),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(ClaritySpacing.md),
                        verticalArrangement = Arrangement.spacedBy(ClaritySpacing.xs),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ClarityBadge(
                                text = "AVAILABLE FOR ENQUIRY",
                                containerColor = ClarityColors.SuccessGreenSubtle,
                                contentColor = ClarityColors.SuccessGreen,
                            )
                            ClarityRatingBadge(rate = product.rating.rate, count = product.rating.count)
                        }

                        Text(
                            text = product.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = ClarityColors.TextPrimary,
                        )

                        Text(
                            text = "$${String.format(Locale.US, "%.2f", product.price)}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = ClarityColors.HeaderSlate,
                        )
                    }
                }

                ClaritySectionHeader(title = "Specifications")
                ClaritySpecTable(
                    rows = listOf(
                        "Catalogue SKU" to "#${product.id}",
                        "Category" to formattedCategory,
                        "Customer Rating" to String.format(Locale.US, "%.1f / 5.0", product.rating.rate),
                        "Verified Reviews" to "${product.rating.count}",
                    ),
                )

                ClaritySectionHeader(title = "Description")
                Surface(
                    shape = RoundedCornerShape(ClarityRadius.md),
                    color = ClarityColors.SurfaceWhite,
                    border = BorderStroke(1.dp, ClarityColors.BorderHairline),
                ) {
                    Text(
                        text = product.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ClarityColors.TextSecondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(ClaritySpacing.md),
                    )
                }

                Spacer(modifier = Modifier.height(ClaritySpacing.xs))
            }
        }
    }
}
