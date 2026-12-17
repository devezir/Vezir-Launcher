package com.vezir.launcher.arayuz;

import com.vezir.launcher.AnaEkranActivity;
import com.vezir.launcher.depo.AyarBankasi;
import com.vezir.launcher.depo.KategoriYoneticisi;
import com.vezir.launcher.depo.KisayolYoneticisi;
import com.vezir.launcher.model.KlasorOzet;
import com.vezir.launcher.sistem.KlasorSimgeUretici;
import com.vezir.launcher.yardimci.LauncherLog;
import com.vezir.launcher.depo.MasaustuModelDeposu;
import com.vezir.launcher.depo.OzelEtiketYoneticisi;
import com.vezir.launcher.depo.OzelSimgeYoneticisi;
import com.vezir.launcher.R;
import com.vezir.launcher.sistem.SimgeOnbellegi;
import com.vezir.launcher.sistem.SimgePaketiYoneticisi;
import com.vezir.launcher.model.SuruklemeVerisi;
import com.vezir.launcher.model.UygulamaBilgisi;
import com.vezir.launcher.yardimci.UyumYardimcisi;




import android.app.Activity;
import android.content.pm.PackageManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Tam Ekran - Hızlı Eylemler Alt Diyalogları (SRP)
 * HizliEylemlerDiyalogu sınıfının özel simge, adlandırma, sayfa, kategori, klasör
 * ve uzun basma özelleştirme alt diyaloglarını izole eder.
 */
public final class HizliEylemAltDiyaloglari {

    private HizliEylemAltDiyaloglari() {}

