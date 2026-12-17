package com.vezir.launcher.sistem;

import com.vezir.launcher.AnaEkranActivity;
import com.vezir.launcher.yardimci.ArayuzTemelYardimcisi;
import com.vezir.launcher.depo.AyarBankasi;
import com.vezir.launcher.AyarlarActivity;
import com.vezir.launcher.R;
import com.vezir.launcher.yardimci.GuvenliNiyetYardimcisi;




import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.widget.Toast;

import java.lang.reflect.Method;

/**
 * Tam Ekran - Kişiselleştirilebilir Ekran Hareketleri (Gestures)
 * Nova Launcher benzeri her harekete özel eylem atama motoru.
 */
public class HareketYoneticisi {

    public static final String PREF_HAREKET_ASAGI = "hareket_asagi";
    public static final String PREF_HAREKET_YUKARI = "hareket_yukari";
    public static final String PREF_HAREKET_CIFT_TIK = "hareket_cift_tik";
    public static final String PREF_HAREKET_IKI_ASAGI = "hareket_iki_asagi";
    public static final String PREF_HAREKET_IKI_YUKARI = "hareket_iki_yukari";
    public static final String PREF_HAREKET_ANA_EKRAN = "hareket_ana_ekran";
    public static final String PREF_HAREKET_GERI_TUSU = "hareket_geri_tusu";

    public static final int EYLEM_YOK = 0;
    public static final int EYLEM_BILDIRIMLER = 1;
    public static final int EYLEM_HIZLI_AYARLAR = 2;
    public static final int EYLEM_CEKMECE = 3;
    public static final int EYLEM_KILITLE = 4;
    public static final int EYLEM_ARAMA = 5;
    public static final int EYLEM_AYARLAR = 6;
    public static final int EYLEM_FENER = 7;
    public static final int EYLEM_SES_MODU = 8;
    public static final int EYLEM_SESLI_ARAMA = 9;

    public static final String[] EYLEM_METINLERI = new String[]{
        "Hiçbir Şey Yapma",
        "Bildirim Panelini Aç",
        "Hızlı Ayarlar Panelini Aç",
        "Tüm Uygulamalar Menüsünü Aç",
        "Ekranı Kilitle",
        "Hızlı Uygulama Arama",
        "Başlatıcı Ayarları",
        "🔦 Feneri Aç / Kapat",
        "🔊 Ses Modunu Değiştir (Sessiz/Titreşim/Normal)",
        "🎙️ Sesli Arama Başlat"
    };

    public static String[] getEylemMetinleri(Context context) {
        return ArayuzTemelYardimcisi.kaynakDizisi(context, EYLEM_METINLERI,
                R.string.secenek_hareket_yok,
                R.string.secenek_hareket_bildirim,
                R.string.secenek_hareket_hizli_ayar,
                R.string.secenek_hareket_cekmece,
                R.string.secenek_hareket_kilitle,
                R.string.secenek_hareket_arama,
                R.string.secenek_hareket_ayarlar,
                R.string.secenek_hareket_fener,
                R.string.secenek_hareket_ses,
                R.string.secenek_hareket_sesli);
    }

    public static int eylemiAl(Context context, String hareketAnahtari, int varsayilanEylem) {
        SharedPreferences pref = AyarBankasi.getAyarlar(context);
        return pref.getInt(hareketAnahtari, varsayilanEylem);
    }

    public static void eylemiKaydet(Context context, String hareketAnahtari, int eylem) {
        SharedPreferences pref = AyarBankasi.getAyarlar(context);
        AyarBankasi.editorKaydet(pref.edit().putInt(hareketAnahtari, eylem));
    }

    /**
     * Seçilen eylemi çalıştırır.
     */
    public static void eylemiCalistir(AnaEkranActivity activity, int eylem) {
        if (activity == null || activity.isFinishing()) return;

        switch (eylem) {
            case EYLEM_BILDIRIMLER:
                bildirimPaneliniAc(activity);
                break;
            case EYLEM_HIZLI_AYARLAR:
                hizliAyarlariAc(activity);
                break;
            case EYLEM_CEKMECE:
                activity.cekmeceyiAc();
                break;
            case EYLEM_KILITLE:
                EkranKilitleyici.kilitle(activity);
                break;
            case EYLEM_ARAMA:
                activity.cekmeceyiAc();
                break;
            case EYLEM_AYARLAR:
                GuvenliNiyetYardimcisi.aktiviteAc(activity, AyarlarActivity.class);
                break;
            case EYLEM_FENER:
                FenerYoneticisi.toggle(activity);
                break;
            case EYLEM_SES_MODU:
                SesModuYoneticisi.sonrakiModaGec(activity);
                break;
            case EYLEM_SESLI_ARAMA:
                activity.sesliAramaBaslat();
                break;
            case EYLEM_YOK:
            default:
                break;
        }
    }

    private static void bildirimPaneliniAc(Context context) {
        try {
            Object service = context.getSystemService("statusbar");
            Class<?> statusbarManager = Class.forName("android.app.StatusBarManager");
            Method expand;
            if (Build.VERSION.SDK_INT >= 17) {
                expand = statusbarManager.getMethod("expandNotificationsPanel");
            } else {
                expand = statusbarManager.getMethod("expand");
            }
            expand.invoke(service);
        } catch (Throwable t) {
            ArayuzTemelYardimcisi.toast(context, context.getString(R.string.hareket_bildirim_acilamadi));
        }
    }

    private static void hizliAyarlariAc(Context context) {
        try {
            Object service = context.getSystemService("statusbar");
            Class<?> statusbarManager = Class.forName("android.app.StatusBarManager");
            Method expand = statusbarManager.getMethod("expandSettingsPanel");
            expand.invoke(service);
        } catch (Throwable t) {
            // Eski cihazlarda bildirim paneline düş
            bildirimPaneliniAc(context);
        }
    }
}

