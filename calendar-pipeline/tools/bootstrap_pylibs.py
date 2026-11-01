"""Bootstrap the workspace-local Python dependency set into ``.pylibs``.

Why this exists: ``pip install --target .pylibs`` fails in this workspace because pip
writes ephemeral ``*.whl.metadata`` files into its own temp directory and the OS
sandbox denies those writes.  This script does the same job without pip's tempfile
machinery: it asks the PyPI JSON API for the newest compatible wheel of each
package, downloads it into ``.tmp/wheels`` and unpacks it into ``.pylibs``.

Wheels are plain ZIP archives, so extraction is equivalent to installation for
pure-Python and manylinux/win binary wheels alike (no post-install script is run
by any of these packages; numpy ships its extension modules inside the wheel).

Usage:
    python calendar-pipeline/tools/bootstrap_pylibs.py [--pylibs .pylibs]
"""

from __future__ import annotations

import argparse
import json
import platform
import shutil
import sys
import urllib.request
import zipfile
from pathlib import Path

PACKAGES = {
    # runtime
    "numpy": {},
    "certifi": {},
    "jplephem": {},
    "sgp4": {},
    "skyfield": {},
    # test harness
    "pytest": {},
    "iniconfig": {},
    "packaging": {},
    "pluggy": {},
    "colorama": {},
    "pygments": {"optional": True},
}

PY_TAG = f"cp{sys.version_info.major}{sys.version_info.minor}"
ARCH = "win_amd64" if platform.machine().lower() in {"amd64", "x86_64"} else "win32"


def _json(url: str) -> dict:
    req = urllib.request.Request(url, headers={"User-Agent": "india-calendar-bootstrap/1.0"})
    with urllib.request.urlopen(req, timeout=60) as fh:
        return json.load(fh)


def best_wheel(project: str) -> tuple[str, str] | None:
    meta = _json(f"https://pypi.org/pypi/{project}/json")
    version = meta["info"]["version"]
    files = meta["releases"].get(version, [])
    # Prefer a binary wheel matching this interpreter, else a universal wheel.
    candidates = [f for f in files if f["filename"].endswith(".whl")]
    if not candidates:
        print(f"  !! {project} {version}: no wheel available")
        return None

    def rank(f: dict) -> int:
        name = f["filename"]
        if PY_TAG in name and ARCH in name:
            return 0
        if PY_TAG in name and "none-any" in name:
            return 1
        if "py3-none-any" in name or "py2.py3-none-any" in name:
            return 2
        if f.get("packagetype") == "bdist_wheel" and "win_amd64" in name:
            return 3
        return 9

    candidates.sort(key=rank)
    best = candidates[0]
    if rank(best) == 9:
        print(f"  !! {project} {version}: no compatible wheel, skipped")
        return None
    return best["filename"], best["url"]


def unpack(wheel: Path, dest: Path) -> None:
    with zipfile.ZipFile(wheel) as zf:
        zf.extractall(dest)


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--pylibs", default=".pylibs")
    ap.add_argument("--wheels", default=".tmp/wheels")
    args = ap.parse_args()

    root = Path.cwd()
    dest = (root / args.pylibs).resolve()
    wheel_dir = (root / args.wheels).resolve()
    dest.mkdir(parents=True, exist_ok=True)
    wheel_dir.mkdir(parents=True, exist_ok=True)

    failures: list[str] = []
    for project, opts in PACKAGES.items():
        try:
            pick = best_wheel(project)
        except Exception as exc:  # noqa: BLE001 - report and continue
            if opts.get("optional"):
                print(f"  -- {project}: skipped ({exc})")
                continue
            failures.append(f"{project}: metadata error {exc}")
            continue
        if pick is None:
            if not opts.get("optional"):
                failures.append(f"{project}: no compatible wheel")
            continue
        filename, url = pick
        target = wheel_dir / filename
        if not target.exists():
            print(f"  <- {filename}")
            req = urllib.request.Request(url, headers={"User-Agent": "india-calendar-bootstrap/1.0"})
            with urllib.request.urlopen(req, timeout=300) as fh, target.open("wb") as out:
                shutil.copyfileobj(fh, out)
        unpack(target, dest)
        print(f"  ++ {project} -> {dest}")

    # Trim files that only matter to pip itself.
    for junk in dest.glob("**/__pycache__"):
        shutil.rmtree(junk, ignore_errors=True)

    if failures:
        print("\nFAILED:")
        for item in failures:
            print("  -", item)
        return 1
    print(f"\nOK: dependencies unpacked into {dest}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
