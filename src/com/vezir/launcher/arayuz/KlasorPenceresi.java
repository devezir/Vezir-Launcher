package com.vezir.launcher.arayuz;

import com.vezir.launcher.AkisSatiriLayout;
import com.vezir.launcher.AnaEkranActivity;
import com.vezir.launcher.yardimci.ArkaPlanHavuzu;
import com.vezir.launcher.sistem.BilesenCozumleyici;
import com.vezir.launcher.model.KlasorOzet;
import com.vezir.launcher.depo.MasaustuKlasorDeposu;
import com.vezir.launcher.depo.MasaustuModelDeposu;
import com.vezir.launcher.R;
import com.vezir.launcher.model.SuruklemeVerisi;
import com.vezir.launcher.model.UygulamaBilgisi;
import com.vezir.launcher.yardimci.UyumYardimcisi;




import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.DragEvent;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * Tam Ekran - Sayfalı İnteraktif Klasör Penceresi (Nova Style Overlay Folder)
 * AnaEkranActivity kok_duzeni üzerinde yüzen kart olarak açılır;
 * hem simge üstü Nova Popup'ı hem de parmağı klasör dışına sürükleyerek masaüstüne/dock'a çıkarmayı destekler.
 */
public class KlasorPenceresi {

    public static final int SAYFA_BASINA_OGE = 12; // 4 sütun x 3 satır ızgara standardı

    private static WeakReference<ViewGroup> aktifBackdropRef = null;
    private static WeakReference<Runnable> aktifOnKapatildiRef = null;
    private static Runnable bekleyenCikisKapatma = null;

    public static boolean acikMi() {
        ViewGroup backdrop = aktifBackdropRef != null ? aktifBackdropRef.get() : null;
        return backdrop != null && backdrop.getParent() != null;
    }

    public static void kapat() {
        cikisZamanlayicisiniIptalEt();
        ViewGroup backdrop = aktifBackdropRef != null ? aktifBackdropRef.get() : null;
        aktifBackdropRef = null;
        if (backdrop != null) {
            ViewGroup parent = (ViewGroup) backdrop.getParent();
            if (parent != null) {
                parent.removeView(backdrop);
            }
        }
        Runnable cb = aktifOnKapatildiRef != null ? aktifOnKapatildiRef.get() : null;
        aktifOnKapatildiRef = null;
        if (cb != null) {
            cb.run();
        }
    }

    private static void cikisZamanlayicisiniIptalEt() {
        if (bekleyenCikisKapatma != null) {
            ArkaPlanHavuzu.anaKanalGoreviIptalEt(bekleyenCikisKapatma);
            bekleyenCikisKapatma = null;
        }
    }

    public interface KlasorGuncellemeDinleyicisi {
        void onKlasorGuncellendi();
    }

    /**
     * Toplam öğe sayısına göre sayfa adedini hesaplar.
     */
    public static int toplamSayfaHesapla(int toplamOge) {
        if (toplamOge <= 0) return 1;
        return (toplamOge + SAYFA_BASINA_OGE - 1) / SAYFA_BASINA_OGE;
    }

    /**
     * Belirtilen sayfa indeksine (0-tabanlı) düşen öğeleri dilimler.
     */
    public static List<UygulamaBilgisi> sayfaOgesiGetir(List<UygulamaBilgisi> tumu, int sayfa) {
        List<UygulamaBilgisi> sonuc = new ArrayList<UygulamaBilgisi>();
        if (tumu == null || tumu.isEmpty()) return sonuc;

        int toplamSayfa = toplamSayfaHesapla(tumu.size());
        if (sayfa < 0) sayfa = 0;
        if (sayfa >= toplamSayfa) sayfa = toplamSayfa - 1;

        int baslangic = sayfa * SAYFA_BASINA_OGE;
        int bitis = Math.min(tumu.size(), baslangic + SAYFA_BASINA_OGE);
        for (int i = baslangic; i < bitis; i++) {
            sonuc.add(tumu.get(i));
        }
        return sonuc;
    }

    public static void ac(
        final Activity activity,
        final KlasorOzet klasor,
        final List<UygulamaBilgisi> tumUygulamalar,
        final KlasorGuncellemeDinleyicisi dinleyici
    ) {
        ac(activity, klasor, tumUygulamalar, dinleyici, null);
    }

