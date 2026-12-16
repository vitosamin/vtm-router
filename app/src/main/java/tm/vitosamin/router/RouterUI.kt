package tm.vitosamin.router

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import tm.vitosamin.router.ui.Vtm
import java.text.NumberFormat
import java.util.Locale

private val tabs = listOf(
    Triple("Обзор", Icons.Rounded.Home, 0),
    Triple("Устройства", Icons.Rounded.Devices, 1),
    Triple("AdGuard", Icons.Rounded.Shield, 2),
    Triple("VPN", Icons.Rounded.VpnKey, 3),
    Triple("Настройки", Icons.Rounded.Settings, 4),
)

@Composable
fun RouterApp(vm: RouterViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    if (!state.connected) {
        ConnectScreen(
            host = state.host,
            username = state.username,
            busy = state.busy,
            error = state.error,
            onConnect = vm::connect,
        )
    } else {
        MainScreen(state = state, vm = vm)
    }
}

@Composable
private fun ConnectScreen(
    host: String,
    username: String,
    busy: Boolean,
    error: String?,
    onConnect: (String, String, String) -> Unit,
) {
    var hostValue by rememberSaveable(host) { mutableStateOf(host) }
    var userValue by rememberSaveable(username) { mutableStateOf(username) }
    var passValue by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
    ) {
        Spacer(Modifier.height(42.dp))
        Icon(
            painterResource(R.drawable.ic_router),
            contentDescription = null,
            tint = Vtm.Accent,
            modifier = Modifier.size(46.dp),
        )
        Spacer(Modifier.height(18.dp))
        Text("КИНЕТИК · VTM", style = MaterialTheme.typography.labelSmall, color = Vtm.Accent)
        Spacer(Modifier.height(8.dp))
        Text("VTM Router", style = MaterialTheme.typography.displaySmall, color = Vtm.Text)
        Spacer(Modifier.height(8.dp))
        Text(
            "Контроль роутера, AdGuardHome и Sing-box в одном месте.",
            style = MaterialTheme.typography.bodyLarge, color = Vtm.Dim,
        )
        Spacer(Modifier.height(28.dp))
        VCard {
            Field("Адрес роутера", hostValue, { hostValue = it }, KeyboardType.Uri, ImeAction.Next)
            Spacer(Modifier.height(12.dp))
            Field("Логин", userValue, { userValue = it }, KeyboardType.Text, ImeAction.Next)
            Spacer(Modifier.height(12.dp))
            Field("Пароль", passValue, { passValue = it }, KeyboardType.Password, ImeAction.Done, isPassword = true)
            if (!error.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(error, color = Vtm.Danger, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = { onConnect(hostValue.trim(), userValue.trim(), passValue) },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(9.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Vtm.Accent,
                    contentColor = Vtm.OnAccent,
                    disabledContainerColor = Vtm.Panel2,
                    disabledContentColor = Vtm.Dim,
                ),
            ) {
                if (busy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Vtm.OnAccent,
                    )
                } else {
                    Text("Подключиться", fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            "Пароль не сохраняется. API — LuCI ubus JSON-RPC.",
            style = MaterialTheme.typography.bodyMedium, color = Vtm.Faint,
        )
        Spacer(Modifier.height(34.dp))
        Text("OpenWrt · Banana Pi BPI-R4 · Keenetic style", style = MaterialTheme.typography.labelSmall, color = Vtm.Faint)
        Spacer(Modifier.height(4.dp))
        Text("vitosamintm", style = MaterialTheme.typography.labelSmall, color = Vtm.Dim)
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    onValue: (String) -> Unit,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    isPassword: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValue,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(9.dp),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { /* connect via button */ }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Vtm.Text,
            unfocusedTextColor = Vtm.Text,
            focusedContainerColor = Vtm.Panel2,
            unfocusedContainerColor = Vtm.Panel2,
            focusedBorderColor = Vtm.Accent,
            unfocusedBorderColor = Vtm.Border,
            focusedLabelColor = Vtm.Accent,
            unfocusedLabelColor = Vtm.Dim,
            cursorColor = Vtm.Accent,
        ),
    )
}

@Composable
private fun MainScreen(state: AppState, vm: RouterViewModel) {
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.error) {
        state.error?.let { snackbar.showSnackbar(it) }
    }
    Scaffold(
        containerColor = Vtm.Bg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = { TopBar(state, vm) },
        bottomBar = { BottomBar(state.tab, vm::selectTab) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (state.tab) {
                0 -> HomeScreen(state, vm)
                1 -> DevicesScreen(state)
                2 -> AdGuardScreen(state, vm)
                3 -> VpnScreen(state, vm)
                else -> SettingsScreen(state, vm)
            }
        }
    }
}

