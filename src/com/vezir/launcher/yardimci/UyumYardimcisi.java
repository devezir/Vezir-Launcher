package com.vezir.launcher.yardimci;


import android.annotation.TargetApi;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/**
 * Tam Ekran - Android Sürüm Uyumluluğu (API 8 -> API 36+) Yardımcıları (DRY)
 * Tekrarlayan setBackgroundDrawable / GradientDrawable şablonlarını tek merkezde toplar.
 */
public final class UyumYardimcisi {

    private UyumYardimcisi() {}

    @SuppressWarnings("deprecation")
    public static void arkaplanUygula(View view, Drawable drawable) {
        if (view == null) return;
        if (Build.VERSION.SDK_INT >= 16) {
            Api16Yardimcisi.arkaplanAyarla(view, drawable);
        } else {
            view.setBackgroundDrawable(drawable);
        }
    }

    public static GradientDrawable yuvarlakArkaplanOlustur(
            Context context,
            int dolguRengi,
            int kenarRengi,
            int kenarDp,
            int koseYaricapDp) {
        return yuvarlakArkaplanOlustur(context, dolguRengi, kenarRengi, (float) kenarDp, koseYaricapDp);
    }

    public static GradientDrawable yuvarlakArkaplanOlustur(
            Context context,
            int dolguRengi,
            int kenarRengi,
            float kenarDp,
            int koseYaricapDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        if (context != null) {
            if (koseYaricapDp > 0) {
                gd.setCornerRadius(ArayuzTemelYardimcisi.dpToPx(context, koseYaricapDp));
            }
            if (kenarDp > 0f) {
                gd.setStroke(ArayuzTemelYardimcisi.dpToPx(context, kenarDp), kenarRengi);
            }
        }
        gd.setColor(dolguRengi);
        return gd;
    }

    /**
     * API 8-36+ uyumlu renk cozumleyici (API 23+ Context.getColor, altinda Resources.getColor).
     */
    @SuppressWarnings("deprecation")
    public static int renkAl(Context context, int renkId) {
        if (context == null) return 0;
        if (Build.VERSION.SDK_INT >= 23) {
            return Api23Yardimcisi.renkAl(context, renkId);
        }
        return context.getResources().getColor(renkId);
    }

    /**
     * API 8-36+ uyumlu drawable cozumleyici (API 21+ Context.getDrawable, altinda Resources.getDrawable).
     */
    @SuppressWarnings("deprecation")
    public static Drawable drawableAl(Context context, int drawableId) {
        if (context == null) return null;
        if (Build.VERSION.SDK_INT >= 21) {
            return Api21Yardimcisi.drawableAl(context, drawableId);
        }
        return context.getResources().getDrawable(drawableId);
    }

    /**
     * API 8-36+ uyumlu PackageInfo cozumleyici (API 33+ PackageInfoFlags.of(0)).
     */
    @SuppressWarnings("deprecation")
    public static PackageInfo paketBilgisiAl(PackageManager pm, String paketAdi)
            throws PackageManager.NameNotFoundException {
        if (pm == null || paketAdi == null) {
            throw new PackageManager.NameNotFoundException(String.valueOf(paketAdi));
        }
        if (Build.VERSION.SDK_INT >= 33) {
            return Api33Yardimcisi.paketBilgisiAl(pm, paketAdi);
        }
        return pm.getPackageInfo(paketAdi, 0);
    }

    /**
     * API 8-36+ uyumlu ApplicationInfo cozumleyici (API 33+ ApplicationInfoFlags.of(0)).
     */
    @SuppressWarnings("deprecation")
    public static ApplicationInfo uygulamaBilgisiAl(PackageManager pm, String paketAdi)
            throws PackageManager.NameNotFoundException {
        if (pm == null || paketAdi == null) {
            throw new PackageManager.NameNotFoundException(String.valueOf(paketAdi));
        }
        if (Build.VERSION.SDK_INT >= 33) {
            return Api33Yardimcisi.uygulamaBilgisiAl(pm, paketAdi);
        }
        return pm.getApplicationInfo(paketAdi, 0);
    }

    /**
     * API 8-36+ uyumlu queryIntentActivities saricisi (API 33+ ResolveInfoFlags.of(0)).
     */
    @SuppressWarnings("deprecation")
    public static List<ResolveInfo> aktiviteSorgula(PackageManager pm, Intent niyet) {
        if (pm == null || niyet == null) {
            return new ArrayList<ResolveInfo>();
        }
        List<ResolveInfo> sonuc = (Build.VERSION.SDK_INT >= 33)
                ? Api33Yardimcisi.aktiviteSorgula(pm, niyet)
                : pm.queryIntentActivities(niyet, 0);
        return sonuc != null ? sonuc : new ArrayList<ResolveInfo>();
    }

    @TargetApi(16)
    private static final class Api16Yardimcisi {
        static void arkaplanAyarla(View view, Drawable drawable) {
            view.setBackground(drawable);
        }
    }

    @TargetApi(21)
    private static final class Api21Yardimcisi {
        static Drawable drawableAl(Context context, int drawableId) {
            return context.getDrawable(drawableId);
        }
    }

    @TargetApi(23)
    private static final class Api23Yardimcisi {
        static int renkAl(Context context, int renkId) {
            return context.getColor(renkId);
        }
    }

    @TargetApi(33)
    private static final class Api33Yardimcisi {
        static PackageInfo paketBilgisiAl(PackageManager pm, String paketAdi)
                throws PackageManager.NameNotFoundException {
            return pm.getPackageInfo(paketAdi, PackageManager.PackageInfoFlags.of(0));
        }

        static ApplicationInfo uygulamaBilgisiAl(PackageManager pm, String paketAdi)
                throws PackageManager.NameNotFoundException {
            return pm.getApplicationInfo(paketAdi, PackageManager.ApplicationInfoFlags.of(0));
        }

        static List<ResolveInfo> aktiviteSorgula(PackageManager pm, Intent niyet) {
            return pm.queryIntentActivities(niyet, PackageManager.ResolveInfoFlags.of(0));
        }
    }
}
