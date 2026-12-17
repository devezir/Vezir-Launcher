package com.tamekran.launcher.depo;


import com.tamekran.launcher.*;
import com.tamekran.launcher.R;
import com.tamekran.launcher.arayuz.*;
import com.tamekran.launcher.model.*;
import com.tamekran.launcher.sistem.*;
import com.tamekran.launcher.yardimci.*;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tam Ekran - Masaüstü Veri Bütünlüğü ve Kendi Kendini Onarma Motoru (Self-Healing Engine)
 * AOSP Launcher3 GridOccupancy ve DB Cleanup mekanizmaları referans alınmıştır.
 * Izgara sınırlarını aşan, birbirinin üzerine binen veya bozulmuş masaüstü ögelerini sessizce onarır.
 */
public class MasaustuButunlukDenetleyici {

    private static final String TAG = "TamEkran_Butunluk";

    public static class OnarimSonucu {
        public int toplamOge = 0;
        public int onarilanOge = 0;
        public int kaldirilanGecersizOge = 0;
        public boolean degisiklikYapildi = false;

        @Override
        public String toString() {
            return "OnarimSonucu{toplam=" + toplamOge + ", onarilan=" + onarilanOge
                    + ", kaldirilan=" + kaldirilanGecersizOge + ", degisti=" + degisiklikYapildi + "}";
        }
    }

    /**
     * Saf Java Seviyesinde Hücre Çakışmalarını ve Sınır Aşımlarını Çözer (Birim Test Edilebilir)
     */
    public static OnarimSonucu hucreCakismalariniOnar(List<MasaustuYoneticisi.MasaustuOgesi> ogeler, int sutunSayisi, int satirSayisi) {
        OnarimSonucu sonuc = new OnarimSonucu();
        if (ogeler == null || sutunSayisi <= 0 || satirSayisi <= 0) {
            return sonuc;
        }

        boolean[][] dolu = new boolean[sutunSayisi][satirSayisi];
        Iterator<MasaustuYoneticisi.MasaustuOgesi> it = ogeler.iterator();

        while (it.hasNext()) {
            MasaustuYoneticisi.MasaustuOgesi oge = it.next();
            sonuc.toplamOge++;

            // 1. Geçersiz / Boş Ögeleri Temizle
            if (oge == null || oge.paketAdi == null || oge.paketAdi.trim().length() == 0) {
                it.remove();
                sonuc.kaldirilanGecersizOge++;
                sonuc.degisiklikYapildi = true;
                continue;
            }

            boolean ogeDegisti = false;

            // 2. Boyutları Izgaraya Uyarla (Span Clamping)
            if (oge.spanX < 1) { oge.spanX = 1; ogeDegisti = true; }
            if (oge.spanY < 1) { oge.spanY = 1; ogeDegisti = true; }
            if (oge.spanX > sutunSayisi) { oge.spanX = sutunSayisi; ogeDegisti = true; }
            if (oge.spanY > satirSayisi) { oge.spanY = satirSayisi; ogeDegisti = true; }

            // 3. Sınır Kontrolü (Boundary Clamping)
            if (oge.cellX < 0) { oge.cellX = 0; ogeDegisti = true; }
            if (oge.cellY < 0) { oge.cellY = 0; ogeDegisti = true; }
            if (oge.cellX + oge.spanX > sutunSayisi) {
                oge.cellX = Math.max(0, sutunSayisi - oge.spanX);
                ogeDegisti = true;
            }
            if (oge.cellY + oge.spanY > satirSayisi) {
                oge.cellY = Math.max(0, satirSayisi - oge.spanY);
                ogeDegisti = true;
            }

            // 4. Çakışma Kontrolü (AABB Overlap Detection)
            boolean cakisiyor = false;
            for (int x = oge.cellX; x < oge.cellX + oge.spanX; x++) {
                for (int y = oge.cellY; y < oge.cellY + oge.spanY; y++) {
                    if (dolu[x][y]) {
                        cakisiyor = true;
                        break;
                    }
                }
                if (cakisiyor) break;
            }

            // 5. Çakışma Varsa İlk Boş Yere Taşı (Self-Healing Relocation)
            if (cakisiyor) {
                int[] bosYer = bosHucreBul(dolu, sutunSayisi, satirSayisi, oge.spanX, oge.spanY);
                if (bosYer != null) {
                    oge.cellX = bosYer[0];
                    oge.cellY = bosYer[1];
                    ogeDegisti = true;
                }
            }

            // 6. Hücreleri Dolu Olarak İşaretle
            for (int x = oge.cellX; x < Math.min(sutunSayisi, oge.cellX + oge.spanX); x++) {
                for (int y = oge.cellY; y < Math.min(satirSayisi, oge.cellY + oge.spanY); y++) {
                    dolu[x][y] = true;
                }
            }

            if (ogeDegisti) {
                sonuc.onarilanOge++;
                sonuc.degisiklikYapildi = true;
            }
        }

        return sonuc;
    }

