package com.vezir.launcher.sistem;

import com.vezir.launcher.yardimci.ArayuzTemelYardimcisi;
import com.vezir.launcher.yardimci.GuvenliNiyetYardimcisi;
import com.vezir.launcher.yardimci.LauncherLog;
import com.vezir.launcher.R;
import com.vezir.launcher.depo.UygulamaKilidiYoneticisi;

import android.app.Activity;
import android.content.ComponentName;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.os.PowerManager;
import android.provider.AlarmClock;
import android.provider.CalendarContract;
import android.provider.Settings;
import android.speech.RecognizerIntent;

import java.util.ArrayList;
import java.util.List;

/**
 * Vezir Launcher - Merkezi Sistem Araçları ve Niyet Yardımcısı (System Tools & Intents Helper)
 * Saat, takvim, hesap makinesi, sesli arama, uygulama sistem ayarları ve kaldırma
 * işlemlerini tek bir merkezde toplar (DRY ve SRP).
 */
public final class SistemAraclariYardimcisi {

    public interface PinOnayIsteyici {
        void iste(Activity activity, Runnable onBasarili);
    }

    private static volatile PinOnayIsteyici pinOnayIsteyici;

    public static void setPinOnayIsteyici(PinOnayIsteyici isteyici) {
        pinOnayIsteyici = isteyici;
    }

    private SistemAraclariYardimcisi() {}

    private static final String[] SAAT_PAKETLERI = new String[]{
        "com.google.android.deskclock",
        "com.android.deskclock",
        "com.sec.android.app.clockpackage",
        "com.huawei.deskclock",
        "com.coloros.alarm",
        "com.oppo.alarm",
        "com.vivo.deskclock"
    };

    private static final String[] TAKVIM_PAKETLERI = new String[]{
        "com.google.android.calendar",
        "com.android.calendar",
        "com.samsung.android.calendar",
        "com.huawei.calendar",
        "com.bbk.calendar"
    };

    /**
     * Cihazdaki varsayılan saat / alarm uygulamasını başlatır.
     */
    public static void saatUygulamasiniAc(final Context context) {
        if (context == null) return;
        paketKilitliMiKontrolEtVeCalistir(context, SAAT_PAKETLERI, new Runnable() {
            @Override
            public void run() {
                saatUygulamasiniAcDahili(context);
            }
        });
    }

    private static void saatUygulamasiniAcDahili(Context context) {
        Intent intent = new Intent(AlarmClock.ACTION_SHOW_ALARMS);
        if (GuvenliNiyetYardimcisi.baslat(context, intent)) {
            return;
        }

        Intent intent2 = new Intent(AlarmClock.ACTION_SET_ALARM);
        if (GuvenliNiyetYardimcisi.baslat(context, intent2)) {
            return;
        }

        // 2. Yaygın üretici saat paketlerini dene
        for (String pkg : SAAT_PAKETLERI) {
            if (GuvenliNiyetYardimcisi.uygulamaBaslat(context, pkg)) {
                return;
            }
        }

        // 3. Bulunamazsa takvimi açmayı dene
        takvimUygulamasiniAc(context);
    }

    /**
     * Cihazdaki takvim uygulamasını başlatır.
     */
    public static void takvimUygulamasiniAc(final Context context) {
        if (context == null) return;
        paketKilitliMiKontrolEtVeCalistir(context, TAKVIM_PAKETLERI, new Runnable() {
            @Override
            public void run() {
                takvimUygulamasiniAcDahili(context);
            }
        });
    }

    private static void takvimUygulamasiniAcDahili(Context context) {

        try {
            long baslangic = System.currentTimeMillis();
            Uri.Builder builder = CalendarContract.CONTENT_URI.buildUpon();
            builder.appendPath("time");
            ContentUris.appendId(builder, baslangic);
            Intent intent = new Intent(Intent.ACTION_VIEW).setData(builder.build());
            if (GuvenliNiyetYardimcisi.baslat(context, intent)) {
                return;
            }
        } catch (Throwable t) {
            LauncherLog.d("SistemAraclari", "Standart takvim intent basarisiz: " + t.getMessage());
        }

        for (String pkg : TAKVIM_PAKETLERI) {
            if (GuvenliNiyetYardimcisi.uygulamaBaslat(context, pkg)) {
                return;
            }
        }

        ArayuzTemelYardimcisi.toast(context, context.getString(R.string.sistem_takvim_saat_yok));
    }

