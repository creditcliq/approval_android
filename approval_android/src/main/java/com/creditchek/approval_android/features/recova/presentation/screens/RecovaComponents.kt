package com.creditchek.approval_android.features.recova.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditchek.approval_android.core.shared.components.FormCardShape
import com.creditchek.approval_android.core.theme.ApprovalHint
import com.creditchek.approval_android.core.theme.ApprovalTextPrimary
import com.creditchek.approval_android.core.theme.ApprovalTextSecondary
import com.creditchek.approval_android.core.theme.LocalApprovalThemeConfig
import com.creditchek.approval_android.core.theme.PrimaryButtonShape
import com.creditchek.approval_android.features.recova.data.models.RecovaMandate
import com.creditchek.approval_android.features.recova.presentation.capitalizeWords
import com.creditchek.approval_android.features.recova.presentation.formatNaira
import com.creditchek.approval_android.features.recova.presentation.mandateDate

/** Button for the brand-coloured screens: white fill, or brand fill with a white border. */
@Composable
internal fun RecovaBrandButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    outlined: Boolean = false
) {
    val primaryColor = LocalApprovalThemeConfig.current.primaryColor
    Button(
        onClick = onClick,
        shape = PrimaryButtonShape,
        border = if (outlined) BorderStroke(1.dp, Color.White) else null,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (outlined) primaryColor else Color.White,
            contentColor = if (outlined) Color.White else primaryColor
        ),
        elevation = ButtonDefaults.buttonElevation(0.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Text(text = text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** The "Create Mandate | Mandate History" indicator. It shows progress and isn't tappable, as on web. */
@Composable
internal fun MandateTabs(
    selectedIndex: Int,
    modifier: Modifier = Modifier
) {
    val primaryColor = LocalApprovalThemeConfig.current.primaryColor
    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("Create Mandate", "Mandate History").forEachIndexed { index, label ->
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = label,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = ApprovalTextPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(if (index == selectedIndex) primaryColor else ApprovalHint)
                    )
                }
            }
        }
    }
}

/** A white card of label / value pairs in two columns (web: #mandateSummary). */
@Composable
internal fun MandateSummaryCard(
    rows: List<Pair<String, String>>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White, FormCardShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        rows.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEach { (label, value) ->
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = label,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = ApprovalTextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = value, fontSize = 13.sp, color = ApprovalTextSecondary)
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

/**
 * The summary rows shared by Mandate History and Confirmation. Web's fixed "Status" and
 * "Advanced Notice" values are left out, because no API returns them. A resumed session
 * has no BVN (it isn't saved), so that row drops out.
 */
internal fun mandateSummaryRows(
    mandate: RecovaMandate,
    productName: String
): List<Pair<String, String>> = buildList {
    add("Product Name" to productName.ifBlank { "---" })
    mandate.bvn?.takeIf { it.isNotBlank() }?.let { add("BVN" to it) }
    add("Amount Due" to formatNaira(mandate.totalAmountDue))
    add("Creation Date" to mandateDate(mandate.createdAt))
    add("Start Date" to mandateDate(mandate.startDate))
    add("End Date" to mandateDate(mandate.endDate))
    add("Collection Mode" to capitalizeWords(mandate.collectionMode))
    add("Mandate Type" to capitalizeWords(mandate.mandateType))
    add("Total Outstanding" to formatNaira(mandate.outstandingBalance))
    add("Debit Type" to capitalizeWords(mandate.debitType))
}
