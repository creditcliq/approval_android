package com.creditchek.approval_android.features.recova.presentation

import android.util.Patterns
import com.creditchek.approval_android.core.session.AUserData
import com.creditchek.approval_android.core.shared.components.displayToIsoDate
import com.creditchek.approval_android.core.shared.components.isoToDisplayDate
import com.creditchek.approval_android.core.shared.components.parseDisplayDate
import com.creditchek.approval_android.features.identity.data.models.BvnDetails
import com.creditchek.approval_android.features.recova.data.models.CreateMandateRequest
import com.creditchek.approval_android.features.recova.data.models.MicroDepositRequest
import com.creditchek.approval_android.features.recova.data.models.RecovaBank
import com.creditchek.approval_android.features.recova.data.models.RecovaMandate
import com.creditchek.approval_android.features.recova.data.models.RecovaProduct
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

internal const val RECOVA_SAMPLE_TEST_BVN = "12345678901"
private const val DEFAULT_ADDRESS = "Nigeria"

// ==========================================
// Create-mandate options: label on screen → value sent (web: recova/createMandate)
// ==========================================
internal enum class RecovaAccountType(val label: String) {
    PERSONAL("Personal Account"),
    BUSINESS("Business Account");

    companion object {
        fun fromLabel(label: String): RecovaAccountType? = entries.firstOrNull { it.label == label }
    }
}

internal enum class RecovaFrequency(val label: String, val value: String) {
    DAILY("Daily", "daily"),
    WEEKLY("Weekly", "weekly"),
    MONTHLY("Monthly", "monthly");

    companion object {
        fun fromLabel(label: String): RecovaFrequency? = entries.firstOrNull { it.label == label }
    }
}

internal enum class RecovaDebitType(val label: String, val value: String) {
    ONE_TIME("One time", "oneTime"),
    RECURRING("Recurring", "recurring");

    companion object {
        fun fromLabel(label: String): RecovaDebitType? = entries.firstOrNull { it.label == label }
    }
}

internal enum class RecovaCollectionMode(val label: String, val value: String) {
    MANUAL("Manually", "manual"),
    AUTO("Automatically", "auto");

    companion object {
        fun fromLabel(label: String): RecovaCollectionMode? = entries.firstOrNull { it.label == label }
    }
}

// ==========================================
// Create mandate
// ==========================================
internal data class RecovaMandateForm(
    val product: RecovaProduct? = null,
    val accountType: RecovaAccountType? = null,
    val bvn: String = "",
    val rcNumber: String = "",
    val businessName: String = "",
    val businessPhone: String = "",
    val businessEmail: String = "",
    val frequency: RecovaFrequency? = null,
    val startDate: String = "", // dd/MM/yyyy
    val endDate: String = "", // dd/MM/yyyy
    val amount: String = "",
    val debitType: RecovaDebitType? = null,
    val collectionMode: RecovaCollectionMode? = null,
    // The "Opt in for Balance Enquiry" radio (commented out on web). Required, and sent as
    // `balanceEnquiry`, because the API rejects a mandate without it.
    val balanceEnquiry: Boolean? = null
) {
    val isBusiness: Boolean get() = accountType == RecovaAccountType.BUSINESS

    fun validate(): String? {
        if (product == null) return "Please select a product"
        if (accountType == null) return "Please select an account type"
        if (bvn.length != 11) return "BVN must be exactly 11 digits"
        if (isBusiness) {
            if (rcNumber.isBlank()) return "RC/BN is required"
            if (businessName.isBlank()) return "Business name is required"
            if (businessPhone.isBlank()) return "Business phone number is required"
            if (!businessEmail.isValidEmail()) return "Please enter a valid business email"
        }
        if (frequency == null) return "Please select a frequency"
        val start = parseDisplayDate(startDate) ?: return "Please select a start date"
        val end = parseDisplayDate(endDate) ?: return "Please select an end date"
        if (end < start) return "End date can't be before the start date"
        if ((amount.toDoubleOrNull() ?: 0.0) <= 0.0) return "Please enter the total amount due"
        if (debitType == null) return "Please select a debit type"
        if (collectionMode == null) return "Please select a collection mode"
        if (balanceEnquiry == null) return "Please choose an option for balance enquiry"
        return null
    }

    fun toRequest() = CreateMandateRequest(
        productId = product?.id.orEmpty(),
        bvn = bvn.trim(),
        frequency = frequency?.value.orEmpty(),
        startDate = displayToIsoDate(startDate),
        endDate = displayToIsoDate(endDate),
        totalAmountDue = amount.trim(),
        collectionMode = collectionMode?.value.orEmpty(),
        debitType = debitType?.value.orEmpty(),
        corporateAccount = isBusiness,
        balanceEnquiry = balanceEnquiry ?: false,
        rcNumber = rcNumber.trim().takeIf { isBusiness },
        businessName = businessName.trim().takeIf { isBusiness },
        businessEmail = businessEmail.trim().takeIf { isBusiness },
        businessPhone = businessPhone.trim().takeIf { isBusiness }
    )

    companion object {
        /** Same order as Credit: launch userData, then the session's BVN record. Test mode locks the sample BVN. */
        fun fromPrefill(
            userData: AUserData?,
            bvnDetails: BvnDetails?,
            isDevelopment: Boolean
        ) = RecovaMandateForm(
            // NOTE(review): passed BVN wins, then the session BVN record; the sample BVN is only the test-mode fallback.
            bvn = when {
                !userData?.bvn.isNullOrBlank() -> userData?.bvn.orEmpty()
                !bvnDetails?.bvn.isNullOrBlank() -> bvnDetails?.bvn.orEmpty()
                isDevelopment -> RECOVA_SAMPLE_TEST_BVN
                else -> ""
            }.filter { it.isDigit() }.take(11)
        )
    }
}

