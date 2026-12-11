package com.creditchek.approval_android.features.credit.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.creditchek.approval_android.core.session.ApprovalConfig
import com.creditchek.approval_android.core.session.SessionResult
import com.creditchek.approval_android.core.session.SharedSessionContext
import com.creditchek.approval_android.core.shared.components.IdentityToastHost
import com.creditchek.approval_android.core.shared.components.rememberToastState
import com.creditchek.approval_android.core.theme.DynamicThemeConfig
import com.creditchek.approval_android.core.theme.LocalApprovalThemeConfig
import com.creditchek.approval_android.features.credit.data.CreditRepository
import com.creditchek.approval_android.features.credit.data.models.CreditPullOutcome
import com.creditchek.approval_android.features.credit.presentation.screens.CreditBureauScreen
import com.creditchek.approval_android.features.credit.presentation.screens.CreditIntroScreen
import com.creditchek.approval_android.features.credit.presentation.screens.CreditPersonalInfoScreen
import com.creditchek.approval_android.features.credit.presentation.screens.CreditResultScreen
import com.creditchek.approval_android.features.identity.data.IdentityRepository
import com.creditchek.approval_android.features.identity.data.models.Service
import com.creditchek.approval_android.features.identity.data.models.Status
import kotlinx.coroutines.launch

private enum class CreditStep {
    INTRO,
    PERSONAL_INFO,
    BUREAU,
    SUCCESS,
    NOT_FOUND
}

/**
 * Credit Insight module. Ports customwidget/credit:
 * intro → personal information → choose bureau → analysis done | record not found.
 * Web's separate "Give Consent" page is skipped: it repeats the intro's consent checkbox.
 *
 * One endpoint: GET credit/{product}?bvn=&sessionId= (token: secret key).
 * Only the BVN is sent; the other fields are collected as in the web widget.
 */
@Composable
fun CreditFlowNavigator(
    config: ApprovalConfig,
    context: SharedSessionContext,
    onThemeLoaded: (DynamicThemeConfig) -> Unit,
    onComplete: (SessionResult) -> Unit,
    onError: (String) -> Unit,
    onCancel: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val repository = remember(context.environment) { CreditRepository(context.environment) }
    val sessionRepository = remember(context.environment) { IdentityRepository(context.environment) }

    /** PUT auth/widget-session/{sessionId} with { service, status }, as Identity and Liveness do. Never blocks the customer. */
    fun updateSessionStatus(status: Status) {
        coroutineScope.launch {
            sessionRepository.updateSession(
                sessionId = context.sessionId.ifBlank { config.sessionId },
                secretKey = context.secretKey,
                status = status,
                service = Service.CREDIT
            )
        }
    }
    val toastState = rememberToastState()
    val theme = LocalApprovalThemeConfig.current

    val isDevelopment = context.environment.isDevelopment
    val businessName = context.businessName.ifBlank { theme.businessName }

    var step by rememberSaveable { mutableStateOf(CreditStep.INTRO) }
    var introConsent by remember { mutableStateOf(false) }

    var personalInfo by remember {
        mutableStateOf(
            CreditPersonalInfo.fromPrefill(config.userData, context.bvnDetails, isDevelopment)
        )
    }
    var bureauSelection by remember { mutableStateOf(CreditBureauSelection()) }
    var isPulling by remember { mutableStateOf(false) }
    var notFoundMessage by remember { mutableStateOf<String?>(null) }

    fun finishModule() = onComplete(SessionResult.Success(context.sessionId))

    fun pullReport() {
        val bureau = bureauSelection.bureau ?: return
        val reportType = bureauSelection.reportType ?: return

        coroutineScope.launch {
            isPulling = true
            repository.pullCreditReport(
                secretKey = context.secretKey,
                product = bureau.productFor(reportType),
                bvn = personalInfo.bvn,
                sessionId = context.sessionId.ifBlank { config.sessionId }
            ).onSuccess { outcome ->
                when (outcome) {
                    CreditPullOutcome.Pulled -> {
                        updateSessionStatus(Status.COMPLETED)
                        step = CreditStep.SUCCESS
                    }
                    is CreditPullOutcome.NotFound -> {
                        updateSessionStatus(Status.FAILED)
                        notFoundMessage = outcome.message
                        step = CreditStep.NOT_FOUND
                    }
                }
            }.onFailure { error ->
                // Other errors: show the message and let the customer retry.
                toastState.show(error.message ?: "We couldn't pull your credit report. Please try again.")
            }
            isPulling = false
        }
    }

    BackHandler {
        when (step) {
            CreditStep.INTRO -> onCancel()
            CreditStep.PERSONAL_INFO -> step = CreditStep.INTRO
            CreditStep.BUREAU -> if (!isPulling) step = CreditStep.PERSONAL_INFO
            // Result screens use their button.
            CreditStep.SUCCESS, CreditStep.NOT_FOUND -> Unit
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (step) {
            CreditStep.INTRO -> CreditIntroScreen(
                businessName = businessName,
                consentAccepted = introConsent,
                isDevelopment = isDevelopment,
                onConsentChange = { introConsent = it },
                onAccept = {
                    updateSessionStatus(Status.PENDING)
                    step = CreditStep.PERSONAL_INFO
                },
                onDismiss = onCancel
            )

            CreditStep.PERSONAL_INFO -> CreditPersonalInfoScreen(
                form = personalInfo,
                onFormChange = { personalInfo = it },
                isDevelopment = isDevelopment,
                onBack = { step = CreditStep.INTRO },
                onProceed = {
                    // Carry the country chosen here onto the bureau screen.
                    if (personalInfo.country.isNotBlank()) {
                        bureauSelection = bureauSelection.copy(country = personalInfo.country)
                    }
                    step = CreditStep.BUREAU
                }
            )

            CreditStep.BUREAU -> CreditBureauScreen(
                selection = bureauSelection,
                onSelectionChange = { bureauSelection = it },
                isLoading = isPulling,
                isDevelopment = isDevelopment,
                onBack = { step = CreditStep.PERSONAL_INFO },
                onProceed = { pullReport() }
            )

            // "Close and return Home" ends the module; the coordinator then opens the
            // next module or returns Success to the host (web shows "Continue" instead
            // when another module is pending).
            CreditStep.SUCCESS -> CreditResultScreen(
                isSuccess = true,
                serverMessage = null,
                isDevelopment = isDevelopment,
                onClose = { finishModule() }
            )

            CreditStep.NOT_FOUND -> CreditResultScreen(
                isSuccess = false,
                serverMessage = notFoundMessage,
                isDevelopment = isDevelopment,
                onClose = { finishModule() }
            )
        }

        IdentityToastHost(toastState = toastState)
    }
}
