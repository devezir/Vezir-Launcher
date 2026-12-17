# Tam Ekran - Android Launcher Mimari Değerlendirme Raporu

- **Tarih:** 2026-11-25
- **İncelenen commit:** `6dbb6e3`
- **Güncel sürüm:** `2.9.40` / `versionCode: 65`
- **Kapsam:** Proje yapısı, mimari plan, kaynak kodu, veri akışları, testler, manifest, güvenlik ve özel derleme hattı.
- **Yöntem:** Statik kod incelemesi. Build, test, emülatör veya cihaz çalıştırılmadı.
- **Değişiklik:** Bu çalışmada yalnızca bu rapor güncellendi. Mevcut `minimax rapor.md` kullanıcı değişikliği ve diğer proje dosyaları korundu.

---

## 1. Yönetici özeti

**Mimari planınız iyi bir ürün şartnamesi ve doğru bir teknik yön. Güncel kod da önceki analizden belirgin biçimde ilerlemiş.** Birleşik `MasaustuKaydi` modeli, `MasaustuModelDeposu`, tek `SharedPreferences.Editor` ile V2/legacy projeksiyon yazımı, masaüstü görünüm kontrolcüsü, nesil kontrollü asenkron yükleme, sınırlı LRU önbellek, zorunlu build test kapısı ve fail-closed release imzalama bu ilerlemeyi doğruluyor.

Ancak mimari henüz **tam olarak zorlanabilir bir mimari** değil. En önemli eksik, yeni V2 canonical modeli ile eski masaüstü/dock/klasör yazıcılarının birlikte yaşaması. Eski yazma yolları V2 modelini sıfırlayabiliyor; klasör penceresi, bazı menüler ve yedekleme hâlâ legacy depoları kullanıyor. Bu nedenle “tek doğruluk kaynağı” şu anda **hedeflenen durumdan çok geçiş aşaması**.

Ayrıca yedek içe aktarma yalnızca JSON sözdizimini doğrulayıp mevcut son yedeği eziyor; uygulama kilidi bazı kısayol ve yukarı kaydırma yollarından aşılabiliyor; `python test.py` yeni test dosyalarını kapsamıyor. Bunlar yeni özellik eklemekten önce kapatılmalı.

Bu inceleme kapsamındaki **öznel değerlendirme**:

| Alan | Puan | Yorum |
|---|---:|---|
| Mimari niyet ve şartname | 8.5/10 | Katmanlar ve invariant'lar güçlü; ancak SPEC güncel V2 modeli yansıtmıyor. |
| Uygulanmış mimari sınırlar | 6.5/10 | Controller/repository ayrımı başlamış; tek paket, büyük Activity'ler ve legacy yazıcılar sürüyor. |
| Veri güvenliği ve bütünlüğü | 6.0/10 | Atomik sürükleme iyileşti; yedek import ve çift SSOT hâlâ yüksek risk. |
| Lifecycle ve eşzamanlılık | 6.5/10 | Executor + nesil kontrolü iyi; paket olayları ve static state hâlâ dağınık. |
| Test ve kalite kapıları | 7.0/10 | Build kapısı ve 292 doğrulama değerli; CI, cihaz testi ve failure-injection eksik. |
| Güvenlik ve release | 7.0/10 | İmzalama ve OTA büyük ölçüde düzeldi; uygulama kilidi ve hash zorunluluğu eksik. |
| Dokümantasyon tutarlılığı | 5.0/10 | README, SPEC ve üst `changelog` hâlâ eski sürümü anlatıyor. |
| **Genel** | **7.2/10** | **İyi ve gelişen temel; doğru strateji büyük yeniden yazım değil, V2 geçişini tamamlamak.** |

**Ana öneri:** Projeyi yeniden yazmayın. Compose/Kotlin/Room veya ağır DI çerçevelerine geçmeyin. API 8 ve sıfır bağımlılık hedefini koruyarak şu sırayı izleyin:

1. Yedek içe aktarma ve atomik dosya yazımını fail-closed hâle getirin.
2. Tüm masaüstü/dock/klasör mutasyonlarını tek repository yazıcısına taşıyın.
3. Tüm uygulama başlatma yollarını tek güvenlik kapısından geçirin.
4. Test komutlarını birleştirin, release kapısını atlanamaz yapın.
5. Ardından Activity ve state yapısını kademeli olarak sadeleştirin.

---

## 2. Güncel proje ölçeği

- `src` altında **86 Java dosyası**, toplam **21.221 fiziksel satır** var.
- `tests` altında **3 Java dosyası**, toplam **1.522 satır** var.
- Testlerde **292 doğrulama çağrısı** bulunuyor: `BirimTestler.java` içinde 284, `KalicilikVeGocTestleri.java` içinde 8.
- Tüm üretim sınıfları hâlâ tek pakette: `com.tamekran.launcher`.
- Gradle veya GitHub Actions bulunmuyor; derleme `build.py`, `test.py` ve `derle.bat` ile yürütülüyor.
- Manifest ve `version.json` uyumlu: `2.9.40`, `versionCode 65`, `minSdk 8`, `targetSdk 34`.

