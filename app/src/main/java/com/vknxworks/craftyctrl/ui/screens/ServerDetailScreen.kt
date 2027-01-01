@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.vknxworks.craftyctrl.ui.screens
import com.vknxworks.craftyctrl.ui.TabReselect
import com.vknxworks.craftyctrl.ui.ScrollToTopOnReselect
import com.vknxworks.craftyctrl.ui.common.rememberOnScreen
import com.vknxworks.craftyctrl.ui.components.PageMessages
import com.vknxworks.craftyctrl.ui.components.PageMessagesHost
import com.vknxworks.craftyctrl.ui.components.PageMessagesOver
import com.vknxworks.craftyctrl.ui.theme.secretTaps
import com.vknxworks.craftyctrl.ui.theme.EggKind
import com.vknxworks.craftyctrl.ui.theme.rememberEgg

import com.vknxworks.craftyctrl.ui.theme.pulseBackground
import com.vknxworks.craftyctrl.ui.theme.CtrlHeroRing
import com.vknxworks.craftyctrl.ui.components.CtrlDropdownMenu
import com.vknxworks.craftyctrl.ui.components.CtrlBottomBarSpace
import com.vknxworks.craftyctrl.ui.components.CtrlHeroCard
import com.vknxworks.craftyctrl.ui.components.CtrlLabel
import com.vknxworks.craftyctrl.ui.components.CtrlMetricCard
import com.vknxworks.craftyctrl.ui.components.HeroBars
import com.vknxworks.craftyctrl.ui.components.HeroNumber
import com.vknxworks.craftyctrl.ui.components.StatusSquare
import com.vknxworks.craftyctrl.ui.theme.CtrlColors
import com.vknxworks.craftyctrl.ui.theme.CtrlType
import com.vknxworks.craftyctrl.ui.components.CtrlTopBar
import com.vknxworks.craftyctrl.ui.components.CtrlBackButton
import com.vknxworks.craftyctrl.ui.components.CtrlButton
import com.vknxworks.craftyctrl.ui.components.CtrlCardBorder
import com.vknxworks.craftyctrl.ui.components.CtrlDialog
import com.vknxworks.craftyctrl.ui.components.CtrlSecondaryButton
import com.vknxworks.craftyctrl.ui.components.CtrlSwitch
import com.vknxworks.craftyctrl.ui.components.CtrlTextField
import com.vknxworks.craftyctrl.ui.lock.findFragmentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import com.vknxworks.craftyctrl.ui.PillTabs
import com.vknxworks.craftyctrl.ui.PillTab
import com.vknxworks.craftyctrl.ui.AccentCard
import com.vknxworks.craftyctrl.ui.RingGauge
import com.vknxworks.craftyctrl.ui.FactChip
import com.vknxworks.craftyctrl.ui.ratio
import com.vknxworks.craftyctrl.ui.ChartCpu
import com.vknxworks.craftyctrl.ui.ChartMem
import com.vknxworks.craftyctrl.ui.ChartPlayers
import com.vknxworks.craftyctrl.ui.theme.stateColor
import com.vknxworks.craftyctrl.ui.Countdown
import com.vknxworks.craftyctrl.ui.Countdowns
import com.vknxworks.craftyctrl.ui.verifyUser
import com.vknxworks.craftyctrl.ui.IslandTab
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import com.vknxworks.craftyctrl.ui.TabIsland
import com.vknxworks.craftyctrl.ui.TabRail
import com.vknxworks.craftyctrl.ui.TabRailMinWidth
import com.vknxworks.craftyctrl.ui.theme.islandSource
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.asPaddingValues
import com.vknxworks.craftyctrl.ui.CtrlCard
import com.vknxworks.craftyctrl.ui.StatRow
import com.vknxworks.craftyctrl.ui.BigStat
import com.vknxworks.craftyctrl.ui.ItemDivider
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Description
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.fragment.app.FragmentActivity
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import com.vknxworks.craftyctrl.ui.theme.Mono
import com.vknxworks.craftyctrl.ui.BigMetric
import com.vknxworks.craftyctrl.ui.DetailRow
import com.vknxworks.craftyctrl.ui.Dot
import androidx.compose.material3.Button
import com.vknxworks.craftyctrl.data.parseTimestamp
import com.vknxworks.craftyctrl.ui.rememberRefreshMs
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.SettingsBackupRestore
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Checkbox
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.vknxworks.craftyctrl.data.BackupConfig
import com.vknxworks.craftyctrl.data.CraftyApi
import com.vknxworks.craftyctrl.data.ScheduledTask
import com.vknxworks.craftyctrl.data.TaskAction
import com.vknxworks.craftyctrl.data.ServerState
import com.vknxworks.craftyctrl.data.ServerStats
import com.vknxworks.craftyctrl.ui.ErrorBanner
import com.vknxworks.craftyctrl.ui.MetricTile
import com.vknxworks.craftyctrl.ui.PollWhileVisible
import com.vknxworks.craftyctrl.ui.PowerAction
import com.vknxworks.craftyctrl.ui.SectionLabel
import com.vknxworks.craftyctrl.ui.ServerDetailViewModel
import com.vknxworks.craftyctrl.ui.StatusPill
import com.vknxworks.craftyctrl.ui.theme.ConsoleBackground
import com.vknxworks.craftyctrl.ui.theme.ConsoleDim
import com.vknxworks.craftyctrl.ui.theme.ConsoleError
import com.vknxworks.craftyctrl.ui.theme.ConsoleText
import com.vknxworks.craftyctrl.ui.theme.ConsoleWarn
import androidx.annotation.StringRes
import com.vknxworks.craftyctrl.R
import com.vknxworks.craftyctrl.str
import androidx.compose.ui.res.stringResource
import com.vknxworks.craftyctrl.ui.components.keyboardOnItsSide
import androidx.compose.ui.focus.onFocusChanged

private enum class DetailTab(@StringRes private val titleRes: Int, val icon: ImageVector) {
    OVERVIEW(R.string.tab_overview, Icons.Filled.Dashboard),
    CONSOLE(R.string.tab_console, Icons.Filled.Terminal),
    STATS(R.string.tab_stats, Icons.AutoMirrored.Filled.ShowChart),
    FILES(R.string.tab_files, Icons.Filled.FolderOpen),
    BACKUPS(R.string.tab_backups, Icons.Filled.Backup),
    SCHEDULES(R.string.tab_schedules, Icons.Filled.Schedule);

