package com.vezir.launcher.depo;

import com.vezir.launcher.model.KlasorOzet;
import com.vezir.launcher.yardimci.LauncherLog;
import com.vezir.launcher.model.MasaustuKaydi;
import com.vezir.launcher.model.OgeTuru;
import com.vezir.launcher.model.SuruklemeVerisi;
import com.vezir.launcher.model.UygulamaBilgisi;




import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.provider.MediaStore;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tam Ekran - Tek Doğruluk Kaynağı (SSOT) ve Atomik İşlem Motoru (ModelWriter)
 * AOSP Launcher3 / Nova Launcher mimarisine uygun olarak tüm Masaüstü, Dock ve Klasör
 * öğelerini benzersiz kimlik (id) ve kapsayıcı (container) modeliyle tek kilitte yönetir.
 */
public class MasaustuModelDeposu {

    public static final String PREF_MODEL_V2_KLASIK = "masaustu_model_v2_json";
    public static final String PREF_MODEL_V2_TEK_KATMAN = "masaustu_tek_katman_model_v2_json";
    public static final int SCHEMA_VERSION = 2;
    public static final int MAKS_SAYFA_SAYISI = 9;

    public static final int VERI_DURUMU_ILK_KURULUM = 0;
    public static final int VERI_DURUMU_GECERLI = 1;
    public static final int VERI_DURUMU_BOZUK = 2;

    private static final Object MODEL_KILIDI = new Object();
    private static final AtomicLong ID_SAYACI = new AtomicLong(1);
    private static int sonYuklemeDurumu = VERI_DURUMU_ILK_KURULUM;
    private static volatile Runnable klasorOnbellekTemizleyici;

    public static void setKlasorOnbellekTemizleyici(Runnable temizleyici) {
        klasorOnbellekTemizleyici = temizleyici;
    }

    private static void klasorOnbelleginiTemizle() {
        Runnable r = klasorOnbellekTemizleyici;
        if (r != null) {
            r.run();
        }
    }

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

    /**
     * Bellekte tutulan ve birim testlerde doğrudan kullanılabilen tekil model durumu.
     */
    public static class ModelDurumu {
        public final List<MasaustuKaydi> ogeler = new ArrayList<MasaustuKaydi>();
        public int toplamSayfa = 1;
        public int sutun = 4;
        public int satir = 6;
        public int dockLimit = 5;
        public boolean tekKatmanModu = false;

        public MasaustuKaydi idIleBul(String id) {
            if (id == null || id.length() == 0) return null;
            for (MasaustuKaydi k : ogeler) {
                if (id.equals(k.id)) return k;
            }
            return null;
        }

        public MasaustuKaydi masaustundeBul(int sayfa, String bilesenKimligi) {
            if (bilesenKimligi == null) return null;
            for (MasaustuKaydi k : ogeler) {
                if (k.masaustundeMi() && k.sayfa == sayfa
                        && UygulamaBilgisi.bilesenEslesiyorMu(k.bilesenKimligi, bilesenKimligi)) {
                    return k;
                }
            }
            return null;
        }

        public MasaustuKaydi docktaBul(String bilesenKimligi) {
            if (bilesenKimligi == null) return null;
            for (MasaustuKaydi k : ogeler) {
                if (k.docktaMi() && UygulamaBilgisi.bilesenEslesiyorMu(k.bilesenKimligi, bilesenKimligi)) {
                    return k;
                }
            }
            return null;
        }

        public MasaustuKaydi klasorKaydiBul(String klasorId) {
            if (klasorId == null) return null;
            String hedef = "klasor:" + klasorId;
            for (MasaustuKaydi k : ogeler) {
                if (k.klasorMu() && (klasorId.equals(k.id) || hedef.equals(k.id) || hedef.equals(k.bilesenKimligi))) {
                    return k;
                }
            }
            return null;
        }

        public MasaustuKaydi klasordeBul(String klasorId, String bilesenKimligi) {
            if (klasorId == null || bilesenKimligi == null) return null;
            for (MasaustuKaydi k : ogeler) {
                if (klasorId.equals(k.container)
                        && UygulamaBilgisi.bilesenEslesiyorMu(k.bilesenKimligi, bilesenKimligi)) {
                    return k;
                }
            }
            return null;
        }

        public List<MasaustuKaydi> sayfaOgeleri(int sayfa) {
            List<MasaustuKaydi> sonuc = new ArrayList<MasaustuKaydi>();
            for (MasaustuKaydi k : ogeler) {
                if (k.masaustundeMi() && k.sayfa == sayfa) {
                    sonuc.add(k);
                }
            }
            return sonuc;
        }

        public List<MasaustuKaydi> klasorOgeleri(String klasorId) {
            List<MasaustuKaydi> sonuc = new ArrayList<MasaustuKaydi>();
            if (klasorId == null) return sonuc;
            for (MasaustuKaydi k : ogeler) {
                if (klasorId.equals(k.container)) {
                    sonuc.add(k);
                }
            }
            Collections.sort(sonuc, new Comparator<MasaustuKaydi>() {
                @Override
                public int compare(MasaustuKaydi a, MasaustuKaydi b) {
                    return Integer.compare(a.sayfa, b.sayfa);
                }
            });
            return sonuc;
        }

