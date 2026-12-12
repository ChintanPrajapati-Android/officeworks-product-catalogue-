package com.catalogue.app

import com.catalogue.domain.error.CatalogException
import com.catalogue.domain.model.CategoryCatalog
import com.catalogue.domain.model.EnquiryConfirmation
import com.catalogue.domain.model.EnquiryRequest
import com.catalogue.domain.model.HomeCatalog
import com.catalogue.domain.model.Product
import com.catalogue.domain.model.ProductRating
import com.catalogue.domain.repository.CatalogRepository
import com.catalogue.domain.repository.EnquiryRepository

object TestFixtures {
    val sampleProducts = listOf(
        Product(
            id = 1,
            title = "Ergonomic Wireless Mouse",
            price = 49.99,
            description = "Compact optical mouse",
            category = "electronics",
            imageUrl = "https://example.com/mouse.jpg",
            rating = ProductRating(rate = 4.9, count = 200),
        ),
        Product(
            id = 2,
            title = "Mechanical Keyboard",
            price = 129.0,
            description = "Tactile office keyboard",
            category = "electronics",
            imageUrl = "https://example.com/kb.jpg",
            rating = ProductRating(rate = 4.7, count = 150),
        ),
        Product(
            id = 3,
            title = "USB-C Hub",
            price = 39.0,
            description = "7-in-1 adapter",
            category = "electronics",
            imageUrl = "https://example.com/hub.jpg",
            rating = ProductRating(rate = 4.2, count = 80),
        ),
        Product(
            id = 4,
            title = "Canvas Backpack",
            price = 79.0,
            description = "Laptop sleeve backpack",
            category = "men's clothing",
            imageUrl = "https://example.com/bag.jpg",
            rating = ProductRating(rate = 4.6, count = 300),
        ),
        Product(
            id = 5,
            title = "Standing Desk Mat",
            price = 59.0,
            description = "Anti-fatigue desk mat",
            category = "home office",
            imageUrl = "https://example.com/mat.jpg",
            rating = ProductRating(rate = 4.5, count = 110),
        ),
    )
}

class FakeCatalogRepository(
    var shouldFail: Boolean = false,
) : CatalogRepository {

    override suspend fun getHomeCatalog(): Result<HomeCatalog> {
        if (shouldFail) return Result.failure(CatalogException.Network())
        return Result.success(
            HomeCatalog(
                featuredTopRated = TestFixtures.sampleProducts,
                categories = listOf("electronics", "men's clothing", "home office"),
            ),
        )
    }

    override suspend fun getCategoryCatalog(category: String): Result<CategoryCatalog> {
        if (shouldFail) return Result.failure(CatalogException.Network())
        val items = TestFixtures.sampleProducts.filter { it.category == category }
        if (items.isEmpty()) return Result.failure(CatalogException.NotFound())
        return Result.success(
            CategoryCatalog(
                category = category,
                topRated = items.take(2),
                additional = items.drop(2),
            ),
        )
    }

    override suspend fun searchProducts(query: String): Result<List<Product>> {
        if (shouldFail) return Result.failure(CatalogException.Network())
        val lower = query.lowercase()
        return Result.success(
            TestFixtures.sampleProducts.filter {
                it.title.lowercase().contains(lower) || it.description.lowercase().contains(lower)
            },
        )
    }

    override suspend fun getProductDetails(productId: Int): Result<Product> {
        if (shouldFail) return Result.failure(CatalogException.Network())
        val found = TestFixtures.sampleProducts.find { it.id == productId }
            ?: return Result.failure(CatalogException.NotFound())
        return Result.success(found)
    }
}

class FakeEnquiryRepository(
    var shouldFail: Boolean = false,
) : EnquiryRepository {
    val submitted = mutableListOf<EnquiryRequest>()

    override suspend fun submitEnquiry(request: EnquiryRequest): Result<EnquiryConfirmation> {
        if (shouldFail) return Result.failure(CatalogException.Server("Email service unavailable"))
        submitted.add(request)
        return Result.success(
            EnquiryConfirmation(
                enquiryId = "enq-123",
                productId = request.productId,
                productTitle = "Ergonomic Wireless Mouse",
                message = "Thank you for your enquiry.",
                submittedAt = "2026-12-12T00:00:00Z",
            ),
        )
    }
}
