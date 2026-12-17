package com.tamekran.launcher.yardimci;


import com.tamekran.launcher.*;
import com.tamekran.launcher.R;
import com.tamekran.launcher.arayuz.*;
import com.tamekran.launcher.depo.*;
import com.tamekran.launcher.model.*;
import com.tamekran.launcher.sistem.*;
import android.annotation.TargetApi;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;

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
                gd.setCornerRadius(ArayuzYardimcisi.dpToPx(context, koseYaricapDp));
            }
            if (kenarDp > 0f) {
                gd.setStroke(ArayuzYardimcisi.dpToPx(context, kenarDp), kenarRengi);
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
}
