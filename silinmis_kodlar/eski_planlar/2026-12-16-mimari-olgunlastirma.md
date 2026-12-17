# Mimari Olgunlaştırma ve DRY İyileştirmesi Planı

- **Tarih:** 2026-12-16
- **Dal:** `feat/mimari-olgunlastirma`
- **Kapsam:** Seçenek 1 + 2 + 3 + 4 + 5 ("Hepsini yap")

## Hedefler
1. **Tasarım Tokenları ve Bellek Güvenliği:**
   - `UyumYardimcisi.java` içine `renkAl(Context, int)` ve `drawableAl(Context, int)` eklenmesi; projedeki eski `getResources().getColor(...)` ve `getResources().getDrawable(...)` çağrılarının merkezileştirilmesi.
   - `HizliEylemlerDiyalogu.aktifPopup` alanının güçlü statik referans yerine `WeakReference<PopupWindow>` ile yönetilerek sızıntı riskinin giderilmesi.
2. **Canlı V1 UI Yazıcılarının Kapatılması (V2 Tek Yazıcı):**
   - `HizliEylemlerDiyalogu` (dock sabitleme / kaldırma, klasör silme) ve `KlasorPenceresi` (klasör silip masaüstüne dökme) mutasyonlarının doğrudan V1 yerine `MasaustuModelDeposu` üzerinden yürütülmesi.
3. **Büyük Sınıfların Bölünmesi:**
   - `AyarlarActivity` içindeki bağımsız özel ayar diyaloglarının `AyarlarOzelDiyaloglar.java` sınıfına ayrılması.
   - `AnaEkranActivity` içindeki sürükleme hedefi / klasör kategorisi yardımcılarının `AnaEkranSuruklemeYardimcisi.java` sınıfına ayrılması.
4. **Çoklu Dil (i18n) Çıkarımı:**
   - Öncelikli kullanıcı arayüzü sınıflarındaki sabit Türkçe metinlerin `res/values/strings.xml` ve `res/values-en/strings.xml` dosyalarına taşınması (`test.py` TR/EN eşitlik ve yer tutucu kurallarına tam uyumla).
5. **Hata Yakalama Daraltması ve Test Modülerizasyonu:**
   - JSON/IO/Prefs yardımcılarındaki gereksiz `catch (Throwable)` bloklarının `catch (Exception)` olarak daraltılması.
   - `tests/BirimTestler.java` içindeki çekirdek algoritma ve birleşik model testlerinin `tests/CekirdekAlgoritmaTestleri.java` ve `tests/BirlesikModelTestleri.java` dosyalarına bölünmesi; `UyumYardimcisi` ve `HizliEylemlerDiyalogu.aktifPopupAcikMi()` birim testlerinin eklenmesi.

## Doğrulama Kriterleri
- `python build.py` -> 0 hata (`-Xlint:all,-serial,-deprecation,-options -Werror`).
- `python test.py` -> 7/7 statik mimari guard + tüm birim testleri (`353+`) 0 hata.
- Başarılı doğrulama sonrası `feat/mimari-olgunlastirma` dalının `main` ile birleştirilmesi.
