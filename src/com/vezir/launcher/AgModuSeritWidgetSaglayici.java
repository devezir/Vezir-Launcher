package com.vezir.launcher;

import com.vezir.launcher.sistem.AgModuWidgetTemelSaglayici;




/**
 * 4x1 Yatay Şerit Mobil Ağ Modu (2G/3G/4G/5G) Sistem Widget Sağlayıcısı.
 */
public class AgModuSeritWidgetSaglayici extends AgModuWidgetTemelSaglayici {
    @Override
    protected boolean seritMi() {
        return true;
    }
}
