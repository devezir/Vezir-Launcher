package com.vezir.launcher.depo;


import android.content.Context;
import android.content.SharedPreferences;

/**
 * Tam Ekran - Merkezi Ayar Bankası (Single Source of Truth)
 * Projedeki tüm SharedPreferences erişimlerini, anahtarlarını ve
 * sık kullanılan ayar sorgularını hiçbir yöneticiye veya Activity'ye
 * bağımlı kalmadan tek bir merkezde toplar (DRY & Temiz Mimari).
 */
public final class AyarBankasi {

    private AyarBankasi() {}

    public static final String AYARLAR_PREF = "tamekran_ayarlar";
    public static final String PREF_OZEL_ETIKET_DOSYA = "tamekran_ozel_etiketler";
    public static final String PREF_SAYAC_DOSYA = "tamekran_kullanim_sayaci";
    public static final String PREF_KILIT_DOSYA = "tamekran_uygulama_kilidi";
    public static final String PREF_AG_WIDGET_DOSYA = "tamekran_ag_widgetlari";

    public static final String AG_MODU_VARSAYILAN_LISTE = "2G,3G,4G,5G";
    public static final String AG_ACILIS_STANDART = "ayarlar";
    public static final String AG_ACILIS_RADYO_BILGISI = "radyo_bilgisi";
    public static final int AG_SIM_OTOMATIK = -1;
    public static final int AG_WIDGET_VARSAYILAN_ID = 0;

    // Anahtarlar (Kanonsal SSOT Tanımları — Bağımlılıksız Yaprak Katman)
    public static final String PREF_MASAUSTU_KILITLI = "masaustu_kilitli";
    public static final String PREF_SIMGE_BOYUTU = "simge_boyutu_olcek";
    public static final String PREF_MASAUSTU_SIMGE_BOYUTU = "masaustu_simge_boyutu_olcek";
    public static final String PREF_CEKMECE_SIMGE_BOYUTU = "cekmece_simge_boyutu_olcek";
    public static final String PREF_DOCK_SIMGE_BOYUTU = "dock_simge_boyutu_olcek";
    public static final String PREF_DOCK_SIMGE_SAYISI = "dock_simge_sayisi";
    public static final String PREF_ETIKETLERI_GOSTER = "etiketleri_goster";
    public static final String PREF_DOCK_GORUNUR = "dock_gorunur";
    public static final String PREF_DOCK_YUKSEKLIK = "dock_yuksekligi";
    public static final String PREF_DOCK_KAYDIRILABILIR = "dock_kaydirilabilir";
    public static final String PREF_KAYDIRMA_EYLEMLERI = "simge_kaydirma_eylemleri_json";
    public static final String PREF_CEKMECE_SAYDAMLIK = "cekmece_saydamlik";
    public static final String PREF_DUVAR_KAGIDI_KAYDIRMA = "duvar_kagidi_kaydirma";
    public static final String PREF_GECIS_EFEKTI = "masaustu_gecis_efekti";
    public static final String PREF_GIZLENENLER_CSV = "gizlenen_uygulamalar_csv";
    public static final String PREF_MASAUSTU_DOLGU = "masaustu_kenar_dolgusu";
    public static final String PREF_TAM_EKRAN_MODU = "tam_ekran_modu";
    public static final String PREF_SIK_KULLANILANLAR_MODU = "sik_kullanilanlar_modu";
    public static final String PREF_CEKMECE_SEKMELERI_GOSTER = "cekmece_sekmeleri_goster";
    public static final String PREF_UZUN_BASMA_OGELERI = "uzun_basma_devre_disi_ogeler";
    public static final String PREF_UZUN_BASMA_MASAUSTU = "uzun_basma_masaustu_devre_disi";
    public static final String PREF_UZUN_BASMA_CEKMECE = "uzun_basma_cekmece_devre_disi";
    public static final String PREF_MASAUSTU_MODU = "masaustu_modu";
    public static final String PREF_SAYFA_SAYISI = "masaustu_sayfa_sayisi";
    public static final String PREF_TEK_KATMAN_SAYFA_SAYISI = "masaustu_tek_katman_sayfa_sayisi";
    public static final String PREF_VARSAYILAN_SAYFA = "masaustu_varsayilan_sayfa";
    public static final String PREF_SONSUZ_KAYDIRMA = "masaustu_sonsuz_kaydirma";
    public static final String PREF_DOCK_BASLATILDI = "dock_baslatildi_v2";
    public static final String PREF_DEGISTIRME_DAMGASI = "son_degisiklik_damgasi";
    public static final int MOD_KLASIK_CIFTE_KATMAN = 0;
    public static final int MOD_TEK_KATMAN_SERP = 1;

