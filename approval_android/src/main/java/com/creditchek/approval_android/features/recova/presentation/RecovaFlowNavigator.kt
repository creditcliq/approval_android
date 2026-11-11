package com.creditchek.approval_android.features.recova.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.creditchek.approval_android.core.session.ApprovalConfig
import com.creditchek.approval_android.core.session.SessionResult
import com.creditchek.approval_android.core.session.SharedSessionContext
import com.creditchek.approval_android.core.shared.components.IdentityToastHost
import com.creditchek.approval_android.core.shared.components.rememberToastState
import com.creditchek.approval_android.core.theme.DynamicThemeConfig
import com.creditchek.approval_android.core.theme.LocalApprovalThemeConfig
import com.creditchek.approval_android.features.recova.data.RecovaProgress
import com.creditchek.approval_android.features.recova.data.RecovaProgressStore
import com.creditchek.approval_android.features.recova.data.RecovaRepository
import com.creditchek.approval_android.features.recova.data.models.MandateRepayment
import com.creditchek.approval_android.features.recova.data.models.RecovaBank
import com.creditchek.approval_android.features.recova.data.models.RecovaMandate
import com.creditchek.approval_android.features.recova.data.models.RecovaProduct
import com.creditchek.approval_android.features.recova.data.models.TransferDestination
import com.creditchek.approval_android.features.recova.presentation.screens.AddBankScreen
import com.creditchek.approval_android.features.recova.presentation.screens.ChooseMethodScreen
import com.creditchek.approval_android.features.recova.presentation.screens.CreateMandateScreen
import com.creditchek.approval_android.features.recova.presentation.screens.MandateConfirmationScreen
import com.creditchek.approval_android.features.recova.presentation.screens.MandateHistoryScreen
import com.creditchek.approval_android.features.recova.presentation.screens.MandateTransferScreen
import com.creditchek.approval_android.features.recova.presentation.screens.RecovaCompleteScreen
import com.creditchek.approval_android.features.recova.presentation.screens.RecovaIntroScreen
import com.creditchek.approval_android.features.identity.data.IdentityRepository
import com.creditchek.approval_android.features.identity.data.models.Service
import com.creditchek.approval_android.features.identity.data.models.Status
import kotlinx.coroutines.launch

private enum class RecovaStep {
    INTRO,
    CREATE_MANDATE,
    MANDATE_HISTORY,
    CHOOSE_METHOD,
    ADD_BANK,
    CONFIRMATION,
    TRANSFER,
    COMPLETE
}

/**
 * Recova module. Ports customwidget/recova:
 * intro → create mandate → mandate history → choose method → add bank →
 * confirmation → transfer → complete (close, or link another account).
 *
 * E-signature has no API, so micro-deposit is the only route. An authorised mandate is
 * saved so that returning from the banking app doesn't start the flow over.
 */
