package com.creditchek.approval_android.features.income.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.creditchek.approval_android.core.session.DevelopmentDecoration
import com.creditchek.approval_android.core.shared.components.ApprovalButton
import com.creditchek.approval_android.core.shared.components.ApprovalHeader
import com.creditchek.approval_android.core.shared.components.ApprovalProcessingOverlay
import com.creditchek.approval_android.core.shared.components.CardTextField
import com.creditchek.approval_android.core.shared.components.DashedBorderCard
import com.creditchek.approval_android.core.shared.components.FormFieldCard
import com.creditchek.approval_android.core.shared.components.PoweredByCreditChek
import com.creditchek.approval_android.core.theme.ApprovalCanvas
import com.creditchek.approval_android.core.theme.ApprovalDanger
import com.creditchek.approval_android.core.theme.ApprovalField
import com.creditchek.approval_android.core.theme.ApprovalHint
import com.creditchek.approval_android.core.theme.ApprovalInputBorder
import com.creditchek.approval_android.core.theme.ApprovalSuccess
import com.creditchek.approval_android.core.theme.ApprovalTextPrimary
import com.creditchek.approval_android.core.theme.ApprovalTextSecondary
import com.creditchek.approval_android.core.theme.LocalApprovalThemeConfig
import com.creditchek.approval_android.features.income.data.models.Bank
import com.creditchek.approval_android.features.income.presentation.StatementUploadState