    public static final String ANAHTAR_IZGARA_SUTUN = "izgara_sutun";
    public static final String ANAHTAR_IZGARA_SATIR = "izgara_satir";
    public static final String ANAHTAR_CEKMECE_SUTUN = "cekmece_izgara_sutun";
    public static final String ANAHTAR_CEKMECE_SATIR = "cekmece_izgara_satir";

    // Yedekleme semasi tarafindan da kullanilan ek anahtar ve varsayilan SSOT sabitleri
    public static final String ANAHTAR_AKTIF_PAKET = "aktif_simge_paketi";
    public static final String PREF_BILDIRIM_ROZETI_TURU = "bildirim_rozeti_turu";
    public static final int ROZET_SAYI = 2;
    public static final int EFEKT_STANDART = 0;
    public static final String PREF_KLASOR_SEKLI = "klasor_simge_sekli";
    public static final int KLASOR_SEKIL_YUVARLATILMIS = 0;
    public static final String PREF_SALLAMA_EYLEMI = "sallama_eylemi";
    public static final int SALLAMA_EYLEM_KAPALI = 0;
    public static final String PREF_OTOMATIK_MASAUSTUNE_EKLE = "otomatik_masaustune_ekle";
    public static final String PREF_GUVENLI_UST = "guvenli_alan_ust";
    public static final String PREF_GUVENLI_ALT = "guvenli_alan_alt";
    public static final String PREF_GUVENLI_SOL = "guvenli_alan_sol";
    public static final String PREF_GUVENLI_SAG = "guvenli_alan_sag";
    public static final String PREF_KLASOR_KAPAK_MODU_GENEL = "klasor_kapak_modu_genel";
    public static final String PREF_OZEL_KAPAK_KLASORLERI = "ozel_kapak_klasorleri_json";
    public static final String PREF_OZEL_KAPAK_KAPALI_KLASORLERI = "ozel_kapak_kapali_klasorleri_json";
    public static final String PREF_SIMGE_NORMALIZASYONU = "simge_normalizasyonu";
    public static final String PREF_SIMGE_SEKLI = "simge_adaptif_sekli";
    public static final int SIMGE_SEKIL_ORIJINAL = 0;
    public static final String PREF_HAREKET_ANA_EKRAN = "hareket_ana_ekran";
    public static final String PREF_HAREKET_GERI_TUSU = "hareket_geri_tusu";
    public static final int HAREKET_EYLEM_YOK = 0;

    public interface TestDepoSaglayici {
        SharedPreferences getAyarlar(String dosyaAdi);
        java.io.File getDosyalarDizini();
    }

    private static TestDepoSaglayici testSaglayici;

    public static void setTestSaglayici(TestDepoSaglayici saglayici) {
        testSaglayici = saglayici;
    }

    public static boolean baglamGecerliMi(Context context) {
        return context != null || testSaglayici != null;
    }

    public static java.io.File getDosyalarDizini(Context context) {
        if (testSaglayici != null) return testSaglayici.getDosyalarDizini();
        if (context == null) return null;
        java.io.File dizin = context.getExternalFilesDir(null);
        return (dizin != null) ? dizin : context.getFilesDir();
    }

