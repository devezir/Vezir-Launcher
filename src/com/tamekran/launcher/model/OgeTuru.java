package com.tamekran.launcher.model;


import com.tamekran.launcher.*;
import com.tamekran.launcher.R;
import com.tamekran.launcher.arayuz.*;
import com.tamekran.launcher.depo.*;
import com.tamekran.launcher.sistem.*;
import com.tamekran.launcher.yardimci.*;
/**
 * Tam Ekran - Merkezi Öğe Türü ve Yetenek Tanımı (Single Source of Truth)
 * Tüm masaüstü, dock ve klasör kimlik önekleri ("klasor:", "kisayol:", "arac:", "widget:")
 * yalnızca burada tanımlanır; kurallar (paket doğrulama, klasörleme, dock, çoklu kopya)
 * her yerde String araması yerine enum yetenekleri üzerinden sorgulanır.
 */
public enum OgeTuru {
    UYGULAMA(0, "", true, true, true, false, false),
    KLASOR(1, "klasor:", false, false, true, false, true),
    KISAYOL(2, "kisayol:", false, true, true, true, true),
    ARAC(3, "arac:", false, false, true, true, true),
    WIDGET(4, "widget:", false, false, false, true, true);

    public final int kod;
    public final String onek;
    private final boolean paketOlarakDogrulanir;
    private final boolean klasorlenebilir;
    private final boolean dockaEklenebilir;
    private final boolean cokluKopyaIzinli;
    private final boolean ozelOge;

    OgeTuru(
            int kod,
            String onek,
            boolean paketOlarakDogrulanir,
            boolean klasorlenebilir,
            boolean dockaEklenebilir,
            boolean cokluKopyaIzinli,
            boolean ozelOge) {
        this.kod = kod;
        this.onek = onek;
        this.paketOlarakDogrulanir = paketOlarakDogrulanir;
        this.klasorlenebilir = klasorlenebilir;
        this.dockaEklenebilir = dockaEklenebilir;
        this.cokluKopyaIzinli = cokluKopyaIzinli;
        this.ozelOge = ozelOge;
    }

    public boolean paketOlarakDogrulanirMi() {
        return paketOlarakDogrulanir;
    }

    public boolean klasorlenebilirMi() {
        return klasorlenebilir;
    }

    public boolean dockaEklenebilirMi() {
        return dockaEklenebilir;
    }

    public boolean cokluKopyaIzinliMi() {
        return cokluKopyaIzinli;
    }

    public boolean ozelOgeMi() {
        return ozelOge;
    }

    public static OgeTuru kimliktenCoz(String kimlik) {
        if (kimlik == null) return UYGULAMA;
        if (kimlik.startsWith(KLASOR.onek)) return KLASOR;
        if (kimlik.startsWith(KISAYOL.onek)) return KISAYOL;
        if (kimlik.startsWith(ARAC.onek)) return ARAC;
        if (kimlik.startsWith(WIDGET.onek)) return WIDGET;
        return UYGULAMA;
    }

    public static OgeTuru kodaGore(int kod) {
        for (OgeTuru tur : values()) {
            if (tur.kod == kod) return tur;
        }
        return UYGULAMA;
    }

    public static boolean klasorMu(String kimlik) {
        return kimliktenCoz(kimlik) == KLASOR;
    }

    public static boolean kisayolMu(String kimlik) {
        return kimliktenCoz(kimlik) == KISAYOL;
    }

    public static boolean aracMu(String kimlik) {
        return kimliktenCoz(kimlik) == ARAC;
    }

    public static boolean widgetMi(String kimlik) {
        return kimliktenCoz(kimlik) == WIDGET;
    }

    public static boolean aracVeyaWidgetMi(String kimlik) {
        OgeTuru t = kimliktenCoz(kimlik);
        return t == ARAC || t == WIDGET;
    }

    public static String onektenArindir(String kimlik) {
        if (kimlik == null) return "";
        OgeTuru t = kimliktenCoz(kimlik);
        if (t.onek.length() > 0 && kimlik.startsWith(t.onek)) {
            return kimlik.substring(t.onek.length());
        }
        return kimlik;
    }

    public static String safPaketAdi(String kimlik) {
        if (kimlik == null) return "";
        int slash = kimlik.indexOf('/');
        return slash >= 0 ? kimlik.substring(0, slash) : kimlik;
    }
}
