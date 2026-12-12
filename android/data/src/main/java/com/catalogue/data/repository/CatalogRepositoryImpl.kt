package com.catalogue.data.repository

import com.catalogue.data.mapper.toDomain
import com.catalogue.domain.model.CategoryCatalog
import com.catalogue.domain.model.HomeCatalog
import com.catalogue.domain.model.Product
import com.catalogue.domain.repository.CatalogRepository
import com.catalogue.network.ApiExceptionMapper
import com.catalogue.network.CatalogApiService
import com.catalogue.network.safeApiCall
import javax.inject.Inject

class CatalogRepositoryImpl @Inject constructor(
    private val apiService: CatalogApiService,
    private val exceptionMapper: ApiExceptionMapper,
) : CatalogRepository {

    override suspend fun getHomeCatalog(): Result<HomeCatalog> =
        safeApiCall(exceptionMapper) {
            apiService.getHomeCatalog().toDomain()
        }

    override suspend fun getCategoryCatalog(category: String): Result<CategoryCatalog> =
        safeApiCall(exceptionMapper) {
            apiService.getCategoryCatalog(category).toDomain()
        }

    override suspend fun searchProducts(query: String): Result<List<Product>> =
        safeApiCall(exceptionMapper) {
            apiService.searchProducts(query).products.map { it.toDomain() }
        }

    override suspend fun getProductDetails(productId: Int): Result<Product> =
        safeApiCall(exceptionMapper) {
            apiService.getProductDetails(productId).toDomain()
        }
}
