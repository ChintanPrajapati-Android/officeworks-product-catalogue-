package com.catalogue.domain.usecase

import com.catalogue.domain.error.CatalogException
import com.catalogue.domain.model.CategoryCatalog
import com.catalogue.domain.model.EnquiryConfirmation
import com.catalogue.domain.model.EnquiryRequest
import com.catalogue.domain.model.HomeCatalog
import com.catalogue.domain.model.Product
import com.catalogue.domain.repository.CatalogRepository
import com.catalogue.domain.repository.EnquiryRepository
import javax.inject.Inject

class GetHomeCatalogUseCase @Inject constructor(
    private val catalogRepository: CatalogRepository,
) {
    suspend operator fun invoke(): Result<HomeCatalog> = catalogRepository.getHomeCatalog()
}

class GetCategoryCatalogUseCase @Inject constructor(
    private val catalogRepository: CatalogRepository,
) {
    suspend operator fun invoke(category: String): Result<CategoryCatalog> {
        val clean = category.trim()
        if (clean.isEmpty()) {
            return Result.failure(CatalogException.Validation("Category cannot be empty."))
        }
        return catalogRepository.getCategoryCatalog(clean)
    }
}

class SearchProductsUseCase @Inject constructor(
    private val catalogRepository: CatalogRepository,
) {
    suspend operator fun invoke(query: String): Result<List<Product>> {
        val clean = query.trim()
        if (clean.isEmpty()) {
            return Result.failure(CatalogException.Validation("Please enter a search term."))
        }
        return catalogRepository.searchProducts(clean)
    }
}

class GetProductDetailsUseCase @Inject constructor(
    private val catalogRepository: CatalogRepository,
) {
    suspend operator fun invoke(productId: Int): Result<Product> =
        catalogRepository.getProductDetails(productId)
}

class SubmitEnquiryUseCase @Inject constructor(
    private val enquiryRepository: EnquiryRepository,
) {
    suspend operator fun invoke(request: EnquiryRequest): Result<EnquiryConfirmation> {
        val trimmedName = request.customerName.trim()
        val trimmedEmail = request.customerEmail.trim()
        val trimmedMessage = request.message.trim()

        if (trimmedName.length < 2) {
            return Result.failure(CatalogException.Validation("Name must be at least 2 characters."))
        }
        if (!EMAIL_REGEX.matches(trimmedEmail)) {
            return Result.failure(CatalogException.Validation("Please enter a valid email address."))
        }
        if (trimmedMessage.length < 5) {
            return Result.failure(CatalogException.Validation("Message must be at least 5 characters."))
        }

        return enquiryRepository.submitEnquiry(
            request.copy(
                customerName = trimmedName,
                customerEmail = trimmedEmail,
                customerPhone = request.customerPhone?.trim()?.takeIf { it.isNotEmpty() },
                message = trimmedMessage,
            ),
        )
    }

    private companion object {
        val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
