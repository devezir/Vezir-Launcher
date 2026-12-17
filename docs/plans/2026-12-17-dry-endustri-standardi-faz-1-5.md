# DRY ve Endüstri Standardı İyileştirmeleri (Faz 1–5)
- **Tarih:** 2026-12-17
- **Dal:** `feat/dry-endustri-standardi-faz-1-5`
- **Durum:** Tamamlandı

## 1. Amaç ve Kapsam
Tam Ekran Başlatıcısı'nda kalan DRY tekrarlarını, XML/Java çoklu dil (i18n) sızıntılarını, sabit `32dp` yükseklik ve sabit `#hex` renk kalıntılarını, V1/V2 klasör yazıcı split-brain yapısını, statik yaşam döngüsü alanlarını, erişilebilirlik/RTL/test kapsamı eksiklerini gidermek ve sınıfları mantıksal alt paketlere ayırarak hafif CI test akışını etkinleştirmek.

## 2. Mimari / Tasarım Kararları
- `SPEC.md` ve `AGENTS.md` uyumu: Saf Java 8, sıfır harici kütüphane, API 8–36+, `javac -Werror` sıfır uyarı.
- **Faz 1:** XML/Manifest/Java sabit Türkçe metinlerin `strings.xml` + `values-en/strings.xml` içine taşınması; kalibratör `32dp` butonlarının esnek yüksekliğe çekilmesi; `colors.xml` birleştirmesi; 37 ölü string ve 2 ölü rengin temizlenmesi; `android:allowBackup="false"` ve `test.py` içinde 14 statik guard.
- **Faz 2:** Kalibratör XML DRY stilleri + `<include>`, `AyarDiyalogYardimcisi` satır/alt-bar DRY, `BasitMetinDinleyici` (`TextWatcher` DRY) ve `AyarBolumBaglayici` ile `AyarlarActivity.bilesenleriAyarla()` SRP bölünmesi.
- **Faz 3:** `KlasorYoneticisi` ve `HizliEylemlerDiyalogu` üzerindeki V1 masaüstü yazıcı kalıntılarının V2 `MasaustuModelDeposu`na geçirilmesi; `MasaustuYoneticisi`'nin salt-okunur V1 göç ve saf ayarlara daraltılması; statik `Handler`/`Runnable` ve `DinamikSimgeYoneticisi` önbelleğinin yaşam döngüsü güvenliğine çekilmesi.
- **Faz 4:** Dinamik görünümler için `setContentDescription`, `AyarlarActivity` akordeon durum koruması (`onSaveInstanceState`), API 8–16 uyumlu `android:supportsRtl="true"` + `Start/End` XML çiftleri ve `tests/GuvenlikVeAltyapiTestleri.java` ile birim test kapsamının %60+ seviyesine çıkarılması.
- **Faz 5:** Manifest bileşenleri, `OzellikBayraklari` ve XML özel görünümleri kök pakette tutularak geri kalan sınıfların `model`, `depo`, `yardimci`, `sistem`, `arayuz` alt paketlerine ayrılması ve `.github/workflows/build.yml` üzerinde hafif `python test.py` akışının etkinleştirilmesi.

## 3. Adımlar ve Test Planı
- [x] Faz 1: i18n sızıntıları + `32dp` & renk temizliği + ölü kaynaklar + `allowBackup` + 14 guard (`build.py` + `test.py`)
- [x] Faz 2: Kalibratör XML DRY + `AyarDiyalogYardimcisi` DRY + `BasitMetinDinleyici` + `AyarBolumBaglayici` (`build.py` + `test.py`)
- [x] Faz 3: V1/V2 split-brain kapanışı + statik `Handler`/`BitmapDrawable` güvenliği (`build.py` + `test.py`)
- [x] Faz 4: TalkBack `setContentDescription` + RTL + `onSaveInstanceState` + `GuvenlikVeAltyapiTestleri` (`build.py` + `test.py`)
- [x] Faz 5: 5 alt paket katmanlaması + `.github/workflows/build.yml` hafif CI testi (`build.py` + `test.py`)
- [x] Final doğrulama ve `main` dalına `--no-ff` birleştirme