    /**
     * Ortak SharedPreferences referansını döndürür.
     */
    public static SharedPreferences getAyarlar(Context context) {
        if (testSaglayici != null) return testSaglayici.getAyarlar(AYARLAR_PREF);
        if (context == null) return null;
        return context.getSharedPreferences(AYARLAR_PREF, Context.MODE_PRIVATE);
    }

    /**
     * Belirtilen isimde ayrı SharedPreferences dosyası döndürür.
     */
    public static SharedPreferences getOzelAyarlar(Context context, String dosyaAdi) {
        if (dosyaAdi == null) return null;
        if (testSaglayici != null) return testSaglayici.getAyarlar(dosyaAdi);
        if (context == null) return null;
        return context.getSharedPreferences(dosyaAdi, Context.MODE_PRIVATE);
    }

    public static long getDegisiklikDamgasi(Context context) {
        SharedPreferences sp = getAyarlar(context);
        return sp != null ? sp.getLong(PREF_DEGISTIRME_DAMGASI, 0L) : 0L;
    }

    public static void editorKaydet(SharedPreferences.Editor editor) {
        if (editor == null) return;
        if (android.os.Build.VERSION.SDK_INT >= 9) {
            editor.apply();
        } else {
            editor.commit();
        }
    }

    public static void degisiklikDamgasiGuncelle(Context context) {
        SharedPreferences sp = getAyarlar(context);
        if (sp != null) {
            editorKaydet(sp.edit().putLong(PREF_DEGISTIRME_DAMGASI, System.currentTimeMillis()));
        }
    }

    /**
     * Masaüstünün kilitli olup olmadığını döndürür.
     */
    public static boolean isMasaustuKilitli(Context context) {
        SharedPreferences sp = getAyarlar(context);
        return sp != null && sp.getBoolean(PREF_MASAUSTU_KILITLI, false);
    }

    /**
     * Masaüstü kilit durumunu değiştirir.
     */
    public static void setMasaustuKilitli(Context context, boolean kilitli) {
        SharedPreferences sp = getAyarlar(context);
        if (sp != null) {
            editorKaydet(sp.edit().putBoolean(PREF_MASAUSTU_KILITLI, kilitli));
        }
    }

    /**
     * Genel simge boyutunu yüzde ölçek cinsinden döndürür (varsayılan %100).
     */
    public static int getSimgeBoyutu(Context context) {
        SharedPreferences sp = getAyarlar(context);
        return sp != null ? sp.getInt(PREF_SIMGE_BOYUTU, 100) : 100;
    }

    public static void setSimgeBoyutu(Context context, int olcek) {
        putInt(context, PREF_SIMGE_BOYUTU, olcek);
    }

    /**
     * Masaüstü simge boyutunu yüzde ölçek cinsinden döndürür (varsayılan genel simge boyutu veya %100).
     */
    public static int getMasaustuSimgeBoyutu(Context context) {
        return getInt(context, PREF_MASAUSTU_SIMGE_BOYUTU, getSimgeBoyutu(context));
    }

    public static void setMasaustuSimgeBoyutu(Context context, int olcek) {
        putInt(context, PREF_MASAUSTU_SIMGE_BOYUTU, olcek);
    }

    /**
     * Çekmece simge boyutunu yüzde ölçek cinsinden döndürür (varsayılan genel simge boyutu veya %100).
     */
    public static int getCekmeceSimgeBoyutu(Context context) {
        return getInt(context, PREF_CEKMECE_SIMGE_BOYUTU, getSimgeBoyutu(context));
    }

    public static void setCekmeceSimgeBoyutu(Context context, int olcek) {
        putInt(context, PREF_CEKMECE_SIMGE_BOYUTU, olcek);
    }

