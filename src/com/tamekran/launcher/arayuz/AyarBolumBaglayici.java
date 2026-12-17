package com.tamekran.launcher.arayuz;


import com.tamekran.launcher.*;
import com.tamekran.launcher.R;
import com.tamekran.launcher.depo.*;
import com.tamekran.launcher.model.*;
import com.tamekran.launcher.sistem.*;
import com.tamekran.launcher.yardimci.*;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import java.util.List;

/**
 * AyarlarActivity üzerindeki bölüm bağlama mantığını SRP ve DRY ilkelerine göre ayrıştıran yardımcı.
 */
public final class AyarBolumBaglayici {

    private AyarBolumBaglayici() {}

    public interface SecimAksiyonu {
        void secildi(int which);
    }

    public static void tumBolumleriBagla(
            final Activity activity,
            final SharedPreferences ayarlar,
            final SimgePaketiYoneticisi simgeMotoru,
            final TextView yaziDurum,
            final Runnable onDurumGuncelle) {
        if (activity == null || ayarlar == null) return;

        tiklamaBagla(activity, R.id.dugme_geri, new Runnable() {
            @Override public void run() { activity.finish(); }
        });
        tiklamaBagla(activity, R.id.dugme_varsayilan_baslatici, new Runnable() {
            @Override public void run() { SistemAraclariYardimcisi.varsayilanBaslaticiAyarla(activity); }
        });

        gorunumVeIzgaraBolumunuBagla(activity, ayarlar, onDurumGuncelle);
        simgeVeCekmeceBolumunuBagla(activity, ayarlar, simgeMotoru, onDurumGuncelle);
        hareketVeKilitlemeBolumunuBagla(activity, ayarlar, onDurumGuncelle);
        guvenlikVeYedeklemeBolumunuBagla(activity, onDurumGuncelle);
        sistemVeHakkindaBolumunuBagla(activity, yaziDurum);
    }

    private static void gorunumVeIzgaraBolumunuBagla(
            final Activity activity,
            final SharedPreferences ayarlar,
            final Runnable onDurumGuncelle) {
        tiklamaBagla(activity, R.id.dugme_masaustu_modu, new Runnable() {
            @Override
            public void run() {
                final String[] secenekler = new String[]{
                        activity.getString(R.string.ayar_duzen_klasik_secenek),
                        activity.getString(R.string.ayar_duzen_tek_katman_secenek)
                };
                int aktif = MasaustuYoneticisi.getMasaustuModu(activity);
                AyarDiyalogYardimcisi.tekliSecimDiyalogu(
                        activity,
                        activity.getString(R.string.ayar_ana_ekran_duzeni_baslik),
                        secenekler,
                        aktif,
                        new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                            @Override
                            public void onSecildi(int which) {
                                if (which != MasaustuYoneticisi.getMasaustuModu(activity)) {
                                    MasaustuYoneticisi.setMasaustuModu(activity, which);
                                    AyarBankasi.degisiklikDamgasiGuncelle(activity);
                                    onDurumGuncelle.run();
                                    ArayuzYardimcisi.toastUzun(activity, activity.getString(
                                            which == MasaustuYoneticisi.MOD_TEK_KATMAN_SERP
                                                    ? R.string.ayar_duzen_tek_katman_bildirim
                                                    : R.string.ayar_duzen_klasik_bildirim));
                                }
                            }
                        });
            }
        });