    val title: String get() = str(titleRes)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServerDetailScreen(
    api: CraftyApi,
    serverId: String,
    serverName: String,
    onBack: () -> Unit,
    onOpenFile: (String) -> Unit,
    onDeleted: () -> Unit,
    onManage: (ManagePage) -> Unit = {},
    onOpenServer: (id: String, name: String) -> Unit = { _, _ -> },
) {
    val vm: ServerDetailViewModel = viewModel(factory = viewModelFactory { initializer { ServerDetailViewModel(api, serverId) } })
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var overflow by remember { mutableStateOf(false) }
    var confirmDeleteServer by remember { mutableStateOf(false) }
    val activity = LocalContext.current.findFragmentActivity()
    var confirmUpdate by remember { mutableStateOf(false) }
    var confirmClone by remember { mutableStateOf(false) }

    LaunchedEffect(vm) { vm.messages.collect { vm.shown.state.showSnackbar(it) } }
    val refreshMs = rememberRefreshMs()
    PollWhileVisible(serverId to refreshMs, refreshMs) { vm.refreshStats() }
    // Live stats over Crafty's WebSocket while this page is on screen; the timer above then asks less often.
    val liveOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(vm, liveOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_START -> vm.startLiveStats()
                androidx.lifecycle.Lifecycle.Event.ON_STOP -> vm.stopLiveStats()
                else -> Unit
            }
        }
        liveOwner.lifecycle.addObserver(observer)
        onDispose {
            liveOwner.lifecycle.removeObserver(observer)
            vm.stopLiveStats()
        }
    }

    val creeperEgg = rememberEgg()
    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent, contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.pulseBackground(),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { PageMessagesHost(vm.shown, Modifier.padding(bottom = CtrlBottomBarSpace)) },
        topBar = {
            if (!keyboardOnItsSide()) CtrlTopBar(
                title = {
                    Column {
                        Text(
                            serverName.ifBlank { stringResource(R.string.server) },
                            // Easter egg: tap the server's name seven times.
                            modifier = Modifier.secretTaps { creeperEgg.fire(null, EggKind.Creeper) },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val sub = listOfNotNull(
                            vm.info?.type?.let(::prettyType),
                            vm.version,
                        ).joinToString(" · ")
                        if (sub.isNotEmpty()) {
                            Text(sub, style = com.vknxworks.craftyctrl.ui.theme.CtrlType.MonoSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                },
                navigationIcon = {
                    CtrlBackButton(onClick = onBack)
                },
                actions = {
                    Box {
                        com.vknxworks.craftyctrl.ui.components.CtrlIconButton(Icons.Filled.MoreVert, stringResource(R.string.more), onClick = { overflow = true })
                        CtrlDropdownMenu(expanded = overflow, onDismissRequest = { overflow = false }) {
                            ManagePage.entries.forEach { page ->
                                DropdownMenuItem(
                                    text = { Text(page.title) },
                                    leadingIcon = { Icon(page.icon, contentDescription = null) },
                                    onClick = { overflow = false; onManage(page) },
                                )
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.update_server_software)) },
                                leadingIcon = { Icon(Icons.Filled.SystemUpdateAlt, contentDescription = null) },
                                enabled = vm.info?.isBedrock != true,
                                onClick = { overflow = false; vm.loadConfig(); confirmUpdate = true },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.clone_server)) },
                                leadingIcon = { Icon(Icons.Filled.ContentCopy, contentDescription = null) },
                                onClick = { overflow = false; confirmClone = true },
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.delete_server), color = MaterialTheme.colorScheme.error) },
                                leadingIcon = { Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                                onClick = { overflow = false; confirmDeleteServer = true },
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        // The tabs float at the bottom as a frosted island, the same as on the home screen.
        // It steps aside while the keyboard is open so the console's command field stays visible.
        val imeVisible = WindowInsets.isImeVisible
        val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val tabs = DetailTab.entries.mapIndexed { i, t -> IslandTab(i, t.icon, t.title) }
        BoxWithConstraints(Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())) {
            // Wide screens (tablets, a phone held sideways): the tabs are a rail at the side; otherwise the floating bar.
            val rail = maxWidth >= TabRailMinWidth
            Row(Modifier.fillMaxSize()) {
                if (rail) TabRail(tabs, tab, onSelect = { if (it == tab) TabReselect.fire("detail:$it") else tab = it }, modifier = Modifier.padding(bottom = if (imeVisible) 0.dp else navBottom))
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .islandSource()
                            .then(if (imeVisible) Modifier.imePadding() else Modifier.padding(bottom = if (rail) navBottom else navBottom + CtrlBottomBarSpace)),
                    ) {
                        AnimatedContent(
                            targetState = DetailTab.entries[tab],
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                            label = "tab",
                        ) { current ->
                            when (current) {
                                DetailTab.OVERVIEW -> OverviewTab(vm, onManage)
                                DetailTab.CONSOLE -> ConsoleTab(vm)
                                DetailTab.STATS -> StatsTab(vm)
                                DetailTab.FILES -> FilesTab(vm, onOpenFile)
                                DetailTab.BACKUPS -> BackupsTab(vm)
                                DetailTab.SCHEDULES -> SchedulesTab(vm)
                            }
                        }
                    }
                    if (!imeVisible && !rail) {
                        TabIsland(
                            tabs = tabs,
                            selected = tab,
                            onSelect = { if (it == tab) TabReselect.fire("detail:$it") else tab = it },
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }
            }
        }
    }

    if (confirmUpdate) {
        val url = vm.config?.updateUrl
        CtrlDialog(
            onDismissRequest = { confirmUpdate = false },
            icon = { Icon(Icons.Filled.SystemUpdateAlt, contentDescription = null) },
            title = { Text(stringResource(R.string.update_server_software_2)) },
            scrolls = true,
            text = {
                Text(
                    if (url == null) {
                        stringResource(R.string.this_server_has_no_update_url)
                    } else {
                        stringResource(R.string.crafty_downloads_the_server_jar_again, url)
                    },
                )
            },
            confirmButton = {
                if (url == null) {
                    TextButton(onClick = { confirmUpdate = false; onManage(ManagePage.OPTIONS) }) { Text(stringResource(R.string.open_server_options)) }
                } else {
                    TextButton(onClick = {
                        confirmUpdate = false
                        verifyUser(activity, vm.info?.name?.let { str(R.string.update_x, it) } ?: str(R.string.update_server), str(R.string.the_server_is_stopped_first), onSuccess = vm::updateExecutable)
                    }) { Text(stringResource(R.string.update)) }
                }
            },
            dismissButton = { TextButton(onClick = { confirmUpdate = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }

    if (confirmClone) {
        CtrlDialog(
            onDismissRequest = { if (!vm.managing) confirmClone = false },
            icon = { Icon(Icons.Filled.ContentCopy, contentDescription = null) },
            title = { Text(stringResource(R.string.clone_this_server)) },
            scrolls = true,
            under = { PageMessagesOver(vm.shown) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.crafty_copies_the_whole_server_folder))
                    if (vm.managing) LinearProgressIndicator(Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !vm.managing,
                    onClick = { vm.cloneServer { id, name -> confirmClone = false; onOpenServer(id, name) } },
                ) { Text(stringResource(R.string.clone)) }
            },
            dismissButton = { TextButton(onClick = { confirmClone = false }, enabled = !vm.managing) { Text(stringResource(R.string.cancel)) } },
        )
    }

    if (confirmDeleteServer) {
        DeleteServerDialog(
            serverName = serverName.ifBlank { vm.info?.name.orEmpty() },
            running = vm.stats?.running == true,
            busy = vm.deletingServer,
            onDismiss = { if (!vm.deletingServer) confirmDeleteServer = false },
            onConfirm = { files ->
                verifyUser(activity, vm.info?.name?.let { str(R.string.delete_x, it) } ?: str(R.string.delete_server), str(R.string.confirm_it_s_you), onSuccess = {
                    vm.deleteServer(files) { confirmDeleteServer = false; onDeleted() }
                })
            },
            messages = vm.shown,
        )
    }
}

@Composable
private fun DeleteServerDialog(
    serverName: String,
    running: Boolean,
    busy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (deleteFiles: Boolean) -> Unit,
    messages: PageMessages,
) {
    var typed by remember { mutableStateOf("") }
    var deleteFiles by remember { mutableStateOf(true) }
    val matches = typed.trim() == serverName.trim() && serverName.isNotBlank()
    CtrlDialog(
        sensitive = true,
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
        title = { Text(stringResource(R.string.delete_x_2, serverName)) },
        scrolls = true,
        under = { PageMessagesOver(messages) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    if (running) stringResource(R.string.delete_server_body_running) else stringResource(R.string.delete_server_body),
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !busy) { deleteFiles = !deleteFiles },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = deleteFiles, onCheckedChange = { deleteFiles = it }, enabled = !busy)
                    Column {
                        Text(stringResource(R.string.also_delete_its_files), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            if (deleteFiles) stringResource(R.string.the_server_folder_world_configs_server)
                            else stringResource(R.string.files_stay_on_the_crafty_machine),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                CtrlTextField(
                    value = typed,
                    onValueChange = { typed = it },
                    label = { Text(stringResource(R.string.type_the_server_name_to_confirm)) },
                    placeholder = { Text(serverName) },
                    singleLine = true,
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(deleteFiles) }, enabled = matches && !busy) {
                Text(stringResource(R.string.delete_server), color = if (matches && !busy) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text(stringResource(R.string.cancel)) } },
    )
}

// ---------------------------------------------------------------- overview

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OverviewTab(vm: ServerDetailViewModel, onManage: (ManagePage) -> Unit) {
    val s = vm.stats
    val activity = LocalContext.current.findFragmentActivity()
    var confirm by remember { mutableStateOf<PowerAction?>(null) }
    // "" opens the sheet with a name field; a name opens it for that player.
    var playerSheet by remember { mutableStateOf<String?>(null) }

    val page = rememberScrollState()
    ScrollToTopOnReselect("detail:0", page)
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(page)
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        vm.statsError?.let { ErrorBanner(it) }
        if (s == null && vm.statsError == null) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }

        if (s != null) StatusHero(s, vm.liveSamples.mapNotNull { it.cpu?.toFloat() })
        CtrlCard {
            Countdowns.active[vm.serverId]?.let { c -> CountdownBanner(c, onCancel = vm::cancelCountdown) }
            PowerControls(
                state = s?.state,
                pending = vm.pendingAction,
                onAction = { a -> if (a.confirmText != null) confirm = a else vm.runAction(a) },
            )
        }

        if (s != null && s.running) {
            CtrlCard(stringResource(R.string.players)) {
                if (s.playersKnown) StatRow(stringResource(R.string.online), playersText(s.online, s.max))
                if (s.players.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        s.players.forEach { name ->
                            AssistChip(
                                onClick = { playerSheet = name },
                                label = { Text(name) },
                                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            )
                        }
                    }
                } else if ((s.online ?: 0) > 0) {
                    Text(
                        stringResource(R.string.this_server_doesn_t_share_player),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                CtrlSecondaryButton(onClick = { playerSheet = "" }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.ManageAccounts, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.manage_a_player_by_name))
                }
            }
        }

        if (s != null) {
            // Only facts Crafty actually reported; unknown ones are left out rather than shown as "—".
            val facts = listOfNotNull(
                vm.version?.let { stringResource(R.string.fact_version) to it },
                s.port?.let { stringResource(R.string.fact_port) to it.toString() },
                s.worldName?.let { stringResource(R.string.fact_world) to it },
                s.worldSize?.let { stringResource(R.string.world_size) to it },
                s.mem?.let { stringResource(R.string.memory) to it },
            )
            if (facts.isNotEmpty()) {
                CtrlCard(stringResource(R.string.details)) { facts.forEach { (k, v) -> StatRow(k, v) } }
            }
        }

        CtrlLabel(stringResource(R.string.manage), Modifier.padding(start = 4.dp, top = 8.dp))
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = CtrlColors.Surface),
            border = CtrlCardBorder,
            modifier = Modifier.fillMaxWidth(),
        ) {
            ManagePage.entries.forEachIndexed { idx, page ->
                if (idx > 0) ItemDivider()
                ListItem(
                    leadingContent = { Icon(page.icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = CtrlColors.Muted) },
                    headlineContent = { Text(page.title, fontWeight = FontWeight.Medium) },
                    supportingContent = { Text(page.subtitle) },
                    trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = CtrlColors.Muted) },
                    colors = ListItemDefaults.colors(containerColor = CtrlColors.Surface),
                    modifier = Modifier.clickable { onManage(page) },
                )
            }
        }
    }

    if (vm.eulaNeeded) {
        val uri = LocalUriHandler.current
        CtrlDialog(
            onDismissRequest = vm::dismissEula,
            title = { Text(stringResource(R.string.accept_the_minecraft_eula)) },
            scrolls = true,
            text = {
                Text(
                    stringResource(R.string.this_server_won_t_start_until),
                )
            },
            confirmButton = { TextButton(onClick = vm::acceptEulaAndStart) { Text(stringResource(R.string.accept_start)) } },
            dismissButton = {
                Row {
                    TextButton(onClick = { com.vknxworks.craftyctrl.data.lock.Lock.expectReturn(); uri.openUri("https://aka.ms/MinecraftEULA") }) { Text(stringResource(R.string.read_eula)) }
                    TextButton(onClick = vm::dismissEula) { Text(stringResource(R.string.cancel)) }
                }
            },
        )
    }

    playerSheet?.let { name ->
        PlayerSheet(
            fixedName = name.ifEmpty { null },
            isBedrock = vm.info?.isBedrock == true,
            onDismiss = { playerSheet = null },
            onCommand = vm::playerCommand,
        )
    }

    confirm?.let { action ->
        PowerDialog(
            action = action,
            serverName = vm.info?.name.orEmpty(),
            onDismiss = { confirm = null },
            onConfirm = { delaySeconds, note ->
                confirm = null
                val title = "${action.label} ${vm.info?.name ?: "server"}"
                val subtitle = if (delaySeconds > 0) str(R.string.after_a_x_warning, Countdowns.human(delaySeconds)) else str(R.string.confirm_it_s_you)
                verifyUser(
                    activity, title, subtitle,
                    onSuccess = {
                        if (delaySeconds > 0) vm.startCountdown(action, delaySeconds, note) else vm.runAction(action)
                    },
                )
            },
        )
    }
}