    /**
     * Alt bar (Dock) simge boyutunu yüzde ölçek cinsinden döndürür (varsayılan genel simge boyutu veya %100).
     */
    public static int getDockSimgeBoyutu(Context context) {
        return getInt(context, PREF_DOCK_SIMGE_BOYUTU, getSimgeBoyutu(context));
    }

    public static void setDockSimgeBoyutu(Context context, int olcek) {
        putInt(context, PREF_DOCK_SIMGE_BOYUTU, olcek);
    }

    /**
     * Dock'taki simge yuva sayısını döndürür (varsayılan 4).
     */
    public static int getDockSimgeSayisi(Context context) {
        SharedPreferences sp = getAyarlar(context);
        return sp != null ? sp.getInt(PREF_DOCK_SIMGE_SAYISI, 4) : 4;
    }

    /**
     * Dock alanının görünür olup olmadığını döndürür (varsayılan true).
     */
    public static boolean isDockGorunur(Context context) {
        SharedPreferences sp = getAyarlar(context);
        return sp != null && sp.getBoolean(PREF_DOCK_GORUNUR, true);
    }

    /**
     * Alt bar (Dock) yüksekliğini dp olarak döndürür (varsayılan 72 dp).
     */
    public static int getDockYuksekligi(Context context) {
        return getInt(context, PREF_DOCK_YUKSEKLIK, 72);
    }

    public static void setDockYuksekligi(Context context, int yukseklikDp) {
        putInt(context, PREF_DOCK_YUKSEKLIK, yukseklikDp);
    }

    /**
     * Alt barın yatay kaydırılabilir olup olmadığını döndürür (varsayılan false).
     */
    public static boolean isDockKaydirilabilir(Context context) {
        return getBoolean(context, PREF_DOCK_KAYDIRILABILIR, false);
    }

    public static void setDockKaydirilabilir(Context context, boolean kaydirilabilir) {
        putBoolean(context, PREF_DOCK_KAYDIRILABILIR, kaydirilabilir);
    }

    /**
     * Uygulama etiketlerinin gösterilip gösterilmeyeceğini döndürür.
     */
    public static boolean isEtiketlerGoster(Context context) {
        SharedPreferences sp = getAyarlar(context);
        return sp != null && sp.getBoolean(PREF_ETIKETLERI_GOSTER, true);
    }

    /**
     * Masaüstü sütun sayısı (varsayılan 4, sınır 3-12).
     */
    public static int getMasaustuSutun(Context context) {
        SharedPreferences sp = getAyarlar(context);
        int deger = sp != null ? sp.getInt(ANAHTAR_IZGARA_SUTUN, 4) : 4;
        return Math.max(3, Math.min(12, deger));
    }

    /**
     * Masaüstü satır sayısı (varsayılan 6, sınır 3-12).
     */
    public static int getMasaustuSatir(Context context) {
        SharedPreferences sp = getAyarlar(context);
        int deger = sp != null ? sp.getInt(ANAHTAR_IZGARA_SATIR, 6) : 6;
        return Math.max(3, Math.min(12, deger));
    }

    /**
     * Çekmece sütun sayısı (varsayılan masaüstü sütun sayısı).
     */
    public static int getCekmeceSutun(Context context) {
        SharedPreferences sp = getAyarlar(context);
        int deger = sp != null ? sp.getInt(ANAHTAR_CEKMECE_SUTUN, getMasaustuSutun(context)) : 4;
        return Math.max(3, Math.min(12, deger));
    }

    /**
     * Çekmece satır sayısı (varsayılan masaüstü satır sayısı).
     */
    public static int getCekmeceSatir(Context context) {
        SharedPreferences sp = getAyarlar(context);
        int deger = sp != null ? sp.getInt(ANAHTAR_CEKMECE_SATIR, getMasaustuSatir(context)) : 6;
        return Math.max(3, Math.min(12, deger));
    }

