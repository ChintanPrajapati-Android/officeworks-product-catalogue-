package com.catalogue.data.repository

import com.catalogue.data.mapper.toDomain
import com.catalogue.data.mapper.toDto
import com.catalogue.domain.model.EnquiryConfirmation
import com.catalogue.domain.model.EnquiryRequest
import com.catalogue.domain.repository.EnquiryRepository
import com.catalogue.network.ApiExceptionMapper
import com.catalogue.network.CatalogApiService
import com.catalogue.network.safeApiCall
import javax.inject.Inject

class EnquiryRepositoryImpl @Inject constructor(
    private val apiService: CatalogApiService,
    private val exceptionMapper: ApiExceptionMapper,
) : EnquiryRepository {

    override suspend fun submitEnquiry(request: EnquiryRequest): Result<EnquiryConfirmation> =
        safeApiCall(exceptionMapper) {
            apiService.submitEnquiry(request.toDto()).toDomain()
        }
}
