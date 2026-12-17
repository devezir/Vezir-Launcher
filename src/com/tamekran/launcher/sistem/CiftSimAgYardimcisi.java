package com.tamekran.launcher.sistem;


import com.tamekran.launcher.*;
import com.tamekran.launcher.R;
import com.tamekran.launcher.arayuz.*;
import com.tamekran.launcher.depo.*;
import com.tamekran.launcher.model.*;
import com.tamekran.launcher.yardimci.*;
import android.Manifest;
import android.annotation.TargetApi;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.provider.Settings;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Tam Ekran - Çift SIM Algılama, Mobil Ağ Nesli Okuma ve Sistem Ayarları Yönlendiricisi.
 * Play Store politikalarına %100 uyumludur (root / kabuk komutu veya sistem telefonu değiştirme izni kullanmaz).
 * İsteğe bağlı READ_PHONE_STATE izni yoksa izinsiz çalışan "Varsayılan Veri SIM'i" moduna düşer.
 */
public final class CiftSimAgYardimcisi {

    private static final String ETIKET = "CiftSimAgYardimcisi";
    private static final String EXTRA_SUB_ID_STR = "android.provider.extra.SUB_ID";
    private static final int GECERSIZ_SUB_ID = -1;

    private CiftSimAgYardimcisi() {}

    public static final class SimHattiBilgisi {
        public final int subId;
        public final int slotIndex;
        public final String operatorAdi;

        public SimHattiBilgisi(int subId, int slotIndex, String operatorAdi) {
            this.subId = subId;
            this.slotIndex = slotIndex;
            this.operatorAdi = operatorAdi != null ? operatorAdi.trim() : "";
        }

        public String kisaEtiket() {
            if (slotIndex >= 0) {
                return "SIM " + (slotIndex + 1);
            }
            return "SIM";
        }

        public String detayEtiketi() {
            String temel = kisaEtiket();
            if (!operatorAdi.isEmpty()) {
                return temel + " (" + operatorAdi + ")";
            }
            return temel;
        }
    }

    /**
     * Çalışma zamanında READ_PHONE_STATE izninin verilip verilmediğini döner.
     */
    public static boolean telefonDurumuIzniVarMi(Context context) {
        if (context == null) return false;
        if (Build.VERSION.SDK_INT < 23) {
            return true;
        }
        return Api23Yardimcisi.izinVarMi(context, Manifest.permission.READ_PHONE_STATE);
    }

    /**
     * Cihazdaki aktif SIM hatlarını slot sırasına göre döndürür.
     * İzin yoksa veya API < 22 ise boş liste döner (widget otomatik modda çalışmaya devam eder).
     */
    public static List<SimHattiBilgisi> aktifSimHatlariniAl(Context context) {
        if (context == null || Build.VERSION.SDK_INT < 22 || !telefonDurumuIzniVarMi(context)) {
            return Collections.emptyList();
        }
        return Api22Yardimcisi.aktifSimHatlariniAl(context);
    }

    /**
     * API 24+ üzerinde varsayılan mobil veri abonelik kimliğini (izin gerektirmeden) döndürür.
     */
    public static int varsayilanVeriSubIdAl(Context context) {
        if (context == null || Build.VERSION.SDK_INT < 24) {
            return GECERSIZ_SUB_ID;
        }
        return Api24Yardimcisi.varsayilanVeriSubIdAl();
    }