/**
 * The server's hero: its state and uptime as a mono label row, then the giant number (players online, or CPU
 * when Crafty doesn't report players) on the accent card, and memory and CPU as metric cards underneath.
 */
@Composable
private fun StatusHero(s: ServerStats, cpuSamples: List<Float>) {
    val live = s.running || s.state == ServerState.STARTING
    val detail = when (s.state) {
        ServerState.RUNNING -> s.started?.let { uptimeShort(it) }?.let { stringResource(R.string.up_x, it) }
        ServerState.CRASHED -> stringResource(R.string.crafty_detected_a_crash)
        ServerState.STARTING -> stringResource(R.string.coming_up)
        ServerState.UPDATING -> stringResource(R.string.updating_the_server_jar)
        ServerState.STOPPED -> stringResource(R.string.not_running)
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (live) {
            val showPlayers = s.playersKnown
            CtrlHeroCard(
                label = s.state.label + " · " + if (showPlayers) stringResource(R.string.players) else "CPU",
                trailingLabel = detail,
            ) {
                // Pulse: players online (or the CPU load) as one glowing ring with the number inside.
                val ringFraction = if (showPlayers) {
                    val max = s.max ?: 0
                    if (max > 0) (s.online ?: 0).toFloat() / max else 0f
                } else {
                    ((s.cpu ?: 0.0) / 100.0).toFloat()
                }
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CtrlHeroRing(ringFraction) {
                        if (showPlayers) {
                            HeroNumber("${s.online ?: 0}", unit = s.max?.takeIf { it > 0 }?.let { " / $it" })
                        } else {
                            HeroNumber(s.cpu?.let { "%.0f".format(it) } ?: "—", unit = if (s.cpu != null) "%" else null)
                        }
                    }
                }
                if (cpuSamples.size >= 2) HeroBars(cpuSamples)
                s.description?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CtrlMetricCard(
                    "CPU",
                    s.cpu?.let { "%.0f".format(it) } ?: "—",
                    Modifier.weight(1f),
                    unit = if (s.cpu != null) "%" else null,
                    fraction = s.cpu?.let { (it / 100).toFloat() },
                    barColor = CtrlColors.Accent,
                )
                CtrlMetricCard(
                    stringResource(R.string.memory),
                    s.mem?.substringBefore(' ') ?: s.memPercent?.let { "%.0f".format(it) } ?: "—",
                    Modifier.weight(1f),
                    unit = s.mem?.substringAfter(' ', "")?.takeIf { it.isNotBlank() }?.let { " $it" } ?: if (s.mem == null && s.memPercent != null) "%" else null,
                    fraction = s.memPercent?.let { (it / 100).toFloat() },
                )
            }
        } else {
            // Not running: no accent hero, just the state in a plain card.
            CtrlCard {
                CtrlLabel(stringResource(R.string.signal_status))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(s.state.label, style = CtrlType.Metric, color = stateColor(s.state), modifier = Modifier.weight(1f))
                    StatusSquare(stateColor(s.state), size = 10.dp)
                }
                detail?.let { Text(it, style = CtrlType.MonoSmall, color = CtrlColors.Muted) }
                s.description?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = CtrlColors.Muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/** "Up 1 d 3 h" from Crafty's start timestamp; falls back to the raw text. */
private fun uptimeText(started: String): String {
    val t = parseTimestamp(started) ?: return str(R.string.up_since_x, started)
    val mins = ((System.currentTimeMillis() - t) / 60_000).coerceAtLeast(0)
    val d = mins / 1440
    val h = (mins % 1440) / 60
    val m = mins % 60
    val span = when {
        d > 0 -> str(R.string.x_d_x_h, d, h)
        h > 0 -> str(R.string.x_h_x_min, h, m)
        else -> str(R.string.x_min, m)
    }
    return str(R.string.up_x, span)
}

@Composable
private fun TileRow(
    left: @Composable (Modifier) -> Unit,
    right: @Composable (Modifier) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        left(Modifier.weight(1f))
        right(Modifier.weight(1f))
    }
}

private fun memoryText(s: ServerStats): String {
    val pct = s.memPercent?.let { "%.0f%%".format(it) }
    return listOfNotNull(s.mem, pct).joinToString(" · ").ifEmpty { "—" }
}

@Composable
private fun PowerControls(state: ServerState?, pending: PowerAction?, onAction: (PowerAction) -> Unit) {
    // Easter egg: a restart hisses like a creeper.
    val egg = rememberEgg()
    val hiss = stringResource(R.string.egg_creeper)
    LaunchedEffect(pending) { if (pending == PowerAction.RESTART) egg.fire(hiss, EggKind.Note) }
    val live = state == ServerState.RUNNING || state == ServerState.STARTING
    val idle = pending == null
    when {
        live -> {
            val actions = listOf(PowerAction.RESTART to Icons.Filled.RestartAlt, PowerAction.STOP to Icons.Filled.Stop, PowerAction.KILL to Icons.Filled.Dangerous)
            if (LocalDensity.current.fontScale > 1.5f) {
                // Very large text: three words don't fit side by side, and what Stop and Kill do must stay readable.
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    actions.forEach { (action, icon) -> PowerButton(action, icon, idle, pending, Modifier.fillMaxWidth(), onAction) }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Three equal buttons while the words are short (English); otherwise each gets room for its longest
                    // word, because every word has a line of its own.
                    val even = actions.all { it.first.label.length <= 9 }
                    actions.forEach { (action, icon) ->
                        val longest = action.label.trim().split(' ').maxOf { it.length }
                        PowerButton(action, icon, idle, pending, Modifier.weight(if (even) 1f else longest + 5f), onAction)
                    }
                }
            }
        }
        state == ServerState.UPDATING -> PowerButton(PowerAction.KILL, Icons.Filled.Dangerous, idle, pending, Modifier.fillMaxWidth(), onAction)
        else -> CtrlButton(
            onClick = { onAction(PowerAction.START) },
            enabled = idle && state != null,
            modifier = Modifier.fillMaxWidth().height(56.dp),
        ) {
            if (pending == PowerAction.START) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
            } else {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.task_start))
        }
    }
}