        public List<MasaustuKaydi> dockOgeleri() {
            List<MasaustuKaydi> sonuc = new ArrayList<MasaustuKaydi>();
            for (MasaustuKaydi k : ogeler) {
                if (k.docktaMi()) {
                    sonuc.add(k);
                }
            }
            Collections.sort(sonuc, new Comparator<MasaustuKaydi>() {
                @Override
                public int compare(MasaustuKaydi a, MasaustuKaydi b) {
                    return Integer.compare(a.sayfa, b.sayfa);
                }
            });
            return sonuc;
        }

        public boolean masaustuBosMu() {
            for (MasaustuKaydi k : ogeler) {
                if (k != null && k.masaustundeMi()) {
                    return false;
                }
            }
            return true;
        }

        public List<KlasorOzet> klasorOzetleri() {
            List<KlasorOzet> sonuc = new ArrayList<KlasorOzet>();
            for (MasaustuKaydi k : ogeler) {
                if (k != null && k.klasorMu()) {
                    String kId = k.getKlasorId();
                    String ad = (k.etiket != null && k.etiket.length() > 0) ? k.etiket : "Klasör";
                    KlasorOzet ozet = new KlasorOzet(kId, ad);
                    for (MasaustuKaydi ic : klasorOgeleri(kId)) {
                        if (ic != null && ic.bilesenKimligi != null) {
                            ozet.paketler.add(ic.bilesenKimligi);
                        }
                    }
                    sonuc.add(ozet);
                }
            }
            return sonuc;
        }

        public KlasorOzet klasorOzetiBul(String klasorId) {
            if (klasorId == null) return null;
            MasaustuKaydi klasor = klasorKaydiBul(klasorId);
            if (klasor == null) return null;
            String kId = klasor.getKlasorId();
            String ad = (klasor.etiket != null && klasor.etiket.length() > 0) ? klasor.etiket : "Klasör";
            KlasorOzet ozet = new KlasorOzet(kId, ad);
            for (MasaustuKaydi ic : klasorOgeleri(kId)) {
                if (ic != null && ic.bilesenKimligi != null) {
                    ozet.paketler.add(ic.bilesenKimligi);
                }
            }
            return ozet;
        }
    }

    public static String yeniIdUret(String onek) {
        return (onek != null ? onek : "item") + "_" + System.currentTimeMillis() + "_" + ID_SAYACI.getAndIncrement();
    }

    public static int sayfaEkle(Context context) {
        if (!AyarBankasi.baglamGecerliMi(context)) return -1;
        synchronized (MODEL_KILIDI) {
            ModelDurumu durum = yukle(context);
            int yeniIndeks = sayfaEkleBellek(durum);
            if (yeniIndeks >= 0) {
                kaydetDahili(context, durum);
                AyarBankasi.degisiklikDamgasiGuncelle(context);
            }
            return yeniIndeks;
        }
    }

    public static int sayfaEkleBellek(ModelDurumu durum) {
        return MasaustuMutasyonYardimcisi.sayfaEkleBellek(durum);
    }

    public static boolean sayfaSil(Context context, int silinecekSayfa) {
        if (!AyarBankasi.baglamGecerliMi(context)) return false;
        synchronized (MODEL_KILIDI) {
            ModelDurumu durum = yukle(context);
            int eskiVarsayilan = AyarBankasi.getVarsayilanSayfa(context);
            if (!sayfaSilBellek(durum, silinecekSayfa)) {
                return false;
            }
            kaydetDahili(context, durum);
            int yeniVarsayilan = varsayilanSayfaSilmeSonrasi(eskiVarsayilan, silinecekSayfa, durum.toplamSayfa);
            AyarBankasi.setVarsayilanSayfa(context, yeniVarsayilan);
            AyarBankasi.degisiklikDamgasiGuncelle(context);
            klasorOnbelleginiTemizle();
            return true;
        }
    }

    public static boolean sayfaSilBellek(ModelDurumu durum, int silinecekSayfa) {
        return MasaustuMutasyonYardimcisi.sayfaSilBellek(durum, silinecekSayfa);
    }

    public static boolean sayfaSirasiDegistir(Context context, int kaynak, int hedef) {
        if (!AyarBankasi.baglamGecerliMi(context)) return false;
        synchronized (MODEL_KILIDI) {
            ModelDurumu durum = yukle(context);
            int eskiVarsayilan = AyarBankasi.getVarsayilanSayfa(context);
            if (!sayfaSirasiDegistirBellek(durum, kaynak, hedef)) {
                return false;
            }
            kaydetDahili(context, durum);
            AyarBankasi.setVarsayilanSayfa(context, varsayilanSayfaTakasSonrasi(eskiVarsayilan, kaynak, hedef));
            AyarBankasi.degisiklikDamgasiGuncelle(context);
            klasorOnbelleginiTemizle();
            return true;
        }
    }

    public static boolean sayfaSirasiDegistirBellek(ModelDurumu durum, int kaynak, int hedef) {
        return MasaustuMutasyonYardimcisi.sayfaSirasiDegistirBellek(durum, kaynak, hedef);
    }

    public static int varsayilanSayfaSilmeSonrasi(int mevcutVarsayilan, int silinecekSayfa, int yeniToplamSayfa) {
        return MasaustuMutasyonYardimcisi.varsayilanSayfaSilmeSonrasi(mevcutVarsayilan, silinecekSayfa, yeniToplamSayfa);
    }

