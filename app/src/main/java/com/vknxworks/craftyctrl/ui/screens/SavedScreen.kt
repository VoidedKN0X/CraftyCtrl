package com.vknxworks.craftyctrl.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vknxworks.craftyctrl.R
import com.vknxworks.craftyctrl.data.Saved
import com.vknxworks.craftyctrl.ui.components.CtrlDialog
import com.vknxworks.craftyctrl.ui.theme.CtrlColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Instead of the app while [Saved] can't be read: an empty sign-in form would say that nothing was ever there. */
@Composable
fun SavedScreen(onReady: suspend () -> Unit) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var sure by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }

    fun run(action: () -> Boolean) {
        busy = true
        failed = false
        scope.launch {
            val ok = withContext(Dispatchers.IO) { runCatching(action).getOrDefault(false) }
            busy = false
            if (ok) onReady() else failed = true
        }
    }

    Scaffold(contentWindowInsets = WindowInsets.safeDrawing, containerColor = CtrlColors.Background) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.saved_unreadable), style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(R.string.saved_unreadable_body), style = MaterialTheme.typography.bodyLarge)
            if (failed) Text(stringResource(R.string.saved_unreadable_still), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error)
            Button(onClick = { run { Saved.tryAgain(context) } }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.saved_unreadable_try)) }
            TextButton(onClick = { sure = true }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.saved_unreadable_start)) }
        }
    }
    if (sure) CtrlDialog(
        onDismissRequest = { sure = false },
        title = { Text(stringResource(R.string.saved_unreadable_sure)) },
        scrolls = true,
        text = { Text(stringResource(R.string.saved_unreadable_sure_body)) },
        confirmButton = {
            TextButton(onClick = {
                sure = false
                run { Saved.startOver(context) }
            }) { Text(stringResource(R.string.saved_unreadable_start), color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = { TextButton(onClick = { sure = false }) { Text(stringResource(R.string.cancel)) } },
    )
}
