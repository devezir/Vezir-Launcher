# Vezir Launcher — Play Store Politikaları ve Veri Güvenliği

- **Paket:** `com.vezir.launcher`
- **Geliştirici İletişim:** `devezir88@gmail.com`
- **İlke:** %100 çevrimdışı çalışma (`INTERNET` izni yok), sıfır reklam, sıfır analitik, sıfır veri toplama.

---

## 1. İzinler ve Gerekçeler

| İzin / Bileşen | Neden | Kullanıcıya Gösterim |
|---|---|---|
| `QUERY_ALL_PACKAGES` | Ana ekran, çekmece ve yerel arama için kurulu uygulamaları listeleme. | Başlatıcının temel işlevi. |
| `AccessibilityService` (`KilitErisilebilirlikServisi`) | İsteğe bağlı çift dokunuşla ekranı kilitleme (parmak izini bozmaz, `canRetrieveWindowContent="false"`). | **Açık Bilgilendirme & Onay** diyaloğu + **Uygulama Sağlığı ve İzinler**. |
| `BIND_DEVICE_ADMIN` (`CihazYoneticiAlicisi`) | Android 2.2–8.1 veya Erişilebilirlik yerine yedek ekran kilitleme yolu. | Kullanıcı onayıyla etkinleştirilir. |
| `NotificationListenerService` (`BildirimDinleyiciServisi`) | İsteğe bağlı okunmamış bildirim rozeti (nokta/sayı); bildirim metni okunmaz. | Uygulama Sağlığı / Bildirim Ayarları. |
| `PACKAGE_USAGE_STATS` | İsteğe bağlı cihaz içi Kullanım Raporu ekranı. | Uygulama Sağlığı / Kullanım Erişimi. |
| `READ_PHONE_STATE` | İsteğe bağlı Çift SIM Mobil Ağ widget operatör/ağ nesli gösterimi. | Ağ Widget Ayarları / Uygulama Sağlığı. |
| `WRITE_SETTINGS` | İsteğe bağlı hızlı parlaklık kontrolü. | Yalnızca kullanıcı eylemiyle. |
| `BLUETOOTH_CONNECT` | İsteğe bağlı Bluetooth hızlı araç durumu / ayar geçişi (`BLUETOOTH`/`BLUETOOTH_ADMIN` `maxSdkVersion="30"`). | Kullanıcı dokunduğunda. |
| `CAMERA` (`maxSdkVersion="22"`) | Yalnızca Android 2.2–5.1 el feneri; Android 6+ cihazlarda talep edilmez. | Yalnızca eski cihazlarda fener açıldığında. |
| `REQUEST_DELETE_PACKAGES` | Kullanıcı "Kaldır" seçtiğinde sistem kaldırma penceresini açma. | Kullanıcı eylemiyle. |

---

## 2. Data Safety Formu

| Soru | Yanıt |
|---|---|
| Uygulama kullanıcı verisi topluyor veya paylaşıyor mu? | **Hayır** (%100 çevrimdışı, `INTERNET` izni yok) |
| Üçüncü taraf SDK / Reklam / Analitik | **Yok** (sıfır harici kütüphane) |
| Hesap / Silme talebi | Uygulanamaz (hesap ve veri toplama yok) |