/** Income step 4 — upload a bank statement PDF (web: income/uploadStatement). */
@Composable
internal fun UploadStatementScreen(
    state: StatementUploadState,
    onStateChange: (StatementUploadState) -> Unit,
    isNigeria: Boolean,
    banks: List<Bank>,
    isBanksLoading: Boolean,
    banksError: String?,
    isUploading: Boolean,
    isDevelopment: Boolean,
    isResolvingAccountName: Boolean = false,
    accountNameError: String? = null,
    onRetryBanks: () -> Unit,
    onPickFile: () -> Unit,
    onBack: () -> Unit,
    onUpload: () -> Unit
) {
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showPassword by remember { mutableStateOf(false) }
    val editable = !isUploading

    fun update(change: StatementUploadState.() -> StatementUploadState) {
        errorMessage = null
        onStateChange(state.change())
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ApprovalCanvas)
        ) {
            ApprovalHeader(
                title = "Upload Bank Statement",
                isBack = true,
                onClose = { if (!isUploading) onBack() }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (isDevelopment) {
                    DevelopmentDecoration(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .align(Alignment.End)
                    )
                }

                Text(
                    text = "Upload and attach your bank account statement",
                    fontSize = 14.sp,
                    color = ApprovalTextPrimary,
                    modifier = Modifier.padding(top = if (isDevelopment) 0.dp else 12.dp)
                )

                AccountTypeTabs(
                    selected = state.accountType,
                    enabled = editable,
                    onSelect = { update { copy(accountType = it) } }
                )

                if (isNigeria) {
                    BankPicker(
                        banks = banks,
                        selected = state.selectedBank,
                        isLoading = isBanksLoading,
                        error = banksError,
                        enabled = editable,
                        onRetry = onRetryBanks,
                        onSelect = { update { copy(selectedBank = it) } }
                    )
                } else {
                    FormFieldCard(label = "Bank Name") {
                        CardTextField(
                            value = state.otherBankName,
                            onValueChange = { update { copy(otherBankName = it) } },
                            hint = "Enter your bank name",
                            leadingIcon = Icons.Default.AccountBalance,
                            enabled = editable,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                        )
                    }
                }

                FormFieldCard(label = "Account Number") {
                    CardTextField(
                        value = state.accountNumber,
                        onValueChange = { input ->
                            val maxLength = if (isNigeria) 10 else 20
                            if (input.length <= maxLength && input.all { it.isDigit() }) {
                                update { copy(accountNumber = input) }
                            }
                        },
                        hint = "Enter Account Number",
                        enabled = editable,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }

                // Account name comes from the backend name enquiry as soon as a bank is picked and the
                // 10th digit is entered (see IncomeFlowNavigator). A found name is locked; if the lookup
                // fails, or outside Nigeria, the customer types it (as on web: name="accName").
                FormFieldCard(label = "Account Name") {
                    CardTextField(
                        value = state.accountName,
                        onValueChange = { update { copy(accountName = it) } },
                        hint = if (isResolvingAccountName) "Verifying account…" else "Account Name",
                        enabled = editable && !isResolvingAccountName && !state.isAccountNameResolved,
                        trailingContent = @Composable {
                            if (isResolvingAccountName) {
                                CircularProgressIndicator(
                                    color = LocalApprovalThemeConfig.current.primaryColor,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (state.isAccountNameResolved) ApprovalSuccess else ApprovalHint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                    )
                    if (accountNameError != null) {
                        Text(
                            text = accountNameError,
                            fontSize = 12.sp,
                            color = ApprovalDanger,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }

                FormFieldCard(label = "Upload File") {
                    FileDropZone(
                        fileName = state.fileName,
                        enabled = editable,
                        onPick = onPickFile,
                        onClear = { update { copy(fileUri = null, fileName = null) } }
                    )
                }

                FormFieldCard(label = "Password", isRequired = false) {
                    CardTextField(
                        value = state.password,
                        onValueChange = { update { copy(password = it) } },
                        hint = "Enter password to PDF if any",
                        enabled = editable,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingContent = @Composable {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showPassword) "Hide password" else "Show password",
                                    tint = ApprovalHint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    )
                }

                errorMessage?.let {
                    Text(
                        text = it,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ApprovalDanger,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ApprovalButton(
                        text = "Go back",
                        onClick = onBack,
                        isSecondary = true,
                        enabled = editable,
                        modifier = Modifier.weight(1f)
                    )
                    ApprovalButton(
                        text = "Upload statement",
                        isLoading = isUploading,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val problem = state.validate(isNigeria)
                            if (problem != null) errorMessage = problem else onUpload()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                PoweredByCreditChek()
            }
        }

        if (isUploading) {
            ApprovalProcessingOverlay()
        }
    }
}

@Composable
private fun AccountTypeTabs(
    selected: String,
    enabled: Boolean,
    onSelect: (String) -> Unit
) {
    val theme = LocalApprovalThemeConfig.current
    val tabs = listOf(
        StatementUploadState.ACCOUNT_INDIVIDUAL to "Individual Account",
        StatementUploadState.ACCOUNT_CORPORATE to "Corporate Account"
    )

    Row(modifier = Modifier.fillMaxWidth()) {
        tabs.forEach { (key, label) ->
            val isSelected = key == selected
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = enabled) { onSelect(key) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) ApprovalTextPrimary else ApprovalTextSecondary,
                    modifier = Modifier.padding(vertical = 10.dp)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isSelected) 2.dp else 1.dp)
                        .background(if (isSelected) theme.primaryColor else ApprovalInputBorder)
                )
            }
        }
    }
}

/// "Choose Bank" field. Tapping it opens a bottom sheet with a search bar and the bank list
/// (web: income/uploadStatement, #bankSearch + #bankOptions). Same behaviour as iOS: picking a
/// bank closes the sheet and shows it in the field.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BankPicker(
    banks: List<Bank>,
    selected: Bank?,
    isLoading: Boolean,
    error: String?,
    enabled: Boolean,
    onRetry: () -> Unit,
    onSelect: (Bank) -> Unit
) {
    var isSheetShown by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    FormFieldCard(label = "Choose Bank") {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(ApprovalField)
                .clickable(enabled = enabled) {
                    focusManager.clearFocus()
                    isSheetShown = true
                }
                .padding(horizontal = 12.dp)
        ) {
            if (selected != null) {
                AsyncImage(
                    model = selected.logo?.url,
                    contentDescription = null,
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.size(10.dp))
                Text(
                    text = selected.name.orEmpty(),
                    fontSize = 14.sp,
                    color = ApprovalTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            } else {
                Icon(Icons.Default.Search, contentDescription = null, tint = ApprovalHint)
                Spacer(modifier = Modifier.size(10.dp))
                Text(
                    text = "Search for your bank",
                    fontSize = 14.sp,
                    color = ApprovalHint,
                    modifier = Modifier.weight(1f)
                )
            }
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = ApprovalTextPrimary)
        }
    }

    if (isSheetShown) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { isSheetShown = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp),
            containerColor = Color.White
        ) {
            BankSearchSheet(
                banks = banks,
                selected = selected,
                isLoading = isLoading,
                error = error,
                onRetry = onRetry,
                onSelect = { bank ->
                    onSelect(bank)
                    isSheetShown = false
                },
                onClose = { isSheetShown = false }
            )
        }
    }
}