### En büyük sınıflar

| Dosya | Satır | Gözlenen sorumluluk |
|---|---:|---|
| `src/com/tamekran/launcher/AnaEkranActivity.java` | 1.581 | Lifecycle, görünüm, yükleme, drawer/search, dock, klasör, drop ve sistem olay orkestrasyonu. |
| `src/com/tamekran/launcher/HizliEylemlerDiyalogu.java` | 1.044 | Popup menüsü ve çok sayıda ürün eylemi. |
| `src/com/tamekran/launcher/AyarlarActivity.java` | 1.043 | Ayar ekranı, doğrudan tercih yazımı ve canlı önizleme. |
| `src/com/tamekran/launcher/MasaustuModelDeposu.java` | 931 | V2 yükleme, model mutasyonları, klasör/dock/masaüstü transaction'ları. |
| `src/com/tamekran/launcher/MasaustuYoneticisi.java` | 844 | Legacy JSON, hücre kuralları, sayfa yönetimi ve tek katman senkronizasyonu. |
| `src/com/tamekran/launcher/KlasorPenceresi.java` | 690 | Klasör UI'sı, sayfalama ve legacy klasör işlemleri. |
| `src/com/tamekran/launcher/HizliAraclarYoneticisi.java` | 688 | Sistem araçları ve ilgili UI/veri akışları. |
| `src/com/tamekran/launcher/IzgaraKalibratoru.java` | 618 | Canlı düzen stüdyosu. |
| `src/com/tamekran/launcher/GuncellemeYoneticisi.java` | 617 | OTA kontrol, indirme, doğrulama ve kurulum. |
| `src/com/tamekran/launcher/WidgetYoneticisi.java` | 540 | AppWidget host, seçim/bind/config ve widget kaydı. |
| `src/com/tamekran/launcher/MasaustuGorunumKontrolcusu.java` | 512 | Masaüstü sayfaları, widget konteynerleri ve incremental render. |
| `src/com/tamekran/launcher/MasaustuButunlukDenetleyici.java` | 506 | Legacy self-healing, deduplication ve paket temizliği. |

---

## 3. Güncel mimari harita

| Katman | Mevcut karşılıklar | Değerlendirme |
|---|---|---|
| Sunum | `AnaEkranActivity`, `AyarlarActivity`, `KlasorPenceresi`, `HizliEylemlerDiyalogu`, `CellLayout`, `SayfaliMasaustuGorunumu` | Görsel sorumluluklar var; büyük Activity/dialog sınıfları hâlâ veri ve sistem orkestrasyonu yapıyor. |
| Etkileşim/kontrol | `MasaustuGorunumKontrolcusu`, `DockArayuzKontrolcusu`, `AramaVeCekmeceKontrolcusu`, `SuruklemeKontrolcusu`, `GeriAlKontrolcusu` | Belirgin SRP ilerlemesi; controller'lar Activity/static overlay state'e hâlâ bağımlı. |
| Alan/model | `MasaustuKaydi`, `SuruklemeVerisi`, `UygulamaBilgisi`, `MasaustuModelDeposu`, `MasaustuButunlukDenetleyici` | Birleşik item/container modeli ve atomik drag akışı güçlü. Model hâlâ mutable ve çoğunlukla statik API üzerinden kullanılıyor. |
| Veri | `AyarBankasi`, `MasaustuModelGocYoneticisi`, legacy `MasaustuYoneticisi`, `DockYoneticisi`, `KlasorYoneticisi`, `WidgetYoneticisi`, `KisayolYoneticisi` | V2 + legacy projeksiyon iyi fikir; fakat canonical model tek yazıcıya sahip değil. |
| Sistem | `UygulamaYukleyici`, `SistemOlayYoneticisi`, `PaketDegisimAlicisi`, `WidgetYoneticisi`, pinned shortcut yardımcıları, servisler ve `DosyaSaglayici` | Sistem kodları ayrışmış; bazıları hâlâ UI sınıflarına veya legacy yazıcılara doğrudan bağımlı. |
| Çapraz kesen | `SimgeOnbellegi`, `KlasorSimgeUretici`, `AracSimgeCizici`, `JsonYardimcisi`, `LauncherLog` | DRY ve yardımcı sınıflar olgunlaşmış; global cache/test hook'ları kontrollü olmalı. |

### 3.1 Yeni model akışı

`MasaustuKaydi` artık şunları tek kayıtta tutuyor:

