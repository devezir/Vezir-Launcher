import glob
import os
import shutil
import subprocess
import sys

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
TOOLS_DIR = os.environ.get("ANDROID_TOOLS_DIR", r"C:\Users\Vezir\tools")
JDK_BIN = os.environ.get("JDK_HOME_BIN", os.path.join(TOOLS_DIR, "jdk-21", "bin"))

AAPT2 = os.path.join(TOOLS_DIR, "aapt2.exe" if os.name == "nt" else "aapt2")
JAVAC = os.path.join(JDK_BIN, "javac.exe" if os.name == "nt" else "javac")
JAVA = os.path.join(JDK_BIN, "java.exe" if os.name == "nt" else "java")
JARSIGNER = os.path.join(JDK_BIN, "jarsigner.exe" if os.name == "nt" else "jarsigner")
def _find_android_jar():
    env_jar = os.environ.get("ANDROID_JAR")
    if env_jar:
        return env_jar
    sdk_36 = os.path.join(
        os.environ.get("LOCALAPPDATA", ""),
        "Android", "Sdk", "platforms", "android-36", "android.jar"
    )
    candidates = [
        os.path.join(TOOLS_DIR, "android-36.jar"),
        sdk_36,
        os.path.join(TOOLS_DIR, "android-33.jar"),
    ]
    for path in candidates:
        if path and os.path.exists(path):
            return path
    return os.path.join(TOOLS_DIR, "android-33.jar")


ANDROID_JAR = _find_android_jar()
R8_JAR = os.path.join(TOOLS_DIR, "r8.jar")
SIGNER_JAR = os.path.join(TOOLS_DIR, "uber-apk-signer.jar")
BUNDLETOOL_JAR = os.path.join(TOOLS_DIR, "bundletool.jar")

BIN_DIR = os.path.join(BASE_DIR, "bin")
GEN_DIR = os.path.join(BASE_DIR, "gen")
OBJ_DIR = os.path.join(BASE_DIR, "obj")
SRC_DIR = os.path.join(BASE_DIR, "src")
TESTS_DIR = os.path.join(BASE_DIR, "tests")
TESTS_JSON_DIR = os.path.join(BASE_DIR, "tests_json")


def _en_guncel_kaynak_zamani(base_dir=BASE_DIR):
    res_dir = os.path.join(base_dir, "res")
    manifest = os.path.join(base_dir, "AndroidManifest.xml")
    en_yeni = os.path.getmtime(manifest) if os.path.exists(manifest) else 0
    for root, _, files in os.walk(res_dir):
        en_yeni = max(en_yeni, os.path.getmtime(root))
        for name in files:
            en_yeni = max(en_yeni, os.path.getmtime(os.path.join(root, name)))
    return en_yeni


def ensure_r_java(base_dir=BASE_DIR):
    """gen/R.java yoksa veya kaynaklardan eskiyse AAPT2 ile yeniden üretir."""
    gen_dir = os.path.join(base_dir, "gen")
    bin_dir = os.path.join(base_dir, "bin")
    r_java = os.path.join(gen_dir, "com", "vezir", "launcher", "R.java")
    if os.path.exists(r_java) and os.path.getmtime(r_java) >= _en_guncel_kaynak_zamani(base_dir):
        return

    print("[*] gen/R.java yok veya guncel degil -> AAPT2 ile uretiliyor...")
    os.makedirs(bin_dir, exist_ok=True)
    os.makedirs(gen_dir, exist_ok=True)
    tmp_zip = os.path.join(bin_dir, "test_res.zip")
    tmp_apk = os.path.join(bin_dir, "test_base.apk")
    try:
        r_compile = subprocess.run([
            AAPT2, "compile", "--dir", os.path.join(base_dir, "res"), "-o", tmp_zip
        ], capture_output=True, text=True, encoding="utf-8", errors="replace")
        if r_compile.returncode != 0:
            print("AAPT2 compile hatasi:", r_compile.stderr)
            sys.exit(1)
        r_link = subprocess.run([
            AAPT2, "link", tmp_zip,
            "-I", ANDROID_JAR,
            "--manifest", os.path.join(base_dir, "AndroidManifest.xml"),
            "-o", tmp_apk,
            "--java", gen_dir,
            "--auto-add-overlay"
        ], capture_output=True, text=True, encoding="utf-8", errors="replace")
        if r_link.returncode != 0:
            print("AAPT2 link hatasi:", r_link.stderr)
            sys.exit(1)
    finally:
        for f in (tmp_zip, tmp_apk):
            if os.path.exists(f):
                os.remove(f)


