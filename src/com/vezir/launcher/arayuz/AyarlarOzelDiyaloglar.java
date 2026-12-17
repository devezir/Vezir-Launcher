package com.vezir.launcher.arayuz;

import com.vezir.launcher.yardimci.ArkaPlanHavuzu;
import com.vezir.launcher.depo.AyarBankasi;
import com.vezir.launcher.yardimci.BasitMetinDinleyici;
import com.vezir.launcher.yardimci.DilYoneticisi;
import com.vezir.launcher.yardimci.GuvenliNiyetYardimcisi;
import com.vezir.launcher.yardimci.LauncherLog;
import com.vezir.launcher.yardimci.MetinYardimcisi;
import com.vezir.launcher.yardimci.UyumYardimcisi;
import com.vezir.launcher.depo.OtomatikYedeklemeYoneticisi;
import com.vezir.launcher.R;
import com.vezir.launcher.sistem.SimgePaketiYoneticisi;
import com.vezir.launcher.model.UygulamaBilgisi;
import com.vezir.launcher.depo.UygulamaKilidiYoneticisi;
import com.vezir.launcher.sistem.UygulamaYukleyici;
import com.vezir.launcher.depo.YedeklemeYoneticisi;




import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Tam Ekran - Ayarlar Ekranı Özel Diyalogları, Arama/Akordeon ve Hakkında Yardımcıları
 * AyarlarActivity sınıfının sorumluluk yükünü azaltmak için ayrıştırılmıştır.
 */
public final class AyarlarOzelDiyaloglar {

    private AyarlarOzelDiyaloglar() {}

