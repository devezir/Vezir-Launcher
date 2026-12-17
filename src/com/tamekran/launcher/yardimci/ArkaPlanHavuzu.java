package com.tamekran.launcher.yardimci;


import com.tamekran.launcher.*;
import com.tamekran.launcher.R;
import com.tamekran.launcher.arayuz.*;
import com.tamekran.launcher.depo.*;
import com.tamekran.launcher.model.*;
import com.tamekran.launcher.sistem.*;
import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tam Ekran - Merkezi Arka Plan İş Havuzu (Shared Thread Pool)
 * Kontrolsüz ham Thread açmak yerine tek bir daemon ExecutorService üzerinden
 * APK paylaşımı, güncelleme kontrolü ve otomatik yedekleme gibi G/Ç işlerini yürütür.
 */
public final class ArkaPlanHavuzu {

    private static final AtomicInteger SAYAC = new AtomicInteger(1);
    private static final ExecutorService HAVUZ = Executors.newFixedThreadPool(3, new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "TamEkran-IO-" + SAYAC.getAndIncrement());
            t.setDaemon(true);
            t.setPriority(Thread.NORM_PRIORITY - 1);
            return t;
        }
    });

    private static volatile Handler anaKanal;

    private ArkaPlanHavuzu() {}

    public static void calistir(Runnable gorev) {
        if (gorev == null) return;
        try {
            HAVUZ.execute(gorev);
        } catch (Exception t) {
            LauncherLog.w("ArkaPlanHavuzu", "Arka plan gorevi baslatilamadi", t);
        }
    }

    private static Handler getAnaKanalDahili() {
        if (anaKanal == null) {
            anaKanal = new Handler(Looper.getMainLooper());
        }
        return anaKanal;
    }

    public static void anaKanaldaCalistir(Runnable gorev) {
        if (gorev == null) return;
        try {
            getAnaKanalDahili().post(gorev);
        } catch (Exception t) {
            LauncherLog.w("ArkaPlanHavuzu", "Ana kanal gorevi gonderilemedi", t);
        }
    }

    public static void anaKanaldaGecikmeliCalistir(Runnable gorev, long gecikmeMs) {
        if (gorev == null) return;
        try {
            getAnaKanalDahili().postDelayed(gorev, Math.max(0L, gecikmeMs));
        } catch (Exception t) {
            LauncherLog.w("ArkaPlanHavuzu", "Gecikmeli ana kanal gorevi gonderilemedi", t);
        }
    }

    public static void anaKanalGoreviIptalEt(Runnable gorev) {
        if (gorev == null || anaKanal == null) return;
        try {
            anaKanal.removeCallbacks(gorev);
        } catch (Exception t) {
            LauncherLog.w("ArkaPlanHavuzu", "Ana kanal gorevi iptal edilemedi", t);
        }
    }
}
