package com.vezir.launcher.sistem;

import com.vezir.launcher.yardimci.ArkaPlanHavuzu;
import com.vezir.launcher.yardimci.CekmeceSiralamasi;
import com.vezir.launcher.yardimci.LauncherLog;
import com.vezir.launcher.model.UygulamaBilgisi;
import com.vezir.launcher.depo.YedeklemeYoneticisi;
import com.vezir.launcher.yardimci.UyumYardimcisi;




import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Build;

import java.util.ArrayList;
import java.util.List;

/**
 * Tam Ekran - Merkezi Uygulama Yükleme Motoru (App Loader SSOT)
 * Cihazdaki yüklü uygulamaları tek noktadan sorgular, SimgeOnbellegi ile entegre eder,
 * gizli uygulamaları filtreler ve Türkçe alfabetik/özel sıralama ile sunar (AOSP Launcher3 / Nova Modeli).
 */
public final class UygulamaYukleyici {

    /**
     * Arka plan uygulama yüklemesi tamamlandığında UI iş parçacığında çağrılır.
     */
    public interface YuklemeDinleyicisi {
        void onYuklendi(List<UygulamaBilgisi> uygulamalar);
    }

    private UygulamaYukleyici() {}

    /**
     * Cihazdaki tüm başlatılabilir uygulamaları SimgeOnbellegi kullanarak yükler.
     *
     * @param context Bağlam
     * @param gizlileriFiltrele True ise YedeklemeYoneticisi'ndeki gizli paketler elenir.
     * @param simgeMotoru İsteğe bağlı SimgePaketiYoneticisi (null verilebilir).
     * @return Hazır UygulamaBilgisi listesi
     */
    public static List<UygulamaBilgisi> yukle(Context context, boolean gizlileriFiltrele, SimgePaketiYoneticisi simgeMotoru) {
        if (context == null) return new ArrayList<UygulamaBilgisi>();

        PackageManager pm = context.getPackageManager();
        Intent anaNiyet = new Intent(Intent.ACTION_MAIN, null);
        anaNiyet.addCategory(Intent.CATEGORY_LAUNCHER);

        List<ResolveInfo> yayinlananlar = null;
        try {
            yayinlananlar = UyumYardimcisi.aktiviteSorgula(pm, anaNiyet);
        } catch (Throwable t) {
            LauncherLog.w("UygulamaYukleyici", "queryIntentActivities hatasi", t);
        }

        List<UygulamaBilgisi> sonuc = new ArrayList<UygulamaBilgisi>();
        if (yayinlananlar == null) return sonuc;

        String kendiPaketimiz = context.getPackageName();
        List<String> gizliListesi = gizlileriFiltrele ? YedeklemeYoneticisi.gizlenenleriAl(context) : null;

        for (ResolveInfo info : yayinlananlar) {
            if (info == null || info.activityInfo == null) continue;
            String paket = info.activityInfo.packageName;
            if (kendiPaketimiz.equals(paket)) continue;
            if (gizliListesi != null && gizliListesi.contains(paket)) continue;

            SimgeOnbellegi.OnbellekOgesi oge = SimgeOnbellegi.getirVeyaYukle(context, pm, info, simgeMotoru);
            if (oge != null) {
                sonuc.add(new UygulamaBilgisi(oge.etiket, paket, info.activityInfo.name, oge.simge));
            }
        }

        if (Build.VERSION.SDK_INT >= 21) {
            sonuc.addAll(IsProfiliYardimcisi.isProfiliUygulamalariniYukle(context, kendiPaketimiz, gizliListesi));
        }

        CekmeceSiralamasi.sirala(context, sonuc);
        return sonuc;
    }

    /**
     * Tüm uygulamaları yükler (gizli olanlar dahil, simge paketi varsayılan).
     */
    public static List<UygulamaBilgisi> tumunuYukle(Context context) {
        return yukle(context, false, null);
    }

    /**
     * Tüm uygulamaları arka plan iş havuzunda yükler ve sonuçları Activity canlıysa
     * ana iş parçacığına (UI thread) iletir.
     */
    public static void tumunuAsenkronYukle(final Activity aktivite, final YuklemeDinleyicisi dinleyici) {
        if (aktivite == null || dinleyici == null) return;
        final Context appCtx = aktivite.getApplicationContext();
        ArkaPlanHavuzu.calistir(new Runnable() {
            @Override
            public void run() {
                final List<UygulamaBilgisi> yuklenen = tumunuYukle(appCtx);
                ArkaPlanHavuzu.anaKanaldaCalistir(new Runnable() {
                    @Override
                    public void run() {
                        if (!aktiviteCanliMi(aktivite)) return;
                        dinleyici.onYuklendi(yuklenen);
                    }
                });
            }
        });
    }

    /**
     * Activity'nin hâlâ açık ve diyalog göstermeye uygun olup olmadığını API 8+ uyumlu denetler.
     */
    public static boolean aktiviteCanliMi(Activity aktivite) {
        if (aktivite == null || aktivite.isFinishing()) return false;
        if (Build.VERSION.SDK_INT >= 17 && aktivite.isDestroyed()) return false;
        return true;
    }
}