    public static void ac(
        final Activity activity,
        final KlasorOzet klasor,
        final List<UygulamaBilgisi> tumUygulamalar,
        final KlasorGuncellemeDinleyicisi dinleyici,
        final Runnable onKapatildi
    ) {
        if (activity == null || klasor == null) return;
        kapat();

        final ViewGroup kokDuzeni = (ViewGroup) activity.findViewById(R.id.kok_duzeni);
        if (kokDuzeni == null) return;

        final List<UygulamaBilgisi> klasorUygulamalari = new ArrayList<UygulamaBilgisi>();
        for (String pkg : klasor.paketler) {
            UygulamaBilgisi app = BilesenCozumleyici.kimliktenCozumle(activity, pkg, tumUygulamalar, null);
            if (app != null) {
                klasorUygulamalari.add(app);
            }
        }

        final FrameLayout backdrop = new FrameLayout(activity);
        backdrop.setBackgroundColor(0x99000000);
        backdrop.setClickable(true);
        backdrop.setFocusable(true);
        backdrop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HizliEylemlerDiyalogu.kapatAktifPopup();
                kapat();
            }
        });

        final LinearLayout kok = new LinearLayout(activity);
        kok.setOrientation(LinearLayout.VERTICAL);
        kok.setClickable(true);
        int pad = ArayuzYardimcisi.dpToPx(activity, 16);
        kok.setPadding(pad, pad, pad, pad);

        GradientDrawable kartBg = UyumYardimcisi.yuvarlakArkaplanOlustur(activity, 0xF01C1F26, 0x33FFFFFF, 1, 18);
        UyumYardimcisi.arkaplanUygula(kok, kartBg);
        if (Build.VERSION.SDK_INT >= 21) {
            kok.setElevation(ArayuzYardimcisi.dpToPx(activity, 12));
        }

        // Üst Bar: Başlık ve Yeniden Adlandır
        LinearLayout ustBar = new LinearLayout(activity);
        ustBar.setOrientation(LinearLayout.HORIZONTAL);
        ustBar.setGravity(android.view.Gravity.CENTER_VERTICAL);
        ustBar.setPadding(0, 0, 0, pad / 2);

        final TextView yaziBaslik = new TextView(activity);
        yaziBaslik.setText("📁 " + klasor.ad);
        yaziBaslik.setTextSize(18);
        yaziBaslik.setTextColor(Color.WHITE);
        yaziBaslik.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams lpBaslik = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        yaziBaslik.setLayoutParams(lpBaslik);
        ustBar.addView(yaziBaslik);

        Button dugmeDuzenle = new Button(activity);
        dugmeDuzenle.setText("✏️");
        dugmeDuzenle.setBackgroundResource(R.drawable.kart_arkaplan);
        dugmeDuzenle.setTextColor(Color.WHITE);
        int dp36 = ArayuzYardimcisi.dpToPx(activity, 36);
        LinearLayout.LayoutParams lpBtn = new LinearLayout.LayoutParams(dp36, dp36);
        dugmeDuzenle.setLayoutParams(lpBtn);
        ustBar.addView(dugmeDuzenle);
        kok.addView(ustBar);

        // İçerik Izgarası
        final GridView izgara = new GridView(activity);
        izgara.setNumColumns(4);
        izgara.setGravity(android.view.Gravity.CENTER);
        izgara.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        int h = ArayuzYardimcisi.dpToPx(activity, 220);
        izgara.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, h));

        final List<UygulamaBilgisi> goruntulenenUygulamalar = new ArrayList<UygulamaBilgisi>();
        final int[] aktifSayfaRef = new int[]{0};

        final KlasorUygulamaAdaptoru adaptor = new KlasorUygulamaAdaptoru(activity, goruntulenenUygulamalar, klasor.id);
        izgara.setAdapter(adaptor);
        kok.addView(izgara);

        // Sayfa Gösterge Çubuğu (◀  ● ○ ○  ▶)
        final LinearLayout sayfaCubugu = new LinearLayout(activity);
        sayfaCubugu.setOrientation(LinearLayout.HORIZONTAL);
        sayfaCubugu.setGravity(android.view.Gravity.CENTER_VERTICAL);
        sayfaCubugu.setPadding(0, pad / 4, 0, pad / 4);

        final Button btnOnceki = new Button(activity);
        btnOnceki.setText("◀");
        btnOnceki.setBackgroundColor(Color.TRANSPARENT);
        btnOnceki.setTextColor(Color.WHITE);
        btnOnceki.setTextSize(13);
        btnOnceki.setLayoutParams(new LinearLayout.LayoutParams(dp36, dp36));
        sayfaCubugu.addView(btnOnceki);

        final TextView yaziSayfaGosterge = new TextView(activity);
        yaziSayfaGosterge.setGravity(android.view.Gravity.CENTER);
        yaziSayfaGosterge.setTextColor(Color.WHITE);
        yaziSayfaGosterge.setTextSize(13);
        LinearLayout.LayoutParams lpGosterge = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        yaziSayfaGosterge.setLayoutParams(lpGosterge);
        sayfaCubugu.addView(yaziSayfaGosterge);

        final Button btnSonraki = new Button(activity);
        btnSonraki.setText("▶");
        btnSonraki.setBackgroundColor(Color.TRANSPARENT);
        btnSonraki.setTextColor(Color.WHITE);
        btnSonraki.setTextSize(13);
        btnSonraki.setLayoutParams(new LinearLayout.LayoutParams(dp36, dp36));
        sayfaCubugu.addView(btnSonraki);

        kok.addView(sayfaCubugu);

        // Sayfa Güncelleme Koordinatörü
        final Runnable sayfaGuncelleyici = new Runnable() {
            @Override
            public void run() {
                int toplam = klasorUygulamalari.size();
                int toplamSayfa = toplamSayfaHesapla(toplam);
                if (aktifSayfaRef[0] >= toplamSayfa) {
                    aktifSayfaRef[0] = Math.max(0, toplamSayfa - 1);
                }
                if (aktifSayfaRef[0] < 0) {
                    aktifSayfaRef[0] = 0;
                }

                goruntulenenUygulamalar.clear();
                goruntulenenUygulamalar.addAll(sayfaOgesiGetir(klasorUygulamalari, aktifSayfaRef[0]));
                adaptor.notifyDataSetChanged();

                if (toplamSayfa <= 1) {
                    sayfaCubugu.setVisibility(View.GONE);
                } else {
                    sayfaCubugu.setVisibility(View.VISIBLE);
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < toplamSayfa; i++) {
                        if (i > 0) sb.append("  ");
                        sb.append(i == aktifSayfaRef[0] ? "●" : "○");
                    }
                    yaziSayfaGosterge.setText(sb.toString());
                    btnOnceki.setEnabled(aktifSayfaRef[0] > 0);
                    btnOnceki.setAlpha(aktifSayfaRef[0] > 0 ? 1.0f : 0.3f);
                    btnSonraki.setEnabled(aktifSayfaRef[0] < toplamSayfa - 1);
                    btnSonraki.setAlpha(aktifSayfaRef[0] < toplamSayfa - 1 ? 1.0f : 0.3f);
                }
            }
        };

        // Sayfa Gezinme Butonları
        btnOnceki.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (aktifSayfaRef[0] > 0) {
                    aktifSayfaRef[0]--;
                    sayfaGuncelleyici.run();
                }
            }
        });

        btnSonraki.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int toplam = klasorUygulamalari.size();
                int toplamSayfa = toplamSayfaHesapla(toplam);
                if (aktifSayfaRef[0] < toplamSayfa - 1) {
                    aktifSayfaRef[0]++;
                    sayfaGuncelleyici.run();
                }
            }
        });

        // Dokunmatik Yatay Kaydırma (Swipe Gesture)
        final float[] dokunmaX = new float[1];
        final float[] dokunmaY = new float[1];
        izgara.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        dokunmaX[0] = event.getX();
                        dokunmaY[0] = event.getY();
                        break;
                    case MotionEvent.ACTION_UP:
                        float farkX = event.getX() - dokunmaX[0];
                        float farkY = event.getY() - dokunmaY[0];
                        if (Math.abs(farkX) > 80 && Math.abs(farkX) > Math.abs(farkY) * 1.5f) {
                            int toplamSayfa = toplamSayfaHesapla(klasorUygulamalari.size());
                            if (farkX < 0 && aktifSayfaRef[0] < toplamSayfa - 1) {
                                // Sola kaydırma -> Sonraki Sayfa
                                aktifSayfaRef[0]++;
                                sayfaGuncelleyici.run();
                                return true;
                            } else if (farkX > 0 && aktifSayfaRef[0] > 0) {
                                // Sağa kaydırma -> Önceki Sayfa
                                aktifSayfaRef[0]--;
                                sayfaGuncelleyici.run();
                                return true;
                            }
                        }
                        break;
                }
                return false;
            }
        });

        // Adaptör Dinleyicisi
        adaptor.setDinleyici(new KlasorUygulamaAdaptoru.KlasorEtkilesimDinleyicisi() {
            @Override
            public void onUygulamaTiklandi(UygulamaBilgisi app) {
                uygulamayiBaslat(activity, app);
            }

            @Override
            public void onUygulamaPopup(UygulamaBilgisi app, View kaynakView, int pozisyon) {
                final SuruklemeVerisi klasorVerisi = new SuruklemeVerisi(app, klasor.id, pozisyon);
                HizliEylemlerDiyalogu.gosterNovaPopup(
                        activity,
                        kaynakView,
                        app,
                        klasorVerisi,
                        new HizliEylemlerDiyalogu.IslemDinleyici() {
                            @Override
                            public void listeYenile() {
                                if (activity instanceof AnaEkranActivity) {
                                    ((AnaEkranActivity) activity).uygulamalariYukle();
                                }
                                if (dinleyici != null) dinleyici.onKlasorGuncellendi();
                            }
                        },
                        new Runnable() {
                            @Override
                            public void run() {
                                klasordenCikarIsle(activity, klasor, app, klasorUygulamalari, sayfaGuncelleyici, dinleyici);
                            }
                        }
                );
            }

            @Override
            public boolean onUygulamaSurukle(UygulamaBilgisi app, View kaynakView, int pozisyon) {
                if (activity instanceof AnaEkranActivity) {
                    return ((AnaEkranActivity) activity).suruklemeBaslat(
                            kaynakView,
                            new SuruklemeVerisi(app, klasor.id, pozisyon)
                    );
                }
                return false;
            }
        });

        // İlk sayfa içeriklerini yükle
        sayfaGuncelleyici.run();

        // Alt Eylem Butonları (Tasarım Felsefesi: AkisSatiriLayout + Sabit Yükseklik Yok)
        AkisSatiriLayout altBar = new AkisSatiriLayout(activity);
        altBar.setPadding(0, pad / 2, 0, 0);

        Button dugmeEkle = ArayuzYardimcisi.dugmeOlustur(activity, activity.getString(R.string.klasor_uygulama_ekle_dugme), R.color.renk_vurgu, false);
        altBar.addView(dugmeEkle);

        Button dugmeSil = ArayuzYardimcisi.dugmeOlustur(activity, activity.getString(R.string.klasor_sil_dugme), R.color.renk_tehlike_silik, false);
        altBar.addView(dugmeSil);

        kok.addView(altBar);

        int ekranW = activity.getResources().getDisplayMetrics().widthPixels;
        int kartW = Math.min(ekranW - ArayuzYardimcisi.dpToPx(activity, 32), ArayuzYardimcisi.dpToPx(activity, 340));
        FrameLayout.LayoutParams kartLp = new FrameLayout.LayoutParams(kartW, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        backdrop.addView(kok, kartLp);

        if (Build.VERSION.SDK_INT >= 11) {
            kok.setOnDragListener(new View.OnDragListener() {
                @Override
                public boolean onDrag(View v, DragEvent event) {
                    int act = event.getAction();
                    if (act == DragEvent.ACTION_DRAG_STARTED) return true;
                    if (act == DragEvent.ACTION_DRAG_ENTERED || act == DragEvent.ACTION_DRAG_LOCATION) {
                        cikisZamanlayicisiniIptalEt();
                        return true;
                    }
                    return false;
                }
            });

            backdrop.setOnDragListener(new View.OnDragListener() {
                @Override
                public boolean onDrag(View v, DragEvent event) {
                    switch (event.getAction()) {
                        case DragEvent.ACTION_DRAG_STARTED:
                            return true;
                        case DragEvent.ACTION_DRAG_ENTERED:
                        case DragEvent.ACTION_DRAG_LOCATION:
                            Object state = event.getLocalState();
                            boolean klasorden = (state instanceof SuruklemeVerisi)
                                    && ((SuruklemeVerisi) state).kaynakTuru == SuruklemeVerisi.KAYNAK_KLASOR;
                            if (klasorden && bekleyenCikisKapatma == null) {
                                bekleyenCikisKapatma = new Runnable() {
                                    @Override
                                    public void run() {
                                        bekleyenCikisKapatma = null;
                                        kapat();
                                    }
                                };
                                ArkaPlanHavuzu.anaKanaldaGecikmeliCalistir(bekleyenCikisKapatma, 220);
                            }
                            return true;
                        case DragEvent.ACTION_DRAG_EXITED:
                        case DragEvent.ACTION_DROP:
                        case DragEvent.ACTION_DRAG_ENDED:
                            cikisZamanlayicisiniIptalEt();
                            return false;
                    }
                    return false;
                }
            });
        }

        // Klasör adını düzenle
        dugmeDuzenle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ArayuzYardimcisi.kilitliMiVeUyar(activity)) {
                    return;
                }
                AyarDiyalogYardimcisi.metinGirdiDiyalogu(activity, activity.getString(R.string.klasor_ad_degistir_baslik), klasor.ad, null, new AyarDiyalogYardimcisi.MetinGirdiDinleyicisi() {
                    @Override
                    public void onMetinGirildi(String yeniAd) {
                        if (yeniAd.length() > 0) {
                            klasor.ad = yeniAd;
                            MasaustuModelDeposu.klasorAdiDegistir(activity, klasor.id, yeniAd);
                            yaziBaslik.setText("📁 " + yeniAd);
                            if (dinleyici != null) dinleyici.onKlasorGuncellendi();
                        }
                    }
                });
            }
        });

        // Klasöre uygulama ekle checklist
        dugmeEkle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ArayuzYardimcisi.kilitliMiVeUyar(activity)) {
                    return;
                }
                final List<UygulamaBilgisi> eklenebilirler = new ArrayList<UygulamaBilgisi>();
                for (UygulamaBilgisi app : tumUygulamalar) {
                    if (app == null) continue;
                    String kimlik = app.getBilesenKimligi();
                    boolean zatenVar = false;
                    for (String p : klasor.paketler) {
                        if (UygulamaBilgisi.bilesenEslesiyorMu(p, kimlik)) {
                            zatenVar = true;
                            break;
                        }
                    }
                    if (!zatenVar) {
                        eklenebilirler.add(app);
                    }
                }

                CharSequence[] basliklar = new CharSequence[eklenebilirler.size()];
                final boolean[] secimler = new boolean[eklenebilirler.size()];
                for (int i = 0; i < eklenebilirler.size(); i++) {
                    basliklar[i] = eklenebilirler.get(i).etiket;
                }

                AyarDiyalogYardimcisi.cokluSecimDiyalogu(
                    activity,
                    activity.getString(R.string.klasore_ekle_baslik_bicim, klasor.ad),
                    basliklar,
                    secimler,
                    activity.getString(R.string.tamam),
                    new AyarDiyalogYardimcisi.CokluSecimDinleyicisi() {
                        @Override
                        public void onOnaylandi(boolean[] sonSecimler) {
                            boolean eklendi = false;
                            for (int i = 0; i < sonSecimler.length; i++) {
                                if (sonSecimler[i]) {
                                    UygulamaBilgisi app = eklenebilirler.get(i);
                                    String appKimlik = app.getBilesenKimligi();
                                    boolean eklendiSonuc = MasaustuModelDeposu.klasoreUygulamaEkle(activity, klasor.id, appKimlik);
                                    if (eklendiSonuc) {
                                        klasor.paketler.add(appKimlik);
                                        klasorUygulamalari.add(app);
                                        eklendi = true;
                                    }
                                }
                            }
                            if (eklendi) {
                                sayfaGuncelleyici.run();
                                if (dinleyici != null) dinleyici.onKlasorGuncellendi();
                                ArayuzYardimcisi.toast(activity, activity.getString(R.string.klasor_uygulamalar_eklendi));
                            }
                        }
                    }
                );
            }
        });

        // Klasörü sil
        dugmeSil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ArayuzYardimcisi.kilitliMiVeUyar(activity)) {
                    return;
                }
                AyarDiyalogYardimcisi.onayDiyalogu(
                    activity,
                    activity.getString(R.string.klasoru_sil_baslik),
                    activity.getString(R.string.klasoru_sil_onay_mesaj, klasor.ad),
                    activity.getString(R.string.sil),
                    new Runnable() {
                        @Override
                        public void run() {
                            MasaustuModelDeposu.klasoruSilVeMasaustuneDok(activity, klasor.id);
                            kapat();
                            if (dinleyici != null) dinleyici.onKlasorGuncellendi();
                            ArayuzYardimcisi.toast(activity, activity.getString(R.string.klasor_silindi_dok_bildirim, klasor.ad));
                        }
                    }
                );
            }
        });

        aktifBackdropRef = new WeakReference<ViewGroup>(backdrop);
        if (onKapatildi != null) {
            backdrop.setTag(onKapatildi);
            aktifOnKapatildiRef = new WeakReference<Runnable>(onKapatildi);
        } else {
            aktifOnKapatildiRef = null;
        }
        kokDuzeni.addView(backdrop, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.bringToFront();
    }

    private static void uygulamayiBaslat(final Activity activity, final UygulamaBilgisi app) {
        ArayuzYardimcisi.guvenliUygulamaBaslat(activity, app, new Runnable() {
            @Override
            public void run() {
                kapat();
            }
        });
    }

    private static void klasordenCikarIsle(
        final Activity activity,
        final KlasorOzet klasor,
        final UygulamaBilgisi secilen,
        final List<UygulamaBilgisi> klasorUygulamalari,
        final Runnable sayfaGuncelleyici,
        final KlasorGuncellemeDinleyicisi dinleyici
    ) {
        if (activity == null || secilen == null || klasor == null) return;
        if (ArayuzYardimcisi.kilitliMiVeUyar(activity)) {
            return;
        }
        String secilenKimlik = secilen.getBilesenKimligi();
        int sonuc = MasaustuModelDeposu.klasordenUygulamaCikar(activity, klasor.id, secilenKimlik);

        if (sonuc == MasaustuKlasorDeposu.CIKARIM_BASARISIZ) {
            ArayuzYardimcisi.toast(activity, activity.getString(R.string.klasor_cikarilamadi));
            return;
        }

        klasorUygulamalari.remove(secilen);

        if (sonuc == MasaustuKlasorDeposu.CIKARIM_VE_COZULDU) {
            kapat();
            ArayuzYardimcisi.toast(activity, activity.getString(R.string.klasor_cikarildi_cozuldu, secilen.etiket));
        } else if (sonuc == MasaustuKlasorDeposu.CIKARIM_VE_SILINDI) {
            kapat();
            ArayuzYardimcisi.toast(activity, activity.getString(R.string.klasor_cikarildi_silindi, secilen.etiket));
        } else {
            for (int i = klasor.paketler.size() - 1; i >= 0; i--) {
                if (UygulamaBilgisi.bilesenEslesiyorMu(klasor.paketler.get(i), secilenKimlik)) {
                    klasor.paketler.remove(i);
                }
            }
            if (sayfaGuncelleyici != null) sayfaGuncelleyici.run();
            ArayuzYardimcisi.toast(activity, activity.getString(R.string.klasor_uygulama_cikarildi, secilen.etiket));
        }

        if (dinleyici != null) dinleyici.onKlasorGuncellendi();
    }

    private static class KlasorUygulamaAdaptoru extends BaseAdapter {
        public interface KlasorEtkilesimDinleyicisi {
            void onUygulamaTiklandi(UygulamaBilgisi app);
            void onUygulamaPopup(UygulamaBilgisi app, View kaynakView, int pozisyon);
            boolean onUygulamaSurukle(UygulamaBilgisi app, View kaynakView, int pozisyon);
        }

        private Activity activity;
        private List<UygulamaBilgisi> liste;
        private String klasorId;
        private KlasorEtkilesimDinleyicisi dinleyici;

        public KlasorUygulamaAdaptoru(Activity activity, List<UygulamaBilgisi> liste, String klasorId) {
            this.activity = activity;
            this.liste = liste;
            this.klasorId = klasorId;
        }

        public void setDinleyici(KlasorEtkilesimDinleyicisi dinleyici) {
            this.dinleyici = dinleyici;
        }

        @Override public int getCount() { return liste != null ? liste.size() : 0; }
        @Override public Object getItem(int position) { return liste != null ? liste.get(position) : null; }
        @Override public long getItemId(int position) { return position; }

        @Override
        public View getView(final int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(activity).inflate(R.layout.oge_uygulama, parent, false);
            }

            final UygulamaBilgisi app = (UygulamaBilgisi) getItem(position);
            if (app != null) {
                ArayuzYardimcisi.uygulamaGorunumuBagla(activity, convertView, app);

                NovaUzunBasmaYardimcisi.bagla(activity, convertView, new NovaUzunBasmaYardimcisi.UzunBasmaAksiyonu() {
                    @Override
                    public void onPopupGoster(View kaynakView) {
                        if (dinleyici != null) dinleyici.onUygulamaPopup(app, kaynakView, position);
                    }

                    @Override
                    public boolean onSuruklemeBaslat(View kaynakView) {
                        return dinleyici != null && dinleyici.onUygulamaSurukle(app, kaynakView, position);
                    }

                    @Override
                    public void onKisaTiklama(View kaynakView) {
                        if (dinleyici != null) dinleyici.onUygulamaTiklandi(app);
                    }
                });
            }

            return convertView;
        }
    }
}
