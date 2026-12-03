# Medroid — ideas and development plan

Medroid is conceived as an app for Android developers: quickly find technical information about the device and have useful utilities at hand that stock "Settings" lacks.

Each utility is a separate pair of `<feature>/api` + `<feature>/impl` modules (see CLAUDE.md); `app` only wires them into navigation.

## Positioning

Plain "show me the numbers" is commodity: a cloud LLM can't read the device, but it can describe how to look things up. Medroid's value is being the **deterministic local instrument** — a *sensor* (ground truth, offline, nothing leaves the device, no hallucination) and an *actuator* (one-tap actions: share APK, ADB commands, network probes). The LLM is the analyst. New work should bias toward **structured, AI-ready export** and **automation that can't be "asked away"** (wireless debugging), not more read-only fields.

## Proposed order

1. ~~Home screen with navigation~~ — done
2. ~~App details (evolution of `packages`)~~ — done
3. ~~Dev toolbox (new module)~~ — done
4. ~~Network diagnostics (new module)~~ — done
5. ~~Device information (evolution of `info`)~~ — done
6. AI-ready export (structured copy for LLMs)
7. Wireless debugging (dev build only — not publishable in RuStore)

## 1. Home screen and navigation

- [x] Home screen with the tools list (`home` module, start `HomeRoute`)
- [x] Navigation to "Device information" and "App search"
- [x] "Back" button in the tools screen header (currently only system back)

## 2. App details (evolution of `packages`)

- [x] SHA-1 / SHA-256 of the signing certificate. `GET_SIGNING_CERTIFICATES` from API 28; with `minSdk 26`, API 26–27 need a fallback to `GET_SIGNATURES`
- [x] `versionName` / `versionCode`, `minSdk` / `targetSdk`, debuggable flag
- [x] Install source (`getInstallSourceInfo` from API 30, earlier `getInstallerPackageName`), install and update dates
- [x] Permission list with a mark for which are granted
- [x] "Open app settings", "Share APK" buttons
- [x] ADB command generator (`pm path`, `pm clear`, `pm uninstall -k`, `am start`, `dumpsys package`) with a "copy" button
- [x] Filters: user / system / debuggable-only

## 3. Dev toolbox (new module)

Offline utilities with no permissions (clipboard only); gives the RuStore build standalone value:

- [x] base64 / MD5 / SHA-1 / SHA-256 encode + decode
- [x] regex tester with match highlighting
- [x] UUID / random string generator
- [x] color converter (HEX ↔ RGB ↔ HSL)
- [x] epoch ↔ date, unit converters (px↔dp)

Dropped as unnecessary (2026-11-29): JSON formatter/validator, YAML ↔ JSON, JWT decoder, bytes → human-readable converter.

## 4. Network diagnostics (new module)

Only `INTERNET` (Safe) plus `ACCESS_NETWORK_STATE` and `ACCESS_WIFI_STATE` (Normal). Full SSID/BSSID would need location (`ACCESS_FINE_LOCATION`, Sensitive) — skip it.

- [x] ping — TCP ping (connect + RTT). Real ICMP ping and traceroute need raw sockets/root, so traceroute is dropped; the screen notes that ICMP is unavailable without root
- [x] port scan (TCP connect), DNS lookup (A/AAAA via system resolver, MX/TXT via DNS-over-HTTPS), whois (port 43, IANA referral)
- [x] current network: IP, gateway, DNS servers, link speed, Wi-Fi band/channel, signal level. DHCP server is not exposed by the public API — skipped

## 5. Device information (evolution of `info`)

- [x] "Copy all as text" — for pasting into a bug report
- [x] Current window size class, insets, display cutout (for adaptive layout)
- [x] WebView and Google Play Services versions
- [x] Hardware features (`FEATURE_*`), sensors, media codecs, OpenGL ES / Vulkan versions

## 6. AI-ready export (structured copy)

Turn the app into a clean data source for LLMs: the developer taps "copy", pastes into an AI, and the AI interprets/diagnoses. The goal is better *export formats*, not more read-only fields.

