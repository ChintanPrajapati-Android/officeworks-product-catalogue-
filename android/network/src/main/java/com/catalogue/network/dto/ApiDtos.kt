package com.catalogue.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class RatingDto(
    val rate: Double,
    val count: Int,
)

@Serializable
data class ProductDto(
    val id: Int,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val imageUrl: String,
    val rating: RatingDto,
)

@Serializable
data class HomeCatalogDto(
    val featuredTopRated: List<ProductDto>,
    val categories: List<String>,
)

@Serializable
data class CategoryCatalogDto(
    val category: String,
    val topRated: List<ProductDto>,
    val additional: List<ProductDto>,
)

@Serializable
data class SearchResponseDto(
    val query: String,
    val products: List<ProductDto>,
)

@Serializable
data class SubmitEnquiryRequestDto(
    val productId: Int,
    val customerName: String,
    val customerEmail: String,
    val customerPhone: String? = null,
    val message: String,
)

@Serializable
data class EnquiryConfirmationDto(
    val enquiryId: String,
    val productId: Int,
    val productTitle: String,
    val message: String,
    val submittedAt: String,
)

@Serializable
data class ApiErrorEnvelopeDto(
    val error: ApiErrorDetailDto,
)

@Serializable
data class ApiErrorDetailDto(
    val code: String,
    val message: String,
)
