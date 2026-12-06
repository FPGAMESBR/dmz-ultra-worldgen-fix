import glob
import json
import os
import shutil
import subprocess
import zipfile

PROJ = os.path.dirname(os.path.abspath(__file__))
CNW = 0x08000000 if os.name == "nt" else 0


def resolve_jdk_tool(name: str) -> str:
    ext = ".exe" if os.name == "nt" else ""
    jdk_bin = os.environ.get("JDK17_BIN")
    if jdk_bin:
        cand = os.path.join(jdk_bin, name + ext)
        if os.path.exists(cand):
            return cand
    java_home = os.environ.get("JAVA_HOME")
    if java_home:
        cand = os.path.join(java_home, "bin", name + ext)
        if os.path.exists(cand):
            return cand
    if os.name == "nt":
        cand = os.path.join(r"C:\Program Files\Java\jdk-17\bin", name + ext)
        if os.path.exists(cand):
            return cand
    found = shutil.which(name)
    if found:
        return found
    raise FileNotFoundError(f"Could not locate JDK 17 tool '{name}'. Set JDK17_BIN or JAVA_HOME.")


def find_mod_jar(mods_dir: str, pattern: str, env_var: str, required: bool = True):
    override = os.environ.get(env_var)
    if override and os.path.exists(override):
        return override
    matches = sorted(glob.glob(os.path.join(mods_dir, pattern)))
    if matches:
        return matches[-1]
    if required:
        raise FileNotFoundError(f"Missing {pattern} in {mods_dir}. Set {env_var} or MODS_DIR.")
    return None


JAVAC = resolve_jdk_tool("javac")
JAVA = resolve_jdk_tool("java")
JAVAP = resolve_jdk_tool("javap")

HOME = os.path.expanduser("~")
CF_LIB = os.environ.get(
    "CF_LIBRARIES",
    os.path.join(HOME, "curseforge", "minecraft", "Install", "libraries"),
)
MODS_DIR = os.environ.get(
    "MODS_DIR",
    os.path.join(HOME, "curseforge", "minecraft", "Instances", "Dragon Mine Z - Definitive Edition", "mods"),
)
JAR_ULTRA_061 = find_mod_jar(MODS_DIR, "dmzultra-*.jar", "DMZULTRA_JAR", required=True)
JAR_ULTRA_070 = os.environ.get("DMZULTRA_070_JAR")
if not JAR_ULTRA_070:
    for cand_name in ("dmzultra-0.7.0 ALPHA.jar", "dmzultra-0.7.0 PREALPHA.jar", "dmzultra-0.7.0.jar"):
        cand = os.path.join(HOME, "Desktop", cand_name)
        if os.path.exists(cand):
            JAR_ULTRA_070 = cand
            break


