package com.vezir.launcher.yardimci;

import android.content.Context;
import android.content.res.Resources;
import android.os.Looper;
import android.widget.Toast;

/**
 * Tam Ekran - Çekirdek Arayüz Araçları (Bağımlılıksız Yaprak Katman)
 * Toast bildirimleri, kaynak dizisi çözümleme ve DP/PX dönüşümlerini arayuz katmanına
 * ters bağımlılık oluşturmadan sağlar.
 */
public final class ArayuzTemelYardimcisi {

    private ArayuzTemelYardimcisi() {}

    /**
     * Kullanıcıya ana iş parçacığı ve null güvencesiyle kısa süreli Toast bildirimi gösterir (DRY SSOT).
     */
    public static void toast(final Context context, final String mesaj) {
        toastGoster(context, mesaj, Toast.LENGTH_SHORT);
    }

    /**
     * Kullanıcıya ana iş parçacığı ve null güvencesiyle uzun süreli Toast bildirimi gösterir (DRY SSOT).
     */
    public static void toastUzun(final Context context, final String mesaj) {
        toastGoster(context, mesaj, Toast.LENGTH_LONG);
    }

    private static void toastGoster(final Context context, final String mesaj, final int sure) {
        if (context == null || mesaj == null || mesaj.trim().isEmpty()) return;
        Runnable gorev = new Runnable() {
            @Override
            public void run() {
                try {
                    Toast.makeText(context, mesaj, sure).show();
                } catch (Throwable t) {
                    LauncherLog.d("ArayuzTemelYardimcisi", "Toast gosterilemedi: " + t.getMessage());
                }
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            gorev.run();
        } else {
            ArkaPlanHavuzu.anaKanaldaCalistir(gorev);
        }
    }

    /**
     * Context varsa verilen string kaynaklarından yerelleştirilmiş dizi döndürür, yoksa yedek diziyi kullanır.
     */
    public static String[] kaynakDizisi(Context context, String[] yedekDizi, int... kaynakIdleri) {
        if (context == null || kaynakIdleri == null) return yedekDizi;
        String[] sonuc = new String[kaynakIdleri.length];
        for (int i = 0; i < kaynakIdleri.length; i++) {
            sonuc[i] = context.getString(kaynakIdleri[i]);
        }
        return sonuc;
    }

    /**
     * DP değerini cihazın piksel (PX) değerine dönüştürür.
     */
    public static int dpToPx(Context context, float dp) {
        if (context == null) return (int) dp;
        float density = context.getResources().getDisplayMetrics().density;
        return (int) (dp * density + 0.5f);
    }

    /**
     * DP değerini Resources nesnesi üzerinden piksel (PX) değerine dönüştürür.
     */
    public static int dpToPx(Resources res, float dp) {
        if (res == null) return (int) dp;
        float density = res.getDisplayMetrics().density;
        return (int) (dp * density + 0.5f);
    }

    public static int dpToPx(Context context, int dp) {
        return dpToPx(context, (float) dp);
    }

    public static int pxToDp(Context context, int px) {
        if (context == null) return px;
        float density = context.getResources().getDisplayMetrics().density;
        return (int) (px / (density > 0 ? density : 1.0f));
    }

    public static int getDurumCubuguYuksekligi(Context context) {
        if (context == null) return 0;
        int sonuc = 0;
        try {
            int kaynakId = context.getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (kaynakId > 0) {
                sonuc = context.getResources().getDimensionPixelSize(kaynakId);
            }
        } catch (Throwable t) {
            LauncherLog.d("ArayuzTemelYardimcisi", "status_bar_height okunamadi: " + t.getMessage());
        }
        if (sonuc <= 0) {
            sonuc = dpToPx(context, 24f);
        }
        return sonuc;
    }
}
