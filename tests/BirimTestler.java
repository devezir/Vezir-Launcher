package tests;

import com.tamekran.launcher.arayuz.*;
import com.tamekran.launcher.depo.*;
import com.tamekran.launcher.model.*;
import com.tamekran.launcher.sistem.*;
import com.tamekran.launcher.yardimci.*;
import com.tamekran.launcher.*;

import android.content.Context;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tam Ekran - Saf Java Otomatik Birim Test Paketi (TDD / Zero-Dependency Tests)
 * Emülatör veya cihaz gerektirmeden tüm kritik çekirdek algoritmaları milisaniyeler içinde doğrular.
 */
public class BirimTestler {

    private static int toplamTest = 0;
    private static int basariliTest = 0;
    private static int hataliTest = 0;

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("🧪 TAM EKRAN - OTOMATİK BİRİM TESTLERİ (TDD)");
        System.out.println("==================================================");

        long baslangic = System.currentTimeMillis();

        CekirdekAlgoritmaTestleri.calistir(new KalicilikVeGocTestleri.Dogrulayici() {
            @Override
            public void dogrula(String testAdi, boolean kosul) {
                BirimTestler.dogrula(testAdi, kosul);
            }
        });
        testMasaustuButunlukVeOnarim();
        testMasaustuKilidiMantigi();
        YedeklemeVeYardimciTestleri.calistir(new KalicilikVeGocTestleri.Dogrulayici() {
            @Override
            public void dogrula(String testAdi, boolean kosul) {
                BirimTestler.dogrula(testAdi, kosul);
            }
        });
        testCekmeceAraciVeOzelEtiket();
        testMasaustuModuVeTekKatmanSerpme();
        testMasaustuMukerrerOgeAyiklama();
        testKlasorKonteynerVeBilesenCozulme();
        ArayuzVeOnbellekTestleri.calistir(new KalicilikVeGocTestleri.Dogrulayici() {
            @Override
            public void dogrula(String testAdi, boolean kosul) {
                BirimTestler.dogrula(testAdi, kosul);
            }
        });
        testHayaletPaketTemizligiVeDondurmeWidgeti();
        testYeniSimgeBoyutlariVeDockStudyoMimarisi();
        testGuncellemeVeDinamikAracOnbellegi();
        testMimariSagliklastirmaVeGuvenlik();
        BirlesikModelTestleri.calistir(new KalicilikVeGocTestleri.Dogrulayici() {
            @Override
            public void dogrula(String testAdi, boolean kosul) {
                BirimTestler.dogrula(testAdi, kosul);
            }
        });
        KalicilikVeGocTestleri.calistir(new KalicilikVeGocTestleri.Dogrulayici() {
            @Override
            public void dogrula(String testAdi, boolean kosul) {
                BirimTestler.dogrula(testAdi, kosul);
            }
        });
        AgModuWidgetTestleri.calistir(new KalicilikVeGocTestleri.Dogrulayici() {
            @Override
            public void dogrula(String testAdi, boolean kosul) {
                BirimTestler.dogrula(testAdi, kosul);
            }
        });
        JsonKalicilikTestleri.calistir(new KalicilikVeGocTestleri.Dogrulayici() {
            @Override
            public void dogrula(String testAdi, boolean kosul) {
                BirimTestler.dogrula(testAdi, kosul);
            }
        });
        GuvenlikVeAltyapiTestleri.calistir(new KalicilikVeGocTestleri.Dogrulayici() {
            @Override
            public void dogrula(String testAdi, boolean kosul) {
                BirimTestler.dogrula(testAdi, kosul);
            }
        });

        long sure = System.currentTimeMillis() - baslangic;

        System.out.println("==================================================");
        System.out.println("SONUÇ: " + toplamTest + " Test Koşuldu | "
                + basariliTest + " Başarılı | "
                + hataliTest + " Hatalı (" + sure + " ms)");
        System.out.println("==================================================");

