package com.vezir.launcher.arayuz;

import com.vezir.launcher.AnaEkranActivity;
import com.vezir.launcher.depo.AyarBankasi;
import com.vezir.launcher.sistem.BilesenCozumleyici;
import com.vezir.launcher.sistem.HizliAraclarYoneticisi;
import com.vezir.launcher.depo.KisayolYoneticisi;
import com.vezir.launcher.model.KlasorOzet;
import com.vezir.launcher.sistem.KlasorSimgeUretici;
import com.vezir.launcher.yardimci.LauncherLog;
import com.vezir.launcher.model.MasaustuKaydi;
import com.vezir.launcher.depo.MasaustuModelDeposu;
import com.vezir.launcher.model.OgeTuru;
import com.vezir.launcher.R;
import com.vezir.launcher.SayfaliMasaustuGorunumu;
import com.vezir.launcher.model.SuruklemeVerisi;
import com.vezir.launcher.yardimci.TemaYoneticisi;
import com.vezir.launcher.model.UygulamaBilgisi;




import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Tam Ekran - Masaustu Gorunum ve Canli Izgara Kontrolcusu
 * Cok sayfali masaustu sayfa olusturma, sayfa noktalari, rozet guncelleme
 * ve Duzen Studyosu canli onizleme metodlarini AnaEkranActivity disinda yonetir (SRP).
 */
public class MasaustuGorunumKontrolcusu {

    private final AnaEkranActivity aktivite;
    private final SayfaliMasaustuGorunumu masaustuSayfaliGorunum;
    private final LinearLayout kapsayiciSayfaNoktalari;
    private final List<UygulamaBilgisi> tumUygulamalarListesi;
    private final List<CellLayout> sayfaCellLayoutlari = new ArrayList<CellLayout>();
    private WidgetYoneticisi aktifWidgetYoneticisi;
    private boolean geciciSayfaAktif = false;

    public MasaustuGorunumKontrolcusu(
            AnaEkranActivity aktivite,
            SayfaliMasaustuGorunumu masaustuSayfaliGorunum,
            LinearLayout kapsayiciSayfaNoktalari,
            List<UygulamaBilgisi> tumUygulamalarListesi) {
        this.aktivite = aktivite;
        this.masaustuSayfaliGorunum = masaustuSayfaliGorunum;
        this.kapsayiciSayfaNoktalari = kapsayiciSayfaNoktalari;
        this.tumUygulamalarListesi = tumUygulamalarListesi;
    }

    public CellLayout getSayfaCellLayout(int sayfa) {
        if (sayfa < 0 || sayfa >= sayfaCellLayoutlari.size()) return null;
        return sayfaCellLayoutlari.get(sayfa);
    }

    public void setIzgaraBoyutuTumSayfalar(int sutun, int satir) {
        for (CellLayout cl : sayfaCellLayoutlari) {
            if (cl != null) cl.setGridBoyutu(sutun, satir);
        }
    }

    public void masaustuIzgaraGuncelle(int sutun, int satir, boolean kilavuz) {
        for (CellLayout cl : sayfaCellLayoutlari) {
            if (cl != null) {
                cl.setGridBoyutu(sutun, satir);
                cl.setKilavuzGoster(kilavuz);
            }
        }
    }

    public void canliMasaustuSimgeBoyutuGuncelle(int olcek) {
        int dp56 = ArayuzYardimcisi.dpToPx(aktivite, 56 * (olcek / 100.0f));
        for (CellLayout cl : sayfaCellLayoutlari) {
            if (cl != null) {
                for (int i = 0; i < cl.getChildCount(); i++) {
                    View child = cl.getChildAt(i);
                    View box = child.findViewById(R.id.kapsayici_simge);
                    if (box != null) {
                        ViewGroup.LayoutParams lp = box.getLayoutParams();
                        if (lp != null) {
                            lp.width = dp56;
                            lp.height = dp56;
                            box.setLayoutParams(lp);
                        }
                    }
                }
            }
        }
    }

