import os
import sys
import json
import re
import hashlib
import subprocess
import zipfile
import shutil
import glob
from datetime import datetime

from tools_common import (
    AAPT2,
    ANDROID_JAR,
    BASE_DIR,
    BUNDLETOOL_JAR,
    JARSIGNER,
    JAVA,
    JAVAC,
    JDK_BIN,
    R8_JAR,
    SIGNER_JAR,
    TOOLS_DIR,
    compile_and_run_unit_tests,
)

# Windows konsolu cp1254 iken test ozetindeki Turkce karakterler UnicodeEncodeError
# firlatmasin; gercek hatalar yine gorunur, yalnizca kodlanamayan karakterler degistirilir.
if hasattr(sys.stdout, "reconfigure"):
    try:
        sys.stdout.reconfigure(errors="replace")
    except (AttributeError, OSError):
        pass

base_dir = BASE_DIR
tools_dir = TOOLS_DIR
jdk_bin = JDK_BIN

aapt2 = AAPT2
android_jar = ANDROID_JAR
r8_jar = R8_JAR
signer_jar = SIGNER_JAR
javac = JAVAC
java = JAVA

version_file = os.path.join(base_dir, "version.json")
manifest_file = os.path.join(base_dir, "AndroidManifest.xml")
releases_dir = os.path.join(base_dir, "releases")
debug_mode = "--debug" in sys.argv

keystore_file = os.path.join(base_dir, "keystore", "vezir-android.jks")
signing_props_file = os.path.join(base_dir, "keystore", "playstore_signing.properties")
if not os.path.exists(signing_props_file):
    signing_props_file = os.path.join(base_dir, "keystore", "signing.properties")

os.makedirs(releases_dir, exist_ok=True)


def load_signing_config():
    cfg = {
        "ksAlias": os.environ.get("VEZIR_KS_ALIAS") or os.environ.get("TAMEKRAN_KS_ALIAS", "vezir"),
        "ksPass": os.environ.get("VEZIR_KS_PASS") or os.environ.get("TAMEKRAN_KS_PASS", ""),
        "ksKeyPass": os.environ.get("VEZIR_KS_KEY_PASS") or os.environ.get("TAMEKRAN_KS_KEY_PASS", "")
    }
    if os.path.exists(signing_props_file):
        with open(signing_props_file, "r", encoding="utf-8") as pf:
            for line in pf:
                line = line.strip()
                if not line or line.startswith("#") or "=" not in line:
                    continue
                k, v = line.split("=", 1)
                k = k.strip()
                v = v.strip()
                if k in cfg and v:
                    cfg[k] = v
    if not cfg["ksKeyPass"]:
        cfg["ksKeyPass"] = cfg["ksPass"]
    return cfg


def compute_sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        while True:
            chunk = f.read(8192)
            if not chunk:
                break
            h.update(chunk)
    return h.hexdigest()


# 1. Surum Yonetimi (version.json)
if not os.path.exists(version_file):
    print("Hata: version.json bulunamadi!")
    sys.exit(1)

with open(version_file, "r", encoding="utf-8") as f:
    ver_data = json.load(f)

cur_vc = ver_data.get("versionCode", 1)
cur_vn = ver_data.get("versionName", "1.0.0")

if "--bump" in sys.argv:
    bump_idx = sys.argv.index("--bump")
    bump_type = sys.argv[bump_idx + 1] if len(sys.argv) > bump_idx + 1 else "patch"
    parts = [int(p) for p in cur_vn.split(".")]
    while len(parts) < 3:
        parts.append(0)

    if bump_type == "major":
        parts[0] += 1
        parts[1] = 0
        parts[2] = 0
    elif bump_type == "minor":
        parts[1] += 1
        parts[2] = 0
    else:
        parts[2] += 1

    cur_vn = f"{parts[0]}.{parts[1]}.{parts[2]}"
    cur_vc += 1
    desc = "Surum guncellemesi"
    if len(sys.argv) > bump_idx + 2 and not sys.argv[bump_idx + 2].startswith("--"):
        desc = sys.argv[bump_idx + 2]

    ver_data["versionCode"] = cur_vc
    ver_data["versionName"] = cur_vn
    ver_data["apkName"] = f"VezirLauncher_v{cur_vn}_vc{cur_vc}.apk"
    ver_data["aabName"] = f"VezirLauncher_v{cur_vn}_vc{cur_vc}.aab"
    ver_data["changelog"] = desc
    ver_data["history"].insert(0, {
        "versionCode": cur_vc,
        "versionName": cur_vn,
        "date": datetime.now().strftime("%Y-%m-%d"),
        "changes": desc
    })
    with open(version_file, "w", encoding="utf-8", newline="\n") as f:
        json.dump(ver_data, f, indent=2, ensure_ascii=False)
    print(f"[*] Surum yukseltildi: v{cur_vn} (versionCode: {cur_vc})")