def collect_base_classpath():
    jars = [
        os.path.join(CF_LIB, "net", "minecraftforge", "forge", "1.20.1-47.4.28", "forge-1.20.1-47.4.28-client.jar"),
        os.path.join(CF_LIB, "net", "minecraft", "client", "1.20.1-20230612.114412", "client-1.20.1-20230612.114412-srg.jar"),
        os.path.join(CF_LIB, "net", "minecraftforge", "forge", "1.20.1-47.4.28", "forge-1.20.1-47.4.28-universal.jar"),
        os.path.join(CF_LIB, "org", "spongepowered", "mixin", "0.8.5", "mixin-0.8.5.jar"),
    ]
    for pat in [
        os.path.join("net", "minecraftforge", "fmlcore", "1.20.1-47.4.28", "*.jar"),
        os.path.join("net", "minecraftforge", "javafmllanguage", "1.20.1-47.4.28", "*.jar"),
        os.path.join("net", "minecraftforge", "lowcodelanguage", "1.20.1-47.4.28", "*.jar"),
        os.path.join("net", "minecraftforge", "fmlloader", "1.20.1-47.4.28", "*.jar"),
        os.path.join("net", "minecraftforge", "eventbus", "*", "*.jar"),
        os.path.join("net", "minecraftforge", "coremods", "*", "*.jar"),
        os.path.join("com", "electronwill", "night-config", "*", "*", "*.jar"),
        os.path.join("it", "unimi", "dsi", "fastutil", "*", "*.jar"),
        os.path.join("org", "slf4j", "slf4j-api", "*", "*.jar"),
        os.path.join("com", "google", "guava", "guava", "31.1-jre", "*.jar"),
        os.path.join("com", "google", "code", "gson", "gson", "*", "*.jar"),
        os.path.join("org", "joml", "joml", "*", "*.jar"),
        os.path.join("org", "apache", "commons", "*", "*", "*.jar"),
        os.path.join("commons-io", "commons-io", "*", "*.jar"),
        os.path.join("com", "mojang", "authlib", "*", "*.jar"),
        os.path.join("io", "netty", "*", "*", "*.jar"),
        os.path.join("org", "apache", "logging", "log4j", "*", "*", "*.jar"),
        os.path.join("org", "ow2", "asm", "*", "9.7*", "*.jar"),
        os.path.join("cpw", "mods", "modlauncher", "*", "*.jar"),
        os.path.join("cpw", "mods", "securejarhandler", "*", "*.jar"),
        os.path.join("com", "mojang", "datafixerupper", "*", "*.jar"),
        os.path.join("com", "mojang", "logging", "*", "*.jar"),
        os.path.join("com", "mojang", "brigadier", "*", "*.jar"),
        os.path.join("net", "minecraftforge", "forgespi", "*", "*.jar"),
    ]:
        for p in sorted(glob.glob(os.path.join(CF_LIB, pat))):
            if p not in jars:
                jars.append(p)
    return [p for p in jars if os.path.exists(p)]


def compile_main(cp):
    out_dir = os.path.join(PROJ, "build", "classes", "main")
    shutil.rmtree(out_dir, ignore_errors=True)
    os.makedirs(out_dir, exist_ok=True)
    srcs = []
    for root, _, files in os.walk(os.path.join(PROJ, "src", "main", "java")):
        for f in sorted(files):
            if f.endswith(".java"):
                srcs.append(os.path.join(root, f))
    cmd = [JAVAC, "--release", "17", "-Xlint:deprecation", "-proc:none", "-cp", os.pathsep.join(cp), "-d", out_dir] + srcs
    print(f"[1/5] Compiling {len(srcs)} main sources (v1.1.3)...")
    r = subprocess.run(cmd, capture_output=True, text=True, creationflags=CNW)
    if r.stdout:
        print(r.stdout)
    if r.stderr:
        print(r.stderr)
    if r.returncode != 0:
        raise RuntimeError(f"Main compilation failed (rc={r.returncode})")
    print("      Main compilation OK!")
    return out_dir


def package_jar(classes_dir):
    libs_dir = os.path.join(PROJ, "build", "libs")
    os.makedirs(libs_dir, exist_ok=True)
    jar_path = os.path.join(libs_dir, "dmz_ultra_worldgen_fix-1.1.3.jar")
    manifest = (
        "Manifest-Version: 1.0\r\n"
        "Specification-Title: dmzultrafix\r\n"
        "Specification-Vendor: FPGAMESBR\r\n"
        "Specification-Version: 1\r\n"
        "Implementation-Title: DMZ Ultra WorldGen Fix\r\n"
        "Implementation-Version: 1.1.3\r\n"
        "Implementation-Vendor: FPGAMESBR\r\n"
        "MixinConfigs: dmzultrafix.mixins.json\r\n"
        "Created-By: 17 (Oracle Corporation)\r\n"
        "\r\n"
    )
    print(f"[2/5] Packaging {jar_path}...")
    with zipfile.ZipFile(jar_path, "w", zipfile.ZIP_DEFLATED) as zf:
        zf.writestr("META-INF/MANIFEST.MF", manifest.encode("utf-8"))
        res_root = os.path.join(PROJ, "src", "main", "resources")
        for root, _, files in os.walk(res_root):
            for f in sorted(files):
                full = os.path.join(root, f)
                arc = os.path.relpath(full, res_root).replace("\\", "/")
                zf.write(full, arc)
        for root, _, files in os.walk(classes_dir):
            for f in sorted(files):
                full = os.path.join(root, f)
                arc = os.path.relpath(full, classes_dir).replace("\\", "/")
                zf.write(full, arc)
    print(f"      Packaged OK ({os.path.getsize(jar_path):,} bytes)")
    return jar_path


