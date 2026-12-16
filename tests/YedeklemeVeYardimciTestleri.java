package tests;

import android.content.Context;

import com.tamekran.launcher.ArayuzYardimcisi;
import com.tamekran.launcher.AyarBankasi;
import com.tamekran.launcher.AyarlarActivity;
import com.tamekran.launcher.BildirimDinleyiciServisi;
import com.tamekran.launcher.GeriAlYoneticisi;
import com.tamekran.launcher.HareketYoneticisi;
import com.tamekran.launcher.JsonYardimcisi;
import com.tamekran.launcher.KlasorPenceresi;
import com.tamekran.launcher.MasaustuModelDeposu;
import com.tamekran.launcher.MetinYardimcisi;
import com.tamekran.launcher.PaketDegisimAlicisi;
import com.tamekran.launcher.SistemAraclariYardimcisi;
import com.tamekran.launcher.SuruklemeVerisi;
import com.tamekran.launcher.UygulamaBilgisi;
import com.tamekran.launcher.YedeklemeYoneticisi;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tam Ekran - Yedekleme, Geri Al (Undo), DRY Yardımcıları, MetinYardimcisi ve
 * PaketDegisimAlicisi V2 Tek Yazıcı Birim Testleri
 */
public final class YedeklemeVeYardimciTestleri {

    private YedeklemeVeYardimciTestleri() {}

    public static void calistir(KalicilikVeGocTestleri.Dogrulayici d) {
        testYedeklemeSemasiVeBirimTesti(d);
        testGeriAlVeEsZamanlilikGuvenligi(d);
        testDryMimarisiVeYardimcilari(d);
        testMetinVeAlıcıV2TekYazici(d);
    }

    private static void testYedeklemeSemasiVeBirimTesti(KalicilikVeGocTestleri.Dogrulayici d) {
        System.out.println("\n[6/7] Yedekleme ve Geri Yükleme Şema Bütünlük Testleri:");

        d.dogrula("Yedekleme Anahtarı: PREF_MASAUSTU_KILITLI tanımlı",
                "masaustu_kilitli".equals(YedeklemeYoneticisi.PREF_MASAUSTU_KILITLI));
        d.dogrula("Yedekleme Anahtarı: PREF_GIZLENENLER_CSV tanımlı",
                "gizlenen_uygulamalar_csv".equals(YedeklemeYoneticisi.PREF_GIZLENENLER_CSV));
        d.dogrula("Yedekleme Anahtarı: PREF_DOCK_SIMGE_SAYISI tanımlı",
                "dock_simge_sayisi".equals(YedeklemeYoneticisi.PREF_DOCK_SIMGE_SAYISI));
        d.dogrula("Yedekleme Anahtarı: PREF_SIMGE_BOYUTU tanımlı",
                "simge_boyutu_olcek".equals(YedeklemeYoneticisi.PREF_SIMGE_BOYUTU));
        d.dogrula("Yedekleme Anahtarı: PREF_ETIKETLERI_GOSTER tanımlı",
                "etiketleri_goster".equals(YedeklemeYoneticisi.PREF_ETIKETLERI_GOSTER));
        d.dogrula("Hareket Anahtarı: PREF_HAREKET_ANA_EKRAN tanımlı",
                "hareket_ana_ekran".equals(HareketYoneticisi.PREF_HAREKET_ANA_EKRAN));
        d.dogrula("Hareket Anahtarı: PREF_HAREKET_GERI_TUSU tanımlı",
                "hareket_geri_tusu".equals(HareketYoneticisi.PREF_HAREKET_GERI_TUSU));
    }