    public static int varsayilanSayfaTakasSonrasi(int mevcutVarsayilan, int kaynak, int hedef) {
        return MasaustuMutasyonYardimcisi.varsayilanSayfaTakasSonrasi(mevcutVarsayilan, kaynak, hedef);
    }

    private static String getModelPrefKey(boolean tekKatman) {
        return tekKatman ? PREF_MODEL_V2_TEK_KATMAN : PREF_MODEL_V2_KLASIK;
    }

    /**
     * Eski yedekleme geri yüklendiğinde V2 önbelleğini sıfırlar ki eski verilerden temiz göç yapılsın.
     */
    public static void v2ModeliniSifirla(Context context) {
        if (!AyarBankasi.baglamGecerliMi(context)) return;
        synchronized (MODEL_KILIDI) {
            SharedPreferences sp = AyarBankasi.getAyarlar(context);
            AyarBankasi.editorKaydet(sp.edit()
                    .remove(PREF_MODEL_V2_KLASIK)
                    .remove(PREF_MODEL_V2_TEK_KATMAN));
        }
    }

    public static ModelDurumu yukle(Context context) {
        synchronized (MODEL_KILIDI) {
            ModelDurumu durum = new ModelDurumu();
            if (!AyarBankasi.baglamGecerliMi(context)) {
                sonYuklemeDurumu = VERI_DURUMU_ILK_KURULUM;
                return durum;
            }

            durum.tekKatmanModu = AyarBankasi.isTekKatmanModu(context);
            durum.toplamSayfa = AyarBankasi.getSayfaSayisi(context);
            durum.sutun = AyarBankasi.getMasaustuSutun(context);
            durum.satir = AyarBankasi.getMasaustuSatir(context);
            durum.dockLimit = AyarBankasi.getMaksimumDockSayisi(context);

            SharedPreferences sp = AyarBankasi.getAyarlar(context);
            String modelKey = getModelPrefKey(durum.tekKatmanModu);
            String hamV2 = (sp != null) ? sp.getString(modelKey, null) : null;

            ModelDurumu okunan = jsonMetnindenDurum(
                    hamV2, durum.sutun, durum.satir, durum.toplamSayfa, durum.tekKatmanModu);
            okunan.dockLimit = durum.dockLimit;
            if (sonYuklemeDurumu == VERI_DURUMU_BOZUK && sp != null && hamV2 != null) {
                AyarBankasi.editorKaydet(sp.edit().putString("karantina_" + modelKey, hamV2));
            }
            return okunan;
        }
    }

    /**
     * ModelDurumu içindeki öğeleri versiyonlu JSON zarfına serileştirir (DRY SSOT).
     */
    public static String durumdanJsonMetni(ModelDurumu durum) {
        return MasaustuJsonDepoYardimcisi.durumdanJsonMetni(durum);
    }

    /**
     * Versiyonlu JSON zarfından ({"schemaVersion":2,...}) veya eski çıplak [...] V2 dizisinden
     * ModelDurumu üretir ve bütünlük onarımını uygular. Bozuk JSON'da karantina durumu işaretler.
     */
    public static ModelDurumu jsonMetnindenDurum(
            String hamJson,
            int sutun,
            int satir,
            int toplamSayfa,
            boolean tekKatman) {
        int[] durumKodu = new int[1];
        ModelDurumu durum = MasaustuJsonDepoYardimcisi.jsonMetnindenDurum(
                hamJson, sutun, satir, toplamSayfa, tekKatman, durumKodu);
        sonYuklemeDurumu = durumKodu[0];
        return durum;
    }

    private static void kaydetDahili(Context context, ModelDurumu durum) {
        if (!AyarBankasi.baglamGecerliMi(context) || durum == null) return;
        try {
            int maxSayfa = Math.max(1, durum.toplamSayfa);
            for (MasaustuKaydi k : durum.ogeler) {
                if (k != null && k.masaustundeMi() && k.sayfa + 1 > maxSayfa) {
                    maxSayfa = k.sayfa + 1;
                }
            }
            durum.toplamSayfa = maxSayfa;
            String modelKey = getModelPrefKey(durum.tekKatmanModu);
            String sayfaSayisiKey = durum.tekKatmanModu
                    ? AyarBankasi.PREF_TEK_KATMAN_SAYFA_SAYISI
                    : AyarBankasi.PREF_SAYFA_SAYISI;

            SharedPreferences sp = AyarBankasi.getAyarlar(context);
            if (sp == null) return;
            AyarBankasi.editorKaydet(sp.edit()
                    .putString(modelKey, durumdanJsonMetni(durum))
                    .putInt(sayfaSayisiKey, maxSayfa));
        } catch (Exception t) {
            LauncherLog.e("MasaustuModelDeposu", "kaydetDahili hatası", t);
        }
    }

    public static boolean isDockBaslatildi(Context context) {
        if (!AyarBankasi.baglamGecerliMi(context)) return false;
        if (AyarBankasi.getBoolean(context, AyarBankasi.PREF_DOCK_BASLATILDI, false)) {
            return true;
        }
        return !yukle(context).dockOgeleri().isEmpty();
    }

