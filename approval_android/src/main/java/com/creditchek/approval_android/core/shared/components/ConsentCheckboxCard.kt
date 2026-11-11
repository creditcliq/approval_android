package com.creditchek.approval_android.core.shared.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditchek.approval_android.core.network.ApiConstants
import com.creditchek.approval_android.core.theme.ApprovalHint
import com.creditchek.approval_android.core.theme.ApprovalTextPrimary
import com.creditchek.approval_android.core.theme.ApprovalTextSecondary
import com.creditchek.approval_android.core.theme.LocalApprovalThemeConfig

/**
 * Dashed card with the CreditChek data-processing consent and a checkbox.
 * Used by the Income and Credit intro / consent screens.
 */
@Composable
fun ConsentCheckboxCard(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalApprovalThemeConfig.current
    val linkStyle = TextLinkStyles(
        style = SpanStyle(color = theme.primaryColor, fontWeight = FontWeight.SemiBold)
    )

    DashedBorderCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Please check this box to confirm:",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = ApprovalTextPrimary
            )

            Row(verticalAlignment = Alignment.Top) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = onCheckedChange,
                    colors = CheckboxDefaults.colors(
                        checkedColor = theme.primaryColor,
                        uncheckedColor = ApprovalHint
                    )
                )
                Text(
                    text = buildAnnotatedString {
                        append("I agree to CreditChek’s ")
                        withLink(LinkAnnotation.Url(ApiConstants.TERMS_AND_CONDITIONS, linkStyle)) {
                            append("terms of use")
                        }
                        append(" and I consent to CreditChek and its third party service providers processing my credit history and report and other personal information in accordance with CreditChek’s ")
                        withLink(LinkAnnotation.Url(ApiConstants.PRIVACY_POLICY, linkStyle)) {
                            append("privacy policy")
                        }
                        append(".")
                    },
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = ApprovalTextSecondary,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }
    }
}
