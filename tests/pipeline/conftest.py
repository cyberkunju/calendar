"""Test fixtures and import bootstrap for the India Calendar 2027 pipeline tests.

Run from the repository root::

    $env:PYTHONPATH="$PWD\.pylibs;$PWD\calendar-pipeline"
    python -m pytest tests/pipeline -q

The bootstrap below adds the workspace-local ``.pylibs`` and the
``calendar-pipeline`` package directory to ``sys.path`` so the suite also runs
without the environment variable set (the artefact-level tests need no third-party
packages at all; the astronomy tests need Skyfield/numpy).
"""

from __future__ import annotations

import json
import sys
from datetime import date
from pathlib import Path

import pytest

ROOT = Path(__file__).resolve().parents[2]
PIPELINE_DIR = ROOT / "calendar-pipeline"
PYLIBS = ROOT / ".pylibs"
for candidate in (PIPELINE_DIR, PYLIBS):
    if candidate.exists() and str(candidate) not in sys.path:
        sys.path.insert(0, str(candidate))

REGIONS = ("malayalam", "gujarati")
COVERAGE_START = date(2026, 1, 1)
COVERAGE_END = date(2028, 12, 31)


def dataset_path(region: str, filename: str = "calendar-2027.json") -> Path:
    return ROOT / "content" / "datasets" / region / filename


@pytest.fixture(scope="session")
def datasets() -> dict[str, dict]:
    """The committed contract JSON for both regions."""
    payload = {}
    for region in REGIONS:
        path = dataset_path(region)
        assert path.exists(), f"missing built dataset: {path}. Run: python -m calendar_pipeline build --all"
        payload[region] = json.loads(path.read_text(encoding="utf-8"))
    return payload


@pytest.fixture(scope="session")
def days_by_date(datasets) -> dict[str, dict[str, dict]]:
    return {
        region: {day["date"]: day for day in dataset["days"]}
        for region, dataset in datasets.items()
    }


@pytest.fixture(scope="session")
def festivals_by_date(datasets) -> dict[str, dict[str, list[dict]]]:
    index: dict[str, dict[str, list[dict]]] = {region: {} for region in REGIONS}
    for region, dataset in datasets.items():
        for festival in dataset["festivals"]:
            index[region].setdefault(festival["date"], []).append(festival)
    return index


@pytest.fixture(scope="session")
def astronomy():
    pytest.importorskip("skyfield")
    from calendar_pipeline.astronomy import get_astronomy

    return get_astronomy()


@pytest.fixture(scope="session")
def contexts() -> dict:
    """One CalendarContext per region, built once (slow: ephemeris work)."""
    pytest.importorskip("skyfield")
    from calendar_pipeline.context import CalendarContext

    return {
        region: CalendarContext(region, COVERAGE_START, COVERAGE_END)
        for region in REGIONS
    }

