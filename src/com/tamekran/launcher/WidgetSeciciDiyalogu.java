package com.tamekran.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Tam Ekran - 2 Aşamalı Koyu Ekran Aracı (Widget & Dahili Araç) Seçici Diyalogu (SRP)
 * 1. Aşama: Uygulama grupları (Tam Ekran her zaman en üstte sabit).
 * 2. Aşama: Seçilen uygulamanın ekran araçları ve canlı arama filtresi.
 */
public final class WidgetSeciciDiyalogu {

    public interface SecimDinleyicisi {
        void onAracSecildi(WidgetYoneticisi.EkranAraciOgesi secilen);
    }

    private WidgetSeciciDiyalogu() {}

    public static void goster(
            final Activity activity,
            final List<WidgetYoneticisi.WidgetGrubu> tumGruplar,
            final SecimDinleyicisi dinleyici) {
        if (activity == null || tumGruplar == null || tumGruplar.isEmpty()) return;

        final List<WidgetYoneticisi.WidgetGrubu> gorunenGruplar = new ArrayList<WidgetYoneticisi.WidgetGrubu>(tumGruplar);
        final List<WidgetYoneticisi.EkranAraciOgesi> gorunenWidgetlar = new ArrayList<WidgetYoneticisi.EkranAraciOgesi>();
        final WidgetYoneticisi.WidgetGrubu[] seciliGrup = new WidgetYoneticisi.WidgetGrubu[1];

        int pad16 = ArayuzYardimcisi.dpToPx(activity, 16);
        int pad8 = ArayuzYardimcisi.dpToPx(activity, 8);
        LinearLayout kok = new LinearLayout(activity);
        kok.setOrientation(LinearLayout.VERTICAL);
        kok.setBackgroundColor(activity.getResources().getColor(R.color.renk_panel));
        kok.setPadding(pad16, pad16, pad16, pad16);

        final TextView yaziBaslik = new TextView(activity);
        yaziBaslik.setText(activity.getString(R.string.widget_sec_baslik, tumGruplar.size()));
        yaziBaslik.setTextSize(17);
        yaziBaslik.setTypeface(null, Typeface.BOLD);
        yaziBaslik.setTextColor(activity.getResources().getColor(R.color.renk_yazi_ana));
        yaziBaslik.setPadding(0, 0, 0, pad8);
        kok.addView(yaziBaslik);

        final EditText girdiAra = new EditText(activity);
        girdiAra.setHint(R.string.widget_ara_ipucu);
        girdiAra.setHintTextColor(activity.getResources().getColor(R.color.renk_yazi_ikincil));
        girdiAra.setTextColor(activity.getResources().getColor(R.color.renk_yazi_ana));
        girdiAra.setTextSize(14);
        girdiAra.setSingleLine(true);
        girdiAra.setBackgroundResource(R.drawable.arama_arkaplan);
        int minH = activity.getResources().getDimensionPixelSize(R.dimen.buton_min_yukseklik);
        girdiAra.setMinimumHeight(minH);
        girdiAra.setPadding(pad16, pad8, pad16, pad8);
        LinearLayout.LayoutParams lpAra = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpAra.bottomMargin = pad8;
        girdiAra.setLayoutParams(lpAra);
        kok.addView(girdiAra);

        final ListView listeGorunumu = new ListView(activity);
        listeGorunumu.setDivider(new android.graphics.drawable.ColorDrawable(
                activity.getResources().getColor(R.color.renk_ayirici)));
        listeGorunumu.setDividerHeight(1);
        int listeYukseklik = Math.min(
                ArayuzYardimcisi.dpToPx(activity, 360),
                (int) (activity.getResources().getDisplayMetrics().heightPixels * 0.52f));
        LinearLayout.LayoutParams lpListe = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, listeYukseklik);
        lpListe.bottomMargin = pad8;
        listeGorunumu.setLayoutParams(lpListe);
        kok.addView(listeGorunumu);

        AkisSatiriLayout altBar = new AkisSatiriLayout(activity);
        final Button btnGeri = ArayuzYardimcisi.dugmeOlustur(
                activity, activity.getString(R.string.widget_geri_uygulamalar), R.color.renk_vurgu, false);
        btnGeri.setVisibility(View.GONE);
        altBar.addView(btnGeri);
        Button btnIptal = ArayuzYardimcisi.dugmeOlustur(
                activity, activity.getString(R.string.iptal), R.color.renk_yazi_ikincil, false);
        altBar.addView(btnIptal);
        kok.addView(altBar);