/** A button's label beside another button: on two lines when it is two words, and smaller rather than broken inside a word. */
@Composable
private fun ButtonWords(label: String) {
    val words = label.trim().split(' ')
    Text(
        if (words.size == 2) words.joinToString("\n") else label, maxLines = 2, softWrap = words.size > 2,
        // Not an ellipsis without wrapping: Compose then allows one line only, so two words never fit and end up tiny and cut.
        overflow = if (words.size > 2) TextOverflow.Ellipsis else TextOverflow.Clip,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center, lineHeight = 17.sp,
        autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = MaterialTheme.typography.labelLarge.fontSize, stepSize = 1.sp),
    )
}

@Composable
private fun PowerButton(
    action: PowerAction,
    icon: ImageVector,
    enabled: Boolean,
    pending: PowerAction?,
    modifier: Modifier,
    onAction: (PowerAction) -> Unit,
) {
    val content: @Composable () -> Unit = {
        if (pending == action) {
            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
        } else {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(6.dp))
        // Three buttons share the row: each word of the label has a line of its own ("Beenden / erzwingen") and gets
        // smaller until it fits, so a word is never broken in two.
        val words = action.label.trim().split(' ')
        Text(
            words.joinToString("\n"), maxLines = words.size, softWrap = false, overflow = TextOverflow.Clip, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            lineHeight = 15.sp,
            autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = MaterialTheme.typography.labelLarge.fontSize, stepSize = 1.sp),
        )
    }
    if (action.dangerous) {
        CtrlSecondaryButton(
            onClick = { onAction(action) },
            enabled = enabled,
            contentPadding = PaddingValues(horizontal = 8.dp),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = CtrlColors.Surface, contentColor = MaterialTheme.colorScheme.error, disabledContainerColor = CtrlColors.Surface),
            modifier = modifier.heightIn(min = 52.dp),
        ) { content() }
    } else {
        CtrlSecondaryButton(
            onClick = { onAction(action) },
            enabled = enabled,
            contentPadding = PaddingValues(horizontal = 8.dp),
            modifier = modifier.heightIn(min = 52.dp),
        ) { content() }
    }
}