    /**
     * Izgara üzerinde verilen boyut için ilk boş hücreyi bulur
     */
    private static int[] bosHucreBul(boolean[][] dolu, int sutunSayisi, int satirSayisi, int spanX, int spanY) {
        for (int y = 0; y <= satirSayisi - spanY; y++) {
            for (int x = 0; x <= sutunSayisi - spanX; x++) {
                boolean uygun = true;
                for (int dx = 0; dx < spanX; dx++) {
                    for (int dy = 0; dy < spanY; dy++) {
                        if (dolu[x + dx][y + dy]) {
                            uygun = false;
                            break;
                        }
                    }
                    if (!uygun) break;
                }
                if (uygun) {
                    return new int[]{x, y};
                }
            }
        }
        return null;
    }

    /**
     * Bozulmuş veya tek ögeli klasörleri tespit eder ve otomatik çözer (Self-Healing Auto-Unfold)
     * - 0 ögeli klasörler: Masaüstünden ve docktan tamamen kaldırılır.
     * - 1 ögeli klasörler: Klasör çözülür, kalan tek uygulama klasörün bulunduğu hücreye yerleşir.
     */
    public static Set<String> getYukluPaketleriGetir(Context context) {
        Set<String> set = new HashSet<String>();
        if (context == null) return set;
        try {
            PackageManager pm = context.getPackageManager();
            // 1. Başlatıcı (Launcher) aktivitesi olan aktif paketler
            Intent anaNiyet = new Intent(Intent.ACTION_MAIN, null);
            anaNiyet.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> yayinlananlar = pm.queryIntentActivities(anaNiyet, 0);
            if (yayinlananlar != null) {
                for (ResolveInfo info : yayinlananlar) {
                    if (info != null && info.activityInfo != null && info.activityInfo.packageName != null) {
                        set.add(info.activityInfo.packageName);
                    }
                }
            }
            // 2. Devre dışı, askıya alınmış veya launcher aktivitesi olmayan kurulu paketleri koru (yanlış silmeyi önler)
            List<android.content.pm.ApplicationInfo> tumUygulamalar = pm.getInstalledApplications(0);
            if (tumUygulamalar != null) {
                for (android.content.pm.ApplicationInfo appInfo : tumUygulamalar) {
                    if (appInfo != null && appInfo.packageName != null) {
                        set.add(appInfo.packageName);
                    }
                }
            }
        } catch (Exception e) {
            LauncherLog.w("MasaustuButunlukDenetleyici", "getYukluPaketleriGetir hatasi", e);
        }
        return set;
    }

    public static boolean klasorleriDenetleVeOnar(
            List<KlasorYoneticisi.KlasorBilgisi> klasorler,
            Map<Integer, List<MasaustuYoneticisi.MasaustuOgesi>> masaustuSayfalari,
            List<String> dockListesi
    ) {
        return klasorleriDenetleVeOnar(klasorler, masaustuSayfalari, dockListesi, null);
    }

