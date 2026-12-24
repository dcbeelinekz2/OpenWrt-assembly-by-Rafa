package com.example.data.util

import com.example.data.model.FirmwarePreset
import com.example.data.model.PackageCategory
import com.example.data.model.PackageItem
import com.example.data.model.UciTemplate

object PackagePresets {
    val categories: List<PackageCategory> = listOf(
        PackageCategory(
            id = "luci",
            title = "LuCI и локализация",
            subtitle = "Веб-интерфейс, русский язык и облачное обновление",
            packages = listOf(
                PackageItem("luci", "Стандартный веб-интерфейс OpenWrt"),
                PackageItem("luci-ssl", "HTTPS (uhttpd + SSL) для LuCI"),
                PackageItem("luci-i18n-base-ru", "Русский перевод интерфейса LuCI"),
                PackageItem("luci-app-attendedsysupgrade", "Обновление прошивки с сохранением пакетов"),
                PackageItem("luci-app-statistics", "Графики нагрузки и температуры (collectd)"),
                PackageItem("luci-theme-material", "Минималистичная тема Material для LuCI"),
            ),
        ),
        PackageCategory(
            id = "vpn",
            title = "VPN и шифрование",
            subtitle = "Туннелирование, WireGuard и сетевой доступ",
            packages = listOf(
                PackageItem("luci-proto-wireguard", "Веб-интерфейс и протокол WireGuard"),
                PackageItem("wireguard-tools", "Утилиты wg для управления туннелями"),
                PackageItem("qrencode", "Генерация QR-кодов конфигов WireGuard"),
                PackageItem("openvpn-openssl", "Классический OpenVPN с OpenSSL"),
                PackageItem("luci-app-openvpn", "Управление OpenVPN через LuCI"),
                PackageItem("tailscale", "Mesh-сеть Tailscale (требуется >= 16 МБ flash)"),
            ),
        ),
        PackageCategory(
            id = "dns_adblock",
            title = "DNS и блокировка рекламы",
            subtitle = "DoH/DoT шифрование и фильтрация трекеров",
            packages = listOf(
                PackageItem("adblock", "Лёгкий блокировщик рекламы на уровне DNS"),
                PackageItem("luci-app-adblock", "Интерфейс управления Adblock в LuCI"),
                PackageItem("https-dns-proxy", "DNS-over-HTTPS (Cloudflare, AdGuard и др.)"),
                PackageItem("luci-app-https-dns-proxy", "Настройка DoH через LuCI"),
                PackageItem("stubby", "DNS-over-TLS резолвер"),
                PackageItem("banip", "Блокировка IP-подсетей и угроз"),
            ),
        ),
        PackageCategory(
            id = "qos_net",
            title = "Сеть, QoS и Mesh",
            subtitle = "Сглаживание пинга, Wake-on-LAN и роуминг",
            packages = listOf(
                PackageItem("sqm-scripts", "Smart Queue Management (CAKE/fq_codel)"),
                PackageItem("luci-app-sqm", "Настройка SQM и борьба с bufferbloat"),
                PackageItem("luci-app-wol", "Удалённое включение ПК (Wake-on-LAN)"),
                PackageItem("luci-app-upnp", "Автопроброс портов UPnP / NAT-PMP"),
                PackageItem("luci-app-ddns", "Динамический DNS (DuckDNS, Cloudflare)"),
                PackageItem("wpad-openssl", "WPA3-SAE, 802.11r/k/v роуминг и mesh"),
            ),
        ),
        PackageCategory(
            id = "storage_usb",
            title = "USB и хранилище",
            subtitle = "Файловые системы, Samba4 и модемы",
            packages = listOf(
                PackageItem("kmod-usb-storage", "Поддержка USB-флешек и дисков"),
                PackageItem("block-mount", "Автомонтирование разделов и Extroot"),
                PackageItem("kmod-fs-ext4", "Файловая система ext4"),
                PackageItem("kmod-fs-exfat", "Файловая система exFAT"),
                PackageItem("luci-app-samba4", "Сетевая шара SMB3 / Samba4"),
                PackageItem("luci-app-hd-idle", "Парковка HDD при простое"),
            ),
        ),
        PackageCategory(
            id = "cli_diag",
            title = "CLI и диагностика",
            subtitle = "Консольные утилиты, тесты скорости и отладка",
            packages = listOf(
                PackageItem("htop", "Интерактивный монитор процессов"),
                PackageItem("nano", "Удобный текстовый редактор"),
                PackageItem("curl", "HTTP/HTTPS клиент командной строки"),
                PackageItem("iperf3", "Замер реальной пропускной способности сети"),
                PackageItem("tcpdump-mini", "Анализатор сетевых пакетов"),
                PackageItem("mtr-json", "Комбинированный ping + traceroute"),
                PackageItem("irqbalance", "Балансировка прерываний по ядрам CPU"),
            ),
        ),
    )

