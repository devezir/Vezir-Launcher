package tests;

import com.tamekran.launcher.AyarBankasi;
import com.tamekran.launcher.JsonYardimcisi;
import com.tamekran.launcher.MasaustuKaydi;
import com.tamekran.launcher.MasaustuModelDeposu;
import com.tamekran.launcher.PaketDegisimAlicisi;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.util.Arrays;
import java.util.List;

/**
 * Test-only saf Java org.json ile uçtan uca JSON serileştirme, ayrıştırma
 * ve V2 MasaustuModelDeposu kalıcılık (round-trip) testleri.
 */
public final class JsonKalicilikTestleri {

    private JsonKalicilikTestleri() {}

    public static void calistir(KalicilikVeGocTestleri.Dogrulayici d) {
        System.out.println("\n[23/23] Gerçek JSON Uçtan Uca Kalıcılık (JVM Round-Trip) Testleri:");

        // 1. org.json RFC 8259 Türkçe / kaçış dizisi / iç içe doğrulama
        try {
            JSONObject kok = new JSONObject();
            kok.put("ad", "İğde & Şemsiye \"Test\"\nSatır2");
            kok.put("sayi", 42);
            kok.put("aktif", true);
            JSONArray dizi = new JSONArray();
            dizi.put("öğe1").put(99).put(false);
            kok.put("liste", dizi);

            JSONObject okunan = new JSONObject(kok.toString());
            d.dogrula("org.json Round-Trip: Türkçe ve kaçış dizileri birebir korunur",
                    "İğde & Şemsiye \"Test\"\nSatır2".equals(okunan.getString("ad")));
            d.dogrula("org.json Round-Trip: Sayı ve boolean tipleri korunur",
                    okunan.getInt("sayi") == 42 && okunan.getBoolean("aktif"));
            d.dogrula("org.json Round-Trip: İç içe JSONArray elemanları korunur",
                    okunan.getJSONArray("liste").length() == 3
                            && "öğe1".equals(okunan.getJSONArray("liste").getString(0))
                            && okunan.getJSONArray("liste").getInt(1) == 99);
        } catch (Exception e) {
            d.dogrula("org.json Round-Trip çalışır (" + e.getMessage() + ")", false);
        }

        // 2. JsonYardimcisi saf JSON round-trip testi
        List<String> girdiListe = Arrays.asList("com.whatsapp", "klasor:101", "arac:wifi");
        String listeJson = JsonYardimcisi.stringListesiToJson(girdiListe);
        List<String> cozulmusListe = JsonYardimcisi.jsonToStringListesi(listeJson);
        d.dogrula("JsonYardimcisi: String listesi JSON round-trip eksiksiz",
                cozulmusListe.size() == 3 && "klasor:101".equals(cozulmusListe.get(1)));

        // 3. MasaustuModelDeposu gerçek JSON serileştirme & ayrıştırma (çok sayfalı karışık model)
        MasaustuModelDeposu.ModelDurumu kaynak = new MasaustuModelDeposu.ModelDurumu();
        kaynak.sutun = 4;
        kaynak.satir = 6;
        kaynak.toplamSayfa = 2;
        kaynak.ogeler.add(new MasaustuKaydi(
                "u_1", MasaustuKaydi.TUR_UYGULAMA, "com.android.contacts", "",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 1, 2, 1, 1));
        kaynak.ogeler.add(new MasaustuKaydi(
                "w_77", MasaustuKaydi.TUR_WIDGET, "widget:77", "Widget",
                MasaustuKaydi.CONTAINER_MASAUSTU, 1, 0, 0, 4, 2));
        kaynak.ogeler.add(new MasaustuKaydi(
                "a_guc", MasaustuKaydi.TUR_ARAC, "arac:serit_guc", "",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 4, 4, 1));
        String kId = MasaustuModelDeposu.bosKlasorOlusturBellek(kaynak, 0, "İş & Finans");
        MasaustuModelDeposu.klasoreUygulamaEkleBellek(kaynak, kId, "com.bank.a");
        MasaustuModelDeposu.klasoreUygulamaEkleBellek(kaynak, kId, "com.bank.b");
        MasaustuModelDeposu.dockaOgeTasiBellek(
                kaynak, null, "com.android.dialer",
                com.tamekran.launcher.SuruklemeVerisi.KAYNAK_CEKMECE, 0, null, 0);

        String jsonMetin = MasaustuModelDeposu.durumdanJsonMetni(kaynak);
        MasaustuModelDeposu.ModelDurumu yuklenen = MasaustuModelDeposu.jsonMetnindenDurum(jsonMetin, 4, 6, 2, false);
        d.dogrula("V2 JSON Round-Trip: Toplam öğe sayısı korunur (7 öğe)",
                yuklenen.ogeler.size() == 7);
        d.dogrula("V2 JSON Round-Trip: Widget 4x2 boyutu ve sayfa=1 korunur",
                yuklenen.idIleBul("w_77") != null
                        && yuklenen.idIleBul("w_77").spanX == 4
                        && yuklenen.idIleBul("w_77").spanY == 2
                        && yuklenen.idIleBul("w_77").sayfa == 1);
        d.dogrula("V2 JSON Round-Trip: Klasör adı ve 2 iç öğesi korunur",
                yuklenen.klasorKaydiBul(kId) != null
                        && "İş & Finans".equals(yuklenen.klasorKaydiBul(kId).etiket)
                        && yuklenen.klasorOgeleri(kId).size() == 2);
        d.dogrula("V2 JSON Round-Trip: Dock öğesi korunur",
                yuklenen.docktaBul("com.android.dialer") != null);

        // 4. Bozuk JSON durumunda güvenli fallback (çökme yok)
        MasaustuModelDeposu.ModelDurumu bozukSonuc = MasaustuModelDeposu.jsonMetnindenDurum("{bozuk_json", 4, 6, 1, false);
        d.dogrula("V2 JSON Bozuk Veri: Çökmeden boş liste döner", bozukSonuc != null && bozukSonuc.ogeler.isEmpty());

        // 5. SahteBaglam ile tam V2 persistans döngüsü (yukle -> mutasyon -> kaydetDahili -> yukle)
        File gecici = new File(System.getProperty("java.io.tmpdir"), "tamekran_json_e2e_" + System.currentTimeMillis());
        SahteBaglam sahte = new SahteBaglam(gecici);
        AyarBankasi.setTestSaglayici(sahte);
        try {
            String yeniKlasorId = MasaustuModelDeposu.bosKlasorOlustur(null, 0, "Araç Kutum");
            MasaustuModelDeposu.klasoreUygulamaEkle(null, yeniKlasorId, "com.tool.one");
            MasaustuModelDeposu.klasoreUygulamaEkle(null, yeniKlasorId, "com.tool.two");

            MasaustuModelDeposu.ModelDurumu ilkOkuma = MasaustuModelDeposu.yukle(null);
            d.dogrula("Tam Persistans E2E: Klasör ve 2 uygulama JSON SharedPreferences'tan geri okundu",
                    ilkOkuma.klasorKaydiBul(yeniKlasorId) != null
                            && "Araç Kutum".equals(ilkOkuma.klasorKaydiBul(yeniKlasorId).etiket)
                            && ilkOkuma.klasorOgeleri(yeniKlasorId).size() == 2);

            // Klasörden 1 uygulama çıkarınca V2'de otomatik çözülüp JSON'a kalıcı yazılmalı
            MasaustuModelDeposu.klasordenUygulamaCikar(null, yeniKlasorId, "com.tool.one");
            MasaustuModelDeposu.ModelDurumu cozulmusOkuma = MasaustuModelDeposu.yukle(null);
            d.dogrula("Tam Persistans E2E: Tek öğeye düşen klasör çözülüp masaüstüne 'com.tool.two' olarak yazıldı",
                    cozulmusOkuma.klasorKaydiBul(yeniKlasorId) == null
                            && cozulmusOkuma.masaustundeBul(0, "com.tool.two") != null);

            // PaketDegisimAlicisi otomatik ekleme ve silme uçtan uca JSON kalıcılığı
            AyarBankasi.editorKaydet(AyarBankasi.getAyarlar(null).edit()
                    .putBoolean(PaketDegisimAlicisi.PREF_OTOMATIK_MASAUSTUNE_EKLE, true));
            PaketDegisimAlicisi.paketiSistemeEkle(null, "com.yeni.oyun");
            MasaustuModelDeposu.ModelDurumu paketSonrasi = MasaustuModelDeposu.yukle(null);
            d.dogrula("Tam Persistans E2E: Yeni yüklenen paket masaüstü V2 JSON'una otomatik eklendi",
                    paketSonrasi.masaustundeBul(0, "com.yeni.oyun") != null);

            PaketDegisimAlicisi.paketiSistemdenTemizle(null, "com.yeni.oyun");
            MasaustuModelDeposu.ModelDurumu silmeSonrasi = MasaustuModelDeposu.yukle(null);
            d.dogrula("Tam Persistans E2E: Kaldırılan paket masaüstü V2 JSON'undan temizlendi",
                    silmeSonrasi.masaustundeBul(0, "com.yeni.oyun") == null);
        } finally {
            AyarBankasi.setTestSaglayici(null);
            temizle(gecici);
        }
    }

    private static void temizle(File f) {
        if (f == null || !f.exists()) return;
        File[] alt = f.listFiles();
        if (alt != null) {
            for (File c : alt) {
                temizle(c);
            }
        }
        f.delete();
    }
}
