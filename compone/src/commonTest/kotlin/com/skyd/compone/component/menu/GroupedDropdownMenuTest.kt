package com.skyd.compone.component.menu

import kotlin.test.Test
import kotlin.test.assertEquals

class GroupedDropdownMenuTest {
    @Test
    fun filterVisibleMenuGroupsRemovesHiddenItemsAndEmptyGroups() {
        val groups = listOf(
            listOf(
                DropdownMenuAction(text = "Open", onClick = {}, visible = true),
                DropdownMenuAction(text = "Hidden", onClick = {}, visible = false),
            ),
            listOf(
                DropdownMenuAction(text = "AllHidden", onClick = {}, visible = false),
            ),
            emptyList(),
            listOf(
                DropdownMenuAction(text = "Delete", onClick = {}, isDestructive = true),
            ),
        )

        val filtered = filterVisibleMenuGroups(groups)

        assertEquals(2, filtered.size)
        assertEquals(listOf("Open"), filtered[0].map { it.text })
        assertEquals(listOf("Delete"), filtered[1].map { it.text })
    }

    @Test
    fun filterVisibleMenuGroupsReturnsEmptyWhenNoActionsVisible() {
        val groups = listOf(
            listOf(DropdownMenuAction(text = "Hidden", onClick = {}, visible = false)),
        )

        assertEquals(emptyList(), filterVisibleMenuGroups(groups))
    }
}
