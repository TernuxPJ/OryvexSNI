<p align="center">
  <img src="branding/oryvex-sni-banner.png" width="100%" alt="Oryvex SNI Banner" />
</p>

<p align="center">
  <img src="branding/oryvex-sni-icon-256.png" width="108" height="108" alt="Oryvex SNI" />
</p>

<h1 align="center">Oryvex SNI</h1>

<p align="center">
  <strong>High-Speed Rust SNI Spoofing &amp; DPI Bypass Engine for Windows, Linux &amp; macOS</strong><br/>
  Native Rust Core · Ink Obsidian &amp; Royal Blue Desktop UI · Built-in SNI Scanner &amp; Xray-Core Integration
</p>

<p align="center">
  <a href="https://oryvex.top"><img src="https://img.shields.io/badge/Website-oryvex.top-2F6BFF?style=for-the-badge" alt="Website" /></a>
  <img src="https://img.shields.io/badge/Platforms-Windows%20%7C%20Linux%20%7C%20macOS-0A101D?style=for-the-badge" alt="Platforms" />
  <img src="https://img.shields.io/badge/Engine-Pure%20Rust%20%2B%20egui-16A34A?style=for-the-badge" alt="Pure Rust" />
  <img src="https://img.shields.io/badge/License-MIT-1F2937?style=for-the-badge" alt="MIT License" />
</p>

<p align="center">
  <a href="#overview">Overview</a> ·
  <a href="#system-architecture">Architecture</a> ·
  <a href="#engine-modes--platforms">Platforms</a> ·
  <a href="#quick-start">Quick Start</a> ·
  <a href="#configuration">Configuration</a> ·
  <a href="#repository-structure">Structure</a> ·
  <a href="#build--development">Build</a>
</p>

---

## Overview

**Oryvex SNI** (`sni-spoof-rs`) is a high-performance, native Rust anti-censorship TCP/TLS proxy and DPI bypass tool designed for networks that block or throttle connections based on TLS **Server Name Indication (SNI)**. Instead of modifying your destination server or requiring a custom remote protocol, Oryvex SNI intercepts the initial TLS `ClientHello` and injects a low-TTL decoy `ClientHello` carrying a whitelisted `fake_sni` (followed by split/desynchronized real handshake packets) so deep packet inspection sees the decoy domain while the destination server completes the real TLS handshake cleanly.

### Key Capabilities at a Glance
- **Native Ink Obsidian & Royal Blue UI:** Built with `eframe`/`egui` using the **Oryvex Obsidian Design System** (`#080A10` canvas, 1px `#1E293B` borders, `#2F6BFF` Royal Blue accents, embedded native window icon, and optional Light mode).
- **Zero-Overhead Rust Packet Engine:** Full raw-socket / WinDivert / BPF packet crafting (`eth`, `ipv4`, `ipv6`, `tcp`, `tls`) with minimal latency and zero garbage collection pauses.
- **Built-in SNI Scanner (`scan`):** Probes candidate domains from `data/scan-snis.txt` concurrently to automatically discover working `fake_sni` hostnames on your ISP.
- **Native Xray-Core Orchestration:** Import VLESS / VMess / Trojan / Shadowsocks links directly in the desktop UI, chain traffic through the SNI spoofing proxy, and optionally enable system-wide TUN routing.
- **Cross-Platform Ready:** Runs natively on **Windows (WinDivert)**, **Linux (raw sockets / AF_PACKET)**, **macOS (BPF)**, and **Docker**.

---

## System Architecture

```mermaid
flowchart LR
    APP["Client / Browser / Xray-Core"]
    UI["Oryvex SNI Desktop UI
(egui Ink Obsidian · Royal Blue)"]
    PROXY["TCP Listener & Relay
(src/listener.rs · src/proxy.rs)"]
    SNIFF["OS Packet Sniffer & Injector
(WinDivert · Linux Raw · macOS BPF)"]
    DPI["ISP Deep Packet Inspection
(Sees Low-TTL Fake SNI)"]
    DEST["Real Destination Server
(Completes Real TLS Handshake)"]

    APP --> PROXY
    UI --> PROXY
    PROXY --> SNIFF
    SNIFF -- "Decoy ClientHello (Low TTL)" --> DPI
    SNIFF -- "Real ClientHello (Full TTL)" --> DEST
```