    private static void paketKilitliMiKontrolEtVeCalistir(Context context, String[] adayPaketler, Runnable gorev) {
        if (context instanceof Activity && adayPaketler != null) {
            for (String pkg : adayPaketler) {
                if (UygulamaKilidiYoneticisi.kilitliMi(context, pkg)) {
                    PinOnayIsteyici isteyici = pinOnayIsteyici;
                    if (isteyici != null) {
                        isteyici.iste((Activity) context, gorev);
                    }
                    return;
                }
            }
        }
        gorev.run();
    }

    /**
     * Cihazdaki hesap makinesi uygulamasını başlatır.
     */
    public static void hesapMakinesiAc(Context context) {
        if (context == null) return;

        List<Intent> niyetler = new ArrayList<Intent>();
        niyetler.add(new Intent().setClassName("com.google.android.calculator", "com.android.calculator2.Calculator"));
        niyetler.add(new Intent().setClassName("com.android.calculator2", "com.android.calculator2.Calculator"));
        niyetler.add(new Intent().setClassName("com.miui.calculator", "com.miui.calculator.cal.CalculatorActivity"));
        niyetler.add(new Intent().setClassName("com.sec.android.app.popupcalculator", "com.sec.android.app.popupcalculator.Calculator"));

        for (Intent n : niyetler) {
            if (GuvenliNiyetYardimcisi.baslat(context, n)) {
                return;
            }
        }

        GuvenliNiyetYardimcisi.baslat(
                context,
                new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALCULATOR),
                R.string.sistem_hesap_makinesi_yok);
    }

    /**
     * Cihazın sesli arama motorunu başlatır.
     */
    public static void sesliAramaBaslat(Context context) {
        if (context == null) return;

        Intent intent = new Intent(RecognizerIntent.ACTION_WEB_SEARCH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        if (GuvenliNiyetYardimcisi.baslat(context, intent)) {
            return;
        }
        GuvenliNiyetYardimcisi.baslat(context, new Intent(Intent.ACTION_VOICE_COMMAND), R.string.sistem_sesli_arama_yok);
    }

    /**
     * İlgili paketin Android sistem 'Uygulama Bilgisi' (App Info) ayarlarını açar.
     */
    public static void uygulamaBilgisiAc(Context context, String paketAdi) {
        if (context == null || paketAdi == null) return;

        Intent niyet = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        niyet.setData(Uri.parse("package:" + paketAdi));
        GuvenliNiyetYardimcisi.baslat(
                context,
                niyet,
                context.getString(R.string.sistem_uygulama_bilgisi_hata, paketAdi));
    }

    /**
     * İlgili paketi cihazdan kaldırma (Uninstall) iletişim penceresini başlatır.
     */
    public static void uygulamayiSil(Context context, String paketAdi) {
        if (context == null || paketAdi == null) return;
        String safPaket = paketAdi.contains("/") ? paketAdi.split("/", 2)[0] : paketAdi;
        if (safPaket.trim().isEmpty()) return;

        try {
            android.content.pm.ApplicationInfo ai = context.getPackageManager().getApplicationInfo(safPaket, 0);
            boolean sistemUygulamasi = (ai.flags & android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0;
            boolean guncellenmisSistem = (ai.flags & android.content.pm.ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0;
            if (sistemUygulamasi && !guncellenmisSistem) {
                ArayuzTemelYardimcisi.toast(context, context.getString(R.string.sistem_uygulamasi_silinemez));
                uygulamaBilgisiAc(context, safPaket);
                return;
            }
        } catch (Exception e) {
            LauncherLog.d("SistemAraclari", "Paket bilgisi kontrol edilemedi: " + e.getMessage());
        }

        PackageManager pm = context.getPackageManager();
        Intent[] adaylar = new Intent[]{
            new Intent(Intent.ACTION_DELETE, Uri.parse("package:" + safPaket)),
            new Intent(Intent.ACTION_UNINSTALL_PACKAGE, Uri.parse("package:" + safPaket))
        };
        for (Intent niyet : adaylar) {
            try {
                if (pm == null || niyet.resolveActivity(pm) != null) {
                    if (GuvenliNiyetYardimcisi.baslat(context, niyet)) {
                        return;
                    }
                }
            } catch (Exception e) {
                LauncherLog.d("SistemAraclari", "Kaldirma niyeti basarisiz (" + niyet.getAction() + "): " + e.getMessage());
            }
        }

        ArayuzTemelYardimcisi.toast(context, context.getString(R.string.sistem_kaldirma_acilamadi));
        uygulamaBilgisiAc(context, safPaket);
    }

    /**
     * Sistem duvar kağıdı seçicisini açar.
     */
    public static void duvarKagidiSeciciAc(Activity activity) {
        if (activity == null) return;

        Intent niyet = new Intent(Intent.ACTION_SET_WALLPAPER);
        GuvenliNiyetYardimcisi.baslat(
                activity,
                Intent.createChooser(niyet, activity.getString(R.string.duvar_kagidi_sec)),
                R.string.sistem_duvar_kagidi_yok);
    }

    // =========================================================================
    // VARSAYILAN BAŞLATICI (HOME ROLE) VE SİSTEM AYARLARI NİYETLERİ (SSOT)
    // =========================================================================

    public static final int REQUEST_VARSAYILAN_BASLATICI = 8001;

    public static boolean varsayilanBaslaticiMi(Context context) {
        if (context == null) return false;
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                android.app.role.RoleManager roleManager = (android.app.role.RoleManager) context.getSystemService(Context.ROLE_SERVICE);
                if (roleManager != null && roleManager.isRoleAvailable(android.app.role.RoleManager.ROLE_HOME)) {
                    return roleManager.isRoleHeld(android.app.role.RoleManager.ROLE_HOME);
                }
            }
            Intent niyet = new Intent(Intent.ACTION_MAIN);
            niyet.addCategory(Intent.CATEGORY_HOME);
            ResolveInfo info = context.getPackageManager().resolveActivity(niyet, PackageManager.MATCH_DEFAULT_ONLY);
            if (info != null && info.activityInfo != null) {
                return context.getPackageName().equals(info.activityInfo.packageName);
            }
        } catch (Throwable t) {
            LauncherLog.d("SistemAraclari", "varsayilanBaslaticiMi tespiti basarisiz: " + t.getMessage());
        }
        return false;
    }

    public static void varsayilanBaslaticiAyarla(Activity activity) {
        if (activity == null || activity.isFinishing()) return;

        // 1. Android 10+ (API 29+) RoleManager standart yöntemi
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                android.app.role.RoleManager roleManager = (android.app.role.RoleManager) activity.getSystemService(Context.ROLE_SERVICE);
                if (roleManager != null && roleManager.isRoleAvailable(android.app.role.RoleManager.ROLE_HOME)) {
                    if (!roleManager.isRoleHeld(android.app.role.RoleManager.ROLE_HOME)) {
                        Intent roleIntent = roleManager.createRequestRoleIntent(android.app.role.RoleManager.ROLE_HOME);
                        activity.startActivityForResult(roleIntent, REQUEST_VARSAYILAN_BASLATICI);
                        return;
                    } else {
                        ArayuzTemelYardimcisi.toast(activity, activity.getString(R.string.sistem_zaten_varsayilan, activity.getString(R.string.uygulama_adi)));
                        return;
                    }
                }
            } catch (Throwable t) {
                LauncherLog.d("SistemAraclari", "RoleManager baslatilamadi: " + t.getMessage());
            }
        }

        // 2. Xiaomi / Redmi / POCO (MIUI / HyperOS) Özel Yönlendirmeleri
        String manufacturer = Build.MANUFACTURER;
        if (manufacturer != null && (manufacturer.equalsIgnoreCase("xiaomi") ||
                                     manufacturer.equalsIgnoreCase("redmi") ||
                                     manufacturer.equalsIgnoreCase("poco"))) {
            Intent miuiIntent = new Intent("miui.intent.action.PREFERRED_APP_SETTINGS");
            miuiIntent.addCategory(Intent.CATEGORY_DEFAULT);
            if (GuvenliNiyetYardimcisi.baslat(activity, miuiIntent)) {
                ArayuzTemelYardimcisi.toastUzun(activity, activity.getString(R.string.sistem_miui_baslatici_sec, activity.getString(R.string.uygulama_adi)));
                return;
            }

            Intent miuiIntent2 = new Intent();
            miuiIntent2.setComponent(new ComponentName("com.miui.securitycenter", "com.miui.appmanager.ApplicationsDetailsActivity"));
            if (GuvenliNiyetYardimcisi.baslat(activity, miuiIntent2)) {
                ArayuzTemelYardimcisi.toastUzun(activity, activity.getString(R.string.sistem_miui_varsayilan_sec, activity.getString(R.string.uygulama_adi)));
                return;
            }
        }

        // 3. Android Standart Ayarlar > Ana Ekran Ayarları
        if (GuvenliNiyetYardimcisi.baslat(activity, new Intent(Settings.ACTION_HOME_SETTINGS))) {
            return;
        }

        // 4. Android Standart Ayarlar > Varsayılan Uygulamalar
        if (GuvenliNiyetYardimcisi.baslat(activity, new Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))) {
            return;
        }

        // 5. Sistem Başlatıcı Seçici Diyaloğu
        Intent homeChooser = new Intent(Intent.ACTION_MAIN);
        homeChooser.addCategory(Intent.CATEGORY_HOME);
        homeChooser.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (GuvenliNiyetYardimcisi.baslat(activity,
                Intent.createChooser(homeChooser, activity.getString(R.string.sistem_varsayilan_baslatici_sec)))) {
            return;
        }

        // 6. Uygulama Detayları Sayfası
        Intent detailsIntent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        detailsIntent.setData(Uri.fromParts("package", activity.getPackageName(), null));
        if (GuvenliNiyetYardimcisi.baslat(activity, detailsIntent)) {
            ArayuzTemelYardimcisi.toastUzun(activity, activity.getString(R.string.sistem_detaydan_varsayilan_sec, activity.getString(R.string.uygulama_adi)));
            return;
        }

        // 7. Genel Sistem Ayarları Son Çare
        if (GuvenliNiyetYardimcisi.baslat(activity, new Intent(Settings.ACTION_SETTINGS))) {
            ArayuzTemelYardimcisi.toastUzun(activity, activity.getString(R.string.sistem_ayarlardan_varsayilan_sec, activity.getString(R.string.uygulama_adi)));
        } else {
            LauncherLog.w("SistemAraclari", "Genel ayarlar dahi acilamadi");
        }
    }

    private static void ayarEkraniAc(Activity activity, String action, String hataEtiketi, boolean genelAyarYedegi) {
        if (activity == null) return;
        Intent intent = new Intent(action);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (GuvenliNiyetYardimcisi.baslat(activity, intent)) {
            return;
        }
        if (genelAyarYedegi && GuvenliNiyetYardimcisi.baslat(activity, new Intent(Settings.ACTION_SETTINGS))) {
            return;
        }
        LauncherLog.d("SistemAraclari", hataEtiketi);
    }

    public static void pilAyarlariniAc(Activity activity) {
        ayarEkraniAc(activity, Intent.ACTION_POWER_USAGE_SUMMARY, "Ayarlar acilamadi", true);
    }

    public static void parlaklikAyarlariniAc(Activity activity) {
        ayarEkraniAc(activity, Settings.ACTION_DISPLAY_SETTINGS, "Ekran ayarlari acilamadi", true);
    }

    public static void ucakModuAyarlariniAc(Activity activity) {
        ayarEkraniAc(activity, Settings.ACTION_AIRPLANE_MODE_SETTINGS, "Ucak modu ayarlari acilamadi", true);
    }

    public static void bluetoothAyarlariniAc(Activity activity) {
        ayarEkraniAc(activity, Settings.ACTION_BLUETOOTH_SETTINGS, "Bluetooth ayarlari acilamadi", false);
    }

    public static boolean pilKisitlamasiSinirsizMi(Context context) {
        if (context == null || Build.VERSION.SDK_INT < 23) return true;
        try {
            PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
            return pm != null && pm.isIgnoringBatteryOptimizations(context.getPackageName());
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean sistemAyarYazmaIzniVarMi(Context context) {
        if (context == null) return false;
        if (Build.VERSION.SDK_INT < 23) return true;
        try {
            return Settings.System.canWrite(context);
        } catch (Throwable t) {
            return false;
        }
    }

    public static void otomatikBaslatmaAyariniAc(Activity activity) {
        if (activity == null) return;
        Intent[] adaylar = new Intent[]{
            new Intent().setComponent(new ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")),
            new Intent("miui.intent.action.OP_AUTO_START"),
            new Intent().setComponent(new ComponentName("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity")),
            new Intent().setComponent(new ComponentName("com.oplus.safecenter", "com.oplus.safecenter.permission.startup.StartupAppListActivity")),
            new Intent().setComponent(new ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity")),
            new Intent().setComponent(new ComponentName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.AddWhiteListActivity")),
            new Intent().setComponent(new ComponentName("com.oneplus.security", "com.oneplus.security.chainlaunch.view.ChainLaunchAppListActivity")),
            new Intent().setComponent(new ComponentName("com.samsung.android.lool", "com.samsung.android.sm.ui.battery.BatteryActivity"))
        };
        for (Intent intent : adaylar) {
            if (GuvenliNiyetYardimcisi.baslat(activity, intent)) {
                return;
            }
        }
        uygulamaBilgisiAc(activity, activity.getPackageName());
        ArayuzTemelYardimcisi.toastUzun(activity, activity.getString(R.string.pil_otomatik_baslatma_ipucu));
    }

    private static String contextGetStringFallback(Activity activity, int resId) {
        return activity.getString(resId);
    }
}
