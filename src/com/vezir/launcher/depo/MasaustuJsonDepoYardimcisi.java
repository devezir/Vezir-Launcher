package com.vezir.launcher.depo;

import com.vezir.launcher.yardimci.LauncherLog;
import com.vezir.launcher.model.MasaustuKaydi;


import org.json.JSONArray;
import org.json.JSONObject;

/**
 * MasaustuModelDeposu icin JSON zarf serilestirme ve ayristirma yardimcisi (SRP).
 */
public final class MasaustuJsonDepoYardimcisi {

    private MasaustuJsonDepoYardimcisi() {}

    public static String durumdanJsonMetni(MasaustuModelDeposu.ModelDurumu durum) {
        JSONObject zarf = new JSONObject();
        try {
            zarf.put("schemaVersion", MasaustuModelDeposu.SCHEMA_VERSION);
            zarf.put("toplamSayfa", durum != null ? Math.max(1, durum.toplamSayfa) : 1);
            JSONArray v2Arr = new JSONArray();
            if (durum != null) {
                for (MasaustuKaydi k : durum.ogeler) {
                    if (k != null) {
                        v2Arr.put(k.toJsonObject());
                    }
                }
            }
            zarf.put("ogeler", v2Arr);
        } catch (Exception e) {
            LauncherLog.e("MasaustuJsonDepo", "durumdanJsonMetni serilestirme hatasi", e);
        }
        return zarf.toString();
    }

    public static MasaustuModelDeposu.ModelDurumu jsonMetnindenDurum(
            String hamJson,
            int sutun,
            int satir,
            int toplamSayfa,
            boolean tekKatman,
            int[] durumKoduCiktisi) {
        MasaustuModelDeposu.ModelDurumu durum = new MasaustuModelDeposu.ModelDurumu();
        durum.sutun = Math.max(1, sutun);
        durum.satir = Math.max(1, satir);
        durum.toplamSayfa = Math.max(1, toplamSayfa);
        durum.tekKatmanModu = tekKatman;

        int veriDurumu = MasaustuModelDeposu.VERI_DURUMU_ILK_KURULUM;
        if (hamJson != null && !hamJson.trim().isEmpty()) {
            String temiz = hamJson.trim();
            try {
                JSONArray arr = null;
                if (temiz.startsWith("{")) {
                    JSONObject zarf = new JSONObject(temiz);
                    durum.toplamSayfa = Math.max(1, zarf.optInt("toplamSayfa", durum.toplamSayfa));
                    arr = zarf.optJSONArray("ogeler");
                    if (arr == null) {
                        veriDurumu = MasaustuModelDeposu.VERI_DURUMU_BOZUK;
                    }
                } else if (temiz.startsWith("[")) {
                    arr = new JSONArray(temiz);
                } else {
                    veriDurumu = MasaustuModelDeposu.VERI_DURUMU_BOZUK;
                }
                if (arr != null) {
                    for (int i = 0; i < arr.length(); i++) {
                        MasaustuKaydi k = MasaustuKaydi.fromJsonObject(arr.optJSONObject(i));
                        if (k != null) {
                            if (k.id == null || k.id.length() == 0) {
                                k.id = k.klasorMu()
                                        ? k.bilesenKimligi
                                        : MasaustuModelDeposu.yeniIdUret("m");
                            }
                            durum.ogeler.add(k);
                        }
                    }
                    if (!durum.ogeler.isEmpty()) {
                        MasaustuModelOnarici.butunlukDogrulaVeOnar(durum);
                    }
                    veriDurumu = MasaustuModelDeposu.VERI_DURUMU_GECERLI;
                }
            } catch (Throwable t) {
                veriDurumu = MasaustuModelDeposu.VERI_DURUMU_BOZUK;
                LauncherLog.w("MasaustuJsonDepo", "Model JSON ayrıştırma hatası", t);
            }
        }
        if (durumKoduCiktisi != null && durumKoduCiktisi.length > 0) {
            durumKoduCiktisi[0] = veriDurumu;
        }
        return durum;
    }
}
