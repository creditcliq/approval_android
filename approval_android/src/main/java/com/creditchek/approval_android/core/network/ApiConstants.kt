package com.creditchek.approval_android.core.network

import com.creditchek.approval_android.core.session.ApprovalEnv

object ApiConstants {

    const val PROD_BASE_URL = "https://api.creditchek.africa/v1/"

    // Endpoints
    const val WIDGET_CONFIG = "auth/sdk-setup"
    const val VALIDATE_PUBLIC_KEY = "auth/validate/public-key"
    const val CREATE_WIDGET_SESSION = "auth/widget-session/create"
    const val WIDGET_SESSION = "auth/widget-session"
    const val SESSION_BVN_DATA = "auth/widget-session/bvn-data"
    const val SESSION_NIN_DATA = "auth/widget-session/nin-data"
    const val VERIFY_IDENTITY_DATA = "identity/verifyData"
    const val LIVENESS_HEALTH = "liveness/health"
    const val LIVENESS_VERIFY_CHALLENGE = "liveness/verify-challenge"

    // Credit: GET credit/{product}?bvn=&sessionId=
    const val CREDIT_REPORT = "credit"

    // Income
    const val INCOME_SUBMIT_BORROWER = "identity/widget/submit"
    const val INCOME_PDF_UPLOAD = "income/pdf-upload"

    // Public bank list. Always production, as in the web widget.
    const val BANK_LIST_URL = "https://api.creditchek.africa/v1/digitalassets/bank/get-all"

    // Recova
    const val RECOVA_PRODUCTS = "recova/product"
    const val RECOVA_CREATE_MANDATE = "recova/consent/create"
    const val RECOVA_GET_MANDATE = "recova/consent/business/get-mandate"
    const val RECOVA_BANK_LIST = "recova/micro-deposit/bank-list"
    const val BANK_NAME_ENQUIRY = "recova/consent/account/bank-name-enquiry"
    const val RECOVA_MICRO_DEPOSIT_MANDATE = "recova/micro-deposit/create/mandate"

    // Legal URLs
    const val PRIVACY_POLICY = "https://www.creditchek.africa/privacy-policy"
    const val TERMS_AND_CONDITIONS = "https://www.creditchek.africa/terms-of-use"
    const val PRIVACY_POLICY_URL = PRIVACY_POLICY
    const val TERMS_AND_CONDITIONS_URL = TERMS_AND_CONDITIONS

    // Timeouts
    const val CONNECT_TIMEOUT_SECONDS = 15L
    const val READ_TIMEOUT_SECONDS = 60L
    const val WRITE_TIMEOUT_SECONDS = 20L
    const val LONG_REQUEST_TIMEOUT_SECONDS = 120L // statement uploads, credit bureau pulls

    fun getBaseUrl(environment: ApprovalEnv): String {
        return when (environment) {
            ApprovalEnv.DEVELOPMENT -> PROD_BASE_URL
            ApprovalEnv.PRODUCTION -> PROD_BASE_URL
        }
    }
}
