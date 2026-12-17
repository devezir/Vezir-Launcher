package com.vezir.launcher.sistem;

import com.vezir.launcher.yardimci.ArayuzTemelYardimcisi;
import com.vezir.launcher.R;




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
                ArayuzTemelYardimcisi.toast(context, context.getString(R.string.ses_titresim));
            } else if (mevcut == AudioManager.RINGER_MODE_VIBRATE) {
                am.setRingerMode(AudioManager.RINGER_MODE_SILENT);
                ArayuzTemelYardimcisi.toast(context, context.getString(R.string.ses_sessiz));
            } else {
                am.setRingerMode(AudioManager.RINGER_MODE_NORMAL);
                ArayuzTemelYardimcisi.toast(context, context.getString(R.string.ses_normal));
            }
        } catch (Throwable t) {
            ArayuzTemelYardimcisi.toast(context, context.getString(R.string.ses_degistirilemedi));
        }
    }
}
