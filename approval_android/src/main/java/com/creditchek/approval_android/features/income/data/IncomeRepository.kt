package com.creditchek.approval_android.features.income.data

import com.creditchek.approval_android.core.network.ApiConstants
import com.creditchek.approval_android.core.network.RetrofitClient
import com.creditchek.approval_android.core.network.extractApiErrorMessage
import com.creditchek.approval_android.core.network.safeApiCall
import com.creditchek.approval_android.core.session.ApprovalEnv
import com.creditchek.approval_android.features.income.data.models.Bank
import com.creditchek.approval_android.features.income.data.models.BorrowerSubmitRequest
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
}
