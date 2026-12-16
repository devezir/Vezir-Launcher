import os
import sys
import subprocess

base_dir = os.path.dirname(os.path.abspath(__file__))
tools_dir = os.environ.get("ANDROID_TOOLS_DIR", r"C:\Users\Vezir\tools")
jdk_bin = os.environ.get("JDK_HOME_BIN", os.path.join(tools_dir, "jdk-21", "bin"))

aapt2 = os.path.join(tools_dir, "aapt2.exe" if os.name == "nt" else "aapt2")
javac = os.path.join(jdk_bin, "javac.exe" if os.name == "nt" else "javac")
java = os.path.join(jdk_bin, "java.exe" if os.name == "nt" else "java")
android_jar = os.environ.get("ANDROID_JAR", os.path.join(tools_dir, "android-33.jar"))

bin_dir = os.path.join(base_dir, "bin")
gen_dir = os.path.join(base_dir, "gen")
os.makedirs(bin_dir, exist_ok=True)


def _en_guncel_kaynak_zamani():
    res_dir = os.path.join(base_dir, "res")
    manifest = os.path.join(base_dir, "AndroidManifest.xml")
    en_yeni = os.path.getmtime(manifest) if os.path.exists(manifest) else 0
    for root, dirs, files in os.walk(res_dir):
        en_yeni = max(en_yeni, os.path.getmtime(root))
        for name in files:
            en_yeni = max(en_yeni, os.path.getmtime(os.path.join(root, name)))
    return en_yeni


def ensure_r_java():
    r_java = os.path.join(gen_dir, "com", "tamekran", "launcher", "R.java")
    if os.path.exists(r_java) and os.path.getmtime(r_java) >= _en_guncel_kaynak_zamani():
        return
    print("[*] gen/R.java yok veya guncel degil -> AAPT2 ile uretiliyor...")
    os.makedirs(gen_dir, exist_ok=True)
    tmp_zip = os.path.join(bin_dir, "test_res.zip")
    tmp_apk = os.path.join(bin_dir, "test_base.apk")
    r_compile = subprocess.run([
        aapt2, "compile", "--dir", os.path.join(base_dir, "res"), "-o", tmp_zip
    ], capture_output=True, text=True, encoding="utf-8", errors="replace")
    if r_compile.returncode != 0:
        print("AAPT2 compile hatasi:", r_compile.stderr)
        sys.exit(1)
    r_link = subprocess.run([
        aapt2, "link", tmp_zip,
        "-I", android_jar,
        "--manifest", os.path.join(base_dir, "AndroidManifest.xml"),
        "-o", tmp_apk,
        "--java", gen_dir,
        "--auto-add-overlay"
    ], capture_output=True, text=True, encoding="utf-8", errors="replace")
    if r_link.returncode != 0:
        print("AAPT2 link hatasi:", r_link.stderr)
        sys.exit(1)
    for f in (tmp_zip, tmp_apk):
        if os.path.exists(f):
            os.remove(f)


import glob
import json
import re


def run_static_guards():
    """SPEC.md ve Tasarım Felsefesi statik mimari denetimleri."""
    hatalar = []

    # 1. UI Tasarım Felsefesi Guard: res/layout/*.xml icinde sabit 36-44dp yukseklik yasagi
    layout_pattern = re.compile(r'android:layout_height="(36|38|40|42|44)dp"')
    for xml_path in glob.glob(os.path.join(base_dir, "res", "layout", "*.xml")):
        with open(xml_path, "r", encoding="utf-8", errors="replace") as f:
            for lineno, line in enumerate(f, 1):
                if layout_pattern.search(line):
                    rel = os.path.relpath(xml_path, base_dir)
                    hatalar.append(f"[UI Felsefe Ihlali] {rel}:{lineno} -> {line.strip()}")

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
    ceviri_muaf = {"uygulama_adi", "destek_eposta"}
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

    # 10. V2 Tek Yazici Guard: Canli UI/alici siniflarinda dogrudan V1 masaustu yazicisi yasagi
    v1_writer_pattern = re.compile(
        r'\bMasaustuYoneticisi\.(?:sayfayaOgeEkle|sayfayaUygulamaEkle|masaustundenKaldir|sayfalariKaydet|bostaHucreyeVeyaYeniSayfayaEkle|sayfadaOgeDegistir)\s*\('
    )
    v1_muaf = {"MasaustuYoneticisi.java", "KlasorYoneticisi.java", "MasaustuModelGocYoneticisi.java"}
    for java_path in glob.glob(os.path.join(base_dir, "src", "**", "*.java"), recursive=True):
        if os.path.basename(java_path) in v1_muaf:
            continue
        with open(java_path, "r", encoding="utf-8", errors="replace") as f:
            icerik = f.read()
        for m in v1_writer_pattern.finditer(icerik):
            lineno = icerik[:m.start()].count("\n") + 1
            rel = os.path.relpath(java_path, base_dir)
            hatalar.append(f"[V1 Yazici Ihlali] {rel}:{lineno} -> MasaustuModelDeposu V2 Tek Yazici kullanin")

    if hatalar:
        print("[!] STATIK MIMARI GUARD HATALARI:")
        for h in hatalar:
            print("  -", h)
        sys.exit(1)
    print("[*] 10/10 statik mimari guard kontrolleri gecti (UI + Catch + version.json + Dil + Play Store + OgeTuru + Koyu Diyalog + Uyum + Thread + V2 Tek Yazici).")


run_static_guards()
ensure_r_java()

test_files = glob.glob(os.path.join(base_dir, "tests", "**", "*.java"), recursive=True)
sep = ";" if os.name == "nt" else ":"
cp = sep.join([android_jar, gen_dir, os.path.join(base_dir, "src")])

print(f"[*] Birim testleri derleniyor ({len(test_files)} dosya)...")
cmd_compile = [javac, "-Xlint:all,-serial,-deprecation,-options", "-Werror", "-encoding", "UTF-8", "-cp", cp, "-d", bin_dir] + test_files
res = subprocess.run(cmd_compile, capture_output=True, text=True, encoding="utf-8", errors="replace")
if res.returncode != 0:
    print("Test derleme hatasi:", res.stderr)
    sys.exit(1)

print("[*] Birim testleri calistiriliyor...\n")
run_cp = sep.join([android_jar, bin_dir, os.path.join(base_dir, "src"), gen_dir])
cmd_run = [java, "-cp", run_cp, "tests.BirimTestler"]
res_run = subprocess.run(cmd_run)
sys.exit(res_run.returncode)
