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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tam Ekran - Çok Sayfalı Masaüstü Veri Yöneticisi (CellLayout Matrix Grid)
 * Masaüstündeki uygulamaların ve klasörlerin hücre koordinatlarını (cellX, cellY) yönetir ve saklar.
 */
public class MasaustuYoneticisi {

    public static final String PREF_MASAUSTU_MODU = AyarBankasi.PREF_MASAUSTU_MODU;
    public static final int MOD_KLASIK_CIFTE_KATMAN = AyarBankasi.MOD_KLASIK_CIFTE_KATMAN;
    public static final int MOD_TEK_KATMAN_SERP = AyarBankasi.MOD_TEK_KATMAN_SERP;

    public static final int VERI_DURUMU_ILK_KURULUM = 0;
    public static final int VERI_DURUMU_GECERLI = 1;
    public static final int VERI_DURUMU_BOZUK = 2;

    public static final String PREF_SAYFA_SAYISI = "masaustu_sayfa_sayisi";
    public static final String PREF_TEK_KATMAN_SAYFA_SAYISI = "masaustu_tek_katman_sayfa_sayisi";
    public static final String PREF_VARSAYILAN_SAYFA = "masaustu_varsayilan_sayfa";
    public static final String PREF_SONSUZ_KAYDIRMA = "masaustu_sonsuz_kaydirma";
    public static final String PREF_MASAUSTU_SAYFALARI_JSON = "masaustu_sayfalari_json";
    public static final String PREF_TEK_KATMAN_SAYFALARI_JSON = "masaustu_tek_katman_sayfalari_json";

    private static final Object MASAUSTU_KILIDI = new Object();
    private static int sonYuklemeDurumu = VERI_DURUMU_ILK_KURULUM;

    public static int getSonYuklemeDurumu() {
        return sonYuklemeDurumu;
    }

    public static boolean sonVeriBozukMu() {
        return sonYuklemeDurumu == VERI_DURUMU_BOZUK;
    }

    public static int parseDurumunuSifirla() {
        int onceki = sonYuklemeDurumu;
        sonYuklemeDurumu = VERI_DURUMU_ILK_KURULUM;
        return onceki;
    }

    public static class MasaustuOgesi {
        public String paketAdi;
        public int cellX;
        public int cellY;
        public int spanX = 1;
        public int spanY = 1;

        public MasaustuOgesi(String paketAdi, int cellX, int cellY) {
            this.paketAdi = paketAdi;
            this.cellX = cellX;
            this.cellY = cellY;
            this.spanX = 1;
            this.spanY = 1;
        }

        public MasaustuOgesi(String paketAdi, int cellX, int cellY, int spanX, int spanY) {
            this.paketAdi = paketAdi;
            this.cellX = cellX;
            this.cellY = cellY;
            this.spanX = Math.max(1, spanX);
            this.spanY = Math.max(1, spanY);
        }

        public JSONObject toJsonObject() {
            JSONObject obj = new JSONObject();
            try {
                obj.put("pkg", paketAdi);
                obj.put("x", cellX);
                obj.put("y", cellY);
                obj.put("sx", spanX);
                obj.put("sy", spanY);
            } catch (Exception t) {
                LauncherLog.w("MasaustuOgesi", "toJsonObject hatası", t);
            }
            return obj;
        }

        public static MasaustuOgesi fromJson(Object jsonItem, int varsayilanSira, int sutunSayisi) {
            if (jsonItem instanceof JSONObject) {
                JSONObject obj = (JSONObject) jsonItem;
                String pkg = obj.optString("pkg", "");
                int x = obj.optInt("x", varsayilanSira % sutunSayisi);
                int y = obj.optInt("y", varsayilanSira / sutunSayisi);
                int sx = obj.optInt("sx", 1);
                int sy = obj.optInt("sy", 1);
                return new MasaustuOgesi(pkg, x, y, sx, sy);
            } else if (jsonItem instanceof String) {
                String pkg = (String) jsonItem;
                int x = varsayilanSira % sutunSayisi;
                int y = varsayilanSira / sutunSayisi;
                return new MasaustuOgesi(pkg, x, y, 1, 1);
            }
            return null;
        }
    }

    public static int getMasaustuModu(Context context) {
        return AyarBankasi.getInt(context, PREF_MASAUSTU_MODU, MOD_KLASIK_CIFTE_KATMAN);
    }