---

## Engine Modes & Platforms

| Platform / Mode | Packet Backend | Privilege Requirement | Notes |
| --- | --- | --- | --- |
| **Windows (x64)** | `WinDivert` (`src/sniffer/windows.rs`) | Administrator | Uses static WinDivert + optional WinTUN for full-device Xray TUN mode. |
| **Linux (x64 / ARM64)** | Raw Sockets (`src/sniffer/linux.rs`) | `root` or `CAP_NET_RAW` | Supports both glibc and static `musl` builds. |
| **macOS (Intel / Apple Silicon)** | BPF (`src/sniffer/macos.rs`) | `sudo` / `root` | Native Mach-O binary for both `x86_64` and `arm64`. |
| **Docker** | Linux Raw (`docker/Dockerfile`) | `--cap-add=NET_RAW` | Ready-to-run containerized proxy with `docker/entrypoint.sh`. |

---

## Quick Start

### 1. Run the Oryvex SNI Desktop UI (Obsidian Theme)
```bash
cargo build --release --features ui --bin sni-spoof-rs-ui
# Linux / macOS:
sudo ./target/release/sni-spoof-rs-ui
# Windows (Run as Administrator):
.\target\release\sni-spoof-rs-ui.exe
```

### 2. Run the Headless CLI Proxy
```bash
cargo build --release
sudo ./target/release/sni-spoof-rs config.json
```

### 3. Scan for Working `fake_sni` Domains
```bash
./target/release/sni-spoof-rs scan --help
./target/release/sni-spoof-rs scan -f data/scan-snis.txt
```

---

## Configuration

Edit `config.json` to configure your local listeners, target endpoints, fake SNI hostname, and decoy TTL:

```json
{
  "fake_sni": "www.example.com",
  "ttl": 4,
  "listeners": [
    {
      "listen": "127.0.0.1:8443",
      "target": "your-server.example:443"
    }
  ]
}
```

---

## Repository Structure

```text
oryvex-sni/
├── branding/                  # Oryvex SNI banner, 256/512 PNG icons, .ico, and embedded 64x64 RGBA icon
├── data/                      # Curated SNI candidate wordlist (scan-snis.txt)
├── docker/                    # Dockerfile & container entrypoint scripts
├── src/
│   ├── bin/ui.rs              # Native egui desktop UI (Oryvex Ink Obsidian & Royal Blue theme)
│   ├── packet/                # Ethernet, IPv4, IPv6, TCP, and TLS ClientHello packet builders
│   ├── sniffer/               # OS-specific packet capture & injection (Linux, macOS, Windows)
│   ├── config.rs              # JSON configuration loader
│   ├── proxy.rs               # Async Tokio proxy & decoy injection coordinator
│   ├── scan.rs                # Concurrent SNI candidate prober
│   ├── xray.rs                # Xray-core URI parser & process controller
│   └── main.rs                # Headless CLI entrypoint
├── Cargo.toml                 # Rust crate manifest & UI feature flags
├── Makefile                   # Cross-platform build targets
└── config.json                # Default proxy configuration
```

---

## Build & Development

### Requirements
- **Rust** 1.78+ (`rustup` / `cargo`)
- **Windows:** MSVC Build Tools + WinDivert (bundled automatically via `windivert` crate)
- **Linux (UI build):** `libxcb`, `libxkbcommon`, `libgl` / `mesa` development libraries

### Commands
```bash
# Check core library & CLI
cargo check

# Build CLI release binary
cargo build --release

# Build Oryvex SNI Desktop UI release binary
cargo build --release --features ui --bin sni-spoof-rs-ui
```

---

## License & Attribution

Released under the **MIT License** (see [`LICENSE`](LICENSE)).  
Themed, branded, and packaged in the **Oryvex** Ink Obsidian & Royal Blue ecosystem ([oryvex.top](https://oryvex.top)), built upon the open-source `sni-spoofing-rust` packet engine.