// ---------------------------------------------------------------- console

private val presetCommands = listOf("list", "save-all", "say ", "weather clear", "time set day", "whitelist list")

@Composable
internal fun lineColor(line: String): Color = when {
    isError(line) -> ConsoleError
    isWarn(line) -> ConsoleWarn
    line.startsWith("[Crafty]") || line.startsWith("Crafty") -> ConsoleDim
    else -> ConsoleText
}

private enum class LogLevel(@StringRes private val labelRes: Int) {
    ALL(R.string.level_all), WARN(R.string.level_warnings), ERROR(R.string.level_errors);

    val label: String get() = str(labelRes)
}

/** A live console line: what kind of line it is was worked out once, when it came in. */
@Composable
private fun lineColor(line: com.vknxworks.craftyctrl.data.ConsoleLine): Color = when {
    line.isError -> ConsoleError
    line.isWarn -> ConsoleWarn
    line.fromCrafty -> ConsoleDim
    else -> ConsoleText
}

internal fun isError(line: String) = com.vknxworks.craftyctrl.data.consoleIsError(line)
internal fun isWarn(line: String) = com.vknxworks.craftyctrl.data.consoleIsWarn(line)

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun ConsoleTab(vm: ServerDetailViewModel) {
    val consoleMs = rememberRefreshMs().coerceAtMost(2_000)
    // Live over Crafty's WebSocket while the tab is on screen; the logs are polled whenever it isn't connected.
    val owner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(vm, owner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_START -> vm.startConsole()
                androidx.lifecycle.Lifecycle.Event.ON_STOP -> vm.stopConsole()
                else -> Unit
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose {
            owner.lifecycle.removeObserver(observer)
            vm.stopConsole()
        }
    }
    // While live, a slow refresh from the logs keeps the console right even if the socket goes quiet.
    val pollMs = if (vm.consoleLive) 15_000L else consoleMs
    PollWhileVisible(Triple("console-${vm.serverId}", pollMs, vm.consoleLive), pollMs) { vm.refreshLogs() }

    val listState = rememberLazyListState()
    var follow by rememberSaveable { mutableStateOf(true) }
    // Tapping the Console tab while it shows: back to the newest line, following again.
    com.vknxworks.craftyctrl.ui.OnTabReselect("detail:1") {
        follow = true
        val last = listState.layoutInfo.totalItemsCount - 1
        if (last >= 0) listState.scrollToItem(last)
    }
    var input by rememberSaveable { mutableStateOf("") }
    var searching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var level by rememberSaveable { mutableStateOf(LogLevel.ALL) }
    val clipboard = com.vknxworks.craftyctrl.ui.rememberSensitiveClipboard()
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current

    val logs = vm.logs
    val shown: List<com.vknxworks.craftyctrl.data.ConsoleLine> = remember(logs, query, level, searching) {
        val search = searching && query.isNotBlank()
        if (level == LogLevel.ALL && !search) {
            // Nothing to filter out: the lines as they are, without going through them.
            logs.list
        } else {
            logs.list.filter { line ->
                (level == LogLevel.ALL || (level == LogLevel.ERROR && line.isError) || (level == LogLevel.WARN && (line.isWarn || line.isError))) &&
                    (!search || line.text.contains(query, ignoreCase = true))
            }
        }
    }

    // Scrolling up to read pauses auto-follow; tap Follow to resume.
    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress && listState.canScrollForward) follow = false
    }
    LaunchedEffect(shown, follow) {
        if (follow && shown.isNotEmpty()) listState.scrollToItem(shown.lastIndex)
    }
    // The keyboard takes room from below: the newest lines stay in sight.
    LaunchedEffect(follow) {
        snapshotFlow { listState.layoutInfo.viewportSize.height }.collect {
            val last = listState.layoutInfo.totalItemsCount - 1
            if (follow && last >= 0) listState.scrollToItem(last)
        }
    }

    val send: () -> Unit = {
        if (input.isNotBlank()) {
            vm.sendCommand(input) { input = "" }
        }
    }

    // Online player names that complete the word being typed (after the command).
    val lastWord = input.substringAfterLast(' ')
    val playerSuggestions = if (' ' in input) {
        vm.stats?.players.orEmpty().filter { it.startsWith(lastWord, ignoreCase = true) && !it.equals(lastWord, ignoreCase = true) }
    } else {
        emptyList()
    }

    // The keyboard open on a phone on its side leaves room for the field being typed in and little else.
    var typingCommand by remember { mutableStateOf(false) }
    val tight = keyboardOnItsSide()
    Column(Modifier.fillMaxSize()) {
        if (!tight) Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ConsoleLiveBadge(vm.consoleLive)
                FilterChip(selected = follow, onClick = { follow = !follow }, label = { Text(stringResource(R.string.follow)) })
                LogLevel.entries.forEach { l ->
                    FilterChip(selected = level == l, onClick = { level = l }, label = { Text(l.label) })
                }
            }
            IconButton(onClick = { searching = !searching; if (!searching) query = "" }) {
                Icon(if (searching) Icons.Filled.Close else Icons.Filled.Search, contentDescription = if (searching) stringResource(R.string.close_search) else stringResource(R.string.search))
            }
        }
        if (searching && !(tight && typingCommand)) {
            CtrlTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.search_the_console)) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                supportingText = { Text(stringResource(R.string.x_of_x_lines, shown.size, vm.logs.size)) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            )
        }

        vm.consoleError?.takeIf { !tight }?.let {
            ErrorBanner(it, Modifier.padding(start = 12.dp, end = 12.dp, bottom = 8.dp))
        }

        Surface(
            color = ConsoleBackground,
            shape = RoundedCornerShape(22.dp),
            border = CtrlCardBorder,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        ) {
            LazyColumn(state = listState, contentPadding = PaddingValues(12.dp)) {
                // Keyed by the line's own id: lines already on screen are kept as they are while new ones come in.
                items(shown, key = { it.id }, contentType = { "line" }) { line ->
                    Text(
                        line.text,
                        color = lineColor(line),
                        fontFamily = Mono,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = {},
                                onLongClick = {
                                    haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                    clipboard.copy(line.text)
                                    vm.notify(str(R.string.line_copied))
                                },
                            ),
                    )
                }
                if (shown.isEmpty() && vm.logs.isNotEmpty()) {
                    item { Text(stringResource(R.string.no_lines_match), color = ConsoleDim, fontSize = 12.sp) }
                }
            }
        }
        if (!tight) Text(
            stringResource(R.string.long_press_a_line_to_copy),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, top = 6.dp),
        )

        if (!tight) LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (playerSuggestions.isNotEmpty()) {
                items(playerSuggestions) { name ->
                    SuggestionChip(
                        onClick = { input = input.substringBeforeLast(' ') + " " + name + " " },
                        label = { Text(name) },
                        icon = { Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    )
                }
            } else {
                val chips = (vm.recentCommands + presetCommands).distinct()
                items(chips) { cmd ->
                    SuggestionChip(
                        onClick = { input = cmd },
                        label = { Text(cmd.trim(), fontFamily = Mono) },
                    )
                }
            }
        }

        if (!tight || typingCommand) Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CtrlTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text(stringResource(R.string.command_without)) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = Mono),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send, autoCorrectEnabled = false),
                keyboardActions = KeyboardActions(onSend = { send() }),
                modifier = Modifier.weight(1f).onFocusChanged { typingCommand = it.isFocused },
            )
            Spacer(Modifier.width(8.dp))
            FilledIconButton(
                onClick = { send() },
                enabled = input.isNotBlank() && !vm.sending,
                shape = RoundedCornerShape(16.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = CtrlColors.Accent, contentColor = CtrlColors.OnAccent, disabledContainerColor = CtrlColors.Raised, disabledContentColor = CtrlColors.Inactive),
                modifier = Modifier.size(56.dp),
            ) {
                if (vm.sending) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = stringResource(R.string.send))
                }
            }
        }
    }
}

