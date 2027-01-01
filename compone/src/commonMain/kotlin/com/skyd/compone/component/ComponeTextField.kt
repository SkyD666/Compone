package com.skyd.compone.component

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.material3.TextFieldLabelScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.skyd.compone.ext.getText
import com.skyd.compone.ext.thenIf
import com.skyd.compone.generated.resources.Res
import com.skyd.compone.generated.resources.clear_input_text
import com.skyd.compone.generated.resources.password_visibility_off
import com.skyd.compone.generated.resources.password_visibility_on
import com.skyd.compone.generated.resources.paste
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource


// https://issuetracker.google.com/issues/204502668#comment15
suspend fun FocusRequester.safeRequestFocus(windowInfo: WindowInfo) {
    snapshotFlow { windowInfo.isWindowFocused }.collect { isWindowFocused ->
        if (isWindowFocused) {
            requestFocus()
        }
    }
}

enum class ComponeTextFieldStyle(val value: String) {
    Normal("Normal"),
    Outlined("Outlined");

    companion object {
        fun toEnum(value: String): ComponeTextFieldStyle {
            return if (value == Normal.value) Normal else Outlined
        }
    }
}

val DefaultTrailingIcon: @Composable () -> Unit = {}

// Workaround for material3 1.13.0 where OutlinedTextFieldDefaults.tonalColors() still fills
// containers with OnPrimary instead of transparent (fixed upstream in I79be4).
@Composable
private fun expressiveOutlinedTextFieldColors(): TextFieldColors =
    OutlinedTextFieldDefaults.tonalColors().copy(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        disabledContainerColor = Color.Transparent,
    )

@Composable
private fun defaultTextFieldColors(style: ComponeTextFieldStyle): TextFieldColors =
    if (style == ComponeTextFieldStyle.Normal) {
        TextFieldDefaults.tonalColors()
    } else {
        expressiveOutlinedTextFieldColors()
    }

@Composable
private fun defaultTextFieldShape(style: ComponeTextFieldStyle): Shape =
    if (style == ComponeTextFieldStyle.Normal) {
        TextFieldDefaults.roundedShape
    } else {
        OutlinedTextFieldDefaults.roundedShape
    }