def javap_dump(jar, fqcn):
    r = subprocess.run([JAVAP, "-c", "-p", "-s", "-cp", jar, fqcn], capture_output=True, text=True, creationflags=CNW)
    if r.returncode != 0:
        raise RuntimeError(f"javap failed for {fqcn} in {jar}: {r.stderr}")
    return r.stdout


def verify_jar_structure_and_targets(jar_path):
    print("[3/5] Verifying jar manifest, plugin, mixins, and bytecode targets...")
    with zipfile.ZipFile(jar_path) as zf:
        names = set(zf.namelist())
        mx = json.loads(zf.read("dmzultrafix.mixins.json").decode("utf-8"))
        toml = zf.read("META-INF/mods.toml").decode("utf-8")
        assert 'version="1.1.3"' in toml
        assert 'versionRange="[0.5,)"' in toml
        assert mx["plugin"] == "com.dmzultrafix.mixin.DmzUltraFixMixinPlugin"
        assert (mx["plugin"].replace(".", "/") + ".class") in names
        for cls in mx["mixins"]:
            assert (mx["package"].replace(".", "/") + "/" + cls + ".class") in names
        cc_tag_path = "data/dmzultra/tags/worldgen/biome/has_structure/capsule_corp.json"
        assert cc_tag_path in names, f"Missing {cc_tag_path} in JAR!"
        cc_tag = json.loads(zf.read(cc_tag_path).decode("utf-8"))
        assert cc_tag.get("replace") is False
        assert len(cc_tag.get("values", [])) >= 40
        assert all(isinstance(v, dict) and v.get("required") is False for v in cc_tag["values"])

    common_checks = {
        "com.dmzultra.r3.bleachworld.places.PlaceGround": [
            "static boolean vegetation(net.minecraft.world.level.block.state.BlockState);",
            "static boolean soft(net.minecraft.world.level.block.state.BlockState);",
            "static boolean liquid(net.minecraft.world.level.block.state.BlockState);",
            "static boolean natural(net.minecraft.world.level.block.state.BlockState);",
            "static boolean tree(net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos);",
        ],
        "com.dmzultra.structures.StructureGuard": [
            "static boolean recordable(net.minecraft.world.level.block.state.BlockState);",
            "static boolean same(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.state.BlockState);",
            "static void read(net.minecraft.world.level.BlockGetter, com.dmzultra.structures.StructureGuard$Capture, java.util.List<net.minecraft.world.level.levelgen.structure.BoundingBox>, net.minecraft.world.level.levelgen.structure.BoundingBox, com.dmzultra.structures.StructureGuard$Footprint);",
            "static int accept(net.minecraft.server.level.ServerLevel, java.util.List<com.dmzultra.structures.GuardData$Unit>);",
            "static boolean restore(net.minecraft.server.level.ServerLevel, com.dmzultra.structures.StructureGuard$LevelState, net.minecraft.core.BlockPos);",
        ],
        "com.dmzultra.structures.FittedSites": [
            "static boolean naturalLeaves(net.minecraft.world.level.block.state.BlockState);",
            "static boolean wild(net.minecraft.world.level.block.state.BlockState);",
        ],
        "com.dmzultra.r3.quincy.chapel.QuincyChapel": [
            "static boolean vegetation(net.minecraft.world.level.block.state.BlockState);",
            "private static boolean soft(net.minecraft.world.level.block.state.BlockState);",
            "static boolean natural(net.minecraft.world.level.block.state.BlockState);",
            "static boolean tree(net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos);",
        ],
    }

    school_checks = {
        "com.dmzultra.jjk.school.place.SchoolPlace": [
            "private static boolean vegetation(net.minecraft.world.level.block.state.BlockState);",
            "private static boolean soft(net.minecraft.world.level.block.state.BlockState);",
            "private static boolean liquid(net.minecraft.world.level.block.state.BlockState);",
            "private static boolean natural(net.minecraft.world.level.block.state.BlockState);",
            "private static boolean worldsOwn(net.minecraft.world.level.block.entity.BlockEntity);",
            "private static boolean growth(net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState);",
        ]
    }

    def has_school_place(jar_file: str) -> bool:
        with zipfile.ZipFile(jar_file) as zf_u:
            return "com/dmzultra/jjk/school/place/SchoolPlace.class" in zf_u.namelist()

    targets = [("DMZ Ultra (installed)", JAR_ULTRA_061, has_school_place(JAR_ULTRA_061))]
    if JAR_ULTRA_070 and os.path.exists(JAR_ULTRA_070) and os.path.abspath(JAR_ULTRA_070) != os.path.abspath(JAR_ULTRA_061):
        targets.append(("DMZ Ultra 0.7.0", JAR_ULTRA_070, has_school_place(JAR_ULTRA_070)))

    for label, target_jar, check_school in targets:
        for fqcn, sigs in common_checks.items():
            txt = javap_dump(target_jar, fqcn)
            for s in sigs:
                assert s in txt, f"[{label}] Missing in {fqcn}: {s}"
        if check_school:
            for fqcn, sigs in school_checks.items():
                txt = javap_dump(target_jar, fqcn)
                for s in sigs:
                    assert s in txt, f"[{label}] Missing in {fqcn}: {s}"
            print(f"      Verified ALL 5 target classes in {label}!")
        else:
            print(f"      Verified 4 target classes in {label} (SchoolPlace absent -> auto-skipped)!")


