package com.catalogue.domain.repository

import com.catalogue.domain.model.EnquiryConfirmation
import com.catalogue.domain.model.EnquiryRequest

interface EnquiryRepository {
    suspend fun submitEnquiry(request: EnquiryRequest): Result<EnquiryConfirmation>
}
