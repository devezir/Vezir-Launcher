package com.vezir.launcher.arayuz;

import com.vezir.launcher.AnaEkranActivity;
import com.vezir.launcher.depo.AyarBankasi;
import com.vezir.launcher.depo.GeriAlYoneticisi;
import com.vezir.launcher.depo.KisayolYoneticisi;
import com.vezir.launcher.sistem.KlasorKapakYoneticisi;
import com.vezir.launcher.model.KlasorOzet;
import com.vezir.launcher.yardimci.LauncherLog;
import com.vezir.launcher.depo.MasaustuModelDeposu;
import com.vezir.launcher.model.OgeTuru;
import com.vezir.launcher.R;
import com.vezir.launcher.sistem.SistemAraclariYardimcisi;
import com.vezir.launcher.model.SuruklemeVerisi;
import com.vezir.launcher.model.UygulamaBilgisi;
import com.vezir.launcher.depo.UygulamaKilidiYoneticisi;
import com.vezir.launcher.sistem.UygulamaKisayolYoneticisi;
import com.vezir.launcher.yardimci.UyumYardimcisi;
import com.vezir.launcher.depo.YedeklemeYoneticisi;




import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * Tam Ekran - Hızlı Eylemler Açılır Menüsü (Nova Tarzı Sabitlenebilir Popup Menü)
 * Uzun basışta simgenin hemen üstünde/altında yüzen kart olarak açılır;
 * parmak oynatılmazsa açık kalır, sürükleme başlarsa anında kapanır.
 */
public class HizliEylemlerDiyalogu {

    public interface IslemDinleyici {
        void listeYenile();
    }

    private static WeakReference<PopupWindow> aktifPopupRef = null;

    public static boolean aktifPopupAcikMi() {
        PopupWindow p = aktifPopupRef != null ? aktifPopupRef.get() : null;
        return p != null && p.isShowing();
    }

    public static void kapatAktifPopup() {
        PopupWindow p = aktifPopupRef != null ? aktifPopupRef.get() : null;
        if (p != null) {
            try {
                if (p.isShowing()) {
                    p.dismiss();
                }
            } catch (Exception e) {
                LauncherLog.d("HizliEylemler", "Popup kapatma atlandi: " + e.getMessage());
            }
        }
        aktifPopupRef = null;
    }

    public static void popupEtkilesimeAc() {
        PopupWindow p = aktifPopupRef != null ? aktifPopupRef.get() : null;
        if (p != null && p.isShowing() && !p.isFocusable()) {
            try {
                p.setFocusable(true);
                p.update();
            } catch (Exception e) {
                LauncherLog.d("HizliEylemler", "Popup odak guncelleme atlandi: " + e.getMessage());
            }
        }
    }