@Composable
private fun TopBar(state: AppState, vm: RouterViewModel) {
    Surface(color = Vtm.Panel) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("VTM Router", style = MaterialTheme.typography.titleMedium, color = Vtm.Text)
                    Text(
                        state.board?.hostname?.let { "$it · ${state.host}" } ?: state.host,
                        style = MaterialTheme.typography.labelSmall, color = Vtm.Dim,
                    )
                }
                if (state.busy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(19.dp), strokeWidth = 2.dp, color = Vtm.Accent,
                    )
                } else {
                    IconButton(onClick = vm::refresh) {
                        Icon(Icons.Rounded.Refresh, "Обновить", tint = Vtm.Text)
                    }
                }
            }
            HorizontalDivider(color = Vtm.Border)
        }
    }
}

@Composable
private fun BottomBar(selected: Int, onSelect: (Int) -> Unit) {
    NavigationBar(containerColor = Vtm.Panel, tonalElevation = 0.dp) {
        tabs.forEach { (label, icon, index) ->
            NavigationBarItem(
                selected = selected == index,
                onClick = { onSelect(index) },
                icon = { Icon(icon, label) },
                label = { Text(label, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Vtm.Accent,
                    selectedTextColor = Vtm.Accent,
                    indicatorColor = Vtm.Panel2,
                    unselectedIconColor = Vtm.Dim,
                    unselectedTextColor = Vtm.Dim,
                ),
            )
        }
    }
}

@Composable
private fun HomeScreen(state: AppState, vm: RouterViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                state.board?.hostname ?: "OpenWrt",
                style = MaterialTheme.typography.headlineSmall, color = Vtm.Text,
            )
            Text(
                state.board?.release?.takeIf { it.isNotBlank() } ?: "Данные роутера",
                style = MaterialTheme.typography.bodyMedium, color = Vtm.Dim,
            )
        }
        item {
            VCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Router, null, tint = Vtm.Accent, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Роутер", style = MaterialTheme.typography.titleMedium, color = Vtm.Text)
                        Text(
                            state.board?.model ?: "Banana Pi BPI-R4",
                            style = MaterialTheme.typography.bodyMedium, color = Vtm.Dim,
                        )
                    }
                    StatusPill("Онлайн", Vtm.Good)
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Stat("Uptime", formatUptime(state.sys?.uptime ?: 0), Modifier.weight(1f))
                    Stat("Память", memoryPercent(state.sys), Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Stat("Модель", state.board?.model?.substringBefore(" (") ?: "—", Modifier.weight(1f))
                    Stat("OpenWrt", state.board?.version?.takeIf { it.isNotBlank() } ?: "—", Modifier.weight(1f))
                }
            }
        }
        item {
            VCard(onClick = { vm.selectTab(2) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Shield, null, tint = Vtm.Accent, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("AdGuardHome", style = MaterialTheme.typography.titleMedium, color = Vtm.Text)
                        Text(
                            when {
                                state.agError != null -> "Нет доступа к API"
                                state.ag?.running == true -> "Защита ${if (state.ag?.protection == true) "включена" else "выключена"}"
                                else -> "Сервис не запущен"
                            },
                            style = MaterialTheme.typography.bodyMedium, color = Vtm.Dim,
                        )
                    }
                    StatusPill(
                        if (state.ag?.protection == true) "ON" else "OFF",
                        if (state.ag?.protection == true) Vtm.Good else Vtm.Faint,
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Stat("Запросы", formatCount(state.agStats?.queries ?: 0), Modifier.weight(1f))
                    Stat("Блок", formatCount(state.agStats?.blocked ?: 0), Modifier.weight(1f))
                    Stat("Доля", blockedPercent(state.agStats), Modifier.weight(1f))
                }
            }
        }
        item {
            VCard(onClick = { vm.selectTab(3) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.VpnKey, null, tint = Vtm.Accent, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Sing-box", style = MaterialTheme.typography.titleMedium, color = Vtm.Text)
                        Text(
                            when {
                                state.vpnError != null -> "Нет доступа к API"
                                state.vpn?.running == true -> activeServerName(state.vpn)
                                else -> "Остановлен"
                            },
                            style = MaterialTheme.typography.bodyMedium, color = Vtm.Dim,
                        )
                    }
                    StatusPill(
                        if (state.vpn?.running == true) "VPN" else "OFF",
                        if (state.vpn?.running == true) Vtm.Good else Vtm.Faint,
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Stat("Соединения", state.vpn?.connections?.toString() ?: "0", Modifier.weight(1f))
                    Stat("Принято", formatBytes(state.vpn?.download ?: 0), Modifier.weight(1f))
                    Stat("Отдано", formatBytes(state.vpn?.upload ?: 0), Modifier.weight(1f))
                }
            }
        }
        item {
            VCard(onClick = { vm.selectTab(1) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Devices, null, tint = Vtm.Accent, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Устройства", style = MaterialTheme.typography.titleMedium, color = Vtm.Text)
                        Text(
                            if (state.devices.isEmpty()) "Список пуст" else "${state.devices.size} в AdGuardHome",
                            style = MaterialTheme.typography.bodyMedium, color = Vtm.Dim,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DevicesScreen(state: AppState) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text("Устройства", style = MaterialTheme.typography.headlineSmall, color = Vtm.Text)
            Text(
                "Клиенты из AdGuardHome · ${state.devices.size}",
                style = MaterialTheme.typography.bodyMedium, color = Vtm.Dim,
            )
        }
        if (state.devices.isEmpty()) {
            item { EmptyCard("AdGuardHome не вернул список устройств") }
        } else {
            items(state.devices) { device ->
                VCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(device.name.ifBlank { "Устройство" }, style = MaterialTheme.typography.titleMedium, color = Vtm.Text)
                            Text(device.address.ifBlank { "адрес неизвестен" }, style = MaterialTheme.typography.bodyMedium, color = Vtm.Dim)
                        }
                        if (device.auto) StatusPill("AUTO", Vtm.Accent)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdGuardScreen(state: AppState, vm: RouterViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("AdGuardHome", style = MaterialTheme.typography.headlineSmall, color = Vtm.Text)
            Text(
                state.ag?.version?.let { "v$it · DNS :${state.ag?.dnsPort ?: 53}" } ?: "DNS-фильтрация",
                style = MaterialTheme.typography.bodyMedium, color = Vtm.Dim,
            )
        }
        if (state.agError != null) {
            item { ErrorCard(state.agError) }
        }
        item {
            VCard {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Stat("Запросы", formatCount(state.agStats?.queries ?: 0), Modifier.weight(1f))
                    Stat("Блок", formatCount(state.agStats?.blocked ?: 0), Modifier.weight(1f))
                    Stat("Доля", blockedPercent(state.agStats), Modifier.weight(1f))
                }
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Защита", style = MaterialTheme.typography.titleMedium, color = Vtm.Text)
                        Text(
                            if (state.ag?.protection == true) "Фильтрация включена" else "Фильтрация выключена",
                            style = MaterialTheme.typography.bodyMedium, color = Vtm.Dim,
                        )
                    }
                    Switch(
                        checked = state.ag?.protection == true,
                        onCheckedChange = vm::setProtection,
                        enabled = state.ag != null,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Vtm.OnAccent,
                            checkedTrackColor = Vtm.Accent,
                            uncheckedThumbColor = Vtm.Dim,
                            uncheckedTrackColor = Vtm.Panel2,
                            uncheckedBorderColor = Vtm.Border,
                        ),
                    )
                }
            }
        }
        item {
            VCard {
                Text("Фильтры", style = MaterialTheme.typography.titleMedium, color = Vtm.Text)
                Spacer(Modifier.height(4.dp))
                val filters = state.agFilters?.filters.orEmpty()
                if (filters.isEmpty()) {
                    Text("Список фильтров пуст", style = MaterialTheme.typography.bodyMedium, color = Vtm.Dim)
                } else {
                    filters.forEach { filter ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(filter.name, style = MaterialTheme.typography.bodyLarge, color = Vtm.Text)
                                Text(
                                    "${formatCount(filter.rules)} правил",
                                    style = MaterialTheme.typography.bodyMedium, color = Vtm.Dim,
                                )
                            }
                            Switch(
                                checked = filter.enabled,
                                onCheckedChange = { vm.setFilter(filter.url, filter.name, it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Vtm.OnAccent,
                                    checkedTrackColor = Vtm.Accent,
                                    uncheckedThumbColor = Vtm.Dim,
                                    uncheckedTrackColor = Vtm.Panel2,
                                    uncheckedBorderColor = Vtm.Border,
                                ),
                            )
                        }
                    }
                }
            }
        }
        item {
            Text("Журнал запросов", style = MaterialTheme.typography.titleMedium, color = Vtm.Text)
            Text("Последние 20 · обновление вручную", style = MaterialTheme.typography.bodyMedium, color = Vtm.Dim)
        }
        if (state.agQueries.isEmpty()) {
            item { EmptyCard("Журнал запросов пуст") }
        } else {
            items(state.agQueries) { q ->
                VCard {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text(q.domain.ifBlank { "—" }, style = MaterialTheme.typography.bodyLarge, color = if (q.blocked) Vtm.Danger else Vtm.Text)
                            Text(
                                listOf(q.client, q.time).filter { it.isNotBlank() }.joinToString(" · "),
                                style = MaterialTheme.typography.bodyMedium, color = Vtm.Dim,
                            )
                        }
                        Text(if (q.blocked) "БЛОК" else "OK", style = MaterialTheme.typography.labelSmall, color = if (q.blocked) Vtm.Danger else Vtm.Good)
                    }
                }
            }
        }
    }
}

