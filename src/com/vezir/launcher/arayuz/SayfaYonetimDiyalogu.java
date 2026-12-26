package com.vezir.launcher.arayuz;

import com.vezir.launcher.AkisSatiriLayout;
import com.vezir.launcher.R;
import com.vezir.launcher.depo.AyarBankasi;
import com.vezir.launcher.depo.MasaustuModelDeposu;
import com.vezir.launcher.yardimci.UyumYardimcisi;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Vezir Launcher - Yarı-Dinamik Ana Ekran Sayfa Yöneticisi.
 * Sayfa ekleme, sıralama, varsayılan ana sayfa seçimi ve veri kayıpsız sayfa silme
 * işlemlerini koyu temalı tek pencerede sunar (API 8–36+).
 */
public final class SayfaYonetimDiyalogu {

    private SayfaYonetimDiyalogu() {}

    public static void goster(final Activity activity, final Runnable onDegisti) {
        if (activity == null || activity.isFinishing()) return;

        int pad16 = ArayuzYardimcisi.dpToPx(activity, 16);
        int pad10 = ArayuzYardimcisi.dpToPx(activity, 10);
        int pad8 = ArayuzYardimcisi.dpToPx(activity, 8);

        LinearLayout kok = new LinearLayout(activity);
        kok.setOrientation(LinearLayout.VERTICAL);
        kok.setBackgroundColor(UyumYardimcisi.renkAl(activity, R.color.renk_panel));
        kok.setPadding(pad16, pad16, pad16, pad16);

        TextView tvBaslik = new TextView(activity);
        tvBaslik.setText(R.string.sayfa_yonetim_baslik);
        tvBaslik.setTextSize(17);
        tvBaslik.setTypeface(null, Typeface.BOLD);
        tvBaslik.setTextColor(UyumYardimcisi.renkAl(activity, R.color.renk_yazi_ana));
        kok.addView(tvBaslik);

        final TextView tvAlt = new TextView(activity);
        tvAlt.setTextSize(12);
        tvAlt.setTextColor(UyumYardimcisi.renkAl(activity, R.color.renk_yazi_ikincil));
        tvAlt.setPadding(0, pad8 / 2, 0, pad10);
        kok.addView(tvAlt);

        ScrollView scroll = new ScrollView(activity);
        int ekranYuk = activity.getResources().getDisplayMetrics().heightPixels;
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (int) (ekranYuk * 0.48f));
        scrollLp.bottomMargin = pad10;
        scroll.setLayoutParams(scrollLp);

