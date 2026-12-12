package com.catalogue.domain.model

data class ProductRating(
    val rate: Double,
    val count: Int,
)

data class Product(
    val id: Int,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val imageUrl: String,
    val rating: ProductRating,
)

data class HomeCatalog(
    val featuredTopRated: List<Product>,
    val categories: List<String>,
)

data class CategoryCatalog(
    val category: String,
    val topRated: List<Product>,
    val additional: List<Product>,
)

data class EnquiryRequest(
    val productId: Int,
    val customerName: String,
    val customerEmail: String,
    val customerPhone: String?,
    val message: String,
)

data class EnquiryConfirmation(
    val enquiryId: String,
    val productId: Int,
    val productTitle: String,
    val message: String,
    val submittedAt: String,
)