    public static boolean klasorleriDenetleVeOnar(
            List<KlasorYoneticisi.KlasorBilgisi> klasorler,
            Map<Integer, List<MasaustuYoneticisi.MasaustuOgesi>> masaustuSayfalari,
            List<String> dockListesi,
            Set<String> yukluPaketler
    ) {
        if (klasorler == null) return false;
        boolean degisti = false;
        Iterator<KlasorYoneticisi.KlasorBilgisi> it = klasorler.iterator();

        while (it.hasNext()) {
            KlasorYoneticisi.KlasorBilgisi k = it.next();
            if (k == null || k.id == null) continue;

            // 1. Yüklü olmayan hayalet paketleri temizle
            if (k.paketler != null && yukluPaketler != null && !yukluPaketler.isEmpty()) {
                for (int i = k.paketler.size() - 1; i >= 0; i--) {
                    String p = k.paketler.get(i);
                    if (p == null || p.trim().isEmpty()) {
                        k.paketler.remove(i);
                        degisti = true;
                        continue;
                    }
                    if (!OgeTuru.kimliktenCoz(p).paketOlarakDogrulanirMi()) {
                        continue;
                    }
                    String safPaket = OgeTuru.safPaketAdi(p);
                    if (!yukluPaketler.contains(safPaket)) {
                        k.paketler.remove(i);
                        degisti = true;
                    }
                }
            }

            // 2. Klasör içi mükerrer ögeleri ayıkla
            if (k.paketler != null && k.paketler.size() > 1) {
                List<String> tekilPaketler = new ArrayList<String>();
                for (String p : k.paketler) {
                    if (p == null || p.trim().isEmpty()) continue;
                    boolean varMi = false;
                    for (String t : tekilPaketler) {
                        if (DockYoneticisi.bilesenEslesiyorMu(t, p)) {
                            varMi = true;
                            break;
                        }
                    }
                    if (!varMi) {
                        tekilPaketler.add(p);
                    } else {
                        degisti = true;
                    }
                }
                k.paketler = tekilPaketler;
            }

            String klasorEtiketi = "klasor:" + k.id;
            int sayi = (k.paketler != null) ? k.paketler.size() : 0;

            if (sayi == 0) {
                // 0 ögeli boş klasör: Temizle
                it.remove();
                degisti = true;

                if (masaustuSayfalari != null) {
                    for (List<MasaustuYoneticisi.MasaustuOgesi> sayfaListesi : masaustuSayfalari.values()) {
                        if (sayfaListesi == null) continue;
                        for (int i = sayfaListesi.size() - 1; i >= 0; i--) {
                            if (klasorEtiketi.equals(sayfaListesi.get(i).paketAdi)) {
                                sayfaListesi.remove(i);
                            }
                        }
                    }
                }

                if (dockListesi != null) {
                    dockListesi.remove(klasorEtiketi);
                }
            } else if (sayi == 1) {
                // 1 ögeli klasör: Otomatik çöz (Auto-Unfold)
                String kalanPaket = k.paketler.get(0);
                it.remove();
                degisti = true;

                if (masaustuSayfalari != null) {
                    for (List<MasaustuYoneticisi.MasaustuOgesi> sayfaListesi : masaustuSayfalari.values()) {
                        if (sayfaListesi == null) continue;
                        for (MasaustuYoneticisi.MasaustuOgesi o : sayfaListesi) {
                            if (klasorEtiketi.equals(o.paketAdi)) {
                                o.paketAdi = kalanPaket;
                            }
                        }
                    }
                }

                if (dockListesi != null) {
                    int idx = dockListesi.indexOf(klasorEtiketi);
                    if (idx >= 0) {
                        dockListesi.set(idx, kalanPaket);
                    }
                }
            }
        }

        return degisti;
    }

    /**
     * Masaüstü sayfalarındaki mükerrer ögeleri ayıklar (Deduplication).
     * @param harita Masaüstü sayfalarının ögeleri
     * @param tumSayfalarTekillik true ise sayfalar arası da dahil olmak üzere katı tekillik zorlanır (Tek Katman / iOS modu)
     * @return Herhangi bir mükerrer öge silindiyse true döner
     */
    public static boolean mukerrerOgeleriAyikla(Map<Integer, List<MasaustuYoneticisi.MasaustuOgesi>> harita, boolean tumSayfalarTekillik) {
        return mukerrerOgeleriAyikla(harita, tumSayfalarTekillik, null);
    }

