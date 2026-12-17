# DRY ve Endüstri Standardı İyileştirmeleri — Tur 2 (Faz A–E)
- **Tarih:** 2026-12-17
- **Dal:** `feat/endustri-standardi-tur-2`
- **Durum:** Tamamlandı

## 1. Amaç ve Kapsam
v1.0.24 üzerine Android 15/16 (`targetSdk=36`) zorunlu Edge-to-Edge (`WindowInsets`) desteğini getirmek, Java katmanındaki son sabit Türkçe metinleri temizlemek, 15 sınıfta `AyarBankasi.baglamGecerliMi` kalıbını tekilleştirmek, PIN KDF `v3` güçlendirmesini uygulamak, son 4 V1 masaüstü yazıcısını V2 `MasaustuModelDeposu`na taşımak, paketler arası gerçek tek yönlü bağımlılık grafiği (DAG) kurmak ve Work Profile + `WallpaperColors` + D-Pad odağı eklemek.

## 2. Mimari / Tasarım Kararları
- `SPEC.md` ve `AGENTS.md` uyumu: Saf Java 8, sıfır harici kütüphane, API 8–36+, `javac -Werror` sıfır uyarı.
- **Faz A:** `ArayuzYardimcisi.sistemCubuguBosluguUygula(View)` (API 20–36), Java UI sabit Türkçe metinleri -> `strings.xml` + `values-en/strings.xml`, `TemaYoneticisi` `0xFF...` sabitleri, `test.py` Guard #15.
- **Faz B:** 15 sınıfta `AyarBankasi.baglamGecerliMi(context)` birleştirmesi, `UygulamaKilidiYoneticisi` 10.000 turlu `v3` PIN KDF + otomatik `v2->v3` geçişi, `SahteBaglam` kalıcılık testleri.
- **Faz C:** `tekKatmanSenkronizeEt`, `tumUygulamalariMasaustuneSerp`, `izgaraSinirlariniUyarla` ve `masaustuneOgeEkle` V2'ye geçişi + Guard #10 genişletmesi.
- **Faz D:** `model` katmanı saflaştırması (`BilesenCozumleyici`), `ArayuzTemelYardimcisi` + `UygulamaKilidiDiyalogu` ile `yardimci`/`depo` -> `arayuz` ters bağımlılığının koparılması, `MasaustuKlasorDeposu` ayrımı + Guard #16.
- **Faz E:** API 21+ Work Profile (`UserHandle`sız Dalvik-güvenli `Object kullaniciProfili`), API 27+ `WallpaperColors` açık/koyu durum çubuğu kontrastı, `odak_secici.xml` ve D-Pad/klavye gezintisi.

## 3. Adımlar ve Test Planı
- [x] Faz A: Edge-to-Edge + Java i18n + `TemaYoneticisi` + Guard #15 (`test.py` + `build.py`)
- [x] Faz B: 15 sınıf `baglamGecerliMi` + PIN `v3` KDF + kalıcılık testleri (`test.py` + `build.py`)
- [x] Faz C: Son 4 V1 yazıcı -> V2 + Guard #10 genişletmesi (`test.py` + `build.py`)
- [x] Faz D: DAG katman temizliği + `MasaustuKlasorDeposu` + Guard #16 (`test.py` + `build.py`)
- [x] Faz E: Work Profile + `WallpaperColors` + D-Pad/klavye (`test.py` + `build.py`)
- [x] Final doğrulama ve `main` dalına `--no-ff` birleştirme