@Composable
private fun VpnScreen(state: AppState, vm: RouterViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Sing-box", style = MaterialTheme.typography.headlineSmall, color = Vtm.Text)
            Text(
                state.vpn?.singboxVersion?.let { "sing-box $it · панель ${state.vpn?.panelVersion ?: "—"}" } ?: "VPN-клиент",
                style = MaterialTheme.typography.bodyMedium, color = Vtm.Dim,
            )
        }
        if (state.vpnError != null) {
            item { ErrorCard(state.vpnError) }
        }
        item {
            VCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(if (state.vpn?.running == true) "Запущен" else "Остановлен", style = MaterialTheme.typography.titleLarge, color = Vtm.Text)
                        Text(
                            state.vpn?.active?.takeIf { it.isNotBlank() } ?: "Активный сервер не выбран",
                            style = MaterialTheme.typography.bodyMedium, color = Vtm.Dim,
                        )
                    }
                    StatusPill(if (state.vpn?.running == true) "VPN" else "OFF", if (state.vpn?.running == true) Vtm.Good else Vtm.Faint)
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Stat("Соединения", state.vpn?.connections?.toString() ?: "0", Modifier.weight(1f))
                    Stat("Принято", formatBytes(state.vpn?.download ?: 0), Modifier.weight(1f))
                    Stat("Отдано", formatBytes(state.vpn?.upload ?: 0), Modifier.weight(1f))
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { vm.vpnAction(if (state.vpn?.running == true) "stop_singbox" else "start_singbox") },
                        enabled = !state.busy && state.vpn != null,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(9.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Vtm.Accent, contentColor = Vtm.OnAccent),
                    ) {
                        Text(if (state.vpn?.running == true) "Остановить" else "Запустить", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { vm.vpnAction("restart_singbox") },
                        enabled = !state.busy && state.vpn != null,
                        modifier = Modifier.height(44.dp),
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, Vtm.Border),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Vtm.Text),
                    ) {
                        Text("Перезапуск")
                    }
                }
            }
        }
        item {
            Text("Серверы", style = MaterialTheme.typography.titleMedium, color = Vtm.Text)
        }
        val servers = state.vpn?.servers.orEmpty()
        if (servers.isEmpty()) {
            item { EmptyCard("Список серверов пуст") }
        } else {
            items(servers) { server ->
                VCard(onClick = { if (!state.busy) vm.selectServer(server.tag) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = server.active,
                            onClick = { if (!state.busy) vm.selectServer(server.tag) },
                            colors = RadioButtonDefaults.colors(selectedColor = Vtm.Accent, unselectedColor = Vtm.Dim),
                        )
                        Column(Modifier.weight(1f)) {
                            Text(server.name, style = MaterialTheme.typography.titleMedium, color = Vtm.Text)
                            Text(
                                listOfNotNull(server.protocol.takeIf { it.isNotBlank() }, server.delay?.let { "${it} мс" }).joinToString(" · ").ifBlank { server.tag },
                                style = MaterialTheme.typography.bodyMedium, color = Vtm.Dim,
                            )
                        }
                        if (server.active) StatusPill("АКТИВЕН", Vtm.Good)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(state: AppState, vm: RouterViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Настройки", style = MaterialTheme.typography.headlineSmall, color = Vtm.Text)
        }
        item {
            VCard {
                Text("Подключение", style = MaterialTheme.typography.titleMedium, color = Vtm.Text)
                Spacer(Modifier.height(10.dp))
                InfoLine("Роутер", state.host)
                InfoLine("Логин", state.username)
                InfoLine("Пароль", "не сохраняется")
                Spacer(Modifier.height(14.dp))
                OutlinedButton(
                    onClick = vm::disconnect,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, Vtm.Border),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Vtm.Danger),
                ) { Text("Отключиться") }
            }
        }
        item {
            VCard {
                Text("О приложении", style = MaterialTheme.typography.titleMedium, color = Vtm.Text)
                Spacer(Modifier.height(10.dp))
                InfoLine("VTM Router", "1.0.0")
                InfoLine("Разработчик", "vitosamintm")
                InfoLine("Транспорт", "LuCI ubus JSON-RPC")
                InfoLine("Сервисы", "AdGuardHome VTM · Singbox VTM")
                Spacer(Modifier.height(8.dp))
                Text(
                    "Данные обновляются только при открытии экрана и по кнопке обновления. Фонового опроса нет.",
                    style = MaterialTheme.typography.bodyMedium, color = Vtm.Dim,
                )
            }
        }
    }
}

