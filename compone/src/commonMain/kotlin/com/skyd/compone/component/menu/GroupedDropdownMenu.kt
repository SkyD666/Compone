package com.skyd.compone.component.menu

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.skyd.compone.generated.resources.Res
import com.skyd.compone.generated.resources.delete
import org.jetbrains.compose.resources.stringResource

data class DropdownMenuAction(
    val text: String,
    val onClick: () -> Unit,
    val icon: ImageVector? = null,
    val enabled: Boolean = true,
    val visible: Boolean = true,
    val isDestructive: Boolean = false,
    val dismissOnClick: Boolean = true,
) {
    companion object {
        @Composable
        fun delete(
            text: String = stringResource(Res.string.delete),
            icon: ImageVector? = Icons.Outlined.Delete,
            enabled: Boolean = true,
            visible: Boolean = true,
            dismissOnClick: Boolean = true,
            onClick: () -> Unit,
        ): DropdownMenuAction = DropdownMenuAction(
            text = text,
            onClick = onClick,
            icon = icon,
            enabled = enabled,
            visible = visible,
            isDestructive = true,
            dismissOnClick = dismissOnClick,
        )
    }
}

internal fun filterVisibleMenuGroups(
    groups: List<List<DropdownMenuAction>>,
): List<List<DropdownMenuAction>> = groups.mapNotNull { group ->
    group.filter { it.visible }.takeIf { it.isNotEmpty() }
}

@Composable
fun ActionDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    actions: @Composable () -> List<DropdownMenuAction>,
) {
    GroupedDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        groups = { listOf(actions()) },
    )
}

@Composable
fun GroupedDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    groups: @Composable () -> List<List<DropdownMenuAction>>,
) {
    DropdownMenuPopup(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = Modifier.verticalScroll(rememberScrollState()),
    ) {
        val visibleGroups = filterVisibleMenuGroups(groups())
        if (visibleGroups.isEmpty()) {
            LaunchedEffect(expanded) {
                if (expanded) {
                    onDismissRequest()
                }
            }
            return@DropdownMenuPopup
        }
        visibleGroups.forEachIndexed { groupIndex, groupActions ->
            DropdownMenuGroup(shapes = MenuDefaults.groupShape(groupIndex, visibleGroups.size)) {
                groupActions.forEachIndexed { itemIndex, action ->
                    DropdownMenuItem(
                        text = { Text(text = action.text) },
                        shape = MenuDefaults.itemShape(itemIndex, groupActions.size).shape,
                        leadingIcon = action.icon?.let { imageVector ->
                            {
                                Icon(
                                    imageVector = imageVector,
                                    contentDescription = null,
                                )
                            }
                        },
                        colors = if (action.isDestructive) {
                            MenuDefaults.itemColors(
                                textColor = MaterialTheme.colorScheme.error,
                                leadingIconColor = MaterialTheme.colorScheme.error,
                                trailingIconColor = MaterialTheme.colorScheme.error,
                            )
                        } else {
                            MenuDefaults.itemColors()
                        },
                        enabled = action.enabled,
                        onClick = {
                            if (action.dismissOnClick) {
                                onDismissRequest()
                            }
                            action.onClick()
                        },
                    )
                }
            }
            if (groupIndex != visibleGroups.lastIndex) {
                Spacer(modifier = Modifier.height(MenuDefaults.GroupSpacing))
            }
        }
    }
}