def run_tests(base_cp, jar_path):
    test_out = os.path.join(PROJ, "build", "classes", "test")
    shutil.rmtree(test_out, ignore_errors=True)
    os.makedirs(test_out, exist_ok=True)
    compile_cp = [jar_path] + base_cp
    test_src = os.path.join(PROJ, "src", "test", "java", "com", "dmzultrafix", "DmzUltraFixSelfTest.java")
    print("[4/5] Compiling unit & cross-version plugin tests...")
    r1 = subprocess.run(
        [JAVAC, "--release", "17", "-proc:none", "-cp", os.pathsep.join(compile_cp), "-d", test_out, test_src],
        capture_output=True, text=True, creationflags=CNW,
    )
    if r1.returncode != 0:
        print(r1.stdout, r1.stderr)
        raise RuntimeError("Test compilation failed!")

    def detect_mode(jar_file: str) -> str:
        with zipfile.ZipFile(jar_file) as zf_u:
            return "0.7.0" if "com/dmzultra/jjk/school/place/SchoolPlace.class" in zf_u.namelist() else "0.6.1"

    modes = [(detect_mode(JAR_ULTRA_061), JAR_ULTRA_061)]
    if JAR_ULTRA_070 and os.path.exists(JAR_ULTRA_070) and os.path.abspath(JAR_ULTRA_070) != os.path.abspath(JAR_ULTRA_061):
        modes.append((detect_mode(JAR_ULTRA_070), JAR_ULTRA_070))

    print(f"[5/5] Running unit tests ({', '.join(m for m, _ in modes)})...")
    for mode, ultra_jar in modes:
        run_cp = [test_out, jar_path, ultra_jar] + base_cp
        r2 = subprocess.run(
            [JAVA, "-cp", os.pathsep.join(run_cp), "com.dmzultrafix.DmzUltraFixSelfTest", "--mode", mode],
            capture_output=True, text=True, creationflags=CNW,
        )
        print("     ", r2.stdout.strip())
        if r2.stderr:
            print("     ", r2.stderr.strip())
        if r2.returncode != 0:
            raise RuntimeError(f"Unit tests failed for mode={mode}!")


if __name__ == "__main__":
    base_cp = collect_base_classpath()
    classes = compile_main(base_cp)
    jar = package_jar(classes)
    verify_jar_structure_and_targets(jar)
    run_tests(base_cp, jar)
    print("\nv1.1.3 BUILD + BYTECODE VERIFICATION + SELF-TESTS: 100% GREEN!")
