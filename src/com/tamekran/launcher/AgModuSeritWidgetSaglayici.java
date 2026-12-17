package com.tamekran.launcher;


import com.tamekran.launcher.arayuz.*;
import com.tamekran.launcher.depo.*;
import com.tamekran.launcher.model.*;
import com.tamekran.launcher.sistem.*;
import com.tamekran.launcher.yardimci.*;
/**
 * 4x1 Yatay Şerit Mobil Ağ Modu (2G/3G/4G/5G) Sistem Widget Sağlayıcısı.
 */
public class AgModuSeritWidgetSaglayici extends AgModuWidgetTemelSaglayici {
    @Override
    protected boolean seritMi() {
        return true;
    }
}