- [x] "Copy as JSON" for the device report (stable keys, no UI labels) alongside the existing "Copy all as text"
- [x] "Copy as Markdown" (lists/tables) for readable paste into chats
- [x] Reuse the same export on other blocks: `packages` (per-app details) and network diagnostics results
- [x] Keep the JSON schema stable and versioned so prompts/scripts can rely on it

## 7. Wireless debugging (new module, dev build only)

> **Distribution (RuStore moderation, 2026-11-25):** wireless debugging writes `Settings.Global` and needs `WRITE_SECURE_SETTINGS`, which RuStore lists as **Prohibited** and auto-rejects. So this feature cannot ship in the RuStore build: the RuStore version keeps only the publishable features, and wireless debugging ships in a separate direct-APK build (e.g. GitHub Releases) for developers who already use adb.

Require `android.permission.WRITE_SECURE_SETTINGS`. A normal app can't be granted it, but a developer has adb, and the permission is granted once (it survives reboots and updates, and is reset when the app is uninstalled):

```bash
adb shell pm grant merail.tools.medroid android.permission.WRITE_SECURE_SETTINGS
```

The app checks `checkSelfPermission` and, if the permission is missing, shows this command with a "Copy" button.

### Wireless debugging without extra steps

Goal: the phone connects to the home Wi-Fi → Medroid enables wireless debugging by itself → Android Studio connects by itself (via mDNS, no need to know the port) → you can press Run.

One thing gets in the way: the system turns off wireless debugging by itself after a reboot and when Wi-Fi disconnects or the network changes. This is what the app addresses.

One-time manual setup (cannot be automated):

1. Pair with the computer: Android Studio → Device Manager → Pair devices using Wi-Fi (QR or code). Needed once per computer.
2. `pm grant` from the command above. No cable needed: the command can be run over Wi-Fi right after pairing.
3. On Xiaomi/MIUI allow Medroid "Autostart", otherwise `BOOT_COMPLETED` and background events may not arrive.

- [ ] Toggle in the app: `Settings.Global` `adb_wifi_enabled` (Android 11+, requires Wi-Fi connected)
- [ ] Auto-enable after boot: `BOOT_COMPLETED` receiver
- [ ] Auto-enable when Wi-Fi connects: `ConnectivityManager.registerNetworkCallback(request, PendingIntent)`, fires without the app running. Re-register after boot and after app update (`MY_PACKAGE_REPLACED`)
- [ ] Network awareness: on a network marked "Always allow on this network" debugging turns on silently; on a new network the system shows a confirmation prompt. To avoid the prompt on foreign networks, you can enable only on selected networks, but reading the network name (SSID) requires the location permission and enabled location
- [ ] Home-screen widget (Jetpack Glance, `androidx.glance:glance-appwidget`): status, IP, current network; "On/Off" and "Copy IP" buttons work without opening the app. It updates from the same events (Wi-Fi, boot) and after taps; in between, the status may lag

We don't make our own quick-settings tile: the system already has an equivalent ("Developer options" → "Quick settings developer tiles" → "Wireless debugging").

Limitations:

- On Android 8–10 there is no wireless debugging, only `adb tcpip 5555`, which needs a cable after every reboot (or root)
- If the router blocks mDNS (client isolation), Studio won't find the phone by itself: you're left with `adb connect ip:port`, and the port is visible on the wireless-debugging screen
- After uninstalling the app, `WRITE_SECURE_SETTINGS` is lost; running from Studio is an update, so the permission is kept

## Technical debt

- [x] Remove the debug `Log.d("AAAAAAAAAAAA", ...)` from `PackagesViewModel.search()` — it fires for every app on every search
- [x] AppleDouble `._*` files: remove leftovers only, no `.gitignore` entry (decision 2026-11-27; none present at the time)
- [x] `Scaffold` in `MainActivity` returned an unused `innerPadding`: replaced with `Surface`, as in WordMe
