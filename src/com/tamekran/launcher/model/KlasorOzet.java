package com.tamekran.launcher.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Tam Ekran - Saf Klasör Özet Modeli (DAG Bağımlılıksız)
 * Klasör Kimliği, Adı ve İçindeki Bileşen Kimliklerini Temsil Eder.
 */
public class KlasorOzet {
    public String id;
    public String ad;
    public List<String> paketler = new ArrayList<String>();

    public KlasorOzet(String id, String ad) {
        this.id = id;
        this.ad = ad;
    }
}