    /**
     * Masaüstü sayfalarındaki mükerrer ögeleri ayıklar.
     * @param harita Masaüstü sayfalarının ögeleri
     * @param tumSayfalarTekillik true ise sayfalar arası da dahil olmak üzere tekillik zorlanır (Tek Katman / iOS modu)
     * @param hariciKimlikler Önceden var sayılan kimlikler (örn: klasör içindeki uygulamalar)
     * @return Herhangi bir mükerrer öge silindiyse true döner
     */
    public static boolean mukerrerOgeleriAyikla(
            Map<Integer, List<MasaustuYoneticisi.MasaustuOgesi>> harita,
            boolean tumSayfalarTekillik,
            List<String> hariciKimlikler
    ) {
        if (harita == null || harita.isEmpty()) return false;
        boolean degisti = false;

        if (tumSayfalarTekillik) {
            // Tüm sayfalar genelinde katı tekillik (iOS / Tek Katman Standardı)
            List<String> gorulenKimlikler = new ArrayList<String>();
            if (hariciKimlikler != null) {
                for (String hk : hariciKimlikler) {
                    if (hk != null && !hk.trim().isEmpty()) {
                        gorulenKimlikler.add(hk);
                    }
                }
            }

            // Sayfaları sıralı tara (0, 1, 2...)
            List<Integer> sayfaNolari = new ArrayList<Integer>(harita.keySet());
            Collections.sort(sayfaNolari);

            for (Integer sayfaNo : sayfaNolari) {
                List<MasaustuYoneticisi.MasaustuOgesi> sayfaListesi = harita.get(sayfaNo);
                if (sayfaListesi == null) continue;

                Iterator<MasaustuYoneticisi.MasaustuOgesi> it = sayfaListesi.iterator();
                while (it.hasNext()) {
                    MasaustuYoneticisi.MasaustuOgesi oge = it.next();
                    if (oge == null || oge.paketAdi == null || oge.paketAdi.trim().isEmpty()) {
                        continue;
                    }

                    // Araçlar (widget'lar) birden fazla bulunabilir, ancak uygulamalar ve klasörler tekil olmalıdır
                    if (!OgeTuru.aracVeyaWidgetMi(oge.paketAdi)) {
                        boolean mukerrer = false;
                        for (String gorulen : gorulenKimlikler) {
                            if (DockYoneticisi.bilesenEslesiyorMu(gorulen, oge.paketAdi)) {
                                mukerrer = true;
                                break;
                            }
                        }
                        if (mukerrer) {
                            it.remove();
                            degisti = true;
                        } else {
                            gorulenKimlikler.add(oge.paketAdi);
                        }
                    }
                }
            }
        } else {
            // Klasik mod: Her sayfa kendi içinde tekil olmalıdır (aynı sayfada aynı uygulama iki kez bulunamaz)
            for (List<MasaustuYoneticisi.MasaustuOgesi> sayfaListesi : harita.values()) {
                if (sayfaListesi == null) continue;
                List<String> sayfaGorulenKimlikler = new ArrayList<String>();

                Iterator<MasaustuYoneticisi.MasaustuOgesi> it = sayfaListesi.iterator();
                while (it.hasNext()) {
                    MasaustuYoneticisi.MasaustuOgesi oge = it.next();
                    if (oge == null || oge.paketAdi == null || oge.paketAdi.trim().isEmpty()) {
                        continue;
                    }

                    if (!OgeTuru.aracVeyaWidgetMi(oge.paketAdi)) {
                        boolean mukerrer = false;
                        for (String gorulen : sayfaGorulenKimlikler) {
                            if (DockYoneticisi.bilesenEslesiyorMu(gorulen, oge.paketAdi)) {
                                mukerrer = true;
                                break;
                            }
                        }
                        if (mukerrer) {
                            it.remove();
                            degisti = true;
                        } else {
                            sayfaGorulenKimlikler.add(oge.paketAdi);
                        }
                    }
                }
            }
        }

        return degisti;
    }