/** "LIVE" with a violet square while streaming over the WebSocket, "POLLING" with a grey one otherwise. */
@Composable
private fun ConsoleLiveBadge(live: Boolean) {
    val label = stringResource(if (live) R.string.console_live else R.string.console_polling)
    val description = stringResource(if (live) R.string.console_live_desc else R.string.console_polling_desc)
    Row(
        Modifier
            .height(32.dp)
            .semantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (live) CtrlColors.AccentText else CtrlColors.Inactive),
        )
        Spacer(Modifier.width(6.dp))
        Text(label, style = CtrlType.MonoStatus, color = if (live) CtrlColors.AccentText else CtrlColors.Muted)
    }
}

// ---------------------------------------------------------------- backups

@Composable
private fun BackupsTab(vm: ServerDetailViewModel) {
    LaunchedEffect(vm) { if (vm.backups.data == null) vm.loadBackups() }
    val state = vm.backups
    var editingTask by remember { mutableStateOf<TaskEdit?>(null) }
    var repairing by remember { mutableStateOf<ScheduledTask?>(null) }
    var editingBackup by remember { mutableStateOf<BackupConfig?>(null) }
    var restoring by remember { mutableStateOf<BackupConfig?>(null) }
    val activity = LocalContext.current.findFragmentActivity()
    // Download a backup to the phone: Android's "save as" screen makes the document, the app writes into it.
    val context = LocalContext.current.applicationContext
    var backupDownload by remember { mutableStateOf<Pair<BackupConfig, String>?>(null) }
    val backupSaver = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/zip"),
    ) { uri ->
        val pick = backupDownload
        backupDownload = null
        if (uri != null && pick != null) {
            vm.downloadBackup(context, uri, pick.first, pick.second)
            restoring = null
        } else if (uri != null) {
            vm.pickLost(context, uri)
        }
    }

    val list = rememberLazyListState()
    ScrollToTopOnReselect("detail:4", list)
    LazyColumn(
        Modifier.fillMaxSize(),
        state = list,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header") {
            TabHeader(stringResource(R.string.backup_profiles), state.loading) {
                vm.loadBackups()
                vm.loadTasks()
            }
        }
        state.error?.let { item(key = "error") { ErrorBanner(it, onRetry = vm::loadBackups) } }

        val list = state.data
        if (list != null && list.isEmpty()) {
            item(key = "empty") {
                EmptyCard(
                    title = stringResource(R.string.no_backup_profiles_found),
                    body = stringResource(R.string.you_can_still_trigger_the_server),
                    action = stringResource(R.string.back_up_now),
                    busy = vm.backupInFlight != null,
                    onAction = { vm.runBackup(null) },
                )
            }
        }
        if (vm.downloadedBytes != null) {
            item(key = "download-progress") { DownloadProgress(vm) }
        }
        vm.backupPercent?.let { percent ->
            item(key = "backup-progress") {
                Column(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        stringResource(R.string.backup_running_percent, percent),
                        style = CtrlType.MonoStatus,
                        color = CtrlColors.AccentText,
                    )
                    com.vknxworks.craftyctrl.ui.components.CtrlProgress(percent / 100f, Modifier.fillMaxWidth(), color = CtrlColors.AccentText)
                }
            }
        }
        if (list != null) {
            val backupTasks = vm.tasks.data.orEmpty().filter { it.kind == TaskAction.BACKUP }
            items(list) { b ->
                // A backup task names its config by id; tasks without one run the default config.
                val mine = backupTasks.filter { t -> t.actionId == b.id || (t.actionId == null && b.isDefault) }
                BackupCard(
                    b,
                    schedules = mine,
                    schedulesLoading = vm.tasks.loading,
                    schedulesError = vm.tasks.error,
                    busy = vm.backupInFlight == (b.id ?: ServerDetailViewModel.DEFAULT_BACKUP),
                    enabled = vm.backupInFlight == null,
                    onToggle = { t, on -> vm.setTaskEnabled(t, on) },
                    onEditTask = { t -> editingTask = TaskEdit(t, null) },
                    onRepairTask = { t -> repairing = t },
                    onAddSchedule = { editingTask = TaskEdit(null, TaskAction.BACKUP to b.id) },
                    onEdit = { editingBackup = b },
                    onRestore = { vm.loadBackupFiles(b); restoring = b },
                ) { vm.runBackup(b) }
            }
        }
        item(key = "note") {
            Text(
                stringResource(R.string.backups_run_on_the_crafty_host),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    editingTask?.let { e -> TaskEditor(vm, e) { editingTask = null } }
    repairing?.let { t -> RepairDialog(t, onDismiss = { repairing = null }) { vm.repairTask(t) } }
    restoring?.let { b ->
        RestoreDialog(
            config = b,
            files = vm.backupFiles,
            busy = vm.managing,
            running = vm.stats?.running == true,
            onDismiss = { if (!vm.managing) restoring = null },
            onDownload = { name ->
                backupDownload = b to name
                com.vknxworks.craftyctrl.data.lock.Lock.expectReturn()
                backupSaver.launch(name)
            },
            onRestore = { name, inPlace ->
                verifyUser(activity, str(R.string.restore_x, name), str(R.string.the_server_is_stopped_first), onSuccess = {
                    vm.restoreBackup(b, name, inPlace) { restoring = null }
                })
            },
            messages = vm.shown,
        )
    }
    editingBackup?.let { b ->
        BackupEditorSheet(
            config = b,
            saving = vm.savingEdit,
            onDismiss = { editingBackup = null },
            onSave = { fields -> vm.saveBackup(b, fields) { editingBackup = null } },
            messages = vm.shown,
        )
    }
}

@Composable
private fun BackupCard(
    b: BackupConfig,
    schedules: List<ScheduledTask>,
    schedulesLoading: Boolean,
    schedulesError: String?,
    busy: Boolean,
    enabled: Boolean,
    onToggle: (ScheduledTask, Boolean) -> Unit,
    onEditTask: (ScheduledTask) -> Unit,
    onRepairTask: (ScheduledTask) -> Unit,
    onAddSchedule: () -> Unit,
    onEdit: () -> Unit,
    onRestore: () -> Unit,
    onRun: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = CtrlCardBorder,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Backup, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Text(
                    b.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (b.isDefault) {
                    Surface(shape = RoundedCornerShape(9.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                        Text(
                            stringResource(R.string.default_label),
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }
            b.details.forEach { (label, value) ->
                Row {
                    Text(
                        label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width((120 * LocalDensity.current.fontScale.coerceIn(1f, 1.4f)).dp).padding(end = 8.dp),
                    )
                    Text(value, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            b.status?.let { status ->
                Row {
                    Text(
                        stringResource(R.string.last_result),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width((120 * LocalDensity.current.fontScale.coerceIn(1f, 1.4f)).dp).padding(end = 8.dp),
                    )
                    Text(
                        listOfNotNull(status, b.statusMessage).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (b.failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            HorizontalDivider(Modifier.padding(vertical = 2.dp))
            Text(stringResource(R.string.schedule), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            when {
                schedules.isNotEmpty() -> schedules.forEach { t ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onEditTask(t) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(18.dp),
                            tint = if (t.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(t.schedule, style = MaterialTheme.typography.bodyMedium)
                            if (t.name != t.actionLabel) {
                                Text(t.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (t.lacks != null) NeverRuns { onRepairTask(t) }
                        }
                        CtrlSwitch(checked = t.enabled, onCheckedChange = { onToggle(t, it) })
                    }
                }
                schedulesLoading -> Text(stringResource(R.string.loading_schedule), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                schedulesError != null -> Text(stringResource(R.string.couldn_t_load_schedules_x, schedulesError), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                else -> Text(
                    stringResource(R.string.not_scheduled_yet),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CtrlSecondaryButton(onClick = onAddSchedule, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    ButtonWords(stringResource(R.string.add_schedule))
                }
                CtrlSecondaryButton(onClick = onEdit, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    ButtonWords(stringResource(R.string.settings))
                }
            }
            CtrlSecondaryButton(onClick = onRestore, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.SettingsBackupRestore, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.restore_a_backup))
            }
            CtrlSecondaryButton(onClick = onRun, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
                if (busy) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                }
                Text(stringResource(R.string.back_up_now))
            }
        }
    }
}

// ---------------------------------------------------------------- schedules

@Composable
private fun SchedulesTab(vm: ServerDetailViewModel) {
    LaunchedEffect(vm) {
        if (vm.tasks.data == null) vm.loadTasks()
        // The editor offers backup profiles, so have them ready.
        if (vm.backups.data == null) vm.loadBackups()
    }
    val state = vm.tasks
    var editing by remember { mutableStateOf<TaskEdit?>(null) }
    var confirmRun by remember { mutableStateOf<ScheduledTask?>(null) }
    var repairing by remember { mutableStateOf<ScheduledTask?>(null) }

    val list = rememberLazyListState()
    ScrollToTopOnReselect("detail:5", list)
    LazyColumn(
        Modifier.fillMaxSize(),
        state = list,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header") { TabHeader(stringResource(R.string.scheduled_tasks), state.loading, vm::loadTasks) }
        item(key = "new") {
            CtrlSecondaryButton(onClick = { editing = TaskEdit(null, null) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.new_schedule))
            }
        }
        state.error?.let { item(key = "error") { ErrorBanner(it, onRetry = vm::loadTasks) } }

        val list = state.data
        if (list != null && list.isEmpty()) {
            item(key = "empty") {
                EmptyCard(
                    title = stringResource(R.string.no_scheduled_tasks),
                    body = stringResource(R.string.tap_new_schedule_to_restart_back),
                )
            }
        }
        if (list != null) {
            items(list, key = { it.id }) { t ->
                TaskCard(t, profileGone = t.lostProfile(vm.backups.data), onClick = { editing = TaskEdit(t, null) }, onRun = { confirmRun = t }, onRepair = { repairing = t }) { enabled -> vm.setTaskEnabled(t, enabled) }
            }
        }
    }

    editing?.let { e -> TaskEditor(vm, e) { editing = null } }
    repairing?.let { t -> RepairDialog(t, onDismiss = { repairing = null }) { vm.repairTask(t) } }
    confirmRun?.let { t ->
        CtrlDialog(
            onDismissRequest = { confirmRun = null },
            title = { Text(stringResource(R.string.run_x_now, t.name)) },
            scrolls = true,
            text = { Text(t.what) },
            confirmButton = { TextButton(onClick = { confirmRun = null; vm.runTaskNow(t) }) { Text(stringResource(R.string.run_now)) } },
            dismissButton = { TextButton(onClick = { confirmRun = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

/** What a schedule does; for Crafty's own actions the order says nothing more than the action. */
private val ScheduledTask.what: String
    get() = command?.takeIf { kind == TaskAction.COMMAND || kind == null }?.let { "$actionLabel: $it" } ?: actionLabel

/** What the task editor is opened for: an existing task, or a new one with an optional preset action. */
private data class TaskEdit(val task: ScheduledTask?, val preset: Pair<TaskAction, String?>?)

@Composable
private fun TaskEditor(vm: ServerDetailViewModel, e: TaskEdit, close: () -> Unit) {
    TaskEditorSheet(
        existing = e.task,
        backups = vm.backups.data.orEmpty(),
        saving = vm.savingEdit,
        preset = e.preset,
        onDismiss = close,
        onSave = vm::saveTask,
        onDelete = { t -> vm.deleteTask(t, close) },
        messages = vm.shown,
    )
}

@Composable
private fun RepairDialog(t: ScheduledTask, onDismiss: () -> Unit, onRepair: () -> Unit) {
    CtrlDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.repair_x, t.name)) },
        scrolls = true,
        text = { Text(stringResource(if (t.enabled) R.string.repair_on else R.string.repair_off, t.actionLabel, t.schedule)) },
        confirmButton = { TextButton(onClick = { onDismiss(); onRepair() }) { Text(stringResource(R.string.repair)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

/** Said of a schedule that Crafty has no order for, with the button that gives it one. */
@Composable
private fun NeverRuns(onRepair: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.doesn_t_run),
            Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
        TextButton(onClick = onRepair) { Text(stringResource(R.string.repair)) }
    }
}

@Composable
private fun TaskCard(t: ScheduledTask, profileGone: Boolean, onClick: () -> Unit, onRun: () -> Unit, onRepair: () -> Unit, onToggle: (Boolean) -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = CtrlCardBorder,
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.Schedule, contentDescription = null,
                tint = if (t.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(t.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(t.schedule, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    t.what,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = if (t.what != t.actionLabel) Mono else FontFamily.Default,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (profileGone) {
                    Text(stringResource(R.string.profile_gone), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                } else if (t.lacks != null) {
                    NeverRuns(onRepair)
                }
            }
            IconButton(onClick = onRun) { Icon(Icons.Filled.PlayArrow, contentDescription = stringResource(R.string.run_now)) }
            CtrlSwitch(checked = t.enabled, onCheckedChange = onToggle)
        }
    }
}

// ---------------------------------------------------------------- shared bits

@Composable
private fun TabHeader(title: String, loading: Boolean, onRefresh: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        SectionLabel(title, Modifier.weight(1f))
        if (loading) {
            CircularProgressIndicator(Modifier.size(20.dp).padding(2.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(14.dp))
        } else {
            IconButton(onClick = onRefresh) { Icon(Icons.Filled.Refresh, contentDescription = stringResource(R.string.refresh)) }
        }
    }
}

@Composable
private fun EmptyCard(
    title: String,
    body: String,
    action: String? = null,
    busy: Boolean = false,
    onAction: () -> Unit = {},
) {
    Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceContainerLow, border = CtrlCardBorder) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (action != null) {
                CtrlSecondaryButton(onClick = onAction, enabled = !busy) { Text(action) }
            }
        }
    }
}

// ---------------------------------------------------------------- management pages

/** The full-screen management pages reachable from a server. */
enum class ManagePage(val route: String, @StringRes private val titleRes: Int, @StringRes private val subtitleRes: Int, val icon: ImageVector) {
    PROPERTIES("properties", R.string.page_properties, R.string.page_properties_sub, Icons.Filled.Tune),
    PLAYERS("players", R.string.page_players, R.string.page_players_sub, Icons.Filled.Group),
    OPTIONS("options", R.string.page_options, R.string.page_options_sub, Icons.Filled.Settings),
    ADDONS("addons", R.string.page_addons, R.string.page_addons_sub, Icons.Filled.Extension),
    LOGS("logs", R.string.page_logs, R.string.page_logs_sub, Icons.Filled.Description);

    val title: String get() = str(titleRes)
    val subtitle: String get() = str(subtitleRes)
}

@Composable
private fun RestoreDialog(
    config: BackupConfig,
    files: com.vknxworks.craftyctrl.ui.Loadable<List<String>>,
    busy: Boolean,
    running: Boolean,
    onDismiss: () -> Unit,
    onDownload: (fileName: String) -> Unit,
    onRestore: (fileName: String, inPlace: Boolean) -> Unit,
    messages: PageMessages,
) {
    var picked by remember { mutableStateOf<String?>(null) }
    var typed by remember { mutableStateOf("") }
    var inPlace by remember { mutableStateOf(true) }
    var confirm by remember { mutableStateOf("") }
    val list = files.data.orEmpty()
    val name = (picked ?: typed).trim()
    val armed = confirm.trim().equals("restore", ignoreCase = true)

    CtrlDialog(
        sensitive = true,
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.SettingsBackupRestore, contentDescription = null) },
        title = { Text(stringResource(R.string.restore_from_x, config.name)) },
        scrolls = true,
        // Below the list, so that a refusal is seen wherever it is scrolled to.
        under = { PageMessagesOver(messages) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when {
                    files.loading -> LinearProgressIndicator(Modifier.fillMaxWidth())
                    list.isNotEmpty() -> {
                        Text(stringResource(R.string.pick_a_backup), style = MaterialTheme.typography.labelLarge)
                        list.take(30).forEach { f ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = !busy) { picked = f }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                androidx.compose.material3.RadioButton(selected = picked == f, onClick = { picked = f }, enabled = !busy)
                                Text(f, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    else -> {
                        Text(
                            stringResource(R.string.crafty_doesn_t_list_backup_files),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        CtrlTextField(
                            value = typed,
                            onValueChange = { typed = it },
                            label = { Text(stringResource(R.string.backup_file_name)) },
                            singleLine = true,
                            enabled = !busy,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                // Save the picked archive on the phone instead of restoring it (Crafty 4.4+).
                if (config.id != null) {
                    TextButton(onClick = { onDownload(name) }, enabled = name.isNotEmpty() && !busy) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.download_backup_to_phone))
                    }
                }
                Row(
                    Modifier.fillMaxWidth().clickable(enabled = !busy) { inPlace = !inPlace },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = inPlace, onCheckedChange = { inPlace = it }, enabled = !busy)
                    Column {
                        Text(stringResource(R.string.restore_in_place), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            if (inPlace) stringResource(R.string.backup_files_overwrite_the_current_ones)
                            else stringResource(R.string.the_server_folder_is_cleared_first),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    if (running) stringResource(R.string.restore_warning_running) else stringResource(R.string.everything_since_this_backup_is_lost),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
                CtrlTextField(
                    value = confirm,
                    onValueChange = { confirm = it },
                    placeholder = { Text("RESTORE") },
                    singleLine = true,
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = { onRestore(name, inPlace) }, enabled = name.isNotEmpty() && armed && !busy) {
                Text(stringResource(R.string.restore), color = if (name.isNotEmpty() && armed && !busy) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun CountdownBanner(c: Countdown, onCancel: () -> Unit) {
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    val onScreen = rememberOnScreen()
    LaunchedEffect(c) {
        while (true) {
            onScreen()
            now = System.currentTimeMillis()
            kotlinx.coroutines.delay(500)
        }
    }
    val left = ((c.endsAt - now) / 1000).coerceAtLeast(0)
    Column {
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Dot(CtrlColors.AccentText)
            Spacer(Modifier.width(10.dp))
            Text(
                (if (c.action == PowerAction.RESTART) stringResource(R.string.restarting_in) else stringResource(R.string.stopping_in)) + "%d:%02d".format(left / 60, left % 60),
                style = MaterialTheme.typography.bodyLarge,
                fontFamily = Mono,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onCancel) { Text(stringResource(R.string.cancel)) }
        }
        Text(
            stringResource(R.string.players_get_chat_warnings_as_it),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Confirmation for restart, stop and kill; restart and stop can warn players first. */
@Composable
private fun PowerDialog(
    action: PowerAction,
    serverName: String,
    onDismiss: () -> Unit,
    onConfirm: (delaySeconds: Int, note: String?) -> Unit,
) {
    val canWarn = action == PowerAction.RESTART || action == PowerAction.STOP
    var delay by remember { mutableStateOf(0) }
    var note by remember { mutableStateOf("") }
    CtrlDialog(
        sensitive = true,
        onDismissRequest = onDismiss,
        title = { Text("${action.label} ${serverName.ifBlank { "server" }}?") },
        scrolls = true,
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(action.confirmText.orEmpty())
                if (canWarn) {
                    Text(stringResource(R.string.when_label), style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to stringResource(R.string.now)) + listOf(1, 5, 10).map { it * 60 to stringResource(R.string.x_min, it) }.forEach { (sec, label) ->
                            FilterChip(selected = delay == sec, onClick = { delay = sec }, label = { Text(label) })
                        }
                    }
                    if (delay > 0) {
                        CtrlTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = { Text(stringResource(R.string.reason_optional)) },
                            placeholder = { Text(stringResource(R.string.e_g_updating_plugins)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(
                            stringResource(R.string.players_are_warned_in_chat_at),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    stringResource(R.string.you_ll_confirm_with_your_fingerprint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(delay, note.trim().ifEmpty { null }) }) {
                Text(
                    if (delay > 0) stringResource(R.string.warn_x, action.label.lowercase()) else action.label,
                    color = if (action.dangerous || action == PowerAction.STOP) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
