package com.vezir.launcher.arayuz;

import com.vezir.launcher.AnaEkranActivity;
import com.vezir.launcher.depo.AyarBankasi;
import com.vezir.launcher.yardimci.CekmeceSiralamasi;
import com.vezir.launcher.yardimci.DockArkaPlanYoneticisi;
import com.vezir.launcher.sistem.GuvenliAlanYoneticisi;
import com.vezir.launcher.sistem.KlasorSimgeUretici;
import com.vezir.launcher.depo.MasaustuModelDeposu;
import com.vezir.launcher.R;
import com.vezir.launcher.SayfaliMasaustuGorunumu;
import com.vezir.launcher.yardimci.UyumYardimcisi;




import android.app.Dialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

/**
 * Tam Ekran - Canlı Düzen Stüdyosu (Masaüstü, Çekmece ve Alt Bar / Dock)
 * Tüm görsel yerleşim, ızgara, simge boyutu, saydamlık, dock stili ve sıralama ayarlarını
 * tek bir yüzen pencerede canlı önizlemeyle yönetir.
 */
public class IzgaraKalibratoru {

    public static final int MOD_MASAUSTU = 0;
    public static final int MOD_CEKMECE = 1;
    public static final int MOD_DOCK = 2;
    public static final int MOD_GUVENLI_ALAN = 3;

    private static final String[] DOLGU_ISIMLERI = new String[]{
        "Dar (Tam Kenar)",
        "Standart",
        "Geniş (Ferah)"
    };

    public static String[] getDolguIsimleri(android.content.Context context) {
        return ArayuzYardimcisi.kaynakDizisi(context, DOLGU_ISIMLERI,
                R.string.secenek_dolgu_dar,
                R.string.secenek_dolgu_standart,
                R.string.secenek_dolgu_genis);
    }

    private interface PolimorfikSliderHedef {
        void onProgress(int mod, int progress);
        void onAdim(int mod, int yon);
    }