    public static boolean docktaVarMi(Context context, String bilesenKimligi) {
        if (!AyarBankasi.baglamGecerliMi(context) || bilesenKimligi == null) return false;
        return yukle(context).docktaBul(bilesenKimligi) != null;
    }

    public static boolean dockKaydet(Context context, final List<String> paketler) {
        if (!AyarBankasi.baglamGecerliMi(context)) return false;
        final int limit = AyarBankasi.getMaksimumDockSayisi(context);
        boolean ok = modelMutasyonuCalistir(context, new ModelMutasyonu() {
            @Override
            public boolean uygula(ModelDurumu durum) {
                for (int i = durum.ogeler.size() - 1; i >= 0; i--) {
                    if (durum.ogeler.get(i).docktaMi()) {
                        durum.ogeler.remove(i);
                    }
                }
                int sira = 0;
                if (paketler != null) {
                    for (String pkg : paketler) {
                        if (sira >= limit) break;
                        if (pkg == null || pkg.trim().isEmpty()) continue;
                        durum.ogeler.add(new MasaustuKaydi(
                                OgeTuru.klasorMu(pkg) ? pkg : yeniIdUret("h"),
                                MasaustuKaydi.turBelirle(pkg),
                                pkg,
                                "",
                                MasaustuKaydi.CONTAINER_DOCK,
                                sira, sira, 0, 1, 1));
                        sira++;
                    }
                }
                dockSiralariniNormalizeEt(durum);
                butunlukDogrulaVeOnar(durum);
                return true;
            }
        });
        AyarBankasi.putBoolean(context, AyarBankasi.PREF_DOCK_BASLATILDI, true);
        return ok;
    }

    public static List<String> dockVarsayilanlariniKur(Context context, List<UygulamaBilgisi> tumUygulamalar) {
        return MasaustuMutasyonYardimcisi.dockVarsayilanlariniKur(context, tumUygulamalar);
    }

    // =========================================================================
    // ATOMİK İŞLEMLER (PHASE 2 - MODELWRITER TRANSACTIONS)
    // =========================================================================

    /**
     * İki öğeyi tek bir atomik işlemde yeni klasörde birleştirir.
     * Sürüklenen öğe masaüstünden, dock'tan veya başka bir klasörden gelmişse
     * eski konumunda ASLA kopya bırakmaz; yalnızca container alanı güncellenir.
     */
    public static String klasorOlusturVeBirlestir(
            Context context,
            final String hedefItemId,
            final int hedefSayfa,
            final String hedefKimlik,
            final SuruklemeVerisi veri,
            final String klasorAdi) {
        if (veri == null || veri.app == null) return null;
        return modelIdMutasyonuCalistir(context, new ModelIdMutasyonu() {
            @Override
            public String uygula(ModelDurumu durum) {
                return klasorOlusturVeBirlestirBellek(
                        durum, hedefItemId, hedefSayfa, hedefKimlik,
                        veri.itemId, veri.app.getBilesenKimligi(),
                        veri.kaynakTuru, veri.kaynakSayfa, veri.kaynakKlasorId, klasorAdi);
            }
        });
    }

    /**
     * Saf Java (JVM birim testleri için de doğrudan çağrılabilir) atomik klasör oluşturma işlemi.
     */
    public static String klasorOlusturVeBirlestirBellek(
            ModelDurumu durum,
            String hedefItemId,
            int hedefSayfa,
            String hedefKimlik,
            String suruklenenItemId,
            String suruklenenKimlik,
            int kaynakTuru,
            int kaynakSayfa,
            String kaynakKlasorId,
            String klasorAdi) {
        return MasaustuKlasorDeposu.klasorOlusturVeBirlestirBellek(
                durum, hedefItemId, hedefSayfa, hedefKimlik,
                suruklenenItemId, suruklenenKimlik, kaynakTuru, kaynakSayfa, kaynakKlasorId, klasorAdi);
    }

    /**
     * Sürüklenen öğeyi mevcut bir klasöre atomik olarak taşır.
     */
    public static boolean klasoreOgeTasi(
            Context context,
            final String hedefKlasorId,
            final SuruklemeVerisi veri) {
        if (hedefKlasorId == null || veri == null || veri.app == null) return false;
        return modelMutasyonuCalistir(context, new ModelMutasyonu() {
            @Override
            public boolean uygula(ModelDurumu durum) {
                return klasoreOgeTasiBellek(
                        durum, hedefKlasorId,
                        veri.itemId, veri.app.getBilesenKimligi(),
                        veri.kaynakTuru, veri.kaynakSayfa, veri.kaynakKlasorId);
            }
        });
    }

    public static boolean klasoreOgeTasiBellek(
            ModelDurumu durum,
            String hedefKlasorId,
            String suruklenenItemId,
            String suruklenenKimlik,
            int kaynakTuru,
            int kaynakSayfa,
            String kaynakKlasorId) {
        return MasaustuKlasorDeposu.klasoreOgeTasiBellek(
                durum, hedefKlasorId, suruklenenItemId, suruklenenKimlik,
                kaynakTuru, kaynakSayfa, kaynakKlasorId);
    }

