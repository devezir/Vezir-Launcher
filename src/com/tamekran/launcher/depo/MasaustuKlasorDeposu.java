package com.tamekran.launcher.depo;

import com.tamekran.launcher.model.MasaustuKaydi;
import com.tamekran.launcher.model.OgeTuru;
import com.tamekran.launcher.model.UygulamaBilgisi;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tam Ekran - V2 Model Klasör Yaşam Döngüsü Deposu (SRP)
 * MasaustuModelDeposu üzerindeki bellek-içi klasör oluşturma, taşıma, çıkarma,
 * yeniden adlandırma ve silme/dökme algoritmalarını izole eder.
 */
public final class MasaustuKlasorDeposu {

    public static final int CIKARIM_BASARISIZ = 0;
    public static final int CIKARIM_NORMAL = 1;
    public static final int CIKARIM_VE_COZULDU = 2;
    public static final int CIKARIM_VE_SILINDI = 3;

    private static final AtomicLong KLASOR_ID_SAYACI = new AtomicLong(1L);

    private MasaustuKlasorDeposu() {}

    public static void klasorKucultmeKontrolu(MasaustuModelDeposu.ModelDurumu durum, String klasorId) {
        MasaustuModelOnarici.klasorKucultmeKontrolu(durum, klasorId);
    }

    public static String klasorOlusturVeBirlestirBellek(
            MasaustuModelDeposu.ModelDurumu durum,
            String hedefItemId,
            int hedefSayfa,
            String hedefKimlik,
            String suruklenenItemId,
            String suruklenenKimlik,
            int kaynakTuru,
            int kaynakSayfa,
            String kaynakKlasorId,
            String klasorAdi) {
        if (durum == null || suruklenenKimlik == null || hedefKimlik == null) return null;
        if (UygulamaBilgisi.bilesenEslesiyorMu(suruklenenKimlik, hedefKimlik)) return null;
        if (!OgeTuru.kimliktenCoz(suruklenenKimlik).klasorlenebilirMi()
                || !OgeTuru.kimliktenCoz(hedefKimlik).klasorlenebilirMi()) return null;

        MasaustuKaydi hedef = (hedefItemId != null) ? durum.idIleBul(hedefItemId) : null;
        if (hedef == null) {
            hedef = durum.masaustundeBul(hedefSayfa, hedefKimlik);
        }
        if (hedef == null || !hedef.masaustundeMi()) return null;

        String yeniKlasorId = String.valueOf(System.currentTimeMillis()) + "_" + KLASOR_ID_SAYACI.getAndIncrement();
        String klasorEtiketi = "klasor:" + yeniKlasorId;
        String ad = (klasorAdi != null && klasorAdi.trim().length() > 0) ? klasorAdi.trim() : "Klasör";

        MasaustuKaydi klasorKaydi = new MasaustuKaydi(
                klasorEtiketi,
                MasaustuKaydi.TUR_KLASOR,
                klasorEtiketi,
                ad,
                MasaustuKaydi.CONTAINER_MASAUSTU,
                hedef.sayfa,
                hedef.cellX,
                hedef.cellY,
                1,
                1
        );
        durum.ogeler.add(klasorKaydi);

        hedef.container = yeniKlasorId;
        hedef.sayfa = 0;
        hedef.cellX = 0;
        hedef.cellY = 0;

        String eskiKaynakKlasorId = null;
        MasaustuKaydi suruklenen = MasaustuModelDeposu.bulSuruklenenKayit(
                durum, suruklenenItemId, suruklenenKimlik, kaynakTuru, kaynakSayfa, kaynakKlasorId);

        if (suruklenen != null) {
            if (suruklenen.klasorIcindeMi()) {
                eskiKaynakKlasorId = suruklenen.container;
            }
            suruklenen.container = yeniKlasorId;
            suruklenen.sayfa = 1;
            suruklenen.cellX = 0;
            suruklenen.cellY = 0;
        } else {
            durum.ogeler.add(new MasaustuKaydi(
                    MasaustuModelDeposu.yeniIdUret("f"),
                    MasaustuKaydi.turBelirle(suruklenenKimlik),
                    suruklenenKimlik,
                    "",
                    yeniKlasorId,
                    1, 0, 0, 1, 1
            ));
        }

        if (eskiKaynakKlasorId != null) {
            klasorKucultmeKontrolu(durum, eskiKaynakKlasorId);
        }

        if (durum.tekKatmanModu) {
            MasaustuModelOnarici.masaustundenTumEslesenleriKaldir(durum, suruklenenKimlik);
            MasaustuModelOnarici.masaustundenTumEslesenleriKaldir(durum, hedefKimlik);
        }

        MasaustuModelOnarici.butunlukDogrulaVeOnar(durum);
        return yeniKlasorId;
    }

