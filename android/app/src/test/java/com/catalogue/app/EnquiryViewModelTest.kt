package com.catalogue.app

import androidx.lifecycle.SavedStateHandle
import com.catalogue.app.ui.feature.enquiry.EnquiryIntent
import com.catalogue.app.ui.feature.enquiry.EnquiryViewModel
import com.catalogue.domain.usecase.SubmitEnquiryUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class EnquiryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `rejects invalid email before calling repository`() = runTest {
        val repo = FakeEnquiryRepository()
        val viewModel = EnquiryViewModel(
            savedStateHandle = SavedStateHandle(mapOf("productId" to 1, "title" to "Mouse")),
            submitEnquiry = SubmitEnquiryUseCase(repo),
        )

        viewModel.onIntent(EnquiryIntent.NameChanged("Chintan"))
        viewModel.onIntent(EnquiryIntent.EmailChanged("invalid-email"))
        viewModel.onIntent(EnquiryIntent.MessageChanged("Interested in 10 units"))
        viewModel.onIntent(EnquiryIntent.SubmitClicked)

        assertEquals("Please enter a valid email address.", viewModel.state.value.errorMessage)
        assertEquals(0, repo.submitted.size)
    }

    @Test
    fun `valid submission dispatches enquiry and sets Thank you confirmation`() = runTest {
        val repo = FakeEnquiryRepository()
        val viewModel = EnquiryViewModel(
            savedStateHandle = SavedStateHandle(mapOf("productId" to 1, "title" to "Mouse")),
            submitEnquiry = SubmitEnquiryUseCase(repo),
        )

        viewModel.onIntent(EnquiryIntent.NameChanged("Chintan Prajapati"))
        viewModel.onIntent(EnquiryIntent.EmailChanged("chintan@example.com"))
        viewModel.onIntent(EnquiryIntent.PhoneChanged("0400000000"))
        viewModel.onIntent(EnquiryIntent.MessageChanged("Can you confirm delivery timeline?"))
        viewModel.onIntent(EnquiryIntent.SubmitClicked)

        val state = viewModel.state.value
        assertNull(state.errorMessage)
        assertNotNull(state.confirmation)
        assertEquals("Thank you for your enquiry.", state.confirmation?.message)
        assertEquals(1, repo.submitted.size)
    }
}
