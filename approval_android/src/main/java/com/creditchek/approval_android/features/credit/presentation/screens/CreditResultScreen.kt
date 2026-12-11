package com.creditchek.approval_android.features.credit.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditchek.approval_android.core.session.DevelopmentDecoration
import com.creditchek.approval_android.core.shared.components.ApprovalButton
import com.creditchek.approval_android.core.shared.components.ApprovalFailureBadge
import com.creditchek.approval_android.core.shared.components.ApprovalSuccessBadge
import com.creditchek.approval_android.core.shared.components.FailureBadgeSymbol
import com.creditchek.approval_android.core.shared.components.PoweredByCreditChek
import com.creditchek.approval_android.core.theme.ApprovalCanvas
import com.creditchek.approval_android.core.theme.ApprovalTextPrimary
import com.creditchek.approval_android.core.theme.ApprovalTextSecondary

/** Credit step 4 — "Analysis Done!" or "Oops! Record Not Found" (web: credit/successful, credit/failed). */
@Composable
internal fun CreditResultScreen(
    isSuccess: Boolean,
    serverMessage: String?,
    isDevelopment: Boolean,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ApprovalCanvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isDevelopment) {
            Spacer(modifier = Modifier.height(8.dp))
            DevelopmentDecoration(modifier = Modifier.align(Alignment.End))
        }

        Spacer(modifier = Modifier.weight(1f))

        if (isSuccess) {
            ApprovalSuccessBadge()
        } else {
            ApprovalFailureBadge(symbol = FailureBadgeSymbol.CROSS)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (isSuccess) "Analysis Done!" else "Oops!\nRecord Not Found",
            fontSize = 22.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = ApprovalTextPrimary
        )

        if (!isSuccess && !serverMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = serverMessage,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center,
                color = ApprovalTextSecondary
            )
        }

        Spacer(modifier = Modifier.weight(1.4f))

        ApprovalButton(text = "Close and return Home", onClick = onClose)

        Spacer(modifier = Modifier.height(20.dp))
        PoweredByCreditChek()
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun CreditResultSuccessPreview() {
    CreditResultScreen(isSuccess = true, serverMessage = null, isDevelopment = false, onClose = {})
}

@Preview(showBackground = true)
@Composable
private fun CreditResultNotFoundPreview() {
    CreditResultScreen(isSuccess = false, serverMessage = null, isDevelopment = false, onClose = {})
}
