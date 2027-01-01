package com.skyd.compone.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingActionButtonElevation
import androidx.compose.material3.LargeExtendedFloatingActionButton
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.MediumExtendedFloatingActionButton
import androidx.compose.material3.MediumFloatingActionButton
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.SmallExtendedFloatingActionButton
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class ComponeFloatingActionButtonStyle {
    Normal, Medium, Extended, Large, Small
}

enum class ComponeExtendedFloatingActionButtonSize {
    Small, Medium, Large
}

@Composable
fun ComponeFloatingActionButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onSizeWithSinglePaddingChanged: ((width: Dp, height: Dp) -> Unit)? = null,
    elevation: FloatingActionButtonElevation = FloatingActionButtonDefaults.elevation(),
    style: ComponeFloatingActionButtonStyle = ComponeFloatingActionButtonStyle.Normal,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable RowScope.() -> Unit
) {
    val density = LocalDensity.current
    val floatingActionButton: @Composable (modifier: Modifier) -> Unit = { modifier ->
        val newModifier = modifier.onSizeChanged {
            with(density) {
                onSizeWithSinglePaddingChanged?.invoke(
                    it.width.toDp() + 16.dp,
                    it.height.toDp() + 16.dp,
                )
            }
        }

        when (style) {
            ComponeFloatingActionButtonStyle.Normal -> FloatingActionButton(
                modifier = newModifier,
                onClick = onClick,
                elevation = elevation,
                interactionSource = interactionSource,
                content = { Row { content() } },
            )

            ComponeFloatingActionButtonStyle.Medium -> MediumFloatingActionButton(
                modifier = newModifier,
                onClick = onClick,
                elevation = elevation,
                interactionSource = interactionSource,
                content = { Row { content() } },
            )

            ComponeFloatingActionButtonStyle.Extended -> SmallExtendedFloatingActionButton(
                modifier = newModifier,
                onClick = onClick,
                elevation = elevation,
                interactionSource = interactionSource,
                content = { Row { content() } },
            )

            ComponeFloatingActionButtonStyle.Large -> LargeFloatingActionButton(
                modifier = newModifier,
                onClick = onClick,
                elevation = elevation,
                interactionSource = interactionSource,
                content = { Row { content() } },
            )

            ComponeFloatingActionButtonStyle.Small -> SmallFloatingActionButton(
                modifier = newModifier,
                onClick = onClick,
                elevation = elevation,
                interactionSource = interactionSource,
                content = { Row { content() } },
            )
        }
    }

    if (contentDescription.isNullOrEmpty()) {
        floatingActionButton(modifier)
    } else {
        ComponeTooltipBox(
            modifier = modifier,
            tooltip = {
                PlainTooltip {
                    Text(contentDescription)
                }
            },
            state = rememberTooltipState()
        ) {
            floatingActionButton(Modifier)
        }
    }
}

@Composable
fun ComponeExtendedFloatingActionButton(
    modifier: Modifier = Modifier,
    text: @Composable () -> Unit,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    expanded: Boolean = true,
    size: ComponeExtendedFloatingActionButtonSize = ComponeExtendedFloatingActionButtonSize.Small,
    onSizeWithSinglePaddingChanged: ((width: Dp, height: Dp) -> Unit)? = null,
    elevation: FloatingActionButtonElevation = FloatingActionButtonDefaults.elevation(),
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val density = LocalDensity.current
    val floatingActionButton: @Composable (modifier: Modifier) -> Unit = { fabModifier ->
        val sizedModifier = fabModifier.onSizeChanged {
            with(density) {
                onSizeWithSinglePaddingChanged?.invoke(
                    it.width.toDp() + 16.dp,
                    it.height.toDp() + 16.dp,
                )
            }
        }
        when (size) {
            ComponeExtendedFloatingActionButtonSize.Small -> SmallExtendedFloatingActionButton(
                text = text,
                icon = icon,
                modifier = sizedModifier,
                onClick = onClick,
                expanded = expanded,
                elevation = elevation,
                interactionSource = interactionSource,
            )

            ComponeExtendedFloatingActionButtonSize.Medium -> MediumExtendedFloatingActionButton(
                text = text,
                icon = icon,
                modifier = sizedModifier,
                onClick = onClick,
                expanded = expanded,
                elevation = elevation,
                interactionSource = interactionSource,
            )

            ComponeExtendedFloatingActionButtonSize.Large -> LargeExtendedFloatingActionButton(
                text = text,
                icon = icon,
                modifier = sizedModifier,
                onClick = onClick,
                expanded = expanded,
                elevation = elevation,
                interactionSource = interactionSource,
            )
        }
    }

    if (contentDescription.isNullOrEmpty()) {
        floatingActionButton(modifier)
    } else {
        ComponeTooltipBox(
            modifier = modifier,
            tooltip = {
                PlainTooltip { Text(contentDescription) }
            },
            state = rememberTooltipState()
        ) {
            floatingActionButton(Modifier)
        }
    }
}

@Composable
fun BottomHideExtendedFloatingActionButton(
    visible: Boolean,
    modifier: Modifier = Modifier,
    text: @Composable () -> Unit,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    expanded: Boolean = true,
    size: ComponeExtendedFloatingActionButtonSize = ComponeExtendedFloatingActionButtonSize.Small,
    elevation: FloatingActionButtonElevation = FloatingActionButtonDefaults.elevation(),
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val density = LocalDensity.current
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically { with(density) { 40.dp.roundToPx() } } + fadeIn(),
        exit = slideOutVertically { with(density) { 40.dp.roundToPx() } } + fadeOut(),
    ) {
        ComponeExtendedFloatingActionButton(
            modifier = modifier,
            text = text,
            icon = icon,
            onClick = onClick,
            expanded = expanded,
            size = size,
            elevation = elevation,
            contentDescription = contentDescription,
            interactionSource = interactionSource,
        )
    }
}
