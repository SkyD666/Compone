package com.skyd.compone.component.dialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SliderDialog(
    onDismissRequest: () -> Unit,
    state: SliderState,
    onValueChange: (Float) -> Unit,
    valueLabel: @Composable (() -> Unit)? = null,
    icon: @Composable (() -> Unit)? = {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
        )
    },
    title: @Composable (() -> Unit)? = null,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable (() -> Unit)? = null,
) {
    ComponeDialog(
        onDismissRequest = onDismissRequest,
        icon = icon,
        title = title,
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (valueLabel != null) {
                    valueLabel()
                    Spacer(modifier = Modifier.height(12.dp))
                }
                Slider(
                    state = state,
                    onValueChange = onValueChange
                )
            }
        },
        selectable = false,
        scrollable = false,
        confirmButton = confirmButton,
        dismissButton = dismissButton
    )
}
