package com.catalogue.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.catalogue.designsystem.tokens.ClarityColors
import com.catalogue.designsystem.tokens.ClarityRadius
import com.catalogue.designsystem.tokens.ClaritySpacing
import java.util.Locale

@Composable
fun ClaritySearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(ClarityRadius.md),
        color = ClarityColors.SurfaceWhite,
        border = BorderStroke(1.dp, ClarityColors.BorderHairline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ClaritySpacing.xs, vertical = ClaritySpacing.xxs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ClaritySpacing.xs),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        "Search catalogue...",
                        color = ClarityColors.TextSecondary,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = ClarityColors.TextSecondary,
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearchClick() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                ),
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = onSearchClick,
                shape = RoundedCornerShape(ClarityRadius.md),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ClarityColors.ActionBlue,
                    contentColor = ClarityColors.TextOnDark,
                ),
                modifier = Modifier.height(44.dp),
            ) {
                Text("Search", fontWeight = FontWeight.Medium)
            }
        }
    }
}

/**
 * Shopping grid card styled with Clarity Design System hairline borders,
 * clean white product showcase frame, rating pill, and clear price hierarchy.
 */
@Composable
fun ClarityProductGridCard(
    title: String,
    price: Double,
    category: String,
    imageUrl: String,
    ratingRate: Double,
    ratingCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(ClarityRadius.md),
        colors = CardDefaults.cardColors(containerColor = ClarityColors.SurfaceWhite),
        border = BorderStroke(1.dp, ClarityColors.BorderHairline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .background(ClarityColors.SurfaceWhite)
                    .padding(ClaritySpacing.sm),
            ) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
                if (badgeText != null) {
                    ClarityBadge(
                        text = badgeText.uppercase(Locale.US),
                        containerColor = ClarityColors.ActionBlueSubtle,
                        contentColor = ClarityColors.HeaderSlate,
                        modifier = Modifier.align(Alignment.TopStart),
                    )
                }
            }

            HorizontalDivider(color = ClarityColors.BorderHairline, thickness = 1.dp)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(ClaritySpacing.sm),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = category.replaceFirstChar { it.titlecase(Locale.getDefault()) },
                    style = MaterialTheme.typography.labelSmall,
                    color = ClarityColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = ClarityColors.TextPrimary,
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "$${String.format(Locale.US, "%.2f", price)}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ClarityColors.HeaderSlate,
                    )
                    ClarityRatingBadge(rate = ratingRate, count = ratingCount)
                }
            }
        }
    }
}

/**
 * Horizontal featured shopping card for highlighted "Top Rated" sections.
 */
@Composable
fun ClarityFeaturedProductRowCard(
    title: String,
    price: Double,
    category: String,
    imageUrl: String,
    ratingRate: Double,
    ratingCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeText: String = "TOP RATED",
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(ClarityRadius.md),
        colors = CardDefaults.cardColors(containerColor = ClarityColors.SurfaceWhite),
        border = BorderStroke(1.dp, ClarityColors.BorderHairline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ClaritySpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(ClaritySpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(ClarityRadius.sm))
                    .background(ClarityColors.SurfaceMuted)
                    .padding(ClaritySpacing.xs),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ClarityBadge(
                        text = badgeText,
                        containerColor = ClarityColors.ActionBlueSubtle,
                        contentColor = ClarityColors.HeaderSlate,
                    )
                    Text(
                        text = category.replaceFirstChar { it.titlecase(Locale.getDefault()) },
                        style = MaterialTheme.typography.labelMedium,
                        color = ClarityColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = ClarityColors.TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "$${String.format(Locale.US, "%.2f", price)}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ClarityColors.HeaderSlate,
                    )
                    ClarityRatingBadge(rate = ratingRate, count = ratingCount)
                }
            }
        }
    }
}

@Composable
fun ClarityBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(ClarityRadius.sm),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
        )
    }
}

@Composable
fun ClarityRatingBadge(
    rate: Double,
    count: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = ClarityColors.SurfaceMuted,
        shape = RoundedCornerShape(ClarityRadius.sm),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "Rating",
                tint = ClarityColors.WarningAmber,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = String.format(Locale.US, "%.1f (%d)", rate, count),
                style = MaterialTheme.typography.labelMedium,
                color = ClarityColors.TextPrimary,
            )
        }
    }
}