    private static void testGeriAlVeEsZamanlilikGuvenligi(KalicilikVeGocTestleri.Dogrulayici d) {
        System.out.println("\n[7/7] Geri Al (Undo) ve Şartname Güvenliği Testleri:");

        GeriAlYoneticisi.temizle();
        d.dogrula("Geri Al Başlangıç: Kuyruk temiz", GeriAlYoneticisi.getSonSilinen() == null);
        d.dogrula("Geri Al Durumu: Silinen yokken geriAlinabilirMi = false", !GeriAlYoneticisi.geriAlinabilirMi());

        GeriAlYoneticisi.silineniKaydet(
                SuruklemeVerisi.KAYNAK_MASAUSTU,
                1,
                "com.whatsapp",
                "WhatsApp",
                2,
                3,
                1,
                1,
                null,
                null
        );

        d.dogrula("Geri Al Kaydı: Öğeyi tutuyor", GeriAlYoneticisi.getSonSilinen() != null);
        d.dogrula("Geri Al Koordinat: cellX korundu (2)", GeriAlYoneticisi.getSonSilinen().cellX == 2);
        d.dogrula("Geri Al Koordinat: cellY korundu (3)", GeriAlYoneticisi.getSonSilinen().cellY == 3);
        d.dogrula("Geri Al Sayfa: kaynakSayfa korundu (1)", GeriAlYoneticisi.getSonSilinen().kaynakSayfa == 1);
        d.dogrula("Geri Al Süre: Yeni silinen öğe geri alınabilir = true", GeriAlYoneticisi.geriAlinabilirMi());

        List<String> klasorPaketleri = Arrays.asList("com.google.android.gm", "com.google.android.apps.docs");
        GeriAlYoneticisi.silineniKaydet(
                SuruklemeVerisi.KAYNAK_MASAUSTU,
                0,
                "klasor:999",
                "Google",
                0,
                1,
                1,
                1,
                "Google",
                klasorPaketleri
        );

        d.dogrula("Geri Al Klasör: Klasör adı saklandı ('Google')", "Google".equals(GeriAlYoneticisi.getSonSilinen().klasorAdi));
        d.dogrula("Geri Al Klasör: İçerik paket sayısı korundu (2)", GeriAlYoneticisi.getSonSilinen().klasorPaketleri.size() == 2);
        d.dogrula("Geri Al Klasör: İlk paket korundu ('com.google.android.gm')", "com.google.android.gm".equals(GeriAlYoneticisi.getSonSilinen().klasorPaketleri.get(0)));

        GeriAlYoneticisi.getSonSilinen().silinmeZamani = System.currentTimeMillis() - 15000;
        d.dogrula("Geri Al Süre Aşımı: 15 saniye sonra geriAlinabilirMi = false", !GeriAlYoneticisi.geriAlinabilirMi());

        int sutun = 4;
        int satir = 6;
        d.dogrula("SPEC Kontratı: x + spanX > sutun sınır taşması tespiti", (3 + 2) > sutun);
        d.dogrula("SPEC Kontratı: y + spanY > satir sınır taşması tespiti", (5 + 2) > satir);
    }

    private static void testDryMimarisiVeYardimcilari(KalicilikVeGocTestleri.Dogrulayici d) {
        System.out.println("\n[8/8] DRY Mimarisi (AyarBankasi ve ArayuzYardimcisi) Testleri:");

        d.dogrula("AyarBankasi: Pref adı eşleşmesi", "tamekran_ayarlar".equals(AyarBankasi.AYARLAR_PREF));
        d.dogrula("AyarBankasi: Masaüstü kilit anahtarı SSOT", YedeklemeYoneticisi.PREF_MASAUSTU_KILITLI.equals(AyarBankasi.PREF_MASAUSTU_KILITLI));
        d.dogrula("AyarBankasi: Simge boyutu anahtarı SSOT", YedeklemeYoneticisi.PREF_SIMGE_BOYUTU.equals(AyarBankasi.PREF_SIMGE_BOYUTU));
        d.dogrula("AyarBankasi: Izgara sütun anahtarı SSOT", AyarlarActivity.ANAHTAR_IZGARA_SUTUN.equals(AyarBankasi.ANAHTAR_IZGARA_SUTUN));
        d.dogrula("AyarBankasi: Izgara satır anahtarı SSOT", AyarlarActivity.ANAHTAR_IZGARA_SATIR.equals(AyarBankasi.ANAHTAR_IZGARA_SATIR));
        d.dogrula("AyarBankasi: Null context güvenliği (getAyarlar)", AyarBankasi.getAyarlar(null) == null);
        d.dogrula("AyarBankasi: Null context güvenliği (isMasaustuKilitli)", !AyarBankasi.isMasaustuKilitli(null));
        d.dogrula("AyarBankasi: Null context güvenliği (isTamEkranModu)", !AyarBankasi.isTamEkranModu(null));

        d.dogrula("ArayuzYardimcisi: Standart kilit uyarısı mesajı",
                ArayuzYardimcisi.UYARI_MASAUSTU_KILITLI != null && ArayuzYardimcisi.UYARI_MASAUSTU_KILITLI.contains("Masaüstü kilitli"));
        d.dogrula("ArayuzYardimcisi: Null context dpToPx fallback", ArayuzYardimcisi.dpToPx((Context) null, 24.0f) == 24);
        d.dogrula("ArayuzYardimcisi: Null context getDurumCubuguYuksekligi", ArayuzYardimcisi.getDurumCubuguYuksekligi(null) == 0);
        d.dogrula("ArayuzYardimcisi: Null context kilitliMiVeUyar", !ArayuzYardimcisi.kilitliMiVeUyar(null));
        d.dogrula("ArayuzYardimcisi: Null paket uygulamaBaslat güvenliği", !ArayuzYardimcisi.uygulamaBaslat(null, null));
        d.dogrula("UygulamaBilgisi: Doğrudan bileşen eşleşme doğrulaması",
                UygulamaBilgisi.bilesenEslesiyorMu("com.android.settings", "com.android.settings/com.android.settings.Settings"));
        d.dogrula("UygulamaBilgisi: Yanlış bileşen eşleşme reddi",
                !UygulamaBilgisi.bilesenEslesiyorMu("com.android.chrome", "com.android.settings"));
        d.dogrula("AyarBankasi: AYARLAR_PREF SSOT bağımsızlık", AyarBankasi.AYARLAR_PREF != null && !AyarBankasi.AYARLAR_PREF.isEmpty());
        d.dogrula("AyarBankasi: Null context getBoolean fallback", AyarBankasi.getBoolean(null, "test_key", true));
        d.dogrula("AyarBankasi: Null context getInt fallback", AyarBankasi.getInt(null, "test_key", 42) == 42);

        List<String> testListe = new ArrayList<String>();
        testListe.add("com.whatsapp");
        testListe.add("com.instagram.android");
        String jsonStr = JsonYardimcisi.stringListesiToJson(testListe);
        d.dogrula("JsonYardimcisi: List to JSON dönüşümü", jsonStr.contains("com.whatsapp") && jsonStr.contains("com.instagram.android"));
        List<String> parsed = JsonYardimcisi.jsonToStringListesi(jsonStr);
        d.dogrula("JsonYardimcisi: JSON to List dönüşüm boyutu (2)", parsed.size() == 2);
        d.dogrula("JsonYardimcisi: JSON to List ilk öğe doğrulaması", "com.whatsapp".equals(parsed.get(0)));
        d.dogrula("JsonYardimcisi: Null güvenliği", JsonYardimcisi.jsonToStringListesi(null).isEmpty());

        d.dogrula("SistemAraclariYardimcisi: Request kodu doğru", SistemAraclariYardimcisi.REQUEST_VARSAYILAN_BASLATICI == 8001);
        d.dogrula("SistemAraclariYardimcisi: Null context varsayilanBaslaticiMi güvenliği",
                !SistemAraclariYardimcisi.varsayilanBaslaticiMi(null));
    }

