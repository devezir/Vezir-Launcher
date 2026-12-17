package com.vezir.launcher;


import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.os.Build;
import android.view.accessibility.AccessibilityEvent;

/**
 * Vezir Launcher - Çift Dokunmayla Ekran Kilitleme Servisi (Android 9.0 - 17)
 * Parmak izi okuyucuyu devre dışı bırakmadan ekranı anında kilitler.
 */
public class KilitErisilebilirlikServisi extends AccessibilityService {

    private static volatile KilitErisilebilirlikServisi ornek;

    public static boolean isAktif() {
        return ornek != null;
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        ornek = this;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        ornek = null;
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        ornek = null;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {}

    @Override
    public void onInterrupt() {}

    /**
     * Ekranı donanımsal güç tuşuna basılmış gibi anında kilitler.
     */
    public static boolean ekraniKilitle() {
        KilitErisilebilirlikServisi servis = ornek;
        if (servis != null && Build.VERSION.SDK_INT >= 28) {
            return servis.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN);
        }
        return false;
    }
}
