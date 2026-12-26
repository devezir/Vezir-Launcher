# Silinmiş / Arşivlenmiş Kodlar ve Eski Kayıtlar (`silinmis_kodlar/`)

Bu klasör, **Vezir Launcher (`com.vezir.launcher` v1.0.0)** temiz başlangıcına geçerken aktif proje ağacından çıkarılan ancak referans amacıyla korunan kodları ve eski belgeleri içerir. `build.py` ve `test.py` yalnızca `src/` altını taradığı için derlemeye ve APK/AAB boyutuna dahil edilmezler.

- `GuncellemeYoneticisi.java` — Eski GitHub OTA güncelleme indiricisi ve SHA-256/imza doğrulayıcısı.
- `OzellikBayraklari.java` — Eski GitHub APK vs Play Store AAB çift kanal derleme bayrağı.
- `ApkPaylasimYardimcisi.java` — Yüklü uygulamaların veya başlatıcının kendi APK'sını çıkarma ve paylaşma aracı.
- `DosyaSaglayici.java` — APK/JSON paylaşımı için sıfır bağımlılıklı `ContentProvider`.
- `GELISIM_LISTESI.md` — Eski *Tam Ekran* döneminden kalan geliştirme notları listesi.
- `raporlar/` — Eski AI denetim raporları (`deepseek`, `minimax`, `qoder`).
- `github-upload/` — Kullanılmayan boş yer tutucu klasör.
- `eski_planlar/` — Eski *Tam Ekran* (`v1.0.0–v1.0.26`) dönemine ait 15 tasarım ve uygulama planı.
- `version_eski.json` — Sıfırlama öncesi eski sürüm geçmişi (`v1.0.0–v1.0.27`).
- `LICENSE_eski` — Eksik 21 satırlık ilk lisans taslağı (yerine tam resmi GNU GPL-3.0 metni konuldu).
- `GuvenliAlanKalibratoru.java` — Eski bağımsız Güvenli Alan kalibratör penceresi (`IzgaraKalibratoru` içine 4. sekme olarak birleştirildi).
- `diyalog_guvenli_alan.xml` — Eski bağımsız Güvenli Alan kalibratör düzeni (`diyalog_izgara_kalibrasyonu.xml` içine taşındı).
