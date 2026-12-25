# Memory.md — UpChord Launcher

## v1.0.0 — UpChord Launcher (Lawnchair 16 Beta 1.0 + iOS 27 Liquid Glass & Dinamik Ada)
- **Temel Mimari**: `LawnchairLauncher/lawnchair` (`v16.0.0-beta1.0`) tabanı üzerine sıfır ek Gradle bağımlılığıyla **UpChord Launcher** (`com.serdarkavri.upchord.launcher`) kimliği ve **iOS 27 Liquid Glass** tasarım dili entegre edildi.
- **iOS 27 Liquid Glass Dock (`UpchordLiquidGlass.kt`, `UpchordLauncherController.kt`)**: Hotseat dock alanına speküler üst kenar kırılmalı, ayarlanabilir opaklıklı (`%25–%95`) ve yuvarlatılmış köşeli (`16–36 dp`) yüzen cam kapsül arka planı eklendi.
- **UpChord Dinamik Ada (`UpchordDynamicIslandOverlay.kt`, `UpchordMediaBridge.kt`)**: Ana ekran üstünde `LauncherState.NORMAL` durumunda görünen, Lawnchair'ın yerleşik `NotificationListener` servisi üzerinden UpChord ve diğer müzik uygulamalarının `MediaSession` verilerini canlı okuyan (albüm kapağı, 3 çubuklu canlı ekolayzer, albüm rengine göre ortam parıltısı) ve dokununca yay animasyonuyla genişleyen Liquid Glass medya kartı eklendi.
- **UpChord iOS 27 Studio (`UpchordStudioPreferences.kt`, `UpchordPrefs.kt`)**: Ayarlar ana ekranının en üstüne tek dokunuşla iOS 27 ön ayarı, cam dock opaklık/köşe ayarları, Dinamik Ada görünürlük/stil seçimi ve bildirim erişimi kısayolları eklendi (Türkçe + İngilizce).
- **CI/CD (`.github/workflows/upchord-launcher-build.yml`)**: `main` dalına her push sonrasında `assembleLawnWithQuickstepGithubDebug` APK çıktısını otomatik derleyip artifact olarak yükler.