    /**
     * Öğeyi masaüstü hücresine atomik olarak taşır veya yerleştirir (aynı sayfa, sayfalar arası, dock'tan, klasörden, çekmeceden).
     */
    public static boolean masaustuneOgeTasi(
            Context context,
            final SuruklemeVerisi veri,
            final int hedefSayfa,
            final int targetX,
            final int targetY) {
        if (veri == null || veri.app == null) return false;
        return modelMutasyonuCalistir(context, new ModelMutasyonu() {
            @Override
            public boolean uygula(ModelDurumu durum) {
                return masaustuneOgeTasiBellek(
                        durum, veri.itemId, veri.app.getBilesenKimligi(),
                        veri.kaynakTuru, veri.kaynakSayfa, veri.kaynakKlasorId,
                        hedefSayfa, targetX, targetY, veri.spanX, veri.spanY);
            }
        });
    }

    public static boolean masaustuneOgeTasiBellek(
            ModelDurumu durum,
            String suruklenenItemId,
            String suruklenenKimlik,
            int kaynakTuru,
            int kaynakSayfa,
            String kaynakKlasorId,
            int hedefSayfa,
            int targetX,
            int targetY,
            int spanX,
            int spanY) {
        return MasaustuMutasyonYardimcisi.masaustuneOgeTasiBellek(
                durum, suruklenenItemId, suruklenenKimlik, kaynakTuru, kaynakSayfa,
                kaynakKlasorId, hedefSayfa, targetX, targetY, spanX, spanY);
    }

    /**
     * Yalnızca tek bir öğeyi (öncelikle benzersiz itemId ile) masaüstünden, dock'tan veya klasörden kaldırır.
     * Aynı uygulamanın aynı sayfadaki diğer kısayollarına DOKUNMAZ.
     */
    public static boolean ogeKaldir(
            Context context,
            final String itemId,
            final int kaynakTuru,
            final int kaynakSayfa,
            final String bilesenKimligi) {
        return modelMutasyonuCalistir(context, new ModelMutasyonu() {
            @Override
            public boolean uygula(ModelDurumu durum) {
                return ogeKaldirBellek(durum, itemId, kaynakTuru, kaynakSayfa, bilesenKimligi);
            }
        });
    }

    public static boolean ogeKaldirBellek(
            ModelDurumu durum,
            String itemId,
            int kaynakTuru,
            int kaynakSayfa,
            String bilesenKimligi) {
        return MasaustuMutasyonYardimcisi.ogeKaldirBellek(durum, itemId, kaynakTuru, kaynakSayfa, bilesenKimligi);
    }

    /**
     * Öğeyi Alt Bar'a (Dock) atomik olarak taşır veya sıralar.
     * Masaüstünde aynı uygulamanın 2. bir kısayolu varsa onu asla silmez.
     */
    public static boolean dockaOgeTasi(Context context, SuruklemeVerisi veri, int hedefPozisyon) {
        if (!AyarBankasi.baglamGecerliMi(context) || veri == null || veri.app == null) return false;
        synchronized (MODEL_KILIDI) {
            ModelDurumu durum = yukle(context);
            boolean basari = dockaOgeTasiBellek(
                    durum,
                    veri.itemId,
                    veri.app.getBilesenKimligi(),
                    veri.kaynakTuru,
                    veri.kaynakSayfa,
                    veri.kaynakKlasorId,
                    hedefPozisyon
            );
            if (basari) {
                kaydetDahili(context, durum);
                klasorOnbelleginiTemizle();
            }
            return basari;
        }
    }

    public static boolean dockaOgeTasiBellek(
            ModelDurumu durum,
            String suruklenenItemId,
            String bilesenKimligi,
            int kaynakTuru,
            int kaynakSayfa,
            String kaynakKlasorId,
            int hedefPozisyon) {
        return MasaustuMutasyonYardimcisi.dockaOgeTasiBellek(
                durum, suruklenenItemId, bilesenKimligi, kaynakTuru, kaynakSayfa, kaynakKlasorId, hedefPozisyon);
    }

    private static void dockSiralariniNormalizeEt(ModelDurumu durum) {
        MasaustuModelOnarici.dockSiralariniNormalizeEt(durum);
    }

    /**
     * Uygulama cihazdan tamamen kaldırıldığında (ACTION_PACKAGE_REMOVED) masaüstü, dock ve klasörlerdeki
     * tüm kopyaları tek atomik işlemde temizler ve etkilenen klasörleri çözer/siler.
     */
    public static boolean paketTumKopyalariSil(Context context, String paketAdi) {
        if (!AyarBankasi.baglamGecerliMi(context) || paketAdi == null) return false;
        synchronized (MODEL_KILIDI) {
            ModelDurumu durum = yukle(context);
            boolean degisti = paketTumKopyalariSilBellek(durum, paketAdi);
            if (degisti) {
                kaydetDahili(context, durum);
                klasorOnbelleginiTemizle();
            }
            return degisti;
        }
    }

    public static boolean paketTumKopyalariSilBellek(ModelDurumu durum, String paketAdi) {
        return MasaustuMutasyonYardimcisi.paketTumKopyalariSilBellek(durum, paketAdi);
    }

