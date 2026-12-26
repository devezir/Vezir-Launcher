package com.vezir.launcher.arayuz;

import com.vezir.launcher.AnaEkranActivity;
import com.vezir.launcher.AyarlarActivity;
import com.vezir.launcher.sistem.EkranKilitleyici;
import com.vezir.launcher.depo.KisayolYoneticisi;
import com.vezir.launcher.R;
import com.vezir.launcher.sistem.SistemAraclariYardimcisi;
import com.vezir.launcher.yardimci.GuvenliNiyetYardimcisi;




import android.content.Intent;

/**
 * Tam Ekran - Masaüstü Boş Alan Menüsü Yardımcısı (Desktop Context Menu Helper)
 * Duvar kağıdı, widget ekleme, hızlı araçlar, kısayollar, klasör oluşturma,
 * ızgara stüdyosu ve ayarlar menüsünü AnaEkranActivity dışına modüler olarak taşır (SRP).
 */
public final class MasaustuMenuYardimcisi {

    private MasaustuMenuYardimcisi() {}

    public static void menuGoster(final AnaEkranActivity activity) {
        if (activity == null) return;

        CharSequence[] secenekler = new CharSequence[]{
            activity.getString(R.string.duvar_kagidi_sec),
            activity.getString(R.string.menu_ekran_araci_ekle),
            activity.getString(R.string.menu_sistem_kisayolu_ekle),
            activity.getString(R.string.menu_canli_duzen_studyosu),
            activity.getString(R.string.menu_sayfalari_yonet),
            activity.getString(R.string.menu_kullanim_raporu),
            activity.getString(R.string.menu_ekrani_kilitle),
            activity.getString(R.string.ayar_baslik)
        };

        AyarDiyalogYardimcisi.listeSecimDiyalogu(activity, activity.getString(R.string.uygulama_adi), secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
            @Override
            public void onSecildi(int which) {
                if (which >= 1 && which <= 4 && ArayuzYardimcisi.kilitliMiVeUyar(activity)) {
                    return;
                }
                switch (which) {
                    case 0:
                        SistemAraclariYardimcisi.duvarKagidiSeciciAc(activity);
                        break;
                    case 1:
                        if (activity.getWidgetYoneticisi() != null) {
                            activity.getWidgetYoneticisi().widgetSeciminiBaslat(activity, activity.getAktifSayfa(), new WidgetYoneticisi.WidgetIslemDinleyici() {
                                @Override
                                public void onWidgetlerGuncellendi() {
                                    activity.masaustuSayfalariniTazele();
                                }
                            });
                        }
                        break;
                    case 2:
                        KisayolYoneticisi.kisayolEkleIstegiBaslat(activity);
                        break;
                    case 3:
                        IzgaraKalibratoru.goster(activity, IzgaraKalibratoru.MOD_MASAUSTU);
                        break;
                    case 4:
                        SayfaYonetimDiyalogu.goster(activity, new Runnable() {
                            @Override
                            public void run() {
                                activity.masaustuSayfalariniTazele();
                            }
                        });
                        break;
                    case 5:
                        KullanimRaporuDiyalogu.goster(activity, activity.getTumUygulamalarListesi(), new Runnable() {
                            @Override
                            public void run() {
                                activity.sikKullanilanlariGoster();
                            }
                        });
                        break;
                    case 6:
                        EkranKilitleyici.kilitle(activity);
                        break;
                    case 7:
                        GuvenliNiyetYardimcisi.aktiviteAc(activity, AyarlarActivity.class);
                        break;
                }
            }
        });
    }
}
