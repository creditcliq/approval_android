package com.creditchek.approval_android.features.income.data

import com.creditchek.approval_android.core.network.ApiConstants
import com.creditchek.approval_android.features.income.data.models.BorrowerSubmitRequest
import com.creditchek.approval_android.features.income.data.models.BorrowerSubmitResponse
import com.creditchek.approval_android.features.income.data.models.NameEnquiryRequest
import com.creditchek.approval_android.features.income.data.models.StatementUploadResponse
import com.google.gson.JsonElement
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Url

interface IncomeApi {

    @POST(ApiConstants.INCOME_SUBMIT_BORROWER)
    suspend fun submitBorrower(
        @Header("token") secretKey: String,
        @Body request: BorrowerSubmitRequest
    ): Response<BorrowerSubmitResponse>

    /** Absolute URL: the bank list always comes from production, as on web. */
    @GET
    suspend fun getBanks(
        @Url url: String
    ): JsonElement

    /** Bank code → NIP code list (token: secret key). Only `code` and `nip_code` are used. */
    @GET(ApiConstants.RECOVA_BANK_LIST)
    suspend fun getNipBanks(
        @Header("token") secretKey: String
    ): Response<JsonElement>

    /** { bankCode: <6-digit NIP code>, accountNumber } → `data` is the account name. */
    @POST(ApiConstants.BANK_NAME_ENQUIRY)
    suspend fun bankNameEnquiry(
        @Header("token") secretKey: String,
        @Body request: NameEnquiryRequest
    ): Response<JsonElement>

    @Multipart
    @POST(ApiConstants.INCOME_PDF_UPLOAD)
    suspend fun uploadStatement(
        @Header("token") publicKey: String,
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part statement: MultipartBody.Part
    ): Response<StatementUploadResponse>
}
