"""Build, inspect, and stage loader-specific Remnant releases locally."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import tomllib
from zipfile import ZipFile

from changelog import VERSION, release_notes
from release_targets import TARGETS, resolve

ROOT = Path(__file__).resolve().parents[1]
ICON = "assets/remnant/icon.png"


def loaders_for(mc):
    return resolve(mc)[1]


def validate_tag(tag, version, mc):
    expected = f"v{version}+{mc}"
    if tag != expected and not (mc == "1.21.1" and tag == f"v{version}"):
        raise ValueError(f"Release tag must match {expected}")


def verify(path, mc, loader, version):
    java, loaders = resolve(mc)
    if loader not in loaders:
        raise ValueError(f"Unsupported loader {loader} for Minecraft {mc}")
    major, minor, patch = (mc.split(".") + ["0"])[:3]
    upper = f"{major}.{minor}.{int(patch) + 1}"
    with ZipFile(path) as jar:
        if jar.testzip() or jar.read(ICON) != (ROOT / "src/main/resources" / ICON).read_bytes():
            raise ValueError(f"Damaged archive or stale icon in {path}")
        if not jar.read("LICENSE") or not jar.read("net/bms/remnant/api/PlayerLedger.class"):
            raise ValueError(f"Missing license or API in {path}")
        if loader == "fabric":
            meta = json.loads(jar.read("fabric.mod.json"))
            identity = meta["id"], meta["version"]
            deps = meta["depends"]
            game = deps["minecraft"]
            expected_game = f">={mc} <{upper}"
            if deps.get("java") != f">={java}" or not {"fabric-api", "fabric-language-kotlin"} <= deps.keys():
                raise ValueError(f"Wrong Fabric dependencies in {path}")
            entry = "Fabric"
        else:
            descriptor = "mods.toml" if loader == "forge" else "neoforge.mods.toml"
            meta = tomllib.loads(jar.read(f"META-INF/{descriptor}").decode())
            mod, = meta["mods"]
            identity = mod["modId"], mod["version"]
            required = {d["modId"]: d["versionRange"] for d in meta["dependencies"]["remnant"]
                        if d.get("mandatory", d.get("type") == "required")}
            game = required["minecraft"]
            expected_game = f"[{mc},{upper})"
            if meta["modLoader"] != "kotlinforforge" or not {loader, "kotlinforforge"} <= required.keys():
                raise ValueError(f"Wrong {loader} dependencies in {path}")
            if loader == "forge":
                if "pack.mcmeta" not in jar.namelist():
                    raise ValueError(f"Missing pack.mcmeta in {path}")
                if json.loads(jar.read("pack.mcmeta"))["pack"]["pack_format"] != 15:
                    raise ValueError(f"Wrong 1.20.1 pack format in {path}")
            entry = "Forge" if loader == "forge" else "NeoForge"
        jar.getinfo(f"net/bms/remnant/Remnant{entry}Entrypoint.class")
        for name in jar.namelist():
            if name.endswith(".class") and int.from_bytes(jar.read(name)[6:8], "big") > java + 44:
                raise ValueError(f"{name} requires a newer Java version than {java}")
        if identity != ("remnant", version) or game != expected_game:
            raise ValueError(f"Wrong release metadata in {path}")


def stage_dependency(target, mc, loader, version):
    # A distinct module for each loader prevents resolving a Fabric jar on NeoForge.
    artifact = f"remnant-{loader}"
    revision = f"{version}+{mc}"
    folder = ROOT / "build/repository/net/bms/remnant" / artifact / revision
    folder.mkdir(parents=True, exist_ok=True)
    stem = folder / f"{artifact}-{revision}"
    shutil.copyfile(target, f"{stem}.jar")
    Path(f"{stem}.pom").write_text(
        '<project xmlns="http://maven.apache.org/POM/4.0.0"><modelVersion>4.0.0</modelVersion>'
        f'<groupId>net.bms.remnant</groupId><artifactId>{artifact}</artifactId>'
        f'<version>{revision}</version></project>\n', encoding="utf-8"
    )


def stage(mc, version, notes, tasks, verify_only):
    project = ROOT / "modern" if mc.startswith("26.") else ROOT
    if not verify_only:
        wrapper = [str(ROOT / "gradlew.bat")] if os.name == "nt" else ["bash", "./gradlew"]
        subprocess.run([*wrapper, "-p", str(project), f"-PminecraftTarget={mc}", *tasks, "build"],
                       cwd=ROOT, check=True)
    dest = ROOT / "build/release" / mc / version
    dest.mkdir(parents=True, exist_ok=True)
    hashes = []
    libs = project / ("build/legacy/libs" if mc == "1.20.1" else "build/libs")
    prefix = "Remnant" if project == ROOT else "remnant"
    for loader in loaders_for(mc):
        source = libs / f"{prefix}-{version}-{loader}-{mc}.jar"
        verify(source, mc, loader, version)
        target = dest / ("Remnant" + source.name[len(prefix):])
        shutil.copyfile(source, target)
        stage_dependency(target, mc, loader, version)
        hashes.append(f"{hashlib.sha256(target.read_bytes()).hexdigest()}  {target.name}")
    (dest / "SHA256SUMS.txt").write_text("\n".join(hashes) + "\n", encoding="utf-8", newline="\n")
    (dest / "RELEASE_NOTES.md").write_text(notes, encoding="utf-8")
    print("Verified", dest)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--minecraft", choices=(*TARGETS, "all"), default=os.getenv("MINECRAFT_TARGET", "1.21.1"))
    parser.add_argument("--github-output", type=Path)
    parser.add_argument("--verify-only", action="store_true")
    parser.add_argument("tasks", nargs="?", choices=["clean"])
    args = parser.parse_args()
    version, = re.findall(r"(?m)^mod_version=(.*)$", (ROOT / "gradle.properties").read_text())
    if not re.fullmatch(VERSION, version):
        parser.error("Invalid mod_version")
    notes = release_notes((ROOT / "CHANGELOG.md").read_text(encoding="utf-8"), version)
    if os.getenv("GITHUB_REF_TYPE") == "tag":
        validate_tag(os.environ["GITHUB_REF_NAME"], version, args.minecraft)
    if args.github_output:
        with args.github_output.open("a", encoding="utf-8") as output:
            print(f"version={version}", file=output)
        return
    for mc in TARGETS if args.minecraft == "all" else [args.minecraft]:
        if mc not in TARGETS:
            parser.error("Unknown Minecraft version")
        stage(mc, version, notes, [args.tasks] if args.tasks else [], args.verify_only)


if __name__ == "__main__":
    main()