- benzersiz `id`
- öğe türü: uygulama, klasör, kısayol, araç, widget
- bileşen/kimlik
- etiket
- container: masaüstü, dock veya klasör kimliği
- sayfa, hücre ve span bilgileri

Kanıt: `src/com/tamekran/launcher/MasaustuKaydi.java:13-31`.

`MasaustuModelDeposu` V2 JSON'u yüklerken boş/eksik/bozuk durumda eski depolardan göç yapıyor; klasör oluşturma, taşıma, silme ve geri yükleme gibi işlemleri `MODEL_KILIDI` içinde read–mutate–save döngüsüyle yürütüyor.

Kanıt: `src/com/tamekran/launcher/MasaustuModelDeposu.java:149-190`, `:211-238`.

`MasaustuModelGocYoneticisi` V2 modelini ve eski masaüstü/klasör/dock projeksiyonlarını **tek editor çağrısıyla** yazıyor. Bu, önceki raporun “çok depolu transaction” bulgusuna karşı somut bir iyileşme.

Kanıt: `src/com/tamekran/launcher/MasaustuModelGocYoneticisi.java:112-182`.

### 3.2 UI ayrımındaki ilerleme

`MasaustuGorunumKontrolcusu` masaüstü sayfalarını, ızgarayı, widget konteynerlerini, rozetleri ve canlı önizlemeyi `AnaEkranActivity` dışına almış. Sürükleme sonrasında yalnızca kaynak/hedef sayfayı yenileyen incremental yaklaşım da doğru.

Kanıt: `src/com/tamekran/launcher/MasaustuGorunumKontrolcusu.java:193-229`, `:278-355`.

Buna karşılık `AnaEkranActivity` hâlâ 1.581 satır. App yükleme, drawer/search/folder/back davranışı, widget motoru, drop iş mantığı ve legacy klasör oluşturma burada kaldığı için controller ayrımı henüz tam bir presentation/domain sınırı değil.

---

## 4. Önceki rapordan sonra kapanan veya belirgin iyileşen bulgular

1. **Release parolası kaynak koddan kaldırıldı.** Kimlik bilgileri ortam değişkenlerinden veya gitignore'lı `keystore/signing.properties` dosyasından alınıyor. Kanıt: `build.py:32-51`.
2. **Release imzalama fail-closed oldu.** Keystore veya parola yoksa debug'e düşmeden build duruyor. Kanıt: `build.py:263-269`.
3. **Build kapısı testleri zorunlu çalıştırıyor.** Testler ayrı derleniyor, hata durumunda APK üretimi duruyor; `javac -Xlint:all -Werror` kullanılıyor. Kanıt: `build.py:171-223`.
4. **OTA güvenliği güçlendi.** HTTPS + GitHub host whitelist, her redirect'te yeniden kontrol, paket adı ve kurulu imza sertifikası eşleşmesi var. Kanıt: `GuncellemeYoneticisi.java:266-279`, `:327-359`, `:371-410`, `:477-485`.
5. **Hayalet paket silme daraltıldı.** Artık yalnız launcher aktivitesi olan paketler değil, `getInstalledApplications(0)` ile kurulu paketler de korunuyor. Kanıt: `MasaustuButunlukDenetleyici.java:150-179`.
6. **Simge önbelleği gerçek LRU oldu.** `MAX_ONBELLEK = 160`, access-order `LinkedHashMap` ve synchronized erişim var. Kanıt: `SimgeOnbellegi.java:18-40`.
7. **Uygulama yükleme yarış koşullarına karşı güçlendi.** Tek iş parçacıklı executor, `AtomicInteger` nesil jetonu ve 80 ms debounce kullanılıyor; eski sonuçlar UI'a uygulanmıyor. Kanıt: `AnaEkranActivity.java:1293-1335`.
8. **Widget bekleyen akışı kısmen korunuyor.** Sayfa, widget ID ve provider `Bundle` ile saklanabiliyor. Kanıt: `WidgetYoneticisi.java:89-121`.
9. **Pinned shortcut akışı genişledi.** API 25+ `LauncherApps`, API 26+ `PinItemRequest` ve fallback intent destekleniyor.
10. **Birleşik model ve atomik sürükleme eklendi.** Klasör oluşturma/taşıma sırasında kaynak kopya bırakma riski azaltıldı.

---

## 5. Mimari planınızın değerlendirmesi

### 5.1 Güçlü yönler

- Dört katmanlı düşünce, sorumluluk ayrımı için doğru çerçeve.
- AABB, grid sınırı, spillover, deduplication, klasör auto-unfold ve desktop lock gibi invariant'lar açıkça tanımlanmış.
- Saf Java algoritmalar, test edilebilirliği artırıyor.
- API 8 uyumluluğu ve sıfır çalışma zamanı bağımlılığı tutarlı bir ürün kararı.
- V2 model, legacy göç ve tek editor projeksiyonu doğru bir ara adım.
- Controller'ların bir kısmı Activity'den çıkarılmış.

