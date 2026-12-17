# Saf Kanonik Model (Sıfır V1) ve Versiyonlu JSON Zarf (`schemaVersion`)
- **Tarih:** 2026-12-17
- **Dal:** `feat/saf-kanonik-model`
- **Durum:** Tamamlandı

## 1. Amaç ve Kapsam
V1 parçalı masaüstü/klasör/dock sınıflarını ve çift-yazım projeksiyonunu tamamen kaldırarak evrensel tek kanonik model (`MasaustuKaydi`), versiyonlu JSON zarf (`{"schemaVersion":2,"toplamSayfa":...,"ogeler":[...]}`) ve tek okuyucu/tek yazıcı Repository (`MasaustuModelDeposu`) mimarisine geçmek; v1.0.25 çıplak `[...]` JSON verisinin sessizce okunmasını koruyup sonucu **v1.0.26 (vc27)** olarak GitHub'da yayınlamak.

## 2. Adımlar ve Test Planı
- [x] Faz 1: `model/KlasorOzet.java`, `AyarBankasi` masaüstü/dock ayarları, `MasaustuKlasorDeposu` sabitleri, `MasaustuModelOnarici` birleştirmesi
- [x] Faz 2: `MasaustuModelDeposu` versiyonlu zarf + dock/karantina + tüm canlı UI/alıcı okuyucularının V2'ye geçirilmesi
- [x] Faz 3: 5 eski V1 sınıfının silinmesi + `WidgetYoneticisi`/`YedeklemeYoneticisi` temizliği
- [x] Faz 4: Testlerin kanonik V2'ye taşınması + Guard #10 V1 yasağı + `python test.py` & `python build.py`
- [x] `main` dalına `--no-ff` birleştirme ve GitHub Release `v1.0.26 (vc27)`
