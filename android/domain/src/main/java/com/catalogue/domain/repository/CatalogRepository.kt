package com.catalogue.domain.repository

import com.catalogue.domain.model.CategoryCatalog
import com.catalogue.domain.model.HomeCatalog
import com.catalogue.domain.model.Product

interface CatalogRepository {
    suspend fun getHomeCatalog(): Result<HomeCatalog>
    suspend fun getCategoryCatalog(category: String): Result<CategoryCatalog>
    suspend fun searchProducts(query: String): Result<List<Product>>
    suspend fun getProductDetails(productId: Int): Result<Product>
}