    val builtInPresets: List<FirmwarePreset> = listOf(
        FirmwarePreset(
            id = -10,
            name = "TL-WR740N: Мин. LuCI (4 МБ)",
            description = "OpenWrt 19.07.10 для 4/32 МБ: вырезает PPPoE и IPv6, оставляет лёгкий веб-интерфейс LuCI",
            addedPackages = listOf(
                "uhttpd",
                "luci-mod-admin-full",
                "luci-theme-bootstrap",
                "luci-app-firewall",
                "luci-proto-ppp",
            ),
            removedPackages = listOf(
                "ppp",
                "ppp-mod-pppoe",
                "ip6tables",
                "odhcp6c",
                "odhcpd-ipv6only",
                "kmod-ipv6",
                "dnsmasq",
            ),
            uciDefaults = "",
            filesystem = "squashfs",
            rootfsSize = null,
            isBuiltIn = true,
            iconKey = "router",
        ),
        FirmwarePreset(
            id = -11,
            name = "TL-WR740N: Точка доступа (CLI)",
            description = "Максимально лёгкий и стабильный образ без LuCI — больше свободной RAM и flash на 4/32",
            addedPackages = listOf("wpad-mini"),
            removedPackages = listOf(
                "luci",
                "uhttpd",
                "ppp",
                "ppp-mod-pppoe",
                "ip6tables",
                "odhcp6c",
                "odhcpd-ipv6only",
                "opkg",
            ),
            uciDefaults = "",
            filesystem = "squashfs",
            rootfsSize = null,
            isBuiltIn = true,
            iconKey = "wifi",
        ),
        FirmwarePreset(
            id = -12,
            name = "TL-WR740N: Роутер WAN/PPPoE",
            description = "Сохраняет PPPoE для провайдера, но удаляет IPv6 и лишние утилиты для экономии 4 МБ flash",
            addedPackages = listOf("ppp", "ppp-mod-pppoe"),
            removedPackages = listOf(
                "ip6tables",
                "odhcp6c",
                "odhcpd-ipv6only",
                "kmod-ipv6",
                "opkg",
            ),
            uciDefaults = "",
            filesystem = "squashfs",
            rootfsSize = null,
            isBuiltIn = true,
            iconKey = "shield",
        ),
        FirmwarePreset(
            id = -1,
            name = "Домашний роутер RU",
            description = "LuCI с HTTPS, русский язык, Attended Sysupgrade и базовые CLI-утилиты",
            addedPackages = listOf(
                "luci",
                "luci-ssl",
                "luci-i18n-base-ru",
                "luci-app-attendedsysupgrade",
                "htop",
                "nano",
                "curl",
            ),
            removedPackages = emptyList(),
            uciDefaults = "",
            filesystem = "squashfs",
            rootfsSize = null,
            isBuiltIn = true,
            iconKey = "home",
        ),
        FirmwarePreset(
            id = -2,
            name = "VPN-шлюз WireGuard",
            description = "WireGuard с LuCI, QR-кодами, DNS-over-HTTPS и SQM для низкого пинга",
            addedPackages = listOf(
                "luci",
                "luci-ssl",
                "luci-i18n-base-ru",
                "luci-proto-wireguard",
                "wireguard-tools",
                "qrencode",
                "https-dns-proxy",
                "luci-app-https-dns-proxy",
                "luci-app-sqm",
            ),
            removedPackages = emptyList(),
            uciDefaults = "",
            filesystem = "squashfs",
            rootfsSize = null,
            isBuiltIn = true,
            iconKey = "vpn",
        ),
        FirmwarePreset(
            id = -3,
            name = "Антиреклама и защита",
            description = "Adblock, BanIP, DoH-шифрование DNS и удобный веб-интерфейс",
            addedPackages = listOf(
                "luci",
                "luci-ssl",
                "luci-i18n-base-ru",
                "adblock",
                "luci-app-adblock",
                "banip",
                "https-dns-proxy",
                "luci-app-https-dns-proxy",
            ),
            removedPackages = emptyList(),
            uciDefaults = "",
            filesystem = "squashfs",
            rootfsSize = null,
            isBuiltIn = true,
            iconKey = "shield",
        ),
        FirmwarePreset(
            id = -4,
            name = "Компактная точка доступа",
            description = "Убирает PPPoE и лишние службы — идеально для 8 МБ flash и режима AP",
            addedPackages = listOf("luci", "luci-i18n-base-ru"),
            removedPackages = listOf("ppp", "ppp-mod-pppoe", "odhcpd-ipv6only"),
            uciDefaults = "",
            filesystem = "squashfs",
            rootfsSize = null,
            isBuiltIn = true,
            iconKey = "wifi",
        ),
    )

