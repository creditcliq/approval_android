package com.creditchek.approval_android.core.shared.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditchek.approval_android.core.theme.ApprovalDanger
import com.creditchek.approval_android.core.theme.ApprovalSuccessDark
import com.creditchek.approval_android.core.theme.ApprovalSuccessRingLight
import com.creditchek.approval_android.core.theme.ApprovalTextPrimary
import com.creditchek.approval_android.core.theme.LocalApprovalThemeConfig

// ==========================================
// ✅ / ❌ Result badges and a blocking "processing" overlay,
// shared by the Income and Credit result screens.
// ==========================================

/** Green tick inside a light-green ring. */
@Composable
fun ApprovalSuccessBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(ApprovalSuccessRingLight)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(ApprovalSuccessDark),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

enum class FailureBadgeSymbol { EXCLAMATION, CROSS }

/** Red circle with "!" (Income) or "✕" inside a light-red ring (Credit). */
@Composable
fun ApprovalFailureBadge(
    modifier: Modifier = Modifier,
    symbol: FailureBadgeSymbol = FailureBadgeSymbol.EXCLAMATION
) {
    when (symbol) {
        FailureBadgeSymbol.EXCLAMATION -> Box(
            modifier = modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(ApprovalDanger),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "!", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        FailureBadgeSymbol.CROSS -> Box(
            modifier = modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(ApprovalDanger.copy(alpha = 0.25f))
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(ApprovalDanger),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

/** Dims the screen and blocks taps while a long request runs. */
@Composable
fun ApprovalProcessingOverlay(
    message: String = "Please wait while we process your request"
) {
    val theme = LocalApprovalThemeConfig.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.35f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 40.dp)
                .background(Color.White, RoundedCornerShape(16.dp))
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                color = theme.primaryColor,
                strokeWidth = 3.dp,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = message,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
                color = ApprovalTextPrimary
            )
        }
    }
}
