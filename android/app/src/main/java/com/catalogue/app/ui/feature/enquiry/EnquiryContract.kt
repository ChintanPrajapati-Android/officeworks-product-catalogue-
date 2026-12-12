package com.catalogue.app.ui.feature.enquiry

import com.catalogue.domain.model.EnquiryConfirmation

data class EnquiryState(
    val productId: Int = 0,
    val productTitle: String = "",
    val customerName: String = "",
    val customerEmail: String = "",
    val customerPhone: String = "",
    val message: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val confirmation: EnquiryConfirmation? = null,
)

sealed interface EnquiryIntent {
    data class NameChanged(val value: String) : EnquiryIntent
    data class EmailChanged(val value: String) : EnquiryIntent
    data class PhoneChanged(val value: String) : EnquiryIntent
    data class MessageChanged(val value: String) : EnquiryIntent
    data object SubmitClicked : EnquiryIntent
    data object BackClicked : EnquiryIntent
    data object DoneClicked : EnquiryIntent
}

sealed interface EnquiryEffect {
    data object NavigateBack : EnquiryEffect
    data object NavigateHome : EnquiryEffect
}
