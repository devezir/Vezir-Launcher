# DRY Temizliği, Koyu Diyalog Standardı, Tek Yazıcı V2, Ortak Havuz ve i18n

- **Tarih:** 2026-12-16
- **Dal:** `feat/dry-ve-endustri-standardi`

## Kapsam (5 Paket)
1. **Ölü Kod & Uyum Yardımcıları:** `HizliEylemlerDiyalogu.goster(...)` ve `HizliAraclarYoneticisi.aracSecimDiyaloguGoster(...)` kaldırılır; `UyumYardimcisi.arkaplanUygula(...)` / `yuvarlakArkaplanOlustur(...)` ile API 16 altı/üstü arka plan tekrarı tek noktaya iner.
2. **Koyu Diyalog Standardı + Guard #7:** `AyarDiyalogYardimcisi` koyu tema buton barlı diyalog kurucularına geçirilir; tüm `setPositiveButton`/`setNegativeButton`/`setNeutralButton` çağrıları temizlenir ve `test.py` içine statik guard eklenir.
3. **Tek Yazıcı V2 Kapanışı:** `HizliAraclarYoneticisi.araciMasaustuneEkle`, `HizliEylemlerDiyalogu.klasorAdDegistirIsle` ve `MasaustuGorunumKontrolcusu` ilk kurulum yazımları `MasaustuModelDeposu` V2 tek yazıcısına taşınır.
4. **SRP & Ortak Thread Havuzu:** `ArkaPlanHavuzu` (`ExecutorService`) 5 ham `new Thread(...)` çağrısının yerini alır; `WidgetSeciciDiyalogu` `WidgetYoneticisi` dışına çıkarılır.
5. **Uluslararasılaştırma (i18n):** Kullanıcıya görünen sabit Türkçe metinler `res/values/strings.xml` + `res/values-en/strings.xml` kaynaklarına taşınır.