@Composable
fun ComponeTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    label: String = "",
    labelPosition: TextFieldLabelPosition = TextFieldLabelPosition.Inside(),
    enabled: Boolean = true,
    readOnly: Boolean = false,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.Default,
    style: ComponeTextFieldStyle = ComponeTextFieldStyle.Outlined,
    autoRequestFocus: Boolean = true,
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
    isPassword: Boolean = false,
    placeholder: String = "",
    trailingIcon: @Composable (() -> Unit)? = DefaultTrailingIcon,
    errorMessage: String = "",
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    colors: TextFieldColors = defaultTextFieldColors(style),
    shape: Shape = defaultTextFieldShape(style),
) {
    val scope = rememberCoroutineScope()
    var showPassword by rememberSaveable { mutableStateOf(false) }
    val clipboard = LocalClipboard.current
    val focusRequester = remember { FocusRequester() }

    val windowInfo = LocalWindowInfo.current
    LaunchedEffect(windowInfo, autoRequestFocus) {
        if (autoRequestFocus) {
            focusRequester.safeRequestFocus(windowInfo)
        }
    }

    val newModifier = modifier.thenIf(autoRequestFocus) { focusRequester(focusRequester) }
    val newLabel: (@Composable TextFieldLabelScope.() -> Unit)? = if (label.isBlank()) {
        null
    } else {
        { Text(text = label) }
    }
    val newPlaceholder: (@Composable () -> Unit)? = if (placeholder.isBlank()) {
        null
    } else {
        { Text(text = placeholder) }
    }
    val newTrailingIcon: (@Composable () -> Unit)? = if (trailingIcon == DefaultTrailingIcon) {
        {
            DefaultTextFieldTrailingIcon(
                isNotEmpty = state.text.isNotEmpty(),
                isPassword = isPassword,
                showPassword = showPassword,
                onTogglePassword = { showPassword = !showPassword },
                onClear = {
                    if (!readOnly) {
                        state.clearText()
                    }
                },
                onPaste = {
                    if (!readOnly) {
                        scope.launch {
                            clipboard.getText()?.toString()?.let {
                                state.setTextAndPlaceCursorAtEnd(it)
                            }
                        }
                    }
                },
            )
        }
    } else {
        trailingIcon
    }
    val textObfuscationMode = if (showPassword) {
        TextObfuscationMode.Visible
    } else {
        TextObfuscationMode.Hidden
    }

    if (isPassword && !readOnly) {
        when (style) {
            ComponeTextFieldStyle.Normal -> SecureTextField(
                state = state,
                modifier = newModifier,
                enabled = enabled,
                labelPosition = labelPosition,
                label = newLabel,
                placeholder = newPlaceholder,
                trailingIcon = newTrailingIcon,
                isError = errorMessage.isNotEmpty(),
                inputTransformation = inputTransformation,
                textObfuscationMode = textObfuscationMode,
                keyboardOptions = keyboardOptions,
                onKeyboardAction = onKeyboardAction,
                shape = shape,
                colors = colors,
            )

            ComponeTextFieldStyle.Outlined -> OutlinedSecureTextField(
                state = state,
                modifier = newModifier,
                enabled = enabled,
                labelPosition = labelPosition,
                label = newLabel,
                placeholder = newPlaceholder,
                trailingIcon = newTrailingIcon,
                isError = errorMessage.isNotEmpty(),
                inputTransformation = inputTransformation,
                textObfuscationMode = textObfuscationMode,
                keyboardOptions = keyboardOptions,
                onKeyboardAction = onKeyboardAction,
                shape = shape,
                colors = colors,
            )
        }
    } else {
        val effectiveOutputTransformation = if (isPassword && !showPassword) {
            OutputTransformation {
                replace(0, length, "\u2022".repeat(length))
            }
        } else {
            outputTransformation
        }
        when (style) {
            ComponeTextFieldStyle.Normal -> TextField(
                state = state,
                modifier = newModifier,
                enabled = enabled,
                readOnly = readOnly,
                labelPosition = labelPosition,
                label = newLabel,
                placeholder = newPlaceholder,
                trailingIcon = newTrailingIcon,
                isError = errorMessage.isNotEmpty(),
                inputTransformation = inputTransformation,
                outputTransformation = effectiveOutputTransformation,
                keyboardOptions = keyboardOptions,
                onKeyboardAction = onKeyboardAction,
                lineLimits = lineLimits,
                shape = shape,
                colors = colors,
            )

            ComponeTextFieldStyle.Outlined -> OutlinedTextField(
                state = state,
                modifier = newModifier,
                enabled = enabled,
                readOnly = readOnly,
                labelPosition = labelPosition,
                label = newLabel,
                placeholder = newPlaceholder,
                trailingIcon = newTrailingIcon,
                isError = errorMessage.isNotEmpty(),
                inputTransformation = inputTransformation,
                outputTransformation = effectiveOutputTransformation,
                keyboardOptions = keyboardOptions,
                onKeyboardAction = onKeyboardAction,
                lineLimits = lineLimits,
                shape = shape,
                colors = colors,
            )
        }
    }
}