### 5.2 Plan ile kod arasındaki temel farklar

| Plan sözleşmesi | Durum | Kanıt ve yorum |
|---|---|---|
| V2 model tek canonical depo olsun | **Kısmi** | `MasaustuModelDeposu` var; ancak `DockYoneticisi`, `KlasorYoneticisi` ve `MasaustuYoneticisi` kendi anahtarlarına yazmaya devam ediyor. |
| Masaüstü/dock/klasör tek atomik yürütme sınırında olsun | **Kısmi** | Yeni drag akışı repository kullanıyor; legacy klasör menüleri ayrı yazımlar yapıyor. |
| UI, veri ve sistem birbirinden ayrı olsun | **Kısmi** | Controller'lar iyileşti; `AnaEkranActivity`, `AyarlarActivity` ve `HizliEylemlerDiyalogu` hâlâ çok sorumluluğu. |
| Durum makinesi tek merkezden yürütülsün | **Kısmi** | `LauncherDurumu` doğru sabitleri tanımlıyor; fakat Activity ve controller'da ayrı durum alanları/overlay static state var. |
| Yedekleme ön doğrulamalı ve atomik olsun | **Kısmi** | `.tmp` kullanımı var; fakat hedef silinip rename ediliyor ve import yalnız sözdizimini doğruluyor. |
| Build test/lint kapısı zorunlu olsun | **Büyük ölçüde** | Build varsayılan olarak testleri çalıştırıyor; ancak `--skip-tests` ile release imzalanabiliyor. |
| SPEC güncel mimariyi anlatsın | **Hayır** | `SPEC.md:3` hâlâ `v2.9.29`; V2 repository geçişi ve güncel sınıflar yansıtılmamış. |

### 5.3 Genel yargı

Planınız **yeniden yazım gerektiren bir plan değil**. Zayıflık, hedeflerde değil; hedeflerin kodda tam olarak zorlanmamasında. Özellikle “canonical modele geçiş” yarım bırakıldığı için iyi tasarım fikirleri geçici uyumluluk katmanıyla birlikte yeni tek kaynak hataları üretebiliyor.

---

## 6. Öncelikli bulgular

### P0 - Kritik

#### P0.1 Yedek içe aktarma mevcut son yedeği doğrulamadan eziyor

**Etki:** Sözdizimi geçerli fakat şema/tipleri bozuk bir JSON, yerel yedek dosyasının üzerine yazılıyor. Sonraki geri yükleme hatada son geçerli yedek de kaybolmuş olabiliyor.

**Kanıt:**

- `src/com/tamekran/launcher/YedeklemeYoneticisi.java:281-287`: Yalnız `new JSONObject(icerik)` çağrısı var; tip/şema doğrulaması yok.
- `:222-227`: `editor.commit()` sonucu kontrol edilmiyor; `json.length() >= 0` koşulu her zaman doğru.
- `:49-63`: “Atomik” yazma önce hedefi siliyor, sonra `renameTo` yapıyor. Bu gerçek atomic replace değil; rename başarısızsa önceki dosya yok.

**Öneri:**

1. `schemaVersion`, zorunlu anahtarlar, tip aralıkları ve JSON iç tiplerini tam doğrulayın.
2. Tüm içerikleri geçici bir model/editor üzerinde doğrulayın; dosya ve mevcut preference'ları ancak son adımda değiştirin.
3. Dosya yazımını aynı dizinde geçici dosya + güvenli replace/rollback ile yapın.
4. `commit()` başarısını kontrol edin; başarısızsa kullanıcıya hata döndürün.
5. İçe aktarma başarılı olmadan önceki yerel yedeğin byte-for-byte korunduğunu test edin.

---

### P1 - Yüksek

#### P1.1 V2 canonical model ile legacy yazıcılar birlikte yaşıyor

**Etki:** Eski yazma yolları V2 modelini sıfırlıyor. Sonraki V2 yüklemesi legacy projeksiyondan yeniden göç yapıyor. Stable `itemId`ler kaybolabiliyor, UI farklı depoları okuyabiliyor ve geçiş dönemi veri tutarsızlığı oluşabiliyor.

**Kanıt:**

- `src/com/tamekran/launcher/DockYoneticisi.java:53-64`: Dock kaydettikten sonra `v2ModeliniSifirla`.
- `src/com/tamekran/launcher/KlasorYoneticisi.java:60-75`: Klasör kaydettikten sonra V2 sıfırlanıyor.
- `src/com/tamekran/launcher/MasaustuYoneticisi.java:234-254`: Legacy masaüstü kaydı V2 sıfırlıyor.
- `src/com/tamekran/launcher/AnaEkranActivity.java:1562-1570`: Manuel klasör oluşturma legacy klasör ve masaüstü yöneticileriyle yapılıyor.
- `src/com/tamekran/launcher/KlasorPenceresi.java:459-631`: Klasör rename/add/remove/delete legacy yöneticiye gidiyor.
- `src/com/tamekran/launcher/MasaustuModelDeposu.java:185-190`: V2 yoksa legacy göç yeniden çalışıyor.