# 2. AndroidManifest.xml Senkronizasyonu
if os.path.exists(manifest_file):
    with open(manifest_file, "r", encoding="utf-8") as f:
        manifest_content = f.read()

    manifest_content = re.sub(r'android:versionCode="\d+"', f'android:versionCode="{cur_vc}"', manifest_content)
    manifest_content = re.sub(r'android:versionName="[^"]+"', f'android:versionName="{cur_vn}"', manifest_content)
    with open(manifest_file, "w", encoding="utf-8", newline="\n") as f:
        f.write(manifest_content)
    print(f"[*] AndroidManifest.xml guncellendi: versionCode={cur_vc}, versionName={cur_vn}, targetSdk=36")

os.chdir(base_dir)

# 3. Kaynaklari Derle (AAPT2)
print("\n[1/5] Kaynaklar derleniyor (AAPT2)...")
res_zip = os.path.join(base_dir, "compiled_res.zip")
if os.path.exists(res_zip):
    os.remove(res_zip)

cmd_compile = [aapt2, "compile", "--dir", "res", "-o", res_zip]
res = subprocess.run(cmd_compile, capture_output=True, text=True, encoding="utf-8", errors="replace")
if res.returncode != 0:
    print("AAPT2 derleme hatasi:", res.stderr)
    sys.exit(1)
print("AAPT2 derleme basarili.")

# 4. Kaynaklari Bagla ve R.java Uret
print("[2/5] Kaynaklar baglaniyor ve R.java uretiliyor...")
base_apk = os.path.join(base_dir, "base.apk")
if os.path.exists(base_apk):
    os.remove(base_apk)

gen_dir = os.path.join(base_dir, "gen")
shutil.rmtree(gen_dir, ignore_errors=True)
os.makedirs(gen_dir, exist_ok=True)

cmd_link = [
    aapt2, "link", res_zip,
    "-I", android_jar,
    "--manifest", "AndroidManifest.xml",
    "-o", base_apk,
    "--java", "gen",
    "--auto-add-overlay"
]
res = subprocess.run(cmd_link, capture_output=True, text=True, encoding="utf-8", errors="replace")
if res.returncode != 0:
    print("AAPT2 link hatasi:", res.stderr)
    sys.exit(1)
print("AAPT2 link basarili.")

# 5. Java Kodlarini Derle (javac)
print("[3/5] Java kodlari derleniyor (javac)...")
obj_dir = os.path.join(base_dir, "obj")
shutil.rmtree(obj_dir, ignore_errors=True)
os.makedirs(obj_dir, exist_ok=True)

java_files = glob.glob("gen/**/*.java", recursive=True) + glob.glob("src/**/*.java", recursive=True)
cmd_javac = [
    javac,
    "-Xlint:all,-serial,-deprecation,-options",
    "-Werror",
    "-encoding", "UTF-8",
    "-source", "1.8",
    "-target", "1.8",
    "-cp", android_jar,
    "-d", obj_dir
] + java_files
res = subprocess.run(cmd_javac, capture_output=True, text=True, encoding="utf-8", errors="replace")
if res.returncode != 0:
    print("javac hatasi:", res.stderr)
    print("stdout:", res.stdout)
    sys.exit(1)
print("javac derleme basarili.")

# 5.5 Zorunlu Birim Test Kapisi
if "--skip-tests" in sys.argv and not debug_mode:
    print("[HATA] Release derlemesinde '--skip-tests' kullanilamaz! Yalnizca '--debug' modunda test atlanabilir.")
    sys.exit(1)

if "--skip-tests" not in sys.argv:
    print("[3.5/5] Birim testleri calistiriliyor (BirimTestler)...")
    if not compile_and_run_unit_tests(obj_dir, quiet=True, base_dir=base_dir):
        print("[HATA] Birim testleri basarisiz oldu, derleme durduruldu!")
        sys.exit(1)

