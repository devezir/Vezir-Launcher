package com.vezir.launcher.arayuz;

import com.vezir.launcher.AyarlarActivity;
import com.vezir.launcher.depo.KategoriYoneticisi;
import com.vezir.launcher.sistem.KlasorSimgeUretici;
import com.vezir.launcher.yardimci.LauncherLog;
import com.vezir.launcher.model.MasaustuKaydi;
import com.vezir.launcher.depo.MasaustuModelDeposu;
import com.vezir.launcher.model.OgeTuru;
import com.vezir.launcher.R;
import com.vezir.launcher.yardimci.SurukleBirakYardimcisi;
import com.vezir.launcher.model.SuruklemeVerisi;
import com.vezir.launcher.model.UygulamaBilgisi;




import android.app.Activity;
import android.view.View;

/**
 * Tam Ekran - Ana Ekran Sürükle/Bırak Hedef Değerlendirme ve Klasörleme Yardımcısı
 * AnaEkranActivity içindeki hücre hedefi önizleme, çakışma denetimi ve bırakma mutasyonlarını yönetir.
 */
public final class AnaEkranSuruklemeYardimcisi {

    public interface SuruklemeEtkilesimKontrolcusu {
        int getAktifSayfa();
        MasaustuGorunumKontrolcusu getMasaustuGorunumKontrolcusu();
        void dockYukle();
        void tazeleEtkilenenSayfalar(int kaynakSayfa, int hedefSayfa);
    }

    private CellLayout sonOnizlemeCellLayout;

    public int hedefModuHesaplaVeUygula(CellLayout cl, int aktifSayfa, SuruklemeVerisi veri, int targetX, int targetY) {
        int spanX = Math.max(1, veri.spanX);
        int spanY = Math.max(1, veri.spanY);
        int sutun = cl.getSutunSayisi();
        int satir = cl.getSatirSayisi();
        int clampedX = Math.max(0, Math.min(Math.max(0, sutun - spanX), targetX));
        int clampedY = Math.max(0, Math.min(Math.max(0, satir - spanY), targetY));

        View existingChild = cl.findChildAtCell(clampedX, clampedY);
        UygulamaBilgisi hedefApp = (existingChild != null && existingChild.getTag() instanceof UygulamaBilgisi)
                ? (UygulamaBilgisi) existingChild.getTag() : null;

        boolean suruklenenArac = OgeTuru.aracVeyaWidgetMi(veri.app.paketAdi);
        boolean suruklenenKlasor = OgeTuru.klasorMu(veri.app.paketAdi);
        boolean hedefArac = existingChild != null && (hedefApp == null || OgeTuru.aracVeyaWidgetMi(hedefApp.paketAdi));
        boolean hedefKlasor = hedefApp != null && OgeTuru.klasorMu(hedefApp.paketAdi);

        View kaynakView = (veri.kaynakTuru == SuruklemeVerisi.KAYNAK_MASAUSTU && veri.kaynakSayfa == aktifSayfa)
                ? cl.findChildAtCell(veri.kaynakCellX, veri.kaynakCellY) : null;
        boolean ayniOge = (existingChild != null && existingChild == kaynakView)
                || (hedefApp != null && UygulamaBilgisi.bilesenEslesiyorMu(veri.app.getBilesenKimligi(), hedefApp.getBilesenKimligi())
                && veri.kaynakTuru == SuruklemeVerisi.KAYNAK_MASAUSTU && veri.kaynakSayfa == aktifSayfa);
        boolean alanBos = cl.alanBosMu(clampedX, clampedY, spanX, spanY, kaynakView);

        return CellLayout.suruklemeHedefModuHesapla(
                suruklenenArac, suruklenenKlasor,
                existingChild != null, hedefArac, hedefKlasor,
                ayniOge, alanBos);
    }

