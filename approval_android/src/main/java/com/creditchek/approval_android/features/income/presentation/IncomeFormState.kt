package com.creditchek.approval_android.features.income.presentation

import android.net.Uri
import android.util.Patterns
import com.creditchek.approval_android.core.session.AUserData
import com.creditchek.approval_android.core.shared.components.isoToDisplayDate
import com.creditchek.approval_android.features.income.data.models.Bank
import com.creditchek.approval_android.features.income.data.models.BorrowerSubmitRequest

internal const val SAMPLE_TEST_BVN = "12345678901"

// ==========================================
// Dropdown options
// From the mobile design, plus the web form's options where the design has none.
// ==========================================
internal object IncomeOptions {
    /** Country codes sent to the API → labels shown (web: income/personalInformation). */
    val countries = linkedMapOf(
        "NG" to "Nigeria",
        "KE" to "Kenya",
        "US" to "United States",
        "CA" to "Canada"
    )

    val genders = listOf("Male", "Female")
    // API-allowed values (MOBILE_API doc §3.1).
    val maritalStatuses = listOf("Single", "Married", "Divorced")
    // NOTE(review): qualifications, dependents, residenceDurations, employmentDurations and
    // registrationTypes come from the mobile design only. The web form has none of these fields,
    // and they are not sent to the API (see toRequest()). Remove them if you want the web form exactly.
    val qualifications = listOf("Uneducated", "Undergraduate", "Graduate", "Post-Graduate")
    val dependents = listOf("0", "1", "2", "3", "4", "5 and above")
    /**
     * Sent as residenceType; must be one of the API's values (MOBILE_API doc §3.1).
     * NOTE(review): same values as web; web lists them as Temporary Residence, Family owned,
     * Rented, Personally owned, Employer Provided.
     */
    val homeOwnership = listOf(
        "Rented",
        "Personally owned",
        "Family owned",
        "Employer Provided",
        "Temporary Residence"
    )

    /** The design has no options for "How long have you lived there?"; this reuses the employment ranges. */
    val residenceDurations = listOf("Less than 1 year", "1-2 years", "3-5 years", "5 years and above")
    val employmentDurations = listOf("Less than 1 year", "1-2 years", "3-5 years", "5 years and above")

    val registrationTypes = listOf(
        "Sole Proprietorship",
        "SME",
        "Private Limited Company",
        "Co-operative",
        "Public Limited Company",
        "Limited Liability Company",
        "Non-profit",
        "Joint Ventures",
        "Limited Liability Partnership (LLP)"
    )

    // Long form only (web)
    val occupations = listOf("Employed", "Business", "Artisan")
    val loanTenures = listOf("1 month", "3 months", "6 months", "9 months", "12 months")
}

// ==========================================
// Personal information form
// ==========================================
internal data class IncomePersonalInfo(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phone: String = "",
    val dob: String = "", // dd/MM/yyyy
    val gender: String = "",
    val country: String = "NG",
    val bvn: String = "",
    val nationalId: String = "",
    val residentialAddress: String = "",
    val maritalStatus: String = "",
    // ── Mobile design only: not on the web form and not sent (see toRequest()) ──
    val educationalQualification: String = "",
    val dependents: String = "",
    val homeOwnership: String = "",
    val residenceDuration: String = "",
    val ageInEmployment: String = "",
    val businessLocation: String = "",
    val businessRegistrationType: String = "",
    val netIncome: String = "",
    // Long form (widget configuration incomeForm = "long").
    // NOTE(review): web has these fields but hard-codes `hidelongform = true`, so it never shows
    // them and never sends them. Here they're shown for the long form but still not sent.
    val occupation: String = "",
    val employerName: String = "",
    val employerAddress: String = "",
    val loanAmount: String = "",
    val loanTenure: String = "",
    val guarantorName: String = "",
    val guarantorEmail: String = "",
    val guarantorPhoneNumber: String = "",
    val guarantorAddress: String = ""
) {
    val isNigeria: Boolean get() = country == "NG"
    val isKenya: Boolean get() = country == "KE"

    /** Returns the first problem to show, or null when the form can be submitted. */
    fun validate(isLongForm: Boolean): String? {
        val required = mutableListOf(
            "First name" to firstName,
            "Last name" to lastName,
            "Email address" to email,
            "Phone number" to phone,
            "Date of birth" to dob,
            "Gender" to gender,
            "Country" to country,
            "Residential address" to residentialAddress,
            "Marital status" to maritalStatus,
            "Educational qualification" to educationalQualification,
            "Dependents" to dependents,
            "Home ownership" to homeOwnership,
            "How long you have lived there" to residenceDuration,
            "Age in employment" to ageInEmployment,
            "Business location" to businessLocation,
            "Business registration type" to businessRegistrationType,
            "Net income" to netIncome
        )
        if (isLongForm) {
            required += listOf(
                "Occupation" to occupation,
                "Employer name" to employerName,
                "Employer address" to employerAddress,
                "Loan amount" to loanAmount,
                "Loan tenure" to loanTenure,
                "Guarantor name" to guarantorName,
                "Guarantor email" to guarantorEmail,
                "Guarantor phone number" to guarantorPhoneNumber,
                "Guarantor address" to guarantorAddress
            )
        }
        required.firstOrNull { it.second.isBlank() }?.let { return "${it.first} is required" }

        if (!email.trim().isValidEmail()) return "Enter a valid email address"
        if (phone.count { it.isDigit() } < 7) return "Enter a valid phone number"
        if (isNigeria && bvn.length != 11) return "BVN must be exactly 11 digits"
        if (isKenya && nationalId.isBlank()) return "National ID is required"
        if (isLongForm && !guarantorEmail.trim().isValidEmail()) return "Enter a valid guarantor email address"
        return null
    }

    fun toRequest(): BorrowerSubmitRequest = BorrowerSubmitRequest(
        fullName = "${firstName.trim()} ${lastName.trim()}",
        email = email.trim(),
        // As typed (digits only). The +234 is a label, not part of the value (MOBILE_API doc §3.1).
        phoneNumber = phone.trim(),
        dateOfBirth = dob.trim(),
        gender = gender,
        country = country,
        bvn = bvn.trim().takeIf { isNigeria && it.isNotEmpty() },
        nationalId = nationalId.trim().takeIf { isKenya && it.isNotEmpty() },
        residentialAddress = residentialAddress.trim(),
        residenceType = homeOwnership,
        maritalStatus = maritalStatus
    )

    companion object {
        fun fromPrefill(userData: AUserData?, isDevelopment: Boolean): IncomePersonalInfo =
            IncomePersonalInfo(
                firstName = userData?.firstName.orEmpty(),
                lastName = userData?.lastName.orEmpty(),
                email = userData?.email.orEmpty(),
                phone = userData?.phone.orEmpty()
                    .filter { it.isDigit() }
                    .removePrefix("234"),
                dob = isoToDisplayDate(userData?.dob),
                // NOTE(review): the BVN passed in at launch wins; test mode falls back to the sample BVN only when none was passed.
                bvn = userData?.bvn?.takeIf { it.isNotBlank() }
                    ?: if (isDevelopment) SAMPLE_TEST_BVN else ""
            )
    }
}

