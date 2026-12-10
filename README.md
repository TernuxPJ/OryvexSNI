<p align="center">
  <img src="branding/oryvexsni-256.png" width="108" height="108" alt="OryvexSNI" />
</p>

<h1 align="center">OryvexSNI</h1>

<p align="center">
  <strong>Native Rust TLS SNI Spoofing Engine &amp; Xray All-in-One Desktop Client</strong><br/>
  Ink Obsidian &amp; Royal Blue UI · Hero Connect Orb · WinDivert / Raw Socket SNI Spoofer · Built-in SNI Scanner
</p>

<p align="center">
  <a href="https://github.com/TernuxPJ/OryvexSNI/releases/latest"><img src="https://img.shields.io/badge/Download-Latest%20Release-2563EB?style=for-the-badge" alt="Latest Release" /></a>
  <img src="https://img.shields.io/badge/Core-Rust%20%2B%20egui-0D0D10?style=for-the-badge" alt="Rust + egui" />
  <img src="https://img.shields.io/badge/Platforms-Windows%20%7C%20Linux%20%7C%20macOS-10B981?style=for-the-badge" alt="Platforms" />
</p>

<p align="center">
  <img src=".github/assets/oryvexsni-banner.webp" width="100%" alt="OryvexSNI Banner" />
</p>

## Overview

**OryvexSNI** is a high-performance Rust TLS SNI spoofing proxy and native desktop GUI client designed for resilient DPI bypass and Xray tunneling on Windows, Linux, and macOS.

### Key Features
- **OryvexVPN-Style Ink Obsidian & Royal Blue UI:** Dark matte `#08080A` obsidian canvas, `#0D0D10` rounded cards, `#2563EB` Royal Blue primary accent, `#10B981` Emerald active status indicators, and Light/Dark theme switch.
- **Hero Connect Orb:** Centered one-click **CONNECT / DISCONNECT** orb with live status ring, active SNI & target summary, and All-in-One (`SNI Proxy + Xray`) control.
- **Built-in SNI Scanner & Config Importer:** Import VLESS/VMess/Trojan/Xray share links directly, probe candidate SNI domains concurrently, and test live exit IP connectivity.
- **Cross-Platform Native Releases:** Automated builds for Windows x64 (bundled with `WinDivert64.sys`, `WinDivert.dll`, `wintun.dll`, and `xray.exe`), Linux x64/ARM64, and macOS Intel/Apple Silicon.

## Quick Start

1. Download the latest archive for your platform from [GitHub Releases](https://github.com/TernuxPJ/OryvexSNI/releases/latest).
2. Extract and run `sni-spoof-rs-ui.exe` (Windows, Administrator recommended for WinDivert) or `sni-spoof-rs-ui` (Linux/macOS).
3. Import your Xray share link or configure your SNI + target, then click the **CONNECT** orb.

## Build from Source

```bash
# CLI only
cargo build --release

# Native Desktop UI
cargo build --release --features ui --bin sni-spoof-rs-ui
```
