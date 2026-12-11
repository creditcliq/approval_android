package com.creditchek.approval_android.features.income.presentation

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import com.creditchek.approval_android.features.income.data.IncomeRepository
import com.creditchek.approval_android.features.income.data.models.Bank
import com.creditchek.approval_android.features.income.data.models.NipBank
import com.creditchek.approval_android.features.income.data.models.StatementUploadForm
import com.creditchek.approval_android.features.income.data.models.StatementUploadOutcome
import com.creditchek.approval_android.features.income.presentation.screens.IncomeIntroScreen
import com.creditchek.approval_android.features.income.presentation.screens.IncomePersonalInfoScreen
import com.creditchek.approval_android.features.income.presentation.screens.ShareBankDataScreen
import com.creditchek.approval_android.features.income.presentation.screens.StatementResultScreen
import com.creditchek.approval_android.features.income.presentation.screens.UploadStatementScreen
import kotlinx.coroutines.Dispatchers
import com.creditchek.approval_android.features.identity.data.IdentityRepository
import com.creditchek.approval_android.features.identity.data.models.Service
import com.creditchek.approval_android.features.identity.data.models.Status
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class IncomeStep {
    INTRO,
    PERSONAL_INFO,
    SHARE_DATA,
    UPLOAD_STATEMENT,
    UPLOAD_SUCCESS,
    UPLOAD_FAILED
}

/** Largest statement we'll read into memory and send (20 MB). */
private const val MAX_STATEMENT_BYTES = 20L * 1024 * 1024

/**
 * Income Insight module. Ports customwidget/income:
 * intro → personal information → share data → upload statement → successful | failed.
 *
 * Endpoints: identity/widget/submit (secret key) → borrowerId,
 * digitalassets/bank/get-all (bank list), income/pdf-upload (public key, multipart).
 */
