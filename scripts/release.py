"""Validate release metadata and stage only verified production artifacts."""

import argparse
import datetime
import hashlib
import json
import os
import re
import shutil
import tomllib
import zipfile
from pathlib import Path

from release_targets import resolve

ROOT = Path(__file__).resolve().parents[1]
MC = "1.21.1"


def release_metadata():
    properties = dict(re.findall(r"^([a-z_]+)=(.+)$", (ROOT / "gradle.properties").read_text(), re.MULTILINE))
    version = properties["mod_version"].strip()
    if not re.fullmatch(r"(?:0|[1-9]\d*)\.(?:0|[1-9]\d*)\.(?:0|[1-9]\d*)", version):
        raise ValueError("Release version must be a plain major.minor.patch value")
    tag = f"v{version}+{MC}"
    if MC == "1.21.1" and os.environ.get("GITHUB_REF_NAME") == f"v{version}":
        tag = f"v{version}"
    if os.environ.get("GITHUB_REF_TYPE") == "tag" and os.environ.get("GITHUB_REF_NAME") != tag:
        raise ValueError(f"Release tag must match {tag}")
    text = (ROOT / "CHANGELOG.md").read_text(encoding="utf-8")
    headings = list(re.finditer(r"^## (.+)$", text, re.MULTILINE))
    if not headings or headings[0][1] != "[Unreleased]":
        raise ValueError("CHANGELOG.md must begin its release sections with [Unreleased]")
    expected = re.compile(r"\[" + re.escape(version) + r"\] - (\d{4}-\d{2}-\d{2})")
    if len(headings) < 2 or not (current := expected.fullmatch(headings[1][1])):
        raise ValueError(f"The first dated changelog section must be [{version}] - YYYY-MM-DD")
    if sum(expected.fullmatch(heading[1]) is not None for heading in headings) != 1:
        raise ValueError(f"Duplicate [{version}] changelog section")
    date = datetime.date.fromisoformat(current[1])
    if date > datetime.date.today():
        raise ValueError("Release date is in the future")

    end = headings[2].start() if len(headings) > 2 else len(text)
    notes = text[headings[1].end() : end].strip()
    # The oldest section may be followed by the changelog's comparison links.
    notes = re.split(r"^\[(?:Unreleased|\d+\.\d+\.\d+)\]:", notes, maxsplit=1, flags=re.MULTILINE)[0].strip()
    categories = re.split(r"^### (.+)$", notes, flags=re.MULTILINE)
    allowed = {"Added", "Changed", "Deprecated", "Removed", "Fixed", "Security"}
    seen = set()
    for name, changes in zip(categories[1::2], categories[2::2]):
        if name not in allowed or name in seen:
            raise ValueError(f"Invalid or duplicate changelog category: {name}")
        if not re.search(r"^[-*] \S", changes, re.MULTILINE):
            raise ValueError(f"Changelog category {name} has no entries")
        seen.add(name)
    if not seen:
        raise ValueError("Release notes must contain Keep a Changelog categories")
    # Publishing hosts render this file outside CHANGELOG.md.
    return version, tag, f"## {version} - {date.isoformat()}\n\n{notes}\n"



