package com.vezir.launcher.sistem;

import com.vezir.launcher.depo.KisayolYoneticisi;
import com.vezir.launcher.model.KlasorOzet;
import com.vezir.launcher.depo.MasaustuModelDeposu;
import com.vezir.launcher.model.OgeTuru;
import com.vezir.launcher.model.UygulamaBilgisi;



import android.content.Context;
import android.graphics.drawable.Drawable;


import java.util.List;

/**
 * Tam Ekran - Bileşen Kimliği Çözümleyici (Sistem Katmanı)
 * Masaüstü, Dock ve Klasörlerdeki kimlikleri (klasor:, kisayol:, arac: veya paket/etkinlik)
 * UygulamaBilgisi nesnesine çözer; model katmanını depo/sistem bağımlılığından ayırır.
 */
public final class BilesenCozumleyici {

    private BilesenCozumleyici() {}

    public static UygulamaBilgisi kimliktenCozumle(
            Context context,
            String kimlik,
            List<UygulamaBilgisi> tumUygulamalar,
            List<KlasorOzet> tumKlasorler) {
        if (context == null || kimlik == null) return null;
        switch (OgeTuru.kimliktenCoz(kimlik)) {
            case KLASOR: {
                String kId = OgeTuru.onektenArindir(kimlik);
                List<KlasorOzet> klasorler = (tumKlasorler != null)
                        ? tumKlasorler
                        : MasaustuModelDeposu.yukle(context).klasorOzetleri();
                for (KlasorOzet kb : klasorler) {
                    if (kb != null && kId.equals(kb.id)) {
                        Drawable klasorSimgesi = KlasorSimgeUretici.klasorSimgesiOlustur(context, kb, tumUygulamalar);
                        return new UygulamaBilgisi("📁 " + kb.ad, kimlik, "", klasorSimgesi);
                    }
                }
                return null;
            }
            case KISAYOL:
                return KisayolYoneticisi.kisayolUygulamasiGetir(context, kimlik);
            case ARAC:
                return HizliAraclarYoneticisi.aracUygulamaBilgisiAl(context, kimlik);
            default:
                return UygulamaBilgisi.bilesenBul(tumUygulamalar, kimlik);
        }
    }
}
