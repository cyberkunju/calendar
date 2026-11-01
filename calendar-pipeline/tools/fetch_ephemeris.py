"""Fetch the JPL DE421 ephemeris into the workspace-local Skyfield data directory.

Two routes, tried in order:

1. Direct JPL download (``ssd.jpl.nasa.gov``).  Preferred, and the URL of record in the
   dataset source registry.
2. The PyPI ``skyfield-data`` wheel, which bundles the identical ``de421.bsp`` file.  This
   is the fallback used on build machines where the JPL hosts are TLS-intercepted and fail
   certificate verification (the situation on the machine this pipeline was developed on).

The file is verified by size and by opening it with jplephem's ``Spk`` reader, then installed
at ``.toolchain/skyfield/de421.bsp`` - the directory Skyfield's ``Loader`` is pointed at, so
nothing depends on a user-home cache.

Usage::

    python calendar-pipeline/tools/fetch_ephemeris.py [--force]
"""

from __future__ import annotations

import argparse
import io
import sys
import urllib.request
import zipfile
from pathlib import Path

PROJECT_ROOT = Path(__file__).resolve().parents[2]
DESTINATION = PROJECT_ROOT / ".toolchain" / "skyfield" / "de421.bsp"

JPL_URL = "https://ssd.jpl.nasa.gov/ftp/eph/planets/bsp/de421.bsp"
SKYFIELD_DATA_WHEEL = (
    "https://files.pythonhosted.org/packages/bb/46/"
    "e815e37cfb1f1108d80e45ee100c8a6d9f1d5999ccf1cf14dab7be6858dc/"
    "skyfield_data-7.0.0-py2.py3-none-any.whl"
)
WHEEL_MEMBER = "skyfield_data/data/de421.bsp"
EXPECTED_SIZE = 16_788_480
USER_AGENT = "india-calendar-pipeline/1.0"


def _download(url: str, timeout: int = 300) -> bytes:
    request = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    with urllib.request.urlopen(request, timeout=timeout) as response:
        return response.read()


def _from_jpl() -> bytes:
    print(f"trying JPL: {JPL_URL}")
    return _download(JPL_URL)


def _from_pypi() -> bytes:
    print(f"trying PyPI skyfield-data wheel: {SKYFIELD_DATA_WHEEL}")
    payload = _download(SKYFIELD_DATA_WHEEL)
    with zipfile.ZipFile(io.BytesIO(payload)) as archive:
        return archive.read(WHEEL_MEMBER)


def _verify(data: bytes) -> None:
    if len(data) != EXPECTED_SIZE:
        raise RuntimeError(f"unexpected de421.bsp size {len(data)} (expected {EXPECTED_SIZE})")
    try:
        from jplephem.spk import SPK  # type: ignore
    except Exception:  # pragma: no cover - jplephem missing is fine, size check stands
        return
    import tempfile

    with tempfile.NamedTemporaryFile(suffix=".bsp", delete=True) as handle:  # noqa: SIM115
        handle.write(data)
        handle.flush()
        SPK.open(handle.name)


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--force", action="store_true", help="re-download even if present")
    args = parser.parse_args(argv)

    if DESTINATION.exists() and not args.force:
        print(f"already present: {DESTINATION} ({DESTINATION.stat().st_size} bytes)")
        return 0

    data = None
    errors: list[str] = []
    for label, loader in (("JPL", _from_jpl), ("PyPI", _from_pypi)):
        try:
            data = loader()
            break
        except Exception as exc:  # noqa: BLE001 - report and try the next route
            errors.append(f"{label}: {exc}")
            print(f"  failed: {exc}")
    if data is None:
        print("\n".join(["could not fetch de421.bsp"] + errors), file=sys.stderr)
        return 1

    _verify(data)
    DESTINATION.parent.mkdir(parents=True, exist_ok=True)
    DESTINATION.write_bytes(data)
    print(f"installed {DESTINATION} ({len(data)} bytes)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
