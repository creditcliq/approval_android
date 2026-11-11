package com.creditchek.approval_android.features.recova.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditchek.approval_android.core.session.DevelopmentDecoration
import com.creditchek.approval_android.core.shared.components.ApprovalButton
import com.creditchek.approval_android.core.shared.components.ApprovalHeader
import com.creditchek.approval_android.core.shared.components.PoweredByCreditChek
import com.creditchek.approval_android.core.theme.ApprovalCanvas
import com.creditchek.approval_android.core.theme.ApprovalTextPrimary
import com.creditchek.approval_android.core.theme.ApprovalTextSecondary
import com.creditchek.approval_android.features.recova.data.models.RecovaMandate
import com.creditchek.approval_android.features.recova.presentation.formatNaira

/** Recova step 6 — confirm and authorise (web: recova/confirmation). */
@Composable
internal fun MandateConfirmationScreen(
    businessName: String,
    mandate: RecovaMandate,
    productName: String,
    isAuthorizing: Boolean,
    isDevelopment: Boolean,
    onAuthorize: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ApprovalCanvas)
    ) {
        ApprovalHeader(title = "Mandate Confirmation", isBack = true, onClose = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isDevelopment) {
                DevelopmentDecoration(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .align(Alignment.End)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (isDevelopment) 0.dp else 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Setup Mandate with $businessName for",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = ApprovalTextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = formatNaira(mandate.outstandingBalance, maxFractionDigits = 0),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = ApprovalTextPrimary,
                    textAlign = TextAlign.Center
                )
            }

            MandateSummaryCard(rows = mandateSummaryRows(mandate, productName))

            Text(
                text = "To setup this mandate, you need to authorize creditchek Direct Debit",
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = ApprovalTextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ApprovalButton(text = "Authorize", isLoading = isAuthorizing, onClick = onAuthorize)
            ApprovalButton(
                text = "Go Back",
                isSecondary = true,
                enabled = !isAuthorizing,
                onClick = onBack
            )
            PoweredByCreditChek()
        }
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun MandateConfirmationScreenPreview() {
    MandateConfirmationScreen(
        businessName = "Flintstone",
        mandate = RecovaMandate(outstandingBalance = "500000", totalAmountDue = "500000"),
        productName = "On-Lending",
        isAuthorizing = false,
        isDevelopment = false,
        onAuthorize = {},
        onBack = {}
    )
}
