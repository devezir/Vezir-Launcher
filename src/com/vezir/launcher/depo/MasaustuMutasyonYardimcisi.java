package com.vezir.launcher.depo;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.provider.MediaStore;

import com.vezir.launcher.model.MasaustuKaydi;
import com.vezir.launcher.model.OgeTuru;
import com.vezir.launcher.model.SuruklemeVerisi;
import com.vezir.launcher.model.UygulamaBilgisi;
import com.vezir.launcher.yardimci.LauncherLog;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Vezir Launcher - Saf Bellek İçi Masaüstü/Dock Mutasyon Yardımcısı (SRP).
 * MasaustuModelDeposu üzerindeki kilitli yazıcı işlemleri için saf bellek içi dönüşümleri yürütür.
 */
public final class MasaustuMutasyonYardimcisi {

    private MasaustuMutasyonYardimcisi() {}

    public static List<String> dockVarsayilanlariniKur(Context context, List<UygulamaBilgisi> tumUygulamalar) {
        List<String> secilenler = dockVarsayilanlariniSec(context, tumUygulamalar);
        MasaustuModelDeposu.dockKaydet(context, secilenler);
        return secilenler;
    }

    private static List<String> dockVarsayilanlariniSec(Context context, List<UygulamaBilgisi> tumUygulamalar) {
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

    public static boolean masaustuneOgeTasiBellek(
            MasaustuModelDeposu.ModelDurumu durum,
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
        MasaustuKaydi kayit = MasaustuModelDeposu.bulSuruklenenKayit(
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
                MasaustuModelOnarici.masaustundenTumEslesenleriKaldir(durum, suruklenenKimlik);
            }
            durum.ogeler.add(new MasaustuKaydi(
                    OgeTuru.klasorMu(suruklenenKimlik) ? suruklenenKimlik : MasaustuModelDeposu.yeniIdUret("d"),
                    MasaustuKaydi.turBelirle(suruklenenKimlik),
                    suruklenenKimlik,
                    "",
                    MasaustuKaydi.CONTAINER_MASAUSTU,
                    Math.max(0, hedefSayfa),
                    cx, cy, sx, sy
            ));
        }

        if (eskiKaynakKlasorId != null) {
            MasaustuModelDeposu.klasorKucultmeKontrolu(durum, eskiKaynakKlasorId);
        }

        MasaustuModelDeposu.butunlukDogrulaVeOnar(durum);
        return true;
    }

