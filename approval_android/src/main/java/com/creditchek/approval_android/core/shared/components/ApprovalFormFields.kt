package com.creditchek.approval_android.core.shared.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditchek.approval_android.core.theme.ApprovalDanger
import com.creditchek.approval_android.core.theme.ApprovalField
import com.creditchek.approval_android.core.theme.ApprovalHint
import com.creditchek.approval_android.core.theme.ApprovalTextPrimary
import com.creditchek.approval_android.core.theme.ApprovalTextSecondary
import com.creditchek.approval_android.core.theme.InputFieldShape
import com.creditchek.approval_android.core.theme.LocalApprovalThemeConfig
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// ==========================================
// 📝 Card-style form fields
// Used by the Income (and later Credit / Recova) screens:
// a bold label with a red "*" when required, then a white card
// holding a grey, borderless input.
// ==========================================

val FormCardShape = RoundedCornerShape(10.dp)

@Composable
fun FormFieldLabel(
    label: String,
    isRequired: Boolean,
    modifier: Modifier = Modifier,
    color: Color = ApprovalTextPrimary
) {
    Text(
        text = buildAnnotatedString {
            append(label)
            if (isRequired) {
                withStyle(SpanStyle(color = ApprovalDanger)) { append("*") }
            }
        },
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = color,
        modifier = modifier
    )
}

@Composable
fun FormFieldCard(
    label: String?,
    modifier: Modifier = Modifier,
    isRequired: Boolean = true,
    labelColor: Color = ApprovalTextPrimary,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (!label.isNullOrBlank()) {
            FormFieldLabel(label = label, isRequired = isRequired, color = labelColor)
            Spacer(modifier = Modifier.height(8.dp))
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, FormCardShape)
                .padding(12.dp),
            content = content
        )
    }
}

@Composable
fun CardTextField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingIcon: ImageVector? = null,
    trailingTint: Color? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    readOnly: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    isError: Boolean = false
) {
    val theme = LocalApprovalThemeConfig.current

    val leading: (@Composable () -> Unit)? = leadingContent ?: leadingIcon?.let { icon ->
        @Composable {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = theme.primaryColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }

    val trailing: (@Composable () -> Unit)? = trailingContent ?: trailingIcon?.let { icon ->
        @Composable {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = trailingTint ?: theme.primaryColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            readOnly = readOnly,
            enabled = enabled,
            singleLine = true,
            placeholder = { Text(text = hint, fontSize = 14.sp, color = ApprovalHint) },
            leadingIcon = leading,
            trailingIcon = trailing,
            shape = InputFieldShape,
            isError = isError,
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ApprovalField,
                unfocusedContainerColor = ApprovalField,
                disabledContainerColor = ApprovalField,
                errorContainerColor = ApprovalField,
                focusedBorderColor = theme.primaryColor,
                unfocusedBorderColor = Color.Transparent,
                disabledBorderColor = Color.Transparent,
                errorBorderColor = ApprovalDanger,
                cursorColor = theme.primaryColor,
                focusedTextColor = ApprovalTextPrimary,
                unfocusedTextColor = ApprovalTextPrimary,
                disabledTextColor = ApprovalTextSecondary
            )
        )

        // Read-only fields (dropdowns, date pickers) open on tap anywhere in the field.
        if (readOnly && enabled && onClick != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClick
                    )
            )
        }
    }
}

/** Single-choice dropdown. The menu shows a checkbox per option, as in the design. */
@Composable
fun CardDropdownField(
    value: String,
    options: List<String>,
    hint: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val theme = LocalApprovalThemeConfig.current
    val density = LocalDensity.current
    var expanded by remember { mutableStateOf(false) }
    var fieldWidth by remember { mutableStateOf<Dp>(0.dp) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { fieldWidth = with(density) { it.size.width.toDp() } }
    ) {
        CardTextField(
            value = value,
            onValueChange = {},
            hint = hint,
            readOnly = true,
            enabled = enabled,
            trailingIcon = Icons.Default.ArrowDropDown,
            trailingTint = ApprovalTextPrimary,
            onClick = { expanded = true }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .width(fieldWidth)
                .background(Color.White)
        ) {
            options.forEach { option ->
                val isSelected = option == value
                DropdownMenuItem(
                    text = {
                        Text(text = option, fontSize = 14.sp, color = ApprovalTextSecondary)
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = if (isSelected) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                            contentDescription = null,
                            tint = if (isSelected) theme.primaryColor else ApprovalHint,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

/**
 * Date field showing dd/MM/yyyy. By default only past or present dates can be picked;
 * pass [isDateSelectable] and [initialDateMillis] for forward-looking dates.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardDateField(
    value: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    hint: String = "Select Date",
    enabled: Boolean = true,
    initialDateMillis: Long? = null,
    isDateSelectable: (utcMillis: Long) -> Boolean = { it <= System.currentTimeMillis() }
) {
    val theme = LocalApprovalThemeConfig.current
    var showPicker by remember { mutableStateOf(false) }

    if (showPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = parseDisplayDate(value)
                ?: initialDateMillis
                ?: (System.currentTimeMillis() - 20L * 365 * 24 * 60 * 60 * 1000),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    isDateSelectable(utcTimeMillis)
            }
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            shape = RoundedCornerShape(16.dp),
            colors = DatePickerDefaults.colors(containerColor = Color.White),
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { onDateSelected(formatDisplayDate(it)) }
                        showPicker = false
                    }
                ) {
                    Text("OK", color = theme.primaryColor, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text("Cancel", color = ApprovalTextSecondary)
                }
            }
        ) {
            DatePicker(
                state = pickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = Color.White,
                    selectedDayContainerColor = theme.primaryColor,
                    todayDateBorderColor = theme.primaryColor
                )
            )
        }
    }

    CardTextField(
        value = value,
        onValueChange = {},
        hint = hint,
        modifier = modifier,
        readOnly = true,
        enabled = enabled,
        trailingIcon = Icons.Default.DateRange,
        onClick = { showPicker = true }
    )
}

// ── Date helpers (dd/MM/yyyy, UTC so the picked day never shifts) ──

private const val DISPLAY_DATE_PATTERN = "dd/MM/yyyy"

fun formatDisplayDate(utcMillis: Long): String =
    SimpleDateFormat(DISPLAY_DATE_PATTERN, Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(utcMillis))

fun parseDisplayDate(value: String): Long? = runCatching {
    SimpleDateFormat(DISPLAY_DATE_PATTERN, Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
        isLenient = false
    }.parse(value.trim())?.time
}.getOrNull()

/** "01/10/2000" → "2000-10-01". Returns "" when the value isn't a valid date. */
fun displayToIsoDate(value: String): String = parseDisplayDate(value)?.let { millis ->
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(millis))
}.orEmpty()

/** "2000-10-01" or "2000-10-01T00:00:00Z" → "01/10/2000". Values already in dd/MM/yyyy pass through. */
fun isoToDisplayDate(value: String?): String {
    val raw = value?.trim().orEmpty()
    if (raw.isEmpty()) return ""
    if (raw.contains("/")) return raw
    return runCatching {
        val iso = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
            isLenient = false
        }
        formatDisplayDate(iso.parse(raw.take(10))!!.time)
    }.getOrDefault("")
}