    public static void yedekYukleSecimDiyalogu(final Activity aktivite, final Runnable onGuncelle) {
        if (aktivite == null || aktivite.isFinishing()) return;

        final List<YedeklemeYoneticisi.YedekKaydi> secilebilir = new ArrayList<YedeklemeYoneticisi.YedekKaydi>();

        List<YedeklemeYoneticisi.YedekKaydi> indirilenler = YedeklemeYoneticisi.indirilenlerYedekleriniListele(aktivite);
        if (indirilenler != null) {
            secilebilir.addAll(indirilenler);
        }

        List<OtomatikYedeklemeYoneticisi.OtoYedekBilgisi> otoYedekler =
                OtomatikYedeklemeYoneticisi.otoYedekleriListele(aktivite);
        if (otoYedekler != null) {
            for (OtomatikYedeklemeYoneticisi.OtoYedekBilgisi b : otoYedekler) {
                if (b == null || b.dosya == null) continue;
                String etiket = aktivite.getString(R.string.oto_yedek_oge_bicim, b.sira, b.tarihEtiketi);
                secilebilir.add(new YedeklemeYoneticisi.YedekKaydi(
                        etiket, null, b.dosya, true, b.dosya.lastModified()));
            }
        }

        final int dosyaSecIndeksi = secilebilir.size();
        CharSequence[] secenekler = new CharSequence[secilebilir.size() + 1];
        for (int i = 0; i < secilebilir.size(); i++) {
            YedeklemeYoneticisi.YedekKaydi kayit = secilebilir.get(i);
            secenekler[i] = kayit.otomatik
                    ? ("⏱️ " + kayit.ad)
                    : ("📄 " + kayit.ad);
        }
        secenekler[dosyaSecIndeksi] = aktivite.getString(R.string.ayar_yedek_baska_dosya_sec);

        AyarDiyalogYardimcisi.listeSecimDiyalogu(
                aktivite,
                aktivite.getString(R.string.ayar_yedek_yukle_baslik),
                secenekler,
                new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                    @Override
                    public void onSecildi(int which) {
                        if (which == dosyaSecIndeksi) {
                            sistemDosyaSeciciAc(aktivite);
                            return;
                        }
                        if (which < 0 || which >= secilebilir.size()) return;
                        YedeklemeYoneticisi.YedekKaydi secilen = secilebilir.get(which);
                        boolean ok = YedeklemeYoneticisi.yedekKaydindanYukle(aktivite, secilen);
                        if (ok) {
                            ArayuzYardimcisi.toast(aktivite, aktivite.getString(
                                    secilen.otomatik ? R.string.oto_yedek_yuklendi : R.string.ayar_yedek_yuklendi_kisa));
                            if (onGuncelle != null) onGuncelle.run();
                        } else {
                            ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.yedek_gecersiz));
                        }
                    }
                });
    }

    private static void sistemDosyaSeciciAc(Activity aktivite) {
        try {
            Intent niyet;
            if (android.os.Build.VERSION.SDK_INT >= 19) {
                niyet = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                niyet.addCategory(Intent.CATEGORY_OPENABLE);
            } else {
                niyet = new Intent(Intent.ACTION_GET_CONTENT);
            }
            niyet.setType("*/*");
            aktivite.startActivityForResult(
                    Intent.createChooser(niyet, aktivite.getString(R.string.ayar_yedek_dosya_sec)),
                    com.vezir.launcher.AyarlarActivity.REQUEST_DOSYADAN_YEDEK);
        } catch (Throwable t) {
            ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.ayar_dosya_secici_acilamadi));
        }
    }

    public static void uygulamaDiliButonuBagla(final Activity aktivite, Button dugmeDil) {
        if (aktivite == null || dugmeDil == null) return;
        final String[] dilAdlari = DilYoneticisi.getDilAdlari(aktivite);
        String seciliKod = DilYoneticisi.getSeciliDilKodu(aktivite);
        String seciliAd = DilYoneticisi.getDilAdi(aktivite, seciliKod);
        dugmeDil.setText(aktivite.getString(R.string.ayar_uygulama_dili) + ": " + seciliAd);
        dugmeDil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AyarDiyalogYardimcisi.listeSecimDiyalogu(
                        aktivite,
                        aktivite.getString(R.string.ayar_uygulama_dili),
                        dilAdlari,
                        new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                            @Override
                            public void onSecildi(int which) {
                                DilYoneticisi.setSeciliDilKodu(aktivite, DilYoneticisi.DIL_KODLARI[which]);
                                ArayuzYardimcisi.toast(aktivite, dilAdlari[which]);
                                DilYoneticisi.yenidenOlustur(aktivite);
                            }
                        });
            }
        });
    }

    public static void geriBildirimGonder(Activity aktivite) {
        if (aktivite == null) return;
        String surum = "1.0.0";
        try {
            PackageInfo pi = UyumYardimcisi.paketBilgisiAl(aktivite.getPackageManager(), aktivite.getPackageName());
            if (pi != null && pi.versionName != null) surum = pi.versionName;
        } catch (Exception e) {
            LauncherLog.d("AyarlarOzelDiyaloglar", "Surum alinamadi: " + e.getMessage());
        }
        Intent mail = new Intent(Intent.ACTION_SENDTO);
        mail.setData(Uri.parse("mailto:" + aktivite.getString(R.string.destek_eposta)));
        mail.putExtra(Intent.EXTRA_SUBJECT, aktivite.getString(R.string.uygulama_adi)
                + " v" + surum + " (Android " + android.os.Build.VERSION.RELEASE + ")");
        if (!GuvenliNiyetYardimcisi.baslat(aktivite, Intent.createChooser(mail, aktivite.getString(R.string.ayar_geri_bildirim)))) {
            ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.destek_eposta));
        }
    }

    public static void gizlilikPolitikasiAc(Activity aktivite) {
        if (aktivite == null) return;
        GuvenliNiyetYardimcisi.baslat(aktivite, new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://devezir.github.io/vezir-launcher/privacy.html")));
    }

    public static void akordeonlariVeAramayiAyarla(final Activity aktivite) {
        akordeonlariVeAramayiAyarla(aktivite, null);
    }

    public static boolean[] akordeonlariVeAramayiAyarla(final Activity aktivite, boolean[] baslangicAcikDurumlar) {
        if (aktivite == null) return new boolean[0];
        final int[] kartIds = new int[]{
                R.id.kart_akordeon_1, R.id.kart_akordeon_2, R.id.kart_akordeon_3, R.id.kart_akordeon_4,
                R.id.kart_akordeon_5, R.id.kart_akordeon_6, R.id.kart_akordeon_7, R.id.kart_akordeon_8
        };
        final int[] baslikIds = new int[]{
                R.id.baslik_akordeon_1, R.id.baslik_akordeon_2, R.id.baslik_akordeon_3, R.id.baslik_akordeon_4,
                R.id.baslik_akordeon_5, R.id.baslik_akordeon_6, R.id.baslik_akordeon_7, R.id.baslik_akordeon_8
        };
        final int[] icerikIds = new int[]{
                R.id.icerik_akordeon_1, R.id.icerik_akordeon_2, R.id.icerik_akordeon_3, R.id.icerik_akordeon_4,
                R.id.icerik_akordeon_5, R.id.icerik_akordeon_6, R.id.icerik_akordeon_7, R.id.icerik_akordeon_8
        };
        final int[] okIds = new int[]{
                R.id.ok_akordeon_1, R.id.ok_akordeon_2, R.id.ok_akordeon_3, R.id.ok_akordeon_4,
                R.id.ok_akordeon_5, R.id.ok_akordeon_6, R.id.ok_akordeon_7, R.id.ok_akordeon_8
        };

        final boolean[] acikDurumlar = new boolean[kartIds.length];
        if (baslangicAcikDurumlar != null) {
            int n = Math.min(acikDurumlar.length, baslangicAcikDurumlar.length);
            for (int i = 0; i < n; i++) acikDurumlar[i] = baslangicAcikDurumlar[i];
        }
        for (int i = 0; i < kartIds.length; i++) {
            final int indeks = i;
            View baslik = aktivite.findViewById(baslikIds[i]);
            final View icerik = aktivite.findViewById(icerikIds[i]);
            final TextView ok = (TextView) aktivite.findViewById(okIds[i]);
            if (baslik != null && icerik != null) {
                boolean acik = acikDurumlar[i];
                icerik.setVisibility(acik ? View.VISIBLE : View.GONE);
                if (ok != null) {
                    ok.setText(acik ? "▾" : "▸");
                }
                baslik.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        boolean yeniDurum = icerik.getVisibility() != View.VISIBLE;
                        acikDurumlar[indeks] = yeniDurum;
                        icerik.setVisibility(yeniDurum ? View.VISIBLE : View.GONE);
                        if (ok != null) {
                            ok.setText(yeniDurum ? "▾" : "▸");
                        }
                    }
                });
            }
        }

        EditText girdiAra = (EditText) aktivite.findViewById(R.id.girdi_ayar_ara);
        if (girdiAra != null) {
            girdiAra.addTextChangedListener(new BasitMetinDinleyici() {
                @Override
                protected void onMetinDegisti(String metin) {
                    ayarlariFiltrele(aktivite, metin, kartIds, icerikIds, okIds, acikDurumlar);
                }
            });
        }
        return acikDurumlar;
    }

    private static void ayarlariFiltrele(
            Activity aktivite,
            String hamSorgu,
            int[] kartIds,
            int[] icerikIds,
            int[] okIds,
            boolean[] acikDurumlar) {
        String sorgu = turkceKucult(hamSorgu).trim();
        boolean aramaAktif = sorgu.length() > 0;

        for (int i = 0; i < kartIds.length; i++) {
            View kart = aktivite.findViewById(kartIds[i]);
            ViewGroup icerik = (ViewGroup) aktivite.findViewById(icerikIds[i]);
            TextView ok = (TextView) aktivite.findViewById(okIds[i]);
            if (kart == null || icerik == null) continue;

            if (!aramaAktif) {
                kart.setVisibility(View.VISIBLE);
                for (int c = 0; c < icerik.getChildCount(); c++) {
                    icerik.getChildAt(c).setVisibility(View.VISIBLE);
                }
                icerik.setVisibility(acikDurumlar[i] ? View.VISIBLE : View.GONE);
                if (ok != null) ok.setText(acikDurumlar[i] ? "▾" : "▸");
                continue;
            }

            int eslesenSatir = 0;
            for (int c = 0; c < icerik.getChildCount(); c++) {
                View satir = icerik.getChildAt(c);
                String satirMetni = turkceKucult(gorunumMetniniTopla(satir));
                if (satirMetni.contains(sorgu)) {
                    satir.setVisibility(View.VISIBLE);
                    eslesenSatir++;
                } else {
                    satir.setVisibility(View.GONE);
                }
            }

            if (eslesenSatir > 0) {
                kart.setVisibility(View.VISIBLE);
                icerik.setVisibility(View.VISIBLE);
                if (ok != null) ok.setText("▾");
            } else {
                kart.setVisibility(View.GONE);
            }
        }
    }

    private static String gorunumMetniniTopla(View v) {
        if (v == null) return "";
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            return cs != null ? cs.toString() : "";
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < vg.getChildCount(); i++) {
                String parca = gorunumMetniniTopla(vg.getChildAt(i));
                if (parca.length() > 0) {
                    if (sb.length() > 0) sb.append(' ');
                    sb.append(parca);
                }
            }
            return sb.toString();
        }
        return "";
    }

    private static String turkceKucult(String s) {
        return MetinYardimcisi.turkceNormalize(s);
    }

    public static void uygulamaKilidiYonetimDiyalogu(final Activity aktivite, final Runnable onGuncelle) {
        if (aktivite == null) return;
        if (!UygulamaKilidiYoneticisi.pinAyarliMi(aktivite)) {
            UygulamaKilidiDiyalogu.yeniPinBelirleDiyalogu(aktivite, new Runnable() {
                @Override
                public void run() {
                    if (onGuncelle != null) onGuncelle.run();
                    ArayuzYardimcisi.toastUzun(aktivite, aktivite.getString(R.string.pin_belirlendi_bilgi));
                }
            });
        } else {
            final Set<String> kilitliler = UygulamaKilidiYoneticisi.kilitliPaketleriAl(aktivite);
            CharSequence[] secenekler = new CharSequence[]{
                    aktivite.getString(R.string.pin_degistir_secenek),
                    aktivite.getString(R.string.pin_sifirla_secenek, kilitliler.size())
            };

            AyarDiyalogYardimcisi.listeSecimDiyalogu(
                    aktivite,
                    aktivite.getString(R.string.kilit_yonetim_baslik),
                    secenekler,
                    new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            if (which == 0) {
                                UygulamaKilidiDiyalogu.pinSorgulaVeCalistir(aktivite, new Runnable() {
                                    @Override
                                    public void run() {
                                        UygulamaKilidiDiyalogu.yeniPinBelirleDiyalogu(aktivite, new Runnable() {
                                            @Override
                                            public void run() {
                                                if (onGuncelle != null) onGuncelle.run();
                                            }
                                        });
                                    }
                                });
                            } else if (which == 1) {
                                UygulamaKilidiDiyalogu.pinSorgulaVeCalistir(aktivite, new Runnable() {
                                    @Override
                                    public void run() {
                                        UygulamaKilidiYoneticisi.pinSifirla(aktivite);
                                        if (onGuncelle != null) onGuncelle.run();
                                        ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.kilit_ve_pin_sifirlandi));
                                    }
                                });
                            }
                        }
                    });
        }
    }

    public static void kullanimRaporuAc(final Activity aktivite) {
        if (aktivite == null) return;
        UygulamaYukleyici.tumunuAsenkronYukle(aktivite, new UygulamaYukleyici.YuklemeDinleyicisi() {
            @Override
            public void onYuklendi(List<UygulamaBilgisi> apps) {
                KullanimRaporuDiyalogu.goster(aktivite, apps, null);
            }
        });
    }

    public static void simgePaketiSecimDiyalogu(
            final Activity aktivite,
            final SimgePaketiYoneticisi simgeMotoru,
            final SharedPreferences ayarlar,
            final Runnable onGuncelle) {
        if (aktivite == null || simgeMotoru == null || ayarlar == null) return;
        ArkaPlanHavuzu.calistir(new Runnable() {
            @Override
            public void run() {
                final List<SimgePaketiYoneticisi.SimgePaketiBilgisi> paketler = simgeMotoru.yukluPaketleriBul();
                ArkaPlanHavuzu.anaKanaldaCalistir(new Runnable() {
                    @Override
                    public void run() {
                        if (!UygulamaYukleyici.aktiviteCanliMi(aktivite)) return;
                        List<String> isimler = new ArrayList<String>();
                        isimler.add(aktivite.getString(R.string.varsayilan_simgeler));
                        for (SimgePaketiYoneticisi.SimgePaketiBilgisi p : paketler) {
                            isimler.add(p.baslik);
                        }

                        AyarDiyalogYardimcisi.listeSecimDiyalogu(
                                aktivite,
                                aktivite.getString(R.string.ayar_simge_paketi),
                                isimler.toArray(new CharSequence[0]),
                                new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                                    @Override
                                    public void onSecildi(int which) {
                                        if (which == 0) {
                                            AyarBankasi.editorKaydet(ayarlar.edit().putString(SimgePaketiYoneticisi.ANAHTAR_AKTIF_PAKET, ""));
                                        } else {
                                            AyarBankasi.editorKaydet(ayarlar.edit().putString(
                                                    SimgePaketiYoneticisi.ANAHTAR_AKTIF_PAKET, paketler.get(which - 1).paketAdi));
                                        }
                                        if (onGuncelle != null) onGuncelle.run();
                                        ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.simge_paketi_uygulandi));
                                    }
                                });
                    }
                });
            }
        });
    }

    public static void uygulamaGizlemeDiyalogu(final Activity aktivite, final Runnable onGuncelle) {
        if (aktivite == null) return;
        UygulamaYukleyici.tumunuAsenkronYukle(aktivite, new UygulamaYukleyici.YuklemeDinleyicisi() {
            @Override
            public void onYuklendi(List<UygulamaBilgisi> list) {
                UygulamaGizlemeDiyalogu.goster(aktivite, list, new Runnable() {
                    @Override
                    public void run() {
                        if (onGuncelle != null) onGuncelle.run();
                    }
                });
            }
        });
    }
}
