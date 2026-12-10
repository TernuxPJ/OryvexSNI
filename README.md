<p align="center">
  <img src="branding/oryvexsni-256.png" width="108" height="108" alt="OryvexSNI" />
</p>

<h1 align="center">OryvexSNI</h1>

<p align="center">
  <strong>Cross-Platform Rust TLS / SNI Spoofing Engine, Built-in SNI Scanner &amp; Xray All-in-One Proxy Client</strong><br/>
  Ink Obsidian &amp; Royal Blue UI · Hero Connect Orb · WinDivert / Raw Socket Fragmentation · Android TUN · Windows, Linux &amp; Android
</p>

<p align="center">
  <a href="https://github.com/TernuxPJ/OryvexSNI/releases/latest"><img src="https://img.shields.io/badge/Download-Latest%20Release-2563EB?style=for-the-badge" alt="Latest Release" /></a>
  <img src="https://img.shields.io/badge/Core-Rust%20%2B%20egui%20%2B%20Android-0A101D?style=for-the-badge" alt="Rust + egui + Android" />
  <img src="https://img.shields.io/badge/Bypass-TLS%20SNI%20%2B%20Xray-16A34A?style=for-the-badge" alt="TLS SNI + Xray" />
  <img src="https://img.shields.io/badge/Platforms-Windows%20%7C%20Linux%20%7C%20Android-1F2937?style=for-the-badge" alt="Cross Platform" />
</p>

<p align="center">
  <a href="#overview">Overview</a> ·
  <a href="#bypass-modes--capabilities">Bypass Modes</a> ·
  <a href="#system-architecture">Architecture</a> ·
  <a href="#core-engineering-highlights">Engineering</a> ·
  <a href="#hero-connect-orb--ui">Cross-Platform UI</a> ·
  <a href="#repository-structure">Structure</a> ·
  <a href="#usage--build-from-source">Build &amp; Usage</a> ·
  <a href="#automated-ci--releases">CI/CD</a>
</p>

---

<p align="center">
  <img src=".github/assets/oryvexsni-banner.webp" width="100%" alt="OryvexSNI TLS SNI Bypass and Xray Cross-Platform Proxy Banner" />
</p>

## Overview

**OryvexSNI** is a high-performance, zero-bloat **Rust** TLS SNI spoofing proxy, concurrent SNI domain scanner, and **Xray All-in-One** cross-platform proxy client built for circumventing Deep Packet Inspection (DPI) firewalls on **Windows, Linux, and Android**. It intercepts and fragments or spoofs outbound TLS `ClientHello` SNI extensions at the socket/packet layer while seamlessly chaining with **Xray** (VLESS / VMess / Trojan) inside a sleek **Ink Obsidian & Royal Blue** interface (native **Rust + egui** on Windows & Linux, and native **Kotlin + Xray-core + `hev-socks5-tunnel`** on Android) featuring a centered **Hero Connect Orb**.

### Key Capabilities at a Glance
- **Native Rust TLS/SNI Spoofing Engine:** Manipulates and fragments TLS `ClientHello` handshakes at low latency with minimal CPU and memory overhead.
- **All-in-One Xray Integration:** Import VLESS, VMess, Trojan, or raw Xray JSON configs directly and run **SNI Proxy + Xray** together behind a single toggle.
- **Concurrent Built-in SNI Scanner:** Benchmark candidate SNI domains concurrently to discover clean, unthrottled endpoints on your current ISP before connecting.
- **OryvexVPN-Style Hero Connect Orb:** Centered circular **CONNECT / DISCONNECT** orb with live state ring, active SNI & target readout, and instant Light/Dark theme switching across desktop and Android.
- **Cross-Platform Native Releases:** Automated GitHub Actions builds for Windows x64 (bundled with `WinDivert64.sys`, `WinDivert.dll`, `wintun.dll`, and `xray.exe`), Linux x64/ARM64, and Android 7.0+/8.0+ Universal / `arm64-v8a` / `armeabi-v7a` APKs.

