package com.creditchek.approval_android.features.income.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditchek.approval_android.core.session.DevelopmentDecoration
import com.creditchek.approval_android.core.shared.components.ApprovalButton
import com.creditchek.approval_android.core.shared.components.ApprovalFailureBadge
import com.creditchek.approval_android.core.shared.components.ApprovalSuccessBadge
import com.creditchek.approval_android.core.shared.components.PoweredByCreditChek
import com.creditchek.approval_android.core.theme.ApprovalDanger
import com.creditchek.approval_android.core.theme.ApprovalSuccessDark
import com.creditchek.approval_android.core.theme.ApprovalSuccessRingLight
import com.creditchek.approval_android.core.theme.ApprovalTextPrimary
import com.creditchek.approval_android.core.theme.ApprovalTextSecondary

/**
 * Income step 5 — upload result (web: income/successful, income/failed).
 * "Yes" uploads another statement (or retries); "No" finishes the module.
 */
@Composable
internal fun StatementResultScreen(
    isSuccess: Boolean,
    serverMessage: String?,
    isDevelopment: Boolean,
    onYes: () -> Unit,
    onNo: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isDevelopment) {
            Spacer(modifier = Modifier.height(8.dp))
            DevelopmentDecoration(modifier = Modifier.align(Alignment.End))
        }

        Spacer(modifier = Modifier.weight(3f))

        if (isSuccess) ApprovalSuccessBadge() else ApprovalFailureBadge()

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = if (isSuccess) "Bank Statement Uploaded Successfully" else "Bank Statement Upload Failed",
            fontSize = 24.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = ApprovalTextPrimary
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (!isSuccess && !serverMessage.isNullOrBlank()) {
            Text(
                text = serverMessage,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                color = ApprovalDanger
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Text(
            text = if (isSuccess) {
                "Do you want to upload another statement from your other listed banks?"
            } else {
                "Please try uploading again or try another statement from your other listed banks."
            },
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
            color = ApprovalTextSecondary
        )

        Spacer(modifier = Modifier.weight(4f))

        ApprovalButton(text = "Yes", onClick = onYes)
        Spacer(modifier = Modifier.height(10.dp))
        ApprovalButton(text = "No", onClick = onNo, isSecondary = true)

        Spacer(modifier = Modifier.height(20.dp))
        PoweredByCreditChek()
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun StatementResultSuccessPreview() {
    StatementResultScreen(isSuccess = true, serverMessage = null, isDevelopment = false, onYes = {}, onNo = {})
}

@Preview(showBackground = true)
@Composable
private fun StatementResultFailedPreview() {
    StatementResultScreen(
        isSuccess = false,
        serverMessage = "Statement could not be read",
        isDevelopment = false,
        onYes = {},
        onNo = {}
    )
}
