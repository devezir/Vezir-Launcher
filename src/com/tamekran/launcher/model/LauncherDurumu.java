package com.tamekran.launcher.model;


import com.tamekran.launcher.*;
import com.tamekran.launcher.R;
import com.tamekran.launcher.arayuz.*;
import com.tamekran.launcher.depo.*;
import com.tamekran.launcher.sistem.*;
import com.tamekran.launcher.yardimci.*;
/**
 * Tam Ekran - Başlatıcı Durum Makinesi Sabitleri (LauncherState)
 * Uygulamanın aktif arayüz durumlarını tek merkezden tanımlar.
 */
public final class LauncherDurumu {
    public static final int NORMAL = 0;      // Normal masaüstü gezinme modu
    public static final int CEKMECE = 1;     // Tüm uygulamalar çekmecesi açık
    public static final int ARAMA = 2;       // Çekmece içi anlık arama / T9 filtresi aktif
    public static final int KLASOR = 3;      // Masaüstü veya dock klasör penceresi açık
    public static final int SURUKLEME = 4;   // Bir simge/arac havalandı ve sürükleniyor

    private LauncherDurumu() {}
}