// ==========================================
// Add bank (web: recova/addBank)
// ==========================================
internal data class RecovaBankForm(
    val accountNumber: String = "",
    val bank: RecovaBank? = null,
    val accountName: String = "", // collected as on web, not sent
    val email: String = "",
    val address: String = ""
) {
    fun validate(): String? {
        if (accountNumber.length != 10) return "Account number must be 10 digits"
        if (bank == null) return "Please select a bank"
        if (accountName.isBlank()) return "Account name is required"
        if (!email.isValidEmail()) return "Please enter a valid email address"
        if (address.isBlank()) return "Residential address is required"
        return null
    }

    fun toRequest(mandate: RecovaMandate, sessionId: String) = MicroDepositRequest(
        mandateId = mandate.id.orEmpty(),
        appId = mandate.appId.orEmpty(),
        businessId = mandate.businessId.orEmpty(),
        accountNumber = accountNumber.trim(),
        bankCode = bank?.code.orEmpty(),
        email = email.trim(),
        address = address.trim().ifBlank { DEFAULT_ADDRESS },
        sessionId = sessionId
    )
}

/** The first bank linked to a mandate is Primary; any more are Backup. */
internal fun recovaPaymentType(linkedBankCount: Int): String =
    if (linkedBankCount > 0) "Backup" else "Primary"

private fun String.isValidEmail(): Boolean = Patterns.EMAIL_ADDRESS.matcher(trim()).matches()

// ==========================================
// Display helpers
// ==========================================

/** "150000" → "₦150,000" (web: currencyFormatter). Blank or non-numeric values show "---". */
internal fun formatNaira(amount: String?, maxFractionDigits: Int = 2): String {
    val value = amount?.trim()?.toDoubleOrNull() ?: return "---"
    return "₦" + DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US)).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = maxFractionDigits
    }.format(value)
}

/** "2026-11-01T00:00:00Z" → "01/11/2026"; "---" when there's no valid date. */
internal fun mandateDate(value: String?): String = isoToDisplayDate(value).ifBlank { "---" }

/** "oneTime" → "One Time", "recurring" → "Recurring". */
internal fun capitalizeWords(value: String?): String {
    if (value.isNullOrBlank()) return "---"
    return value.replace(Regex("(?<=[a-z])(?=[A-Z])"), " ")
        .split(" ")
        .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
}
