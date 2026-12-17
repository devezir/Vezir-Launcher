# Simge Bounds/Önbellek Düzeltmesi, onTrimMemory ve Uygulama İçi Kısayollar
- **Tarih:** 2026-12-13
- **Dal:** `feat/simge-bellek-ve-kisayollar`
- **Durum:** Onaylandı (`1a + 2a + 3`)

## 1. Amaç ve Kapsam
1. Paylaşılan `Drawable` üzerinde `setBounds(...)` geri yüklenmediği için tekil simgelerin geçici olarak ~18dp küçülmesini ve çift normalizasyonu (`NormalizeEdilmisDrawable` + `AdaptiveIconDrawable` koruması) gidermek; uygulama güncellendiğinde `SimgeNormalizasyonYoneticisi` önbelleğini temizlemek.
2. `AnaEkranActivity` içine `onTrimMemory` / `onLowMemory` ekleyerek RAM baskısında simge önbelleklerini boşaltmak.
3. API 25+ `LauncherApps.getShortcuts` / `startShortcut` tabanlı uygulama içi kısayolları ekleyip, uzun basma menüsü özelleştirmesinde (`"uygulama_kisayollari"`) Ana Sayfa ve Çekmece için ayrı ayrı aç/kapa kontrolü sunmak.

## 2. Adımlar ve Test Planı
- [ ] `KlasorSimgeUretici.java`, `SimgeNormalizasyonYoneticisi.java`, `SimgeOnbellegi.java`, `PaketDegisimAlicisi.java`
- [ ] `AnaEkranActivity.java` `onTrimMemory` / `onLowMemory`
- [ ] `UygulamaKisayolYoneticisi.java`, `HizliEylemlerDiyalogu.java`, `res/values/strings.xml`, `res/values-en/strings.xml`
- [ ] `tests/KalicilikVeGocTestleri.java` birim testleri
- [ ] `python build.py` + `python test.py` doğrulaması ve `main`'e birleştirme
