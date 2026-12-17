package com.vezir.launcher.arayuz;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;

import com.vezir.launcher.CihazYoneticiAlicisi;
import com.vezir.launcher.R;
import com.vezir.launcher.sistem.EkranKilitleyici;
import com.vezir.launcher.sistem.SistemAraclariYardimcisi;
import com.vezir.launcher.yardimci.ArayuzTemelYardimcisi;
import com.vezir.launcher.yardimci.GuvenliNiyetYardimcisi;

import java.util.Locale;

/**
 * Vezir Launcher - Ekran Kilitleme, Erişilebilirlik Açık Bilgilendirme (Prominent Disclosure)
 * ve Pil Kısıtlama Rehberi Diyalogları (arayuz/ katmanı).
 * sistem/ -> arayuz/ ters bağımlılığını önlemek için tüm diyalog sunumu burada tutulur.
 */
public final class EkranKilitleyiciDiyalogu {

    private EkranKilitleyiciDiyalogu() {}

    static {
        kopruyiKaydet();
    }

    public static void kopruyiKaydet() {
        EkranKilitleyici.setIzinDiyalogGosterici(new EkranKilitleyici.IzinDiyalogGosterici() {
            @Override
            public void goster(Activity activity) {
                izinDiyaloguGoster(activity);
            }
        });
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
                        Intent niyet = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
                        if (GuvenliNiyetYardimcisi.baslat(activity, niyet, R.string.kilit_erisilebilirlik_acilamadi)) {
                            ArayuzTemelYardimcisi.toastUzun(activity, activity.getString(
                                    R.string.kilit_erisilebilirlik_ipucu, activity.getString(R.string.uygulama_adi)));
                        }
                    }
                }
        );
    }

    /**
     * Kullanıcıya çift tıklamayla ekran kilitleme iznini açması için seçenekler sunar.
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
                            ComponentName bilesen = new ComponentName(activity, CihazYoneticiAlicisi.class);
                            Intent niyet = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
                            niyet.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, bilesen);
                            niyet.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                                    activity.getString(R.string.kilit_dpm_aciklama, activity.getString(R.string.uygulama_adi)));
                            GuvenliNiyetYardimcisi.baslat(activity, niyet, R.string.kilit_dpm_acilamadi);
                        } else if (which == 2) {
                            pilKisitlamaRehberiGoster(activity);
                        }
                    }
                }
        );
    }

    public static void pilKisitlamaRehberiGoster(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        boolean sinirsiz = SistemAraclariYardimcisi.pilKisitlamasiSinirsizMi(activity);
        String marka = Build.MANUFACTURER != null ? Build.MANUFACTURER.toLowerCase(Locale.US) : "";
        final boolean ozelUretici = marka.contains("xiaomi") || marka.contains("redmi") || marka.contains("poco")
                || marka.contains("oppo") || marka.contains("realme") || marka.contains("oneplus")
                || marka.contains("huawei") || marka.contains("honor");

        StringBuilder mesaj = new StringBuilder();
        mesaj.append(activity.getString(sinirsiz ? R.string.pil_durum_sinirsiz : R.string.pil_durum_kisitli));

        String appAd = activity.getString(R.string.uygulama_adi);
        if (marka.contains("xiaomi") || marka.contains("redmi") || marka.contains("poco")) {
            mesaj.append(activity.getString(R.string.pil_adim_xiaomi, appAd));
        } else if (marka.contains("samsung")) {
            mesaj.append(activity.getString(R.string.pil_adim_samsung, appAd));
        } else if (ozelUretici) {
            mesaj.append(activity.getString(R.string.pil_adim_uretici));
        } else {
            mesaj.append(activity.getString(R.string.pil_adim_standart, appAd));
        }

        Runnable pilAyariAc = new Runnable() {
            @Override
            public void run() {
                if (Build.VERSION.SDK_INT >= 23) {
                    Intent intent = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
                    if (GuvenliNiyetYardimcisi.baslat(activity, intent)) {
                        ArayuzTemelYardimcisi.toastUzun(activity,
                                activity.getString(R.string.pil_listeden_sec_ipucu, activity.getString(R.string.uygulama_adi)));
                        return;
                    }
                }
                SistemAraclariYardimcisi.uygulamaBilgisiAc(activity, activity.getPackageName());
            }
        };

        CharSequence ikincilMetin = ozelUretici
                ? activity.getString(R.string.otomatik_baslatma)
                : activity.getString(R.string.erisilebilirlik);
        Runnable ikincilGorev = ozelUretici
                ? new Runnable() {
                    @Override
                    public void run() {
                        SistemAraclariYardimcisi.otomatikBaslatmaAyariniAc(activity);
                    }
                }
                : new Runnable() {
                    @Override
                    public void run() {
                        erisilebilirlikOnayDiyaloguGoster(activity);
                    }
                };

        AyarDiyalogYardimcisi.bilgiVeyaEylemDiyalogu(
                activity,
                activity.getString(R.string.pil_rehber_baslik),
                mesaj.toString(),
                activity.getString(R.string.pil_ayarini_ac),
                pilAyariAc,
                ikincilMetin,
                ikincilGorev,
                activity.getString(R.string.iptal)
        );
    }
}