    /**
     * Çekmece arka plan saydamlık yüzdesi (varsayılan 95).
     */
    public static int getCekmeceSaydamlik(Context context) {
        SharedPreferences sp = getAyarlar(context);
        return sp != null ? sp.getInt(PREF_CEKMECE_SAYDAMLIK, 95) : 95;
    }

    /**
     * Duvar kâğıdı kaydırma (wallpaper parallax) açık mı (varsayılan true).
     */
    public static boolean isDuvarKagidiKaydirma(Context context) {
        SharedPreferences sp = getAyarlar(context);
        return sp != null && sp.getBoolean(PREF_DUVAR_KAGIDI_KAYDIRMA, true);
    }

    public static boolean isCekmeceSekmeleriGoster(Context context) {
        SharedPreferences sp = getAyarlar(context);
        return sp == null || sp.getBoolean(PREF_CEKMECE_SEKMELERI_GOSTER, true);
    }

    public static java.util.Set<String> getUzunBasmaDevreDisiOgeler(Context context) {
        return getUzunBasmaDevreDisiOgeler(context, true);
    }

    public static java.util.Set<String> getUzunBasmaDevreDisiOgeler(Context context, boolean masaustuMu) {
        java.util.Set<String> sonuc = new java.util.HashSet<String>();
        SharedPreferences sp = getAyarlar(context);
        if (sp == null) return sonuc;
        String anahtar = masaustuMu ? PREF_UZUN_BASMA_MASAUSTU : PREF_UZUN_BASMA_CEKMECE;
        String csv = sp.contains(anahtar) ? sp.getString(anahtar, "") : sp.getString(PREF_UZUN_BASMA_OGELERI, "");
        if (csv != null && csv.trim().length() > 0) {
            for (String p : csv.split(",")) {
                String t = p.trim();
                if (t.length() > 0) sonuc.add(t);
            }
        }
        return sonuc;
    }

    public static void setUzunBasmaDevreDisiOgeler(Context context, java.util.Set<String> devreDisi) {
        setUzunBasmaDevreDisiOgeler(context, true, devreDisi);
    }

    public static void setUzunBasmaDevreDisiOgeler(Context context, boolean masaustuMu, java.util.Set<String> devreDisi) {
        SharedPreferences sp = getAyarlar(context);
        if (sp == null) return;
        StringBuilder sb = new StringBuilder();
        if (devreDisi != null) {
            for (String s : devreDisi) {
                if (s != null && s.trim().length() > 0) {
                    if (sb.length() > 0) sb.append(",");
                    sb.append(s.trim());
                }
            }
        }
        String anahtar = masaustuMu ? PREF_UZUN_BASMA_MASAUSTU : PREF_UZUN_BASMA_CEKMECE;
        editorKaydet(sp.edit().putString(anahtar, sb.toString()));
    }

    public static boolean uzunBasmaOgesiAktifMi(Context context, String ogeAnahtari) {
        return uzunBasmaOgesiAktifMi(context, true, ogeAnahtari);
    }

    public static boolean uzunBasmaOgesiAktifMi(Context context, boolean masaustuMu, String ogeAnahtari) {
        if (!baglamGecerliMi(context) || ogeAnahtari == null) return true;
        return !getUzunBasmaDevreDisiOgeler(context, masaustuMu).contains(ogeAnahtari);
    }

    /**
     * Gerçek Tam Ekran modunun (durum çubuğunu gizleme) açık olup olmadığını döndürür.
     */
    public static boolean isTamEkranModu(Context context) {
        SharedPreferences sp = getAyarlar(context);
        return sp != null && sp.getBoolean(PREF_TAM_EKRAN_MODU, false);
    }

    /**
     * Masaüstü düzeni modu (Klasik Çekmeceli vs Tek Katman iOS Modu).
     */
    public static int getMasaustuModu(Context context) {
        return getInt(context, PREF_MASAUSTU_MODU, MOD_KLASIK_CIFTE_KATMAN);
    }

