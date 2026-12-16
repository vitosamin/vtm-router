# VTM Router — состояние

Обновлено: 17.12.2026, Europe/Kaliningrad.

- Kotlin + Jetpack Compose, package `tm.vitosamin.router`, версия 1.0.0.
- Собран debug и подписанный release APK: `dist/vtm-router-1.0.0.apk`.
- API: LuCI ubus JSON-RPC. Проверены login, system, singbox_status, adguardhome_vtm на R4.
- Экраны: подключение, обзор, устройства, AdGuardHome, Sing-box/VPN, настройки.
- Нет фонового опроса; обновление вручную/при входе.
- APK на реальном Android-устройстве не запускался (в песочнице нет adb-устройства/эмулятора).
- Release signed ключом vtm (локальный `keystore/` не коммитится).
- Следующее: установить на телефон и проверить UI; при желании опубликовать в отдельный GitHub-репозиторий.
