package com.creditchek.approval_android.features.recova.data.models

import com.google.gson.annotations.SerializedName

/** Recova endpoints succeed when `status == true`. */
data class RecovaResponse<T>(
    @SerializedName("status") val status: Boolean? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: T? = null
)

// ==========================================
// GET recova/product  (token: secret key)
// ==========================================
data class RecovaProduct(
    @SerializedName("_id") val id: String? = null,
    @SerializedName("name") val name: String? = null
)

// ==========================================
// POST recova/consent/create  (token: secret key)
// Web's body (customwidget/recova/createMandate/index.html, the `payload` object) with two changes
// the live API (api.creditchek.africa, 11 Nov 2026) needs, so the web widget fails on both today:
// - `balanceEnquiry` added: without it the API returns 400 "balanceEnquiry is required". Web has the
//   "Opt in for Balance Enquiry" Yes/No radio in its HTML but commented out; Android shows it and sends it.
// - `sessionId` removed: with it the API returns 400 "sessionId is not allowed".
// Confirmed working on production from iOS with this body.
// ==========================================
data class CreateMandateRequest(
    @SerializedName("productId") val productId: String,
    @SerializedName("bvn") val bvn: String,
    @SerializedName("frequency") val frequency: String,
    @SerializedName("startDate") val startDate: String, // YYYY-MM-DD
    @SerializedName("endDate") val endDate: String, // YYYY-MM-DD
    @SerializedName("totalAmountDue") val totalAmountDue: String, // a string, as on web
    @SerializedName("collectionMode") val collectionMode: String,
    @SerializedName("debitType") val debitType: String,
    @SerializedName("mandateType") val mandateType: String = "variable",
    @SerializedName("corporateAccount") val corporateAccount: Boolean,
    @SerializedName("balanceEnquiry") val balanceEnquiry: Boolean, // "Opt in for Balance Enquiry": Yes → true, No → false
    // Business accounts only. Gson leaves nulls out of the body.
    @SerializedName("rcNumber") val rcNumber: String? = null,
    @SerializedName("businessName") val businessName: String? = null,
    @SerializedName("businessEmail") val businessEmail: String? = null,
    @SerializedName("businessPhone") val businessPhone: String? = null
)

/**
 * The fields the flow reads. Amounts are Strings because the API doc doesn't confirm
 * their type; Gson reads a JSON number or string into a String.
 */
data class RecovaMandate(
    @SerializedName("_id") val id: String? = null,
    @SerializedName("appId") val appId: String? = null,
    @SerializedName("businessId") val businessId: String? = null,
    @SerializedName("bvn") val bvn: String? = null,
    @SerializedName("totalAmountDue") val totalAmountDue: String? = null,
    @SerializedName("outstandingBalance") val outstandingBalance: String? = null,
    @SerializedName("startDate") val startDate: String? = null,
    @SerializedName("endDate") val endDate: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("collectionMode") val collectionMode: String? = null,
    @SerializedName("mandateType") val mandateType: String? = null,
    @SerializedName("debitType") val debitType: String? = null
)

// ==========================================
// POST recova/consent/business/get-mandate  (no auth)
// ==========================================
data class GetMandateRequest(
    @SerializedName("mandateId") val mandateId: String
)

data class MandateSchedule(
    @SerializedName("repayment") val repayment: List<MandateRepayment>? = null
)

data class MandateRepayment(
    @SerializedName("dueDate") val dueDate: String? = null,
    @SerializedName("totalAmount") val totalAmount: String? = null
)

// ==========================================
// GET recova/micro-deposit/bank-list  (no auth)
// The web widget (customwidget/recova/addBank) reads `bank_code`;
// the live API was seen returning `code`. Both are accepted here, so the value sent as
// bankCode is the same one the web would send whenever `bank_code` is present.
// ==========================================
data class RecovaBank(
    @SerializedName("name") val name: String? = null,
    @SerializedName(value = "code", alternate = ["bank_code"]) val code: String? = null,
    val logoUrl: String? = null // from the digitalassets bank list, matched by code
)

// ==========================================
// POST recova/micro-deposit/create/mandate  (token: secret key)
// ==========================================
data class MicroDepositRequest(
    @SerializedName("mandateId") val mandateId: String,
    @SerializedName("appId") val appId: String,
    @SerializedName("businessId") val businessId: String,
    @SerializedName("accountNumber") val accountNumber: String,
    @SerializedName("bankCode") val bankCode: String,
    @SerializedName("email") val email: String,
    @SerializedName("address") val address: String,
    @SerializedName("sessionId") val sessionId: String
)

data class MicroDepositData(
    @SerializedName("transfer_destinations") val transferDestinations: List<TransferDestination>? = null
)

data class TransferDestination(
    @SerializedName("account_number") val accountNumber: String? = null,
    @SerializedName("bank_name") val bankName: String? = null
)
