<div align="center">

<img src="docs/baaztv-banner.webp" alt="BaazTV Launcher Banner" width="100%" />

<h3>An ultra-lightweight, ad-free Android TV launcher inspired by Apple tvOS.</h3>

<p>
  <a href="https://github.com/gyanbrowser/baaztv-launcher/releases/latest">
    <img src="https://img.shields.io/github/v/release/gyanbrowser/baaztv-launcher?style=for-the-badge&color=2563EB&label=Release" alt="Latest Release" />
  </a>
  <a href="https://github.com/gyanbrowser/baaztv-launcher/releases">
    <img src="https://img.shields.io/github/downloads/gyanbrowser/baaztv-launcher/total?style=for-the-badge&color=0F766E&label=Downloads" alt="Downloads" />
  </a>
  <img src="https://img.shields.io/badge/Android_TV-API_26%2B-334155?style=for-the-badge&logo=android&logoColor=white" alt="Android TV API 26+" />
  <img src="https://img.shields.io/badge/Stack-Java_%26_XML-1E293B?style=for-the-badge" alt="Native Java & XML" />
  <img src="https://img.shields.io/badge/Ads-None-15803D?style=for-the-badge" alt="Zero Ads" />
  <a href="LICENSE">
    <img src="https://img.shields.io/github/license/gyanbrowser/baaztv-launcher?style=for-the-badge&color=475569" alt="MIT License" />
  </a>
</p>

<p>
  <a href="https://github.com/gyanbrowser/baaztv-launcher/releases/latest"><b>Download APK</b></a> •
  <a href="#-features"><b>Features</b></a> •
  <a href="#-themes"><b>Themes</b></a> •
  <a href="#-installation"><b>Install</b></a> •
  <a href="#-roadmap"><b>Roadmap</b></a> •
  <a href="https://youtube.com/@gyanbrowseryt"><b>YouTube</b></a> •
  <a href="https://kulhad.co/gyanbrowser"><b>Support</b></a>
</p>

</div>

---

<!--
## 📸 Screenshots
Add 4 clean WebP screenshots inside `docs/screenshots/` and remove this comment block:

| tvOS Light | Midnight Dark |
| :---: | :---: |
| ![tvOS Light](docs/screenshots/home-light.webp) | ![Midnight Dark](docs/screenshots/home-dark.webp) |
| **Warm Autumn** | **All Apps Drawer** |
| ![Warm Autumn](docs/screenshots/home-autumn.webp) | ![All Apps](docs/screenshots/all-apps.webp) |

---
-->

## ✨ Features

| Category | What's Included |
| :--- | :--- |
| **tvOS-Inspired UI** | Minimal top pill navigation, floating frosted-glass dock (6 favorites), and wide `16:10` rounded app tiles using TV banners or dominant-color gradients |
| **Built for Low-RAM TVs** | Native Java & XML (no Kotlin/Compose), lightweight translucent styling instead of real-time `RenderEffect` blur, `LruCache` background icon loading, and GPU-only scale animations |
| **100% D-Pad Friendly** | Remote-first navigation with clean Back handling; press **Down** from the dock for the **All Apps** drawer, and **long-press OK** to pin/unpin favorites |
| **HDMI Input Manager** | Reads available ports via `TvInputManager` so you can switch, rename, or hide inputs right from the `Inputs` tab |
| **Privacy First** | Zero ads, zero analytics, zero telemetry, and no background network polling |

---

## 🎨 Themes

Instant switching directly from the **Themes** tab with compressed WebP scenic wallpapers—no restart required.

| Theme | Visual Style |
| :--- | :--- |
| **tvOS Light** *(Default)* | Bright frosted white glass dock, crisp dark typography, misty alpine daylight backdrop |
| **Midnight Dark** | Deep OLED-friendly dark dock with subtle moonlight horizon |
| **Nordic Minimal** | Calm slate-gray muted tones with overcast fjord backdrop |
| **Cyberpunk** | Dark plum/indigo glass with subtle violet & cyan focus accents |
| **Warm Autumn** | Cozy amber-tinted glass paired with sunset mountain hills |

---

## 🧰 Built-in TV Tools

- **Display Calibrator** — Full-screen RGB color bars, grayscale contrast steps, and overscan border frame with a shortcut to System Display Settings.
- **Launch on Boot** — Toggle automatic startup (`BOOT_COMPLETED`) into BaazTV Launcher or a selected app/input.
- **Parental & Clean Mode** — 4-digit PIN lock for `TV Tools` / `Settings` and option to hide apps from the drawer.

---

## 📥 Installation

### Option 1: GitHub Releases *(Recommended)*
1. Download **`BaazTV-Launcher-v1.0.0.apk`** from the [Latest Release](https://github.com/gyanbrowser/baaztv-launcher/releases/latest) page.
2. Sideload onto your Android TV / Google TV via USB drive or the **Downloader** app.
3. Open **BaazTV Launcher** and navigate to **Settings → Set as Default Launcher**.

### Option 2: Install via ADB

<pre><code>adb connect &lt;TV_IP_ADDRESS&gt;:5555
adb install -r BaazTV-Launcher-v1.0.0.apk</code></pre>

<details>
<summary><b>Tip: Google TV / OEM restricts default Home selection?</b></summary>

Some TV brands hide the default launcher prompt. You can use **Button Mapper** to remap the Home button, or grant/set the home activity via ADB depending on your device's Android TV build.

</details>

<details>
<summary><b>Build from Source</b></summary>

1. Clone this repository and open it in Android Studio (or build via Gradle CLI with JDK 17/21 and Android SDK API 35).
2. Copy `keystore.properties.example` to `keystore.properties` and add your signing details (for release builds).
3. Run:

<pre><code>./gradlew assembleRelease   # signed release APK
./gradlew assembleDebug     # unsigned/debug APK</code></pre>

</details>

---

## ⚙️ Tech Stack & Requirements

| Spec | Detail |
| :--- | :--- |
| **Package ID** | `com.gyanbrowser.baaztv` |
| **Language & UI** | Native Java & XML |
| **Minimum OS** | Android 8.0+ / Android TV (API 26+) |
| **Target Hardware** | Android TV, Google TV, and TV sticks (including 1.5GB–2GB RAM devices) |
| **Assets** | Compressed WebP icons, banner & wallpapers |

---

## 🗺️ Roadmap

- [x] **v1.0.0** — tvOS-inspired dock, 5 WebP themes, TV Tools, HDMI Input Manager, signed release APK
- [ ] **v1.1.0** *(Planned)* — Custom wallpaper picker, dock app reordering, refined focus polish
- [ ] **v1.2.0** *(Planned)* — Backup/restore launcher settings, optional weather/date toggle

Have a bug report or feature idea? Open an [Issue](https://github.com/gyanbrowser/baaztv-launcher/issues)!

---

## 🔗 Links & Support

- **Releases:** [Download Latest APK](https://github.com/gyanbrowser/baaztv-launcher/releases)
- **Tutorials & Updates:** [YouTube (@gyanbrowseryt)](https://youtube.com/@gyanbrowseryt)
- **Support Development:** [Buy a Kulhad ☕](https://kulhad.co/gyanbrowser)

---

<div align="center">
  <sub>Licensed under the <a href="LICENSE">MIT License</a> • Built by <a href="https://github.com/gyanbrowser">Gyan Browser</a></sub>
</div>
