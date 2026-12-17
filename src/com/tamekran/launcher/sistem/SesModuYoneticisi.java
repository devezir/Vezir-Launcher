package com.tamekran.launcher.sistem;


import com.tamekran.launcher.*;
import com.tamekran.launcher.R;
import com.tamekran.launcher.arayuz.*;
import com.tamekran.launcher.depo.*;
import com.tamekran.launcher.model.*;
import com.tamekran.launcher.yardimci.*;
import android.content.Context;
import android.media.AudioManager;
import android.widget.Toast;

/**
 * Tam Ekran - Hızlı Ses Profili Yöneticisi
 * Ekran hareketleri, sallama veya simge kaydırmayla cihazın ses profilini
 * Normal -> Titreşim -> Sessiz döngüsünde anında değiştirir.
 */
public class SesModuYoneticisi {

    public static void sonrakiModaGec(Context context) {
        if (context == null) return;

        try {
            AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;

            int mevcut = am.getRingerMode();
            if (mevcut == AudioManager.RINGER_MODE_NORMAL) {
                am.setRingerMode(AudioManager.RINGER_MODE_VIBRATE);
                ArayuzYardimcisi.toast(context, context.getString(R.string.ses_titresim));
            } else if (mevcut == AudioManager.RINGER_MODE_VIBRATE) {
                am.setRingerMode(AudioManager.RINGER_MODE_SILENT);
                ArayuzYardimcisi.toast(context, context.getString(R.string.ses_sessiz));
            } else {
                am.setRingerMode(AudioManager.RINGER_MODE_NORMAL);
                ArayuzYardimcisi.toast(context, context.getString(R.string.ses_normal));
            }
        } catch (Throwable t) {
            ArayuzYardimcisi.toast(context, context.getString(R.string.ses_degistirilemedi));
        }
    }
}