# 6. DEX Donusumu (D8 - min-api 8 uyumlu)
print("[4/5] Bayt kodlari DEX formatina donusturuluyor (D8 - Android 2.2 uyumlu)...")
bin_dir = os.path.join(base_dir, "bin")
shutil.rmtree(bin_dir, ignore_errors=True)
os.makedirs(bin_dir, exist_ok=True)

class_files = glob.glob("obj/**/*.class", recursive=True)
classes_jar = os.path.join(bin_dir, "input_classes.jar")
with zipfile.ZipFile(classes_jar, "w", zipfile.ZIP_STORED) as zf:
    for cls in class_files:
        zf.write(cls, os.path.relpath(cls, obj_dir).replace(os.sep, "/"))

cmd_d8 = [
    java, "-cp", r8_jar,
    "com.android.tools.r8.D8",
    "--release",
    "--lib", android_jar,
    "--min-api", "8",
    "--output", bin_dir,
    classes_jar
]
res = subprocess.run(cmd_d8, capture_output=True, text=True, encoding="utf-8", errors="replace")
if os.path.exists(classes_jar):
    os.remove(classes_jar)
if res.returncode != 0:
    print("D8 hatasi:", res.stderr)
    sys.exit(1)
print("D8 donusumu basarili.")

dex_file = os.path.join(bin_dir, "classes.dex")

# 7. Paketleme ve Fail-Closed Resmi Play Store Imzalama (APK + AAB)
print("[5/5] APK ve Play Store AAB paketlenip imzalaniyor...")
unsigned_apk = os.path.join(base_dir, "VezirLauncher_unsigned.apk")
shutil.copy2(base_apk, unsigned_apk)

with zipfile.ZipFile(unsigned_apk, "a") as z:
    z.write(dex_file, "classes.dex")

out_dir = os.path.join(base_dir, "out_sign")
shutil.rmtree(out_dir, ignore_errors=True)
os.makedirs(out_dir, exist_ok=True)

signing_cfg = load_signing_config()
if not debug_mode:
    if not os.path.exists(keystore_file):
        print(f"[HATA] Play Store keystore bulunamadi: {keystore_file}")
        sys.exit(1)
    if not signing_cfg["ksPass"]:
        print("[HATA] Keystore parolasi (VEZIR_KS_PASS veya keystore/playstore_signing.properties) bulunamadi!")
        sys.exit(1)

cmd_sign = [
    java, "-jar", signer_jar,
    "-a", unsigned_apk,
    "-o", out_dir,
    "--allowResign"
]
if not debug_mode:
    cmd_sign += [
        "--ks", keystore_file,
        "--ksAlias", signing_cfg["ksAlias"],
        "--ksPass", signing_cfg["ksPass"],
        "--ksKeyPass", signing_cfg["ksKeyPass"]
    ]
    print(f"[*] Resmi Vezir Play Store Keystore ile imzalaniyor ({signing_cfg['ksAlias']})...")
else:
    print("[*] UYARI: Debug sertifikasi ile imzalaniyor (--debug)...")

res = subprocess.run(cmd_sign, capture_output=True, text=True, encoding="utf-8", errors="replace")
if res.returncode != 0:
    print("Imzalama hatasi:", res.stderr)
    sys.exit(1)

signed_apks = glob.glob(os.path.join(out_dir, "*.apk"))
if not signed_apks:
    print("Hata: Imzali APK bulunamadi!")
    sys.exit(1)

final_apk_name = f"VezirLauncher_v{cur_vn}_vc{cur_vc}.apk"
release_apk_path = os.path.join(releases_dir, final_apk_name)
latest_apk_path = os.path.join(base_dir, "VezirLauncher.apk")
shutil.copy2(signed_apks[0], release_apk_path)
shutil.copy2(signed_apks[0], latest_apk_path)

