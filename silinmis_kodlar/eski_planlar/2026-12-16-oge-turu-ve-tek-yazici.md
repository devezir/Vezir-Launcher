# `OgeTuru` Merkezi Tip Sistemi, Tek Yazıcı V2 Bütünlük Motoru ve Widget Yaşam Döngüsü

- **Tarih:** 2026-12-16
- **Hedef Sürüm:** `v1.0.20` (`versionCode: 21`)
- **Dal:** `feat/oge-turu-ve-tek-yazici`

## Mimari Değişiklikler
1. **Merkezi Tür ve Yetenek Tanımı (`OgeTuru`):** `UYGULAMA`, `KLASOR`, `KISAYOL`, `ARAC` ve `WIDGET` önekleri ile yetenek bayrakları (`paketOlarakDogrulanirMi`, `klasorlenebilirMi`, `dockaEklenebilirMi`, `cokluKopyaIzinliMi`, `ozelOgeMi`) tek `enum` altında toplanır; 10 dosyadaki 53 ham `startsWith(...)` kontrolü kaldırılır ve `test.py` içine statik guard eklenir.
2. **Tek Yazıcı Bütünlük Motoru (V2):** `MasaustuButunlukDenetleyici.denetleVeOnar` doğrudan `MasaustuModelDeposu.ModelDurumu` üzerinde çalışan saf `modeliDenetleVeOnarBellek(...)` ile atomik tek yazıcıya taşınır; V1 `sayfalariKaydet` -> `v2ModeliniSifirla` ezmesi ve `"widget:<id>"` hayalet paket silinme hatası kökten giderilir.
3. **Widget Yerleşim ve UX İyileştirmeleri:** Dolu sayfada widget eklenirken sonraki/yeni sayfaya taşma (`widgetModelineEkleBellek`), `widgetId > 0` koruması, `updateAppWidgetSize`, uzun basma menüsünde `⚙ Yapılandır` düğmesi, Kompakt widgetta daha rahat `⚙` dokunma alanı ve `AgModuWidgetAyarActivity.widgetEtiketiOlustur` sağlayıcı tespiti eklenir.
4. **Yaşam Döngüsü Test Matrisi:** `OgeTuru` yetenek matrisi, bütünlük denetiminde widget korunumu/hayalet temizliği, dolu sayfada 4×1 taşma ve model seviyesi klasörleme engeli JVM testleriyle doğrulanır.
