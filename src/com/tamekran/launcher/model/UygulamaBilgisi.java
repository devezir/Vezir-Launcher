package com.tamekran.launcher.model;

import android.content.ComponentName;
import android.content.Intent;
import android.graphics.drawable.Drawable;

import com.tamekran.launcher.yardimci.MetinYardimcisi;

import java.text.Collator;
import java.util.List;
import java.util.Locale;

/**
 * Tam Ekran - Uygulama Bilgi Modeli
 * Saf Java, sıfır kütüphane, Türkçe alfabetik sıralama desteği.
 */
public class UygulamaBilgisi implements Comparable<UygulamaBilgisi> {
    public String etiket;
    public String paketAdi;
    public String etkinlikAdi;
    public Drawable simge;
    public Intent baslatmaNiyeti;
    // Dalvik API 8 guvenligi icin UserHandle yerine Object tutulur (Faz E)
    public Object kullaniciProfili;
    public boolean isProfiliMi;

    private static final Collator TURKCE_KARSILASTIRICI = Collator.getInstance(MetinYardimcisi.TR_LOCALE);

    public UygulamaBilgisi(String etiket, String paketAdi, String etkinlikAdi, Drawable simge) {
        this.etiket = etiket != null ? etiket : "";
        this.paketAdi = paketAdi;
        this.etkinlikAdi = etkinlikAdi;
        this.simge = simge;

        try {
            this.baslatmaNiyeti = new Intent(Intent.ACTION_MAIN);
            this.baslatmaNiyeti.addCategory(Intent.CATEGORY_LAUNCHER);
            this.baslatmaNiyeti.setComponent(new ComponentName(paketAdi, etkinlikAdi));
            this.baslatmaNiyeti.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        } catch (Throwable t) {
            // JVM birim test veya stub ortamında Intent başlatma istisnasını yut
        }
    }

    public UygulamaBilgisi(String etiket, String paketAdi, Drawable simge, Intent baslatmaNiyeti) {
        this.etiket = etiket != null ? etiket : "";
        this.paketAdi = paketAdi;
        this.etkinlikAdi = "";
        this.simge = simge;
        this.baslatmaNiyeti = baslatmaNiyeti;
    }

    @Override
    public int compareTo(UygulamaBilgisi diger) {
        if (diger == null || diger.etiket == null) return 1;
        if (this.etiket == null) return -1;
        return TURKCE_KARSILASTIRICI.compare(this.etiket, diger.etiket);
    }

    /**
     * Masaüstü ve Dock kayıtları için benzersiz bileşen kimliği döner (Örn: "com.android.contacts/com.android.contacts.DialtactsActivity")
     * Özel ögeler (klasor:, arac:, kisayol:) için doğrudan paket adını döner.
     */
    public String getBilesenKimligi() {
        if (paketAdi == null) return "";
        if (OgeTuru.kimliktenCoz(paketAdi).ozelOgeMi()) {
            return paketAdi;
        }
        String temel = (etkinlikAdi != null && etkinlikAdi.trim().length() > 0)
                ? (paketAdi + "/" + etkinlikAdi)
                : paketAdi;
        return isProfiliMi ? (temel + "#work") : temel;
    }

    /**
     * İki bileşen kimliğinin (veya paket adının) eşleşip eşleşmediğini kontrol eder.
     * Hem tam bileşen eşleşmesini (pkg/cls == pkg/cls ve #work iş profilini) hem de
     * paket kaldırma/eski kayıt durumunda paket bazlı geriye dönük eşleşmeyi destekler.
     */
    public static boolean bilesenEslesiyorMu(String kayitliKimlik, String hedefKimlik) {
        if (kayitliKimlik == null || hedefKimlik == null) return false;
        if (kayitliKimlik.equals(hedefKimlik)) return true;

        boolean kayitliIs = kayitliKimlik.endsWith("#work");
        boolean hedefIs = hedefKimlik.endsWith("#work");
        String kayitliTemiz = kayitliIs ? kayitliKimlik.substring(0, kayitliKimlik.length() - 5) : kayitliKimlik;
        String hedefTemiz = hedefIs ? hedefKimlik.substring(0, hedefKimlik.length() - 5) : hedefKimlik;

        String kayitliPaket = kayitliTemiz.contains("/") ? kayitliTemiz.split("/", 2)[0] : kayitliTemiz;
        String hedefPaket = hedefTemiz.contains("/") ? hedefTemiz.split("/", 2)[0] : hedefTemiz;

        // Hedef yalnızca paket adı ise (örn: uygulama kaldırma veya paket bazlı işlem)
        if (!hedefKimlik.contains("/") && !hedefIs && kayitliPaket.equals(hedefTemiz)) {
            return true;
        }

        // Kayıtlı öge eski sürümden kalan yalın paket adı ise (yalnızca kişisel profil için)
        if (!kayitliKimlik.contains("/") && !kayitliIs && !hedefIs && kayitliTemiz.equals(hedefPaket)) {
            return true;
        }

        return false;
    }

    /**
     * Verilen listeden kayıtlı kimliğe (paket adı veya paket/etkinlik, #work dahil) en uygun UygulamaBilgisi nesnesini bulur.
     */
    public static UygulamaBilgisi bilesenBul(List<UygulamaBilgisi> liste, String kayitliKimlik) {
        if (liste == null || kayitliKimlik == null) return null;

        // 1. Aşama: Tam bileşen eşleşmesi (paketAdi + "/" + etkinlikAdi + isteğe bağlı #work)
        for (UygulamaBilgisi u : liste) {
            if (u != null && kayitliKimlik.equals(u.getBilesenKimligi())) {
                return u;
            }
        }

        // 2. Aşama: Geriye dönük uyumluluk (profil eşleşmesini koruyarak paket adı araması)
        boolean istenenIs = kayitliKimlik.endsWith("#work");
        String temiz = istenenIs ? kayitliKimlik.substring(0, kayitliKimlik.length() - 5) : kayitliKimlik;
        String safPaket = temiz.contains("/") ? temiz.split("/", 2)[0] : temiz;
        for (UygulamaBilgisi u : liste) {
            if (u != null && u.isProfiliMi == istenenIs && safPaket.equals(u.paketAdi)) {
                return u;
            }
        }

        return null;
    }
}
