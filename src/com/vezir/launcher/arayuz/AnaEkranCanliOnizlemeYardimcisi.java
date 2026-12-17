package com.vezir.launcher.arayuz;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.vezir.launcher.AnaEkranActivity;
import com.vezir.launcher.AyarlarActivity;
import com.vezir.launcher.R;
import com.vezir.launcher.SayfaliMasaustuGorunumu;
import com.vezir.launcher.depo.AyarBankasi;
import com.vezir.launcher.depo.YedeklemeYoneticisi;
import com.vezir.launcher.model.UygulamaBilgisi;
import com.vezir.launcher.yardimci.CekmeceSiralamasi;
import com.vezir.launcher.yardimci.DockArkaPlanYoneticisi;

import java.util.List;

/**
 * Vezir Launcher - Ana Ekran Canlı Düzen Stüdyosu Önizleme ve Güvenli Alan Yardımcısı (SRP).
 * Kalibrasyon sırasında ana ekran, çekmece ve alt çubukta (dock) yapılan canlı görsel güncellemeleri yönetir.
 */
public final class AnaEkranCanliOnizlemeYardimcisi {

    private AnaEkranCanliOnizlemeYardimcisi() {}

    public static void cekmeceIzgaraGuncelle(
            AnaEkranActivity activity,
            LinearLayout panelTumUygulamalar,
            GridView izgaraTumUygulamalar,
            CekmeceAdaptoru menuAdaptoru,
            int sutun,
            int satir,
            boolean kilavuz) {
        if (panelTumUygulamalar != null && panelTumUygulamalar.getVisibility() != View.VISIBLE) {
            activity.cekmeceyiAc();
        }
        if (izgaraTumUygulamalar != null) {
            izgaraTumUygulamalar.setNumColumns(sutun);
        }
        if (menuAdaptoru != null) {
            menuAdaptoru.setIzgara(sutun, satir, kilavuz);
        }
    }

