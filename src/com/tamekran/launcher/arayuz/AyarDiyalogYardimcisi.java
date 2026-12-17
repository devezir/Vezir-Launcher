package com.tamekran.launcher.arayuz;


import com.tamekran.launcher.*;
import com.tamekran.launcher.R;
import com.tamekran.launcher.depo.*;
import com.tamekran.launcher.model.*;
import com.tamekran.launcher.sistem.*;
import com.tamekran.launcher.yardimci.*;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Tam Ekran - Merkezi Koyu Tema Diyalog Kurucusu (Dark Dialog Factory - DRY)
 * Sistemin açık gri alt çubuğu (setPositiveButton/setNegativeButton) yerine
 * tüm projede koyu panel + AkisSatiriLayout + ArayuzYardimcisi.dugmeOlustur(...) kullanır.
 */
public final class AyarDiyalogYardimcisi {

    private AyarDiyalogYardimcisi() {}

    public interface SecimDinleyicisi {
        void onSecildi(int which);
    }

    public interface MetinGirdiDinleyicisi {
        void onMetinGirildi(String metin);
    }

    public interface CokluSecimDinleyicisi {
        void onOnaylandi(boolean[] secili);
    }

    public interface OnayKontrolDinleyicisi {
        boolean onOnayla();
    }

    private static LinearLayout koyuKokOlustur(Context context, CharSequence baslik) {
        int pad16 = ArayuzYardimcisi.dpToPx(context, 16);
        int pad8 = ArayuzYardimcisi.dpToPx(context, 8);
        LinearLayout kok = new LinearLayout(context);
        kok.setOrientation(LinearLayout.VERTICAL);
        kok.setBackgroundColor(UyumYardimcisi.renkAl(context, R.color.renk_panel));
        kok.setPadding(pad16, pad16, pad16, pad16);

        if (baslik != null && baslik.length() > 0) {
            TextView tvBaslik = new TextView(context);
            tvBaslik.setText(baslik);
            tvBaslik.setTextSize(17);
            tvBaslik.setTypeface(null, Typeface.BOLD);
            tvBaslik.setTextColor(UyumYardimcisi.renkAl(context, R.color.renk_yazi_ana));
            tvBaslik.setPadding(0, 0, 0, pad8);
            kok.addView(tvBaslik);
        }
        return kok;
    }

