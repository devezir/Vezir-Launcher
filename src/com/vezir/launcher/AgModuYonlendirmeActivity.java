package com.vezir.launcher;

import com.vezir.launcher.sistem.AgModuWidgetTemelSaglayici;
import com.vezir.launcher.sistem.AgNesliCozucu;
import com.vezir.launcher.arayuz.ArayuzYardimcisi;
import com.vezir.launcher.depo.AyarBankasi;
import com.vezir.launcher.sistem.CiftSimAgYardimcisi;
import com.vezir.launcher.yardimci.DilYoneticisi;




import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import java.util.List;

/**
 * Widget tıklamalarında Android 10+ arka plan Activity başlatma kısıtlamalarına takılmadan
 * hedef modu hesaplar, isteğe bağlı ipucu gösterir ve ilgili SIM'in ağ ayarlarını açar.
 */
public class AgModuYonlendirmeActivity extends Activity {

    public static final String EXTRA_WIDGET_ID = "ag_widget_id";
    public static final String EXTRA_HEDEF_MOD = "ag_hedef_mod";

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(DilYoneticisi.uygula(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent intent = getIntent();
        int widgetId = (intent != null)
                ? intent.getIntExtra(EXTRA_WIDGET_ID, AyarBankasi.AG_WIDGET_VARSAYILAN_ID)
                : AyarBankasi.AG_WIDGET_VARSAYILAN_ID;
        String hedefMod = (intent != null) ? intent.getStringExtra(EXTRA_HEDEF_MOD) : null;

        int subId = AyarBankasi.getAgWidgetSimSubId(this, widgetId);
        String acilisHedefi = AyarBankasi.getAgWidgetAcilisHedefi(this, widgetId);
        boolean ipucuAcik = AyarBankasi.isAgWidgetIpucuAcik(this, widgetId);

        if (hedefMod == null || hedefMod.trim().isEmpty()) {
            List<String> seciliModlar = AgNesliCozucu.seciliModlariCoz(
                    AyarBankasi.getAgWidgetModlari(this, widgetId)
            );
            String aktifNesil = CiftSimAgYardimcisi.aktifAgNesliniOku(this, subId);
            hedefMod = AgNesliCozucu.sonrakiHedefModuHesapla(seciliModlar, aktifNesil);
        }

        if (ipucuAcik) {
            String simEtiketi = AgModuWidgetTemelSaglayici.simEtiketiniCoz(this, widgetId, subId);
            String ipucu = CiftSimAgYardimcisi.hedefModIpucuMetni(this, simEtiketi, hedefMod);
            if (!ipucu.isEmpty()) {
                ArayuzYardimcisi.toastUzun(this, ipucu);
            }
        }

        boolean acildi = CiftSimAgYardimcisi.agAyarlariniAc(this, subId, acilisHedefi);
        if (!acildi) {
            ArayuzYardimcisi.toast(this, getString(R.string.ag_widget_ayar_acilamadi));
        }

        AgModuWidgetTemelSaglayici.tumAgWidgetlariniGuncelle(this);
        finish();
    }
}
