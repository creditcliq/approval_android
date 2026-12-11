package com.creditchek.approval_android.features.income.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.creditchek.approval_android.core.theme.ApprovalTextSecondary
import com.creditchek.approval_android.features.income.presentation.IncomeOptions
import com.creditchek.approval_android.features.income.presentation.IncomePersonalInfo
import com.creditchek.approval_android.features.income.presentation.SAMPLE_TEST_BVN

/**
 * Income step 2 — personal information (web: income/personalInformation).
 * Fields follow the mobile design; email, country, national ID and the
 * long-form section come from the web form.
 */
@Composable
internal fun IncomePersonalInfoScreen(
    form: IncomePersonalInfo,
    onFormChange: (IncomePersonalInfo) -> Unit,
    isLongForm: Boolean,
    isLoading: Boolean,
    isDevelopment: Boolean,
    onBack: () -> Unit,
    onProceed: () -> Unit
) {
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val editable = !isLoading

    fun update(change: IncomePersonalInfo.() -> IncomePersonalInfo) {
        errorMessage = null
        onFormChange(form.change())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ApprovalCanvas)
    ) {
        ApprovalHeader(
            title = "Personal Information",
            isBack = true,
            onClose = onBack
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
            }

            Text(
                text = "Fill in your personal information",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = ApprovalTextPrimary,
                modifier = Modifier.padding(top = if (isDevelopment) 0.dp else 12.dp)
            )

            TextCard(
                label = "First Name",
                value = form.firstName,
                onValueChange = { update { copy(firstName = it) } },
                hint = "Enter First Name",
                leadingIcon = Icons.Default.Person,
                enabled = editable,
                capitalization = KeyboardCapitalization.Words
            )

            TextCard(
                label = "Last Name",
                value = form.lastName,
                onValueChange = { update { copy(lastName = it) } },
                hint = "Enter Last Name",
                leadingIcon = Icons.Default.Person,
                enabled = editable,
                capitalization = KeyboardCapitalization.Words
            )

            TextCard(
                label = "Email Address",
                value = form.email,
                onValueChange = { update { copy(email = it.trim()) } },
                hint = "Enter Email Address",
                keyboardType = KeyboardType.Email,
                enabled = editable
            )

            FormFieldCard(label = "Phone Number") {
                CardTextField(
                    value = form.phone,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }
                        if (digits.length <= 15) update { copy(phone = digits) }
                    },
                    hint = "Enter Phone Number",
                    enabled = editable,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    leadingContent = if (form.isNigeria) {
                        @Composable { DialCodePrefix() }
                    } else null
                )
            }

            FormFieldCard(label = "Date of Birth") {
                CardDateField(
                    value = form.dob,
                    onDateSelected = { update { copy(dob = it) } },
                    enabled = editable
                )
            }

            DropdownCard(
                label = "Gender",
                value = form.gender,
                options = IncomeOptions.genders,
                hint = "Select Gender",
                enabled = editable,
                onSelect = { update { copy(gender = it) } }
            )

            DropdownCard(
                label = "Country",
                value = IncomeOptions.countries[form.country].orEmpty(),
                options = IncomeOptions.countries.values.toList(),
                hint = "Select Country",
                enabled = editable,
                onSelect = { label ->
                    val code = IncomeOptions.countries.entries.first { it.value == label }.key
                    if (code != form.country) {
                        // Same as web: changing country clears the ID numbers.
                        update {
                            copy(
                                country = code,
                                bvn = if (code == "NG" && isDevelopment) SAMPLE_TEST_BVN else "",
                                nationalId = ""
                            )
                        }
                    }
                }
            )

            if (form.isNigeria) {
                TextCard(
                    label = "BVN",
                    value = form.bvn,
                    onValueChange = { input ->
                        if (input.length <= 11 && input.all { it.isDigit() }) update { copy(bvn = input) }
                    },
                    hint = "Enter BVN",
                    keyboardType = KeyboardType.Number,
                    // Test mode locks the sample BVN, as on web.
                    enabled = editable && !isDevelopment
                )
            }

            if (form.isKenya) {
                TextCard(
                    label = "National ID",
                    value = form.nationalId,
                    onValueChange = { update { copy(nationalId = it.trim()) } },
                    hint = "Enter National ID",
                    keyboardType = KeyboardType.Number,
                    enabled = editable
                )
            }

            TextCard(
                label = "Residential Address",
                value = form.residentialAddress,
                onValueChange = { update { copy(residentialAddress = it) } },
                hint = "Enter Address",
                enabled = editable,
                capitalization = KeyboardCapitalization.Words
            )

            DropdownCard(
                label = "Marital Status",
                value = form.maritalStatus,
                options = IncomeOptions.maritalStatuses,
                hint = "Select Status",
                enabled = editable,
                onSelect = { update { copy(maritalStatus = it) } }
            )

            DropdownCard(
                label = "Educational Qualification",
                value = form.educationalQualification,
                options = IncomeOptions.qualifications,
                hint = "Select Qualification",
                enabled = editable,
                onSelect = { update { copy(educationalQualification = it) } }
            )

            DropdownCard(
                label = "Dependents",
                value = form.dependents,
                options = IncomeOptions.dependents,
                hint = "Select Dependents",
                enabled = editable,
                onSelect = { update { copy(dependents = it) } }
            )

            DropdownCard(
                label = "Home Ownership",
                value = form.homeOwnership,
                options = IncomeOptions.homeOwnership,
                hint = "Select Ownership",
                enabled = editable,
                onSelect = { update { copy(homeOwnership = it) } }
            )

            DropdownCard(
                label = "How long have you lived there?",
                value = form.residenceDuration,
                options = IncomeOptions.residenceDurations,
                hint = "Select Duration",
                enabled = editable,
                onSelect = { update { copy(residenceDuration = it) } }
            )

            DropdownCard(
                label = "Age in Employment",
                value = form.ageInEmployment,
                options = IncomeOptions.employmentDurations,
                hint = "Select Age in Employment",
                enabled = editable,
                onSelect = { update { copy(ageInEmployment = it) } }
            )

            TextCard(
                label = "Business Location",
                value = form.businessLocation,
                onValueChange = { update { copy(businessLocation = it) } },
                hint = "Enter Location",
                enabled = editable,
                capitalization = KeyboardCapitalization.Words
            )

            DropdownCard(
                label = "Business Registration Type",
                value = form.businessRegistrationType,
                options = IncomeOptions.registrationTypes,
                hint = "Select Type",
                enabled = editable,
                onSelect = { update { copy(businessRegistrationType = it) } }
            )

            TextCard(
                label = "Net Income",
                value = form.netIncome,
                onValueChange = { input ->
                    if (input.all { it.isDigit() }) update { copy(netIncome = input) }
                },
                hint = "Enter Income",
                keyboardType = KeyboardType.Number,
                enabled = editable
            )

            // ── Long form (widget configuration incomeForm = "long") ──
            if (isLongForm) {
                SectionTitle("Employment & Loan Details")

                DropdownCard(
                    label = "Occupation",
                    value = form.occupation,
                    options = IncomeOptions.occupations,
                    hint = "Select Occupation",
                    enabled = editable,
                    onSelect = { update { copy(occupation = it) } }
                )

                TextCard(
                    label = "Employer Name",
                    value = form.employerName,
                    onValueChange = { update { copy(employerName = it) } },
                    hint = "Enter Employer Name",
                    enabled = editable,
                    capitalization = KeyboardCapitalization.Words
                )

                TextCard(
                    label = "Employer Address",
                    value = form.employerAddress,
                    onValueChange = { update { copy(employerAddress = it) } },
                    hint = "Enter Employer Address",
                    enabled = editable,
                    capitalization = KeyboardCapitalization.Words
                )

                TextCard(
                    label = "Loan Amount",
                    value = form.loanAmount,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() }) update { copy(loanAmount = input) }
                    },
                    hint = "Enter Loan Amount",
                    keyboardType = KeyboardType.Number,
                    enabled = editable
                )

                DropdownCard(
                    label = "Loan Tenure",
                    value = form.loanTenure,
                    options = IncomeOptions.loanTenures,
                    hint = "Select Tenure",
                    enabled = editable,
                    onSelect = { update { copy(loanTenure = it) } }
                )

                SectionTitle("Guarantor Details")

                TextCard(
                    label = "Guarantor Name",
                    value = form.guarantorName,
                    onValueChange = { update { copy(guarantorName = it) } },
                    hint = "Enter Guarantor Name",
                    enabled = editable,
                    capitalization = KeyboardCapitalization.Words
                )

                TextCard(
                    label = "Guarantor Email",
                    value = form.guarantorEmail,
                    onValueChange = { update { copy(guarantorEmail = it.trim()) } },
                    hint = "Enter Guarantor Email",
                    keyboardType = KeyboardType.Email,
                    enabled = editable
                )

                TextCard(
                    label = "Guarantor Phone Number",
                    value = form.guarantorPhoneNumber,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() || it == '+' }) update { copy(guarantorPhoneNumber = input) }
                    },
                    hint = "Enter Phone Number",
                    keyboardType = KeyboardType.Phone,
                    enabled = editable
                )

                TextCard(
                    label = "Guarantor Address",
                    value = form.guarantorAddress,
                    onValueChange = { update { copy(guarantorAddress = it) } },
                    hint = "Enter Guarantor Address",
                    enabled = editable,
                    capitalization = KeyboardCapitalization.Words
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
                isLoading = isLoading,
                onClick = {
                    val problem = form.validate(isLongForm)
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

@Composable
private fun TextCard(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    enabled: Boolean,
    leadingIcon: ImageVector? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    isRequired: Boolean = true
) {
    FormFieldCard(label = label, isRequired = isRequired) {
        CardTextField(
            value = value,
            onValueChange = onValueChange,
            hint = hint,
            leadingIcon = leadingIcon,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                capitalization = capitalization
            )
        )
    }
}

@Composable
private fun DropdownCard(
    label: String,
    value: String,
    options: List<String>,
    hint: String,
    enabled: Boolean,
    onSelect: (String) -> Unit
) {
    FormFieldCard(label = label) {
        CardDropdownField(
            value = value,
            options = options,
            hint = hint,
            enabled = enabled,
            onSelect = onSelect
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = ApprovalTextPrimary,
        modifier = Modifier.padding(top = 8.dp)
    )
}

/** Nigerian flag + "+234", shown before the phone number. */
@Composable
private fun DialCodePrefix() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = 12.dp, end = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .width(18.dp)
                .height(12.dp)
                .clip(RoundedCornerShape(2.dp))
        ) {
            val green = Color(0xFF008751)
            Box(Modifier.weight(1f).fillMaxHeight().background(green))
            Box(Modifier.weight(1f).fillMaxHeight().background(Color.White))
            Box(Modifier.weight(1f).fillMaxHeight().background(green))
        }
        Spacer(modifier = Modifier.size(6.dp))
        Text(text = "+234", fontSize = 14.sp, color = ApprovalTextSecondary)
    }
}

@Preview(showBackground = true, heightDp = 1800)
@Composable
private fun IncomePersonalInfoScreenPreview() {
    IncomePersonalInfoScreen(
        form = IncomePersonalInfo(firstName = "Ada", lastName = "Obi"),
        onFormChange = {},
        isLongForm = true,
        isLoading = false,
        isDevelopment = false,
        onBack = {},
        onProceed = {}
    )
}