@Composable
private fun VCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = if (onClick != null) modifier.clickable(onClick = onClick) else modifier,
        shape = RoundedCornerShape(16.dp),
        color = Vtm.Panel,
        border = BorderStroke(1.dp, Vtm.Border),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), content = content)
    }
}

@Composable
private fun Stat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Vtm.Faint)
        Spacer(Modifier.height(5.dp))
        Text(value, style = MaterialTheme.typography.titleLarge, color = Vtm.Text, maxLines = 1)
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Vtm.Dim, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = Vtm.Text)
    }
}

@Composable
private fun StatusPill(text: String, color: Color) {
    Surface(shape = RoundedCornerShape(999.dp), color = color.copy(alpha = 0.12f)) {
        Text(
            text,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
        )
    }
}

@Composable
private fun ErrorCard(message: String) {
    Surface(shape = RoundedCornerShape(16.dp), color = Vtm.Danger.copy(alpha = 0.10f), border = BorderStroke(1.dp, Vtm.Danger.copy(alpha = 0.35f))) {
        Text(
            message,
            color = Vtm.Danger,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth().padding(14.dp),
        )
    }
}

@Composable
private fun EmptyCard(message: String) {
    VCard {
        Text(message, style = MaterialTheme.typography.bodyMedium, color = Vtm.Dim)
    }
}

