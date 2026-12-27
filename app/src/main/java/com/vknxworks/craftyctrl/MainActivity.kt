package com.vknxworks.craftyctrl

import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.only
import com.vknxworks.craftyctrl.ui.theme.PulseStatusBarHost
import com.vknxworks.craftyctrl.ui.theme.LocalCtrlColors
import com.vknxworks.craftyctrl.ui.lock.findFragmentActivity
import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import kotlinx.coroutines.launch
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.vknxworks.craftyctrl.data.AppSettings
import com.vknxworks.craftyctrl.data.CraftyApi
import com.vknxworks.craftyctrl.data.Saved
import com.vknxworks.craftyctrl.data.Session
import com.vknxworks.craftyctrl.monitor.MonitorService
import com.vknxworks.craftyctrl.ui.ScreenPrivacy
import com.vknxworks.craftyctrl.ui.SessionViewModel
import com.vknxworks.craftyctrl.ui.rememberNotifyPermission
import com.vknxworks.craftyctrl.ui.lock.AppLockViewModel
import com.vknxworks.craftyctrl.ui.lock.LockScreen
import com.vknxworks.craftyctrl.ui.lock.PinRequestScreen
import com.vknxworks.craftyctrl.ui.lock.PinRequests
import com.vknxworks.craftyctrl.ui.screens.CreateServerScreen
import com.vknxworks.craftyctrl.ui.screens.FileEditorScreen
import com.vknxworks.craftyctrl.ui.screens.LoginScreen
import com.vknxworks.craftyctrl.ui.screens.ManagePage
import com.vknxworks.craftyctrl.ui.screens.AddonsScreen
import com.vknxworks.craftyctrl.ui.screens.LogsScreen
import com.vknxworks.craftyctrl.ui.screens.PlayersScreen
import com.vknxworks.craftyctrl.ui.screens.ServerOptionsScreen
import com.vknxworks.craftyctrl.ui.screens.ServerPropertiesScreen
import com.vknxworks.craftyctrl.ui.screens.ServerDetailScreen
import com.vknxworks.craftyctrl.ui.screens.SavedScreen
import com.vknxworks.craftyctrl.ui.screens.ServerListScreen
import com.vknxworks.craftyctrl.ui.screens.SettingsScreen
import com.vknxworks.craftyctrl.ui.screens.YouScreen
import com.vknxworks.craftyctrl.ui.theme.CraftyTheme
import com.vknxworks.craftyctrl.ui.theme.ThemePrefs

// FragmentActivity (still a ComponentActivity) is needed for the biometric prompt.
class MainActivity : FragmentActivity() {
    private val newFile = com.vknxworks.craftyctrl.data.NewFileAsked()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        newFile.restore(savedInstanceState)
        ThemePrefs.load(this)
        ScreenPrivacy.load(this)
        com.vknxworks.craftyctrl.data.Saved.unreadable(this)
        // Deletes what the anonymous stats (removed in 2.4.12) left in the settings, once after the update.
        if (savedInstanceState == null) AppSettings(this).removeLeftoverStats()
        enableEdgeToEdge()
        setContent {
            // FLAG_SECURE follows "Hide in screenshots", and is forced on by sign-in, the lock and PIN screens and the file editor.
            val secure = ScreenPrivacy.secure
            LaunchedEffect(secure) {
                if (secure) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }
            // "Hide in recent apps", and always with the app lock on: a blank card instead of a snapshot.
            val blankRecents = ScreenPrivacy.hideRecents || com.vknxworks.craftyctrl.data.lock.Lock.vault(this).enabled
            LaunchedEffect(blankRecents) { setRecentsScreenshotEnabled(!blankRecents) }
            // Edge to edge with the bars on the background colour: light icons in dark mode, dark icons in light.
            val dark = ThemePrefs.isDark()
            LaunchedEffect(dark) {
                val clear = android.graphics.Color.TRANSPARENT
                val style = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT) else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                window.decorView.setBackgroundColor(if (dark) 0xFF08080A.toInt() else 0xFFF5F5F1.toInt())
            }
            CraftyTheme {
                PulseStatusBarHost(LocalCtrlColors.current.isDark) { AppRoot() }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // Keeps the alerts service in step with settings (it can't start itself from the background).
        MonitorService.sync(this)
        com.vknxworks.craftyctrl.monitor.ActionProgress.onAppForeground()
    }

