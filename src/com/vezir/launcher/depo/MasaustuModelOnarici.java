package com.vezir.launcher.depo;

import com.vezir.launcher.yardimci.LauncherLog;
import com.vezir.launcher.model.MasaustuKaydi;
import com.vezir.launcher.model.OgeTuru;
import com.vezir.launcher.model.UygulamaBilgisi;
import com.vezir.launcher.yardimci.UyumYardimcisi;




import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Tam Ekran - Masaüstü Model Bütünlük, Onarım ve Klasör Küçültme Motoru (SRP)
 * MasaustuModelDeposu sınıfının bellek-içi onarım, hücre çakışma çözümü, klasör
 * çözülme mantığını ve kendi kendini onaran bütünlük denetimini tek merkezde izole eder.
 */
public final class MasaustuModelOnarici {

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

    private MasaustuModelOnarici() {}

    public static boolean hucrelerCakisiyorMu(int x1, int y1, int sx1, int sy1, int x2, int y2, int sx2, int sy2) {
        return x1 < x2 + sx2 && x1 + sx1 > x2 && y1 < y2 + sy2 && y1 + sy1 > y2;
    }

    public static boolean hucreyiKapsiyorMu(MasaustuKaydi oge, int c, int r) {
        if (oge == null) return false;
        return c >= oge.cellX && c < oge.cellX + oge.spanX && r >= oge.cellY && r < oge.cellY + oge.spanY;
    }

    public static void dockSiralariniNormalizeEt(MasaustuModelDeposu.ModelDurumu durum) {
        if (durum == null) return;
        List<MasaustuKaydi> dockList = durum.dockOgeleri();
        for (int i = 0; i < dockList.size(); i++) {
            dockList.get(i).sayfa = i;
            dockList.get(i).cellX = i;
        }
    }

    public static void masaustundenTumEslesenleriKaldir(
            MasaustuModelDeposu.ModelDurumu durum,
            String bilesenKimligi) {
        if (durum == null || bilesenKimligi == null) return;
        for (int i = durum.ogeler.size() - 1; i >= 0; i--) {
            MasaustuKaydi k = durum.ogeler.get(i);
            if (k.masaustundeMi() && UygulamaBilgisi.bilesenEslesiyorMu(k.bilesenKimligi, bilesenKimligi)) {
                durum.ogeler.remove(i);
            }
        }
    }

    /**
     * Bir klasörde 1 öğe kaldıysa otomatik çözer (klasörün hücresine geri koyar),
     * 0 öğe kaldıysa klasörü tamamen siler.
     */
    public static void klasorKucultmeKontrolu(MasaustuModelDeposu.ModelDurumu durum, String klasorId) {
        if (durum == null || klasorId == null) return;
        MasaustuKaydi klasorKaydi = durum.idIleBul("klasor:" + klasorId);
        List<MasaustuKaydi> icerik = durum.klasorOgeleri(klasorId);
        if (icerik.size() == 1) {
            MasaustuKaydi sonOge = icerik.get(0);
            if (klasorKaydi != null) {
                sonOge.container = klasorKaydi.container;
                sonOge.sayfa = klasorKaydi.sayfa;
                sonOge.cellX = klasorKaydi.cellX;
                sonOge.cellY = klasorKaydi.cellY;
                sonOge.spanX = 1;
                sonOge.spanY = 1;
                durum.ogeler.remove(klasorKaydi);
            } else {
                sonOge.container = MasaustuKaydi.CONTAINER_MASAUSTU;
                sonOge.sayfa = 0;
                durum.ogeler.remove(klasorKaydi);
            }
        } else if (icerik.isEmpty() && klasorKaydi != null) {
            durum.ogeler.remove(klasorKaydi);
        }
    }

    /**
     * Model Bütünlük Değişmezi (Invariant Gate):
     * - Benzersiz itemId garantisi
     * - Masaüstünde aynı sayfada hücre çakışması varsa boş hücreye onarım
     * - Klasörün kendi içine girmesini engelleme
     */
    public static void butunlukDogrulaVeOnar(MasaustuModelDeposu.ModelDurumu durum) {
        if (durum == null) return;
        Set<String> gorulenIdler = new HashSet<String>();
        for (int i = durum.ogeler.size() - 1; i >= 0; i--) {
            MasaustuKaydi k = durum.ogeler.get(i);
            if (k == null || k.bilesenKimligi == null || k.bilesenKimligi.trim().length() == 0) {
                durum.ogeler.remove(i);
                continue;
            }
            if (k.klasorMu() && k.getKlasorId().equals(k.container)) {
                k.container = MasaustuKaydi.CONTAINER_MASAUSTU;
            }
            if (k.id == null || k.id.length() == 0 || gorulenIdler.contains(k.id)) {
                k.id = k.klasorMu() ? k.bilesenKimligi : MasaustuModelDeposu.yeniIdUret("r");
            }
            gorulenIdler.add(k.id);
        }

        int maxSayfa = Math.max(1, durum.toplamSayfa);
        for (MasaustuKaydi k : durum.ogeler) {
            if (k.masaustundeMi() && k.sayfa + 1 > maxSayfa) maxSayfa = k.sayfa + 1;
        }
        for (int s = 0; s < maxSayfa; s++) {
            List<MasaustuKaydi> sayfaList = durum.sayfaOgeleri(s);
            for (MasaustuKaydi oge : sayfaList) {
                oge.spanX = Math.max(1, Math.min(durum.sutun, oge.spanX));
                oge.spanY = Math.max(1, Math.min(durum.satir, oge.spanY));
                oge.cellX = Math.max(0, Math.min(Math.max(0, durum.sutun - oge.spanX), oge.cellX));
                oge.cellY = Math.max(0, Math.min(Math.max(0, durum.satir - oge.spanY), oge.cellY));
            }
            if (sayfaList.size() <= 1) continue;
            List<MasaustuKaydi> yerlesen = new ArrayList<MasaustuKaydi>();
            for (MasaustuKaydi oge : sayfaList) {
                if (!cakismaVarMi(yerlesen, oge)) {
                    yerlesen.add(oge);
                } else {
                    int[] bos = ilkBosHucreBul(yerlesen, durum.sutun, durum.satir, oge.spanX, oge.spanY);
                    if (bos != null) {
                        oge.cellX = bos[0];
                        oge.cellY = bos[1];
                        yerlesen.add(oge);
                    }
                }
            }
        }
    }

