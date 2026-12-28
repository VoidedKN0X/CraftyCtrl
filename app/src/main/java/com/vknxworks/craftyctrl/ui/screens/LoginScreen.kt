@file:OptIn(ExperimentalMaterial3Api::class)

package com.vknxworks.craftyctrl.ui.screens

import com.vknxworks.craftyctrl.ui.components.NoAutofillSave
import com.vknxworks.craftyctrl.ui.components.CtrlButton
import com.vknxworks.craftyctrl.ui.components.CtrlTextField
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.vknxworks.craftyctrl.R
import com.vknxworks.craftyctrl.data.AuthMode
import com.vknxworks.craftyctrl.data.CleartextPolicy
import com.vknxworks.craftyctrl.data.CraftyApi
import com.vknxworks.craftyctrl.ui.components.CtrlDialog
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material3.TextButton
import com.vknxworks.craftyctrl.ui.ErrorBanner
import com.vknxworks.craftyctrl.ui.SecureScreen
import com.vknxworks.craftyctrl.ui.SessionViewModel
import androidx.compose.ui.res.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(vm: SessionViewModel, adding: Boolean = false, again: Boolean = false) {
    // The API key and password are typed here: never allow screenshots or a Recents snapshot.
    SecureScreen()
    // Password and token: no other apps' floating windows on top, hidden from apps that misuse accessibility.
    com.vknxworks.craftyctrl.ui.lock.SensitiveWindowEffect()
    // Adding a panel next to the one that's signed in starts with an empty form.
    var url by rememberSaveable { mutableStateOf(if (adding) "" else vm.lastUrl) }
    var mode by rememberSaveable { mutableStateOf(AuthMode.API_KEY) }
    // Secrets use remember, not rememberSaveable, so they're never written into the saved-state Bundle.
    var apiKey by remember { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf(if (adding) "" else vm.lastUsername) }
    var password by remember { mutableStateOf("") }
    var totp by remember { mutableStateOf("") }
    var reveal by rememberSaveable { mutableStateOf(false) }

    val canSubmit = !vm.busy && url.isNotBlank() && when (mode) {
        AuthMode.API_KEY -> apiKey.isNotBlank()
        AuthMode.PASSWORD -> username.isNotBlank() && password.isNotBlank()
    }
    // Leaving the scheme out means https; an http:// address needs the warning accepted first.
    val normalized = remember(url) { runCatching { CraftyApi.normalizeUrl(url) }.getOrDefault("") }
    val isHttp = url.isNotBlank() && CleartextPolicy.isHttp(normalized)
    var confirmHttp by remember { mutableStateOf<String?>(null) }
    val httpScope = androidx.compose.runtime.rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val submit: () -> Unit = {
        if (canSubmit) {
            if (isHttp && !CleartextPolicy.isAccepted(normalized)) {
                confirmHttp = normalized
            } else {
                vm.signIn(url, mode, apiKey, username, password, totp)
            }
        }
    }

    confirmHttp?.let { address ->
        CtrlDialog(
            onDismissRequest = { confirmHttp = null },
            icon = { Icon(Icons.Outlined.LockOpen, contentDescription = null) },
            title = { Text(stringResource(R.string.http_title)) },
            scrolls = true,
            text = { Text(stringResource(R.string.http_body, address)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmHttp = null
                    // Plain HTTP only to a panel on your own network (home, VPN), never across the internet.
                    httpScope.launch {
                        val host = with(okhttp3.HttpUrl.Companion) { address.toHttpUrlOrNull() }?.host
                        val private = host != null && kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { com.vknxworks.craftyctrl.data.PrivateHosts.isPrivateHost(host) }
                        if (private) {
                            CleartextPolicy.accept(address)
                            vm.signIn(url, mode, apiKey, username, password, totp)
                        } else {
                            vm.refuseLogin(context.getString(R.string.http_public_refused, host ?: address))
                        }
                    }
                }) { Text(stringResource(R.string.http_confirm), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmHttp = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }

    // The phone doesn't trust the panel's certificate: confirm it by its fingerprint, then connect again.
    vm.certPrompt?.let { cert ->
        CtrlDialog(
            onDismissRequest = { vm.dismissCertPrompt() },
            icon = { Icon(Icons.Outlined.LockOpen, contentDescription = null) },
            title = { Text(stringResource(if (cert.replacesOther) R.string.cert_changed_title else R.string.cert_title)) },
            scrolls = true,
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(if (cert.replacesOther) R.string.cert_changed_body else R.string.cert_body, cert.host))
                    Text(stringResource(R.string.cert_subject, cert.subject), style = MaterialTheme.typography.bodySmall)
                    Text(stringResource(R.string.cert_valid_until, cert.validUntil), style = MaterialTheme.typography.bodySmall)
                    Text(stringResource(R.string.cert_fingerprint_label), style = MaterialTheme.typography.labelMedium)
                    Text(cert.fingerprint, style = com.vknxworks.craftyctrl.ui.theme.CtrlType.MonoSmall)
                    Text(stringResource(R.string.cert_how_to_check), style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.trustCertificate(cert)
                    vm.signIn(url, mode, apiKey, username, password, totp)
                }) { Text(stringResource(R.string.cert_trust), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { vm.dismissCertPrompt() }) { Text(stringResource(R.string.cancel)) } },
        )
    }

    val secretTransform = if (reveal) VisualTransformation.None else PasswordVisualTransformation()
    val revealToggle: @Composable () -> Unit = {
        IconButton(onClick = { reveal = !reveal }) {
            Icon(
                if (reveal) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                contentDescription = if (reveal) stringResource(R.string.hide) else stringResource(R.string.show),
            )
        }
    }

    Scaffold(contentWindowInsets = WindowInsets.safeDrawing, containerColor = com.vknxworks.craftyctrl.ui.theme.CtrlColors.Background) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(26.dp)),
            ) {
                Image(painterResource(R.drawable.ic_launcher_background), contentDescription = null, modifier = Modifier.matchParentSize())
                Image(painterResource(R.drawable.ic_launcher_foreground), contentDescription = null, modifier = Modifier.matchParentSize().scale(1.35f))
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                com.vknxworks.craftyctrl.ui.components.CtrlWordmark("Crafty")
                Text(
                    stringResource(R.string.app_name),
                    style = com.vknxworks.craftyctrl.ui.theme.CtrlType.Display,
                )
                Text(
                    stringResource(R.string.connect_to_your_crafty_controller_panel),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(4.dp))

            CtrlTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text(stringResource(R.string.panel_address)) },
                placeholder = { Text("https://crafty.example.com") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            if (isHttp) {
                Text(
                    stringResource(R.string.http_login_warning),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                AuthMode.entries.forEachIndexed { index, m ->
                    SegmentedButton(
                        selected = mode == m,
                        onClick = { mode = m },
                        shape = SegmentedButtonDefaults.itemShape(index, AuthMode.entries.size, androidx.compose.foundation.shape.RoundedCornerShape(16.dp)),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = com.vknxworks.craftyctrl.ui.theme.CtrlColors.Accent,
                            activeContentColor = com.vknxworks.craftyctrl.ui.theme.CtrlColors.OnAccent,
                            activeBorderColor = com.vknxworks.craftyctrl.ui.theme.CtrlColors.Accent,
                            inactiveContainerColor = com.vknxworks.craftyctrl.ui.theme.CtrlColors.Surface,
                            inactiveContentColor = com.vknxworks.craftyctrl.ui.theme.CtrlColors.Text,
                            inactiveBorderColor = com.vknxworks.craftyctrl.ui.theme.CtrlColors.ControlBorder,
                        ),
                    ) { Text(m.label) }
                }
            }

            when (mode) {
                AuthMode.API_KEY -> {
                    // An API key isn't a login: no "save password?" from another autofill service.
                    NoAutofillSave()
                    CtrlTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it },
                        label = { Text(stringResource(R.string.you_api_key_user)) },
                        singleLine = true,
                        visualTransformation = secretTransform,
                        trailingIcon = revealToggle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { submit() }),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        stringResource(R.string.in_crafty_open_your_profile_api),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                AuthMode.PASSWORD -> {
                    CtrlTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text(stringResource(R.string.username)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    CtrlTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(stringResource(R.string.auth_password)) },
                        singleLine = true,
                        visualTransformation = secretTransform,
                        trailingIcon = revealToggle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    CtrlTextField(
                        value = totp,
                        onValueChange = { v -> totp = v.filter { it.isDigit() }.take(8) },
                        label = { Text(stringResource(R.string.s_2fa_code_if_enabled)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { submit() }),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        stringResource(R.string.your_password_isn_t_stored_only),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            vm.loginError?.let { ErrorBanner(it) }

            CtrlButton(
                onClick = submit,
                enabled = canSubmit,
                modifier = Modifier.fillMaxWidth().height(56.dp),
            ) {
                if (vm.busy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = com.vknxworks.craftyctrl.ui.theme.CtrlColors.OnAccent,
                    )
                } else {
                    Text(stringResource(R.string.connect))
                }
            }

            if (adding) {
                // Back to the panel that is still signed in.
                TextButton(onClick = { vm.cancelAddPanel() }, enabled = !vm.busy, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.cancel))
                }
            } else if (again) {
                // The panels and settings on this phone can still be looked at.
                TextButton(onClick = { vm.notNow() }, enabled = !vm.busy, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.login_lost_later))
                }
            } else if (vm.otherPanels.isNotEmpty()) {
                // Signed out of one panel while others are still signed in: switch to one of those.
                com.vknxworks.craftyctrl.ui.settings.Group(stringResource(R.string.panels_signed_in), gutter = 0.dp) {
                    vm.otherPanels.forEach { panel ->
                        com.vknxworks.craftyctrl.ui.settings.GroupRow(
                            panel.baseUrl.substringAfter("://"),
                            panel.username ?: stringResource(R.string.you_api_key_user),
                            showChevron = true,
                            enabled = !vm.busy,
                            onClick = { vm.switchTo(panel) },
                        )
                    }
                }
            }
        }
    }
}
