package com.vezir.launcher.depo;

import com.vezir.launcher.yardimci.AramaMotoruYoneticisi;
import com.vezir.launcher.yardimci.CekmeceSiralamasi;
import com.vezir.launcher.yardimci.DockArkaPlanYoneticisi;
import com.vezir.launcher.yardimci.LauncherLog;
import com.vezir.launcher.R;
import com.vezir.launcher.yardimci.TemaYoneticisi;
import com.vezir.launcher.yardimci.YaziStiliYoneticisi;




import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FilenameFilter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Tam Ekran - Ayarları Yedekle, Geri Yükle ve Paylaş (Backup & Restore Engine)
 * Saf JSON formatında başlatıcı düzenini, widget'ları, özel simgeleri ve ayarları yedekler.
 * WhatsApp, Telegram veya Drive ile dışa aktarabilme desteği.
 * Android 2.2 - Android 17 tam uyumlu.
 */
public class YedeklemeYoneticisi {

    public static final String PREF_GIZLENENLER_CSV = AyarBankasi.PREF_GIZLENENLER_CSV;
    public static final String PREF_ETIKETLERI_GOSTER = AyarBankasi.PREF_ETIKETLERI_GOSTER;
    public static final String PREF_MASAUSTU_KILITLI = AyarBankasi.PREF_MASAUSTU_KILITLI;
    public static final String PREF_DOCK_SIMGE_SAYISI = AyarBankasi.PREF_DOCK_SIMGE_SAYISI;
    public static final String PREF_SIMGE_BOYUTU = AyarBankasi.PREF_SIMGE_BOYUTU;
    public static final String PREF_MASAUSTU_SIMGE_BOYUTU = AyarBankasi.PREF_MASAUSTU_SIMGE_BOYUTU;
    public static final String PREF_CEKMECE_SIMGE_BOYUTU = AyarBankasi.PREF_CEKMECE_SIMGE_BOYUTU;
    public static final String PREF_DOCK_SIMGE_BOYUTU = AyarBankasi.PREF_DOCK_SIMGE_BOYUTU;
    public static final String PREF_GECIS_EFEKTI = AyarBankasi.PREF_GECIS_EFEKTI;
    public static final String PREF_DOCK_GORUNUR = AyarBankasi.PREF_DOCK_GORUNUR;
    public static final String PREF_CEKMECE_SAYDAMLIK = AyarBankasi.PREF_CEKMECE_SAYDAMLIK;
    public static final String PREF_MASAUSTU_DOLGU = AyarBankasi.PREF_MASAUSTU_DOLGU;
    public static final String PREF_DUVAR_KAGIDI_KAYDIRMA = AyarBankasi.PREF_DUVAR_KAGIDI_KAYDIRMA;
    public static final String PREF_DOCK_YUKSEKLIK = AyarBankasi.PREF_DOCK_YUKSEKLIK;
    public static final String PREF_DOCK_KAYDIRILABILIR = AyarBankasi.PREF_DOCK_KAYDIRILABILIR;