    public void masaustuSurukleniyorGuncelle(
            SuruklemeEtkilesimKontrolcusu kontrolcu, SuruklemeVerisi veri, float screenX, float screenY) {
        if (kontrolcu == null || veri == null || veri.app == null) return;
        MasaustuGorunumKontrolcusu mgk = kontrolcu.getMasaustuGorunumKontrolcusu();
        if (mgk == null) return;
        int aktifSayfa = kontrolcu.getAktifSayfa();
        CellLayout cl = mgk.getSayfaCellLayout(aktifSayfa);
        if (cl == null) return;
        if (sonOnizlemeCellLayout != null && sonOnizlemeCellLayout != cl) {
            sonOnizlemeCellLayout.suruklemeHedefiniTemizle();
        }
        sonOnizlemeCellLayout = cl;

        int[] loc = new int[2];
        cl.getLocationOnScreen(loc);
        int[] cell = cl.pixelToCell(screenX - loc[0], screenY - loc[1]);
        int spanX = Math.max(1, veri.spanX);
        int spanY = Math.max(1, veri.spanY);
        int clampedX = Math.max(0, Math.min(Math.max(0, cl.getSutunSayisi() - spanX), cell[0]));
        int clampedY = Math.max(0, Math.min(Math.max(0, cl.getSatirSayisi() - spanY), cell[1]));
        int mod = hedefModuHesaplaVeUygula(cl, aktifSayfa, veri, clampedX, clampedY);
        cl.setSuruklemeHedefi(clampedX, clampedY, spanX, spanY, mod);
    }

    public void masaustuOnizlemeyiTemizle() {
        if (sonOnizlemeCellLayout != null) {
            sonOnizlemeCellLayout.suruklemeHedefiniTemizle();
            sonOnizlemeCellLayout = null;
        }
    }