**Öneri:**

- Tüm kullanıcı eylemlerini `MasaustuModelDeposu` üzerinden geçirin.
- Legacy anahtarları yalnız göç ve dışa aktarım projeksiyonu olarak tutun; kullanıcı eylemleri tarafından yazılmasın.
- `v2ModeliniSifirla` çağrısını yalnız açık migration/restore/version-upgrade sınırında bırakın.
- Legacy mutation metotlarını kademeli olarak kaldırın veya repository'ye yönlendirin.
- Tek lock ve tek yazma sırası kullanın; persistence başarısını çağırana geri döndürün.

#### P1.2 Klasör transferleri hâlâ çok depolu ve atomik değil

**Etki:** Klasörden çıkarma/silme sırasında masaüstü, dock ve klasör kayıtları ayrı ayrı yazılıyor. Ara işlem hatasında çoğaltma veya kayıp oluşabilir.

**Kanıt:** `src/com/tamekran/launcher/KlasorYoneticisi.java:204-247`, `:291-311`.

**Öneri:** Bu akışları repository transaction'ına taşıyın. Klasör UI'sı için tek bir use-case sunun: öğeyi çıkar, gerekirse klasörü çöz/sil, container'ı taşı ve tek persistence adımında projeksiyonları yazın.

#### P1.3 Uygulama kilidi bazı başlatma yollarından aşılabiliyor

**Etki:** Kilitli bir uygulama, kısayol veya yukarı kaydırma eylemiyle PIN sorulmadan açılabilir.

**Kanıt:**

- `src/com/tamekran/launcher/ArayuzYardimcisi.java:329-337`: Kısayol dalı, PIN kontrolünden önce çalışıyor. `app.paketAdi` `kisayol:...` olduğundan `kilitliMi` hedef paketi doğrudan görmüyor.
- `src/com/tamekran/launcher/SimgeKaydirmaYoneticisi.java:118-126`: Hedef uygulama doğrudan `startActivity` ile açılıyor.

**Öneri:** Tek bir `LaunchGate` oluşturun. Tüm uygulama/kısayol başlatmaları önce hedef paketini veya intent bileşenini çözsün, sonra kilit kontrolü uygulasın. Desktop, drawer, dock, klasör, pinned shortcut, legacy shortcut, swipe gesture ve sistem araçları aynı kapıyı kullansın.

#### P1.4 `python test.py` yeni testleri kapsamıyor

**Etki:** README'nin önerdiği standart test komutu, `BirimTestler.java` içinden çağrılan `KalicilikVeGocTestleri` sınıfını classpath'e almadan tek dosya derlemeye çalışır.

**Kanıt:** `test.py:62-75`; `BirimTestler.java:72-77`.

**Öneri:** `test.py` de `tests/**/*.java` dosyalarını derlesin. Build ve lokal test komutu aynı test kümesini, aynı `-Werror` ve aynı classpath ile çalıştırsın.

#### P1.5 Release test kapısı atlanabiliyor

**Etki:** `--skip-tests` ile release keystore ile imzalı APK üretilebiliyor. “Zorunlu test” varsayılan davranışta doğru olsa da release sözleşmesi tam değil.

**Kanıt:** `build.py:189-190`.

**Öneri:** `--skip-tests` yalnız debug/local hızlı döngüde kabul edilsin. Release modunda test atlama reddedilsin.

#### P1.6 Yedek şeması canonical V2 modeli içermiyor

**Etki:** Yedek yalnız legacy masaüstü, klasör ve dock projeksiyonlarını saklıyor. Geri yükleme V2'yi sıfırlayıp legacy'den yeniden göç ettiriyor. Bu, stable `itemId`lerin ve ileride V2'ye eklenecek model alanlarının korunmaması anlamına geliyor.

**Kanıt:**

- `src/com/tamekran/launcher/YedeklemeYoneticisi.java:131-165`: Şemada V2 anahtarları yok; yalnız legacy masaüstü, klasör ve dock kayıtları var.
- `:222-227`: Restore sonrası V2 model sıfırlanıyor.

**Öneri:** Yedeğe `schemaVersion` ve canonical V2 JSON ekleyin. Restore önce canonical modeli doğrulayıp yükleyin; legacy projeksiyonu yalnız geriye dönük uyumluluk için üretin.

### P2 - Orta

#### P2.1 Geçerli V2 model yüklenirken bütünlük doğrulaması yapılmıyor

