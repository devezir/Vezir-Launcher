package com.vezir.launcher;

import com.vezir.launcher.sistem.AgModuWidgetTemelSaglayici;
import com.vezir.launcher.sistem.AgNesliCozucu;
import com.vezir.launcher.arayuz.ArayuzYardimcisi;
import com.vezir.launcher.depo.AyarBankasi;
import com.vezir.launcher.sistem.CiftSimAgYardimcisi;
import com.vezir.launcher.yardimci.DilYoneticisi;
import com.vezir.launcher.yardimci.LauncherLog;
import com.vezir.launcher.yardimci.UyumYardimcisi;




import android.Manifest;
import android.annotation.TargetApi;
import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Tam Ekran - 2G/3G/4G/5G Çift SIM Widget Yapılandırma Etkinliği.
 * Hem AppWidget ilk eklenirken (android:configure), hem widget ⚙ düğmesinden,
 * hem de Başlatıcı Ayarları üzerinden koyu tema ve AkisSatiriLayout ile açılır.
 */
public class AgModuWidgetAyarActivity extends Activity {

    private static final int IZIN_KODU_TELEFON = 4102;
    private static final String[] TUM_NESILLER = new String[]{
            AgNesliCozucu.NESIL_2G,
            AgNesliCozucu.NESIL_3G,
            AgNesliCozucu.NESIL_4G,
            AgNesliCozucu.NESIL_5G
    };

    private int duzenlenenWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;
    private boolean sistemConfigureModu = false;

    private final Set<String> seciliModSet = new LinkedHashSet<String>();
    private int seciliSimSubId = AyarBankasi.AG_SIM_OTOMATIK;
    private int seciliSimSlot = -1;
    private String seciliSimEtiket = "";
    private String seciliAcilisHedefi = AyarBankasi.AG_ACILIS_STANDART;

    private TextView yaziDuzenlenenBilgi;
    private AkisSatiriLayout widgetSeciciAkis;
    private final List<Button> modButonlari = new ArrayList<Button>();
    private LinearLayout simSecenekKapsayici;
    private Button dugmeAcilisStandart;
    private Button dugmeAcilisRadyo;
    private CheckBox onayIpucuGoster;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(DilYoneticisi.uygula(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent gelen = getIntent();
        if (gelen != null) {
            duzenlenenWidgetId = gelen.getIntExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID
            );
        }
        sistemConfigureModu = (duzenlenenWidgetId > 0);
        if (sistemConfigureModu) {
            setResult(RESULT_CANCELED);
        } else {
            duzenlenenWidgetId = AyarBankasi.AG_WIDGET_VARSAYILAN_ID;
        }

        arayuzuOlustur();
        widgetAyarlariniFormaYukle(duzenlenenWidgetId);
    }