/// Bottom sheet content: title + close, search bar, then the filtered bank list.
@Composable
private fun BankSearchSheet(
    banks: List<Bank>,
    selected: Bank?,
    isLoading: Boolean,
    error: String?,
    onRetry: () -> Unit,
    onSelect: (Bank) -> Unit,
    onClose: () -> Unit
) {
    val theme = LocalApprovalThemeConfig.current
    var query by remember { mutableStateOf("") }
    val trimmed = query.trim()
    // Same rule as web: case-insensitive "name contains query".
    val filtered = remember(banks, trimmed) {
        if (trimmed.isEmpty()) banks else banks.filter { it.name.orEmpty().contains(trimmed, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.85f)
            .padding(horizontal = 20.dp)
            .navigationBarsPadding()
            .imePadding()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Choose Bank",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = ApprovalTextPrimary,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = ApprovalTextSecondary)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        CardTextField(
            value = query,
            onValueChange = { query = it },
            hint = "Search for your bank",
            leadingIcon = Icons.Default.Search
        )

        Spacer(modifier = Modifier.height(14.dp))

        when {
            isLoading -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = theme.primaryColor,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(28.dp)
                )
            }

            error != null -> Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = error, fontSize = 13.sp, color = ApprovalTextSecondary, textAlign = TextAlign.Center)
                TextButton(onClick = onRetry) {
                    Text("Try again", color = theme.primaryColor, fontWeight = FontWeight.SemiBold)
                }
            }

            // Web shows "No options" when nothing matches.
            filtered.isEmpty() -> Text(
                text = if (trimmed.isEmpty()) "No options" else "No banks match “$trimmed”",
                fontSize = 13.sp,
                color = ApprovalTextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            )

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ApprovalField)
            ) {
                items(filtered) { bank ->
                    BankRow(
                        bank = bank,
                        isSelected = selected != null &&
                            bank.code == selected.code && bank.name == selected.name,
                        onClick = { onSelect(bank) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun BankRow(
    bank: Bank,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val theme = LocalApprovalThemeConfig.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isSelected) theme.primaryColor.copy(alpha = 0.12f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        AsyncImage(
            model = bank.logo?.url,
            contentDescription = null,
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
        )
        Spacer(modifier = Modifier.size(10.dp))
        Text(
            text = bank.name.orEmpty(),
            fontSize = 14.sp,
            color = ApprovalTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FileDropZone(
    fileName: String?,
    enabled: Boolean,
    onPick: () -> Unit,
    onClear: () -> Unit
) {
    val theme = LocalApprovalThemeConfig.current

    if (fileName != null) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(ApprovalField, RoundedCornerShape(8.dp))
                .padding(start = 12.dp, top = 6.dp, bottom = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.PictureAsPdf,
                contentDescription = null,
                tint = ApprovalDanger,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.size(10.dp))
            Text(
                text = fileName,
                fontSize = 14.sp,
                color = ApprovalTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onClear, enabled = enabled) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove file",
                    tint = ApprovalTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        return
    }

    DashedBorderCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onPick)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(theme.primaryColor.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CloudUpload,
                    contentDescription = null,
                    tint = theme.primaryColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = theme.primaryColor, fontWeight = FontWeight.SemiBold)) {
                        append("Click to upload")
                    }
                    append(" your statement")
                },
                fontSize = 13.sp,
                color = ApprovalTextSecondary
            )
            Text(text = "OR", fontSize = 11.sp, color = ApprovalHint)
            OutlinedButton(
                onClick = onPick,
                enabled = enabled,
                border = BorderStroke(1.dp, theme.primaryColor),
                shape = RoundedCornerShape(100.dp),
                contentPadding = ButtonDefaults.TextButtonContentPadding,
                modifier = Modifier.height(32.dp)
            ) {
                Text(text = "Browse files", fontSize = 12.sp, color = theme.primaryColor)
            }
            Text(
                text = "Only PDF bank statements are supported",
                fontSize = 11.sp,
                color = ApprovalHint
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 1300)
@Composable
private fun UploadStatementScreenPreview() {
    UploadStatementScreen(
        state = StatementUploadState(accountNumber = "0123456789", accountName = "Ada Obi"),
        onStateChange = {},
        isNigeria = true,
        banks = listOf(Bank(name = "Wema Bank", code = "035"), Bank(name = "Providus Bank", code = "101")),
        isBanksLoading = false,
        banksError = null,
        isUploading = false,
        isDevelopment = false,
        onRetryBanks = {},
        onPickFile = {},
        onBack = {},
        onUpload = {}
    )
}
