package com.tamekran.launcher.sistem;


import com.tamekran.launcher.*;
import com.tamekran.launcher.R;
import com.tamekran.launcher.arayuz.*;
import com.tamekran.launcher.depo.*;
import com.tamekran.launcher.model.*;
import com.tamekran.launcher.yardimci.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Tam Ekran - Mobil Ağ Nesli Çözümleyici ve Döngü Hesaplayıcı.
 * Android UI/Context bağımlılığı olmadan ağ tipi sabitlerini 2G/3G/4G/5G nesline
 * çevirir, kullanıcı mod seçimini doğrular ve sıradaki hedef modu hesaplar.
 */
public final class AgNesliCozucu {

    private AgNesliCozucu() {}

    public static final String NESIL_2G = "2G";
    public static final String NESIL_3G = "3G";
    public static final String NESIL_4G = "4G";
    public static final String NESIL_5G = "5G";
    public static final String NESIL_BILINMIYOR = "—";

    private static final List<String> KANONIK_SIRA = Collections.unmodifiableList(
            Arrays.asList(NESIL_2G, NESIL_3G, NESIL_4G, NESIL_5G)
    );

    /**
     * TelephonyManager / NetworkInfo ağ türü tamsayısını nesil etiketine dönüştürür.
     * API 8-36+ uyumu için üst SDK sabitleri (LTE_CA=19, NR=20 vb.) sayısal olarak tanımlıdır.
     */
    public static String agTurundenNesilCoz(int networkType) {
        switch (networkType) {
            case 1:  // GPRS
            case 2:  // EDGE
            case 4:  // CDMA
            case 7:  // 1xRTT
            case 11: // IDEN
            case 16: // GSM
                return NESIL_2G;
            case 3:  // UMTS
            case 5:  // EVDO_0
            case 6:  // EVDO_A
            case 8:  // HSDPA
            case 9:  // HSUPA
            case 10: // HSPA
            case 12: // EVDO_B
            case 14: // EHRPD
            case 15: // HSPAP
            case 17: // TD_SCDMA
                return NESIL_3G;
            case 13: // LTE
            case 18: // IWLAN
            case 19: // LTE_CA
                return NESIL_4G;
            case 20: // NR (5G)
                return NESIL_5G;
            default:
                return NESIL_BILINMIYOR;
        }
    }

    /**
     * Virgülle ayrılmış mod listesini kanonik sıra (2G, 3G, 4G, 5G) ve tekrarsız biçimde çözer.
     * Geçerli mod sayısı 2'den azsa güvenli varsayılan (2G,3G,4G,5G) döner.
     */
    public static List<String> seciliModlariCoz(String hamCsv) {
        List<String> cozulmus = modlariTemizleVeSirala(hamCsv);
        if (cozulmus.size() < 2) {
            return new ArrayList<String>(KANONIK_SIRA);
        }
        return cozulmus;
    }

    /**
     * Verilen mod listesinin en az 2 geçerli ve farklı ağ nesli içerip içermediğini denetler.
     */
    public static boolean seciliModlarGecerliMi(List<String> modlar) {
        if (modlar == null) return false;
        Set<String> gecerli = new LinkedHashSet<String>();
        for (String m : modlar) {
            String temiz = nesilNormalizeEt(m);
            if (temiz != null) {
                gecerli.add(temiz);
            }
        }
        return gecerli.size() >= 2;
    }

    /**
     * Mod listesini kanonik sırada virgülle ayrılmış metne çevirir.
     */
    public static String modListesiniCsvYap(List<String> modlar) {
        Set<String> secilenSet = new LinkedHashSet<String>();
        if (modlar != null) {
            for (String m : modlar) {
                String temiz = nesilNormalizeEt(m);
                if (temiz != null) {
                    secilenSet.add(temiz);
                }
            }
        }
        List<String> sirali = new ArrayList<String>();
        for (String aday : KANONIK_SIRA) {
            if (secilenSet.contains(aday)) {
                sirali.add(aday);
            }
        }
        if (sirali.size() < 2) {
            return AyarBankasi.AG_MODU_VARSAYILAN_LISTE;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sirali.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(sirali.get(i));
        }
        return sb.toString();
    }

