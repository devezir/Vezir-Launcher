package com.tamekran.launcher.sistem;

import android.annotation.TargetApi;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.LauncherActivityInfo;
import android.content.pm.LauncherApps;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Process;
import android.os.UserHandle;
import android.os.UserManager;

import com.tamekran.launcher.depo.OzelEtiketYoneticisi;
import com.tamekran.launcher.model.UygulamaBilgisi;
import com.tamekran.launcher.yardimci.LauncherLog;

import java.util.ArrayList;
import java.util.List;

/**
 * Tam Ekran - İş Profili (Android for Work / Work Profile) Yardımcı Motoru (API 21+)
 * Android 2.2-4.4 (API 8-20) Dalvik VerifyError riskini önlemek için UserHandle ve LauncherApps
 * referanslarını izole API 21+ sınıfında tutar.
 */
@TargetApi(21)
public final class IsProfiliYardimcisi {

    private IsProfiliYardimcisi() {}

    public static List<UygulamaBilgisi> isProfiliUygulamalariniYukle(
            Context context,
            String kendiPaketimiz,
            List<String> gizliListesi) {
        List<UygulamaBilgisi> sonuc = new ArrayList<UygulamaBilgisi>();
        if (context == null || Build.VERSION.SDK_INT < 21) return sonuc;

        try {
            UserManager um = (UserManager) context.getSystemService(Context.USER_SERVICE);
            LauncherApps la = (LauncherApps) context.getSystemService(Context.LAUNCHER_APPS_SERVICE);
            if (um == null || la == null) return sonuc;

            UserHandle kisiselProfil = Process.myUserHandle();
            List<UserHandle> profiller = um.getUserProfiles();
            if (profiller == null) return sonuc;

            for (UserHandle profil : profiller) {
                if (profil == null || profil.equals(kisiselProfil)) continue;
                List<LauncherActivityInfo> aktiviteler = la.getActivityList(null, profil);
                if (aktiviteler == null) continue;

                for (LauncherActivityInfo info : aktiviteler) {
                    if (info == null || info.getComponentName() == null) continue;
                    ComponentName cn = info.getComponentName();
                    String paket = cn.getPackageName();
                    String sinif = cn.getClassName();
                    if (paket == null || paket.equals(kendiPaketimiz)) continue;
                    if (gizliListesi != null && gizliListesi.contains(paket)) continue;

                    String hamEtiket = info.getLabel() != null ? info.getLabel().toString() : paket;
                    String kimlik = paket + "/" + sinif + "#work";
                    String ozelEtiket = OzelEtiketYoneticisi.getEtiket(context, kimlik, hamEtiket);

                    Drawable simge = null;
                    try {
                        simge = info.getBadgedIcon(0);
                    } catch (Throwable t) {
                        LauncherLog.d("IsProfiliYardimcisi", "Rozetli is profili simgesi alinamadi: " + t.getMessage());
                    }
                    if (simge == null) {
                        simge = info.getIcon(0);
                    }

                    UygulamaBilgisi app = new UygulamaBilgisi(ozelEtiket, paket, sinif, simge);
                    app.isProfiliMi = true;
                    app.kullaniciProfili = profil;
                    sonuc.add(app);
                }
            }
        } catch (Throwable t) {
            LauncherLog.w("IsProfiliYardimcisi", "Is profili uygulamalari yuklenemedi", t);
        }
        return sonuc;
    }

    public static boolean isProfiliUygulamasiniBaslat(Activity activity, UygulamaBilgisi app) {
        if (activity == null || app == null || Build.VERSION.SDK_INT < 21) return false;
        if (!(app.kullaniciProfili instanceof UserHandle)) return false;
        if (app.paketAdi == null || app.etkinlikAdi == null || app.etkinlikAdi.trim().isEmpty()) return false;
        try {
            LauncherApps la = (LauncherApps) activity.getSystemService(Context.LAUNCHER_APPS_SERVICE);
            if (la == null) return false;
            la.startMainActivity(
                    new ComponentName(app.paketAdi, app.etkinlikAdi),
                    (UserHandle) app.kullaniciProfili,
                    null,
                    null);
            return true;
        } catch (Throwable t) {
            LauncherLog.w("IsProfiliYardimcisi", "Is profili uygulamasi baslatilamadi: " + app.paketAdi, t);
            return false;
        }
    }
}