@Composable
fun IncomeFlowNavigator(
    config: ApprovalConfig,
    context: SharedSessionContext,
    onThemeLoaded: (DynamicThemeConfig) -> Unit,
    onComplete: (SessionResult) -> Unit,
    onError: (String) -> Unit,
    onCancel: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val androidContext = LocalContext.current
    val repository = remember(context.environment) { IncomeRepository(context.environment) }
    val sessionRepository = remember(context.environment) { IdentityRepository(context.environment) }

    /** PUT auth/widget-session/{sessionId} with { service, status }, as Identity and Liveness do. Never blocks the customer. */
    fun updateSessionStatus(status: Status) {
        coroutineScope.launch {
            sessionRepository.updateSession(
                sessionId = context.sessionId.ifBlank { config.sessionId },
                secretKey = context.secretKey,
                status = status,
                service = Service.INCOME
            )
        }
    }
    val toastState = rememberToastState()
    val theme = LocalApprovalThemeConfig.current

    val isDevelopment = context.environment.isDevelopment
    val isLongForm = context.isLongIncomeForm
    val businessName = context.businessName.ifBlank { theme.businessName }

    var step by rememberSaveable { mutableStateOf(IncomeStep.INTRO) }
    var consentAccepted by remember { mutableStateOf(false) }

    var personalInfo by remember {
        mutableStateOf(IncomePersonalInfo.fromPrefill(config.userData, isDevelopment))
    }
    var isSubmitting by remember { mutableStateOf(false) }
    var borrowerId by remember { mutableStateOf<String?>(null) }

    var uploadState by remember { mutableStateOf(StatementUploadState()) }
    var isUploading by remember { mutableStateOf(false) }
    var uploadFailureMessage by remember { mutableStateOf<String?>(null) }

    var banks by remember { mutableStateOf<List<Bank>>(emptyList()) }
    var isBanksLoading by remember { mutableStateOf(false) }
    var banksError by remember { mutableStateOf<String?>(null) }

    // Account name lookup (bank code → NIP code → bank-name-enquiry), as on iOS.
    var nipBanks by remember { mutableStateOf<List<NipBank>?>(null) }
    var isResolvingAccountName by remember { mutableStateOf(false) }
    var accountNameError by remember { mutableStateOf<String?>(null) }

    fun finishModule() = onComplete(SessionResult.Success(context.sessionId))

    fun loadBanks() {
        if (isBanksLoading) return
        coroutineScope.launch {
            isBanksLoading = true
            banksError = null
            repository.getBanks()
                .onSuccess { banks = it }
                .onFailure { banksError = it.message ?: "We couldn't load the bank list." }
            isBanksLoading = false
        }
    }

    fun submitPersonalInfo() {
        coroutineScope.launch {
            isSubmitting = true
            repository.submitBorrower(
                secretKey = context.secretKey,
                request = personalInfo.toRequest()
            ).onSuccess { id ->
                borrowerId = id
                step = IncomeStep.SHARE_DATA
            }.onFailure { error ->
                toastState.show(error.message ?: "We couldn't save your details. Please try again.")
            }
            isSubmitting = false
        }
    }

    fun uploadStatement() {
        val id = borrowerId
        val fileUri = uploadState.fileUri
        if (id == null) {
            toastState.show("Please complete your personal information first.")
            step = IncomeStep.PERSONAL_INFO
            return
        }
        if (fileUri == null) return

        coroutineScope.launch {
            isUploading = true

            val fileBytes = withContext(Dispatchers.IO) {
                runCatching { readFileBytes(androidContext, fileUri) }
            }.getOrElse {
                isUploading = false
                toastState.show("We couldn't read the selected file. Please choose it again.")
                return@launch
            }
            if (fileBytes.size > MAX_STATEMENT_BYTES) {
                isUploading = false
                toastState.show("This file is too large. Please upload a statement under 20 MB.")
                return@launch
            }

            val isNigeria = personalInfo.isNigeria
            val bank = uploadState.selectedBank
            val form = StatementUploadForm(
                country = personalInfo.country,
                borrowerId = id,
                accountNumber = uploadState.accountNumber.trim(),
                accountName = uploadState.accountName.trim(),
                accountType = uploadState.accountType,
                // Outside Nigeria the web widget sends bank code "001" and the typed bank name.
                bankCode = if (isNigeria) bank?.code.orEmpty() else "001",
                bankName = if (isNigeria && bank != null) {
                    BankNameMapper.resolve(bank, uploadState.accountType, isLongForm)
                } else {
                    uploadState.otherBankName.trim()
                },
                password = uploadState.password.takeIf { it.isNotBlank() }
            )

            repository.uploadStatement(
                publicKey = context.publicKey.ifBlank { config.publicKey },
                form = form,
                fileBytes = fileBytes,
                fileName = uploadState.fileName ?: "statement.pdf"
            ).onSuccess { outcome ->
                when (outcome) {
                    StatementUploadOutcome.Uploaded -> {
                        updateSessionStatus(Status.COMPLETED)
                        uploadFailureMessage = null
                        step = IncomeStep.UPLOAD_SUCCESS
                    }
                    is StatementUploadOutcome.Rejected -> {
                        updateSessionStatus(Status.FAILED)
                        uploadFailureMessage = outcome.message
                        step = IncomeStep.UPLOAD_FAILED
                    }
                }
            }.onFailure { error ->
                toastState.show(error.message ?: "Upload failed. Please try again.")
            }
            isUploading = false
        }
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            uploadState = uploadState.copy(
                fileUri = uri,
                fileName = queryDisplayName(androidContext, uri) ?: "statement.pdf"
            )
        }
    }

    // Load the Nigerian bank list the first time the upload screen opens.
    // "bankCode|accountNumber" when a lookup can run (Nigeria, bank picked, 10 digits), else null.
    // It changes the moment the 10th digit goes in, which starts the lookup below.
    val nameLookupKey = uploadState.selectedBank?.code
        ?.takeIf { personalInfo.isNigeria && it.isNotBlank() && uploadState.accountNumber.length == 10 }
        ?.let { "$it|${uploadState.accountNumber}" }

    // Backend flow: bank `code` → `nip_code` from recova/micro-deposit/bank-list →
    // recova/consent/account/bank-name-enquiry. On failure the field stays open for typing.
    // A new key cancels the previous lookup, so a stale result never lands.
    LaunchedEffect(nameLookupKey) {
        accountNameError = null
        // The bank or account number changed: drop a name that belonged to the old pair.
        if (uploadState.isAccountNameResolved) {
            uploadState = uploadState.copy(accountName = "", isAccountNameResolved = false)
        }
        val key = nameLookupKey
        if (key == null) {
            isResolvingAccountName = false
            return@LaunchedEffect
        }
        val bankCode = key.substringBefore('|')
        val accountNumber = key.substringAfter('|')
        isResolvingAccountName = true
        try {
            if (nipBanks == null) {
                repository.getNipBanks(context.secretKey).onSuccess { nipBanks = it }
            }
            val nipCode = IncomeRepository.nipCodeFor(bankCode, nipBanks.orEmpty())
            if (nipCode == null) {
                accountNameError = "We couldn't verify this bank. Please enter the account name."
                return@LaunchedEffect
            }
            repository.resolveAccountName(context.secretKey, nipCode, accountNumber)
                .onSuccess { name ->
                    uploadState = uploadState.copy(accountName = name, isAccountNameResolved = true)
                }
                .onFailure { error ->
                    val reason = (error.message ?: "Name enquiry not available").trim().trimEnd('.')
                    accountNameError = "$reason. Please enter the account name."
                }
        } finally {
            isResolvingAccountName = false
        }
    }

    LaunchedEffect(step) {
        if (step == IncomeStep.UPLOAD_STATEMENT && personalInfo.isNigeria && banks.isEmpty()) {
            loadBanks()
        }
    }

    BackHandler {
        when (step) {
            IncomeStep.INTRO -> onCancel()
            IncomeStep.PERSONAL_INFO -> if (!isSubmitting) step = IncomeStep.INTRO
            IncomeStep.SHARE_DATA -> step = IncomeStep.PERSONAL_INFO
            IncomeStep.UPLOAD_STATEMENT -> if (!isUploading) step = IncomeStep.SHARE_DATA
            // The result screens use their Yes / No buttons.
            IncomeStep.UPLOAD_SUCCESS, IncomeStep.UPLOAD_FAILED -> Unit
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (step) {
            IncomeStep.INTRO -> IncomeIntroScreen(
                businessName = businessName,
                consentAccepted = consentAccepted,
                isDevelopment = isDevelopment,
                onConsentChange = { consentAccepted = it },
                onAccept = {
                    updateSessionStatus(Status.PENDING)
                    step = IncomeStep.PERSONAL_INFO
                },
                onDismiss = onCancel
            )

            IncomeStep.PERSONAL_INFO -> IncomePersonalInfoScreen(
                form = personalInfo,
                onFormChange = { personalInfo = it },
                isLongForm = isLongForm,
                isLoading = isSubmitting,
                isDevelopment = isDevelopment,
                onBack = { if (!isSubmitting) step = IncomeStep.INTRO },
                onProceed = { submitPersonalInfo() }
            )

            IncomeStep.SHARE_DATA -> ShareBankDataScreen(
                businessName = businessName,
                isDevelopment = isDevelopment,
                onBack = { step = IncomeStep.PERSONAL_INFO },
                onProceed = { step = IncomeStep.UPLOAD_STATEMENT },
                // Declining to share bank data dismisses the verification.
                onDecline = onCancel
            )

            IncomeStep.UPLOAD_STATEMENT -> UploadStatementScreen(
                isResolvingAccountName = isResolvingAccountName,
                accountNameError = accountNameError,
                state = uploadState,
                onStateChange = { uploadState = it },
                isNigeria = personalInfo.isNigeria,
                banks = banks,
                isBanksLoading = isBanksLoading,
                banksError = banksError,
                isUploading = isUploading,
                isDevelopment = isDevelopment,
                onRetryBanks = { loadBanks() },
                onPickFile = { filePicker.launch(arrayOf("application/pdf")) },
                onBack = { step = IncomeStep.SHARE_DATA },
                onUpload = { uploadStatement() }
            )

            IncomeStep.UPLOAD_SUCCESS -> StatementResultScreen(
                isSuccess = true,
                serverMessage = null,
                isDevelopment = isDevelopment,
                onYes = {
                    // Another statement: fresh form, same account type.
                    uploadState = StatementUploadState(accountType = uploadState.accountType)
                    step = IncomeStep.UPLOAD_STATEMENT
                },
                onNo = { finishModule() }
            )

            IncomeStep.UPLOAD_FAILED -> StatementResultScreen(
                isSuccess = false,
                serverMessage = uploadFailureMessage,
                isDevelopment = isDevelopment,
                // Retry keeps the details already entered.
                onYes = { step = IncomeStep.UPLOAD_STATEMENT },
                // Like web, a failed upload still lets the customer continue the flow.
                onNo = { finishModule() }
            )
        }

        IdentityToastHost(toastState = toastState)
    }
}

private fun queryDisplayName(context: Context, uri: Uri): String? = runCatching {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
}.getOrNull()

private fun readFileBytes(context: Context, uri: Uri): ByteArray =
    context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        ?: throw IllegalStateException("Unable to open the selected file")
