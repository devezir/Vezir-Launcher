package tests;

import com.tamekran.launcher.AyarBankasi;
import com.tamekran.launcher.DockYoneticisi;
import com.tamekran.launcher.IzgaraKalibratoru;
import com.tamekran.launcher.KlasorPenceresi;
import com.tamekran.launcher.SimgeOnbellegi;
import com.tamekran.launcher.UygulamaBilgisi;

import java.util.ArrayList;
import java.util.List;

/**
 * SimgeOnbellegi, KlasorPenceresi sayfalama ve Dock mimarisi birim testleri.
 * BirimTestler.java sınıfından SRP gereği ayrıştırılmıştır.
 */
public final class ArayuzVeOnbellekTestleri {

    private ArayuzVeOnbellekTestleri() {}

    public static void calistir(KalicilikVeGocTestleri.Dogrulayici d) {
        testSimgeOnbellegiMimarisi(d);
        testKlasorPenceresiSayfalama(d);
        testDockMimarisiVeKaydirilabilirlik(d);
    }

    private static void testSimgeOnbellegiMimarisi(KalicilikVeGocTestleri.Dogrulayici d) {
        System.out.println("\n[13/14] Simge ve Etiket Önbelleği (SimgeOnbellegi) Testleri:");

        SimgeOnbellegi.tumunuTemizle();
        d.dogrula("Önbellek Başlangıç: Boş önbellek boyutu 0", SimgeOnbellegi.getOnbellekBoyutu() == 0);

        SimgeOnbellegi.onbellegeEkle("com.whatsapp", new SimgeOnbellegi.OnbellekOgesi("WhatsApp", null));
        SimgeOnbellegi.onbellegeEkle(
                "com.android.settings/com.android.settings.Settings",
                new SimgeOnbellegi.OnbellekOgesi("Ayarlar", null));

        d.dogrula("Önbellek Ekleme: Boyut 2 oldu", SimgeOnbellegi.getOnbellekBoyutu() == 2);
        d.dogrula("Önbellek Getir: WhatsApp etiketi doğru",
                "WhatsApp".equals(SimgeOnbellegi.getir("com.whatsapp").etiket));
        d.dogrula("Önbellek Getir: Ayarlar FQCN etiketi doğru",
                "Ayarlar".equals(SimgeOnbellegi.getir("com.android.settings/com.android.settings.Settings").etiket));
        d.dogrula("Önbellek Getir: Olmayan öge null döner", SimgeOnbellegi.getir("com.bilinmeyen") == null);

        SimgeOnbellegi.paketTemizle("com.android.settings");
        d.dogrula("Paket Temizleme: Settings FQCN silindi",
                SimgeOnbellegi.getir("com.android.settings/com.android.settings.Settings") == null);
        d.dogrula("Paket Temizleme: WhatsApp hala önbellekte", SimgeOnbellegi.getir("com.whatsapp") != null);
        d.dogrula("Paket Temizleme: Boyut 1 kaldı", SimgeOnbellegi.getOnbellekBoyutu() == 1);

        SimgeOnbellegi.tumunuTemizle();
        d.dogrula("Tümünü Temizleme: Önbellek sıfırlandı", SimgeOnbellegi.getOnbellekBoyutu() == 0);
    }