    /**
     * V2 birleşik masaüstü modelini (MasaustuModelDeposu.ModelDurumu) bellek içinde denetler ve onarır.
     * - OgeTuru.paketOlarakDogrulanirMi() false olan WIDGET/ARAC/KISAYOL/KLASOR kayıtları asla silinmez.
     * - Yalnızca gerçekten kaldırılmış uygulamalar (UYGULAMA) temizlenir.
     * - Boş/tek öğeli klasörler çözülür, mükerrer uygulama kopyaları temizlenir ve hücre çakışmaları onarılır.
     */
    public static boolean modeliDenetleVeOnarBellek(MasaustuModelDeposu.ModelDurumu durum, Set<String> yukluPaketler) {
        if (durum == null) return false;
        boolean degisti = false;

        // 1. Geçersiz kimlikleri ve gerçekten kaldırılmış hayalet uygulamaları temizle
        for (int i = durum.ogeler.size() - 1; i >= 0; i--) {
            MasaustuKaydi k = durum.ogeler.get(i);
            if (k == null || k.bilesenKimligi == null || k.bilesenKimligi.trim().isEmpty()) {
                durum.ogeler.remove(i);
                degisti = true;
                continue;
            }
            if (yukluPaketler != null && !yukluPaketler.isEmpty()
                    && OgeTuru.kimliktenCoz(k.bilesenKimligi).paketOlarakDogrulanirMi()) {
                String safPaket = OgeTuru.safPaketAdi(k.bilesenKimligi);
                if (!yukluPaketler.contains(safPaket)) {
                    durum.ogeler.remove(i);
                    degisti = true;
                }
            }
        }

        // 2. Klasör içi mükerrerleri ayıkla ve 0/1 öğeli klasörleri otomatik çöz
        List<String> klasorIdler = new ArrayList<String>();
        for (MasaustuKaydi k : durum.ogeler) {
            if (k.klasorMu()) {
                String kId = k.getKlasorId();
                if (kId != null && !klasorIdler.contains(kId)) {
                    klasorIdler.add(kId);
                }
            }
        }
        for (String kId : klasorIdler) {
            List<MasaustuKaydi> icerik = durum.klasorOgeleri(kId);
            List<String> gorulen = new ArrayList<String>();
            for (MasaustuKaydi ic : icerik) {
                boolean varMi = false;
                for (String g : gorulen) {
                    if (DockYoneticisi.bilesenEslesiyorMu(g, ic.bilesenKimligi)) {
                        varMi = true;
                        break;
                    }
                }
                if (varMi) {
                    durum.ogeler.remove(ic);
                    degisti = true;
                } else {
                    gorulen.add(ic.bilesenKimligi);
                }
            }
            int guncelSayi = durum.klasorOgeleri(kId).size();
            if (guncelSayi <= 1) {
                MasaustuModelDeposu.klasorKucultmeKontrolu(durum, kId);
                degisti = true;
            }
        }

        // 3. Mükerrer masaüstü öğelerini ayıkla (Widget ve Araçlar çoklu olabilir)
        if (durum.tekKatmanModu) {
            List<String> gorulen = new ArrayList<String>();
            for (MasaustuKaydi k : durum.ogeler) {
                if (k.klasorIcindeMi() && k.bilesenKimligi != null) {
                    gorulen.add(k.bilesenKimligi);
                }
            }
            List<MasaustuKaydi> masaustu = new ArrayList<MasaustuKaydi>();
            for (MasaustuKaydi k : durum.ogeler) {
                if (k.masaustundeMi()) masaustu.add(k);
            }
            Collections.sort(masaustu, new java.util.Comparator<MasaustuKaydi>() {
                @Override
                public int compare(MasaustuKaydi a, MasaustuKaydi b) {
                    return Integer.compare(a.sayfa, b.sayfa);
                }
            });
            for (MasaustuKaydi k : masaustu) {
                if (OgeTuru.aracVeyaWidgetMi(k.bilesenKimligi)) continue;
                boolean mukerrer = false;
                for (String g : gorulen) {
                    if (DockYoneticisi.bilesenEslesiyorMu(g, k.bilesenKimligi)) {
                        mukerrer = true;
                        break;
                    }
                }
                if (mukerrer) {
                    durum.ogeler.remove(k);
                    degisti = true;
                } else {
                    gorulen.add(k.bilesenKimligi);
                }
            }
        } else {
            int maxSayfa = Math.max(1, durum.toplamSayfa);
            for (MasaustuKaydi k : durum.ogeler) {
                if (k.masaustundeMi() && k.sayfa + 1 > maxSayfa) maxSayfa = k.sayfa + 1;
            }
            for (int s = 0; s < maxSayfa; s++) {
                List<String> sayfaGorulen = new ArrayList<String>();
                for (MasaustuKaydi k : durum.sayfaOgeleri(s)) {
                    if (OgeTuru.aracVeyaWidgetMi(k.bilesenKimligi)) continue;
                    boolean mukerrer = false;
                    for (String g : sayfaGorulen) {
                        if (DockYoneticisi.bilesenEslesiyorMu(g, k.bilesenKimligi)) {
                            mukerrer = true;
                            break;
                        }
                    }
                    if (mukerrer) {
                        durum.ogeler.remove(k);
                        degisti = true;
                    } else {
                        sayfaGorulen.add(k.bilesenKimligi);
                    }
                }
            }
        }

        // 4. Hücre sınırlarını ve çakışmalarını V2 model içinde onar
        List<String> oncekiDurum = new ArrayList<String>(durum.ogeler.size());
        for (MasaustuKaydi k : durum.ogeler) {
            oncekiDurum.add(k.id + "|" + k.container + "|" + k.sayfa + "|" + k.cellX + "|" + k.cellY + "|" + k.spanX + "|" + k.spanY);
        }
        MasaustuModelDeposu.butunlukDogrulaVeOnar(durum);
        if (durum.ogeler.size() != oncekiDurum.size()) {
            degisti = true;
        } else {
            for (int i = 0; i < durum.ogeler.size(); i++) {
                MasaustuKaydi k = durum.ogeler.get(i);
                String imza = k.id + "|" + k.container + "|" + k.sayfa + "|" + k.cellX + "|" + k.cellY + "|" + k.spanX + "|" + k.spanY;
                if (!imza.equals(oncekiDurum.get(i))) {
                    degisti = true;
                    break;
                }
            }
        }
        return degisti;
    }