    /**
     * Hedef SIM (veya varsayılan mobil veri hattı) için güncel ağ neslini ("2G", "3G", "4G", "5G", "—") okur.
     */
    public static String aktifAgNesliniOku(Context context, int hedefSubId) {
        if (context == null) return AgNesliCozucu.NESIL_BILINMIYOR;

        String nesil = AgNesliCozucu.NESIL_BILINMIYOR;
        boolean izinli = telefonDurumuIzniVarMi(context);

        if (izinli) {
            try {
                TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
                if (tm != null) {
                    int etkinSubId = (hedefSubId >= 0) ? hedefSubId : varsayilanVeriSubIdAl(context);
                    if (Build.VERSION.SDK_INT >= 29) {
                        int tip = Api29Yardimcisi.veriAgTurunuAl(tm, etkinSubId);
                        nesil = AgNesliCozucu.agTurundenNesilCoz(tip);
                    } else if (Build.VERSION.SDK_INT >= 24) {
                        int tip = Api24Yardimcisi.veriAgTurunuAl(tm);
                        nesil = AgNesliCozucu.agTurundenNesilCoz(tip);
                    }
                    if (AgNesliCozucu.NESIL_BILINMIYOR.equals(nesil) && Build.VERSION.SDK_INT < 29) {
                        nesil = AgNesliCozucu.agTurundenNesilCoz(tm.getNetworkType());
                    }
                }
            } catch (SecurityException se) {
                LauncherLog.d(ETIKET, "TelephonyManager izin kisiti: " + se.getMessage());
            } catch (Exception e) {
                LauncherLog.d(ETIKET, "TelephonyManager ag tipi okunamadi: " + e.getMessage());
            }
        }

        // İzinsiz veya sonuç bilinmiyorsa mevcut ACCESS_NETWORK_STATE üzerinden aktif mobil ağ alt tipini oku
        if (AgNesliCozucu.NESIL_BILINMIYOR.equals(nesil)) {
            try {
                ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
                if (cm != null) {
                    NetworkInfo info = cm.getActiveNetworkInfo();
                    if (info != null && info.isConnected() && info.getType() == ConnectivityManager.TYPE_MOBILE) {
                        nesil = AgNesliCozucu.agTurundenNesilCoz(info.getSubtype());
                    }
                }
            } catch (Exception e) {
                LauncherLog.d(ETIKET, "ConnectivityManager ag alt tipi okunamadi: " + e.getMessage());
            }
        }

        return nesil;
    }

    /**
     * Kullanıcı tercihine ve cihazın Android sürümüne göre ilgili SIM'in Mobil Ağ Ayarları'nı açar.
     */
    public static boolean agAyarlariniAc(Context context, int hedefSubId, String acilisHedefi) {
        if (context == null) return false;

        String normalHedef = AgNesliCozucu.acilisHedefiniNormalizeEt(acilisHedefi);
        if (AyarBankasi.AG_ACILIS_RADYO_BILGISI.equals(normalHedef)) {
            Intent radyoPhone = new Intent();
            radyoPhone.setComponent(new ComponentName("com.android.phone", "com.android.phone.settings.RadioInfo"));
            if (niyetBaslat(context, radyoPhone)) return true;

            Intent radyoSettings = new Intent();
            radyoSettings.setComponent(new ComponentName("com.android.settings", "com.android.settings.RadioInfo"));
            if (niyetBaslat(context, radyoSettings)) return true;
        }

        int etkinSubId = (hedefSubId >= 0) ? hedefSubId : varsayilanVeriSubIdAl(context);

        if (Build.VERSION.SDK_INT >= 28) {
            Intent operatorAyar = new Intent("android.settings.NETWORK_OPERATOR_SETTINGS");
            if (etkinSubId >= 0) {
                operatorAyar.putExtra(EXTRA_SUB_ID_STR, etkinSubId);
            }
            if (niyetBaslat(context, operatorAyar)) return true;
        }

        Intent dolasim = new Intent(Settings.ACTION_DATA_ROAMING_SETTINGS);
        if (etkinSubId >= 0) {
            dolasim.putExtra(EXTRA_SUB_ID_STR, etkinSubId);
        }
        if (niyetBaslat(context, dolasim)) return true;

        Intent eskiTelefonAyar = new Intent();
        eskiTelefonAyar.setComponent(new ComponentName("com.android.phone", "com.android.phone.MobileNetworkSettings"));
        if (niyetBaslat(context, eskiTelefonAyar)) return true;

        Intent kablosuz = new Intent(Settings.ACTION_WIRELESS_SETTINGS);
        if (niyetBaslat(context, kablosuz)) return true;

        LauncherLog.w(ETIKET, "Hicbir mobil ag ayar ekrani acilamadi.");
        return false;
    }