    public static boolean ogeKaldirBellek(
            MasaustuModelDeposu.ModelDurumu durum,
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
            MasaustuModelDeposu.klasorKucultmeKontrolu(durum, eskiKlasorId);
        }
        if (hedef.docktaMi()) {
            MasaustuModelOnarici.dockSiralariniNormalizeEt(durum);
        }
        return true;
    }

    public static boolean dockaOgeTasiBellek(
            MasaustuModelDeposu.ModelDurumu durum,
            String suruklenenItemId,
            String bilesenKimligi,
            int kaynakTuru,
            int kaynakSayfa,
            String kaynakKlasorId,
            int hedefPozisyon) {
        if (durum == null || bilesenKimligi == null) return false;

        String eskiKaynakKlasorId = null;
        MasaustuKaydi kayit = MasaustuModelDeposu.bulSuruklenenKayit(
                durum, suruklenenItemId, bilesenKimligi, kaynakTuru, kaynakSayfa, kaynakKlasorId);

        MasaustuKaydi docktakiMevcut = durum.docktaBul(bilesenKimligi);
        if (kayit != null && kayit.klasorIcindeMi()) {
            eskiKaynakKlasorId = kayit.container;
        }

        List<MasaustuKaydi> dockList = durum.dockOgeleri();
        if (kayit != null && !kayit.docktaMi()) {
            if (docktakiMevcut != null && docktakiMevcut != kayit) {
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
                        OgeTuru.klasorMu(bilesenKimligi) ? bilesenKimligi : MasaustuModelDeposu.yeniIdUret("h"),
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
            MasaustuModelDeposu.klasorKucultmeKontrolu(durum, eskiKaynakKlasorId);
        }
        MasaustuModelDeposu.butunlukDogrulaVeOnar(durum);
        return true;
    }

    public static boolean paketTumKopyalariSilBellek(MasaustuModelDeposu.ModelDurumu durum, String paketAdi) {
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
            MasaustuModelDeposu.klasorKucultmeKontrolu(durum, kId);
        }
        if (degisti) {
            MasaustuModelOnarici.dockSiralariniNormalizeEt(durum);
            MasaustuModelDeposu.butunlukDogrulaVeOnar(durum);
        }
        return degisti;
    }

    public static boolean ogeGeriYukleBellek(
            MasaustuModelDeposu.ModelDurumu durum,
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
            String yeniKlasorId = String.valueOf(System.currentTimeMillis()) + "_" + System.nanoTime();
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
                        MasaustuModelDeposu.yeniIdUret("f"), MasaustuKaydi.turBelirle(p), p, "",
                        yeniKlasorId, i, 0, 0, 1, 1));
            }
            if (kaynakTuru == SuruklemeVerisi.KAYNAK_DOCK) {
                dockaOgeTasiBellek(durum, hedefKimlik, hedefKimlik,
                        SuruklemeVerisi.KAYNAK_CEKMECE, 0, null, cellX);
            }
            MasaustuModelDeposu.butunlukDogrulaVeOnar(durum);
            return true;
        }

        if (kaynakTuru == SuruklemeVerisi.KAYNAK_MASAUSTU) {
            int sx = Math.max(1, spanX);
            int sy = Math.max(1, spanY);
            int cx = Math.max(0, Math.min(Math.max(0, durum.sutun - sx), cellX));
            int cy = Math.max(0, Math.min(Math.max(0, durum.satir - sy), cellY));
            durum.ogeler.add(new MasaustuKaydi(
                    OgeTuru.klasorMu(hedefKimlik) ? hedefKimlik : MasaustuModelDeposu.yeniIdUret("u"),
                    MasaustuKaydi.turBelirle(hedefKimlik),
                    hedefKimlik,
                    "",
                    MasaustuKaydi.CONTAINER_MASAUSTU,
                    Math.max(0, kaynakSayfa),
                    cx, cy, sx, sy));
            MasaustuModelDeposu.butunlukDogrulaVeOnar(durum);
            return true;
        } else if (kaynakTuru == SuruklemeVerisi.KAYNAK_DOCK) {
            return dockaOgeTasiBellek(durum, null, hedefKimlik,
                    SuruklemeVerisi.KAYNAK_CEKMECE, 0, null, cellX);
        }
        return false;
    }

    public static boolean masaustuneOgeEkleBellek(
            MasaustuModelDeposu.ModelDurumu durum,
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
        int[] bos = MasaustuModelOnarici.ilkBosHucreBul(durum.sayfaOgeleri(tercihSayfa), durum.sutun, durum.satir, sx, sy);
        if (bos != null) {
            hedefSayfa = tercihSayfa;
        } else {
            for (int s = tercihSayfa + 1; s < toplamSayfa; s++) {
                bos = MasaustuModelOnarici.ilkBosHucreBul(durum.sayfaOgeleri(s), durum.sutun, durum.satir, sx, sy);
                if (bos != null) {
                    hedefSayfa = s;
                    break;
                }
            }
            if (bos == null) {
                for (int s = 0; s < tercihSayfa; s++) {
                    bos = MasaustuModelOnarici.ilkBosHucreBul(durum.sayfaOgeleri(s), durum.sutun, durum.satir, sx, sy);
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
                OgeTuru.klasorMu(bilesenKimligi) ? bilesenKimligi : MasaustuModelDeposu.yeniIdUret("d"),
                MasaustuKaydi.turBelirle(bilesenKimligi),
                bilesenKimligi,
                "",
                MasaustuKaydi.CONTAINER_MASAUSTU,
                hedefSayfa, bos[0], bos[1], sx, sy));
        MasaustuModelDeposu.butunlukDogrulaVeOnar(durum);
        return true;
    }

    public static boolean masaustuneOgeEkleBellek(
            MasaustuModelDeposu.ModelDurumu durum,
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
                OgeTuru.klasorMu(bilesenKimligi) ? bilesenKimligi : MasaustuModelDeposu.yeniIdUret("d"),
                MasaustuKaydi.turBelirle(bilesenKimligi),
                bilesenKimligi,
                "",
                MasaustuKaydi.CONTAINER_MASAUSTU,
                hedefSayfa, cx, cy, sx, sy));
        MasaustuModelDeposu.butunlukDogrulaVeOnar(durum);
        return true;
    }

    public static int sayfaEkleBellek(MasaustuModelDeposu.ModelDurumu durum) {
        if (durum == null || durum.toplamSayfa >= MasaustuModelDeposu.MAKS_SAYFA_SAYISI) {
            return -1;
        }
        int yeniIndeks = Math.max(1, durum.toplamSayfa);
        durum.toplamSayfa = yeniIndeks + 1;
        return yeniIndeks;
    }

    public static boolean sayfaSilBellek(MasaustuModelDeposu.ModelDurumu durum, int silinecekSayfa) {
        if (durum == null || durum.toplamSayfa <= 1
                || silinecekSayfa < 0 || silinecekSayfa >= durum.toplamSayfa) {
            return false;
        }

        List<MasaustuKaydi> tasinacaklar = new ArrayList<MasaustuKaydi>();
        for (MasaustuKaydi k : durum.ogeler) {
            if (k == null || !k.masaustundeMi()) continue;
            if (k.sayfa == silinecekSayfa) {
                tasinacaklar.add(k);
            } else if (k.sayfa > silinecekSayfa) {
                k.sayfa = k.sayfa - 1;
            }
        }

        int yeniToplam = Math.max(1, durum.toplamSayfa - 1);
        durum.toplamSayfa = yeniToplam;
        int yedekSayfa = Math.min(silinecekSayfa, yeniToplam - 1);

        // Geçici olarak taşınacak öğeleri modelden ayırıp kalan sayfalardaki boş hücrelere yerleştir
        durum.ogeler.removeAll(tasinacaklar);
        for (MasaustuKaydi k : tasinacaklar) {
            int sx = Math.max(1, Math.min(durum.sutun, k.spanX));
            int sy = Math.max(1, Math.min(durum.satir, k.spanY));
            int hedefSayfa = yedekSayfa;
            int[] bos = MasaustuModelOnarici.ilkBosHucreBul(durum.sayfaOgeleri(yedekSayfa), durum.sutun, durum.satir, sx, sy);
            if (bos == null) {
                for (int s = 0; s < yeniToplam; s++) {
                    if (s == yedekSayfa) continue;
                    bos = MasaustuModelOnarici.ilkBosHucreBul(durum.sayfaOgeleri(s), durum.sutun, durum.satir, sx, sy);
                    if (bos != null) {
                        hedefSayfa = s;
                        break;
                    }
                }
            }
            k.sayfa = hedefSayfa;
            if (bos != null) {
                k.cellX = bos[0];
                k.cellY = bos[1];
            } else {
                k.cellX = 0;
                k.cellY = 0;
            }
            durum.ogeler.add(k);
        }

        MasaustuModelDeposu.butunlukDogrulaVeOnar(durum);
        return true;
    }

    public static boolean sayfaSirasiDegistirBellek(
            MasaustuModelDeposu.ModelDurumu durum,
            int kaynak,
            int hedef) {
        if (durum == null || kaynak == hedef
                || kaynak < 0 || hedef < 0
                || kaynak >= durum.toplamSayfa || hedef >= durum.toplamSayfa) {
            return false;
        }
        for (MasaustuKaydi k : durum.ogeler) {
            if (k == null || !k.masaustundeMi()) continue;
            if (k.sayfa == kaynak) {
                k.sayfa = hedef;
            } else if (k.sayfa == hedef) {
                k.sayfa = kaynak;
            }
        }
        return true;
    }

    public static int varsayilanSayfaSilmeSonrasi(int mevcutVarsayilan, int silinecekSayfa, int yeniToplamSayfa) {
        int ust = Math.max(0, yeniToplamSayfa - 1);
        int sonuc;
        if (mevcutVarsayilan > silinecekSayfa) {
            sonuc = mevcutVarsayilan - 1;
        } else {
            sonuc = Math.min(mevcutVarsayilan, ust);
        }
        return Math.max(0, Math.min(ust, sonuc));
    }

    public static int varsayilanSayfaTakasSonrasi(int mevcutVarsayilan, int kaynak, int hedef) {
        if (mevcutVarsayilan == kaynak) return hedef;
        if (mevcutVarsayilan == hedef) return kaynak;
        return mevcutVarsayilan;
    }
}
