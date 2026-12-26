# Dil Değiştirme Düzeltmesi, 4 Sekmeli Canlı Düzen Stüdyosu ve Yarı-Dinamik Sayfa Yöneticisi
- **Tarih:** 2026-12-26
- **Dal:** `feat/dil-sayfa-studyo-olgunlastirma`
- **Durum:** Tamamlandı

## 1. Amaç ve Kapsam
- Play Store AAB kurulumlarında ve Android 13–17 cihazlarda uygulama içi dil değiştirme sorununu kökünden çözmek (`bundle_config.json`, `LocaleList`, `LocaleManager`).
- `GuvenliAlanKalibratoru` aracını **Canlı Düzen Stüdyosu (`IzgaraKalibratoru`)** içine 4. sekme (`MOD_GUVENLI_ALAN`) olarak birleştirip ayrı düğmeleri kaldırmak ve eski dosyaları `silinmis_kodlar/` altına arşivlemek.
- Ana ekran sayfa yönetimini yarı-dinamik yapıya taşımak (varsayılan 1 sayfa, sürüklerken sağ kenardan geçici `+` sayfası, max 9 sayfa) ve koyu temalı `SayfaYonetimDiyalogu` eklemek.
- 11 dilde tam senkronizasyon, JVM birim testleri ve `v1.0.1 (vc2)` derleme/doğrulama.

## 2. Mimari / Tasarım Kararları
- `SPEC.md` ve `AGENTS.md` kurallarına tam uyum: saf Java 8, sıfır dış kütüphane, API 8–36+ `@TargetApi` izolasyonu, `AkisSatiriLayout` + `ArayuzYardimcisi.dugmeOlustur(...)`, sabit yükseklik yasağı, kör `catch` yasağı.
- Play Store AAB için `bundle_config.json` ile `LANGUAGE` split kapatılarak 11 dil base APK içine dahil edilir.
- Sayfa silmede (Seçenek 2a) boş olmayan sayfanın öğeleri onay sonrası kalan sayfalardaki boş hücrelere güvenle taşınır (sıfır veri kaybı).

## 3. Adımlar ve Test Planı
- [x] `bundle_config.json`, `.gitignore`, `build.py` güncellemesi
- [x] `DilYoneticisi` (`Api24Yardimcisi` / `Api33Yardimcisi`) ve `AyarlarOzelDiyaloglar` güncellemesi
- [x] `styles.xml`, `diyalog_izgara_kalibrasyonu.xml`, `IzgaraKalibratoru`, `KalibrasyonIntentYoneticisi` ve arşivleme (`silinmis_kodlar/`)
- [x] `AyarBankasi`, `MasaustuModelDeposu`, `MasaustuMutasyonYardimcisi`, `YedeklemeYoneticisi` yarı-dinamik sayfa mantığı
- [x] `MasaustuGorunumKontrolcusu`, `SuruklemeKontrolcusu`, `AnaEkranActivity` sağ kenar geçici sayfa desteği
- [x] `SayfaYonetimDiyalogu`, `MasaustuMenuYardimcisi`, `activity_ayarlar.xml`, `AyarBolumBaglayici`, `AyarDurumGuncelleyici`
- [x] 11 dil `res/values*/strings.xml` senkronizasyonu ve ölü string temizliği
- [x] `tests/` birim testleri
- [x] `python test.py` + `python build.py --bump patch` + AAB config doğrulaması
- [x] `main` dalına `--no-ff` birleştirme ve `origin main` push
