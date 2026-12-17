package com.vezir.launcher.sistem;

import com.vezir.launcher.AgModuKompaktWidgetSaglayici;
import com.vezir.launcher.AgModuSeritWidgetSaglayici;
import com.vezir.launcher.AgModuWidgetAyarActivity;
import com.vezir.launcher.AgModuYonlendirmeActivity;
import com.vezir.launcher.depo.AyarBankasi;
import com.vezir.launcher.yardimci.LauncherLog;
import com.vezir.launcher.R;




import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.view.View;
import android.widget.RemoteViews;

import java.util.List;

/**
 * Tam Ekran - 2G/3G/4G/5G Çift SIM Sistem Widget'ları Ortak Taban Sınıfı.
 * Hem 1x1 Kompakt hem 4x1 Yatay Şerit sağlayıcılarının güncelleme, tıklama
 * ve silme yaşam döngüsünü tek noktadan yönetir (DRY).
 */
public abstract class AgModuWidgetTemelSaglayici extends AppWidgetProvider {

    private static final String ACTION_WIDGET_YENILE = "com.vezir.launcher.ACTION_AG_WIDGET_YENILE";

    protected abstract boolean seritMi();

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        if (context == null || appWidgetManager == null || appWidgetIds == null) return;
        for (int widgetId : appWidgetIds) {
            widgetGuncelle(context, appWidgetManager, widgetId, seritMi());
        }
    }

    @Override
    public void onDeleted(Context context, int[] appWidgetIds) {
        if (context == null || appWidgetIds == null) return;
        for (int widgetId : appWidgetIds) {
            AyarBankasi.agWidgetAyarlariniSil(context, widgetId);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (context == null || intent == null) return;
        if (ACTION_WIDGET_YENILE.equals(intent.getAction())) {
            AppWidgetManager mgr = AppWidgetManager.getInstance(context);
            if (mgr == null) return;
            int[] ids = mgr.getAppWidgetIds(new ComponentName(context, getClass()));
            if (ids != null) {
                for (int id : ids) {
                    widgetGuncelle(context, mgr, id, seritMi());
                }
            }
        }
    }

    /**
     * Ana ekrandaki tüm Kompakt ve Yatay Şerit ağ widget'larını anında tazeler.
     */
    public static void tumAgWidgetlariniGuncelle(Context context) {
        if (context == null) return;
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(context);
            if (mgr == null) return;

            int[] kompaktIds = mgr.getAppWidgetIds(new ComponentName(context, AgModuKompaktWidgetSaglayici.class));
            if (kompaktIds != null) {
                for (int id : kompaktIds) {
                    widgetGuncelle(context, mgr, id, false);
                }
            }

            int[] seritIds = mgr.getAppWidgetIds(new ComponentName(context, AgModuSeritWidgetSaglayici.class));
            if (seritIds != null) {
                for (int id : seritIds) {
                    widgetGuncelle(context, mgr, id, true);
                }
            }
        } catch (Exception e) {
            LauncherLog.d("AgModuWidget", "Tum ag widgetlari guncellenemedi: " + e.getMessage());
        }
    }

    public static void widgetGuncelle(Context context, AppWidgetManager mgr, int widgetId, boolean serit) {
        if (context == null || mgr == null || widgetId <= 0) return;

        List<String> seciliModlar = AgNesliCozucu.seciliModlariCoz(
                AyarBankasi.getAgWidgetModlari(context, widgetId)
        );
        int subId = AyarBankasi.getAgWidgetSimSubId(context, widgetId);
        String simEtiketi = simEtiketiniCoz(context, widgetId, subId);
        String aktifNesil = CiftSimAgYardimcisi.aktifAgNesliniOku(context, subId);
        int nesilRengi = AgNesliCozucu.nesilRengiAl(aktifNesil);

        if (!serit) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_ag_modu_kompakt);
            views.setTextViewText(R.id.widget_ag_nesil, aktifNesil);
            views.setTextColor(R.id.widget_ag_nesil, nesilRengi);
            views.setTextViewText(R.id.widget_ag_ozet, AgNesliCozucu.gecisOzetiOlustur(seciliModlar));

            if (!simEtiketi.isEmpty()) {
                views.setViewVisibility(R.id.widget_ag_sim_etiket, View.VISIBLE);
                views.setTextViewText(R.id.widget_ag_sim_etiket, simEtiketi);
            } else {
                views.setViewVisibility(R.id.widget_ag_sim_etiket, View.GONE);
            }

            views.setOnClickPendingIntent(
                    R.id.widget_ag_ana_alan,
                    yonlendirmePendingIntent(context, widgetId, null, 1)
            );
            views.setOnClickPendingIntent(
                    R.id.widget_ag_ayar_buton,
                    ayarPendingIntent(context, widgetId, 2)
            );
            mgr.updateAppWidget(widgetId, views);
        } else {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_ag_modu_serit);
            views.setTextViewText(R.id.widget_serit_aktif_nesil, aktifNesil);
            views.setTextColor(R.id.widget_serit_aktif_nesil, nesilRengi);
            String gosterilenSim = simEtiketi.isEmpty()
                    ? context.getString(R.string.ag_widget_otomatik_sim)
                    : simEtiketi;
            views.setTextViewText(R.id.widget_serit_sim_etiket, gosterilenSim);

            views.setOnClickPendingIntent(
                    R.id.widget_serit_durum_alan,
                    yonlendirmePendingIntent(context, widgetId, null, 1)
            );

            int[] viewIdleri = new int[]{
                    R.id.widget_serit_mod_2g,
                    R.id.widget_serit_mod_3g,
                    R.id.widget_serit_mod_4g,
                    R.id.widget_serit_mod_5g
            };
            String[] nesiller = new String[]{
                    AgNesliCozucu.NESIL_2G,
                    AgNesliCozucu.NESIL_3G,
                    AgNesliCozucu.NESIL_4G,
                    AgNesliCozucu.NESIL_5G
            };

            for (int i = 0; i < viewIdleri.length; i++) {
                int viewId = viewIdleri[i];
                String nesil = nesiller[i];
                if (seciliModlar.contains(nesil)) {
                    views.setViewVisibility(viewId, View.VISIBLE);
                    boolean aktifMi = nesil.equals(aktifNesil);
                    views.setInt(
                            viewId,
                            "setBackgroundResource",
                            aktifMi ? R.drawable.widget_ag_cip_aktif : R.drawable.widget_ag_cip_pasif
                    );
                    views.setTextColor(viewId, aktifMi ? nesilRengi : 0xFFFFFFFF);
                    views.setOnClickPendingIntent(
                            viewId,
                            yonlendirmePendingIntent(context, widgetId, nesil, 3 + i)
                    );
                } else {
                    views.setViewVisibility(viewId, View.GONE);
                }
            }

            views.setOnClickPendingIntent(
                    R.id.widget_serit_ayar_buton,
                    ayarPendingIntent(context, widgetId, 7)
            );
            mgr.updateAppWidget(widgetId, views);
        }
    }

    public static String simEtiketiniCoz(Context context, int widgetId, int subId) {
        if (context == null || subId < 0) return "";
        String kayitli = AyarBankasi.getAgWidgetSimEtiketi(context, widgetId);
        if (!kayitli.isEmpty()) return kayitli;
        int slot = AyarBankasi.getAgWidgetSimSlot(context, widgetId);
        if (slot >= 0) {
            return "SIM " + (slot + 1);
        }
        return "SIM";
    }

    private static PendingIntent yonlendirmePendingIntent(Context context, int widgetId, String hedefMod, int offset) {
        Intent intent = new Intent(context, AgModuYonlendirmeActivity.class);
        intent.setData(Uri.parse("vezirlauncher://ag_widget/yonlendir/" + widgetId + "/" + offset));
        intent.putExtra(AgModuYonlendirmeActivity.EXTRA_WIDGET_ID, widgetId);
        if (hedefMod != null) {
            intent.putExtra(AgModuYonlendirmeActivity.EXTRA_HEDEF_MOD, hedefMod);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(
                context,
                widgetId * 16 + offset,
                intent,
                pendingIntentBayraklari()
        );
    }

    private static PendingIntent ayarPendingIntent(Context context, int widgetId, int offset) {
        Intent intent = new Intent(context, AgModuWidgetAyarActivity.class);
        intent.setAction(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE);
        intent.setData(Uri.parse("vezirlauncher://ag_widget/ayar/" + widgetId));
        intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(
                context,
                widgetId * 16 + offset,
                intent,
                pendingIntentBayraklari()
        );
    }

    private static int pendingIntentBayraklari() {
        int bayrak = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) {
            bayrak |= PendingIntent.FLAG_IMMUTABLE;
        }
        return bayrak;
    }
}
