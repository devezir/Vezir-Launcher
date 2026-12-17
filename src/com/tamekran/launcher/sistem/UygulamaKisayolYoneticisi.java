package com.tamekran.launcher.sistem;


import com.tamekran.launcher.*;
import com.tamekran.launcher.R;
import com.tamekran.launcher.arayuz.*;
import com.tamekran.launcher.depo.*;
import com.tamekran.launcher.model.*;
import com.tamekran.launcher.yardimci.*;
import android.content.Context;
import android.content.pm.LauncherApps;
import android.content.pm.ShortcutInfo;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Process;
import android.util.DisplayMetrics;

import java.util.ArrayList;
import java.util.List;

/**
 * Android 7.1+ (API 25+) Uygulama İçi Kısayollar (App Shortcuts) yöneticisi.
 * Saf Java 8 ile çalışır; API 25 altında veya varsayılan başlatıcı izni yokken
 * boş liste dönerek eski sürümlerle tam uyumluluk sağlar.
 */
public final class UygulamaKisayolYoneticisi {

    public static final class UygulamaKisayolu {
        public final String paketAdi;
        public final String kisayolId;
        public final String etiket;
        public final Drawable simge;
        public final Object hamBilgi;

        public UygulamaKisayolu(String paketAdi, String kisayolId, String etiket, Drawable simge, Object hamBilgi) {
            this.paketAdi = paketAdi;
            this.kisayolId = kisayolId;
            this.etiket = etiket;
            this.simge = simge;
            this.hamBilgi = hamBilgi;
        }
    }

    private UygulamaKisayolYoneticisi() {}

    public static List<UygulamaKisayolu> kisayollariGetir(Context context, String paketAdi, int maksSayi) {
        List<UygulamaKisayolu> sonuc = new ArrayList<UygulamaKisayolu>();
        if (context == null || paketAdi == null || paketAdi.trim().isEmpty() || maksSayi <= 0) {
            return sonuc;
        }
        if (Build.VERSION.SDK_INT < 25) {
            return sonuc;
        }
        try {
            LauncherApps la = (LauncherApps) context.getSystemService(Context.LAUNCHER_APPS_SERVICE);
            if (la == null || !la.hasShortcutHostPermission()) {
                return sonuc;
            }
            LauncherApps.ShortcutQuery sorgu = new LauncherApps.ShortcutQuery();
            sorgu.setPackage(paketAdi);
            sorgu.setQueryFlags(
                    LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC
                    | LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST
                    | LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED);

            List<ShortcutInfo> hamListe = la.getShortcuts(sorgu, Process.myUserHandle());
            if (hamListe == null || hamListe.isEmpty()) {
                return sonuc;
            }

            for (ShortcutInfo si : hamListe) {
                if (si == null || !si.isEnabled()) continue;
                CharSequence cs = si.getShortLabel();
                if (cs == null || cs.length() == 0) cs = si.getLongLabel();
                if (cs == null || cs.length() == 0) continue;

                Drawable simge = null;
                try {
                    simge = la.getShortcutIconDrawable(si, DisplayMetrics.DENSITY_DEFAULT);
                } catch (Throwable t) {
                    LauncherLog.d("UygulamaKisayol", "Kisayol simgesi alinamadi: " + t.getMessage());
                }
                sonuc.add(new UygulamaKisayolu(paketAdi, si.getId(), cs.toString(), simge, si));
                if (sonuc.size() >= maksSayi) break;
            }
        } catch (Throwable t) {
            LauncherLog.d("UygulamaKisayol", "Kisayollar okunamadi: " + t.getMessage());
        }
        return sonuc;
    }

    public static boolean kisayoluBaslat(Context context, UygulamaKisayolu kisayol) {
        if (context == null || kisayol == null || Build.VERSION.SDK_INT < 25) {
            return false;
        }
        if (!(kisayol.hamBilgi instanceof ShortcutInfo)) {
            return false;
        }
        try {
            LauncherApps la = (LauncherApps) context.getSystemService(Context.LAUNCHER_APPS_SERVICE);
            if (la == null) return false;
            la.startShortcut((ShortcutInfo) kisayol.hamBilgi, null, null);
            return true;
        } catch (Throwable t) {
            LauncherLog.w("UygulamaKisayol", "Kisayol baslatilamadi", t);
            return false;
        }
    }
}
