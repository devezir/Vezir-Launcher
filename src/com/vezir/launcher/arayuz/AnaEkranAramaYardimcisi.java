package com.vezir.launcher.arayuz;

import com.vezir.launcher.yardimci.AramaMotoruYoneticisi;
import com.vezir.launcher.yardimci.BasitMetinDinleyici;
import com.vezir.launcher.yardimci.GuvenliNiyetYardimcisi;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;


/**
 * AnaEkranActivity cekmece arama cubugu, web/Play Store hizli aramalari ve sesli arama baglayicisi (SRP).
 */
public final class AnaEkranAramaYardimcisi {

    public interface AramaDegisimDinleyicisi {
        void onAramaMetniDegisti(String temizMetin, boolean cekmeceAcik);
        void onSesliAramaTiklandi();
        void onCekmeceKapatTiklandi();
    }

    private AnaEkranAramaYardimcisi() {}

    public static void aramaVeCekmeceKontrolleriniBagla(
            final Activity activity,
            final EditText girdiArama,
            final LinearLayout panelTumUygulamalar,
            final View barHizliAramaKisayollari,
            Button dugmeAraGoogle,
            Button dugmeAraPlay,
            View btnSesCekmece,
            Button dugmeCekmeceKapat,
            final AramaDegisimDinleyicisi dinleyici) {
        if (activity == null) return;

        if (dugmeAraGoogle != null) {
            dugmeAraGoogle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String aranan = girdiArama != null ? girdiArama.getText().toString().trim() : "";
                    if (aranan.length() > 0) {
                        AramaMotoruYoneticisi.webAramasiBaslat(activity, aranan);
                    }
                }
            });
        }

        if (dugmeAraPlay != null) {
            dugmeAraPlay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String aranan = girdiArama != null ? girdiArama.getText().toString().trim() : "";
                    if (aranan.length() > 0) {
                        Intent market = new Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=" + Uri.encode(aranan)));
                        if (!GuvenliNiyetYardimcisi.baslat(activity, market)) {
                            GuvenliNiyetYardimcisi.baslat(activity,
                                    new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/search?q=" + Uri.encode(aranan))));
                        }
                    }
                }
            });
        }

        if (btnSesCekmece != null) {
            btnSesCekmece.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (dinleyici != null) dinleyici.onSesliAramaTiklandi();
                }
            });
        }

        if (dugmeCekmeceKapat != null) {
            dugmeCekmeceKapat.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (dinleyici != null) dinleyici.onCekmeceKapatTiklandi();
                }
            });
        }

        if (girdiArama != null) {
            girdiArama.addTextChangedListener(new BasitMetinDinleyici() {
                @Override
                protected void onMetinDegisti(String raw) {
                    String metin = raw.trim();
                    boolean cekmeceAcik = panelTumUygulamalar != null && panelTumUygulamalar.getVisibility() == View.VISIBLE;
                    if (barHizliAramaKisayollari != null) {
                        barHizliAramaKisayollari.setVisibility(metin.length() > 0 ? View.VISIBLE : View.GONE);
                    }
                    if (dinleyici != null) {
                        dinleyici.onAramaMetniDegisti(metin, cekmeceAcik);
                    }
                }
            });
        }
    }
}