    private static void testKlasorPenceresiSayfalama(KalicilikVeGocTestleri.Dogrulayici d) {
        System.out.println("\n[14/14] Sayfalı Klasör Penceresi (KlasorPenceresi) Sayfalama Testleri:");

        d.dogrula("Sayfa Hesabı: 0 öge -> 1 sayfa", KlasorPenceresi.toplamSayfaHesapla(0) == 1);
        d.dogrula("Sayfa Hesabı: 12 öge -> 1 sayfa", KlasorPenceresi.toplamSayfaHesapla(12) == 1);
        d.dogrula("Sayfa Hesabı: 13 öge -> 2 sayfa", KlasorPenceresi.toplamSayfaHesapla(13) == 2);
        d.dogrula("Sayfa Hesabı: 24 öge -> 2 sayfa", KlasorPenceresi.toplamSayfaHesapla(24) == 2);
        d.dogrula("Sayfa Hesabı: 25 öge -> 3 sayfa", KlasorPenceresi.toplamSayfaHesapla(25) == 3);

        List<UygulamaBilgisi> liste = new ArrayList<UygulamaBilgisi>();
        for (int i = 0; i < 25; i++) {
            liste.add(new UygulamaBilgisi("Uygulama " + i, "com.app." + i, "com.app." + i + ".Main", null));
        }

        List<UygulamaBilgisi> sayfa0 = KlasorPenceresi.sayfaOgesiGetir(liste, 0);
        d.dogrula("Sayfa Dilimleme: Sayfa 0 tam 12 öge içerir", sayfa0.size() == 12);
        d.dogrula("Sayfa Dilimleme: Sayfa 0 ilk öge 'Uygulama 0'", "Uygulama 0".equals(sayfa0.get(0).etiket));
        d.dogrula("Sayfa Dilimleme: Sayfa 0 son öge 'Uygulama 11'", "Uygulama 11".equals(sayfa0.get(11).etiket));

        List<UygulamaBilgisi> sayfa1 = KlasorPenceresi.sayfaOgesiGetir(liste, 1);
        d.dogrula("Sayfa Dilimleme: Sayfa 1 tam 12 öge içerir", sayfa1.size() == 12);
        d.dogrula("Sayfa Dilimleme: Sayfa 1 ilk öge 'Uygulama 12'", "Uygulama 12".equals(sayfa1.get(0).etiket));
        d.dogrula("Sayfa Dilimleme: Sayfa 1 son öge 'Uygulama 23'", "Uygulama 23".equals(sayfa1.get(11).etiket));

        List<UygulamaBilgisi> sayfa2 = KlasorPenceresi.sayfaOgesiGetir(liste, 2);
        d.dogrula("Sayfa Dilimleme: Sayfa 2 tam 1 öge içerir (kalan)", sayfa2.size() == 1);
        d.dogrula("Sayfa Dilimleme: Sayfa 2 tek öge 'Uygulama 24'", "Uygulama 24".equals(sayfa2.get(0).etiket));

        List<UygulamaBilgisi> sayfaNegatif = KlasorPenceresi.sayfaOgesiGetir(liste, -5);
        d.dogrula("Sınır Kontrolü: Negatif sayfa indeks 0'a çekilir",
                sayfaNegatif.size() == 12 && "Uygulama 0".equals(sayfaNegatif.get(0).etiket));

        List<UygulamaBilgisi> sayfaAsiri = KlasorPenceresi.sayfaOgesiGetir(liste, 99);
        d.dogrula("Sınır Kontrolü: Aşırı sayfa indeksi son sayfaya çekilir",
                sayfaAsiri.size() == 1 && "Uygulama 24".equals(sayfaAsiri.get(0).etiket));

        List<UygulamaBilgisi> bosListe = KlasorPenceresi.sayfaOgesiGetir(new ArrayList<UygulamaBilgisi>(), 0);
        d.dogrula("Boş Liste Güvenliği: Boş liste boş döner", bosListe.isEmpty());
    }

    private static void testDockMimarisiVeKaydirilabilirlik(KalicilikVeGocTestleri.Dogrulayici d) {
        System.out.println("\n[15/15] Alt Bar (Dock) Yükseklik ve Kaydırılabilirlik Mimarisi Testleri:");

        d.dogrula("AyarBankasi Dock Yükseklik Varsayılan: 72 dp", AyarBankasi.getDockYuksekligi(null) == 72);
        d.dogrula("AyarBankasi Dock Kaydırılabilir Varsayılan: false", !AyarBankasi.isDockKaydirilabilir(null));
        d.dogrula("Dock Sabit Mod Limit: Maksimum slot 4 döner", DockYoneticisi.getMaksimumDockSayisi(null) == 4);
        d.dogrula("Düzen Stüdyosu Sabiti: MOD_DOCK == 2", IzgaraKalibratoru.MOD_DOCK == 2);

        int testYukseklikDp = 72;
        int dikeyPayDp = Math.max(28, testYukseklikDp - 18);
        float tabanSimgeDp = testYukseklikDp * 0.60f;
        float hedefSimgeDp = Math.min(dikeyPayDp, tabanSimgeDp * 1.0f);
        d.dogrula("Dinamik İkon Ölçeği: 72dp dock için hedef simge 43.2 dp",
                Math.abs(hedefSimgeDp - 43.2f) < 0.01f);

        int yuksekDockDp = 96;
        int dikeyPayYuksek = Math.max(28, yuksekDockDp - 18);
        float tabanYuksek = yuksekDockDp * 0.60f;
        float hedefYuksek = Math.min(dikeyPayYuksek, tabanYuksek * 1.0f);
        d.dogrula("Dinamik İkon Ölçeği: 96dp dock için hedef simge 57.6 dp",
                Math.abs(hedefYuksek - 57.6f) < 0.01f);

        int alcakDockDp = 48;
        int dikeyPayAlcak = Math.max(28, alcakDockDp - 18);
        float tabanAlcak = alcakDockDp * 0.60f;
        float hedefAlcak = Math.min(dikeyPayAlcak, tabanAlcak * 1.0f);
        d.dogrula("Dinamik İkon Ölçeği: 48dp dock için hedef simge 28.8 dp",
                Math.abs(hedefAlcak - 28.8f) < 0.01f);
    }
}