@Composable
fun ComponeTextField(
    modifier: Modifier = Modifier,
    value: String,
    label: String = "",
    enabled: Boolean = true,
    readOnly: Boolean = false,
    maxLines: Int = Int.MAX_VALUE,
    singleLine: Boolean = maxLines == 1,
    style: ComponeTextFieldStyle = ComponeTextFieldStyle.Outlined,
    autoRequestFocus: Boolean = true,
    onValueChange: (String) -> Unit,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    isPassword: Boolean = false,
    placeholder: String = "",
    trailingIcon: @Composable (() -> Unit)? = DefaultTrailingIcon,
    errorMessage: String = "",
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions(),
    colors: TextFieldColors = defaultTextFieldColors(style),
    shape: Shape = defaultTextFieldShape(style),
) {
    val scope = rememberCoroutineScope()
    var showPassword by rememberSaveable { mutableStateOf(false) }
    val clipboard = LocalClipboard.current
    val focusRequester = remember { FocusRequester() }

    val windowInfo = LocalWindowInfo.current
    LaunchedEffect(windowInfo, autoRequestFocus) {
        if (autoRequestFocus) {
            focusRequester.safeRequestFocus(windowInfo)
        }
    }

    val newModifier = modifier.thenIf(autoRequestFocus) { focusRequester(focusRequester) }
    val newLabel: (@Composable () -> Unit)? = if (label.isBlank()) {
        null
    } else {
        { Text(text = label) }
    }
    val newOnValueChange: (String) -> Unit = { if (!readOnly) onValueChange(it) }
    val newVisualTransformation =
        if (isPassword && !showPassword) PasswordVisualTransformation() else visualTransformation
    val newPlaceholder: (@Composable () -> Unit)? = if (placeholder.isBlank()) {
        null
    } else {
        { Text(text = placeholder) }
    }
    val newTrailingIcon: (@Composable () -> Unit)? = if (trailingIcon == DefaultTrailingIcon) {
        {
            DefaultTextFieldTrailingIcon(
                isNotEmpty = value.isNotEmpty(),
                isPassword = isPassword,
                showPassword = showPassword,
                onTogglePassword = { showPassword = !showPassword },
                onClear = { newOnValueChange("") },
                onPaste = {
                    if (!readOnly) {
                        scope.launch {
                            clipboard.getText()?.toString()?.let(newOnValueChange)
                        }
                    }
                },
            )
        }
    } else {
        trailingIcon
    }

    when (style) {
        ComponeTextFieldStyle.Normal -> TextField(
            value = value,
            onValueChange = newOnValueChange,
            modifier = newModifier,
            enabled = enabled,
            readOnly = readOnly,
            label = newLabel,
            placeholder = newPlaceholder,
            trailingIcon = newTrailingIcon,
            isError = errorMessage.isNotEmpty(),
            visualTransformation = newVisualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            maxLines = maxLines,
            shape = shape,
            colors = colors,
        )

        ComponeTextFieldStyle.Outlined -> OutlinedTextField(
            value = value,
            onValueChange = newOnValueChange,
            modifier = newModifier,
            enabled = enabled,
            readOnly = readOnly,
            label = newLabel,
            placeholder = newPlaceholder,
            trailingIcon = newTrailingIcon,
            isError = errorMessage.isNotEmpty(),
            visualTransformation = newVisualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            maxLines = maxLines,
            shape = shape,
            colors = colors,
        )
    }
}

@Composable
private fun DefaultTextFieldTrailingIcon(
    isNotEmpty: Boolean,
    isPassword: Boolean,
    showPassword: Boolean,
    onTogglePassword: () -> Unit,
    onClear: () -> Unit,
    onPaste: () -> Unit,
) {
    if (isNotEmpty) {
        ComponeIconButton(
            imageVector = if (isPassword) {
                if (showPassword) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff
            } else {
                Icons.Rounded.Close
            },
            contentDescription = if (isPassword) {
                if (showPassword) {
                    stringResource(Res.string.password_visibility_off)
                } else {
                    stringResource(Res.string.password_visibility_on)
                }
            } else {
                stringResource(Res.string.clear_input_text)
            },
            onClick = {
                if (isPassword) {
                    onTogglePassword()
                } else {
                    onClear()
                }
            },
        )
    } else {
        ComponeIconButton(
            imageVector = Icons.Rounded.ContentPaste,
            contentDescription = stringResource(Res.string.paste),
            tint = MaterialTheme.colorScheme.primary,
            onClick = onPaste,
        )
    }
}