    val legacyTpLinkDevices: List<com.example.data.model.OpenWrtDevice> = listOf(
        // --- 4 MB Flash / 32 MB RAM (ar71xx/tiny) ---
        com.example.data.model.OpenWrtDevice("tl-wr740n-v4", "TP-Link TL-WR740N v4", "TP-Link", "TL-WR740N v4", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-wr740n-v5", "TP-Link TL-WR740N v5", "TP-Link", "TL-WR740N v5", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-wr740n-v6", "TP-Link TL-WR740N v6", "TP-Link", "TL-WR740N v6", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-wr740n-v3", "TP-Link TL-WR740N v3", "TP-Link", "TL-WR740N v3", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-wr740n-v2", "TP-Link TL-WR740N v2", "TP-Link", "TL-WR740N v2", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-wr740n-v1", "TP-Link TL-WR740N v1", "TP-Link", "TL-WR740N v1", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-wr741nd-v4", "TP-Link TL-WR741ND v4", "TP-Link", "TL-WR741ND v4", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-wr741nd-v2", "TP-Link TL-WR741ND v2", "TP-Link", "TL-WR741ND v2", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-wr741nd-v1", "TP-Link TL-WR741ND v1", "TP-Link", "TL-WR741ND v1", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-wr743nd-v2", "TP-Link TL-WR743ND v2", "TP-Link", "TL-WR743ND v2", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-wr743nd-v1", "TP-Link TL-WR743ND v1", "TP-Link", "TL-WR743ND v1", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-wr841-v8", "TP-Link TL-WR841N v8", "TP-Link", "TL-WR841N v8", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-wr841-v9", "TP-Link TL-WR841N v9", "TP-Link", "TL-WR841N v9", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-wr841-v10", "TP-Link TL-WR841N v10", "TP-Link", "TL-WR841N v10", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-wr841-v11", "TP-Link TL-WR841N v11", "TP-Link", "TL-WR841N v11", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-wr841-v12", "TP-Link TL-WR841N v12", "TP-Link", "TL-WR841N v12", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-wr941-v2", "TP-Link TL-WR941ND v2", "TP-Link", "TL-WR941ND v2", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-wr941-v4", "TP-Link TL-WR941ND v4", "TP-Link", "TL-WR941ND v4", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-wr941-v5", "TP-Link TL-WR941ND v5", "TP-Link", "TL-WR941ND v5", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-wr941-v6", "TP-Link TL-WR941ND v6", "TP-Link", "TL-WR941ND v6", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-mr3020-v1", "TP-Link TL-MR3020 v1", "TP-Link", "TL-MR3020 v1", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-mr3220-v2", "TP-Link TL-MR3220 v2", "TP-Link", "TL-MR3220 v2", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-mr3420-v2", "TP-Link TL-MR3420 v2", "TP-Link", "TL-MR3420 v2", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-wa801nd-v2", "TP-Link TL-WA801ND v2", "TP-Link", "TL-WA801ND v2", "ar71xx", "tiny", "19.07.10", 4, 32),
        com.example.data.model.OpenWrtDevice("tl-wa901nd-v4", "TP-Link TL-WA901ND v4", "TP-Link", "TL-WA901ND v4", "ar71xx", "tiny", "19.07.10", 4, 32),
        // --- 8 MB Flash / 32, 64, 128 MB RAM (ar71xx/generic & ramips) ---
        com.example.data.model.OpenWrtDevice("tl-wr842n-v1", "TP-Link TL-WR842ND v1", "TP-Link", "TL-WR842ND v1", "ar71xx", "generic", "19.07.10", 8, 32),
        com.example.data.model.OpenWrtDevice("tl-wr842n-v2", "TP-Link TL-WR842ND v2", "TP-Link", "TL-WR842ND v2", "ar71xx", "generic", "19.07.10", 8, 32),
        com.example.data.model.OpenWrtDevice("tl-wr842n-v3", "TP-Link TL-WR842N v3", "TP-Link", "TL-WR842N v3", "ar71xx", "generic", "19.07.10", 8, 64),
        com.example.data.model.OpenWrtDevice("tl-wr1043nd-v1", "TP-Link TL-WR1043ND v1", "TP-Link", "TL-WR1043ND v1", "ar71xx", "generic", "19.07.10", 8, 32),
        com.example.data.model.OpenWrtDevice("tl-wr1043nd-v2", "TP-Link TL-WR1043ND v2", "TP-Link", "TL-WR1043ND v2", "ar71xx", "generic", "19.07.10", 8, 64),
        com.example.data.model.OpenWrtDevice("tl-wr1043nd-v3", "TP-Link TL-WR1043ND v3", "TP-Link", "TL-WR1043ND v3", "ar71xx", "generic", "19.07.10", 8, 64),
        com.example.data.model.OpenWrtDevice("tl-wr2543-v1", "TP-Link TL-WR2543N v1", "TP-Link", "TL-WR2543N v1", "ar71xx", "generic", "19.07.10", 8, 64),
        com.example.data.model.OpenWrtDevice("tl-wdr3500-v1", "TP-Link TL-WDR3500 v1", "TP-Link", "TL-WDR3500 v1", "ar71xx", "generic", "19.07.10", 8, 128),
        com.example.data.model.OpenWrtDevice("tl-wdr3600-v1", "TP-Link TL-WDR3600 v1", "TP-Link", "TL-WDR3600 v1", "ar71xx", "generic", "19.07.10", 8, 128),
        com.example.data.model.OpenWrtDevice("tl-wdr4300-v1", "TP-Link TL-WDR4300 v1", "TP-Link", "TL-WDR4300 v1", "ar71xx", "generic", "19.07.10", 8, 128),
        com.example.data.model.OpenWrtDevice("tl-wr841n-v13", "TP-Link TL-WR841N v13", "TP-Link", "TL-WR841N v13", "ramips", "mt76x8", "19.07.10", 8, 64),
        com.example.data.model.OpenWrtDevice("ArcherC20i", "TP-Link Archer C20i", "TP-Link", "Archer C20i", "ramips", "mt7620", "19.07.10", 8, 64),
        com.example.data.model.OpenWrtDevice("ArcherC50v1", "TP-Link Archer C50 v1", "TP-Link", "Archer C50 v1", "ramips", "mt7620", "19.07.10", 8, 64),
    )

    val legacyWr740nDevices: List<com.example.data.model.OpenWrtDevice>
        get() = legacyTpLinkDevices

    // Approximate compressed squashfs footprint (KB) for 19.07 ar71xx/tiny planning
    private val pkgSizeKb: Map<String, Int> = mapOf(
        "luci" to 380,
        "luci-ssl" to 460,
        "luci-i18n-base-ru" to 95,
        "luci-mod-admin-full" to 210,
        "luci-theme-bootstrap" to 65,
        "luci-app-firewall" to 55,
        "luci-proto-ppp" to 28,
        "luci-app-attendedsysupgrade" to 70,
        "luci-app-statistics" to 420,
        "luci-proto-wireguard" to 260,
        "wireguard-tools" to 95,
        "openvpn-openssl" to 620,
        "tailscale" to 6500,
        "adblock" to 120,
        "https-dns-proxy" to 180,
        "curl" to 260,
        "nano" to 130,
        "htop" to 110,
        "tcpdump-mini" to 210,
        "iperf3" to 180,
        "uhttpd" to 58,
        "ppp" to 170,
        "ppp-mod-pppoe" to 42,
        "ip6tables" to 85,
        "odhcp6c" to 45,
        "odhcpd-ipv6only" to 72,
        "kmod-ipv6" to 240,
        "opkg" to 165,
        "dnsmasq" to 145,
        "wpad-mini" to 190,
        "wpad-openssl" to 540,
        "wpad-basic" to 280,
        "kmod-ppp" to 48,
        "kmod-pppoe" to 24,
        "kmod-pppox" to 16,
        "luci-proto-ipv6" to 24,
        "uclient-fetch" to 28,
        "libuclient" to 32,
        "firewall" to 60,
        "iptables" to 120,
        "kmod-usb-core" to 85,
        "kmod-usb2" to 42,
        "kmod-usb-ohci" to 28,
        "kmod-usb-storage" to 55,
        "kmod-fs-ext4" to 110,
        "zram-swap" to 22,
    )

    val debloatGroups: List<com.example.data.model.DebloatGroup> = listOf(
        com.example.data.model.DebloatGroup(
            id = "ipv6",
            title = "Вырезать IPv6 стек",
            description = "Удаляет поддержку IPv6, DHCPv6 и маршрутизацию ip6tables",
            packagesToRemove = listOf("ip6tables", "odhcp6c", "odhcpd-ipv6only", "kmod-ipv6", "luci-proto-ipv6"),
            approxSavedKb = 466,
            disabledServices = listOf("odhcpd"),
        ),
        com.example.data.model.DebloatGroup(
            id = "ppp",
            title = "Вырезать PPP / PPPoE",
            description = "Удаляет PPP, PPPoE и драйверы ядра для туннелей провайдера",
            packagesToRemove = listOf("ppp", "ppp-mod-pppoe", "kmod-ppp", "kmod-pppoe", "kmod-pppox", "luci-proto-ppp"),
            approxSavedKb = 328,
            warning = "Не включайте, если провайдер использует PPPoE!",
        ),
        com.example.data.model.DebloatGroup(
            id = "opkg",
            title = "Вырезать opkg и fetch",
            description = "Убирает пакетный менеджер (на 4 МБ flash пакеты всё равно не ставятся на лету)",
            packagesToRemove = listOf("opkg", "uclient-fetch", "libuclient"),
            approxSavedKb = 225,
            warning = "Пакеты можно будет менять только пересборкой прошивки",
        ),
        com.example.data.model.DebloatGroup(
            id = "luci_ssl",
            title = "Вырезать HTTPS / SSL для LuCI",
            description = "Убирает тяжёлый TLS/SSL для веб-панели (остаётся лёгкий HTTP)",
            packagesToRemove = listOf("luci-ssl", "libustream-openssl", "libustream-mbedtls", "px5g-mbedtls"),
            approxSavedKb = 460,
        ),
        com.example.data.model.DebloatGroup(
            id = "luci_all",
            title = "Полностью вырезать LuCI (только SSH)",
            description = "Максимальная экономия flash и RAM для работы роутера в режиме AP/клиента",
            packagesToRemove = listOf("luci", "uhttpd", "luci-mod-admin-full", "luci-theme-bootstrap", "luci-app-firewall"),
            approxSavedKb = 768,
            warning = "Управление останется только по SSH/консоли",
            disabledServices = listOf("uhttpd"),
        ),
        com.example.data.model.DebloatGroup(
            id = "dnsmasq",
            title = "Вырезать dnsmasq (режим точки доступа)",
            description = "Убирает DHCP и DNS-сервер, когда раздачей IP занимается главный роутер",
            packagesToRemove = listOf("dnsmasq"),
            approxSavedKb = 145,
            warning = "Только для режима AP / репитера",
            disabledServices = listOf("dnsmasq"),
        ),
        com.example.data.model.DebloatGroup(
            id = "firewall",
            title = "Вырезать Firewall / NAT (простой мост)",
            description = "Убирает межсетевой экран и iptables для чистой точки доступа или свитча",
            packagesToRemove = listOf("firewall", "iptables"),
            approxSavedKb = 180,
            warning = "Опасно для роутера, подключённого напрямую к интернету",
            disabledServices = listOf("firewall"),
        ),
        com.example.data.model.DebloatGroup(
            id = "usb_unused",
            title = "Вырезать USB-стек и ext4",
            description = "Безопасно для роутеров без USB-порта (TL-WR740N, WR841N, WR941ND и др.)",
            packagesToRemove = listOf("kmod-usb-core", "kmod-usb2", "kmod-usb-ohci", "kmod-usb-storage", "kmod-fs-ext4"),
            approxSavedKb = 320,
        ),
    )

    val optionalServices: List<Pair<String, String>> = listOf(
        "odhcpd" to "DHCPv6 / RA сервис IPv6",
        "dnsmasq" to "DHCP и локальный DNS-сервер",
        "firewall" to "Межсетевой экран iptables",
        "uhttpd" to "Веб-сервер LuCI",
        "log" to "Системный журнал (logd)",
        "sysntpd" to "Синхронизация времени NTP",
        "telnet" to "Устаревший Telnet",
    )

    /**
     * Parses a raw package/cleanup snippet copied from guides (e.g. DCBEELINEKZ profile):
     * supports `PACKAGES="-ppp -ip6tables luci"`, spaces, commas, or newlines.
     */
    fun parseRawPackageList(raw: String): Pair<Set<String>, Set<String>> {
        val added = linkedSetOf<String>()
        val removed = linkedSetOf<String>()
        var cleaned = raw.trim()
        // If user pasted a full `make image ... PACKAGES="..."` line, extract inside quotes
        val pkgRegex = Regex("""PACKAGES\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE)
        pkgRegex.find(cleaned)?.groupValues?.getOrNull(1)?.let { extracted ->
            cleaned = extracted
        }
        cleaned.split(Regex("""[\s,;]+"""))
            .map { it.trim().trim('"', '\'') }
            .filter { it.isNotEmpty() && !it.startsWith("#") && !it.contains("=") }
            .forEach { token ->
                when {
                    token.startsWith("-") -> {
                        val pkg = token.removePrefix("-").trim()
                        if (pkg.isNotEmpty() && pkg.matches(Regex("[a-zA-Z0-9._+-]+"))) {
                            removed.add(pkg)
                            added.remove(pkg)
                        }
                    }
                    token.startsWith("+") -> {
                        val pkg = token.removePrefix("+").trim()
                        if (pkg.isNotEmpty() && pkg.matches(Regex("[a-zA-Z0-9._+-]+"))) {
                            added.add(pkg)
                            removed.remove(pkg)
                        }
                    }
                    token.matches(Regex("[a-zA-Z0-9._+-]+")) -> {
                        added.add(token)
                        removed.remove(token)
                    }
                }
            }
        return added to removed
    }

    fun estimateTinyFlash(
        addedPackages: Set<String>,
        removedPackages: Set<String>,
        flashMb: Int = 4,
    ): com.example.data.model.FlashEstimate {
        val is8Mb = flashMb >= 8
        // Base kernel + rootfs + Wi-Fi for OpenWrt 19.07.10 (ar71xx/tiny ~3450 KB; 8 MB generic ~3850 KB)
        var total = if (is8Mb) 3850 else 3450
        addedPackages.forEach { pkg ->
            total += pkgSizeKb[pkg] ?: 110
        }
        removedPackages.forEach { pkg ->
            total -= pkgSizeKb[pkg] ?: 60
        }
        return com.example.data.model.FlashEstimate(
            estimatedKb = total.coerceAtLeast(2200),
            limitKb = if (is8Mb) 7936 else 3968,
        )
    }

    val uciTemplates: List<UciTemplate> = listOf(
        UciTemplate(
            id = "wifi_mac_dcbeelinekz",
            title = "Wi-Fi авто (OpenWrt-XXXX из MAC)",
            description = "Скрипт 99_wireless_on (DCBEELINEKZ): включает wlan0 и задаёт SSID по последним 4 символам MAC",
            script = com.example.data.model.SourceBuildTweaks.WIRELESS_ON_SCRIPT.removePrefix("#!/bin/sh\n\n").removeSuffix("\n\nexit 0"),
        ),
        UciTemplate(
            id = "wifi_19_safe",
            title = "Wi-Fi для TL-WR740N (19.07)",
            description = "Включает 2.4 ГГц с WPA2-PSK (без тяжёлого WPA3) и регионом RU",
            script = """
                uci set wireless.radio0.country='RU'
                uci set wireless.radio0.hwmode='11g'
                uci set wireless.radio0.disabled='0'
                uci set wireless.default_radio0.ssid='WR740N-OpenWrt'
                uci set wireless.default_radio0.encryption='psk2'
                uci set wireless.default_radio0.key='ChangeMe1234'
                uci commit wireless
            """.trimIndent(),
        ),
        UciTemplate(
            id = "lan_ip",
            title = "Сменить IP роутера",
            description = "Назначает LAN-адрес 192.168.10.1 вместо 192.168.1.1",
            script = """
                uci set network.lan.ipaddr='192.168.10.1'
                uci commit network
            """.trimIndent(),
        ),
        UciTemplate(
            id = "timezone",
            title = "Имя хоста и Москва (MSK)",
            description = "Задаёт hostname и часовой пояс Europe/Moscow",
            script = """
                uci set system.@system[0].hostname='WrtForge-Router'
                uci set system.@system[0].zonename='Europe/Moscow'
                uci set system.@system[0].timezone='MSK-3'
                uci commit system
            """.trimIndent(),
        ),
        UciTemplate(
            id = "wifi",
            title = "Настроить Wi-Fi (WPA3/24.10)",
            description = "Для современных роутеров OpenWrt 23.05/24.10 с sae-mixed",
            script = """
                uci set wireless.radio0.country='RU'
                uci set wireless.radio0.disabled='0'
                uci set wireless.default_radio0.ssid='OpenWrt-Home'
                uci set wireless.default_radio0.encryption='sae-mixed'
                uci set wireless.default_radio0.key='ChangeMeNow123'
                uci commit wireless
            """.trimIndent(),
        ),
        UciTemplate(
            id = "disable_ipv6",
            title = "Отключить IPv6 на LAN",
            description = "Упрощает домашнюю сеть при отсутствии IPv6 у провайдера",
            script = """
                uci set network.lan.ipv6='0'
                uci set dhcp.lan.ra='disabled'
                uci set dhcp.lan.dhcpv6='disabled'
                uci commit network
                uci commit dhcp
            """.trimIndent(),
        ),
    )
}
