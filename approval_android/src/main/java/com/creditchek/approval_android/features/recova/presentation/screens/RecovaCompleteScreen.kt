package com.creditchek.approval_android.features.recova.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditchek.approval_android.core.session.DevelopmentDecoration
import com.creditchek.approval_android.core.shared.components.ApprovalSuccessBadge
import com.creditchek.approval_android.core.theme.LocalApprovalThemeConfig

/** Recova step 8 — done (web: recova/complete). */
@Composable
internal fun RecovaCompleteScreen(
    isDevelopment: Boolean,
    onClose: () -> Unit,
    onLinkMoreAccounts: () -> Unit
) {
    val theme = LocalApprovalThemeConfig.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.primaryColor)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Don't reload this page or click the back button.",
                fontSize = 14.sp,
                color = Color.White
            )
        }

        if (isDevelopment) {
            DevelopmentDecoration(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .align(Alignment.End)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        ApprovalSuccessBadge()
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Your direct debit setup is completed!",
            fontSize = 24.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "The first debit on your account will be made after 24 hours waiting period elapses",
            fontSize = 15.sp,
            lineHeight = 21.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.weight(1f))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            RecovaBrandButton(text = "Close", outlined = true, onClick = onClose)
            RecovaBrandButton(text = "Link More Accounts", onClick = onLinkMoreAccounts)
        }
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun RecovaCompleteScreenPreview() {
    RecovaCompleteScreen(isDevelopment = false, onClose = {}, onLinkMoreAccounts = {})
}