        final LinearLayout liste = new LinearLayout(activity);
        liste.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(liste, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        kok.addView(scroll);

        final AlertDialog[] diyalogRef = new AlertDialog[1];
        final AkisSatiriLayout altBar = new AkisSatiriLayout(activity);
        final Button btnEkle = ArayuzYardimcisi.dugmeOlustur(
                activity, activity.getString(R.string.sayfa_yonetim_ekle), R.color.renk_basari_yesil, false);
        btnEkle.setTypeface(null, Typeface.BOLD);
        final Button btnKapat = ArayuzYardimcisi.dugmeOlustur(
                activity, activity.getString(R.string.kapat), R.color.renk_yazi_ikincil, false);
        altBar.addView(btnEkle);
        altBar.addView(btnKapat);
        kok.addView(altBar);

        final Runnable[] listeyiYenileRef = new Runnable[1];
        listeyiYenileRef[0] = new Runnable() {
            @Override
            public void run() {
                liste.removeAllViews();
                MasaustuModelDeposu.ModelDurumu model = MasaustuModelDeposu.yukle(activity);
                final int toplam = Math.max(1, AyarBankasi.getSayfaSayisi(activity));
                final int varsayilan = Math.max(0, Math.min(toplam - 1, AyarBankasi.getVarsayilanSayfa(activity)));

                tvAlt.setText(activity.getString(
                        R.string.sayfa_yonetim_alt_bilgi, toplam, MasaustuModelDeposu.MAKS_SAYFA_SAYISI));

                boolean eklenebilir = toplam < MasaustuModelDeposu.MAKS_SAYFA_SAYISI;
                btnEkle.setEnabled(eklenebilir);
                btnEkle.setTextColor(UyumYardimcisi.renkAl(activity,
                        eklenebilir ? R.color.renk_basari_yesil : R.color.renk_yazi_pasif));

                int pad12 = ArayuzYardimcisi.dpToPx(activity, 12);
                int altBosluk = ArayuzYardimcisi.dpToPx(activity, 8);

                for (int i = 0; i < toplam; i++) {
                    final int indeks = i;
                    final int ogeSayisi = model.sayfaOgeleri(i).size();
                    boolean anaSayfaMi = (i == varsayilan);

                    LinearLayout kart = new LinearLayout(activity);
                    kart.setOrientation(LinearLayout.VERTICAL);
                    kart.setBackgroundResource(R.drawable.kart_arkaplan);
                    kart.setPadding(pad12, pad10, pad12, pad10);

                    LinearLayout baslikSatir = new LinearLayout(activity);
                    baslikSatir.setOrientation(LinearLayout.HORIZONTAL);
                    baslikSatir.setGravity(Gravity.CENTER_VERTICAL);
                    baslikSatir.setPadding(0, 0, 0, pad8 / 2);

                    String sayfaEtiket = activity.getString(R.string.ayar_sayfa_sira_oge, i + 1);
                    String ogeMetin = ogeSayisi == 0
                            ? activity.getString(R.string.sayfa_yonetim_bos)
                            : activity.getString(R.string.sayfa_yonetim_oge_sayisi, ogeSayisi);
                    TextView tvAd = new TextView(activity);
                    tvAd.setText(sayfaEtiket + " · " + ogeMetin);
                    tvAd.setTextSize(14);
                    tvAd.setTypeface(null, Typeface.BOLD);
                    tvAd.setTextColor(UyumYardimcisi.renkAl(activity,
                            anaSayfaMi ? R.color.renk_vurgu : R.color.renk_yazi_ana));
                    LinearLayout.LayoutParams adLp = new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
                    baslikSatir.addView(tvAd, adLp);

                    if (anaSayfaMi) {
                        TextView tvRozet = new TextView(activity);
                        tvRozet.setText(R.string.sayfa_yonetim_ana_rozet);
                        tvRozet.setTextSize(11);
                        tvRozet.setTypeface(null, Typeface.BOLD);
                        tvRozet.setTextColor(UyumYardimcisi.renkAl(activity, R.color.renk_vurgu));
                        baslikSatir.addView(tvRozet);
                    }
                    kart.addView(baslikSatir);

                    AkisSatiriLayout dugmeSatiri = new AkisSatiriLayout(activity);

                    if (!anaSayfaMi) {
                        Button btnAna = ArayuzYardimcisi.dugmeOlustur(
                                activity, activity.getString(R.string.sayfa_yonetim_ana_yap), R.color.renk_vurgu, true);
                        btnAna.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                AyarBankasi.setVarsayilanSayfa(activity, indeks);
                                AyarBankasi.degisiklikDamgasiGuncelle(activity);
                                ArayuzYardimcisi.toast(activity,
                                        activity.getString(R.string.ayar_varsayilan_sayfa_bildirim, indeks + 1));
                                listeyiYenileRef[0].run();
                                if (onDegisti != null) onDegisti.run();
                            }
                        });
                        dugmeSatiri.addView(btnAna);
                    }

                    if (i > 0) {
                        Button btnYukari = ArayuzYardimcisi.dugmeOlustur(
                                activity, activity.getString(R.string.sayfa_yonetim_yukari), R.color.renk_yazi_acik, true);
                        btnYukari.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (MasaustuModelDeposu.sayfaSirasiDegistir(activity, indeks, indeks - 1)) {
                                    listeyiYenileRef[0].run();
                                    if (onDegisti != null) onDegisti.run();
                                }
                            }
                        });
                        dugmeSatiri.addView(btnYukari);
                    }

                    if (i < toplam - 1) {
                        Button btnAsagi = ArayuzYardimcisi.dugmeOlustur(
                                activity, activity.getString(R.string.sayfa_yonetim_asagi), R.color.renk_yazi_acik, true);
                        btnAsagi.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (MasaustuModelDeposu.sayfaSirasiDegistir(activity, indeks, indeks + 1)) {
                                    listeyiYenileRef[0].run();
                                    if (onDegisti != null) onDegisti.run();
                                }
                            }
                        });
                        dugmeSatiri.addView(btnAsagi);
                    }

                    if (toplam > 1) {
                        Button btnSil = ArayuzYardimcisi.dugmeOlustur(
                                activity, activity.getString(R.string.sayfa_yonetim_sil), R.color.renk_tehlike_kirmizi, true);
                        btnSil.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (ogeSayisi <= 0) {
                                    if (MasaustuModelDeposu.sayfaSil(activity, indeks)) {
                                        ArayuzYardimcisi.toast(activity, activity.getString(R.string.sayfa_yonetim_silindi));
                                        listeyiYenileRef[0].run();
                                        if (onDegisti != null) onDegisti.run();
                                    }
                                } else {
                                    AyarDiyalogYardimcisi.onayDiyalogu(
                                            activity,
                                            activity.getString(R.string.sayfa_sil_onay_baslik),
                                            activity.getString(R.string.sayfa_sil_onay_mesaj, indeks + 1, ogeSayisi),
                                            activity.getString(R.string.sayfa_yonetim_sil),
                                            new Runnable() {
                                                @Override
                                                public void run() {
                                                    if (MasaustuModelDeposu.sayfaSil(activity, indeks)) {
                                                        ArayuzYardimcisi.toast(activity,
                                                                activity.getString(R.string.sayfa_yonetim_silindi_tasindi, ogeSayisi));
                                                        listeyiYenileRef[0].run();
                                                        if (onDegisti != null) onDegisti.run();
                                                    }
                                                }
                                            });
                                }
                            }
                        });
                        dugmeSatiri.addView(btnSil);
                    }

                    if (dugmeSatiri.getChildCount() > 0) {
                        kart.addView(dugmeSatiri);
                    }

                    LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    klp.bottomMargin = altBosluk;
                    liste.addView(kart, klp);
                }
            }
        };

        btnEkle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int yeni = MasaustuModelDeposu.sayfaEkle(activity);
                if (yeni >= 0) {
                    ArayuzYardimcisi.toast(activity, activity.getString(R.string.sayfa_yonetim_eklendi, yeni + 1));
                    listeyiYenileRef[0].run();
                    if (onDegisti != null) onDegisti.run();
                } else {
                    ArayuzYardimcisi.toast(activity,
                            activity.getString(R.string.sayfa_yonetim_maks_uyari, MasaustuModelDeposu.MAKS_SAYFA_SAYISI));
                }
            }
        });

        btnKapat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (diyalogRef[0] != null) diyalogRef[0].dismiss();
            }
        });

        listeyiYenileRef[0].run();
        diyalogRef[0] = AyarDiyalogYardimcisi.koyuPencereOlustur(activity, kok);
        diyalogRef[0].show();
    }
}
