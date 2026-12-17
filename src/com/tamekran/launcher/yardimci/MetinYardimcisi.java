package com.tamekran.launcher.yardimci;


import com.tamekran.launcher.*;
import com.tamekran.launcher.R;
import com.tamekran.launcher.arayuz.*;
import com.tamekran.launcher.depo.*;
import com.tamekran.launcher.model.*;
import com.tamekran.launcher.sistem.*;
import java.util.Locale;

/**
 * Tam Ekran - Türkçe Metin İşleme, Küçültme ve Arama Normalizasyon Yardımcısı (DRY)
 * Tekrarlanan new Locale("tr", "TR") ve Türkçe katlama döngülerini tek merkezde toplar.
 */
public final class MetinYardimcisi {

    public static final Locale TR_LOCALE = new Locale("tr", "TR");

    private MetinYardimcisi() {}

    public static String kucult(String s) {
        if (s == null || s.length() == 0) return "";
        return s.toLowerCase(TR_LOCALE);
    }

    public static String buyut(String s) {
        if (s == null || s.length() == 0) return "";
        return s.toUpperCase(TR_LOCALE);
    }

    /**
     * Türkçe karakterleri (ç->c, ğ->g, ı->i, ö->o, ş->s, ü->u) ASCII karşılıklarına katlar.
     */
    public static String turkceNormalize(String s) {
        if (s == null || s.length() == 0) return "";
        String kucuk = s.toLowerCase(TR_LOCALE);
        StringBuilder sb = new StringBuilder(kucuk.length());
        for (int i = 0; i < kucuk.length(); i++) {
            char c = kucuk.charAt(i);
            switch (c) {
                case 'ç': case 'Ç': sb.append('c'); break;
                case 'ğ': case 'Ğ': sb.append('g'); break;
                case 'ı': case 'İ': sb.append('i'); break;
                case 'ö': case 'Ö': sb.append('o'); break;
                case 'ş': case 'Ş': sb.append('s'); break;
                case 'ü': case 'Ü': sb.append('u'); break;
                default: sb.append(c); break;
            }
        }
        return sb.toString();
    }

    /**
     * Önceden küçültülmüş sorgu ile büyük/küçük harf duyarsız Türkçe içerme kontrolü yapar.
     */
    public static boolean icerirMi(String metin, String kucukSorgu) {
        if (kucukSorgu == null || kucukSorgu.length() == 0) return true;
        if (metin == null || metin.length() == 0) return false;
        return metin.toLowerCase(TR_LOCALE).contains(kucukSorgu);
    }
}
