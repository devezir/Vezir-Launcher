package com.vezir.launcher.yardimci;

import com.vezir.launcher.depo.AyarBankasi;
import com.vezir.launcher.R;




import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;

import java.util.Locale;

/**
 * Vezir Launcher - Uygulama İçi Dil Yöneticisi (Sistem + 11 Dil).
 * Android 2.2 (API 8) - Android 17 (API 36+) uyumlu, sıfır kütüphaneli Locale sarıcısı.
 */
public final class DilYoneticisi {

    public static final String PREF_UYGULAMA_DILI = "uygulama_dili";

    public static final String[] DIL_KODLARI = {
        "", "tr", "en", "ar", "de", "es", "fr", "hi", "ja", "pt", "ru", "zh-CN"
    };

    public static final String[] DIL_ADLARI = {
        "Sistem Dili (Otomatik)",
        "Türkçe",
        "English",
        "العربية",
        "Deutsch",
        "Español",
        "Français",
        "हिन्दी",
        "日本語",
        "Português",
        "Русский",
        "中文 (简体)"
    };

    private DilYoneticisi() {}

    public static String getSeciliDilKodu(Context context) {
        if (!AyarBankasi.baglamGecerliMi(context)) return "";
        return AyarBankasi.getString(context, PREF_UYGULAMA_DILI, "");
    }

    public static void setSeciliDilKodu(Context context, String kod) {
        if (!AyarBankasi.baglamGecerliMi(context)) return;
        AyarBankasi.putString(context, PREF_UYGULAMA_DILI, kod != null ? kod : "");
    }

    public static String[] getDilAdlari(Context context) {
        String[] adlar = DIL_ADLARI.clone();
        if (context != null) {
            try {
                adlar[0] = context.getString(R.string.ayar_dil_sistem);
            } catch (Exception e) {
                LauncherLog.d("DilYoneticisi", "Sistem dili etiketi alinamadi: " + e.getMessage());
            }
        }
        return adlar;
    }

    public static String getDilAdi(String kod) {
        return getDilAdi(null, kod);
    }

    public static String getDilAdi(Context context, String kod) {
        String[] adlar = getDilAdlari(context);
        if (kod == null) return adlar[0];
        for (int i = 0; i < DIL_KODLARI.length; i++) {
            if (DIL_KODLARI[i].equals(kod)) return adlar[i];
        }
        return adlar[0];
    }

    public static Locale localeOlustur(String kod) {
        if (kod == null) return null;
        String temiz = kod.trim();
        if (temiz.length() == 0) return null;
        String[] parcalar = temiz.replace('_', '-').split("-", 2);
        if (parcalar.length == 2) {
            String bolge = parcalar[1];
            if (bolge.startsWith("r") && bolge.length() > 1) {
                bolge = bolge.substring(1);
            }
            return new Locale(parcalar[0], bolge);
        }
        return new Locale(temiz);
    }

    /**
     * Dil değiştiyse Activity'yi yeniden oluşturur.
     * API 8-10'da Activity.recreate() bulunmadığı için Intent ile yeniden başlatır.
     *
     * @return Activity yeniden oluşturulduysa true
     */
    public static boolean gerekirseYenidenOlustur(Activity activity, String oncekiKod) {
        if (activity == null) return false;
        String simdiki = getSeciliDilKodu(activity);
        String onceki = oncekiKod != null ? oncekiKod : "";
        if (simdiki.equals(onceki)) return false;
        yenidenOlustur(activity);
        return true;
    }

    @SuppressWarnings("deprecation")
    public static void yenidenOlustur(Activity activity) {
        if (activity == null) return;
        if (Build.VERSION.SDK_INT >= 11) {
            activity.recreate();
        } else {
            Intent niyet = new Intent(activity, activity.getClass());
            activity.finish();
            GuvenliNiyetYardimcisi.baslat(activity, niyet);
        }
    }

    @SuppressWarnings("deprecation")
    public static Context uygula(Context base) {
        if (base == null) return null;
        String kod = getSeciliDilKodu(base);
        Locale hedef = localeOlustur(kod);
        if (hedef == null) return base;

        Locale.setDefault(hedef);
        Resources res = base.getResources();
        Configuration config = new Configuration(res.getConfiguration());
        if (Build.VERSION.SDK_INT >= 17) {
            config.setLocale(hedef);
            config.setLayoutDirection(hedef);
            return base.createConfigurationContext(config);
        } else {
            config.locale = hedef;
            res.updateConfiguration(config, res.getDisplayMetrics());
            return base;
        }
    }
}