    private static void atomikYaz(File hedefDosya, byte[] veri) throws Exception {
        File ebeveyn = hedefDosya.getParentFile();
        File gecici = new File(ebeveyn, hedefDosya.getName() + ".tmp");
        File yedek = new File(ebeveyn, hedefDosya.getName() + ".bak");
        if (gecici.exists()) gecici.delete();
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(gecici);
            fos.write(veri);
            fos.flush();
        } finally {
            try { if (fos != null) fos.close(); } catch (Exception e) { LauncherLog.d("YedeklemeYoneticisi", "Stream kapatma uyarisi: " + e.getMessage()); }
        }
        if (yedek.exists()) yedek.delete();
        if (hedefDosya.exists() && !hedefDosya.renameTo(yedek)) {
            gecici.delete();
            throw new java.io.IOException("Mevcut yedek korunamadi: " + hedefDosya.getName());
        }
        if (!gecici.renameTo(hedefDosya)) {
            if (yedek.exists()) yedek.renameTo(hedefDosya);
            gecici.delete();
            throw new java.io.IOException("Yedek dosyasi tasinamadi: " + hedefDosya.getName());
        }
        if (yedek.exists()) yedek.delete();
    }

    public static File yedekDosyasi(Context context) {
        File dizin = AyarBankasi.getDosyalarDizini(context);
        return new File(dizin, "VezirLauncher_Yedek.json");
    }

    public static List<String> gizlenenleriAl(Context context) {
        SharedPreferences pref = AyarBankasi.getAyarlar(context);
        String csv = pref.getString(PREF_GIZLENENLER_CSV, "");
        if (csv == null || csv.trim().length() == 0) {
            return new ArrayList<String>();
        }
        String[] parcalar = csv.split(",");
        return new ArrayList<String>(Arrays.asList(parcalar));
    }

    public static void gizlenenleriKaydet(Context context, List<String> liste) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < liste.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(liste.get(i));
        }
        SharedPreferences pref = AyarBankasi.getAyarlar(context);
        AyarBankasi.editorKaydet(pref.edit().putString(PREF_GIZLENENLER_CSV, sb.toString()));
    }

    private static final int TIP_INT = 0;
    private static final int TIP_BOOL = 1;
    private static final int TIP_STRING = 2;

    private static final class YedekAnahtari {
        final String jsonAnahtari;
        final String prefAnahtari;
        final int tip;
        final Object varsayilan;

        YedekAnahtari(String jsonAnahtari, String prefAnahtari, int tip, Object varsayilan) {
            this.jsonAnahtari = jsonAnahtari;
            this.prefAnahtari = prefAnahtari;
            this.tip = tip;
            this.varsayilan = varsayilan;
        }
    }

    private static YedekAnahtari[] yedekSemasiOlustur(SharedPreferences pref) {
        int genelSimge = pref != null ? pref.getInt(PREF_SIMGE_BOYUTU, 100) : 100;
        return new YedekAnahtari[]{
            new YedekAnahtari("izgara_sutun", AyarBankasi.ANAHTAR_IZGARA_SUTUN, TIP_INT, 4),
            new YedekAnahtari("izgara_satir", AyarBankasi.ANAHTAR_IZGARA_SATIR, TIP_INT, 6),
            new YedekAnahtari("cekmece_izgara_sutun", AyarBankasi.ANAHTAR_CEKMECE_SUTUN, TIP_INT, 4),
            new YedekAnahtari("cekmece_izgara_satir", AyarBankasi.ANAHTAR_CEKMECE_SATIR, TIP_INT, 6),
            new YedekAnahtari("aktif_simge_paketi", AyarBankasi.ANAHTAR_AKTIF_PAKET, TIP_STRING, ""),
            new YedekAnahtari(PREF_ETIKETLERI_GOSTER, PREF_ETIKETLERI_GOSTER, TIP_BOOL, true),
            new YedekAnahtari(PREF_MASAUSTU_KILITLI, PREF_MASAUSTU_KILITLI, TIP_BOOL, false),
            new YedekAnahtari(PREF_DOCK_SIMGE_SAYISI, PREF_DOCK_SIMGE_SAYISI, TIP_INT, 4),
            new YedekAnahtari(PREF_SIMGE_BOYUTU, PREF_SIMGE_BOYUTU, TIP_INT, 100),
            new YedekAnahtari(PREF_MASAUSTU_SIMGE_BOYUTU, PREF_MASAUSTU_SIMGE_BOYUTU, TIP_INT, genelSimge),
            new YedekAnahtari(PREF_CEKMECE_SIMGE_BOYUTU, PREF_CEKMECE_SIMGE_BOYUTU, TIP_INT, genelSimge),
            new YedekAnahtari(PREF_DOCK_SIMGE_BOYUTU, PREF_DOCK_SIMGE_BOYUTU, TIP_INT, genelSimge),
            new YedekAnahtari(PREF_GECIS_EFEKTI, PREF_GECIS_EFEKTI, TIP_INT, AyarBankasi.EFEKT_STANDART),
            new YedekAnahtari(TemaYoneticisi.PREF_VURGU_RENGI, TemaYoneticisi.PREF_VURGU_RENGI, TIP_INT, TemaYoneticisi.RENK_KIRMIZI),
            new YedekAnahtari(AyarBankasi.PREF_BILDIRIM_ROZETI_TURU, AyarBankasi.PREF_BILDIRIM_ROZETI_TURU, TIP_INT, AyarBankasi.ROZET_SAYI),
            new YedekAnahtari(AyarBankasi.PREF_SAYFA_SAYISI, AyarBankasi.PREF_SAYFA_SAYISI, TIP_INT, 3),
            new YedekAnahtari(AyarBankasi.PREF_SONSUZ_KAYDIRMA, AyarBankasi.PREF_SONSUZ_KAYDIRMA, TIP_BOOL, false),
            new YedekAnahtari(PREF_GIZLENENLER_CSV, PREF_GIZLENENLER_CSV, TIP_STRING, ""),
            new YedekAnahtari(AyarBankasi.PREF_MASAUSTU_MODU, AyarBankasi.PREF_MASAUSTU_MODU, TIP_INT, AyarBankasi.MOD_KLASIK_CIFTE_KATMAN),
            new YedekAnahtari(AyarBankasi.PREF_TEK_KATMAN_SAYFA_SAYISI, AyarBankasi.PREF_TEK_KATMAN_SAYFA_SAYISI, TIP_INT, 1),
            new YedekAnahtari("ozel_simgeler_atamalari_json", "ozel_simgeler_atamalari_json", TIP_STRING, "{}"),
            new YedekAnahtari(PREF_DOCK_GORUNUR, PREF_DOCK_GORUNUR, TIP_BOOL, true),
            new YedekAnahtari(KisayolYoneticisi.PREF_KISAYOLLAR, KisayolYoneticisi.PREF_KISAYOLLAR, TIP_STRING, "[]"),
            new YedekAnahtari(PREF_CEKMECE_SAYDAMLIK, PREF_CEKMECE_SAYDAMLIK, TIP_INT, 100),
            new YedekAnahtari(AramaMotoruYoneticisi.PREF_ARAMA_MOTORU, AramaMotoruYoneticisi.PREF_ARAMA_MOTORU, TIP_INT, AramaMotoruYoneticisi.MOTOR_YEREL),
            new YedekAnahtari(CekmeceSiralamasi.PREF_SIRALAMA, CekmeceSiralamasi.PREF_SIRALAMA, TIP_INT, CekmeceSiralamasi.SIRALAMA_A_TO_Z),
            new YedekAnahtari(AyarBankasi.PREF_KLASOR_SEKLI, AyarBankasi.PREF_KLASOR_SEKLI, TIP_INT, AyarBankasi.KLASOR_SEKIL_YUVARLATILMIS),
            new YedekAnahtari(AyarBankasi.PREF_SALLAMA_EYLEMI, AyarBankasi.PREF_SALLAMA_EYLEMI, TIP_INT, AyarBankasi.SALLAMA_EYLEM_KAPALI),
            new YedekAnahtari(YaziStiliYoneticisi.PREF_YAZI_STILI, YaziStiliYoneticisi.PREF_YAZI_STILI, TIP_INT, YaziStiliYoneticisi.STIL_NORMAL),
            new YedekAnahtari(YaziStiliYoneticisi.PREF_METIN_GOLGESI, YaziStiliYoneticisi.PREF_METIN_GOLGESI, TIP_BOOL, true),
            new YedekAnahtari(DockArkaPlanYoneticisi.PREF_DOCK_STILI, DockArkaPlanYoneticisi.PREF_DOCK_STILI, TIP_INT, DockArkaPlanYoneticisi.STIL_KAYAN_HAP),
            new YedekAnahtari(AyarBankasi.PREF_OTOMATIK_MASAUSTUNE_EKLE, AyarBankasi.PREF_OTOMATIK_MASAUSTUNE_EKLE, TIP_BOOL, true),
            new YedekAnahtari(PREF_MASAUSTU_DOLGU, PREF_MASAUSTU_DOLGU, TIP_INT, 1),
            new YedekAnahtari(AyarBankasi.PREF_GUVENLI_UST, AyarBankasi.PREF_GUVENLI_UST, TIP_INT, 0),
            new YedekAnahtari(AyarBankasi.PREF_GUVENLI_ALT, AyarBankasi.PREF_GUVENLI_ALT, TIP_INT, 0),
            new YedekAnahtari(AyarBankasi.PREF_GUVENLI_SOL, AyarBankasi.PREF_GUVENLI_SOL, TIP_INT, 0),
            new YedekAnahtari(AyarBankasi.PREF_GUVENLI_SAG, AyarBankasi.PREF_GUVENLI_SAG, TIP_INT, 0),
            new YedekAnahtari(PREF_DUVAR_KAGIDI_KAYDIRMA, PREF_DUVAR_KAGIDI_KAYDIRMA, TIP_BOOL, true),
            new YedekAnahtari(PREF_DOCK_YUKSEKLIK, PREF_DOCK_YUKSEKLIK, TIP_INT, 72),
            new YedekAnahtari(PREF_DOCK_KAYDIRILABILIR, PREF_DOCK_KAYDIRILABILIR, TIP_BOOL, false),
            new YedekAnahtari(AyarBankasi.PREF_KLASOR_KAPAK_MODU_GENEL, AyarBankasi.PREF_KLASOR_KAPAK_MODU_GENEL, TIP_BOOL, false),
            new YedekAnahtari(AyarBankasi.PREF_OZEL_KAPAK_KLASORLERI, AyarBankasi.PREF_OZEL_KAPAK_KLASORLERI, TIP_STRING, "[]"),
            new YedekAnahtari(AyarBankasi.PREF_OZEL_KAPAK_KAPALI_KLASORLERI, AyarBankasi.PREF_OZEL_KAPAK_KAPALI_KLASORLERI, TIP_STRING, "[]"),
            new YedekAnahtari(AyarBankasi.PREF_SIMGE_NORMALIZASYONU, AyarBankasi.PREF_SIMGE_NORMALIZASYONU, TIP_BOOL, false),
            new YedekAnahtari(AyarBankasi.PREF_SIMGE_SEKLI, AyarBankasi.PREF_SIMGE_SEKLI, TIP_INT, AyarBankasi.SIMGE_SEKIL_ORIJINAL),
            new YedekAnahtari(AyarBankasi.PREF_KAYDIRMA_EYLEMLERI, AyarBankasi.PREF_KAYDIRMA_EYLEMLERI, TIP_STRING, "{}"),
            new YedekAnahtari("ozel_kategoriler_json", "ozel_kategoriler_json", TIP_STRING, "[]"),
            new YedekAnahtari("uygulama_kategori_atamalari_json", "uygulama_kategori_atamalari_json", TIP_STRING, "{}"),
            new YedekAnahtari(AyarBankasi.PREF_DOCK_BASLATILDI, AyarBankasi.PREF_DOCK_BASLATILDI, TIP_BOOL, false),
            new YedekAnahtari(MasaustuModelDeposu.PREF_MODEL_V2_KLASIK, MasaustuModelDeposu.PREF_MODEL_V2_KLASIK, TIP_STRING, ""),
            new YedekAnahtari(MasaustuModelDeposu.PREF_MODEL_V2_TEK_KATMAN, MasaustuModelDeposu.PREF_MODEL_V2_TEK_KATMAN, TIP_STRING, ""),
            new YedekAnahtari(AyarBankasi.PREF_HAREKET_ANA_EKRAN, AyarBankasi.PREF_HAREKET_ANA_EKRAN, TIP_INT, AyarBankasi.HAREKET_EYLEM_YOK),
            new YedekAnahtari(AyarBankasi.PREF_HAREKET_GERI_TUSU, AyarBankasi.PREF_HAREKET_GERI_TUSU, TIP_INT, AyarBankasi.HAREKET_EYLEM_YOK),
            new YedekAnahtari(AyarBankasi.PREF_CEKMECE_SEKMELERI_GOSTER, AyarBankasi.PREF_CEKMECE_SEKMELERI_GOSTER, TIP_BOOL, true),
            new YedekAnahtari(AyarBankasi.PREF_UZUN_BASMA_OGELERI, AyarBankasi.PREF_UZUN_BASMA_OGELERI, TIP_STRING, ""),
            new YedekAnahtari(AyarBankasi.PREF_UZUN_BASMA_MASAUSTU, AyarBankasi.PREF_UZUN_BASMA_MASAUSTU, TIP_STRING, ""),
            new YedekAnahtari(AyarBankasi.PREF_UZUN_BASMA_CEKMECE, AyarBankasi.PREF_UZUN_BASMA_CEKMECE, TIP_STRING, "")
        };
    }

    public static boolean yedegiDogrula(JSONObject json) {
        if (json == null || json.length() == 0) return false;
        if (json.has("schemaVersion")) {
            int v = json.optInt("schemaVersion", -1);
            if (v < 1) return false;
        }
        int eslesenAnahtar = 0;
        for (YedekAnahtari a : yedekSemasiOlustur(null)) {
            if (!json.has(a.jsonAnahtari)) continue;
            eslesenAnahtar++;
            try {
                if (a.tip == TIP_INT) {
                    json.getInt(a.jsonAnahtari);
                } else if (a.tip == TIP_BOOL) {
                    json.getBoolean(a.jsonAnahtari);
                } else {
                    json.getString(a.jsonAnahtari);
                }
            } catch (Exception e) {
                return false;
            }
        }
        return eslesenAnahtar > 0;
    }

    public static boolean yedekAl(Context context) {
        try {
            SharedPreferences pref = AyarBankasi.getAyarlar(context);
            JSONObject json = new JSONObject();
            json.put("schemaVersion", 2);

            for (YedekAnahtari a : yedekSemasiOlustur(pref)) {
                if (a.tip == TIP_INT) {
                    json.put(a.jsonAnahtari, pref.getInt(a.prefAnahtari, ((Integer) a.varsayilan).intValue()));
                } else if (a.tip == TIP_BOOL) {
                    json.put(a.jsonAnahtari, pref.getBoolean(a.prefAnahtari, ((Boolean) a.varsayilan).booleanValue()));
                } else {
                    json.put(a.jsonAnahtari, pref.getString(a.prefAnahtari, (String) a.varsayilan));
                }
            }

            File dosya = yedekDosyasi(context);
            atomikYaz(dosya, json.toString(2).getBytes("UTF-8"));
            return true;
        } catch (Exception e) {
            LauncherLog.e("YedeklemeYoneticisi", "yedekAl hatasi", e);
            return false;
        }
    }

    public static boolean yedeğiYukle(Context context) {
        try {
            File dosya = yedekDosyasi(context);
            if (!dosya.exists()) return false;

            FileInputStream fis = new FileInputStream(dosya);
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis, "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String satir;
            while ((satir = reader.readLine()) != null) {
                sb.append(satir);
            }
            reader.close();

            JSONObject json = new JSONObject(sb.toString());
            if (!yedegiDogrula(json)) return false;
            SharedPreferences pref = AyarBankasi.getAyarlar(context);
            SharedPreferences.Editor editor = pref.edit();

            for (YedekAnahtari a : yedekSemasiOlustur(pref)) {
                if (!json.has(a.jsonAnahtari)) continue;
                if (a.tip == TIP_INT) {
                    editor.putInt(a.prefAnahtari, json.getInt(a.jsonAnahtari));
                } else if (a.tip == TIP_BOOL) {
                    editor.putBoolean(a.prefAnahtari, json.getBoolean(a.jsonAnahtari));
                } else {
                    editor.putString(a.prefAnahtari, json.getString(a.jsonAnahtari));
                }
            }

            if (json.has("oy") || json.length() >= 0) {
                if (!editor.commit()) {
                    return false;
                }
                AyarBankasi.degisiklikDamgasiGuncelle(context);
            }
            return true;
        } catch (Exception e) {
            LauncherLog.e("YedeklemeYoneticisi", "Yedek geri yukleme basarisiz", e);
            return false;
        }
    }

    /**
     * Dışarıdan seçilen bir JSON dosyasından yedeği doğrulayarak içe aktarır (önce doğrula, sonra üzerine yaz).
     */
    public static boolean dosyaIcerigindenYukle(Context context, Uri dosyaUri) {
        if (context == null || dosyaUri == null) return false;
        InputStream is = null;
        BufferedReader reader = null;
        try {
            is = context.getContentResolver().openInputStream(dosyaUri);
            if (is == null) return false;

            reader = new BufferedReader(new InputStreamReader(is, "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String satir;
            while ((satir = reader.readLine()) != null) {
                sb.append(satir);
            }

            String icerik = sb.toString();
            JSONObject dogrulanan = new JSONObject(icerik); // Geçerli JSON ve şema değilse yerel yedeği ezmeden durdur
            if (!yedegiDogrula(dogrulanan)) {
                return false;
            }

            File yerel = yedekDosyasi(context);
            atomikYaz(yerel, icerik.getBytes("UTF-8"));

            return yedeğiYukle(context);
        } catch (Exception e) {
            LauncherLog.e("YedeklemeYoneticisi", "dosyaIcerigindenYukle hatasi", e);
            return false;
        } finally {
            try { if (reader != null) reader.close(); } catch (Exception e) { LauncherLog.d("YedeklemeYoneticisi", "Reader kapatilamadi: " + e.getMessage()); }
            try { if (is != null) is.close(); } catch (Exception e) { LauncherLog.d("YedeklemeYoneticisi", "Stream kapatilamadi: " + e.getMessage()); }
        }
    }

    public static final class YedekKaydi {
        public final String ad;
        public final Uri uri;
        public final File dosya;
        public final boolean otomatik;
        public final long sonDegisiklik;

        public YedekKaydi(String ad, Uri uri, File dosya, boolean otomatik, long sonDegisiklik) {
            this.ad = ad;
            this.uri = uri;
            this.dosya = dosya;
            this.otomatik = otomatik;
            this.sonDegisiklik = sonDegisiklik;
        }
    }

    /**
     * Android 10+ (API 29+) MediaStore.Downloads erişimini alt API VerifyError riskinden izole eder.
     */
    private static final class Api29IndirilenlerYardimcisi {
        static Set<String> mevcutAdlariTopla(Context context) {
            Set<String> adlar = new HashSet<String>();
            if (context == null) return adlar;
            Cursor cursor = null;
            try {
                ContentResolver cr = context.getContentResolver();
                cursor = cr.query(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                        new String[]{MediaStore.MediaColumns.DISPLAY_NAME},
                        MediaStore.MediaColumns.DISPLAY_NAME + " LIKE ?",
                        new String[]{"%.json"},
                        null);
                if (cursor != null) {
                    int idx = cursor.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME);
                    while (cursor.moveToNext()) {
                        String ad = idx >= 0 ? cursor.getString(idx) : null;
                        if (ad != null) adlar.add(ad);
                    }
                }
            } catch (Exception e) {
                LauncherLog.d("YedeklemeYoneticisi", "MediaStore Downloads ad sorgusu atlandi: " + e.getMessage());
            } finally {
                if (cursor != null) {
                    try { cursor.close(); } catch (Exception e) { LauncherLog.d("YedeklemeYoneticisi", "Cursor kapatma: " + e.getMessage()); }
                }
            }
            return adlar;
        }

        static String yaz(Context context, String dosyaAdi, byte[] veri) {
            OutputStream out = null;
            try {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, dosyaAdi);
                cv.put(MediaStore.MediaColumns.MIME_TYPE, "application/json");
                cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                ContentResolver cr = context.getContentResolver();
                Uri uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) return null;
                out = cr.openOutputStream(uri);
                if (out == null) return null;
                out.write(veri);
                out.flush();
                return dosyaAdi;
            } catch (Exception e) {
                LauncherLog.e("YedeklemeYoneticisi", "MediaStore Downloads yedek yazma hatasi", e);
                return null;
            } finally {
                if (out != null) {
                    try { out.close(); } catch (Exception e) { LauncherLog.d("YedeklemeYoneticisi", "Out close: " + e.getMessage()); }
                }
            }
        }

        static List<YedekKaydi> listele(Context context) {
            List<YedekKaydi> sonuc = new ArrayList<YedekKaydi>();
            if (context == null) return sonuc;
            Cursor cursor = null;
            try {
                ContentResolver cr = context.getContentResolver();
                cursor = cr.query(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                        new String[]{
                            MediaStore.MediaColumns._ID,
                            MediaStore.MediaColumns.DISPLAY_NAME,
                            MediaStore.MediaColumns.DATE_MODIFIED
                        },
                        MediaStore.MediaColumns.DISPLAY_NAME + " LIKE ?",
                        new String[]{"%.json"},
                        MediaStore.MediaColumns.DATE_MODIFIED + " DESC");
                if (cursor != null) {
                    int idxId = cursor.getColumnIndex(MediaStore.MediaColumns._ID);
                    int idxAd = cursor.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME);
                    int idxTarih = cursor.getColumnIndex(MediaStore.MediaColumns.DATE_MODIFIED);
                    while (cursor.moveToNext()) {
                        long id = idxId >= 0 ? cursor.getLong(idxId) : -1L;
                        String ad = idxAd >= 0 ? cursor.getString(idxAd) : null;
                        long sn = idxTarih >= 0 ? cursor.getLong(idxTarih) : 0L;
                        if (id >= 0 && ad != null && ad.toLowerCase(Locale.US).endsWith(".json")) {
                            Uri uri = ContentUris.withAppendedId(MediaStore.Downloads.EXTERNAL_CONTENT_URI, id);
                            sonuc.add(new YedekKaydi(ad, uri, null, false, sn * 1000L));
                        }
                    }
                }
            } catch (Exception e) {
                LauncherLog.d("YedeklemeYoneticisi", "MediaStore Downloads listeleme atlandi: " + e.getMessage());
            } finally {
                if (cursor != null) {
                    try { cursor.close(); } catch (Exception e) { LauncherLog.d("YedeklemeYoneticisi", "Cursor close: " + e.getMessage()); }
                }
            }
            return sonuc;
        }
    }

    public static String uygulamaDosyaOneki(String uygulamaAdi) {
        if (uygulamaAdi == null) return "VezirLauncher";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < uygulamaAdi.length(); i++) {
            char ch = uygulamaAdi.charAt(i);
            if ((ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z') || (ch >= '0' && ch <= '9')) {
                sb.append(ch);
            }
        }
        return sb.length() > 0 ? sb.toString() : "VezirLauncher";
    }

    public static String yedekDosyaAdiOlustur(String onek, String tarihYyyyMmDd, Set<String> mevcutAdlar) {
        String temizOnek = uygulamaDosyaOneki(onek);
        String tarih = (tarihYyyyMmDd != null && tarihYyyyMmDd.trim().length() > 0)
                ? tarihYyyyMmDd.trim()
                : new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        for (int i = 1; i <= 99; i++) {
            String ek = (i < 10) ? ("0" + i) : String.valueOf(i);
            String aday = temizOnek + "-" + tarih + "-" + ek + ".json";
            if (mevcutAdlar == null || !mevcutAdlar.contains(aday)) {
                return aday;
            }
        }
        return temizOnek + "-" + tarih + "-" + System.currentTimeMillis() + ".json";
    }

    /**
     * Download klasörüne `<UygulamaAdi>-YYYYMMDD-XX.json` şeklinde yedek yazar.
     * Android 10+ cihazlarda Scoped Storage (MediaStore.Downloads) ile sıfır izinle çalışır.
     */
    public static String indirilenlereYedekAl(Context context) {
        if (context == null || !yedekAl(context)) return null;
        try {
            File kaynak = yedekDosyasi(context);
            byte[] veri = okuDosyaByte(kaynak);
            String appAdi = "VezirLauncher";
            try {
                appAdi = context.getString(R.string.uygulama_adi);
            } catch (Exception e) {
                LauncherLog.d("YedeklemeYoneticisi", "App adi alinamadi: " + e.getMessage());
            }
            String onek = uygulamaDosyaOneki(appAdi);
            String tarih = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());

            if (Build.VERSION.SDK_INT >= 29) {
                Set<String> mevcut = Api29IndirilenlerYardimcisi.mevcutAdlariTopla(context);
                String hedefAd = yedekDosyaAdiOlustur(onek, tarih, mevcut);
                return Api29IndirilenlerYardimcisi.yaz(context, hedefAd, veri);
            }

            File downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (downloads != null && !downloads.exists()) {
                downloads.mkdirs();
            }
            if (downloads == null || !downloads.exists() || !downloads.canWrite()) {
                downloads = AyarBankasi.getDosyalarDizini(context);
            }
            Set<String> mevcut = new HashSet<String>();
            if (downloads != null && downloads.exists()) {
                String[] dosyalar = downloads.list();
                if (dosyalar != null) {
                    Collections.addAll(mevcut, dosyalar);
                }
            }
            String hedefAd = yedekDosyaAdiOlustur(onek, tarih, mevcut);
            File hedef = new File(downloads, hedefAd);
            atomikYaz(hedef, veri);
            return hedefAd;
        } catch (Exception e) {
            LauncherLog.e("YedeklemeYoneticisi", "indirilenlereYedekAl hatasi", e);
            return null;
        }
    }

    /**
     * Download klasöründeki tüm `.json` yedeklerini yeniden eskiye listeler.
     */
    public static List<YedekKaydi> indirilenlerYedekleriniListele(Context context) {
        List<YedekKaydi> sonuc = new ArrayList<YedekKaydi>();
        if (context == null) return sonuc;
        if (Build.VERSION.SDK_INT >= 29) {
            return Api29IndirilenlerYardimcisi.listele(context);
        }
        try {
            File downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (downloads == null || !downloads.exists() || !downloads.isDirectory()) {
                return sonuc;
            }
            File[] liste = downloads.listFiles(new FilenameFilter() {
                @Override
                public boolean accept(File dir, String name) {
                    return name != null && name.toLowerCase(Locale.US).endsWith(".json");
                }
            });
            if (liste != null) {
                Arrays.sort(liste, new Comparator<File>() {
                    @Override
                    public int compare(File a, File b) {
                        return Long.compare(b.lastModified(), a.lastModified());
                    }
                });
                for (File f : liste) {
                    if (f != null && f.isFile() && f.length() > 0) {
                        sonuc.add(new YedekKaydi(f.getName(), null, f, false, f.lastModified()));
                    }
                }
            }
        } catch (Exception e) {
            LauncherLog.d("YedeklemeYoneticisi", "Indirilenler listelenemedi: " + e.getMessage());
        }
        return sonuc;
    }

    public static boolean yedekKaydindanYukle(Context context, YedekKaydi kayit) {
        if (context == null || kayit == null) return false;
        if (kayit.uri != null) {
            return dosyaIcerigindenYukle(context, kayit.uri);
        }
        if (kayit.otomatik && kayit.dosya != null) {
            return OtomatikYedeklemeYoneticisi.otoYedektenGeriYukle(context, kayit.dosya);
        }
        if (kayit.dosya != null && kayit.dosya.exists()) {
            try {
                byte[] veri = okuDosyaByte(kayit.dosya);
                JSONObject dogrulanan = new JSONObject(new String(veri, "UTF-8"));
                if (!yedegiDogrula(dogrulanan)) return false;
                File yerel = yedekDosyasi(context);
                atomikYaz(yerel, veri);
                return yedeğiYukle(context);
            } catch (Exception e) {
                LauncherLog.e("YedeklemeYoneticisi", "yedekKaydindanYukle hatasi", e);
                return false;
            }
        }
        return false;
    }

    private static byte[] okuDosyaByte(File dosya) throws Exception {
        FileInputStream fis = new FileInputStream(dosya);
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        try {
            byte[] buf = new byte[4096];
            int len;
            while ((len = fis.read(buf)) > 0) {
                baos.write(buf, 0, len);
            }
            return baos.toByteArray();
        } finally {
            try { fis.close(); } catch (Exception e) { LauncherLog.d("YedeklemeYoneticisi", "Yedek akisi kapatilamadi: " + e.getMessage()); }
        }
    }
}

