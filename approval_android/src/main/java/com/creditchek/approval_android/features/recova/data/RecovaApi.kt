package com.creditchek.approval_android.features.recova.data

import com.creditchek.approval_android.core.network.ApiConstants
import com.creditchek.approval_android.features.recova.data.models.CreateMandateRequest
import com.creditchek.approval_android.features.recova.data.models.GetMandateRequest
import com.creditchek.approval_android.features.recova.data.models.MandateSchedule
import com.creditchek.approval_android.features.recova.data.models.MicroDepositData
import com.creditchek.approval_android.features.recova.data.models.MicroDepositRequest
import com.creditchek.approval_android.features.recova.data.models.RecovaBank
import com.creditchek.approval_android.features.recova.data.models.RecovaMandate
import com.creditchek.approval_android.features.recova.data.models.RecovaProduct
import com.creditchek.approval_android.features.recova.data.models.RecovaResponse
import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Url

interface RecovaApi {

    @GET(ApiConstants.RECOVA_PRODUCTS)
    suspend fun getProducts(
        @Header("token") secretKey: String
    ): Response<RecovaResponse<List<RecovaProduct>>>

    @POST(ApiConstants.RECOVA_CREATE_MANDATE)
    suspend fun createMandate(
        @Header("token") secretKey: String,
        @Body request: CreateMandateRequest
    ): Response<RecovaResponse<RecovaMandate>>

    @POST(ApiConstants.RECOVA_GET_MANDATE)
    suspend fun getMandate(
        @Body request: GetMandateRequest
    ): Response<RecovaResponse<MandateSchedule>>

    @GET(ApiConstants.RECOVA_BANK_LIST)
    suspend fun getBanks(): Response<RecovaResponse<List<RecovaBank>>>

    /** Absolute URL: only used for logos, and always production, as on web. */
    @GET
    suspend fun getBankAssets(
        @Url url: String
    ): JsonElement

    @POST(ApiConstants.RECOVA_MICRO_DEPOSIT_MANDATE)
    suspend fun createMicroDepositMandate(
        @Header("token") secretKey: String,
        @Body request: MicroDepositRequest
    ): Response<RecovaResponse<MicroDepositData>>
}