    override fun onStop() {
        super.onStop()
        // Start/stop/backup progress can't be followed once Android freezes the app in the background.
        if (!isChangingConfigurations) com.vknxworks.craftyctrl.monitor.ActionProgress.onAppBackground()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        newFile.save(outState)
    }

    @Deprecated("Deprecated in Java")
    override fun startActivityForResult(intent: android.content.Intent, requestCode: Int, options: Bundle?) {
        newFile.opened(intent)
        @Suppress("DEPRECATION")
        super.startActivityForResult(intent, requestCode, options)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        @Suppress("DEPRECATION")
        super.onActivityResult(requestCode, resultCode, data)
        val uri = newFile.result(data) ?: return
        val app = applicationContext
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob()).launch(kotlinx.coroutines.Dispatchers.IO) {
            if (Saved.unreadable(app)) com.vknxworks.craftyctrl.data.ChosenFile.deleteIfEmpty(app.contentResolver, uri)
        }
    }
}

@Composable
private fun AppRoot(
    sessionVm: SessionViewModel = viewModel(),
    lockVm: AppLockViewModel = viewModel(),
) {
    val activity = LocalContext.current.findFragmentActivity()
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> if (activity?.isChangingConfigurations != true) lockVm.onBackground()
                Lifecycle.Event.ON_START -> lockVm.onForeground()
                else -> Unit
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }

    val session = sessionVm.session
    val context = LocalContext.current
    // Start or stop alerts whenever someone signs in or out.
    LaunchedEffect(session, sessionVm.signIns) { MonitorService.sync(context) }
    // Server alerts that are on need Android 13's notification permission. Ask once, on its own, as soon as
    // the app is signed in and unlocked; after that only the Notifications section in Settings asks.
    val askNotify = rememberNotifyPermission { MonitorService.sync(context) }
    LaunchedEffect(session, lockVm.locked) {
        val settings = AppSettings(context)
        if (session != null && !lockVm.locked && settings.alertsEnabled && !settings.notifyPermissionAsked &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            askNotify()
        }
    }
    LaunchedEffect(session == null, lockVm.locked) { if (!lockVm.locked) sessionVm.checkLogin { lockVm.locked } }
    // The app keeps running underneath the lock, so open screens and unsaved edits survive it.
    // While locked, the screens underneath are hidden from accessibility services and screen readers.
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().windowInsetsPadding(sideInsets()).then(if (lockVm.locked) Modifier.clearAndSetSemantics {} else Modifier)) {
            if (Saved.shown) {
                SavedScreen {
                    ScreenPrivacy.load(context)
                    lockVm.lockIfOldPin()
                    sessionVm.readAgain()
                    Saved.unreadable(context)
                    MonitorService.sync(context)
                    com.vknxworks.craftyctrl.push.Push.start(context)
                }
            } else if (session == null) {
                // Signed out. With the app lock on, a new sign-in is sealed with it, so it has to be open.
                LoginScreen(sessionVm)
            } else if (sessionVm.addingPanel) {
                // Adding another panel: the sign-in form, with the lock still on top of it like any other screen.
                androidx.activity.compose.BackHandler { sessionVm.cancelAddPanel() }
                LoginScreen(sessionVm, adding = true)
            } else if (sessionVm.loginLost && sessionVm.signingInAgain || sessionVm.replacingLogin) {
                androidx.activity.compose.BackHandler { sessionVm.notNow() }
                LoginScreen(sessionVm, again = true)
            } else {
                AppContent(session, sessionVm)
            }
        }
        // Turning the lock on or off, or changing the PIN (from Settings, behind the profile picture), on top of the app.
        val request = PinRequests.request
        if (!lockVm.locked && request != null) PinRequestScreen(request, lockVm)
        if (lockVm.locked) {
            // The lock window opens only while the activity is on screen and not on its way out: locking as the
            // app is closed (Back on the first screen, swiped from recents) must not open a window on an activity
            // that's finishing or gone. The app is still locked, and the cover below hides it meanwhile.
            val lifecycleState by owner.lifecycle.currentStateAsState()
            val canShowLock = lifecycleState.isAtLeast(Lifecycle.State.STARTED) &&
                activity?.isFinishing != true && activity?.isDestroyed != true
            // Opaque cover in the app's own window (also behind the system bars).
            androidx.compose.material3.Surface(Modifier.fillMaxSize().clearAndSetSemantics {}, color = com.vknxworks.craftyctrl.ui.theme.CtrlColors.Background) {}
            // The lock itself is a full-screen window of its own. Dialogs, menus and sheets that were open when the
            // app locked are separate windows above the app's window, so drawing the lock in the app's window
            // alone would leave them visible and usable on top of it; this window covers them.
            if (canShowLock) androidx.compose.ui.window.Dialog(
                onDismissRequest = {},
                properties = androidx.compose.ui.window.DialogProperties(
                    dismissOnBackPress = false,
                    dismissOnClickOutside = false,
                    usePlatformDefaultWidth = false,
                    decorFitsSystemWindows = false,
                    // Its own window, so it needs its own FLAG_SECURE: never in screenshots or recordings.
                    securePolicy = androidx.compose.ui.window.SecureFlagPolicy.SecureOn,
                ),
            ) {
                LockScreen(
                    vm = lockVm,
                    onForgot = {
                        lockVm.forget()
                        MonitorService.sync(context)
                        sessionVm.signOut(str(R.string.pin_removed_sign_in_again_to))
                    },
                )
            }
        }
    }
}