        final BaseAdapter adapter = new BaseAdapter() {
            @Override
            public int getCount() {
                return seciliGrup[0] == null ? gorunenGruplar.size() : gorunenWidgetlar.size();
            }

            @Override
            public Object getItem(int position) {
                return seciliGrup[0] == null ? gorunenGruplar.get(position) : gorunenWidgetlar.get(position);
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                LinearLayout layout;
                ImageView simgeView;
                TextView baslikView;
                TextView altBaslikView;
                TextView okView;

                if (convertView == null) {
                    layout = new LinearLayout(activity);
                    layout.setOrientation(LinearLayout.HORIZONTAL);
                    layout.setGravity(Gravity.CENTER_VERTICAL);
                    int p12 = ArayuzYardimcisi.dpToPx(activity, 12);
                    int p8 = ArayuzYardimcisi.dpToPx(activity, 8);
                    layout.setPadding(p8, p8, p8, p8);

                    simgeView = new ImageView(activity);
                    int s40 = ArayuzYardimcisi.dpToPx(activity, 40);
                    LinearLayout.LayoutParams lpSimge = new LinearLayout.LayoutParams(s40, s40);
                    lpSimge.rightMargin = p12;
                    simgeView.setLayoutParams(lpSimge);
                    simgeView.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    layout.addView(simgeView);

                    LinearLayout metinKutusu = new LinearLayout(activity);
                    metinKutusu.setOrientation(LinearLayout.VERTICAL);
                    metinKutusu.setLayoutParams(new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

                    baslikView = new TextView(activity);
                    baslikView.setTextSize(15);
                    baslikView.setTypeface(null, Typeface.BOLD);
                    baslikView.setTextColor(activity.getResources().getColor(R.color.renk_yazi_ana));
                    metinKutusu.addView(baslikView);

                    altBaslikView = new TextView(activity);
                    altBaslikView.setTextSize(12);
                    metinKutusu.addView(altBaslikView);
                    layout.addView(metinKutusu);

                    okView = new TextView(activity);
                    okView.setText("›");
                    okView.setTextSize(20);
                    okView.setTextColor(activity.getResources().getColor(R.color.renk_yazi_ikincil));
                    okView.setPadding(p8, 0, 0, 0);
                    layout.addView(okView);

                    layout.setTag(new View[]{simgeView, baslikView, altBaslikView, okView});
                } else {
                    layout = (LinearLayout) convertView;
                    View[] tag = (View[]) layout.getTag();
                    simgeView = (ImageView) tag[0];
                    baslikView = (TextView) tag[1];
                    altBaslikView = (TextView) tag[2];
                    okView = (TextView) tag[3];
                }

                if (seciliGrup[0] == null) {
                    WidgetYoneticisi.WidgetGrubu grup = gorunenGruplar.get(position);
                    simgeView.setImageDrawable(grup.simge);
                    baslikView.setText(grup.uygulamaAdi);
                    altBaslikView.setTextColor(activity.getResources().getColor(R.color.renk_yazi_ikincil));
                    altBaslikView.setText(grup.dahiliGrup
                            ? activity.getString(R.string.widget_sayi_dahili, grup.widgetlar.size())
                            : activity.getString(R.string.widget_sayi, grup.widgetlar.size()));
                    okView.setVisibility(View.VISIBLE);
                } else {
                    WidgetYoneticisi.EkranAraciOgesi item = gorunenWidgetlar.get(position);
                    simgeView.setImageDrawable(item.simge);
                    baslikView.setText(item.aracAdi);
                    if (item.dahiliArac != null && item.aciklama != null && item.aciklama.length() > 0) {
                        altBaslikView.setTextColor(activity.getResources().getColor(R.color.renk_yazi_ikincil));
                        altBaslikView.setText(item.boyutMetni + " • " + item.aciklama);
                    } else {
                        altBaslikView.setTextColor(activity.getResources().getColor(R.color.renk_vurgu));
                        altBaslikView.setText(activity.getString(R.string.widget_boyut_etiket, item.boyutMetni));
                    }
                    okView.setVisibility(View.GONE);
                }
                return layout;
            }
        };
        listeGorunumu.setAdapter(adapter);

        final Runnable listeyiYenile = new Runnable() {
            @Override
            public void run() {
                String sorgu = girdiAra.getText() != null ? girdiAra.getText().toString() : "";
                if (seciliGrup[0] == null) {
                    gorunenGruplar.clear();
                    gorunenGruplar.addAll(WidgetYoneticisi.filtreleGruplar(tumGruplar, sorgu));
                    yaziBaslik.setText(activity.getString(R.string.widget_sec_baslik, gorunenGruplar.size()));
                    btnGeri.setVisibility(View.GONE);
                } else {
                    gorunenWidgetlar.clear();
                    gorunenWidgetlar.addAll(WidgetYoneticisi.filtreleWidgetlar(seciliGrup[0].widgetlar, sorgu));
                    yaziBaslik.setText(seciliGrup[0].uygulamaAdi + " (" + gorunenWidgetlar.size() + ")");
                    btnGeri.setVisibility(View.VISIBLE);
                }
                adapter.notifyDataSetChanged();
            }
        };

        girdiAra.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                listeyiYenile.run();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        final AlertDialog diyalog = new AlertDialog.Builder(activity)
                .setView(kok)
                .create();

        btnGeri.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                seciliGrup[0] = null;
                girdiAra.setText("");
                listeyiYenile.run();
            }
        });

        btnIptal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                diyalog.dismiss();
            }
        });

        diyalog.setOnKeyListener(new DialogInterface.OnKeyListener() {
            @Override
            public boolean onKey(DialogInterface dialog, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP && seciliGrup[0] != null) {
                    seciliGrup[0] = null;
                    girdiAra.setText("");
                    listeyiYenile.run();
                    return true;
                }
                return false;
            }
        });

        listeGorunumu.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (seciliGrup[0] == null) {
                    seciliGrup[0] = gorunenGruplar.get(position);
                    girdiAra.setText("");
                    listeyiYenile.run();
                } else {
                    WidgetYoneticisi.EkranAraciOgesi secilen = gorunenWidgetlar.get(position);
                    diyalog.dismiss();
                    if (dinleyici != null) {
                        dinleyici.onAracSecildi(secilen);
                    }
                }
            }
        });

        diyalog.show();
    }
}