    public static void canliDockSimgeBoyutuGuncelle(
            AnaEkranActivity activity,
            LinearLayout dockYuvalari,
            int olcek) {
        if (activity == null || dockYuvalari == null) return;
        int dockYukseklikDp = AyarBankasi.getDockYuksekligi(activity);
        int dikeyPayDp = Math.max(28, dockYukseklikDp - 18);
        float hedefSimgeDp = Math.min((float) dikeyPayDp, (dockYukseklikDp * 0.60f) * (olcek / 100.0f));
        hedefSimgeDp = Math.max(24.0f, hedefSimgeDp);
        int simgePx = ArayuzYardimcisi.dpToPx(activity, (int) hedefSimgeDp);

        for (int i = 0; i < dockYuvalari.getChildCount(); i++) {
            View slot = dockYuvalari.getChildAt(i);
            if (slot instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) slot;
                for (int j = 0; j < vg.getChildCount(); j++) {
                    View sub = vg.getChildAt(j);
                    if (sub instanceof ImageView) {
                        ViewGroup.LayoutParams lp = sub.getLayoutParams();
                        if (lp != null) {
                            lp.width = simgePx;
                            lp.height = simgePx;
                            sub.setLayoutParams(lp);
                        }
                    }
                }
            }
        }
    }

    public static void canliCekmeceSaydamlikGuncelle(
            AnaEkranActivity activity,
            LinearLayout panelTumUygulamalar,
            int saydamlikYuzdesi) {
        if (panelTumUygulamalar == null) return;
        if (panelTumUygulamalar.getVisibility() != View.VISIBLE && activity != null) {
            activity.cekmeceyiAc();
        }
        int alpha = saydamlikYuzdesi * 255 / 100;
        panelTumUygulamalar.setBackgroundColor(Color.argb(alpha, 26, 26, 26));
    }

    public static void canliDockSayisiGuncelle(AnaEkranActivity activity, int yeniSayi) {
        if (activity == null) return;
        SharedPreferences sp = AyarBankasi.getAyarlar(activity);
        AyarBankasi.editorKaydet(sp.edit().putInt(YedeklemeYoneticisi.PREF_DOCK_SIMGE_SAYISI, yeniSayi));
        activity.dockYukle();
    }

    public static void canliDockYuksekligiGuncelle(
            AnaEkranActivity activity,
            SayfaliMasaustuGorunumu masaustuSayfaliGorunum,
            int yeniYukseklikDp) {
        if (activity == null) return;
        View dockBar = activity.findViewById(R.id.sabit_alt_cubuk);
        if (dockBar != null) {
            ViewGroup.LayoutParams lp = dockBar.getLayoutParams();
            if (lp != null) {
                lp.height = ArayuzYardimcisi.dpToPx(activity, yeniYukseklikDp);
                dockBar.setLayoutParams(lp);
            }
        }
        activity.dockYukle();
        if (masaustuSayfaliGorunum != null) {
            masaustuSayfaliGorunum.requestLayout();
        }
    }

    public static void canliSikKullanilanlarGuncelle(
            AnaEkranActivity activity,
            LinearLayout satirSikKullanilanlar,
            boolean acik,
            Runnable gosterGorevi) {
        if (activity == null || satirSikKullanilanlar == null) return;
        if (acik) {
            SharedPreferences sp = AyarBankasi.getAyarlar(activity);
            boolean eski = sp.getBoolean(AyarlarActivity.PREF_SIK_KULLANILANLAR_MODU, true);
            AyarBankasi.editorKaydet(sp.edit().putBoolean(AyarlarActivity.PREF_SIK_KULLANILANLAR_MODU, true));
            if (gosterGorevi != null) gosterGorevi.run();
            AyarBankasi.editorKaydet(sp.edit().putBoolean(AyarlarActivity.PREF_SIK_KULLANILANLAR_MODU, eski));
        } else {
            satirSikKullanilanlar.setVisibility(View.GONE);
        }
    }

    public static void canliCekmeceSekmeleriGuncelle(
            AnaEkranActivity activity,
            LinearLayout kapsayiciKategoriSekmeleri,
            boolean goster,
            Runnable yukleGorevi) {
        if (activity == null || kapsayiciKategoriSekmeleri == null) return;
        if (kapsayiciKategoriSekmeleri.getParent() instanceof View) {
            ((View) kapsayiciKategoriSekmeleri.getParent()).setVisibility(goster ? View.VISIBLE : View.GONE);
            if (goster && kapsayiciKategoriSekmeleri.getChildCount() == 0) {
                SharedPreferences sp = AyarBankasi.getAyarlar(activity);
                boolean eski = sp.getBoolean(AyarBankasi.PREF_CEKMECE_SEKMELERI_GOSTER, true);
                AyarBankasi.editorKaydet(sp.edit().putBoolean(AyarBankasi.PREF_CEKMECE_SEKMELERI_GOSTER, true));
                if (yukleGorevi != null) yukleGorevi.run();
                AyarBankasi.editorKaydet(sp.edit().putBoolean(AyarBankasi.PREF_CEKMECE_SEKMELERI_GOSTER, eski));
            }
        }
    }

    public static void canliSiralamaGuncelle(
            AnaEkranActivity activity,
            List<UygulamaBilgisi> tumUygulamalarListesi,
            CekmeceAdaptoru menuAdaptoru,
            int siralama) {
        if (activity == null) return;
        CekmeceSiralamasi.setSiralamaTuru(activity, siralama);
        CekmeceSiralamasi.sirala(activity, tumUygulamalarListesi);
        if (menuAdaptoru != null) {
            menuAdaptoru.notifyDataSetChanged();
        }
    }

    public static void canliDockStiliGuncelle(AnaEkranActivity activity, int stil) {
        if (activity == null) return;
        View dockBar = activity.findViewById(R.id.sabit_alt_cubuk);
        if (dockBar != null) {
            DockArkaPlanYoneticisi.stiliUygula(dockBar, activity, stil);
        }
    }

    public static void canliDockGorunurlukGuncelle(
            AnaEkranActivity activity,
            SayfaliMasaustuGorunumu masaustuSayfaliGorunum,
            boolean gorunur) {
        if (activity == null) return;
        View dockBar = activity.findViewById(R.id.sabit_alt_cubuk);
        if (dockBar != null) {
            dockBar.setVisibility(gorunur ? View.VISIBLE : View.GONE);
        }
        if (masaustuSayfaliGorunum != null) {
            masaustuSayfaliGorunum.requestLayout();
        }
    }

    public static void guvenliAlanKilavuzunuGoster(
            AnaEkranActivity activity,
            View guvenliAlanKilavuzu,
            int solDp,
            int ustDp,
            int sagDp,
            int altDp) {
        if (guvenliAlanKilavuzu == null) return;
        guvenliAlanKilavuzunuGuncelle(activity, guvenliAlanKilavuzu, solDp, ustDp, sagDp, altDp);
        guvenliAlanKilavuzu.setVisibility(View.VISIBLE);
    }

    public static void guvenliAlanKilavuzunuGuncelle(
            AnaEkranActivity activity,
            View guvenliAlanKilavuzu,
            int solDp,
            int ustDp,
            int sagDp,
            int altDp) {
        if (activity == null || guvenliAlanKilavuzu == null) return;
        int solPx = ArayuzYardimcisi.dpToPx(activity, solDp);
        int ustPx = ArayuzYardimcisi.dpToPx(activity, ustDp);
        int sagPx = ArayuzYardimcisi.dpToPx(activity, sagDp);
        int altPx = ArayuzYardimcisi.dpToPx(activity, altDp);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );
        lp.setMargins(solPx, ustPx, sagPx, altPx);
        guvenliAlanKilavuzu.setLayoutParams(lp);
    }

    public static void guvenliAlanKilavuzunuGizle(View guvenliAlanKilavuzu) {
        if (guvenliAlanKilavuzu != null) {
            guvenliAlanKilavuzu.setVisibility(View.GONE);
        }
    }
}