@Composable
private fun AppContent(session: Session, sessionVm: SessionViewModel) {
    val activity = LocalContext.current.findFragmentActivity()
    // A new token means a fresh API client and a fresh navigation stack.
    // As text: the key of an enum entry is another one each time the app starts, and then the open page is lost when Android
    // ended CraftyCtrl meanwhile, with what a file page brings back to it.
    key(session.baseUrl, session.mode.name, session.username.orEmpty(), sessionVm.signIns) {
        val api = remember {
            CraftyApi(
                session.baseUrl,
                fixedToken = null,
                onUnauthorized = { sessionVm.signOut(str(R.string.your_session_expired_sign_in_again)) },
                // Wiped while the app is locked: the screens stay, but can't reach Crafty until you unlock.
                tokenProvider = { com.vknxworks.craftyctrl.data.lock.Lock.liveToken },
            )
        }
        val nav = rememberNavController()

        NavHost(
            navController = nav,
            startDestination = "servers",
            enterTransition = { slideInHorizontally(tween(260)) { it / 6 } + fadeIn(tween(260)) },
            exitTransition = { fadeOut(tween(160)) },
            popEnterTransition = { fadeIn(tween(220)) },
            popExitTransition = { slideOutHorizontally(tween(220)) { it / 6 } + fadeOut(tween(200)) },
        ) {
            composable("servers") { entry ->
                ServerListScreen(
                    api = api,
                    username = session.username,
                    onOpen = { s -> nav.go(entry, "server/${Uri.encode(s.id)}?name=${Uri.encode(s.name)}") },
                    onYou = { nav.go(entry, "you") },
                    onCreate = { nav.go(entry, "create") },
                    onSignInAgain = if (sessionVm.loginLost) sessionVm::signInAgain else null,
                    onReplaceLogin = sessionVm::replaceLogin,
                )
            }
            composable("create") { entry ->
                CreateServerScreen(
                    api = api,
                    onBack = { nav.back(entry) },
                    onOpenServer = { id, name ->
                        nav.navigate("server/${Uri.encode(id)}?name=${Uri.encode(name)}") {
                            popUpTo("servers")
                        }
                    },
                )
            }
            composable(
                route = "server/{id}?name={name}",
                arguments = listOf(
                    navArgument("id") { type = NavType.StringType },
                    navArgument("name") { type = NavType.StringType; defaultValue = "" },
                ),
            ) { entry ->
                val serverId = entry.arguments?.getString("id").orEmpty()
                ServerDetailScreen(
                    api = api,
                    serverId = serverId,
                    serverName = entry.arguments?.getString("name").orEmpty(),
                    onBack = { nav.back(entry) },
                    onOpenFile = { path ->
                        nav.go(entry, "file/${Uri.encode(serverId)}?path=${Uri.encode(path)}")
                    },
                    onDeleted = { nav.popBackStack("servers", inclusive = false) },
                    onManage = { page -> nav.go(entry, "manage/${page.route}/${Uri.encode(serverId)}") },
                    onOpenServer = { id, name ->
                        nav.navigate("server/${Uri.encode(id)}?name=${Uri.encode(name)}") { popUpTo("servers") }
                    },
                )
            }
            composable(
                route = "manage/{page}/{id}",
                arguments = listOf(
                    navArgument("page") { type = NavType.StringType },
                    navArgument("id") { type = NavType.StringType },
                ),
            ) { entry ->
                val serverId = entry.arguments?.getString("id").orEmpty()
                val back: () -> Unit = { nav.back(entry) }
                when (entry.arguments?.getString("page")) {
                    ManagePage.PROPERTIES.route -> ServerPropertiesScreen(api, serverId, back)
                    ManagePage.PLAYERS.route -> PlayersScreen(api, serverId, back)
                    ManagePage.ADDONS.route -> AddonsScreen(api, serverId, back)
                    ManagePage.LOGS.route -> LogsScreen(api, serverId, back)
                    else -> ServerOptionsScreen(api, serverId, back)
                }
            }
            composable(
                route = "file/{id}?path={path}",
                arguments = listOf(
                    navArgument("id") { type = NavType.StringType },
                    navArgument("path") { type = NavType.StringType; defaultValue = "" },
                ),
            ) { entry ->
                FileEditorScreen(
                    api = api,
                    serverId = entry.arguments?.getString("id").orEmpty(),
                    path = entry.arguments?.getString("path").orEmpty(),
                    onBack = { nav.back(entry) },
                )
            }
            // The profile picture opens the You page; Settings opens from there.
            composable("you") { entry ->
                YouScreen(
                    session = session,
                    otherPanels = sessionVm.otherPanels,
                    onSwitchPanel = { sessionVm.switchTo(it) },
                    onAddPanel = { sessionVm.startAddPanel() },
                    onRemovePanel = { sessionVm.removePanel(it) },
                    onUsers = { nav.go(entry, "users") },
                    onRoles = { nav.go(entry, "roles") },
                    onAuditLog = { nav.go(entry, "audit") },
                    onBack = { nav.back(entry) },
                    onSettings = { nav.go(entry, "settings") },
                    onSignOut = { sessionVm.signOut() },
                )
            }
            composable("users") { entry ->
                com.vknxworks.craftyctrl.ui.screens.UsersScreen(api = api, onBack = { nav.back(entry) })
            }
            composable("roles") { entry ->
                com.vknxworks.craftyctrl.ui.screens.RolesScreen(api = api, onBack = { nav.back(entry) })
            }
            composable("audit") { entry ->
                com.vknxworks.craftyctrl.ui.screens.AuditLogScreen(api = api, onBack = { nav.back(entry) })
            }
            composable("settings") { entry ->
                SettingsScreen(api = api, onBack = { nav.back(entry) })
            }
        }
    }
}

/**
 * Back from the screen [from]. Repeat taps while a screen change is still animating are ignored,
 * as is a late call from a screen that's already gone, and the server list at the bottom is never
 * popped (that emptied the screen stack and left a black screen).
 */
private fun NavHostController.back(from: NavBackStackEntry) {
    val current = currentBackStackEntry ?: return
    if (previousBackStackEntry == null) return
    if (current.id != from.id) return
    if (!current.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) return
    popBackStack()
}

/** Opens a screen from a tap on [from], ignoring taps on a screen that's on its way out or not shown yet. */
private fun NavHostController.go(from: NavBackStackEntry, route: String) {
    if (currentBackStackEntry?.id != from.id) return
    if (!from.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) return
    navigate(route)
}

/**
 * Sideways, the navigation buttons and the camera cutout sit at the left or right edge: the screens keep clear of
 * them (the window background still runs edge to edge).
 */
@Composable
private fun sideInsets(): androidx.compose.foundation.layout.WindowInsets =
    androidx.compose.foundation.layout.WindowInsets.navigationBars.union(androidx.compose.foundation.layout.WindowInsets.displayCutout)
        .only(androidx.compose.foundation.layout.WindowInsetsSides.Horizontal)
