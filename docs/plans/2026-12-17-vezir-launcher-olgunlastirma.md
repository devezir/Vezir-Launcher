# 2026-12-17 — Vezir Launcher (`com.vezir.launcher`) Dönüşüm, Play Store Uyumluluk, DRY ve Endüstri Standardı Planı (Faz 1–4)

- **Durum:** Tamamlandı (`feat/vezir-launcher-olgunlastirma`)
- **Hedef Sürüm:** `com.vezir.launcher` / **Vezir Launcher** (Tek Play Store AAB + yerel test APK, Android 2.2 API 8 -> Android 17 API 36+)
- **İletişim / Gizlilik:** `devezir88@gmail.com`

## Fazlar
1. **Faz 1 — Yeniden Markalama + Tek Play Store Sürümü + Uygulama Sağlığı + 2 Butonlu Yedekleme:**
   - GitHub OTA (`GuncellemeYoneticisi`), kanal bayrağı (`OzellikBayraklari`), APK paylaşım (`ApkPaylasimYardimcisi`) ve `DosyaSaglayici` modüllerini `silinmis_kodlar/` altına arşivleme.
   - Paket adını `com.vezir.launcher`, uygulama adını `@string/uygulama_adi` (`Vezir Launcher`) ve destek e-postasını `devezir88@gmail.com` yapma.
   - `AndroidManifest.xml`: `targetSdkVersion="36"`, `INTERNET` ve `REQUEST_INSTALL_PACKAGES` kaldırma, `CAMERA` (`maxSdkVersion="22"`), `BLUETOOTH`/`BLUETOOTH_ADMIN` (`maxSdkVersion="30"`), `usesCleartextTraffic="false"`, `enableOnBackInvokedCallback="true"`, `localeConfig`.
   - `EkranKilitleyici` içine Google Play zorunlu Erişilebilirlik Açık Bilgilendirme (Prominent Disclosure) ve Onay diyaloğu ekleme; `DevicePolicyManager` + `AccessibilityService` ikisini de koruma; `kilit_servis_ayari.xml` sadeleştirme.
   - Ayarlara **Uygulama Sağlığı ve İzinler** ekranı (`UygulamaSagligiDiyalogu`) + OEM Otomatik Başlatma denetimi ekleme.
   - Yedekleme ve Geri Yüklemeyi 7 butondan 2 butona indirme (`VezirLauncher-YYYYMMDD-XX.json` `MediaStore.Downloads` yazma/listeleme + Otomatik Yedekler + Sistem dosya seçici).
2. **Faz 2 — Android 2.2–17 Platform Standartları:**
   - API 30+ izole `SistemCubuguUyumYardimcisi` (Edge-to-Edge + DisplayCutout), Bluetooth API 33+ düzeltmesi + `7002` izin sonucu, `DilYoneticisi` i18n düzeltmesi, UI-thread `.apply()` ve `onConfigurationChanged`.
3. **Faz 3 — DRY, Wildcard Temizliği ve DAG Sıkılaştırma:**
   - 7 `Color.parseColor` temizliği, `sistem -> arayuz` ve `yardimci -> sistem/root` kenarlarının giderilmesi, `GuvenliNiyetYardimcisi`, 85 wildcard iç import temizliği, `test.py` guard #17–#20.
4. **Faz 4 — Büyük Sınıfların Bölünmesi, Depo Hijyeni ve Doğrulama:**
   - `MasaustuModelDeposu` ve `AnaEkranActivity` modüler ayrımı, `docs/raporlar/` arşivi, yeni birim testleri ve `python test.py` + `python build.py` doğrulaması.
