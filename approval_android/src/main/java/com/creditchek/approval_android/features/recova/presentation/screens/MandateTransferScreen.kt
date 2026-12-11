package com.creditchek.approval_android.features.recova.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.creditchek.approval_android.core.session.DevelopmentDecoration
import com.creditchek.approval_android.core.shared.components.ApprovalButton
import com.creditchek.approval_android.core.shared.components.ApprovalHeader
import com.creditchek.approval_android.core.shared.components.CardTextField
import com.creditchek.approval_android.core.shared.components.FormFieldCard
import com.creditchek.approval_android.core.shared.components.PoweredByCreditChek
import com.creditchek.approval_android.core.theme.ApprovalCanvas
import com.creditchek.approval_android.core.theme.ApprovalTextPrimary
import com.creditchek.approval_android.core.theme.ApprovalTextSecondary
import com.creditchek.approval_android.core.theme.LocalApprovalThemeConfig
import com.creditchek.approval_android.features.recova.data.models.TransferDestination
import com.creditchek.approval_android.features.recova.presentation.formatNaira

/**
 * Recova step 7 — the customer sends ₦50 to authorise (web: recova/transfer).
 * "I have sent the money" moves on without an API call: nothing confirms the transfer yet.
 */
@Composable
internal fun MandateTransferScreen(
    businessName: String,
    outstandingBalance: String?,
    destination: TransferDestination,
    bankLogoUrl: String?,
    paymentType: String,
    secondaryButtonLabel: String,
    isDevelopment: Boolean,
    onCopied: () -> Unit,
    onMoneySent: () -> Unit,
    onSecondary: () -> Unit
) {
    val theme = LocalApprovalThemeConfig.current
    val clipboard = LocalClipboardManager.current
    val accountNumber = destination.accountNumber.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ApprovalCanvas)
    ) {
        ApprovalHeader(title = "", isBack = true, onClose = onSecondary)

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

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(theme.primaryColor),
                    contentAlignment = Alignment.Center
                ) {
                    if (!bankLogoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = bankLogoUrl,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Your selected account",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ApprovalTextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Authorize via micro-deposit ($paymentType Account)",
                    fontSize = 20.sp,
                    lineHeight = 26.sp,
                    color = ApprovalTextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Setup Mandate with $businessName for",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = ApprovalTextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = formatNaira(outstandingBalance, maxFractionDigits = 0),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = ApprovalTextPrimary,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(theme.primaryColor, RoundedCornerShape(8.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Please transfer a one-time fee of NGN 50 from your selected mandate account into the bank account below",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                FormFieldCard(label = "Account Number", labelColor = Color.White, isRequired = false) {
                    CardTextField(
                        value = accountNumber,
                        onValueChange = {},
                        hint = "",
                        readOnly = true,
                        trailingContent = {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy account number",
                                tint = theme.primaryColor,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable {
                                        clipboard.setText(AnnotatedString(accountNumber))
                                        onCopied()
                                    }
                            )
                        }
                    )
                }

                FormFieldCard(label = "Bank", labelColor = Color.White, isRequired = false) {
                    CardTextField(
                        value = destination.bankName.orEmpty(),
                        onValueChange = {},
                        hint = "",
                        readOnly = true
                    )
                }
            }

            Text(
                text = "The account is for transfer only",
                fontSize = 14.sp,
                color = ApprovalTextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ApprovalButton(text = "I have sent the money", onClick = onMoneySent)
            ApprovalButton(text = secondaryButtonLabel, isSecondary = true, onClick = onSecondary)
            PoweredByCreditChek()
        }
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun MandateTransferScreenPreview() {
    MandateTransferScreen(
        businessName = "Flintstone",
        outstandingBalance = "500000",
        destination = TransferDestination("2405567816", "Providus Bank"),
        bankLogoUrl = null,
        paymentType = "Primary",
        secondaryButtonLabel = "Go Back",
        isDevelopment = false,
        onCopied = {},
        onMoneySent = {},
        onSecondary = {}
    )
}