@Composable
fun RecovaFlowNavigator(
    config: ApprovalConfig,
    context: SharedSessionContext,
    onThemeLoaded: (DynamicThemeConfig) -> Unit,
    onComplete: (SessionResult) -> Unit,
    onError: (String) -> Unit,
    onCancel: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val repository = remember(context.environment) { RecovaRepository(context.environment) }
    val sessionRepository = remember(context.environment) { IdentityRepository(context.environment) }

    /** PUT auth/widget-session/{sessionId} with { service, status }, as Identity and Liveness do. Never blocks the customer. */
    fun updateSessionStatus(status: Status) {
        coroutineScope.launch {
            sessionRepository.updateSession(
                sessionId = context.sessionId.ifBlank { config.sessionId },
                secretKey = context.secretKey,
                status = status,
                service = Service.RECOVA
            )
        }
    }
    val appContext = LocalContext.current.applicationContext
    val progressStore = remember { RecovaProgressStore(appContext) }
    val toastState = rememberToastState()
    val theme = LocalApprovalThemeConfig.current

    val isDevelopment = context.environment.isDevelopment
    val businessName = context.businessName.ifBlank { theme.businessName }
    val sessionId = context.sessionId.ifBlank { config.sessionId }

    val savedProgress = remember { progressStore.load(sessionId) }

    var step by rememberSaveable {
        mutableStateOf(
            when {
                savedProgress == null -> RecovaStep.INTRO
                savedProgress.transferConfirmed -> RecovaStep.COMPLETE
                else -> RecovaStep.TRANSFER
            }
        )
    }

    var mandateForm by remember {
        mutableStateOf(
            RecovaMandateForm.fromPrefill(config.userData, context.bvnDetails, isDevelopment)
        )
    }
    var bankForm by remember {
        mutableStateOf(RecovaBankForm(email = config.userData?.email.orEmpty()))
    }

    var products by remember { mutableStateOf<List<RecovaProduct>>(emptyList()) }
    var isLoadingProducts by remember { mutableStateOf(false) }
    var productsFailed by remember { mutableStateOf(false) }

    var banks by remember { mutableStateOf<List<RecovaBank>>(emptyList()) }
    var isLoadingBanks by remember { mutableStateOf(false) }
    var banksFailed by remember { mutableStateOf(false) }

    var mandate by remember { mutableStateOf(savedProgress?.mandate) }
    var mandateSubmission by remember { mutableStateOf<RecovaMandateForm?>(null) }
    var productName by remember { mutableStateOf(savedProgress?.productName.orEmpty()) }
    var repayments by remember { mutableStateOf<List<MandateRepayment>>(emptyList()) }

    var destination by remember { mutableStateOf(savedProgress?.destination) }
    var authorizedBank by remember { mutableStateOf<RecovaBankForm?>(null) }
    var bankLogoUrl by remember { mutableStateOf(savedProgress?.bankLogoUrl) }
    var linkedBankCount by remember { mutableStateOf(savedProgress?.linkedBankCount ?: 0) }
    var paymentType by remember {
        mutableStateOf(savedProgress?.paymentType ?: recovaPaymentType(0))
    }
    // After a resume the bank form is gone, so Transfer can't go back to Confirmation.
    var isResumed by remember { mutableStateOf(savedProgress != null) }

    var isSubmitting by remember { mutableStateOf(false) }
    var isAuthorizing by remember { mutableStateOf(false) }

    fun loadProducts() {
        coroutineScope.launch {
            isLoadingProducts = true
            productsFailed = false
            repository.getProducts(context.secretKey)
                .onSuccess { products = it }
                .onFailure { productsFailed = true }
            isLoadingProducts = false
        }
    }

    fun loadBanks() {
        coroutineScope.launch {
            isLoadingBanks = true
            banksFailed = false
            repository.getBanks()
                .onSuccess { banks = it }
                .onFailure { banksFailed = true }
            isLoadingBanks = false
        }
    }

    fun loadRepayments(mandateId: String) {
        coroutineScope.launch {
            repository.getRepayments(mandateId).onSuccess { repayments = it }
        }
    }

    fun createMandate() {
        // Web creates a second mandate here. Going back and resubmitting the same form reuses it.
        if (mandate != null && mandateSubmission == mandateForm) {
            step = RecovaStep.MANDATE_HISTORY
            return
        }

        coroutineScope.launch {
            isSubmitting = true
            repository.createMandate(context.secretKey, mandateForm.toRequest())
                .onSuccess { created ->
                    mandate = created
                    mandateSubmission = mandateForm
                    productName = mandateForm.product?.name.orEmpty()
                    repayments = emptyList()
                    destination = null
                    authorizedBank = null
                    linkedBankCount = 0
                    created.id?.let { loadRepayments(it) }
                    step = RecovaStep.MANDATE_HISTORY
                }
                .onFailure { error ->
                    toastState.show(error.message ?: "We couldn't create your mandate. Please try again.")
                }
            isSubmitting = false
        }
    }

    fun saveProgress(
        currentMandate: RecovaMandate,
        currentDestination: TransferDestination,
        transferConfirmed: Boolean
    ) {
        progressStore.save(
            RecovaProgress(
                sessionId = sessionId,
                productName = productName,
                mandate = currentMandate,
                destination = currentDestination,
                bankLogoUrl = bankLogoUrl,
                paymentType = paymentType,
                linkedBankCount = linkedBankCount,
                transferConfirmed = transferConfirmed
            )
        )
    }

    fun authorize() {
        val currentMandate = mandate ?: return
        val existingDestination = destination

        // Going back from Transfer and authorising the same account reuses its transfer details.
        if (existingDestination != null && authorizedBank == bankForm) {
            step = RecovaStep.TRANSFER
            return
        }

        coroutineScope.launch {
            isAuthorizing = true
            repository.createMicroDepositMandate(
                secretKey = context.secretKey,
                request = bankForm.toRequest(currentMandate, sessionId)
            ).onSuccess { transfer ->
                destination = transfer
                authorizedBank = bankForm
                bankLogoUrl = bankForm.bank?.logoUrl
                paymentType = recovaPaymentType(linkedBankCount)
                isResumed = false
                saveProgress(currentMandate, transfer, transferConfirmed = false)
                step = RecovaStep.TRANSFER
            }.onFailure { error ->
                toastState.show(error.message ?: "We couldn't authorise your mandate. Please try again.")
            }
            isAuthorizing = false
        }
    }

    fun confirmTransfer() {
        val currentMandate = mandate
        val currentDestination = destination
        linkedBankCount += 1
        if (currentMandate != null && currentDestination != null) {
            saveProgress(currentMandate, currentDestination, transferConfirmed = true)
        }
        // The mandate is set up once the customer confirms the transfer.
        updateSessionStatus(Status.COMPLETED)
        step = RecovaStep.COMPLETE
    }

    fun linkAnotherAccount() {
        // Keep the contact details; the account being linked is new.
        bankForm = RecovaBankForm(email = bankForm.email, address = bankForm.address)
        step = RecovaStep.CHOOSE_METHOD
    }

    fun finishModule() {
        progressStore.clear()
        onComplete(SessionResult.Success(context.sessionId))
    }

    LaunchedEffect(step) {
        when (step) {
            RecovaStep.CREATE_MANDATE ->
                if (products.isEmpty() && !isLoadingProducts) loadProducts()
            RecovaStep.ADD_BANK ->
                if (banks.isEmpty() && !isLoadingBanks) loadBanks()
            else -> Unit
        }
    }

    // A restored step can outlive the in-memory mandate; there's nothing to show without it.
    val activeMandate = mandate
    val activeDestination = destination
    val activeStep = when {
        activeMandate == null && step >= RecovaStep.MANDATE_HISTORY -> RecovaStep.INTRO
        activeDestination == null && step >= RecovaStep.TRANSFER -> RecovaStep.INTRO
        else -> step
    }

    fun leaveTransfer() {
        if (isResumed) onCancel() else step = RecovaStep.CONFIRMATION
    }

    BackHandler {
        when (activeStep) {
            RecovaStep.INTRO -> onCancel()
            RecovaStep.CREATE_MANDATE -> if (!isSubmitting) step = RecovaStep.INTRO
            RecovaStep.MANDATE_HISTORY -> step = RecovaStep.CREATE_MANDATE
            RecovaStep.CHOOSE_METHOD -> step = RecovaStep.MANDATE_HISTORY
            RecovaStep.ADD_BANK -> step = RecovaStep.CHOOSE_METHOD
            RecovaStep.CONFIRMATION -> if (!isAuthorizing) step = RecovaStep.ADD_BANK
            RecovaStep.TRANSFER -> leaveTransfer()
            // The complete screen uses its buttons.
            RecovaStep.COMPLETE -> Unit
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (activeStep) {
            RecovaStep.INTRO -> RecovaIntroScreen(
                businessName = businessName,
                isDevelopment = isDevelopment,
                onProceed = {
                    updateSessionStatus(Status.PENDING)
                    step = RecovaStep.CREATE_MANDATE
                },
                onDismiss = onCancel
            )

            RecovaStep.CREATE_MANDATE -> CreateMandateScreen(
                form = mandateForm,
                onFormChange = { mandateForm = it },
                products = products,
                isLoadingProducts = isLoadingProducts,
                productsFailed = productsFailed,
                isSubmitting = isSubmitting,
                isDevelopment = isDevelopment,
                onRetryProducts = { loadProducts() },
                onBack = { if (!isSubmitting) step = RecovaStep.INTRO },
                onSubmit = { createMandate() }
            )

            RecovaStep.MANDATE_HISTORY -> activeMandate?.let {
                MandateHistoryScreen(
                    mandate = it,
                    productName = productName,
                    repayments = repayments,
                    isDevelopment = isDevelopment,
                    onAuthorize = { step = RecovaStep.CHOOSE_METHOD },
                    onBack = { step = RecovaStep.CREATE_MANDATE }
                )
            }

            RecovaStep.CHOOSE_METHOD -> ChooseMethodScreen(
                isDevelopment = isDevelopment,
                onMicroDeposit = { step = RecovaStep.ADD_BANK },
                onBack = { step = RecovaStep.MANDATE_HISTORY }
            )

            RecovaStep.ADD_BANK -> AddBankScreen(
                form = bankForm,
                onFormChange = { bankForm = it },
                banks = banks,
                isLoadingBanks = isLoadingBanks,
                banksFailed = banksFailed,
                paymentType = recovaPaymentType(linkedBankCount),
                isDevelopment = isDevelopment,
                onRetryBanks = { loadBanks() },
                onBack = { step = RecovaStep.CHOOSE_METHOD },
                onProceed = { step = RecovaStep.CONFIRMATION }
            )

            RecovaStep.CONFIRMATION -> activeMandate?.let {
                MandateConfirmationScreen(
                    businessName = businessName,
                    mandate = it,
                    productName = productName,
                    isAuthorizing = isAuthorizing,
                    isDevelopment = isDevelopment,
                    onAuthorize = { authorize() },
                    onBack = { if (!isAuthorizing) step = RecovaStep.ADD_BANK }
                )
            }

            RecovaStep.TRANSFER -> activeDestination?.let {
                MandateTransferScreen(
                    businessName = businessName,
                    outstandingBalance = activeMandate?.outstandingBalance,
                    destination = it,
                    bankLogoUrl = bankLogoUrl,
                    paymentType = paymentType,
                    secondaryButtonLabel = if (isResumed) "Cancel" else "Go Back",
                    isDevelopment = isDevelopment,
                    onCopied = { toastState.show("Account number copied") },
                    onMoneySent = { confirmTransfer() },
                    onSecondary = { leaveTransfer() }
                )
            }

            // Close ends the module; the coordinator then opens the next one or returns Success.
            RecovaStep.COMPLETE -> RecovaCompleteScreen(
                isDevelopment = isDevelopment,
                onClose = { finishModule() },
                onLinkMoreAccounts = { linkAnotherAccount() }
            )
        }

        IdentityToastHost(toastState = toastState)
    }
}