    public void canliEtiketGosterGuncelle(boolean goster) {
        for (CellLayout cl : sayfaCellLayoutlari) {
            if (cl != null) {
                for (int i = 0; i < cl.getChildCount(); i++) {
                    View child = cl.getChildAt(i);
                    View etiket = child.findViewById(R.id.oge_etiket);
                    if (etiket != null) {
                        etiket.setVisibility(goster ? View.VISIBLE : View.GONE);
                    }
                }
            }
        }
    }

    public void canliMasaustuDolguGuncelle(int dolguModu) {
        int dolguDp = (dolguModu == 0) ? 0 : (dolguModu == 2 ? 18 : 8);
        int px = ArayuzYardimcisi.dpToPx(aktivite, dolguDp);
        for (CellLayout cl : sayfaCellLayoutlari) {
            if (cl != null) {
                cl.setPadding(px, 0, px, 0);
            }
        }
    }

    public void canliKlasorSekliGuncelle(int sekil) {
        KlasorSimgeUretici.setKlasorSekli(aktivite, sekil);
        KlasorSimgeUretici.onbellegiTemizle();
        masaustuSayfalariniTazele();
        aktivite.dockYukle();
    }

    public void canliGecisEfektiGuncelle(int efekt) {
        if (masaustuSayfaliGorunum != null) {
            masaustuSayfaliGorunum.setGecisEfekti(efekt);
        }
    }

    public void masaustuRozetleriniGuncelle() {
        for (CellLayout cl : sayfaCellLayoutlari) {
            if (cl == null) continue;
            int childCount = cl.getChildCount();
            for (int i = 0; i < childCount; i++) {
                View child = cl.getChildAt(i);
                if (child != null && child.getTag() instanceof UygulamaBilgisi) {
                    UygulamaBilgisi app = (UygulamaBilgisi) child.getTag();
                    TextView rozet = (TextView) child.findViewById(R.id.oge_rozet);
                    rozetGuncelle(rozet, app.paketAdi);
                }
            }
        }
    }

    private void rozetGuncelle(TextView rozet, String paketAdi) {
        ArayuzYardimcisi.rozetGorunumuBagla(aktivite, rozet, paketAdi);
    }

