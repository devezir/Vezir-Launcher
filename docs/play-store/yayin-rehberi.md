# Vezir Launcher — Google Play Yayın Rehberi

- **Son güncelleme:** 2026-12-17
- **Uygulama Adı:** Vezir Launcher
- **Paket:** `com.vezir.launcher`
- **Geliştirici E-posta:** `devezir88@gmail.com`

---

## 1. Zorunlu Teknik Gereksinimler

| Gereksinim | Durum / Not |
|---|---|
| **targetSdkVersion** | **36 (Android 16)** — Doğrudan `AndroidManifest.xml` içinde ayarlıdır. |
| **İnternet / Çevrimdışı** | **`INTERNET` ve `REQUEST_INSTALL_PACKAGES` izinleri yoktur.** Uygulama %100 çevrimdışıdır. |
| **Format** | Play Console'a **AAB** (`releases/VezirLauncher_v<vn>_vc<vc>.aab`) yüklenir. |
| **İmza** | `keystore/vezir-android.jks` ile imzalanır ve `bundletool validate` ile doğrulanır. |
| **minSdk / Ekran Desteği** | `8` -> `36+` (Android 2.2 – Android 17). |

### Derleme komutları

```powershell
# 1) Sürümü yükselt
python build.py --bump patch "Kısa değişiklik özeti"

# 2) Statik guardlar (20/20) + birim testleri + APK & AAB üretimi
python test.py
python build.py
```

Çıktılar:
- `releases/VezirLauncher_v<vn>_vc<vc>.aab` → Play Console yükleme dosyası
- `releases/VezirLauncher_v<vn>_vc<vc>.apk` ve `VezirLauncher.apk` → Yerel telefon testi

---

## 2. Play Console Form Özeti

- **Gizlilik Politikası URL:** `https://github.com/devezir/tam-ekran/blob/main/PRIVACY.md` (veya güncel barındırılan URL)
- **Uygulama Erişimi:** Giriş gerektirmez; tüm özellikler çevrimdışı çalışır.
- **Reklamlar / Satın Alma:** Yok.
- **Veri Güvenliği (Data Safety):** Veri toplamaz, veri paylaşmaz (%100 çevrimdışı).
- **Hassas İzinler:**
  - `QUERY_ALL_PACKAGES`: Başlatıcı çekirdek işlevi (yüklü uygulamaları listeleme/başlatma).
  - `AccessibilityService`: Çift dokunmayla ekran kilitleme; kullanıcı `Action` öncesi zorunlu **Açık Bilgilendirme & Onay** ekranını görür (`canRetrieveWindowContent="false"`).
  - `Uygulama Sağlığı ve İzinler`: Ayarlar en üstünde 9 izin için tek ekran durum ve açıklama rehberi.