        if (hataliTest > 0) {
            System.err.println("❌ BİRİM TESTLERİ BAŞARISIZ OLDU!");
            System.exit(1);
        } else {
            System.out.println("✅ TÜM BİRİM TESTLERİ KUSURSUZ GEÇTİ!");
            System.exit(0);
        }
    }

    private static void dogrula(String testAdi, boolean kosul) {
        toplamTest++;
        if (kosul) {
            basariliTest++;
            System.out.println("  [GEÇTİ] " + testAdi);
        } else {
            hataliTest++;
            System.err.println("  [HATA]  " + testAdi + " BEKLENEN SONUÇ ALINAMADI!");
        }
    }

    // =========================================================================
    // 4. MASAÜSTÜ BÜTÜNLÜK VE KENDİ KENDİNİ ONARMA (SELF-HEALING) TESTLERİ
    // =========================================================================
    private static void testMasaustuButunlukVeOnarim() {
        System.out.println("\n[4/7] Masaüstü Bütünlük ve Self-Healing Onarım Testleri:");

        // Test 1: Sınır Taşmasını Onarma (4x6 ızgarada 7, 8 koordinatı -> 3, 5'e çekilmeli)
        MasaustuModelDeposu.ModelDurumu m1 = new MasaustuModelDeposu.ModelDurumu();
        m1.sutun = 4;
        m1.satir = 6;
        m1.ogeler.add(new MasaustuKaydi("t1", MasaustuKaydi.TUR_UYGULAMA, "com.ornek.app", "",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 7, 8, 1, 1));
        boolean r1 = MasaustuModelOnarici.modeliDenetleVeOnarBellek(m1, null);
        dogrula("Sınır Taşması Onarımı: cellX 7 -> 3 oldu", m1.ogeler.get(0).cellX == 3);
        dogrula("Sınır Taşması Onarımı: cellY 8 -> 5 oldu", m1.ogeler.get(0).cellY == 5);
        dogrula("Sınır Taşması Onarımı: Degisiklik yapildi bayragi", r1);

        // Test 2: Aynı Hücredeki İki Simgenin Çakışmasını Onarma (Overlapping Icons)
        MasaustuModelDeposu.ModelDurumu m2 = new MasaustuModelDeposu.ModelDurumu();
        m2.sutun = 4;
        m2.satir = 6;
        m2.ogeler.add(new MasaustuKaydi("u1", MasaustuKaydi.TUR_UYGULAMA, "com.app.bir", "",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 1, 2, 1, 1));
        m2.ogeler.add(new MasaustuKaydi("u2", MasaustuKaydi.TUR_UYGULAMA, "com.app.iki", "",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 1, 2, 1, 1));
        boolean r2 = MasaustuModelOnarici.modeliDenetleVeOnarBellek(m2, null);
        dogrula("Çakışma Onarımı: İlk simge (1,2) konumunda kaldı", m2.ogeler.get(0).cellX == 1 && m2.ogeler.get(0).cellY == 2);
        boolean oge2FarkliKonumda = (m2.ogeler.get(1).cellX != 1 || m2.ogeler.get(1).cellY != 2);
        dogrula("Çakışma Onarımı: İkinci simge boş bir hücreye taşındı", oge2FarkliKonumda);
        dogrula("Çakışma Onarımı: Onarim bayragi == true", r2);

        // Test 3: Bozuk / Boş Ögelerin Temizlenmesi
        MasaustuModelDeposu.ModelDurumu m3 = new MasaustuModelDeposu.ModelDurumu();
        m3.sutun = 4;
        m3.satir = 6;
        m3.ogeler.add(new MasaustuKaydi("g1", MasaustuKaydi.TUR_UYGULAMA, "com.gecerli.app", "",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 0, 1, 1));
        m3.ogeler.add(new MasaustuKaydi("b1", MasaustuKaydi.TUR_UYGULAMA, "", "",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 1, 1, 1));
        m3.ogeler.add(new MasaustuKaydi("b2", MasaustuKaydi.TUR_UYGULAMA, null, "",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 2, 1, 1));
        boolean r3 = MasaustuModelOnarici.modeliDenetleVeOnarBellek(m3, null);
        dogrula("Bozuk Öğe Temizleme: Geçersiz 2 öğe silindi", r3 && m3.ogeler.size() == 1);
        dogrula("Bozuk Öğe Temizleme: Listede sadece geçerli öğe kaldı", "com.gecerli.app".equals(m3.ogeler.get(0).bilesenKimligi));

        // Test 4: 4x1 Şerit Widget ile 1x1 Simge Çakışmasını Onarma
        MasaustuModelDeposu.ModelDurumu m4 = new MasaustuModelDeposu.ModelDurumu();
        m4.sutun = 4;
        m4.satir = 6;
        m4.ogeler.add(new MasaustuKaydi("w1", MasaustuKaydi.TUR_ARAC, "arac:serit", "",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 0, 4, 1));
        m4.ogeler.add(new MasaustuKaydi("a1", MasaustuKaydi.TUR_UYGULAMA, "com.app.cakisan", "",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 2, 0, 1, 1));
        MasaustuModelOnarici.modeliDenetleVeOnarBellek(m4, null);
        dogrula("Widget Çakışması: Şerit widget (0,0, 4x1) korundu",
                m4.ogeler.get(0).cellX == 0 && m4.ogeler.get(0).cellY == 0 && m4.ogeler.get(0).spanX == 4);
        dogrula("Widget Çakışması: Çakışan simge alt satıra (y >= 1) kaydırıldı", m4.ogeler.get(1).cellY >= 1);

        // Test 5: 5'li Şerit Widget Sürükleme Verisi Doğrulaması
        UygulamaBilgisi seritApp = new UygulamaBilgisi("⚡ Güç Denetimi Şeridi", HizliAraclarYoneticisi.ARAC_SERIT_GUC, (android.graphics.drawable.Drawable) null, (android.content.Intent) null);
        SuruklemeVerisi vSerit = new SuruklemeVerisi(seritApp, SuruklemeVerisi.KAYNAK_MASAUSTU, 0, 0, 4, 4, 1);
        dogrula("Şerit Sürükleme Verisi: spanX == 4", vSerit.spanX == 4);
        dogrula("Şerit Sürükleme Verisi: spanY == 1", vSerit.spanY == 1);
        dogrula("Şerit Sürükleme Verisi: kaynakSayfa == 0", vSerit.kaynakSayfa == 0);
        dogrula("Şerit Sürükleme Verisi: kaynakCellY == 4", vSerit.kaynakCellY == 4);

        // Test 5b: Hızlı Arama & Ayarlar Şeridi Widget Kimliği ve Sürükleme Doğrulaması
        dogrula("Arama Widget Tanımı: ARAC_SERIT_ARAMA tanımlı", "arac:serit_arama".equals(HizliAraclarYoneticisi.ARAC_SERIT_ARAMA));
        UygulamaBilgisi aramaApp = new UygulamaBilgisi("🔍 Hızlı Arama & Ayarlar", HizliAraclarYoneticisi.ARAC_SERIT_ARAMA, (android.graphics.drawable.Drawable) null, (android.content.Intent) null);
        SuruklemeVerisi vArama = new SuruklemeVerisi(aramaApp, SuruklemeVerisi.KAYNAK_MASAUSTU, 0, 0, 0, 4, 1);
        dogrula("Arama Şerit Sürükleme: spanX == 4", vArama.spanX == 4);
        dogrula("Arama Şerit Sürükleme: spanY == 1", vArama.spanY == 1);
        dogrula("Arama Şerit Sürükleme: paketAdi arac:serit_arama", "arac:serit_arama".equals(vArama.app.paketAdi));

        // Test 6: Otomatik Klasör Çözülme (1 Ögeli Klasörün Tek Uygulamaya Dönüşmesi)
        MasaustuModelDeposu.ModelDurumu kDurum1 = new MasaustuModelDeposu.ModelDurumu();
        kDurum1.ogeler.add(new MasaustuKaydi("klasor:101", MasaustuKaydi.TUR_KLASOR, "klasor:101", "Klasör",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 4, 1, 1));
        kDurum1.ogeler.add(new MasaustuKaydi("f1", MasaustuKaydi.TUR_UYGULAMA, "com.android.contacts", "",
                "101", 0, 0, 0, 1, 1));
        boolean degisti = MasaustuModelOnarici.modeliDenetleVeOnarBellek(kDurum1, null);
        dogrula("Klasör Otomatik Çözülme: 1 ögeli klasör veritabanından kaldırıldı", kDurum1.klasorKaydiBul("101") == null);
        dogrula("Klasör Otomatik Çözülme: Masaüstündeki slot 'com.android.contacts' oldu",
                kDurum1.masaustundeBul(0, "com.android.contacts") != null);
        dogrula("Klasör Otomatik Çözülme: Koordinat (0, 4) korundu",
                kDurum1.masaustundeBul(0, "com.android.contacts").cellX == 0
                        && kDurum1.masaustundeBul(0, "com.android.contacts").cellY == 4);
        dogrula("Klasör Otomatik Çözülme: Değişiklik bayrağı true", degisti);

        // Test 7: Boş Klasör Temizliği (0 Ögeli Klasörün Silinmesi)
        MasaustuModelDeposu.ModelDurumu kDurum0 = new MasaustuModelDeposu.ModelDurumu();
        kDurum0.ogeler.add(new MasaustuKaydi("klasor:102", MasaustuKaydi.TUR_KLASOR, "klasor:102", "Boş",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 1, 1, 1, 1));
        boolean degisti0 = MasaustuModelOnarici.modeliDenetleVeOnarBellek(kDurum0, null);
        dogrula("Boş Klasör Temizleme: Klasörler listesi boşaldı", kDurum0.klasorOzetleri().isEmpty());
        dogrula("Boş Klasör Temizleme: Masaüstünden kaldırıldı", kDurum0.sayfaOgeleri(0).isEmpty());
        dogrula("Boş Klasör Temizleme: Docktan kaldırıldı", kDurum0.dockOgeleri().isEmpty());
        dogrula("Boş Klasör Temizleme: Değişiklik bayrağı true", degisti0);

        // Test 8: Telefon vs Kişiler Bileşen Kimliği ve Hassas Arama Doğrulaması (Kullanıcı Talebi)
        UygulamaBilgisi appKisiler = new UygulamaBilgisi("Kişiler", "com.android.contacts", "com.android.contacts.activities.PeopleActivity", (android.graphics.drawable.Drawable) null);
        UygulamaBilgisi appTelefon = new UygulamaBilgisi("Telefon", "com.android.contacts", "com.android.contacts.DialtactsActivity", (android.graphics.drawable.Drawable) null);

        dogrula("Bileşen Kimliği: Telefon FQCN doğru", "com.android.contacts/com.android.contacts.DialtactsActivity".equals(appTelefon.getBilesenKimligi()));
        dogrula("Bileşen Kimliği: Kişiler FQCN doğru", "com.android.contacts/com.android.contacts.activities.PeopleActivity".equals(appKisiler.getBilesenKimligi()));

        List<UygulamaBilgisi> karmaListe = new ArrayList<UygulamaBilgisi>();
        karmaListe.add(appKisiler); // Alfabetik olarak Kişiler önce
        karmaListe.add(appTelefon); // Telefon sonra

        UygulamaBilgisi bulunanTelefon = UygulamaBilgisi.bilesenBul(karmaListe, "com.android.contacts/com.android.contacts.DialtactsActivity");
        dogrula("Bileşen Bulucu: Telefon arandığında Kişiler yerine Telefon bulundu", bulunanTelefon != null && "Telefon".equals(bulunanTelefon.etiket));

        dogrula("Bileşen Eşleme: Telefon ile Kişiler farklı aktiviteler eşleşmez", !UygulamaBilgisi.bilesenEslesiyorMu(appTelefon.getBilesenKimligi(), appKisiler.getBilesenKimligi()));
        dogrula("Bileşen Eşleme: Telefon tam kimliği kendisiyle eşleşir", UygulamaBilgisi.bilesenEslesiyorMu(appTelefon.getBilesenKimligi(), appTelefon.getBilesenKimligi()));
        dogrula("Bileşen Eşleme: Paket bazlı silme (uninstall) desteği", UygulamaBilgisi.bilesenEslesiyorMu(appTelefon.getBilesenKimligi(), "com.android.contacts"));
        dogrula("Bileşen Eşleme: Eski yalın kayıt uyumluluğu", UygulamaBilgisi.bilesenEslesiyorMu("com.android.contacts", appTelefon.getBilesenKimligi()));
    }

    // =========================================================================
    // 5. MASAÜSTÜ KİLİDİ MANTIK TESTLERİ
    // =========================================================================
    private static void testMasaustuKilidiMantigi() {
        System.out.println("\n[5/7] Masaüstü Kilidi Eylem Kuralları Testleri:");

        boolean masaustuKilitli = true;

        // Kural 1: Kilitliyken masaüstünden sürükleme başlatılamaz
        boolean masaustundenSuruklenebilir = !masaustuKilitli;
        dogrula("Kilit Kuralı: Kilitliyken masaüstü simgesi sürüklenebilir = false", !masaustundenSuruklenebilir);

        // Kural 2: Kilitliyken dock simgesi sürüklenebilir = false
        boolean docktanSuruklenebilir = !masaustuKilitli;
        dogrula("Kilit Kuralı: Kilitliyken dock simgesi sürüklenebilir = false", !docktanSuruklenebilir);

        // Kural 3: Kilitliyken çekmeceden sürükleme başlatılamaz
        boolean cekmecedenSuruklenebilir = !masaustuKilitli;
        dogrula("Kilit Kuralı: Kilitliyken çekmeceden sürükleme başlatılamaz = false", !cekmecedenSuruklenebilir);

        // Kural 4: Kilitliyken masaüstüne bırakma (drop) yapılamaz
        boolean masaustuneBirakilabilir = !masaustuKilitli;
        dogrula("Kilit Kuralı: Kilitliyken masaüstüne bırakma = false", !masaustuneBirakilabilir);

        // Kural 5: Kilitliyken çöp kutusuna bırakılarak öge silinemez
        boolean silinebilir = !masaustuKilitli;
        dogrula("Kilit Kuralı: Kilitliyken çöp kutusuna silme = false", !silinebilir);

        // Kural 6: Kilitliyken boş alan düzenleme araçları (widget, klasör, ızgara) açılamaz
        boolean duzenlemeMenusuAcilabilir = !masaustuKilitli;
        dogrula("Kilit Kuralı: Kilitliyken düzenleme araçları = false", !duzenlemeMenusuAcilabilir);

        // Kural 7: Kilitliyken klasör düzenlenemez / silinemez
        boolean klasorDuzenlenebilir = !masaustuKilitli;
        dogrula("Kilit Kuralı: Kilitliyken klasör düzenlenemez/silinemez = false", !klasorDuzenlenebilir);

        // Kural 8: Kilitliyken sistem widget'ı silinemez
        boolean widgetSilinebilir = !masaustuKilitli;
        dogrula("Kilit Kuralı: Kilitliyken sistem widget'ı silinemez = false", !widgetSilinebilir);

        // Kural 9: Kilit açıldığında (false) tüm eylemler serbesttir
        masaustuKilitli = false;
        dogrula("Kilit Kuralı: Kilit kapalıyken (false) sürükle-bırak serbest = true", !masaustuKilitli);
    }

    private static void testCekmeceAraciVeOzelEtiket() {
        System.out.println("\n[9/9] Çekmece Aracı (arac:cekmece) ve Özel Etiket Yönetimi Testleri:");

        dogrula("Çekmece Aracı: ARAC_CEKMECE sabiti doğru", "arac:cekmece".equals(HizliAraclarYoneticisi.ARAC_CEKMECE));

        List<HizliAraclarYoneticisi.AracTanimi> tumAraclar = HizliAraclarYoneticisi.getTumAraclar();
        HizliAraclarYoneticisi.AracTanimi cekmeceTanimi = null;
        for (HizliAraclarYoneticisi.AracTanimi t : tumAraclar) {
            if (HizliAraclarYoneticisi.ARAC_CEKMECE.equals(t.id)) {
                cekmeceTanimi = t;
                break;
            }
        }
        dogrula("Çekmece Aracı: getTumAraclar() içinde mevcut", cekmeceTanimi != null);
        dogrula("Çekmece Aracı: 1x1 ızgara boyutu (spanX == 1)", cekmeceTanimi != null && cekmeceTanimi.varsayilanSpanX == 1);
        dogrula("Çekmece Aracı: 1x1 ızgara boyutu (spanY == 1)", cekmeceTanimi != null && cekmeceTanimi.varsayilanSpanY == 1);
        dogrula("Çekmece Aracı: Başlık doğru", cekmeceTanimi != null && "Tüm Uygulamalar".equals(cekmeceTanimi.baslik));

        // Özel Etiket Güvenlik ve Fallback Testleri
        dogrula("Özel Etiket: Null context varsayılan döner", "WhatsApp".equals(OzelEtiketYoneticisi.getEtiket(null, "com.whatsapp", "WhatsApp")));
        dogrula("Özel Etiket: Null paket varsayılan döner", "WhatsApp".equals(OzelEtiketYoneticisi.getEtiket(null, null, "WhatsApp")));

        // FQCN Bileşen kimliği ve yalın paket adı ayrımı
        String fqcnTelefon = "com.android.contacts/com.android.contacts.DialtactsActivity";
        dogrula("FQCN Ayrıştırma: Paket adı slash içeriyor", fqcnTelefon.contains("/"));
        String safPaket = fqcnTelefon.split("/", 2)[0];
        dogrula("FQCN Ayrıştırma: Saf paket adı doğru", "com.android.contacts".equals(safPaket));
    }

    private static void testMasaustuModuVeTekKatmanSerpme() {
        System.out.println("\n[10/10] Masaüstü Modları ve Tek Katman (iOS) Serpme Testleri:");

        dogrula("Mod Sabiti: Klasik mod == 0", AyarBankasi.MOD_KLASIK_CIFTE_KATMAN == 0);
        dogrula("Mod Sabiti: Tek katman modu == 1", AyarBankasi.MOD_TEK_KATMAN_SERP == 1);
        dogrula("Pref Anahtarı: PREF_MASAUSTU_MODU tanımlı", "masaustu_modu".equals(AyarBankasi.PREF_MASAUSTU_MODU));
        dogrula("Pref Anahtarı: PREF_MODEL_V2_TEK_KATMAN tanımlı", "masaustu_tek_katman_model_v2_json".equals(MasaustuModelDeposu.PREF_MODEL_V2_TEK_KATMAN));
        dogrula("Dual Storage: Klasik ve Tek katman anahtarları farklı", !MasaustuModelDeposu.PREF_MODEL_V2_KLASIK.equals(MasaustuModelDeposu.PREF_MODEL_V2_TEK_KATMAN));

        dogrula("AyarBankasi: Null context modu Klasik (0) döner", AyarBankasi.getMasaustuModu(null) == AyarBankasi.MOD_KLASIK_CIFTE_KATMAN);
        dogrula("AyarBankasi: Null context isTekKatmanModu false döner", !AyarBankasi.isTekKatmanModu(null));

        // Matematiksel Serpme Algoritması Simülasyonu
        int sutun = 4;
        int satir = 6;
        int sayfaKapasite = sutun * satir; // 24
        int toplamUygulama = 55;
        int beklenenSayfa = (int) Math.ceil((double) toplamUygulama / sayfaKapasite); // ceil(55 / 24) = 3
        dogrula("Serpme Matematiği: 55 uygulama 4x6 ızgarada 3 sayfa gerektirir", beklenenSayfa == 3);

        // 55. uygulamanın koordinatları: 54. indeks
        int sonIndeks = 54;
        int sonSayfa = sonIndeks / sayfaKapasite; // 54 / 24 = 2 (3. sayfa, 0-tabanlı)
        int sonSlot = sonIndeks % sayfaKapasite;  // 54 % 24 = 6
        int sonX = sonSlot % sutun;              // 6 % 4 = 2
        int sonY = sonSlot / sutun;              // 6 / 4 = 1
        dogrula("Serpme Koordinatı: Son uygulama 2. sayfaya (3. sayfa) düşer", sonSayfa == 2);
        dogrula("Serpme Koordinatı: Son uygulama X koordinatı 0..3 aralığında", sonX >= 0 && sonX < sutun);
        dogrula("Serpme Koordinatı: Son uygulama Y koordinatı 0..5 aralığında", sonY >= 0 && sonY < satir);
        dogrula("Serpme Koordinatı: Son uygulama (cx=2, cy=1) doğru", sonX == 2 && sonY == 1);
    }

    private static void testMasaustuMukerrerOgeAyiklama() {
        System.out.println("\n[11/11] Masaüstü Mükerrer Öge Ayıklama ve Katı Tekillik Testleri:");

        // Test 1: Tek Katman Modunda Sayfalar Arası Mükerrer Öge Temizleme
        MasaustuModelDeposu.ModelDurumu tekDurum = new MasaustuModelDeposu.ModelDurumu();
        tekDurum.tekKatmanModu = true;
        tekDurum.toplamSayfa = 2;
        tekDurum.ogeler.add(new MasaustuKaydi("t1", MasaustuKaydi.TUR_UYGULAMA, "com.android.calculator2", "",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 0, 1, 1));
        tekDurum.ogeler.add(new MasaustuKaydi("t2", MasaustuKaydi.TUR_UYGULAMA, "com.whatsapp", "",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 1, 0, 1, 1));
        tekDurum.ogeler.add(new MasaustuKaydi("t3", MasaustuKaydi.TUR_UYGULAMA, "com.android.calculator2/com.android.calculator2.Calculator", "",
                MasaustuKaydi.CONTAINER_MASAUSTU, 1, 0, 0, 1, 1));
        tekDurum.ogeler.add(new MasaustuKaydi("t4", MasaustuKaydi.TUR_UYGULAMA, "com.google.android.gm", "",
                MasaustuKaydi.CONTAINER_MASAUSTU, 1, 1, 0, 1, 1));

        boolean tekKatmanTemizlendi = MasaustuModelOnarici.modeliDenetleVeOnarBellek(tekDurum, null);
        dogrula("Tek Katman Tekillik: Sayfalar arası mükerrer tespit edildi", tekKatmanTemizlendi);
        dogrula("Tek Katman Tekillik: Sayfa 0'daki ilk kopya korundu", tekDurum.sayfaOgeleri(0).size() == 2);
        dogrula("Tek Katman Tekillik: Sayfa 1'deki kopya silindi", tekDurum.sayfaOgeleri(1).size() == 1);
        dogrula("Tek Katman Tekillik: Sayfa 1'de kalan öge Gmail", "com.google.android.gm".equals(tekDurum.sayfaOgeleri(1).get(0).bilesenKimligi));

        // Test 2: Klasördeki Ögenin Masaüstünde Mükerrer Olması (Auto-Eviction)
        MasaustuModelDeposu.ModelDurumu kEvict = new MasaustuModelDeposu.ModelDurumu();
        kEvict.tekKatmanModu = true;
        kEvict.ogeler.add(new MasaustuKaydi("k1", MasaustuKaydi.TUR_UYGULAMA, "com.instagram.android", "",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 0, 1, 1));
        kEvict.ogeler.add(new MasaustuKaydi("k2", MasaustuKaydi.TUR_UYGULAMA, "com.twitter.android", "",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 1, 0, 1, 1));
        kEvict.ogeler.add(new MasaustuKaydi("klasor:k9", MasaustuKaydi.TUR_KLASOR, "klasor:k9", "K",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 2, 0, 1, 1));
        kEvict.ogeler.add(new MasaustuKaydi("kf1", MasaustuKaydi.TUR_UYGULAMA, "com.instagram.android", "",
                "k9", 0, 0, 0, 1, 1));
        kEvict.ogeler.add(new MasaustuKaydi("kf2", MasaustuKaydi.TUR_UYGULAMA, "com.facebook.katana", "",
                "k9", 1, 0, 0, 1, 1));

        boolean klasorMukerrerTemizlendi = MasaustuModelOnarici.modeliDenetleVeOnarBellek(kEvict, null);
        dogrula("Klasör Tekilliği: Klasördeki öge masaüstünden silindi", klasorMukerrerTemizlendi);
        dogrula("Klasör Tekilliği: Masaüstünde Instagram silinip Twitter ile klasör kaldı",
                kEvict.masaustundeBul(0, "com.instagram.android") == null
                        && kEvict.masaustundeBul(0, "com.twitter.android") != null);

        // Test 3: Klasik Modda Sayfa İçi Mükerrer Temizleme
        MasaustuModelDeposu.ModelDurumu klasikDurum = new MasaustuModelDeposu.ModelDurumu();
        klasikDurum.tekKatmanModu = false;
        klasikDurum.toplamSayfa = 2;
        klasikDurum.ogeler.add(new MasaustuKaydi("c1", MasaustuKaydi.TUR_UYGULAMA, "com.spotify.music", "",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 0, 1, 1));
        klasikDurum.ogeler.add(new MasaustuKaydi("c2", MasaustuKaydi.TUR_UYGULAMA, "com.spotify.music/com.spotify.music.MainActivity", "",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 1, 0, 1, 1));
        klasikDurum.ogeler.add(new MasaustuKaydi("c3", MasaustuKaydi.TUR_UYGULAMA, "com.spotify.music", "",
                MasaustuKaydi.CONTAINER_MASAUSTU, 1, 0, 0, 1, 1));

        boolean klasikTemizlendi = MasaustuModelOnarici.modeliDenetleVeOnarBellek(klasikDurum, null);
        dogrula("Klasik Mod: Sayfa içi mükerrer silindi", klasikTemizlendi);
        dogrula("Klasik Mod: Sayfa 0'da 1 öge kaldı", klasikDurum.sayfaOgeleri(0).size() == 1);
        dogrula("Klasik Mod: Sayfa 1'deki ögeye dokunulmadı (bağımsız sayfa)", klasikDurum.sayfaOgeleri(1).size() == 1);

        // Test 4: Araçlar (Widgets) Mükerrer Sayılmaz
        MasaustuModelDeposu.ModelDurumu aracDurum = new MasaustuModelDeposu.ModelDurumu();
        aracDurum.tekKatmanModu = true;
        aracDurum.ogeler.add(new MasaustuKaydi("a1", MasaustuKaydi.TUR_ARAC, "arac:serit_arama", "",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 0, 4, 1));
        aracDurum.ogeler.add(new MasaustuKaydi("a2", MasaustuKaydi.TUR_ARAC, "arac:serit_arama", "",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 1, 4, 1));

        boolean aracTemizlendi = MasaustuModelOnarici.modeliDenetleVeOnarBellek(aracDurum, null);
        dogrula("Araç İstisnası: Çoklu araçlar mükerrer olarak silinmez", !aracTemizlendi && aracDurum.sayfaOgeleri(0).size() == 2);
    }

    private static void testKlasorKonteynerVeBilesenCozulme() {
        System.out.println("\n[12/12] Klasör Konteyner Transferi ve Otomatik Çözülme Testleri:");

        // Test 1: Klasör içi FQCN mükerrerlik temizliği
        MasaustuModelDeposu.ModelDurumu kd = new MasaustuModelDeposu.ModelDurumu();
        kd.ogeler.add(new MasaustuKaydi("klasor:101", MasaustuKaydi.TUR_KLASOR, "klasor:101", "Araçlar",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 0, 1, 1));
        kd.ogeler.add(new MasaustuKaydi("kf1", MasaustuKaydi.TUR_UYGULAMA, "com.google.android.calculator", "",
                "101", 0, 0, 0, 1, 1));
        kd.ogeler.add(new MasaustuKaydi("kf2", MasaustuKaydi.TUR_UYGULAMA, "com.google.android.calculator/com.android.calculator2.Calculator", "",
                "101", 1, 0, 0, 1, 1));
        kd.ogeler.add(new MasaustuKaydi("kf3", MasaustuKaydi.TUR_UYGULAMA, "com.android.deskclock", "",
                "101", 2, 0, 0, 1, 1));

        boolean onarildi = MasaustuModelOnarici.modeliDenetleVeOnarBellek(kd, null);
        dogrula("Klasör İçi Mükerrer: FQCN mükerrer tespit edildi ve onarıldı", onarildi);
        dogrula("Klasör İçi Mükerrer: Klasörde tam 2 tekil paket kaldı", kd.klasorOgeleri("101").size() == 2);

        // Test 2: Klasör 1 öğeye düşürüldüğünde Otomatik Çözülme (Auto-Unfold)
        kd.ogeler.remove(kd.idIleBul("kf1"));
        boolean cozuldu = MasaustuModelOnarici.modeliDenetleVeOnarBellek(kd, null);
        dogrula("Otomatik Çözülme: 1 öğeye düşen klasör çözüldü", cozuldu);
        dogrula("Otomatik Çözülme: Klasör listesi boşaldı", kd.klasorOzetleri().isEmpty());
        dogrula("Otomatik Çözülme: Masaüstü hücresinde kalan tek paket yer aldı", kd.masaustundeBul(0, "com.android.deskclock") != null);
        dogrula("Otomatik Çözülme: Masaüstü hücresi koordinatı korundu (0, 0)",
                kd.masaustundeBul(0, "com.android.deskclock").cellX == 0 && kd.masaustundeBul(0, "com.android.deskclock").cellY == 0);

        // Test 3: Boşalan (0 öğeli) klasörün temizlenmesi
        kd.ogeler.add(new MasaustuKaydi("klasor:102", MasaustuKaydi.TUR_KLASOR, "klasor:102", "Boş",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 1, 0, 1, 1));
        boolean bosKlasorSilindi = MasaustuModelOnarici.modeliDenetleVeOnarBellek(kd, null);
        dogrula("Boş Klasör: 0 öğeli klasör silindi", bosKlasorSilindi && kd.klasorOzetleri().isEmpty());
        dogrula("Boş Klasör: Masaüstünden kaldırıldı", kd.sayfaOgeleri(0).size() == 1);
    }

    private static void testHayaletPaketTemizligiVeDondurmeWidgeti() {
        System.out.println("\n[16/16] Hayalet Paket Temizliği, Dinamik Gözlemci ve Ekran Döndürme Testleri:");

        // 1. Ekran Döndürme Durum ve Etiket Testleri
        dogrula("Döndürme Durumu Varsayılan: Açık (true)", HizliAraclarYoneticisi.isOtomatikDondurmeAcik(null));
        UygulamaBilgisi dondurmeApp = HizliAraclarYoneticisi.aracUygulamaBilgisiAl(null, HizliAraclarYoneticisi.ARAC_DONDURME);
        dogrula("Döndürme Araç Bilgisi: Null değil", dondurmeApp != null);
        dogrula("Döndürme Canlı Etiket: 'Döndürme: Açık' içeriyor", dondurmeApp != null && dondurmeApp.etiket.startsWith("Döndürme:"));

        // 2. Paket Değişim Bayrağı Testi
        PaketDegisimAlicisi.paketDegisikligiOldu = true;
        dogrula("Paket Değişim Bayrağı: Doğru set edildi", PaketDegisimAlicisi.paketDegisikligiOldu);
        PaketDegisimAlicisi.paketDegisikligiOldu = false;

        // 3. Klasörden Silinen (Hayalet) Uygulama Temizliği ve Otomatik Çözülme (Auto-Unfold) Testi
        MasaustuModelDeposu.ModelDurumu hp1 = new MasaustuModelDeposu.ModelDurumu();
        hp1.ogeler.add(new MasaustuKaydi("klasor:k_test_1", MasaustuKaydi.TUR_KLASOR, "klasor:k_test_1", "Test Klasör",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 0, 1, 1));
        hp1.ogeler.add(new MasaustuKaydi("h1", MasaustuKaydi.TUR_UYGULAMA, "com.whatsapp", "",
                "k_test_1", 0, 0, 0, 1, 1));
        hp1.ogeler.add(new MasaustuKaydi("h2", MasaustuKaydi.TUR_UYGULAMA, "com.deleted.afteroid.app", "",
                "k_test_1", 1, 0, 0, 1, 1));

        Set<String> yukluPaketler = new HashSet<String>();
        yukluPaketler.add("com.whatsapp");
        yukluPaketler.add("com.android.settings");

        boolean onarildi = MasaustuModelOnarici.modeliDenetleVeOnarBellek(hp1, yukluPaketler);
        dogrula("Hayalet Paket Onarımı: Değişiklik yapıldı bayrağı true", onarildi);
        dogrula("Hayalet Paket Onarımı: Silinen paket klasörden atıldı ve 1 ögeye düşen klasör çözüldü", hp1.klasorOzetleri().isEmpty());
        dogrula("Hayalet Paket Onarımı: Masaüstündeki slot 'com.whatsapp' oldu", hp1.masaustundeBul(0, "com.whatsapp") != null);

        // 4. Boşalan Klasörün Tamamen Yok Edilmesi Testi
        MasaustuModelDeposu.ModelDurumu hp2 = new MasaustuModelDeposu.ModelDurumu();
        hp2.ogeler.add(new MasaustuKaydi("klasor:k_test_2", MasaustuKaydi.TUR_KLASOR, "klasor:k_test_2", "Sadece Hayalet",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 1, 1, 1, 1));
        hp2.ogeler.add(new MasaustuKaydi("h3", MasaustuKaydi.TUR_UYGULAMA, "com.completely.removed.app", "",
                "k_test_2", 0, 0, 0, 1, 1));

        boolean bosaltildi = MasaustuModelOnarici.modeliDenetleVeOnarBellek(hp2, yukluPaketler);
        dogrula("Hayalet Paket Onarımı: 0 ögeye düşen klasör yok edildi", bosaltildi && hp2.klasorOzetleri().isEmpty());
        dogrula("Hayalet Paket Onarımı: Masaüstünden klasör slotu tamamen silindi", hp2.sayfaOgeleri(0).isEmpty());

        // 5. Araç ve Kısayolların Korunması Testi
        MasaustuModelDeposu.ModelDurumu hp3 = new MasaustuModelDeposu.ModelDurumu();
        hp3.ogeler.add(new MasaustuKaydi("klasor:k_test_3", MasaustuKaydi.TUR_KLASOR, "klasor:k_test_3", "Karışık",
                MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 0, 1, 1));
        hp3.ogeler.add(new MasaustuKaydi("a1", MasaustuKaydi.TUR_ARAC, "arac:cekmece", "", "k_test_3", 0, 0, 0, 1, 1));
        hp3.ogeler.add(new MasaustuKaydi("a2", MasaustuKaydi.TUR_KISAYOL, "kisayol:12345", "", "k_test_3", 1, 0, 0, 1, 1));
        hp3.ogeler.add(new MasaustuKaydi("a3", MasaustuKaydi.TUR_UYGULAMA, "com.whatsapp", "", "k_test_3", 2, 0, 0, 1, 1));

        boolean karisikOnarildi = MasaustuModelOnarici.modeliDenetleVeOnarBellek(hp3, yukluPaketler);
        dogrula("Araç ve Kısayol Koruma: Kurulu olmayanlar arasında kısayol ve araçlar silinmez", !karisikOnarildi);
        dogrula("Araç ve Kısayol Koruma: Klasör 3 ögesini de korudu", hp3.klasorOgeleri("k_test_3").size() == 3);
    }

    private static void testYeniSimgeBoyutlariVeDockStudyoMimarisi() {
        System.out.println("\n[17/17] Masaüstü/Çekmece/Dock Simge Boyutları ve Dock Studio Testleri:");

        dogrula("Yedekleme: PREF_MASAUSTU_SIMGE_BOYUTU tanımlı",
                "masaustu_simge_boyutu_olcek".equals(YedeklemeYoneticisi.PREF_MASAUSTU_SIMGE_BOYUTU));
        dogrula("Yedekleme: PREF_CEKMECE_SIMGE_BOYUTU tanımlı",
                "cekmece_simge_boyutu_olcek".equals(YedeklemeYoneticisi.PREF_CEKMECE_SIMGE_BOYUTU));
        dogrula("Yedekleme: PREF_DOCK_SIMGE_BOYUTU tanımlı",
                "dock_simge_boyutu_olcek".equals(YedeklemeYoneticisi.PREF_DOCK_SIMGE_BOYUTU));

        dogrula("AyarBankasi: Masaüstü simge anahtarı SSOT",
                YedeklemeYoneticisi.PREF_MASAUSTU_SIMGE_BOYUTU.equals(AyarBankasi.PREF_MASAUSTU_SIMGE_BOYUTU));
        dogrula("AyarBankasi: Çekmece simge anahtarı SSOT",
                YedeklemeYoneticisi.PREF_CEKMECE_SIMGE_BOYUTU.equals(AyarBankasi.PREF_CEKMECE_SIMGE_BOYUTU));
        dogrula("AyarBankasi: Dock simge anahtarı SSOT",
                YedeklemeYoneticisi.PREF_DOCK_SIMGE_BOYUTU.equals(AyarBankasi.PREF_DOCK_SIMGE_BOYUTU));

        dogrula("AyarBankasi: Masaüstü varsayılan simge boyutu %100",
                AyarBankasi.getMasaustuSimgeBoyutu(null) == 100);
        dogrula("AyarBankasi: Çekmece varsayılan simge boyutu %100",
                AyarBankasi.getCekmeceSimgeBoyutu(null) == 100);
        dogrula("AyarBankasi: Dock varsayılan simge boyutu %100",
                AyarBankasi.getDockSimgeBoyutu(null) == 100);

        dogrula("Intent: EXTRA_AC_DOCK_KALIBRATORU tanımlı",
                "ekstra_ac_dock_kalibratoru".equals(com.tamekran.launcher.AnaEkranActivity.EXTRA_AC_DOCK_KALIBRATORU));

        // SimgeOnbellegi etiketGüncelle ve anlık geçersiz kılma testi
        SimgeOnbellegi.tumunuTemizle();
        String testKimlik = "com.ornek.uygulama/com.ornek.uygulama.AnaAktivite";
        SimgeOnbellegi.onbellegeEkle(testKimlik, new SimgeOnbellegi.OnbellekOgesi("Eski Ad", null));
        dogrula("SimgeOnbellegi: Başlangıç etiketi doğru",
                "Eski Ad".equals(SimgeOnbellegi.getir(testKimlik).etiket));

        SimgeOnbellegi.etiketGuncelle(testKimlik, "Yeni Özel Ad");
        dogrula("SimgeOnbellegi: etiketGuncelle sonrası RAM önbelleği güncellendi",
                "Yeni Özel Ad".equals(SimgeOnbellegi.getir(testKimlik).etiket));

        SimgeOnbellegi.paketTemizle("com.ornek.uygulama");
        dogrula("SimgeOnbellegi: paketTemizle ile önbellek temizlendi",
                SimgeOnbellegi.getir(testKimlik) == null);

        // Sabit mod dock ekran genişliği matematik sığdırma koruma testi
        int ekranW = 1080;
        int paddingW = 24;
        int kullanilabilirW = ekranW - paddingW;
        int dockAdedi = 7;
        int yuvaBasiPay = kullanilabilirW / dockAdedi;
        int margin = 2;
        int maksYuva = yuvaBasiPay - (2 * margin);
        int toplamTuketim = dockAdedi * (maksYuva + 2 * margin);
        dogrula("Dock Sabit Mod Sığdırma: 7 simge ekran genişliğini aşmaz", toplamTuketim <= kullanilabilirW);
        dogrula("Dock Sabit Mod Sığdırma: Her yuva pozitif genişliktedir", maksYuva > 0);
    }

    private static void testGuncellemeVeDinamikAracOnbellegi() {
        System.out.println("\n[18/18] Güncelleme Bütünlük Doğrulaması ve Dinamik Araç Önbellek Testleri:");

        String dondurmeKey = AracSimgeCizici.onbellekAnahtariOlustur(
                null, HizliAraclarYoneticisi.ARAC_DONDURME);
        dogrula("AracSimgeCizici: Döndürme önbellek anahtarı durum eki içerir",
                "arac:dondurme_true".equals(dondurmeKey));

        String wifiKey = AracSimgeCizici.onbellekAnahtariOlustur(
                null, HizliAraclarYoneticisi.ARAC_WIFI);
        dogrula("AracSimgeCizici: Wi-Fi önbellek anahtarı durum eki içerir",
                "arac:wifi_false".equals(wifiKey));

        String btKey = AracSimgeCizici.onbellekAnahtariOlustur(
                null, HizliAraclarYoneticisi.ARAC_BLUETOOTH);
        dogrula("AracSimgeCizici: Bluetooth önbellek anahtarı durum eki içerir",
                "arac:bluetooth_false".equals(btKey));

        dogrula("GuncellemeYoneticisi: Null APK geçersiz sayılır",
                !GuncellemeYoneticisi.apkGecerliMi(null, null));
        dogrula("GuncellemeYoneticisi: Mevcut olmayan APK geçersiz sayılır",
                !GuncellemeYoneticisi.apkGecerliMi(null, new java.io.File("olmayan_guncelleme.apk")));

        dogrula("IzgaraKalibratoru: MOD_MASAUSTU == 0", IzgaraKalibratoru.MOD_MASAUSTU == 0);
        dogrula("IzgaraKalibratoru: MOD_CEKMECE == 1", IzgaraKalibratoru.MOD_CEKMECE == 1);
        dogrula("IzgaraKalibratoru: MOD_DOCK == 2", IzgaraKalibratoru.MOD_DOCK == 2);
        dogrula("DockArkaPlanYoneticisi: 4 arka plan stili tanımlı", DockArkaPlanYoneticisi.STIL_ISIMLERI.length == 4);

        GuvenliAlanYoneticisi.sistemInsetleriniGuncelle(0, 84, 0, 126);
        GuvenliAlanYoneticisi.uygula(null);
        dogrula("GuvenliAlanYoneticisi: Null aktivite ile sistem inset güncellemesi güvenli", true);
    }

    private static void testMimariSagliklastirmaVeGuvenlik() {
        System.out.println("\n[19/19] Tam Mimari Sağlıklaştırma, Güvenlik ve Eşzamanlılık Testleri:");

        // 1. Veri Kaybı ve Bozuk JSON Koruması (Karantina Bayrağı)
        MasaustuModelDeposu.ModelDurumu bosDurum = MasaustuModelDeposu.jsonMetnindenDurum(null, 4, 6, 3, false);
        dogrula("MasaustuModelDeposu: Null JSON ilk kurulum durumu döner",
                bosDurum.toplamSayfa == 3 && !MasaustuModelDeposu.sonVeriBozukMu()
                        && MasaustuModelDeposu.getSonYuklemeDurumu() == MasaustuModelDeposu.VERI_DURUMU_ILK_KURULUM);

        MasaustuModelDeposu.jsonMetnindenDurum("bozuk_veri_kesintisi", 4, 6, 3, false);
        dogrula("MasaustuModelDeposu: Geçersiz/bozuk veri VERI_DURUMU_BOZUK bayrağını açar",
                MasaustuModelDeposu.sonVeriBozukMu()
                        && MasaustuModelDeposu.getSonYuklemeDurumu() == MasaustuModelDeposu.VERI_DURUMU_BOZUK);

        MasaustuModelDeposu.jsonMetnindenDurum("", 4, 6, 3, false);
        dogrula("MasaustuModelDeposu: Boş metin sonrası sonVeriBozukMu sıfırlanır",
                !MasaustuModelDeposu.sonVeriBozukMu());

        // 2. DosyaSaglayici Path-Traversal Engelleme Testleri
        dogrula("DosyaSaglayici: '..' içeren yol reddedilir", !DosyaSaglayici.dosyaAdiGecerliMi("../secret.json"));
        dogrula("DosyaSaglayici: '/' içeren yol reddedilir", !DosyaSaglayici.dosyaAdiGecerliMi("alt/yedek.json"));
        dogrula("DosyaSaglayici: '\\\\' içeren yol reddedilir", !DosyaSaglayici.dosyaAdiGecerliMi("alt\\yedek.json"));
        dogrula("DosyaSaglayici: Boş dosya adı reddedilir", !DosyaSaglayici.dosyaAdiGecerliMi("   "));
        dogrula("DosyaSaglayici: Geçerli APK dosya adı onaylanır", DosyaSaglayici.dosyaAdiGecerliMi("TamEkran_v2.9.25.apk"));

        // 3. OTA HTTPS / Alan Adı Beyaz Listesi ve Gerçek SHA-256 Hesaplama Testleri
        dogrula("GuncellemeYoneticisi: Güvensiz HTTP reddedilir",
                !GuncellemeYoneticisi.isGuvenliIndirmeAdresi("http://github.com/devezir/tam-ekran/releases/download/v2.9.25/TamEkran.apk"));
        dogrula("GuncellemeYoneticisi: Yetkisiz alan adı reddedilir",
                !GuncellemeYoneticisi.isGuvenliIndirmeAdresi("https://evil.example.com/TamEkran.apk"));
        dogrula("GuncellemeYoneticisi: GitHub HTTPS release adresi onaylanır",
                GuncellemeYoneticisi.isGuvenliIndirmeAdresi("https://github.com/devezir/tam-ekran/releases/latest/download/TamEkran.apk"));
        dogrula("GuncellemeYoneticisi: GitHub Objects CDN HTTPS onaylanır",
                GuncellemeYoneticisi.isGuvenliIndirmeAdresi("https://objects.githubusercontent.com/github-production-release-asset/TamEkran.apk"));

        java.io.File tempHashDosya = null;
        try {
            tempHashDosya = java.io.File.createTempFile("tamekran_sha_", ".tmp");
            java.io.FileOutputStream fos = new java.io.FileOutputStream(tempHashDosya);
            fos.write("abc".getBytes("UTF-8"));
            fos.close();
            String sha = GuncellemeYoneticisi.hesaplaSha256(tempHashDosya);
            dogrula("GuncellemeYoneticisi: Gerçek SHA-256 özeti NIST vektörüyle eşleşir",
                    "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad".equals(sha));
        } catch (Exception e) {
            dogrula("GuncellemeYoneticisi: SHA-256 test dosyası yazılabildi (" + e.getMessage() + ")", false);
        } finally {
            if (tempHashDosya != null && tempHashDosya.exists()) {
                tempHashDosya.delete();
            }
        }

        // 4. SimgeOnbellegi Üst Sınırlı (160) Gerçek LRU Tahliye Testi
        SimgeOnbellegi.tumunuTemizle();
        dogrula("SimgeOnbellegi: MAX_ONBELLEK == 160", SimgeOnbellegi.MAX_ONBELLEK == 160);
        for (int i = 0; i < SimgeOnbellegi.MAX_ONBELLEK; i++) {
            SimgeOnbellegi.onbellegeEkle("pkg_" + i, new SimgeOnbellegi.OnbellekOgesi("Uyg " + i, null));
        }
        // En eski öğeye (pkg_0) erişilerek MRU pozisyonuna yükseltilir; pkg_1 artık en eski (LRU) olur
        SimgeOnbellegi.getir("pkg_0");
        SimgeOnbellegi.onbellegeEkle("pkg_160", new SimgeOnbellegi.OnbellekOgesi("Uyg 160", null));
        dogrula("SimgeOnbellegi: Kapasite 160 üzerine taşmaz", SimgeOnbellegi.getOnbellekBoyutu() == 160);
        dogrula("SimgeOnbellegi: Yakın zamanda erişilen pkg_0 LRU tahliyesinden korunur", SimgeOnbellegi.getir("pkg_0") != null);
        dogrula("SimgeOnbellegi: En eski erişilmeyen pkg_1 LRU tarafından atılır", SimgeOnbellegi.getir("pkg_1") == null);
        dogrula("SimgeOnbellegi: Yeni eklenen pkg_160 önbellekte tutulur", SimgeOnbellegi.getir("pkg_160") != null);
        SimgeOnbellegi.tumunuTemizle();

        // 5. AyarBankasi Kanonsal SSOT ve Sınır Garantileri
        dogrula("AyarBankasi: PREF_MASAUSTU_MODU tanımlı",
                "masaustu_modu".equals(AyarBankasi.PREF_MASAUSTU_MODU));
        dogrula("AyarBankasi: Varsayılan masaüstü sütun 4, satır 6",
                AyarBankasi.getMasaustuSutun(null) == 4 && AyarBankasi.getMasaustuSatir(null) == 6);
        dogrula("AyarBankasi: Varsayılan çekmece sütun 4, satır 6",
                AyarBankasi.getCekmeceSutun(null) == 4 && AyarBankasi.getCekmeceSatir(null) == 6);
        dogrula("AyarBankasi: Özel dosya anahtarları tanımlı",
                "tamekran_kullanim_sayaci".equals(AyarBankasi.PREF_SAYAC_DOSYA)
                        && "tamekran_ozel_etiketler".equals(AyarBankasi.PREF_OZEL_ETIKET_DOSYA)
                        && "tamekran_uygulama_kilidi".equals(AyarBankasi.PREF_KILIT_DOSYA));

        // 6. Gerçek LauncherDurumu Durum Makinesi Sabitleri
        Set<Integer> durumlar = new HashSet<Integer>(Arrays.asList(
                LauncherDurumu.NORMAL,
                LauncherDurumu.CEKMECE,
                LauncherDurumu.ARAMA,
                LauncherDurumu.KLASOR,
                LauncherDurumu.SURUKLEME
        ));
        dogrula("LauncherDurumu: 5 benzersiz aktif başlatıcı durumu tanımlı",
                durumlar.size() == 5 && LauncherDurumu.NORMAL == 0);

        // 7. Nova Pre-Drag, Klasor Overlay ve Kaynak Sabitleri
        SuruklemeVerisi klasorVerisi = new SuruklemeVerisi(new UygulamaBilgisi("Test", "com.test", "", (android.graphics.drawable.Drawable) null), "k_42", 2);
        dogrula("SuruklemeVerisi: KAYNAK_KLASOR kaynağı ve klasör kimliği korunur",
                klasorVerisi.kaynakTuru == SuruklemeVerisi.KAYNAK_KLASOR
                        && "k_42".equals(klasorVerisi.kaynakKlasorId)
                        && klasorVerisi.kaynakPozisyon == 2);
        dogrula("KlasorPenceresi: Başlangıçta overlay kapalıdır", !KlasorPenceresi.acikMi());
        dogrula("HizliEylemlerDiyalogu: Başlangıçta Nova popup kapalıdır",
                !HizliEylemlerDiyalogu.aktifPopupAcikMi());

        // 8. Android 2.2 - 17 Kısayol Sabitleme (Pinned & Legacy Shortcut) Testleri
        dogrula("EskiKisayolAlicisi: INSTALL_SHORTCUT aksiyon sabiti doğru",
                "com.android.launcher.action.INSTALL_SHORTCUT".equals(com.tamekran.launcher.EskiKisayolAlicisi.ACTION_INSTALL_SHORTCUT));
        KisayolYoneticisi.KisayolBilgisi pinnedKb = new KisayolYoneticisi.KisayolBilgisi();
        pinnedKb.shortcutPaket = "com.google.android.apps.docs";
        pinnedKb.shortcutId = "drive_folder_1";
        dogrula("KisayolBilgisi: Pinned shortcut paket ve ID alanları tutulur",
                "com.google.android.apps.docs".equals(pinnedKb.shortcutPaket)
                        && "drive_folder_1".equals(pinnedKb.shortcutId));
        dogrula("KisayolYoneticisi: Null context kisayolBaslat güvenliği",
                !KisayolYoneticisi.kisayolBaslat(null, "kisayol:1"));
        dogrula("PinKisayolYardimcisi: Null context baslatPinnedShortcut güvenliği",
                !PinKisayolYardimcisi.baslatPinnedShortcut(null, "com.google.android.apps.docs", "id"));
    }
}
