package com.vezir.launcher.arayuz;

import com.vezir.launcher.AgModuWidgetAyarActivity;
import com.vezir.launcher.AkisSatiriLayout;
import com.vezir.launcher.yardimci.ArayuzTemelYardimcisi;
import com.vezir.launcher.sistem.BildirimYoneticisi;
import com.vezir.launcher.sistem.CiftSimAgYardimcisi;
import com.vezir.launcher.CihazYoneticiAlicisi;
import com.vezir.launcher.sistem.EkranKilitleyici;
import com.vezir.launcher.depo.KullanimSayaci;
import com.vezir.launcher.yardimci.LauncherLog;
import com.vezir.launcher.R;
import com.vezir.launcher.sistem.SistemAraclariYardimcisi;
import com.vezir.launcher.yardimci.UyumYardimcisi;



import android.app.Activity;
import android.app.AlertDialog;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;


/**
 * Vezir Launcher — Uygulama Sağlığı ve İzinler Tanı Paneli.
 * Başlatıcının temel ve isteğe bağlı izinlerini tek ekranda denetler;
 * her iznin neden gerekli olduğunu ve ne veri toplamadığını açıkça gösterir.
 */
public final class UygulamaSagligiDiyalogu {

    private UygulamaSagligiDiyalogu() {}

    public static int temelSaglikPuani(boolean varsayilan, boolean kilitYetkisi, boolean pilSinirsiz) {
        int puan = 0;
        if (varsayilan) puan++;
        if (kilitYetkisi) puan++;
        if (pilSinirsiz) puan++;
        return puan;
    }

    public static int getTemelSaglikPuani(Context context) {
        if (context == null) return 0;
        return temelSaglikPuani(
                SistemAraclariYardimcisi.varsayilanBaslaticiMi(context),
                EkranKilitleyici.kilitYetkisiVarMi(context),
                SistemAraclariYardimcisi.pilKisitlamasiSinirsizMi(context));
    }

    public static void goster(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;

        int pad16 = ArayuzTemelYardimcisi.dpToPx(activity, 16);
        int pad12 = ArayuzTemelYardimcisi.dpToPx(activity, 12);
        int pad8 = ArayuzTemelYardimcisi.dpToPx(activity, 8);

        LinearLayout kok = new LinearLayout(activity);
        kok.setOrientation(LinearLayout.VERTICAL);
        kok.setBackgroundColor(UyumYardimcisi.renkAl(activity, R.color.renk_panel));
        kok.setPadding(pad16, pad16, pad16, pad16);

        TextView tvBaslik = new TextView(activity);
        tvBaslik.setText(R.string.saglik_baslik);
        tvBaslik.setTextSize(17);
        tvBaslik.setTypeface(null, Typeface.BOLD);
        tvBaslik.setTextColor(UyumYardimcisi.renkAl(activity, R.color.renk_yazi_ana));
        kok.addView(tvBaslik);

        boolean varsayilan = SistemAraclariYardimcisi.varsayilanBaslaticiMi(activity);
        boolean erisilebilirlik = EkranKilitleyici.erisilebilirlikAktifMi(activity);
        boolean cihazYon = EkranKilitleyici.cihazYoneticisiAktifMi(activity);
        boolean pilSinirsiz = SistemAraclariYardimcisi.pilKisitlamasiSinirsizMi(activity);
        boolean bildirim = Build.VERSION.SDK_INT >= 18 && BildirimYoneticisi.izinVerildiMi(activity);
        boolean kullanim = Build.VERSION.SDK_INT >= 21 && KullanimSayaci.ekranSuresiIzniVarMi(activity);
        boolean simIzin = CiftSimAgYardimcisi.telefonDurumuIzniVarMi(activity);
        boolean sistemYazma = SistemAraclariYardimcisi.sistemAyarYazmaIzniVarMi(activity);

        int puan = temelSaglikPuani(varsayilan, erisilebilirlik || cihazYon, pilSinirsiz);

        TextView tvOzet = new TextView(activity);
        tvOzet.setText(activity.getString(R.string.saglik_ozet_bicim, puan, 3));
        tvOzet.setTextSize(12);
        tvOzet.setTextColor(UyumYardimcisi.renkAl(activity,
                puan == 3 ? R.color.renk_basari_yesil : R.color.renk_vurgu));
        tvOzet.setPadding(0, pad8 / 2, 0, pad8);
        kok.addView(tvOzet);

        ScrollView scroll = new ScrollView(activity);
        int ekranYuk = activity.getResources().getDisplayMetrics().heightPixels;
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (int) (ekranYuk * 0.56f));
        scrollLp.bottomMargin = pad12;
        scroll.setLayoutParams(scrollLp);

