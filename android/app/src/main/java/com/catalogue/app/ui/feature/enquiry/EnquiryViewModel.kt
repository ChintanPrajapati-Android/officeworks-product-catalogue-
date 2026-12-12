package com.catalogue.app.ui.feature.enquiry

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.catalogue.core.mvi.MviViewModel
import com.catalogue.domain.model.EnquiryRequest
import com.catalogue.domain.usecase.SubmitEnquiryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class EnquiryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val submitEnquiry: SubmitEnquiryUseCase,
) : MviViewModel<EnquiryState, EnquiryIntent, EnquiryEffect>(
    EnquiryState(
        productId = savedStateHandle.get<Int>("productId") ?: 0,
        productTitle = savedStateHandle.get<String>("title").orEmpty(),
    ),
) {

    override fun onIntent(intent: EnquiryIntent) {
        when (intent) {
            is EnquiryIntent.NameChanged ->
                updateState { copy(customerName = intent.value, errorMessage = null) }
            is EnquiryIntent.EmailChanged ->
                updateState { copy(customerEmail = intent.value, errorMessage = null) }
            is EnquiryIntent.PhoneChanged ->
                updateState { copy(customerPhone = intent.value, errorMessage = null) }
            is EnquiryIntent.MessageChanged ->
                updateState { copy(message = intent.value, errorMessage = null) }
            is EnquiryIntent.SubmitClicked -> handleSubmit()
            is EnquiryIntent.BackClicked -> sendEffect(EnquiryEffect.NavigateBack)
            is EnquiryIntent.DoneClicked -> sendEffect(EnquiryEffect.NavigateHome)
        }
    }

    private fun handleSubmit() {
        val state = currentState
        if (state.isSubmitting) return

        viewModelScope.launch {
            updateState { copy(isSubmitting = true, errorMessage = null) }
            val request = EnquiryRequest(
                productId = state.productId,
                customerName = state.customerName,
                customerEmail = state.customerEmail,
                customerPhone = state.customerPhone,
                message = state.message,
            )

            submitEnquiry(request)
                .onSuccess { confirmation ->
                    updateState {
                        copy(
                            isSubmitting = false,
                            confirmation = confirmation,
                            errorMessage = null,
                        )
                    }
                }
                .onFailure { error ->
                    updateState {
                        copy(
                            isSubmitting = false,
                            errorMessage = error.message ?: "Unable to submit enquiry.",
                        )
                    }
                }
        }
    }
}
