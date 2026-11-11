package com.creditchek.approval_android.features.credit.data

import com.creditchek.approval_android.core.network.ApiConstants
import com.creditchek.approval_android.core.network.RetrofitClient
import com.creditchek.approval_android.core.network.extractApiErrorMessage
import com.creditchek.approval_android.core.network.safeApiCall
import com.creditchek.approval_android.core.session.ApprovalEnv
import com.creditchek.approval_android.features.credit.data.models.CreditPullOutcome

class CreditRepository(
    environment: ApprovalEnv = ApprovalEnv.PRODUCTION
) {
    // Bureau lookups can be slow, so this uses the long-request timeout.
    private val api: CreditApi = RetrofitClient.createService(
        CreditApi::class.java,
        environment,
        ApiConstants.LONG_REQUEST_TIMEOUT_SECONDS
    )

    /**
     * Outcomes, as in the web widget:
     * - 2xx and status == true → [CreditPullOutcome.Pulled]
     * - 2xx and status != true, or 404 → [CreditPullOutcome.NotFound]
     * - any other error → failure with the server's message (shown as a toast; customer can retry)
     */
    suspend fun pullCreditReport(
        secretKey: String,
        product: String,
        bvn: String,
        sessionId: String
    ): Result<CreditPullOutcome> = safeApiCall("Credit report") {
        val response = api.pullCreditReport(
            secretKey = secretKey.trim(),
            product = product,
            bvn = bvn.trim(),
            sessionId = sessionId.trim()
        )

        when {
            response.isSuccessful -> {
                val body = response.body()
                if (body?.status == true) CreditPullOutcome.Pulled
                else CreditPullOutcome.NotFound(body?.message)
            }

            response.code() == 404 ->
                CreditPullOutcome.NotFound(extractApiErrorMessage(response.errorBody()?.string()))

            else -> throw Exception(
                extractApiErrorMessage(response.errorBody()?.string())
                    ?: "We couldn't pull your credit report. Please try again."
            )
        }
    }
}
