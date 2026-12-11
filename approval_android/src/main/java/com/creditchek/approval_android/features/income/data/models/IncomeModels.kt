package com.creditchek.approval_android.features.income.data.models

import com.google.gson.annotations.SerializedName

// ==========================================
// POST identity/widget/submit  (token: secret key)
// Same body as the web widget: customwidget/income/personalInformation/index.html
// (`formattedValues`). Web builds `formattedLongFormValues` too but never posts it, so the
// long-form fields aren't sent here either. Gson drops null fields (bvn / nationalId).
// NOTE(review): the API rejects any other key with 400 "<field> is not allowed", which is why
// the mobile design's extra fields (IncomePersonalInfo) are not in this body.
// ==========================================
data class BorrowerSubmitRequest(
    @SerializedName("fullName") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("phoneNumber") val phoneNumber: String,
    @SerializedName("dateOfBirth") val dateOfBirth: String, // DD/MM/YYYY, as the web widget sends it
    @SerializedName("gender") val gender: String,
    @SerializedName("country") val country: String,
    @SerializedName("bvn") val bvn: String? = null,
    @SerializedName("nationalId") val nationalId: String? = null,
    @SerializedName("residentialAddress") val residentialAddress: String,
    @SerializedName("residenceType") val residenceType: String,
    @SerializedName("maritalStatus") val maritalStatus: String
)

data class BorrowerSubmitResponse(
    @SerializedName("status") val status: Any? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: BorrowerData? = null
)

data class BorrowerData(
    @SerializedName("_id") val id: String? = null,
    @SerializedName("borrowerId") val borrowerId: String? = null
)

// ==========================================
// GET https://api.creditchek.africa/v1/digitalassets/bank/get-all  (no auth)
// ==========================================
data class Bank(
    @SerializedName("name") val name: String? = null,
    @SerializedName("code") val code: String? = null,
    @SerializedName("slug") val slug: String? = null,
    @SerializedName("logo") val logo: BankLogo? = null
)

data class BankLogo(
    @SerializedName("url") val url: String? = null
)

// ==========================================
// Account name lookup (backend "resolve a bank account name" flow)
// 1. bank picked from digitalassets/bank/get-all → its regular `code` (e.g. "044")
// 2. GET recova/micro-deposit/bank-list (token: secret key) → match `code`, take `nip_code` (e.g. "000014")
// 3. POST recova/consent/account/bank-name-enquiry (token: secret key) { bankCode: nip_code, accountNumber }
//    `data` is the account name when it's a string; anything else means the lookup failed.
// ==========================================
data class NipBank(
    val code: String?,
    val nipCode: String?
)

data class NameEnquiryRequest(
    @SerializedName("bankCode") val bankCode: String, // 6-digit NIP code, not the regular bank code
    @SerializedName("accountNumber") val accountNumber: String
)

// ==========================================
// POST income/pdf-upload  (multipart, token: public key)
// ==========================================
data class StatementUploadForm(
    val country: String,
    val borrowerId: String,
    val accountNumber: String,
    val accountName: String,
    val accountType: String, // "individual" | "corporate"
    val bankCode: String,
    val bankName: String,
    val password: String? = null
)

data class StatementUploadResponse(
    @SerializedName("status") val status: Any? = null,
    @SerializedName("message") val message: String? = null
)

sealed interface StatementUploadOutcome {
    data object Uploaded : StatementUploadOutcome
    data class Rejected(val message: String?) : StatementUploadOutcome
}