    /**
     * Silinen bir öğeyi (veya klasörü) Geri Al işlemiyle eski konumuna geri yükler.
     * Aynı sayfadaki aynı uygulamanın diğer kısayollarını ASLA silmez.
     */
    public static boolean ogeGeriYukle(
            Context context,
            int kaynakTuru,
            int kaynakSayfa,
            String paketAdi,
            int cellX,
            int cellY,
            int spanX,
            int spanY,
            String klasorAdi,
            List<String> klasorPaketleri) {
        if (!AyarBankasi.baglamGecerliMi(context) || paketAdi == null) return false;
        synchronized (MODEL_KILIDI) {
            ModelDurumu durum = yukle(context);
            boolean basari = ogeGeriYukleBellek(
                    durum, kaynakTuru, kaynakSayfa, paketAdi,
                    cellX, cellY, spanX, spanY, klasorAdi, klasorPaketleri);
            if (basari) {
                kaydetDahili(context, durum);
                klasorOnbelleginiTemizle();
            }
            return basari;
        }
    }

    public static boolean ogeGeriYukleBellek(
            ModelDurumu durum,
            int kaynakTuru,
            int kaynakSayfa,
            String paketAdi,
            int cellX,
            int cellY,
            int spanX,
            int spanY,
            String klasorAdi,
            List<String> klasorPaketleri) {
        return MasaustuMutasyonYardimcisi.ogeGeriYukleBellek(
                durum, kaynakTuru, kaynakSayfa, paketAdi, cellX, cellY, spanX, spanY, klasorAdi, klasorPaketleri);
    }

    static MasaustuKaydi bulSuruklenenKayit(
            ModelDurumu durum,
            String itemId,
            String bilesenKimligi,
            int kaynakTuru,
            int kaynakSayfa,
            String kaynakKlasorId) {
        if (itemId != null && itemId.length() > 0) {
            MasaustuKaydi byId = durum.idIleBul(itemId);
            if (byId != null) return byId;
        }
        if (kaynakTuru == SuruklemeVerisi.KAYNAK_MASAUSTU) {
            MasaustuKaydi ayniSayfa = durum.masaustundeBul(kaynakSayfa, bilesenKimligi);
            if (ayniSayfa != null) return ayniSayfa;
            // Bayat kaynakSayfa durumunda tüm masaüstü sayfalarında ara (hayalet kalmasını önler)
            for (MasaustuKaydi k : durum.ogeler) {
                if (k.masaustundeMi() && UygulamaBilgisi.bilesenEslesiyorMu(k.bilesenKimligi, bilesenKimligi)) {
                    return k;
                }
            }
        } else if (kaynakTuru == SuruklemeVerisi.KAYNAK_DOCK) {
            return durum.docktaBul(bilesenKimligi);
        } else if (kaynakTuru == SuruklemeVerisi.KAYNAK_KLASOR && kaynakKlasorId != null) {
            return durum.klasordeBul(kaynakKlasorId, bilesenKimligi);
        }
        return null;
    }

    private static void masaustundenTumEslesenleriKaldir(ModelDurumu durum, String bilesenKimligi) {
        MasaustuModelOnarici.masaustundenTumEslesenleriKaldir(durum, bilesenKimligi);
    }

    /**
     * Bir klasörde 1 öğe kaldıysa otomatik çözer (klasörün hücresine geri koyar),
     * 0 öğe kaldıysa klasörü tamamen siler.
     */
    public static void klasorKucultmeKontrolu(ModelDurumu durum, String klasorId) {
        MasaustuModelOnarici.klasorKucultmeKontrolu(durum, klasorId);
    }

    /**
     * Model Bütünlük Değişmezi (Invariant Gate):
     * - Benzersiz itemId garantisi
     * - Masaüstünde aynı sayfada hücre çakışması varsa boş hücreye onarım
     * - Klasörün kendi içine girmesini engelleme
     */
    public static void butunlukDogrulaVeOnar(ModelDurumu durum) {
        MasaustuModelOnarici.butunlukDogrulaVeOnar(durum);
    }

    private static int[] ilkBosHucreBul(List<MasaustuKaydi> yerlesen, int sutun, int satir, int sx, int sy) {
        return MasaustuModelOnarici.ilkBosHucreBul(yerlesen, sutun, satir, sx, sy);
    }

    public interface ModelMutasyonu {
        boolean uygula(ModelDurumu durum);
    }

    private interface ModelIdMutasyonu {
        String uygula(ModelDurumu durum);
    }

    public static boolean modelMutasyonuCalistir(Context context, ModelMutasyonu islem) {
        if (!AyarBankasi.baglamGecerliMi(context) || islem == null) return false;
        synchronized (MODEL_KILIDI) {
            ModelDurumu durum = yukle(context);
            if (islem.uygula(durum)) {
                kaydetDahili(context, durum);
                klasorOnbelleginiTemizle();
                return true;
            }
            return false;
        }
    }

    private static String modelIdMutasyonuCalistir(Context context, ModelIdMutasyonu islem) {
        if (!AyarBankasi.baglamGecerliMi(context) || islem == null) return null;
        synchronized (MODEL_KILIDI) {
            ModelDurumu durum = yukle(context);
            String sonuc = islem.uygula(durum);
            if (sonuc != null) {
                kaydetDahili(context, durum);
                klasorOnbelleginiTemizle();
            }
            return sonuc;
        }
    }

    public static String bosKlasorOlustur(Context context, final int sayfa, final String klasorAdi) {
        return modelIdMutasyonuCalistir(context, new ModelIdMutasyonu() {
            @Override
            public String uygula(ModelDurumu durum) {
                return bosKlasorOlusturBellek(durum, sayfa, klasorAdi);
            }
        });
    }

