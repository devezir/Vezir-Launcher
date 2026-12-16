# Mimari Olgunlaştırma 2 ve Tam DRY / i18n Kapanışı Planı

- **Tarih:** 2026-12-16
- **Dal:** `feat/mimari-olgunlastirma-2`
- **Kapsam:** Seçenek 5 (1 + 2 + 3 + 4 — Mimari Kapanış, DRY Merkezileştirme, Tam i18n, Renk Tokenları & Modülerleşme)

## İş Paketleri
1. **Mimari Kapanış, Bellek Güvenliği ve 3 Yeni Statik Guard (`test.py` -> 10/10):**
   - `PaketDegisimAlicisi.paketiSistemeEkle` içindeki son V1 yazıcıların `MasaustuModelDeposu.masaustuneOgeEkle(...)` V2 tek yazıcısına alınması.
   - `PaketDegisimAlicisi`, `BildirimDinleyiciServisi` ve `KlasorPenceresi` statik referanslarının `WeakReference` ile sızıntıya karşı korunması.
   - `test.py` içine 3 yeni statik guard eklenmesi (`getColor/getDrawable` sadece `UyumYardimcisi`, `new Thread` sadece `ArkaPlanHavuzu`, V1 masaüstü yazıcıları engeli).
2. **DRY Merkezileştirme:**
   - `MetinYardimcisi.java` ile 14 `new Locale("tr", "TR")` çağrısı ve `turkceKucult(...)` tekrarlarının tek merkezde toplanması.
   - `DockArkaPlanYoneticisi.java` içindeki 3 `new GradientDrawable()` bloklarının `UyumYardimcisi.yuvarlakArkaplanOlustur(...)` kullanımına taşınması.
   - `AyarDiyalogYardimcisi.koyuPencereOlustur(...)` ile 5 özel diyalogdaki `AlertDialog.Builder` tekrarının giderilmesi.
3. **Tam i18n Kapanışı:**
   - `AyarlarActivity`, `HizliEylemlerDiyalogu`, `SistemAraclariYardimcisi` ve `KullanimRaporuDiyalogu` metinlerinin TR/EN `strings.xml` kaynaklarına taşınması.
4. **Renk Tokenları, `AyarDurumGuncelleyici` Çıkarımı ve Test Modülerizasyonu:**
   - `res/values/colors.xml` anlamsal renk tokenlarının eklenmesi ve UI sınıflarında kullanılması.
   - `AyarDurumGuncelleyici.java` çıkarılarak `AyarlarActivity.java` boyutunun 950 satır altına indirilmesi.
   - `tests/BirimTestler.java` içinden `tests/YedeklemeVeYardimciTestleri.java` çıkarılması; `MetinYardimcisi`, `PaketDegisimAlicisi`, `KlasorPenceresi`, `BildirimDinleyiciServisi` için birim testleri eklenmesi.

## Doğrulama Kriterleri
- `python build.py` -> 0 hata
- `python test.py` -> 10/10 statik mimari guard + tüm birim testleri (360+) 0 hata
- Başarılı doğrulama sonrası `main` dalına `--no-ff` birleştirme