`yukle`, V2 geçerliyse modeli döndürüyor; `butunlukDogrulaVeOnar` çoğunlukla mutasyon sonrasında çağrılıyor. Grid küçültme, eski bozuk kayıt veya elle bozulmuş V2 verisi ilk render'a yetişebilir.

Kanıt: `src/com/tamekran/launcher/MasaustuModelDeposu.java:164-179`, `:861-903`.

**Öneri:** Yükleme sonunda invariant kontrolü çalıştırın; değişiklik varsa atomik olarak kaydedin.

#### P2.2 Persistence hataları yutuluyor ve başarı bildiriliyor

`kaydetDahili` tüm hataları yakalayıp logluyor; void dönüyor. Üst katmandaki işlemler kaydetme başarısız olsa bile başarılı davranabilir.

Kanıt: `src/com/tamekran/launcher/MasaustuModelGocYoneticisi.java:116-185`.

**Öneri:** `Sonuc<T>` veya checked exception döndürün. UI yalnız persistence başarılıysa optimistik state'i kalıcı kabul etsin.

#### P2.3 Bozuk legacy veri tek katman modunda yeniden serpilebiliyor

`sayfalariYukle` bozuk JSON'u karantinaya alıyor ve boş harita döndürüyor. `tekKatmanSenkronizeEt` bu boş haritayı “hiç uygulama yok” olarak yorumlayıp tüm uygulamaları yeniden serpebiliyor.

Kanıt: `src/com/tamekran/launcher/MasaustuYoneticisi.java:200-211`, `:680-697`.

**Öneri:** “İlk kurulum”, “geçerli ama boş” ve “bozuk/okunamadı” durumlarını birbirinden ayırın. Bozuk veride otomatik reseed yapmayın; kullanıcıya karantina/geri yükleme seçeneği sunun.

#### P2.4 Paket ekleme/kaldırma birden fazla kaynaktan işlenebiliyor

Manifest receiver, dinamik receiver ve `LauncherApps.Callback` aynı olayı görebiliyor. Dinamik filtre `PACKAGE_REMOVED` ve `PACKAGE_FULLY_REMOVED` ikisini de dinliyor.

Kanıt: `AndroidManifest.xml:141-153`, `src/com/tamekran/launcher/SistemOlayYoneticisi.java:79-120`, `:144-176`.

**Öneri:** Paket olaylarını `(package, user, action)` bazında coalesce edin; model mutasyonlarını idempotent yapın ve tek reload planlayın.

#### P2.5 Widget pending state process death'da garanti değil

`Bundle` kaydı iyileşme olsa da ana Activity için `android:stateNotNeeded="true"` var. Bazı durumlarda `onSaveInstanceState` çağrılmaması veya `null` Bundle dönmesi mümkün.

Kanıt: `AndroidManifest.xml:46-52`, `src/com/tamekran/launcher/AnaEkranActivity.java:151`, `:435`.

**Öneri:** `stateNotNeeded` değerini kaldırın/false yapın. Kritik bind/config akışını ayrıca küçük bir pending record ile kalıcı tutun.

#### P2.6 PIN düz metin ve deneme sınırı yok

PIN private SharedPreferences içinde düz string olarak saklanıyor; başarısız denemelerde gecikme/sayaç yok.

Kanıt: `src/com/tamekran/launcher/UygulamaKilidiYoneticisi.java:38-50`, `:124-165`.

**Öneri:** API 8 ile uyumlu yavaş hash + salt, constant-time karşılaştırma ve deneme sayacı/gecikme kullanın. Ayrıca bu özelliğin cihaz güvenliği yerine launcher içi erişim kontrolü olduğunu dokümante edin.

#### P2.7 OTA hash'i zorunlu değil

Host ve imza sertifikası doğrulaması ana korumayı sağlıyor. Ancak SHA-256 yalnız metadata değeri varsa kontrol ediliyor; eksik hash ile akış devam edebiliyor.

Kanıt: `src/com/tamekran/launcher/GuncellemeYoneticisi.java:469-475`.

**Öneri:** Release metadata'sında geçerli 64 hex SHA-256 zorunlu olsun. İmza doğrulamasını koruyun; hash'i ikinci bağımsız bütünlük kontrolü olarak kullanın.

### P3 - Düşük / bakım

