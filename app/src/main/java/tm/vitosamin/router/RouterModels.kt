package tm.vitosamin.router

import org.json.JSONObject

data class Board(
    val model: String = "OpenWrt",
    val hostname: String = "OpenWrt",
    val system: String = "",
    val release: String = "",
    val version: String = "",
)

data class SysInfo(
    val uptime: Long = 0,
    val memTotal: Long = 0,
    val memAvailable: Long = 0,
)

data class AgStatus(
    val running: Boolean = false,
    val protection: Boolean = false,
    val version: String = "",
    val dnsPort: Int = 53,
)

data class AgStats(
    val queries: Long = 0,
    val blocked: Long = 0,
    val avgMs: Double = 0.0,
)

data class AgFilter(
    val name: String,
    val url: String,
    val enabled: Boolean,
    val rules: Long,
)

data class AgFilters(
    val enabled: Boolean = false,
    val interval: Int = 24,
    val filters: List<AgFilter> = emptyList(),
    val rules: List<String> = emptyList(),
)

data class QueryItem(
    val time: String,
    val client: String,
    val domain: String,
    val reason: String,
    val status: String,
) {
    val blocked: Boolean
        get() = reason.startsWith("Filtered", ignoreCase = true) || reason.startsWith("Blocked", ignoreCase = true)
}

data class DeviceItem(
    val name: String,
    val address: String,
    val auto: Boolean = false,
)

data class VpnServer(
    val tag: String,
    val name: String,
    val protocol: String,
    val delay: Int?,
    val active: Boolean,
)

data class VpnInfo(
    val running: Boolean = false,
    val panelRunning: Boolean = false,
    val active: String = "",
    val connections: Int = 0,
    val download: Long = 0,
    val upload: Long = 0,
    val panelVersion: String = "",
    val singboxVersion: String = "",
    val servers: List<VpnServer> = emptyList(),
)

fun JSONObject.toBoard(): Board {
    val rel = optJSONObject("release") ?: JSONObject()
    return Board(
        model = optString("model", "OpenWrt"),
        hostname = optString("hostname", "OpenWrt"),
        system = optString("system", ""),
        release = rel.optString("description", ""),
        version = rel.optString("version", ""),
    )
}

fun JSONObject.toSysInfo(): SysInfo {
    val mem = optJSONObject("memory") ?: JSONObject()
    return SysInfo(
        uptime = optLong("uptime", 0),
        memTotal = mem.optLong("total", 0),
        memAvailable = mem.optLong("available", 0),
    )
}

fun JSONObject.toAgStatus() = AgStatus(
    running = optBoolean("running", false),
    protection = optBoolean("protection_enabled", false),
    version = optString("version", ""),
    dnsPort = optInt("dns_port", 53),
)

fun JSONObject.toAgStats() = AgStats(
    queries = optLong("num_dns_queries", 0),
    blocked = optLong("num_blocked_filtering", 0),
    avgMs = optDouble("avg_processing_time", 0.0),
)

fun JSONObject.toAgFilters(): AgFilters {
    val filters = mutableListOf<AgFilter>()
    optJSONArray("filters")?.let { arr ->
        for (i in 0 until arr.length()) {
            val f = arr.optJSONObject(i) ?: continue
            filters.add(AgFilter(
                name = f.optString("name", f.optString("url", "Filter")),
                url = f.optString("url", ""),
                enabled = f.optBoolean("enabled", false),
                rules = f.optLong("rules_count", 0),
            ))
        }
    }
    val rules = mutableListOf<String>()
    optJSONArray("user_rules")?.let { arr ->
        for (i in 0 until arr.length()) {
            val r = arr.optString(i, "")
            if (r.isNotBlank()) rules.add(r)
        }
    }
    return AgFilters(
        enabled = optBoolean("enabled", false),
        interval = optInt("interval", 24),
        filters = filters,
        rules = rules,
    )
}

fun JSONObject.toAgQueries(limit: Int = 20): List<QueryItem> {
    val out = mutableListOf<QueryItem>()
    val arr = optJSONArray("data") ?: return out
    for (i in 0 until minOf(arr.length(), limit)) {
        val q = arr.optJSONObject(i) ?: continue
        val question = q.optJSONObject("question") ?: JSONObject()
        out.add(QueryItem(
            time = q.optString("time", ""),
            client = q.optString("client", ""),
            domain = question.optString("name", ""),
            reason = q.optString("reason", ""),
            status = q.optString("status", ""),
        ))
    }
    return out
}

fun JSONObject.toDevices(): List<DeviceItem> {
    val out = mutableListOf<DeviceItem>()
    optJSONArray("clients")?.let { arr ->
        for (i in 0 until arr.length()) {
            val c = arr.optJSONObject(i) ?: continue
            val ids = mutableListOf<String>()
            c.optJSONArray("ids")?.let { a -> for (j in 0 until a.length()) ids.add(a.optString(j)) }
            out.add(DeviceItem(
                name = c.optString("name", "Устройство"),
                address = ids.joinToString(", "),
                auto = false,
            ))
        }
    }
    if (out.isEmpty()) {
        optJSONArray("auto_clients")?.let { arr ->
            for (i in 0 until arr.length()) {
                val c = arr.optJSONObject(i) ?: continue
                out.add(DeviceItem(
                    name = c.optString("name", "Устройство"),
                    address = c.optString("ip", ""),
                    auto = true,
                ))
            }
        }
    }
    return out.sortedBy { it.name.lowercase() }
}

fun JSONObject.toVpnInfo(): VpnInfo {
    val servers = mutableListOf<VpnServer>()
    val panel = optString("panel", "")
    if (panel.isNotBlank()) {
        try {
            val p = JSONObject(panel)
            p.optJSONArray("servers")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val s = arr.optJSONObject(i) ?: continue
                    servers.add(VpnServer(
                        tag = s.optString("tag", ""),
                        name = s.optString("name", s.optString("tag", "")),
                        protocol = s.optString("protocol", ""),
                        delay = if (s.has("delay") && !s.isNull("delay")) s.optInt("delay") else null,
                        active = s.optBoolean("active", false),
                    ))
                }
            }
        } catch (_: Exception) { }
    }
    return VpnInfo(
        running = optBoolean("singbox_running", false),
        panelRunning = optBoolean("panel_running", false),
        active = optString("active", ""),
        connections = optInt("connections", 0),
        download = optLong("download", 0),
        upload = optLong("upload", 0),
        panelVersion = optString("panel_version", ""),
        singboxVersion = optString("singbox_version", ""),
        servers = servers,
    )
}
