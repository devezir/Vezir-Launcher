package com.vezir.launcher.yardimci;

import com.vezir.launcher.depo.AyarBankasi;
import com.vezir.launcher.R;




import android.annotation.TargetApi;
import android.app.Activity;
import android.app.LocaleManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;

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

    @TargetApi(24)
    private static final class Api24Yardimcisi {
        static void localeListUygula(Configuration config, Locale hedef) {
            config.setLocales(new LocaleList(hedef));
        }

        static Locale sistemBirincilLocaleAl() {
            LocaleList liste = Resources.getSystem().getConfiguration().getLocales();
            if (liste != null && !liste.isEmpty()) {
                return liste.get(0);
            }
            return Locale.getDefault();
        }
    }

    @TargetApi(33)
    private static final class Api33Yardimcisi {
        static boolean sistemUygulamaDiliAyarla(Context context, String kod) {
            try {
                LocaleManager lm = context.getSystemService(LocaleManager.class);
                if (lm == null) return false;
                String temiz = kod != null ? kod.trim() : "";
                LocaleList liste = temiz.length() == 0
                        ? LocaleList.getEmptyLocaleList()
                        : LocaleList.forLanguageTags(temiz);
                lm.setApplicationLocales(liste);
                return true;
            } catch (Exception e) {
                LauncherLog.w("DilYoneticisi", "LocaleManager dil ayarlanamadi: " + e.getMessage());
                return false;
            }
        }

        static String sistemUygulamaDiliOku(Context context) {
            try {
                LocaleManager lm = context.getSystemService(LocaleManager.class);
                if (lm == null) return null;
                LocaleList liste = lm.getApplicationLocales();
                if (liste == null || liste.isEmpty()) return "";
                Locale ilk = liste.get(0);
                if (ilk == null) return "";
                String dil = ilk.getLanguage();
                String ulke = ilk.getCountry();
                if ("zh".equalsIgnoreCase(dil) && "CN".equalsIgnoreCase(ulke)) {
                    return "zh-CN";
                }
                for (int i = 1; i < DIL_KODLARI.length; i++) {
                    if (DIL_KODLARI[i].equalsIgnoreCase(dil)) {
                        return DIL_KODLARI[i];
                    }
                }
                return dil != null ? dil : "";
            } catch (Exception e) {
                LauncherLog.w("DilYoneticisi", "LocaleManager dil okunamadi: " + e.getMessage());
                return null;
            }
        }
    }

    public static String getSeciliDilKodu(Context context) {
        if (context != null && Build.VERSION.SDK_INT >= 33) {
            String sistemKod = Api33Yardimcisi.sistemUygulamaDiliOku(context);
            if (sistemKod != null) {
                if (AyarBankasi.baglamGecerliMi(context)) {
                    String kayitli = AyarBankasi.getString(context, PREF_UYGULAMA_DILI, "");
                    if (!sistemKod.equals(kayitli)) {
                        AyarBankasi.putString(context, PREF_UYGULAMA_DILI, sistemKod);
                    }
                }
                return sistemKod;
            }
        }
        if (!AyarBankasi.baglamGecerliMi(context)) return "";
        return AyarBankasi.getString(context, PREF_UYGULAMA_DILI, "");
    }

    public static void setSeciliDilKodu(Context context, String kod) {
        if (!AyarBankasi.baglamGecerliMi(context)) return;
        AyarBankasi.putString(context, PREF_UYGULAMA_DILI, kod != null ? kod : "");
    }

    /**
     * Seçili dili kaydeder ve Android 13+ üzerinde LocaleManager ile senkronize ederek uygular.
     *
     * @return API 33+ LocaleManager aktiviteyi otomatik yeniden oluşturduysa true
     */
    public static boolean dilDegistirVeUygula(Activity activity, String kod) {
        String temiz = kod != null ? kod : "";
        setSeciliDilKodu(activity, temiz);
        if (activity != null && Build.VERSION.SDK_INT >= 33
                && Api33Yardimcisi.sistemUygulamaDiliAyarla(activity, temiz)) {
            return true;
        }
        yenidenOlustur(activity);
        return false;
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
        Resources res = base.getResources();
        if (hedef == null) {
            Locale sistemLocale = Build.VERSION.SDK_INT >= 24
                    ? Api24Yardimcisi.sistemBirincilLocaleAl()
                    : Resources.getSystem().getConfiguration().locale;
            if (sistemLocale != null) {
                Locale.setDefault(sistemLocale);
                if (Build.VERSION.SDK_INT >= 24) {
                    Configuration sysCfg = new Configuration(res.getConfiguration());
                    Api24Yardimcisi.localeListUygula(sysCfg, sistemLocale);
                    sysCfg.setLayoutDirection(sistemLocale);
                    return base.createConfigurationContext(sysCfg);
                } else if (Build.VERSION.SDK_INT >= 17) {
                    Configuration sysCfg = new Configuration(res.getConfiguration());
                    sysCfg.setLocale(sistemLocale);
                    sysCfg.setLayoutDirection(sistemLocale);
                    return base.createConfigurationContext(sysCfg);
                }
            }
            return base;
        }

        Locale.setDefault(hedef);
        Configuration config = new Configuration(res.getConfiguration());
        if (Build.VERSION.SDK_INT >= 24) {
            Api24Yardimcisi.localeListUygula(config, hedef);
            config.setLayoutDirection(hedef);
            return base.createConfigurationContext(config);
        } else if (Build.VERSION.SDK_INT >= 17) {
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