    /**
     * Masaüstü veritabanını Tek Yazıcı (MasaustuModelDeposu V2) üzerinden tarar,
     * tüm sayfaları, ızgaraları ve klasörleri V2 modelini sıfırlamadan atomik olarak onarır.
     */
    public static OnarimSonucu denetleVeOnar(Context context) {
        final OnarimSonucu genelSonuc = new OnarimSonucu();
        if (context == null) return genelSonuc;

        try {
            MasaustuYoneticisi.sayfalariYukle(context);
            if (MasaustuYoneticisi.sonVeriBozukMu()) {
                LauncherLog.w("MasaustuButunlukDenetleyici", "Bozuk masaustu JSON tespit edildi; karantina modunda yazma durduruldu.");
                return genelSonuc;
            }
            final Set<String> yukluPaketler = getYukluPaketleriGetir(context);
            boolean degisti = MasaustuModelDeposu.modelMutasyonuCalistir(context, new MasaustuModelDeposu.ModelMutasyonu() {
                @Override
                public boolean uygula(MasaustuModelDeposu.ModelDurumu durum) {
                    genelSonuc.toplamOge = durum.ogeler.size();
                    boolean onarildi = modeliDenetleVeOnarBellek(durum, yukluPaketler);
                    if (onarildi) {
                        genelSonuc.degisiklikYapildi = true;
                        genelSonuc.onarilanOge = Math.max(1, Math.abs(genelSonuc.toplamOge - durum.ogeler.size()));
                    }
                    return onarildi;
                }
            });
            if (degisti) {
                Log.i(TAG, "Masaüstü V2 veri bütünlüğü onarıldı: " + genelSonuc);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Masaüstü bütünlük denetimi sırasında hata: " + t.getMessage());
        }

        return genelSonuc;
    }
}
