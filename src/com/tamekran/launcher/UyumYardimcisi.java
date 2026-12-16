package com.tamekran.launcher;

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
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        if (context != null) {
            if (koseYaricapDp > 0) {
                gd.setCornerRadius(ArayuzYardimcisi.dpToPx(context, koseYaricapDp));
            }
            if (kenarDp > 0) {
                gd.setStroke(ArayuzYardimcisi.dpToPx(context, kenarDp), kenarRengi);
            }
        }
        gd.setColor(dolguRengi);
        return gd;
    }

    @TargetApi(16)
    private static final class Api16Yardimcisi {
        static void arkaplanAyarla(View view, Drawable drawable) {
            view.setBackground(drawable);
        }
    }
}
