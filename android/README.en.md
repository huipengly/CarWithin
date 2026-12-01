# CarWithin for Android

**English** · [简体中文](README.md) · [CarWithin project home](../README.en.md)

CarWithin receives the system CarLife interface on the same Android phone and provides local preview, touch input, and Wi-Fi Direct projection to compatible dashboards.

## Download and install

Choose a version with an Android APK from [GitHub Releases](https://github.com/xmz28/CarWithin/releases), then open the APK and follow the Android installation prompts. The minimum installation target is Android 8.0 (API 26).

Same-phone CarLife requires a local CarLife host on the phone. CarWithin automatically detects the installed host (`OPPO Car+ > vivo Jovi InCar > Baidu CarLife+`) and also lets you switch manually under **Settings → Local CarLife**:

- **OPPO Car+**: Built-in system component (`com.oplus.ocar`), used as the primary test environment for the first release.
- **vivo Jovi InCar**: Built-in system component (`com.vivo.carlauncher` + `com.baidu.carlife.vivo`). No extra app, Root, ADB, or personal hotspot toggling is required; with any Bluetooth device connected (e.g., motorcycle or helmet headset) and WLAN enabled, CarWithin launches the native Jovi InCar interface via WLAN Direct.
- **Standalone Baidu CarLife+** (for general Android phones): Install the official standalone [Baidu CarLife+](https://mobile.baidu.com/item?pid=1486333) (`com.baidu.carlife`, verified with `v8.9.5`). No Root, ADB, Bluetooth, or OEM car-link framework is required.

**Note**: When running Jovi InCar / Car+ on the same phone, Android may route media audio to `REMOTE_SUBMIX`. CarWithin now plays CarLife `MEDIA` and `TTS` PCM audio channels directly to physical audio outputs (Bluetooth A2DP/BLE > wired/USB > phone speaker). Built-in car-link suites on other OEM ROMs still require per-device verification.

## Quick start

1. Enable Wi-Fi on the phone and put the dashboard into its projection or connected navigation mode.
2. [OPPO / vivo Jovi InCar users can skip] On other Android phones (or if you prefer Bluetooth-free standalone mode), install the official standalone **Baidu CarLife+** (`com.baidu.carlife`), open it once manually, and accept its user agreement and required permissions.
3. From CarWithin's home screen, open Current output, select the dashboard profile, scan, and connect to your dashboard. Grant Android's nearby-device or location permission when prompted.
4. Return home, verify the subtitle shows **OPPO Car+**, **vivo Jovi InCar**, or **百度 CarLife+** (switchable in Settings → Local CarLife), and tap Start local CarLife.
   - **OPPO Car+**: After opening Car+, return to CarWithin to view the interface or enter fullscreen.
   - **vivo Jovi InCar**: Keep WLAN enabled (no personal hotspot needed) and connect any Bluetooth device. Tapping Start opens vivo's WLAN Direct page; tap **Start connect** ("开始连接") once and CarWithin automatically returns to the foreground as soon as the channels connect. If you wait more than 10 seconds before tapping Start connect, allow **Background pop-up interface** ("后台弹出界面") for CarWithin in system app permissions (otherwise tap Back once to return to CarWithin). Once vivo remembers the Bluetooth vehicle and keeps listening, subsequent starts warm-reconnect directly.
   - **Baidu CarLife+**: CarWithin automatically launches Baidu CarLife+ and tries to bring itself back to the foreground once video negotiation succeeds. On a warm reconnect while the local port is still listening, it connects directly without covering the preview. On some ROMs (such as vivo OriginOS), choose **Other Car Systems** ("使用其他车载") on the one-time chooser.
5. The app sends video to the connected dashboard and tries to reconnect to the last verified dashboard on a later launch. If the dashboard stays blank, try the moving test pattern in Current output. Stop CarLife from the home screen when finished.

Settings offers 20, 25, and 30 FPS for local CarLife and the Ninebot 5-inch profile. Actual rates depend on the phone and dashboard. Other profiles use their own presets.

## Compatibility

| Device or feature | Verification |
|---|---|
| OPPO PHB110, Android 16 (OPPO Car+) | Local CarLife display and touch input verified |
| Ninebot KZ110 5-inch | CarLife display verified through the OPPO phone |
| vivo X200 Pro mini (OriginOS 7, vivo Jovi InCar) | Hotspot-free WLAN Direct display, touch input, fullscreen switch, auto foreground return, and media/TTS audio verified |
| vivo X200 Pro mini + Baidu CarLife+ (v8.9.5) | Local CarLife display, touch input, fullscreen switch, and warm reconnect verified |
| Samsung Galaxy Z Flip4 (SM-F7210) + Baidu CarLife+ (v8.9.5) | Local CarLife display verified (dashboard projection pending on this phone) |
| ZEEHO 6.2-inch (via ZEEHO AE5i + vivo X200 Pro mini) | Dashboard projection verified in both vivo Jovi InCar and Baidu CarLife+ modes |
| Other Android phones + Baidu CarLife+ (`com.baidu.carlife`) | Expected to work in principle; ROM background/launch policies require per-device verification |
| Ninebot 7-inch and 4.3-inch | Experimental profiles, hardware verification pending |
| Tailing 4.3-inch | Protocol preset included, CarWithin hardware verification pending |

## Build from source

Open this directory in Android Studio with JDK 21 and Android SDK 37. On the first build, the Gradle Wrapper downloads its configured Gradle version and dependencies.

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
```

Use gradlew.bat on Windows. The Debug APK is under app/build/outputs/apk/debug/. Sign distributable builds with your own release key. Version name and build number are defined in app/build.gradle.kts.

About → Check for updates reads update.json from the repository's Latest release. A standalone Android release that isn't marked Latest is available through the GitHub Releases page.

The project is distributed under the repository's [AGPL-3.0](../LICENSE). See the [Android third-party notices](THIRD_PARTY_NOTICES.md).