- **Üretim kodunda test sağlayıcı kancası var:** `AyarBankasi.java:50-67`. Bunu constructor/environment tabanlı bağımlılık ile sınırlayın veya test modülüne taşıyın.
- **Büyük Activity/dialog sınıfları sürüyor:** `AnaEkranActivity` 1.581, `HizliEylemlerDiyalogu` 1.044, `AyarlarActivity` 1.043 satır.
- **Tek fiziksel paket:** 86 dosya tek pakette. İsimlendirme iyi olsa da derleme sırasında bağımlılık yönü zorlanamıyor.
- **Otomatik yedek rotasyonu güvenli değil:** `OtomatikYedeklemeYoneticisi.java:48-60` hedefi siliyor, `renameTo` sonucunu kontrol etmiyor; `:102-112` doğrudan hedefe yazıyor.
- **Dokümantasyon eski:** `README.md:4,20`, `SPEC.md:3` ve `version.json` üst `changelog` hâlâ `2.9.29`; güncel sürüm `2.9.40`. Ayrıca `SPEC.md:27` geri-al süresini 5 saniye diye anlatırken `GeriAlYoneticisi.java:60-63` 10 saniye kullanıyor.

---

## 7. Testlerin gerçek kapsamı

### Güçlü yönler

- Build, tüm `tests/**/*.java` dosyalarını derliyor.
- `javac -Xlint:all -Werror` kullanılıyor.
- Arama/T9, matematik, AABB, klasör modeli, undo, cache ve bazı güvenlik davranışları test ediliyor.
- `SahteBaglam` ile SharedPreferences tabanlı akışlar JVM'de doğrulanabiliyor.
- Test runner hata durumunda çıkış kodu 1 döndürüyor.

### Sınırlar

- `SahteBaglam` bellekte map kullanıyor; `commit()` her zaman başarılı ve disk I/O hatası simüle edilmiyor. Kanıt: `tests/SahteBaglam.java:179-203`.
- `KalicilikVeGocTestleri` adına rağmen `eskiDepolardanGocEt` veya tam migration yükleme akışını çağırmıyor; V2 sıfırlamayı, dock'u, kapak modunu ve PIN'i doğruluyor. Kanıt: `tests/KalicilikVeGocTestleri.java:25-65`.
- Bazı testler hâlâ formülü veya basit local boolean'ı doğruluyor; gerçek Android lifecycle/system servisleri kapsanmıyor.
- CI, emülatör/instrumented test ve cihaz matrisi yok.
- `test.py` ile build test kapısı farklı kapsamda.

### Eklenmesi gereken kritik testler

1. Geçerli JSON + bozuk şema importu: mevcut yedek ve preference hash'i değişmemeli.
2. Disk yazma/rename/commit hatası: önceki dosya korunmalı, UI başarı göstermemeli.
3. V2 → legacy → V2 round-trip: ID, container, sayfa, hücre, span, klasör ve dock sırası korunmalı.
4. Legacy yazıcı çağrısı sonrası V2'nin sessizce sıfırlanmadığı.
5. Grid küçültme sonrası out-of-bounds/overlap onarımı.
6. Paket ekleme/kaldırma aynı anda manifest receiver + LauncherApps üzerinden geldiğinde tek mutasyon.
7. Kilitli uygulamaya desktop/drawer/dock/klasör/kısayol/swipe ile erişim: PIN zorunlu.
8. Activity recreation/process death sırasında widget bind/config kurtarma.
9. Release build'in test atlamasız ve imza doğrulamalı üretildiği.

---

## 8. Hedef mimari önerisi

Mevcut V2 çalışmasını atmayın; onu tamamlayın.

```text
com.tamekran.launcher
  core/
    model/          MasaustuKaydi ve tipli item modelleri
    state/          LauncherState ve geçiş kuralları
    grid/           Saf ızgara/AABB/spillover algoritmaları
  data/
    settings/       AyarBankasi ve typed settings
    launcher/       Tek LauncherModelRepository + migration/projection
    backup/         Şemalı backup codec ve atomic file store
  domain/
    folder/         Klasör use-case'leri
    move/           Container transfer use-case'leri
    launch/         Merkezi LaunchGate
    packages/       Paket ekleme/kaldırma temizleme
  system/
    packages/       PackageManager/LauncherApps adaptörleri
    widgets/        AppWidgetHost adaptörü
    shortcuts/      Pinned/legacy shortcut adaptörleri
    updates/        OTA doğrulama ve installer
  ui/
    home/           HomeCoordinator ve ekran parçaları
    drawer/         Drawer/search controller'ları
    dock/           Dock controller
    settings/       Ayar ekranı bölümleri
```

### 8.1 Model

Mevcut `MasaustuKaydi` tabanını koruyun; gerekirse şu tiplere ayırın:

- `AppItem`
- `FolderItem`
- `ShortcutItem`
- `ToolItem`
- `WidgetItem`

Her item:

- immutable olmalı veya en azından dışarıya immutable snapshot dönmeli.
- stable `itemId` taşımalı.
- tek `containerType` + `containerId` taşımalı.
- persistence ve UI tarafından ortak kullanılmalı.

### 8.2 Repository