    public void sayfaNoktalariniGuncelle(int aktifSayfa, int toplamSayfa) {
        if (kapsayiciSayfaNoktalari == null) return;
        kapsayiciSayfaNoktalari.removeAllViews();

        if (toplamSayfa <= 1) {
            kapsayiciSayfaNoktalari.setVisibility(View.GONE);
            return;
        }

        kapsayiciSayfaNoktalari.setVisibility(View.VISIBLE);
        int dp8 = ArayuzYardimcisi.dpToPx(aktivite, 8);
        int vurgu = TemaYoneticisi.getVurguRengi(aktivite);

        for (int i = 0; i < toplamSayfa; i++) {
            final int sayfaIndeksi = i;
            boolean geciciNokta = geciciSayfaAktif && i == toplamSayfa - 1;
            TextView nokta = new TextView(aktivite);
            nokta.setText(geciciNokta ? "+" : (i == aktifSayfa ? "●" : "○"));
            nokta.setTextSize(geciciNokta ? 15 : (i == aktifSayfa ? 13 : 11));
            nokta.setTextColor(i == aktifSayfa ? vurgu : 0x88FFFFFF);
            nokta.setGravity(Gravity.CENTER);
            nokta.setPadding(dp8, 0, dp8, 0);
            nokta.setClickable(true);
            nokta.setFocusable(true);
            nokta.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (masaustuSayfaliGorunum != null) {
                        masaustuSayfaliGorunum.sayfayaGit(sayfaIndeksi, true);
                    }
                }
            });
            kapsayiciSayfaNoktalari.addView(nokta);
        }
    }

    public void sayfayiArtirimliTazele(int sayfaNo) {
        ikiSayfayiArtirimliTazele(sayfaNo, sayfaNo);
    }

    /**
     * Sürükle-bırak sonrası tüm masaüstü ağacını yıkmak yerine yalnızca etkilenen
     * kaynak ve hedef sayfaların CellLayout görünümlerini artımlı (incremental) olarak günceller.
     */
    public void ikiSayfayiArtirimliTazele(int kaynakSayfa, int hedefSayfa) {
        if (masaustuSayfaliGorunum == null) {
            masaustuSayfalariniTazele();
            return;
        }
        MasaustuModelDeposu.ModelDurumu model = MasaustuModelDeposu.yukle(aktivite);
        int toplamSayfa = AyarBankasi.getSayfaSayisi(aktivite);
        if (sayfaCellLayoutlari.size() != toplamSayfa) {
            masaustuSayfalariniTazele();
            return;
        }

        List<KlasorOzet> tumKlasorler = model.klasorOzetleri();
        int sutun = AyarBankasi.getMasaustuSutun(aktivite);
        int satir = AyarBankasi.getMasaustuSatir(aktivite);

        if (kaynakSayfa >= 0 && kaynakSayfa < sayfaCellLayoutlari.size()) {
            CellLayout kaynakCl = sayfaCellLayoutlari.get(kaynakSayfa);
            if (kaynakCl != null) {
                sayfaCellLayoutDoldur(kaynakCl, kaynakSayfa, model.sayfaOgeleri(kaynakSayfa), tumKlasorler, sutun, satir);
            }
        }
        if (hedefSayfa != kaynakSayfa && hedefSayfa >= 0 && hedefSayfa < sayfaCellLayoutlari.size()) {
            CellLayout hedefCl = sayfaCellLayoutlari.get(hedefSayfa);
            if (hedefCl != null) {
                sayfaCellLayoutDoldur(hedefCl, hedefSayfa, model.sayfaOgeleri(hedefSayfa), tumKlasorler, sutun, satir);
            }
        }
    }

    public void masaustuSayfalariniTazele() {
        if (masaustuSayfaliGorunum == null) return;

        MasaustuModelDeposu.ModelDurumu model = MasaustuModelDeposu.yukle(aktivite);
        int sutun = AyarBankasi.getMasaustuSutun(aktivite);
        int satir = AyarBankasi.getMasaustuSatir(aktivite);

        if (model.masaustuBosMu() && !tumUygulamalarListesi.isEmpty()) {
            if (MasaustuModelDeposu.sonVeriBozukMu()) {
                LauncherLog.e("MasaustuGorunumKontrolcusu", "Bozuk masaustu JSON tespit edildi; otomatik ilk kurulum ezmesi engellendi.");
                ArayuzYardimcisi.toastUzun(aktivite, aktivite.getString(R.string.veri_karantina_uyarisi));
            } else if (AyarBankasi.isTekKatmanModu(aktivite)) {
                MasaustuModelDeposu.tumUygulamalariMasaustuneSerp(aktivite, tumUygulamalarListesi);
                model = MasaustuModelDeposu.yukle(aktivite);
            } else {
                final int limit = Math.min(8, tumUygulamalarListesi.size());
                final int fSutun = sutun;
                MasaustuModelDeposu.modelMutasyonuCalistir(aktivite, new MasaustuModelDeposu.ModelMutasyonu() {
                    @Override
                    public boolean uygula(MasaustuModelDeposu.ModelDurumu durum) {
                        if (!durum.masaustuBosMu()) return false;
                        for (int i = 0; i < limit; i++) {
                            String kimlik = tumUygulamalarListesi.get(i).getBilesenKimligi();
                            durum.ogeler.add(new MasaustuKaydi(
                                    MasaustuModelDeposu.yeniIdUret("init"),
                                    MasaustuKaydi.turBelirle(kimlik),
                                    kimlik,
                                    "",
                                    MasaustuKaydi.CONTAINER_MASAUSTU,
                                    0, i % fSutun, i / fSutun, 1, 1));
                        }
                        MasaustuModelDeposu.butunlukDogrulaVeOnar(durum);
                        return true;
                    }
                });
                model = MasaustuModelDeposu.yukle(aktivite);
            }
        }

        int toplamSayfa = AyarBankasi.getSayfaSayisi(aktivite);
        List<KlasorOzet> tumKlasorler = model.klasorOzetleri();

        masaustuSayfaliGorunum.removeAllViews();
        sayfaCellLayoutlari.clear();
        geciciSayfaAktif = false;

        this.aktifWidgetYoneticisi = aktivite.getWidgetYoneticisi();

        for (int i = 0; i < toplamSayfa; i++) {
            CellLayout cl = bosSayfaGorunumuOlustur(sutun, satir);
            sayfaCellLayoutDoldur(cl, i, model.sayfaOgeleri(i), tumKlasorler, sutun, satir);
        }

        sayfaNoktalariniGuncelle(masaustuSayfaliGorunum.getAktifSayfa(), toplamSayfa);
    }

    private CellLayout bosSayfaGorunumuOlustur(int sutun, int satir) {
        LinearLayout sayfaKapsayici = new LinearLayout(aktivite);
        sayfaKapsayici.setOrientation(LinearLayout.VERTICAL);
        sayfaKapsayici.setClipChildren(false);
        sayfaKapsayici.setClipToPadding(false);
        sayfaKapsayici.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        CellLayout cl = new CellLayout(aktivite);
        cl.setGridBoyutu(sutun, satir);
        int dp6 = ArayuzYardimcisi.dpToPx(aktivite, 6);
        cl.setPadding(dp6, dp6, dp6, dp6);

        FrameLayout clKapsayici = new FrameLayout(aktivite);
        clKapsayici.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1.0f
        ));
        clKapsayici.addView(cl, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        sayfaCellLayoutlari.add(cl);
        sayfaKapsayici.addView(clKapsayici);
        masaustuSayfaliGorunum.addView(sayfaKapsayici);
        return cl;
    }

    public int geciciBosSayfaEkle() {
        if (masaustuSayfaliGorunum == null) return -1;
        if (geciciSayfaAktif) {
            return sayfaCellLayoutlari.size() - 1;
        }
        int mevcut = sayfaCellLayoutlari.size();
        if (mevcut >= MasaustuModelDeposu.MAKS_SAYFA_SAYISI) {
            return -1;
        }
        int sutun = AyarBankasi.getMasaustuSutun(aktivite);
        int satir = AyarBankasi.getMasaustuSatir(aktivite);
        bosSayfaGorunumuOlustur(sutun, satir);
        geciciSayfaAktif = true;
        sayfaNoktalariniGuncelle(mevcut, mevcut + 1);
        return mevcut;
    }

    public void geciciBosSayfayiTemizle() {
        if (!geciciSayfaAktif || masaustuSayfaliGorunum == null) return;
        geciciSayfaAktif = false;
        int kaliciSayfa = AyarBankasi.getSayfaSayisi(aktivite);
        while (sayfaCellLayoutlari.size() > kaliciSayfa && sayfaCellLayoutlari.size() > 1) {
            int son = sayfaCellLayoutlari.size() - 1;
            sayfaCellLayoutlari.remove(son);
            if (son < masaustuSayfaliGorunum.getChildCount()) {
                masaustuSayfaliGorunum.removeViewAt(son);
            }
        }
        int toplam = sayfaCellLayoutlari.size();
        int aktif = masaustuSayfaliGorunum.getAktifSayfa();
        if (aktif >= toplam && toplam > 0) {
            masaustuSayfaliGorunum.sayfayaGit(toplam - 1, true);
            aktif = toplam - 1;
        }
        sayfaNoktalariniGuncelle(aktif, toplam);
    }

    private void sayfaCellLayoutDoldur(
            CellLayout cl,
            final int sayfaNo,
            List<MasaustuKaydi> ogeler,
            List<KlasorOzet> tumKlasorler,
            int sutun,
            int satir) {
        if (cl == null) return;
        cl.removeAllViews();
        cl.setGridBoyutu(sutun, satir);

        List<UygulamaBilgisi> kisayollar = KisayolYoneticisi.sayfadakiKisayollariAl(aktivite, sayfaNo);

        if (ogeler != null) {
            for (final MasaustuKaydi oge : ogeler) {
                if (oge == null || oge.bilesenKimligi == null) continue;

                if (HizliAraclarYoneticisi.ARAC_SERIT_GUC.equals(oge.bilesenKimligi)
                        || HizliAraclarYoneticisi.ARAC_SERIT_ARAMA.equals(oge.bilesenKimligi)) {
                    seritGorunumuBagla(cl, sayfaNo, oge);
                    continue;
                }

                if (OgeTuru.widgetMi(oge.bilesenKimligi) && aktifWidgetYoneticisi != null) {
                    try {
                        int widgetId = Integer.parseInt(OgeTuru.onektenArindir(oge.bilesenKimligi));
                        View wView = aktifWidgetYoneticisi.widgetGorunumuOlustur(
                                aktivite, widgetId, oge, sayfaNo, cl, null,
                                new WidgetYoneticisi.WidgetIslemDinleyici() {
                                    @Override
                                    public void onWidgetlerGuncellendi() {
                                        masaustuSayfalariniTazele();
                                    }
                                });
                        if (wView != null) {
                            CellLayout.LayoutParams wlp = new CellLayout.LayoutParams(
                                    oge.cellX, oge.cellY, oge.spanX, oge.spanY);
                            cl.addView(wView, wlp);
                        }
                    } catch (Throwable t) {
                        LauncherLog.d("MasaustuGorunum", "Widget gorunumu baglanamadi: " + t.getMessage());
                    }
                    continue;
                }

                UygulamaBilgisi app = BilesenCozumleyici.kimliktenCozumle(
                        aktivite, oge.bilesenKimligi, tumUygulamalarListesi, tumKlasorler);
                if (app != null) {
                    View iconView = masaustuOgeGorunumuOlustur(app, sayfaNo, oge.cellX, oge.cellY, oge.id);
                    CellLayout.LayoutParams lp = new CellLayout.LayoutParams(oge.cellX, oge.cellY, oge.spanX, oge.spanY);
                    cl.addView(iconView, lp);
                }
            }
        }

        for (UygulamaBilgisi k : kisayollar) {
            boolean zatenVar = false;
            if (ogeler != null) {
                for (MasaustuKaydi o : ogeler) {
                    if (UygulamaBilgisi.bilesenEslesiyorMu(o.bilesenKimligi, k.getBilesenKimligi())) {
                        zatenVar = true;
                        break;
                    }
                }
            }
            if (!zatenVar) {
                int kX = 0, kY = 0;
                boolean b = false;
                for (int r = 0; r < satir; r++) {
                    for (int c = 0; c < sutun; c++) {
                        if (!cl.isCellOccupied(c, r)) {
                            kX = c; kY = r; b = true; break;
                        }
                    }
                    if (b) break;
                }
                MasaustuModelDeposu.masaustuneOgeEkle(aktivite, sayfaNo, k.paketAdi, kX, kY, 1, 1);
                View iconView = masaustuOgeGorunumuOlustur(k, sayfaNo, kX, kY, null);
                CellLayout.LayoutParams lp = new CellLayout.LayoutParams(kX, kY, 1, 1);
                cl.addView(iconView, lp);
            }
        }
    }

    private void seritGorunumuBagla(CellLayout cl, final int sayfaNo, final MasaustuKaydi oge) {
        final boolean gucSeridi = HizliAraclarYoneticisi.ARAC_SERIT_GUC.equals(oge.bilesenKimligi);
        String baslik = aktivite.getString(gucSeridi ? R.string.arac_serit_guc_baslik : R.string.arac_serit_arama_baslik);
        Drawable seritSimge = HizliAraclarYoneticisi.cizAracSimgesi(aktivite, oge.bilesenKimligi);
        final UygulamaBilgisi seritApp = new UygulamaBilgisi(baslik, oge.bilesenKimligi, "", seritSimge);

        View.OnLongClickListener uzunBasma = new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                return aktivite.suruklemeBaslat(
                        v,
                        new SuruklemeVerisi(seritApp, SuruklemeVerisi.KAYNAK_MASAUSTU,
                                sayfaNo, oge.cellX, oge.cellY, oge.spanX, oge.spanY).withItemId(oge.id)
                );
            }
        };

        View seritView = gucSeridi
                ? HizliAraclarYoneticisi.seritGorunumuOlustur(aktivite, sayfaNo, oge, uzunBasma, new Runnable() {
                    @Override
                    public void run() {
                        sayfayiArtirimliTazele(sayfaNo);
                    }
                })
                : HizliAraclarYoneticisi.aramaSeritGorunumuOlustur(aktivite, sayfaNo, oge, uzunBasma, new Runnable() {
                    @Override
                    public void run() {
                        aktivite.cekmeceyiAc();
                    }
                }, new Runnable() {
                    @Override
                    public void run() {
                        aktivite.sesliAramaBaslat();
                    }
                });

        if (seritView != null) {
            seritView.setTag(seritApp);
            CellLayout.LayoutParams lp = new CellLayout.LayoutParams(oge.cellX, oge.cellY, oge.spanX, oge.spanY);
            cl.addView(seritView, lp);
        }
    }

    private View masaustuOgeGorunumuOlustur(final UygulamaBilgisi app, final int sayfaNo, final int cellX, final int cellY, final String itemId) {
        View view = aktivite.getLayoutInflater().inflate(R.layout.oge_uygulama, null, false);
        view.setTag(app);

        boolean etiketGoster = AyarBankasi.isEtiketlerGoster(aktivite);
        int olcek = AyarBankasi.getMasaustuSimgeBoyutu(aktivite);
        ArayuzYardimcisi.uygulamaGorunumuBagla(aktivite, view, app, etiketGoster, olcek);

        final SuruklemeVerisi suruklemeVerisi = new SuruklemeVerisi(app, SuruklemeVerisi.KAYNAK_MASAUSTU, sayfaNo, cellX, cellY).withItemId(itemId);
        Runnable yukariKaydirma = OgeTuru.klasorMu(app.paketAdi)
                ? new Runnable() {
                    @Override
                    public void run() {
                        aktivite.klasoruAc(app.paketAdi, true);
                    }
                }
                : null;
        NovaUzunBasmaYardimcisi.bagla(aktivite, view, new NovaUzunBasmaYardimcisi.UzunBasmaAksiyonu() {
            @Override
            public void onPopupGoster(View kaynakView) {
                HizliEylemlerDiyalogu.gosterNovaPopup(
                        aktivite,
                        kaynakView,
                        app,
                        suruklemeVerisi,
                        new HizliEylemlerDiyalogu.IslemDinleyici() {
                            @Override
                            public void listeYenile() {
                                aktivite.uygulamalariYukle();
                            }
                        },
                        null
                );
            }

            @Override
            public boolean onSuruklemeBaslat(View kaynakView) {
                return aktivite.suruklemeBaslat(kaynakView, suruklemeVerisi);
            }

            @Override
            public void onKisaTiklama(View kaynakView) {
                if (OgeTuru.aracMu(app.paketAdi)) {
                    HizliAraclarYoneticisi.araciCalistir(aktivite, app.paketAdi, new Runnable() {
                        @Override
                        public void run() {
                            masaustuSayfalariniTazele();
                            aktivite.dockYukle();
                        }
                    });
                    return;
                }
                if (OgeTuru.klasorMu(app.paketAdi)) {
                    aktivite.klasoruAc(app.paketAdi);
                } else {
                    aktivite.uygulamaBaslat(app);
                }
            }
        }, yukariKaydirma);

        return view;
    }
}
