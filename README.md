# WrtForge

**WrtForge** — Android-приложение (Kotlin, Jetpack Compose, Material 3) для сборки пользовательских прошивок **OpenWrt**, включая архивные роутеры **TP-Link (4/32 МБ и 8/32–128 МБ)** на **OpenWrt 19.07.10**.

## Возможности

- **Облачная сборка OpenWrt ASU** (`sysupgrade.openwrt.org`): выбор релиза, поиск по каталогу устройств, добавление/исключение пакетов, скрипты первого запуска `uci-defaults`, очередь и история сборок, загрузка готовых `.bin` через `DownloadManager`.
- **Архивный режим OpenWrt 19.07.10 (EOL)**:
  - Прямая загрузка готовых образов с `archive.openwrt.org`.
  - Расширенный список старых роутеров **TP-Link** с фильтрацией по объёму памяти:
    - **4/32 МБ** (`ar71xx/tiny`): TL-WR740N v1–v6, TL-WR741ND v1/v2/v4, TL-WR743ND v1/v2, TL-WR841N v8–v12, TL-WR941ND v2/v4/v5/v6, TL-MR3020 v1, TL-MR3220 v2, TL-MR3420 v2, TL-WA801ND v2, TL-WA901ND v4.
    - **8/32, 8/64 и 8/128 МБ** (`ar71xx/generic`, `ramips/mt76x8`, `ramips/mt7620`): TL-WR842N/ND v1–v3, TL-WR1043ND v1–v3, TL-WR2543N v1, TL-WDR3500/3600/4300 v1, TL-WR841N v13, Archer C20i, Archer C50 v1.
  - Динамическая шкала оценки flash-памяти (4 МБ / 8 МБ).
- **Профиль оптимизации и очистки `DCBEELINEKZ`**:
  - `zram-swap` (с сохранением `CONFIG_KERNEL_SWAP=y`) и `PROCD_ZRAM_TMPFS`.
  - Замена `vi` на `nano`, отключение `logd`, авто-включение Wi-Fi (`99_wireless_on`, SSID `OpenWrt-XXXX` из MAC).
  - SquashFS: `TARGET_SQUASHFS_BLOCK_SIZE=256`, `CONFIG_SQUASHFS_FRAGMENT_CACHE_SIZE=1`.
  - Очистка ядра и Wi-Fi (`CRASHLOG`, `KALLSYMS`, `DEBUG_INFO`, `ELF_CORE`, `MAGIC_SYSRQ`, `MAC80211_DEBUGFS`, `MAC80211_MESH`) + дополнительные безопасные флаги (`CONFIG_IPV6`, `CONFIG_DEBUG`, `KERNEL_AIO`, `CGROUPS`, `NAMESPACES`, `PERF_EVENTS`, `AUDIT`, `PRINTK_TIME`, справка и IPv6 в BusyBox) и удаление неиспользуемого USB/ext4.
  - Защита `debugfs` ядра (не отключается, чтобы не пропал `overlay`).
  - Опасные и экспериментальные опции (`tplinkpart.c` / разблокировка записи `u-boot`, `CONFIG_STRIP_KERNEL_EXPORTS`, `CONFIG_USE_MKLIBS`) выключены по умолчанию.
- **Генератор команд и скриптов**: `make image`, полный `.sh` скрипт для ImageBuilder и скрипт сборки из исходников с `.config` от **DCBEELINEKZ**.
- **Пресеты и настройки**: встроенные и пользовательские пресеты, настройка адресов ASU/Downloads, светлая/тёмная/системная тема.

## Сборка APK через GitHub Actions

В репозитории настроен workflow [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml), использующий актуальные версии actions под **Node.js 24**:

- `actions/checkout@v5`
- `actions/setup-java@v5` (Temurin JDK 17)
- `android-actions/setup-android@v4`
- `gradle/actions/setup-gradle@v6`
- `actions/upload-artifact@v6`

Чтобы получить APK:
1. Откройте вкладку **Actions** в репозитории GitHub.
2. Запустите **Build Android APK** (или сделайте `push` в `main` / `master`).
3. Скачайте артефакт **`WrtForge-debug-apk`** со страницы выполненного запуска.

## Локальная сборка

```bash
cp .env.example .env   # при отсутствии .env
chmod +x gradlew
./gradlew assembleDebug
```

Готовый файл появится в `app/build/outputs/apk/debug/`.

## Авторство и благодарности

- Профиль оптимизации ядра, SquashFS, `zram-swap`, `99_wireless_on` и методики очистки для старых роутеров TP-Link — **DCBEELINEKZ**.