    public static boolean klasoreOgeTasiBellek(
            MasaustuModelDeposu.ModelDurumu durum,
            String hedefKlasorId,
            String suruklenenItemId,
            String suruklenenKimlik,
            int kaynakTuru,
            int kaynakSayfa,
            String kaynakKlasorId) {
        if (durum == null || hedefKlasorId == null || suruklenenKimlik == null) return false;
        if (!OgeTuru.kimliktenCoz(suruklenenKimlik).klasorlenebilirMi()) return false;
        if (durum.idIleBul("klasor:" + hedefKlasorId) == null) return false;
        if (durum.klasordeBul(hedefKlasorId, suruklenenKimlik) != null) return false;

        List<MasaustuKaydi> mevcutlar = durum.klasorOgeleri(hedefKlasorId);
        int sira = mevcutlar.size();

        String eskiKaynakKlasorId = null;
        MasaustuKaydi suruklenen = MasaustuModelDeposu.bulSuruklenenKayit(
                durum, suruklenenItemId, suruklenenKimlik, kaynakTuru, kaynakSayfa, kaynakKlasorId);

        if (suruklenen != null) {
            if (suruklenen.klasorIcindeMi()) {
                eskiKaynakKlasorId = suruklenen.container;
            }
            suruklenen.container = hedefKlasorId;
            suruklenen.sayfa = sira;
            suruklenen.cellX = 0;
            suruklenen.cellY = 0;
        } else {
            durum.ogeler.add(new MasaustuKaydi(
                    MasaustuModelDeposu.yeniIdUret("f"),
                    MasaustuKaydi.turBelirle(suruklenenKimlik),
                    suruklenenKimlik,
                    "",
                    hedefKlasorId,
                    sira, 0, 0, 1, 1
            ));
        }

        if (eskiKaynakKlasorId != null) {
            klasorKucultmeKontrolu(durum, eskiKaynakKlasorId);
        }

        if (durum.tekKatmanModu) {
            MasaustuModelOnarici.masaustundenTumEslesenleriKaldir(durum, suruklenenKimlik);
        }

        MasaustuModelOnarici.butunlukDogrulaVeOnar(durum);
        return true;
    }

    public static String bosKlasorOlusturBellek(
            MasaustuModelDeposu.ModelDurumu durum,
            int sayfa,
            String klasorAdi) {
        if (durum == null) return null;
        String ad = (klasorAdi != null && klasorAdi.trim().length() > 0) ? klasorAdi.trim() : "Klasör";
        String yeniKlasorId = String.valueOf(System.currentTimeMillis()) + "_" + KLASOR_ID_SAYACI.getAndIncrement();
        String klasorEtiketi = "klasor:" + yeniKlasorId;
        int hedefSayfa = Math.max(0, sayfa);
        if (hedefSayfa >= durum.toplamSayfa) {
            durum.toplamSayfa = hedefSayfa + 1;
        }
        int[] bos = MasaustuModelOnarici.ilkBosHucreBul(durum.sayfaOgeleri(hedefSayfa), durum.sutun, durum.satir, 1, 1);
        int cx = bos != null ? bos[0] : 0;
        int cy = bos != null ? bos[1] : 0;
        durum.ogeler.add(new MasaustuKaydi(
                klasorEtiketi, MasaustuKaydi.TUR_KLASOR, klasorEtiketi, ad,
                MasaustuKaydi.CONTAINER_MASAUSTU, hedefSayfa, cx, cy, 1, 1));
        MasaustuModelOnarici.butunlukDogrulaVeOnar(durum);
        return yeniKlasorId;
    }

    public static boolean klasorAdiDegistirBellek(
            MasaustuModelDeposu.ModelDurumu durum,
            String klasorId,
            String yeniAd) {
        if (durum == null || klasorId == null || yeniAd == null || yeniAd.trim().length() == 0) return false;
        MasaustuKaydi klasor = durum.klasorKaydiBul(klasorId);
        if (klasor == null) return false;
        klasor.etiket = yeniAd.trim();
        return true;
    }

    public static boolean klasoreUygulamaEkleBellek(
            MasaustuModelDeposu.ModelDurumu durum,
            String klasorId,
            String bilesenKimligi) {
        if (durum == null || klasorId == null || bilesenKimligi == null || bilesenKimligi.trim().length() == 0) {
            return false;
        }
        if (!OgeTuru.kimliktenCoz(bilesenKimligi).klasorlenebilirMi()) return false;
        if (durum.klasorKaydiBul(klasorId) == null) return false;
        if (durum.klasordeBul(klasorId, bilesenKimligi) != null) return false;
        int sira = durum.klasorOgeleri(klasorId).size();
        durum.ogeler.add(new MasaustuKaydi(
                MasaustuModelDeposu.yeniIdUret("f"), MasaustuKaydi.turBelirle(bilesenKimligi), bilesenKimligi, "",
                klasorId, sira, 0, 0, 1, 1));
        MasaustuModelOnarici.butunlukDogrulaVeOnar(durum);
        return true;
    }

