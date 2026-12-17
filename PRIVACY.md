# Vezir Launcher — Gizlilik Politikası / Privacy Policy

**Son Güncelleme:** 2026-12-17  
**Paket Kimliği:** `com.vezir.launcher`  
**Geliştirici İletişim:** `devezir88@gmail.com`

---

## Türkçe

**Vezir Launcher**, cihazınızda **%100 çevrimdışı** çalışan (`INTERNET` izni yoktur), sıfır reklam, sıfır analitik ve sıfır veri toplama ilkesine sahip bir Android başlatıcısıdır (launcher).

1. **Toplanan ve Aktarılan Veriler:** Vezir Launcher hiçbir kişisel verinizi, konumunuzu, kişilerinizi, ekran içeriğinizi, kullanım geçmişinizi veya cihaz kimliğinizi **toplamaz, saklamaz ve üçüncü taraflarla paylaşmaz**. Uygulamanın internet erişim izni (`INTERNET`) bulunmadığından veriler cihazınızdan dışarı aktarılamaz. Tüm ayarlarınız ve masaüstü düzeniniz yalnızca kendi cihazınızda (`SharedPreferences`) ve isteğe bağlı olarak kendi seçiminizle `Download/` klasörüne aldığınız yerel JSON yedeklerinde tutulur.
2. **İzinlerin Kullanım Amaçları:**
   - **Tüm Paketleri Sorgulama (`QUERY_ALL_PACKAGES`):** Ana ekran, uygulama çekmecesi ve yerel aramada yüklü uygulamalarınızı listelemek ve başlatmak için kullanılır (başlatıcının temel işlevi).
   - **Erişilebilirlik Servisi (`AccessibilityService` — İsteğe Bağlı):** Yalnızca kullanıcı açık rızasıyla etkinleştirildiğinde "çift dokunmayla ekranı kilitleme" (`GLOBAL_ACTION_LOCK_SCREEN`) eylemini gerçekleştirir (Android 9+ cihazlarda parmak izini bozmaz). Ekran içeriği, tuş vuruşları veya bildirimler kesinlikle okunmaz ve kaydedilmez (`canRetrieveWindowContent="false"`).
   - **Cihaz Yöneticisi (`DevicePolicyManager` — İsteğe Bağlı):** Android 2.2–8.1 cihazlarda veya Erişilebilirlik yerine yedek kilit yöntemi olarak ekran kilitleme için kullanıcı onayıyla kullanılır.
   - **Bildirim Erişimi (`NotificationListenerService` — İsteğe Bağlı):** Yalnızca uygulama simgelerinde okunmamış bildirim rozeti (nokta/sayı) göstermek için kullanılır; bildirim metinleri okunmaz ve saklanmaz.
   - **Kullanım İstatistikleri (`PACKAGE_USAGE_STATS` — İsteğe Bağlı):** Yalnızca cihaz içi Kullanım Raporu ekranında gösterilir; dışarıya aktarılmaz.
   - **Telefon Durumu (`READ_PHONE_STATE` — İsteğe Bağlı):** Yalnızca Mobil Ağ Modu widget'ında Çift SIM (SIM 1 / SIM 2) operatör etiketini ve aktif ağ neslini (2G/3G/4G/5G) cihaz içinde okumak için kullanılır; telefon numarası, arama kaydı veya cihaz kimliği toplanmaz.
   - **Sistem Ayarları Yazma (`WRITE_SETTINGS` — İsteğe Bağlı):** Hızlı araçlardaki ekran parlaklığı kısayolu için yalnızca kullanıcı dokunduğunda kullanılır.
   - **Bluetooth Bağlantısı (`BLUETOOTH_CONNECT` — İsteğe Bağlı, Android 12 / `maxSdkVersion="32"`):** Hızlı araçlardaki Bluetooth düğmesi geçişi için kullanılır; Android 13 ve üzerinde doğrudan sistem Bluetooth ayarları açılır, Android 2.2–11 için `BLUETOOTH`/`BLUETOOTH_ADMIN` `maxSdkVersion="30"` ile sınırlandırılmıştır.
   - **Kamera (`CAMERA`, `maxSdkVersion="22"`):** Yalnızca Android 2.2–5.1 cihazlarda El Feneri donanımını açıp kapatmak için kullanılır; Android 6.0 ve üzeri cihazlarda kamera izni talep edilmez ve fotoğraf/video çekilmez.
   - **Uygulama Kaldırma (`REQUEST_DELETE_PACKAGES`):** Yalnızca kullanıcı bir uygulama için "Kaldır" eylemini seçtiğinde Android sistem kaldırma penceresini açar.
3. **Destek ve İletişim:** Gizlilik, hata bildirimi veya önerileriniz için `devezir88@gmail.com` adresinden doğrudan geliştiriciyle iletişime geçebilirsiniz.

---

## English

**Vezir Launcher** is a **100% offline** Android launcher (it does **not** declare the `INTERNET` permission) with zero ads, zero analytics, and zero data collection.

1. **Data Collection & Sharing:** Vezir Launcher does **not** collect, store, transmit, or share any personal data, location, contacts, screen content, usage history, or device identifiers. Because the app has no `INTERNET` permission, no data can leave your device. All preferences and home screen layouts stay strictly on your device (`SharedPreferences`) and in user-initiated local JSON backups saved to your `Download/` folder.
2. **Permissions & Purpose:**
   - **`QUERY_ALL_PACKAGES`:** Core launcher functionality to list and launch installed apps on the home screen, app drawer, and local search.
   - **`AccessibilityService` (Optional, with explicit in-app disclosure & consent):** Used exclusively when enabled by the user to perform double-tap screen lock (`GLOBAL_ACTION_LOCK_SCREEN`) without breaking biometric unlock on Android 9+. Screen contents and keystrokes are never read or stored (`canRetrieveWindowContent="false"`).
   - **`DevicePolicyManager` (Optional):** Used on Android 2.2–8.1 or as an alternative screen lock method upon user confirmation.
   - **`NotificationListenerService` (Optional):** Used solely to show unread badge counts/dots on app icons; notification text is never read or stored.
   - **`PACKAGE_USAGE_STATS` (Optional):** Used solely on-device inside the Usage Report screen; never exported.
   - **`READ_PHONE_STATE` (Optional):** Used solely on-device by the Mobile Network Mode widget to read Dual SIM (SIM 1 / SIM 2) labels and network generation (2G/3G/4G/5G); phone numbers, call logs, and identifiers are never collected.
   - **`WRITE_SETTINGS` (Optional):** Used only upon user action for quick brightness adjustments.
   - **`BLUETOOTH_CONNECT` (Optional, Android 12 / `maxSdkVersion="32"`):** Used for the Bluetooth quick-tool toggle on Android 12; Android 13+ opens system Bluetooth settings directly without requiring runtime permission, and legacy `BLUETOOTH`/`BLUETOOTH_ADMIN` are restricted with `maxSdkVersion="30"`.
   - **`CAMERA` (`maxSdkVersion="22"`):** Used exclusively on legacy Android 2.2–5.1 devices to toggle the flashlight; not requested on Android 6.0+ and no photos/videos are ever captured.
   - **`REQUEST_DELETE_PACKAGES`:** Invokes the Android system uninstall prompt only when the user taps "Uninstall" on an app.
3. **Contact:** For any privacy questions or support requests, email `devezir88@gmail.com`.
