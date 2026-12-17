package com.vezir.launcher;

import com.vezir.launcher.arayuz.ArayuzYardimcisi;
import com.vezir.launcher.depo.AyarBankasi;
import com.vezir.launcher.arayuz.AyarBolumBaglayici;
import com.vezir.launcher.arayuz.AyarDurumGuncelleyici;
import com.vezir.launcher.arayuz.AyarlarOzelDiyaloglar;
import com.vezir.launcher.yardimci.DilYoneticisi;
import com.vezir.launcher.sistem.SimgePaketiYoneticisi;
import com.vezir.launcher.sistem.SistemAraclariYardimcisi;
import com.vezir.launcher.depo.YedeklemeYoneticisi;




import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

/**
 * Tam Ekran - Başlatıcı Ayarları (Nova Seviyesi Özelleştirme)
 * Saf Java, çok dilli, sıfır kütüphane bağımlılığı.
 */
public class AyarlarActivity extends Activity {

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(DilYoneticisi.uygula(newBase));
    }

    public static final String AYARLAR_PREF = AyarBankasi.AYARLAR_PREF;
    public static final String ANAHTAR_IZGARA_SUTUN = AyarBankasi.ANAHTAR_IZGARA_SUTUN;
    public static final String ANAHTAR_IZGARA_SATIR = AyarBankasi.ANAHTAR_IZGARA_SATIR;
    public static final String ANAHTAR_CEKMECE_SUTUN = AyarBankasi.ANAHTAR_CEKMECE_SUTUN;
    public static final String ANAHTAR_CEKMECE_SATIR = AyarBankasi.ANAHTAR_CEKMECE_SATIR;
    public static final String PREF_TAM_EKRAN_MODU = AyarBankasi.PREF_TAM_EKRAN_MODU;
    public static final String PREF_SIK_KULLANILANLAR_MODU = AyarBankasi.PREF_SIK_KULLANILANLAR_MODU;
    public static final int REQUEST_DOSYADAN_YEDEK = 4001;
    private static final String KEY_AKORDEON_DURUMLAR = "akordeon_acik_durumlar";

    private SharedPreferences ayarlar;
    private TextView yaziAktifPaket;
    private TextView yaziGizliSayisi;
    private Button dugmeMasaustuModu;
    private Button dugmeVarsayilanBaslatici;
    private SimgePaketiYoneticisi simgeMotoru;
    private boolean[] akordeonAcikDurumlar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ayarlar);
        android.view.ViewGroup icerikKok = (android.view.ViewGroup) findViewById(android.R.id.content);
        if (icerikKok != null && icerikKok.getChildCount() > 0) {
            ArayuzYardimcisi.sistemCubuguBosluguUygula(icerikKok.getChildAt(0));
        }

        ayarlar = AyarBankasi.getAyarlar(this);
        simgeMotoru = new SimgePaketiYoneticisi(this);

        yaziAktifPaket = (TextView) findViewById(R.id.yazi_aktif_simge_paketi);
        yaziGizliSayisi = (TextView) findViewById(R.id.yazi_gizli_sayisi);
        dugmeMasaustuModu = (Button) findViewById(R.id.dugme_masaustu_modu);
        dugmeVarsayilanBaslatici = (Button) findViewById(R.id.dugme_varsayilan_baslatici);

        boolean[] kayitliDurumlar = savedInstanceState != null
                ? savedInstanceState.getBooleanArray(KEY_AKORDEON_DURUMLAR)
                : null;
        akordeonAcikDurumlar = AyarlarOzelDiyaloglar.akordeonlariVeAramayiAyarla(this, kayitliDurumlar);
        AyarBolumBaglayici.tumBolumleriBagla(
                this,
                ayarlar,
                simgeMotoru,
                new Runnable() {
                    @Override
                    public void run() {
                        durumlariGuncelle();
                    }
                });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (akordeonAcikDurumlar != null) {
            outState.putBooleanArray(KEY_AKORDEON_DURUMLAR, akordeonAcikDurumlar);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        durumlariGuncelle();
    }

    private void durumlariGuncelle() {
        AyarDurumGuncelleyici.durumlariGuncelle(
                this,
                ayarlar,
                dugmeVarsayilanBaslatici,
                dugmeMasaustuModu,
                yaziAktifPaket,
                yaziGizliSayisi);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SistemAraclariYardimcisi.REQUEST_VARSAYILAN_BASLATICI) {
            durumlariGuncelle();
            if (SistemAraclariYardimcisi.varsayilanBaslaticiMi(this)) {
                ArayuzYardimcisi.toast(this, getString(R.string.varsayilan_baslatici_ayarlandi, getString(R.string.uygulama_adi)));
            }
            return;
        }

        if (requestCode == REQUEST_DOSYADAN_YEDEK && resultCode == RESULT_OK && data != null && data.getData() != null) {
            boolean basarili = YedeklemeYoneticisi.dosyaIcerigindenYukle(this, data.getData());
            if (basarili) {
                ArayuzYardimcisi.toast(this, getString(R.string.ayar_yedek_yuklendi_kisa));
                durumlariGuncelle();
            } else {
                ArayuzYardimcisi.toast(this, getString(R.string.yedek_gecersiz));
            }
        }
    }

    public static int getMasaustuSutunSayisi(Context context) {
        return AyarBankasi.getMasaustuSutun(context);
    }

    public static int getMasaustuSatirSayisi(Context context) {
        return AyarBankasi.getMasaustuSatir(context);
    }

    public static int getCekmeceSutunSayisi(Context context) {
        return AyarBankasi.getCekmeceSutun(context);
    }

    public static int getCekmeceSatirSayisi(Context context) {
        return AyarBankasi.getCekmeceSatir(context);
    }

    public static int getSatirSayisi(Context context) {
        return getMasaustuSatirSayisi(context);
    }
}
