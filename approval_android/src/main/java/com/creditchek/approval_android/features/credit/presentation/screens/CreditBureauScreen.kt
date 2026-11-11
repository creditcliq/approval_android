package com.creditchek.approval_android.features.credit.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.creditchek.approval_android.core.shared.components.ApprovalProcessingOverlay
import com.creditchek.approval_android.core.shared.components.CardDropdownField
import com.creditchek.approval_android.core.shared.components.FormFieldCard
import com.creditchek.approval_android.core.shared.components.PoweredByCreditChek
import com.creditchek.approval_android.core.theme.ApprovalCanvas
import com.creditchek.approval_android.core.theme.ApprovalDanger
import com.creditchek.approval_android.features.credit.presentation.CreditBureau
import com.creditchek.approval_android.features.credit.presentation.CreditBureauSelection
import com.creditchek.approval_android.features.credit.presentation.CreditCountries
import com.creditchek.approval_android.features.credit.presentation.CreditReportType

/** Credit step 3 — choose bureau and report type (web: credit/chooseBureau). */
@Composable
internal fun CreditBureauScreen(
    selection: CreditBureauSelection,
    onSelectionChange: (CreditBureauSelection) -> Unit,
    isLoading: Boolean,
    isDevelopment: Boolean,
    onBack: () -> Unit,
    onProceed: () -> Unit
) {
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val editable = !isLoading

    fun update(change: CreditBureauSelection.() -> CreditBureauSelection) {
        errorMessage = null
        onSelectionChange(selection.change())
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ApprovalCanvas)
        ) {
            ApprovalHeader(
                title = "Credit Bureaus",
                isBack = true,
                onClose = { if (!isLoading) onBack() }
            )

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
                } else {
                    Spacer(modifier = Modifier.height(4.dp))
                }

                FormFieldCard(label = "Select from the list of Countries") {
                    CardDropdownField(
                        value = selection.country,
                        options = CreditCountries,
                        hint = "Select country",
                        enabled = editable,
                        onSelect = { update { copy(country = it) } }
                    )
                }

                FormFieldCard(label = "Select from the list of credit bureau") {
                    CardDropdownField(
                        value = selection.bureau?.label.orEmpty(),
                        options = CreditBureau.entries.map { it.label },
                        hint = "Select Credit bureau",
                        enabled = editable,
                        onSelect = { label ->
                            val bureau = CreditBureau.fromLabel(label)
                            // Same as web: changing bureau clears the report type.
                            // Premium / Advanced only offer a full report, so pick it.
                            update {
                                copy(
                                    bureau = bureau,
                                    reportType = bureau?.reportTypes?.singleOrNull()
                                )
                            }
                        }
                    )
                }

                FormFieldCard(label = "Choose the Type of Report") {
                    CardDropdownField(
                        value = selection.reportType?.label.orEmpty(),
                        options = (selection.bureau?.reportTypes ?: CreditReportType.entries).map { it.label },
                        hint = "Select Report Type",
                        enabled = editable && selection.bureau != null,
                        onSelect = { label -> update { copy(reportType = CreditReportType.fromLabel(label)) } }
                    )
                }

                errorMessage?.let {
                    Text(
                        text = it,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ApprovalDanger,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                ApprovalButton(
                    text = "Proceed",
                    isLoading = isLoading,
                    onClick = {
                        val problem = selection.validate()
                        if (problem != null) errorMessage = problem else onProceed()
                    }
                )
                Spacer(modifier = Modifier.height(20.dp))
                PoweredByCreditChek()
            }
        }

        if (isLoading) {
            ApprovalProcessingOverlay(message = "Please wait while we pull your credit report")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CreditBureauScreenPreview() {
    CreditBureauScreen(
        selection = CreditBureauSelection(bureau = CreditBureau.CRC, reportType = CreditReportType.SUMMARY),
        onSelectionChange = {},
        isLoading = false,
        isDevelopment = false,
        onBack = {},
        onProceed = {}
    )
}