private fun String.isValidEmail(): Boolean =
    isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(this).matches()

// ==========================================
// Statement upload form
// ==========================================
internal data class StatementUploadState(
    val accountType: String = ACCOUNT_INDIVIDUAL,
    val selectedBank: Bank? = null,
    val otherBankName: String = "", // used outside Nigeria, where there's no bank list
    val accountNumber: String = "",
    val accountName: String = "",
    val isAccountNameResolved: Boolean = false, // filled by the name enquiry; locked while true
    val password: String = "",
    val fileUri: Uri? = null,
    val fileName: String? = null
) {
    fun validate(isNigeria: Boolean): String? = when {
        isNigeria && selectedBank == null -> "Please choose your bank"
        !isNigeria && otherBankName.isBlank() -> "Please enter your bank name"
        accountNumber.isBlank() -> "Account number is required"
        isNigeria && accountNumber.length != 10 -> "Account number must be 10 digits"
        accountName.isBlank() -> "Account name is required"
        fileUri == null -> "Please attach your bank statement (PDF)"
        else -> null
    }

    companion object {
        const val ACCOUNT_INDIVIDUAL = "individual"
        const val ACCOUNT_CORPORATE = "corporate"
    }
}

// ==========================================
// bankName sent with the upload
// Same mapping as customwidget/income/uploadStatement: the short form sends
// the statement parser's bank keys; the long form sends the raw slug.
// ==========================================
internal object BankNameMapper {
    private val individual = mapOf(
        "access-bank" to "accessbank",
        "fidelity-bank" to "fidelitybank",
        "first-bank-of-nigeria" to "fbn",
        "first-city-monument-bank" to "fcmb",
        "guaranty-trust-bank" to "gtbank",
        "stanbic-ibtc-bank" to "stanbicibtc",
        "sterling-bank" to "sterlingbank",
        "united-bank-for-africa" to "uba",
        "zenith-bank" to "zenithbank"
    )

    private val corporate = mapOf(
        "access-bank" to "accessbank",
        "fidelity-bank" to "fidelitybank",
        "first-bank-of-nigeria" to "fbn",
        "first-city-monument-bank" to "fcmb2",
        "providus-bank" to "providusbank",
        "standard-chartered-bank" to "scb",
        "union-bank-of-nigeria" to "unionbank",
        "zenith-bank" to "zenithbank"
    )

    fun resolve(bank: Bank, accountType: String, isLongForm: Boolean): String {
        val slug = bank.slug?.takeIf { it.isNotBlank() } ?: return bank.name.orEmpty()
        if (isLongForm) return slug
        val map = if (accountType == StatementUploadState.ACCOUNT_CORPORATE) corporate else individual
        return map[slug] ?: slug
    }
}
