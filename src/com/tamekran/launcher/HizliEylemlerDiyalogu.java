package com.tamekran.launcher;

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
                    uzunBasmaOzellestirDiyalogu(aktivite, masaustuBaglami);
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
                    klasorAdDegistirIsle(aktivite, klasorId, app.etiket, dinleyici);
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
                    @Override public void run() { sayfaSecimDiyalogu(aktivite, app, veri, dinleyici); }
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
                    kisayolAdlandirDiyalogu(aktivite, app, kisayolId, dinleyici);
                }
            });
            novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(R.string.popup_baska_sayfaya_tasi), Color.WHITE, new Runnable() {
                @Override public void run() { sayfaSecimDiyalogu(aktivite, app, dinleyici); }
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
                    @Override public void run() { sayfaSecimDiyalogu(aktivite, app, veri, dinleyici); }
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
                        @Override public void run() { adlandirDiyalogu(aktivite, app, dinleyici); }
                    });
                }
                if (AyarBankasi.uzunBasmaOgesiAktifMi(aktivite, masaustuBaglami, "ozel_simge")) {
                    novaSatiriEkle(aktivite, listeKutusu, popup, aktivite.getString(R.string.popup_ozel_simge_sec), Color.WHITE, new Runnable() {
                        @Override public void run() { ozelSimgeSecimDiyalogu(aktivite, app, dinleyici); }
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
                    @Override public void run() { sayfaSecimDiyalogu(aktivite, app, veri, dinleyici); }
                });
            }

            if (!docktaMi && !masaustuKilitli && AyarBankasi.uzunBasmaOgesiAktifMi(aktivite, masaustuBaglami, "dock")) {
                final boolean docktaVar = DockYoneticisi.docktaVarMi(aktivite, app.getBilesenKimligi());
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
                    @Override public void run() { klasorSecimDiyalogu(aktivite, app, veri, dinleyici); }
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
            List<KlasorYoneticisi.KlasorBilgisi> kList = KlasorYoneticisi.klasorleriYukle(aktivite);
            for (KlasorYoneticisi.KlasorBilgisi kb : kList) {
                if (kb.id.equals(kId)) {
                    klasorAdi = kb.ad;
                    klasorPaketleri = new ArrayList<String>(kb.paketler);
                    break;
                }
            }
            if (veri.kaynakTuru != SuruklemeVerisi.KAYNAK_MASAUSTU && veri.kaynakTuru != SuruklemeVerisi.KAYNAK_DOCK) {
                KlasorYoneticisi.klasorSil(aktivite, kId);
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

    private static void ozelSimgeSecimDiyalogu(final Activity aktivite, final UygulamaBilgisi app, final IslemDinleyici dinleyici) {
        final SimgePaketiYoneticisi motor = new SimgePaketiYoneticisi(aktivite);
        final List<SimgePaketiYoneticisi.SimgePaketiBilgisi> paketler = motor.yukluPaketleriBul();

        List<String> basliklar = new ArrayList<String>();
        basliklar.add(aktivite.getString(R.string.simge_varsayilan_tema));
        basliklar.add(aktivite.getString(R.string.simge_galeriden_sec));
        for (SimgePaketiYoneticisi.SimgePaketiBilgisi p : paketler) {
            basliklar.add("🎨 " + p.baslik);
        }

        AyarDiyalogYardimcisi.listeSecimDiyalogu(
            aktivite,
            aktivite.getString(R.string.ozel_simge_sec_baslik, app.etiket),
            basliklar.toArray(new CharSequence[0]),
            new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                @Override
                public void onSecildi(int which) {
                    if (which == 1) {
                        OzelSimgeYoneticisi.galeriSeciminiBaslat(aktivite, app.getBilesenKimligi(), app.paketAdi);
                        return;
                    }
                    if (which == 0) {
                        OzelSimgeYoneticisi.setOzelSimge(aktivite, app.getBilesenKimligi(), app.paketAdi, null);
                    } else {
                        String secilen = paketler.get(which - 2).paketAdi;
                        OzelSimgeYoneticisi.setOzelSimge(aktivite, app.getBilesenKimligi(), app.paketAdi, secilen);
                    }
                    SimgeOnbellegi.paketTemizle(app.paketAdi);
                    KlasorSimgeUretici.onbellegiTemizle();
                    try {
                        android.content.pm.PackageManager pm = aktivite.getPackageManager();
                        android.graphics.drawable.Drawable ham = null;
                        if (app.etkinlikAdi != null && app.etkinlikAdi.length() > 0) {
                            ham = pm.getActivityIcon(new android.content.ComponentName(app.paketAdi, app.etkinlikAdi));
                        } else {
                            ham = pm.getApplicationIcon(app.paketAdi);
                        }
                        app.simge = motor.simgeyiGetir(app.paketAdi, app.etkinlikAdi, ham);
                    } catch (Throwable t) {
                        LauncherLog.d("HizliEylemler", "Anlik simge yenileme uyarisi: " + t.getMessage());
                    }
                    ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.simge_guncellendi));
                    if (aktivite instanceof AnaEkranActivity) {
                        ((AnaEkranActivity) aktivite).uygulamalariYukle();
                        ((AnaEkranActivity) aktivite).masaustuSayfalariniTazele();
                    }
                    if (dinleyici != null) dinleyici.listeYenile();
                }
            }
        );
    }

    private static void adlandirDiyalogu(final Activity aktivite, final UygulamaBilgisi app, final IslemDinleyici dinleyici) {
        AyarDiyalogYardimcisi.metinGirdiDiyalogu(aktivite, aktivite.getString(R.string.yeniden_adlandir), app.etiket, null, new AyarDiyalogYardimcisi.MetinGirdiDinleyicisi() {
            @Override
            public void onMetinGirildi(String yeniAd) {
                String kimlik = app.getBilesenKimligi();
                if (yeniAd.length() > 0) {
                    app.etiket = yeniAd;
                    OzelEtiketYoneticisi.setEtiket(aktivite, kimlik, yeniAd);
                } else {
                    // Boş bırakılırsa orijinal sistem adına geri döndür
                    OzelEtiketYoneticisi.setEtiket(aktivite, kimlik, null);
                    try {
                        PackageManager pm = aktivite.getPackageManager();
                        if (app.etkinlikAdi != null && !app.etkinlikAdi.isEmpty()) {
                            android.content.ComponentName cn = new android.content.ComponentName(app.paketAdi, app.etkinlikAdi);
                            android.content.pm.ActivityInfo aInfo = pm.getActivityInfo(cn, 0);
                            app.etiket = aInfo.loadLabel(pm).toString();
                        } else {
                            android.content.pm.ApplicationInfo ai = pm.getApplicationInfo(app.paketAdi, 0);
                            app.etiket = pm.getApplicationLabel(ai).toString();
                        }
                    } catch (Throwable t) {
                        // sessizce devam et
                    }
                }
                ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.uygulama_adi_guncellendi));
                SimgeOnbellegi.etiketGuncelle(kimlik, app.etiket);
                if (yeniAd.length() == 0) {
                    SimgeOnbellegi.paketTemizle(app.paketAdi);
                }
                if (dinleyici != null) {
                    dinleyici.listeYenile();
                }
                if (aktivite instanceof AnaEkranActivity) {
                    AnaEkranActivity ana = (AnaEkranActivity) aktivite;
                    ana.uygulamalariYukle();
                    ana.masaustuSayfalariniTazele();
                    ana.dockYukle();
                }
            }
        });
    }

    private static void klasorAdDegistirIsle(
            final Activity aktivite,
            final String klasorId,
            final String mevcutAd,
            final IslemDinleyici dinleyici) {
        AyarDiyalogYardimcisi.metinGirdiDiyalogu(aktivite, aktivite.getString(R.string.klasor_adi_girdi_baslik), mevcutAd, null, new AyarDiyalogYardimcisi.MetinGirdiDinleyicisi() {
            @Override
            public void onMetinGirildi(String yeniAd) {
                if (yeniAd != null && yeniAd.length() > 0) {
                    MasaustuModelDeposu.klasorAdiDegistir(aktivite, klasorId, yeniAd);
                    if (dinleyici != null) dinleyici.listeYenile();
                }
            }
        });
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

    private static void sayfaSecimDiyalogu(final Activity aktivite, final UygulamaBilgisi app, final IslemDinleyici dinleyici) {
        sayfaSecimDiyalogu(aktivite, app, null, dinleyici);
    }

    private static void sayfaSecimDiyalogu(final Activity aktivite, final UygulamaBilgisi app, final SuruklemeVerisi veri, final IslemDinleyici dinleyici) {
        int toplamSayfa = MasaustuYoneticisi.getSayfaSayisi(aktivite);
        String[] sayfalar = new String[toplamSayfa];
        for (int i = 0; i < toplamSayfa; i++) {
            sayfalar[i] = aktivite.getString(R.string.sayfa_secim_oge_bicim, i + 1);
        }

        AyarDiyalogYardimcisi.listeSecimDiyalogu(
            aktivite,
            aktivite.getString(R.string.masaustu_sayfasi_sec_baslik),
            sayfalar,
            new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                @Override
                public void onSecildi(int which) {
                    if (veri != null && veri.kaynakTuru == SuruklemeVerisi.KAYNAK_MASAUSTU) {
                        MasaustuModelDeposu.masaustuneOgeTasi(aktivite, veri, which, 0, 0);
                        ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.oge_sayfaya_tasindi, app.etiket, which + 1));
                    } else {
                        MasaustuModelDeposu.masaustuneOgeTasi(
                                aktivite,
                                new SuruklemeVerisi(app, SuruklemeVerisi.KAYNAK_CEKMECE),
                                which, 0, 0);
                        ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.oge_sayfaya_eklendi, app.etiket, which + 1));
                    }
                    if (dinleyici != null) dinleyici.listeYenile();
                }
            }
        );
    }

    private static void kategoriSecimDiyalogu(final Activity aktivite, final UygulamaBilgisi app, final IslemDinleyici dinleyici) {
        final List<String> kategoriler = KategoriYoneticisi.getKategoriler(aktivite);
        final List<String> secenekListesi = new ArrayList<String>(kategoriler);
        secenekListesi.add(aktivite.getString(R.string.yeni_kategori_olustur_oge));

        AyarDiyalogYardimcisi.listeSecimDiyalogu(
            aktivite,
            aktivite.getString(R.string.kategori_belirle_baslik, app.etiket),
            secenekListesi.toArray(new CharSequence[0]),
            new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                @Override
                public void onSecildi(int which) {
                    if (which == secenekListesi.size() - 1) {
                        yeniKategoriDiyalogu(aktivite, app, dinleyici);
                    } else {
                        String secilen = kategoriler.get(which);
                        KategoriYoneticisi.kategoriAta(aktivite, app.paketAdi, secilen);
                        ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.kategori_atandi_bildirim, app.etiket, secilen));
                        if (dinleyici != null) dinleyici.listeYenile();
                    }
                }
            }
        );
    }

    private static void yeniKategoriDiyalogu(final Activity aktivite, final UygulamaBilgisi app, final IslemDinleyici dinleyici) {
        AyarDiyalogYardimcisi.metinGirdiDiyalogu(
                aktivite,
                aktivite.getString(R.string.yeni_kategori_baslik),
                null,
                aktivite.getString(R.string.yeni_kategori_ipucu),
                new AyarDiyalogYardimcisi.MetinGirdiDinleyicisi() {
            @Override
            public void onMetinGirildi(String ad) {
                if (ad.length() > 0) {
                    KategoriYoneticisi.kategoriEkle(aktivite, ad);
                    KategoriYoneticisi.kategoriAta(aktivite, app.paketAdi, ad);
                    ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.yeni_kategori_olusturuldu, ad));
                    if (dinleyici != null) dinleyici.listeYenile();
                }
            }
        });
    }

    private static void klasorSecimDiyalogu(final Activity aktivite, final UygulamaBilgisi app, final IslemDinleyici dinleyici) {
        klasorSecimDiyalogu(aktivite, app, null, dinleyici);
    }

    private static void klasorSecimDiyalogu(final Activity aktivite, final UygulamaBilgisi app, final SuruklemeVerisi veri, final IslemDinleyici dinleyici) {
        final List<KlasorYoneticisi.KlasorBilgisi> klasorler = KlasorYoneticisi.klasorleriYukle(aktivite);
        List<String> basliklar = new ArrayList<String>();
        basliklar.add(aktivite.getString(R.string.yeni_klasor_olustur_oge));
        for (KlasorYoneticisi.KlasorBilgisi k : klasorler) {
            basliklar.add(aktivite.getString(R.string.klasor_oge_sayisi_satir, k.ad, k.paketler.size()));
        }

        AyarDiyalogYardimcisi.listeSecimDiyalogu(
            aktivite,
            aktivite.getString(R.string.klasore_ekle),
            basliklar.toArray(new CharSequence[0]),
            new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                @Override
                public void onSecildi(int which) {
                    if (which == 0) {
                        AyarDiyalogYardimcisi.metinGirdiDiyalogu(
                                aktivite,
                                aktivite.getString(R.string.klasor_olustur),
                                null,
                                aktivite.getString(R.string.klasor_adi_girdi_baslik),
                                new AyarDiyalogYardimcisi.MetinGirdiDinleyicisi() {
                            @Override
                            public void onMetinGirildi(final String ad) {
                                if (ad == null || ad.trim().length() == 0) return;
                                final String appKimlik = app.getBilesenKimligi();
                                final int aktifSayfa = (aktivite instanceof AnaEkranActivity)
                                        ? ((AnaEkranActivity) aktivite).getAktifSayfa() : 0;

                                List<UygulamaBilgisi> adaylar = new ArrayList<UygulamaBilgisi>();
                                if (aktivite instanceof AnaEkranActivity) {
                                    for (UygulamaBilgisi u : ((AnaEkranActivity) aktivite).getTumUygulamalarListesi()) {
                                        if (u != null && !DockYoneticisi.bilesenEslesiyorMu(u.getBilesenKimligi(), appKimlik)) {
                                            adaylar.add(u);
                                        }
                                    }
                                }
                                if (adaylar.isEmpty()) {
                                    List<String> tek = new ArrayList<String>();
                                    tek.add(appKimlik);
                                    MasaustuModelDeposu.klasorOlusturVeCokluEkle(aktivite, aktifSayfa, ad.trim(), tek);
                                    if (veri != null && (veri.kaynakTuru == SuruklemeVerisi.KAYNAK_MASAUSTU || veri.kaynakTuru == SuruklemeVerisi.KAYNAK_DOCK)) {
                                        MasaustuModelDeposu.ogeKaldir(aktivite, veri.itemId, veri.kaynakTuru, veri.kaynakSayfa, appKimlik);
                                    }
                                    ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.klasore_eklendi_mesaj, app.etiket, ad));
                                    if (dinleyici != null) dinleyici.listeYenile();
                                    return;
                                }

                                final List<UygulamaBilgisi> sonAdaylar = adaylar;
                                String[] adlar = new String[sonAdaylar.size()];
                                boolean[] secimler = new boolean[sonAdaylar.size()];
                                for (int i = 0; i < sonAdaylar.size(); i++) {
                                    adlar[i] = sonAdaylar.get(i).etiket;
                                }
                                AyarDiyalogYardimcisi.cokluSecimDiyalogu(
                                    aktivite,
                                    aktivite.getString(R.string.klasor_ikinci_uygulama_sec, ad),
                                    adlar,
                                    secimler,
                                    aktivite.getString(R.string.tamam),
                                    new AyarDiyalogYardimcisi.CokluSecimDinleyicisi() {
                                        @Override
                                        public void onOnaylandi(boolean[] sonSecimler) {
                                            List<String> secilenKimlikler = new ArrayList<String>();
                                            secilenKimlikler.add(appKimlik);
                                            for (int i = 0; i < sonSecimler.length; i++) {
                                                if (sonSecimler[i]) {
                                                    secilenKimlikler.add(sonAdaylar.get(i).getBilesenKimligi());
                                                }
                                            }
                                            if (secilenKimlikler.size() < 2) {
                                                ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.klasor_en_az_iki_uyari));
                                                return;
                                            }
                                            if (veri != null && (veri.kaynakTuru == SuruklemeVerisi.KAYNAK_MASAUSTU || veri.kaynakTuru == SuruklemeVerisi.KAYNAK_DOCK)) {
                                                MasaustuModelDeposu.ogeKaldir(aktivite, veri.itemId, veri.kaynakTuru, veri.kaynakSayfa, appKimlik);
                                            }
                                            MasaustuModelDeposu.klasorOlusturVeCokluEkle(aktivite, aktifSayfa, ad.trim(), secilenKimlikler);
                                            ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.klasor_olusturuldu_ad, ad));
                                            if (dinleyici != null) dinleyici.listeYenile();
                                        }
                                    }
                                );
                            }
                        });
                    } else {
                        KlasorYoneticisi.KlasorBilgisi secilen = klasorler.get(which - 1);
                        boolean eklendi;
                        if (veri != null) {
                            eklendi = MasaustuModelDeposu.klasoreOgeTasi(aktivite, secilen.id, veri);
                        } else {
                            eklendi = MasaustuModelDeposu.klasoreUygulamaEkle(aktivite, secilen.id, app.getBilesenKimligi());
                        }
                        if (eklendi) {
                            ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.klasore_eklendi_mesaj, app.etiket, secilen.ad));
                            if (dinleyici != null) dinleyici.listeYenile();
                        } else {
                            ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.klasorde_zaten_var, app.etiket));
                        }
                    }
                }
            }
        );
    }

    public static void uzunBasmaOzellestirDiyalogu(final Activity aktivite, final boolean masaustuMu) {
        if (aktivite == null) return;
        final String[] anahtarlar = masaustuMu
                ? new String[]{"uygulama_kisayollari", "adlandir", "ozel_simge", "kaydirma", "dock", "klasor", "kilit", "uygulama_bilgisi", "kaldir"}
                : new String[]{"uygulama_kisayollari", "masaustune_ekle", "dock", "klasor", "kategori", "gizle", "adlandir", "ozel_simge", "kilit", "uygulama_bilgisi", "play_store", "apk_paylas", "kaldir"};
        final String[] etiketler = masaustuMu
                ? new String[]{
                    aktivite.getString(R.string.uzun_basma_uygulama_kisayollari),
                    aktivite.getString(R.string.popup_yeniden_adlandir),
                    aktivite.getString(R.string.popup_ozel_simge_sec),
                    aktivite.getString(R.string.uzun_basma_opt_kaydirma),
                    aktivite.getString(R.string.uzun_basma_opt_dock),
                    aktivite.getString(R.string.popup_klasore_ekle),
                    aktivite.getString(R.string.uzun_basma_opt_kilit),
                    aktivite.getString(R.string.popup_uygulama_bilgisi),
                    aktivite.getString(R.string.popup_uygulamayi_sil)
                }
                : new String[]{
                    aktivite.getString(R.string.uzun_basma_uygulama_kisayollari),
                    aktivite.getString(R.string.popup_masaustune_ekle),
                    aktivite.getString(R.string.uzun_basma_opt_dock),
                    aktivite.getString(R.string.popup_klasore_ekle),
                    aktivite.getString(R.string.uzun_basma_opt_kategori),
                    aktivite.getString(R.string.popup_menude_gizle),
                    aktivite.getString(R.string.popup_yeniden_adlandir),
                    aktivite.getString(R.string.popup_ozel_simge_sec),
                    aktivite.getString(R.string.uzun_basma_opt_kilit),
                    aktivite.getString(R.string.popup_uygulama_bilgisi),
                    aktivite.getString(R.string.uzun_basma_opt_play),
                    aktivite.getString(R.string.uzun_basma_opt_apk),
                    aktivite.getString(R.string.popup_uygulamayi_sil)
                };

        java.util.Set<String> devreDisi = AyarBankasi.getUzunBasmaDevreDisiOgeler(aktivite, masaustuMu);
        final boolean[] secimler = new boolean[anahtarlar.length];
        for (int i = 0; i < anahtarlar.length; i++) {
            secimler[i] = !devreDisi.contains(anahtarlar[i]);
        }
        AyarDiyalogYardimcisi.cokluSecimDiyalogu(
            aktivite,
            aktivite.getString(masaustuMu ? R.string.uzun_basma_masaustu_baslik : R.string.uzun_basma_cekmece_baslik),
            etiketler,
            secimler,
            aktivite.getString(R.string.tamam),
            new AyarDiyalogYardimcisi.CokluSecimDinleyicisi() {
                @Override
                public void onOnaylandi(boolean[] sonSecimler) {
                    java.util.Set<String> yeniDevreDisi = new java.util.HashSet<String>();
                    for (int i = 0; i < anahtarlar.length; i++) {
                        if (!sonSecimler[i]) yeniDevreDisi.add(anahtarlar[i]);
                    }
                    AyarBankasi.setUzunBasmaDevreDisiOgeler(aktivite, masaustuMu, yeniDevreDisi);
                    ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.uzun_basma_guncellendi));
                }
            }
        );
    }

    private static void kisayolAdlandirDiyalogu(final Activity aktivite, final UygulamaBilgisi app, final String kisayolId, final IslemDinleyici dinleyici) {
        AyarDiyalogYardimcisi.metinGirdiDiyalogu(aktivite, aktivite.getString(R.string.kisayol_adi_girdi_baslik), app.etiket, null, new AyarDiyalogYardimcisi.MetinGirdiDinleyicisi() {
            @Override
            public void onMetinGirildi(String yeniAd) {
                if (yeniAd != null && yeniAd.length() > 0) {
                    List<KisayolYoneticisi.KisayolBilgisi> list = KisayolYoneticisi.tumKisayollariYukle(aktivite);
                    for (KisayolYoneticisi.KisayolBilgisi kb : list) {
                        if (kb.id.equals(kisayolId)) {
                            kb.ad = yeniAd;
                            break;
                        }
                    }
                    KisayolYoneticisi.kisayollariKaydet(aktivite, list);
                    if (dinleyici != null) dinleyici.listeYenile();
                }
            }
        });
    }

    private static void uygulamaKilitDegistirIsle(final Activity aktivite, final UygulamaBilgisi app, boolean kilitli, final IslemDinleyici dinleyici) {
        if (!kilitli) {
            if (!UygulamaKilidiYoneticisi.pinAyarliMi(aktivite)) {
                UygulamaKilidiYoneticisi.yeniPinBelirleDiyalogu(aktivite, new Runnable() {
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
            UygulamaKilidiYoneticisi.pinSorgulaVeCalistir(aktivite, new Runnable() {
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