        tiklamaBagla(activity, R.id.dugme_sayfa_sayisi, new Runnable() {
            @Override
            public void run() {
                final int[] degerler = new int[]{1, 2, 3, 4, 5, 7};
                final String[] secenekler = new String[degerler.length];
                for (int i = 0; i < degerler.length; i++) {
                    secenekler[i] = activity.getString(R.string.ayar_sayfa_sayisi_oge, degerler[i]);
                }
                AyarDiyalogYardimcisi.listeSecimDiyalogu(
                        activity,
                        activity.getString(R.string.ayar_sayfa_sayisi_baslik),
                        secenekler,
                        new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                            @Override
                            public void onSecildi(int which) {
                                MasaustuYoneticisi.setSayfaSayisi(activity, degerler[which]);
                                onDurumGuncelle.run();
                                ArayuzYardimcisi.toast(activity, activity.getString(R.string.ayar_sayfa_sayisi_guncellendi, degerler[which]));
                            }
                        });
            }
        });

        toggleBagla(activity, ayarlar, R.id.dugme_sonsuz_kaydirma, MasaustuYoneticisi.PREF_SONSUZ_KAYDIRMA, false, onDurumGuncelle);
        secimBagla(activity, R.id.dugme_arama_motoru, activity.getString(R.string.ayar_arama_saglayici_baslik), AramaMotoruYoneticisi.getMotorIsimleri(activity), new SecimAksiyonu() {
            @Override public void secildi(int which) { AramaMotoruYoneticisi.setAktifMotor(activity, which); }
        }, onDurumGuncelle);
        toggleBagla(activity, ayarlar, R.id.dugme_masaustu_kilit, YedeklemeYoneticisi.PREF_MASAUSTU_KILITLI, false, onDurumGuncelle);
        toggleBagla(activity, ayarlar, R.id.dugme_dock_gorunurluk, YedeklemeYoneticisi.PREF_DOCK_GORUNUR, true, onDurumGuncelle);

        tiklamaBagla(activity, R.id.dugme_dock_sayisi, new Runnable() {
            @Override
            public void run() {
                final String[] secenekler = new String[]{
                        activity.getString(R.string.ayar_dock_studyosu_kisa_secenek),
                        activity.getString(R.string.ayar_dock_simge_oge, 3),
                        activity.getString(R.string.ayar_dock_simge_varsayilan_oge),
                        activity.getString(R.string.ayar_dock_simge_oge, 5),
                        activity.getString(R.string.ayar_dock_simge_oge, 6),
                        activity.getString(R.string.ayar_dock_simge_oge, 7)
                };
                AyarDiyalogYardimcisi.listeSecimDiyalogu(activity, activity.getString(R.string.ayar_dock_sayisi_baslik), secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                    @Override
                    public void onSecildi(int which) {
                        if (which == 0) {
                            canliKalibratorAc(activity, AnaEkranActivity.EXTRA_AC_DOCK_KALIBRATORU, -1);
                        } else {
                            int[] degerler = new int[]{0, 3, 4, 5, 6, 7};
                            AyarBankasi.editorKaydet(ayarlar.edit().putInt(YedeklemeYoneticisi.PREF_DOCK_SIMGE_SAYISI, degerler[which]));
                            onDurumGuncelle.run();
                        }
                    }
                });
            }
        });

        tiklamaBagla(activity, R.id.dugme_dock_yuksekligi, new Runnable() {
            @Override
            public void run() {
                final String[] secenekler = new String[]{
                        activity.getString(R.string.ayar_dock_studyosu_detay_secenek),
                        activity.getString(R.string.ayar_dock_yuk_56),
                        activity.getString(R.string.ayar_dock_yuk_64),
                        activity.getString(R.string.ayar_dock_yuk_72),
                        activity.getString(R.string.ayar_dock_yuk_80),
                        activity.getString(R.string.ayar_dock_yuk_88)
                };
                AyarDiyalogYardimcisi.listeSecimDiyalogu(activity, activity.getString(R.string.ayar_dock_ayarlari_baslik), secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                    @Override
                    public void onSecildi(int which) {
                        if (which == 0) {
                            canliKalibratorAc(activity, AnaEkranActivity.EXTRA_AC_DOCK_KALIBRATORU, -1);
                        } else {
                            int[] degerler = new int[]{0, 56, 64, 72, 80, 88};
                            AyarBankasi.setDockYuksekligi(activity, degerler[which]);
                            onDurumGuncelle.run();
                        }
                    }
                });
            }
        });

        secimBagla(activity, R.id.dugme_gecis_efekti, activity.getString(R.string.ayar_gecis_efekti_baslik), SayfaliMasaustuGorunumu.getEfektIsimleri(activity), new SecimAksiyonu() {
            @Override public void secildi(int which) { AyarBankasi.editorKaydet(ayarlar.edit().putInt(YedeklemeYoneticisi.PREF_GECIS_EFEKTI, which)); }
        }, onDurumGuncelle);
        secimBagla(activity, R.id.dugme_klasor_sekli, activity.getString(R.string.ayar_klasor_sekli_baslik), KlasorSimgeUretici.getSekilIsimleri(activity), new SecimAksiyonu() {
            @Override public void secildi(int which) { KlasorSimgeUretici.setKlasorSekli(activity, which); }
        }, onDurumGuncelle);

        tiklamaBagla(activity, R.id.dugme_masaustu_dolgu, new Runnable() {
            @Override
            public void run() {
                final String[] secenekler = new String[]{
                        activity.getString(R.string.ayar_guvenli_canli_secenek),
                        activity.getString(R.string.ayar_dolgu_kucuk),
                        activity.getString(R.string.ayar_dolgu_standart),
                        activity.getString(R.string.ayar_dolgu_genis),
                        activity.getString(R.string.ayar_dolgu_sifirla)
                };
                AyarDiyalogYardimcisi.listeSecimDiyalogu(activity, activity.getString(R.string.ayar_guvenli_alan_baslik), secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                    @Override
                    public void onSecildi(int which) {
                        if (which == 0) {
                            canliKalibratorAc(activity, AnaEkranActivity.EXTRA_AC_GUVENLI_ALAN, -1);
                        } else {
                            int[] degerler = new int[]{0, 6, 14, 22, 0};
                            int val = degerler[which];
                            GuvenliAlanYoneticisi.kaydet(activity, val, val, val, val);
                            onDurumGuncelle.run();
                            ArayuzYardimcisi.toast(activity, activity.getString(R.string.ayar_kenar_bosluk_guncellendi, val));
                        }
                    }
                });
            }
        });

        secimBagla(activity, R.id.dugme_dock_stili, activity.getString(R.string.ayar_dock_stili_sec_baslik), DockArkaPlanYoneticisi.getStilIsimleri(activity), new SecimAksiyonu() {
            @Override public void secildi(int which) { DockArkaPlanYoneticisi.setStil(activity, which); }
        }, onDurumGuncelle);

        toggleBagla(activity, ayarlar, R.id.dugme_otomatik_masaustune_ekle, PaketDegisimAlicisi.PREF_OTOMATIK_MASAUSTUNE_EKLE, true, onDurumGuncelle);
        toggleBagla(activity, ayarlar, R.id.dugme_duvar_kagidi_kaydirma, YedeklemeYoneticisi.PREF_DUVAR_KAGIDI_KAYDIRMA, true, onDurumGuncelle);
        toggleBagla(activity, ayarlar, R.id.dugme_klasor_kapak_modu, KlasorKapakYoneticisi.PREF_KLASOR_KAPAK_MODU_GENEL, false, onDurumGuncelle);

        tiklamaBagla(activity, R.id.dugme_masaustu_izgara_canli, new Runnable() {
            @Override public void run() { canliKalibratorAc(activity, AnaEkranActivity.EXTRA_AC_IZGARA_KALIBRATORU, IzgaraKalibratoru.MOD_MASAUSTU); }
        });
        tiklamaBagla(activity, R.id.dugme_cekmece_izgara_canli, new Runnable() {
            @Override public void run() { canliKalibratorAc(activity, AnaEkranActivity.EXTRA_AC_IZGARA_KALIBRATORU, IzgaraKalibratoru.MOD_CEKMECE); }
        });
        tiklamaBagla(activity, R.id.dugme_guvenli_alan, new Runnable() {
            @Override public void run() { canliKalibratorAc(activity, AnaEkranActivity.EXTRA_AC_GUVENLI_ALAN, -1); }
        });
    }

    private static void simgeVeCekmeceBolumunuBagla(
            final Activity activity,
            final SharedPreferences ayarlar,
            final SimgePaketiYoneticisi simgeMotoru,
            final Runnable onDurumGuncelle) {
        tiklamaBagla(activity, R.id.dugme_bildirim_rozetleri, new Runnable() {
            @Override
            public void run() {
                final String[] secenekler = new String[]{
                        activity.getString(R.string.durum_kapali),
                        activity.getString(R.string.ayar_rozet_sayi_secenek),
                        activity.getString(R.string.ayar_rozet_nokta_secenek)
                };
                final int[] degerler = new int[]{
                        BildirimYoneticisi.ROZET_KAPALI,
                        BildirimYoneticisi.ROZET_SAYI,
                        BildirimYoneticisi.ROZET_NOKTA
                };
                AyarDiyalogYardimcisi.listeSecimDiyalogu(activity, activity.getString(R.string.ayar_bildirim_rozet_tur_baslik), secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                    @Override
                    public void onSecildi(int which) {
                        int secilen = degerler[which];
                        BildirimYoneticisi.setRozetTuru(activity, secilen);
                        onDurumGuncelle.run();

                        if (secilen != BildirimYoneticisi.ROZET_KAPALI && !BildirimYoneticisi.izinVerildiMi(activity)) {
                            AyarDiyalogYardimcisi.onayDiyalogu(activity,
                                    activity.getString(R.string.ayar_bildirim_izni_gerekli),
                                    activity.getString(R.string.ayar_bildirim_izni_aciklama),
                                    activity.getString(R.string.izin_ver), new Runnable() {
                                        @Override public void run() { BildirimYoneticisi.izinEkraniAc(activity); }
                                    });
                        }
                    }
                });
            }
        });

        tiklamaBagla(activity, R.id.dugme_simge_boyutu, new Runnable() {
            @Override
            public void run() {
                final String[] secenekler = new String[]{
                        activity.getString(R.string.ayar_simge_boyutu_canli),
                        activity.getString(R.string.ayar_simge_kucuk),
                        activity.getString(R.string.ayar_simge_standart),
                        activity.getString(R.string.ayar_simge_buyuk),
                        activity.getString(R.string.ayar_simge_ekstra_buyuk)
                };
                AyarDiyalogYardimcisi.listeSecimDiyalogu(activity, activity.getString(R.string.ayar_simge_boyutu_baslik), secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                    @Override
                    public void onSecildi(int which) {
                        if (which == 0) {
                            canliKalibratorAc(activity, AnaEkranActivity.EXTRA_AC_IZGARA_KALIBRATORU, IzgaraKalibratoru.MOD_MASAUSTU);
                        } else {
                            int[] degerler = new int[]{0, 80, 100, 115, 130};
                            AyarBankasi.setSimgeBoyutu(activity, degerler[which]);
                            AyarBankasi.setMasaustuSimgeBoyutu(activity, degerler[which]);
                            AyarBankasi.setCekmeceSimgeBoyutu(activity, degerler[which]);
                            AyarBankasi.degisiklikDamgasiGuncelle(activity);
                            onDurumGuncelle.run();
                            ArayuzYardimcisi.toast(activity, activity.getString(R.string.ayar_simge_boyutu_bildirim, degerler[which]));
                        }
                    }
                });
            }
        });

        tiklamaBagla(activity, R.id.dugme_tema_rengi, new Runnable() {
            @Override
            public void run() {
                final String[] renkIsimleri = TemaYoneticisi.getRenkIsimleri(activity);
                AyarDiyalogYardimcisi.listeSecimDiyalogu(activity, activity.getString(R.string.ayar_arayuz_vurgu_rengi), renkIsimleri, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                    @Override
                    public void onSecildi(int which) {
                        TemaYoneticisi.setVurguRengi(activity, TemaYoneticisi.RENK_DEGERLERI[which]);
                        onDurumGuncelle.run();
                        ArayuzYardimcisi.toast(activity, activity.getString(R.string.ayar_tema_rengi_uygulandi, renkIsimleri[which]));
                    }
                });
            }
        });

        tiklamaBagla(activity, R.id.dugme_simge_paketi, new Runnable() {
            @Override
            public void run() {
                AyarlarOzelDiyaloglar.simgePaketiSecimDiyalogu(activity, simgeMotoru, ayarlar, onDurumGuncelle);
            }
        });
        tiklamaBagla(activity, R.id.dugme_uygulamalari_gizle, new Runnable() {
            @Override
            public void run() {
                AyarlarOzelDiyaloglar.uygulamaGizlemeDiyalogu(activity, onDurumGuncelle);
            }
        });

        toggleBagla(activity, ayarlar, R.id.dugme_simge_etiketleri_degistir, YedeklemeYoneticisi.PREF_ETIKETLERI_GOSTER, true, onDurumGuncelle);
        toggleBagla(activity, ayarlar, R.id.dugme_tam_ekran_modu, AyarBankasi.PREF_TAM_EKRAN_MODU, false, onDurumGuncelle);
        toggleBagla(activity, ayarlar, R.id.dugme_sik_kullanilanlar_modu, AyarBankasi.PREF_SIK_KULLANILANLAR_MODU, true, onDurumGuncelle);
        toggleBagla(activity, ayarlar, R.id.dugme_cekmece_sekmeleri_goster, AyarBankasi.PREF_CEKMECE_SEKMELERI_GOSTER, true, onDurumGuncelle);

        secimBagla(activity, R.id.dugme_cekmece_siralamasi, activity.getString(R.string.ayar_menu_siralamasi_baslik), CekmeceSiralamasi.getSiralamaIsimleri(activity), new SecimAksiyonu() {
            @Override public void secildi(int which) { CekmeceSiralamasi.setSiralamaTuru(activity, which); }
        }, onDurumGuncelle);

        tiklamaBagla(activity, R.id.dugme_cekmece_saydamlik, new Runnable() {
            @Override
            public void run() {
                final String[] secenekler = new String[]{
                        activity.getString(R.string.ayar_menu_seffaflik_canli),
                        activity.getString(R.string.ayar_seffaflik_100),
                        activity.getString(R.string.ayar_seffaflik_85),
                        activity.getString(R.string.ayar_seffaflik_65),
                        activity.getString(R.string.ayar_seffaflik_40),
                        activity.getString(R.string.ayar_seffaflik_10)
                };
                AyarDiyalogYardimcisi.listeSecimDiyalogu(activity, activity.getString(R.string.ayar_menu_seffaflik_baslik), secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                    @Override
                    public void onSecildi(int which) {
                        if (which == 0) {
                            canliKalibratorAc(activity, AnaEkranActivity.EXTRA_AC_IZGARA_KALIBRATORU, IzgaraKalibratoru.MOD_CEKMECE);
                        } else {
                            int[] degerler = new int[]{0, 100, 85, 65, 40, 10};
                            AyarBankasi.putInt(activity, AyarBankasi.PREF_CEKMECE_SAYDAMLIK, degerler[which]);
                            AyarBankasi.degisiklikDamgasiGuncelle(activity);
                            onDurumGuncelle.run();
                            ArayuzYardimcisi.toast(activity, activity.getString(R.string.ayar_menu_seffaflik_bildirim));
                        }
                    }
                });
            }
        });

        secimBagla(activity, R.id.dugme_yazi_stili, activity.getString(R.string.ayar_yazi_stili_baslik), YaziStiliYoneticisi.getStilIsimleri(activity), new SecimAksiyonu() {
            @Override public void secildi(int which) { YaziStiliYoneticisi.setYaziStili(activity, which); }
        }, onDurumGuncelle);

        tiklamaBagla(activity, R.id.dugme_simge_yazi_boyutu, new Runnable() {
            @Override
            public void run() {
                final String[] boyutIsimleri = YaziStiliYoneticisi.getBoyutIsimleri(activity);
                AyarDiyalogYardimcisi.listeSecimDiyalogu(activity, activity.getString(R.string.ayar_yazi_boyutu_baslik), boyutIsimleri, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                    @Override
                    public void onSecildi(int which) {
                        YaziStiliYoneticisi.setYaziBoyutu(activity, YaziStiliYoneticisi.BOYUT_DEGERLERI[which]);
                        onDurumGuncelle.run();
                        ArayuzYardimcisi.toast(activity, activity.getString(R.string.ayar_yazi_boyutu_bildirim, boyutIsimleri[which]));
                    }
                });
            }
        });

        toggleBagla(activity, ayarlar, R.id.dugme_metin_golgesi, YaziStiliYoneticisi.PREF_METIN_GOLGESI, true, onDurumGuncelle);
        toggleBagla(activity, ayarlar, R.id.dugme_simge_normalizasyonu, SimgeNormalizasyonYoneticisi.PREF_SIMGE_NORMALIZASYONU, false, onDurumGuncelle);
        secimBagla(activity, R.id.dugme_simge_sekli, activity.getString(R.string.ayar_simge_sekli_baslik), SimgeNormalizasyonYoneticisi.getSekilIsimleri(activity), new SecimAksiyonu() {
            @Override public void secildi(int which) { SimgeNormalizasyonYoneticisi.setSimgeSekli(activity, which); }
        }, onDurumGuncelle);

        tiklamaBagla(activity, R.id.dugme_sekmeleri_yonet, new Runnable() {
            @Override
            public void run() {
                UygulamaYukleyici.tumunuAsenkronYukle(activity, new UygulamaYukleyici.YuklemeDinleyicisi() {
                    @Override
                    public void onYuklendi(List<UygulamaBilgisi> apps) {
                        SekmeYonetimDiyalogu.goster(activity, apps, new SekmeYonetimDiyalogu.SekmeGuncellemeDinleyicisi() {
                            @Override public void onSekmelerGuncellendi() { onDurumGuncelle.run(); }
                        });
                    }
                });
            }
        });
    }

    private static void hareketVeKilitlemeBolumunuBagla(
            final Activity activity,
            final SharedPreferences ayarlar,
            final Runnable onDurumGuncelle) {
        Button dugmePilKisitlamasi = (Button) activity.findViewById(R.id.dugme_pil_kisitlamasi);
        if (dugmePilKisitlamasi != null) {
            if (Build.VERSION.SDK_INT < 23) {
                dugmePilKisitlamasi.setVisibility(View.GONE);
            } else {
                tiklamaBagla(activity, R.id.dugme_pil_kisitlamasi, new Runnable() {
                    @Override public void run() { SistemAraclariYardimcisi.pilKisitlamaRehberiGoster(activity); }
                });
            }
        }

        tiklamaBagla(activity, R.id.dugme_kilit_yetkisi, new Runnable() {
            @Override
            public void run() {
                if (EkranKilitleyici.kilitYetkisiVarMi(activity)) {
                    EkranKilitleyici.kilitle(activity);
                } else {
                    EkranKilitleyici.izinDiyaloguGoster(activity);
                }
            }
        });

        hareketButonuAyarla(activity, R.id.dugme_hareket_asagi, HareketYoneticisi.PREF_HAREKET_ASAGI, HareketYoneticisi.EYLEM_BILDIRIMLER);
        hareketButonuAyarla(activity, R.id.dugme_hareket_yukari, HareketYoneticisi.PREF_HAREKET_YUKARI, HareketYoneticisi.EYLEM_CEKMECE);
        hareketButonuAyarla(activity, R.id.dugme_hareket_cift_tik, HareketYoneticisi.PREF_HAREKET_CIFT_TIK, HareketYoneticisi.EYLEM_KILITLE);
        hareketButonuAyarla(activity, R.id.dugme_hareket_iki_asagi, HareketYoneticisi.PREF_HAREKET_IKI_ASAGI, HareketYoneticisi.EYLEM_HIZLI_AYARLAR);
        hareketButonuAyarla(activity, R.id.dugme_hareket_iki_yukari, HareketYoneticisi.PREF_HAREKET_IKI_YUKARI, HareketYoneticisi.EYLEM_AYARLAR);
        hareketButonuAyarla(activity, R.id.dugme_hareket_ana_ekran, HareketYoneticisi.PREF_HAREKET_ANA_EKRAN, HareketYoneticisi.EYLEM_YOK);
        hareketButonuAyarla(activity, R.id.dugme_hareket_geri_tusu, HareketYoneticisi.PREF_HAREKET_GERI_TUSU, HareketYoneticisi.EYLEM_YOK);

        tiklamaBagla(activity, R.id.dugme_uzun_basma_masaustu, new Runnable() {
            @Override public void run() { HizliEylemlerDiyalogu.uzunBasmaOzellestirDiyalogu(activity, true); }
        });
        tiklamaBagla(activity, R.id.dugme_uzun_basma_cekmece, new Runnable() {
            @Override public void run() { HizliEylemlerDiyalogu.uzunBasmaOzellestirDiyalogu(activity, false); }
        });
        tiklamaBagla(activity, R.id.dugme_ag_widget_ayarlari, new Runnable() {
            @Override public void run() { activity.startActivity(new Intent(activity, AgModuWidgetAyarActivity.class)); }
        });

        tiklamaBagla(activity, R.id.dugme_varsayilan_sayfa, new Runnable() {
            @Override
            public void run() {
                int toplam = Math.max(1, MasaustuYoneticisi.getSayfaSayisi(activity));
                String[] secenekler = new String[toplam];
                for (int i = 0; i < toplam; i++) {
                    secenekler[i] = activity.getString(R.string.ayar_sayfa_sira_oge, i + 1);
                }
                int aktif = Math.max(0, Math.min(toplam - 1, MasaustuYoneticisi.getVarsayilanSayfa(activity)));
                AyarDiyalogYardimcisi.tekliSecimDiyalogu(activity, activity.getString(R.string.ayar_varsayilan_sayfa_baslik), secenekler, aktif, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                    @Override
                    public void onSecildi(int which) {
                        MasaustuYoneticisi.setVarsayilanSayfa(activity, which);
                        onDurumGuncelle.run();
                        ArayuzYardimcisi.toast(activity, activity.getString(R.string.ayar_varsayilan_sayfa_bildirim, which + 1));
                    }
                });
            }
        });

        secimBagla(activity, R.id.dugme_hareket_sallama, activity.getString(R.string.ayar_sallama_hareketi_baslik), SallamaAlgilayici.getSallamaEylemMetinleri(activity), new SecimAksiyonu() {
            @Override public void secildi(int which) { AyarBankasi.editorKaydet(ayarlar.edit().putInt(SallamaAlgilayici.PREF_SALLAMA_EYLEMI, which)); }
        }, onDurumGuncelle);
    }

    private static void guvenlikVeYedeklemeBolumunuBagla(
            final Activity activity,
            final Runnable onDurumGuncelle) {
        tiklamaBagla(activity, R.id.dugme_uygulama_kilidi, new Runnable() {
            @Override public void run() { AyarlarOzelDiyaloglar.uygulamaKilidiYonetimDiyalogu(activity, onDurumGuncelle); }
        });
        tiklamaBagla(activity, R.id.dugme_kullanim_raporu, new Runnable() {
            @Override public void run() { AyarlarOzelDiyaloglar.kullanimRaporuAc(activity); }
        });
        tiklamaBagla(activity, R.id.dugme_yedek_al, new Runnable() {
            @Override
            public void run() {
                boolean basarili = YedeklemeYoneticisi.yedekAl(activity);
                ArayuzYardimcisi.toast(activity, activity.getString(basarili ? R.string.yedek_alindi : R.string.ayar_yedek_hata));
            }
        });
        tiklamaBagla(activity, R.id.dugme_yedek_yukle, new Runnable() {
            @Override
            public void run() {
                boolean basarili = YedeklemeYoneticisi.yedeğiYukle(activity);
                ArayuzYardimcisi.toast(activity, activity.getString(basarili ? R.string.yedek_yuklendi : R.string.yedek_bulunamadi));
                if (basarili) onDurumGuncelle.run();
            }
        });
        tiklamaBagla(activity, R.id.dugme_yedek_paylas, new Runnable() {
            @Override public void run() { YedeklemeYoneticisi.yedegiPaylas(activity); }
        });
        tiklamaBagla(activity, R.id.dugme_yedek_dosyadan_sec, new Runnable() {
            @Override
            public void run() {
                try {
                    Intent niyet = new Intent(Intent.ACTION_GET_CONTENT);
                    niyet.setType("*/*");
                    activity.startActivityForResult(
                            Intent.createChooser(niyet, activity.getString(R.string.ayar_yedek_dosya_sec)),
                            AyarlarActivity.REQUEST_DOSYADAN_YEDEK);
                } catch (Throwable t) {
                    ArayuzYardimcisi.toast(activity, activity.getString(R.string.ayar_dosya_secici_acilamadi));
                }
            }
        });
        tiklamaBagla(activity, R.id.dugme_yedek_indirilenler_kaydet, new Runnable() {
            @Override
            public void run() {
                if (YedeklemeYoneticisi.indirilenlereDisaAktar(activity)) {
                    ArayuzYardimcisi.toastUzun(activity, activity.getString(R.string.ayar_yedek_indirilenler_kaydedildi));
                } else {
                    ArayuzYardimcisi.toast(activity, activity.getString(R.string.ayar_yedek_indirilenler_hata));
                }
            }
        });
        tiklamaBagla(activity, R.id.dugme_yedek_indirilenler_yukle, new Runnable() {
            @Override
            public void run() {
                boolean ok = YedeklemeYoneticisi.indirilenlerdenYukle(activity);
                ArayuzYardimcisi.toast(activity, activity.getString(ok ? R.string.ayar_yedek_indirilenler_yuklendi : R.string.ayar_yedek_indirilenler_yok));
                if (ok) onDurumGuncelle.run();
            }
        });
        tiklamaBagla(activity, R.id.dugme_oto_yedek_yukle, new Runnable() {
            @Override public void run() { AyarlarOzelDiyaloglar.otoYedekYukleDiyalogu(activity, onDurumGuncelle); }
        });
    }

    private static void sistemVeHakkindaBolumunuBagla(
            final Activity activity,
            final TextView yaziDurum) {
        tiklamaBagla(activity, R.id.dugme_sistem_uygulama_bilgisi, new Runnable() {
            @Override public void run() { SistemAraclariYardimcisi.kisitliAyarlarIcinUygulamaBilgisiAc(activity); }
        });
        tiklamaBagla(activity, R.id.dugme_kendini_apk_paylas, new Runnable() {
            @Override public void run() { ApkPaylasimYardimcisi.kendiniApkOlarakPaylasSecimli(activity); }
        });

        Button dugmeGuncelle = (Button) activity.findViewById(R.id.dugme_guncelleme_denetle);
        if (OzellikBayraklari.PLAY_STORE_MODU) {
            if (dugmeGuncelle != null) dugmeGuncelle.setVisibility(View.GONE);
            if (yaziDurum != null) yaziDurum.setVisibility(View.GONE);
        } else {
            tiklamaBagla(activity, R.id.dugme_guncelleme_denetle, new Runnable() {
                @Override
                public void run() {
                    if (yaziDurum != null) {
                        yaziDurum.setVisibility(View.VISIBLE);
                        yaziDurum.setText(R.string.guncelleme_denetleniyor);
                    }
                    GuncellemeYoneticisi.guncellemeleriDenetle(activity, new GuncellemeYoneticisi.DurumDinleyici() {
                        @Override
                        public void durumGuncelle(final String mesaj) {
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (yaziDurum != null) {
                                        yaziDurum.setVisibility(View.VISIBLE);
                                        yaziDurum.setText(mesaj);
                                    }
                                }
                            });
                        }
                    });
                }
            });
        }

        TextView yaziSurum = (TextView) activity.findViewById(R.id.yazi_surum_bilgisi);
        if (yaziSurum != null) {
            try {
                PackageInfo pInfo = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
                yaziSurum.setText(activity.getString(R.string.ayar_surum_bicimi, pInfo.versionName));
            } catch (Throwable t) {
                LauncherLog.d("AyarBolumBaglayici", "Surum bilgisi alinamadi: " + t.getMessage());
            }
        }

        Button dugmeDil = (Button) activity.findViewById(R.id.dugme_uygulama_dili);
        AyarlarOzelDiyaloglar.uygulamaDiliButonuBagla(activity, dugmeDil);

        tiklamaBagla(activity, R.id.dugme_geri_bildirim, new Runnable() {
            @Override public void run() { AyarlarOzelDiyaloglar.geriBildirimGonder(activity); }
        });
        tiklamaBagla(activity, R.id.dugme_play_degerlendir, new Runnable() {
            @Override public void run() { ArayuzYardimcisi.playStoreAc(activity, activity.getPackageName()); }
        });
        tiklamaBagla(activity, R.id.dugme_gizlilik_politikasi, new Runnable() {
            @Override public void run() { AyarlarOzelDiyaloglar.gizlilikPolitikasiAc(activity); }
        });
    }

    private static void hareketButonuAyarla(
            final Activity activity,
            int butonId,
            final String anahtar,
            final int varsayilan) {
        final Button buton = (Button) activity.findViewById(butonId);
        if (buton == null) return;
        final String[] eylemMetinleri = HareketYoneticisi.getEylemMetinleri(activity);
        int mevcutEylem = HareketYoneticisi.eylemiAl(activity, anahtar, varsayilan);
        if (mevcutEylem < 0 || mevcutEylem >= eylemMetinleri.length) mevcutEylem = 0;
        buton.setText(eylemMetinleri[mevcutEylem]);

        buton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AyarDiyalogYardimcisi.listeSecimDiyalogu(
                        activity,
                        activity.getString(R.string.ayar_hareket_eylemi_sec_baslik),
                        eylemMetinleri,
                        new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                            @Override
                            public void onSecildi(int which) {
                                HareketYoneticisi.eylemiKaydet(activity, anahtar, which);
                                buton.setText(eylemMetinleri[which]);
                                ArayuzYardimcisi.toast(activity, activity.getString(R.string.ayar_hareket_eylemi_guncellendi));
                            }
                        });
            }
        });
    }

    private static void canliKalibratorAc(Activity activity, String extraKey, int izgaraModu) {
        Intent intent = new Intent(activity, AnaEkranActivity.class);
        intent.putExtra(extraKey, true);
        if (izgaraModu >= 0) {
            intent.putExtra(AnaEkranActivity.EXTRA_IZGARA_MODU, izgaraModu);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        activity.startActivity(intent);
        activity.finish();
    }

    private static void tiklamaBagla(Activity activity, int viewId, final Runnable aksiyon) {
        View v = activity.findViewById(viewId);
        if (v != null && aksiyon != null) {
            v.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) { aksiyon.run(); }
            });
        }
    }

    private static void toggleBagla(
            final Activity activity,
            final SharedPreferences ayarlar,
            int id,
            final String prefKey,
            final boolean varsayilan,
            final Runnable onDurumGuncelle) {
        tiklamaBagla(activity, id, new Runnable() {
            @Override
            public void run() {
                boolean mevcut = ayarlar.getBoolean(prefKey, varsayilan);
                AyarBankasi.editorKaydet(ayarlar.edit().putBoolean(prefKey, !mevcut));
                onDurumGuncelle.run();
            }
        });
    }

    private static void secimBagla(
            final Activity activity,
            int id,
            final String baslik,
            final String[] secenekler,
            final SecimAksiyonu aksiyon,
            final Runnable onDurumGuncelle) {
        tiklamaBagla(activity, id, new Runnable() {
            @Override
            public void run() {
                AyarDiyalogYardimcisi.listeSecimDiyalogu(activity, baslik, secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                    @Override
                    public void onSecildi(int which) {
                        aksiyon.secildi(which);
                        onDurumGuncelle.run();
                        ArayuzYardimcisi.toast(activity, baslik + ": " + secenekler[which]);
                    }
                });
            }
        });
    }
}