def compile_and_run_unit_tests(app_cp, quiet=False, base_dir=BASE_DIR):
    """
    Test-only saf Java org.json + tests/**/*.java sınıflarını derleyip JVM'de çalıştırır.
    app_cp: Derlenmiş uygulama sınıf yolu (örn. obj_dir veya gen_dir:src_dir).
    """
    test_json_dir = os.path.join(base_dir, "tests_json")
    tests_dir = os.path.join(base_dir, "tests")
    json_obj_dir = os.path.join(base_dir, "obj_test_json")
    test_obj_dir = os.path.join(base_dir, "obj_test_run")

    shutil.rmtree(json_obj_dir, ignore_errors=True)
    shutil.rmtree(test_obj_dir, ignore_errors=True)
    os.makedirs(json_obj_dir, exist_ok=True)
    os.makedirs(test_obj_dir, exist_ok=True)

    try:
        json_files = glob.glob(os.path.join(test_json_dir, "**", "*.java"), recursive=True)
        if json_files:
            j_compile = subprocess.run([
                JAVAC,
                "-Xlint:all,-serial,-deprecation,-options",
                "-Werror",
                "-encoding", "UTF-8",
                "-source", "1.8",
                "-target", "1.8",
                "-d", json_obj_dir
            ] + json_files, capture_output=True, text=True, encoding="utf-8", errors="replace")
            if j_compile.returncode != 0:
                print("Test JSON derleme hatasi:", j_compile.stderr)
                return False

        test_files = glob.glob(os.path.join(tests_dir, "**", "*.java"), recursive=True)
        if not quiet:
            print(f"[*] Birim testleri derleniyor ({len(test_files)} dosya)...")

        cp_parts = []
        if json_files:
            cp_parts.append(json_obj_dir)
        if app_cp:
            cp_parts.append(app_cp)
        cp_parts.append(ANDROID_JAR)
        compile_cp = os.pathsep.join(cp_parts)

        t_compile = subprocess.run([
            JAVAC,
            "-Xlint:all,-serial,-deprecation,-options",
            "-Werror",
            "-encoding", "UTF-8",
            "-source", "1.8",
            "-target", "1.8",
            "-cp", compile_cp,
            "-d", test_obj_dir
        ] + test_files, capture_output=True, text=True, encoding="utf-8", errors="replace")
        if t_compile.returncode != 0:
            print("Test derleme hatasi:", t_compile.stderr)
            return False

        if not quiet:
            print("[*] Birim testleri calistiriliyor...\n")

        run_parts = []
        if json_files:
            run_parts.append(json_obj_dir)
        run_parts.append(test_obj_dir)
        if app_cp:
            run_parts.append(app_cp)
        run_parts.append(ANDROID_JAR)
        run_cp = os.pathsep.join(run_parts)

        cmd_run = [
            JAVA,
            "-Dstdout.encoding=UTF-8",
            "-Dstderr.encoding=UTF-8",
            "-cp", run_cp,
            "tests.BirimTestler"
        ]
        if quiet:
            t_run = subprocess.run(cmd_run, capture_output=True, text=True, encoding="utf-8", errors="replace")
            if t_run.returncode != 0:
                print(t_run.stdout)
                print(t_run.stderr)
                return False
            for line in t_run.stdout.splitlines():
                if "SONU" in line or "BASARI" in line or "KUSURSUZ" in line:
                    print(" ", line)
            return True
        else:
            t_run = subprocess.run(cmd_run)
            return t_run.returncode == 0
    finally:
        shutil.rmtree(json_obj_dir, ignore_errors=True)
        shutil.rmtree(test_obj_dir, ignore_errors=True)