    public static boolean klasoruSilVeMasaustuneDokBellek(
            MasaustuModelDeposu.ModelDurumu durum,
            String klasorId) {
        if (durum == null || klasorId == null) return false;
        MasaustuKaydi klasor = durum.klasorKaydiBul(klasorId);
        List<MasaustuKaydi> icerikler = durum.klasorOgeleri(klasorId);
        if (klasor == null && icerikler.isEmpty()) return false;

        int hedefSayfa = (klasor != null && klasor.masaustundeMi()) ? Math.max(0, klasor.sayfa) : 0;
        if (klasor != null) {
            durum.ogeler.remove(klasor);
        }
        for (MasaustuKaydi oge : icerikler) {
            int[] bos = MasaustuModelOnarici.ilkBosHucreBul(durum.sayfaOgeleri(hedefSayfa), durum.sutun, durum.satir, 1, 1);
            if (bos == null) {
                hedefSayfa++;
                if (hedefSayfa >= durum.toplamSayfa) durum.toplamSayfa = hedefSayfa + 1;
                bos = MasaustuModelOnarici.ilkBosHucreBul(durum.sayfaOgeleri(hedefSayfa), durum.sutun, durum.satir, 1, 1);
            }
            oge.container = MasaustuKaydi.CONTAINER_MASAUSTU;
            oge.sayfa = hedefSayfa;
            oge.cellX = bos != null ? bos[0] : 0;
            oge.cellY = bos != null ? bos[1] : 0;
        }
        MasaustuModelOnarici.butunlukDogrulaVeOnar(durum);
        return true;
    }

    public static int klasordenUygulamaCikarBellek(
            MasaustuModelDeposu.ModelDurumu durum,
            String klasorId,
            String bilesenKimligi) {
        if (durum == null || klasorId == null || bilesenKimligi == null) {
            return CIKARIM_BASARISIZ;
        }
        MasaustuKaydi klasor = durum.klasorKaydiBul(klasorId);
        MasaustuKaydi hedef = durum.klasordeBul(klasorId, bilesenKimligi);
        if (hedef == null) {
            return CIKARIM_BASARISIZ;
        }

        int hedefSayfa = (klasor != null && klasor.masaustundeMi()) ? Math.max(0, klasor.sayfa) : 0;
        int toplamSayfa = Math.max(1, durum.toplamSayfa);
        if (hedefSayfa >= toplamSayfa) {
            durum.toplamSayfa = hedefSayfa + 1;
        }
        int secilenSayfa = -1;
        int[] bos = MasaustuModelOnarici.ilkBosHucreBul(durum.sayfaOgeleri(hedefSayfa), durum.sutun, durum.satir, 1, 1);
        if (bos != null) {
            secilenSayfa = hedefSayfa;
        } else {
            for (int s = 0; s < durum.toplamSayfa; s++) {
                bos = MasaustuModelOnarici.ilkBosHucreBul(durum.sayfaOgeleri(s), durum.sutun, durum.satir, 1, 1);
                if (bos != null) {
                    secilenSayfa = s;
                    break;
                }
            }
            if (bos == null) {
                secilenSayfa = durum.toplamSayfa;
                durum.toplamSayfa = secilenSayfa + 1;
                bos = new int[]{0, 0};
            }
        }

        hedef.container = MasaustuKaydi.CONTAINER_MASAUSTU;
        hedef.sayfa = secilenSayfa;
        hedef.cellX = bos[0];
        hedef.cellY = bos[1];
        hedef.spanX = 1;
        hedef.spanY = 1;

        int kalanSayi = durum.klasorOgeleri(klasorId).size();
        klasorKucultmeKontrolu(durum, klasorId);
        MasaustuModelOnarici.butunlukDogrulaVeOnar(durum);

        if (kalanSayi == 1) return CIKARIM_VE_COZULDU;
        if (kalanSayi == 0) return CIKARIM_VE_SILINDI;
        return CIKARIM_NORMAL;
    }

    public static String klasorOlusturVeCokluEkleBellek(
            MasaustuModelDeposu.ModelDurumu durum,
            int sayfa,
            String klasorAdi,
            List<String> bilesenKimlikleri) {
        if (durum == null || bilesenKimlikleri == null || bilesenKimlikleri.isEmpty()) return null;
        String yeniKlasorId = bosKlasorOlusturBellek(durum, sayfa, klasorAdi);
        if (yeniKlasorId == null) return null;
        for (String kimlik : bilesenKimlikleri) {
            if (kimlik != null && kimlik.trim().length() > 0 && OgeTuru.kimliktenCoz(kimlik).klasorlenebilirMi()) {
                klasoreUygulamaEkleBellek(durum, yeniKlasorId, kimlik);
            }
        }
        return yeniKlasorId;
    }

    public static boolean klasorSilBellek(MasaustuModelDeposu.ModelDurumu durum, String klasorId) {
        if (durum == null || klasorId == null) return false;
        boolean degisti = false;
        for (int i = durum.ogeler.size() - 1; i >= 0; i--) {
            MasaustuKaydi kayit = durum.ogeler.get(i);
            if (klasorId.equals(kayit.container)
                    || (kayit.klasorMu() && klasorId.equals(kayit.getKlasorId()))) {
                durum.ogeler.remove(i);
                degisti = true;
            }
        }
        if (degisti) {
            MasaustuModelOnarici.dockSiralariniNormalizeEt(durum);
            MasaustuModelOnarici.butunlukDogrulaVeOnar(durum);
        }
        return degisti;
    }
}
