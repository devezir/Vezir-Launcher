package tests;

import com.vezir.launcher.arayuz.*;
import com.vezir.launcher.depo.*;
import com.vezir.launcher.model.*;
import com.vezir.launcher.sistem.*;
import com.vezir.launcher.yardimci.*;
import com.vezir.launcher.*;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * SahteBaglam (AyarBankasi.TestDepoSaglayici) kullanarak SharedPreferences bağımlı
 * Dock, Klasör Kapak Modu, Uygulama Kilidi ve AyarBankasi kalıcılık akışlarını JVM'de doğrular.
 */
public final class KalicilikVeGocTestleri {

    public interface Dogrulayici {
        void dogrula(String testAdi, boolean kosul);
    }

    private KalicilikVeGocTestleri() {}

    public static void calistir(Dogrulayici d) {
        System.out.println("\n[21/21] SahteBaglam ile Kalıcılık ve Depo Testleri:");
        File geciciKlasor = new File(System.getProperty("java.io.tmpdir"), "vezir_test_" + System.currentTimeMillis());
        SahteBaglam sahte = new SahteBaglam(geciciKlasor);
        AyarBankasi.setTestSaglayici(sahte);
        try {
            // 1. Kanonik Repository Dock kalıcı kayıt, ekleme ve silme
            MasaustuModelDeposu.dockKaydet(null, Arrays.asList("com.app.bir/Main", "com.app.iki/Main"));
            List<MasaustuKaydi> yuklenenDock = MasaustuModelDeposu.yukle(null).dockOgeleri();
            d.dogrula("Kalıcılık Dock: 2 öğe kaydedilip geri okundu", yuklenenDock.size() == 2);
            MasaustuModelDeposu.ogeKaldir(null, yuklenenDock.get(0).id, SuruklemeVerisi.KAYNAK_DOCK, 0, "com.app.bir/Main");
            d.dogrula("Kalıcılık Dock: Kaldırma sonrası 1 öğe kaldı",
                    MasaustuModelDeposu.yukle(null).dockOgeleri().size() == 1);

            // 1b. Versiyonlu JSON Zarf (schemaVersion=2), v1.0.25 çıplak dizi uyumluluğu ve karantina
            String zarfJson = MasaustuModelDeposu.durumdanJsonMetni(MasaustuModelDeposu.yukle(null));
            d.dogrula("Versiyonlu Zarf: schemaVersion=2 formatında serileştirilir",
                    zarfJson.contains("\"schemaVersion\":2") && zarfJson.contains("\"ogeler\":"));
            MasaustuModelDeposu.ModelDurumu eskiCiplak = MasaustuModelDeposu.jsonMetnindenDurum(
                    "[{\"id\":\"legacy_1\",\"pkg\":\"com.eski/Main\",\"x\":1,\"y\":2,\"sx\":1,\"sy\":1}]",
                    4, 6, 3, false);
            d.dogrula("Versiyonlu Zarf: v1.0.25 çıplak JSON dizisi sessizce okunur",
                    MasaustuModelDeposu.getSonYuklemeDurumu() == MasaustuModelDeposu.VERI_DURUMU_GECERLI
                            && !MasaustuModelDeposu.sonVeriBozukMu()
                            && eskiCiplak.masaustundeBul(0, "com.eski/Main") != null);

            AyarBankasi.putString(null, MasaustuModelDeposu.PREF_MODEL_V2_KLASIK, "bozuk_json_icerik");
            MasaustuModelDeposu.yukle(null);
            d.dogrula("Karantina Koruması: Bozuk JSON VERI_DURUMU_BOZUK işaretler ve karantinaya yedekler",
                    MasaustuModelDeposu.sonVeriBozukMu()
                            && "bozuk_json_icerik".equals(AyarBankasi.getString(
                                    null, "karantina_" + MasaustuModelDeposu.PREF_MODEL_V2_KLASIK, null)));
            MasaustuModelDeposu.v2ModeliniSifirla(null);
            MasaustuModelDeposu.parseDurumunuSifirla();

            // 2. KlasorKapakYoneticisi kalıcı istisna önceliği
            KlasorKapakYoneticisi.setGenelKapakModu(null, true);
            KlasorKapakYoneticisi.setKlasorKapakModu(null, "k_99", false);
            d.dogrula("Kalıcılık Kapak Modu: Genel açıkken klasöre özel kapatma kalıcı olur",
                    !KlasorKapakYoneticisi.isKlasorKapakModu(null, "k_99"));
            d.dogrula("Kalıcılık Kapak Modu: İstisnasız klasör genel ayarı izler",
                    KlasorKapakYoneticisi.isKlasorKapakModu(null, "k_100"));

            // 3. V2 model önbelleği sıfırlama (v2ModeliniSifirla)
            AyarBankasi.putString(null, MasaustuModelDeposu.PREF_MODEL_V2_KLASIK, "[{\"pkg\":\"x\"}]");
            MasaustuModelDeposu.v2ModeliniSifirla(null);
            d.dogrula("Kalıcılık V2 Sıfırlama: PREF_MODEL_V2_KLASIK temizlendi",
                    AyarBankasi.getString(null, MasaustuModelDeposu.PREF_MODEL_V2_KLASIK, null) == null);

            // 4. UygulamaKilidiYoneticisi kalıcı JSON kaydı
            UygulamaKilidiYoneticisi.pinBelirle(null, "1234");
            d.dogrula("UygulamaKilidiYoneticisi: PIN ayarlandı ve doğrulandı",
                    UygulamaKilidiYoneticisi.pinAyarliMi(null) && UygulamaKilidiYoneticisi.pinDogrula(null, "1234"));
            UygulamaKilidiYoneticisi.kilitle(null, "com.gizli.app");
            d.dogrula("UygulamaKilidiYoneticisi: Kilitlenen paket kalıcı olarak kilitli görünür",
                    UygulamaKilidiYoneticisi.kilitliMi(null, "com.gizli.app"));
            UygulamaKilidiYoneticisi.kilidiKaldir(null, "com.gizli.app");
            d.dogrula("UygulamaKilidiYoneticisi: Kilidi kaldırılan paket açılır",
                    !UygulamaKilidiYoneticisi.kilitliMi(null, "com.gizli.app"));

            // 5. Masaüstü Doluluk, Taşma ve Sınır Senaryoları
            System.out.println("\n[22/22] Masaüstü Doluluk, Taşma ve Sınır Senaryoları:");

            // 5a. V2 Klasör silinip masaüstüne dökülürken sayfa 0 doluysa (3x3 = 9 hücre) taşanlar Sayfa 2'ye akar
            MasaustuModelDeposu.ModelDurumu doluDurum = new MasaustuModelDeposu.ModelDurumu();
            doluDurum.toplamSayfa = 1;
            doluDurum.sutun = 3;
            doluDurum.satir = 3; // Minimum geçerli ızgara: 3x3 = 9 hücre
            String kDolu = MasaustuModelDeposu.bosKlasorOlusturBellek(doluDurum, 0, "DoluKlasor"); // (0,0)
            MasaustuModelDeposu.klasoreUygulamaEkleBellek(doluDurum, kDolu, "com.t1/Main");
            MasaustuModelDeposu.klasoreUygulamaEkleBellek(doluDurum, kDolu, "com.t2/Main");
            int idx = 1;
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (r == 0 && c == 0) continue;
                    doluDurum.ogeler.add(new MasaustuKaydi("d" + idx, MasaustuKaydi.TUR_UYGULAMA,
                            "com.d" + idx + "/Main", "D" + idx, MasaustuKaydi.CONTAINER_MASAUSTU, 0, c, r, 1, 1));
                    idx++;
                }
            }
            MasaustuModelDeposu.klasoruSilVeMasaustuneDokBellek(doluDurum, kDolu);
            d.dogrula("Dolu Sayfada Klasör Çözülmesi: İlk öğe boşalan (0,0)'ı alır, taşan 1 öğe Sayfa 2'ye geçer",
                    doluDurum.toplamSayfa == 2
                    && doluDurum.sayfaOgeleri(0).size() == 9
                    && doluDurum.sayfaOgeleri(1).size() == 1);