@Composable
fun ClarityCategoryChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(ClarityRadius.pill),
        color = ClarityColors.SurfaceWhite,
        border = BorderStroke(1.dp, ClarityColors.BorderHairline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Category,
                contentDescription = null,
                tint = ClarityColors.ActionBlue,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label.replaceFirstChar { it.titlecase(Locale.getDefault()) },
                style = MaterialTheme.typography.labelMedium,
                color = ClarityColors.HeaderSlate,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

/**
 * Clarity-inspired structured key-value specification table for Product Detail.
 */
@Composable
fun ClaritySpecTable(
    rows: List<Pair<String, String>>,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(ClarityRadius.md),
        color = ClarityColors.SurfaceWhite,
        border = BorderStroke(1.dp, ClarityColors.BorderHairline),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            rows.forEachIndexed { index, (label, value) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (index % 2 == 0) ClarityColors.SurfaceWhite else ClarityColors.SurfaceMuted,
                        )
                        .padding(horizontal = ClaritySpacing.md, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ClarityColors.TextSecondary,
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = ClarityColors.TextPrimary,
                    )
                }
                if (index < rows.lastIndex) {
                    HorizontalDivider(color = ClarityColors.BorderHairline, thickness = 1.dp)
                }
            }
        }
    }
}

@Composable
fun ClaritySectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(top = ClaritySpacing.xs, bottom = ClaritySpacing.xxs),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = ClarityColors.HeaderSlate,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = ClarityColors.TextSecondary,
            )
        }
    }
}

@Composable
fun ClarityLoadingView(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(color = ClarityColors.ActionBlue)
    }
}

@Composable
fun ClarityErrorView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(ClaritySpacing.lg),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            color = ClarityColors.DangerRedSubtle,
            shape = RoundedCornerShape(ClarityRadius.lg),
            border = BorderStroke(1.dp, ClarityColors.DangerRed.copy(alpha = 0.3f)),
        ) {
            Column(
                modifier = Modifier.padding(ClaritySpacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(ClaritySpacing.sm),
            ) {
                Icon(
                    imageVector = Icons.Default.ErrorOutline,
                    contentDescription = null,
                    tint = ClarityColors.DangerRed,
                    modifier = Modifier.size(36.dp),
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ClarityColors.TextPrimary,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = ClarityColors.ActionBlue),
                ) {
                    Text("Retry")
                }
            }
        }
    }
}

@Composable
fun ClarityEmptyView(
    message: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(ClaritySpacing.md),
        shape = RoundedCornerShape(ClarityRadius.md),
        color = ClarityColors.SurfaceWhite,
        border = BorderStroke(1.dp, ClarityColors.BorderHairline),
    ) {
        Column(
            modifier = Modifier.padding(ClaritySpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(ClaritySpacing.xs),
        ) {
            Icon(
                imageVector = Icons.Outlined.Inventory2,
                contentDescription = null,
                tint = ClarityColors.TextSecondary,
                modifier = Modifier.size(36.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = ClarityColors.TextSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun ClaritySuccessBanner(
    title: String,
    message: String,
    reference: String,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(ClaritySpacing.lg),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = RoundedCornerShape(ClarityRadius.lg),
            color = ClarityColors.SurfaceWhite,
            border = BorderStroke(1.dp, ClarityColors.BorderHairline),
        ) {
            Column(
                modifier = Modifier.padding(ClaritySpacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(ClaritySpacing.sm),
            ) {
                Surface(
                    shape = RoundedCornerShape(ClarityRadius.pill),
                    color = ClarityColors.SuccessGreenSubtle,
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = ClarityColors.SuccessGreen,
                        modifier = Modifier
                            .padding(12.dp)
                            .size(44.dp),
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = ClarityColors.HeaderSlate,
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = ClarityColors.TextSecondary,
                )
                ClarityBadge(
                    text = "REF: $reference",
                    containerColor = ClarityColors.SurfaceMuted,
                    contentColor = ClarityColors.TextSecondary,
                )
                Spacer(modifier = Modifier.height(ClaritySpacing.xs))
                Button(
                    onClick = onDone,
                    colors = ButtonDefaults.buttonColors(containerColor = ClarityColors.ActionBlue),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Back to Catalogue")
                }
            }
        }
    }
}
