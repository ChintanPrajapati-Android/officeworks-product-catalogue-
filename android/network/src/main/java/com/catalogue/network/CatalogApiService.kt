package com.catalogue.network

import com.catalogue.network.dto.CategoryCatalogDto
import com.catalogue.network.dto.EnquiryConfirmationDto
import com.catalogue.network.dto.HomeCatalogDto
import com.catalogue.network.dto.ProductDto
import com.catalogue.network.dto.SearchResponseDto
import com.catalogue.network.dto.SubmitEnquiryRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CatalogApiService {
    @GET("api/catalog/home")
    suspend fun getHomeCatalog(): HomeCatalogDto

    @GET("api/catalog/categories/{category}")
    suspend fun getCategoryCatalog(@Path("category") category: String): CategoryCatalogDto

    @GET("api/catalog/search")
    suspend fun searchProducts(@Query("q") query: String): SearchResponseDto

    @GET("api/catalog/products/{id}")
    suspend fun getProductDetails(@Path("id") id: Int): ProductDto

    @POST("api/enquiries")
    suspend fun submitEnquiry(@Body body: SubmitEnquiryRequestDto): EnquiryConfirmationDto
}
