package tests;

import com.tamekran.launcher.arayuz.*;
import com.tamekran.launcher.depo.*;
import com.tamekran.launcher.model.*;
import com.tamekran.launcher.sistem.*;
import com.tamekran.launcher.yardimci.*;
import com.tamekran.launcher.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Tam Ekran - Birleşik V2 ItemInfo Modeli, Atomik Klasörleme ve Yardımcı Testleri
 */
public final class BirlesikModelTestleri {

    private BirlesikModelTestleri() {}

    public static void calistir(KalicilikVeGocTestleri.Dogrulayici d) {
        System.out.println("\n[20/20] Birleşik ItemInfo Modeli ve Atomik Klasörleme Testleri:");

        MasaustuModelDeposu.ModelDurumu durum = new MasaustuModelDeposu.ModelDurumu();
        durum.toplamSayfa = 2;
        durum.sutun = 4;
        durum.satir = 6;

        MasaustuKaydi appA = new MasaustuKaydi(
                "item_a", MasaustuKaydi.TUR_UYGULAMA,
                "com.example.a/com.example.a.Main", "Uygulama A",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 1, 1, 1, 1);
        MasaustuKaydi appB = new MasaustuKaydi(
                "item_b", MasaustuKaydi.TUR_UYGULAMA,
                "com.example.b/com.example.b.Main", "Uygulama B",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 2, 1, 1, 1);
        MasaustuKaydi appC = new MasaustuKaydi(
                "item_c", MasaustuKaydi.TUR_UYGULAMA,
                "com.example.c/com.example.c.Main", "Uygulama C",
                MasaustuKaydi.CONTAINER_MASAUSTU, 1, 0, 0, 1, 1);
        MasaustuKaydi appDock = new MasaustuKaydi(
                "item_dock", MasaustuKaydi.TUR_UYGULAMA,
                "com.example.d/com.example.d.Main", "Uygulama D",
                MasaustuKaydi.CONTAINER_DOCK, 0, 0, 0, 1, 1);

        durum.ogeler.add(appA);
        durum.ogeler.add(appB);
        durum.ogeler.add(appC);
        durum.ogeler.add(appDock);

        // 1. Aynı sayfa masaüstü -> masaüstü klasör oluşturma: sürüklenen öğe masaüstünde KALMAMALI
        String k1 = MasaustuModelDeposu.klasorOlusturVeBirlestirBellek(
                durum,
                "item_a", 0, "com.example.a/com.example.a.Main",
                "item_b", "com.example.b/com.example.b.Main",
                SuruklemeVerisi.KAYNAK_MASAUSTU, 0, null, "Araçlar");

        d.dogrula("Atomik Klasörleme: Yeni klasör ID üretildi", k1 != null && k1.length() > 0);
        d.dogrula("Atomik Klasörleme: Masaüstü sayfa 0'da yalnızca 1 öğe (yeni klasör) kaldı",
                durum.sayfaOgeleri(0).size() == 1 && durum.sayfaOgeleri(0).get(0).klasorMu());
        d.dogrula("Atomik Klasörleme: Sürüklenen uygulama B artık masaüstünde DEĞİL",
                durum.masaustundeBul(0, "com.example.b/com.example.b.Main") == null);
        d.dogrula("Atomik Klasörleme: Hedef uygulama A artık masaüstünde DEĞİL",
                durum.masaustundeBul(0, "com.example.a/com.example.a.Main") == null);
        d.dogrula("Atomik Klasörleme: Klasör içinde tam 2 öğe var (A ve B)",
                durum.klasorOgeleri(k1).size() == 2);
        d.dogrula("Atomik Klasörleme: Klasör hedefin (1,1) koordinatına yerleşti",
                durum.sayfaOgeleri(0).get(0).cellX == 1 && durum.sayfaOgeleri(0).get(0).cellY == 1);

        // 2. Bayat kaynakSayfa (0 verilse bile öğe aslında Sayfa 1'de) -> Mevcut klasöre ekleme
        boolean k1Eklendi = MasaustuModelDeposu.klasoreOgeTasiBellek(
                durum,
                k1,
                "item_c",
                "com.example.c/com.example.c.Main",
                SuruklemeVerisi.KAYNAK_MASAUSTU,
                0,
                null);
        d.dogrula("Atomik Klasöre Ekleme: Sayfa 1'deki C öğesi klasöre taşındı", k1Eklendi);
        d.dogrula("Atomik Klasöre Ekleme: Sayfa 1'de C artık kalmadı",
                durum.masaustundeBul(1, "com.example.c/com.example.c.Main") == null
                        && durum.sayfaOgeleri(1).isEmpty());
        d.dogrula("Atomik Klasöre Ekleme: Klasör içinde 3 öğe var",
                durum.klasorOgeleri(k1).size() == 3);

        // 3. Dock -> Mevcut klasöre taşıma (Dock'tan otomatik çıkmalı)
        boolean dockTasindi = MasaustuModelDeposu.klasoreOgeTasiBellek(
                durum,
                k1,
                "item_dock",
                "com.example.d/com.example.d.Main",
                SuruklemeVerisi.KAYNAK_DOCK,
                0,
                null);
        d.dogrula("Dock -> Klasör Taşıma: Başarılı", dockTasindi);
        d.dogrula("Dock -> Klasör Taşıma: Dock'ta artık D yok",
                durum.docktaBul("com.example.d/com.example.d.Main") == null);
        d.dogrula("Dock -> Klasör Taşıma: Klasör içinde 4 öğe var",
                durum.klasorOgeleri(k1).size() == 4);

        // 4. Klasörden Masaüstüne Çıkarma + Otomatik Çözülme (2 -> 1 öğe kalınca)
        MasaustuModelDeposu.masaustuneOgeTasiBellek(
                durum, "item_dock", "com.example.d/com.example.d.Main",
                SuruklemeVerisi.KAYNAK_KLASOR, 0, k1, 0, 3, 2, 1, 1);
        MasaustuModelDeposu.masaustuneOgeTasiBellek(
                durum, "item_c", "com.example.c/com.example.c.Main",
                SuruklemeVerisi.KAYNAK_KLASOR, 0, k1, 1, 2, 2, 1, 1);
        d.dogrula("Klasörden Çıkarma: Klasörde 2 öğe kaldı, klasör hala açık",
                durum.klasorOgeleri(k1).size() == 2 && durum.idIleBul("klasor:" + k1) != null);

        MasaustuModelDeposu.masaustuneOgeTasiBellek(
                durum, "item_b", "com.example.b/com.example.b.Main",
                SuruklemeVerisi.KAYNAK_KLASOR, 0, k1, 0, 0, 0, 1, 1);
        d.dogrula("Otomatik Çözülme: 1 öğe kalınca klasör silindi ve A masaüstüne döndü",
                durum.idIleBul("klasor:" + k1) == null
                        && durum.masaustundeBul(0, "com.example.a/com.example.a.Main") != null);
        d.dogrula("Otomatik Çözülme: Çözülen A klasörün (1,1) hücresini devraldı",
                appA.cellX == 1 && appA.cellY == 1 && appA.masaustundeMi());

        // 5. SuruklemeVerisi.withItemId() testi
        SuruklemeVerisi sv = new SuruklemeVerisi(
                new UygulamaBilgisi("A", "com.example.a", "", (android.graphics.drawable.Drawable) null),
                SuruklemeVerisi.KAYNAK_MASAUSTU, 0, 1, 1).withItemId("item_a");
        d.dogrula("SuruklemeVerisi.withItemId: itemId alanı taşınır", "item_a".equals(sv.itemId));

        // 6. KlasorKapakYoneticisi öncelik hiyerarşisi testleri
        Set<String> kapakAcik = new HashSet<String>(Arrays.asList("k_acik"));
        Set<String> kapakKapali = new HashSet<String>(Arrays.asList("k_kapali"));
        d.dogrula("KlasorKapakYoneticisi: Genel açıkken özel kapalı klasör false döner",
                !KlasorKapakYoneticisi.hesaplaKapakModu(true, kapakAcik, kapakKapali, "k_kapali"));
        d.dogrula("KlasorKapakYoneticisi: Genel açıkken istisnasız klasör true döner",
                KlasorKapakYoneticisi.hesaplaKapakModu(true, kapakAcik, kapakKapali, "k_diger"));
        d.dogrula("KlasorKapakYoneticisi: Genel kapalıyken özel açık klasör true döner",
                KlasorKapakYoneticisi.hesaplaKapakModu(false, kapakAcik, kapakKapali, "k_acik"));
        d.dogrula("KlasorKapakYoneticisi: Genel kapalıyken istisnasız klasör false döner",
                !KlasorKapakYoneticisi.hesaplaKapakModu(false, kapakAcik, kapakKapali, "k_diger"));

        // 7. Aynı uygulamadan masaüstünde 2+ kısayol varken tekil silme / dock'a taşıma / sayfaya taşıma testleri
        MasaustuModelDeposu.ModelDurumu cokluDurum = new MasaustuModelDeposu.ModelDurumu();
        cokluDurum.toplamSayfa = 2;
        cokluDurum.sutun = 4;
        cokluDurum.satir = 6;
        cokluDurum.dockLimit = 5;

        MasaustuKaydi kopya1 = new MasaustuKaydi(
                "dup_1", MasaustuKaydi.TUR_UYGULAMA,
                "com.example.dup/com.example.dup.Main", "Uygulama",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 0, 1, 1);
        MasaustuKaydi kopya2 = new MasaustuKaydi(
                "dup_2", MasaustuKaydi.TUR_UYGULAMA,
                "com.example.dup/com.example.dup.Main", "Uygulama",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 2, 0, 1, 1);
        cokluDurum.ogeler.add(kopya1);
        cokluDurum.ogeler.add(kopya2);

        MasaustuModelDeposu.butunlukDogrulaVeOnar(cokluDurum);
        d.dogrula("Çoklu Kısayol: Aynı sayfada aynı uygulamadan 2 kısayol korunur",
                cokluDurum.sayfaOgeleri(0).size() == 2);

        boolean tekSilindi = MasaustuModelDeposu.ogeKaldirBellek(
                cokluDurum, "dup_1", SuruklemeVerisi.KAYNAK_MASAUSTU, 0, "com.example.dup/com.example.dup.Main");
        d.dogrula("Çoklu Kısayol Tekil Silme: İşlem başarılı", tekSilindi);
        d.dogrula("Çoklu Kısayol Tekil Silme: Yalnızca dup_1 silindi, dup_2 masaüstünde kaldı",
                cokluDurum.sayfaOgeleri(0).size() == 1 && "dup_2".equals(cokluDurum.sayfaOgeleri(0).get(0).id));

        MasaustuModelDeposu.masaustuneOgeTasiBellek(
                cokluDurum, null, "com.example.dup/com.example.dup.Main",
                SuruklemeVerisi.KAYNAK_CEKMECE, 0, null, 0, 1, 0, 1, 1);
        d.dogrula("Çoklu Kısayol Çekmeceden Ekleme: Sayfada tekrar 2 kısayol oldu",
                cokluDurum.sayfaOgeleri(0).size() == 2);

        String ikinciId = null;
        for (MasaustuKaydi mk : cokluDurum.sayfaOgeleri(0)) {
            if (!"dup_2".equals(mk.id)) {
                ikinciId = mk.id;
                break;
            }
        }
        boolean dockaGitti = MasaustuModelDeposu.dockaOgeTasiBellek(
                cokluDurum, ikinciId, "com.example.dup/com.example.dup.Main",
                SuruklemeVerisi.KAYNAK_MASAUSTU, 0, null, 0);
        d.dogrula("Çoklu Kısayol -> Dock Taşıma: Başarılı", dockaGitti);
        d.dogrula("Çoklu Kısayol -> Dock Taşıma: Dock'ta 1 öğe var",
                cokluDurum.dockOgeleri().size() == 1);
        d.dogrula("Çoklu Kısayol -> Dock Taşıma: Masaüstündeki diğer kopya (dup_2) korundu",
                cokluDurum.sayfaOgeleri(0).size() == 1 && "dup_2".equals(cokluDurum.sayfaOgeleri(0).get(0).id));

        // 8. Uygulama kaldırma (Uninstall) tüm kopyaları (masaüstü + dock + klasör) atomik temizler
        MasaustuKaydi silKlasor = new MasaustuKaydi(
                "klasor:k_del", MasaustuKaydi.TUR_KLASOR,
                "klasor:k_del", "SilTest",
                MasaustuKaydi.CONTAINER_MASAUSTU, 1, 0, 0, 1, 1);
        MasaustuKaydi silIc1 = new MasaustuKaydi(
                "ic_1", MasaustuKaydi.TUR_UYGULAMA,
                "com.example.dup/com.example.dup.Main", "Dup",
                "k_del", 0, 0, 0, 1, 1);
        MasaustuKaydi silIc2 = new MasaustuKaydi(
                "ic_2", MasaustuKaydi.TUR_UYGULAMA,
                "com.example.kalan/com.example.kalan.Main", "Kalan",
                "k_del", 1, 0, 0, 1, 1);
        cokluDurum.ogeler.add(silKlasor);
        cokluDurum.ogeler.add(silIc1);
        cokluDurum.ogeler.add(silIc2);

        boolean tumuSilindi = MasaustuModelDeposu.paketTumKopyalariSilBellek(
                cokluDurum, "com.example.dup");
        d.dogrula("Paket Uninstall Temizliği: Tüm kopyalar silindi", tumuSilindi);
        d.dogrula("Paket Uninstall Temizliği: Masaüstü ve dockta kopya kalmadı",
                cokluDurum.masaustundeBul(0, "com.example.dup") == null
                        && cokluDurum.docktaBul("com.example.dup") == null);
        d.dogrula("Paket Uninstall Temizliği: Tek öğeye düşen klasör otomatik çözüldü",
                cokluDurum.idIleBul("klasor:k_del") == null
                        && cokluDurum.masaustundeBul(1, "com.example.kalan") != null);

        // 9. API 8 güvenli editorKaydet null koruması
        AyarBankasi.editorKaydet(null);
        d.dogrula("AyarBankasi.editorKaydet: Null editor ile güvenli", true);

        // 10. Geri Al (Undo) 2. kısayolu silmeden silineni eski hücresine geri yüklemeli
        MasaustuModelDeposu.ModelDurumu geriAlDurum = new MasaustuModelDeposu.ModelDurumu();
        geriAlDurum.toplamSayfa = 2;
        geriAlDurum.sutun = 4;
        geriAlDurum.satir = 6;
        geriAlDurum.ogeler.add(new MasaustuKaydi(
                "g_1", MasaustuKaydi.TUR_UYGULAMA,
                "com.example.app/com.example.app.Main", "App",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 0, 1, 1));
        geriAlDurum.ogeler.add(new MasaustuKaydi(
                "g_2", MasaustuKaydi.TUR_UYGULAMA,
                "com.example.app/com.example.app.Main", "App",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 2, 0, 1, 1));

        MasaustuModelDeposu.ogeKaldirBellek(
                geriAlDurum, "g_1", SuruklemeVerisi.KAYNAK_MASAUSTU, 0, "com.example.app/com.example.app.Main");
        d.dogrula("Geri Al Önkoşul: g_1 silindi, g_2 kaldı",
                geriAlDurum.sayfaOgeleri(0).size() == 1 && "g_2".equals(geriAlDurum.sayfaOgeleri(0).get(0).id));

        boolean geriYuklendi = MasaustuModelDeposu.ogeGeriYukleBellek(
                geriAlDurum, SuruklemeVerisi.KAYNAK_MASAUSTU, 0,
                "com.example.app/com.example.app.Main", 0, 0, 1, 1, null, null);
        d.dogrula("Geri Al: Öğe geri yüklendi", geriYuklendi);
        d.dogrula("Geri Al: Aynı sayfadaki 2. kısayol (g_2) silinmeden toplam 2 kısayol oluştu",
                geriAlDurum.sayfaOgeleri(0).size() == 2 && geriAlDurum.idIleBul("g_2") != null);

        // 11. UygulamaKilidiYoneticisi API 8 güvenli null kontrolleri
        d.dogrula("UygulamaKilidiYoneticisi: Null context ile boş set döner",
                UygulamaKilidiYoneticisi.kilitliPaketleriAl(null).isEmpty());
        d.dogrula("UygulamaKilidiYoneticisi: Null context ile kilitliMi false döner",
                !UygulamaKilidiYoneticisi.kilitliMi(null, "com.example.app"));
        UygulamaKilidiYoneticisi.kilitle(null, "com.example.app");
        UygulamaKilidiYoneticisi.kilidiKaldir(null, "com.example.app");
        d.dogrula("UygulamaKilidiYoneticisi: Null context kilitle/kilidiKaldir güvenli", true);

        // 12. GeriTusuYardimcisi null güvenliği
        GeriTusuYardimcisi.kaydet(null, null);
        d.dogrula("GeriTusuYardimcisi: Null activity ve runnable ile güvenli", true);

        // 13. BilesenCozumleyici.kimliktenCozumle DRY çözücü testi
        d.dogrula("BilesenCozumleyici.kimliktenCozumle: Null context ile güvenli",
                BilesenCozumleyici.kimliktenCozumle(null, "com.example.app", null, null) == null);

        // 14. PIN iteratif tuzlu SHA-256 (v3) özetleme ve v2/düz metin geriye dönük uyumluluk
        String pinHash = UygulamaKilidiYoneticisi.pinHashUret("abcdef1234567890", "2580");
        d.dogrula("PIN Hash: v3 formatında üretilir", pinHash.startsWith("v3:abcdef1234567890:"));
        d.dogrula("PIN Hash: Doğru PIN doğrulanır",
                UygulamaKilidiYoneticisi.pinHashDogrula(pinHash, "2580"));
        d.dogrula("PIN Hash: Yanlış PIN reddedilir",
                !UygulamaKilidiYoneticisi.pinHashDogrula(pinHash, "1234"));
        String eskiV2Hash = "v2:0011223344556677:" + sha256TekTest("0011223344556677:2580");
        d.dogrula("PIN Hash: Eski v2 özet geriye dönük doğrulanır",
                UygulamaKilidiYoneticisi.pinHashDogrula(eskiV2Hash, "2580")
                        && !UygulamaKilidiYoneticisi.pinHashDogrula(eskiV2Hash, "9999"));
        d.dogrula("PIN Hash: Eski düz metin PIN ile geriye dönük doğrulama çalışır",
                UygulamaKilidiYoneticisi.pinHashDogrula("4321", "4321"));

        // 15. OTA SHA-256 64-hex zorunlu doğrulama
        d.dogrula("OTA SHA-256: Boş/null/kısa/geçersiz hex reddedilir",
                !GuncellemeYoneticisi.sha256FormatGecerliMi(null)
                && !GuncellemeYoneticisi.sha256FormatGecerliMi("")
                && !GuncellemeYoneticisi.sha256FormatGecerliMi("abc123")
                && !GuncellemeYoneticisi.sha256FormatGecerliMi("zzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzz"));
        d.dogrula("OTA SHA-256: Geçerli 64-hex kabul edilir",
                GuncellemeYoneticisi.sha256FormatGecerliMi(
                        "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"));

        // 16. V2 Tek Yazar klasör yaşam döngüsü (oluştur -> ad değiştir -> çıkar -> sil ve masaüstüne dök)
        MasaustuModelDeposu.ModelDurumu kDurum = new MasaustuModelDeposu.ModelDurumu();
        kDurum.toplamSayfa = 2;
        kDurum.sutun = 4;
        kDurum.satir = 6;
        String kId = MasaustuModelDeposu.bosKlasorOlusturBellek(kDurum, 0, "Araçlar");
        d.dogrula("V2 Boş Klasör: Oluşturuldu", kId != null && kDurum.klasorKaydiBul(kId) != null);
        d.dogrula("V2 Klasör Adı: Değiştirildi",
                MasaustuModelDeposu.klasorAdiDegistirBellek(kDurum, kId, "Sistem")
                && "Sistem".equals(kDurum.klasorKaydiBul(kId).etiket));
        d.dogrula("V2 Klasöre Ekleme: 3 uygulama eklendi",
                MasaustuModelDeposu.klasoreUygulamaEkleBellek(kDurum, kId, "com.a/Main")
                && MasaustuModelDeposu.klasoreUygulamaEkleBellek(kDurum, kId, "com.b/Main")
                && MasaustuModelDeposu.klasoreUygulamaEkleBellek(kDurum, kId, "com.c/Main")
                && kDurum.klasorOgeleri(kId).size() == 3);
        int cikarSonuc = MasaustuModelDeposu.klasordenUygulamaCikarBellek(kDurum, kId, "com.c/Main");
        d.dogrula("V2 Klasörden Tekil Çıkarma: CIKARIM_NORMAL döner ve 2 öğe kalır",
                cikarSonuc == MasaustuKlasorDeposu.CIKARIM_NORMAL
                && kDurum.klasorOgeleri(kId).size() == 2
                && kDurum.masaustundeBul(0, "com.c/Main") != null);
        d.dogrula("V2 Klasör Silme: Klasör silindi ve kalan 2 uygulama masaüstüne döküldü",
                MasaustuModelDeposu.klasoruSilVeMasaustuneDokBellek(kDurum, kId)
                && kDurum.klasorKaydiBul(kId) == null
                && kDurum.sayfaOgeleri(0).size() == 3);

        // 17. V2 Çoklu Ekleme ile Klasör Oluşturma
        List<String> coklu = new ArrayList<String>();
        coklu.add("com.x/Main");
        coklu.add("com.y/Main");
        String ckId = MasaustuModelDeposu.klasorOlusturVeCokluEkleBellek(kDurum, 1, "Sosyal", coklu);
        d.dogrula("V2 Çoklu Klasör: 2 öğeli klasör sayfa 1'de oluşturuldu",
                ckId != null && kDurum.klasorKaydiBul(ckId) != null
                && kDurum.klasorKaydiBul(ckId).sayfa == 1
                && kDurum.klasorOgeleri(ckId).size() == 2);

        // 18. Ekran Süresi Biçimlendirme & Null Güvenlik Kontrolleri
        d.dogrula("KullanimSayaci.sureBicimlendir: Saat/dakika biçimlendirme doğru",
                "".equals(KullanimSayaci.sureBicimlendir(0L))
                && "< 1 dk".equals(KullanimSayaci.sureBicimlendir(30000L))
                && "15 dk".equals(KullanimSayaci.sureBicimlendir(900000L))
                && "1 sa 30 dk".equals(KullanimSayaci.sureBicimlendir(5400000L)));
        d.dogrula("AyarBankasi & OzelSimgeYoneticisi: Null context güvenli",
                AyarBankasi.isCekmeceSekmeleriGoster(null)
                && AyarBankasi.uzunBasmaOgesiAktifMi(null, "adlandir")
                && AyarBankasi.uzunBasmaOgesiAktifMi(null, false, "gizle")
                && OzelSimgeYoneticisi.ozelSimgeKaydiAl(null, "a/b", "a") == null);

        // 19. UyumYardimcisi Token Çözücüleri & HizliEylemlerDiyalogu WeakReference Popup Güvenliği
        d.dogrula("UyumYardimcisi: Null context renkAl/drawableAl güvenli",
                UyumYardimcisi.renkAl(null, 0) == 0 && UyumYardimcisi.drawableAl(null, 0) == null);
        HizliEylemlerDiyalogu.kapatAktifPopup();
        d.dogrula("HizliEylemlerDiyalogu: Popupsuz durumda aktifPopupAcikMi() == false",
                !HizliEylemlerDiyalogu.aktifPopupAcikMi());
    }

    private static String sha256TekTest(String girdi) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] ozet = md.digest(girdi.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder(ozet.length * 2);
            for (byte b : ozet) {
                sb.append(String.format("%02x", b & 0xff));
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }
}
