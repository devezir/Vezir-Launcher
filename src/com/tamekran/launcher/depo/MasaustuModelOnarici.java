package com.tamekran.launcher.depo;


import com.tamekran.launcher.*;
import com.tamekran.launcher.R;
import com.tamekran.launcher.arayuz.*;
import com.tamekran.launcher.model.*;
import com.tamekran.launcher.sistem.*;
import com.tamekran.launcher.yardimci.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Tam Ekran - Masaüstü Model Bütünlük, Onarım ve Klasör Küçültme Motoru (SRP)
 * MasaustuModelDeposu sınıfının bellek-içi onarım, hücre çakışma çözümü ve klasör
 * çözülme mantığını izole eder.
 */
public final class MasaustuModelOnarici {

    private MasaustuModelOnarici() {}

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
            if (k.masaustundeMi() && DockYoneticisi.bilesenEslesiyorMu(k.bilesenKimligi, bilesenKimligi)) {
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
            if (sayfaList.size() <= 1) continue;
            List<MasaustuKaydi> yerlesen = new ArrayList<MasaustuKaydi>();
            for (MasaustuKaydi oge : sayfaList) {
                oge.cellX = Math.max(0, Math.min(Math.max(0, durum.sutun - oge.spanX), oge.cellX));
                oge.cellY = Math.max(0, Math.min(Math.max(0, durum.satir - oge.spanY), oge.cellY));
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
            if (MasaustuYoneticisi.hucrelerCakisiyorMu(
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
                    if (MasaustuYoneticisi.hucrelerCakisiyorMu(y.cellX, y.cellY, y.spanX, y.spanY, c, r, sx, sy)) {
                        dolu = true;
                        break;
                    }
                }
                if (!dolu) return new int[]{c, r};
            }
        }
        return null;
    }
}