aab_path = None
if not debug_mode:
    bundletool_jar = os.path.join(tools_dir, "bundletool.jar")
    if not os.path.exists(bundletool_jar):
        print(f"[HATA] Play Store AAB icin bundletool.jar bulunamadi: {bundletool_jar}")
        sys.exit(1)

    print("[*] Play Store AAB (Android App Bundle) olusturuluyor...")
    proto_apk = os.path.join(bin_dir, "base_proto.apk")
    r_proto = subprocess.run([
        aapt2, "link", "--proto-format", "compiled_res.zip",
        "-I", android_jar,
        "--manifest", "AndroidManifest.xml",
        "-o", proto_apk,
        "--auto-add-overlay"
    ], capture_output=True, text=True, encoding="utf-8", errors="replace")
    if r_proto.returncode != 0:
        print("AAPT2 proto link hatasi:", r_proto.stderr)
        sys.exit(1)

    base_zip = os.path.join(bin_dir, "base.zip")
    with zipfile.ZipFile(proto_apk, "r") as zin, zipfile.ZipFile(base_zip, "w", zipfile.ZIP_DEFLATED) as zout:
        for item in zin.infolist():
            data = zin.read(item.filename)
            if item.filename == "AndroidManifest.xml":
                zout.writestr("manifest/AndroidManifest.xml", data)
            elif item.filename == "resources.pb" or item.filename.startswith("res/"):
                zout.writestr(item.filename, data)
        zout.write(dex_file, "dex/classes.dex")

    aab_path = os.path.join(releases_dir, f"VezirLauncher_v{cur_vn}_vc{cur_vc}.aab")
    if os.path.exists(aab_path):
        os.remove(aab_path)
    aab_cmd = [
        java, "-jar", bundletool_jar, "build-bundle",
        f"--modules={base_zip}", f"--output={aab_path}"
    ]
    bundle_config = os.path.join(base_dir, "bundle_config.json")
    if os.path.exists(bundle_config):
        aab_cmd.append(f"--config={bundle_config}")
        print("[*] AAB yapilandirmasi uygulanacak (LANGUAGE split kapali)...")
    r_aab = subprocess.run(aab_cmd, capture_output=True, text=True, encoding="utf-8", errors="replace")
    if r_aab.returncode != 0:
        print("Bundletool hatasi:", r_aab.stderr)
        sys.exit(1)

    r_js = subprocess.run([
        JARSIGNER, "-keystore", keystore_file,
        "-storepass", signing_cfg["ksPass"], "-keypass", signing_cfg["ksKeyPass"],
        aab_path, signing_cfg["ksAlias"]
    ], capture_output=True, text=True, encoding="utf-8", errors="replace")
    if r_js.returncode != 0:
        print("Jarsigner hatasi:", r_js.stderr)
        sys.exit(1)

    print("[*] AAB dogrulaniyor (bundletool validate)...")
    r_val = subprocess.run([
        java, "-jar", bundletool_jar, "validate", f"--bundle={aab_path}"
    ], capture_output=True, text=True, encoding="utf-8", errors="replace")
    if r_val.returncode != 0:
        print("AAB dogrulama hatasi:", r_val.stderr)
        sys.exit(1)
    print("[*] AAB dogrulamasi basarili.")

apk_sha256 = compute_sha256(latest_apk_path)
ver_data["apkSha256"] = apk_sha256
ver_data["appName"] = "Vezir Launcher"
ver_data["packageName"] = "com.vezir.launcher"
ver_data["apkName"] = final_apk_name
ver_data["aabName"] = f"VezirLauncher_v{cur_vn}_vc{cur_vc}.aab"
with open(version_file, "w", encoding="utf-8", newline="\n") as f:
    json.dump(ver_data, f, indent=2, ensure_ascii=False)

# Temizlik
if os.path.exists(unsigned_apk):
    os.remove(unsigned_apk)
if os.path.exists(base_apk):
    os.remove(base_apk)
shutil.rmtree(out_dir, ignore_errors=True)

apk_size_kb = os.path.getsize(release_apk_path) / 1024.0
imza_etiketi = "Debug Key (--debug)" if debug_mode else "Resmi Play Store Key (vezir-android.jks)"
print("\n" + "="*50)
print("VEZIR LAUNCHER DERLEME VE IMZALAMA TAMAMLANDI!")
print(f"Yerel Test APK:   {latest_apk_path}")
print(f"Surum Arsivi APK: {release_apk_path}")
if aab_path:
    aab_size_kb = os.path.getsize(aab_path) / 1024.0
    print(f"Play Store AAB:   {aab_path} ({aab_size_kb:.1f} KB)")
print(f"APK Boyutu:       {apk_size_kb:.1f} KB")
print(f"APK SHA-256:      {apk_sha256}")
print(f"Uyumluluk:        Android 2.2 (API 8) -> Android 17 (API 36+)")
print(f"Imza Durumu:      {imza_etiketi}")
print("="*50)