    /**
     * Masaüstüne bırakılan öğeyi hücre matrisine (CellLayout) göre koordinatına yerleştirir veya klasörler.
     */
    public boolean masaustuneBirakilaniIsle(
            Activity aktivite,
            SuruklemeEtkilesimKontrolcusu kontrolcu,
            SuruklemeVerisi veri,
            float screenX,
            float screenY) {
        if (aktivite == null || kontrolcu == null || veri == null || veri.app == null) return false;
        if (ArayuzYardimcisi.kilitliMiVeUyar(aktivite)) {
            return false;
        }

        final UygulamaBilgisi suruklenenApp = veri.app;
        final int aktifSayfa = kontrolcu.getAktifSayfa();
        MasaustuGorunumKontrolcusu mgk = kontrolcu.getMasaustuGorunumKontrolcusu();
        final CellLayout cl = mgk != null ? mgk.getSayfaCellLayout(aktifSayfa) : null;
        if (cl == null) return false;

        int[] loc = new int[2];
        cl.getLocationOnScreen(loc);
        float relX = screenX - loc[0];
        float relY = screenY - loc[1];

        int[] targetCell = cl.pixelToCell(relX, relY);
        int targetX = targetCell[0];
        int targetY = targetCell[1];

        int hedefModu = hedefModuHesaplaVeUygula(cl, aktifSayfa, veri, targetX, targetY);
        if (hedefModu == CellLayout.HEDEF_ENGELLI) {
            ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.alan_dolu_widget_uyari));
            return true;
        }

        View existingChild = cl.findChildAtCell(targetX, targetY);
        UygulamaBilgisi hedefApp = (existingChild != null && existingChild.getTag() instanceof UygulamaBilgisi)
                ? (UygulamaBilgisi) existingChild.getTag() : null;

        // --- DURUM A: Bir simgenin veya klasörün tam üstüne bırakıldı (Klasörleme) ---
        if (hedefApp != null
                && !OgeTuru.aracVeyaWidgetMi(suruklenenApp.paketAdi)
                && !OgeTuru.aracVeyaWidgetMi(hedefApp.paketAdi)) {
            String suruklenenKimlik = suruklenenApp.getBilesenKimligi();
            String hedefKimlik = hedefApp.getBilesenKimligi();

            if (UygulamaBilgisi.bilesenEslesiyorMu(suruklenenKimlik, hedefKimlik)) {
                return true;
            }

            MasaustuModelDeposu.ModelDurumu model = MasaustuModelDeposu.yukle(aktivite);
            MasaustuKaydi hedefKayit = model.masaustundeBul(aktifSayfa, hedefKimlik);
            String hedefItemId = (hedefKayit != null) ? hedefKayit.id : null;

            // A.1: Hedef zaten bir klasör ise klasörün içine atomik olarak taşı
            if (OgeTuru.klasorMu(hedefApp.paketAdi)) {
                String kId = OgeTuru.onektenArindir(hedefApp.paketAdi);
                if (veri.kaynakTuru == SuruklemeVerisi.KAYNAK_KLASOR && kId.equals(veri.kaynakKlasorId)) {
                    return true;
                }
                boolean eklendi = MasaustuModelDeposu.klasoreOgeTasi(aktivite, kId, veri);
                if (eklendi) {
                    if (veri.kaynakTuru == SuruklemeVerisi.KAYNAK_DOCK) {
                        kontrolcu.dockYukle();
                    }
                    SurukleBirakYardimcisi.titresim(aktivite, 50);
                    KlasorSimgeUretici.onbellegiTemizle();
                    ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.klasore_eklendi_bildirim, suruklenenApp.etiket));
                    kontrolcu.tazeleEtkilenenSayfalar(
                            veri.kaynakTuru == SuruklemeVerisi.KAYNAK_MASAUSTU ? veri.kaynakSayfa : aktifSayfa, aktifSayfa);
                    return true;
                }
            }

            // A.2: Hedef normal bir uygulama ise ATOMİK OLARAK YENİ KLASÖR OLUŞTUR VE TAŞI
            if (!OgeTuru.klasorMu(suruklenenApp.paketAdi)) {
                String klasorAdi = "Klasör";
                try {
                    String kat1 = KategoriYoneticisi.getKategori(aktivite, hedefApp);
                    String kat2 = KategoriYoneticisi.getKategori(aktivite, suruklenenApp);
                    if (kat1 != null && kat1.equals(kat2) && !kat1.equals(KategoriYoneticisi.KAT_TUMU)) {
                        klasorAdi = kat1;
                    }
                } catch (Exception e) {
                    LauncherLog.d("AnaEkranSurukleme", "Klasor kategori adi belirlenemedi: " + e.getMessage());
                }

                String yeniKlasorId = MasaustuModelDeposu.klasorOlusturVeBirlestir(
                        aktivite, hedefItemId, aktifSayfa, hedefKimlik, veri, klasorAdi);
                if (yeniKlasorId != null) {
                    if (veri.kaynakTuru == SuruklemeVerisi.KAYNAK_DOCK) {
                        kontrolcu.dockYukle();
                    }
                    SurukleBirakYardimcisi.titresim(aktivite, 60);
                    KlasorSimgeUretici.onbellegiTemizle();
                    ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.yeni_klasor_olusturuldu_bildirim, suruklenenApp.etiket));
                    kontrolcu.tazeleEtkilenenSayfalar(
                            veri.kaynakTuru == SuruklemeVerisi.KAYNAK_MASAUSTU ? veri.kaynakSayfa : aktifSayfa, aktifSayfa);
                    return true;
                }
            }
        }

        // --- DURUM B: Boş bir hücreye bırakıldı (Atomik Koordinat Taşıması) ---
        SurukleBirakYardimcisi.titresim(aktivite, 40);

        int sutunSayisi = AyarlarActivity.getMasaustuSutunSayisi(aktivite);
        if (targetX + veri.spanX > sutunSayisi) {
            targetX = Math.max(0, sutunSayisi - veri.spanX);
        }

        MasaustuModelDeposu.masaustuneOgeTasi(aktivite, veri, aktifSayfa, targetX, targetY);

        if (veri.kaynakTuru == SuruklemeVerisi.KAYNAK_MASAUSTU && veri.kaynakSayfa == aktifSayfa) {
            ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.oge_konum_guncellendi, suruklenenApp.etiket));
            kontrolcu.tazeleEtkilenenSayfalar(aktifSayfa, aktifSayfa);
        } else if (veri.kaynakTuru == SuruklemeVerisi.KAYNAK_MASAUSTU) {
            ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.oge_sayfaya_tasindi, suruklenenApp.etiket, aktifSayfa + 1));
            kontrolcu.tazeleEtkilenenSayfalar(veri.kaynakSayfa, aktifSayfa);
        } else if (veri.kaynakTuru == SuruklemeVerisi.KAYNAK_DOCK) {
            ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.oge_sayfaya_tasindi, suruklenenApp.etiket, aktifSayfa + 1));
            kontrolcu.dockYukle();
            kontrolcu.tazeleEtkilenenSayfalar(aktifSayfa, aktifSayfa);
        } else if (veri.kaynakTuru == SuruklemeVerisi.KAYNAK_KLASOR) {
            ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.oge_masaustune_cikarildi, suruklenenApp.etiket));
            kontrolcu.dockYukle();
            kontrolcu.tazeleEtkilenenSayfalar(aktifSayfa, aktifSayfa);
        } else {
            ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.oge_sayfaya_eklendi, suruklenenApp.etiket, aktifSayfa + 1));
            kontrolcu.tazeleEtkilenenSayfalar(aktifSayfa, aktifSayfa);
        }
        return true;
    }
}