    public static boolean isTekKatmanModu(Context context) {
        return getMasaustuModu(context) == MOD_TEK_KATMAN_SERP;
    }

    public static void setMasaustuModu(Context context, int mod) {
        putInt(context, PREF_MASAUSTU_MODU, mod);
    }

    // =========================================================================
    // GENEL TİPLİ AYAR ERİŞİM VE KAYIT METOTLARI (DRY DATA ACCESS LAYER)
    // =========================================================================

    public static boolean getBoolean(Context context, String key, boolean def) {
        SharedPreferences sp = getAyarlar(context);
        return sp != null ? sp.getBoolean(key, def) : def;
    }

    public static void putBoolean(Context context, String key, boolean val) {
        SharedPreferences sp = getAyarlar(context);
        if (sp != null) {
            editorKaydet(sp.edit().putBoolean(key, val));
        }
    }

    public static int getInt(Context context, String key, int def) {
        SharedPreferences sp = getAyarlar(context);
        return sp != null ? sp.getInt(key, def) : def;
    }

    public static void putInt(Context context, String key, int val) {
        SharedPreferences sp = getAyarlar(context);
        if (sp != null) {
            editorKaydet(sp.edit().putInt(key, val));
        }
    }

    public static String getString(Context context, String key, String def) {
        SharedPreferences sp = getAyarlar(context);
        return sp != null ? sp.getString(key, def) : def;
    }

    public static void putString(Context context, String key, String val) {
        SharedPreferences sp = getAyarlar(context);
        if (sp != null) {
            editorKaydet(sp.edit().putString(key, val));
        }
    }

    public static java.util.List<String> getStringListesi(Context context, String key) {
        String hamJson = getString(context, key, null);
        return JsonYardimcisi.jsonToStringListesi(hamJson);
    }

    public static void putStringListesi(Context context, String key, java.util.List<String> liste) {
        String json = JsonYardimcisi.stringListesiToJson(liste);
        putString(context, key, json);
    }

    public static void remove(Context context, String key) {
        SharedPreferences sp = getAyarlar(context);
        if (sp != null) {
            editorKaydet(sp.edit().remove(key));
        }
    }

    // =========================================================================
    // MOBİL AĞ MODU WİDGET AYARLARI (appWidgetId BAZLI ÇİFT SIM & MOD PROFİLİ)
    // =========================================================================

    private static final String AG_K_MODLAR = "modlar_";
    private static final String AG_K_SIM_SUB_ID = "sim_modu_";
    private static final String AG_K_SIM_SLOT = "sim_slot_";
    private static final String AG_K_SIM_ETIKET = "sim_etiket_";
    private static final String AG_K_ACILIS_HEDEFI = "acilis_hedefi_";
    private static final String AG_K_IPUCU_GOSTER = "ipucu_goster_";

    public static SharedPreferences getAgWidgetAyarlari(Context context) {
        return getOzelAyarlar(context, PREF_AG_WIDGET_DOSYA);
    }

    private static int gecerliWidgetId(int widgetId) {
        return widgetId > 0 ? widgetId : AG_WIDGET_VARSAYILAN_ID;
    }

    public static String getAgWidgetModlari(Context context, int widgetId) {
        SharedPreferences sp = getAgWidgetAyarlari(context);
        if (sp == null) return AG_MODU_VARSAYILAN_LISTE;
        int id = gecerliWidgetId(widgetId);
        String anahtar = AG_K_MODLAR + id;
        if (sp.contains(anahtar)) {
            return sp.getString(anahtar, AG_MODU_VARSAYILAN_LISTE);
        }
        if (id != AG_WIDGET_VARSAYILAN_ID) {
            return sp.getString(AG_K_MODLAR + AG_WIDGET_VARSAYILAN_ID, AG_MODU_VARSAYILAN_LISTE);
        }
        return AG_MODU_VARSAYILAN_LISTE;
    }

