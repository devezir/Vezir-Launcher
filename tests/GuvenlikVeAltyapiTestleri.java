package tests;

import com.tamekran.launcher.AlfabeIndeksYardimcisi;
import com.tamekran.launcher.AramaMotoruYoneticisi;
import com.tamekran.launcher.AyarBankasi;
import com.tamekran.launcher.BasitMetinDinleyici;
import com.tamekran.launcher.CekmeceSiralamasi;
import com.tamekran.launcher.DilYoneticisi;
import com.tamekran.launcher.DinamikSimgeYoneticisi;
import com.tamekran.launcher.DockArkaPlanYoneticisi;
import com.tamekran.launcher.DosyaSaglayici;
import com.tamekran.launcher.HareketYoneticisi;
import com.tamekran.launcher.KategoriYoneticisi;
import com.tamekran.launcher.KlasorYoneticisi;
import com.tamekran.launcher.KullanimSayaci;
import com.tamekran.launcher.MasaustuModelDeposu;
import com.tamekran.launcher.MetinYardimcisi;
import com.tamekran.launcher.OzellikBayraklari;
import com.tamekran.launcher.OzelEtiketYoneticisi;
import com.tamekran.launcher.OzelSimgeYoneticisi;
import com.tamekran.launcher.SallamaAlgilayici;
import com.tamekran.launcher.UygulamaBilgisi;
import com.tamekran.launcher.YaziStiliYoneticisi;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Faz 4: Güvenlik sınırları, yardımcı altyapı sınıfları, ayar yöneticileri ve V2 klasör yaşam döngüsü testleri.
 */
public final class GuvenlikVeAltyapiTestleri {

    private GuvenlikVeAltyapiTestleri() {}

    public static void calistir(KalicilikVeGocTestleri.Dogrulayici d) {
        System.out.println("\n[24/24] Güvenlik, Altyapı ve Yöneticiler Testleri:");

        // 1. DosyaSaglayici path traversal koruması
        d.dogrula("DosyaSaglayici: Geçerli APK adı onaylanır", DosyaSaglayici.dosyaAdiGecerliMi("TamEkran_v1.0.23.apk"));
        d.dogrula("DosyaSaglayici: Null reddedilir", !DosyaSaglayici.dosyaAdiGecerliMi(null));
        d.dogrula("DosyaSaglayici: Boş metin reddedilir", !DosyaSaglayici.dosyaAdiGecerliMi("   "));
        d.dogrula("DosyaSaglayici: '..' dizin geçişi engellenir", !DosyaSaglayici.dosyaAdiGecerliMi("../secret.json"));
        d.dogrula("DosyaSaglayici: '/' ayracı engellenir", !DosyaSaglayici.dosyaAdiGecerliMi("alt/dosya.json"));
        d.dogrula("DosyaSaglayici: '\\' ayracı engellenir", !DosyaSaglayici.dosyaAdiGecerliMi("alt\\dosya.json"));
        d.dogrula("DosyaSaglayici: Null baytı '\\0' engellenir", !DosyaSaglayici.dosyaAdiGecerliMi("yedek.json\0.txt"));

        // 2. BasitMetinDinleyici null güvenliği ve çağrım akışı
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

        // 3. OzellikBayraklari & DilYoneticisi & MetinYardimcisi & AlfabeIndeksYardimcisi
        d.dogrula("OzellikBayraklari: Varsayılan kaynak ağacı Play Store modunda değil", !OzellikBayraklari.PLAY_STORE_MODU);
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
                    cikarSonuc == KlasorYoneticisi.CIKARIM_NORMAL);
            boolean silindi = MasaustuModelDeposu.klasorSil(null, kId2);
            MasaustuModelDeposu.ModelDurumu silSonrasi = MasaustuModelDeposu.yukle(null);
            d.dogrula("MasaustuModelDeposu V2: klasorSil klasörü ve tüm içeriğini atomik siler",
                    silindi && silSonrasi.klasorKaydiBul(kId2) == null
                            && silSonrasi.klasorOgeleri(kId2).isEmpty());
        } finally {
            AyarBankasi.setTestSaglayici(null);
            silTempDizini(gecici);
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
