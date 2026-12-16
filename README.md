# VTM Router

Android-приложение для управления роутером OpenWrt 25.12.6 (Banana Pi BPI-R4) в стиле Keenetic.

Kotlin + Jetpack Compose. Разработчик: **vitosamintm**.

## Что умеет

- Подключение к LuCI через **ubus JSON-RPC** (`/ubus`), без SSH.
- Обзор: роутер, OpenWrt, uptime, память, AdGuardHome, Sing-box, устройства.
- Устройства из AdGuardHome (`clients`).
- AdGuardHome VTM: защита, фильтры, журнал последних 20 запросов.
- Singbox VTM: статус, серверы, переключение сервера, старт/стоп/перезапуск.
- Настройки подключения и сведения о приложении.

Фонового опроса нет: данные загружаются при подключении и по кнопке обновления.

## Сборка

```bash
export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android-sdk
./gradlew assembleDebug --no-daemon
./gradlew assembleRelease --no-daemon
```

Для release-сборки локально нужен `keystore.properties` + `keystore/vtm.jks` (не коммитятся).
Готовый APK: `dist/vtm-router-1.0.0.apk`.

## API

`UbusClient` логинится через `session.login`, затем вызывает объекты:

- `system.board`, `system.info`
- `adguardhome_vtm.status/stats/filters/querylog/clients/set_protection/set_url`
- `singbox_status.status/select_server/start_singbox/stop_singbox/restart_singbox`

Пароль источника не сохраняется; адрес и логин запоминаются в SharedPreferences.
API-доступ требует пользователя с правами root (текущая настройка R4).
