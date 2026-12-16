package tests;

import com.tamekran.launcher.AgNesliCozucu;
import com.tamekran.launcher.ArkaPlanHavuzu;
import com.tamekran.launcher.AyarBankasi;
import com.tamekran.launcher.MasaustuButunlukDenetleyici;
import com.tamekran.launcher.MasaustuKaydi;
import com.tamekran.launcher.MasaustuModelDeposu;
import com.tamekran.launcher.OgeTuru;
import com.tamekran.launcher.UyumYardimcisi;
import com.tamekran.launcher.WidgetYoneticisi;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Ağ nesli çözümü, döngüsel hedef hesabı ve widget ID bazlı Çift SIM/mod ayar
 * kalıcılığı için birim testleri.
 */
public final class AgModuWidgetTestleri {

    private AgModuWidgetTestleri() {}

    public static void calistir(KalicilikVeGocTestleri.Dogrulayici d) {
        System.out.println("\n[22/22] Mobil Ağ Modu Widget ve Çift SIM Ayar Testleri:");

        // 1. Ağ türü -> nesil çözümleme testleri
        d.dogrula("2G GPRS/EDGE/GSM çözümü",
                AgNesliCozucu.NESIL_2G.equals(AgNesliCozucu.agTurundenNesilCoz(1))
                        && AgNesliCozucu.NESIL_2G.equals(AgNesliCozucu.agTurundenNesilCoz(2))
                        && AgNesliCozucu.NESIL_2G.equals(AgNesliCozucu.agTurundenNesilCoz(16)));

        d.dogrula("3G UMTS/HSDPA/HSPAP çözümü",
                AgNesliCozucu.NESIL_3G.equals(AgNesliCozucu.agTurundenNesilCoz(3))
                        && AgNesliCozucu.NESIL_3G.equals(AgNesliCozucu.agTurundenNesilCoz(8))
                        && AgNesliCozucu.NESIL_3G.equals(AgNesliCozucu.agTurundenNesilCoz(15)));

        d.dogrula("4G LTE/IWLAN/LTE_CA çözümü",
                AgNesliCozucu.NESIL_4G.equals(AgNesliCozucu.agTurundenNesilCoz(13))
                        && AgNesliCozucu.NESIL_4G.equals(AgNesliCozucu.agTurundenNesilCoz(18))
                        && AgNesliCozucu.NESIL_4G.equals(AgNesliCozucu.agTurundenNesilCoz(19)));

        d.dogrula("5G NR (20) çözümü",
                AgNesliCozucu.NESIL_5G.equals(AgNesliCozucu.agTurundenNesilCoz(20)));

        d.dogrula("Bilinmeyen ağ türü (0, -1, 999) -> '—'",
                AgNesliCozucu.NESIL_BILINMIYOR.equals(AgNesliCozucu.agTurundenNesilCoz(0))
                        && AgNesliCozucu.NESIL_BILINMIYOR.equals(AgNesliCozucu.agTurundenNesilCoz(-1))
                        && AgNesliCozucu.NESIL_BILINMIYOR.equals(AgNesliCozucu.agTurundenNesilCoz(999)));

        // 2. Kullanıcı mod seçimi normalizasyonu ve geçerlilik
        List<String> ikili25 = AgNesliCozucu.seciliModlariCoz("5g , 2G , 2g, geçersiz");
        d.dogrula("Sırasız ve tekrarlı '5g,2G,2g,geçersiz' -> [2G, 5G]",
                Arrays.asList("2G", "5G").equals(ikili25));

        List<String> tekli = AgNesliCozucu.seciliModlariCoz("4G");
        d.dogrula("Tek elemanlı giriş güvenli varsayılana [2G,3G,4G,5G] döner",
                Arrays.asList("2G", "3G", "4G", "5G").equals(tekli));

        List<String> bos = AgNesliCozucu.seciliModlariCoz(null);
        d.dogrula("Null giriş güvenli varsayılana [2G,3G,4G,5G] döner",
                Arrays.asList("2G", "3G", "4G", "5G").equals(bos));

        d.dogrula("En az 2 mod doğrulaması",
                !AgNesliCozucu.seciliModlarGecerliMi(Collections.singletonList("2G"))
                        && !AgNesliCozucu.seciliModlarGecerliMi(Arrays.asList("2G", "2g"))
                        && AgNesliCozucu.seciliModlarGecerliMi(Arrays.asList("2G", "3G")));

        d.dogrula("CSV formatlama kanonik sıra korur",
                "2G,5G".equals(AgNesliCozucu.modListesiniCsvYap(Arrays.asList("5G", "2G"))));

        // 3. Döngüsel sıradaki hedef hesabı
        List<String> cift25 = Arrays.asList("2G", "5G");
        d.dogrula("2G<->5G: aktif 5G iken hedef 2G",
                "2G".equals(AgNesliCozucu.sonrakiHedefModuHesapla(cift25, "5G")));
        d.dogrula("2G<->5G: aktif 2G iken hedef 5G",
                "5G".equals(AgNesliCozucu.sonrakiHedefModuHesapla(cift25, "2G")));
        d.dogrula("2G<->5G: aktif 4G (liste dışı) iken hedef 2G",
                "2G".equals(AgNesliCozucu.sonrakiHedefModuHesapla(cift25, "4G")));
        d.dogrula("2G<->5G: aktif bilinmiyor iken hedef 2G",
                "2G".equals(AgNesliCozucu.sonrakiHedefModuHesapla(cift25, "—")));

        List<String> uclu = Arrays.asList("2G", "3G", "4G");
        d.dogrula("3'lü döngü 2G->3G->4G->2G",
                "3G".equals(AgNesliCozucu.sonrakiHedefModuHesapla(uclu, "2G"))
                        && "4G".equals(AgNesliCozucu.sonrakiHedefModuHesapla(uclu, "3G"))
                        && "2G".equals(AgNesliCozucu.sonrakiHedefModuHesapla(uclu, "4G")));

        // 4. Özet, açılış hedefi ve renk testleri
        d.dogrula("Geçiş özeti metinleri (2'li, 3'lü, 4'lü)",
                "2G↔5G".equals(AgNesliCozucu.gecisOzetiOlustur(cift25))
                        && "2G/3G/4G".equals(AgNesliCozucu.gecisOzetiOlustur(uclu))
                        && "2G–5G".equals(AgNesliCozucu.gecisOzetiOlustur(Arrays.asList("2G", "3G", "4G", "5G"))));

        d.dogrula("Açılış hedefi normalizasyonu",
                AyarBankasi.AG_ACILIS_RADYO_BILGISI.equals(AgNesliCozucu.acilisHedefiniNormalizeEt(AyarBankasi.AG_ACILIS_RADYO_BILGISI))
                        && AyarBankasi.AG_ACILIS_STANDART.equals(AgNesliCozucu.acilisHedefiniNormalizeEt("bilinmeyen")));

        d.dogrula("Nesil renkleri birbirinden ayrışık",
                AgNesliCozucu.nesilRengiAl("5G") != AgNesliCozucu.nesilRengiAl("4G")
                        && AgNesliCozucu.nesilRengiAl("4G") != AgNesliCozucu.nesilRengiAl("3G")
                        && AgNesliCozucu.nesilRengiAl("3G") != AgNesliCozucu.nesilRengiAl("2G"));

        // 5. SahteBaglam ile appWidgetId bazlı AyarBankasi izolasyonu ve temizliği
        File gecici = new File(System.getProperty("java.io.tmpdir"), "tamekran_ag_test_" + System.currentTimeMillis());
        SahteBaglam sahte = new SahteBaglam(gecici);
        AyarBankasi.setTestSaglayici(sahte);
        try {
            AyarBankasi.setAgWidgetModlari(null, AyarBankasi.AG_WIDGET_VARSAYILAN_ID, "2G,4G");
            AyarBankasi.setAgWidgetModlari(null, 101, "2G,5G");
            AyarBankasi.setAgWidgetSimSubId(null, 101, 2);
            AyarBankasi.setAgWidgetSimSlot(null, 101, 0);
            AyarBankasi.setAgWidgetSimEtiketi(null, 101, "SIM 1");
            AyarBankasi.setAgWidgetAcilisHedefi(null, 101, AyarBankasi.AG_ACILIS_RADYO_BILGISI);
            AyarBankasi.setAgWidgetIpucuAcik(null, 101, false);

            AyarBankasi.setAgWidgetModlari(null, 102, "2G,3G");
            AyarBankasi.setAgWidgetSimSubId(null, 102, 5);
            AyarBankasi.setAgWidgetSimSlot(null, 102, 1);
            AyarBankasi.setAgWidgetSimEtiketi(null, 102, "SIM 2");

            d.dogrula("Widget 101 ve 102 bağımsız mod/SIM saklar",
                    "2G,5G".equals(AyarBankasi.getAgWidgetModlari(null, 101))
                            && AyarBankasi.getAgWidgetSimSubId(null, 101) == 2
                            && "SIM 1".equals(AyarBankasi.getAgWidgetSimEtiketi(null, 101))
                            && AyarBankasi.AG_ACILIS_RADYO_BILGISI.equals(AyarBankasi.getAgWidgetAcilisHedefi(null, 101))
                            && !AyarBankasi.isAgWidgetIpucuAcik(null, 101)
                            && "2G,3G".equals(AyarBankasi.getAgWidgetModlari(null, 102))
                            && AyarBankasi.getAgWidgetSimSubId(null, 102) == 5
                            && AyarBankasi.isAgWidgetIpucuAcik(null, 102));

            d.dogrula("Yapılandırılmamış yeni widget varsayılan (id=0) ayarını miras alır",
                    "2G,4G".equals(AyarBankasi.getAgWidgetModlari(null, 999)));

            AyarBankasi.agWidgetAyarlariniSil(null, 101);
            d.dogrula("Widget 101 silinince varsayılana düşer, 102 korunur",
                    "2G,4G".equals(AyarBankasi.getAgWidgetModlari(null, 101))
                            && AyarBankasi.getAgWidgetSimSubId(null, 101) == AyarBankasi.AG_SIM_OTOMATIK
                            && "2G,3G".equals(AyarBankasi.getAgWidgetModlari(null, 102))
                            && AyarBankasi.getAgWidgetSimSubId(null, 102) == 5);

            // 6. OgeTuru merkezi tip/yetenek matrisi
            d.dogrula("OgeTuru: Kimlik çözümleme ve yetenek matrisi doğru",
                    OgeTuru.kimliktenCoz("com.android.settings") == OgeTuru.UYGULAMA
                            && OgeTuru.kimliktenCoz("klasor:k1") == OgeTuru.KLASOR
                            && OgeTuru.kimliktenCoz("kisayol:s1") == OgeTuru.KISAYOL
                            && OgeTuru.kimliktenCoz("arac:wifi") == OgeTuru.ARAC
                            && OgeTuru.kimliktenCoz("widget:101") == OgeTuru.WIDGET
                            && "101".equals(OgeTuru.onektenArindir("widget:101"))
                            && OgeTuru.UYGULAMA.paketOlarakDogrulanirMi()
                            && !OgeTuru.WIDGET.paketOlarakDogrulanirMi()
                            && !OgeTuru.WIDGET.klasorlenebilirMi()
                            && !OgeTuru.WIDGET.dockaEklenebilirMi()
                            && !OgeTuru.ARAC.klasorlenebilirMi()
                            && OgeTuru.UYGULAMA.klasorlenebilirMi()
                            && OgeTuru.WIDGET.ozelOgeMi());

            // 7. Regresyon: Widget eklendikten sonra bütünlük denetimi widget'ları SİLMEZ, hayalet paketi siler
            MasaustuModelDeposu.ModelDurumu durum = new MasaustuModelDeposu.ModelDurumu();
            durum.toplamSayfa = 1;
            durum.sutun = 4;
            durum.satir = 4;
            durum.ogeler.add(new MasaustuKaydi("a1", MasaustuKaydi.TUR_UYGULAMA, "com.valid.app", "Valid",
                    MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 0, 1, 1));
            durum.ogeler.add(new MasaustuKaydi("a2", MasaustuKaydi.TUR_UYGULAMA, "com.uninstalled.app", "Ghost",
                    MasaustuKaydi.CONTAINER_MASAUSTU, 0, 1, 0, 1, 1));
            durum.ogeler.add(new MasaustuKaydi("t1", MasaustuKaydi.TUR_ARAC, "arac:wifi", "Wi-Fi",
                    MasaustuKaydi.CONTAINER_MASAUSTU, 0, 2, 0, 1, 1));
            durum.ogeler.add(new MasaustuKaydi("k1", MasaustuKaydi.TUR_KISAYOL, "kisayol:ks1", "Kısayol",
                    MasaustuKaydi.CONTAINER_MASAUSTU, 0, 3, 0, 1, 1));
            boolean kompaktEklendi = WidgetYoneticisi.widgetModelineEkleBellek(durum, 0, 102, 1, 1);
            boolean seritEklendi = WidgetYoneticisi.widgetModelineEkleBellek(durum, 0, 101, 4, 1);
            boolean onarildi = MasaustuButunlukDenetleyici.modeliDenetleVeOnarBellek(
                    durum, Collections.singleton("com.valid.app"));
            d.dogrula("Widget Yaşam Döngüsü: Bütünlük denetimi sonrası widget:101 ve widget:102 korunur, hayalet paket silinir",
                    kompaktEklendi && seritEklendi && onarildi
                            && durum.masaustundeBul(0, "widget:102") != null
                            && durum.masaustundeBul(0, "widget:101") != null
                            && durum.masaustundeBul(0, "arac:wifi") != null
                            && durum.masaustundeBul(0, "kisayol:ks1") != null
                            && durum.masaustundeBul(0, "com.valid.app") != null
                            && durum.masaustundeBul(0, "com.uninstalled.app") == null);

            // 8. Dolu sayfaya 4x1 widget ekleme taşması: mevcut simge üstüne binmez, yeni sayfa açar
            MasaustuModelDeposu.ModelDurumu doluDurum = new MasaustuModelDeposu.ModelDurumu();
            doluDurum.toplamSayfa = 1;
            doluDurum.sutun = 4;
            doluDurum.satir = 4;
            for (int r = 0; r < 4; r++) {
                for (int c = 0; c < 4; c++) {
                    doluDurum.ogeler.add(new MasaustuKaydi("f_" + r + "_" + c, MasaustuKaydi.TUR_UYGULAMA,
                            "com.app." + r + "." + c, "App", MasaustuKaydi.CONTAINER_MASAUSTU, 0, c, r, 1, 1));
                }
            }
            boolean tasmaEklendi = WidgetYoneticisi.widgetModelineEkleBellek(doluDurum, 0, 201, 4, 1);
            MasaustuKaydi w201 = doluDurum.idIleBul("w_201");
            d.dogrula("Dolu Sayfada Widget Taşması: 4x1 widget (0,0) üstüne binmez, yeni Sayfa 1 açılır",
                    tasmaEklendi && doluDurum.toplamSayfa == 2
                            && w201 != null && w201.sayfa == 1 && w201.cellX == 0 && w201.cellY == 0);

            // 9. Model seviyesinde Widget/Araç klasörleme engeli
            String klasorEngel1 = MasaustuModelDeposu.klasorOlusturVeBirlestirBellek(
                    durum, "a1", 0, "com.valid.app", "w_102", "widget:102",
                    2, 0, null, "Test");
            String klasorEngel2 = MasaustuModelDeposu.klasorOlusturVeBirlestirBellek(
                    durum, "a1", 0, "com.valid.app", "t1", "arac:wifi",
                    2, 0, null, "Test");
            d.dogrula("Domain Klasörleme Engeli: widget ve arac öğeleri klasörlenemez",
                    klasorEngel1 == null && klasorEngel2 == null
                            && !MasaustuModelDeposu.klasoreOgeTasiBellek(durum, "k_yok", "w_102", "widget:102", 2, 0, null));

            // 10. Tek Yazıcı V2: masaustuneOgeEkleBellek (dahili araç taşması + yeni sayfa)
            boolean aracTasma = MasaustuModelDeposu.masaustuneOgeEkleBellek(doluDurum, 0, "arac:serit_guc", 4, 1);
            MasaustuKaydi seritKayit = doluDurum.masaustundeBul(1, "arac:serit_guc");
            d.dogrula("Tek Yazıcı V2 Araç Ekleme: Dolu Sayfa 0'da arac:serit_guc Sayfa 1'e taşar",
                    aracTasma && seritKayit != null && seritKayit.sayfa == 1 && seritKayit.cellY == 1);

            // 11. ArkaPlanHavuzu ve UyumYardimcisi null güvenliği
            boolean havuzGuvenli = true;
            try {
                ArkaPlanHavuzu.calistir(null);
                UyumYardimcisi.arkaplanUygula(null, null);
            } catch (Throwable t) {
                havuzGuvenli = false;
            }
            d.dogrula("ArkaPlanHavuzu & UyumYardimcisi: Null girişlerde güvenli", havuzGuvenli);
        } finally {
            AyarBankasi.setTestSaglayici(null);
            gecici.delete();
        }
    }
}
