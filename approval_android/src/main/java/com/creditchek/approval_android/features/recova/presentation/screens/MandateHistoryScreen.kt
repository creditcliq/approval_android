package com.creditchek.approval_android.features.recova.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditchek.approval_android.core.session.DevelopmentDecoration
import com.creditchek.approval_android.core.shared.components.ApprovalButton
import com.creditchek.approval_android.core.shared.components.ApprovalHeader
import com.creditchek.approval_android.core.shared.components.FormCardShape
import com.creditchek.approval_android.core.shared.components.PoweredByCreditChek
import com.creditchek.approval_android.core.theme.ApprovalCanvas
import com.creditchek.approval_android.core.theme.ApprovalTextPrimary
import com.creditchek.approval_android.core.theme.ApprovalTextSecondary
import com.creditchek.approval_android.features.recova.data.models.MandateRepayment
import com.creditchek.approval_android.features.recova.data.models.RecovaMandate
import com.creditchek.approval_android.features.recova.presentation.formatNaira
import com.creditchek.approval_android.features.recova.presentation.mandateDate

/** Recova step 3 — mandate summary and repayment schedule (web: recova/mandateHistory). */
@Composable
internal fun MandateHistoryScreen(
    mandate: RecovaMandate,
    productName: String,
    repayments: List<MandateRepayment>,
    isDevelopment: Boolean,
    onAuthorize: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ApprovalCanvas)
    ) {
        ApprovalHeader(title = "Mandate", isBack = true, onClose = onBack)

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

            MandateTabs(
                selectedIndex = 1,
                modifier = Modifier.padding(top = if (isDevelopment) 0.dp else 12.dp)
            )

            Text(
                text = "Summary of your repayment details for reference purpose",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = ApprovalTextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            MandateSummaryCard(rows = mandateSummaryRows(mandate, productName))

            // Shown only when the schedule loads, as on web.
            if (repayments.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, FormCardShape)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Mandate Breakdown",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = ApprovalTextPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    RepaymentRow(left = "Due Date", right = "Amount")
                    repayments.forEach { item ->
                        RepaymentRow(
                            left = mandateDate(item.dueDate).replace('/', '-'),
                            right = formatNaira(item.totalAmount)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ApprovalButton(text = "Authorize", onClick = onAuthorize)
            ApprovalButton(text = "Go Back", isSecondary = true, onClick = onBack)
            PoweredByCreditChek()
        }
    }
}

@Composable
private fun RepaymentRow(left: String, right: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = left, fontSize = 13.sp, color = ApprovalTextSecondary)
        Text(text = right, fontSize = 13.sp, color = ApprovalTextSecondary)
    }
}

@Preview(showBackground = true, heightDp = 1000)
@Composable
private fun MandateHistoryScreenPreview() {
    MandateHistoryScreen(
        mandate = RecovaMandate(
            bvn = "12345678901",
            totalAmountDue = "150000",
            outstandingBalance = "150000",
            startDate = "2026-11-01",
            endDate = "2027-04-30",
            collectionMode = "auto",
            mandateType = "variable",
            debitType = "recurring"
        ),
        productName = "On-Lending",
        repayments = listOf(MandateRepayment("2026-12-01", "25000")),
        isDevelopment = false,
        onAuthorize = {},
        onBack = {}
    )
}