    public static boolean isTekKatmanModu(Context context) {
        return getMasaustuModu(context) == MOD_TEK_KATMAN_SERP;
    }

    public static void setMasaustuModu(Context context, int mod) {
        AyarBankasi.putInt(context, PREF_MASAUSTU_MODU, mod);
    }

    public static int getSayfaSayisi(Context context) {
        if (isTekKatmanModu(context)) {
            return Math.max(1, AyarBankasi.getInt(context, PREF_TEK_KATMAN_SAYFA_SAYISI, 1));
        }
        return AyarBankasi.getInt(context, PREF_SAYFA_SAYISI, 3);
    }

    public static void setSayfaSayisi(Context context, int sayisi) {
        String key = isTekKatmanModu(context) ? PREF_TEK_KATMAN_SAYFA_SAYISI : PREF_SAYFA_SAYISI;
        AyarBankasi.putInt(context, key, Math.max(1, sayisi));
    }

    public static int getVarsayilanSayfa(Context context) {
        int def = AyarBankasi.getInt(context, PREF_VARSAYILAN_SAYFA, 0);
        int max = getSayfaSayisi(context);
        return (def >= max) ? 0 : def;
    }

    public static void setVarsayilanSayfa(Context context, int sayfa) {
        AyarBankasi.putInt(context, PREF_VARSAYILAN_SAYFA, sayfa);
    }

    public static boolean getSonsuzKaydirma(Context context) {
        return AyarBankasi.getBoolean(context, PREF_SONSUZ_KAYDIRMA, false);
    }

    public static void setSonsuzKaydirma(Context context, boolean acik) {
        AyarBankasi.putBoolean(context, PREF_SONSUZ_KAYDIRMA, acik);
    }

    /**
     * Ham masaüstü JSON metnini ayrıştırır; geçersizse sonYuklemeDurumu = VERI_DURUMU_BOZUK işaretler.
     */
    public static Map<Integer, List<MasaustuOgesi>> sayfalariJsonAnalizEt(String hamJson, int toplamSayfa, int sutun) {
        Map<Integer, List<MasaustuOgesi>> harita = new HashMap<Integer, List<MasaustuOgesi>>();
        for (int i = 0; i < toplamSayfa; i++) {
            harita.put(i, new ArrayList<MasaustuOgesi>());
        }

        if (hamJson == null || hamJson.trim().length() == 0) {
            sonYuklemeDurumu = VERI_DURUMU_ILK_KURULUM;
            return harita;
        }

        String kirpilmis = hamJson.trim();
        if (!kirpilmis.startsWith("{") || !kirpilmis.endsWith("}")) {
            sonYuklemeDurumu = VERI_DURUMU_BOZUK;
            LauncherLog.e("MasaustuYoneticisi", "sayfalariYukle JSON yapisi gecersiz; veri ezilmesi engellendi.");
            return harita;
        }

        try {
            JSONObject anaObj = new JSONObject(kirpilmis);
            for (int i = 0; i < toplamSayfa; i++) {
                String anahtar = "sayfa_" + i;
                if (anaObj.has(anahtar)) {
                    JSONArray arr = anaObj.getJSONArray(anahtar);
                    List<MasaustuOgesi> sayfaListesi = harita.get(i);
                    for (int j = 0; j < arr.length(); j++) {
                        Object item = arr.get(j);
                        MasaustuOgesi oge = MasaustuOgesi.fromJson(item, j, sutun);
                        if (oge != null && oge.paketAdi != null && oge.paketAdi.trim().length() > 0) {
                            sayfaListesi.add(oge);
                        }
                    }
                }
            }
            sonYuklemeDurumu = VERI_DURUMU_GECERLI;
        } catch (Exception e) {
            sonYuklemeDurumu = VERI_DURUMU_BOZUK;
            LauncherLog.e("MasaustuYoneticisi", "sayfalariYukle JSON bozuk; veri ezilmesi engellendi.", e);
        }

        return harita;
    }

