package com.catalogue.app.ui.feature.enquiry

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.catalogue.designsystem.components.ClarityBadge
import com.catalogue.designsystem.components.ClaritySuccessBanner
import com.catalogue.designsystem.tokens.ClarityColors
import com.catalogue.designsystem.tokens.ClarityRadius
import com.catalogue.designsystem.tokens.ClaritySpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnquiryRoute(
    onNavigateBack: () -> Unit,
    onNavigateHome: () -> Unit,
    viewModel: EnquiryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is EnquiryEffect.NavigateBack -> onNavigateBack()
                is EnquiryEffect.NavigateHome -> onNavigateHome()
            }
        }
    }

    Scaffold(
        containerColor = ClarityColors.CanvasBackground,
        topBar = {
            TopAppBar(
                title = { Text("Product Enquiry") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.onIntent(EnquiryIntent.BackClicked) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ClarityColors.HeaderSlate,
                    titleContentColor = ClarityColors.TextOnDark,
                    navigationIconContentColor = ClarityColors.TextOnDark,
                ),
            )
        },
    ) { padding ->
        EnquiryScreen(
            state = state,
            onIntent = viewModel::onIntent,
            modifier = Modifier.padding(padding),
        )
    }
}

@Composable
fun EnquiryScreen(
    state: EnquiryState,
    onIntent: (EnquiryIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val confirmation = state.confirmation
    if (confirmation != null) {
        ClaritySuccessBanner(
            title = "Thank you!",
            message = confirmation.message,
            reference = confirmation.enquiryId,
            onDone = { onIntent(EnquiryIntent.DoneClicked) },
            modifier = modifier,
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ClarityColors.CanvasBackground)
            .verticalScroll(rememberScrollState())
            .padding(ClaritySpacing.md),
        verticalArrangement = Arrangement.spacedBy(ClaritySpacing.sm),
    ) {
        if (state.productTitle.isNotBlank()) {
            Surface(
                color = ClarityColors.SurfaceWhite,
                shape = RoundedCornerShape(ClarityRadius.md),
                border = BorderStroke(1.dp, ClarityColors.BorderHairline),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(ClaritySpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(ClaritySpacing.xxs),
                ) {
                    ClarityBadge(
                        text = "PRODUCT #${state.productId}",
                        containerColor = ClarityColors.ActionBlueSubtle,
                        contentColor = ClarityColors.HeaderSlate,
                    )
                    Text(
                        text = state.productTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = ClarityColors.TextPrimary,
                    )
                }
            }
        }

        Surface(
            color = ClarityColors.SurfaceWhite,
            shape = RoundedCornerShape(ClarityRadius.md),
            border = BorderStroke(1.dp, ClarityColors.BorderHairline),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(ClaritySpacing.md),
                verticalArrangement = Arrangement.spacedBy(ClaritySpacing.sm),
            ) {
                Text(
                    text = "Contact Details",
                    style = MaterialTheme.typography.titleLarge,
                    color = ClarityColors.HeaderSlate,
                )

                OutlinedTextField(
                    value = state.customerName,
                    onValueChange = { onIntent(EnquiryIntent.NameChanged(it)) },
                    label = { Text("Full Name *") },
                    singleLine = true,
                    enabled = !state.isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = state.customerEmail,
                    onValueChange = { onIntent(EnquiryIntent.EmailChanged(it)) },
                    label = { Text("Email Address *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    enabled = !state.isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = state.customerPhone,
                    onValueChange = { onIntent(EnquiryIntent.PhoneChanged(it)) },
                    label = { Text("Phone (Optional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    enabled = !state.isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = state.message,
                    onValueChange = { onIntent(EnquiryIntent.MessageChanged(it)) },
                    label = { Text("Enquiry Message *") },
                    minLines = 4,
                    maxLines = 6,
                    enabled = !state.isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (state.errorMessage != null) {
                    Surface(
                        color = ClarityColors.DangerRedSubtle,
                        shape = RoundedCornerShape(ClarityRadius.sm),
                    ) {
                        Text(
                            text = state.errorMessage,
                            color = ClarityColors.DangerRed,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(ClaritySpacing.xs),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(ClaritySpacing.xxs))

                Button(
                    onClick = { onIntent(EnquiryIntent.SubmitClicked) },
                    enabled = !state.isSubmitting,
                    shape = RoundedCornerShape(ClarityRadius.md),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ClarityColors.ActionBlue,
                        contentColor = ClarityColors.TextOnDark,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                ) {
                    if (state.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = ClarityColors.TextOnDark,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text("Submit Enquiry")
                    }
                }
            }
        }
    }
}