    public static void setAgWidgetModlari(Context context, int widgetId, String modCsv) {
        SharedPreferences sp = getAgWidgetAyarlari(context);
        if (sp == null) return;
        String deger = (modCsv == null || modCsv.trim().isEmpty()) ? AG_MODU_VARSAYILAN_LISTE : modCsv.trim();
        editorKaydet(sp.edit().putString(AG_K_MODLAR + gecerliWidgetId(widgetId), deger));
    }

    public static int getAgWidgetSimSubId(Context context, int widgetId) {
        SharedPreferences sp = getAgWidgetAyarlari(context);
        if (sp == null) return AG_SIM_OTOMATIK;
        int id = gecerliWidgetId(widgetId);
        String anahtar = AG_K_SIM_SUB_ID + id;
        if (sp.contains(anahtar)) {
            return sp.getInt(anahtar, AG_SIM_OTOMATIK);
        }
        if (id != AG_WIDGET_VARSAYILAN_ID) {
            return sp.getInt(AG_K_SIM_SUB_ID + AG_WIDGET_VARSAYILAN_ID, AG_SIM_OTOMATIK);
        }
        return AG_SIM_OTOMATIK;
    }

    public static void setAgWidgetSimSubId(Context context, int widgetId, int subId) {
        SharedPreferences sp = getAgWidgetAyarlari(context);
        if (sp == null) return;
        editorKaydet(sp.edit().putInt(AG_K_SIM_SUB_ID + gecerliWidgetId(widgetId), subId));
    }

    public static int getAgWidgetSimSlot(Context context, int widgetId) {
        SharedPreferences sp = getAgWidgetAyarlari(context);
        if (sp == null) return -1;
        int id = gecerliWidgetId(widgetId);
        String anahtar = AG_K_SIM_SLOT + id;
        if (sp.contains(anahtar)) {
            return sp.getInt(anahtar, -1);
        }
        if (id != AG_WIDGET_VARSAYILAN_ID) {
            return sp.getInt(AG_K_SIM_SLOT + AG_WIDGET_VARSAYILAN_ID, -1);
        }
        return -1;
    }

    public static void setAgWidgetSimSlot(Context context, int widgetId, int slotIndex) {
        SharedPreferences sp = getAgWidgetAyarlari(context);
        if (sp == null) return;
        editorKaydet(sp.edit().putInt(AG_K_SIM_SLOT + gecerliWidgetId(widgetId), slotIndex));
    }

    public static String getAgWidgetSimEtiketi(Context context, int widgetId) {
        SharedPreferences sp = getAgWidgetAyarlari(context);
        if (sp == null) return "";
        int id = gecerliWidgetId(widgetId);
        String anahtar = AG_K_SIM_ETIKET + id;
        if (sp.contains(anahtar)) {
            return sp.getString(anahtar, "");
        }
        if (id != AG_WIDGET_VARSAYILAN_ID) {
            return sp.getString(AG_K_SIM_ETIKET + AG_WIDGET_VARSAYILAN_ID, "");
        }
        return "";
    }

    public static void setAgWidgetSimEtiketi(Context context, int widgetId, String etiket) {
        SharedPreferences sp = getAgWidgetAyarlari(context);
        if (sp == null) return;
        editorKaydet(sp.edit().putString(AG_K_SIM_ETIKET + gecerliWidgetId(widgetId), etiket != null ? etiket.trim() : ""));
    }

    public static String getAgWidgetAcilisHedefi(Context context, int widgetId) {
        SharedPreferences sp = getAgWidgetAyarlari(context);
        if (sp == null) return AG_ACILIS_STANDART;
        int id = gecerliWidgetId(widgetId);
        String anahtar = AG_K_ACILIS_HEDEFI + id;
        if (sp.contains(anahtar)) {
            return sp.getString(anahtar, AG_ACILIS_STANDART);
        }
        if (id != AG_WIDGET_VARSAYILAN_ID) {
            return sp.getString(AG_K_ACILIS_HEDEFI + AG_WIDGET_VARSAYILAN_ID, AG_ACILIS_STANDART);
        }
        return AG_ACILIS_STANDART;
    }

