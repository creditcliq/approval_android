package com.creditchek.approval_android.features.credit.data

import com.creditchek.approval_android.core.network.ApiConstants
import com.creditchek.approval_android.features.credit.data.models.CreditReportResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

interface CreditApi {

    /**
     * Pull a credit report. [product] is e.g. "crc", "crc-premium", "premium", "advanced"
     * (see CreditBureau.productFor). Retrofit URL-encodes the query values.
     */
    @GET("${ApiConstants.CREDIT_REPORT}/{product}")
    suspend fun pullCreditReport(
        @Header("token") secretKey: String,
        @Path("product") product: String,
        @Query("bvn") bvn: String,
        @Query("sessionId") sessionId: String
    ): Response<CreditReportResponse>
}
