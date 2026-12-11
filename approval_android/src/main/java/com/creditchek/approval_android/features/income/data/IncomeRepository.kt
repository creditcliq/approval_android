package com.creditchek.approval_android.features.income.data

import com.creditchek.approval_android.core.network.ApiConstants
import com.creditchek.approval_android.core.network.RetrofitClient
import com.creditchek.approval_android.core.network.extractApiErrorMessage
import com.creditchek.approval_android.core.network.safeApiCall
import com.creditchek.approval_android.core.session.ApprovalEnv
import com.creditchek.approval_android.features.income.data.models.Bank
import com.creditchek.approval_android.features.income.data.models.BorrowerSubmitRequest
import com.creditchek.approval_android.features.income.data.models.NameEnquiryRequest
import com.creditchek.approval_android.features.income.data.models.NipBank
import com.creditchek.approval_android.features.income.data.models.StatementUploadForm
import com.creditchek.approval_android.features.income.data.models.StatementUploadOutcome
import com.google.gson.Gson
import com.google.gson.JsonArray
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

class IncomeRepository(
    environment: ApprovalEnv = ApprovalEnv.PRODUCTION
) {
    private val api: IncomeApi =
        RetrofitClient.createService(IncomeApi::class.java, environment)

    /** Longer timeouts: statement PDFs can take a while on slow networks. */
    private val uploadApi: IncomeApi = RetrofitClient.createService(
        IncomeApi::class.java,
        environment,
        ApiConstants.LONG_REQUEST_TIMEOUT_SECONDS
    )

    private val gson = Gson()

    // ── 1. Submit borrower (personal information) → borrowerId ──
    suspend fun submitBorrower(
        secretKey: String,
        request: BorrowerSubmitRequest
    ): Result<String> = safeApiCall("Personal information submission") {
        val response = api.submitBorrower(secretKey = secretKey.trim(), request = request)

        if (response.isSuccessful) {
            val body = response.body()
            body?.data?.id?.takeIf { it.isNotBlank() }
                ?: body?.data?.borrowerId?.takeIf { it.isNotBlank() }
                ?: throw Exception(body?.message ?: "Failed to submit your personal information")
        } else {
            val errorJson = response.errorBody()?.string()

            // 409: the borrower already exists. The web widget reuses the returned
            // borrowerId and carries on without an error, so we do the same.
            if (response.code() == 409) {
                val existingId = runCatching {
                    JSONObject(errorJson.orEmpty()).optJSONObject("data")?.optString("borrowerId")
                }.getOrNull()
                if (!existingId.isNullOrBlank()) return@safeApiCall existingId
            }

            throw Exception(
                extractApiErrorMessage(errorJson) ?: "Failed to submit your personal information"
            )
        }
    }

    // ── 2. Bank list (Nigerian banks with logos) ──
    suspend fun getBanks(): Result<List<Bank>> = safeApiCall("Bank list") {
        val json = api.getBanks(ApiConstants.BANK_LIST_URL)
        val items: JsonArray = when {
            json.isJsonArray -> json.asJsonArray
            json.isJsonObject && json.asJsonObject.get("data")?.isJsonArray == true ->
                json.asJsonObject.getAsJsonArray("data")
            else -> JsonArray()
        }
        items.mapNotNull { runCatching { gson.fromJson(it, Bank::class.java) }.getOrNull() }
            .filter { !it.name.isNullOrBlank() }
            .sortedBy { it.name!!.lowercase() }
    }

    // ── 2b. NIP codes for the name enquiry (bank code → 6-digit NIBSS NIP code) ──
    suspend fun getNipBanks(secretKey: String): Result<List<NipBank>> = safeApiCall("Bank verification") {
        val response = api.getNipBanks(secretKey.trim())
        if (!response.isSuccessful) {
            throw Exception(
                extractApiErrorMessage(response.errorBody()?.string()) ?: "We couldn't verify this bank."
            )
        }
        val json = response.body()
        val items: JsonArray = when {
            json == null -> JsonArray()
            json.isJsonArray -> json.asJsonArray
            json.isJsonObject && json.asJsonObject.get("data")?.isJsonArray == true ->
                json.asJsonObject.getAsJsonArray("data")
            else -> JsonArray()
        }
        items.mapNotNull { item ->
            val obj = item.takeIf { it.isJsonObject }?.asJsonObject ?: return@mapNotNull null
            fun field(name: String) = obj.get(name)
                ?.takeIf { it.isJsonPrimitive }?.asString?.trim()?.takeIf { it.isNotEmpty() }
            NipBank(code = field("code") ?: field("bank_code"), nipCode = field("nip_code"))
        }
    }

    // ── 2c. Name enquiry → account name ──
    suspend fun resolveAccountName(
        secretKey: String,
        nipCode: String,
        accountNumber: String
    ): Result<String> = safeApiCall("Name enquiry") {
        val fallback = "Name enquiry not available"
        val response = api.bankNameEnquiry(
            secretKey = secretKey.trim(),
            request = NameEnquiryRequest(bankCode = nipCode, accountNumber = accountNumber)
        )
        if (response.isSuccessful) {
            val body = response.body()?.takeIf { it.isJsonObject }?.asJsonObject
            val data = body?.get("data")
            val name = data?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
                ?.asString?.trim()?.takeIf { it.isNotEmpty() }
            name ?: throw Exception(
                body?.get("message")?.takeIf { it.isJsonPrimitive }?.asString ?: fallback
            )
        } else {
            throw Exception(extractApiErrorMessage(response.errorBody()?.string()) ?: fallback)
        }
    }

    // ── 3. Upload bank statement PDF ──
    suspend fun uploadStatement(
        publicKey: String,
        form: StatementUploadForm,
        fileBytes: ByteArray,
        fileName: String
    ): Result<StatementUploadOutcome> = safeApiCall("Statement upload") {
        val textType = "text/plain".toMediaType()
        val fields = buildMap<String, RequestBody> {
            put("country", form.country.toRequestBody(textType))
            put("borrowerId", form.borrowerId.toRequestBody(textType))
            put("accountNumber", form.accountNumber.toRequestBody(textType))
            put("accountName", form.accountName.toRequestBody(textType))
            put("accountType", form.accountType.toRequestBody(textType))
            put("bankCode", form.bankCode.toRequestBody(textType))
            put("bankName", form.bankName.toRequestBody(textType))
            form.password?.takeIf { it.isNotBlank() }?.let { put("password", it.toRequestBody(textType)) }
        }
        val statementPart = MultipartBody.Part.createFormData(
            "statement",
            fileName,
            fileBytes.toRequestBody("application/pdf".toMediaType())
        )

        val response = uploadApi.uploadStatement(
            publicKey = publicKey.trim(),
            fields = fields,
            statement = statementPart
        )

        if (response.isSuccessful) {
            val body = response.body()
            val status = body?.status
            val uploaded = status == true ||
                (status as? String)?.equals("success", ignoreCase = true) == true
            if (uploaded) StatementUploadOutcome.Uploaded
            else StatementUploadOutcome.Rejected(body?.message)
        } else {
            // Like the web widget, HTTP errors surface as a toast, not the failed screen.
            throw Exception(
                extractApiErrorMessage(response.errorBody()?.string()) ?: "Failed to upload your statement"
            )
        }
    }

    companion object {
        /**
         * The NIP code for a bank from the digital-assets list, matched on its regular code.
         * Uses recova/micro-deposit/bank-list's `nip_code` first, then the static fallback below
         * (backend doc: "fall back to a static code -> NIP mapping"). On dev, bank-list only has
         * nip_code for Access (044) and Access/Diamond (063), so most banks rely on the fallback.
         */
        fun nipCodeFor(bankCode: String?, nipBanks: List<NipBank>): String? {
            val code = bankCode?.trim()?.takeIf { it.isNotEmpty() } ?: return null
            nipBanks.firstOrNull { it.code == code }?.nipCode?.takeIf { it.isNotBlank() }?.let { return it }
            return FALLBACK_NIP_CODES[code]
        }

        /**
         * Regular bank code (digitalassets/bank/get-all) → NIBSS NIP institution code. Same table as iOS.
         * NOTE(review): these are the standard NIBSS codes, covering every bank in the digital-assets list.
         * The backend team keeps its own mapping in the web frontend; compare against it and replace
         * this table if any value differs.
         */
        val FALLBACK_NIP_CODES: Map<String, String> = mapOf(
            "044" to "000014",    // Access Bank
            "063" to "000005",    // Access Bank (Diamond)
            "023" to "000009",    // Citibank Nigeria
            "050" to "000010",    // Ecobank Nigeria
            "070" to "000007",    // Fidelity Bank
            "011" to "000016",    // First Bank of Nigeria
            "214" to "000003",    // First City Monument Bank
            "058" to "000013",    // Guaranty Trust Bank
            "082" to "000002",    // Keystone Bank
            "076" to "000008",    // Polaris Bank
            "101" to "000023",    // Providus Bank
            "221" to "000012",    // Stanbic IBTC Bank
            "068" to "000021",    // Standard Chartered Bank
            "232" to "000001",    // Sterling Bank
            "102" to "000025",    // Titan Trust Bank
            "032" to "000018",    // Union Bank of Nigeria
            "033" to "000004",    // United Bank For Africa
            "215" to "000011",    // Unity Bank
            "035" to "000017",    // Wema Bank
            "035A" to "000017",   // ALAT by WEMA (Wema account numbers)
            "057" to "000015",    // Zenith Bank
            "50211" to "090267",  // Kuda Bank
            "50515" to "090405",  // Moniepoint Microfinance Bank
            "100004" to "100004", // PayCom (OPay)
            "999991" to "100033"  // PalmPay
        )
    }
}