    public static boolean cakismaVarMi(List<MasaustuKaydi> yerlesen, MasaustuKaydi aday) {
        for (MasaustuKaydi y : yerlesen) {
            if (hucrelerCakisiyorMu(
                    y.cellX, y.cellY, y.spanX, y.spanY,
                    aday.cellX, aday.cellY, aday.spanX, aday.spanY)) {
                return true;
            }
        }
        return false;
    }

    public static int[] ilkBosHucreBul(List<MasaustuKaydi> yerlesen, int sutun, int satir, int sx, int sy) {
        for (int r = 0; r <= Math.max(0, satir - sy); r++) {
            for (int c = 0; c <= Math.max(0, sutun - sx); c++) {
                boolean dolu = false;
                for (MasaustuKaydi y : yerlesen) {
                    if (hucrelerCakisiyorMu(y.cellX, y.cellY, y.spanX, y.spanY, c, r, sx, sy)) {
                        dolu = true;
                        break;
                    }
                }
                if (!dolu) return new int[]{c, r};
            }
        }
        return null;
    }

    public static Set<String> getYukluPaketleriGetir(Context context) {
        Set<String> set = new HashSet<String>();
        if (context == null) return set;
        try {
            PackageManager pm = context.getPackageManager();
            Intent anaNiyet = new Intent(Intent.ACTION_MAIN, null);
            anaNiyet.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> yayinlananlar = UyumYardimcisi.aktiviteSorgula(pm, anaNiyet);
            if (yayinlananlar != null) {
                for (ResolveInfo info : yayinlananlar) {
                    if (info != null && info.activityInfo != null && info.activityInfo.packageName != null) {
                        set.add(info.activityInfo.packageName);
                    }
                }
            }
            List<android.content.pm.ApplicationInfo> tumUygulamalar = pm.getInstalledApplications(0);
            if (tumUygulamalar != null) {
                for (android.content.pm.ApplicationInfo appInfo : tumUygulamalar) {
                    if (appInfo != null && appInfo.packageName != null) {
                        set.add(appInfo.packageName);
                    }
                }
            }
        } catch (Exception e) {
            LauncherLog.w("MasaustuModelOnarici", "getYukluPaketleriGetir hatasi", e);
        }
        return set;
    }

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
                    if (UygulamaBilgisi.bilesenEslesiyorMu(g, ic.bilesenKimligi)) {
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
            Collections.sort(masaustu, new Comparator<MasaustuKaydi>() {
                @Override
                public int compare(MasaustuKaydi a, MasaustuKaydi b) {
                    return Integer.compare(a.sayfa, b.sayfa);
                }
            });
            for (MasaustuKaydi k : masaustu) {
                if (OgeTuru.aracVeyaWidgetMi(k.bilesenKimligi)) continue;
                boolean mukerrer = false;
                for (String g : gorulen) {
                    if (UygulamaBilgisi.bilesenEslesiyorMu(g, k.bilesenKimligi)) {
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
                        if (UygulamaBilgisi.bilesenEslesiyorMu(g, k.bilesenKimligi)) {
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

        // 4. Hücre sınırlarını ve çakışmalarını onar
        List<String> oncekiDurum = new ArrayList<String>(durum.ogeler.size());
        for (MasaustuKaydi k : durum.ogeler) {
            oncekiDurum.add(k.id + "|" + k.container + "|" + k.sayfa + "|" + k.cellX + "|" + k.cellY + "|" + k.spanX + "|" + k.spanY);
        }
        butunlukDogrulaVeOnar(durum);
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

    public static OnarimSonucu denetleVeOnar(Context context) {
        final OnarimSonucu genelSonuc = new OnarimSonucu();
        if (context == null) return genelSonuc;

        try {
            MasaustuModelDeposu.yukle(context);
            if (MasaustuModelDeposu.sonVeriBozukMu()) {
                LauncherLog.w("MasaustuModelOnarici", "Bozuk masaustu JSON tespit edildi; karantina modunda yazma durduruldu.");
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
                LauncherLog.d("MasaustuModelOnarici", "Masaüstü V2 veri bütünlüğü onarıldı: " + genelSonuc);
            }
        } catch (Throwable t) {
            LauncherLog.e("MasaustuModelOnarici", "Masaüstü bütünlük denetimi sırasında hata", t);
        }

        return genelSonuc;
    }
}
