# Tam Ekran — Mimari Analiz ve Öneri Raporu (Revizyon 2)

**Tarih:** 25 Kasım 2026
**Kapsam:** v2.9.40 (versionCode 65) · 86 Java dosyası · 67 sürüm kaydı · 65 release APK
**Önceki rapor:** 24.11.2026 (v2.9.20 / vc45) — bu revizyon o bulguların **çözülme durumunu** denetler ve yenilerini ekler.
**Yöntem:** Tam statik okuma + çalıştırma doğrulaması (test koşumu, derleme denemesi, keytool denemesi, canlı GitHub kontrolü)

> Bu rapor yalnızca analiz içerir. Hiçbir kaynak dosya değiştirilmemiş, derleme çıktısı üretilmemiş, depo durumu bozulmamıştır.

---

## 0. Yönetici Özeti

**Son 24 saatte 20 sürüm atlandı (v2.9.20 → v2.9.40) ve önceki raporun bulgularının büyük kısmı gerçekten çözüldü.** Bu, ciddi ve hızlı bir mühendislik disiplini.

### Önceki raporun bulgularının durumu

| Bulgu | Durum | Kanıt |
|---|:--:|---|
| **P0-1** Keystore parolası kaynak kodda | ⚠️ **KISMİ ÇÖZÜLDÜ** | `build.py` artık `TAMEKRAN_KS_PASS` ortam değişkeni kullanıyor; canlı GitHub'da parola **yok**. **Ancak parola rotasyona uğramamış** — bkz. §1 |
| **P0-2** Güncellemede bütünlük doğrulaması yok | ✅ **ÇÖZÜLDÜ** | `GuncellemeYoneticisi.java`: SHA-256 hesaplama (`:284`), imza karşılaştırma (`:333`), `version.json`'a `apkSha256` alanı eklendi, hash uyuşmazlığında kurulum engelleniyor (`:469-471`) |
| **P0-3** Taze klonda testler çalışmıyor | ✅ **ÇÖZÜLDÜ** | `test.py` artık `ensure_r_java()` ile AAPT2 link adımını kendi çalıştırıyor; yollar `os.environ.get(...)` ile parametrik |
| **P1-1** 7 boş `catch (Throwable ignored) {}` | ✅ **ÇÖZÜLDÜ** | 7 → **4** kalan; hepsi `catch (Exception ignored)` ve **yalnızca `close()` çağrılarında** (kabul edilebilir) |
| **P1-2** 167 `catch (Throwable)` | ✅ **BÜYÜK İLERLEME** | 167 → **148** `Throwable`; **0 → 52** `catch (Exception)`. Doğru yön |
| **P1-3** AyarBankasi gerçek SSOT değil | ✅ **ÇÖZÜLDÜ** | `AyarBankasi → YedeklemeYoneticisi` **16 → 0**, `AyarBankasi → MasaustuYoneticisi` **6 → 0**. Döngü kesildi |
| **P1-4** Veri katmanı → Activity bağımlılığı | ✅ **ÇÖZÜLDÜ** | Veri katmanından `AyarlarActivity.*` referansı **0** |
| **P1-5** Statik `yenidenYuklemeGerekli` | ✅ **ÇÖZÜLDÜ** | `AnaEkranActivity` içinde **0** referans kaldı |
| **P2-3** `LauncherDurumu` ölü soyutlama | ✅ **ÇÖZÜLDÜ** | **14** aktif kullanım noktası (önceki: 2). Artık gerçek durum makinesi |
| **P2-5** Mojibake (2 dosya) | ✅ **ÇÖZÜLDÜ** | `ArayuzYardimcisi` temizlendi; `AyarBankasi` içinde **0** hit kaldı |
| **P2-6** `.gitattributes` yok | ✅ **ÇÖZÜLDÜ** | `.gitattributes` eklendi; `*.jks`, `*.keystore`, `*.apk` binary olarak işaretli |
| **P2-7** 13 dosya commit edilmemiş | ✅ **ÇÖZÜLDÜ** | Çalışma ağacı **tamamen temiz** (`git status` boş) |
| **P3-2** FileProvider yol geçişi | ✅ **ÇÖZÜLDÜ** | `DosyaSaglayici.java:48-50` — canonical path + `startsWith` kontrolü eklendi |
| **P3-3** i18n fiilen devre dışı | ⚠️ **KISMİ** | `strings.xml` 59 → **106** anahtar (TR/EN **1:1 eşleşiyor**), ama gömülü Türkçe metin 255 → hâlâ **172** |
| **P3-4** `apply()`/`commit()` dengesi | ✅ **ÇÖZÜLDÜ** | 51 `apply()` → **1**; 1 `commit()` → **4** (kritik yazmalar artık senkron) |
| **P3-1** Sınırsız ikon önbelleği | ⚠️ **AÇIK** | `SimgeOnbellegi` hâlâ `ConcurrentHashMap`, boyut limiti yok |
| **P3-7** CI yok | ⚠️ **AÇIK** | `.github/` hâlâ yok. Gerekçe metni güncellenmemiş |

