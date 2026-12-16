package tm.vitosamin.router

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject

data class AppState(
    val connected: Boolean = false,
    val busy: Boolean = false,
    val error: String? = null,
    val host: String = "192.168.35.1",
    val username: String = "root",
    val tab: Int = 0,
    val board: Board? = null,
    val sys: SysInfo? = null,
    val ag: AgStatus? = null,
    val agStats: AgStats? = null,
    val agFilters: AgFilters? = null,
    val agQueries: List<QueryItem> = emptyList(),
    val devices: List<DeviceItem> = emptyList(),
    val vpn: VpnInfo? = null,
    val agError: String? = null,
    val vpnError: String? = null,
)

class RouterViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("vtm_router", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(AppState(
        host = prefs.getString("host", "192.168.35.1") ?: "192.168.35.1",
        username = prefs.getString("user", "root") ?: "root",
    ))
    val state: StateFlow<AppState> = _state.asStateFlow()

    private var api: UbusClient? = null

    fun connect(host: String, username: String, password: String) {
        if (host.isBlank() || username.isBlank()) {
            _state.update { it.copy(error = "Укажите адрес и логин") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null) }
            try {
                val c = UbusClient(host)
                c.login(username, password)
                api = c
                prefs.edit().putString("host", host.trim()).putString("user", username.trim()).apply()
                _state.update { it.copy(connected = true, host = host.trim(), username = username.trim(), error = null) }
                loadInternal()
            } catch (e: Exception) {
                api = null
                _state.update { it.copy(busy = false, connected = false, error = e.message ?: "Ошибка входа") }
            }
        }
    }

    fun refresh() {
        if (!_state.value.connected) return
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null) }
            loadInternal()
        }
    }

    private suspend fun loadInternal() {
        val c = api ?: return
        val board = runCatching { c.call("system", "board").toBoard() }.getOrNull()
        val sys = runCatching { c.call("system", "info").toSysInfo() }.getOrNull()
        val vpn = runCatching { c.call("singbox_status", "status").toVpnInfo() }
        val agStatus = runCatching { c.call("adguardhome_vtm", "status").toAgStatus() }
        val agStats = runCatching { c.call("adguardhome_vtm", "stats").toAgStats() }
        val agFilters = runCatching { c.call("adguardhome_vtm", "filters").toAgFilters() }
        val agQueries = runCatching {
            c.call("adguardhome_vtm", "querylog", JSONObject().put("limit", 20)).toAgQueries(20)
        }
        val devices = runCatching { c.call("adguardhome_vtm", "clients").toDevices() }
        _state.update { it.copy(
            busy = false,
            board = board ?: it.board,
            sys = sys ?: it.sys,
            vpn = vpn.getOrNull() ?: it.vpn,
            ag = agStatus.getOrNull() ?: it.ag,
            agStats = agStats.getOrNull() ?: it.agStats,
            agFilters = agFilters.getOrNull() ?: it.agFilters,
            agQueries = agQueries.getOrNull() ?: it.agQueries,
            devices = devices.getOrNull() ?: it.devices,
            agError = agStatus.exceptionOrNull()?.message,
            vpnError = vpn.exceptionOrNull()?.message,
            error = if (board == null) "Не удалось получить данные роутера" else null,
        ) }
    }

    fun disconnect() {
        api = null
        _state.update { it.copy(
            connected = false, busy = false, error = null, tab = 0,
            board = null, sys = null, ag = null, agStats = null, agFilters = null,
            agQueries = emptyList(), devices = emptyList(), vpn = null,
            agError = null, vpnError = null,
        ) }
    }

    fun selectTab(index: Int) { _state.update { it.copy(tab = index) } }

    fun setProtection(enabled: Boolean) {
        val c = api ?: return
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null) }
            try {
                c.call("adguardhome_vtm", "set_protection", JSONObject().put("enabled", enabled))
                loadInternal()
            } catch (e: Exception) {
                _state.update { it.copy(busy = false, error = e.message) }
            }
        }
    }

    fun setFilter(url: String, name: String, enabled: Boolean) {
        val c = api ?: return
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null) }
            try {
                c.call("adguardhome_vtm", "set_url", JSONObject().put("url", url).put("name", name).put("enabled", enabled))
                loadInternal()
            } catch (e: Exception) {
                _state.update { it.copy(busy = false, error = e.message) }
            }
        }
    }

    fun vpnAction(method: String) {
        val c = api ?: return
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null) }
            try {
                c.call("singbox_status", method)
                loadInternal()
            } catch (e: Exception) {
                _state.update { it.copy(busy = false, error = e.message) }
            }
        }
    }

    fun selectServer(tag: String) {
        val c = api ?: return
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null) }
            try {
                c.call("singbox_status", "select_server", JSONObject().put("server", tag))
                loadInternal()
            } catch (e: Exception) {
                _state.update { it.copy(busy = false, error = e.message) }
            }
        }
    }
}
