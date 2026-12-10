<p align="center">
  <img src="branding/oryvexsni-256.png" width="108" height="108" alt="OryvexSNI" />
</p>

<h1 align="center">OryvexSNI</h1>

<p align="center">
  <strong>Native Rust TLS / SNI Spoofing Engine, Built-in SNI Scanner &amp; Xray All-in-One Desktop Client</strong><br/>
  Ink Obsidian &amp; Royal Blue UI · Hero Connect Orb · WinDivert / Raw Socket Fragmentation · Windows, Linux &amp; Android
</p>

<p align="center">
  <a href="https://github.com/TernuxPJ/OryvexSNI/releases/latest"><img src="https://img.shields.io/badge/Download-Latest%20Release-2563EB?style=for-the-badge" alt="Latest Release" /></a>
  <img src="https://img.shields.io/badge/Core-Rust%20%2B%20egui-0A101D?style=for-the-badge" alt="Rust + egui" />
  <img src="https://img.shields.io/badge/Bypass-TLS%20SNI%20%2B%20Xray-16A34A?style=for-the-badge" alt="TLS SNI + Xray" />
  <img src="https://img.shields.io/badge/Platforms-Windows%20%7C%20Linux%20%7C%20Android-1F2937?style=for-the-badge" alt="Cross Platform" />
</p>

<p align="center">
  <a href="#overview">Overview</a> ·
  <a href="#bypass-modes--capabilities">Bypass Modes</a> ·
  <a href="#system-architecture">Architecture</a> ·
  <a href="#core-engineering-highlights">Engineering</a> ·
  <a href="#hero-connect-orb--ui">Desktop UI</a> ·
  <a href="#usage--build-from-source">Build &amp; Usage</a> ·
  <a href="#automated-ci--releases">CI/CD</a>
</p>

---

<p align="center">
  <img src=".github/assets/oryvexsni-banner.webp" width="100%" alt="OryvexSNI Rust TLS SNI Fragmentation and DPI Bypass Banner" />
</p>

## Overview

**OryvexSNI** is a high-performance, zero-bloat **Rust** TLS SNI spoofing proxy, concurrent SNI domain scanner, and **Xray All-in-One** native desktop client built for circumventing Deep Packet Inspection (DPI) firewalls on **Windows, Linux, and Android**. It intercepts and fragments or spoofs outbound TLS `ClientHello` SNI extensions at the socket/packet layer while seamlessly chaining with **Xray** (VLESS / VMess / Trojan) inside a sleek **Ink Obsidian & Royal Blue** GUI featuring a centered **Hero Connect Orb**.

### Key Capabilities at a Glance
- **Native Rust TLS/SNI Spoofing Engine:** Manipulates and fragments TLS `ClientHello` handshakes at low latency with minimal CPU and memory overhead.
- **All-in-One Xray Integration:** Import VLESS, VMess, Trojan, or raw Xray JSON configs directly and run **SNI Proxy + Xray** together behind a single toggle.
- **Concurrent Built-in SNI Scanner:** Benchmark candidate SNI domains concurrently to discover clean, unthrottled endpoints on your current ISP before connecting.
- **OryvexVPN-Style Hero Connect Orb:** Centered circular **CONNECT / DISCONNECT** orb with live state ring, active SNI & target readout, and instant Light/Dark theme switching.
- **Cross-Platform Native Releases:** Automated GitHub Actions builds for Windows x64 (bundled with `WinDivert64.sys`, `WinDivert.dll`, `wintun.dll`, and `xray.exe`), Linux x64/ARM64, and Android 7.0+/8.0+ Universal.

---

## Bypass Modes & Capabilities

### Supported Operation Modes

| Mode | Transport Layer | Primary Use Case |
| --- | --- | --- |
| **SNI Spoof Proxy** | Local TCP / SOCKS5 + TLS ClientHello Rewrite | Bypass SNI-based DPI filtering without changing your upstream server |
| **All-in-One (SNI + Xray)** | Local SNI Spoofer chained with Xray-core | Full VLESS / VMess / Trojan tunneling with SNI obfuscation and system proxy |
| **WinDivert Packet Mode** | Windows Kernel Packet Interception | Transparent low-level packet fragmentation & SNI spoofing on Windows x64 |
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
    UI["OryvexSNI Native GUI
(Rust · egui · Hero Connect Orb)"]
    IMP["Config Importer & SNI Scanner
(VLESS · VMess · Trojan · Concurrent Probe)"]
    XRAY["Xray-Core Engine
(Local SOCKS5 / HTTP / TUN)"]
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
- Supports both transparent packet-level interception (`WinDivert` on Windows) and portable local proxy forwarding across Windows, Linux, and Android.

### 2. Unified Desktop GUI (`src/bin/ui.rs`)
- Built with `eframe`/`egui` using the **Ink Obsidian & Royal Blue** design system (`#08080A` canvas, `#0D0D10` elevated cards, `#2563EB` Royal Blue primary controls, `#10B981` Emerald active status).
- Features a centered **Hero Connect Orb**, real-time connection log viewer, one-click exit IP test, and inline SNI scanner controls.

### 3. Strict Formatting & Cross-Platform CI Discipline
- Enforces `cargo fmt --check`, Clippy linting, unit tests, and reproducible release packaging across Linux, Windows, and Android toolchains.

### 4. Container & Headless Support
- Ships with a production `Dockerfile` and automated container workflow so the core CLI engine can also be deployed cleanly in Docker environments.

---

## Hero Connect Orb & UI

- **One-Click Connect Orb:** Large centered circular connect button reflecting live engine state with instant start/stop of both the SNI spoofer and bundled Xray engine.
- **Live Telemetry & Logs:** Real-time active SNI domain, target endpoint, local proxy ports, and color-coded diagnostic output.
- **Theme Switch:** Full Ink Obsidian dark mode (default) plus a clean high-contrast light theme toggle.

---

## Usage & Build from Source

### Quick Start (Prebuilt Release)
1. Download the latest archive for your OS from [GitHub Releases](https://github.com/TernuxPJ/OryvexSNI/releases/latest).
2. Extract the bundle and run `sni-spoof-rs-ui.exe` (Windows — Administrator recommended for WinDivert) or `sni-spoof-rs-ui` (Linux).
3. Paste an Xray share link or select a scanned clean SNI domain, then click the **CONNECT** orb.

### Build from Source (Rust Stable)
```bash
# Verify formatting and run unit tests
cargo fmt --check
cargo test

# Build headless CLI binary
cargo build --release

# Build native Desktop GUI binary
cargo build --release --features ui --bin sni-spoof-rs-ui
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
| [`.github/workflows/release.yml`](.github/workflows/release.yml) | Tag `v*.*.*`, Manual | Builds Windows x64 (with WinDivert + WinTUN + Xray), Linux x64/ARM64, and Android 7.0+/8.0+ Universal APKs and publishes GitHub Releases |
| [`.github/workflows/docker-image.yml`](.github/workflows/docker-image.yml) | Push / Tag | Builds and validates the Docker container image for headless deployments |