    private static ScrollView kaydiriciSar(Context context, View icerik, int maksYukseklikDp) {
        ScrollView sv = new ScrollView(context);
        sv.addView(icerik, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = ArayuzYardimcisi.dpToPx(context, 10);
        sv.setLayoutParams(lp);
        if (maksYukseklikDp > 0) {
            int maxPx = ArayuzYardimcisi.dpToPx(context, maksYukseklikDp);
            int ekranMaks = (int) (context.getResources().getDisplayMetrics().heightPixels * 0.55f);
            sv.setMinimumHeight(0);
            if (maxPx > ekranMaks && ekranMaks > 0) {
                lp.height = ekranMaks;
            }
        }
        return sv;
    }

    public static AlertDialog koyuPencereOlustur(Context context, View kok) {
        return new AlertDialog.Builder(context).setView(kok).create();
    }

    private static AlertDialog koyuDiyalogGoster(Context context, View kok) {
        AlertDialog diyalog = koyuPencereOlustur(context, kok);
        diyalog.show();
        return diyalog;
    }

    private static AlertDialog altBarIptalVeGoster(
            Context context,
            LinearLayout kok,
            AkisSatiriLayout altBar,
            CharSequence iptalMetin,
            final AlertDialog[] diyalogRef) {
        CharSequence iptal = (iptalMetin != null && iptalMetin.length() > 0)
                ? iptalMetin
                : context.getString(R.string.iptal);
        Button btnIptal = ArayuzYardimcisi.dugmeOlustur(context, iptal, R.color.renk_yazi_ikincil, false);
        btnIptal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (diyalogRef[0] != null) diyalogRef[0].dismiss();
            }
        });
        altBar.addView(btnIptal);
        kok.addView(altBar);

        diyalogRef[0] = koyuDiyalogGoster(context, kok);
        return diyalogRef[0];
    }

    private static void secimDiyaloguIc(
            Context context,
            CharSequence baslik,
            CharSequence[] secenekler,
            int aktifIndeks,
            boolean radyoModu,
            final SecimDinleyicisi dinleyici) {
        if (context == null || secenekler == null) return;
        LinearLayout kok = koyuKokOlustur(context, baslik);

        LinearLayout liste = new LinearLayout(context);
        liste.setOrientation(LinearLayout.VERTICAL);
        int padH = ArayuzYardimcisi.dpToPx(context, 10);
        int padV = ArayuzYardimcisi.dpToPx(context, 10);
        int minH = context.getResources().getDimensionPixelSize(R.dimen.satir_min_yukseklik);
        int altBosluk = ArayuzYardimcisi.dpToPx(context, 6);

        final AlertDialog[] diyalogRef = new AlertDialog[1];
        for (int i = 0; i < secenekler.length; i++) {
            final int indeks = i;
            boolean secili = radyoModu && (i == aktifIndeks);
            TextView satir = new TextView(context);
            satir.setText(radyoModu ? ((secili ? "●  " : "○  ") + secenekler[i]) : secenekler[i]);
            satir.setTextSize(15);
            satir.setTextColor(UyumYardimcisi.renkAl(context, secili ? R.color.renk_vurgu : R.color.renk_yazi_ana));
            if (secili) {
                satir.setTypeface(null, Typeface.BOLD);
            }
            satir.setGravity(Gravity.CENTER_VERTICAL);
            satir.setMinimumHeight(minH);
            satir.setPadding(padH, padV, padH, padV);
            satir.setBackgroundResource(R.drawable.kart_arkaplan);
            satir.setClickable(true);
            satir.setFocusable(true);
            satir.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (diyalogRef[0] != null) diyalogRef[0].dismiss();
                    if (dinleyici != null) dinleyici.onSecildi(indeks);
                }
            });
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.bottomMargin = altBosluk;
            liste.addView(satir, slp);
        }

        kok.addView(kaydiriciSar(context, liste, 380));
        altBarIptalVeGoster(context, kok, new AkisSatiriLayout(context), null, diyalogRef);
    }

    /**
     * Tıklanabilir tek liste öğeli koyu seçim diyalogu açar.
     */
    public static void listeSecimDiyalogu(
            Context context,
            CharSequence baslik,
            CharSequence[] secenekler,
            final SecimDinleyicisi dinleyici) {
        secimDiyaloguIc(context, baslik, secenekler, -1, false, dinleyici);
    }

    /**
     * Radyo butonlu (Single Choice) kalıcı koyu seçim diyalogu açar.
     */
    public static void tekliSecimDiyalogu(
            Context context,
            String baslik,
            String[] secenekler,
            int aktifIndeks,
            final SecimDinleyicisi dinleyici) {
        secimDiyaloguIc(context, baslik, secenekler, aktifIndeks, true, dinleyici);
    }

    /**
     * Kullanıcıdan eylem onayı isteyen koyu onay diyalogu açar.
     */
    public static void onayDiyalogu(
            Context context,
            String baslik,
            String mesaj,
            String onayYazisi,
            final Runnable onOnaylandi) {
        bilgiVeyaEylemDiyalogu(
                context,
                baslik,
                mesaj,
                onayYazisi,
                onOnaylandi,
                null,
                null,
                context != null ? context.getString(R.string.iptal) : "");
    }

    /**
     * 1 veya 2 eylem düğmeli + iptal düğmeli genel koyu bilgi/onay diyalogu açar.
     */
    public static void bilgiVeyaEylemDiyalogu(
            Context context,
            CharSequence baslik,
            CharSequence mesaj,
            CharSequence birincilMetin,
            final Runnable onBirincil,
            CharSequence ikincilMetin,
            final Runnable onIkincil,
            CharSequence iptalMetin) {
        if (context == null) return;
        LinearLayout kok = koyuKokOlustur(context, baslik);

        if (mesaj != null && mesaj.length() > 0) {
            TextView tvMesaj = new TextView(context);
            tvMesaj.setText(mesaj);
            tvMesaj.setTextSize(14);
            tvMesaj.setTextColor(UyumYardimcisi.renkAl(context, R.color.renk_yazi_ikincil));
            tvMesaj.setPadding(0, 0, 0, ArayuzYardimcisi.dpToPx(context, 4));
            kok.addView(kaydiriciSar(context, tvMesaj, 320));
        }

        final AlertDialog[] diyalogRef = new AlertDialog[1];
        AkisSatiriLayout altBar = new AkisSatiriLayout(context);

        if (birincilMetin != null && birincilMetin.length() > 0) {
            Button btn1 = ArayuzYardimcisi.dugmeOlustur(context, birincilMetin, R.color.renk_vurgu, false);
            btn1.setTypeface(null, Typeface.BOLD);
            btn1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (diyalogRef[0] != null) diyalogRef[0].dismiss();
                    if (onBirincil != null) onBirincil.run();
                }
            });
            altBar.addView(btn1);
        }

        if (ikincilMetin != null && ikincilMetin.length() > 0) {
            Button btn2 = ArayuzYardimcisi.dugmeOlustur(context, ikincilMetin, R.color.renk_yazi_ana, false);
            btn2.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (diyalogRef[0] != null) diyalogRef[0].dismiss();
                    if (onIkincil != null) onIkincil.run();
                }
            });
            altBar.addView(btn2);
        }

        altBarIptalVeGoster(context, kok, altBar, iptalMetin, diyalogRef);
    }

    /**
     * Kullanıcıdan metin girişi alan koyu diyalog açar.
     */
    public static void metinGirdiDiyalogu(
            Context context,
            CharSequence baslik,
            CharSequence varsayilanMetin,
            CharSequence ipucu,
            final MetinGirdiDinleyicisi dinleyici) {
        if (context == null) return;
        final EditText girdi = new EditText(context);
        girdi.setTextColor(UyumYardimcisi.renkAl(context, R.color.renk_yazi_ana));
        girdi.setHintTextColor(UyumYardimcisi.renkAl(context, R.color.renk_yazi_ikincil));
        girdi.setBackgroundResource(R.drawable.kart_arkaplan);
        int pad10 = ArayuzYardimcisi.dpToPx(context, 10);
        girdi.setPadding(pad10, pad10, pad10, pad10);
        girdi.setSingleLine(true);

        if (varsayilanMetin != null) {
            girdi.setText(varsayilanMetin);
            try {
                girdi.setSelection(varsayilanMetin.length());
            } catch (Exception e) {
                LauncherLog.d("AyarDiyalogYardimcisi", "Imlec konumu ayarlanamadi: " + e.getMessage());
            }
        }
        if (ipucu != null) {
            girdi.setHint(ipucu);
        }

        ozelGorunumDiyalogu(context, baslik, girdi, context.getString(R.string.tamam), new OnayKontrolDinleyicisi() {
            @Override
            public boolean onOnayla() {
                if (dinleyici != null) {
                    String metin = girdi.getText() != null ? girdi.getText().toString().trim() : "";
                    dinleyici.onMetinGirildi(metin);
                }
                return true;
            }
        }, context.getString(R.string.iptal));
    }

    /**
     * Çoklu onay kutusu (Multi Choice) içeren koyu diyalog açar.
     */
    public static void cokluSecimDiyalogu(
            Context context,
            CharSequence baslik,
            CharSequence[] etiketler,
            boolean[] baslangicSecili,
            CharSequence onayMetin,
            final CokluSecimDinleyicisi dinleyici) {
        if (context == null || etiketler == null) return;
        final boolean[] secili = new boolean[etiketler.length];
        if (baslangicSecili != null) {
            int n = Math.min(secili.length, baslangicSecili.length);
            for (int i = 0; i < n; i++) secili[i] = baslangicSecili[i];
        }

        LinearLayout kok = koyuKokOlustur(context, baslik);
        LinearLayout liste = new LinearLayout(context);
        liste.setOrientation(LinearLayout.VERTICAL);
        int padV = ArayuzYardimcisi.dpToPx(context, 6);

        for (int i = 0; i < etiketler.length; i++) {
            final int indeks = i;
            CheckBox cb = new CheckBox(context);
            cb.setText(etiketler[i]);
            cb.setChecked(secili[i]);
            cb.setTextColor(UyumYardimcisi.renkAl(context, R.color.renk_yazi_ana));
            cb.setTextSize(14);
            cb.setPadding(padV, padV, padV, padV);
            cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    secili[indeks] = isChecked;
                }
            });
            liste.addView(cb);
        }

        kok.addView(kaydiriciSar(context, liste, 380));

        final AlertDialog[] diyalogRef = new AlertDialog[1];
        AkisSatiriLayout altBar = new AkisSatiriLayout(context);

        Button btnOnay = ArayuzYardimcisi.dugmeOlustur(
                context,
                (onayMetin != null && onayMetin.length() > 0) ? onayMetin : context.getString(R.string.tamam),
                R.color.renk_vurgu,
                false);
        btnOnay.setTypeface(null, Typeface.BOLD);
        btnOnay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (diyalogRef[0] != null) diyalogRef[0].dismiss();
                if (dinleyici != null) dinleyici.onOnaylandi(secili);
            }
        });
        altBar.addView(btnOnay);

        altBarIptalVeGoster(context, kok, altBar, null, diyalogRef);
    }

    /**
     * Özel içerik görünümü (örn. PIN girişi) saran koyu diyalog açar.
     * {@code onOnay} null değilse ve false dönerse diyalog açık kalır (doğrulama hatası).
     */
    public static AlertDialog ozelGorunumDiyalogu(
            Context context,
            CharSequence baslik,
            View icerik,
            CharSequence onayMetin,
            final OnayKontrolDinleyicisi onOnay,
            CharSequence iptalMetin) {
        if (context == null) return null;
        LinearLayout kok = koyuKokOlustur(context, baslik);

        if (icerik != null) {
            LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            icLp.bottomMargin = ArayuzYardimcisi.dpToPx(context, 12);
            kok.addView(icerik, icLp);
        }

        final AlertDialog[] diyalogRef = new AlertDialog[1];
        AkisSatiriLayout altBar = new AkisSatiriLayout(context);

        if (onayMetin != null && onayMetin.length() > 0) {
            Button btnOnay = ArayuzYardimcisi.dugmeOlustur(context, onayMetin, R.color.renk_vurgu, false);
            btnOnay.setTypeface(null, Typeface.BOLD);
            btnOnay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean kapat = (onOnay == null) || onOnay.onOnayla();
                    if (kapat && diyalogRef[0] != null) {
                        diyalogRef[0].dismiss();
                    }
                }
            });
            altBar.addView(btnOnay);
        }

        return altBarIptalVeGoster(context, kok, altBar, iptalMetin, diyalogRef);
    }
}
