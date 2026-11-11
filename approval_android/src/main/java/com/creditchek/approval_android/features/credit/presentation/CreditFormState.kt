package com.creditchek.approval_android.features.credit.presentation

import com.creditchek.approval_android.core.session.AUserData
import com.creditchek.approval_android.core.shared.components.isoToDisplayDate
import com.creditchek.approval_android.features.identity.data.models.BvnDetails

internal const val CREDIT_SAMPLE_TEST_BVN = "12345678901"

/** Country options on both Credit forms (web). The value isn't sent to the API. */
internal val CreditCountries = listOf("Nigeria", "Ghana", "Kenya")

// ==========================================
// Bureau → API product (GET credit/{product})
// ==========================================
internal enum class CreditBureau(
    val label: String,
    private val fullProduct: String,
    private val summaryProduct: String?
) {
    CRC("CRC", "crc-premium", "crc"),
    FIRST_CENTRAL("First Central", "firstCentral-premium", "first-central"),
    CREDIT_REGISTRY("Credit Registry", "creditRegistry-premium", "credit-registry"),
    PREMIUM("Premium (First Central & Credit Registry)", "premium", null),
    ADVANCED("Advanced (All bureau)", "advanced", null);

    /** Premium and Advanced only come as a full report. */
    val reportTypes: List<CreditReportType>
        get() = if (summaryProduct == null) listOf(CreditReportType.FULL) else CreditReportType.entries

    fun productFor(type: CreditReportType): String =
        if (type == CreditReportType.SUMMARY && summaryProduct != null) summaryProduct else fullProduct

    companion object {
        fun fromLabel(label: String): CreditBureau? = entries.firstOrNull { it.label == label }
    }
}

internal enum class CreditReportType(val label: String) {
    FULL("Full Report"),
    SUMMARY("Summary Report");

    companion object {
        fun fromLabel(label: String): CreditReportType? = entries.firstOrNull { it.label == label }
    }
}

// ==========================================
// Personal information (web: credit/personalInformation)
// Only the BVN is sent; the rest is collected as on web.
// ==========================================
internal data class CreditPersonalInfo(
    val firstName: String = "",
    val lastName: String = "",
    val dob: String = "", // dd/MM/yyyy
    val bvn: String = "",
    val address: String = "",
    val country: String = "" // optional, as in the design
) {
    fun validate(): String? {
        listOf(
            "First name" to firstName,
            "Last name" to lastName,
            "Date of birth" to dob,
            "BVN" to bvn,
            "Address" to address
        ).firstOrNull { it.second.isBlank() }?.let { return "${it.first} is required" }
        if (bvn.length != 11) return "BVN must be exactly 11 digits"
        return null
    }

    companion object {
        /**
         * Prefill order: launch userData, then the BVN record from an Identity step
         * completed in this session. Test mode always uses the sample BVN.
         */
        fun fromPrefill(
            userData: AUserData?,
            bvnDetails: BvnDetails?,
            isDevelopment: Boolean
        ): CreditPersonalInfo = CreditPersonalInfo(
            firstName = userData?.firstName.orEmpty().ifBlank { bvnDetails?.firstName.orEmpty() },
            lastName = userData?.lastName.orEmpty().ifBlank { bvnDetails?.lastName.orEmpty() },
            dob = isoToDisplayDate(userData?.dob),
            // NOTE(review): passed BVN wins, then the session BVN record; the sample BVN is only the test-mode fallback.
            bvn = when {
                !userData?.bvn.isNullOrBlank() -> userData?.bvn.orEmpty()
                !bvnDetails?.bvn.isNullOrBlank() -> bvnDetails?.bvn.orEmpty()
                isDevelopment -> CREDIT_SAMPLE_TEST_BVN
                else -> ""
            }.filter { it.isDigit() }.take(11)
        )
    }
}

// ==========================================
// Bureau selection (web: credit/chooseBureau)
// ==========================================
internal data class CreditBureauSelection(
    val country: String = "Nigeria",
    val bureau: CreditBureau? = null,
    val reportType: CreditReportType? = null
) {
    fun validate(): String? = when {
        country.isBlank() -> "Please select a country"
        bureau == null -> "Please select a credit bureau"
        reportType == null -> "Please choose the type of report"
        else -> null
    }
}
