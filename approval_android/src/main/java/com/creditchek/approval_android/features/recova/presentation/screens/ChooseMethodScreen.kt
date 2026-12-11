package com.creditchek.approval_android.features.recova.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditchek.approval_android.core.session.DevelopmentDecoration
import com.creditchek.approval_android.core.shared.components.ApprovalHeader
import com.creditchek.approval_android.core.shared.components.FormCardShape
import com.creditchek.approval_android.core.shared.components.PoweredByCreditChek
import com.creditchek.approval_android.core.theme.ApprovalCanvas
import com.creditchek.approval_android.core.theme.ApprovalTextPrimary
import com.creditchek.approval_android.core.theme.ApprovalTextSecondary
import com.creditchek.approval_android.core.theme.LocalApprovalThemeConfig

/**
 * Recova step 4 — choose how to authorise (web: recova/chooseMethod).
 * Only micro-deposit works today. E-signature has no API, so it's shown as coming soon.
 */
@Composable
internal fun ChooseMethodScreen(
    isDevelopment: Boolean,
    onMicroDeposit: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ApprovalCanvas)
    ) {
        ApprovalHeader(title = "Choose Authorization Method", isBack = true, onClose = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            if (isDevelopment) {
                DevelopmentDecoration(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .align(Alignment.End)
                )
            }

            Spacer(modifier = Modifier.height(if (isDevelopment) 0.dp else 12.dp))

            AuthorizationMethodCard(
                icon = Icons.Default.AccountBalance,
                title = "Authorize via Micro-Deposit",
                description = "Make a transfer of a token amount to complete e Mandate setup",
                onClick = onMicroDeposit
            )

            AuthorizationMethodCard(
                icon = Icons.Default.Draw,
                title = "Authorize via eSignature",
                description = "Upload or sign with your signature matching the record with your bank to complete setup",
                badge = "Coming soon",
                onClick = null
            )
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
private fun AuthorizationMethodCard(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: (() -> Unit)?,
    badge: String? = null
) {
    val primaryColor = LocalApprovalThemeConfig.current.primaryColor
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, FormCardShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier.alpha(0.6f))
            .padding(20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(primaryColor.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = primaryColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = ApprovalTextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = ApprovalTextSecondary
            )
            badge?.let {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = it,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = primaryColor
                )
            }
        }
        if (onClick != null) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(primaryColor, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ChooseMethodScreenPreview() {
    ChooseMethodScreen(isDevelopment = false, onMicroDeposit = {}, onBack = {})
}