    public static String bosKlasorOlusturBellek(ModelDurumu durum, int sayfa, String klasorAdi) {
        return MasaustuKlasorDeposu.bosKlasorOlusturBellek(durum, sayfa, klasorAdi);
    }

    public static boolean klasorAdiDegistir(Context context, final String klasorId, final String yeniAd) {
        if (klasorId == null || yeniAd == null || yeniAd.trim().length() == 0) return false;
        return modelMutasyonuCalistir(context, new ModelMutasyonu() {
            @Override
            public boolean uygula(ModelDurumu durum) {
                return klasorAdiDegistirBellek(durum, klasorId, yeniAd);
            }
        });
    }

    public static boolean klasorAdiDegistirBellek(ModelDurumu durum, String klasorId, String yeniAd) {
        return MasaustuKlasorDeposu.klasorAdiDegistirBellek(durum, klasorId, yeniAd);
    }

    public static boolean klasoreUygulamaEkle(Context context, final String klasorId, final String bilesenKimligi) {
        if (klasorId == null || bilesenKimligi == null) return false;
        return modelMutasyonuCalistir(context, new ModelMutasyonu() {
            @Override
            public boolean uygula(ModelDurumu durum) {
                return klasoreUygulamaEkleBellek(durum, klasorId, bilesenKimligi);
            }
        });
    }

    public static boolean klasoreUygulamaEkleBellek(ModelDurumu durum, String klasorId, String bilesenKimligi) {
        return MasaustuKlasorDeposu.klasoreUygulamaEkleBellek(durum, klasorId, bilesenKimligi);
    }

    public static boolean klasoruSilVeMasaustuneDok(Context context, final String klasorId) {
        if (klasorId == null) return false;
        return modelMutasyonuCalistir(context, new ModelMutasyonu() {
            @Override
            public boolean uygula(ModelDurumu durum) {
                return klasoruSilVeMasaustuneDokBellek(durum, klasorId);
            }
        });
    }

    public static boolean klasoruSilVeMasaustuneDokBellek(ModelDurumu durum, String klasorId) {
        return MasaustuKlasorDeposu.klasoruSilVeMasaustuneDokBellek(durum, klasorId);
    }

    public static int klasordenUygulamaCikar(Context context, final String klasorId, final String bilesenKimligi) {
        if (!AyarBankasi.baglamGecerliMi(context) || klasorId == null || bilesenKimligi == null) {
            return MasaustuKlasorDeposu.CIKARIM_BASARISIZ;
        }
        synchronized (MODEL_KILIDI) {
            ModelDurumu durum = yukle(context);
            int sonuc = klasordenUygulamaCikarBellek(durum, klasorId, bilesenKimligi);
            if (sonuc != MasaustuKlasorDeposu.CIKARIM_BASARISIZ) {
                kaydetDahili(context, durum);
                klasorOnbelleginiTemizle();
            }
            return sonuc;
        }
    }

    public static int klasordenUygulamaCikarBellek(ModelDurumu durum, String klasorId, String bilesenKimligi) {
        return MasaustuKlasorDeposu.klasordenUygulamaCikarBellek(durum, klasorId, bilesenKimligi);
    }

    public static String klasorOlusturVeCokluEkle(Context context, final int sayfa, final String klasorAdi, final List<String> bilesenKimlikleri) {
        if (bilesenKimlikleri == null || bilesenKimlikleri.isEmpty()) return null;
        return modelIdMutasyonuCalistir(context, new ModelIdMutasyonu() {
            @Override
            public String uygula(ModelDurumu durum) {
                return klasorOlusturVeCokluEkleBellek(durum, sayfa, klasorAdi, bilesenKimlikleri);
            }
        });
    }

    /**
     * Masaüstüne herhangi bir bileşeni (dahili araç, uygulama, kısayol) tek yazıcı V2 modeli
     * üzerinden ekler; tercih edilen sayfada yer yoksa sonraki sayfalara veya yeni sayfaya taşır.
     */
    public static boolean masaustuneOgeEkle(
            Context context,
            final int sayfa,
            final String bilesenKimligi,
            final int spanX,
            final int spanY) {
        if (bilesenKimligi == null || bilesenKimligi.trim().isEmpty()) return false;
        return modelMutasyonuCalistir(context, new ModelMutasyonu() {
            @Override
            public boolean uygula(ModelDurumu durum) {
                return masaustuneOgeEkleBellek(durum, sayfa, bilesenKimligi, spanX, spanY);
            }
        });
    }

    public static boolean masaustuneOgeEkleBellek(
            ModelDurumu durum,
            int sayfa,
            String bilesenKimligi,
            int spanX,
            int spanY) {
        return MasaustuMutasyonYardimcisi.masaustuneOgeEkleBellek(durum, sayfa, bilesenKimligi, spanX, spanY);
    }

    public static String klasorOlusturVeCokluEkleBellek(ModelDurumu durum, int sayfa, String klasorAdi, List<String> bilesenKimlikleri) {
        return MasaustuKlasorDeposu.klasorOlusturVeCokluEkleBellek(durum, sayfa, klasorAdi, bilesenKimlikleri);
    }

