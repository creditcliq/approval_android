package com.creditchek.approval_android.features.recova.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditchek.approval_android.core.session.DevelopmentDecoration
import com.creditchek.approval_android.core.shared.components.CardDropdownField
import com.creditchek.approval_android.core.shared.components.CardTextField
import com.creditchek.approval_android.core.shared.components.FormFieldCard
import com.creditchek.approval_android.core.theme.LocalApprovalThemeConfig
import com.creditchek.approval_android.features.recova.data.models.RecovaBank
import com.creditchek.approval_android.features.recova.presentation.RecovaBankForm

/** Recova step 5 — account to debit (web: recova/addBank). The form sits on the brand colour. */
@Composable
internal fun AddBankScreen(
    form: RecovaBankForm,
    onFormChange: (RecovaBankForm) -> Unit,
    banks: List<RecovaBank>,
    isLoadingBanks: Boolean,
    banksFailed: Boolean,
    paymentType: String,
    isDevelopment: Boolean,
    onRetryBanks: () -> Unit,
    onBack: () -> Unit,
    onProceed: () -> Unit
) {
    val theme = LocalApprovalThemeConfig.current
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun update(change: RecovaBankForm.() -> RecovaBankForm) {
        errorMessage = null
        onFormChange(form.change())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.primaryColor)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier
                    .size(24.dp)
                    .clickable(onClick = onBack)
            )
            Text(
                text = "Micro Deposit",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.size(24.dp))
        }

        if (isDevelopment) {
            DevelopmentDecoration(modifier = Modifier.align(Alignment.End))
        }

        Text(
            text = "Enter your Bank Account Details correctly to enable Direct Debit",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )

        FormFieldCard(label = "Account Number", labelColor = Color.White) {
            CardTextField(
                value = form.accountNumber,
                onValueChange = { input ->
                    if (input.length <= 10 && input.all { it.isDigit() }) update { copy(accountNumber = input) }
                },
                hint = "Enter Account Number",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        }

        FormFieldCard(label = "Banks", labelColor = Color.White) {
            CardDropdownField(
                value = form.bank?.name.orEmpty(),
                options = banks.mapNotNull { it.name },
                hint = if (isLoadingBanks) "Loading banks…" else "Select Bank",
                enabled = !isLoadingBanks && banks.isNotEmpty(),
                onSelect = { name ->
                    update { copy(bank = banks.firstOrNull { it.name == name }) }
                }
            )
            if (banksFailed) {
                Text(
                    text = "We couldn't load the banks. Tap to try again.",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = theme.primaryColor,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .clickable(onClick = onRetryBanks)
                )
            }
        }

        FormFieldCard(label = "Account Name", labelColor = Color.White) {
            CardTextField(
                value = form.accountName,
                onValueChange = { update { copy(accountName = it) } },
                hint = "Account Name",
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
            )
        }

        FormFieldCard(label = "Payment Type", labelColor = Color.White) {
            CardTextField(
                value = paymentType,
                onValueChange = {},
                hint = "",
                readOnly = true
            )
        }

        FormFieldCard(label = "Email Address", labelColor = Color.White) {
            CardTextField(
                value = form.email,
                onValueChange = { update { copy(email = it) } },
                hint = "Enter email address",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
        }

        FormFieldCard(label = "Residential Address", labelColor = Color.White) {
            CardTextField(
                value = form.address,
                onValueChange = { update { copy(address = it) } },
                hint = "Enter Residential Address",
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
            )
        }

        errorMessage?.let {
            Text(
                text = it,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            RecovaBrandButton(
                text = "Proceed",
                outlined = true,
                onClick = {
                    val problem = form.validate()
                    if (problem != null) errorMessage = problem else onProceed()
                }
            )
            RecovaBrandButton(text = "Go Back", onClick = onBack)
        }
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun AddBankScreenPreview() {
    AddBankScreen(
        form = RecovaBankForm(),
        onFormChange = {},
        banks = listOf(RecovaBank(name = "Access Bank", code = "044")),
        isLoadingBanks = false,
        banksFailed = false,
        paymentType = "Primary",
        isDevelopment = false,
        onRetryBanks = {},
        onBack = {},
        onProceed = {}
    )
}
