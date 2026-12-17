package com.vezir.launcher.arayuz;

import com.vezir.launcher.yardimci.LauncherLog;



import android.annotation.TargetApi;
import android.graphics.Color;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;


/**
 * Android 2.2 (API 8) -> Android 17 (API 36+) Edge-to-Edge ve Çentik (DisplayCutout) Uyum Yardimcisi.
 * API 30+ (WindowInsets.Type / WindowInsetsController / setDecorFitsSystemWindows) ve API 21+
 * cagrilari eski Dalvik/ART cihazlarda VerifyError olusmamasi icin ayri statik ic siniflara izole edilmistir.
 */
public final class SistemCubuguUyumYardimcisi {

    public interface InsetDinleyici {
        void onInsetGuncellendi(int sol, int ust, int sag, int alt);
    }

    private SistemCubuguUyumYardimcisi() {}

    @SuppressWarnings("deprecation")
    public static void uygulaEdgeToEdge(Window w, boolean tamEkran) {
        if (w == null) return;
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                Api30Yardimcisi.uygula(w, tamEkran);
                return;
            }
            if (tamEkran) {
                w.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            } else {
                w.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            }
            if (Build.VERSION.SDK_INT >= 21) {
                w.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS
                        | WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
                w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                w.setStatusBarColor(Color.TRANSPARENT);
                w.setNavigationBarColor(Color.TRANSPARENT);
                int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
                View decor = w.getDecorView();
                if (decor != null) {
                    decor.setSystemUiVisibility(flags);
                }
            }
            if (Build.VERSION.SDK_INT >= 28) {
                WindowManager.LayoutParams lp = w.getAttributes();
                lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
                w.setAttributes(lp);
            }
        } catch (Throwable t) {
            LauncherLog.d("SistemCubuguUyum", "Edge-to-edge ayari atlandi: " + t.getMessage());
        }
    }

    public static void insetleriBagla(View kok, final InsetDinleyici dinleyici) {
        if (kok == null || dinleyici == null || Build.VERSION.SDK_INT < 21) {
            return;
        }
        Api21Yardimcisi.bagla(kok, dinleyici);
    }

    @TargetApi(21)
    private static final class Api21Yardimcisi {
        @SuppressWarnings("deprecation")
        static void bagla(View kok, final InsetDinleyici dinleyici) {
            kok.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override
                public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                    if (insets != null) {
                        if (Build.VERSION.SDK_INT >= 30) {
                            Api30Yardimcisi.ilet(insets, dinleyici);
                        } else {
                            dinleyici.onInsetGuncellendi(
                                    insets.getSystemWindowInsetLeft(),
                                    insets.getSystemWindowInsetTop(),
                                    insets.getSystemWindowInsetRight(),
                                    insets.getSystemWindowInsetBottom());
                        }
                    }
                    return insets;
                }
            });
        }
    }

    @TargetApi(30)
    private static final class Api30Yardimcisi {
        @SuppressWarnings("deprecation")
        static void uygula(Window w, boolean tamEkran) {
            w.setDecorFitsSystemWindows(false);
            w.setStatusBarColor(Color.TRANSPARENT);
            w.setNavigationBarColor(Color.TRANSPARENT);
            WindowManager.LayoutParams lp = w.getAttributes();
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            w.setAttributes(lp);

            WindowInsetsController ctrl = w.getInsetsController();
            if (ctrl != null) {
                if (tamEkran) {
                    ctrl.hide(WindowInsets.Type.statusBars());
                    ctrl.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                } else {
                    ctrl.show(WindowInsets.Type.statusBars());
                }
            }
        }

        static void ilet(WindowInsets insets, InsetDinleyici dinleyici) {
            android.graphics.Insets sys = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            dinleyici.onInsetGuncellendi(sys.left, sys.top, sys.right, sys.bottom);
        }
    }
}
