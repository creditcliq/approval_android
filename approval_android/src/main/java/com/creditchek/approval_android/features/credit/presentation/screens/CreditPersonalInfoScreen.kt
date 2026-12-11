package com.creditchek.approval_android.features.credit.presentation.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditchek.approval_android.core.session.DevelopmentDecoration
import com.creditchek.approval_android.core.shared.components.ApprovalButton
import com.creditchek.approval_android.core.shared.components.ApprovalHeader
import com.creditchek.approval_android.core.shared.components.CardDateField
import com.creditchek.approval_android.core.shared.components.CardDropdownField
import com.creditchek.approval_android.core.shared.components.CardTextField
import com.creditchek.approval_android.core.shared.components.FormFieldCard
import com.creditchek.approval_android.core.shared.components.PoweredByCreditChek
import com.creditchek.approval_android.core.theme.ApprovalCanvas
import com.creditchek.approval_android.core.theme.ApprovalDanger
import com.creditchek.approval_android.core.theme.ApprovalTextPrimary
import com.creditchek.approval_android.features.credit.presentation.CreditCountries
import com.creditchek.approval_android.features.credit.presentation.CreditPersonalInfo

/** Credit step 2 — personal information (web: credit/personalInformation). */
@Composable
internal fun CreditPersonalInfoScreen(
    form: CreditPersonalInfo,
    onFormChange: (CreditPersonalInfo) -> Unit,
    isDevelopment: Boolean,
    onBack: () -> Unit,
    onProceed: () -> Unit
) {
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun update(change: CreditPersonalInfo.() -> CreditPersonalInfo) {
        errorMessage = null
        onFormChange(form.change())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ApprovalCanvas)
    ) {
        ApprovalHeader(title = "Personal Information", isBack = true, onClose = onBack)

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

            Text(
                text = "Fill up your personal informations",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = ApprovalTextPrimary,
                modifier = Modifier.padding(top = if (isDevelopment) 0.dp else 12.dp)
            )

            FormFieldCard(label = "First Name") {
                CardTextField(
                    value = form.firstName,
                    onValueChange = { update { copy(firstName = it) } },
                    hint = "Enter First Name",
                    leadingIcon = Icons.Default.Person,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                )
            }

            FormFieldCard(label = "Last Name") {
                CardTextField(
                    value = form.lastName,
                    onValueChange = { update { copy(lastName = it) } },
                    hint = "Enter Last Name",
                    leadingIcon = Icons.Default.Person,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                )
            }

            FormFieldCard(label = "Date of Birth") {
                CardDateField(
                    value = form.dob,
                    onDateSelected = { update { copy(dob = it) } }
                )
            }

            FormFieldCard(label = "BVN") {
                CardTextField(
                    value = form.bvn,
                    onValueChange = { input ->
                        if (input.length <= 11 && input.all { it.isDigit() }) update { copy(bvn = input) }
                    },
                    hint = "Enter BVN",
                    // Test mode locks the sample BVN, as on web.
                    enabled = !isDevelopment,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            FormFieldCard(label = "Address") {
                CardTextField(
                    value = form.address,
                    onValueChange = { update { copy(address = it) } },
                    hint = "Enter Address",
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                )
            }

            FormFieldCard(label = "Country", isRequired = false) {
                CardDropdownField(
                    value = form.country,
                    options = CreditCountries,
                    hint = "Select country",
                    onSelect = { update { copy(country = it) } }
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

            ApprovalButton(
                text = "Proceed",
                onClick = {
                    val problem = form.validate()
                    if (problem != null) errorMessage = problem else onProceed()
                }
            )

            Spacer(modifier = Modifier.height(4.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            PoweredByCreditChek()
        }
    }
}

@Preview(showBackground = true, heightDp = 1000)
@Composable
private fun CreditPersonalInfoScreenPreview() {
    CreditPersonalInfoScreen(
        form = CreditPersonalInfo(firstName = "Ada", lastName = "Obi"),
        onFormChange = {},
        isDevelopment = false,
        onBack = {},
        onProceed = {}
    )
}
