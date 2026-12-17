package com.tamekran.launcher.depo;


import com.tamekran.launcher.*;
import com.tamekran.launcher.R;
import com.tamekran.launcher.arayuz.*;
import com.tamekran.launcher.model.*;
import com.tamekran.launcher.sistem.*;
import com.tamekran.launcher.yardimci.*;
import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Tam Ekran - Klasör Veri Modelleri ve Salt-Okunur Okuyucu
 * Canlı tüm yazma/düzenleme işlemleri tek doğruluk kaynağı olarak {@link MasaustuModelDeposu} üzerinden yürütülür.
 */
public class KlasorYoneticisi {

    public static final int CIKARIM_BASARISIZ = 0;
    public static final int CIKARIM_NORMAL = 1;
    public static final int CIKARIM_VE_COZULDU = 2;
    public static final int CIKARIM_VE_SILINDI = 3;

    private static final String PREF_KLASORLER = "tamekran_klasorler_json";
    private static final Object KLASOR_KILIDI = new Object();

    public static class KlasorBilgisi {
        public String id;
        public String ad;
        public List<String> paketler = new ArrayList<String>();

        public KlasorBilgisi(String id, String ad) {
            this.id = id;
            this.ad = ad;
        }
    }

    /**
     * V1 göçü ve proje uyumlu salt-okunur okuma için kayıtlı klasör listesini yükler.
     */
    public static List<KlasorBilgisi> klasorleriYukle(Context context) {
        if (!AyarBankasi.baglamGecerliMi(context)) return new ArrayList<KlasorBilgisi>();
        synchronized (KLASOR_KILIDI) {
            List<KlasorBilgisi> liste = new ArrayList<KlasorBilgisi>();
            SharedPreferences sp = AyarBankasi.getAyarlar(context);
            String hamJson = sp.getString(PREF_KLASORLER, "[]");

            try {
                JSONArray arr = new JSONArray(hamJson);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    KlasorBilgisi k = new KlasorBilgisi(obj.getString("id"), obj.getString("ad"));
                    k.paketler = JsonYardimcisi.jsonArrayToStringListesi(obj.optJSONArray("paketler"));
                    liste.add(k);
                }
            } catch (Exception t) {
                LauncherLog.w("KlasorYoneticisi", "klasorleriYukle JSON okuma hatası", t);
            }
            return liste;
        }
    }
}
