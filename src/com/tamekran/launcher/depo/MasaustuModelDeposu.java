package com.tamekran.launcher.depo;


import com.tamekran.launcher.*;
import com.tamekran.launcher.R;
import com.tamekran.launcher.model.*;
import com.tamekran.launcher.sistem.*;
import com.tamekran.launcher.yardimci.*;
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

    public static final int VERI_DURUMU_ILK_KURULUM = 0;
    public static final int VERI_DURUMU_GECERLI = 1;
    public static final int VERI_DURUMU_BOZUK = 2;

    private static final Object MODEL_KILIDI = new Object();
    private static final AtomicLong ID_SAYACI = new AtomicLong(1);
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

    /**
     * Bellekte tutulan ve birim testlerde doğrudan kullanılabilen tekil model durumu.
     */
    public static class ModelDurumu {
        public final List<MasaustuKaydi> ogeler = new ArrayList<MasaustuKaydi>();
        public int toplamSayfa = 3;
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
        JSONObject zarf = new JSONObject();
        try {
            zarf.put("schemaVersion", SCHEMA_VERSION);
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
            LauncherLog.e("MasaustuModelDeposu", "durumdanJsonMetni serilestirme hatasi", e);
        }
        return zarf.toString();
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
        ModelDurumu durum = new ModelDurumu();
        durum.sutun = Math.max(1, sutun);
        durum.satir = Math.max(1, satir);
        durum.toplamSayfa = Math.max(1, toplamSayfa);
        durum.tekKatmanModu = tekKatman;
        if (hamJson == null || hamJson.trim().isEmpty()) {
            sonYuklemeDurumu = VERI_DURUMU_ILK_KURULUM;
            return durum;
        }
        String temiz = hamJson.trim();
        try {
            JSONArray arr;
            if (temiz.startsWith("{")) {
                JSONObject zarf = new JSONObject(temiz);
                durum.toplamSayfa = Math.max(1, zarf.optInt("toplamSayfa", durum.toplamSayfa));
                arr = zarf.optJSONArray("ogeler");
                if (arr == null) {
                    sonYuklemeDurumu = VERI_DURUMU_BOZUK;
                    return durum;
                }
            } else if (temiz.startsWith("[")) {
                // v1.0.25 çıplak V2 JSON dizisiyle geriye dönük sessiz uyumluluk
                arr = new JSONArray(temiz);
            } else {
                sonYuklemeDurumu = VERI_DURUMU_BOZUK;
                return durum;
            }
            for (int i = 0; i < arr.length(); i++) {
                MasaustuKaydi k = MasaustuKaydi.fromJsonObject(arr.optJSONObject(i));
                if (k != null) {
                    if (k.id == null || k.id.length() == 0) {
                        k.id = k.klasorMu() ? k.bilesenKimligi : yeniIdUret("m");
                    }
                    durum.ogeler.add(k);
                }
            }
            if (!durum.ogeler.isEmpty()) {
                butunlukDogrulaVeOnar(durum);
            }
            sonYuklemeDurumu = VERI_DURUMU_GECERLI;
        } catch (Throwable t) {
            sonYuklemeDurumu = VERI_DURUMU_BOZUK;
            LauncherLog.w("MasaustuModelDeposu", "Model JSON ayrıştırma hatası", t);
        }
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
        List<String> secilenler = new ArrayList<String>();
        if (!AyarBankasi.baglamGecerliMi(context)) return secilenler;
        if (context != null) {
            PackageManager pm = context.getPackageManager();
            int hedefAdet = AyarBankasi.getMaksimumDockSayisi(context);
            ekleVarsayilanDockUygulamasi(pm, new Intent(Intent.ACTION_DIAL), secilenler);
            ekleVarsayilanDockUygulamasi(pm, new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")), secilenler);
            ekleVarsayilanDockUygulamasi(pm, new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")), secilenler);
            ekleVarsayilanDockUygulamasi(pm, new Intent(MediaStore.ACTION_IMAGE_CAPTURE), secilenler);

            if (tumUygulamalar != null) {
                for (UygulamaBilgisi app : tumUygulamalar) {
                    if (secilenler.size() >= hedefAdet) break;
                    if (app == null) continue;
                    String k = app.getBilesenKimligi();
                    boolean var = false;
                    for (String sec : secilenler) {
                        if (UygulamaBilgisi.bilesenEslesiyorMu(sec, k)) {
                            var = true;
                            break;
                        }
                    }
                    if (!var) {
                        secilenler.add(k);
                    }
                }
            }
        }
        dockKaydet(context, secilenler);
        return secilenler;
    }

    private static void ekleVarsayilanDockUygulamasi(PackageManager pm, Intent intent, List<String> liste) {
        if (pm == null) return;
        try {
            ResolveInfo ri = pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY);
            if (ri != null && ri.activityInfo != null && ri.activityInfo.packageName != null) {
                String pkg = ri.activityInfo.packageName;
                String cls = ri.activityInfo.name;
                String kimlik = (cls != null && !cls.isEmpty()) ? (pkg + "/" + cls) : pkg;
                boolean var = false;
                for (String item : liste) {
                    if (UygulamaBilgisi.bilesenEslesiyorMu(item, kimlik)) {
                        var = true;
                        break;
                    }
                }
                if (!var) {
                    liste.add(kimlik);
                }
            }
        } catch (Exception t) {
            LauncherLog.d("MasaustuModelDeposu", "ekleVarsayilanDockUygulamasi resolve hatasi: " + t.getMessage());
        }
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
        if (durum == null || suruklenenKimlik == null) return false;
        int sx = Math.max(1, spanX);
        int sy = Math.max(1, spanY);
        int cx = Math.max(0, Math.min(Math.max(0, durum.sutun - sx), targetX));
        int cy = Math.max(0, Math.min(Math.max(0, durum.satir - sy), targetY));

        String eskiKaynakKlasorId = null;
        MasaustuKaydi kayit = bulSuruklenenKayit(
                durum, suruklenenItemId, suruklenenKimlik, kaynakTuru, kaynakSayfa, kaynakKlasorId);

        if (kayit != null) {
            if (kayit.klasorIcindeMi()) {
                eskiKaynakKlasorId = kayit.container;
            }
            kayit.container = MasaustuKaydi.CONTAINER_MASAUSTU;
            kayit.sayfa = Math.max(0, hedefSayfa);
            kayit.cellX = cx;
            kayit.cellY = cy;
            kayit.spanX = sx;
            kayit.spanY = sy;
        } else {
            if (durum.tekKatmanModu) {
                masaustundenTumEslesenleriKaldir(durum, suruklenenKimlik);
            }
            durum.ogeler.add(new MasaustuKaydi(
                    OgeTuru.klasorMu(suruklenenKimlik) ? suruklenenKimlik : yeniIdUret("d"),
                    MasaustuKaydi.turBelirle(suruklenenKimlik),
                    suruklenenKimlik,
                    "",
                    MasaustuKaydi.CONTAINER_MASAUSTU,
                    Math.max(0, hedefSayfa),
                    cx, cy, sx, sy
            ));
        }

        if (eskiKaynakKlasorId != null) {
            klasorKucultmeKontrolu(durum, eskiKaynakKlasorId);
        }

        butunlukDogrulaVeOnar(durum);
        return true;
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
        if (durum == null) return false;
        MasaustuKaydi hedef = (itemId != null && itemId.length() > 0) ? durum.idIleBul(itemId) : null;
        if (hedef == null && bilesenKimligi != null) {
            if (kaynakTuru == SuruklemeVerisi.KAYNAK_MASAUSTU) {
                hedef = durum.masaustundeBul(kaynakSayfa, bilesenKimligi);
            } else if (kaynakTuru == SuruklemeVerisi.KAYNAK_DOCK) {
                hedef = durum.docktaBul(bilesenKimligi);
            }
        }
        if (hedef == null) return false;

        String eskiKlasorId = hedef.klasorIcindeMi() ? hedef.container : null;
        if (hedef.klasorMu()) {
            String kId = hedef.getKlasorId();
            for (int i = durum.ogeler.size() - 1; i >= 0; i--) {
                if (kId.equals(durum.ogeler.get(i).container)) {
                    durum.ogeler.remove(i);
                }
            }
        }
        durum.ogeler.remove(hedef);

        if (eskiKlasorId != null) {
            klasorKucultmeKontrolu(durum, eskiKlasorId);
        }
        if (hedef.docktaMi()) {
            dockSiralariniNormalizeEt(durum);
        }
        return true;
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
                KlasorSimgeUretici.onbellegiTemizle();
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
        if (durum == null || bilesenKimligi == null) return false;

        String eskiKaynakKlasorId = null;
        MasaustuKaydi kayit = bulSuruklenenKayit(
                durum, suruklenenItemId, bilesenKimligi, kaynakTuru, kaynakSayfa, kaynakKlasorId);

        // Eğer dock'ta aynı bileşen zaten varsa ve masaüstünden/çekmeceden geliyorsa, dock içinde mükerrer yuva açma
        MasaustuKaydi docktakiMevcut = durum.docktaBul(bilesenKimligi);
        if (kayit != null && kayit.klasorIcindeMi()) {
            eskiKaynakKlasorId = kayit.container;
        }

        List<MasaustuKaydi> dockList = durum.dockOgeleri();
        if (kayit != null && !kayit.docktaMi()) {
            if (docktakiMevcut != null && docktakiMevcut != kayit) {
                // Taşınan masaüstü/klasör öğesini sil ve dock'taki mevcut yuvayı hedef pozisyona al
                durum.ogeler.remove(kayit);
                kayit = docktakiMevcut;
            } else {
                kayit.container = MasaustuKaydi.CONTAINER_DOCK;
                kayit.cellX = 0;
                kayit.cellY = 0;
                kayit.spanX = 1;
                kayit.spanY = 1;
            }
        } else if (kayit == null) {
            if (docktakiMevcut != null) {
                kayit = docktakiMevcut;
            } else {
                kayit = new MasaustuKaydi(
                        OgeTuru.klasorMu(bilesenKimligi) ? bilesenKimligi : yeniIdUret("h"),
                        MasaustuKaydi.turBelirle(bilesenKimligi),
                        bilesenKimligi,
                        "",
                        MasaustuKaydi.CONTAINER_DOCK,
                        dockList.size(), 0, 0, 1, 1
                );
                durum.ogeler.add(kayit);
            }
        }

        dockList.remove(kayit);
        int poz = (hedefPozisyon >= 0 && hedefPozisyon <= dockList.size()) ? hedefPozisyon : dockList.size();
        dockList.add(poz, kayit);

        int limit = Math.max(1, durum.dockLimit);
        while (dockList.size() > limit) {
            MasaustuKaydi cikarilan = dockList.remove(dockList.size() - 1);
            durum.ogeler.remove(cikarilan);
        }
        for (int i = 0; i < dockList.size(); i++) {
            dockList.get(i).sayfa = i;
            dockList.get(i).cellX = i;
        }

        if (eskiKaynakKlasorId != null) {
            klasorKucultmeKontrolu(durum, eskiKaynakKlasorId);
        }
        butunlukDogrulaVeOnar(durum);
        return true;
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
                KlasorSimgeUretici.onbellegiTemizle();
            }
            return degisti;
        }
    }

    public static boolean paketTumKopyalariSilBellek(ModelDurumu durum, String paketAdi) {
        if (durum == null || paketAdi == null) return false;
        boolean degisti = false;
        Set<String> etkilenenKlasorler = new HashSet<String>();

        for (int i = durum.ogeler.size() - 1; i >= 0; i--) {
            MasaustuKaydi k = durum.ogeler.get(i);
            if (k != null && UygulamaBilgisi.bilesenEslesiyorMu(k.bilesenKimligi, paketAdi)) {
                if (k.klasorIcindeMi()) {
                    etkilenenKlasorler.add(k.container);
                }
                durum.ogeler.remove(i);
                degisti = true;
            }
        }

        for (String kId : etkilenenKlasorler) {
            klasorKucultmeKontrolu(durum, kId);
        }
        if (degisti) {
            dockSiralariniNormalizeEt(durum);
            butunlukDogrulaVeOnar(durum);
        }
        return degisti;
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
                KlasorSimgeUretici.onbellegiTemizle();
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
        if (durum == null || paketAdi == null) return false;
        String hedefKimlik = paketAdi;

        if (klasorPaketleri != null && !klasorPaketleri.isEmpty()) {
            String yeniKlasorId = String.valueOf(System.currentTimeMillis()) + "_" + ID_SAYACI.getAndIncrement();
            hedefKimlik = "klasor:" + yeniKlasorId;
            String ad = (klasorAdi != null && klasorAdi.trim().length() > 0) ? klasorAdi.trim() : "Klasör";
            if (kaynakTuru == SuruklemeVerisi.KAYNAK_MASAUSTU) {
                durum.ogeler.add(new MasaustuKaydi(
                        hedefKimlik, MasaustuKaydi.TUR_KLASOR, hedefKimlik, ad,
                        MasaustuKaydi.CONTAINER_MASAUSTU, Math.max(0, kaynakSayfa),
                        Math.max(0, cellX), Math.max(0, cellY), 1, 1));
            }
            for (int i = 0; i < klasorPaketleri.size(); i++) {
                String p = klasorPaketleri.get(i);
                if (p == null || p.trim().length() == 0) continue;
                durum.ogeler.add(new MasaustuKaydi(
                        yeniIdUret("f"), MasaustuKaydi.turBelirle(p), p, "",
                        yeniKlasorId, i, 0, 0, 1, 1));
            }
            if (kaynakTuru == SuruklemeVerisi.KAYNAK_DOCK) {
                dockaOgeTasiBellek(durum, hedefKimlik, hedefKimlik,
                        SuruklemeVerisi.KAYNAK_CEKMECE, 0, null, cellX);
            }
            butunlukDogrulaVeOnar(durum);
            return true;
        }

        if (kaynakTuru == SuruklemeVerisi.KAYNAK_MASAUSTU) {
            int sx = Math.max(1, spanX);
            int sy = Math.max(1, spanY);
            int cx = Math.max(0, Math.min(Math.max(0, durum.sutun - sx), cellX));
            int cy = Math.max(0, Math.min(Math.max(0, durum.satir - sy), cellY));
            durum.ogeler.add(new MasaustuKaydi(
                    OgeTuru.klasorMu(hedefKimlik) ? hedefKimlik : yeniIdUret("u"),
                    MasaustuKaydi.turBelirle(hedefKimlik),
                    hedefKimlik,
                    "",
                    MasaustuKaydi.CONTAINER_MASAUSTU,
                    Math.max(0, kaynakSayfa),
                    cx, cy, sx, sy));
            butunlukDogrulaVeOnar(durum);
            return true;
        } else if (kaynakTuru == SuruklemeVerisi.KAYNAK_DOCK) {
            return dockaOgeTasiBellek(durum, null, hedefKimlik,
                    SuruklemeVerisi.KAYNAK_CEKMECE, 0, null, cellX);
        }
        return false;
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
                KlasorSimgeUretici.onbellegiTemizle();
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
                KlasorSimgeUretici.onbellegiTemizle();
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
                KlasorSimgeUretici.onbellegiTemizle();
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
        if (durum == null || bilesenKimligi == null || bilesenKimligi.trim().isEmpty()) return false;
        int sx = Math.max(1, Math.min(durum.sutun, spanX));
        int sy = Math.max(1, Math.min(durum.satir, spanY));
        int toplamSayfa = Math.max(1, durum.toplamSayfa);
        int tercihSayfa = Math.max(0, Math.min(toplamSayfa - 1, sayfa));

        int hedefSayfa = -1;
        int[] bos = ilkBosHucreBul(durum.sayfaOgeleri(tercihSayfa), durum.sutun, durum.satir, sx, sy);
        if (bos != null) {
            hedefSayfa = tercihSayfa;
        } else {
            for (int s = tercihSayfa + 1; s < toplamSayfa; s++) {
                bos = ilkBosHucreBul(durum.sayfaOgeleri(s), durum.sutun, durum.satir, sx, sy);
                if (bos != null) {
                    hedefSayfa = s;
                    break;
                }
            }
            if (bos == null) {
                for (int s = 0; s < tercihSayfa; s++) {
                    bos = ilkBosHucreBul(durum.sayfaOgeleri(s), durum.sutun, durum.satir, sx, sy);
                    if (bos != null) {
                        hedefSayfa = s;
                        break;
                    }
                }
            }
            if (bos == null) {
                hedefSayfa = toplamSayfa;
                durum.toplamSayfa = toplamSayfa + 1;
                bos = new int[]{0, 0};
            }
        }

        durum.ogeler.add(new MasaustuKaydi(
                OgeTuru.klasorMu(bilesenKimligi) ? bilesenKimligi : yeniIdUret("d"),
                MasaustuKaydi.turBelirle(bilesenKimligi),
                bilesenKimligi,
                "",
                MasaustuKaydi.CONTAINER_MASAUSTU,
                hedefSayfa, bos[0], bos[1], sx, sy));
        butunlukDogrulaVeOnar(durum);
        return true;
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
        if (durum == null || bilesenKimligi == null || bilesenKimligi.trim().isEmpty()) return false;
        int sx = Math.max(1, Math.min(durum.sutun, spanX));
        int sy = Math.max(1, Math.min(durum.satir, spanY));
        int hedefSayfa = Math.max(0, sayfa);
        if (hedefSayfa >= durum.toplamSayfa) {
            durum.toplamSayfa = hedefSayfa + 1;
        }
        int cx = Math.max(0, Math.min(Math.max(0, durum.sutun - sx), cellX));
        int cy = Math.max(0, Math.min(Math.max(0, durum.satir - sy), cellY));

        for (int i = durum.ogeler.size() - 1; i >= 0; i--) {
            MasaustuKaydi k = durum.ogeler.get(i);
            if (!k.masaustundeMi()) continue;
            if ((durum.tekKatmanModu || k.sayfa == hedefSayfa)
                    && UygulamaBilgisi.bilesenEslesiyorMu(k.bilesenKimligi, bilesenKimligi)) {
                durum.ogeler.remove(i);
            }
        }

        durum.ogeler.add(0, new MasaustuKaydi(
                OgeTuru.klasorMu(bilesenKimligi) ? bilesenKimligi : yeniIdUret("d"),
                MasaustuKaydi.turBelirle(bilesenKimligi),
                bilesenKimligi,
                "",
                MasaustuKaydi.CONTAINER_MASAUSTU,
                hedefSayfa, cx, cy, sx, sy));
        butunlukDogrulaVeOnar(durum);
        return true;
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
        if (durum == null || yeniSutun < 3 || yeniSatir < 3) return false;
        durum.sutun = yeniSutun;
        durum.satir = yeniSatir;
        boolean degisti = false;
        for (MasaustuKaydi oge : durum.ogeler) {
            if (oge == null || !oge.masaustundeMi()) continue;
            if (oge.spanX > yeniSutun) {
                oge.spanX = yeniSutun;
                degisti = true;
            }
            if (oge.spanY > yeniSatir) {
                oge.spanY = yeniSatir;
                degisti = true;
            }
            if (oge.cellX + oge.spanX > yeniSutun) {
                oge.cellX = Math.max(0, yeniSutun - oge.spanX);
                degisti = true;
            }
            if (oge.cellY + oge.spanY > yeniSatir) {
                oge.cellY = Math.max(0, yeniSatir - oge.spanY);
                degisti = true;
            }
        }
        if (degisti) {
            butunlukDogrulaVeOnar(durum);
        }
        return degisti;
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
        if (durum == null || uygulamalar == null || uygulamalar.isEmpty()) return false;
        List<UygulamaBilgisi> serpilecekler = new ArrayList<UygulamaBilgisi>();
        for (UygulamaBilgisi u : uygulamalar) {
            if (u != null && u.paketAdi != null
                    && (gizliListesi == null || !gizliListesi.contains(u.paketAdi))) {
                serpilecekler.add(u);
            }
        }

        int sutun = Math.max(1, durum.sutun);
        int satir = Math.max(1, durum.satir);
        int sayfaKapasite = Math.max(1, sutun * satir);
        int gerekenSayfa = Math.max(1, (int) Math.ceil((double) serpilecekler.size() / sayfaKapasite));
        durum.toplamSayfa = gerekenSayfa;

        Set<String> dockKlasorIdleri = new HashSet<String>();
        for (MasaustuKaydi k : durum.ogeler) {
            if (k != null && k.docktaMi() && k.klasorMu()) {
                dockKlasorIdleri.add(k.getKlasorId());
            }
        }
        for (int i = durum.ogeler.size() - 1; i >= 0; i--) {
            MasaustuKaydi k = durum.ogeler.get(i);
            if (k == null || k.masaustundeMi() || (!k.docktaMi() && !dockKlasorIdleri.contains(k.container))) {
                durum.ogeler.remove(i);
            }
        }

        for (int i = 0; i < serpilecekler.size(); i++) {
            UygulamaBilgisi app = serpilecekler.get(i);
            int sayfaNo = i / sayfaKapasite;
            int slot = i % sayfaKapasite;
            int cx = slot % sutun;
            int cy = slot / sutun;
            String kimlik = app.getBilesenKimligi();
            durum.ogeler.add(new MasaustuKaydi(
                    yeniIdUret("d"),
                    MasaustuKaydi.turBelirle(kimlik),
                    kimlik,
                    "",
                    MasaustuKaydi.CONTAINER_MASAUSTU,
                    sayfaNo, cx, cy, 1, 1));
        }
        butunlukDogrulaVeOnar(durum);
        return true;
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
        if (durum == null || tumUygulamalar == null || tumUygulamalar.isEmpty()) return false;
        boolean hicUygulamaYok = true;
        for (MasaustuKaydi k : durum.ogeler) {
            if (k != null && k.masaustundeMi()) {
                hicUygulamaYok = false;
                break;
            }
        }
        if (hicUygulamaYok) {
            return tumUygulamalariMasaustuneSerpBellek(durum, tumUygulamalar, gizliListesi);
        }

        List<String> mevcutKimlikler = new ArrayList<String>();
        for (MasaustuKaydi o : durum.ogeler) {
            if (o != null && o.bilesenKimligi != null && !o.docktaMi()) {
                mevcutKimlikler.add(o.bilesenKimligi);
            }
        }

        boolean degisiklik = false;
        durum.toplamSayfa = Math.max(1, durum.toplamSayfa);
        for (UygulamaBilgisi app : tumUygulamalar) {
            if (app == null || app.paketAdi == null
                    || (gizliListesi != null && gizliListesi.contains(app.paketAdi))) {
                continue;
            }
            String kimlik = app.getBilesenKimligi();
            boolean varMi = false;
            for (String m : mevcutKimlikler) {
                if (UygulamaBilgisi.bilesenEslesiyorMu(m, kimlik)
                        || UygulamaBilgisi.bilesenEslesiyorMu(m, app.paketAdi)) {
                    varMi = true;
                    break;
                }
            }
            if (!varMi) {
                int hedefSayfa = -1;
                int[] bos = null;
                for (int s = 0; s < durum.toplamSayfa; s++) {
                    bos = ilkBosHucreBul(durum.sayfaOgeleri(s), durum.sutun, durum.satir, 1, 1);
                    if (bos != null) {
                        hedefSayfa = s;
                        break;
                    }
                }
                if (bos == null) {
                    hedefSayfa = durum.toplamSayfa;
                    durum.toplamSayfa = durum.toplamSayfa + 1;
                    bos = new int[]{0, 0};
                }
                durum.ogeler.add(new MasaustuKaydi(
                        yeniIdUret("d"),
                        MasaustuKaydi.turBelirle(kimlik),
                        kimlik,
                        "",
                        MasaustuKaydi.CONTAINER_MASAUSTU,
                        hedefSayfa, bos[0], bos[1], 1, 1));
                mevcutKimlikler.add(kimlik);
                degisiklik = true;
            }
        }

        if (degisiklik) {
            butunlukDogrulaVeOnar(durum);
        }
        return degisiklik;
    }
}
