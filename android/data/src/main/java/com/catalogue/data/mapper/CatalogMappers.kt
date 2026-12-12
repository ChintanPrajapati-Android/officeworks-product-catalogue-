package com.catalogue.data.mapper

import com.catalogue.domain.model.CategoryCatalog
import com.catalogue.domain.model.EnquiryConfirmation
import com.catalogue.domain.model.EnquiryRequest
import com.catalogue.domain.model.HomeCatalog
import com.catalogue.domain.model.Product
import com.catalogue.domain.model.ProductRating
import com.catalogue.network.dto.CategoryCatalogDto
import com.catalogue.network.dto.EnquiryConfirmationDto
import com.catalogue.network.dto.HomeCatalogDto
import com.catalogue.network.dto.ProductDto
import com.catalogue.network.dto.SubmitEnquiryRequestDto

fun ProductDto.toDomain(): Product = Product(
    id = id,
    title = title,
    price = price,
    description = description,
    category = category,
    imageUrl = imageUrl,
    rating = ProductRating(
        rate = rating.rate,
        count = rating.count,
    ),
)

fun HomeCatalogDto.toDomain(): HomeCatalog = HomeCatalog(
    featuredTopRated = featuredTopRated.map { it.toDomain() },
    categories = categories,
)

fun CategoryCatalogDto.toDomain(): CategoryCatalog = CategoryCatalog(
    category = category,
    topRated = topRated.map { it.toDomain() },
    additional = additional.map { it.toDomain() },
)

fun EnquiryRequest.toDto(): SubmitEnquiryRequestDto = SubmitEnquiryRequestDto(
    productId = productId,
    customerName = customerName,
    customerEmail = customerEmail,
    customerPhone = customerPhone,
    message = message,
)

fun EnquiryConfirmationDto.toDomain(): EnquiryConfirmation = EnquiryConfirmation(
    enquiryId = enquiryId,
    productId = productId,
    productTitle = productTitle,
    message = message,
    submittedAt = submittedAt,
)
