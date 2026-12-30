"""Signs the built release APKs and collects them for one release of all the apps.

    .\\tools\\gradle.ps1 :app:assembleRelease :app:bundleRelease
    $env:KS_PASS = "..."
    python tools\\make_release.py 3.0.0 --keystore upload.jks --alias upload

Writes releases/<version>/apk/, aab/ and SHA256SUMS.txt. The releases folder is not committed.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import os
import shutil
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OUTPUTS = ROOT / "android" / "app" / "build" / "outputs"


def apps() -> list[str]:
    registry = json.loads((ROOT / "android" / "app" / "editions.json").read_text(encoding="utf-8"))
    return sorted(["malayalam", "gujarati"] + [entry["id"] for entry in registry])


def only(folder: Path, pattern: str) -> Path:
    found = list(folder.glob(pattern))
    if len(found) != 1:
        raise SystemExit(f"expected one {pattern} in {folder}, found {len(found)}; build the release first")
    return found[0]


def build_tool(name: str) -> str:
    sdk = Path(os.environ.get("ANDROID_HOME") or ROOT / ".android-sdk")
    newest = sorted((sdk / "build-tools").iterdir())[-1]
    for candidate in (newest / f"{name}.exe", newest / f"{name}.bat", newest / name):
        if candidate.exists():
            return str(candidate)
    raise SystemExit(f"{name} not found in {newest}")


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    parser.add_argument("version")
    parser.add_argument("--keystore", required=True, type=Path)
    parser.add_argument("--alias", required=True)
    args = parser.parse_args()
    if not os.environ.get("KS_PASS"):
        raise SystemExit("set KS_PASS to the keystore password")
    env = dict(os.environ)
    if not env.get("JAVA_HOME"):
        env["JAVA_HOME"] = str(ROOT / ".toolchain" / "jdk-21")

    out = ROOT / "releases" / args.version
    (out / "apk").mkdir(parents=True, exist_ok=True)
    (out / "aab").mkdir(parents=True, exist_ok=True)
    zipalign, apksigner = build_tool("zipalign"), build_tool("apksigner")
    sums = []
    for app in apps():
        built = only(OUTPUTS / "apk" / app / "release", "*.apk")
        aligned = out / "apk" / "aligned.tmp"
        signed = out / "apk" / f"{app}-calendar-2027-v{args.version}.apk"
        subprocess.run([zipalign, "-f", "4", str(built), str(aligned)], check=True)
        subprocess.run([apksigner, "sign", "--ks", str(args.keystore), "--ks-key-alias", args.alias,
                        "--ks-pass", "env:KS_PASS", "--v4-signing-enabled", "false",
                        "--out", str(signed), str(aligned)], check=True, env=env)
        aligned.unlink()
        shutil.copyfile(only(OUTPUTS / "bundle" / f"{app}Release", "*.aab"), out / "aab" / f"{app}-2027.aab")
        sums.append(f"{hashlib.sha256(signed.read_bytes()).hexdigest()}  {signed.name}")
        print("signed", app)
    (out / "SHA256SUMS.txt").write_text("\n".join(sums) + "\n", encoding="utf-8", newline="\n")
    print(len(sums), "apps in", out)


if __name__ == "__main__":
    main()