    private void arayuzuOlustur() {
        Resources res = getResources();
        int pad16 = ArayuzYardimcisi.dpToPx(this, 16);
        int pad12 = ArayuzYardimcisi.dpToPx(this, 12);
        int gap8 = ArayuzYardimcisi.dpToPx(this, 8);
        int gap12 = ArayuzYardimcisi.dpToPx(this, 12);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(res.getColor(R.color.renk_panel));
        scroll.setFillViewport(true);

        LinearLayout kok = new LinearLayout(this);
        kok.setOrientation(LinearLayout.VERTICAL);
        kok.setPadding(pad16, ArayuzYardimcisi.dpToPx(this, 24), pad16, ArayuzYardimcisi.dpToPx(this, 28));
        scroll.addView(kok, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // Üst Başlık
        LinearLayout ustSatir = new LinearLayout(this);
        ustSatir.setOrientation(LinearLayout.HORIZONTAL);
        ustSatir.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams ustLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        ustLp.bottomMargin = gap12;

        Button dugmeGeri = ArayuzYardimcisi.dugmeOlustur(this, "← " + getString(R.string.iptal), R.color.renk_vurgu, true);
        dugmeGeri.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        ustSatir.addView(dugmeGeri);

        LinearLayout baslikKolon = new LinearLayout(this);
        baslikKolon.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams bkLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bkLp.leftMargin = pad12;

        TextView baslik = new TextView(this);
        baslik.setText(R.string.ag_widget_ayar_baslik);
        baslik.setTextColor(res.getColor(R.color.renk_yazi_ana));
        baslik.setTextSize(18);
        baslik.setTypeface(null, Typeface.BOLD);
        baslikKolon.addView(baslik);

        yaziDuzenlenenBilgi = new TextView(this);
        yaziDuzenlenenBilgi.setTextColor(res.getColor(R.color.renk_vurgu));
        yaziDuzenlenenBilgi.setTextSize(12);
        baslikKolon.addView(yaziDuzenlenenBilgi);

        ustSatir.addView(baslikKolon, bkLp);
        kok.addView(ustSatir, ustLp);

        TextView altAciklama = new TextView(this);
        altAciklama.setText(R.string.ag_widget_ayar_alt_baslik);
        altAciklama.setTextColor(res.getColor(R.color.renk_yazi_ikincil));
        altAciklama.setTextSize(12);
        LinearLayout.LayoutParams altLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        altLp.bottomMargin = gap12;
        kok.addView(altAciklama, altLp);

        // Başlatıcı Ayarları üzerinden açıldıysa mevcut ağ widget'larını seçici kartta göster
        if (!sistemConfigureModu) {
            LinearLayout seciciKart = kartOlustur(pad12, gap12);
            seciciKart.addView(bolumBasligiOlustur(getString(R.string.ag_widget_mevcut_widgetlar)));
            widgetSeciciAkis = new AkisSatiriLayout(this);
            widgetSeciciAkis.setAralik(gap8, gap8);
            seciciKart.addView(widgetSeciciAkis);
            kok.addView(seciciKart, kartLp(gap12));
            mevcutWidgetSecicisiniDoldur();
        }

        // 1. Hızlı Önayarlar
        LinearLayout hazirKart = kartOlustur(pad12, gap12);
        hazirKart.addView(bolumBasligiOlustur(getString(R.string.ag_widget_hazir_secimler)));
        AkisSatiriLayout hazirAkis = new AkisSatiriLayout(this);
        hazirAkis.setAralik(gap8, gap8);

        String[][] onayarlar = new String[][]{
                {"2G ↔ 3G", "2G,3G"},
                {"2G ↔ 4G", "2G,4G"},
                {"2G ↔ 5G", "2G,5G"},
                {"3G ↔ 4G", "3G,4G"},
                {"4G ↔ 5G", "4G,5G"},
                {getString(R.string.ag_widget_hazir_tumu), AyarBankasi.AG_MODU_VARSAYILAN_LISTE}
        };
        for (final String[] onayar : onayarlar) {
            Button btn = ArayuzYardimcisi.dugmeOlustur(this, onayar[0], R.color.renk_vurgu, true);
            btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onayarUygula(onayar[1]);
                }
            });
            hazirAkis.addView(btn);
        }
        hazirKart.addView(hazirAkis);
        kok.addView(hazirKart, kartLp(gap12));

        // 2. Serbest Mod Seçimi
        LinearLayout modKart = kartOlustur(pad12, gap12);
        modKart.addView(bolumBasligiOlustur(getString(R.string.ag_widget_serbest_modlar)));
        AkisSatiriLayout modAkis = new AkisSatiriLayout(this);
        modAkis.setAralik(gap8, gap8);
        modButonlari.clear();

        for (final String nesil : TUM_NESILLER) {
            Button modBtn = ArayuzYardimcisi.dugmeOlustur(this, nesil, R.color.renk_yazi_ana, false);
            modBtn.setTag(nesil);
            modBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    modDugmesineTiklandi(nesil);
                }
            });
            modButonlari.add(modBtn);
            modAkis.addView(modBtn);
        }
        modKart.addView(modAkis);
        kok.addView(modKart, kartLp(gap12));

        // 3. Hedef SIM Hattı (Çift SIM)
        LinearLayout simKart = kartOlustur(pad12, gap12);
        simKart.addView(bolumBasligiOlustur(getString(R.string.ag_widget_sim_baslik)));
        simSecenekKapsayici = new LinearLayout(this);
        simSecenekKapsayici.setOrientation(LinearLayout.VERTICAL);
        simKart.addView(simSecenekKapsayici);
        kok.addView(simKart, kartLp(gap12));

        // 4. Açılış Ekranı ve İpucu Tercihleri
        LinearLayout davranisKart = kartOlustur(pad12, gap12);
        davranisKart.addView(bolumBasligiOlustur(getString(R.string.ag_widget_acilis_baslik)));

        AkisSatiriLayout acilisAkis = new AkisSatiriLayout(this);
        acilisAkis.setAralik(gap8, gap8);

        dugmeAcilisStandart = ArayuzYardimcisi.dugmeOlustur(
                this, getString(R.string.ag_widget_acilis_standart), R.color.renk_yazi_ana, true
        );
        dugmeAcilisStandart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                seciliAcilisHedefi = AyarBankasi.AG_ACILIS_STANDART;
                acilisHedefiGorunumunuGuncelle();
            }
        });
        acilisAkis.addView(dugmeAcilisStandart);

        dugmeAcilisRadyo = ArayuzYardimcisi.dugmeOlustur(
                this, getString(R.string.ag_widget_acilis_radyo), R.color.renk_yazi_ana, true
        );
        dugmeAcilisRadyo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                seciliAcilisHedefi = AyarBankasi.AG_ACILIS_RADYO_BILGISI;
                acilisHedefiGorunumunuGuncelle();
            }
        });
        acilisAkis.addView(dugmeAcilisRadyo);
        davranisKart.addView(acilisAkis);

        onayIpucuGoster = new CheckBox(this);
        onayIpucuGoster.setText(R.string.ag_widget_ipucu_anahtar);
        onayIpucuGoster.setTextColor(res.getColor(R.color.renk_yazi_ana));
        onayIpucuGoster.setTextSize(13);
        onayIpucuGoster.setPadding(0, gap12, 0, ArayuzYardimcisi.dpToPx(this, 4));
        davranisKart.addView(onayIpucuGoster);

        kok.addView(davranisKart, kartLp(gap12));

        // 5. Koyu Tema Alt Buton Barı
        AkisSatiriLayout altBar = new AkisSatiriLayout(this);
        altBar.setAralik(gap8, gap8);

        Button dugmeIptal = ArayuzYardimcisi.dugmeOlustur(this, getString(R.string.iptal), R.color.renk_yazi_ikincil, false);
        dugmeIptal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        altBar.addView(dugmeIptal);

        Button dugmeKaydet = ArayuzYardimcisi.dugmeOlustur(this, getString(R.string.ag_widget_kaydet), R.color.renk_vurgu, false);
        dugmeKaydet.setTypeface(null, Typeface.BOLD);
        dugmeKaydet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ayarlariKaydetVeCik();
            }
        });
        altBar.addView(dugmeKaydet);

        kok.addView(altBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        setContentView(scroll);
        ArayuzYardimcisi.sistemCubuguBosluguUygula(scroll);
    }

    private void mevcutWidgetSecicisiniDoldur() {
        if (widgetSeciciAkis == null) return;
        widgetSeciciAkis.removeAllViews();

        Button varsayilanBtn = ArayuzYardimcisi.dugmeOlustur(
                this,
                getString(R.string.ag_widget_varsayilan_profil),
                R.color.renk_yazi_ana,
                true
        );
        secimArkaplaniUygula(varsayilanBtn, duzenlenenWidgetId == AyarBankasi.AG_WIDGET_VARSAYILAN_ID, 0xFF00E5FF);
        varsayilanBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                widgetAyarlariniFormaYukle(AyarBankasi.AG_WIDGET_VARSAYILAN_ID);
            }
        });
        widgetSeciciAkis.addView(varsayilanBtn);

        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(this);
            if (mgr == null) return;
            int[] kompaktIds = mgr.getAppWidgetIds(new ComponentName(this, AgModuKompaktWidgetSaglayici.class));
            if (kompaktIds != null) {
                for (final int id : kompaktIds) {
                    Button b = ArayuzYardimcisi.dugmeOlustur(
                            this,
                            getString(R.string.ag_widget_kompakt_kisa, id),
                            R.color.renk_yazi_ana,
                            true
                    );
                    secimArkaplaniUygula(b, duzenlenenWidgetId == id, 0xFF00E5FF);
                    b.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            widgetAyarlariniFormaYukle(id);
                        }
                    });
                    widgetSeciciAkis.addView(b);
                }
            }
            int[] seritIds = mgr.getAppWidgetIds(new ComponentName(this, AgModuSeritWidgetSaglayici.class));
            if (seritIds != null) {
                for (final int id : seritIds) {
                    Button b = ArayuzYardimcisi.dugmeOlustur(
                            this,
                            getString(R.string.ag_widget_serit_kisa, id),
                            R.color.renk_yazi_ana,
                            true
                    );
                    secimArkaplaniUygula(b, duzenlenenWidgetId == id, 0xFF00E5FF);
                    b.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            widgetAyarlariniFormaYukle(id);
                        }
                    });
                    widgetSeciciAkis.addView(b);
                }
            }
        } catch (Exception e) {
            LauncherLog.d("AgModuAyar", "Mevcut widgetlar listelenemedi: " + e.getMessage());
        }
    }

    private void widgetAyarlariniFormaYukle(int widgetId) {
        duzenlenenWidgetId = widgetId;

        if (yaziDuzenlenenBilgi != null) {
            String hedefEtiket = widgetEtiketiOlustur(widgetId);
            yaziDuzenlenenBilgi.setText(getString(R.string.ag_widget_duzenlenen_etiket, hedefEtiket));
        }
        if (!sistemConfigureModu) {
            mevcutWidgetSecicisiniDoldur();
        }

        List<String> modlar = AgNesliCozucu.seciliModlariCoz(
                AyarBankasi.getAgWidgetModlari(this, widgetId)
        );
        seciliModSet.clear();
        seciliModSet.addAll(modlar);
        modButonlariniGuncelle();

        seciliSimSubId = AyarBankasi.getAgWidgetSimSubId(this, widgetId);
        seciliSimSlot = AyarBankasi.getAgWidgetSimSlot(this, widgetId);
        seciliSimEtiket = AyarBankasi.getAgWidgetSimEtiketi(this, widgetId);
        simSecenekleriniDoldur();

        seciliAcilisHedefi = AgNesliCozucu.acilisHedefiniNormalizeEt(
                AyarBankasi.getAgWidgetAcilisHedefi(this, widgetId)
        );
        acilisHedefiGorunumunuGuncelle();

        if (onayIpucuGoster != null) {
            onayIpucuGoster.setChecked(AyarBankasi.isAgWidgetIpucuAcik(this, widgetId));
        }
    }

    private String widgetEtiketiOlustur(int widgetId) {
        if (widgetId <= 0) {
            return getString(R.string.ag_widget_varsayilan_profil);
        }
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(this);
            if (mgr != null) {
                android.appwidget.AppWidgetProviderInfo info = mgr.getAppWidgetInfo(widgetId);
                if (info != null && info.provider != null) {
                    String cls = info.provider.getClassName();
                    if (AgModuSeritWidgetSaglayici.class.getName().equals(cls)) {
                        return getString(R.string.ag_widget_serit_kisa, widgetId);
                    }
                    if (AgModuKompaktWidgetSaglayici.class.getName().equals(cls)) {
                        return getString(R.string.ag_widget_kompakt_kisa, widgetId);
                    }
                }
                int[] seritIds = mgr.getAppWidgetIds(new ComponentName(this, AgModuSeritWidgetSaglayici.class));
                if (seritIds != null) {
                    for (int id : seritIds) {
                        if (id == widgetId) return getString(R.string.ag_widget_serit_kisa, widgetId);
                    }
                }
            }
        } catch (Exception e) {
            LauncherLog.d("AgModuAyar", "Widget turu okunamadi: " + e.getMessage());
        }
        return getString(R.string.ag_widget_kompakt_kisa, widgetId);
    }

    private void onayarUygula(String csv) {
        seciliModSet.clear();
        seciliModSet.addAll(AgNesliCozucu.seciliModlariCoz(csv));
        modButonlariniGuncelle();
    }

    private void modDugmesineTiklandi(String nesil) {
        if (seciliModSet.contains(nesil)) {
            if (seciliModSet.size() <= 2) {
                ArayuzYardimcisi.toast(this, getString(R.string.ag_widget_en_az_iki_mod));
                return;
            }
            seciliModSet.remove(nesil);
        } else {
            seciliModSet.add(nesil);
        }
        modButonlariniGuncelle();
    }

    private void modButonlariniGuncelle() {
        for (Button b : modButonlari) {
            String nesil = String.valueOf(b.getTag());
            boolean secili = seciliModSet.contains(nesil);
            int vurguRenk = AgNesliCozucu.nesilRengiAl(nesil);
            b.setText((secili ? "✓ " : "") + nesil);
            b.setTextColor(secili ? vurguRenk : UyumYardimcisi.renkAl(this, R.color.renk_yazi_ikincil));
            b.setTypeface(null, secili ? Typeface.BOLD : Typeface.NORMAL);
            secimArkaplaniUygula(b, secili, vurguRenk);
        }
    }

    private void simSecenekleriniDoldur() {
        if (simSecenekKapsayici == null) return;
        simSecenekKapsayici.removeAllViews();

        int gap8 = ArayuzYardimcisi.dpToPx(this, 8);
        AkisSatiriLayout simAkis = new AkisSatiriLayout(this);
        simAkis.setAralik(gap8, gap8);

        Button otoBtn = ArayuzYardimcisi.dugmeOlustur(
                this, getString(R.string.ag_widget_sim_otomatik_secenek), R.color.renk_yazi_ana, true
        );
        boolean otoSecili = (seciliSimSubId < 0);
        otoBtn.setText((otoSecili ? "✓ " : "") + getString(R.string.ag_widget_sim_otomatik_secenek));
        secimArkaplaniUygula(otoBtn, otoSecili, 0xFF00E5FF);
        otoBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                seciliSimSubId = AyarBankasi.AG_SIM_OTOMATIK;
                seciliSimSlot = -1;
                seciliSimEtiket = "";
                simSecenekleriniDoldur();
            }
        });
        simAkis.addView(otoBtn);

        boolean izinVar = CiftSimAgYardimcisi.telefonDurumuIzniVarMi(this);
        List<CiftSimAgYardimcisi.SimHattiBilgisi> hatlar = izinVar
                ? CiftSimAgYardimcisi.aktifSimHatlariniAl(this)
                : new ArrayList<CiftSimAgYardimcisi.SimHattiBilgisi>();

        boolean kayitliListede = false;
        for (final CiftSimAgYardimcisi.SimHattiBilgisi hat : hatlar) {
            boolean secili = (seciliSimSubId == hat.subId);
            if (secili) kayitliListede = true;
            String metin = (secili ? "✓ " : "") + hat.detayEtiketi();
            Button hatBtn = ArayuzYardimcisi.dugmeOlustur(this, metin, R.color.renk_yazi_ana, true);
            secimArkaplaniUygula(hatBtn, secili, 0xFF00E5FF);
            hatBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    seciliSimSubId = hat.subId;
                    seciliSimSlot = hat.slotIndex;
                    seciliSimEtiket = hat.kisaEtiket();
                    simSecenekleriniDoldur();
                }
            });
            simAkis.addView(hatBtn);
        }

        if (seciliSimSubId >= 0 && !kayitliListede) {
            String yedekEtiket = !seciliSimEtiket.isEmpty()
                    ? seciliSimEtiket
                    : (seciliSimSlot >= 0 ? "SIM " + (seciliSimSlot + 1) : "SIM #" + seciliSimSubId);
            Button kayitliBtn = ArayuzYardimcisi.dugmeOlustur(this, "✓ " + yedekEtiket, R.color.renk_vurgu, true);
            secimArkaplaniUygula(kayitliBtn, true, 0xFF00E5FF);
            simAkis.addView(kayitliBtn);
        }

        simSecenekKapsayici.addView(simAkis);

        if (!izinVar && Build.VERSION.SDK_INT >= 23) {
            Button izinBtn = ArayuzYardimcisi.dugmeOlustur(
                    this, getString(R.string.ag_widget_sim_algila_btn), R.color.renk_vurgu, true
            );
            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            btnLp.topMargin = gap8;
            izinBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Api23IzinYardimcisi.izinIste(
                            AgModuWidgetAyarActivity.this,
                            Manifest.permission.READ_PHONE_STATE,
                            IZIN_KODU_TELEFON
                    );
                }
            });
            simSecenekKapsayici.addView(izinBtn, btnLp);

            TextView izinNotu = new TextView(this);
            izinNotu.setText(R.string.ag_widget_sim_izin_aciklama);
            izinNotu.setTextColor(UyumYardimcisi.renkAl(this, R.color.renk_yazi_ikincil));
            izinNotu.setTextSize(11);
            LinearLayout.LayoutParams notLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            notLp.topMargin = ArayuzYardimcisi.dpToPx(this, 6);
            simSecenekKapsayici.addView(izinNotu, notLp);
        } else if (izinVar && hatlar.isEmpty()) {
            TextView yokNotu = new TextView(this);
            yokNotu.setText(R.string.ag_widget_sim_bulunamadi);
            yokNotu.setTextColor(UyumYardimcisi.renkAl(this, R.color.renk_yazi_ikincil));
            yokNotu.setTextSize(11);
            LinearLayout.LayoutParams yokLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            yokLp.topMargin = ArayuzYardimcisi.dpToPx(this, 6);
            simSecenekKapsayici.addView(yokNotu, yokLp);
        }
    }

    private void acilisHedefiGorunumunuGuncelle() {
        boolean standartSecili = !AyarBankasi.AG_ACILIS_RADYO_BILGISI.equals(seciliAcilisHedefi);
        dugmeAcilisStandart.setText((standartSecili ? "✓ " : "") + getString(R.string.ag_widget_acilis_standart));
        dugmeAcilisRadyo.setText((!standartSecili ? "✓ " : "") + getString(R.string.ag_widget_acilis_radyo));
        secimArkaplaniUygula(dugmeAcilisStandart, standartSecili, 0xFF00E5FF);
        secimArkaplaniUygula(dugmeAcilisRadyo, !standartSecili, 0xFF00E5FF);
    }

    private void ayarlariKaydetVeCik() {
        List<String> modListesi = new ArrayList<String>(seciliModSet);
        if (!AgNesliCozucu.seciliModlarGecerliMi(modListesi)) {
            ArayuzYardimcisi.toast(this, getString(R.string.ag_widget_en_az_iki_mod));
            return;
        }
        String csv = AgNesliCozucu.modListesiniCsvYap(modListesi);
        AyarBankasi.setAgWidgetModlari(this, duzenlenenWidgetId, csv);
        AyarBankasi.setAgWidgetSimSubId(this, duzenlenenWidgetId, seciliSimSubId);
        AyarBankasi.setAgWidgetSimSlot(this, duzenlenenWidgetId, seciliSimSlot);
        AyarBankasi.setAgWidgetSimEtiketi(this, duzenlenenWidgetId, seciliSimEtiket);
        AyarBankasi.setAgWidgetAcilisHedefi(this, duzenlenenWidgetId, seciliAcilisHedefi);
        AyarBankasi.setAgWidgetIpucuAcik(
                this,
                duzenlenenWidgetId,
                onayIpucuGoster == null || onayIpucuGoster.isChecked()
        );

        AgModuWidgetTemelSaglayici.tumAgWidgetlariniGuncelle(this);
        ArayuzYardimcisi.toast(this, getString(R.string.ag_widget_kaydedildi));

        if (sistemConfigureModu && duzenlenenWidgetId > 0) {
            Intent sonuc = new Intent();
            sonuc.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, duzenlenenWidgetId);
            setResult(RESULT_OK, sonuc);
        }
        finish();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == IZIN_KODU_TELEFON) {
            boolean verildi = grantResults != null
                    && grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED;
            if (!verildi) {
                ArayuzYardimcisi.toastUzun(this, getString(R.string.ag_widget_sim_izin_reddedildi));
            }
            simSecenekleriniDoldur();
        }
    }

    private LinearLayout kartOlustur(int icBosluk, int altBosluk) {
        LinearLayout kart = new LinearLayout(this);
        kart.setOrientation(LinearLayout.VERTICAL);
        kart.setBackgroundResource(R.drawable.kart_arkaplan);
        kart.setPadding(icBosluk, icBosluk, icBosluk, icBosluk);
        return kart;
    }

    private LinearLayout.LayoutParams kartLp(int altBosluk) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = altBosluk;
        return lp;
    }

    private TextView bolumBasligiOlustur(String metin) {
        TextView tv = new TextView(this);
        tv.setText(metin);
        tv.setTextColor(UyumYardimcisi.renkAl(this, R.color.renk_vurgu));
        tv.setTextSize(14);
        tv.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = ArayuzYardimcisi.dpToPx(this, 8);
        tv.setLayoutParams(lp);
        return tv;
    }

    private void secimArkaplaniUygula(Button btn, boolean secili, int vurguRenk) {
        if (btn == null) return;
        if (!secili) {
            btn.setBackgroundResource(R.drawable.kart_arkaplan);
            return;
        }
        GradientDrawable gd = UyumYardimcisi.yuvarlakArkaplanOlustur(
                this, (0x33 << 24) | (vurguRenk & 0x00FFFFFF), vurguRenk, 1, 14);
        UyumYardimcisi.arkaplanUygula(btn, gd);
    }

    @TargetApi(23)
    private static final class Api23IzinYardimcisi {
        static void izinIste(Activity activity, String izin, int kod) {
            activity.requestPermissions(new String[]{izin}, kod);
        }
    }
}