            // 5b. Çoklu hücreli Widget (2x1) varken dolu hücrelere simge yerleşemez
            MasaustuModelDeposu.ModelDurumu widgetDurum = new MasaustuModelDeposu.ModelDurumu();
            widgetDurum.sutun = 2;
            widgetDurum.satir = 2;
            widgetDurum.toplamSayfa = 1;
            widgetDurum.ogeler.add(new MasaustuKaydi("w_serit", MasaustuKaydi.TUR_ARAC, "arac:serit_arama", "",
                    MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 0, 2, 1));
            MasaustuKaydi cakisanOge = new MasaustuKaydi("app_cakisan", MasaustuKaydi.TUR_UYGULAMA, "com.cakisan/Main", "",
                    MasaustuKaydi.CONTAINER_MASAUSTU, 0, 1, 0, 1, 1);
            widgetDurum.ogeler.add(cakisanOge);
            MasaustuModelDeposu.butunlukDogrulaVeOnar(widgetDurum);
            d.dogrula("Widget Çarpışma Koruması: (1,0)'daki simge 2x1 widget altındaki boş satıra (y=1) kaydırılır",
                    cakisanOge.cellY == 1);

            // 5c. Izgara küçültme (4x4 -> 3x3) sonrası taşan öğeler yeni koordinatlara sığdırılır
            MasaustuModelDeposu.ModelDurumu kucultDurum = new MasaustuModelDeposu.ModelDurumu();
            kucultDurum.sutun = 4;
            kucultDurum.satir = 4;
            kucultDurum.ogeler.add(new MasaustuKaydi("s1", MasaustuKaydi.TUR_UYGULAMA, "com.s1/Main", "",
                    MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 0, 1, 1));
            MasaustuKaydi s2 = new MasaustuKaydi("s2", MasaustuKaydi.TUR_UYGULAMA, "com.s2/Main", "",
                    MasaustuKaydi.CONTAINER_MASAUSTU, 0, 3, 3, 1, 1);
            kucultDurum.ogeler.add(s2);
            MasaustuModelDeposu.izgaraSinirlariniUyarlaBellek(kucultDurum, 3, 3);
            d.dogrula("Izgara Küçültme: (3,3) koordinatındaki simge 3x3 sınırları içine (cx<3, cy<3) taşınır",
                    s2.cellX >= 0 && s2.cellX < 3 && s2.cellY >= 0 && s2.cellY < 3);