    /**
     * Bir klasörü ve içindeki tüm öğeleri V2 modelden atomik olarak siler.
     */
    public static boolean klasorSil(Context context, final String klasorId) {
        if (klasorId == null) return false;
        return modelMutasyonuCalistir(context, new ModelMutasyonu() {
            @Override
            public boolean uygula(ModelDurumu durum) {
                return klasorSilBellek(durum, klasorId);
            }
        });
    }

    public static boolean klasorSilBellek(ModelDurumu durum, String klasorId) {
        return MasaustuKlasorDeposu.klasorSilBellek(durum, klasorId);
    }

    /**
     * Öğeyi belirtilen sayfada doğrudan verilen (cellX, cellY) koordinatına yerleştirir (V2 Tek Yazıcı).
     */
    public static boolean masaustuneOgeEkle(
            Context context,
            final int sayfa,
            final String bilesenKimligi,
            final int cellX,
            final int cellY,
            final int spanX,
            final int spanY) {
        if (bilesenKimligi == null || bilesenKimligi.trim().isEmpty()) return false;
        return modelMutasyonuCalistir(context, new ModelMutasyonu() {
            @Override
            public boolean uygula(ModelDurumu durum) {
                return masaustuneOgeEkleBellek(durum, sayfa, bilesenKimligi, cellX, cellY, spanX, spanY);
            }
        });
    }

    public static boolean masaustuneOgeEkleBellek(
            ModelDurumu durum,
            int sayfa,
            String bilesenKimligi,
            int cellX,
            int cellY,
            int spanX,
            int spanY) {
        return MasaustuMutasyonYardimcisi.masaustuneOgeEkleBellek(
                durum, sayfa, bilesenKimligi, cellX, cellY, spanX, spanY);
    }

    /**
     * Izgara boyutu değiştiğinde sınırların dışına çıkan öğeleri güvenli sınırlara çeker (V2 Tek Yazıcı).
     */
    public static boolean izgaraSinirlariniUyarla(Context context, final int yeniSutun, final int yeniSatir) {
        if (!AyarBankasi.baglamGecerliMi(context) || yeniSutun < 3 || yeniSatir < 3) return false;
        return modelMutasyonuCalistir(context, new ModelMutasyonu() {
            @Override
            public boolean uygula(ModelDurumu durum) {
                return izgaraSinirlariniUyarlaBellek(durum, yeniSutun, yeniSatir);
            }
        });
    }

    public static boolean izgaraSinirlariniUyarlaBellek(ModelDurumu durum, int yeniSutun, int yeniSatir) {
        return MasaustuYerlesimYardimcisi.izgaraSinirlariniUyarlaBellek(durum, yeniSutun, yeniSatir);
    }

    /**
     * Tek Katmanlı Mod (iOS / MIUI Tarzı): tüm görünür uygulamaları V2 model sayfalarına serper.
     */
    public static boolean tumUygulamalariMasaustuneSerp(
            Context context,
            final List<UygulamaBilgisi> uygulamalar) {
        if (!AyarBankasi.baglamGecerliMi(context) || uygulamalar == null || uygulamalar.isEmpty()) {
            return false;
        }
        final List<String> gizliListesi = YedeklemeYoneticisi.gizlenenleriAl(context);
        return modelMutasyonuCalistir(context, new ModelMutasyonu() {
            @Override
            public boolean uygula(ModelDurumu durum) {
                return tumUygulamalariMasaustuneSerpBellek(durum, uygulamalar, gizliListesi);
            }
        });
    }

    public static boolean tumUygulamalariMasaustuneSerpBellek(
            ModelDurumu durum,
            List<UygulamaBilgisi> uygulamalar,
            List<String> gizliListesi) {
        return MasaustuYerlesimYardimcisi.tumUygulamalariMasaustuneSerpBellek(durum, uygulamalar, gizliListesi);
    }

    /**
     * Tek Katmanlı Mod senkronizasyonu: boşsa serper, doluysa yeni uygulamaları boş hücrelere ekler.
     */
    public static boolean tekKatmanSenkronizeEt(
            Context context,
            final List<UygulamaBilgisi> tumUygulamalar) {
        if (!AyarBankasi.baglamGecerliMi(context)
                || !AyarBankasi.isTekKatmanModu(context)
                || tumUygulamalar == null
                || tumUygulamalar.isEmpty()) {
            return false;
        }
        final List<String> gizliListesi = YedeklemeYoneticisi.gizlenenleriAl(context);
        return modelMutasyonuCalistir(context, new ModelMutasyonu() {
            @Override
            public boolean uygula(ModelDurumu durum) {
                if (sonVeriBozukMu()) {
                    LauncherLog.w("MasaustuModelDeposu",
                            "tekKatmanSenkronizeEt: Bozuk veri algilandi, otomatik yeniden serpme atlandi.");
                    return false;
                }
                return tekKatmanSenkronizeEtBellek(durum, tumUygulamalar, gizliListesi);
            }
        });
    }

    public static boolean tekKatmanSenkronizeEtBellek(
            ModelDurumu durum,
            List<UygulamaBilgisi> tumUygulamalar,
            List<String> gizliListesi) {
        return MasaustuYerlesimYardimcisi.tekKatmanSenkronizeEtBellek(durum, tumUygulamalar, gizliListesi);
    }
}
