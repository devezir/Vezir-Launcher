# Play Store Uyumlu 2G/3G/4G/5G Çift SIM Sistem Widget'ı
- **Tarih:** 2026-12-16
- **Dal:** `feat/ag-modu-widgeti`
- **Durum:** Tamamlandı

## 1. Amaç ve Kapsam
Tam Ekran Başlatıcı ve diğer tüm Android başlatıcılarında (One UI, Nova, Pixel Launcher vb.) çalışabilen, Play Store politikalarına %100 uyumlu (root / `su` / `MODIFY_PHONE_STATE` yok, mevcut `KilitErisilebilirlikServisi` yalnızca ekran kilidi için korunur), `1×1 Kompakt` ve `4×1 Yatay Şerit` boyutlarında iki adet Android sistem widget'ı (`AppWidgetProvider`) sunmak. Kullanıcılar 2G / 3G / 4G / 5G arasından en az 2 mod seçebilir, Çift SIM destekli cihazlarda her widget'ı ayrı bir SIM hattına (isteğe bağlı `READ_PHONE_STATE` ile) bağlayabilir ve ilk eklemede veya sonrasında ayarları düzenleyebilir.

## 2. Mimari / Tasarım Kararları
- **Katman 1 (`AyarBankasi`):** `tamekran_ag_widgetlari` dosyasında `appWidgetId` bazlı seçili mod CSV'si, SIM `subId`/`slotIndex`/etiket, açılış hedefi (`ayarlar` / `radyo_bilgisi`) ve ipucu tercihi saklanır; `onDeleted` ile temizlenir.
- **Katman 2 (`AgNesliCozucu` & `CiftSimAgYardimcisi`):** Ağ türü (`NETWORK_TYPE_*`, `NR=20` dahil) çözme, mod listesi normalizasyonu ve döngüsel hedef hesaplama saf Java 8 sınıfında izole edilir. Çift SIM ve API 22/24/29+ çağrıları ayrı iç sınıflarda korunur; `READ_PHONE_STATE` reddedilirse izinsiz "Varsayılan Veri SIM'i" moduna düşer.
- **Katman 3–4 (Widget Sağlayıcıları ve Activity'ler):** `AgModuWidgetTemelSaglayici` ortak güncelleme/silme mantığını taşır; `AgModuKompaktWidgetSaglayici` (1×1) ve `AgModuSeritWidgetSaglayici` (4×1) bu tabandan türer. Tıklamalar `AgModuYonlendirmeActivity` üzerinden ilgili SIM'in ağ ayarlarını açar; `AgModuWidgetAyarActivity` hem `ACTION_APPWIDGET_CONFIGURE` hem sonradan düzenleme için koyu tema ve `AkisSatiriLayout` kurallarına uygun yapılandırma sunar.

## 3. Adımlar ve Test Planı
- [x] `docs/plans/2026-12-16-ag-modu-widgeti.md` plan kaydı ve `feat/ag-modu-widgeti` dalı
- [x] `AyarBankasi` widget ID bazlı ayar depolama metotları
- [x] `AgNesliCozucu` + `tests/AgModuWidgetTestleri.java` birim testleri
- [x] `CiftSimAgYardimcisi` Çift SIM ve katmanlı ayar açıcı
- [x] Widget drawable, layout ve `xml`/`xml-v28` tanımları
- [x] `AgModuWidgetTemelSaglayici`, `AgModuKompaktWidgetSaglayici`, `AgModuSeritWidgetSaglayici`, `AgModuYonlendirmeActivity`, `AgModuWidgetAyarActivity`
- [x] `AndroidManifest.xml`, `AnaEkranActivity`, `AyarlarActivity`, `strings.xml`, `PRIVACY.md` entegrasyonu
- [x] `test.py` Play Store güvenlik guard'ı + `python test.py` & `python build.py` 0 hata doğrulaması