def verify_jar(path, loader, version):
    java, _ = resolve(MC, loader)
    prefix = "assets/requiem_cinematics/"
    package = "dev/pokesmells/requiem/"
    upper = MC.rsplit(".", 1)
    end = f"{MC}.1" if MC.count(".") == 1 else f"{upper[0]}.{int(upper[1])+1}"
    with zipfile.ZipFile(path) as jar:
        names = set(jar.namelist())
        if jar.testzip() or any("releasefixture" in n or "releasecheck" in n for n in names):
            raise ValueError(f"Corrupt archive or test fixtures in {path}")
        icon = prefix + "icon.png"
        expected = ROOT / "src/main/resources"
        for entry in [icon, prefix+"lang/en_us.json", prefix+"sounds.json"]:
            if jar.read(entry) != (expected / entry).read_bytes():
                raise ValueError(f"Incorrect {entry} in {path}")
        if jar.read("META-INF/licenses/LICENSE") != (ROOT / "LICENSE").read_bytes():
            raise ValueError(f"Incorrect license in {path}")
        for event in json.loads(jar.read(prefix+"sounds.json")).values():
            for sound in event["sounds"]:
                name = sound if isinstance(sound, str) else sound["name"]
                if name.startswith("requiem_cinematics:"):
                    if not jar.read(prefix+"sounds/"+name.split(":")[1]+".ogg").startswith(b"OggS"):
                        raise ValueError(f"Invalid sound in {path}: {name}")
        for ext in (["vsh","fsh"] if java == 25 else ["vsh","fsh","json"]):
            jar.getinfo(prefix+"shaders/core/ethereal."+ext)
        mixins = "requiem_cinematics.mixins.json"
        config = json.loads(jar.read(mixins))
        if config["compatibilityLevel"] != f"JAVA_{java}":
            raise ValueError(f"Wrong Mixin Java version in {path}")
        for cls in config["mixins"] + config["client"]:
            jar.getinfo(config["package"].replace(".", "/")+"/"+cls+".class")
        for cls in ["RequiemData", "RequiemServer", "RequiemClient", "BetweenScreen", "DeathView", "MortalityRules"]:
            data = jar.read(package+cls+".class")
            if int.from_bytes(data[6:8], "big") > java+44:
                raise ValueError(f"Incompatible bytecode in {path}: {cls}")
        if loader == "fabric":
            mod = json.loads(jar.read("fabric.mod.json"))
            if (mod["id"], mod["version"], mod["icon"]) != ("requiem_cinematics", version, icon):
                raise ValueError(f"Incorrect Fabric metadata in {path}")
            if mod["depends"]["minecraft"] != f">={MC} <{end}" or mod["depends"]["java"] != f">={java}":
                raise ValueError(f"Incorrect Minecraft or Java in {path}")
            if not {"fabric-api","fabric-language-kotlin","fzzy_config"} <= mod["depends"].keys():
                raise ValueError(f"Missing Fabric dependencies in {path}")
            for side in ("main", "client"):
                jar.getinfo(mod["entrypoints"][side][0]["value"].replace(".", "/")+".class")
        else:
            file = "META-INF/mods.toml" if loader == "forge" else "META-INF/neoforge.mods.toml"
            meta = tomllib.loads(jar.read(file).decode())
            mod = meta["mods"][0]
            field = "iconFile" if java == 25 else "logoFile"
            if (mod["modId"], mod["version"], mod[field]) != ("requiem_cinematics", version, icon):
                raise ValueError(f"Incorrect {loader} metadata in {path}")
            deps = {item["modId"]: item["versionRange"] for item in meta["dependencies"]["requiem_cinematics"]}
            if deps["minecraft"] != f"[{MC},{end})" or not {loader,"kotlinforforge","fzzy_config"} <= deps.keys():
                raise ValueError(f"Incorrect dependencies in {path}")
            jar.getinfo(package + ("ForgeRequiem.class" if loader == "forge" else "NeoForgeRequiem.class"))
            if loader == "forge" and mixins not in jar.read("META-INF/MANIFEST.MF").decode():
                raise ValueError(f"Missing Forge mixin registration in {path}")


def stage(version, notes):
    dest = ROOT / "build/release" / version / MC
    jars = {loader: ROOT / "build" / MC / "libs" / f"Requiem-{version}-{loader}-{MC}.jar"
            for loader in resolve(MC)[1]}
    for loader, path in jars.items():
        verify_jar(path, loader, version)
    dest.mkdir(parents=True, exist_ok=True)
    outputs = [dest / "RELEASE-NOTES.md"]
    outputs[0].write_bytes(notes.encode())
    for loader, path in jars.items():
        target = dest / f"Requiem-{version}+{MC}-{loader}.jar"
        shutil.copy2(path, target)
        outputs.append(target)
        print(f"Verified {target.name}")
    sums = "".join(f"{hashlib.sha256(file.read_bytes()).hexdigest()}  {file.name}\n" for file in outputs)
    (dest / "SHA256SUMS").write_bytes(sums.encode())


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--minecraft", default=MC)
    parser.add_argument("--stage", action="store_true")
    args = parser.parse_args()
    MC = args.minecraft
    resolve(MC)
    version, tag, notes = release_metadata()
    if args.stage:
        stage(version, notes)
    else:
        print(f"version={version}\ntag={tag}")
        if os.environ.get("GITHUB_OUTPUT"):
            with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf8") as output:
                print(f"version={version}\ntag={tag}", file=output)