---

## Bypass Modes & Capabilities

### Supported Operation Modes

| Mode | Transport Layer | Primary Use Case |
| --- | --- | --- |
| **SNI Spoof Proxy** | Local TCP / SOCKS5 + TLS ClientHello Rewrite | Bypass SNI-based DPI filtering without changing your upstream server |
| **All-in-One (SNI + Xray)** | Local SNI Spoofer chained with Xray-core | Full VLESS / VMess / Trojan tunneling with SNI obfuscation and system proxy |
| **WinDivert Packet Mode** | Windows Kernel Packet Interception | Transparent low-level packet fragmentation & SNI spoofing on Windows x64 |
| **Android Whole-Device TUN** | `hev-socks5-tunnel` + Bundled `libxray.so` | Full-device Xray + SNI routing on Android 7.0+ / 8.0+ without root |
| **SNI Domain Scanner** | Concurrent Async TLS Prober | Discover working clean SNI hostnames and measure handshake latency |
| **CLI Headless Mode** | Native Rust Binary (`sni-spoof-rs`) | Lightweight server, router, Docker, or scripted terminal deployment |

### Supported Config & Share Link Formats

| Format | Prefix / Type | Support |
| --- | --- | --- |
| **VLESS** | `vless://...` | Direct paste/import with TLS, Reality, WS, gRPC, and XHTTP parameters |
| **VMess** | `vmess://...` | Base64 JSON link decoding & automatic outbound generation |
| **Trojan** | `trojan://...` | TLS password & SNI override extraction |
| **Raw Xray JSON** | `config.json` | Custom Xray outbound/routing configurations |

---

## System Architecture

```mermaid
flowchart LR
    UI["OryvexSNI Native UI
(Rust egui Desktop · Kotlin Android · Hero Orb)"]
    IMP["Config Importer & SNI Scanner
(VLESS · VMess · Trojan · Concurrent Probe)"]
    XRAY["Xray-Core Engine
(Local SOCKS5 / HTTP / Android TUN)"]
    SNI["Rust SNI Spoof & Fragmentation Core
(ClientHello Split · WinDivert / Raw Socket)"]
    DPI["ISP DPI / Censorship Firewall
(Defeated via Fragmented / Spoofed SNI)"]
    EDGE["Target Server / CDN Edge
(Clean Encrypted TLS Session)"]

    UI --> IMP
    UI --> XRAY
    XRAY --> SNI
    SNI --> DPI
    DPI --> EDGE
```

---

## Core Engineering Highlights

### 1. Low-Level Rust TLS Handshake Manipulation
- Parses and rewrites TLS `ClientHello` SNI extensions and TCP record boundaries natively in Rust without garbage collection pauses or external runtime dependencies.
- Supports transparent packet-level interception (`WinDivert` on Windows), portable local proxy forwarding across Windows and Linux, and whole-device TUN routing (`hev-socks5-tunnel` + `libxray.so`) on Android.

### 2. Unified Cross-Platform UI (`src/bin/ui.rs` & `android/`)
- Desktop GUI built with `eframe`/`egui` using the **Ink Obsidian & Royal Blue** design system (`#08080A` canvas, `#0D0D10` elevated cards, `#2563EB` Royal Blue primary controls, `#10B981` Emerald active status), paired with a native Kotlin Android app (`API 24+`).
- Features a centered **Hero Connect Orb**, real-time connection log viewer, one-click exit IP test, and inline SNI scanner controls.

### 3. Strict Formatting & Cross-Platform CI Discipline
- Enforces `cargo fmt --check`, Clippy linting, unit tests, and reproducible release packaging across Linux, Windows, and Android toolchains with resilient artifact verification.

### 4. Container & Headless Support
- Ships with a production `Dockerfile` and automated container workflow so the core CLI engine can also be deployed cleanly in Docker environments.

---

## Hero Connect Orb & UI

