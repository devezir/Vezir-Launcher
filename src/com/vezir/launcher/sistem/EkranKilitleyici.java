package com.vezir.launcher.sistem;

import com.vezir.launcher.CihazYoneticiAlicisi;
import com.vezir.launcher.KilitErisilebilirlikServisi;
import com.vezir.launcher.yardimci.LauncherLog;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.os.Build;

/**
 * Vezir Launcher - Evrensel Ekran Kilitleyici
 * Android 2.2'den Android 17'ye (Xiaomi HyperOS / Samsung OneUI / Pixel) kadar çift tıkla kilitlemeyi çözer.
 */
public class EkranKilitleyici {

    public interface IzinDiyalogGosterici {
        void goster(Activity activity);
    }

    private static volatile IzinDiyalogGosterici izinDiyalogGosterici;

    public static void setIzinDiyalogGosterici(IzinDiyalogGosterici gosterici) {
        izinDiyalogGosterici = gosterici;
    }

    public static boolean erisilebilirlikAktifMi(Context context) {
        if (Build.VERSION.SDK_INT >= 28 && KilitErisilebilirlikServisi.isAktif()) {
            return true;
        }
        return false;
    }

    public static boolean cihazYoneticisiAktifMi(Context context) {
        if (context == null) return false;
        try {
            DevicePolicyManager dpm = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
            ComponentName bilesen = new ComponentName(context, CihazYoneticiAlicisi.class);
            return dpm != null && dpm.isAdminActive(bilesen);
        } catch (Throwable t) {
            LauncherLog.d("EkranKilitleyici", "DPM admin kontrol hatasi: " + t.getMessage());
            return false;
        }
    }

    /**
     * Cihazda herhangi bir kilitleme yönteminin aktif olup olmadığını denetler
     */
    public static boolean kilitYetkisiVarMi(Context context) {
        if (context == null) return false;
        return erisilebilirlikAktifMi(context) || cihazYoneticisiAktifMi(context);
    }

    /**
     * Ekranı anında kilitler. İzin yoksa kullanıcıya seçenekli izin diyalogu açar.
     */
    public static void kilitle(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;

        // 1. YÖNTEM: Android 9.0 (API 28) - Android 17 Erişilebilirlik Servisi (Parmak izini bozmaz)
        if (Build.VERSION.SDK_INT >= 28) {
            boolean kilitlendi = KilitErisilebilirlikServisi.ekraniKilitle();
            if (kilitlendi) {
                return;
            }
        }

        // 2. YÖNTEM: Cihaz Yöneticisi (Device Admin) - Tüm Android sürümleri (API 8 - API 36+)
        try {
            DevicePolicyManager dpm = (DevicePolicyManager) activity.getSystemService(Context.DEVICE_POLICY_SERVICE);
            ComponentName bilesen = new ComponentName(activity, CihazYoneticiAlicisi.class);
            if (dpm != null && dpm.isAdminActive(bilesen)) {
                dpm.lockNow();
                return;
            }
        } catch (Throwable t) {
            LauncherLog.w("EkranKilitleyici", "DPM lockNow hatasi", t);
        }

        // 3. İki yöntem de henüz yetkilendirilmemişse: Kullanıcıya rehberli izin diyalogu göster
        IzinDiyalogGosterici gosterici = izinDiyalogGosterici;
        if (gosterici != null) {
            gosterici.goster(activity);
        }
    }
}
