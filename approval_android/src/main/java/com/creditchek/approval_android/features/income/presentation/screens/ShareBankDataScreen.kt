package com.creditchek.approval_android.features.income.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditchek.approval_android.core.session.DevelopmentDecoration
import com.creditchek.approval_android.core.shared.components.ApprovalButton
import com.creditchek.approval_android.core.shared.components.ApprovalHeader
import com.creditchek.approval_android.core.shared.components.FormCardShape
import com.creditchek.approval_android.core.shared.components.PoweredByCreditChek
import com.creditchek.approval_android.core.theme.ApprovalCanvas
import com.creditchek.approval_android.core.theme.ApprovalHint
import com.creditchek.approval_android.core.theme.ApprovalInputBorder
import com.creditchek.approval_android.core.theme.ApprovalSuccess
import com.creditchek.approval_android.core.theme.ApprovalTextPrimary
import com.creditchek.approval_android.core.theme.ApprovalTextSecondary
import com.creditchek.approval_android.core.theme.LocalApprovalThemeConfig

/**
 * Income step 3 — choose how to share bank data (web: income/shareData).
 * Only the PDF upload works today; Open Banking is shown as coming soon,
 * since the web widget removed it.
 */
@Composable
internal fun ShareBankDataScreen(
    businessName: String,
    isDevelopment: Boolean,
    onBack: () -> Unit,
    onProceed: () -> Unit,
    onDecline: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ApprovalCanvas)
    ) {
        ApprovalHeader(
            title = "Share your Bank Data",
            isBack = true,
            onClose = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            if (isDevelopment) {
                Spacer(modifier = Modifier.height(8.dp))
                DevelopmentDecoration(modifier = Modifier.align(Alignment.End))
            }
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "To boost your chance of approving your credit, kindly share your bank account transaction statement with $businessName securely.",
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = ApprovalTextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, FormCardShape)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(ApprovalInputBorder, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Select Preferred Method",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = ApprovalTextPrimary
                    )
                }

                MethodOption(
                    label = "Upload PDF bank statement",
                    selected = true,
                    enabled = true
                )
                MethodOption(
                    label = "Connect with OpenBanking",
                    selected = false,
                    enabled = false,
                    badge = "Coming soon"
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            ApprovalButton(text = "Proceed", onClick = onProceed)
            Spacer(modifier = Modifier.height(10.dp))
            ApprovalButton(text = "Decline", onClick = onDecline, isSecondary = true)

            Spacer(modifier = Modifier.height(24.dp))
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
}

@Composable
private fun MethodOption(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    badge: String? = null
) {
    val theme = LocalApprovalThemeConfig.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            enabled = enabled,
            colors = RadioButtonDefaults.colors(
                selectedColor = ApprovalSuccess,
                unselectedColor = ApprovalSuccess,
                disabledUnselectedColor = ApprovalHint
            )
        )
        Text(
            text = label,
            fontSize = 14.sp,
            color = if (enabled) ApprovalTextPrimary else ApprovalHint,
            modifier = Modifier.padding(start = 4.dp)
        )
        if (badge != null) {
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .background(theme.primaryColor.copy(alpha = 0.12f), RoundedCornerShape(100.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = badge,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = theme.primaryColor
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ShareBankDataScreenPreview() {
    ShareBankDataScreen(
        businessName = "Acme Lending",
        isDevelopment = false,
        onBack = {},
        onProceed = {},
        onDecline = {}
    )
}
