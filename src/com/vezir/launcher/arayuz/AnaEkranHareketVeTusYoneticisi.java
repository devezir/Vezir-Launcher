package com.vezir.launcher.arayuz;

import com.vezir.launcher.AnaEkranActivity;
import com.vezir.launcher.depo.AyarBankasi;
import com.vezir.launcher.sistem.EkranKilitleyici;
import com.vezir.launcher.sistem.FenerYoneticisi;
import com.vezir.launcher.sistem.HareketYoneticisi;
import com.vezir.launcher.model.LauncherDurumu;
import com.vezir.launcher.sistem.SallamaAlgilayici;
import com.vezir.launcher.SayfaliMasaustuGorunumu;
import com.vezir.launcher.sistem.SesModuYoneticisi;




import android.content.Intent;
import android.content.SharedPreferences;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

/**
 * Tam Ekran - Ana Ekran Hareket, Tuş ve Sallama Etkileşim Yöneticisi (SRP)
 * AnaEkranActivity içindeki GestureDetector, iki parmak kaydırma, geri/ana ekran tuşları
 * ve ivmeölçer sallama eylemlerini temiz bir host arayüzü üzerinden yönetir.
 */
public final class AnaEkranHareketVeTusYoneticisi {

    public interface HareketHost {
        MasaustuGorunumKontrolcusu getMasaustuGorunumKontrolcusu();
        SuruklemeKontrolcusu getSuruklemeKontrolcusu();
        SayfaliMasaustuGorunumu getMasaustuSayfaliGorunum();
        LinearLayout getPanelTumUygulamalar();
        EditText getGirdiArama();
        int getAktifSayfa();
        int getAktifDurum();
        void setAktifDurum(int yeniDurum);
        long getSonOgeUzunBasmaZamani();
        void bosAlanMenusuGoster();
        void cekmeceyiAc();
        void cekmeceyiKapat();
    }

    private AnaEkranHareketVeTusYoneticisi() {}

