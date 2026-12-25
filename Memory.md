# Memory.md — UpChord Launcher

## v1.0.0 — UpChord Launcher (Lawnchair 16 Beta 1.0 + iOS 27 Liquid Glass & Dinamik Ada)
- **Temel Mimari**: `LawnchairLauncher/lawnchair` (`v16.0.0-beta1.0`) tabanı üzerine sıfır ek Gradle bağımlılığıyla **UpChord Launcher** (`com.serdarkavri.upchord.launcher`) kimliği ve **iOS 27 Liquid Glass** tasarım dili entegre edildi.
- **iOS 27 Liquid Glass Dock (`UpchordLiquidGlass.kt`, `UpchordLauncherController.kt`)**: Hotseat dock alanına speküler üst kenar kırılmalı, ayarlanabilir opaklıklı (`%25–%95`) ve yuvarlatılmış köşeli (`16–36 dp`) yüzen cam kapsül arka planı eklendi.
- **UpChord Dinamik Ada (`UpchordDynamicIslandOverlay.kt`, `UpchordMediaBridge.kt`)**: Ana ekran üstünde `LauncherState.NORMAL` durumunda görünen, Lawnchair'ın yerleşik `NotificationListener` servisi üzerinden UpChord ve diğer müzik uygulamalarının `MediaSession` verilerini canlı okuyan (albüm kapağı, 3 çubuklu canlı ekolayzer, albüm rengine göre ortam parıltısı) ve dokununca yay animasyonuyla genişleyen Liquid Glass medya kartı eklendi.
- **UpChord iOS 27 Studio (`UpchordStudioPreferences.kt`, `UpchordPrefs.kt`)**: Ayarlar ana ekranının en üstüne tek dokunuşla iOS 27 ön ayarı, cam dock opaklık/köşe ayarları, Dinamik Ada görünürlük/stil seçimi ve bildirim erişimi kısayolları eklendi (Türkçe + İngilizce).
- **CI/CD (`.github/workflows/upchord-launcher-build.yml`)**: `main` dalına her push sonrasında `assembleLawnWithQuickstepGithubDebug` APK çıktısını otomatik derleyip artifact olarak yükler.

## v1.0.1 — AAPT2 Türkçe String ve CI Derleme Düzeltmesi
- **Türkçe Kaynak Düzeltmesi (`lawnchair/res/values-tr/strings.xml`)**: AAPT2 derleme hatasına yol açan kaçışsız kesme işaretleri (`UpChord Dinamik Ada\'nın`, `UpChord\'u Aç`) düzeltildi.
- **GitHub Actions Güncellemesi (`.github/workflows/upchord-launcher-build.yml`)**: Node.js 20 ve `setup-java@v4` kullanım dışı uyarılarını gidermek için `actions/checkout@v7`, `actions/setup-java@v6`, `gradle/actions/setup-gradle@v6` ve `actions/upload-artifact@v7` sürümlerine geçildi.

## v1.0.2 — Otomatik Release APK
- GitHub Actions akışı assembleLawnWithQuickstepGithubRelease ile otomatik Release APK üretecek şekilde güncellendi.

## v2.0.0 — Tam UpChord Tasarım Dili (GlassNavBar, Liquid Glass Uygulama Çekmecesi, M3E+ & Hub)
- **UpChord Yüzen Alt Sekme Çubuğu (`UpchordExperienceOverlay.kt`)**: UpChord uygulamasındaki `GlassNavBar` tasarım dili başlatıcıya taşındı; **Ana Sayfa**, **Uygulamalar**, **Ara (Spotlight)** ve **Stüdyo (Hub)** sekmeleri arasında akıcı yay animasyonlu Liquid Glass geçiş eklendi.
- **Liquid Glass Uygulama Çekmecesi (`UpchordExperienceOverlay.kt`, `UpchordAppRepository.kt`)**: Yüksek kontrastlı buzlu koyu cam arka plan, M3E+ (Material 3 Expressive) büyük tipografi, otomatik kategori filtreleme (`Tümü`, `Medya`, `Sosyal`, `Araçlar`, `Oyunlar`), `A–Z / Yeni` sıralama, 4 veya 5 sütun ızgara, uzun basma ile **Sabitleme / Gizleme / Uygulama Bilgisi** cam menüsü ve sabitlenen uygulamalar rafı eklendi.
- **Spotlight Arama ve Stüdyo Kontrol Merkezi (`UpchordExperienceOverlay.kt`)**: Anında uygulama, UpChord Müzik ve web araması; Stüdyo sekmesinde canlı UpChord medya kartı, 4 adet M3E+ tema ön ayarı (`M3E+ Cam`, `Obsidyen Pro`, `UpChord Kızılı`, `Albüm`), hızlı sistem kısayolları (Wi-Fi, Bluetooth, Ekran, Ses) ve tek dokunuşlu başlatıcı anahtarları eklendi.
- **Dinamik Ada & Stüdyo İyileştirmeleri (`UpchordDynamicIslandOverlay.kt`, `UpchordStudioPreferences.kt`, `UpchordPrefs.kt`)**: Smartspace çakışmasını önlemek için **Dinamik Ada Üst Boşluğu (`0–48 dp`)**, alt sekme çubuğu boşluğu, 5 sütunlu çekmece ve gizli uygulama yönetimi ayarları eklendi (Türkçe + İngilizce).

## v2.1.0 — Saf UpChord OS Tasarımı (Alt Dock Kaldırma, Birleşik Üst Liquid Glass Kapsülü & Editoryal Çekmece)
- **Saf UpChord Modu (`UpchordLauncherController.kt`)**: Lawnchair'ın alt Hotseat uygulama dock'u, Google arama çubuğu ve üstteki Smartspace (`Kurulum için dokunun`) yazısı varsayılan olarak gizlendi; ana ekran %100 temiz UpChord tasarımına kavuştu.
- **Birleşik Üst Liquid Glass Kontrol Alanı (`UpchordExperienceOverlay.kt`)**: Ana ekranın en üstünde ortalanmış, UpChord uygulamasındaki buzlu cam baloncuk (`upchordGlassBubble`) stiline sahip tek bir Liquid Glass kontrol kapsülü (Ana Sayfa, Uygulamalar, Ara, Stüdyo, hızlı UpChord Müzik) ve hemen altında genişleyebilen UpChord Liquid Glass MiniPlayer/Dinamik Ada birleştirildi.
- **Tamamen Yenilenmiş UpChord Editoryal Uygulama Çekmecesi (`UpchordExperienceOverlay.kt`)**: Klasik ızgara yerine UpChord'un koyu zümrüt-obsidyen zeminli, üst sağ cam araç kapsüllü, yatay **Senin İçin Öne Çıkanlar** büyük kartlı ve **Editoryal Liste** tasarımlı çekmecesi eklendi (tek dokunuşla ızgaraya geçilebilir); çekmece açıkken altta UpChord'un buzlu cam baloncuklu alt sekme çubuğu ve canlı MiniPlayer yer alır.
- **4 Seçilebilir Yazı Tipi Stili (`UpchordLiquidGlass.kt`, `UpchordPrefs.kt`, `UpchordStudioPreferences.kt`)**: `UpChord Editoryal`, `Editoryal Serif`, `Tekno Mono` ve `M3E+ Ekspresif` yazı tipleri hem Stüdyo Hub'dan hem Ayarlar'dan anında değiştirilebilir.