    public static void setAgWidgetAcilisHedefi(Context context, int widgetId, String hedef) {
        SharedPreferences sp = getAgWidgetAyarlari(context);
        if (sp == null) return;
        String deger = AG_ACILIS_RADYO_BILGISI.equals(hedef) ? AG_ACILIS_RADYO_BILGISI : AG_ACILIS_STANDART;
        editorKaydet(sp.edit().putString(AG_K_ACILIS_HEDEFI + gecerliWidgetId(widgetId), deger));
    }

    public static boolean isAgWidgetIpucuAcik(Context context, int widgetId) {
        SharedPreferences sp = getAgWidgetAyarlari(context);
        if (sp == null) return true;
        int id = gecerliWidgetId(widgetId);
        String anahtar = AG_K_IPUCU_GOSTER + id;
        if (sp.contains(anahtar)) {
            return sp.getBoolean(anahtar, true);
        }
        if (id != AG_WIDGET_VARSAYILAN_ID) {
            return sp.getBoolean(AG_K_IPUCU_GOSTER + AG_WIDGET_VARSAYILAN_ID, true);
        }
        return true;
    }

    public static void setAgWidgetIpucuAcik(Context context, int widgetId, boolean acik) {
        SharedPreferences sp = getAgWidgetAyarlari(context);
        if (sp == null) return;
        editorKaydet(sp.edit().putBoolean(AG_K_IPUCU_GOSTER + gecerliWidgetId(widgetId), acik));
    }

    public static void agWidgetAyarlariniSil(Context context, int widgetId) {
        if (widgetId <= 0) return;
        SharedPreferences sp = getAgWidgetAyarlari(context);
        if (sp == null) return;
        editorKaydet(sp.edit()
                .remove(AG_K_MODLAR + widgetId)
                .remove(AG_K_SIM_SUB_ID + widgetId)
                .remove(AG_K_SIM_SLOT + widgetId)
                .remove(AG_K_SIM_ETIKET + widgetId)
                .remove(AG_K_ACILIS_HEDEFI + widgetId)
                .remove(AG_K_IPUCU_GOSTER + widgetId));
    }

    public static int getSayfaSayisi(Context context) {
        if (isTekKatmanModu(context)) {
            return Math.max(1, getInt(context, PREF_TEK_KATMAN_SAYFA_SAYISI, 1));
        }
        return getInt(context, PREF_SAYFA_SAYISI, 3);
    }

    public static void setSayfaSayisi(Context context, int sayisi) {
        String key = isTekKatmanModu(context) ? PREF_TEK_KATMAN_SAYFA_SAYISI : PREF_SAYFA_SAYISI;
        putInt(context, key, Math.max(1, sayisi));
    }

    public static int getVarsayilanSayfa(Context context) {
        int def = getInt(context, PREF_VARSAYILAN_SAYFA, 0);
        int max = getSayfaSayisi(context);
        return (def >= max) ? 0 : def;
    }

    public static void setVarsayilanSayfa(Context context, int sayfa) {
        putInt(context, PREF_VARSAYILAN_SAYFA, sayfa);
    }

    public static boolean getSonsuzKaydirma(Context context) {
        return getBoolean(context, PREF_SONSUZ_KAYDIRMA, false);
    }

    public static void setSonsuzKaydirma(Context context, boolean acik) {
        putBoolean(context, PREF_SONSUZ_KAYDIRMA, acik);
    }

    public static int getMaksimumDockSayisi(Context context) {
        if (isDockKaydirilabilir(context)) {
            return 25;
        }
        return getDockSimgeSayisi(context);
    }
}