    /**
     * Simgeye bağlı (anchored) Nova tarzı yüzen eylem kartını açar.
     */
    public static void gosterNovaPopup(
            final Activity aktivite,
            final View kaynakGorunum,
            final UygulamaBilgisi app,
            final SuruklemeVerisi veri,
            final IslemDinleyici dinleyici,
            final Runnable klasordenCikarGorevi
    ) {
        if (aktivite == null || app == null || kaynakGorunum == null) return;
        if (aktivite.isFinishing()) return;
        kapatAktifPopup();

        final int kaynakTuru = (veri != null) ? veri.kaynakTuru : SuruklemeVerisi.KAYNAK_MASAUSTU;
        final boolean masaustundeMi = (kaynakTuru == SuruklemeVerisi.KAYNAK_MASAUSTU);
        final boolean docktaMi = (kaynakTuru == SuruklemeVerisi.KAYNAK_DOCK);
        final boolean klasorIcindeMi = (kaynakTuru == SuruklemeVerisi.KAYNAK_KLASOR);
        final int masaustuSayfasi = (veri != null) ? veri.kaynakSayfa : 0;

        SharedPreferences ayarlar = AyarBankasi.getAyarlar(aktivite);
        final boolean masaustuKilitli = ayarlar != null && ayarlar.getBoolean(YedeklemeYoneticisi.PREF_MASAUSTU_KILITLI, false);

        int dp12 = ArayuzYardimcisi.dpToPx(aktivite, 12);
        int dp10 = ArayuzYardimcisi.dpToPx(aktivite, 10);
        int dp8 = ArayuzYardimcisi.dpToPx(aktivite, 8);
        int dp24 = ArayuzYardimcisi.dpToPx(aktivite, 24);
        int kartGenislik = ArayuzYardimcisi.dpToPx(aktivite, 240);
        int maksYukseklik = ArayuzYardimcisi.dpToPx(aktivite, 320);

        LinearLayout kart = new LinearLayout(aktivite);
        kart.setOrientation(LinearLayout.VERTICAL);
        kart.setPadding(dp10, dp10, dp10, dp8);

        GradientDrawable arkaPlan = UyumYardimcisi.yuvarlakArkaplanOlustur(
                aktivite,
                UyumYardimcisi.renkAl(aktivite, R.color.renk_panel_yuzen),
                UyumYardimcisi.renkAl(aktivite, R.color.renk_kenar_ince),
                1, 16);
        UyumYardimcisi.arkaplanUygula(kart, arkaPlan);
        if (Build.VERSION.SDK_INT >= 21) {
            kart.setElevation(ArayuzYardimcisi.dpToPx(aktivite, 10));
        }

        // Üst Başlık Satırı (Simge + Başlık)
        LinearLayout baslikSatiri = new LinearLayout(aktivite);
        baslikSatiri.setOrientation(LinearLayout.HORIZONTAL);
        baslikSatiri.setGravity(Gravity.CENTER_VERTICAL);
        baslikSatiri.setPadding(dp8 / 2, 0, dp8 / 2, dp8);

        if (app.simge != null) {
            ImageView img = new ImageView(aktivite);
            img.setImageDrawable(app.simge);
            LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(dp24, dp24);
            imgLp.setMargins(0, 0, dp8, 0);
            img.setLayoutParams(imgLp);
            baslikSatiri.addView(img);
        }

        TextView baslik = new TextView(aktivite);
        baslik.setText(app.etiket);
        baslik.setTextColor(Color.WHITE);
        baslik.setTextSize(14);
        baslik.setTypeface(null, Typeface.BOLD);
        baslik.setSingleLine(true);
        baslik.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        baslikSatiri.addView(baslik);

        final boolean masaustuBaglami = masaustundeMi || docktaMi || klasorIcindeMi;
        final boolean ozelOge = app.paketAdi != null
                && OgeTuru.kimliktenCoz(app.paketAdi).ozelOgeMi();

        TextView dugmeDuzenle = null;
        if (!ozelOge) {
            dugmeDuzenle = new TextView(aktivite);
            dugmeDuzenle.setText("⚙️");
            dugmeDuzenle.setTextSize(15);
            dugmeDuzenle.setPadding(dp8, 2, 2, 2);
            dugmeDuzenle.setClickable(true);
            dugmeDuzenle.setFocusable(true);
            baslikSatiri.addView(dugmeDuzenle);
        }
        kart.addView(baslikSatiri);

        View ayirici = new View(aktivite);
        ayirici.setBackgroundColor(UyumYardimcisi.renkAl(aktivite, R.color.renk_ayirici_ince));
        LinearLayout.LayoutParams ayrLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        ayrLp.setMargins(0, 0, 0, dp8 / 2);
        ayirici.setLayoutParams(ayrLp);
        kart.addView(ayirici);

        ScrollView kaydirici = new ScrollView(aktivite);
        kaydirici.setVerticalScrollBarEnabled(false);
        LinearLayout listeKutusu = new LinearLayout(aktivite);
        listeKutusu.setOrientation(LinearLayout.VERTICAL);
        kaydirici.addView(listeKutusu);
        kart.addView(kaydirici, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final PopupWindow popup = new PopupWindow(kart, kartGenislik, ViewGroup.LayoutParams.WRAP_CONTENT, false);
        if (dugmeDuzenle != null) {
            dugmeDuzenle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    popup.dismiss();
                    HizliEylemAltDiyaloglari.uzunBasmaOzellestirDiyalogu(aktivite, masaustuBaglami);
                }
            });
        }
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setTouchable(true);
        popup.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                if (aktifPopupRef != null && aktifPopupRef.get() == popup) {
                    aktifPopupRef = null;
                }
            }
        });
        aktifPopupRef = new WeakReference<PopupWindow>(popup);

        final boolean[] eylemEklendi = new boolean[1];

        if ((masaustundeMi || docktaMi) && masaustuKilitli) {
            novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(R.string.popup_masaustu_kilitli),
                    UyumYardimcisi.renkAl(aktivite, R.color.renk_uyari_turuncu), new Runnable() {
                @Override
                public void run() {
                    ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.uyari_masaustu_kilitli));
                }
            });
            eylemEklendi[0] = true;
        }

        if (!masaustuKilitli && app.paketAdi != null && OgeTuru.klasorMu(app.paketAdi)) {
            final String klasorId = OgeTuru.onektenArindir(app.paketAdi);
            final boolean kapakModu = KlasorKapakYoneticisi.isKlasorKapakModu(aktivite, klasorId);
            if (aktivite instanceof AnaEkranActivity) {
                novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(R.string.popup_klasoru_ac), Color.WHITE, new Runnable() {
                    @Override
                    public void run() {
                        ((AnaEkranActivity) aktivite).klasoruAc(app.paketAdi, true);
                    }
                });
            }
            novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(R.string.popup_klasor_ad_degistir), Color.WHITE, new Runnable() {
                @Override
                public void run() {
                    HizliEylemAltDiyaloglari.klasorAdDegistirIsle(aktivite, klasorId, app.etiket, dinleyici);
                }
            });
            novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(
                    kapakModu ? R.string.popup_kapak_acik : R.string.popup_kapak_kapali), Color.WHITE, new Runnable() {
                @Override
                public void run() {
                    kapakModuDegistirIsle(aktivite, klasorId, kapakModu, dinleyici);
                }
            });
            if (masaustundeMi) {
                novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(R.string.popup_baska_sayfaya_tasi), Color.WHITE, new Runnable() {
                    @Override public void run() { HizliEylemAltDiyaloglari.sayfaSecimDiyalogu(aktivite, app, veri, dinleyici); }
                });
            }
            novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(
                    docktaMi ? R.string.popup_alt_bardan_kaldir : R.string.popup_masaustunden_kaldir),
                    UyumYardimcisi.renkAl(aktivite, R.color.renk_tehlike_acik), new Runnable() {
                @Override
                public void run() {
                    konumdanKaldirVeGeriAlKaydet(aktivite, app, veri, dinleyici);
                }
            });
            novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(R.string.popup_klasoru_tamamen_sil),
                    UyumYardimcisi.renkAl(aktivite, R.color.renk_tehlike_kirmizi), new Runnable() {
                @Override
                public void run() {
                    MasaustuModelDeposu.klasoruSilVeMasaustuneDok(aktivite, klasorId);
                    if (dinleyici != null) dinleyici.listeYenile();
                    ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.klasor_silindi_mesaj));
                }
            });
            eylemEklendi[0] = true;
        } else if (!masaustuKilitli && app.paketAdi != null && OgeTuru.kisayolMu(app.paketAdi)) {
            final String kisayolId = OgeTuru.onektenArindir(app.paketAdi);
            novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(R.string.popup_kisayol_ad_degistir), Color.WHITE, new Runnable() {
                @Override
                public void run() {
                    HizliEylemAltDiyaloglari.kisayolAdlandirDiyalogu(aktivite, app, kisayolId, dinleyici);
                }
            });
            novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(R.string.popup_baska_sayfaya_tasi), Color.WHITE, new Runnable() {
                @Override public void run() { HizliEylemAltDiyaloglari.sayfaSecimDiyalogu(aktivite, app, dinleyici); }
            });
            novaSatiriEkle(aktivite, listeKutusu, popup, "🗑️ " + aktivite.getString(R.string.sil),
                    UyumYardimcisi.renkAl(aktivite, R.color.renk_tehlike_acik), new Runnable() {
                @Override
                public void run() {
                    konumdanKaldirVeGeriAlKaydet(aktivite, app, veri, dinleyici);
                }
            });
            eylemEklendi[0] = true;
        } else if (!masaustuKilitli && app.paketAdi != null && OgeTuru.aracMu(app.paketAdi)) {
            if (masaustundeMi) {
                novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(R.string.popup_baska_sayfaya_tasi), Color.WHITE, new Runnable() {
                    @Override public void run() { HizliEylemAltDiyaloglari.sayfaSecimDiyalogu(aktivite, app, veri, dinleyici); }
                });
            }
            novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(
                    docktaMi ? R.string.popup_alt_bardan_kaldir : R.string.popup_masaustunden_kaldir),
                    UyumYardimcisi.renkAl(aktivite, R.color.renk_tehlike_acik), new Runnable() {
                @Override
                public void run() {
                    konumdanKaldirVeGeriAlKaydet(aktivite, app, veri, dinleyici);
                }
            });
            eylemEklendi[0] = true;
        }

        if (!eylemEklendi[0]) {
            if (app.paketAdi != null && !OgeTuru.kimliktenCoz(app.paketAdi).ozelOgeMi()
                    && AyarBankasi.uzunBasmaOgesiAktifMi(aktivite, masaustuBaglami, "uygulama_kisayollari")) {
                List<UygulamaKisayolYoneticisi.UygulamaKisayolu> appKisayollari =
                        UygulamaKisayolYoneticisi.kisayollariGetir(aktivite, app.paketAdi, 4);
                for (final UygulamaKisayolYoneticisi.UygulamaKisayolu ak : appKisayollari) {
                    novaSatiriEkle(aktivite, listeKutusu, popup, "⚡ " + ak.etiket, 0xFF80D8FF, new Runnable() {
                        @Override
                        public void run() {
                            UygulamaKisayolYoneticisi.kisayoluBaslat(aktivite, ak);
                        }
                    });
                }
            }

            if (klasorIcindeMi && klasordenCikarGorevi != null && !masaustuKilitli) {
                novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(R.string.popup_klasorden_cikar),
                        UyumYardimcisi.renkAl(aktivite, R.color.renk_bilgi_mavi), klasordenCikarGorevi);
            }

            if (!masaustuKilitli) {
                if (AyarBankasi.uzunBasmaOgesiAktifMi(aktivite, masaustuBaglami, "adlandir")) {
                    novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(R.string.popup_yeniden_adlandir), Color.WHITE, new Runnable() {
                        @Override public void run() { HizliEylemAltDiyaloglari.adlandirDiyalogu(aktivite, app, dinleyici); }
                    });
                }
                if (AyarBankasi.uzunBasmaOgesiAktifMi(aktivite, masaustuBaglami, "ozel_simge")) {
                    novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(R.string.popup_ozel_simge_sec), Color.WHITE, new Runnable() {
                        @Override public void run() { HizliEylemAltDiyaloglari.ozelSimgeSecimDiyalogu(aktivite, app, dinleyici); }
                    });
                }
                if ((masaustundeMi || docktaMi) && AyarBankasi.uzunBasmaOgesiAktifMi(aktivite, masaustuBaglami, "kaydirma")) {
                    String eylemOzeti = SimgeKaydirmaYoneticisi.getEylemOzeti(aktivite, app.paketAdi);
                    novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(R.string.popup_yukari_kaydirma_satir, eylemOzeti), Color.WHITE, new Runnable() {
                        @Override
                        public void run() {
                            kaydirmaEylemiSecIsle(aktivite, app, dinleyici);
                        }
                    });
                }
            }

            if ((masaustundeMi || docktaMi) && !masaustuKilitli) {
                novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(
                        docktaMi ? R.string.popup_alt_bardan_kaldir : R.string.popup_masaustunden_kaldir),
                        UyumYardimcisi.renkAl(aktivite, R.color.renk_tehlike_acik), new Runnable() {
                    @Override public void run() { konumdanKaldirVeGeriAlKaydet(aktivite, app, veri, dinleyici); }
                });
            }

            if (!masaustundeMi && !docktaMi && !klasorIcindeMi && AyarBankasi.uzunBasmaOgesiAktifMi(aktivite, masaustuBaglami, "masaustune_ekle")) {
                novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(R.string.popup_masaustune_ekle), Color.WHITE, new Runnable() {
                    @Override public void run() { HizliEylemAltDiyaloglari.sayfaSecimDiyalogu(aktivite, app, veri, dinleyici); }
                });
            }

            if (!docktaMi && !masaustuKilitli && AyarBankasi.uzunBasmaOgesiAktifMi(aktivite, masaustuBaglami, "dock")) {
                final boolean docktaVar = MasaustuModelDeposu.docktaVarMi(aktivite, app.getBilesenKimligi());
                novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(
                        docktaVar ? R.string.popup_alt_bardan_kaldir : R.string.popup_alt_bara_sabitle), Color.WHITE, new Runnable() {
                    @Override
                    public void run() {
                        dockSabitlemeDegistirIsle(aktivite, app, docktaVar, dinleyici);
                    }
                });
            }

            if (!klasorIcindeMi && !masaustuKilitli && AyarBankasi.uzunBasmaOgesiAktifMi(aktivite, masaustuBaglami, "klasor")) {
                novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(R.string.popup_klasore_ekle), Color.WHITE, new Runnable() {
                    @Override public void run() { HizliEylemAltDiyaloglari.klasorSecimDiyalogu(aktivite, app, veri, dinleyici); }
                });
            }

            final boolean kilitli = UygulamaKilidiYoneticisi.kilitliMi(aktivite, app.paketAdi);
            if (AyarBankasi.uzunBasmaOgesiAktifMi(aktivite, masaustuBaglami, "kilit")) {
                novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(
                        kilitli ? R.string.popup_kilidi_kaldir : R.string.popup_uygulamayi_kilitle), Color.WHITE, new Runnable() {
                    @Override
                    public void run() {
                        uygulamaKilitDegistirIsle(aktivite, app, kilitli, dinleyici);
                    }
                });
            }

            if (AyarBankasi.uzunBasmaOgesiAktifMi(aktivite, masaustuBaglami, "uygulama_bilgisi")) {
                novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(R.string.popup_uygulama_bilgisi), Color.WHITE, new Runnable() {
                    @Override public void run() { UygulamaDetayDiyalogu.goster(aktivite, app); }
                });
            }

            if (!masaustundeMi && !docktaMi && !klasorIcindeMi && AyarBankasi.uzunBasmaOgesiAktifMi(aktivite, masaustuBaglami, "gizle")) {
                novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(R.string.popup_menude_gizle), Color.WHITE, new Runnable() {
                    @Override
                    public void run() {
                        menudeGizleIsle(aktivite, app, dinleyici);
                    }
                });
            }

            if (AyarBankasi.uzunBasmaOgesiAktifMi(aktivite, masaustuBaglami, "kaldir")) {
                novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(R.string.popup_uygulamayi_sil),
                        UyumYardimcisi.renkAl(aktivite, R.color.renk_tehlike_acik), new Runnable() {
                    @Override public void run() { uygulamayiSil(aktivite, app.paketAdi); }
                });
            }
        }

        // Boyutu ölç ve ikonun hemen üstüne (yer yoksa altına) hizala
        int wSpec = View.MeasureSpec.makeMeasureSpec(kartGenislik, View.MeasureSpec.EXACTLY);
        int hSpec = View.MeasureSpec.makeMeasureSpec(maksYukseklik, View.MeasureSpec.AT_MOST);
        kart.measure(wSpec, hSpec);
        int popW = kart.getMeasuredWidth();
        int popH = Math.min(maksYukseklik, kart.getMeasuredHeight());
        if (popH <= 0) popH = maksYukseklik;
        popup.setHeight(popH);

        int[] loc = new int[2];
        kaynakGorunum.getLocationInWindow(loc);
        int ekranW = aktivite.getResources().getDisplayMetrics().widthPixels;
        int ekranH = aktivite.getResources().getDisplayMetrics().heightPixels;
        int ustSinir = ArayuzYardimcisi.getDurumCubuguYuksekligi(aktivite) + dp8;

        int x = loc[0] + (kaynakGorunum.getWidth() - popW) / 2;
        if (x < dp12) x = dp12;
        if (x + popW > ekranW - dp12) x = Math.max(dp12, ekranW - popW - dp12);

        int yUst = loc[1] - popH - dp8;
        int yAlt = loc[1] + kaynakGorunum.getHeight() + dp8;
        int y = (yUst >= ustSinir) ? yUst : Math.min(yAlt, Math.max(ustSinir, ekranH - popH - dp12));

        try {
            View kok = aktivite.getWindow().getDecorView();
            popup.showAtLocation(kok, Gravity.NO_GRAVITY, x, y);
        } catch (Exception e) {
            LauncherLog.w("HizliEylemler", "Nova popup gosterilemedi", e);
            aktifPopupRef = null;
        }
    }

    private static void novaSatiriEkle(
            Activity aktivite,
            LinearLayout kapsayici,
            final PopupWindow popup,
            String metin,
            int renk,
            final Runnable eylem) {
        TextView tv = new TextView(aktivite);
        tv.setText(metin);
        tv.setTextColor(renk);
        tv.setTextSize(13);
        int padH = ArayuzYardimcisi.dpToPx(aktivite, 10);
        int padV = ArayuzYardimcisi.dpToPx(aktivite, 9);
        tv.setPadding(padH, padV, padH, padV);
        tv.setClickable(true);
        tv.setFocusable(true);
        tv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                kapatAktifPopup();
                if (eylem != null) eylem.run();
            }
        });
        kapsayici.addView(tv);
    }

    private static void konumdanKaldirVeGeriAlKaydet(
            Activity aktivite,
            UygulamaBilgisi app,
            SuruklemeVerisi veri,
            IslemDinleyici dinleyici) {
        if (aktivite == null || app == null || veri == null) return;

        String klasorAdi = null;
        List<String> klasorPaketleri = null;
        if (app.paketAdi != null && OgeTuru.kisayolMu(app.paketAdi)) {
            String kisayolId = OgeTuru.onektenArindir(app.paketAdi);
            KisayolYoneticisi.kisayolSil(aktivite, kisayolId);
        } else if (app.paketAdi != null && OgeTuru.klasorMu(app.paketAdi)) {
            String kId = OgeTuru.onektenArindir(app.paketAdi);
            KlasorOzet kb = MasaustuModelDeposu.yukle(aktivite).klasorOzetiBul(kId);
            if (kb != null) {
                klasorAdi = kb.ad;
                klasorPaketleri = new ArrayList<String>(kb.paketler);
            }
            if (veri.kaynakTuru != SuruklemeVerisi.KAYNAK_MASAUSTU && veri.kaynakTuru != SuruklemeVerisi.KAYNAK_DOCK) {
                MasaustuModelDeposu.klasorSil(aktivite, kId);
            }
        }

        int kaynakSayfa = (veri.kaynakTuru == SuruklemeVerisi.KAYNAK_MASAUSTU) ? veri.kaynakSayfa : 0;
        GeriAlYoneticisi.silineniKaydet(
                veri.kaynakTuru,
                kaynakSayfa,
                app.paketAdi,
                app.etiket,
                veri.kaynakCellX,
                veri.kaynakCellY,
                veri.spanX,
                veri.spanY,
                klasorAdi,
                klasorPaketleri
        );

        String kimlik = app.getBilesenKimligi();
        if (veri.kaynakTuru == SuruklemeVerisi.KAYNAK_MASAUSTU || veri.kaynakTuru == SuruklemeVerisi.KAYNAK_DOCK) {
            MasaustuModelDeposu.ogeKaldir(aktivite, veri.itemId, veri.kaynakTuru, veri.kaynakSayfa, kimlik);
        }

        if (dinleyici != null) dinleyici.listeYenile();
        if (aktivite instanceof AnaEkranActivity) {
            ((AnaEkranActivity) aktivite).geriAlCubugunuGoster(app.etiket);
        } else {
            ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.oge_kaldirildi_kisa, app.etiket));
        }
    }

    public static void uzunBasmaOzellestirDiyalogu(final Activity aktivite, final boolean masaustuMu) {
        HizliEylemAltDiyaloglari.uzunBasmaOzellestirDiyalogu(aktivite, masaustuMu);
    }

    private static void kapakModuDegistirIsle(
            Activity aktivite,
            String klasorId,
            boolean mevcutKapakModu,
            IslemDinleyici dinleyici) {
        KlasorKapakYoneticisi.setKlasorKapakModu(aktivite, klasorId, !mevcutKapakModu);
        ArayuzYardimcisi.toast(aktivite, aktivite.getString(
                !mevcutKapakModu ? R.string.kapak_modu_acildi : R.string.kapak_modu_kapandi));
        if (dinleyici != null) dinleyici.listeYenile();
    }

    private static void dockSabitlemeDegistirIsle(
            Activity aktivite,
            UygulamaBilgisi app,
            boolean docktaVar,
            IslemDinleyici dinleyici) {
        if (docktaVar) {
            MasaustuModelDeposu.ogeKaldir(aktivite, null, SuruklemeVerisi.KAYNAK_DOCK, 0, app.getBilesenKimligi());
            ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.dock_kaldirildi_bildirim, app.etiket));
        } else {
            MasaustuModelDeposu.dockaOgeTasi(aktivite, new SuruklemeVerisi(app, SuruklemeVerisi.KAYNAK_CEKMECE), -1);
            ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.dock_sabitlendi_bildirim, app.etiket));
        }
        if (dinleyici != null) dinleyici.listeYenile();
    }

    private static void uygulamaKilitDegistirIsle(final Activity aktivite, final UygulamaBilgisi app, boolean kilitli, final IslemDinleyici dinleyici) {
        if (!kilitli) {
            if (!UygulamaKilidiYoneticisi.pinAyarliMi(aktivite)) {
                UygulamaKilidiDiyalogu.yeniPinBelirleDiyalogu(aktivite, new Runnable() {
                    @Override
                    public void run() {
                        UygulamaKilidiYoneticisi.kilitle(aktivite, app.paketAdi);
                        ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.uygulama_kilitlendi_bildirim, app.etiket));
                        if (dinleyici != null) dinleyici.listeYenile();
                    }
                });
            } else {
                UygulamaKilidiYoneticisi.kilitle(aktivite, app.paketAdi);
                ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.uygulama_kilitlendi_bildirim, app.etiket));
                if (dinleyici != null) dinleyici.listeYenile();
            }
        } else {
            UygulamaKilidiDiyalogu.pinSorgulaVeCalistir(aktivite, new Runnable() {
                @Override
                public void run() {
                    UygulamaKilidiYoneticisi.kilidiKaldir(aktivite, app.paketAdi);
                    ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.uygulama_kilidi_kaldirildi_bildirim, app.etiket));
                    if (dinleyici != null) dinleyici.listeYenile();
                }
            });
        }
    }

    private static void menudeGizleIsle(Activity aktivite, UygulamaBilgisi app, IslemDinleyici dinleyici) {
        List<String> gizliler = YedeklemeYoneticisi.gizlenenleriAl(aktivite);
        if (!gizliler.contains(app.paketAdi)) {
            gizliler.add(app.paketAdi);
            YedeklemeYoneticisi.gizlenenleriKaydet(aktivite, gizliler);
            ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.menuden_gizlendi_bildirim, app.etiket));
            if (dinleyici != null) dinleyici.listeYenile();
        }
    }

    private static void kaydirmaEylemiSecIsle(Activity aktivite, UygulamaBilgisi app, final IslemDinleyici dinleyici) {
        List<UygulamaBilgisi> apps = (aktivite instanceof AnaEkranActivity)
                ? ((AnaEkranActivity) aktivite).getTumUygulamalarListesi() : null;
        SimgeKaydirmaYoneticisi.secimDiyalogu(aktivite, app.paketAdi, app.etiket, apps, new Runnable() {
            @Override
            public void run() {
                if (dinleyici != null) dinleyici.listeYenile();
            }
        });
    }

    private static void uygulamaBilgisiAc(Context context, String paketAdi) {
        SistemAraclariYardimcisi.uygulamaBilgisiAc(context, paketAdi);
    }

    private static void playStoreAc(Context context, String paketAdi) {
        ArayuzYardimcisi.playStoreAc(context, paketAdi);
    }

    private static void uygulamayiSil(Context context, String paketAdi) {
        SistemAraclariYardimcisi.uygulamayiSil(context, paketAdi);
    }
}

