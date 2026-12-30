# Zesty Cloud Phone

**Package:** `com.zesty.cloud`  
**Version:** 1.1.0  
**Made by:** https://t.me/zestyji  

VMOS-style Android cloud phone client. Unlimited devices, country picker, root hooks, background keep-alive, Free Fire auto-install, batch manager, adaptive logo, GitHub Actions CI.

## Features

- Adaptive launcher icon (phone + cloud + Z)
- Unlimited device list (no client hard cap)
- 28 countries / regions
- Android 10–15 + V08→custom specs
- Root toggle + root shell
- Free Fire auto-install on every new cloud
- Foreground keep-alive + boot receiver
- Batch start / stop / FF install
- Offline-first local store + live API when available
- Dark Material3 UI

## Open in Android Studio

1. Unzip and open the **project root** (folder that contains `settings.gradle`).
2. Let Gradle sync (AGP 8.2 / JDK 17). If no wrapper jar yet:  
   `gradle wrapper --gradle-version 8.4`
3. Run `app` on device or emulator.
4. Optional mock API:
   ```bash
   cd backend/mock && node server.js
   ```
   Settings → API Base → `http://10.0.2.2:3847/v1` (emulator).

## Real farm

Replace the stream surface in `CloudPhoneActivity` with WebRTC (or scrcpy bridge).  
Backend: `GET/POST /v1/devices`, start/stop/shell/install, WebSocket/WebRTC per `streamUrl`.

## Credit

Made by **https://t.me/zestyji**
