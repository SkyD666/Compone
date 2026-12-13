package com.skyd.compone.component.dialog

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.skyd.compone.component.ComponeIconButton
import compone.shared.generated.resources.Res
import compone.shared.generated.resources.ok
import compone.shared.generated.resources.reset
import org.jetbrains.compose.resources.stringResource

@Composable
fun SliderWithLabelDialog(
    onDismissRequest: () -> Unit,
    state: SliderState,
    defaultValue: () -> Float,
    icon: ImageVector,
    title: String,
    label: @Composable (Float) -> String,
    onConfirm: (Float) -> Unit,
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
                        .animateContentSize(),
                    text = label(state.value),
                    style = MaterialTheme.typography.titleMedium,
                )
                ComponeIconButton(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    onClick = { state.value = defaultValue() },
                    imageVector = Icons.Outlined.Restore,
                    contentDescription = stringResource(Res.string.reset),
                )
            }
        },
        icon = { Icon(imageVector = icon, contentDescription = null) },
        title = { Text(text = title) },
        confirmButton = {
            TextButton(onClick = { onConfirm(state.value) }) {
                Text(text = stringResource(Res.string.ok))
            }
        }
    )
}