        LinearLayout liste = new LinearLayout(activity);
        liste.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(liste, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        kok.addView(scroll);

        final AlertDialog diyalog = AyarDiyalogYardimcisi.koyuPencereOlustur(activity, kok);
        String appAd = activity.getString(R.string.uygulama_adi);

        // 1. Varsayılan Başlatıcı
        kartEkle(activity, liste, diyalog,
                activity.getString(R.string.saglik_varsayilan_baslik),
                varsayilan, true,
                activity.getString(R.string.saglik_varsayilan_aciklama, appAd),
                activity.getString(varsayilan ? R.string.saglik_durum_etkin : R.string.saglik_btn_ayarla),
                new Runnable() {
                    @Override public void run() { SistemAraclariYardimcisi.varsayilanBaslaticiAyarla(activity); }
                });

        // 2. Erişilebilirlik Servisi (Android 9+)
        boolean erisilebilirlikUyumlu = Build.VERSION.SDK_INT >= 28;
        kartEkle(activity, liste, diyalog,
                activity.getString(R.string.saglik_erisilebilirlik_baslik),
                erisilebilirlik, false,
                activity.getString(erisilebilirlikUyumlu
                        ? R.string.saglik_erisilebilirlik_aciklama
                        : R.string.saglik_erisilebilirlik_eski_surum),
                erisilebilirlikUyumlu
                        ? activity.getString(erisilebilirlik ? R.string.saglik_durum_etkin : R.string.saglik_btn_ac_onayla)
                        : null,
                erisilebilirlikUyumlu ? new Runnable() {
                    @Override public void run() { EkranKilitleyici.erisilebilirlikOnayDiyaloguGoster(activity); }
                } : null);

        // 3. Cihaz Yöneticisi (Yedek / API 8-27 kilit)
        kartEkle(activity, liste, diyalog,
                activity.getString(R.string.saglik_dpm_baslik),
                cihazYon, false,
                activity.getString(R.string.saglik_dpm_aciklama),
                activity.getString(cihazYon ? R.string.saglik_durum_etkin : R.string.saglik_btn_etkinlestir),
                new Runnable() {
                    @Override
                    public void run() {
                        try {
                            ComponentName bilesen = new ComponentName(activity, CihazYoneticiAlicisi.class);
                            Intent niyet = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
                            niyet.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, bilesen);
                            niyet.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                                    activity.getString(R.string.kilit_dpm_aciklama, activity.getString(R.string.uygulama_adi)));
                            activity.startActivity(niyet);
                        } catch (Throwable t) {
                            ArayuzTemelYardimcisi.toast(activity, activity.getString(R.string.kilit_dpm_acilamadi));
                        }
                    }
                });

        // 4. Pil Kısıtlaması (Android 6+)
        kartEkle(activity, liste, diyalog,
                activity.getString(R.string.saglik_pil_baslik),
                pilSinirsiz, true,
                activity.getString(R.string.saglik_pil_aciklama),
                activity.getString(pilSinirsiz ? R.string.saglik_btn_detay : R.string.saglik_btn_duzelt),
                new Runnable() {
                    @Override public void run() { SistemAraclariYardimcisi.pilKisitlamaRehberiGoster(activity); }
                });

        // 5. Otomatik Başlatma (OEM arka plan koruması)
        bilgiKartiEkle(activity, liste, diyalog,
                activity.getString(R.string.saglik_oto_baslat_baslik),
                activity.getString(R.string.saglik_durum_manuel),
                activity.getString(R.string.saglik_oto_baslat_aciklama),
                activity.getString(R.string.saglik_btn_kontrol_et),
                new Runnable() {
                    @Override public void run() { SistemAraclariYardimcisi.otomatikBaslatmaAyariniAc(activity); }
                });

        // 6. Bildirim Rozetleri (Android 4.3+)
        boolean bildirimUyumlu = Build.VERSION.SDK_INT >= 18;
        kartEkle(activity, liste, diyalog,
                activity.getString(R.string.saglik_bildirim_baslik),
                bildirim, false,
                activity.getString(R.string.saglik_bildirim_aciklama),
                bildirimUyumlu
                        ? activity.getString(bildirim ? R.string.saglik_durum_etkin : R.string.saglik_btn_ayarla)
                        : null,
                bildirimUyumlu ? new Runnable() {
                    @Override public void run() { BildirimYoneticisi.izinEkraniAc(activity); }
                } : null);

        // 7. Kullanım İstatistikleri (Android 5.0+)
        boolean kullanimUyumlu = Build.VERSION.SDK_INT >= 21;
        kartEkle(activity, liste, diyalog,
                activity.getString(R.string.saglik_kullanim_baslik),
                kullanim, false,
                activity.getString(R.string.saglik_kullanim_aciklama),
                kullanimUyumlu
                        ? activity.getString(kullanim ? R.string.saglik_durum_etkin : R.string.saglik_btn_ayarla)
                        : null,
                kullanimUyumlu ? new Runnable() {
                    @Override
                    public void run() {
                        try {
                            activity.startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS));
                        } catch (Throwable t) {
                            ArayuzTemelYardimcisi.toast(activity, activity.getString(R.string.rapor_izin_acilamadi));
                        }
                    }
                } : null);

        // 8. Mobil Ağ / Çift SIM (READ_PHONE_STATE)
        kartEkle(activity, liste, diyalog,
                activity.getString(R.string.saglik_sim_baslik),
                simIzin, false,
                activity.getString(R.string.saglik_sim_aciklama),
                activity.getString(simIzin ? R.string.saglik_durum_etkin : R.string.saglik_btn_ayarla),
                new Runnable() {
                    @Override
                    public void run() {
                        try {
                            activity.startActivity(new Intent(activity, AgModuWidgetAyarActivity.class));
                        } catch (Throwable t) {
                            LauncherLog.d("UygulamaSagligi", "Ag widget ayari acilamadi: " + t.getMessage());
                        }
                    }
                });

        // 9. Sistem Ayarları Yazma (WRITE_SETTINGS)
        kartEkle(activity, liste, diyalog,
                activity.getString(R.string.saglik_yazma_baslik),
                sistemYazma, false,
                activity.getString(R.string.saglik_yazma_aciklama),
                Build.VERSION.SDK_INT >= 23
                        ? activity.getString(sistemYazma ? R.string.saglik_durum_etkin : R.string.saglik_btn_ayarla)
                        : null,
                Build.VERSION.SDK_INT >= 23 ? new Runnable() {
                    @Override
                    public void run() {
                        try {
                            Intent niyet = new Intent("android.settings.action.MANAGE_WRITE_SETTINGS");
                            niyet.setData(Uri.parse("package:" + activity.getPackageName()));
                            activity.startActivity(niyet);
                        } catch (Throwable t) {
                            SistemAraclariYardimcisi.uygulamaBilgisiAc(activity, activity.getPackageName());
                        }
                    }
                } : null);

        AkisSatiriLayout altBar = new AkisSatiriLayout(activity);
        Button btnBilgi = ArayuzYardimcisi.dugmeOlustur(
                activity, activity.getString(R.string.saglik_btn_uygulama_bilgisi), R.color.renk_vurgu, false);
        btnBilgi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                diyalog.dismiss();
                SistemAraclariYardimcisi.uygulamaBilgisiAc(activity, activity.getPackageName());
            }
        });
        altBar.addView(btnBilgi);

        Button btnKapat = ArayuzYardimcisi.dugmeOlustur(
                activity, activity.getString(R.string.kapat), R.color.renk_yazi_ikincil, false);
        btnKapat.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { diyalog.dismiss(); }
        });
        altBar.addView(btnKapat);

        kok.addView(altBar);
        diyalog.show();
    }

    private static void kartEkle(
            Activity activity,
            LinearLayout liste,
            AlertDialog diyalog,
            String baslik,
            boolean aktif,
            boolean zorunluSayilir,
            String aciklama,
            String butonMetin,
            Runnable eylem) {
        String durumRozet = aktif
                ? activity.getString(R.string.saglik_rozet_aktif)
                : activity.getString(zorunluSayilir ? R.string.saglik_rozet_oneri : R.string.saglik_rozet_istege_bagli);
        int rozetRenk = aktif
                ? R.color.renk_basari_yesil
                : (zorunluSayilir ? R.color.renk_uyari_turuncu : R.color.renk_yazi_ikincil);
        kartOlustur(activity, liste, diyalog, baslik, durumRozet, rozetRenk, aciklama, butonMetin, eylem);
    }

    private static void bilgiKartiEkle(
            Activity activity,
            LinearLayout liste,
            AlertDialog diyalog,
            String baslik,
            String durumRozet,
            String aciklama,
            String butonMetin,
            Runnable eylem) {
        kartOlustur(activity, liste, diyalog, baslik, durumRozet, R.color.renk_bilgi_mavi, aciklama, butonMetin, eylem);
    }

    private static void kartOlustur(
            Activity activity,
            LinearLayout liste,
            final AlertDialog diyalog,
            String baslik,
            String durumRozet,
            int rozetRenkId,
            String aciklama,
            String butonMetin,
            final Runnable eylem) {
        int pad10 = ArayuzTemelYardimcisi.dpToPx(activity, 10);
        int pad4 = ArayuzTemelYardimcisi.dpToPx(activity, 4);

        LinearLayout kart = new LinearLayout(activity);
        kart.setOrientation(LinearLayout.VERTICAL);
        kart.setBackgroundResource(R.drawable.kart_arkaplan);
        kart.setPadding(pad10, pad10, pad10, pad10);
        LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        klp.bottomMargin = ArayuzTemelYardimcisi.dpToPx(activity, 8);
        kart.setLayoutParams(klp);

        LinearLayout ust = new LinearLayout(activity);
        ust.setOrientation(LinearLayout.HORIZONTAL);
        TextView tvBaslik = new TextView(activity);
        tvBaslik.setText(baslik);
        tvBaslik.setTextSize(14);
        tvBaslik.setTypeface(null, Typeface.BOLD);
        tvBaslik.setTextColor(UyumYardimcisi.renkAl(activity, R.color.renk_yazi_ana));
        tvBaslik.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        ust.addView(tvBaslik);

        TextView tvDurum = new TextView(activity);
        tvDurum.setText(durumRozet);
        tvDurum.setTextSize(11);
        tvDurum.setTypeface(null, Typeface.BOLD);
        tvDurum.setTextColor(UyumYardimcisi.renkAl(activity, rozetRenkId));
        tvDurum.setPadding(pad4, 0, 0, 0);
        ust.addView(tvDurum);
        kart.addView(ust);

        TextView tvAciklama = new TextView(activity);
        tvAciklama.setText(aciklama);
        tvAciklama.setTextSize(12);
        tvAciklama.setTextColor(UyumYardimcisi.renkAl(activity, R.color.renk_yazi_ikincil));
        tvAciklama.setPadding(0, pad4, 0, butonMetin != null ? pad4 : 0);
        kart.addView(tvAciklama);

        if (butonMetin != null && eylem != null) {
            Button btn = ArayuzYardimcisi.dugmeOlustur(activity, butonMetin, R.color.renk_vurgu, false);
            btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    diyalog.dismiss();
                    eylem.run();
                }
            });
            kart.addView(btn);
        }

        liste.addView(kart);
    }
}
