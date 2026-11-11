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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import com.creditchek.approval_android.core.shared.components.FormFieldLabel
import com.creditchek.approval_android.core.shared.components.PoweredByCreditChek
import com.creditchek.approval_android.core.shared.components.parseDisplayDate
import com.creditchek.approval_android.core.theme.ApprovalCanvas
import com.creditchek.approval_android.core.theme.ApprovalDanger
import com.creditchek.approval_android.core.theme.ApprovalTextPrimary
import com.creditchek.approval_android.core.theme.ApprovalTextSecondary
import com.creditchek.approval_android.core.theme.LocalApprovalThemeConfig
import com.creditchek.approval_android.features.recova.data.models.RecovaProduct
import com.creditchek.approval_android.features.recova.presentation.RecovaAccountType
import com.creditchek.approval_android.features.recova.presentation.RecovaCollectionMode
import com.creditchek.approval_android.features.recova.presentation.RecovaDebitType
import com.creditchek.approval_android.features.recova.presentation.RecovaFrequency
import com.creditchek.approval_android.features.recova.presentation.RecovaMandateForm

private const val DAY_MILLIS = 24L * 60 * 60 * 1000

/** Recova step 2 — create the mandate (web: recova/createMandate). */
@Composable
internal fun CreateMandateScreen(
    form: RecovaMandateForm,
    onFormChange: (RecovaMandateForm) -> Unit,
    products: List<RecovaProduct>,
    isLoadingProducts: Boolean,
    productsFailed: Boolean,
    isSubmitting: Boolean,
    isDevelopment: Boolean,
    onRetryProducts: () -> Unit,
    onBack: () -> Unit,
    onSubmit: () -> Unit
) {
    val theme = LocalApprovalThemeConfig.current
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun update(change: RecovaMandateForm.() -> RecovaMandateForm) {
        errorMessage = null
        onFormChange(form.change())
    }

    // The picker's days are UTC midnights, so compare against the start of today.
    val todayMillis = remember { System.currentTimeMillis() / DAY_MILLIS * DAY_MILLIS }
    val earliestEndMillis = parseDisplayDate(form.startDate) ?: todayMillis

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
                selectedIndex = 0,
                modifier = Modifier.padding(top = if (isDevelopment) 0.dp else 12.dp)
            )

            Text(
                text = "Fill in the details correctly to create a link for e-mandate",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = ApprovalTextPrimary
            )

            FormFieldCard(label = "Product Name") {
                CardDropdownField(
                    value = form.product?.name.orEmpty(),
                    options = products.mapNotNull { it.name },
                    hint = if (isLoadingProducts) "Loading products…" else "Select Product Name",
                    enabled = !isLoadingProducts && products.isNotEmpty(),
                    onSelect = { name ->
                        update { copy(product = products.firstOrNull { it.name == name }) }
                    }
                )
                if (productsFailed) {
                    Text(
                        text = "We couldn't load the products. Tap to try again.",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = theme.primaryColor,
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .clickable(onClick = onRetryProducts)
                    )
                } else if (!isLoadingProducts && products.isEmpty()) {
                    Text(
                        text = "No products are available yet.",
                        fontSize = 13.sp,
                        color = ApprovalTextSecondary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            FormFieldCard(label = "Account Type") {
                CardDropdownField(
                    value = form.accountType?.label.orEmpty(),
                    options = RecovaAccountType.entries.map { it.label },
                    hint = "Select Account Type",
                    onSelect = { label ->
                        // Business fields reset when the type changes, as on web.
                        update {
                            copy(
                                accountType = RecovaAccountType.fromLabel(label),
                                rcNumber = "",
                                businessName = "",
                                businessPhone = "",
                                businessEmail = ""
                            )
                        }
                    }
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

            if (form.isBusiness) {
                FormFieldCard(label = "RC/BN") {
                    CardTextField(
                        value = form.rcNumber,
                        onValueChange = { update { copy(rcNumber = it) } },
                        hint = "Enter RC/BN",
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters)
                    )
                }

                FormFieldCard(label = "Business Name") {
                    CardTextField(
                        value = form.businessName,
                        onValueChange = { update { copy(businessName = it) } },
                        hint = "Enter Business Name",
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                    )
                }

                FormFieldCard(label = "Business Phone Number") {
                    CardTextField(
                        value = form.businessPhone,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() }) update { copy(businessPhone = input) }
                        },
                        hint = "Enter phone number",
                        leadingContent = {
                            Text(text = "+234", fontSize = 14.sp, color = ApprovalTextSecondary)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )
                }

                FormFieldCard(label = "Business Email") {
                    CardTextField(
                        value = form.businessEmail,
                        onValueChange = { update { copy(businessEmail = it) } },
                        hint = "Enter email address",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )
                }
            }

            FormFieldCard(label = "Frequency") {
                CardDropdownField(
                    value = form.frequency?.label.orEmpty(),
                    options = RecovaFrequency.entries.map { it.label },
                    hint = "Select Frequency",
                    onSelect = { update { copy(frequency = RecovaFrequency.fromLabel(it)) } }
                )
            }

            FormFieldCard(label = "Start Date") {
                CardDateField(
                    value = form.startDate,
                    onDateSelected = { update { copy(startDate = it) } },
                    initialDateMillis = todayMillis,
                    isDateSelectable = { it >= todayMillis }
                )
            }

            FormFieldCard(label = "End Date") {
                CardDateField(
                    value = form.endDate,
                    onDateSelected = { update { copy(endDate = it) } },
                    initialDateMillis = earliestEndMillis,
                    isDateSelectable = { it >= earliestEndMillis }
                )
            }

            FormFieldCard(label = "Total Amount Due for Collection") {
                CardTextField(
                    value = form.amount,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() }) update { copy(amount = input) }
                    },
                    hint = "Enter amount",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            FormFieldCard(label = "Debit Type") {
                CardDropdownField(
                    value = form.debitType?.label.orEmpty(),
                    options = RecovaDebitType.entries.map { it.label },
                    hint = "Select Debit Type",
                    onSelect = { update { copy(debitType = RecovaDebitType.fromLabel(it)) } }
                )
            }

            FormFieldCard(label = "Collection Mode") {
                CardDropdownField(
                    value = form.collectionMode?.label.orEmpty(),
                    options = RecovaCollectionMode.entries.map { it.label },
                    hint = "Select Collection Mode",
                    onSelect = { update { copy(collectionMode = RecovaCollectionMode.fromLabel(it)) } }
                )
            }

            Column {
                FormFieldLabel(label = "Opt in for Balance Enquiry", isRequired = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    listOf("Yes" to true, "No" to false).forEach { (label, value) ->
                        RadioButton(
                            selected = form.balanceEnquiry == value,
                            onClick = { update { copy(balanceEnquiry = value) } },
                            colors = RadioButtonDefaults.colors(selectedColor = theme.primaryColor)
                        )
                        Text(
                            text = label,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ApprovalTextPrimary,
                            modifier = Modifier
                                .clickable { update { copy(balanceEnquiry = value) } }
                                .padding(end = 16.dp)
                        )
                    }
                }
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
                text = "Create Link",
                isLoading = isSubmitting,
                onClick = {
                    val problem = form.validate()
                    if (problem != null) errorMessage = problem else onSubmit()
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

@Preview(showBackground = true, heightDp = 1600)
@Composable
private fun CreateMandateScreenPreview() {
    CreateMandateScreen(
        form = RecovaMandateForm(accountType = RecovaAccountType.BUSINESS),
        onFormChange = {},
        products = listOf(RecovaProduct(id = "1", name = "On-Lending")),
        isLoadingProducts = false,
        productsFailed = false,
        isSubmitting = false,
        isDevelopment = false,
        onRetryProducts = {},
        onBack = {},
        onSubmit = {}
    )
}
