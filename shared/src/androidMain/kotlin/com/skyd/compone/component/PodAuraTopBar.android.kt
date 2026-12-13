package com.skyd.compone.component

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable

@Composable
actual fun onEmptyPopBackStack(): () -> Unit {
    val activity = LocalActivity.current
    return {
        activity?.finish()
    }
}
