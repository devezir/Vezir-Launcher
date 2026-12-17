import glob
import json
import os
import re
import sys

from tools_common import (
    BASE_DIR,
    GEN_DIR,
    SRC_DIR,
    compile_and_run_unit_tests,
    ensure_r_java,
)

base_dir = BASE_DIR


def run_static_guards():
    """SPEC.md ve Tasarım Felsefesi statik mimari denetimleri."""
    hatalar = []

    # 1. UI Tasarım Felsefesi Guard: res/layout/*.xml icinde metinli kontrollerde ve butonlarda sabit 20-56dp yukseklik yasagi
    layout_pattern = re.compile(r'android:layout_height="(36|38|40|42|44)dp"')
    ctrl_height_pattern = re.compile(r'<(?:Button|TextView|EditText)\b[^>]*android:layout_height="(2\d|3\d|4\d|5[0-6])dp"', re.S)
    for xml_path in glob.glob(os.path.join(base_dir, "res", "layout", "*.xml")):
        with open(xml_path, "r", encoding="utf-8", errors="replace") as f:
            xml_content = f.read()
        rel = os.path.relpath(xml_path, base_dir)
        for lineno, line in enumerate(xml_content.splitlines(), 1):
            if layout_pattern.search(line):
                hatalar.append(f"[UI Felsefe Ihlali] {rel}:{lineno} -> {line.strip()}")
        for m in ctrl_height_pattern.finditer(xml_content):
            lineno = xml_content[:m.start()].count("\n") + 1
            hatalar.append(f"[UI 48dp/Sabit Yukseklik Ihlali] {rel}:{lineno} -> wrap_content + minHeight kullanin")

    # 2. SPEC.md Kor catch yasagi: catch (Throwable/Exception ignored) {}
    catch_pattern = re.compile(r'catch\s*\(\s*(?:Throwable|Exception)\s+ignored\s*\)\s*\{\s*\}')
    for java_path in glob.glob(os.path.join(base_dir, "src", "**", "*.java"), recursive=True):
        with open(java_path, "r", encoding="utf-8", errors="replace") as f:
            content = f.read()
        for m in catch_pattern.finditer(content):
            lineno = content[:m.start()].count("\n") + 1
            rel = os.path.relpath(java_path, base_dir)
            hatalar.append(f"[Kor Catch Ihlali] {rel}:{lineno}")

    # 3. version.json sema kontrolu
    v_path = os.path.join(base_dir, "version.json")
    try:
        with open(v_path, "r", encoding="utf-8") as f:
            vj = json.load(f)
        for key in ("versionCode", "versionName", "apkSha256"):
            if key not in vj or not vj[key]:
                hatalar.append(f"[version.json Eksik Alan] {key}")
    except Exception as e:
        hatalar.append(f"[version.json Okuma Hatasi] {e}")

    # 4. Dil dosyalari: anahtar/placeholder paritesi ve cevrilmemis metin denetimi
    def dil_sozlugu(dosya):
        with open(dosya, "r", encoding="utf-8", errors="replace") as f:
            icerik = f.read()
        return {
            m.group(1): m.group(2)
            for m in re.finditer(r'<string\s+name="([^"]+)"[^>]*>(.*?)</string>', icerik, re.S)
        }

    tr_sozluk = dil_sozlugu(os.path.join(base_dir, "res", "values", "strings.xml"))
    # Marka adi ve e-posta gibi cevrilmesi gerekmeyen anahtarlar
    ceviri_muaf = {"uygulama_adi", "destek_eposta", "ag_widget_sim1_varsayilan"}
    dil_klasorleri = sorted(
        d for d in glob.glob(os.path.join(base_dir, "res", "values-*")) if os.path.isdir(d)
    )
    for klasor in dil_klasorleri:
        dil = os.path.basename(klasor)[len("values-"):]
        dosya = os.path.join(klasor, "strings.xml")
        if not os.path.exists(dosya):
            hatalar.append(f"[Dil Dosyasi Eksik] {os.path.relpath(dosya, base_dir)}")
            continue
        dil_sozluk = dil_sozlugu(dosya)
        eksik = sorted(set(tr_sozluk) - set(dil_sozluk))
        fazla = sorted(set(dil_sozluk) - set(tr_sozluk))
        if eksik:
            hatalar.append(f"[Dil Anahtari Eksik] values-{dil}: {', '.join(eksik[:5])}")
        if fazla:
            hatalar.append(f"[Dil Anahtari Fazla] values-{dil}: {', '.join(fazla[:5])}")

        for anahtar in sorted(set(tr_sozluk) & set(dil_sozluk)):
            tr_ph = sorted(re.findall(r'%\d*\$?[sd]', tr_sozluk[anahtar]))
            dil_ph = sorted(re.findall(r'%\d*\$?[sd]', dil_sozluk[anahtar]))
            if tr_ph != dil_ph:
                hatalar.append(f"[Dil Placeholder Uyumsuz] values-{dil}:{anahtar}")

        cevrilmemis = sorted(
            a for a in set(tr_sozluk) & set(dil_sozluk)
            if a not in ceviri_muaf
            and dil_sozluk[a].strip() == tr_sozluk[a].strip()
        )
        if cevrilmemis:
            hatalar.append(
                f"[Cevrilmemis Metin] values-{dil}: {', '.join(cevrilmemis[:5])} "
                f"({len(cevrilmemis)} anahtar)"
            )

    # 5. Play Store Guvenlik Guard: MODIFY_PHONE_STATE ve su kabuk cagrisi yasagi
    manifest_yolu = os.path.join(base_dir, "AndroidManifest.xml")
    with open(manifest_yolu, "r", encoding="utf-8", errors="replace") as f:
        manifest_icerik = f.read()
    if "MODIFY_PHONE_STATE" in manifest_icerik:
        hatalar.append("[Play Store Guvenlik Ihlali] AndroidManifest.xml icinde MODIFY_PHONE_STATE yasak")

    su_pattern = re.compile(r'Runtime\.getRuntime\(\)\.exec\s*\([^)]*["\']su["\']')
    for java_path in glob.glob(os.path.join(base_dir, "src", "**", "*.java"), recursive=True):
        with open(java_path, "r", encoding="utf-8", errors="replace") as f:
            icerik = f.read()
        rel = os.path.relpath(java_path, base_dir)
        if "MODIFY_PHONE_STATE" in icerik:
            hatalar.append(f"[Play Store Guvenlik Ihlali] {rel}: MODIFY_PHONE_STATE yasak")
        if su_pattern.search(icerik):
            hatalar.append(f"[Play Store Guvenlik Ihlali] {rel}: su kabuk cagrisi yasak")

    # 6. OgeTuru Mimari Guard: Stringly-Typed onek aramasi yasagi
    prefix_pattern = re.compile(r'\.startsWith\s*\(\s*"(?:klasor|arac|kisayol|widget):"\s*\)')
    for java_path in glob.glob(os.path.join(base_dir, "src", "**", "*.java"), recursive=True):
        if os.path.basename(java_path) == "OgeTuru.java":
            continue
        with open(java_path, "r", encoding="utf-8", errors="replace") as f:
            icerik = f.read()
        for m in prefix_pattern.finditer(icerik):
            lineno = icerik[:m.start()].count("\n") + 1
            rel = os.path.relpath(java_path, base_dir)
            hatalar.append(f"[Stringly-Typed Prefix Ihlali] {rel}:{lineno} -> OgeTuru kullanin")

    # 7. Koyu Diyalog Guard: AlertDialog sistem alt cubugu (setPositive/Negative/NeutralButton) yasagi
    dialog_btn_pattern = re.compile(r'\.set(?:Positive|Negative|Neutral)Button\s*\(')
    for java_path in glob.glob(os.path.join(base_dir, "src", "**", "*.java"), recursive=True):
        with open(java_path, "r", encoding="utf-8", errors="replace") as f:
            icerik = f.read()
        for m in dialog_btn_pattern.finditer(icerik):
            lineno = icerik[:m.start()].count("\n") + 1
            rel = os.path.relpath(java_path, base_dir)
            hatalar.append(f"[Koyu Diyalog Ihlali] {rel}:{lineno} -> AyarDiyalogYardimcisi kullanin")

    # 8. UyumYardimcisi Guard: Eski getResources().getColor/getDrawable yasagi
    eski_res_pattern = re.compile(r'\bgetResources\(\)\.(?:getColor|getDrawable)\s*\(')
    for java_path in glob.glob(os.path.join(base_dir, "src", "**", "*.java"), recursive=True):
        if os.path.basename(java_path) == "UyumYardimcisi.java":
            continue
        with open(java_path, "r", encoding="utf-8", errors="replace") as f:
            icerik = f.read()
        for m in eski_res_pattern.finditer(icerik):
            lineno = icerik[:m.start()].count("\n") + 1
            rel = os.path.relpath(java_path, base_dir)
            hatalar.append(f"[Eski Kaynak Erisimi] {rel}:{lineno} -> UyumYardimcisi.renkAl/drawableAl kullanin")

    # 9. Thread Havuzu Guard: ArkaPlanHavuzu disinda ham Thread olusturma yasagi
    thread_pattern = re.compile(r'\bnew\s+Thread\s*\(')
    for java_path in glob.glob(os.path.join(base_dir, "src", "**", "*.java"), recursive=True):
        if os.path.basename(java_path) == "ArkaPlanHavuzu.java":
            continue
        with open(java_path, "r", encoding="utf-8", errors="replace") as f:
            icerik = f.read()
        for m in thread_pattern.finditer(icerik):
            lineno = icerik[:m.start()].count("\n") + 1
            rel = os.path.relpath(java_path, base_dir)
            hatalar.append(f"[Ham Thread Yasagi] {rel}:{lineno} -> ArkaPlanHavuzu.calistir kullanin")

    # 10. Saf Kanonik Model Guard: Eski V1 siniflari ve V1 anahtarlarinin kullanimi kesin yasak
    v1_yasak_pattern = re.compile(
        r'\b(?:MasaustuYoneticisi|KlasorYoneticisi|DockYoneticisi|MasaustuModelGocYoneticisi|MasaustuButunlukDenetleyici)\b'
        r'|"(?:masaustu_sayfalari_json|masaustu_tek_katman_sayfalari_json|tamekran_klasorler_json|dock_uygulamalari_json|masaustu_widgetlar_json)"'
    )
    for java_path in glob.glob(os.path.join(base_dir, "src", "**", "*.java"), recursive=True):
        with open(java_path, "r", encoding="utf-8", errors="replace") as f:
            ham = f.read()
        icerik = re.sub(r'//.*', '', ham)
        icerik = re.sub(r'/\*.*?\*/', '', icerik, flags=re.S)
        for m in v1_yasak_pattern.finditer(icerik):
            lineno = icerik[:m.start()].count("\n") + 1
            rel = os.path.relpath(java_path, base_dir)
            hatalar.append(f"[V1 Yasak Guard] {rel}:{lineno} -> Eski V1 sinifi/anahtari kaldirildi, MasaustuModelDeposu veya AyarBankasi kullanin")

    # 11. Handler Yasam Dongusu Guard: Anonim tek kullanimlik new Handler(Looper.getMainLooper()).post* yasagi
    anon_handler_pattern = re.compile(
        r'new\s+Handler\s*\(\s*(?:android\.os\.)?Looper\.getMainLooper\(\)\s*\)\s*\.'
    )
    for java_path in glob.glob(os.path.join(base_dir, "src", "**", "*.java"), recursive=True):
        with open(java_path, "r", encoding="utf-8", errors="replace") as f:
            icerik = f.read()
        for m in anon_handler_pattern.finditer(icerik):
            lineno = icerik[:m.start()].count("\n") + 1
            rel = os.path.relpath(java_path, base_dir)
            hatalar.append(f"[Anonim Handler Yasagi] {rel}:{lineno} -> Omru yonetilen Handler veya ArkaPlanHavuzu kullanin")

    # 12. XML & Manifest i18n Guard: sabit cok harfli metin yasagi
    xml_text_pattern = re.compile(r'android:(text|hint|label|contentDescription)="([^@"][^"]*)"')
    harf_2plus = re.compile(r'[A-Za-zçğıöşüÇĞİÖŞÜ]{2,}')
    for xml_path in glob.glob(os.path.join(base_dir, "res", "layout", "*.xml")) + [manifest_yolu]:
        rel = os.path.relpath(xml_path, base_dir)
        with open(xml_path, "r", encoding="utf-8", errors="replace") as f:
            for lineno, line in enumerate(f, 1):
                m = xml_text_pattern.search(line)
                if m and harf_2plus.search(m.group(2)):
                    hatalar.append(f"[XML/Manifest i18n Ihlali] {rel}:{lineno} -> @string kullanin: {m.group(2)}")

    # 13. Olu Kaynak Guard: hic referanslanmayan strings.xml / colors.xml anahtari yasagi
    tum_kaynak_kod = []
    for p in glob.glob(os.path.join(base_dir, "src", "**", "*.java"), recursive=True) + glob.glob(os.path.join(base_dir, "res", "**", "*.xml"), recursive=True) + [manifest_yolu] + glob.glob(os.path.join(base_dir, "tests", "*.java")):
        if os.path.basename(p) in ("strings.xml", "colors.xml"):
            continue
        with open(p, "r", encoding="utf-8", errors="replace") as f:
            tum_kaynak_kod.append(f.read())
    birlesik_kod = "\n".join(tum_kaynak_kod)
    kullanilan_str = {a or b for a, b in re.findall(r'R\.string\.([A-Za-z0-9_]+)|@string/([A-Za-z0-9_]+)', birlesik_kod)}
    for k in sorted(tr_sozluk):
        if k not in kullanilan_str:
            hatalar.append(f"[Olu String Kaynagi] strings.xml -> {k}")
    with open(os.path.join(base_dir, "res", "values", "colors.xml"), "r", encoding="utf-8", errors="replace") as f:
        renk_anahtarlari = re.findall(r'<color\s+name="([^"]+)"', f.read())
    kullanilan_renk = {a or b for a, b in re.findall(r'R\.color\.([A-Za-z0-9_]+)|@color/([A-Za-z0-9_]+)', birlesik_kod)}
    for rk in sorted(renk_anahtarlari):
        if rk not in kullanilan_renk:
            hatalar.append(f"[Olu Renk Kaynagi] colors.xml -> {rk}")

    # 14. Manifest Guvenlik Guard: android:allowBackup="false" zorunlulugu
    if 'android:allowBackup="false"' not in manifest_icerik:
        hatalar.append('[Manifest Guvenlik Ihlali] AndroidManifest.xml icinde android:allowBackup="false" eksik')

    # 15. Java Canli UI Turkce Metin Guard: Toast / Dialog baslik-metin icinde sabit Turkce literal yasagi
    java_ui_tr_pat = re.compile(
        r'(?:Arayuz(?:Temel)?Yardimcisi\.toast(?:Uzun)?\s*\([^;\n]*|Intent\.createChooser\s*\([^;\n]*|\.(?:setText|setTitle|setMessage)\s*\()\s*"[^"]*[çğıöşüÇĞİÖŞÜ][^"]*"'
    )
    for java_path in glob.glob(os.path.join(base_dir, "src", "**", "*.java"), recursive=True):
        with open(java_path, "r", encoding="utf-8", errors="replace") as f:
            lines = f.readlines()
        rel = os.path.relpath(java_path, base_dir)
        for lineno, line in enumerate(lines, 1):
            s = line.strip()
            if s.startswith(("//", "*", "/*")) or "LauncherLog." in s:
                continue
            if java_ui_tr_pat.search(line):
                hatalar.append(f"[Java Canli UI i18n Ihlali] {rel}:{lineno} -> R.string kullanin: {s[:80]}")

    # 16 & 20. Sıkılaştırılmış Katmanlı Mimari DAG Guard:
    #   model -> depo/sistem/arayuz/root yasak
    #   yardimci -> sistem/arayuz/root yasak
    #   depo -> sistem/arayuz yasak
    #   sistem -> arayuz yasak
    sinif_katmanlari = {}
    for jp in glob.glob(os.path.join(base_dir, "src", "com", "vezir", "launcher", "**", "*.java"), recursive=True):
        rel_pkg = os.path.relpath(jp, os.path.join(base_dir, "src", "com", "vezir", "launcher")).replace(os.sep, "/")
        katman = rel_pkg.split("/")[0] if "/" in rel_pkg else "root"
        sinif_adi = os.path.splitext(os.path.basename(jp))[0]
        sinif_katmanlari[sinif_adi] = katman

    for jp in glob.glob(os.path.join(base_dir, "src", "com", "vezir", "launcher", "**", "*.java"), recursive=True):
        rel_pkg = os.path.relpath(jp, os.path.join(base_dir, "src", "com", "vezir", "launcher")).replace(os.sep, "/")
        kaynak_katman = rel_pkg.split("/")[0] if "/" in rel_pkg else "root"
        if kaynak_katman not in ("model", "yardimci", "depo", "sistem"):
            continue
        if kaynak_katman == "model":
            yasak_hedefler = ("depo", "sistem", "arayuz", "root")
        elif kaynak_katman == "yardimci":
            yasak_hedefler = ("sistem", "arayuz", "root")
        elif kaynak_katman == "depo":
            yasak_hedefler = ("sistem", "arayuz")
        else:
            yasak_hedefler = ("arayuz",)
        with open(jp, "r", encoding="utf-8", errors="replace") as f:
            ham = f.read()
        rel = os.path.relpath(jp, base_dir)
        if kaynak_katman == "model" and re.search(r'^import\s+com\.vezir\.launcher\.(?:(?:depo|sistem|arayuz)\.|[*];)', ham, flags=re.M):
            hatalar.append(f"[DAG Ihlali] {rel} -> model/ katmani depo/sistem/arayuz/root import edemez")
        elif kaynak_katman == "yardimci" and re.search(r'^import\s+com\.vezir\.launcher\.(?:sistem|arayuz)\.', ham, flags=re.M):
            hatalar.append(f"[DAG Ihlali] {rel} -> yardimci/ katmani sistem/ veya arayuz/ import edemez")
        elif kaynak_katman == "depo" and re.search(r'^import\s+com\.vezir\.launcher\.(?:sistem|arayuz)\.', ham, flags=re.M):
            hatalar.append(f"[DAG Ihlali] {rel} -> depo/ katmani sistem/ veya arayuz/ import edemez")
        elif kaynak_katman == "sistem" and re.search(r'^import\s+com\.vezir\.launcher\.arayuz\.', ham, flags=re.M):
            hatalar.append(f"[DAG Ihlali] {rel} -> sistem/ katmani arayuz/ import edemez")
        govde = re.sub(r'//.*', '', ham)
        govde = re.sub(r'/\*.*?\*/', '', govde, flags=re.S)
        govde = re.sub(r'^import\s+.*$', '', govde, flags=re.M)
        govde = re.sub(r'"(?:\\.|[^"\\])*"', '""', govde)
        for hedef_sinif, hedef_katman in sinif_katmanlari.items():
            if hedef_katman in yasak_hedefler and re.search(r'\b' + re.escape(hedef_sinif) + r'\b', govde):
                hatalar.append(f"[DAG Ihlali] {rel} -> {kaynak_katman}/ icinden {hedef_katman}.{hedef_sinif} kullanimi yasak")

    # 17. Play Store Manifest Uyumluluk Guard
    if 'android:targetSdkVersion="36"' not in manifest_icerik:
        hatalar.append('[Play Store Ihlali] AndroidManifest.xml icinde targetSdkVersion="36" olmali')
    if 'android:usesCleartextTraffic="false"' not in manifest_icerik:
        hatalar.append('[Play Store Ihlali] AndroidManifest.xml icinde usesCleartextTraffic="false" olmali')
    if 'android:enableOnBackInvokedCallback="true"' not in manifest_icerik:
        hatalar.append('[Endustri Standardi] AndroidManifest.xml icinde enableOnBackInvokedCallback="true" olmali')
    if 'android.permission.INTERNET' in manifest_icerik:
        hatalar.append('[Play Store Ihlali] AndroidManifest.xml icinde INTERNET izni olmamali')
    if 'android.permission.REQUEST_INSTALL_PACKAGES' in manifest_icerik:
        hatalar.append('[Play Store Ihlali] AndroidManifest.xml icinde REQUEST_INSTALL_PACKAGES izni olmamali')
    if not re.search(r'<uses-permission[^>]*android\.permission\.CAMERA[^>]*maxSdkVersion="22"', manifest_icerik, re.S):
        hatalar.append('[Play Store Ihlali] CAMERA izni maxSdkVersion="22" ile sinirlandirilmali')

    # 18. Ham Color.parseColor Yasagi (DRY Renk Tokenlari)
    # 19. Dahili Wildcard Import Yasagi
    wild_import_pat = re.compile(r'^import\s+com\.vezir\.launcher(?:\.[a-z]+)?\.\*;\s*$', re.M)
    for jp in glob.glob(os.path.join(base_dir, "src", "**", "*.java"), recursive=True):
        with open(jp, "r", encoding="utf-8", errors="replace") as f:
            ham = f.read()
        rel = os.path.relpath(jp, base_dir)
        if "Color.parseColor(" in ham:
            hatalar.append(f"[DRY Renk Ihlali] {rel}: Color.parseColor() yerine ARGB int / R.color kullanin")
        if wild_import_pat.search(ham):
            hatalar.append(f"[Wildcard Import Ihlali] {rel}: acik import kullanin")

    # 21. Eski Paket Kimligi (com.tamekran) Yasagi
    for p in glob.glob(os.path.join(base_dir, "src", "**", "*.java"), recursive=True) + glob.glob(os.path.join(base_dir, "res", "**", "*.xml"), recursive=True) + [manifest_yolu]:
        with open(p, "r", encoding="utf-8", errors="replace") as f:
            if "com.tamekran" in f.read():
                hatalar.append(f"[Eski Paket Ihlali] {os.path.relpath(p, base_dir)}: com.vezir kullanin")

    if hatalar:
        print("[!] STATIK MIMARI GUARD HATALARI:")
        for h in hatalar:
            print("  -", h)
        sys.exit(1)
    print("[*] 21/21 statik mimari guard kontrolleri gecti (UI + Catch + version.json + Dil + Play Store + OgeTuru + Koyu Diyalog + Uyum + Thread + V2 Tek Yazici + Handler + XML i18n + Olu Kaynak + Manifest + Java UI i18n + Katman DAG + Play Uyum + ColorToken + Wildcard + Sikilastirilmis DAG + Paket Kimligi).")


run_static_guards()
ensure_r_java(base_dir)

ok = compile_and_run_unit_tests(os.pathsep.join([GEN_DIR, SRC_DIR]), quiet=False, base_dir=base_dir)
sys.exit(0 if ok else 1)
