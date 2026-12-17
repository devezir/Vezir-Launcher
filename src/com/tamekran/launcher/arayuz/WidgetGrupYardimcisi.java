package com.tamekran.launcher.arayuz;


import com.tamekran.launcher.*;
import com.tamekran.launcher.R;
import com.tamekran.launcher.depo.*;
import com.tamekran.launcher.model.*;
import com.tamekran.launcher.sistem.*;
import com.tamekran.launcher.yardimci.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Tam Ekran - Ekran Aracı Gruplama, Filtreleme ve Izgara Alanı Bulma Yardımcısı (SRP)
 * WidgetYoneticisi sınıfının saf hesaplama/gruplama/arama mantığını izole eder.
 */
public final class WidgetGrupYardimcisi {

    private WidgetGrupYardimcisi() {}

    public static List<WidgetYoneticisi.WidgetGrubu> gruplaVeSirala(
            List<WidgetYoneticisi.EkranAraciOgesi> ogeler,
            String oncelikliPaketAdi) {
        Map<String, WidgetYoneticisi.WidgetGrubu> harita = new LinkedHashMap<String, WidgetYoneticisi.WidgetGrubu>();
        if (ogeler != null) {
            for (WidgetYoneticisi.EkranAraciOgesi oge : ogeler) {
                if (oge == null) continue;
                String anahtar = (oge.paketAdi != null && oge.paketAdi.trim().length() > 0)
                        ? oge.paketAdi
                        : (oge.uygulamaAdi != null ? oge.uygulamaAdi : "");
                WidgetYoneticisi.WidgetGrubu grup = harita.get(anahtar);
                if (grup == null) {
                    grup = new WidgetYoneticisi.WidgetGrubu();
                    grup.paketAdi = anahtar;
                    grup.uygulamaAdi = oge.uygulamaAdi != null ? oge.uygulamaAdi : anahtar;
                    grup.simge = oge.simge;
                    grup.dahiliGrup = (oncelikliPaketAdi != null && oncelikliPaketAdi.equals(anahtar));
                    harita.put(anahtar, grup);
                }
                grup.widgetlar.add(oge);
            }
        }
        List<WidgetYoneticisi.WidgetGrubu> sonuc = new ArrayList<WidgetYoneticisi.WidgetGrubu>(harita.values());
        for (WidgetYoneticisi.WidgetGrubu g : sonuc) {
            if (!g.dahiliGrup) {
                Collections.sort(g.widgetlar, new Comparator<WidgetYoneticisi.EkranAraciOgesi>() {
                    @Override
                    public int compare(WidgetYoneticisi.EkranAraciOgesi o1, WidgetYoneticisi.EkranAraciOgesi o2) {
                        String a1 = o1.aracAdi != null ? o1.aracAdi : "";
                        String a2 = o2.aracAdi != null ? o2.aracAdi : "";
                        return a1.compareToIgnoreCase(a2);
                    }
                });
            }
        }
        Collections.sort(sonuc, new Comparator<WidgetYoneticisi.WidgetGrubu>() {
            @Override
            public int compare(WidgetYoneticisi.WidgetGrubu g1, WidgetYoneticisi.WidgetGrubu g2) {
                if (g1.dahiliGrup != g2.dahiliGrup) {
                    return g1.dahiliGrup ? -1 : 1;
                }
                String u1 = g1.uygulamaAdi != null ? g1.uygulamaAdi : "";
                String u2 = g2.uygulamaAdi != null ? g2.uygulamaAdi : "";
                return u1.compareToIgnoreCase(u2);
            }
        });
        return sonuc;
    }

    public static List<WidgetYoneticisi.WidgetGrubu> filtreleGruplar(
            List<WidgetYoneticisi.WidgetGrubu> gruplar,
            String sorgu) {
        List<WidgetYoneticisi.WidgetGrubu> sonuc = new ArrayList<WidgetYoneticisi.WidgetGrubu>();
        if (gruplar == null) return sonuc;
        String q = sorgu != null ? sorgu.trim().toLowerCase(Locale.getDefault()) : "";
        if (q.length() == 0) {
            sonuc.addAll(gruplar);
            return sonuc;
        }
        for (WidgetYoneticisi.WidgetGrubu g : gruplar) {
            if (g == null) continue;
            if (g.uygulamaAdi != null && g.uygulamaAdi.toLowerCase(Locale.getDefault()).contains(q)) {
                sonuc.add(g);
                continue;
            }
            for (WidgetYoneticisi.EkranAraciOgesi oge : g.widgetlar) {
                if (oge.aracAdi != null && oge.aracAdi.toLowerCase(Locale.getDefault()).contains(q)) {
                    sonuc.add(g);
                    break;
                }
            }
        }
        return sonuc;
    }

    public static List<WidgetYoneticisi.EkranAraciOgesi> filtreleWidgetlar(
            List<WidgetYoneticisi.EkranAraciOgesi> widgetlar,
            String sorgu) {
        List<WidgetYoneticisi.EkranAraciOgesi> sonuc = new ArrayList<WidgetYoneticisi.EkranAraciOgesi>();
        if (widgetlar == null) return sonuc;
        String q = sorgu != null ? sorgu.trim().toLowerCase(Locale.getDefault()) : "";
        if (q.length() == 0) {
            sonuc.addAll(widgetlar);
            return sonuc;
        }
        for (WidgetYoneticisi.EkranAraciOgesi oge : widgetlar) {
            if (oge != null && oge.aracAdi != null && oge.aracAdi.toLowerCase(Locale.getDefault()).contains(q)) {
                sonuc.add(oge);
            }
        }
        return sonuc;
    }

    public static int[] bosAlanBul(List<MasaustuKaydi> mevcutlar, int sutun, int satir, int sx, int sy) {
        for (int r = 0; r <= satir - sy; r++) {
            for (int c = 0; c <= sutun - sx; c++) {
                boolean cakisma = false;
                if (mevcutlar != null) {
                    for (MasaustuKaydi k : mevcutlar) {
                        if (MasaustuModelOnarici.hucrelerCakisiyorMu(c, r, sx, sy, k.cellX, k.cellY, k.spanX, k.spanY)) {
                            cakisma = true;
                            break;
                        }
                    }
                }
                if (!cakisma) return new int[]{c, r};
            }
        }
        return null;
    }
}
