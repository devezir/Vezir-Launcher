package com.vezir.launcher.yardimci;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

/**
 * Tekrarlayan try/catch + Toast startActivity bloklarini merkezilestiren guvenli niyet baslatici.
 */
public final class GuvenliNiyetYardimcisi {

    private GuvenliNiyetYardimcisi() {}

    public static boolean baslat(Context context, Intent niyet) {
        return baslat(context, niyet, 0);
    }

    public static boolean baslat(Context context, Intent niyet, int hataMetinResId) {
        if (context == null || niyet == null) return false;
        try {
            if (!(context instanceof Activity)) {
                niyet.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(niyet);
            return true;
        } catch (Throwable t) {
            LauncherLog.d("GuvenliNiyetYardimcisi", "Intent baslatilamadi: " + t.getMessage());
            if (hataMetinResId != 0) {
                try {
                    ArayuzTemelYardimcisi.toast(context, context.getString(hataMetinResId));
                } catch (Throwable t2) {
                    LauncherLog.d("GuvenliNiyetYardimcisi", "Hata mesaji alinamadi: " + t2.getMessage());
                }
            }
            return false;
        }
    }
}
