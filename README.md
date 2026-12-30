<p align="center">
  <img src="docs/baaztv-banner.webp" alt="BaazTV Launcher Banner" width="100%" />
</p>

<h1 align="center">BaazTV Launcher</h1>

<p align="center">
  <strong>Ultra-lightweight, zero-bloat Android TV Launcher built in native Java &amp; XML</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android%20TV-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android TV" />
  <img src="https://img.shields.io/badge/API-26%2B%20(Android%208.0%2B)-007AFF?style=flat-square" alt="API 26+" />
  <img src="https://img.shields.io/badge/Stack-Native%20Java%20%26%20XML-orange?style=flat-square" alt="Native Java & XML" />
  <img src="https://img.shields.io/badge/Ads%20%26%20Tracking-Zero-success?style=flat-square" alt="Zero Ads" />
  <img src="https://img.shields.io/badge/License-MIT-blue?style=flat-square" alt="MIT License" />
</p>

---

## Key Highlights

- **Apple tvOS-Inspired Frosted Glass Dock:** Sleek `16:10` wide rounded-rectangle app tiles with full-bleed Android TV banners or dominant-color gradient tiles, crisp `1.10x` GPU focus animations, and a centered 6-app dock.
- **Ultra-Lightweight for 1.5GB–2GB RAM TVs:** Pure native Java & XML with `LruCache` background icon loading, zero `RenderEffect` blur overhead, zero ads, zero analytics, and zero background network polling.
- **5 Built-In Themes with WebP Scenic Wallpapers:** Instant switching (no activity restart) between **tvOS Light** (default), **Midnight Dark**, **Nordic Minimal**, **Cyberpunk**, and **Warm Autumn**.
- **TV Tools Suite:**
  - **Display Calibrator:** Full-screen RGB color bars, 16-step grayscale ramp, and overscan border frame with System Display Settings shortcut.
  - **Launch on Boot:** Automatically open BaazTV Launcher or a chosen app on TV startup (`BOOT_COMPLETED`).
  - **Parental & Clean Mode:** 4-digit PIN lock for `TV Tools` & `Settings`, plus app hiding for a clutter-free drawer.
- **HDMI / TV Input Manager:** Detect inputs via `TvInputManager`, switch sources, and rename or hide ports directly from the `Inputs` tab.
- **100% D-Pad Friendly:** Every tab, dock tile, drawer card, and popup control is keyboard/remote navigable with clean Back-button handling.

---

## Installation

### Option 1: GitHub Releases (Recommended)
1. Download `BaazTV-Launcher-v1.0.0.apk` from the **Releases** page.
2. Sideload onto your Android TV / Google TV device using a USB drive or the **Downloader** app.
3. Open **Settings → Launcher Settings → Set as Default Launcher** (or use ADB / Button Mapper if your OEM restricts default home selection).

### Option 2: Install via ADB
```bash
adb connect <TV_IP_ADDRESS>:5555
adb install -r BaazTV-Launcher-v1.0.0.apk
```

### Option 3: Build from Source
1. Copy `keystore.properties.example` to `keystore.properties` and fill in your release keystore details (or run `./gradlew assembleDebug` for a debug build).
2. Build the signed release APK:
   ```bash
   ./gradlew assembleRelease
   ```

---

## Links

- **GitHub Releases:** [Releases](../../releases)
- **YouTube:** [https://youtube.com/@gyanbrowseryt](https://youtube.com/@gyanbrowseryt)
- **Support:** [https://kulhad.co/gyanbrowser](https://kulhad.co/gyanbrowser)

---

## License

Released under the [MIT License](LICENSE).