            // 5d. İki katmanlı modda PREF_OTOMATIK_MASAUSTUNE_EKLE varsayılanı true, kapatıldığında kalıcı false olur
            boolean varsayilanOtoEkle = AyarBankasi.getBoolean(null, PaketDegisimAlicisi.PREF_OTOMATIK_MASAUSTUNE_EKLE, true);
            AyarBankasi.putBoolean(null, PaketDegisimAlicisi.PREF_OTOMATIK_MASAUSTUNE_EKLE, false);
            boolean guncelOtoEkle = AyarBankasi.getBoolean(null, PaketDegisimAlicisi.PREF_OTOMATIK_MASAUSTUNE_EKLE, true);
            d.dogrula("Otomatik Masaüstüne Ekle: Varsayılan true, kapatılınca kalıcı false",
                    varsayilanOtoEkle && !guncelOtoEkle);

            // 5e. V2 Model Bütünlük: Sayfa 0 tamamen doluyken (3x3=9) fazladan eklenen sınır dışı öğe Sayfa 1'e değil mevcut sayfaya sıkışmaz/bozulmaz
            MasaustuModelDeposu.ModelDurumu tasmaDurum = new MasaustuModelDeposu.ModelDurumu();
            tasmaDurum.toplamSayfa = 1;
            tasmaDurum.sutun = 3;
            tasmaDurum.satir = 3;
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    tasmaDurum.ogeler.add(new MasaustuKaydi("f_" + r + "_" + c, MasaustuKaydi.TUR_UYGULAMA,
                            "com.f." + r + "." + c + "/Main", "F", MasaustuKaydi.CONTAINER_MASAUSTU, 0, c, r, 1, 1));
                }
            }
            // Sınır dışı 10. öğe (sayfa=0, cellX=0, cellY=3)
            tasmaDurum.ogeler.add(new MasaustuKaydi("f_extra", MasaustuKaydi.TUR_UYGULAMA,
                    "com.f.extra/Main", "Extra", MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 3, 1, 1));
            MasaustuModelDeposu.butunlukDogrulaVeOnar(tasmaDurum);
            d.dogrula("V2 Dolu Sayfa Bütünlük: Taşan 10. öğe sayfa sınırını bozmadan korunur veya taşınır",
                    tasmaDurum.ogeler.size() == 10);

            // 5f. İki katmanlı modda varsayılan sayfa doluysa sonraki sayfada boş yer bulma (Senaryo 1)
            MasaustuModelDeposu.ModelDurumu ikiKatmanDurum = new MasaustuModelDeposu.ModelDurumu();
            ikiKatmanDurum.sutun = 3;
            ikiKatmanDurum.satir = 3;
            ikiKatmanDurum.toplamSayfa = 2;
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    ikiKatmanDurum.ogeler.add(new MasaustuKaydi("s0_" + r + "_" + c, MasaustuKaydi.TUR_UYGULAMA,
                            "com.s0." + r + "." + c, "", MasaustuKaydi.CONTAINER_MASAUSTU, 0, c, r, 1, 1));
                }
            }
            MasaustuModelDeposu.masaustuneOgeEkleBellek(ikiKatmanDurum, 0, "com.yeni.bir/Main", 1, 1);
            MasaustuKaydi yeniBir = ikiKatmanDurum.masaustundeBul(1, "com.yeni.bir/Main");
            d.dogrula("Dolu Sayfa Sonraki Sayfaya Akış: Sayfa 0 doluysa Sayfa 1 (0,0) seçilir",
                    yeniBir != null && yeniBir.cellX == 0 && yeniBir.cellY == 0 && ikiKatmanDurum.toplamSayfa == 2);

            // 5g. İki katmanlı modda tüm sayfalar doluysa otomatik yeni sayfa açma (Senaryo 2)
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (r == 0 && c == 0) continue;
                    ikiKatmanDurum.ogeler.add(new MasaustuKaydi("s1_" + r + "_" + c, MasaustuKaydi.TUR_UYGULAMA,
                            "com.s1." + r + "." + c, "", MasaustuKaydi.CONTAINER_MASAUSTU, 1, c, r, 1, 1));
                }
            }
            MasaustuModelDeposu.masaustuneOgeEkleBellek(ikiKatmanDurum, 0, "com.yeni.iki/Main", 1, 1);
            MasaustuKaydi yeniIki = ikiKatmanDurum.masaustundeBul(2, "com.yeni.iki/Main");
            d.dogrula("Tüm Sayfalar Dolu Yeni Sayfa: Sayfa 2 (indeks 2) açılır ve toplam 3 sayfa olur",
                    yeniIki != null && yeniIki.cellX == 0 && yeniIki.cellY == 0 && ikiKatmanDurum.toplamSayfa == 3);

            // 5h. Sürükleme hedef modu kuralları (Klasörleme vs Widget Engeli)
            d.dogrula("Sürükleme Hedefi: Uygulama -> Uygulama klasörleme halkası (HEDEF_KLASOR)",
                    CellLayout.suruklemeHedefModuHesapla(false, false, true, false, false, false, false) == CellLayout.HEDEF_KLASOR);
            d.dogrula("Sürükleme Hedefi: Widget -> Widget bırakma engellenir (HEDEF_ENGELLI)",
                    CellLayout.suruklemeHedefModuHesapla(true, false, true, true, false, false, false) == CellLayout.HEDEF_ENGELLI);
            d.dogrula("Sürükleme Hedefi: Uygulama -> Widget bırakma engellenir (HEDEF_ENGELLI)",
                    CellLayout.suruklemeHedefModuHesapla(false, false, true, true, false, false, false) == CellLayout.HEDEF_ENGELLI);
            d.dogrula("Sürükleme Hedefi: Boş alana bırakma (HEDEF_BOS)",
                    CellLayout.suruklemeHedefModuHesapla(true, false, false, false, false, false, true) == CellLayout.HEDEF_BOS);

            // 5i. Widget seçici gruplama, sıralama ve arama filtresi testleri
            List<WidgetYoneticisi.EkranAraciOgesi> wOgeler = new ArrayList<WidgetYoneticisi.EkranAraciOgesi>();
            WidgetYoneticisi.EkranAraciOgesi w1 = new WidgetYoneticisi.EkranAraciOgesi();
            w1.paketAdi = "com.saat"; w1.uygulamaAdi = "Saat"; w1.aracAdi = "Dijital Saat";
            WidgetYoneticisi.EkranAraciOgesi w2 = new WidgetYoneticisi.EkranAraciOgesi();
            w2.paketAdi = "com.saat"; w2.uygulamaAdi = "Saat"; w2.aracAdi = "Analog Saat";
            WidgetYoneticisi.EkranAraciOgesi w3 = new WidgetYoneticisi.EkranAraciOgesi();
            w3.paketAdi = "com.hava"; w3.uygulamaAdi = "Hava Durumu"; w3.aracAdi = "Günlük Tahmin";
            wOgeler.add(w1);
            wOgeler.add(w2);
            wOgeler.add(w3);

            List<WidgetYoneticisi.WidgetGrubu> gruplar = WidgetYoneticisi.gruplaVeSirala(wOgeler);
            d.dogrula("Widget Gruplama: 3 widget 2 uygulama grubunda alfabetik sıralanır (Hava Durumu -> Saat)",
                    gruplar.size() == 2 && "Hava Durumu".equals(gruplar.get(0).uygulamaAdi)
                    && "Saat".equals(gruplar.get(1).uygulamaAdi)
                    && gruplar.get(1).widgetlar.size() == 2
                    && "Analog Saat".equals(gruplar.get(1).widgetlar.get(0).aracAdi));
            d.dogrula("Widget Arama Filtresi: Alt widget adıyla (Dijital) uygulama grubunu bulur",
                    WidgetYoneticisi.filtreleGruplar(gruplar, "dijital").size() == 1);
            d.dogrula("Widget İçi Filtre: Saat içinde 'analog' 1 sonuç döner",
                    WidgetYoneticisi.filtreleWidgetlar(gruplar.get(1).widgetlar, "analog").size() == 1);

            // 5j. Sürükleme kaldırma kuralı (Masaüstü/Dock gizlenir, Çekmece gizlenmez)
            d.dogrula("Sürükleme Kaldırma: Masaüstü ve Dock kaynağı gizlenir, Çekmece gizlenmez",
                    SuruklemeKontrolcusu.kaynakGorunumuGizlenmeliMi(SuruklemeVerisi.KAYNAK_MASAUSTU)
                    && SuruklemeKontrolcusu.kaynakGorunumuGizlenmeliMi(SuruklemeVerisi.KAYNAK_DOCK)
                    && !SuruklemeKontrolcusu.kaynakGorunumuGizlenmeliMi(SuruklemeVerisi.KAYNAK_CEKMECE));

            // 5k. Sistem widget'ları (widget:<id>) TUR_WIDGET olarak tanınır
            d.dogrula("Widget Izgara Modeli: widget:42 TUR_WIDGET olarak tanınır",
                    MasaustuKaydi.turBelirle("widget:42") == MasaustuKaydi.TUR_WIDGET);

            // 5l. DilYoneticisi: 11 dil + Sistem (12 seçenek) ve Locale dönüşümü
            d.dogrula("DilYoneticisi: 12 seçenek ve Locale dönüşümü doğru",
                    DilYoneticisi.DIL_KODLARI.length == 12
                            && DilYoneticisi.DIL_ADLARI.length == 12
                            && "en".equals(DilYoneticisi.localeOlustur("en").getLanguage())
                            && "tr".equals(DilYoneticisi.localeOlustur("tr").getLanguage())
                            && "zh".equals(DilYoneticisi.localeOlustur("zh-CN").getLanguage())
                            && "CN".equals(DilYoneticisi.localeOlustur("zh-CN").getCountry())
                            && DilYoneticisi.localeOlustur("") == null
                            && "Sistem Dili (Otomatik)".equals(DilYoneticisi.getDilAdi("bilinmeyen")));

            // 5m. Uygulama içi kısayol uzun basma tercihi (Ana Sayfa & Çekmece bağımsız) + null güvenliği
            boolean baslangicAktif = AyarBankasi.uzunBasmaOgesiAktifMi(null, true, "uygulama_kisayollari");
            AyarBankasi.setUzunBasmaDevreDisiOgeler(null, true, new HashSet<String>(Collections.singletonList("uygulama_kisayollari")));
            boolean masaustuKapali = !AyarBankasi.uzunBasmaOgesiAktifMi(null, true, "uygulama_kisayollari");
            boolean cekmeceHalaAcik = AyarBankasi.uzunBasmaOgesiAktifMi(null, false, "uygulama_kisayollari");
            d.dogrula("Uygulama Kısayolları Uzun Basma Ayarı: Ana Sayfa ve Çekmece bağımsız yönetilir",
                    baslangicAktif && masaustuKapali && cekmeceHalaAcik);
            d.dogrula("UygulamaKisayolYoneticisi: Null context güvenli ve boş liste döner",
                    UygulamaKisayolYoneticisi.kisayollariGetir(null, "com.example", 4).isEmpty()
                    && !UygulamaKisayolYoneticisi.kisayoluBaslat(null, null));

            // 5n. Ekran Aracı Ekle: Öncelikli uygulama (Tam Ekran) her zaman en üstte sabitlenir
            List<WidgetYoneticisi.EkranAraciOgesi> pOgeler = new ArrayList<WidgetYoneticisi.EkranAraciOgesi>();
            WidgetYoneticisi.EkranAraciOgesi pZaman = new WidgetYoneticisi.EkranAraciOgesi();
            pZaman.paketAdi = "com.zaman"; pZaman.uygulamaAdi = "Zaman"; pZaman.aracAdi = "Saat";
            WidgetYoneticisi.EkranAraciOgesi pAlarmB = new WidgetYoneticisi.EkranAraciOgesi();
            pAlarmB.paketAdi = "com.alarm"; pAlarmB.uygulamaAdi = "Alarmlar"; pAlarmB.aracAdi = "Beta Alarm";
            WidgetYoneticisi.EkranAraciOgesi pAlarmA = new WidgetYoneticisi.EkranAraciOgesi();
            pAlarmA.paketAdi = "com.alarm"; pAlarmA.uygulamaAdi = "Alarmlar"; pAlarmA.aracAdi = "Alpha Alarm";
            WidgetYoneticisi.EkranAraciOgesi pTe1 = new WidgetYoneticisi.EkranAraciOgesi();
            pTe1.paketAdi = "com.vezir.launcher"; pTe1.uygulamaAdi = "Tam Ekran"; pTe1.aracAdi = "Zebra Aracı";
            WidgetYoneticisi.EkranAraciOgesi pTe2 = new WidgetYoneticisi.EkranAraciOgesi();
            pTe2.paketAdi = "com.vezir.launcher"; pTe2.uygulamaAdi = "Tam Ekran"; pTe2.aracAdi = "El Feneri";
            pOgeler.add(pZaman);
            pOgeler.add(pAlarmB);
            pOgeler.add(pAlarmA);
            pOgeler.add(pTe1);
            pOgeler.add(pTe2);
            List<WidgetYoneticisi.WidgetGrubu> pGruplar = WidgetYoneticisi.gruplaVeSirala(pOgeler, "com.vezir.launcher");
            d.dogrula("Widget Öncelikli Sabitleme: Tam Ekran (0) -> Alarmlar (1) -> Zaman (2) ve iç sıralama korunur",
                    pGruplar.size() == 3
                    && "com.vezir.launcher".equals(pGruplar.get(0).paketAdi)
                    && pGruplar.get(0).dahiliGrup
                    && "Zebra Aracı".equals(pGruplar.get(0).widgetlar.get(0).aracAdi)
                    && "Alarmlar".equals(pGruplar.get(1).uygulamaAdi)
                    && !pGruplar.get(1).dahiliGrup
                    && "Alpha Alarm".equals(pGruplar.get(1).widgetlar.get(0).aracAdi)
                    && "Zaman".equals(pGruplar.get(2).uygulamaAdi));
            List<WidgetYoneticisi.WidgetGrubu> pArama = WidgetYoneticisi.filtreleGruplar(pGruplar, "fener");
            d.dogrula("Widget Öncelikli Arama: Dahili araç adıyla Tam Ekran grubu bulunur",
                    pArama.size() == 1 && "com.vezir.launcher".equals(pArama.get(0).paketAdi));

            // 5o. Yarı-Dinamik Ana Ekran Sayfaları (Varsayılan 1, Max 9, Veri Kayıpsız Silme & Sıralama)
            MasaustuModelDeposu.ModelDurumu sayfaModel = new MasaustuModelDeposu.ModelDurumu();
            d.dogrula("Sayfa Yönetimi: Yeni kurulum varsayılan toplamSayfa == 1",
                    sayfaModel.toplamSayfa == 1);
            d.dogrula("Sayfa Yönetimi: Tek sayfa varken silme reddedilir",
                    !MasaustuModelDeposu.sayfaSilBellek(sayfaModel, 0) && sayfaModel.toplamSayfa == 1);

            sayfaModel.sutun = 4;
            sayfaModel.satir = 6;
            int yeniS1 = MasaustuModelDeposu.sayfaEkleBellek(sayfaModel);
            int yeniS2 = MasaustuModelDeposu.sayfaEkleBellek(sayfaModel);
            d.dogrula("Sayfa Yönetimi: sayfaEkleBellek yeni indeksleri döner (1, 2 -> toplam 3)",
                    yeniS1 == 1 && yeniS2 == 2 && sayfaModel.toplamSayfa == 3);

            sayfaModel.ogeler.add(new MasaustuKaydi("p0", MasaustuKaydi.TUR_UYGULAMA, "com.a", "A",
                    MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 0, 1, 1));
            sayfaModel.ogeler.add(new MasaustuKaydi("p1", MasaustuKaydi.TUR_UYGULAMA, "com.b", "B",
                    MasaustuKaydi.CONTAINER_MASAUSTU, 1, 1, 1, 1, 1));
            sayfaModel.ogeler.add(new MasaustuKaydi("p2", MasaustuKaydi.TUR_UYGULAMA, "com.c", "C",
                    MasaustuKaydi.CONTAINER_MASAUSTU, 2, 2, 2, 1, 1));

            boolean takasOk = MasaustuModelDeposu.sayfaSirasiDegistirBellek(sayfaModel, 0, 2);
            d.dogrula("Sayfa Yönetimi: sayfaSirasiDegistirBellek öğeleri takas eder",
                    takasOk
                            && sayfaModel.idIleBul("p0").sayfa == 2
                            && sayfaModel.idIleBul("p2").sayfa == 0
                            && sayfaModel.idIleBul("p1").sayfa == 1);

            boolean silOk = MasaustuModelDeposu.sayfaSilBellek(sayfaModel, 1);
            d.dogrula("Sayfa Yönetimi: Dolu sayfa silinince öğeler kaybolmadan taşınır ve indeksler kayar",
                    silOk
                            && sayfaModel.toplamSayfa == 2
                            && sayfaModel.ogeler.size() == 3
                            && sayfaModel.idIleBul("p1").sayfa >= 0
                            && sayfaModel.idIleBul("p1").sayfa < 2
                            && sayfaModel.idIleBul("p0").sayfa == 1
                            && sayfaModel.idIleBul("p2").sayfa == 0);

            d.dogrula("Sayfa Yönetimi: Varsayılan sayfa silme/takas hesapları doğru",
                    MasaustuModelDeposu.varsayilanSayfaSilmeSonrasi(2, 1, 2) == 1
                            && MasaustuModelDeposu.varsayilanSayfaSilmeSonrasi(2, 2, 2) == 1
                            && MasaustuModelDeposu.varsayilanSayfaSilmeSonrasi(0, 1, 2) == 0
                            && MasaustuModelDeposu.varsayilanSayfaTakasSonrasi(0, 0, 2) == 2
                            && MasaustuModelDeposu.varsayilanSayfaTakasSonrasi(2, 0, 2) == 0
                            && MasaustuModelDeposu.varsayilanSayfaTakasSonrasi(1, 0, 2) == 1);

            MasaustuModelDeposu.ModelDurumu maxModel = new MasaustuModelDeposu.ModelDurumu();
            while (maxModel.toplamSayfa < MasaustuModelDeposu.MAKS_SAYFA_SAYISI) {
                MasaustuModelDeposu.sayfaEkleBellek(maxModel);
            }
            d.dogrula("Sayfa Yönetimi: MAKS_SAYFA_SAYISI (9) üstünde ekleme reddedilir",
                    maxModel.toplamSayfa == MasaustuModelDeposu.MAKS_SAYFA_SAYISI
                            && MasaustuModelDeposu.sayfaEkleBellek(maxModel) == -1);
        } finally {
            AyarBankasi.setTestSaglayici(null);
            diziniSil(geciciKlasor);
        }
    }

    private static void diziniSil(File f) {
        if (f == null || !f.exists()) return;
        File[] cocuklar = f.listFiles();
        if (cocuklar != null) {
            for (File c : cocuklar) {
                diziniSil(c);
            }
        }
        f.delete();
    }
}
