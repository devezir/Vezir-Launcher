package com.vezir.launcher.arayuz;

import com.vezir.launcher.yardimci.AramaMotoruYoneticisi;
import com.vezir.launcher.depo.AyarBankasi;
import com.vezir.launcher.AyarlarActivity;
import com.vezir.launcher.sistem.BildirimYoneticisi;
import com.vezir.launcher.yardimci.CekmeceSiralamasi;
import com.vezir.launcher.yardimci.DockArkaPlanYoneticisi;
import com.vezir.launcher.sistem.EkranKilitleyici;
import com.vezir.launcher.sistem.GuvenliAlanYoneticisi;
import com.vezir.launcher.sistem.KlasorKapakYoneticisi;
import com.vezir.launcher.sistem.KlasorSimgeUretici;
import com.vezir.launcher.PaketDegisimAlicisi;
import com.vezir.launcher.R;
import com.vezir.launcher.sistem.SallamaAlgilayici;
import com.vezir.launcher.SayfaliMasaustuGorunumu;
import com.vezir.launcher.sistem.SimgeNormalizasyonYoneticisi;
import com.vezir.launcher.sistem.SimgePaketiYoneticisi;
import com.vezir.launcher.sistem.SistemAraclariYardimcisi;
import com.vezir.launcher.yardimci.TemaYoneticisi;
import com.vezir.launcher.depo.UygulamaKilidiYoneticisi;
import com.vezir.launcher.yardimci.YaziStiliYoneticisi;
import com.vezir.launcher.depo.YedeklemeYoneticisi;




import android.app.Activity;
import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.TextView;

import java.util.List;

/**
 * Tam Ekran - Ayarlar Ekranı Durum Özeti Güncelleyici
 * AyarlarActivity üzerindeki tüm buton ve bilgi etiketlerini yerel dil kaynaklarına göre günceller.
 */
public final class AyarDurumGuncelleyici {

    private AyarDurumGuncelleyici() {}

    public static void guncelleToggle(
            Activity activity,
            SharedPreferences ayarlar,
            int id,
            String prefKey,
            boolean varsayilan,
            String baslik,
            String onDurum,
            String offDurum) {
        if (activity == null || ayarlar == null) return;
        Button b = (Button) activity.findViewById(id);
        if (b != null) {
            boolean aktif = ayarlar.getBoolean(prefKey, varsayilan);
            b.setText(baslik + ": " + (aktif ? onDurum : offDurum));
        }
    }

    public static void guncelleSecim(
            Activity activity, int id, String baslik, String[] secenekler, int indeks) {
        if (activity == null || secenekler == null || secenekler.length == 0) return;
        Button b = (Button) activity.findViewById(id);
        if (b != null) {
            int guvenliIndeks = (indeks < 0 || indeks >= secenekler.length) ? 0 : indeks;
            b.setText(baslik + ": " + secenekler[guvenliIndeks]);
        }
    }

