# Vezir Launcher — Yayın Olgunlaştırma (Faz A–D) ve Çoklu Dil (11 Dil)

- **Tarih:** 2026-12-17
- **Dal:** `feat/vezir-yayin-olgunlastirma` -> `main`
- **Durum:** Tamamlandı

## 1. Amaç ve Kapsam
`com.vezir.launcher` paketinin Play Store yayını öncesinde kalan son uyumluluk, DRY, katman DAG, SDK hizalama, iç adlandırma ve 11 dil desteği gereksinimlerini tamamlamak:
- **1b:** Mevcut sürüm serisinden devam (`1.0.27 / versionCode 28`).
- **2b:** Dahili `TamEkran` sınıf/stil/pref/yedek dosya adlarını `Vezir` olarak temizle (tam ekran özelliği adları korunur).
- **3b:** Gizlilik politikasını `https://devezir.github.io/Vezir-Launcher/privacy.html` (GitHub Pages `/docs`) olarak yayınla.
- **Faz A–D:** Widget configure paket hatası, eksik Activity dil desteği, `KilitErisilebilirlikServisi` thread güvenliği, manifest izin daraltma, merkezi `getPackageInfo` & `GuvenliNiyetYardimcisi`, ters DAG kenarlarının temizliği, `compileSdk=36`, büyük sınıf bölünmeleri ve 9 eksik dilin çevrilip aktifleştirilmesi (`tr, en, ar, de, es, fr, hi, ja, pt, ru, zh-CN`).

## 2. Mimari / Tasarım Kararları
- `SPEC.md` ve `AGENTS.md` kurallarına tam uyum: saf Java 8, sıfır harici kütüphane, API 8–36+ uyumu, kör `catch` yasağı.
- Katman DAG kuralı (`test.py` Guard #16/#20/#21): `model/` -> yalnızca `model/`; `yardimci/` -> `model/`; `depo/` -> `model/`, `yardimci/`; `sistem/` -> `model/`, `yardimci/`, `depo/`. Geri yöndeki kenarlar callback/arayüz veya `arayuz/` katmanına taşıma ile kırıldı (`EkranKilitleyiciDiyalogu.java`, `UygulamaKilidiDiyalogu.kopruyiKaydet`, `KlasorSimgeUretici.kopruyiKaydet`, `PinKisayolYardimcisi.kopruyiKaydet`).
- `ACTION_ACCESSIBILITY_SETTINGS` çağrısı yalnızca `EkranKilitleyiciDiyalogu.erisilebilirlikOnayDiyaloguGoster` onay kapısı arkasında tutuldu.

## 3. Adımlar ve Test Planı
- [x] `tests/` altında `DilYoneticisi` 11 dil + `zh-CN` / RTL birim testleri ve `test.py` statik guard genişletmesi (`depo->sistem`, `sistem->arayuz`, `com.tamekran` yasağı — 21/21 guard).
- [x] Faz A: Widget configure XML, 2 Activity `attachBaseContext`, `KilitErisilebilirlikServisi`, manifest izinleri, `docs/privacy.html` + `docs/index.html`, `build.py` `newline="\n"`.
- [x] Faz B: `UyumYardimcisi.paketBilgisiAl`, widget yayını daraltma, `GuvenliNiyetYardimcisi` geçişi, ters DAG kenarlarını temizleme.
- [x] Faz C: `TamEkran` -> `Vezir` dahili yeniden adlandırma, `tools_common.py` `android-36.jar`, `releases/` temizliği.
- [x] Faz D: `AnaEkranActivity` & `MasaustuModelDeposu` bölme (`AnaEkranCanliOnizlemeYardimcisi.java`, `MasaustuMutasyonYardimcisi.java`), 9 dili çevirip aktifleştirme ve `docs/i18n-wip/` temizliği.
- [x] `python test.py` (21/21 guard + 423/423 test) + `python build.py --bump patch` + `main`'e birleştirme ve GitHub push.
