# Vezir Launcher — Mimari ve Davranış Spesifikasyonu (SPEC)

**Paket Kimliği:** `com.vezir.launcher`  
**Uygulama Adı:** Vezir Launcher (`@string/uygulama_adi`)  
**Hedef Platform:** Tek Play Store Sürümü — Android 2.2 (API 8) -> Android 17 (API 36+, `targetSdkVersion="36"`)  
**Ana Dil:** Türkçe (`res/values/strings.xml`) — İngilizce yerelleştirme (`res/values-en/strings.xml`) tam pariteyle korunur. Diğer dil taslakları tamamlanana kadar `docs/i18n-wip/` altında tutulur.  
**Temel İlke:** Gradle olmadan hızlı (`aapt2` + `javac` + `d8` + `uber-apk-signer` + `bundletool`), harici kütüphanesiz, `%100` çevrimdışı (`INTERNET` izni yok) ve veri kaybına kapalı Android başlatıcısı.

---

## 1. Mimari Katmanlaşma (Tek Yönlü DAG Bağımlılığı)

1. **Katman 1 — `model/` (Saf Veri Modelleri)**
   - `LauncherDurumu`, `MasaustuKaydi`, `OgeTuru`, `UygulamaBilgisi`, `KlasorOzet`, `SuruklemeVerisi`, `WidgetBilgisi`.
   - `depo/`, `sistem/`, `arayuz/` veya `root` sınıflarına bağımlı olamaz (Guard #16).

2. **Katman 2 — `yardimci/` (Bağımlılıksız Çekirdek Araçlar)**
   - `ArayuzTemelYardimcisi`, `ArkaPlanHavuzu`, `DilYoneticisi`, `GuvenliNiyetYardimcisi`, `LauncherLog`, `MetinYardimcisi`, `TemaYoneticisi`, `UyumYardimcisi`, `YaziStiliYoneticisi`, vb.
   - `sistem/`, `arayuz/` veya `root` katmanlarına ters bağımlılık kuramaz (Guard #20).

3. **Katman 3 — `depo/` (Kalıcılık, Yedekleme ve Kanonik Model Deposu)**
   - `AyarBankasi`: Tek doğruluk kaynağı (SSOT). Tüm `SharedPreferences` dosya adları ve ayar anahtarları buradadır.
   - `MasaustuModelDeposu` (+ SRP yardımcıları `MasaustuJsonDepoYardimcisi`, `MasaustuYerlesimYardimcisi`, `MasaustuModelOnarici`, `MasaustuKlasorDeposu`): `schemaVersion=2` versiyonlu JSON zarfı ve bozuk veri karantinası (`VERI_DURUMU_BOZUK`).
   - `YedeklemeYoneticisi`: İki butonlu yedekleme/geri yükleme; API 29+ cihazlarda `MediaStore.Downloads` (`VezirLauncher-YYYYMMDD-XX.json`), API 8–28 cihazlarda `Download/` klasörü ve `ACTION_OPEN_DOCUMENT` dosya seçici desteği + `OtomatikYedeklemeYoneticisi` son 3 otomatik yedek.

4. **Katman 4 — `sistem/` ve `arayuz/` + `root` Activity/Servisler**
   - `sistem/`: `EkranKilitleyici` (`AccessibilityService` zorunlu Açık Bilgilendirme onay diyaloğu + `DevicePolicyManager`), `SistemAraclariYardimcisi` (OEM Otomatik Başlatma dahil), `BildirimYoneticisi`, `HizliAraclarYoneticisi` (API 33+ Bluetooth ayar paneli uyumu), `HareketYoneticisi`, `CiftSimAgYardimcisi`.
   - `arayuz/`: `UygulamaSagligiDiyalogu` (9 canlı izin & sağlık denetimi), `SistemCubuguUyumYardimcisi` (API 30+ izole Edge-to-Edge & DisplayCutout), `AnaEkranAramaYardimcisi`, `IzgaraKalibratoru`, `MasaustuGorunumKontrolcusu`, `KlasorPenceresi`.
   - `root`: `AnaEkranActivity` (`onRequestPermissionsResult`, `onConfigurationChanged`), `AyarlarActivity`, `KilitErisilebilirlikServisi`, `CihazYoneticiAlicisi`, `BildirimDinleyiciServisi`, `PaketDegisimAlicisi`.

---

## 2. Başlatıcı Durum Makinesi (`LauncherDurumu`)

1. `LauncherDurumu.NORMAL (0)`: Varsayılan çok sayfalı masaüstü ve dock gezinme modu.
2. `LauncherDurumu.CEKMECE (1)`: Uygulama çekmecesi açık (kategoriler, sık kullanılanlar ve A–Z indeks).
3. `LauncherDurumu.ARAMA (2)`: Çekmece içinde T9 / metin / anlık hesap makinesi filtresi etkin.
4. `LauncherDurumu.KLASOR (3)`: Klasör penceresi açık.
5. `LauncherDurumu.SURUKLEME (4)`: Aktif sürükle-bırak oturumu.

---

## 3. Hata Yönetimi, Play Store Güvenliği ve Derleme Kuralları

- **20/20 Statik Mimari Guard (`test.py`):** Sabit yükseklik yasağı, kör `catch` yasağı, TR/EN tam dil paritesi, Play Store `AndroidManifest.xml` uyumu (`targetSdk=36`, `usesCleartextTraffic="false"`, `enableOnBackInvokedCallback="true"`, `CAMERA maxSdkVersion="22"`, sıfır `INTERNET` / `REQUEST_INSTALL_PACKAGES`), `Color.parseColor()` yasağı, wildcard iç import yasağı ve sıkılaştırılmış DAG kontrolü.
- **Tek Play Store Derleme Hattı (`build.py`):** `keystore/vezir-android.jks` ile hem Play Console için imzalı & `bundletool validate` onaylı `VezirLauncher_v*.aab`, hem yerel cihaz testi için `VezirLauncher.apk` üretir.
- **Arşiv (`silinmis_kodlar/`):** Eski GitHub OTA ve APK paylaşım sınıfları derleme dışı referans olarak saklanır.
- **UI Felsefesi:** Sabit `36dp–44dp` buton/satır yüksekliği yasaktır (`wrap_content` + `minHeight`); diyaloglarda daima koyu tema ve `AkisSatiriLayout` kullanılır.