    public static GestureDetector olusturHareketAlgilayici(
            final AnaEkranActivity activity,
            final HareketHost host) {
        return new GestureDetector(activity, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                if (e1 == null || e2 == null) return false;
                float farkY = e2.getY() - e1.getY();
                float farkX = e2.getX() - e1.getX();

                if (Math.abs(farkY) > Math.abs(farkX) * 1.3f) {
                    if (farkY > 120 && Math.abs(velocityY) > 80) {
                        int eylem = HareketYoneticisi.eylemiAl(
                                activity, HareketYoneticisi.PREF_HAREKET_ASAGI, HareketYoneticisi.EYLEM_BILDIRIMLER);
                        HareketYoneticisi.eylemiCalistir(activity, eylem);
                        return true;
                    } else if (farkY < -120 && Math.abs(velocityY) > 80) {
                        int eylem = HareketYoneticisi.eylemiAl(
                                activity, HareketYoneticisi.PREF_HAREKET_YUKARI, HareketYoneticisi.EYLEM_CEKMECE);
                        HareketYoneticisi.eylemiCalistir(activity, eylem);
                        return true;
                    }
                }
                return false;
            }

            @Override
            public void onLongPress(MotionEvent e) {
                SuruklemeKontrolcusu sk = host.getSuruklemeKontrolcusu();
                if (sk != null && !sk.bosAlanMenusuAcilabilirMi(e.getRawX(), e.getRawY())) {
                    return;
                }
                if (System.currentTimeMillis() - host.getSonOgeUzunBasmaZamani() < 800) {
                    return;
                }
                int aktifSayfa = host.getAktifSayfa();
                MasaustuGorunumKontrolcusu mgk = host.getMasaustuGorunumKontrolcusu();
                CellLayout cl = mgk != null ? mgk.getSayfaCellLayout(aktifSayfa) : null;
                if (cl != null) {
                    int[] loc = new int[2];
                    cl.getLocationOnScreen(loc);
                    float xInCl = e.getRawX() - loc[0];
                    float yInCl = e.getRawY() - loc[1];
                    if (xInCl >= 0 && yInCl >= 0 && xInCl < cl.getWidth() && yInCl < cl.getHeight()) {
                        if (cl.findChildAtPixel(xInCl, yInCl) != null) {
                            return;
                        }
                    }
                }
                host.bosAlanMenusuGoster();
            }

            @Override
            public boolean onDoubleTap(MotionEvent e) {
                int eylem = HareketYoneticisi.eylemiAl(
                        activity, HareketYoneticisi.PREF_HAREKET_CIFT_TIK, HareketYoneticisi.EYLEM_KILITLE);
                HareketYoneticisi.eylemiCalistir(activity, eylem);
                return true;
            }
        });
    }

    public static boolean ikiParmakDokunmaIsle(
            AnaEkranActivity activity,
            MotionEvent ev,
            float[] ikiParmakBaslangicY) {
        if (ev.getPointerCount() != 2) return false;
        int eylem = ev.getActionMasked();
        if (eylem == MotionEvent.ACTION_POINTER_DOWN) {
            ikiParmakBaslangicY[0] = (ev.getY(0) + ev.getY(1)) / 2;
        } else if (eylem == MotionEvent.ACTION_POINTER_UP || eylem == MotionEvent.ACTION_UP) {
            float sonY = (ev.getY(0) + ev.getY(1)) / 2;
            float fark = sonY - ikiParmakBaslangicY[0];
            if (fark > 140) {
                int e = HareketYoneticisi.eylemiAl(
                        activity, HareketYoneticisi.PREF_HAREKET_IKI_ASAGI, HareketYoneticisi.EYLEM_HIZLI_AYARLAR);
                HareketYoneticisi.eylemiCalistir(activity, e);
                return true;
            } else if (fark < -140) {
                int e = HareketYoneticisi.eylemiAl(
                        activity, HareketYoneticisi.PREF_HAREKET_IKI_YUKARI, HareketYoneticisi.EYLEM_AYARLAR);
                HareketYoneticisi.eylemiCalistir(activity, e);
                return true;
            }
        }
        return false;
    }

    public static void anaEkranTusuIsle(AnaEkranActivity activity, Intent intent, HareketHost host) {
        if (intent == null || !Intent.ACTION_MAIN.equals(intent.getAction()) || !intent.hasCategory(Intent.CATEGORY_HOME)) {
            return;
        }
        boolean katmanKapatildi = false;
        if (HizliEylemlerDiyalogu.aktifPopupAcikMi()) {
            HizliEylemlerDiyalogu.kapatAktifPopup();
            katmanKapatildi = true;
        }
        if (KlasorPenceresi.acikMi()) {
            KlasorPenceresi.kapat();
            katmanKapatildi = true;
        }
        SuruklemeKontrolcusu sk = host.getSuruklemeKontrolcusu();
        if (sk != null && sk.isSurukleniyor()) {
            sk.suruklemeBitti();
            host.setAktifDurum(LauncherDurumu.NORMAL);
            katmanKapatildi = true;
        }
        LinearLayout panel = host.getPanelTumUygulamalar();
        EditText arama = host.getGirdiArama();
        if (panel != null && panel.getVisibility() == View.VISIBLE) {
            if (arama != null && arama.getText().length() > 0) {
                arama.setText("");
            }
            host.cekmeceyiKapat();
            katmanKapatildi = true;
        }
        SayfaliMasaustuGorunumu sayfali = host.getMasaustuSayfaliGorunum();
        if (sayfali != null && sayfali.getAktifSayfa() != sayfali.getVarsayilanSayfa()) {
            sayfali.sayfayaGit(sayfali.getVarsayilanSayfa(), true);
            katmanKapatildi = true;
        }
        if (!katmanKapatildi) {
            int eylem = HareketYoneticisi.eylemiAl(
                    activity, HareketYoneticisi.PREF_HAREKET_ANA_EKRAN, HareketYoneticisi.EYLEM_YOK);
            if (eylem != HareketYoneticisi.EYLEM_YOK) {
                HareketYoneticisi.eylemiCalistir(activity, eylem);
            }
        }
    }

    public static void geriTusuIsle(AnaEkranActivity activity, HareketHost host) {
        if (HizliEylemlerDiyalogu.aktifPopupAcikMi()) {
            HizliEylemlerDiyalogu.kapatAktifPopup();
            return;
        }
        if (KlasorPenceresi.acikMi()) {
            KlasorPenceresi.kapat();
            return;
        }
        SuruklemeKontrolcusu sk = host.getSuruklemeKontrolcusu();
        if (sk != null && sk.isSurukleniyor()) {
            sk.suruklemeBitti();
            host.setAktifDurum(LauncherDurumu.NORMAL);
            return;
        }
        LinearLayout panel = host.getPanelTumUygulamalar();
        EditText arama = host.getGirdiArama();
        if (panel != null && panel.getVisibility() == View.VISIBLE) {
            if (host.getAktifDurum() == LauncherDurumu.ARAMA && arama != null && arama.getText().length() > 0) {
                arama.setText("");
                host.setAktifDurum(LauncherDurumu.CEKMECE);
            } else {
                host.cekmeceyiKapat();
            }
        } else {
            SayfaliMasaustuGorunumu sayfali = host.getMasaustuSayfaliGorunum();
            if (sayfali != null && sayfali.getAktifSayfa() != sayfali.getVarsayilanSayfa()) {
                sayfali.sayfayaGit(sayfali.getVarsayilanSayfa(), true);
            } else {
                int eylem = HareketYoneticisi.eylemiAl(
                        activity, HareketYoneticisi.PREF_HAREKET_GERI_TUSU, HareketYoneticisi.EYLEM_YOK);
                if (eylem != HareketYoneticisi.EYLEM_YOK) {
                    HareketYoneticisi.eylemiCalistir(activity, eylem);
                }
            }
        }
    }

    public static boolean tusBasildiIsle(AnaEkranActivity activity, int keyCode, HareketHost host) {
        if (activity == null || host == null) return false;
        LinearLayout panel = host.getPanelTumUygulamalar();
        if (KlasorPenceresi.acikMi() || (panel != null && panel.getVisibility() == View.VISIBLE)) {
            return false;
        }
        if (keyCode == android.view.KeyEvent.KEYCODE_SEARCH) {
            host.cekmeceyiAc();
            return true;
        }
        SayfaliMasaustuGorunumu sayfali = host.getMasaustuSayfaliGorunum();
        if (sayfali == null) return false;
        boolean dpadYon = (keyCode == android.view.KeyEvent.KEYCODE_DPAD_LEFT
                || keyCode == android.view.KeyEvent.KEYCODE_DPAD_RIGHT);
        boolean sayfaTusu = (keyCode == android.view.KeyEvent.KEYCODE_PAGE_UP
                || keyCode == android.view.KeyEvent.KEYCODE_PAGE_DOWN);
        if (sayfaTusu || (dpadYon && activity.getCurrentFocus() == null)) {
            boolean sola = (keyCode == android.view.KeyEvent.KEYCODE_DPAD_LEFT
                    || keyCode == android.view.KeyEvent.KEYCODE_PAGE_UP);
            int aktif = sayfali.getAktifSayfa();
            int toplam = Math.max(1, sayfali.getChildCount());
            int hedef = sola ? Math.max(0, aktif - 1) : Math.min(toplam - 1, aktif + 1);
            if (hedef != aktif) {
                sayfali.sayfayaGit(hedef, true);
            }
            return true;
        }
        return false;
    }

    public static void sallamaEylemiUygula(AnaEkranActivity activity) {
        if (activity == null) return;
        SharedPreferences ayarlar = AyarBankasi.getAyarlar(activity);
        int eylem = ayarlar.getInt(SallamaAlgilayici.PREF_SALLAMA_EYLEMI, SallamaAlgilayici.EYLEM_KAPALI);
        switch (eylem) {
            case SallamaAlgilayici.EYLEM_KILITLE:
                EkranKilitleyici.kilitle(activity);
                break;
            case SallamaAlgilayici.EYLEM_ARAMA:
            case SallamaAlgilayici.EYLEM_CEKMECE:
                activity.cekmeceyiAc();
                break;
            case SallamaAlgilayici.EYLEM_BILDIRIMLER:
                HareketYoneticisi.eylemiCalistir(activity, HareketYoneticisi.EYLEM_BILDIRIMLER);
                break;
            case SallamaAlgilayici.EYLEM_FENER:
                FenerYoneticisi.toggle(activity);
                break;
            case SallamaAlgilayici.EYLEM_SES_MODU:
                SesModuYoneticisi.sonrakiModaGec(activity);
                break;
            default:
                break;
        }
    }
}
