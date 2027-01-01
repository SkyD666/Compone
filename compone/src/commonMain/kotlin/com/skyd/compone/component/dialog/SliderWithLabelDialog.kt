package com.skyd.compone.component.dialog

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.skyd.compone.component.ComponeIconButton
import com.skyd.compone.ext.thenIf
import com.skyd.compone.generated.resources.Res
import com.skyd.compone.generated.resources.cancel
import com.skyd.compone.generated.resources.ok
import com.skyd.compone.generated.resources.reset
import org.jetbrains.compose.resources.stringResource

@Composable
fun SliderWithLabelDialog(
    onDismissRequest: () -> Unit,
    state: SliderState,
    defaultValue: (() -> Float)? = null,
    icon: ImageVector,
    title: String,
    label: @Composable (Float) -> String,
    onConfirm: (Float) -> Unit,
    enableConfirm: (Float) -> Boolean = { true },
    confirmText: String = stringResource(Res.string.ok),
    showDismissButton: Boolean = false,
    dismissText: String = stringResource(Res.string.cancel),
) {
    SliderWithLabelDialog(
        onDismissRequest = onDismissRequest,
        state = state,
        title = title,
        label = label,
        onConfirm = onConfirm,
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
            )
        },
        defaultValue = defaultValue,
        enableConfirm = enableConfirm,
        confirmText = confirmText,
        showDismissButton = showDismissButton,
        dismissText = dismissText,
    )
}

@Composable
fun SliderWithLabelDialog(
    onDismissRequest: () -> Unit,
    state: SliderState,
    title: String,
    label: @Composable (Float) -> String,
    onConfirm: (Float) -> Unit,
    icon: @Composable (() -> Unit)? = {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
        )
    },
    defaultValue: (() -> Float)? = null,
    enableConfirm: (Float) -> Boolean = { true },
    confirmText: String = stringResource(Res.string.ok),
    showDismissButton: Boolean = false,
    dismissText: String = stringResource(Res.string.cancel),
) {
    SliderDialog(
        onDismissRequest = onDismissRequest,
        state = state,
        onValueChange = { state.value = it },
        valueLabel = {
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .thenIf(defaultValue != null) { padding(horizontal = 48.dp) }
                        .animateContentSize(),
                    text = label(state.value),
                    style = MaterialTheme.typography.titleMedium,
                )
                if (defaultValue != null) {
                    ComponeIconButton(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        onClick = { state.value = defaultValue() },
                        imageVector = Icons.Outlined.Restore,
                        contentDescription = stringResource(Res.string.reset),
                    )
                }
            }
        },
        icon = icon,
        title = { Text(text = title) },
        confirmButton = {
            val confirmEnabled by remember(state, enableConfirm) {
                derivedStateOf { enableConfirm(state.value) }
            }
            TextButton(
                onClick = { onConfirm(state.value) },
                shapes = ButtonDefaults.shapes(),
                enabled = confirmEnabled,
            ) {
                Text(text = confirmText)
            }
        },
        dismissButton = if (showDismissButton) {
            {
                TextButton(
                    onClick = onDismissRequest,
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Text(text = dismissText)
                }
            }
        } else {
            null
        },
    )
}
