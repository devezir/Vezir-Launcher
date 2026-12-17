package com.vezir.launcher.sistem;

import com.vezir.launcher.yardimci.ArayuzTemelYardimcisi;
import com.vezir.launcher.arayuz.AyarDiyalogYardimcisi;
import com.vezir.launcher.CihazYoneticiAlicisi;
import com.vezir.launcher.KilitErisilebilirlikServisi;
import com.vezir.launcher.yardimci.LauncherLog;
import com.vezir.launcher.R;




import android.app.Activity;
import android.app.AlertDialog;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;
import android.widget.Toast;

/**
 * Tam Ekran - Evrensel Ekran Kilitleyici
 * Android 2.2'den Android 17'ye (Xiaomi HyperOS / Samsung OneUI / Pixel) kadar çift tıkla kilitlemeyi çözer.
 */
public class EkranKilitleyici {

    public static boolean erisilebilirlikAktifMi(Context context) {
        if (Build.VERSION.SDK_INT >= 28 && KilitErisilebilirlikServisi.ornek != null) {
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
        izinDiyaloguGoster(activity);
    }

    /**
     * Google Play Erişilebilirlik API politikası gereği, ayar ekranı açılmadan önce
     * zorunlu Açık Bilgilendirme (Prominent Disclosure) ve kullanıcı onayı gösterir.
     */
    public static void erisilebilirlikOnayDiyaloguGoster(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        String appAd = activity.getString(R.string.uygulama_adi);
        AyarDiyalogYardimcisi.onayDiyalogu(
            activity,
            activity.getString(R.string.kilit_erisilebilirlik_onay_baslik),
            activity.getString(R.string.kilit_erisilebilirlik_onay_metin, appAd),
            activity.getString(R.string.kilit_erisilebilirlik_onay_kabul),
            new Runnable() {
                @Override
                public void run() {
                    try {
                        Intent niyet = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
                        activity.startActivity(niyet);
                        ArayuzTemelYardimcisi.toastUzun(activity, activity.getString(
                                R.string.kilit_erisilebilirlik_ipucu, activity.getString(R.string.uygulama_adi)));
                    } catch (Throwable t) {
                        ArayuzTemelYardimcisi.toast(activity, activity.getString(R.string.kilit_erisilebilirlik_acilamadi));
                    }
                }
            }
        );
    }

    /**
     * Kullanıcıya çift tıklamayla ekran kilitleme iznini açması için seçenekler sunar
     */
    public static void izinDiyaloguGoster(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;

        CharSequence[] secenekler = new CharSequence[]{
            activity.getString(R.string.ekran_kilit_sec_1),
            activity.getString(R.string.ekran_kilit_sec_3),
            activity.getString(R.string.ekran_kilit_sec_4)
        };

        AyarDiyalogYardimcisi.listeSecimDiyalogu(
            activity,
            activity.getString(R.string.ekran_kilit_izin_baslik),
            secenekler,
            new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                @Override
                public void onSecildi(int which) {
                    if (which == 0) {
                        erisilebilirlikOnayDiyaloguGoster(activity);
                    } else if (which == 1) {
                        try {
                            ComponentName bilesen = new ComponentName(activity, CihazYoneticiAlicisi.class);
                            Intent niyet = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
                            niyet.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, bilesen);
                            niyet.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, activity.getString(R.string.kilit_dpm_aciklama, activity.getString(R.string.uygulama_adi)));
                            activity.startActivity(niyet);
                        } catch (Throwable t) {
                            ArayuzTemelYardimcisi.toast(activity, activity.getString(R.string.kilit_dpm_acilamadi));
                        }
                    } else if (which == 2) {
                        SistemAraclariYardimcisi.pilKisitlamaRehberiGoster(activity);
                    }
                }
            }
        );
    }
}