    private static void baglaPolimorfikSlider(
            SeekBar seekBar,
            Button eksi,
            Button arti,
            final int[] aktifMod,
            final Runnable guncelleArayuz,
            final PolimorfikSliderHedef hedef) {
        if (seekBar != null) {
            seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                    if (fromUser) {
                        hedef.onProgress(aktifMod[0], progress);
                        guncelleArayuz.run();
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar sb) {}
                @Override public void onStopTrackingTouch(SeekBar sb) {}
            });
        }
        if (eksi != null) {
            eksi.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { hedef.onAdim(aktifMod[0], -1); }
            });
        }
        if (arti != null) {
            arti.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { hedef.onAdim(aktifMod[0], 1); }
            });
        }
    }

    private static void adimla(int[] arr, int adim, int min, int max, Runnable onChange) {
        int yeni = arr[0] + adim;
        if (yeni >= min && yeni <= max) {
            arr[0] = yeni;
            if (onChange != null) onChange.run();
        }
    }

    public static void goster(final AnaEkranActivity aktivite, final int baslangicModu) {
        if (aktivite == null || aktivite.isFinishing()) return;

        final SharedPreferences sp = AyarBankasi.getAyarlar(aktivite);

        // Başlangıç değerleri (İptal durumunda geri döndürmek için)
        final int basMasaustuSutun = AyarBankasi.getMasaustuSutun(aktivite);
        final int basMasaustuSatir = AyarBankasi.getMasaustuSatir(aktivite);
        final int basCekmeceSutun = AyarBankasi.getCekmeceSutun(aktivite);
        final int basCekmeceSatir = AyarBankasi.getCekmeceSatir(aktivite);
        final int basMasaustuSimge = AyarBankasi.getMasaustuSimgeBoyutu(aktivite);
        final int basCekmeceSimge = AyarBankasi.getCekmeceSimgeBoyutu(aktivite);
        final int basDockSimge = AyarBankasi.getDockSimgeBoyutu(aktivite);
        final int basDockYukseklik = AyarBankasi.getDockYuksekligi(aktivite);
        final int basDockYuva = AyarBankasi.getDockSimgeSayisi(aktivite);
        final boolean basDockKaydirilabilir = AyarBankasi.isDockKaydirilabilir(aktivite);
        final int basDockStil = DockArkaPlanYoneticisi.getDockStili(aktivite);
        final boolean basDockGorunur = AyarBankasi.isDockGorunur(aktivite);

        final boolean basEtiketGoster = AyarBankasi.isEtiketlerGoster(aktivite);
        final int basMasaustuDolgu = AyarBankasi.getInt(aktivite, AyarBankasi.PREF_MASAUSTU_DOLGU, 1);
        final int basKlasorSekli = KlasorSimgeUretici.getKlasorSekli(aktivite);
        final int basGecisEfekti = AyarBankasi.getInt(aktivite, AyarBankasi.PREF_GECIS_EFEKTI, SayfaliMasaustuGorunumu.EFEKT_STANDART);
        final int basSaydamlik = AyarBankasi.getCekmeceSaydamlik(aktivite);
        final boolean basSikKullanilanlar = AyarBankasi.getBoolean(aktivite, AyarBankasi.PREF_SIK_KULLANILANLAR_MODU, true);
        final boolean basCekmeceSekmeleri = AyarBankasi.isCekmeceSekmeleriGoster(aktivite);
        final int basSiralama = CekmeceSiralamasi.getSiralamaTuru(aktivite);
        final int basGuvenliSol = GuvenliAlanYoneticisi.getSol(aktivite);
        final int basGuvenliUst = GuvenliAlanYoneticisi.getUst(aktivite);
        final int basGuvenliSag = GuvenliAlanYoneticisi.getSag(aktivite);
        final int basGuvenliAlt = GuvenliAlanYoneticisi.getAlt(aktivite);

        // Düzenlenebilir anlık durumlar
        final int[] mSutun = new int[]{basMasaustuSutun};
        final int[] mSatir = new int[]{basMasaustuSatir};
        final int[] cSutun = new int[]{basCekmeceSutun};
        final int[] cSatir = new int[]{basCekmeceSatir};
        final int[] mSimge = new int[]{basMasaustuSimge};
        final int[] cSimge = new int[]{basCekmeceSimge};
        final int[] dSimge = new int[]{basDockSimge};
        final int[] dYukseklik = new int[]{basDockYukseklik};
        final int[] dYuva = new int[]{basDockYuva};
        final boolean[] dKaydirilabilir = new boolean[]{basDockKaydirilabilir};
        final int[] dStil = new int[]{basDockStil};
        final boolean[] dGorunur = new boolean[]{basDockGorunur};

        final boolean[] etiketGoster = new boolean[]{basEtiketGoster};
        final int[] masaustuDolgu = new int[]{basMasaustuDolgu};
        final int[] klasorSekli = new int[]{basKlasorSekli};
        final int[] gecisEfekti = new int[]{basGecisEfekti};
        final int[] saydamlik = new int[]{basSaydamlik};
        final boolean[] sikKullanilanlar = new boolean[]{basSikKullanilanlar};
        final boolean[] cekmeceSekmeleri = new boolean[]{basCekmeceSekmeleri};
        final int[] siralama = new int[]{basSiralama};
        final int[] gSol = new int[]{basGuvenliSol};
        final int[] gUst = new int[]{basGuvenliUst};
        final int[] gSag = new int[]{basGuvenliSag};
        final int[] gAlt = new int[]{basGuvenliAlt};

        final int[] aktifMod = new int[]{baslangicModu};
        final boolean[] kilavuzAcik = new boolean[]{true};

        final Dialog dialog = new Dialog(aktivite);
        dialog.setContentView(R.layout.diyalog_izgara_kalibrasyonu);
        ArayuzYardimcisi.kalibratorPenceresiAyarla(dialog, ArayuzYardimcisi.isKalibratorKonumAltta(), 0.08f);

        // Konum Butonu (Üste / Alta Taşı)
        final Button dugmeKonum = (Button) dialog.findViewById(R.id.dugme_konum);
        ArayuzYardimcisi.baglaKalibratorKonumDugmesi(dialog, dugmeKonum);

        // 4 Sekme
        final Button dugmeSekmeMasaustu = (Button) dialog.findViewById(R.id.dugme_sekme_masaustu);
        final Button dugmeSekmeCekmece = (Button) dialog.findViewById(R.id.dugme_sekme_cekmece);
        final Button dugmeSekmeDock = (Button) dialog.findViewById(R.id.dugme_sekme_dock);
        final Button dugmeSekmeGuvenliAlan = (Button) dialog.findViewById(R.id.dugme_sekme_guvenli_alan);
        final LinearLayout grupOrtakSliderlar = (LinearLayout) dialog.findViewById(R.id.grup_ortak_sliderlar);

        // Ortak / Polimorfik 3 Slider
        final TextView yaziSatir = (TextView) dialog.findViewById(R.id.yazi_etiket_satir);
        final SeekBar seekSatir = (SeekBar) dialog.findViewById(R.id.seekbar_satir);
        final Button dugmeSatirEksi = (Button) dialog.findViewById(R.id.dugme_satir_eksi);
        final Button dugmeSatirArti = (Button) dialog.findViewById(R.id.dugme_satir_arti);

        final TextView yaziSutun = (TextView) dialog.findViewById(R.id.yazi_etiket_sutun);
        final SeekBar seekSutun = (SeekBar) dialog.findViewById(R.id.seekbar_sutun);
        final Button dugmeSutunEksi = (Button) dialog.findViewById(R.id.dugme_sutun_eksi);
        final Button dugmeSutunArti = (Button) dialog.findViewById(R.id.dugme_sutun_arti);

        final TextView yaziSimge = (TextView) dialog.findViewById(R.id.yazi_etiket_simge_boyutu);
        final SeekBar seekSimge = (SeekBar) dialog.findViewById(R.id.seekbar_simge_boyutu);
        final Button dugmeSimgeEksi = (Button) dialog.findViewById(R.id.dugme_simge_eksi);
        final Button dugmeSimgeArti = (Button) dialog.findViewById(R.id.dugme_simge_arti);

        // Sekmeye Özel Gruplar
        final LinearLayout grupMasaustu = (LinearLayout) dialog.findViewById(R.id.grup_ek_masaustu);
        final LinearLayout grupCekmece = (LinearLayout) dialog.findViewById(R.id.grup_ek_cekmece);
        final LinearLayout grupDock = (LinearLayout) dialog.findViewById(R.id.grup_ek_dock);
        final LinearLayout grupGuvenliAlan = (LinearLayout) dialog.findViewById(R.id.grup_ek_guvenli_alan);

        // Masaüstü Ek Kontrolleri
        final Button dugmeKilavuz = (Button) dialog.findViewById(R.id.dugme_kilavuz);
        final Button dugmeEtiket = (Button) dialog.findViewById(R.id.dugme_etiket_goster_canli);
        final Button dugmeDolgu = (Button) dialog.findViewById(R.id.dugme_masaustu_dolgu_canli);
        final Button dugmeKlasorSekli = (Button) dialog.findViewById(R.id.dugme_klasor_sekli_canli);
        final Button dugmeGecisEfekti = (Button) dialog.findViewById(R.id.dugme_gecis_efekti_canli);

        // Çekmece Ek Kontrolleri
        final TextView yaziSaydamlik = (TextView) dialog.findViewById(R.id.yazi_etiket_saydamlik);
        final SeekBar seekSaydamlik = (SeekBar) dialog.findViewById(R.id.seekbar_saydamlik);
        final Button dugmeSaydamlikEksi = (Button) dialog.findViewById(R.id.dugme_saydamlik_eksi);
        final Button dugmeSaydamlikArti = (Button) dialog.findViewById(R.id.dugme_saydamlik_arti);
        final Button dugmeKilavuzCekmece = (Button) dialog.findViewById(R.id.dugme_kilavuz_cekmece);
        final Button dugmeSikKullanilanlar = (Button) dialog.findViewById(R.id.dugme_sik_kullanilanlar_canli);
        final Button dugmeCekmeceSekmeleri = (Button) dialog.findViewById(R.id.dugme_cekmece_sekmeleri_canli);
        final Button dugmeSiralama = (Button) dialog.findViewById(R.id.dugme_siralama_canli);

        // Alt Bar Ek Kontrolleri
        final Button dugmeDockKaydir = (Button) dialog.findViewById(R.id.dugme_dock_kaydirilabilir_canli);
        final Button dugmeDockStili = (Button) dialog.findViewById(R.id.dugme_dock_stili_canli);
        final Button dugmeDockGorunur = (Button) dialog.findViewById(R.id.dugme_dock_gorunur_canli);

        // Güvenli Alan Ek Kontrolleri
        final TextView yaziUst = (TextView) dialog.findViewById(R.id.yazi_etiket_ust);
        final SeekBar seekUst = (SeekBar) dialog.findViewById(R.id.seekbar_ust);
        final Button dugmeUstEksi = (Button) dialog.findViewById(R.id.dugme_ust_eksi);
        final Button dugmeUstArti = (Button) dialog.findViewById(R.id.dugme_ust_arti);

        final TextView yaziAlt = (TextView) dialog.findViewById(R.id.yazi_etiket_alt);
        final SeekBar seekAlt = (SeekBar) dialog.findViewById(R.id.seekbar_alt);
        final Button dugmeAltEksi = (Button) dialog.findViewById(R.id.dugme_alt_eksi);
        final Button dugmeAltArti = (Button) dialog.findViewById(R.id.dugme_alt_arti);

        final TextView yaziSol = (TextView) dialog.findViewById(R.id.yazi_etiket_sol);
        final SeekBar seekSol = (SeekBar) dialog.findViewById(R.id.seekbar_sol);
        final Button dugmeSolEksi = (Button) dialog.findViewById(R.id.dugme_sol_eksi);
        final Button dugmeSolArti = (Button) dialog.findViewById(R.id.dugme_sol_arti);

        final TextView yaziSag = (TextView) dialog.findViewById(R.id.yazi_etiket_sag);
        final SeekBar seekSag = (SeekBar) dialog.findViewById(R.id.seekbar_sag);
        final Button dugmeSagEksi = (Button) dialog.findViewById(R.id.dugme_sag_eksi);
        final Button dugmeSagArti = (Button) dialog.findViewById(R.id.dugme_sag_arti);

        // Arayüzü ve Canlı Önizlemeyi Güncelleyen Yardımcı
        final Runnable guncelleArayuz = new Runnable() {
            @Override
            public void run() {
                int mod = aktifMod[0];
                boolean masaustuMu = (mod == MOD_MASAUSTU);
                boolean cekmeceMi = (mod == MOD_CEKMECE);
                boolean dockMu = (mod == MOD_DOCK);
                boolean guvenliAlanMi = (mod == MOD_GUVENLI_ALAN);

                // Sekme renkleri
                if (dugmeSekmeMasaustu != null) dugmeSekmeMasaustu.setTextColor(masaustuMu ? 0xFF00E5FF : 0xFF888888);
                if (dugmeSekmeCekmece != null) dugmeSekmeCekmece.setTextColor(cekmeceMi ? 0xFF00E5FF : 0xFF888888);
                if (dugmeSekmeDock != null) dugmeSekmeDock.setTextColor(dockMu ? 0xFF00E5FF : 0xFF888888);
                if (dugmeSekmeGuvenliAlan != null) dugmeSekmeGuvenliAlan.setTextColor(guvenliAlanMi ? 0xFF00E5FF : 0xFF888888);

                // Grup görünürlükleri
                if (grupOrtakSliderlar != null) grupOrtakSliderlar.setVisibility(guvenliAlanMi ? View.GONE : View.VISIBLE);
                if (grupMasaustu != null) grupMasaustu.setVisibility(masaustuMu ? View.VISIBLE : View.GONE);
                if (grupCekmece != null) grupCekmece.setVisibility(cekmeceMi ? View.VISIBLE : View.GONE);
                if (grupDock != null) grupDock.setVisibility(dockMu ? View.VISIBLE : View.GONE);
                if (grupGuvenliAlan != null) grupGuvenliAlan.setVisibility(guvenliAlanMi ? View.VISIBLE : View.GONE);

                if (guvenliAlanMi) {
                    if (yaziUst != null) yaziUst.setText(aktivite.getString(R.string.guvenli_ust_bosluk, gUst[0]));
                    if (yaziAlt != null) yaziAlt.setText(aktivite.getString(R.string.guvenli_alt_bosluk, gAlt[0]));
                    if (yaziSol != null) yaziSol.setText(aktivite.getString(R.string.guvenli_sol_bosluk, gSol[0]));
                    if (yaziSag != null) yaziSag.setText(aktivite.getString(R.string.guvenli_sag_bosluk, gSag[0]));
                    if (seekUst != null && seekUst.getProgress() != gUst[0]) seekUst.setProgress(gUst[0]);
                    if (seekAlt != null && seekAlt.getProgress() != gAlt[0]) seekAlt.setProgress(gAlt[0]);
                    if (seekSol != null && seekSol.getProgress() != gSol[0]) seekSol.setProgress(gSol[0]);
                    if (seekSag != null && seekSag.getProgress() != gSag[0]) seekSag.setProgress(gSag[0]);
                    GuvenliAlanYoneticisi.uygulaPiksel(aktivite, gSol[0], gUst[0], gSag[0], gAlt[0]);
                    aktivite.guvenliAlanKilavuzunuGoster(gSol[0], gUst[0], gSag[0], gAlt[0]);
                    aktivite.guvenliAlanKilavuzunuGuncelle(gSol[0], gUst[0], gSag[0], gAlt[0]);
                    return;
                }
                aktivite.guvenliAlanKilavuzunuGizle();

                if (dockMu) {
                    // Alt Bar (Dock) slider değerleri
                    if (yaziSatir != null) yaziSatir.setText(aktivite.getString(R.string.izgara_dock_yukseklik, dYukseklik[0]));
                    if (yaziSutun != null) yaziSutun.setText(aktivite.getString(R.string.izgara_dock_yuva, dYuva[0]));
                    if (yaziSimge != null) yaziSimge.setText(aktivite.getString(R.string.izgara_dock_simge_boyut, dSimge[0]));

                    if (seekSatir != null) {
                        if (seekSatir.getMax() != 48) seekSatir.setMax(48);
                        if (seekSatir.getProgress() != (dYukseklik[0] - 48)) seekSatir.setProgress(dYukseklik[0] - 48);
                    }
                    if (seekSutun != null) {
                        if (seekSutun.getMax() != 8) seekSutun.setMax(8);
                        if (seekSutun.getProgress() != (dYuva[0] - 1)) seekSutun.setProgress(dYuva[0] - 1);
                    }
                    if (seekSimge != null && seekSimge.getProgress() != (dSimge[0] - 50)) {
                        seekSimge.setProgress(dSimge[0] - 50);
                    }

                    if (dugmeDockKaydir != null) {
                        dugmeDockKaydir.setText(aktivite.getString(dKaydirilabilir[0]
                                ? R.string.izgara_dock_kaydir_acik : R.string.izgara_dock_kaydir_kapali));
                        dugmeDockKaydir.setTextColor(UyumYardimcisi.renkAl(aktivite,
                                dKaydirilabilir[0] ? R.color.renk_vurgu : R.color.renk_uyari_turuncu));
                    }
                    if (dugmeDockStili != null) {
                        String[] dStiller = DockArkaPlanYoneticisi.getStilIsimleri(aktivite);
                        String stilAdi = dStiller[Math.max(0, Math.min(dStiller.length - 1, dStil[0]))];
                        dugmeDockStili.setText(aktivite.getString(R.string.izgara_dock_stili, stilAdi));
                    }
                    if (dugmeDockGorunur != null) {
                        dugmeDockGorunur.setText(aktivite.getString(dGorunur[0]
                                ? R.string.izgara_dock_gorunur : R.string.izgara_dock_gizli));
                        dugmeDockGorunur.setTextColor(UyumYardimcisi.renkAl(aktivite,
                                dGorunur[0] ? R.color.renk_basari_yesil : R.color.renk_tehlike_kirmizi));
                    }

                    aktivite.canliDockGorunurlukGuncelle(dGorunur[0]);
                    aktivite.canliDockStiliGuncelle(dStil[0]);
                    aktivite.canliDockStudiouGuncelle(dYukseklik[0], dSimge[0], dYuva[0], dKaydirilabilir[0]);
                } else {
                    // Masaüstü veya Çekmece slider değerleri
                    int anlikSatir = masaustuMu ? mSatir[0] : cSatir[0];
                    int anlikSutun = masaustuMu ? mSutun[0] : cSutun[0];
                    int anlikSimge = masaustuMu ? mSimge[0] : cSimge[0];

                    if (yaziSatir != null) yaziSatir.setText(aktivite.getString(R.string.izgara_satir_sayisi, anlikSatir));
                    if (yaziSutun != null) yaziSutun.setText(aktivite.getString(R.string.izgara_sutun_sayisi, anlikSutun));
                    if (yaziSimge != null) {
                        yaziSimge.setText(aktivite.getString(masaustuMu
                                ? R.string.izgara_masaustu_simge_boyut : R.string.izgara_cekmece_simge_boyut, anlikSimge));
                    }

                    if (seekSatir != null) {
                        if (seekSatir.getMax() != 9) seekSatir.setMax(9);
                        if (seekSatir.getProgress() != (anlikSatir - 3)) seekSatir.setProgress(anlikSatir - 3);
                    }
                    if (seekSutun != null) {
                        if (seekSutun.getMax() != 9) seekSutun.setMax(9);
                        if (seekSutun.getProgress() != (anlikSutun - 3)) seekSutun.setProgress(anlikSutun - 3);
                    }
                    if (seekSimge != null && seekSimge.getProgress() != (anlikSimge - 50)) {
                        seekSimge.setProgress(anlikSimge - 50);
                    }

                    String kilavuzMetin = aktivite.getString(kilavuzAcik[0]
                            ? R.string.izgara_kilavuz_acik : R.string.izgara_kilavuz_kapali);
                    int kilavuzRenk = UyumYardimcisi.renkAl(aktivite,
                            kilavuzAcik[0] ? R.color.renk_vurgu : R.color.renk_yazi_ikincil);
                    if (dugmeKilavuz != null) {
                        dugmeKilavuz.setText(kilavuzMetin);
                        dugmeKilavuz.setTextColor(kilavuzRenk);
                    }
                    if (dugmeKilavuzCekmece != null) {
                        dugmeKilavuzCekmece.setText(kilavuzMetin);
                        dugmeKilavuzCekmece.setTextColor(kilavuzRenk);
                    }

                    if (masaustuMu) {
                        if (dugmeEtiket != null) {
                            dugmeEtiket.setText(aktivite.getString(etiketGoster[0]
                                    ? R.string.izgara_simge_yazi_acik : R.string.izgara_simge_yazi_kapali));
                        }
                        if (dugmeDolgu != null) {
                            String[] dolguIsimleri = getDolguIsimleri(aktivite);
                            dugmeDolgu.setText(aktivite.getString(R.string.izgara_kenar_boslugu,
                                    dolguIsimleri[Math.max(0, Math.min(2, masaustuDolgu[0]))]));
                        }
                        if (dugmeKlasorSekli != null) {
                            String[] kSekiller = KlasorSimgeUretici.getSekilIsimleri(aktivite);
                            String ksAdi = kSekiller[Math.max(0, Math.min(kSekiller.length - 1, klasorSekli[0]))];
                            dugmeKlasorSekli.setText(aktivite.getString(R.string.izgara_klasor_sekli, ksAdi));
                        }
                        if (dugmeGecisEfekti != null) {
                            String[] efektler = SayfaliMasaustuGorunumu.getEfektIsimleri(aktivite);
                            String geAdi = efektler[Math.max(0, Math.min(efektler.length - 1, gecisEfekti[0]))];
                            dugmeGecisEfekti.setText(aktivite.getString(R.string.izgara_gecis_efekti, geAdi));
                        }

                        aktivite.masaustuIzgaraGuncelle(mSutun[0], mSatir[0], kilavuzAcik[0]);
                        aktivite.canliMasaustuSimgeBoyutuGuncelle(mSimge[0]);
                        aktivite.canliMasaustuDolguGuncelle(masaustuDolgu[0]);
                        aktivite.canliEtiketGosterGuncelle(etiketGoster[0]);
                    } else {
                        if (yaziSaydamlik != null) yaziSaydamlik.setText(aktivite.getString(R.string.izgara_cekmece_seffaflik, saydamlik[0]));
                        if (seekSaydamlik != null && seekSaydamlik.getProgress() != saydamlik[0]) {
                            seekSaydamlik.setProgress(saydamlik[0]);
                        }
                        if (dugmeSikKullanilanlar != null) {
                            dugmeSikKullanilanlar.setText(aktivite.getString(sikKullanilanlar[0]
                                    ? R.string.izgara_sik_kullanilanlar_acik : R.string.izgara_sik_kullanilanlar_kapali));
                        }
                        if (dugmeCekmeceSekmeleri != null) {
                            dugmeCekmeceSekmeleri.setText(aktivite.getString(cekmeceSekmeleri[0]
                                    ? R.string.izgara_cekmece_sekmeler_gorunur : R.string.izgara_cekmece_sekmeler_gizli));
                        }
                        if (dugmeSiralama != null) {
                            String[] siralar = CekmeceSiralamasi.getSiralamaIsimleri(aktivite);
                            String sirAdi = siralar[Math.max(0, Math.min(siralar.length - 1, siralama[0]))];
                            dugmeSiralama.setText(aktivite.getString(R.string.izgara_siralama, sirAdi));
                        }

                        aktivite.cekmeceIzgaraGuncelle(cSutun[0], cSatir[0], kilavuzAcik[0]);
                        aktivite.canliCekmeceSimgeBoyutuGuncelle(cSimge[0]);
                        aktivite.canliCekmeceSaydamlikGuncelle(saydamlik[0]);
                        aktivite.canliSikKullanilanlarGuncelle(sikKullanilanlar[0]);
                        aktivite.canliCekmeceSekmeleriGuncelle(cekmeceSekmeleri[0]);
                    }
                }
            }
        };

        // Sekme Geçişleri
        if (dugmeSekmeMasaustu != null) {
            dugmeSekmeMasaustu.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    aktifMod[0] = MOD_MASAUSTU;
                    aktivite.cekmeceyiKapat();
                    guncelleArayuz.run();
                }
            });
        }
        if (dugmeSekmeCekmece != null) {
            dugmeSekmeCekmece.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    aktifMod[0] = MOD_CEKMECE;
                    aktivite.cekmeceyiAc();
                    guncelleArayuz.run();
                }
            });
        }
        if (dugmeSekmeDock != null) {
            dugmeSekmeDock.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    aktifMod[0] = MOD_DOCK;
                    aktivite.cekmeceyiKapat();
                    guncelleArayuz.run();
                }
            });
        }
        if (dugmeSekmeGuvenliAlan != null) {
            dugmeSekmeGuvenliAlan.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    aktifMod[0] = MOD_GUVENLI_ALAN;
                    aktivite.cekmeceyiKapat();
                    guncelleArayuz.run();
                }
            });
        }

        // Güvenli Alan Adımlayıcıları
        ArayuzYardimcisi.baglaAyarAdimlayici(seekUst, dugmeUstEksi, dugmeUstArti, gUst, 0, 120, guncelleArayuz);
        ArayuzYardimcisi.baglaAyarAdimlayici(seekAlt, dugmeAltEksi, dugmeAltArti, gAlt, 0, 120, guncelleArayuz);
        ArayuzYardimcisi.baglaAyarAdimlayici(seekSol, dugmeSolEksi, dugmeSolArti, gSol, 0, 100, guncelleArayuz);
        ArayuzYardimcisi.baglaAyarAdimlayici(seekSag, dugmeSagEksi, dugmeSagArti, gSag, 0, 100, guncelleArayuz);

        // Slider 1 Dinleyicileri (Satır 3-12 veya Dock Yükseklik 48-96 dp)
        baglaPolimorfikSlider(seekSatir, dugmeSatirEksi, dugmeSatirArti, aktifMod, guncelleArayuz, new PolimorfikSliderHedef() {
            @Override
            public void onProgress(int mod, int progress) {
                if (mod == MOD_DOCK) dYukseklik[0] = progress + 48;
                else if (mod == MOD_MASAUSTU) mSatir[0] = progress + 3;
                else cSatir[0] = progress + 3;
            }
            @Override
            public void onAdim(int mod, int yon) {
                if (mod == MOD_DOCK) adimla(dYukseklik, yon * 2, 48, 96, guncelleArayuz);
                else adimla(mod == MOD_MASAUSTU ? mSatir : cSatir, yon, 3, 12, guncelleArayuz);
            }
        });

        // Slider 2 Dinleyicileri (Sütun 3-12 veya Dock Yuva Sayısı 1-9)
        baglaPolimorfikSlider(seekSutun, dugmeSutunEksi, dugmeSutunArti, aktifMod, guncelleArayuz, new PolimorfikSliderHedef() {
            @Override
            public void onProgress(int mod, int progress) {
                if (mod == MOD_DOCK) dYuva[0] = progress + 1;
                else if (mod == MOD_MASAUSTU) mSutun[0] = progress + 3;
                else cSutun[0] = progress + 3;
            }
            @Override
            public void onAdim(int mod, int yon) {
                if (mod == MOD_DOCK) adimla(dYuva, yon, 1, 9, guncelleArayuz);
                else adimla(mod == MOD_MASAUSTU ? mSutun : cSutun, yon, 3, 12, guncelleArayuz);
            }
        });

        // Slider 3 Dinleyicileri (Simge Büyüklüğü %50 - %150)
        baglaPolimorfikSlider(seekSimge, dugmeSimgeEksi, dugmeSimgeArti, aktifMod, guncelleArayuz, new PolimorfikSliderHedef() {
            private int[] hedefDizi(int mod) {
                return (mod == MOD_MASAUSTU) ? mSimge : (mod == MOD_CEKMECE ? cSimge : dSimge);
            }
            @Override
            public void onProgress(int mod, int progress) {
                hedefDizi(mod)[0] = progress + 50;
            }
            @Override
            public void onAdim(int mod, int yon) {
                adimla(hedefDizi(mod), yon * 5, 50, 150, guncelleArayuz);
            }
        });

        // Kılavuz Çizgileri (Masaüstü ve Çekmece)
        View.OnClickListener kilavuzTikla = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                kilavuzAcik[0] = !kilavuzAcik[0];
                guncelleArayuz.run();
            }
        };
        if (dugmeKilavuz != null) dugmeKilavuz.setOnClickListener(kilavuzTikla);
        if (dugmeKilavuzCekmece != null) dugmeKilavuzCekmece.setOnClickListener(kilavuzTikla);

        // Masaüstü Ek Butonlar
        if (dugmeEtiket != null) {
            dugmeEtiket.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    etiketGoster[0] = !etiketGoster[0];
                    guncelleArayuz.run();
                }
            });
        }
        if (dugmeDolgu != null) {
            dugmeDolgu.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    masaustuDolgu[0] = (masaustuDolgu[0] + 1) % 3;
                    guncelleArayuz.run();
                }
            });
        }
        if (dugmeKlasorSekli != null) {
            dugmeKlasorSekli.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    klasorSekli[0] = (klasorSekli[0] + 1) % KlasorSimgeUretici.SEKIL_ISIMLERI.length;
                    aktivite.canliKlasorSekliGuncelle(klasorSekli[0]);
                    guncelleArayuz.run();
                }
            });
        }
        if (dugmeGecisEfekti != null) {
            dugmeGecisEfekti.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    gecisEfekti[0] = (gecisEfekti[0] + 1) % SayfaliMasaustuGorunumu.EFEKT_ISIMLERI.length;
                    aktivite.canliGecisEfektiGuncelle(gecisEfekti[0]);
                    guncelleArayuz.run();
                }
            });
        }

        // Çekmece Ek Kontrolleri
        ArayuzYardimcisi.baglaAyarAdimlayici(
                seekSaydamlik, dugmeSaydamlikEksi, dugmeSaydamlikArti,
                saydamlik, 0, 100, 5, guncelleArayuz);
        if (dugmeSikKullanilanlar != null) {
            dugmeSikKullanilanlar.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    sikKullanilanlar[0] = !sikKullanilanlar[0];
                    aktivite.canliSikKullanilanlarGuncelle(sikKullanilanlar[0]);
                    guncelleArayuz.run();
                }
            });
        }
        if (dugmeCekmeceSekmeleri != null) {
            dugmeCekmeceSekmeleri.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    cekmeceSekmeleri[0] = !cekmeceSekmeleri[0];
                    aktivite.canliCekmeceSekmeleriGuncelle(cekmeceSekmeleri[0]);
                    guncelleArayuz.run();
                }
            });
        }
        if (dugmeSiralama != null) {
            dugmeSiralama.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    siralama[0] = (siralama[0] + 1) % CekmeceSiralamasi.SIRALAMA_ISIMLERI.length;
                    aktivite.canliSiralamaGuncelle(siralama[0]);
                    guncelleArayuz.run();
                }
            });
        }

        // Alt Bar Ek Kontrolleri
        if (dugmeDockKaydir != null) {
            dugmeDockKaydir.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dKaydirilabilir[0] = !dKaydirilabilir[0];
                    guncelleArayuz.run();
                }
            });
        }
        if (dugmeDockStili != null) {
            dugmeDockStili.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dStil[0] = (dStil[0] + 1) % DockArkaPlanYoneticisi.STIL_ISIMLERI.length;
                    guncelleArayuz.run();
                }
            });
        }
        if (dugmeDockGorunur != null) {
            dugmeDockGorunur.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dGorunur[0] = !dGorunur[0];
                    guncelleArayuz.run();
                }
            });
        }

        // Sıfırla (Aktif sekmenin varsayılanlarına döndürür)
        Button dugmeSifirla = (Button) dialog.findViewById(R.id.dugme_sifirla);
        if (dugmeSifirla != null) {
            dugmeSifirla.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (aktifMod[0] == MOD_MASAUSTU) {
                        mSutun[0] = 4; mSatir[0] = 6; mSimge[0] = 100;
                        etiketGoster[0] = true; masaustuDolgu[0] = 1;
                        klasorSekli[0] = KlasorSimgeUretici.SEKIL_YUVARLATILMIS;
                        gecisEfekti[0] = SayfaliMasaustuGorunumu.EFEKT_STANDART;
                        aktivite.canliKlasorSekliGuncelle(klasorSekli[0]);
                        aktivite.canliGecisEfektiGuncelle(gecisEfekti[0]);
                    } else if (aktifMod[0] == MOD_CEKMECE) {
                        cSutun[0] = 4; cSatir[0] = 6; cSimge[0] = 100;
                        saydamlik[0] = 95; sikKullanilanlar[0] = true;
                        cekmeceSekmeleri[0] = true;
                        siralama[0] = CekmeceSiralamasi.SIRALAMA_A_TO_Z;
                        aktivite.canliSikKullanilanlarGuncelle(sikKullanilanlar[0]);
                        aktivite.canliCekmeceSekmeleriGuncelle(cekmeceSekmeleri[0]);
                        aktivite.canliSiralamaGuncelle(siralama[0]);
                    } else if (aktifMod[0] == MOD_GUVENLI_ALAN) {
                        gSol[0] = 0; gUst[0] = 0; gSag[0] = 0; gAlt[0] = 0;
                        if (seekUst != null) seekUst.setProgress(0);
                        if (seekAlt != null) seekAlt.setProgress(0);
                        if (seekSol != null) seekSol.setProgress(0);
                        if (seekSag != null) seekSag.setProgress(0);
                        guncelleArayuz.run();
                        ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.guvenli_alan_sifirlandi));
                        return;
                    } else {
                        dYukseklik[0] = 72; dYuva[0] = 4; dSimge[0] = 100;
                        dKaydirilabilir[0] = false;
                        dStil[0] = DockArkaPlanYoneticisi.STIL_KAYAN_HAP;
                        dGorunur[0] = true;
                    }
                    guncelleArayuz.run();
                    ArayuzYardimcisi.toast(aktivite, aktivite.getString(R.string.duzen_studyosu_sifirlandi));
                }
            });
        }

        // İptal
        Button dugmeIptal = (Button) dialog.findViewById(R.id.dugme_iptal);
        if (dugmeIptal != null) {
            dugmeIptal.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.cancel();
                }
            });
        }

        // Kaydet / Tamam
        Button dugmeKaydet = (Button) dialog.findViewById(R.id.dugme_kaydet);
        if (dugmeKaydet != null) {
            dugmeKaydet.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (sp != null) {
                        AyarBankasi.editorKaydet(sp.edit()
                            .putInt(AyarBankasi.ANAHTAR_IZGARA_SUTUN, mSutun[0])
                            .putInt(AyarBankasi.ANAHTAR_IZGARA_SATIR, mSatir[0])
                            .putInt(AyarBankasi.ANAHTAR_CEKMECE_SUTUN, cSutun[0])
                            .putInt(AyarBankasi.ANAHTAR_CEKMECE_SATIR, cSatir[0])
                            .putInt(AyarBankasi.PREF_MASAUSTU_SIMGE_BOYUTU, mSimge[0])
                            .putInt(AyarBankasi.PREF_CEKMECE_SIMGE_BOYUTU, cSimge[0])
                            .putInt(AyarBankasi.PREF_DOCK_SIMGE_BOYUTU, dSimge[0])
                            .putInt(AyarBankasi.PREF_SIMGE_BOYUTU, mSimge[0])
                            .putBoolean(AyarBankasi.PREF_ETIKETLERI_GOSTER, etiketGoster[0])
                            .putInt(AyarBankasi.PREF_MASAUSTU_DOLGU, masaustuDolgu[0])
                            .putInt(AyarBankasi.PREF_GECIS_EFEKTI, gecisEfekti[0])
                            .putInt(AyarBankasi.PREF_CEKMECE_SAYDAMLIK, saydamlik[0])
                            .putBoolean(AyarBankasi.PREF_SIK_KULLANILANLAR_MODU, sikKullanilanlar[0])
                            .putBoolean(AyarBankasi.PREF_CEKMECE_SEKMELERI_GOSTER, cekmeceSekmeleri[0])
                            .putInt(AyarBankasi.PREF_DOCK_YUKSEKLIK, dYukseklik[0])
                            .putInt(AyarBankasi.PREF_DOCK_SIMGE_SAYISI, dYuva[0])
                            .putBoolean(AyarBankasi.PREF_DOCK_KAYDIRILABILIR, dKaydirilabilir[0])
                            .putBoolean(AyarBankasi.PREF_DOCK_GORUNUR, dGorunur[0])
                            );
                    }

                    KlasorSimgeUretici.setKlasorSekli(aktivite, klasorSekli[0]);
                    CekmeceSiralamasi.setSiralamaTuru(aktivite, siralama[0]);
                    DockArkaPlanYoneticisi.setDockStili(aktivite, dStil[0]);
                    GuvenliAlanYoneticisi.kaydet(aktivite, gSol[0], gUst[0], gSag[0], gAlt[0]);
                    GuvenliAlanYoneticisi.uygula(aktivite);
                    aktivite.guvenliAlanKilavuzunuGizle();

                    MasaustuModelDeposu.izgaraSinirlariniUyarla(aktivite, mSutun[0], mSatir[0]);

                    aktivite.masaustuIzgaraGuncelle(mSutun[0], mSatir[0], false);
                    aktivite.cekmeceIzgaraGuncelle(cSutun[0], cSatir[0], false);
                    aktivite.canliMasaustuSimgeBoyutuGuncelle(mSimge[0]);
                    aktivite.canliCekmeceSimgeBoyutuGuncelle(cSimge[0]);
                    aktivite.canliSikKullanilanlarGuncelle(sikKullanilanlar[0]);
                    aktivite.canliCekmeceSekmeleriGuncelle(cekmeceSekmeleri[0]);
                    aktivite.canliEtiketGosterGuncelle(etiketGoster[0]);
                    aktivite.canliMasaustuDolguGuncelle(masaustuDolgu[0]);
                    aktivite.canliDockGorunurlukGuncelle(dGorunur[0]);
                    aktivite.canliDockStiliGuncelle(dStil[0]);
                    aktivite.canliDockStudiouGuncelle(dYukseklik[0], dSimge[0], dYuva[0], dKaydirilabilir[0]);

                    dialog.dismiss();
                    ArayuzYardimcisi.toastUzun(aktivite, aktivite.getString(R.string.duzen_studyosu_kaydedildi));
                }
            });
        }

        dialog.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface d) {
                if (basKlasorSekli != klasorSekli[0]) {
                    aktivite.canliKlasorSekliGuncelle(basKlasorSekli);
                }
                if (basSiralama != siralama[0]) {
                    aktivite.canliSiralamaGuncelle(basSiralama);
                }
                aktivite.canliGecisEfektiGuncelle(basGecisEfekti);
                aktivite.masaustuIzgaraGuncelle(basMasaustuSutun, basMasaustuSatir, false);
                aktivite.cekmeceIzgaraGuncelle(basCekmeceSutun, basCekmeceSatir, false);
                aktivite.canliMasaustuSimgeBoyutuGuncelle(basMasaustuSimge);
                aktivite.canliCekmeceSimgeBoyutuGuncelle(basCekmeceSimge);
                aktivite.canliEtiketGosterGuncelle(basEtiketGoster);
                aktivite.canliMasaustuDolguGuncelle(basMasaustuDolgu);
                aktivite.canliCekmeceSaydamlikGuncelle(basSaydamlik);
                aktivite.canliSikKullanilanlarGuncelle(basSikKullanilanlar);
                aktivite.canliCekmeceSekmeleriGuncelle(basCekmeceSekmeleri);
                aktivite.canliDockGorunurlukGuncelle(basDockGorunur);
                aktivite.canliDockStiliGuncelle(basDockStil);
                aktivite.canliDockStudiouGuncelle(basDockYukseklik, basDockSimge, basDockYuva, basDockKaydirilabilir);
                GuvenliAlanYoneticisi.uygulaPiksel(aktivite, basGuvenliSol, basGuvenliUst, basGuvenliSag, basGuvenliAlt);
                aktivite.guvenliAlanKilavuzunuGizle();
                if (baslangicModu == MOD_CEKMECE || aktifMod[0] == MOD_CEKMECE) {
                    aktivite.cekmeceyiKapat();
                }
            }
        });

        // Başlangıç moduna göre çekmeceyi aç veya kapat
        if (baslangicModu == MOD_CEKMECE) {
            aktivite.cekmeceyiAc();
        } else {
            aktivite.cekmeceyiKapat();
        }

        guncelleArayuz.run();
        dialog.show();
    }
}
