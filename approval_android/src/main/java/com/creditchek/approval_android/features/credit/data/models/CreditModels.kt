package com.creditchek.approval_android.features.credit.data.models

import com.google.gson.annotations.SerializedName

/**
 * GET credit/{product}. Only the fields the widget reads; the report itself
 * isn't used (ask the backend team for its schema if the app ever shows it).
 */
data class CreditReportResponse(
    @SerializedName("status") val status: Any? = null,
    @SerializedName("message") val message: String? = null
)

sealed interface CreditPullOutcome {
    /** HTTP 2xx and status == true → "Analysis Done!" */
    data object Pulled : CreditPullOutcome

    /** HTTP 2xx with status != true, or HTTP 404 → "Record Not Found" */
    data class NotFound(val message: String?) : CreditPullOutcome
}
