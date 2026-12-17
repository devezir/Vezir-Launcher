package com.tamekran.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Tam Ekran - Başlatıcı Ayarları (Nova Seviyesi Özelleştirme)
 * Saf Java, %100 Türkçe, sıfır kütüphane bağımlılığı.
 */
public class AyarlarActivity extends Activity {

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(DilYoneticisi.uygula(newBase));
    }

    public static final String AYARLAR_PREF = AyarBankasi.AYARLAR_PREF;
    public static final String ANAHTAR_IZGARA_SUTUN = AyarBankasi.ANAHTAR_IZGARA_SUTUN;
    public static final String ANAHTAR_IZGARA_SATIR = AyarBankasi.ANAHTAR_IZGARA_SATIR;
    public static final String ANAHTAR_CEKMECE_SUTUN = AyarBankasi.ANAHTAR_CEKMECE_SUTUN;
    public static final String ANAHTAR_CEKMECE_SATIR = AyarBankasi.ANAHTAR_CEKMECE_SATIR;
    public static final String PREF_TAM_EKRAN_MODU = AyarBankasi.PREF_TAM_EKRAN_MODU;
    public static final String PREF_SIK_KULLANILANLAR_MODU = AyarBankasi.PREF_SIK_KULLANILANLAR_MODU;

    private SharedPreferences ayarlar;
    private TextView yaziDurum;
    private TextView yaziAktifPaket;
    private TextView yaziGizliSayisi;

    private Button dugmeMasaustuModu;
    private Button dugmeVarsayilanBaslatici;
    private static final int REQUEST_DOSYADAN_YEDEK = 4001;

    private SimgePaketiYoneticisi simgeMotoru;

    private interface SecimAksiyonu {
        void secildi(int which);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ayarlar);

        ayarlar = AyarBankasi.getAyarlar(this);
        simgeMotoru = new SimgePaketiYoneticisi(this);

        bilesenleriAyarla();
    }

    @Override
    protected void onResume() {
        super.onResume();
        durumlariGuncelle();
    }

    private void bilesenleriAyarla() {
        akordeonlariVeAramayiAyarla();

        Button dugmeGeri = (Button) findViewById(R.id.dugme_geri);
        if (dugmeGeri != null) {
            dugmeGeri.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        // --- HIZLI İŞLEM: Varsayılan Başlatıcı ---
        dugmeVarsayilanBaslatici = (Button) findViewById(R.id.dugme_varsayilan_baslatici);
        if (dugmeVarsayilanBaslatici != null) {
            dugmeVarsayilanBaslatici.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    SistemAraclariYardimcisi.varsayilanBaslaticiAyarla(AyarlarActivity.this);
                }
            });
        }

        // --- KATEGORİ 1: Masaüstü ---
        dugmeMasaustuModu = (Button) findViewById(R.id.dugme_masaustu_modu);
        if (dugmeMasaustuModu != null) {
            dugmeMasaustuModu.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final String[] secenekler = new String[]{
                        getString(R.string.ayar_duzen_klasik_secenek),
                        getString(R.string.ayar_duzen_tek_katman_secenek)
                    };
                    int aktif = MasaustuYoneticisi.getMasaustuModu(AyarlarActivity.this);
                    AyarDiyalogYardimcisi.tekliSecimDiyalogu(AyarlarActivity.this, getString(R.string.ayar_ana_ekran_duzeni_baslik), secenekler, aktif, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            if (which != MasaustuYoneticisi.getMasaustuModu(AyarlarActivity.this)) {
                                MasaustuYoneticisi.setMasaustuModu(AyarlarActivity.this, which);
                                AyarBankasi.degisiklikDamgasiGuncelle(AyarlarActivity.this);
                                durumlariGuncelle();
                                ArayuzYardimcisi.toastUzun(AyarlarActivity.this, getString(
                                        which == MasaustuYoneticisi.MOD_TEK_KATMAN_SERP
                                                ? R.string.ayar_duzen_tek_katman_bildirim
                                                : R.string.ayar_duzen_klasik_bildirim));
                            }
                        }
                    });
                }
            });
        }

        Button dugmeSayfaSayisi = (Button) findViewById(R.id.dugme_sayfa_sayisi);
        if (dugmeSayfaSayisi != null) {
            dugmeSayfaSayisi.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final int[] degerler = new int[]{1, 2, 3, 4, 5, 7};
                    final String[] secenekler = new String[degerler.length];
                    for (int i = 0; i < degerler.length; i++) {
                        secenekler[i] = getString(R.string.ayar_sayfa_sayisi_oge, degerler[i]);
                    }
                    AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, getString(R.string.ayar_sayfa_sayisi_baslik), secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            MasaustuYoneticisi.setSayfaSayisi(AyarlarActivity.this, degerler[which]);
                            durumlariGuncelle();
                            ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ayar_sayfa_sayisi_guncellendi, degerler[which]));
                        }
                    });
                }
            });
        }

        baglaToggle(R.id.dugme_sonsuz_kaydirma, MasaustuYoneticisi.PREF_SONSUZ_KAYDIRMA, false);
        baglaSecim(R.id.dugme_arama_motoru, getString(R.string.ayar_arama_saglayici_baslik), AramaMotoruYoneticisi.getMotorIsimleri(this), new SecimAksiyonu() {
            @Override
            public void secildi(int which) {
                AramaMotoruYoneticisi.setAktifMotor(AyarlarActivity.this, which);
            }
        });
        baglaToggle(R.id.dugme_masaustu_kilit, YedeklemeYoneticisi.PREF_MASAUSTU_KILITLI, false);
        baglaToggle(R.id.dugme_dock_gorunurluk, YedeklemeYoneticisi.PREF_DOCK_GORUNUR, true);

        Button dugmeDockSayisi = (Button) findViewById(R.id.dugme_dock_sayisi);
        if (dugmeDockSayisi != null) {
            dugmeDockSayisi.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final String[] secenekler = new String[]{
                        getString(R.string.ayar_dock_studyosu_kisa_secenek),
                        getString(R.string.ayar_dock_simge_oge, 3),
                        getString(R.string.ayar_dock_simge_varsayilan_oge),
                        getString(R.string.ayar_dock_simge_oge, 5),
                        getString(R.string.ayar_dock_simge_oge, 6),
                        getString(R.string.ayar_dock_simge_oge, 7)
                    };
                    AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, getString(R.string.ayar_dock_sayisi_baslik), secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            if (which == 0) {
                                canliKalibratorAc(AnaEkranActivity.EXTRA_AC_DOCK_KALIBRATORU, -1);
                            } else {
                                int[] degerler = new int[]{0, 3, 4, 5, 6, 7};
                                AyarBankasi.editorKaydet(ayarlar.edit().putInt(YedeklemeYoneticisi.PREF_DOCK_SIMGE_SAYISI, degerler[which]));
                                durumlariGuncelle();
                            }
                        }
                    });
                }
            });
        }

        Button dugmeDockYuksekligi = (Button) findViewById(R.id.dugme_dock_yuksekligi);
        if (dugmeDockYuksekligi != null) {
            dugmeDockYuksekligi.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final String[] secenekler = new String[]{
                        getString(R.string.ayar_dock_studyosu_detay_secenek),
                        getString(R.string.ayar_dock_yuk_56),
                        getString(R.string.ayar_dock_yuk_64),
                        getString(R.string.ayar_dock_yuk_72),
                        getString(R.string.ayar_dock_yuk_80),
                        getString(R.string.ayar_dock_yuk_88)
                    };
                    AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, getString(R.string.ayar_dock_ayarlari_baslik), secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            if (which == 0) {
                                canliKalibratorAc(AnaEkranActivity.EXTRA_AC_DOCK_KALIBRATORU, -1);
                            } else {
                                int[] degerler = new int[]{0, 56, 64, 72, 80, 88};
                                AyarBankasi.setDockYuksekligi(AyarlarActivity.this, degerler[which]);
                                durumlariGuncelle();
                            }
                        }
                    });
                }
            });
        }

        baglaSecim(R.id.dugme_gecis_efekti, getString(R.string.ayar_gecis_efekti_baslik), SayfaliMasaustuGorunumu.getEfektIsimleri(this), new SecimAksiyonu() {
            @Override
            public void secildi(int which) {
                AyarBankasi.editorKaydet(ayarlar.edit().putInt(YedeklemeYoneticisi.PREF_GECIS_EFEKTI, which));
            }
        });

        baglaSecim(R.id.dugme_klasor_sekli, getString(R.string.ayar_klasor_sekli_baslik), KlasorSimgeUretici.getSekilIsimleri(this), new SecimAksiyonu() {
            @Override
            public void secildi(int which) {
                KlasorSimgeUretici.setKlasorSekli(AyarlarActivity.this, which);
            }
        });

        Button dugmeMasaustuDolgu = (Button) findViewById(R.id.dugme_masaustu_dolgu);
        if (dugmeMasaustuDolgu != null) {
            dugmeMasaustuDolgu.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final String[] secenekler = new String[]{
                        getString(R.string.ayar_guvenli_canli_secenek),
                        getString(R.string.ayar_dolgu_kucuk),
                        getString(R.string.ayar_dolgu_standart),
                        getString(R.string.ayar_dolgu_genis),
                        getString(R.string.ayar_dolgu_sifirla)
                    };
                    AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, getString(R.string.ayar_guvenli_alan_baslik), secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            if (which == 0) {
                                canliKalibratorAc(AnaEkranActivity.EXTRA_AC_GUVENLI_ALAN, -1);
                            } else {
                                int[] degerler = new int[]{0, 6, 14, 22, 0};
                                int val = degerler[which];
                                GuvenliAlanYoneticisi.kaydet(AyarlarActivity.this, val, val, val, val);
                                durumlariGuncelle();
                                ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ayar_kenar_bosluk_guncellendi, val));
                            }
                        }
                    });
                }
            });
        }

        baglaSecim(R.id.dugme_dock_stili, getString(R.string.ayar_dock_stili_sec_baslik), DockArkaPlanYoneticisi.getStilIsimleri(this), new SecimAksiyonu() {
            @Override
            public void secildi(int which) {
                DockArkaPlanYoneticisi.setStil(AyarlarActivity.this, which);
            }
        });

        baglaToggle(R.id.dugme_otomatik_masaustune_ekle, PaketDegisimAlicisi.PREF_OTOMATIK_MASAUSTUNE_EKLE, true);
        baglaToggle(R.id.dugme_duvar_kagidi_kaydirma, YedeklemeYoneticisi.PREF_DUVAR_KAGIDI_KAYDIRMA, true);
        baglaToggle(R.id.dugme_klasor_kapak_modu, KlasorKapakYoneticisi.PREF_KLASOR_KAPAK_MODU_GENEL, false);

        // --- KATEGORİ 2: Simgeler ve Bildirim Rozetleri ---
        Button dugmeBildirimRozetleri = (Button) findViewById(R.id.dugme_bildirim_rozetleri);
        if (dugmeBildirimRozetleri != null) {
            dugmeBildirimRozetleri.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final String[] secenekler = new String[]{
                        getString(R.string.durum_kapali),
                        getString(R.string.ayar_rozet_sayi_secenek),
                        getString(R.string.ayar_rozet_nokta_secenek)
                    };
                    final int[] degerler = new int[]{
                        BildirimYoneticisi.ROZET_KAPALI,
                        BildirimYoneticisi.ROZET_SAYI,
                        BildirimYoneticisi.ROZET_NOKTA
                    };
                    AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, getString(R.string.ayar_bildirim_rozet_tur_baslik), secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            int secilen = degerler[which];
                            BildirimYoneticisi.setRozetTuru(AyarlarActivity.this, secilen);
                            durumlariGuncelle();

                            if (secilen != BildirimYoneticisi.ROZET_KAPALI && !BildirimYoneticisi.izinVerildiMi(AyarlarActivity.this)) {
                                AyarDiyalogYardimcisi.onayDiyalogu(AyarlarActivity.this,
                                    getString(R.string.ayar_bildirim_izni_gerekli),
                                    getString(R.string.ayar_bildirim_izni_aciklama),
                                    getString(R.string.izin_ver), new Runnable() {
                                        @Override
                                        public void run() {
                                            BildirimYoneticisi.izinEkraniAc(AyarlarActivity.this);
                                        }
                                    });
                            }
                        }
                    });
                }
            });
        }

        Button dugmeSimgeBoyutu = (Button) findViewById(R.id.dugme_simge_boyutu);
        if (dugmeSimgeBoyutu != null) {
            dugmeSimgeBoyutu.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final String[] secenekler = new String[]{
                        getString(R.string.ayar_simge_boyutu_canli),
                        getString(R.string.ayar_simge_kucuk),
                        getString(R.string.ayar_simge_standart),
                        getString(R.string.ayar_simge_buyuk),
                        getString(R.string.ayar_simge_ekstra_buyuk)
                    };
                    AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, getString(R.string.ayar_simge_boyutu_baslik), secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            if (which == 0) {
                                canliKalibratorAc(AnaEkranActivity.EXTRA_AC_IZGARA_KALIBRATORU, IzgaraKalibratoru.MOD_MASAUSTU);
                            } else {
                                int[] degerler = new int[]{0, 80, 100, 115, 130};
                                AyarBankasi.setSimgeBoyutu(AyarlarActivity.this, degerler[which]);
                                AyarBankasi.setMasaustuSimgeBoyutu(AyarlarActivity.this, degerler[which]);
                                AyarBankasi.setCekmeceSimgeBoyutu(AyarlarActivity.this, degerler[which]);
                                AyarBankasi.degisiklikDamgasiGuncelle(AyarlarActivity.this);
                                durumlariGuncelle();
                                ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ayar_simge_boyutu_bildirim, degerler[which]));
                            }
                        }
                    });
                }
            });
        }

        Button dugmeTemaRengi = (Button) findViewById(R.id.dugme_tema_rengi);
        if (dugmeTemaRengi != null) {
            dugmeTemaRengi.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final String[] renkIsimleri = TemaYoneticisi.getRenkIsimleri(AyarlarActivity.this);
                    AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, getString(R.string.ayar_arayuz_vurgu_rengi), renkIsimleri, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            TemaYoneticisi.setVurguRengi(AyarlarActivity.this, TemaYoneticisi.RENK_DEGERLERI[which]);
                            durumlariGuncelle();
                            ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ayar_tema_rengi_uygulandi, renkIsimleri[which]));
                        }
                    });
                }
            });
        }

        yaziAktifPaket = (TextView) findViewById(R.id.yazi_aktif_simge_paketi);
        Button dugmeSimgePaketi = (Button) findViewById(R.id.dugme_simge_paketi);
        if (dugmeSimgePaketi != null) {
            dugmeSimgePaketi.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AyarlarOzelDiyaloglar.simgePaketiSecimDiyalogu(
                            AyarlarActivity.this,
                            simgeMotoru,
                            ayarlar,
                            new Runnable() {
                                @Override
                                public void run() {
                                    durumlariGuncelle();
                                }
                            });
                }
            });
        }

        yaziGizliSayisi = (TextView) findViewById(R.id.yazi_gizli_sayisi);
        Button dugmeUygulamaGizle = (Button) findViewById(R.id.dugme_uygulamalari_gizle);
        if (dugmeUygulamaGizle != null) {
            dugmeUygulamaGizle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AyarlarOzelDiyaloglar.uygulamaGizlemeDiyalogu(AyarlarActivity.this, new Runnable() {
                        @Override
                        public void run() {
                            durumlariGuncelle();
                        }
                    });
                }
            });
        }

        baglaToggle(R.id.dugme_simge_etiketleri_degistir, YedeklemeYoneticisi.PREF_ETIKETLERI_GOSTER, true);
        baglaToggle(R.id.dugme_tam_ekran_modu, PREF_TAM_EKRAN_MODU, false);
        baglaToggle(R.id.dugme_sik_kullanilanlar_modu, PREF_SIK_KULLANILANLAR_MODU, true);
        baglaToggle(R.id.dugme_cekmece_sekmeleri_goster, AyarBankasi.PREF_CEKMECE_SEKMELERI_GOSTER, true);

        baglaSecim(R.id.dugme_cekmece_siralamasi, getString(R.string.ayar_menu_siralamasi_baslik), CekmeceSiralamasi.getSiralamaIsimleri(this), new SecimAksiyonu() {
            @Override
            public void secildi(int which) {
                CekmeceSiralamasi.setSiralamaTuru(AyarlarActivity.this, which);
            }
        });

        Button dugmeCekmeceSaydamlik = (Button) findViewById(R.id.dugme_cekmece_saydamlik);
        if (dugmeCekmeceSaydamlik != null) {
            dugmeCekmeceSaydamlik.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final String[] secenekler = new String[]{
                        getString(R.string.ayar_menu_seffaflik_canli),
                        getString(R.string.ayar_seffaflik_100),
                        getString(R.string.ayar_seffaflik_85),
                        getString(R.string.ayar_seffaflik_65),
                        getString(R.string.ayar_seffaflik_40),
                        getString(R.string.ayar_seffaflik_10)
                    };
                    AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, getString(R.string.ayar_menu_seffaflik_baslik), secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            if (which == 0) {
                                canliKalibratorAc(AnaEkranActivity.EXTRA_AC_IZGARA_KALIBRATORU, IzgaraKalibratoru.MOD_CEKMECE);
                            } else {
                                int[] degerler = new int[]{0, 100, 85, 65, 40, 10};
                                AyarBankasi.putInt(AyarlarActivity.this, AyarBankasi.PREF_CEKMECE_SAYDAMLIK, degerler[which]);
                                AyarBankasi.degisiklikDamgasiGuncelle(AyarlarActivity.this);
                                durumlariGuncelle();
                                ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ayar_menu_seffaflik_bildirim));
                            }
                        }
                    });
                }
            });
        }

        baglaSecim(R.id.dugme_yazi_stili, getString(R.string.ayar_yazi_stili_baslik), YaziStiliYoneticisi.getStilIsimleri(this), new SecimAksiyonu() {
            @Override
            public void secildi(int which) {
                YaziStiliYoneticisi.setYaziStili(AyarlarActivity.this, which);
            }
        });

        Button dugmeSimgeYaziBoyutu = (Button) findViewById(R.id.dugme_simge_yazi_boyutu);
        if (dugmeSimgeYaziBoyutu != null) {
            dugmeSimgeYaziBoyutu.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final String[] boyutIsimleri = YaziStiliYoneticisi.getBoyutIsimleri(AyarlarActivity.this);
                    AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, getString(R.string.ayar_yazi_boyutu_baslik), boyutIsimleri, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            YaziStiliYoneticisi.setYaziBoyutu(AyarlarActivity.this, YaziStiliYoneticisi.BOYUT_DEGERLERI[which]);
                            durumlariGuncelle();
                            ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ayar_yazi_boyutu_bildirim, boyutIsimleri[which]));
                        }
                    });
                }
            });
        }

        baglaToggle(R.id.dugme_metin_golgesi, YaziStiliYoneticisi.PREF_METIN_GOLGESI, true);
        baglaToggle(R.id.dugme_simge_normalizasyonu, SimgeNormalizasyonYoneticisi.PREF_SIMGE_NORMALIZASYONU, false);

        baglaSecim(R.id.dugme_simge_sekli, getString(R.string.ayar_simge_sekli_baslik), SimgeNormalizasyonYoneticisi.getSekilIsimleri(this), new SecimAksiyonu() {
            @Override
            public void secildi(int which) {
                SimgeNormalizasyonYoneticisi.setSimgeSekli(AyarlarActivity.this, which);
            }
        });

        Button dugmeSekmeleriYonet = (Button) findViewById(R.id.dugme_sekmeleri_yonet);
        if (dugmeSekmeleriYonet != null) {
            dugmeSekmeleriYonet.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    UygulamaYukleyici.tumunuAsenkronYukle(AyarlarActivity.this, new UygulamaYukleyici.YuklemeDinleyicisi() {
                        @Override
                        public void onYuklendi(List<UygulamaBilgisi> apps) {
                            SekmeYonetimDiyalogu.goster(AyarlarActivity.this, apps, new SekmeYonetimDiyalogu.SekmeGuncellemeDinleyicisi() {
                                @Override
                                public void onSekmelerGuncellendi() {
                                    durumlariGuncelle();
                                }
                            });
                        }
                    });
                }
            });
        }

        // --- KATEGORİ 3: Ekran Hareketleri & Kilit İzni ---
        Button dugmePilKisitlamasi = (Button) findViewById(R.id.dugme_pil_kisitlamasi);
        if (dugmePilKisitlamasi != null) {
            if (android.os.Build.VERSION.SDK_INT < 23) {
                dugmePilKisitlamasi.setVisibility(View.GONE);
            } else {
                dugmePilKisitlamasi.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        SistemAraclariYardimcisi.pilKisitlamaRehberiGoster(AyarlarActivity.this);
                    }
                });
            }
        }

        Button dugmeKilitYetkisi = (Button) findViewById(R.id.dugme_kilit_yetkisi);
        if (dugmeKilitYetkisi != null) {
            dugmeKilitYetkisi.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (EkranKilitleyici.kilitYetkisiVarMi(AyarlarActivity.this)) {
                        EkranKilitleyici.kilitle(AyarlarActivity.this);
                    } else {
                        EkranKilitleyici.izinDiyaloguGoster(AyarlarActivity.this);
                    }
                }
            });
        }

        hareketButonuAyarla(R.id.dugme_hareket_asagi, HareketYoneticisi.PREF_HAREKET_ASAGI, HareketYoneticisi.EYLEM_BILDIRIMLER);
        hareketButonuAyarla(R.id.dugme_hareket_yukari, HareketYoneticisi.PREF_HAREKET_YUKARI, HareketYoneticisi.EYLEM_CEKMECE);
        hareketButonuAyarla(R.id.dugme_hareket_cift_tik, HareketYoneticisi.PREF_HAREKET_CIFT_TIK, HareketYoneticisi.EYLEM_KILITLE);
        hareketButonuAyarla(R.id.dugme_hareket_iki_asagi, HareketYoneticisi.PREF_HAREKET_IKI_ASAGI, HareketYoneticisi.EYLEM_HIZLI_AYARLAR);
        hareketButonuAyarla(R.id.dugme_hareket_iki_yukari, HareketYoneticisi.PREF_HAREKET_IKI_YUKARI, HareketYoneticisi.EYLEM_AYARLAR);
        hareketButonuAyarla(R.id.dugme_hareket_ana_ekran, HareketYoneticisi.PREF_HAREKET_ANA_EKRAN, HareketYoneticisi.EYLEM_YOK);
        hareketButonuAyarla(R.id.dugme_hareket_geri_tusu, HareketYoneticisi.PREF_HAREKET_GERI_TUSU, HareketYoneticisi.EYLEM_YOK);

        Button dugmeUzunBasmaMasaustu = (Button) findViewById(R.id.dugme_uzun_basma_masaustu);
        if (dugmeUzunBasmaMasaustu != null) {
            dugmeUzunBasmaMasaustu.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    HizliEylemlerDiyalogu.uzunBasmaOzellestirDiyalogu(AyarlarActivity.this, true);
                }
            });
        }

        Button dugmeUzunBasmaCekmece = (Button) findViewById(R.id.dugme_uzun_basma_cekmece);
        if (dugmeUzunBasmaCekmece != null) {
            dugmeUzunBasmaCekmece.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    HizliEylemlerDiyalogu.uzunBasmaOzellestirDiyalogu(AyarlarActivity.this, false);
                }
            });
        }

        Button dugmeGuvenliAlan = (Button) findViewById(R.id.dugme_guvenli_alan);
        if (dugmeGuvenliAlan != null) {
            dugmeGuvenliAlan.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    canliKalibratorAc(AnaEkranActivity.EXTRA_AC_GUVENLI_ALAN, -1);
                }
            });
        }

        Button dugmeAgWidgetAyarlari = (Button) findViewById(R.id.dugme_ag_widget_ayarlari);
        if (dugmeAgWidgetAyarlari != null) {
            dugmeAgWidgetAyarlari.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(AyarlarActivity.this, AgModuWidgetAyarActivity.class));
                }
            });
        }

        Button dugmeVarsayilanSayfa = (Button) findViewById(R.id.dugme_varsayilan_sayfa);
        if (dugmeVarsayilanSayfa != null) {
            dugmeVarsayilanSayfa.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int toplam = Math.max(1, MasaustuYoneticisi.getSayfaSayisi(AyarlarActivity.this));
                    String[] secenekler = new String[toplam];
                    for (int i = 0; i < toplam; i++) {
                        secenekler[i] = getString(R.string.ayar_sayfa_sira_oge, i + 1);
                    }
                    int aktif = Math.max(0, Math.min(toplam - 1, MasaustuYoneticisi.getVarsayilanSayfa(AyarlarActivity.this)));
                    AyarDiyalogYardimcisi.tekliSecimDiyalogu(AyarlarActivity.this, getString(R.string.ayar_varsayilan_sayfa_baslik), secenekler, aktif, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            MasaustuYoneticisi.setVarsayilanSayfa(AyarlarActivity.this, which);
                            durumlariGuncelle();
                            ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ayar_varsayilan_sayfa_bildirim, which + 1));
                        }
                    });
                }
            });
        }

        baglaSecim(R.id.dugme_hareket_sallama, getString(R.string.ayar_sallama_hareketi_baslik), SallamaAlgilayici.getSallamaEylemMetinleri(this), new SecimAksiyonu() {
            @Override
            public void secildi(int which) {
                AyarBankasi.editorKaydet(ayarlar.edit().putInt(SallamaAlgilayici.PREF_SALLAMA_EYLEMI, which));
            }
        });

        // --- KATEGORİ 4: Izgara ---
        Button dugmeMasaustuIzgaraCanli = (Button) findViewById(R.id.dugme_masaustu_izgara_canli);
        if (dugmeMasaustuIzgaraCanli != null) {
            dugmeMasaustuIzgaraCanli.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    canliKalibratorAc(AnaEkranActivity.EXTRA_AC_IZGARA_KALIBRATORU, IzgaraKalibratoru.MOD_MASAUSTU);
                }
            });
        }

        Button dugmeCekmeceIzgaraCanli = (Button) findViewById(R.id.dugme_cekmece_izgara_canli);
        if (dugmeCekmeceIzgaraCanli != null) {
            dugmeCekmeceIzgaraCanli.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    canliKalibratorAc(AnaEkranActivity.EXTRA_AC_IZGARA_KALIBRATORU, IzgaraKalibratoru.MOD_CEKMECE);
                }
            });
        }

        // --- KATEGORİ: Güvenlik, Gizlilik ve Dijital Denge ---
        Button dugmeUygulamaKilidi = (Button) findViewById(R.id.dugme_uygulama_kilidi);
        if (dugmeUygulamaKilidi != null) {
            dugmeUygulamaKilidi.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AyarlarOzelDiyaloglar.uygulamaKilidiYonetimDiyalogu(AyarlarActivity.this, new Runnable() {
                        @Override
                        public void run() {
                            durumlariGuncelle();
                        }
                    });
                }
            });
        }

        Button dugmeKullanimRaporu = (Button) findViewById(R.id.dugme_kullanim_raporu);
        if (dugmeKullanimRaporu != null) {
            dugmeKullanimRaporu.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AyarlarOzelDiyaloglar.kullanimRaporuAc(AyarlarActivity.this);
                }
            });
        }

        // --- KATEGORİ 5: Yedekleme ---
        Button dugmeYedekAl = (Button) findViewById(R.id.dugme_yedek_al);
        if (dugmeYedekAl != null) {
            dugmeYedekAl.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean basarili = YedeklemeYoneticisi.yedekAl(AyarlarActivity.this);
                    if (basarili) {
                        ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.yedek_alindi));
                    } else {
                        ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ayar_yedek_hata));
                    }
                }
            });
        }

        Button dugmeYedekYukle = (Button) findViewById(R.id.dugme_yedek_yukle);
        if (dugmeYedekYukle != null) {
            dugmeYedekYukle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean basarili = YedeklemeYoneticisi.yedeğiYukle(AyarlarActivity.this);
                    if (basarili) {
                        ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.yedek_yuklendi));
                        durumlariGuncelle();
                    } else {
                        ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.yedek_bulunamadi));
                    }
                }
            });
        }

        Button dugmeYedekPaylas = (Button) findViewById(R.id.dugme_yedek_paylas);
        if (dugmeYedekPaylas != null) {
            dugmeYedekPaylas.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    YedeklemeYoneticisi.yedegiPaylas(AyarlarActivity.this);
                }
            });
        }

        Button dugmeYedekDosyadanSec = (Button) findViewById(R.id.dugme_yedek_dosyadan_sec);
        if (dugmeYedekDosyadanSec != null) {
            dugmeYedekDosyadanSec.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        Intent niyet = new Intent(Intent.ACTION_GET_CONTENT);
                        niyet.setType("*/*");
                        startActivityForResult(Intent.createChooser(niyet, getString(R.string.ayar_yedek_dosya_sec)), REQUEST_DOSYADAN_YEDEK);
                    } catch (Throwable t) {
                        ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ayar_dosya_secici_acilamadi));
                    }
                }
            });
        }

        Button dugmeYedekIndirilenlerKaydet = (Button) findViewById(R.id.dugme_yedek_indirilenler_kaydet);
        if (dugmeYedekIndirilenlerKaydet != null) {
            dugmeYedekIndirilenlerKaydet.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean ok = YedeklemeYoneticisi.indirilenlereDisaAktar(AyarlarActivity.this);
                    if (ok) {
                        ArayuzYardimcisi.toastUzun(AyarlarActivity.this, getString(R.string.ayar_yedek_indirilenler_kaydedildi));
                    } else {
                        ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ayar_yedek_indirilenler_hata));
                    }
                }
            });
        }

        Button dugmeYedekIndirilenlerYukle = (Button) findViewById(R.id.dugme_yedek_indirilenler_yukle);
        if (dugmeYedekIndirilenlerYukle != null) {
            dugmeYedekIndirilenlerYukle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean ok = YedeklemeYoneticisi.indirilenlerdenYukle(AyarlarActivity.this);
                    if (ok) {
                        ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ayar_yedek_indirilenler_yuklendi));
                        durumlariGuncelle();
                    } else {
                        ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ayar_yedek_indirilenler_yok));
                    }
                }
            });
        }

        Button dugmeOtoYedekYukle = (Button) findViewById(R.id.dugme_oto_yedek_yukle);
        if (dugmeOtoYedekYukle != null) {
            dugmeOtoYedekYukle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AyarlarOzelDiyaloglar.otoYedekYukleDiyalogu(AyarlarActivity.this, new Runnable() {
                        @Override
                        public void run() {
                            durumlariGuncelle();
                        }
                    });
                }
            });
        }

        // --- KATEGORİ 6: Güncelleme ---
        Button dugmeSistemUygulamaBilgisi = (Button) findViewById(R.id.dugme_sistem_uygulama_bilgisi);
        if (dugmeSistemUygulamaBilgisi != null) {
            dugmeSistemUygulamaBilgisi.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    SistemAraclariYardimcisi.kisitliAyarlarIcinUygulamaBilgisiAc(AyarlarActivity.this);
                }
            });
        }

        Button dugmeKendiniApkPaylas = (Button) findViewById(R.id.dugme_kendini_apk_paylas);
        if (dugmeKendiniApkPaylas != null) {
            dugmeKendiniApkPaylas.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ApkPaylasimYardimcisi.kendiniApkOlarakPaylasSecimli(AyarlarActivity.this);
                }
            });
        }

        yaziDurum = (TextView) findViewById(R.id.yazi_guncelleme_durum);
        Button dugmeGuncelle = (Button) findViewById(R.id.dugme_guncelleme_denetle);
        if (OzellikBayraklari.PLAY_STORE_MODU) {
            if (dugmeGuncelle != null) dugmeGuncelle.setVisibility(View.GONE);
            if (yaziDurum != null) yaziDurum.setVisibility(View.GONE);
        } else if (dugmeGuncelle != null) {
            dugmeGuncelle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (yaziDurum != null) {
                        yaziDurum.setVisibility(View.VISIBLE);
                        yaziDurum.setText(R.string.guncelleme_denetleniyor);
                    }
                    GuncellemeYoneticisi.guncellemeleriDenetle(AyarlarActivity.this, new GuncellemeYoneticisi.DurumDinleyici() {
                        @Override
                        public void durumGuncelle(final String mesaj) {
                            runOnUiThread(new Runnable() {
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

        // Sürüm Bilgisi
        TextView yaziSurum = (TextView) findViewById(R.id.yazi_surum_bilgisi);
        if (yaziSurum != null) {
            try {
                PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
                yaziSurum.setText(getString(R.string.ayar_surum_bicimi, pInfo.versionName));
            } catch (Throwable t) {
                LauncherLog.d("AyarlarActivity", "Surum bilgisi alinamadi: " + t.getMessage());
            }
        }

        Button dugmeDil = (Button) findViewById(R.id.dugme_uygulama_dili);
        AyarlarOzelDiyaloglar.uygulamaDiliButonuBagla(this, dugmeDil);

        Button dugmeGeriBildirim = (Button) findViewById(R.id.dugme_geri_bildirim);
        if (dugmeGeriBildirim != null) {
            dugmeGeriBildirim.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AyarlarOzelDiyaloglar.geriBildirimGonder(AyarlarActivity.this);
                }
            });
        }

        Button dugmeDegerlendir = (Button) findViewById(R.id.dugme_play_degerlendir);
        if (dugmeDegerlendir != null) {
            dugmeDegerlendir.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ArayuzYardimcisi.playStoreAc(AyarlarActivity.this, getPackageName());
                }
            });
        }

        Button dugmeGizlilik = (Button) findViewById(R.id.dugme_gizlilik_politikasi);
        if (dugmeGizlilik != null) {
            dugmeGizlilik.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AyarlarOzelDiyaloglar.gizlilikPolitikasiAc(AyarlarActivity.this);
                }
            });
        }
    }

    private void hareketButonuAyarla(int butonId, final String anahtar, final int varsayilan) {
        final Button buton = (Button) findViewById(butonId);
        if (buton == null) return;
        final String[] eylemMetinleri = HareketYoneticisi.getEylemMetinleri(this);
        int mevcutEylem = HareketYoneticisi.eylemiAl(this, anahtar, varsayilan);
        if (mevcutEylem < 0 || mevcutEylem >= eylemMetinleri.length) mevcutEylem = 0;
        buton.setText(eylemMetinleri[mevcutEylem]);

        buton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, getString(R.string.ayar_hareket_eylemi_sec_baslik), eylemMetinleri, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                    @Override
                    public void onSecildi(int which) {
                        HareketYoneticisi.eylemiKaydet(AyarlarActivity.this, anahtar, which);
                        buton.setText(eylemMetinleri[which]);
                        ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ayar_hareket_eylemi_guncellendi));
                    }
                });
            }
        });
    }

    private void akordeonlariVeAramayiAyarla() {
        AyarlarOzelDiyaloglar.akordeonlariVeAramayiAyarla(this);
    }

    private void canliKalibratorAc(String extraKey, int izgaraModu) {
        Intent intent = new Intent(AyarlarActivity.this, AnaEkranActivity.class);
        intent.putExtra(extraKey, true);
        if (izgaraModu >= 0) {
            intent.putExtra(AnaEkranActivity.EXTRA_IZGARA_MODU, izgaraModu);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
        finish();
    }

    private void baglaToggle(int id, final String prefKey, final boolean varsayilan) {
        Button b = (Button) findViewById(id);
        if (b != null) {
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean mevcut = ayarlar.getBoolean(prefKey, varsayilan);
                    AyarBankasi.editorKaydet(ayarlar.edit().putBoolean(prefKey, !mevcut));
                    durumlariGuncelle();
                }
            });
        }
    }

    private void baglaSecim(int id, final String baslik, final String[] secenekler, final SecimAksiyonu aksiyon) {
        Button b = (Button) findViewById(id);
        if (b != null) {
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, baslik, secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            aksiyon.secildi(which);
                            durumlariGuncelle();
                            ArayuzYardimcisi.toast(AyarlarActivity.this, baslik + ": " + secenekler[which]);
                        }
                    });
                }
            });
        }
    }

    private void durumlariGuncelle() {
        AyarDurumGuncelleyici.durumlariGuncelle(
                this,
                ayarlar,
                dugmeVarsayilanBaslatici,
                dugmeMasaustuModu,
                yaziAktifPaket,
                yaziGizliSayisi);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SistemAraclariYardimcisi.REQUEST_VARSAYILAN_BASLATICI) {
            durumlariGuncelle();
            if (SistemAraclariYardimcisi.varsayilanBaslaticiMi(this)) {
                ArayuzYardimcisi.toast(this, getString(R.string.varsayilan_baslatici_ayarlandi));
            }
            return;
        }

        if (requestCode == REQUEST_DOSYADAN_YEDEK && resultCode == RESULT_OK && data != null && data.getData() != null) {
            boolean basarili = YedeklemeYoneticisi.dosyaIcerigindenYukle(this, data.getData());
            if (basarili) {
                ArayuzYardimcisi.toast(this, getString(R.string.ayar_yedek_yuklendi_kisa));
                durumlariGuncelle();
            } else {
                ArayuzYardimcisi.toast(this, getString(R.string.yedek_gecersiz));
            }
        }
    }

    public static int getMasaustuSutunSayisi(Context context) {
        return AyarBankasi.getMasaustuSutun(context);
    }

    public static int getMasaustuSatirSayisi(Context context) {
        return AyarBankasi.getMasaustuSatir(context);
    }

    public static int getCekmeceSutunSayisi(Context context) {
        return AyarBankasi.getCekmeceSutun(context);
    }

    public static int getCekmeceSatirSayisi(Context context) {
        return AyarBankasi.getCekmeceSatir(context);
    }

    public static int getSatirSayisi(Context context) {
        return getMasaustuSatirSayisi(context);
    }

    private void izgaraKaydet(int sutun, int satir) {
        AyarBankasi.editorKaydet(ayarlar.edit()
            .putInt(ANAHTAR_IZGARA_SUTUN, sutun)
            .putInt(ANAHTAR_IZGARA_SATIR, satir)
            );
        MasaustuYoneticisi.izgaraSinirlariniUyarla(this, sutun, satir);
        ArayuzYardimcisi.toast(this, getString(R.string.ayar_izgara_duzeni_guncellendi, sutun, satir));
    }
}
