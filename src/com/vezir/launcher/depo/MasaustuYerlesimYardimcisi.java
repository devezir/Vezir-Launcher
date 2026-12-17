package com.vezir.launcher.depo;

import com.vezir.launcher.model.MasaustuKaydi;
import com.vezir.launcher.model.UygulamaBilgisi;


import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * MasaustuModelDeposu icin izgara uyarlama, serpme ve tek-katman yerlesim algoritmalari (SRP).
 */
public final class MasaustuYerlesimYardimcisi {

    private MasaustuYerlesimYardimcisi() {}

    public static boolean izgaraSinirlariniUyarlaBellek(
            MasaustuModelDeposu.ModelDurumu durum,
            int yeniSutun,
            int yeniSatir) {
        if (durum == null || yeniSutun < 3 || yeniSatir < 3) return false;
        durum.sutun = yeniSutun;
        durum.satir = yeniSatir;
        boolean degisti = false;
        for (MasaustuKaydi oge : durum.ogeler) {
            if (oge == null || !oge.masaustundeMi()) continue;
            if (oge.spanX > yeniSutun) {
                oge.spanX = yeniSutun;
                degisti = true;
            }
            if (oge.spanY > yeniSatir) {
                oge.spanY = yeniSatir;
                degisti = true;
            }
            if (oge.cellX + oge.spanX > yeniSutun) {
                oge.cellX = Math.max(0, yeniSutun - oge.spanX);
                degisti = true;
            }
            if (oge.cellY + oge.spanY > yeniSatir) {
                oge.cellY = Math.max(0, yeniSatir - oge.spanY);
                degisti = true;
            }
        }
        if (degisti) {
            MasaustuModelOnarici.butunlukDogrulaVeOnar(durum);
        }
        return degisti;
    }

    public static boolean tumUygulamalariMasaustuneSerpBellek(
            MasaustuModelDeposu.ModelDurumu durum,
            List<UygulamaBilgisi> uygulamalar,
            List<String> gizliListesi) {
        if (durum == null || uygulamalar == null || uygulamalar.isEmpty()) return false;
        List<UygulamaBilgisi> serpilecekler = new ArrayList<UygulamaBilgisi>();
        for (UygulamaBilgisi u : uygulamalar) {
            if (u != null && u.paketAdi != null
                    && (gizliListesi == null || !gizliListesi.contains(u.paketAdi))) {
                serpilecekler.add(u);
            }
        }

        int sutun = Math.max(1, durum.sutun);
        int satir = Math.max(1, durum.satir);
        int sayfaKapasite = Math.max(1, sutun * satir);
        durum.toplamSayfa = Math.max(1, (int) Math.ceil((double) serpilecekler.size() / sayfaKapasite));

        Set<String> dockKlasorIdleri = new HashSet<String>();
        for (MasaustuKaydi k : durum.ogeler) {
            if (k != null && k.docktaMi() && k.klasorMu()) {
                dockKlasorIdleri.add(k.getKlasorId());
            }
        }
        for (int i = durum.ogeler.size() - 1; i >= 0; i--) {
            MasaustuKaydi k = durum.ogeler.get(i);
            if (k == null || k.masaustundeMi() || (!k.docktaMi() && !dockKlasorIdleri.contains(k.container))) {
                durum.ogeler.remove(i);
            }
        }

        for (int i = 0; i < serpilecekler.size(); i++) {
            UygulamaBilgisi app = serpilecekler.get(i);
            int sayfaNo = i / sayfaKapasite;
            int slot = i % sayfaKapasite;
            int cx = slot % sutun;
            int cy = slot / sutun;
            String kimlik = app.getBilesenKimligi();
            durum.ogeler.add(new MasaustuKaydi(
                    MasaustuModelDeposu.yeniIdUret("d"),
                    MasaustuKaydi.turBelirle(kimlik),
                    kimlik,
                    "",
                    MasaustuKaydi.CONTAINER_MASAUSTU,
                    sayfaNo, cx, cy, 1, 1));
        }
        MasaustuModelOnarici.butunlukDogrulaVeOnar(durum);
        return true;
    }

    public static boolean tekKatmanSenkronizeEtBellek(
            MasaustuModelDeposu.ModelDurumu durum,
            List<UygulamaBilgisi> tumUygulamalar,
            List<String> gizliListesi) {
        if (durum == null || tumUygulamalar == null || tumUygulamalar.isEmpty()) return false;
        boolean hicUygulamaYok = true;
        for (MasaustuKaydi k : durum.ogeler) {
            if (k != null && k.masaustundeMi()) {
                hicUygulamaYok = false;
                break;
            }
        }
        if (hicUygulamaYok) {
            return tumUygulamalariMasaustuneSerpBellek(durum, tumUygulamalar, gizliListesi);
        }

        List<String> mevcutKimlikler = new ArrayList<String>();
        for (MasaustuKaydi o : durum.ogeler) {
            if (o != null && o.bilesenKimligi != null && !o.docktaMi()) {
                mevcutKimlikler.add(o.bilesenKimligi);
            }
        }

        boolean degisiklik = false;
        durum.toplamSayfa = Math.max(1, durum.toplamSayfa);
        for (UygulamaBilgisi app : tumUygulamalar) {
            if (app == null || app.paketAdi == null
                    || (gizliListesi != null && gizliListesi.contains(app.paketAdi))) {
                continue;
            }
            String kimlik = app.getBilesenKimligi();
            boolean varMi = false;
            for (String m : mevcutKimlikler) {
                if (UygulamaBilgisi.bilesenEslesiyorMu(m, kimlik)
                        || UygulamaBilgisi.bilesenEslesiyorMu(m, app.paketAdi)) {
                    varMi = true;
                    break;
                }
            }
            if (!varMi) {
                int hedefSayfa = -1;
                int[] bos = null;
                for (int s = 0; s < durum.toplamSayfa; s++) {
                    bos = MasaustuModelOnarici.ilkBosHucreBul(durum.sayfaOgeleri(s), durum.sutun, durum.satir, 1, 1);
                    if (bos != null) {
                        hedefSayfa = s;
                        break;
                    }
                }
                if (bos == null) {
                    hedefSayfa = durum.toplamSayfa;
                    durum.toplamSayfa = durum.toplamSayfa + 1;
                    bos = new int[]{0, 0};
                }
                durum.ogeler.add(new MasaustuKaydi(
                        MasaustuModelDeposu.yeniIdUret("d"),
                        MasaustuKaydi.turBelirle(kimlik),
                        kimlik,
                        "",
                        MasaustuKaydi.CONTAINER_MASAUSTU,
                        hedefSayfa, bos[0], bos[1], 1, 1));
                mevcutKimlikler.add(kimlik);
                degisiklik = true;
            }
        }

        if (degisiklik) {
            MasaustuModelOnarici.butunlukDogrulaVeOnar(durum);
        }
        return degisiklik;
    }
}
