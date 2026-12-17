package com.vezir.launcher.arayuz;

import com.vezir.launcher.R;
import com.vezir.launcher.depo.UygulamaKilidiYoneticisi;
import com.vezir.launcher.sistem.SistemAraclariYardimcisi;



import android.app.Activity;
import android.graphics.Color;
import android.text.InputType;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;


/**
 * Tam Ekran - Uygulama Kilidi PIN Diyalogları (Arayüz Katmanı)
 * Veri katmanı olan UygulamaKilidiYoneticisi'nden ayrıştırılmış PIN doğrulama ve belirleme UI akışları.
 */
public final class UygulamaKilidiDiyalogu {

    private UygulamaKilidiDiyalogu() {}

    static {
        kopruyiKaydet();
    }

    public static void kopruyiKaydet() {
        SistemAraclariYardimcisi.setPinOnayIsteyici(new SistemAraclariYardimcisi.PinOnayIsteyici() {
            @Override
            public void iste(Activity activity, Runnable onBasarili) {
                pinSorgulaVeCalistir(activity, onBasarili);
            }
        });
    }

    /**
     * Kilitli bir uygulama açılırken PIN sorar ve doğrulanırsa eylemi çalıştırır.
     */
    public static void pinSorgulaVeCalistir(final Activity activity, final Runnable basariliGorev) {
        if (activity == null || basariliGorev == null) return;

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = ArayuzYardimcisi.dpToPx(activity, 20);
        layout.setPadding(pad, pad, pad, pad);

        TextView aciklama = new TextView(activity);
        aciklama.setText(activity.getString(R.string.pin_giris_aciklama));
        aciklama.setTextSize(14);
        aciklama.setTextColor(Color.WHITE);
        layout.addView(aciklama);

        final EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setGravity(Gravity.CENTER);
        input.setTextSize(22);
        input.setTextColor(Color.WHITE);
        input.setHint("••••");
        input.setHintTextColor(Color.GRAY);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, pad / 2, 0, 0);
        input.setLayoutParams(lp);
        layout.addView(input);

        AyarDiyalogYardimcisi.ozelGorunumDiyalogu(
            activity,
            activity.getString(R.string.guvenlik_kilidi_baslik),
            layout,
            activity.getString(R.string.pin_ac),
            new AyarDiyalogYardimcisi.OnayKontrolDinleyicisi() {
                @Override
                public boolean onOnayla() {
                    long kalanMs = UygulamaKilidiYoneticisi.kalanKilitlemeSuresiMs(activity);
                    if (kalanMs > 0L) {
                        long sn = Math.max(1L, (kalanMs + 999L) / 1000L);
                        ArayuzYardimcisi.toast(activity, activity.getString(R.string.pin_cok_hatali_deneme, (int) sn));
                        return false;
                    }
                    String girilen = input.getText().toString();
                    if (UygulamaKilidiYoneticisi.pinDogrula(activity, girilen)) {
                        basariliGorev.run();
                        return true;
                    } else {
                        ArayuzYardimcisi.toast(activity, activity.getString(R.string.pin_hatali));
                        return false;
                    }
                }
            },
            activity.getString(R.string.iptal)
        );
    }

    /**
     * Kullanıcı ilk defa bir uygulamayı kilitlerken veya Ayarlar'dan yeni PIN belirleme diyalogu.
     */
    public static void yeniPinBelirleDiyalogu(final Activity activity, final Runnable tamamlandiGorevi) {
        if (activity == null) return;

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = ArayuzYardimcisi.dpToPx(activity, 20);
        layout.setPadding(pad, pad, pad, pad);

        TextView aciklama = new TextView(activity);
        aciklama.setText(activity.getString(R.string.pin_yeni_aciklama));
        aciklama.setTextSize(14);
        aciklama.setTextColor(Color.WHITE);
        layout.addView(aciklama);

        final EditText input1 = new EditText(activity);
        input1.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input1.setGravity(Gravity.CENTER);
        input1.setTextSize(20);
        input1.setTextColor(Color.WHITE);
        input1.setHint(activity.getString(R.string.pin_yeni_ipucu));
        input1.setHintTextColor(Color.GRAY);
        layout.addView(input1);

        final EditText input2 = new EditText(activity);
        input2.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input2.setGravity(Gravity.CENTER);
        input2.setTextSize(20);
        input2.setTextColor(Color.WHITE);
        input2.setHint(activity.getString(R.string.pin_tekrar_ipucu));
        input2.setHintTextColor(Color.GRAY);
        layout.addView(input2);

        AyarDiyalogYardimcisi.ozelGorunumDiyalogu(
            activity,
            activity.getString(R.string.yeni_pin_baslik),
            layout,
            activity.getString(R.string.pin_kaydet),
            new AyarDiyalogYardimcisi.OnayKontrolDinleyicisi() {
                @Override
                public boolean onOnayla() {
                    String p1 = input1.getText().toString().trim();
                    String p2 = input2.getText().toString().trim();
                    if (p1.length() < 4) {
                        ArayuzYardimcisi.toast(activity, activity.getString(R.string.pin_en_az_4));
                        return false;
                    }
                    if (!p1.equals(p2)) {
                        ArayuzYardimcisi.toast(activity, activity.getString(R.string.pin_uyusmuyor));
                        return false;
                    }
                    UygulamaKilidiYoneticisi.pinBelirle(activity, p1);
                    ArayuzYardimcisi.toast(activity, activity.getString(R.string.pin_kaydedildi));
                    if (tamamlandiGorevi != null) {
                        tamamlandiGorevi.run();
                    }
                    return true;
                }
            },
            activity.getString(R.string.iptal)
        );
    }
}
