package com.vknxworks.craftyctrl.ui.components

import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

/**
 * The short messages of one page. While a sheet or a dialog is open over the page, that one shows them: the page's own
 * place is behind it, and why something was refused was never seen there. One place at a time, so nothing is said twice.
 */
@Stable
class PageMessages {
    val state = SnackbarHostState()
    internal var over by mutableIntStateOf(0)
}

/** The page's own place for [messages]. */
@Composable
fun PageMessagesHost(messages: PageMessages, modifier: Modifier = Modifier) {
    if (messages.over == 0) SnackbarHost(messages.state, modifier)
}

/** The place for the page's [messages] inside a sheet or a dialog that is open over it. */
@Composable
fun PageMessagesOver(messages: PageMessages, modifier: Modifier = Modifier) {
    DisposableEffect(messages) {
        messages.over++
        onDispose { messages.over-- }
    }
    SnackbarHost(messages.state, modifier)
}
