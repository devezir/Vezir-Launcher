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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Faz 4: Güvenlik sınırları, yardımcı altyapı sınıfları, ayar yöneticileri ve V2 klasör yaşam döngüsü testleri.
 */
public final class GuvenlikVeAltyapiTestleri {

    private GuvenlikVeAltyapiTestleri() {}

    public static void calistir(KalicilikVeGocTestleri.Dogrulayici d) {
        System.out.println("\n[24/24] Güvenlik, Altyapı ve Yöneticiler Testleri:");

        // 1. BasitMetinDinleyici null güvenliği ve çağrım akışı
        final String[] yakalanan = new String[1];
        BasitMetinDinleyici dinleyici = new BasitMetinDinleyici() {
            @Override
            protected void onMetinDegisti(String metin) {
                yakalanan[0] = metin;
            }
        };
        dinleyici.beforeTextChanged("a", 0, 1, 1);
        dinleyici.onTextChanged("ab", 0, 1, 2);
        dinleyici.afterTextChanged(null);
        d.dogrula("BasitMetinDinleyici: null Editable -> boş String", "".equals(yakalanan[0]));

        // 2. DilYoneticisi & MetinYardimcisi & AlfabeIndeksYardimcisi
        d.dogrula("DilYoneticisi: 'en' -> English locale", "en".equals(DilYoneticisi.localeOlustur("en").getLanguage()));
        d.dogrula("DilYoneticisi: 'tr' -> Türkçe locale", "tr".equals(DilYoneticisi.localeOlustur("tr").getLanguage()));
        d.dogrula("DilYoneticisi: Sistem dili boşsa null locale döner", DilYoneticisi.localeOlustur("") == null);
        d.dogrula("DilYoneticisi: Null context güvenli varsayılan dil kodu döner", "".equals(DilYoneticisi.getSeciliDilKodu(null)));
        d.dogrula("DilYoneticisi: Dil adı çözümlemesi boş değil", DilYoneticisi.getDilAdi("tr") != null && DilYoneticisi.getDilAdi("tr").length() > 0);

        d.dogrula("MetinYardimcisi: Türkçe I/İ küçültme", "ışık".equals(MetinYardimcisi.kucult("IŞIK")) && "i".equals(MetinYardimcisi.kucult("İ")));
        d.dogrula("MetinYardimcisi: Türkçe büyütme", "ŞİŞLİ".equals(MetinYardimcisi.buyut("şişli")));
        d.dogrula("MetinYardimcisi: Türkçe karakter normalizasyonu", "cgosiu".equals(MetinYardimcisi.turkceNormalize("çğöşıü")));
        d.dogrula("MetinYardimcisi: icerirMi büyük/küçük duyarsız eşleşmesi", MetinYardimcisi.icerirMi("Çağrı Ayarları", "çağrı"));
        d.dogrula("AlfabeIndeksYardimcisi: 'A' ile başlar ve '#' ile biter",
                AlfabeIndeksYardimcisi.ALFABE.length >= 28
                        && "A".equals(AlfabeIndeksYardimcisi.ALFABE[0])
                        && "#".equals(AlfabeIndeksYardimcisi.ALFABE[AlfabeIndeksYardimcisi.ALFABE.length - 1]));

        // 4. DinamikSimgeYoneticisi
        d.dogrula("DinamikSimgeYoneticisi: Google Takvim tanınır", DinamikSimgeYoneticisi.takvimUygulamasiMi("com.google.android.calendar"));
        d.dogrula("DinamikSimgeYoneticisi: Sıradan uygulama tanınmaz", !DinamikSimgeYoneticisi.takvimUygulamasiMi("com.whatsapp"));
        DinamikSimgeYoneticisi.onbellegiTemizle();
        d.dogrula("DinamikSimgeYoneticisi: onbellegiTemizle güvenli çalışır", true);

        // 5. Statik sabit listeler ve null-context varsayılanları
        d.dogrula("AramaMotoruYoneticisi: MOTOR_ISIMLERI >= 5 motor ve null güvenlik",
                AramaMotoruYoneticisi.MOTOR_ISIMLERI.length >= 5
                        && AramaMotoruYoneticisi.getAktifMotor(null) == AramaMotoruYoneticisi.MOTOR_YEREL);
        d.dogrula("YaziStiliYoneticisi: Varsayılan stil/boyut null-güvenli",
                YaziStiliYoneticisi.getYaziStili(null) == YaziStiliYoneticisi.STIL_NORMAL
                        && YaziStiliYoneticisi.getYaziBoyutu(null) == YaziStiliYoneticisi.BOYUT_STANDART);
        d.dogrula("DockArkaPlanYoneticisi: Null context STIL_KAYAN_HAP döner",
                DockArkaPlanYoneticisi.getStil(null) == DockArkaPlanYoneticisi.STIL_KAYAN_HAP);
        d.dogrula("SallamaAlgilayici: SALLAMA_EYLEM_METINLERI >= 7 eylem",
                SallamaAlgilayici.SALLAMA_EYLEM_METINLERI.length >= 7
                        && SallamaAlgilayici.getSallamaEylemMetinleri(null).length == SallamaAlgilayici.SALLAMA_EYLEM_METINLERI.length);
        d.dogrula("CekmeceSiralamasi: Null context SIRALAMA_A_TO_Z döner",
                CekmeceSiralamasi.getSiralamaTuru(null) == CekmeceSiralamasi.SIRALAMA_A_TO_Z);
        d.dogrula("KullanimSayaci: sureBicimlendir(90dk) ve null sayaç = 0",
                KullanimSayaci.sureBicimlendir(90L * 60L * 1000L).contains("1")
                        && KullanimSayaci.getKullanimSayisi(null, "com.test") == 0);
        d.dogrula("OzelEtiketYoneticisi: Null context varsayılan etiketi korur",
                "Telefon".equals(OzelEtiketYoneticisi.getEtiket(null, "com.android.dialer", "Telefon")));
        d.dogrula("OzelSimgeYoneticisi: Null context güvenli null/boş döner",
                OzelSimgeYoneticisi.getOzelPaket(null, "com.test") == null
                        && OzelSimgeYoneticisi.ozelSimgeleriYukle(null).isEmpty());
        d.dogrula("KategoriYoneticisi: Null context yerleşik kategorileri içerir",
                KategoriYoneticisi.getKategoriler(null).contains(KategoriYoneticisi.KAT_TUMU));

        // 6. CekmeceSiralamasi null context güvenli çıkış (saf bellek)
        List<UygulamaBilgisi> sirali = new ArrayList<UygulamaBilgisi>();
        sirali.add(new UygulamaBilgisi("Zebra", "com.test.z", "Main", null));
        sirali.add(new UygulamaBilgisi("Alpha", "com.test.a", "Main", null));
        CekmeceSiralamasi.sirala(null, sirali);
        d.dogrula("CekmeceSiralamasi: Null context çökmez ve listeyi korur", "Zebra".equals(sirali.get(0).etiket));

        // 7. SahteBaglam üzerinden HareketYoneticisi + V2 klasör yaşam döngüsü kalıcılığı
        File gecici = new File(System.getProperty("java.io.tmpdir"), "tamekran_altyapi_test_" + System.currentTimeMillis());
        SahteBaglam sahte = new SahteBaglam(gecici);
        AyarBankasi.setTestSaglayici(sahte);
        try {
            HareketYoneticisi.eylemiKaydet(null, HareketYoneticisi.PREF_HAREKET_CIFT_TIK, HareketYoneticisi.EYLEM_FENER);
            d.dogrula("HareketYoneticisi: Çift dokunma eylemi kalıcı",
                    HareketYoneticisi.eylemiAl(null, HareketYoneticisi.PREF_HAREKET_CIFT_TIK, HareketYoneticisi.EYLEM_YOK) == HareketYoneticisi.EYLEM_FENER);

            String kId1 = MasaustuModelDeposu.bosKlasorOlustur(null, 0, "Oyunlar");
            MasaustuModelDeposu.klasoreUygulamaEkle(null, kId1, "com.game.one");
            MasaustuModelDeposu.klasoreUygulamaEkle(null, kId1, "com.game.two");
            boolean dokuldu = MasaustuModelDeposu.klasoruSilVeMasaustuneDok(null, kId1);
            MasaustuModelDeposu.ModelDurumu dokSonrasi = MasaustuModelDeposu.yukle(null);
            d.dogrula("MasaustuModelDeposu V2: klasoruSilVeMasaustuneDok öğeleri masaüstüne döker",
                    dokuldu && dokSonrasi.klasorKaydiBul(kId1) == null
                            && dokSonrasi.masaustundeBul(0, "com.game.one") != null
                            && dokSonrasi.masaustundeBul(0, "com.game.two") != null);

            String kId2 = MasaustuModelDeposu.klasorOlusturVeCokluEkle(
                    null, 1, "Araçlar", Arrays.asList("com.util.a", "com.util.b", "com.util.c"));
            int cikarSonuc = MasaustuModelDeposu.klasordenUygulamaCikar(null, kId2, "com.util.a");
            d.dogrula("MasaustuModelDeposu V2: 3->2 öğe çıkarımı CIKARIM_NORMAL döner",
                    cikarSonuc == MasaustuKlasorDeposu.CIKARIM_NORMAL
                            && MasaustuModelDeposu.yukle(null).klasorOzetleri().size() == 1);
            boolean silindi = MasaustuModelDeposu.klasorSil(null, kId2);
            MasaustuModelDeposu.ModelDurumu silSonrasi = MasaustuModelDeposu.yukle(null);
            d.dogrula("MasaustuModelDeposu V2: klasorSil klasörü ve tüm içeriğini atomik siler",
                    silindi && silSonrasi.klasorKaydiBul(kId2) == null
                            && silSonrasi.klasorOgeleri(kId2).isEmpty());

            // 8. SahteBaglam üzerinden 15 ayar/veri yöneticisi kalıcılığı (Faz B)
            TemaYoneticisi.setVurguRengi(null, TemaYoneticisi.RENK_MAVI);
            d.dogrula("TemaYoneticisi: Vurgu rengi SahteBaglam'da kalıcı",
                    TemaYoneticisi.getVurguRengi(null) == TemaYoneticisi.RENK_MAVI);

            DilYoneticisi.setSeciliDilKodu(null, "en");
            d.dogrula("DilYoneticisi: Seçili dil kodu SahteBaglam'da kalıcı",
                    "en".equals(DilYoneticisi.getSeciliDilKodu(null)));

            AramaMotoruYoneticisi.setAktifMotor(null, AramaMotoruYoneticisi.MOTOR_DUCKDUCKGO);
            d.dogrula("AramaMotoruYoneticisi: Arama motoru SahteBaglam'da kalıcı",
                    AramaMotoruYoneticisi.getAktifMotor(null) == AramaMotoruYoneticisi.MOTOR_DUCKDUCKGO);

            YaziStiliYoneticisi.setYaziBoyutu(null, YaziStiliYoneticisi.BOYUT_BUYUK);
            YaziStiliYoneticisi.setYaziStili(null, YaziStiliYoneticisi.STIL_KALIN);
            YaziStiliYoneticisi.setMetinGolgesi(null, false);
            d.dogrula("YaziStiliYoneticisi: Boyut/stil/gölge SahteBaglam'da kalıcı",
                    YaziStiliYoneticisi.getYaziBoyutu(null) == YaziStiliYoneticisi.BOYUT_BUYUK
                            && YaziStiliYoneticisi.getYaziStili(null) == YaziStiliYoneticisi.STIL_KALIN
                            && !YaziStiliYoneticisi.getMetinGolgesi(null));

            DockArkaPlanYoneticisi.setDockStili(null, DockArkaPlanYoneticisi.STIL_UST_CIZGI);
            d.dogrula("DockArkaPlanYoneticisi: Dock stili SahteBaglam'da kalıcı",
                    DockArkaPlanYoneticisi.getDockStili(null) == DockArkaPlanYoneticisi.STIL_UST_CIZGI);

            CekmeceSiralamasi.setSiralamaTuru(null, CekmeceSiralamasi.SIRALAMA_Z_TO_A);
            d.dogrula("CekmeceSiralamasi: Sıralama türü SahteBaglam'da kalıcı",
                    CekmeceSiralamasi.getSiralamaTuru(null) == CekmeceSiralamasi.SIRALAMA_Z_TO_A);

            KullanimSayaci.uygulamayiBaslatti(null, "com.test.sayac");
            KullanimSayaci.uygulamayiBaslatti(null, "com.test.sayac");
            d.dogrula("KullanimSayaci: Kullanım sayısı artırılır ve kalıcı",
                    KullanimSayaci.getKullanimSayisi(null, "com.test.sayac") == 2);

            OzelEtiketYoneticisi.setEtiket(null, "com.test.app/Main", "Özel Ad");
            d.dogrula("OzelEtiketYoneticisi: Bileşen ve paket eşlemesi kalıcı",
                    "Özel Ad".equals(OzelEtiketYoneticisi.getEtiket(null, "com.test.app", "Varsayılan")));

            OzelSimgeYoneticisi.setOzelPaket(null, "com.test.app", "com.icon.pack");
            d.dogrula("OzelSimgeYoneticisi: Özel simge paketi kalıcı",
                    "com.icon.pack".equals(OzelSimgeYoneticisi.getOzelPaket(null, "com.test.app")));

            KategoriYoneticisi.kategoriEkle(null, "İş");
            KategoriYoneticisi.kategoriAta(null, "com.test.work", "İş");
            UygulamaBilgisi isApp = new UygulamaBilgisi("İş App", "com.test.work", "Main", null);
            d.dogrula("KategoriYoneticisi: Özel kategori eklenir ve atanır",
                    KategoriYoneticisi.getKategoriler(null).contains("İş")
                            && "İş".equals(KategoriYoneticisi.getKategori(null, isApp)));
            KategoriYoneticisi.kategoriYenidenAdlandir(null, "İş", "Ofis");
            d.dogrula("KategoriYoneticisi: Yeniden adlandırma uygulama atamasını taşır",
                    "Ofis".equals(KategoriYoneticisi.getKategori(null, isApp)));
            KategoriYoneticisi.kategoriSil(null, "Ofis");
            d.dogrula("KategoriYoneticisi: Kategori silinince liste temizlenir",
                    !KategoriYoneticisi.getKategoriler(null).contains("Ofis"));

            GuvenliAlanYoneticisi.kaydet(null, 12, 16, 14, 20);
            d.dogrula("GuvenliAlanYoneticisi: Kenar boşlukları SahteBaglam'da kalıcı",
                    GuvenliAlanYoneticisi.getSol(null) == 12
                            && GuvenliAlanYoneticisi.getUst(null) == 16
                            && GuvenliAlanYoneticisi.getSag(null) == 14
                            && GuvenliAlanYoneticisi.getAlt(null) == 20);

            SimgeNormalizasyonYoneticisi.setNormalizasyonAktif(null, true);
            SimgeNormalizasyonYoneticisi.setSimgeSekli(null, SimgeNormalizasyonYoneticisi.SEKIL_KARE);
            d.dogrula("SimgeNormalizasyonYoneticisi: Şekil ve normalizasyon kalıcı",
                    SimgeNormalizasyonYoneticisi.isNormalizasyonAktif(null)
                            && SimgeNormalizasyonYoneticisi.getSimgeSekli(null) == SimgeNormalizasyonYoneticisi.SEKIL_KARE);

            SimgeKaydirmaYoneticisi.setKaydirmaEylemi(null, "com.test.swipe",
                    SimgeKaydirmaYoneticisi.EYLEM_UYGULAMA, "com.hedef", "Hedef");
            SimgeKaydirmaYoneticisi.KaydirmaBilgisi kayBilgi =
                    SimgeKaydirmaYoneticisi.getKaydirmaEylemi(null, "com.test.swipe");
            d.dogrula("SimgeKaydirmaYoneticisi: Yukarı kaydırma eylemi kalıcı",
                    kayBilgi.eylemTuru == SimgeKaydirmaYoneticisi.EYLEM_UYGULAMA
                            && "com.hedef".equals(kayBilgi.hedefPaket));

            MasaustuModelDeposu.dockKaydet(null, Arrays.asList("com.d1/Main", "com.d2/Main"));
            d.dogrula("MasaustuModelDeposu: Dock başlatılır ve öğeler kalıcı",
                    MasaustuModelDeposu.isDockBaslatildi(null)
                            && MasaustuModelDeposu.docktaVarMi(null, "com.d1/Main")
                            && MasaustuModelDeposu.yukle(null).dockOgeleri().size() == 2);

            boolean ksEklendi = KisayolYoneticisi.pinnedKisayolKaydet(
                    null, "com.sc", "id1", "Hızlı", "https://example.com", null, 0);
            List<KisayolYoneticisi.KisayolBilgisi> ksListe = KisayolYoneticisi.tumKisayollariYukle(null);
            d.dogrula("KisayolYoneticisi: Pinned kısayol kaydedilir ve okunur",
                    ksEklendi && ksListe.size() == 1 && "Hızlı".equals(ksListe.get(0).ad));
            KisayolYoneticisi.kisayolSil(null, ksListe.get(0).id);
            d.dogrula("KisayolYoneticisi: kisayolSil kaydı kaldırır",
                    KisayolYoneticisi.tumKisayollariYukle(null).isEmpty());

            // 9. UygulamaKilidiYoneticisi v2 -> v3 otomatik yükseltme ve kilitleme (Faz B.2)
            android.content.SharedPreferences kilitSp = sahte.getAyarlar(AyarBankasi.PREF_KILIT_DOSYA);
            String v2Kayit = "v2:0011223344556677:" + sha256Hex("0011223344556677:2580");
            AyarBankasi.editorKaydet(kilitSp.edit().putString("guvenlik_pin_kodu", v2Kayit));
            boolean v2Dogrulandi = UygulamaKilidiYoneticisi.pinDogrula(null, "2580");
            String yukseltilmisPin = kilitSp.getString("guvenlik_pin_kodu", "");
            d.dogrula("UygulamaKilidiYoneticisi: v2 PIN doğrulamada otomatik v3 KDF'e yükseltilir",
                    v2Dogrulandi && yukseltilmisPin.startsWith("v3:")
                            && UygulamaKilidiYoneticisi.pinDogrula(null, "2580"));

            for (int i = 0; i < 5; i++) {
                UygulamaKilidiYoneticisi.pinDogrula(null, "0000");
            }
            d.dogrula("UygulamaKilidiYoneticisi: 5 hatalı denemede geçici kilit devreye girer",
                    UygulamaKilidiYoneticisi.kalanKilitlemeSuresiMs(null) > 0L
                            && !UygulamaKilidiYoneticisi.pinDogrula(null, "2580"));

            UygulamaKilidiYoneticisi.pinSifirla(null);
            d.dogrula("UygulamaKilidiYoneticisi: pinSifirla PIN kaydını temizler",
                    !UygulamaKilidiYoneticisi.pinAyarliMi(null));

            // 10. Faz C V2 Tek Yazıcı (Izgara uyarlama, tek katman serpme ve senkronizasyon)
            MasaustuModelDeposu.ModelDurumu uyarDurum = new MasaustuModelDeposu.ModelDurumu();
            uyarDurum.sutun = 5;
            uyarDurum.satir = 6;
            uyarDurum.ogeler.add(new MasaustuKaydi(
                    "u_tasan", MasaustuKaydi.TUR_WIDGET, "widget:1", "W",
                    MasaustuKaydi.CONTAINER_MASAUSTU, 0, 3, 4, 4, 3));
            boolean uyarlandi = MasaustuModelDeposu.izgaraSinirlariniUyarlaBellek(uyarDurum, 3, 4);
            MasaustuKaydi uyarlananOge = uyarDurum.idIleBul("u_tasan");
            d.dogrula("MasaustuModelDeposu V2: izgaraSinirlariniUyarlaBellek span ve koordinatları sınırlar",
                    uyarlandi && uyarlananOge != null
                            && uyarlananOge.spanX == 3 && uyarlananOge.spanY == 3
                            && uyarlananOge.cellX == 0 && uyarlananOge.cellY == 1);

            MasaustuModelDeposu.ModelDurumu serpDurum = new MasaustuModelDeposu.ModelDurumu();
            serpDurum.sutun = 2;
            serpDurum.satir = 2; // Sayfa kapasitesi = 4
            serpDurum.tekKatmanModu = true;
            List<UygulamaBilgisi> serpilecekUyg = Arrays.asList(
                    new UygulamaBilgisi("A1", "com.s.a1", "Main", null),
                    new UygulamaBilgisi("A2", "com.s.a2", "Main", null),
                    new UygulamaBilgisi("Gizli", "com.s.gizli", "Main", null),
                    new UygulamaBilgisi("A3", "com.s.a3", "Main", null),
                    new UygulamaBilgisi("A4", "com.s.a4", "Main", null),
                    new UygulamaBilgisi("A5", "com.s.a5", "Main", null));
            boolean serpildi = MasaustuModelDeposu.tumUygulamalariMasaustuneSerpBellek(
                    serpDurum, serpilecekUyg, Arrays.asList("com.s.gizli"));
            d.dogrula("MasaustuModelDeposu V2: tumUygulamalariMasaustuneSerpBellek gizliyi atlar ve sayfalara böler",
                    serpildi && serpDurum.toplamSayfa == 2
                            && serpDurum.sayfaOgeleri(0).size() == 4
                            && serpDurum.sayfaOgeleri(1).size() == 1);

            String kSerp = MasaustuModelDeposu.bosKlasorOlusturBellek(serpDurum, 1, "Klasör");
            MasaustuModelDeposu.klasoreUygulamaEkleBellek(serpDurum, kSerp, "com.s.klasorde/Main");
            List<UygulamaBilgisi> guncelListe = new ArrayList<UygulamaBilgisi>(serpilecekUyg);
            guncelListe.add(new UygulamaBilgisi("Klasördeki", "com.s.klasorde", "Main", null));
            guncelListe.add(new UygulamaBilgisi("Yeni", "com.s.yeni", "Main", null));
            boolean senkron = MasaustuModelDeposu.tekKatmanSenkronizeEtBellek(
                    serpDurum, guncelListe, Arrays.asList("com.s.gizli"));
            d.dogrula("MasaustuModelDeposu V2: tekKatmanSenkronizeEtBellek klasördekini tekrar eklemez, yeniyi yerleştirir",
                    senkron && serpDurum.masaustundeBul(1, "com.s.yeni/Main") != null
                            && serpDurum.masaustundeBul(1, "com.s.klasorde/Main") == null);

            boolean koordinatEklendi = MasaustuModelDeposu.masaustuneOgeEkleBellek(
                    serpDurum, 1, "kisayol:test_1", 1, 1, 1, 1);
            MasaustuKaydi ksKayit = serpDurum.masaustundeBul(1, "kisayol:test_1");
            d.dogrula("MasaustuModelDeposu V2: masaustuneOgeEkleBellek hedef koordinata yerleştirir",
                    koordinatEklendi && ksKayit != null && ksKayit.cellX == 1 && ksKayit.cellY == 1);

            // 11. Faz E Work Profile (#work) bileşen kimliği ve eşleme izolasyonu
            UygulamaBilgisi kisiselMail = new UygulamaBilgisi("Posta", "com.corp.mail", "Main", null);
            UygulamaBilgisi isMail = new UygulamaBilgisi("Posta (İş)", "com.corp.mail", "Main", null);
            isMail.isProfiliMi = true;
            d.dogrula("Work Profile: Bileşen kimliği #work sonekiyle ayrılır",
                    "com.corp.mail/Main".equals(kisiselMail.getBilesenKimligi())
                            && "com.corp.mail/Main#work".equals(isMail.getBilesenKimligi()));
            d.dogrula("Work Profile: Kişisel ve iş kopyası aynı bileşen sayılmaz",
                    !UygulamaBilgisi.bilesenEslesiyorMu("com.corp.mail/Main", "com.corp.mail/Main#work")
                            && UygulamaBilgisi.bilesenEslesiyorMu("com.corp.mail/Main#work", "com.corp.mail/Main#work")
                            && UygulamaBilgisi.bilesenEslesiyorMu("com.corp.mail/Main#work", "com.corp.mail"));

            List<UygulamaBilgisi> karmaListe = Arrays.asList(kisiselMail, isMail);
            UygulamaBilgisi cozulenKisisel = UygulamaBilgisi.bilesenBul(karmaListe, "com.corp.mail/Main");
            UygulamaBilgisi cozulenIs = UygulamaBilgisi.bilesenBul(karmaListe, "com.corp.mail/Main#work");
            UygulamaBilgisi cozulenYedekIs = UygulamaBilgisi.bilesenBul(karmaListe, "com.corp.mail/Other#work");
            d.dogrula("Work Profile: bilesenBul ve BilesenCozumleyici doğru profili seçer",
                    cozulenKisisel != null && !cozulenKisisel.isProfiliMi
                            && cozulenIs != null && cozulenIs.isProfiliMi
                            && cozulenYedekIs != null && cozulenYedekIs.isProfiliMi
                            && BilesenCozumleyici.kimliktenCozumle(null, "com.corp.mail/Main#work", karmaListe, null) == null);

            // 12. Vezir Launcher Yedek Adlandirma, Uygulama Sagligi, Dil ve Niyet Guvenligi Testleri
            d.dogrula("YedeklemeYoneticisi: uygulamaDosyaOneki 'Vezir Launcher' -> 'VezirLauncher'",
                    "VezirLauncher".equals(YedeklemeYoneticisi.uygulamaDosyaOneki("Vezir Launcher"))
                            && "VezirLauncher".equals(YedeklemeYoneticisi.uygulamaDosyaOneki(null)));

            Set<String> mevcutYedekler = new HashSet<String>(Arrays.asList(
                    "VezirLauncher-20261217-01.json", "VezirLauncher-20261217-02.json"));
            d.dogrula("YedeklemeYoneticisi: yedekDosyaAdiOlustur ilk bos sirayi (-03) secer",
                    "VezirLauncher-20261217-03.json".equals(
                            YedeklemeYoneticisi.yedekDosyaAdiOlustur("Vezir Launcher", "20261217", mevcutYedekler))
                            && "VezirLauncher-20261217-01.json".equals(
                                    YedeklemeYoneticisi.yedekDosyaAdiOlustur("Vezir Launcher", "20261217", null)));

            d.dogrula("UygulamaSagligiDiyalogu: temelSaglikPuani 0..3 arasi hesaplar",
                    UygulamaSagligiDiyalogu.temelSaglikPuani(false, false, false) == 0
                            && UygulamaSagligiDiyalogu.temelSaglikPuani(true, false, true) == 2
                            && UygulamaSagligiDiyalogu.temelSaglikPuani(true, true, true) == 3
                            && UygulamaSagligiDiyalogu.getTemelSaglikPuani(null) == 0);

            d.dogrula("DilYoneticisi: Null baglamda getDilAdlari ve getDilAdi guvenli",
                    DilYoneticisi.getDilAdlari(null).length == 12
                            && DilYoneticisi.getDilAdi(null, "") != null
                            && "English".equals(DilYoneticisi.getDilAdi(null, "en"))
                            && "zh".equals(DilYoneticisi.localeOlustur("zh-CN").getLanguage())
                            && "CN".equals(DilYoneticisi.localeOlustur("zh-CN").getCountry()));

            d.dogrula("GuvenliNiyetYardimcisi: Null baglam/niyet ile baslat guvenle false doner",
                    !GuvenliNiyetYardimcisi.baslat(null, null)
                            && !GuvenliNiyetYardimcisi.baslat(null, null, 0));

            int[] parseKodu = new int[1];
            MasaustuModelDeposu.ModelDurumu ayrisan = MasaustuJsonDepoYardimcisi.jsonMetnindenDurum(
                    MasaustuJsonDepoYardimcisi.durumdanJsonMetni(serpDurum), 4, 6, 2, true, parseKodu);
            d.dogrula("MasaustuJsonDepoYardimcisi: Zarf JSON donusumunu korur",
                    parseKodu[0] == MasaustuModelDeposu.VERI_DURUMU_GECERLI
                            && ayrisan.ogeler.size() == serpDurum.ogeler.size());
        } finally {
            AyarBankasi.setTestSaglayici(null);
            silTempDizini(gecici);
        }
    }

    private static String sha256Hex(String girdi) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(girdi.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b & 0xff));
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    private static void silTempDizini(File dir) {
        if (dir == null || !dir.exists()) return;
        File[] cocuklar = dir.listFiles();
        if (cocuklar != null) {
            for (File f : cocuklar) {
                silTempDizini(f);
            }
        }
        dir.delete();
    }
}