    public static void durumlariGuncelle(
            Activity activity,
            SharedPreferences ayarlar,
            Button dugmeVarsayilanBaslatici,
            Button dugmeMasaustuModu,
            TextView yaziAktifPaket,
            TextView yaziGizliSayisi) {
        if (activity == null || ayarlar == null) return;

        String durumAcik = activity.getString(R.string.durum_acik);
        String durumKapali = activity.getString(R.string.durum_kapali);
        String durumGorunur = activity.getString(R.string.durum_gorunur);
        String durumGizli = activity.getString(R.string.durum_gizli);

        if (dugmeVarsayilanBaslatici != null) {
            boolean varsayilan = SistemAraclariYardimcisi.varsayilanBaslaticiMi(activity);
            dugmeVarsayilanBaslatici.setText(varsayilan
                    ? activity.getString(R.string.ayar_varsayilan_etkin_buton, activity.getString(R.string.uygulama_adi))
                    : activity.getString(R.string.ayar_varsayilan_ayarla_buton));
        }

        Button bSaglik = (Button) activity.findViewById(R.id.dugme_uygulama_sagligi);
        if (bSaglik != null) {
            int saglikPuan = UygulamaSagligiDiyalogu.getTemelSaglikPuani(activity);
            bSaglik.setText(activity.getString(R.string.ayar_uygulama_sagligi_durum, saglikPuan, 3));
        }

        if (dugmeMasaustuModu != null) {
            boolean tekKatman = AyarBankasi.isTekKatmanModu(activity);
            dugmeMasaustuModu.setText(activity.getString(R.string.ayar_ana_ekran_duzeni_baslik) + ": "
                    + activity.getString(tekKatman
                            ? R.string.ayar_duzen_tek_katman_kisa
                            : R.string.ayar_duzen_klasik_kisa));
        }

        Button bSayfa = (Button) activity.findViewById(R.id.dugme_sayfa_sayisi);
        if (bSayfa != null) {
            int sayfaSayisi = AyarBankasi.getSayfaSayisi(activity);
            bSayfa.setText(activity.getString(R.string.ayar_sayfa_sayisi_durum,
                    activity.getString(R.string.ayar_sayfa_sayisi_oge, sayfaSayisi)));
        }

        Button bVarsayilanSayfa = (Button) activity.findViewById(R.id.dugme_varsayilan_sayfa);
        if (bVarsayilanSayfa != null) {
            int toplam = Math.max(1, AyarBankasi.getSayfaSayisi(activity));
            int vs = Math.max(0, Math.min(toplam - 1, AyarBankasi.getVarsayilanSayfa(activity)));
            bVarsayilanSayfa.setText(activity.getString(R.string.ayar_varsayilan_sayfa_durum,
                    activity.getString(R.string.ayar_sayfa_sira_oge, vs + 1)));
        }

        guncelleToggle(activity, ayarlar, R.id.dugme_sonsuz_kaydirma, AyarBankasi.PREF_SONSUZ_KAYDIRMA, false,
                activity.getString(R.string.ayar_sonsuz_kaydirma_baslik), durumAcik, durumKapali);
        guncelleSecim(activity, R.id.dugme_arama_motoru, activity.getString(R.string.ayar_arama_saglayici_baslik),
                AramaMotoruYoneticisi.getMotorIsimleri(activity), AramaMotoruYoneticisi.getAktifMotor(activity));
        guncelleSecim(activity, R.id.dugme_klasor_sekli, activity.getString(R.string.ayar_klasor_sekli_baslik),
                KlasorSimgeUretici.getSekilIsimleri(activity), KlasorSimgeUretici.getKlasorSekli(activity));
        guncelleSecim(activity, R.id.dugme_cekmece_siralamasi, activity.getString(R.string.ayar_menu_siralamasi_baslik),
                CekmeceSiralamasi.getSiralamaIsimleri(activity), CekmeceSiralamasi.getSiralamaTuru(activity));

        Button bSaydamlik = (Button) activity.findViewById(R.id.dugme_cekmece_saydamlik);
        if (bSaydamlik != null) {
            bSaydamlik.setText(activity.getString(R.string.ayar_cekmece_seffaflik_durum,
                    ayarlar.getInt(YedeklemeYoneticisi.PREF_CEKMECE_SAYDAMLIK, 100)));
        }

        guncelleSecim(activity, R.id.dugme_hareket_sallama, activity.getString(R.string.ayar_sallama_durum_baslik),
                SallamaAlgilayici.getSallamaEylemMetinleri(activity),
                ayarlar.getInt(SallamaAlgilayici.PREF_SALLAMA_EYLEMI, SallamaAlgilayici.EYLEM_KAPALI));
        guncelleToggle(activity, ayarlar, R.id.dugme_masaustu_kilit, YedeklemeYoneticisi.PREF_MASAUSTU_KILITLI, false,
                activity.getString(R.string.ayar_masaustu_kilitle_baslik),
                activity.getString(R.string.ayar_masaustu_kilitli_durum),
                activity.getString(R.string.ayar_masaustu_serbest_durum));

        Button bDockSayisi = (Button) activity.findViewById(R.id.dugme_dock_sayisi);
        if (bDockSayisi != null) {
            bDockSayisi.setText(activity.getString(R.string.ayar_dock_sayisi_durum,
                    ayarlar.getInt(YedeklemeYoneticisi.PREF_DOCK_SIMGE_SAYISI, 4)));
        }

        Button bDockYuksekligi = (Button) activity.findViewById(R.id.dugme_dock_yuksekligi);
        if (bDockYuksekligi != null) {
            boolean kaydir = AyarBankasi.isDockKaydirilabilir(activity);
            bDockYuksekligi.setText(activity.getString(
                    kaydir ? R.string.ayar_dock_studyo_buton_kaydirilabilir : R.string.ayar_dock_studyo_buton_sabit,
                    AyarBankasi.getDockYuksekligi(activity),
                    AyarBankasi.getDockSimgeBoyutu(activity)));
        }

        guncelleToggle(activity, ayarlar, R.id.dugme_dock_gorunurluk, YedeklemeYoneticisi.PREF_DOCK_GORUNUR, true,
                activity.getString(R.string.ayar_dock_gorunurluk_baslik), durumGorunur, durumGizli);

        Button bKilit = (Button) activity.findViewById(R.id.dugme_uygulama_kilidi);
        if (bKilit != null) {
            boolean pinVar = UygulamaKilidiYoneticisi.pinAyarliMi(activity);
            int sayi = UygulamaKilidiYoneticisi.kilitliPaketleriAl(activity).size();
            bKilit.setText(pinVar
                    ? activity.getString(R.string.ayar_uygulama_kilidi_pin_aktif, sayi)
                    : activity.getString(R.string.ayar_uygulama_kilidi_pin_kapali));
        }

        guncelleSecim(activity, R.id.dugme_gecis_efekti, activity.getString(R.string.ayar_gecis_efekti_baslik),
                SayfaliMasaustuGorunumu.getEfektIsimleri(activity),
                ayarlar.getInt(YedeklemeYoneticisi.PREF_GECIS_EFEKTI, SayfaliMasaustuGorunumu.EFEKT_STANDART));

        Button bRozet = (Button) activity.findViewById(R.id.dugme_bildirim_rozetleri);
        if (bRozet != null) {
            int rozet = BildirimYoneticisi.getRozetTuru(activity);
            String ad = (rozet == BildirimYoneticisi.ROZET_SAYI)
                    ? activity.getString(R.string.ayar_rozet_sayi_kisa)
                    : ((rozet == BildirimYoneticisi.ROZET_NOKTA)
                            ? activity.getString(R.string.ayar_rozet_nokta_kisa) : durumKapali);
            bRozet.setText(activity.getString(R.string.ayar_bildirim_rozetleri_durum, ad));
        }

        Button bSimgeBoyut = (Button) activity.findViewById(R.id.dugme_simge_boyutu);
        if (bSimgeBoyut != null) {
            bSimgeBoyut.setText(activity.getString(R.string.ayar_simge_boyut_durum,
                    ayarlar.getInt(YedeklemeYoneticisi.PREF_SIMGE_BOYUTU, 100)));
        }

        Button bTema = (Button) activity.findViewById(R.id.dugme_tema_rengi);
        if (bTema != null) {
            int mevcut = TemaYoneticisi.getVurguRengi(activity);
            String[] renkIsimleri = TemaYoneticisi.getRenkIsimleri(activity);
            String ad = renkIsimleri[0];
            for (int i = 0; i < TemaYoneticisi.RENK_DEGERLERI.length; i++) {
                if (TemaYoneticisi.RENK_DEGERLERI[i] == mevcut) {
                    ad = renkIsimleri[i];
                    break;
                }
            }
            bTema.setText(activity.getString(R.string.ayar_arayuz_vurgu_durum, ad));
        }

        String paket = ayarlar.getString(SimgePaketiYoneticisi.ANAHTAR_AKTIF_PAKET, "");
        if (yaziAktifPaket != null) {
            yaziAktifPaket.setText(paket.length() == 0 ? activity.getString(R.string.varsayilan_simgeler) : paket);
        }

        List<String> gizliListesi = YedeklemeYoneticisi.gizlenenleriAl(activity);
        if (yaziGizliSayisi != null) {
            yaziGizliSayisi.setText(activity.getString(R.string.ayar_gizlenen_uygulama_sayisi, gizliListesi.size()));
        }

        guncelleToggle(activity, ayarlar, R.id.dugme_simge_etiketleri_degistir, YedeklemeYoneticisi.PREF_ETIKETLERI_GOSTER, true,
                activity.getString(R.string.ayar_simge_yazilari_baslik), durumAcik, durumKapali);
        guncelleToggle(activity, ayarlar, R.id.dugme_tam_ekran_modu, AyarlarActivity.PREF_TAM_EKRAN_MODU, false,
                activity.getString(R.string.ayar_durum_cubugu_gizle_baslik), durumAcik, durumKapali);
        guncelleToggle(activity, ayarlar, R.id.dugme_sik_kullanilanlar_modu, AyarlarActivity.PREF_SIK_KULLANILANLAR_MODU, true,
                activity.getString(R.string.ayar_sik_kullanilanlar_satiri_baslik), durumAcik, durumKapali);
        guncelleToggle(activity, ayarlar, R.id.dugme_cekmece_sekmeleri_goster, AyarBankasi.PREF_CEKMECE_SEKMELERI_GOSTER, true,
                activity.getString(R.string.ayar_cekmece_sekmeleri_baslik), durumGorunur, durumGizli);

        Button bYetki = (Button) activity.findViewById(R.id.dugme_kilit_yetkisi);
        if (bYetki != null) {
            boolean yetkiVar = EkranKilitleyici.kilitYetkisiVarMi(activity);
            bYetki.setText(activity.getString(yetkiVar
                    ? R.string.ayar_ekran_kilit_aktif_buton
                    : R.string.ayar_ekran_kilit_izin_buton));
        }

        Button bPil = (Button) activity.findViewById(R.id.dugme_pil_kisitlamasi);
        if (bPil != null && android.os.Build.VERSION.SDK_INT >= 23) {
            boolean sinirsiz = SistemAraclariYardimcisi.pilKisitlamasiSinirsizMi(activity);
            bPil.setText(activity.getString(sinirsiz
                    ? R.string.ayar_pil_sinirsiz_buton
                    : R.string.ayar_pil_kisitli_buton));
        }

        Button bDolgu = (Button) activity.findViewById(R.id.dugme_masaustu_dolgu);
        if (bDolgu != null) {
            int sol = GuvenliAlanYoneticisi.getSol(activity);
            int ust = GuvenliAlanYoneticisi.getUst(activity);
            int sag = GuvenliAlanYoneticisi.getSag(activity);
            int alt = GuvenliAlanYoneticisi.getAlt(activity);
            bDolgu.setText(activity.getString(R.string.ayar_guvenli_alan_durum, sol, ust, sag, alt));
        }

        guncelleSecim(activity, R.id.dugme_dock_stili, activity.getString(R.string.ayar_dock_stili_durum_baslik),
                DockArkaPlanYoneticisi.getStilIsimleri(activity), DockArkaPlanYoneticisi.getStil(activity));
        guncelleToggle(activity, ayarlar, R.id.dugme_otomatik_masaustune_ekle, PaketDegisimAlicisi.PREF_OTOMATIK_MASAUSTUNE_EKLE, true,
                activity.getString(R.string.ayar_yeni_uygulama_ekle_baslik), durumAcik, durumKapali);
        guncelleSecim(activity, R.id.dugme_yazi_stili, activity.getString(R.string.ayar_yazi_stili_baslik),
                YaziStiliYoneticisi.getStilIsimleri(activity), YaziStiliYoneticisi.getYaziStili(activity));

        Button bYaziBoyut = (Button) activity.findViewById(R.id.dugme_simge_yazi_boyutu);
        if (bYaziBoyut != null) {
            int boyut = YaziStiliYoneticisi.getYaziBoyutu(activity);
            String[] boyutIsimleri = YaziStiliYoneticisi.getBoyutIsimleri(activity);
            String boyutAdi = activity.getString(R.string.ayar_standart_12sp);
            for (int i = 0; i < YaziStiliYoneticisi.BOYUT_DEGERLERI.length; i++) {
                if (YaziStiliYoneticisi.BOYUT_DEGERLERI[i] == boyut) {
                    boyutAdi = boyutIsimleri[i];
                    break;
                }
            }
            bYaziBoyut.setText(activity.getString(R.string.ayar_simge_yazi_boyut_durum, boyutAdi));
        }

        int mS = AyarlarActivity.getMasaustuSutunSayisi(activity);
        int mR = AyarlarActivity.getMasaustuSatirSayisi(activity);
        int cS = AyarlarActivity.getCekmeceSutunSayisi(activity);
        int cR = AyarlarActivity.getCekmeceSatirSayisi(activity);

        Button bMIzgara = (Button) activity.findViewById(R.id.dugme_masaustu_izgara_canli);
        if (bMIzgara != null) {
            bMIzgara.setText(activity.getString(R.string.ayar_masaustu_izgara_canli_buton, mS, mR));
        }
        Button bCIzgara = (Button) activity.findViewById(R.id.dugme_cekmece_izgara_canli);
        if (bCIzgara != null) {
            bCIzgara.setText(activity.getString(R.string.ayar_cekmece_izgara_canli_buton, cS, cR));
        }

        guncelleToggle(activity, ayarlar, R.id.dugme_metin_golgesi, YaziStiliYoneticisi.PREF_METIN_GOLGESI, true,
                activity.getString(R.string.ayar_metin_golgesi_baslik), durumAcik, durumKapali);
        guncelleToggle(activity, ayarlar, R.id.dugme_duvar_kagidi_kaydirma, YedeklemeYoneticisi.PREF_DUVAR_KAGIDI_KAYDIRMA, true,
                activity.getString(R.string.ayar_duvar_kagidi_kaydirma_baslik), durumAcik, durumKapali);

        Button bKapak = (Button) activity.findViewById(R.id.dugme_klasor_kapak_modu);
        if (bKapak != null) {
            boolean kapak = KlasorKapakYoneticisi.isGenelKapakModu(activity);
            bKapak.setText(activity.getString(R.string.ayar_klasor_kapak_durum,
                    activity.getString(kapak ? R.string.ayar_klasor_kapak_acik_tum : R.string.ayar_klasor_kapak_kapali_ozel)));
        }

        guncelleToggle(activity, ayarlar, R.id.dugme_simge_normalizasyonu, SimgeNormalizasyonYoneticisi.PREF_SIMGE_NORMALIZASYONU, false,
                activity.getString(R.string.ayar_simge_normalizasyonu_baslik), durumAcik, durumKapali);
        guncelleSecim(activity, R.id.dugme_simge_sekli, activity.getString(R.string.ayar_simge_sekli_baslik),
                SimgeNormalizasyonYoneticisi.getSekilIsimleri(activity), SimgeNormalizasyonYoneticisi.getSimgeSekli(activity));
    }
}
