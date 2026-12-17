# Silinmiş / Arşivlenmiş Kodlar (`silinmis_kodlar/`)

Bu klasör, **Vezir Launcher** tek Play Store sürümüne geçiş sırasında aktif kaynak ağacından (`src/`) çıkarılan ancak ileride referans için saklanan sınıfları içerir. `build.py` ve `test.py` yalnızca `src/` altını taradığı için derlemeye ve APK/AAB boyutuna dahil edilmezler.

- `GuncellemeYoneticisi.java` — Eski GitHub OTA güncelleme indiricisi ve SHA-256/imza doğrulayıcısı.
- `OzellikBayraklari.java` — Eski GitHub APK vs Play Store AAB çift kanal derleme bayrağı.
- `ApkPaylasimYardimcisi.java` — Yüklü uygulamaların veya başlatıcının kendi APK'sını çıkarma ve paylaşma aracı.
- `DosyaSaglayici.java` — APK/JSON paylaşımı için sıfır bağımlılıklı `ContentProvider`.
