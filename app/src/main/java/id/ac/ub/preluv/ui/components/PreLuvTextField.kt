package id.ac.ub.preluv.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Shared text input using PreLuv V4 Light/Dark surface tokens and >= 48dp touch height.
 */
@Composable
fun PreLuvTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    errorText: String? = null,
    helperText: String? = null,
    helperColor: Color? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 5,
    textStyle: TextStyle = PreLuvTypography.Body,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    outlineColorOverride: Color? = null,
) {
    val colors = PreLuvColors.current
    val hasError = !errorText.isNullOrBlank()
    val unfocusedBorder = outlineColorOverride ?: colors.borderControl.copy(alpha = if (colors.isDark) 0.55f else 0.72f)
    val focusedBorder = outlineColorOverride ?: colors.actionPrimary

    Column(modifier = modifier.fillMaxWidth()) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = PreLuvTypography.Control,
                color = colors.textPrimary,
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = PreLuvSpacing.MinTouchTarget),
            enabled = enabled,
            readOnly = readOnly,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            textStyle = textStyle.copy(color = colors.textPrimary),
            placeholder = placeholder?.let {
                {
                    Text(
                        text = it,
                        style = PreLuvTypography.Body,
                        color = colors.textSecondary.copy(alpha = 0.78f),
                    )
                }
            },
            isError = hasError,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            shape = RoundedCornerShape(PreLuvRadius.Control),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.surface,
                disabledContainerColor = colors.stage,
                errorContainerColor = colors.surface,
                focusedBorderColor = focusedBorder,
                unfocusedBorderColor = unfocusedBorder,
                disabledBorderColor = colors.borderSubtle,
                errorBorderColor = colors.statusErrorFg,
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary,
                disabledTextColor = colors.textSecondary,
                errorTextColor = colors.textPrimary,
                focusedPlaceholderColor = colors.textSecondary.copy(alpha = 0.78f),
                unfocusedPlaceholderColor = colors.textSecondary.copy(alpha = 0.78f),
                cursorColor = colors.actionPrimary,
            ),
        )

        val message = errorText ?: helperText
        if (!message.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = message,
                style = PreLuvTypography.Caption,
                color = when {
                    hasError -> colors.statusErrorFg
                    helperColor != null -> helperColor
                    else -> colors.textSecondary
                },
            )
        }
    }
}