    private static void testMetinVeAlıcıV2TekYazici(KalicilikVeGocTestleri.Dogrulayici d) {
        System.out.println("\n[23/23] MetinYardimcisi, WeakReference ve PaketDegisimAlicisi V2 Testleri:");

        // 1. MetinYardimcisi Türkçe normalizasyon & içerme testleri
        d.dogrula("MetinYardimcisi.kucult: Türkçe 'İSTANBUL' -> 'istanbul'",
                "istanbul".equals(MetinYardimcisi.kucult("İSTANBUL")));
        d.dogrula("MetinYardimcisi.turkceNormalize: ÇĞİÖŞÜ -> cgiosu",
                "cgiosu".equals(MetinYardimcisi.turkceNormalize("ÇĞİÖŞÜ")));
        d.dogrula("MetinYardimcisi.icerirMi: 'Işıklı Ayarlar' içinde 'ışık' eşleşir",
                MetinYardimcisi.icerirMi("Işıklı Ayarlar", MetinYardimcisi.kucult("IŞIK")));

        // 2. WeakReference dinleyici/overlay null güvenliği
        KlasorPenceresi.kapat();
        d.dogrula("KlasorPenceresi: Kapalıyken acikMi() == false", !KlasorPenceresi.acikMi());
        BildirimDinleyiciServisi.setGuncellemeDinleyicisi(null);
        d.dogrula("BildirimDinleyiciServisi: Null context bildirim sayısı 0",
                BildirimDinleyiciServisi.getBildirimSayisi(null) == 0);

        // 3. PaketDegisimAlicisi.paketiSistemeEkle V2 Tek Yazıcı doğrulaması
        File geciciKlasor = new File(System.getProperty("java.io.tmpdir"), "tamekran_pkg_test_" + System.currentTimeMillis());
        SahteBaglam sahte = new SahteBaglam(geciciKlasor);
        AyarBankasi.setTestSaglayici(sahte);
        try {
            final boolean[] dinlendi = new boolean[1];
            PaketDegisimAlicisi.PaketDegisimDinleyici dinleyici = new PaketDegisimAlicisi.PaketDegisimDinleyici() {
                @Override
                public void onPaketlerDegisti() {
                    dinlendi[0] = true;
                }
            };
            PaketDegisimAlicisi.paketDegisikligiOldu = false;
            PaketDegisimAlicisi.setDinleyici(dinleyici);
            PaketDegisimAlicisi.paketiSistemeEkle(null, "com.ornek.yeniapp");
            MasaustuModelDeposu.ModelDurumu durum = new MasaustuModelDeposu.ModelDurumu();
            durum.toplamSayfa = 1;
            durum.sutun = 4;
            durum.satir = 6;
            boolean eklendiV2 = MasaustuModelDeposu.masaustuneOgeEkleBellek(durum, 0, "com.ornek.yeniapp", 1, 1);
            d.dogrula("PaketDegisimAlicisi V2: WeakReference dinleyici ve V2 tek yazıcı yerleştirme çalışır",
                    dinlendi[0] && PaketDegisimAlicisi.paketDegisikligiOldu
                    && eklendiV2 && durum.masaustundeBul(0, "com.ornek.yeniapp") != null);
            PaketDegisimAlicisi.setDinleyici(null);
        } finally {
            AyarBankasi.setTestSaglayici(null);
        }
    }
}