    /**
     * Aktif nesle göre seçili modlar içindeki sıradaki hedef modu hesaplar.
     * Aktif nesil seçili listede değilse ilk seçili hedefi döndürür.
     */
    public static String sonrakiHedefModuHesapla(List<String> seciliModlar, String mevcutNesil) {
        List<String> liste = (seciliModlar != null && seciliModlar.size() >= 2)
                ? seciliModlariCoz(modListesiniCsvYap(seciliModlar))
                : new ArrayList<String>(KANONIK_SIRA);

        String aktif = nesilNormalizeEt(mevcutNesil);
        if (aktif != null) {
            int idx = liste.indexOf(aktif);
            if (idx >= 0) {
                return liste.get((idx + 1) % liste.size());
            }
        }
        return liste.get(0);
    }

    /**
     * Widget üzerinde gösterilecek kısa geçiş özeti metnini üretir (örn. 2G↔5G, 2G/3G/4G, 2G–5G).
     */
    public static String gecisOzetiOlustur(List<String> seciliModlar) {
        List<String> liste = (seciliModlar != null && seciliModlar.size() >= 2)
                ? seciliModlariCoz(modListesiniCsvYap(seciliModlar))
                : new ArrayList<String>(KANONIK_SIRA);

        if (liste.size() == 2) {
            return liste.get(0) + "↔" + liste.get(1);
        }
        if (liste.size() == 3) {
            return liste.get(0) + "/" + liste.get(1) + "/" + liste.get(2);
        }
        return liste.get(0) + "–" + liste.get(liste.size() - 1);
    }

    /**
     * Açılış hedefi ayarını yalnızca izin verilen sabitlerden birine normalleştirir.
     */
    public static String acilisHedefiniNormalizeEt(String hedef) {
        if (AyarBankasi.AG_ACILIS_RADYO_BILGISI.equals(hedef)) {
            return AyarBankasi.AG_ACILIS_RADYO_BILGISI;
        }
        return AyarBankasi.AG_ACILIS_STANDART;
    }

    /**
     * Ağ nesli için koyu tema uyumlu vurgu rengi döndürür.
     */
    public static int nesilRengiAl(String nesil) {
        if (NESIL_5G.equals(nesil)) return 0xFF00E5FF;
        if (NESIL_4G.equals(nesil)) return 0xFF42A5F5;
        if (NESIL_3G.equals(nesil)) return 0xFF66BB6A;
        if (NESIL_2G.equals(nesil)) return 0xFFFFB300;
        return 0xFF90A4AE;
    }

    private static List<String> modlariTemizleVeSirala(String hamCsv) {
        if (hamCsv == null || hamCsv.trim().isEmpty()) {
            return new ArrayList<String>();
        }
        Set<String> set = new LinkedHashSet<String>();
        String[] parcalar = hamCsv.split(",");
        for (String parca : parcalar) {
            String temiz = nesilNormalizeEt(parca);
            if (temiz != null) {
                set.add(temiz);
            }
        }
        List<String> sirali = new ArrayList<String>();
        for (String aday : KANONIK_SIRA) {
            if (set.contains(aday)) {
                sirali.add(aday);
            }
        }
        return sirali;
    }

    private static String nesilNormalizeEt(String ham) {
        if (ham == null) return null;
        String u = ham.trim().toUpperCase(Locale.US);
        if (NESIL_2G.equals(u)) return NESIL_2G;
        if (NESIL_3G.equals(u)) return NESIL_3G;
        if (NESIL_4G.equals(u)) return NESIL_4G;
        if (NESIL_5G.equals(u)) return NESIL_5G;
        return null;
    }
}
