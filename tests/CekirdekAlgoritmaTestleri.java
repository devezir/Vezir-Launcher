package tests;

import com.tamekran.launcher.arayuz.*;
import com.tamekran.launcher.depo.*;
import com.tamekran.launcher.model.*;
import com.tamekran.launcher.sistem.*;
import com.tamekran.launcher.yardimci.*;
import com.tamekran.launcher.*;

/**
 * Tam Ekran - Çekirdek Algoritma Birim Testleri
 * Matematiksel arama, Türkçe T9 tuş takımı eşleme ve 2D AABB hücre çakışma mantığını test eder.
 */
public final class CekirdekAlgoritmaTestleri {

    private CekirdekAlgoritmaTestleri() {}

    public static void calistir(KalicilikVeGocTestleri.Dogrulayici dogrula) {
        testMatematikHesaplayici(dogrula);
        testT9AramaMotoru(dogrula);
        testAabbHucreCakismaAlgoritmasi(dogrula);
    }

    private static void testMatematikHesaplayici(KalicilikVeGocTestleri.Dogrulayici d) {
        System.out.println("\n[1/7] Matematik Hesaplayıcı (HesapAramaYardimcisi) Testleri:");

        HesapAramaYardimcisi.HesapSonucu r1 = HesapAramaYardimcisi.hesapla("25 * 4");
        d.dogrula("Çarpma: 25 * 4 == 100", r1.basarili && Math.abs(r1.deger - 100.0) < 0.0001);

        HesapAramaYardimcisi.HesapSonucu r2 = HesapAramaYardimcisi.hesapla("1200 + 350");
        d.dogrula("Toplama: 1200 + 350 == 1550", r2.basarili && Math.abs(r2.deger - 1550.0) < 0.0001);

        HesapAramaYardimcisi.HesapSonucu r3 = HesapAramaYardimcisi.hesapla("(40 + 10) / 2");
        d.dogrula("Parantez Önceliği: (40 + 10) / 2 == 25", r3.basarili && Math.abs(r3.deger - 25.0) < 0.0001);

        HesapAramaYardimcisi.HesapSonucu r4 = HesapAramaYardimcisi.hesapla("500 * 18%");
        d.dogrula("Yüzde Hesabı: 500 * 18% == 90", r4.basarili && Math.abs(r4.deger - 90.0) < 0.0001);

        HesapAramaYardimcisi.HesapSonucu r5 = HesapAramaYardimcisi.hesapla("-5 + 15");
        d.dogrula("Negatif Sayı: -5 + 15 == 10", r5.basarili && Math.abs(r5.deger - 10.0) < 0.0001);

        HesapAramaYardimcisi.HesapSonucu r6 = HesapAramaYardimcisi.hesapla("whatsapp");
        d.dogrula("Normal Kelimeyi Reddetme: 'whatsapp' -> basarisiz", !r6.basarili);

        HesapAramaYardimcisi.HesapSonucu r7 = HesapAramaYardimcisi.hesapla("insta 123");
        d.dogrula("Metin ve Sayı Karışımını Reddetme: 'insta 123' -> basarisiz", !r7.basarili);
    }

    private static void testT9AramaMotoru(KalicilikVeGocTestleri.Dogrulayici d) {
        System.out.println("\n[2/7] T9 Akıllı Tuş Takımı Arama Testleri:");

        d.dogrula("Türkçe ç -> 2", T9AramaYardimcisi.harfiT9RakaminaCevir('ç') == '2');
        d.dogrula("Türkçe ğ -> 4", T9AramaYardimcisi.harfiT9RakaminaCevir('ğ') == '4');
        d.dogrula("Türkçe ı -> 4", T9AramaYardimcisi.harfiT9RakaminaCevir('ı') == '4');
        d.dogrula("Türkçe ö -> 6", T9AramaYardimcisi.harfiT9RakaminaCevir('ö') == '6');
        d.dogrula("Türkçe ş -> 7", T9AramaYardimcisi.harfiT9RakaminaCevir('ş') == '7');
        d.dogrula("Türkçe ü -> 8", T9AramaYardimcisi.harfiT9RakaminaCevir('ü') == '8');

        d.dogrula("T9 Kelime Eşleme: '942' -> 'WhatsApp'", T9AramaYardimcisi.eslesiyorMu("942", "WhatsApp"));
        d.dogrula("T9 Kelime Eşleme: '43727' -> 'Hesap Makinesi'", T9AramaYardimcisi.eslesiyorMu("43727", "Hesap Makinesi"));
        d.dogrula("T9 İkinci Kelime Başlangıcı: '625' -> 'Hesap Makinesi'", T9AramaYardimcisi.eslesiyorMu("625", "Hesap Makinesi"));
        d.dogrula("T9 Yanlış Sorguyu Reddetme: '99999' -> 'Kamera'", !T9AramaYardimcisi.eslesiyorMu("99999", "Kamera"));
    }

    private static void testAabbHucreCakismaAlgoritmasi(KalicilikVeGocTestleri.Dogrulayici d) {
        System.out.println("\n[3/7] 2D AABB Çoklu Hücre Çakışma ve Matris Testleri:");

        d.dogrula("AABB Çakışma: (0,0, 4x1) ile (2,0, 1x1) çakışmalı",
                MasaustuModelOnarici.hucrelerCakisiyorMu(0, 0, 4, 1, 2, 0, 1, 1));

        d.dogrula("AABB Komşu Ayrımı: (0,0, 2x1) ile (2,0, 2x1) çakışmamalı",
                !MasaustuModelOnarici.hucrelerCakisiyorMu(0, 0, 2, 1, 2, 0, 2, 1));

        d.dogrula("AABB Farklı Satır: (1,0, 2x1) ile (1,1, 2x1) çakışmamalı",
                !MasaustuModelOnarici.hucrelerCakisiyorMu(1, 0, 2, 1, 1, 1, 2, 1));

        MasaustuKaydi oge = new MasaustuKaydi("t_serit", MasaustuKaydi.TUR_ARAC, "arac:serit", "Şerit",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 1, 4, 1);
        d.dogrula("Hücre Kapsama: Şerit (0,1, 4x1) (2,1) hücresini kapsar",
                MasaustuModelOnarici.hucreyiKapsiyorMu(oge, 2, 1));
        d.dogrula("Hücre Kapsama Dışı: Şerit (0,1, 4x1) (2,2) hücresini kapsamaz",
                !MasaustuModelOnarici.hucreyiKapsiyorMu(oge, 2, 2));
    }
}