- Tek yazıcı: `LauncherModelRepository`.
- Tek serialization sırası: main-thread UI emirleri + arka plan persistence kuyruğu.
- Her mutation başarı/başarısızlık ve değişen item ID'lerini döndürmeli.
- V2 canonical kayıt ana SSOT olmalı.
- Legacy projeksiyon yalnız migration/restore/export sırasında yazılmalı.
- Şema sürümü ve migration testleri zorunlu olmalı.

### 8.3 UI state

- `LauncherDurumu` sabitlerini gerçek bir `HomeState` nesnesine dönüştürün.
- Activity ve controller aynı state'i okumalı; ayrı kopyalar tutmamalı.
- Overlay/popup/folder/drag durumları da aynı state modelinde temsil edilmeli.
- Activity yalnız lifecycle, view kurulumu ve callback bağlama yapmalı; iş mantığı coordinator/use-case'lere taşınmalı.

### 8.4 Sistem adaptörleri

PackageManager, LauncherApps, AppWidgetHost, AccessibilityService ve installer kodlarını UI'dan ayırın. Adaptörler geri çağırma geldiğinde domain use-case çağırmalı; doğrudan legacy preference yazmamalı.

---

## 9. Uygulama yol haritası

### Faz 0 - Tutarlılık ve kısa düzeltmeler

- `test.py` ve build test kapısını aynı test kümesine bağlayın.
- `--skip-tests` ile release üretimi engelleyin.
- README, SPEC ve `version.json` changelog'unu `2.9.40` ve güncel mimariyle eşitleyin.
- Build sonrası APK imza ve hash doğrulamasını açıkça çalıştırın.

### Faz 1 - Veri güvenliği

- Backup schema validation ve fail-closed import.
- Atomic file replace ve rollback.
- Persistence sonucunu kontrol eden repository API.
- V2 yükleme sonrası invariant doğrulaması.
- Bozuk/ilk kurulum/geçerli boş veri durumlarını ayırma.

### Faz 2 - Canonical repository geçişi

- `KlasorPenceresi`, `HizliEylemlerDiyalogu`, `AnaEkranActivity` ve `AyarlarActivity` içindeki masaüstü/dock/klasör yazımlarını repository'ye taşıyın.
- Legacy mutation API'lerini kaldırın veya repository'ye yönlendirin.
- Backup formatuna V2 canonical modeli ve schema version ekleyin.
- Legacy projeksiyonu salt okunur migration/export katmanına indirin.

### Faz 3 - Güvenlik ve olay sıralaması

- Merkezi `LaunchGate` ve tüm kısayol/gesture yollarını bağlayın.
- PIN hash + deneme sınırı.
- Paket olaylarını coalesce etme.
- Widget pending state'i kalıcı hâle getirme.

### Faz 4 - UI ve kalite

- `AnaEkranActivity` içinden home coordinator çıkarın.
- `HizliEylemlerDiyalogu` ve `AyarlarActivity` içindeki bağımsız bölümleri controller/helper'lara ayırın.
- Instrumented testler ve CI ekleyin.
- API 8, 21, 26, 33, 34+ cihazlarda regression matrisi oluşturun.

---

## 10. Kabul kriterleri

Bir sonraki sürüm öncesi şu koşulların doğrulanması önerilir:

- [ ] Bozuk şemalı yedek importu başarısız döner ve önceki yerel yedek değişmez.
- [ ] Yazma kesintisinde önceki yedek dosyası korunur.
- [ ] Kullanıcı eylemiyle V2 modeli sessizce sıfırlanmaz.
- [ ] Klasör oluşturma/çıkarma/silme tek repository transaction'ıyla tamamlanır.
- [ ] Kilitli uygulamaya hiçbir launcher başlatma yolu PIN'siz açılmaz.
- [ ] `python test.py` ve build test kapısı aynı testleri çalıştırır.
- [ ] Release build test atlamadan ve imza doğrulamasıyla üretilir.
- [ ] README, SPEC, manifest ve `version.json` sürüm bilgileri tutarlıdır.
- [ ] V2 migration round-trip testi tüm container türlerini korur.
- [ ] Bozuk masaüstü verisi otomatik ilk kurulum verisiyle ezilmez.

---

## 11. Sonuç

**Mimari planınız güçlü; kodunuz da plana doğru ciddi biçimde ilerliyor.** Önceki sürüme göre repository, model, render, asenkron yükleme, OTA, signing ve test kapısı belirgin şekilde iyileşti.

Şu anki en büyük risk “kötü temel” değil, **yarım kalmış geçiş**: yeni canonical model ile eski yazıcıların aynı veri üzerinde birlikte çalışması. Bu geçişi tamamlamak, aynı zamanda yedekleme ve uygulama kilidi risklerini kapatmak, projenin bir sonraki mimari aşaması için en yüksek getarili ve en düşük riskli yoldur.

**Önerilen sonraki tek hedef:** “Yeni özellik” değil; **veri kaybını önleyen, tek yazıcılı ve test edilmiş canonical model geçişi**.