    /**
     * Sistem ekranı açılırken gösterilecek yerelleştirilmiş hedef ipucu metnini üretir.
     */
    public static String hedefModIpucuMetni(Context context, String simEtiketi, String hedefNesil) {
        if (context == null) return "";
        String simOnEk = (simEtiketi != null && !simEtiketi.trim().isEmpty()) ? (simEtiketi.trim() + " → ") : "";
        String aciklama;
        if (AgNesliCozucu.NESIL_2G.equals(hedefNesil)) {
            aciklama = context.getString(R.string.ag_widget_hedef_2g_aciklama);
        } else if (AgNesliCozucu.NESIL_3G.equals(hedefNesil)) {
            aciklama = context.getString(R.string.ag_widget_hedef_3g_aciklama);
        } else if (AgNesliCozucu.NESIL_4G.equals(hedefNesil)) {
            aciklama = context.getString(R.string.ag_widget_hedef_4g_aciklama);
        } else {
            aciklama = context.getString(R.string.ag_widget_hedef_5g_aciklama);
        }
        return context.getString(R.string.ag_widget_ipucu_bicim, simOnEk, hedefNesil, aciklama);
    }

    private static boolean niyetBaslat(Context context, Intent intent) {
        if (context == null || intent == null) return false;
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (Exception e) {
            LauncherLog.d(ETIKET, "Niyet acilamadi (" + intent.getAction() + " / " + intent.getComponent() + "): " + e.getMessage());
            return false;
        }
    }

    @TargetApi(22)
    private static final class Api22Yardimcisi {
        static List<SimHattiBilgisi> aktifSimHatlariniAl(Context context) {
            List<SimHattiBilgisi> sonuc = new ArrayList<SimHattiBilgisi>();
            try {
                SubscriptionManager sm = (SubscriptionManager) context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE);
                if (sm == null) return sonuc;
                List<SubscriptionInfo> liste = sm.getActiveSubscriptionInfoList();
                if (liste == null) return sonuc;
                for (SubscriptionInfo info : liste) {
                    if (info == null) continue;
                    CharSequence ad = info.getCarrierName();
                    if (ad == null || ad.length() == 0) {
                        ad = info.getDisplayName();
                    }
                    sonuc.add(new SimHattiBilgisi(
                            info.getSubscriptionId(),
                            info.getSimSlotIndex(),
                            ad != null ? ad.toString() : ""
                    ));
                }
                Collections.sort(sonuc, new Comparator<SimHattiBilgisi>() {
                    @Override
                    public int compare(SimHattiBilgisi a, SimHattiBilgisi b) {
                        return Integer.compare(a.slotIndex, b.slotIndex);
                    }
                });
            } catch (SecurityException se) {
                LauncherLog.d(ETIKET, "SIM listesi icin izin yok: " + se.getMessage());
            } catch (Exception e) {
                LauncherLog.d(ETIKET, "SIM listesi okunamadi: " + e.getMessage());
            }
            return sonuc;
        }
    }

    @TargetApi(23)
    private static final class Api23Yardimcisi {
        static boolean izinVarMi(Context context, String izin) {
            return context.checkSelfPermission(izin) == PackageManager.PERMISSION_GRANTED;
        }
    }

    @TargetApi(24)
    private static final class Api24Yardimcisi {
        static int varsayilanVeriSubIdAl() {
            try {
                int subId = SubscriptionManager.getDefaultDataSubscriptionId();
                if (subId == SubscriptionManager.INVALID_SUBSCRIPTION_ID || subId < 0) {
                    return GECERSIZ_SUB_ID;
                }
                return subId;
            } catch (Exception e) {
                LauncherLog.d(ETIKET, "Varsayilan veri subId okunamadi: " + e.getMessage());
                return GECERSIZ_SUB_ID;
            }
        }

        static int veriAgTurunuAl(TelephonyManager tm) {
            return tm.getDataNetworkType();
        }
    }

    @TargetApi(29)
    private static final class Api29Yardimcisi {
        static int veriAgTurunuAl(TelephonyManager tm, int subId) {
            TelephonyManager etkin = tm;
            if (subId >= 0) {
                TelephonyManager alt = tm.createForSubscriptionId(subId);
                if (alt != null) etkin = alt;
            }
            return etkin.getDataNetworkType();
        }
    }
}