private fun formatCount(value: Long): String = NumberFormat.getIntegerInstance().format(value)

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "0 Б"
    val kb = 1024.0
    val mb = kb * 1024.0
    val gb = mb * 1024.0
    return when {
        bytes >= gb -> String.format(Locale.US, "%.1f ГБ", bytes / gb)
        bytes >= mb -> String.format(Locale.US, "%.1f МБ", bytes / mb)
        bytes >= kb -> String.format(Locale.US, "%.1f КБ", bytes / kb)
        else -> "$bytes Б"
    }
}

private fun formatUptime(seconds: Long): String {
    if (seconds <= 0) return "—"
    val days = seconds / 86400
    val hours = (seconds % 86400) / 3600
    val minutes = (seconds % 3600) / 60
    return if (days > 0) "${days}д ${hours}ч" else "${hours}ч ${minutes}м"
}

private fun memoryPercent(info: SysInfo?): String {
    if (info == null || info.memTotal <= 0) return "—"
    val used = (info.memTotal - info.memAvailable).coerceAtLeast(0)
    return String.format(Locale.US, "%.0f%%", used * 100.0 / info.memTotal)
}

private fun blockedPercent(stats: AgStats?): String {
    if (stats == null || stats.queries <= 0) return "0%"
    return String.format(Locale.US, "%.1f%%", stats.blocked * 100.0 / stats.queries)
}

private fun activeServerName(vpn: VpnInfo?): String {
    val active = vpn?.servers?.firstOrNull { it.active }
    return active?.name ?: vpn?.active?.takeIf { it.isNotBlank() } ?: "Запущен"
}
