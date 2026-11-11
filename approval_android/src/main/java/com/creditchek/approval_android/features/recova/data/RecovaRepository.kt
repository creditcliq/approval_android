package com.creditchek.approval_android.features.recova.data

import com.creditchek.approval_android.core.network.ApiConstants
import com.creditchek.approval_android.core.network.RetrofitClient
import com.creditchek.approval_android.core.network.extractApiErrorMessage
import com.creditchek.approval_android.core.network.safeApiCall
import com.creditchek.approval_android.core.session.ApprovalEnv
import com.creditchek.approval_android.features.recova.data.models.CreateMandateRequest
import com.creditchek.approval_android.features.recova.data.models.GetMandateRequest
import com.creditchek.approval_android.features.recova.data.models.MandateRepayment
import com.creditchek.approval_android.features.recova.data.models.MicroDepositRequest
import com.creditchek.approval_android.features.recova.data.models.RecovaBank
import com.creditchek.approval_android.features.recova.data.models.RecovaMandate
import com.creditchek.approval_android.features.recova.data.models.RecovaProduct
import com.creditchek.approval_android.features.recova.data.models.RecovaResponse
import com.creditchek.approval_android.features.recova.data.models.TransferDestination
import retrofit2.Response

class RecovaRepository(
    environment: ApprovalEnv = ApprovalEnv.PRODUCTION
) {
    private val api: RecovaApi = RetrofitClient.createService(RecovaApi::class.java, environment)

    // ── 1. Loan products ──
    suspend fun getProducts(secretKey: String): Result<List<RecovaProduct>> =
        safeApiCall("Loan products") {
            api.getProducts(secretKey.trim())
                .requireData("We couldn't load the loan products. Please try again.")
                .filter { !it.id.isNullOrBlank() && !it.name.isNullOrBlank() }
        }

    // ── 2. Create the mandate ──
    suspend fun createMandate(
        secretKey: String,
        request: CreateMandateRequest
    ): Result<RecovaMandate> = safeApiCall("Create mandate") {
        val mandate = api.createMandate(secretKey.trim(), request)
            .requireData("We couldn't create your mandate. Please try again.")
        if (mandate.id.isNullOrBlank()) {
            throw Exception("We couldn't create your mandate. Please try again.")
        }
        mandate
    }

    // ── 3. Repayment schedule (optional: callers ignore failures, as on web) ──
    suspend fun getRepayments(mandateId: String): Result<List<MandateRepayment>> =
        safeApiCall("Repayment schedule") {
            api.getMandate(GetMandateRequest(mandateId))
                .requireData("We couldn't load the repayment schedule.")
                .repayment
                .orEmpty()
        }

    // ── 4. Micro-deposit banks, with logos when the asset list is available ──
    suspend fun getBanks(): Result<List<RecovaBank>> = safeApiCall("Bank list") {
        val banks = api.getBanks()
            .requireData("We couldn't load the bank list. Please try again.")
            .filter { !it.name.isNullOrBlank() && !it.code.isNullOrBlank() }

        val logos = runCatching { loadBankLogos() }.getOrDefault(emptyMap())
        banks.map { it.copy(logoUrl = logos[it.code]) }.sortedBy { it.name!!.lowercase() }
    }

    private suspend fun loadBankLogos(): Map<String, String> {
        val json = api.getBankAssets(ApiConstants.BANK_LIST_URL)
        if (!json.isJsonArray) return emptyMap()
        return json.asJsonArray.mapNotNull { element ->
            val bank = element.takeIf { it.isJsonObject }?.asJsonObject ?: return@mapNotNull null
            val code = bank.get("code")?.takeIf { it.isJsonPrimitive }?.asString
            val logo = bank.get("logo")?.takeIf { it.isJsonObject }?.asJsonObject
                ?.get("url")?.takeIf { it.isJsonPrimitive }?.asString
            if (code.isNullOrBlank() || logo.isNullOrBlank()) null else code to logo
        }.toMap()
    }

    // ── 5. Authorise by micro-deposit ──
    suspend fun createMicroDepositMandate(
        secretKey: String,
        request: MicroDepositRequest
    ): Result<TransferDestination> = safeApiCall("Authorise mandate") {
        api.createMicroDepositMandate(secretKey.trim(), request)
            .requireData("We couldn't authorise your mandate. Please try again.")
            .transferDestinations
            ?.firstOrNull { !it.accountNumber.isNullOrBlank() }
            ?: throw Exception("We couldn't get the transfer account. Please try again.")
    }

    /** Success is HTTP 2xx and `status == true`; anything else surfaces the server's message. */
    private fun <T> Response<RecovaResponse<T>>.requireData(fallbackMessage: String): T {
        val body = body()
        val data = body?.data
        if (isSuccessful && body?.status == true && data != null) return data
        throw Exception(
            body?.message?.takeIf { it.isNotBlank() }
                ?: extractApiErrorMessage(errorBody()?.string())
                ?: fallbackMessage
        )
    }
}