    /**
     * Sayfa bazlı masaüstü öğelerini koordinatlarıyla (cellX, cellY) yükler.
     * Bozuk JSON tespit edildiğinde eski veriyi karantinaya kopyalar ve VERI_DURUMU_BOZUK durumunu işaretler.
     */
    public static Map<Integer, List<MasaustuOgesi>> sayfalariYukle(Context context) {
        synchronized (MASAUSTU_KILIDI) {
            int toplamSayfa = getSayfaSayisi(context);
            int sutun = AyarBankasi.getMasaustuSutun(context);
            String jsonKey = isTekKatmanModu(context) ? PREF_TEK_KATMAN_SAYFALARI_JSON : PREF_MASAUSTU_SAYFALARI_JSON;
            String hamJson = AyarBankasi.getString(context, jsonKey, null);

            Map<Integer, List<MasaustuOgesi>> harita = sayfalariJsonAnalizEt(hamJson, toplamSayfa, sutun);
            if (sonYuklemeDurumu == VERI_DURUMU_BOZUK && context != null && hamJson != null) {
                AyarBankasi.putString(context, "karantina_" + jsonKey, hamJson);
            }
            return harita;
        }
    }

    /**
     * Sayfaları koordinatlı JSON olarak kaydeder
     */
    public static void sayfalariKaydet(Context context, Map<Integer, List<MasaustuOgesi>> harita) {
        synchronized (MASAUSTU_KILIDI) {
            try {
                JSONObject anaObj = new JSONObject();
                for (Map.Entry<Integer, List<MasaustuOgesi>> entry : harita.entrySet()) {
                    JSONArray arr = new JSONArray();
                    for (MasaustuOgesi oge : entry.getValue()) {
                        if (oge != null) {
                            arr.put(oge.toJsonObject());
                        }
                    }
                    anaObj.put("sayfa_" + entry.getKey(), arr);
                }
                String jsonKey = isTekKatmanModu(context) ? PREF_TEK_KATMAN_SAYFALARI_JSON : PREF_MASAUSTU_SAYFALARI_JSON;
                AyarBankasi.putString(context, jsonKey, anaObj.toString());
                MasaustuModelDeposu.v2ModeliniSifirla(context);
            } catch (Exception t) {
                LauncherLog.e("MasaustuYoneticisi", "sayfalariKaydet JSON yazma hatası", t);
            }
        }
    }

    /**
     * İki hücre bölgesinin (AABB) çakışıp çakışmadığını tespit eder
     */
    public static boolean hucrelerCakisiyorMu(int x1, int y1, int sx1, int sy1, int x2, int y2, int sx2, int sy2) {
        return x1 < x2 + sx2 && x1 + sx1 > x2 && y1 < y2 + sy2 && y1 + sy1 > y2;
    }

    /**
     * Belirtilen öğenin (c, r) hücresini kapsayıp kapsamadığını tespit eder
     */
    public static boolean hucreyiKapsiyorMu(MasaustuOgesi oge, int c, int r) {
        if (oge == null) return false;
        return c >= oge.cellX && c < oge.cellX + oge.spanX && r >= oge.cellY && r < oge.cellY + oge.spanY;
    }

    /**
     * Tercih edilen sayfada boş hücre arar; o sayfa doluysa diğer sayfalara bakar,
     * tüm sayfalar doluysa yeni sayfa açarak (0,0) koordinatını döner.
     * Dönüş: {hedefSayfa, cellX, cellY, yeniToplamSayfa}
     */
    public static int[] bosYerVeyaYeniSayfaBul(
            Map<Integer, List<MasaustuOgesi>> harita,
            int tercihSayfa, int toplamSayfa, int sutun, int satir) {
        int guvenliToplam = Math.max(1, toplamSayfa);
        int baslangic = Math.max(0, Math.min(guvenliToplam - 1, tercihSayfa));

        for (int offset = 0; offset < guvenliToplam; offset++) {
            int s = (baslangic + offset) % guvenliToplam;
            List<MasaustuOgesi> liste = harita != null ? harita.get(s) : null;
            for (int r = 0; r < satir; r++) {
                for (int c = 0; c < sutun; c++) {
                    boolean dolu = false;
                    if (liste != null) {
                        for (MasaustuOgesi o : liste) {
                            if (hucreyiKapsiyorMu(o, c, r)) {
                                dolu = true;
                                break;
                            }
                        }
                    }
                    if (!dolu) {
                        return new int[]{s, c, r, guvenliToplam};
                    }
                }
            }
        }
        return new int[]{guvenliToplam, 0, 0, guvenliToplam + 1};
    }
}