- **One-Click Connect Orb:** Large centered circular connect button reflecting live engine state with instant start/stop of both the SNI spoofer and bundled Xray engine.
- **Live Telemetry & Logs:** Real-time active SNI domain, target endpoint, local proxy ports, and color-coded diagnostic output.
- **Theme Switch:** Full Ink Obsidian dark mode (default) plus a clean high-contrast light theme toggle.

---

## Repository Structure

```text
OryvexSNI/
├── .github/
│   ├── assets/
│   │   └── oryvexsni-banner.webp     # Official Ink Obsidian README hero banner
│   └── workflows/
│       ├── ci.yml                    # Rust fmt, clippy & unit test CI
│       ├── release.yml               # Windows, Linux & Android 7+/8+ release pipeline
│       └── docker-image.yml          # Headless Docker container build workflow
├── android/                          # Native Android 7.0+/8.0+ Kotlin app & Gradle build
│   ├── app/                          # VpnService, hev-socks5-tunnel & Xray-core integration
│   ├── build.gradle.kts
│   └── settings.gradle.kts
├── installer/
│   └── windows/
│       └── OryvexSNI.iss             # Inno Setup 6 Windows installer script
├── branding/
│   ├── oryvexsni-256.png             # Official app icon (256x256)
│   ├── oryvexsni-512.png             # High-DPI app icon (512x512)
│   └── oryvexsni-banner.png          # High-resolution PNG banner
├── src/                              # Rust TLS/SNI spoofing engine, scanner & egui UI
├── Dockerfile                        # Headless CLI container definition
├── Cargo.toml                        # Rust workspace & release profile
└── README.md                         # Project documentation
```

---

## Usage & Build from Source

### Quick Start (Prebuilt Release)
1. Download the latest package for your OS from [GitHub Releases](https://github.com/TernuxPJ/OryvexSNI/releases/latest):
   - **Windows (x64):** Run the Inno Setup 6 installer (`OryvexSNI-Setup-*-x64.exe`) or extract the portable `sni-spoof-rs-windows-amd64.zip` bundle and run `sni-spoof-rs-ui.exe` (Administrator recommended for WinDivert).
   - **Linux (x64 / ARM64):** Extract the Linux archive and run `./sni-spoof-rs-ui` (GUI) or `./sni-spoof-rs` (CLI).
   - **Android (7.0+ / 8.0+):** Install `OryvexSNI-android-universal.apk` (or `arm64-v8a` / `armeabi-v7a` APK).
2. Paste an Xray share link (`vless://`, `vmess://`, `trojan://`) or select a scanned clean SNI domain, then click/tap the **CONNECT** orb.

### Build Desktop & CLI from Source (Rust Stable)
```bash
# Verify formatting and run unit tests
cargo fmt --check
cargo test

# Build headless CLI binary
cargo build --release

# Build native Desktop GUI binary
cargo build --release --features ui --bin sni-spoof-rs-ui
```

### Build Android APK from Source (JDK 17 + Android NDK + Gradle 8.7)
```bash
# Build Universal + ABI-split release APKs
gradle -p android assembleRelease --no-daemon --max-workers=2
```

### Run Headless CLI Example
```bash
./target/release/sni-spoof-rs --help
```

---

## Automated CI & Releases

| Workflow | Trigger | Purpose |
| --- | --- | --- |
| [`.github/workflows/ci.yml`](.github/workflows/ci.yml) | Push, PR, Manual | Runs `cargo fmt --check`, `cargo clippy`, and `cargo test` using pinned `@v4` actions |
| [`.github/workflows/release.yml`](.github/workflows/release.yml) | Tag `v*.*.*`, Manual | Builds Windows x64 (with WinDivert + WinTUN + Xray), Linux x64/ARM64, and Android 7.0+/8.0+ Universal/ABI APKs and publishes GitHub Releases |
| [`.github/workflows/docker-image.yml`](.github/workflows/docker-image.yml) | Push / Tag | Builds and validates the Docker container image for headless deployments |

---

## License

See [`LICENSE`](LICENSE) for full license terms.