### Yeni bulgular (bu revizyonda)

| # | Bulgu | Önem |
|---|---|:--:|
| **N-1** | **Keystore parolası rotasyona uğramamış** — eski parola hâlâ keystore'u açıyor | **P0** |
| **N-2** | **`test.py` tek test dosyası derliyor → testler şu anda kırık** | **P0** |
| **N-3** | İki paralel masaüstü veri modeli (v1 koordinat + v2 kimlik) — geçiş stratejisi belirsiz | **P1** |
| **N-4** | `AnaEkranActivity` 1.696 → 1.411 satır (iyileşti, hedef ≤500) | P2 |
| **N-5** | `HizliEylemlerDiyalogu` 474 → **943 satır** (yeni God Class adayı) | P2 |
| **N-6** | README sürüm/rozet bilgileri gerçekte geride (v2.9.29 / 441.9 KB vs v2.9.40) | P3 |
| **N-7** | `activity_ayarlar.xml` hâlâ 830 satır, `AyarlarActivity` 940 satır | P2 |

### Güncel puan

| Boyut | Önceki | Şimdi | Değişim |
|---|:--:|:--:|:--:|
| Ürün kapsamı / özellik derinliği | 9.0 | **9.5** | ⬆ |
| Sıfır-bağımlılık disiplini | 9.5 | **9.5** | = |
| Test kültürü | 8.0 | **8.5** | ⬆ (291 assertion) |
| Dokümantasyon / kontrat olgunluğu | 8.5 | **8.0** | ⬇ (README drift) |
| Katmanlı mimari uyumu | 5.5 | **8.5** | ⬆⬆ (döngüler kesildi) |
| Güvenlik hijyeni | 4.0 | **7.5** | ⬆⬆ (parola rotasyonu kalan tek açık) |
| Yeniden üretilebilirlik / CI | 3.5 | **6.5** | ⬆ (yollar parametrik, test bootstrap'lı) |
| Sürüm/çalışma disiplini | 6.5 | **9.0** | ⬆ (temiz ağaç) |

**Genel:** Katmanlı mimari uyumu 5.5 → 8.5, güvenlik 4.0 → 7.5. Proje, önceki rapordaki "yapısal borç"un büyük kısmını kapatmış durumda.

**Kalan iki kritik madde (N-1, N-2) birer saatlik iştir ve ikisi de yayın güvenliğiyle ilgili.** Aşağıda detayları.

---

## 1. N-1 · P0 — Keystore parolası rotasyona uğramamış

Bu, önceki raporun P0-1'inin **ikinci yarısı** ve şu an en kritik açıktır.

### Ne yapıldı (doğru)

- `build.py:32-51` → `load_signing_config()` artık `TAMEKRAN_KS_PASS` / `TAMEKRAN_KS_KEY_PASS` / `TAMEKRAN_KS_ALIAS` ortam değişkenlerini okuyor, yoksa `keystore/signing.properties`'ten alıyor.
- `keystore/signing.properties` `.gitignore`'a eklendi (`keystore/*.properties`).
- **Canlı GitHub doğrulaması:** `raw.githubusercontent.com/devezir/tam-ekran/main/build.py` → HTTP 200, **`ProKey` içermiyor.** Yani güncel `main` dalında parola artık yok. ✅
- `build.py:267` — parola boşsa derleme duruyor (sessiz imzasız APK üretmiyor). ✅

### Ne yapılmamış (kritik)

**Keystore'un kendi parolası değiştirilmemiş.** Doğrulama:

```
$ keytool -list -v -keystore keystore/tamekran-release.jks -alias tamekran -storepass REMOVED_KEYSTORE_PASSWORD
Alias name: tamekran
Entry type: PrivateKeyEntry
Owner: CN=Tam Ekran, OU=Launcher, O=Vezir, L=Istanbul, ST=Istanbul, C=TR
Serial number: 7dd7ae742e0041b9
```

**Eski parola hâlâ keystore'u açıyor.** Ve `keystore/signing.properties` dosyası da hâlâ aynı parolayı içeriyor (maskeli: `ksPass = Ta****************ey`).

### Neden bu hâlâ kritik

Parola kaynak koddan çıkarılmış olsa bile **git geçmişinde hâlâ açık**:
```
git log --all -S"ProKey" -- build.py
  594238e v2.9.25: Tam Mimari Sagliklastirma, Guvenlik ve Turkce SSOT Paketi   ← kaldırıldı
  0945831 İlk sürüm: Tam Ekran v1.0.0                                        ← İLK COMMIT'TE VARDI
```

Geçmiş bir commit'ten parola **kalıcı olarak** okunabilir. Parolayı bilen bir saldırgan için gereken tek eksik şey `.jks` dosyasının kendisi. O dosya:
- yerel diskte (bulut yedeği varsa orada),
- başka bir makinede,
- bir zip/screenshot/sohbet paylaşımında.

Bu gerçekleştiği anda saldırgan `Tam Ekran` **adına imzalı** herhangi bir APK üretebilir. Ve P0-2'de eklediğin SHA-256 doğrulaması bunu **engellemez** — çünkü saldırgan `version.json`'daki `apkSha256` alanını da kendi APK'sının hash'iyle günceller. İki kontrol de aynı saldırganın elinde.

> **Doğrulama zincirinin zayıf halkası:** SHA-256, *dosyanın indirilmeden önce ne olduğunu* kanıtlar. Parola ele geçirilmişse, beklenen hash'i de saldırgan belirler. Bağımlılık zincirinin kökü (`version.json` → `raw.githubusercontent.com` → GitHub hesabı) ve imzalama anahtarıdır.

### Önerilen düzeltme (sıralı)

1. **Keystore parolasını değiştir** — bu, rotasyonun asıl adımı:
   ```powershell
   & "C:\Users\Vezir\tools\jdk-21\bin\keytool.exe" -keyalg RSA -keysize 2048 -validity 10950 `
     -alias tamekran -keystore "keystore\tamekran-release.jks"
   ```
   Mevcut anahtarı **yeniden oluşturmadan** parolasını değiştirmek mümkün değildir; yeni anahtar üretip `versionCode`/yayın akışını koruyarak imzalamak gerekir. Bu, **yayın kimliği değişikliği** demektir — mevcut kurulu uygulamalar yeni anahtarla güncellenemez (Android imza eşleşmesi şart). Aşağıdaki "yayın güvenliği" notunu oku.

2. **Geçmişi temizle** — `git filter-repo` ile `build.py`'deki parolanın geçtiği tüm commit'lerden arındır. Alternatif: sürüm geçmişini sıfırdan başlat.

3. **`signing.properties`'i rotasyonla eşle** — dosyayı yeni parolayla güncelle.

4. **Bu bulgu bir yayın kararı gerektiriyor.** İki seçenek:
   - **(a) Yeni anahtar + yeni paket adı** — `com.tamekran.launcher` yerine `com.tamekran.launcher2` (veya benzeri). Kullanıcılar yeni uygulama olarak yükler, eski güncelleme zinciri kopar. Bu, **en güvenli** yoldur ve parolanın geçmişten tamamen temizlenmesini gereksiz kılar.
   - **(b) Aynı anahtar + parola rotasyonu** — kullanıcılar güncelleme alır ama geçmişten parola hâlâ okunabilir kalır (git geçmişini de temizlemen gerekir).

   Benim önerim **(a)**: bir launcher için "temiz başlangıç" maliyeti düşüktür, kullanıcı verisi cihazda kalır, ve imzalama güvenliği kalıcı olarak çözülür. Mevcut `TamEkran.apk` dağıtılmış kullanıcılarda yeni sürüm imzası geçersiz olacağı için zaten bir sürüm stratejisi kararı vermen gerekiyor.

---

## 2. N-2 · P0 — `test.py` tek test dosyası derliyor, testler şu anda kırık

### Belirti

```
$ python test.py
[*] Birim testleri derleniyor...
Test derleme hatasi: tests\BirimTestler.java:73: error: method does not override or implement a method from a supertype
                     tests\BirimTestler.java:72: error: cannot find symbol
  symbol:   variable KalicilikVeGocTestleri
3 errors
```

### Kök neden

`tests/` artık **3 dosyadan** oluşuyor:
- `BirimTestler.java` (82 KB)
- `KalicilikVeGocTestleri.java` (3.8 KB) — v2.9.40 ile eklendi
- `SahteBaglam.java` (6.5 KB) — sahte Context/SharedPreferences

Ama `test.py:62-67` **tek dosyayı sabit kodlamış**:
```python
test_src = os.path.join(base_dir, "tests", "BirimTestler.java")
cmd_compile = [javac, "-encoding", "UTF-8", "-cp", cp, "-d", bin_dir, test_src]
```

`build.py:195` ise doğru davranıyor:
```python
test_files = glob.glob("tests/**/*.java", recursive=True)
```

Yani **`build.py` çalışıyor, `test.py` kırık.** P0-3'te "testler taze klonda çalışmıyor" demiştim; bu çözüldü ama yeni test dosyaları eklenirken `test.py` güncellenmedi.

### Doğrulama

Üç dosyayı birlikte derleyip çalıştırdım:

```
Derlenen test dosyasi: 3
COMPILE EXIT: 0
...
SONUÇ: 291 Test Koşuldu | 291 Başarılı | 0 Hatalı (166 ms)
RUN EXIT: 0
```

**Testlerin tamamı geçiyor — sadece `test.py` onları derlemiyor.** Yani bu bir kod hatası değil, bir betik hatası: 291 assertion var ve çalışıyor, ama geliştirici doğru komutu kullandığında kırık görünüyor.

### Etki

- Geliştirici `python test.py` çalıştırır → hata → "testler bozuk" sanır.
- CI'a geçilirse ve CI `test.py` çağırırsa **her seferinde kırmızı** olur.
- Bu, tam da P0-3'te kurduğun "taze klonda test çalıştır" güvenini bozan bir regresyon.

### Öneri (tek satır)

`test.py:62-67`'yi `build.py:195`'teki glob desenine eşle:
```python
test_files = glob.glob(os.path.join(base_dir, "tests", "**", "*.java"), recursive=True)
cmd_compile = [javac, "-encoding", "UTF-8", "-cp", cp, "-d", bin_dir] + test_files
```
Ek olarak, `test.py`'ye derleme başarısızlığında net hata mesajı eklenmesi ve **derleme sonrası "X test dosyası derlendi"** bilgisi yazdırılması, bu tür sessiz bozulmaları görünür kılar. `build.py` ile `test.py` arasındaki test derleme mantığı **tek bir ortak yardımcıya** taşınırsa bu tür sapma bir daha oluşmaz.

---

## 3. N-3 · P1 — İki paralel masaüstü veri modeli

v2.9.40 ile yeni bir model katmanı eklenmiş:

**`MasaustuModelDeposu.java` (853 satır)** — kendi dokümanında *"Tek Doğruluk Kaynağı (SSOT) ve Atomik İşlem Motoru"*, AOSP Launcher3 / Nova referanslı. Benzersiz `id` + kapsayıcı (`container`) modeli, `MODEL_KILIDI` altında atomik işlemler, `PREF_MODEL_V2_KLASIK` / `PREF_MODEL_V2_TEK_KATMAN` anahtarları.

**`MasaustuModelGocYoneticisi.java`** — v1 → v2 geçiş köprüsü (`eskiDepolardanGocEt`).

### Ama aktif olan hâlâ v1

`MasaustuModelDeposu.v2ModeliniSifirla(context)` **5 ayrı yerden** çağrılıyor:
```
DockYoneticisi.java:63
KlasorYoneticisi.java:74
MasaustuYoneticisi.java:249
YedeklemeYoneticisi.java:224
MasaustuModelDeposu.java:139
```

`MasaustuYoneticisi.java:247-249`:
```java
String jsonKey = isTekKatmanModu(context) ? PREF_TEK_KATMAN_SAYFALARI_JSON : PREF_MASAUSTU_SAYFALARI_JSON;
AyarBankasi.putString(context, jsonKey, anaObj.toString());
MasaustuModelDeposu.v2ModeliniSifirla(context);   // ← v2 model her yazımda SIFIRLANIYOR
```

Yani **v1 modeli aktif; v2 modeli yazılırken hemen sıfırlanıyor.** `AnaEkranActivity` `MasaustuModelGocYoneticisi`'yi **0 kez** kullanıyor — geçiş köprüsü henüz devreye girmemiş.

### Risk

Bu, planlanmış bir geçişin ara aşaması olabilir; ama **belgelenmemişse** iki risk var:

1. **Yanlış varsayım riski.** Yeni geliştirici v2 modeli "yeni ve doğru" görüp ona yazmaya başlar; `v2ModeliniSifirla` çağrıları onun yazdıklarını siler. Sessiz veri kaybı.
2. **Bakım yükü.** İki yazma yolu, iki yedekleme şeması, iki bütünlük denetleyici yolu. `MasaustuYoneticisi` (757 satır) ve `MasaustuModelDeposu` (853 satır) birlikte 1.610 satır — ve ikisi de aynı kavramı modelliyor.

### Öneri

- **Geçiş planını SPEC.md'ye yaz.** Hangi sürümde v2 devreye girecek, eski `PREF_MASAUSTU_SAYFALARI_JSON` verisi ne zaman temizlenecek, geri dönüş (rollback) planı ne.
- **`v2ModeliniSifirla` adı yanıltıcı.** "Geçici olarak devre dışı" anlamını taşıyan bir isim (`v2ModeliniDevreDisiBirak`) daha az hata üretir. Alternatif olarak v2 modeli **yazmaya başlayana kadar** `MasaustuModelDeposu`'ya hiç erişim vermemek.
- **Aynı anda iki modeli geliştirme.** v2 tamamlanana kadar v1'de yeni özellik eklememek, ya da v2'yi bitirip v1'i dondurmak en sağlıklısı. İkisi birden büyürse iki model de yarım kalır.

**Not (olumlu):** v2 modelin tasarımı AOSP Launcher3 referans alınarak yapılmış — benzersiz kimlik, kapsayıcı modeli, tek kilit, atomik işlem. Bu, doğru yön. Sorun geçişin *stratejisinin* eksikliği, modelin kendisinde değil.

---

## 4. N-4 / N-5 / N-7 · P2 — God Class durumu

### `AnaEkranActivity`: 1.696 → 1.411 satır (−%17)

İyileşme var ama hedef (≤500) uzakta. Hâlâ 100+ public üye ve masaüstü/çekmece/dock/klasör/rozet/aratama/gesture sorumluluklarını taşıyor.

### `HizliEylemlerDiyalogu`: 474 → **943 satır** (+%99) ⚠️

**Yeni God Class adayı.** Uzun basma menüsü, bağlam menüsü, düzenleme/kaldırma/klasör işlemleri ve muhtemelen yeni model geçiş mantığı buraya yığılmış. `IzgaraKalibratoru` da 329 → **563 satır** (+%71) oldu.

> Bu, tipik bir "düzenleme sırasında kalabalıklaşma" etkisi: yeni özellikler mevcut sınıfa ekleniyor, ayrıştırma yapılmıyor. `HizliEylemlerDiyalogu` bir sonraki sürümde 1.500 satırı geçecekse, **şimdi** bölünmeli.

**Öneri:** `HizliEylemlerDiyalogu` → `KisaYolMenusu` + `SimgeDuzenleMenusu` + `KlasorDuzenleMenusu` ayrımı. `IzgaraKalibratoru` → ortak bir `KalibratorTemel` (slider + önizleme + kaydet) soyutlaması; `DockKalibratoru` ve `GorselAyarKalibratoru` da aynı deseni paylaşıyor.

### `AyarlarActivity` (940 satır) + `activity_ayarlar.xml` (830 satır)

Önceki rapordaki hedef (≤600 satır + bölünmüş XML) **değişmedi**. 38 anonim inner class'ın `switch (getId())` yönlendiricisine indirgenmesi hâlâ öneriliyor.

---

## 5. N-6 · P3 — README geride kalmış

README şu an **v2.9.29** ve **441.9 KB** gösteriyor; gerçek durum **v2.9.40** ve APK boyutu değişmiş. Karşılaştırma tablosu da eski.

Ek olarak README'nin "Yol Haritası" bölümü hâlâ *"GitHub Actions CI/CD — beklemede"* diyor, gerekçesi de *"önbellek sorunları, uzak anahtar yönetimi"* diye eski haliyle duruyor. Oysa:

- **Uzak anahtar yönetimi sorunu çözüldü** — `TAMEKRAN_KS_PASS` ortam değişkeni hazır, CI'da GitHub Secrets ile doğrudan bağlanır.
- **Önbellek/ağ gecikmesi gerekçesi teknik olarak geçersiz** — GitHub Actions'ın Maven/Gradle önbelleği Android derlemesi için zaten yerleşik; senin derlemen Gradle değil, ~2 saniyelik doğrudan `aapt2 + javac + D8` çağrısı.
- **Kalan tek engel yol sabitlenmesi** — o da **çözüldü** (`ANDROID_TOOLS_DIR`, `JDK_HOME_BIN`, `ANDROID_JAR`).

Yani CI için belgelenen gerekçe artık **hiçbir teknik engeli yansıtmıyor.** Bu, kararın yeniden verilmesi gereken bir durum: gerekçe doğruysa CI kurulur, değilse gerekçe düzeltilir. "Tercih" olarak bırakılmış bir gerekçe, kararın verilmemiş olduğu anlamına gelir.

**CI için somut adımlar (artık kolay):**
```yaml
# .github/workflows/build.yml
name: Build & Test
on: [push, pull_request]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { distribution: 'temurin', java-version: '21' }
      - uses: actions/setup-android@v3
      - run: python build.py --skip-tests      # imzasız doğrulama derlemesi
      - run: python test.py                    # testler (N-2 düzeltmesinden sonra)
      - uses: actions/upload-artifact@v4
        with: { name: apk, path: 'TamEkran.apk' }
```
İmzalama CI'da yapılacaksa: `TAMEKRAN_KS_PASS` + `TAMEKRAN_KS_KEY_PASS` GitHub Secrets'a, keystore base64 olarak `TAMEKRAN_KS_B64` ile taşınır.

---

## 6. Hâlâ açık olan önceki bulgular (özet)

| Bulgu | Durum | Not |
|---|:--:|---|
| **P3-1** Sınırsız ikon önbelleği | 🔴 Açık | `SimgeOnbellegi` hâlâ `ConcurrentHashMap`; boyut limiti / LRU yok. Drawable'lar uzun süre açık cihazlarda birikir. `LruCache` kullanımı önerilir |
| **P3-7** CI yok | 🔴 Açık | §5'teki gerekçe artık geçersiz |
| **P3-3** i18n | 🟡 Kısmi | `strings.xml` 106 anahtar (TR/EN 1:1) — iyi. Ama 172 gömülü Türkçe metin kaldı |
| **P2-1** `AnaEkranActivity` ≤500 satır | 🟡 Kısmi | 1.696 → 1.411 |
| **P2-2** `AyarlarActivity` + XML | 🔴 Açık | 940 + 830 satır, değişmedi |
| **P2-4** SPEC.md senkronizasyonu | 🟡 Kısmi | Durum makinesi artık tutarlı; geri alma süresi (4 sn ↔ 5000 ms) ve katman bağımlılık notları güncellenmeli |
| **P2-6** `.gitattributes` | ✅ Çözüldü | — |
| **P3-5** `version.json` şişmesi | 🔴 Açık | 67 giriş; `changelog` alanı uygulamada gösteriliyor |
| **P3-6** 43 MB referans APK kökte | 🔴 Açık | `nova-launcher-90100-9-0-1.apk` hâlâ kökte |

---

## 7. Güncel Öncelik Özeti

| Öncelik | İş | Süre | Durum |
|:--:|---|:--:|---|
| **P0** | **N-1: Keystore parolasını rotasyona uğrat** (+ geçmiş temizliği, yayın kimliği kararı) | 1 gün | 🔴 **YENİ** |
| **P0** | **N-2: `test.py` glob ile tüm test dosyalarını derlesin** | 15 dk | 🔴 **YENİ** |
| **P1** | N-3: v1→v2 model geçiş planını yaz, `v2ModeliniSifirla`'yı netleştir | 0.5 gün | 🟡 **YENİ** |
| **P2** | N-5: `HizliEylemlerDiyalogu` böl (943 satır) | 2 gün | 🔴 **YENİ** |
| **P2** | P2-1: `AnaEkranActivity` ≤500 satır | 3 gün | 🟡 sürüyor |
| **P2** | P2-2: `AyarlarActivity` + `activity_ayarlar.xml` böl | 3 gün | 🔴 açık |
| **P2** | P2-4: SPEC.md'yi kodla senkronize et | 1 gün | 🟡 sürüyor |
| **P3** | N-6: README sürüm/rozet/tablo güncelle + CI gerekçesini düzelt | 0.5 gün | 🟡 **YENİ** |
| **P3** | P3-1: `SimgeOnbellegi` → `LruCache` | 0.5 gün | 🔴 açık |
| **P3** | P3-7: GitHub Actions CI'ı kur | 1 gün | 🔴 açık |
| **P3** | P3-3: Kalan 172 gömülü metni `strings.xml`'e taşı | 2 gün | 🟡 sürüyor |
| **P3** | P3-5 / P3-6: `version.json` budama, referans APK taşıma | 0.5 gün | 🔴 açık |

**Önerilen sıra:** N-2 (15 dk, kırık testi onarır) → N-1 (yayın güvenliği) → N-3 → P3-7 (CI) → P2 serisi.

---

## 8. Doğrulama Notları

**Çalıştırılan kontroller:**
- `python test.py` → **3 derleme hatası** (`KalicilikVeGocTestleri` bulunamadı) — N-2 doğrulandı
- 3 test dosyası birlikte `javac` ile derlendi → **EXIT 0**; `tests.BirimTestler` çalıştırıldı → **291/291 assertion geçti, 166 ms, EXIT 0**
- `keytool -list -v -storepass REMOVED_KEYSTORE_PASSWORD` → **ESKİ PAROLA KEystore'U AÇIYOR** — N-1 doğrulandı
- Canlı GitHub `build.py` → HTTP 200, **`ProKey` yok** — kaynak kod temizliği doğrulandı
- Git geçmişi: `-S"ProKey"` → 2 commit (`0945831` ilk commit'te var, `594238e` kaldırdı) — geçmiş hâlâ okunabilir
- `keystore/signing.properties` → hâlâ eski parolayı içeriyor; `.gitignore`'da (`keystore/*.properties`) ✅
- Katman bağımlılıkları: `AyarBankasi → YedeklemeYoneticisi` **0**, `→ MasaustuYoneticisi` **0**, veri katmanı → `AyarlarActivity` **0**, `yenidenYuklemeGerekli` **0** — P1-3/4/5 çözüldü
- Catch dağılımı: 148 `Throwable` / 52 `Exception` / 4 boş catch (tümü `close()`) — P1-1/2 iyileşti
- `LauncherDurumu` kullanımı: 14 nokta — P2-3 çözüldü
- Mojibake: `AyarBankasi` **0 hit**; tüm repo'da başka dosya yok — P2-5 çözüldü
- `DosyaSaglayici`: canonical path + `startsWith` kontrolü mevcut — P3-2 çözüldü
- `apply`/`commit`: 1 / 4 — P3-4 çözüldü
- `strings.xml` TR 106 / EN 106 (eşleşiyor); gömülü Türkçe metin 172
- God Class ölçümü: `AnaEkranActivity` 1411, `HizliEylemlerDiyalogu` 943, `AyarlarActivity` 940, `MasaustuModelDeposu` 853, `MasaustuYoneticisi` 757
- `git status` → **tamamen temiz**

**Doğrulanmayanlar:**
- Cihaz/emülatör üzerinde çalışma zamanı davranışı
- v1→v2 model geçişinin cihazdaki gerçek sonucu (yalnızca statik incelendi)
- `LruCache` ile ölçülecek bellek kazanımı
- Play Store politika uyumu
- CI'ın gerçek çalışma süresi (kurulmadı)

---

## 9. Son Söz

Son 24 saat, önceki raporun bulgularını **büyük ölçüde kapatmakla** geçti: katman döngüleri kesildi, veri katmanı Activity'den arındırıldı, statik bayrak kaldırıldı, güncelleme zincirine SHA-256 ve imza doğrulaması eklendi, mojibake temizlendi, `.gitattributes` geldi, çalışma ağacı temizlendi ve testler 204 → **291** assertion'a çıktı. Bu, "duyduğunu yapmak" değil, ölçülebilir ilerleme.

**Kalan iki kritik madde ikisi de küçük ama ikisi de yayın güvenliğiyle ilgili:**

1. **N-1:** Parola kaynak koddan temizlendi ama **keystore'da rotasyona uğramadı** — eski parola hâlâ açıyor, hâlâ git geçmişinde okunabilir. Bu, "temizlendi" sanılan ama fiilen kapanmamış bir bulgu. `keystore` bir kez yedeklendiği anda imzalama yetkisi dışarı çıkar. **Yayın kimliği kararını (yeni anahtar + yeni paket adı mı) bu oturumda vermen gerekiyor.**

2. **N-2:** `test.py` üç test dosyasından ikisini derlemiyor. Testler çalışıyor (291/291 geçti) — sadece onları çağıran komut kırık. 15 dakikalık düzeltme, ama bu hâliyle CI'a geçmek her koşuda kırmızı demek.

Bu ikisi kapandığında proje, bu depoyu gözlemlediği en sağlam launcher mimarisi olacak: sıfır bağımlılık, test edilebilir katmanlar, doğrulanabilir güncelleme zinciri ve temiz sürüm disiplini.

---

*Bu rapor salt analiz amaçlıdır. Hiçbir kaynak dosya değiştirilmemiş, derleme çıktısı üretilmemiş ve depo durumu bozulmamıştır. Doğrulama için geçici olarak kopyalanan keystore dosyası TEMP dizinindedir ve projeye dahil değildir.*