    public static void ozelSimgeSecimDiyalogu(
            final Activity aktivite,
            final UygulamaBilgisi app,
            final HizliEylemlerDiyalogu.IslemDinleyici dinleyici) {
        final SimgePaketiYoneticisi motor = new SimgePaketiYoneticisi(aktivite);
        final List<SimgePaketiYoneticisi.SimgePaketiBilgisi> paketler = motor.yukluPaketleriBul();

        List<String> basliklar = new ArrayList<String>();
        basliklar.add(aktivite.getString(R.string.simge_varsayilan_tema));
        basliklar.add(aktivite.getString(R.string.simge_galeriden_sec));
        for (SimgePaketiYoneticisi.SimgePaketiBilgisi p : paketler) {
            basliklar.add("🎨 " + p.baslik);
        }

        AyarDiyalogYardimcisi.listeSecimDiyalogu(
            aktivite,
            aktivite.getString(R.string.ozel_simge_sec_baslik, app.etiket),
            basliklar.toArray(new CharSequence[0]),
            new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                @Override
                public void onSecildi(int which) {
                    if (which == 1) {
                        OzelSimgeYoneticisi.galeriSeciminiBaslat(aktivite, app.getBilesenKimligi(), app.paketAdi);
                        return;
                    }
                    if (which == 0) {
                        OzelSimgeYoneticisi.setOzelSimge(aktivite, app.getBilesenKimligi(), app.paketAdi, null);
                    } else {
                        String secilen = paketler.get(which - 2).paketAdi;
                        OzelSimgeYoneticisi.setOzelSimge(aktivite, app.getBilesenKimligi(), app.paketAdi, secilen);
                    }
                    SimgeOnbellegi.paketTemizle(app.paketAdi);
                    KlasorSimgeUretici.onbellegiTemizle();
                    try {
                        PackageManager pm = aktivite.getPackageManager();
                        android.graphics.drawable.Drawable ham = null;
                        if (app.etkinlikAdi != null && app.etkinlikAdi.length() > 0) {
                            ham = pm.getActivityIcon(new android.content.ComponentName(app.paketAdi, app.etkinlikAdi));
                        } else {
                            ham = pm.getApplicationIcon(app.paketAdi);
                        }
                        app.simge = motor.simgeyiGetir(app.paketAdi, app.etkinlikAdi, ham);
                    } catch (Throwable t) {
                        LauncherLog.d("HizliEylemAltDiyaloglari", "Anlik simge yenileme uyarisi: " + t.getMessage());
                    }
                    ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.simge_guncellendi));
                    if (aktivite instanceof AnaEkranActivity) {
                        ((AnaEkranActivity) aktivite).uygulamalariYukle();
                        ((AnaEkranActivity) aktivite).masaustuSayfalariniTazele();
                    }
                    if (dinleyici != null) dinleyici.listeYenile();
                }
            }
        );
    }

    public static void adlandirDiyalogu(
            final Activity aktivite,
            final UygulamaBilgisi app,
            final HizliEylemlerDiyalogu.IslemDinleyici dinleyici) {
        AyarDiyalogYardimcisi.metinGirdiDiyalogu(aktivite, aktivite.getString(R.string.yeniden_adlandir), app.etiket, null, new AyarDiyalogYardimcisi.MetinGirdiDinleyicisi() {
            @Override
            public void onMetinGirildi(String yeniAd) {
                String kimlik = app.getBilesenKimligi();
                if (yeniAd.length() > 0) {
                    app.etiket = yeniAd;
                    OzelEtiketYoneticisi.setEtiket(aktivite, kimlik, yeniAd);
                } else {
                    OzelEtiketYoneticisi.setEtiket(aktivite, kimlik, null);
                    try {
                        PackageManager pm = aktivite.getPackageManager();
                        if (app.etkinlikAdi != null && !app.etkinlikAdi.isEmpty()) {
                            android.content.ComponentName cn = new android.content.ComponentName(app.paketAdi, app.etkinlikAdi);
                            android.content.pm.ActivityInfo aInfo = pm.getActivityInfo(cn, 0);
                            app.etiket = aInfo.loadLabel(pm).toString();
                        } else {
                            android.content.pm.ApplicationInfo ai = UyumYardimcisi.uygulamaBilgisiAl(pm, app.paketAdi);
                            app.etiket = pm.getApplicationLabel(ai).toString();
                        }
                    } catch (Throwable t) {
                        LauncherLog.d("HizliEylemAltDiyaloglari", "Sistem etiketi alinamadi: " + t.getMessage());
                    }
                }
                ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.uygulama_adi_guncellendi));
                SimgeOnbellegi.etiketGuncelle(kimlik, app.etiket);
                if (yeniAd.length() == 0) {
                    SimgeOnbellegi.paketTemizle(app.paketAdi);
                }
                if (dinleyici != null) {
                    dinleyici.listeYenile();
                }
                if (aktivite instanceof AnaEkranActivity) {
                    AnaEkranActivity ana = (AnaEkranActivity) aktivite;
                    ana.uygulamalariYukle();
                    ana.masaustuSayfalariniTazele();
                    ana.dockYukle();
                }
            }
        });
    }

    public static void klasorAdDegistirIsle(
            final Activity aktivite,
            final String klasorId,
            final String mevcutAd,
            final HizliEylemlerDiyalogu.IslemDinleyici dinleyici) {
        AyarDiyalogYardimcisi.metinGirdiDiyalogu(aktivite, aktivite.getString(R.string.klasor_adi_girdi_baslik), mevcutAd, null, new AyarDiyalogYardimcisi.MetinGirdiDinleyicisi() {
            @Override
            public void onMetinGirildi(String yeniAd) {
                if (yeniAd != null && yeniAd.length() > 0) {
                    MasaustuModelDeposu.klasorAdiDegistir(aktivite, klasorId, yeniAd);
                    if (dinleyici != null) dinleyici.listeYenile();
                }
            }
        });
    }

    public static void sayfaSecimDiyalogu(
            final Activity aktivite,
            final UygulamaBilgisi app,
            final HizliEylemlerDiyalogu.IslemDinleyici dinleyici) {
        sayfaSecimDiyalogu(aktivite, app, null, dinleyici);
    }

    public static void sayfaSecimDiyalogu(
            final Activity aktivite,
            final UygulamaBilgisi app,
            final SuruklemeVerisi veri,
            final HizliEylemlerDiyalogu.IslemDinleyici dinleyici) {
        int toplamSayfa = AyarBankasi.getSayfaSayisi(aktivite);
        String[] sayfalar = new String[toplamSayfa];
        for (int i = 0; i < toplamSayfa; i++) {
            sayfalar[i] = aktivite.getString(R.string.sayfa_secim_oge_bicim, i + 1);
        }

        AyarDiyalogYardimcisi.listeSecimDiyalogu(
            aktivite,
            aktivite.getString(R.string.masaustu_sayfasi_sec_baslik),
            sayfalar,
            new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                @Override
                public void onSecildi(int which) {
                    if (veri != null && veri.kaynakTuru == SuruklemeVerisi.KAYNAK_MASAUSTU) {
                        MasaustuModelDeposu.masaustuneOgeTasi(aktivite, veri, which, 0, 0);
                        ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.oge_sayfaya_tasindi, app.etiket, which + 1));
                    } else {
                        MasaustuModelDeposu.masaustuneOgeTasi(
                                aktivite,
                                new SuruklemeVerisi(app, SuruklemeVerisi.KAYNAK_CEKMECE),
                                which, 0, 0);
                        ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.oge_sayfaya_eklendi, app.etiket, which + 1));
                    }
                    if (dinleyici != null) dinleyici.listeYenile();
                }
            }
        );
    }

    public static void kategoriSecimDiyalogu(
            final Activity aktivite,
            final UygulamaBilgisi app,
            final HizliEylemlerDiyalogu.IslemDinleyici dinleyici) {
        final List<String> kategoriler = KategoriYoneticisi.getKategoriler(aktivite);
        final List<String> secenekListesi = new ArrayList<String>(kategoriler);
        secenekListesi.add(aktivite.getString(R.string.yeni_kategori_olustur_oge));

        AyarDiyalogYardimcisi.listeSecimDiyalogu(
            aktivite,
            aktivite.getString(R.string.kategori_belirle_baslik, app.etiket),
            secenekListesi.toArray(new CharSequence[0]),
            new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                @Override
                public void onSecildi(int which) {
                    if (which == secenekListesi.size() - 1) {
                        yeniKategoriDiyalogu(aktivite, app, dinleyici);
                    } else {
                        String secilen = kategoriler.get(which);
                        KategoriYoneticisi.kategoriAta(aktivite, app.paketAdi, secilen);
                        ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.kategori_atandi_bildirim, app.etiket, secilen));
                        if (dinleyici != null) dinleyici.listeYenile();
                    }
                }
            }
        );
    }

    public static void yeniKategoriDiyalogu(
            final Activity aktivite,
            final UygulamaBilgisi app,
            final HizliEylemlerDiyalogu.IslemDinleyici dinleyici) {
        AyarDiyalogYardimcisi.metinGirdiDiyalogu(
                aktivite,
                aktivite.getString(R.string.yeni_kategori_baslik),
                null,
                aktivite.getString(R.string.yeni_kategori_ipucu),
                new AyarDiyalogYardimcisi.MetinGirdiDinleyicisi() {
            @Override
            public void onMetinGirildi(String ad) {
                if (ad.length() > 0) {
                    KategoriYoneticisi.kategoriEkle(aktivite, ad);
                    KategoriYoneticisi.kategoriAta(aktivite, app.paketAdi, ad);
                    ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.yeni_kategori_olusturuldu, ad));
                    if (dinleyici != null) dinleyici.listeYenile();
                }
            }
        });
    }

    public static void klasorSecimDiyalogu(
            final Activity aktivite,
            final UygulamaBilgisi app,
            final SuruklemeVerisi veri,
            final HizliEylemlerDiyalogu.IslemDinleyici dinleyici) {
        final List<KlasorOzet> klasorler = MasaustuModelDeposu.yukle(aktivite).klasorOzetleri();
        List<String> basliklar = new ArrayList<String>();
        basliklar.add(aktivite.getString(R.string.yeni_klasor_olustur_oge));
        for (KlasorOzet k : klasorler) {
            basliklar.add(aktivite.getString(R.string.klasor_oge_sayisi_satir, k.ad, k.paketler.size()));
        }

        AyarDiyalogYardimcisi.listeSecimDiyalogu(
            aktivite,
            aktivite.getString(R.string.klasore_ekle),
            basliklar.toArray(new CharSequence[0]),
            new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                @Override
                public void onSecildi(int which) {
                    if (which == 0) {
                        AyarDiyalogYardimcisi.metinGirdiDiyalogu(
                                aktivite,
                                aktivite.getString(R.string.klasor_olustur),
                                null,
                                aktivite.getString(R.string.klasor_adi_girdi_baslik),
                                new AyarDiyalogYardimcisi.MetinGirdiDinleyicisi() {
                            @Override
                            public void onMetinGirildi(final String ad) {
                                if (ad == null || ad.trim().length() == 0) return;
                                final String appKimlik = app.getBilesenKimligi();
                                final int aktifSayfa = (aktivite instanceof AnaEkranActivity)
                                        ? ((AnaEkranActivity) aktivite).getAktifSayfa() : 0;

                                List<UygulamaBilgisi> adaylar = new ArrayList<UygulamaBilgisi>();
                                if (aktivite instanceof AnaEkranActivity) {
                                    for (UygulamaBilgisi u : ((AnaEkranActivity) aktivite).getTumUygulamalarListesi()) {
                                        if (u != null && !UygulamaBilgisi.bilesenEslesiyorMu(u.getBilesenKimligi(), appKimlik)) {
                                            adaylar.add(u);
                                        }
                                    }
                                }
                                if (adaylar.isEmpty()) {
                                    List<String> tek = new ArrayList<String>();
                                    tek.add(appKimlik);
                                    MasaustuModelDeposu.klasorOlusturVeCokluEkle(aktivite, aktifSayfa, ad.trim(), tek);
                                    if (veri != null && (veri.kaynakTuru == SuruklemeVerisi.KAYNAK_MASAUSTU || veri.kaynakTuru == SuruklemeVerisi.KAYNAK_DOCK)) {
                                        MasaustuModelDeposu.ogeKaldir(aktivite, veri.itemId, veri.kaynakTuru, veri.kaynakSayfa, appKimlik);
                                    }
                                    ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.klasore_eklendi_mesaj, app.etiket, ad));
                                    if (dinleyici != null) dinleyici.listeYenile();
                                    return;
                                }

                                final List<UygulamaBilgisi> sonAdaylar = adaylar;
                                String[] adlar = new String[sonAdaylar.size()];
                                boolean[] secimler = new boolean[sonAdaylar.size()];
                                for (int i = 0; i < sonAdaylar.size(); i++) {
                                    adlar[i] = sonAdaylar.get(i).etiket;
                                }
                                AyarDiyalogYardimcisi.cokluSecimDiyalogu(
                                    aktivite,
                                    aktivite.getString(R.string.klasor_ikinci_uygulama_sec, ad),
                                    adlar,
                                    secimler,
                                    aktivite.getString(R.string.tamam),
                                    new AyarDiyalogYardimcisi.CokluSecimDinleyicisi() {
                                        @Override
                                        public void onOnaylandi(boolean[] sonSecimler) {
                                            List<String> secilenKimlikler = new ArrayList<String>();
                                            secilenKimlikler.add(appKimlik);
                                            for (int i = 0; i < sonSecimler.length; i++) {
                                                if (sonSecimler[i]) {
                                                    secilenKimlikler.add(sonAdaylar.get(i).getBilesenKimligi());
                                                }
                                            }
                                            if (secilenKimlikler.size() < 2) {
                                                ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.klasor_en_az_iki_uyari));
                                                return;
                                            }
                                            if (veri != null && (veri.kaynakTuru == SuruklemeVerisi.KAYNAK_MASAUSTU || veri.kaynakTuru == SuruklemeVerisi.KAYNAK_DOCK)) {
                                                MasaustuModelDeposu.ogeKaldir(aktivite, veri.itemId, veri.kaynakTuru, veri.kaynakSayfa, appKimlik);
                                            }
                                            MasaustuModelDeposu.klasorOlusturVeCokluEkle(aktivite, aktifSayfa, ad.trim(), secilenKimlikler);
                                            ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.klasor_olusturuldu_ad, ad));
                                            if (dinleyici != null) dinleyici.listeYenile();
                                        }
                                    }
                                );
                            }
                        });
                    } else {
                        KlasorOzet secilen = klasorler.get(which - 1);
                        boolean eklendi;
                        if (veri != null) {
                            eklendi = MasaustuModelDeposu.klasoreOgeTasi(aktivite, secilen.id, veri);
                        } else {
                            eklendi = MasaustuModelDeposu.klasoreUygulamaEkle(aktivite, secilen.id, app.getBilesenKimligi());
                        }
                        if (eklendi) {
                            ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.klasore_eklendi_mesaj, app.etiket, secilen.ad));
                            if (dinleyici != null) dinleyici.listeYenile();
                        } else {
                            ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.klasorde_zaten_var, app.etiket));
                        }
                    }
                }
            }
        );
    }

    public static void uzunBasmaOzellestirDiyalogu(final Activity aktivite, final boolean masaustuMu) {
        if (aktivite == null) return;
        final String[] anahtarlar = masaustuMu
                ? new String[]{"uygulama_kisayollari", "adlandir", "ozel_simge", "kaydirma", "dock", "klasor", "kilit", "uygulama_bilgisi", "kaldir"}
                : new String[]{"uygulama_kisayollari", "masaustune_ekle", "dock", "klasor", "kategori", "gizle", "adlandir", "ozel_simge", "kilit", "uygulama_bilgisi", "play_store", "kaldir"};
        final String[] etiketler = masaustuMu
                ? new String[]{
                    aktivite.getString(R.string.uzun_basma_uygulama_kisayollari),
                    aktivite.getString(R.string.popup_yeniden_adlandir),
                    aktivite.getString(R.string.popup_ozel_simge_sec),
                    aktivite.getString(R.string.uzun_basma_opt_kaydirma),
                    aktivite.getString(R.string.uzun_basma_opt_dock),
                    aktivite.getString(R.string.popup_klasore_ekle),
                    aktivite.getString(R.string.uzun_basma_opt_kilit),
                    aktivite.getString(R.string.popup_uygulama_bilgisi),
                    aktivite.getString(R.string.popup_uygulamayi_sil)
                }
                : new String[]{
                    aktivite.getString(R.string.uzun_basma_uygulama_kisayollari),
                    aktivite.getString(R.string.popup_masaustune_ekle),
                    aktivite.getString(R.string.uzun_basma_opt_dock),
                    aktivite.getString(R.string.popup_klasore_ekle),
                    aktivite.getString(R.string.uzun_basma_opt_kategori),
                    aktivite.getString(R.string.popup_menude_gizle),
                    aktivite.getString(R.string.popup_yeniden_adlandir),
                    aktivite.getString(R.string.popup_ozel_simge_sec),
                    aktivite.getString(R.string.uzun_basma_opt_kilit),
                    aktivite.getString(R.string.popup_uygulama_bilgisi),
                    aktivite.getString(R.string.uzun_basma_opt_play),
                    aktivite.getString(R.string.popup_uygulamayi_sil)
                };

        java.util.Set<String> devreDisi = AyarBankasi.getUzunBasmaDevreDisiOgeler(aktivite, masaustuMu);
        final boolean[] secimler = new boolean[anahtarlar.length];
        for (int i = 0; i < anahtarlar.length; i++) {
            secimler[i] = !devreDisi.contains(anahtarlar[i]);
        }
        AyarDiyalogYardimcisi.cokluSecimDiyalogu(
            aktivite,
            aktivite.getString(masaustuMu ? R.string.uzun_basma_masaustu_baslik : R.string.uzun_basma_cekmece_baslik),
            etiketler,
            secimler,
            aktivite.getString(R.string.tamam),
            new AyarDiyalogYardimcisi.CokluSecimDinleyicisi() {
                @Override
                public void onOnaylandi(boolean[] sonSecimler) {
                    java.util.Set<String> yeniDevreDisi = new java.util.HashSet<String>();
                    for (int i = 0; i < anahtarlar.length; i++) {
                        if (!sonSecimler[i]) yeniDevreDisi.add(anahtarlar[i]);
                    }
                    AyarBankasi.setUzunBasmaDevreDisiOgeler(aktivite, masaustuMu, yeniDevreDisi);
                    ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.uzun_basma_guncellendi));
                }
            }
        );
    }

    public static void kisayolAdlandirDiyalogu(
            final Activity aktivite,
            final UygulamaBilgisi app,
            final String kisayolId,
            final HizliEylemlerDiyalogu.IslemDinleyici dinleyici) {
        AyarDiyalogYardimcisi.metinGirdiDiyalogu(aktivite, aktivite.getString(R.string.kisayol_adi_girdi_baslik), app.etiket, null, new AyarDiyalogYardimcisi.MetinGirdiDinleyicisi() {
            @Override
            public void onMetinGirildi(String yeniAd) {
                if (yeniAd != null && yeniAd.length() > 0) {
                    List<KisayolYoneticisi.KisayolBilgisi> list = KisayolYoneticisi.tumKisayollariYukle(aktivite);
                    for (KisayolYoneticisi.KisayolBilgisi kb : list) {
                        if (kb.id.equals(kisayolId)) {
                            kb.ad = yeniAd;
                            break;
                        }
                    }
                    KisayolYoneticisi.kisayollariKaydet(aktivite, list);
                    if (dinleyici != null) dinleyici.listeYenile();
                }
            }
        });
    }
}
