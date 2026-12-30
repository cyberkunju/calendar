"""Static configuration for the India Calendar 2027 data pipeline.

Everything that is a *convention* (coverage window, reference locations, the
Malayalam month-boundary daylight fraction) lives here so that it can be
overridden or audited in one place.  No calendar value in this project is
hard-coded: dates are produced by the astronomy in :mod:`calendar_pipeline.astronomy`
and the rules in :mod:`calendar_pipeline.festivals`.
"""

from __future__ import annotations

from dataclasses import dataclass, field
from datetime import date, timedelta, timezone
from pathlib import Path

# --------------------------------------------------------------------------- #
# Paths
# --------------------------------------------------------------------------- #

#: ``.../Calender`` (the repository root).  This file lives at
#: ``<root>/calendar-pipeline/calendar_pipeline/config.py``.
PROJECT_ROOT = Path(__file__).resolve().parents[2]

EPHEMERIS_DIR = PROJECT_ROOT / ".toolchain" / "skyfield"
EPHEMERIS_FILE = EPHEMERIS_DIR / "de421.bsp"

CONTENT_DIR = PROJECT_ROOT / "content"
DATASETS_DIR = CONTENT_DIR / "datasets"
REFERENCE_DIR = CONTENT_DIR / "reference"
REPORTS_DIR = PROJECT_ROOT / "calendar-pipeline" / "reports"

# --------------------------------------------------------------------------- #
# Time
# --------------------------------------------------------------------------- #

#: Asia/Kolkata is a fixed +05:30 offset with no daylight-saving time, so a
#: fixed offset is exactly equivalent to the tz database entry and avoids a
#: dependency on a system tz database (Windows Python ships none by default).
IST = timezone(timedelta(hours=5, minutes=30), name="Asia/Kolkata")
TIMEZONE_NAME = "Asia/Kolkata"

# --------------------------------------------------------------------------- #
# Coverage
# --------------------------------------------------------------------------- #

#: The technical contract requires 2026-01-01..2028-12-31 (1,096 days) so the app
#: can display the real current date, the whole of 2027, and both year transitions.
DEFAULT_COVERAGE_START = date(2026, 1, 1)
DEFAULT_COVERAGE_END = date(2028, 12, 31)
EXPECTED_COVERAGE_DAYS = 1096

#: Coverage required by older revisions of the contract; kept as a regression guard.
LEGACY_COVERAGE_START = date(2026, 12, 1)
LEGACY_COVERAGE_END = date(2028, 1, 31)

SCHEMA_VERSION = 1
GENERATOR_VERSION = "1.2.2"

#: Dataset-level verification label.  Honest status: official Indian government
#: panchang data (Rashtriya Panchang, Saka 1948) only covers 2026-03-22..2027-04-20,
#: so most of 2027 is astronomically calculated and cross-checked against two
#: independent panchang publishers rather than officially verified.
DATASET_VERIFICATION = "calculated-and-cross-checked"

#: Last civil date covered by the official Rashtriya Panchang Saka 1948 edition.
OFFICIAL_REFERENCE_UNTIL = date(2027, 4, 20)

# --------------------------------------------------------------------------- #
# Astronomical constants that encode regional convention
# --------------------------------------------------------------------------- #

#: Malayalam (Kollavarsham) solar-month boundary rule (research rule "C").
#:
#: A Malayalam solar month begins on the sunrise-to-sunrise day of the sankranti
#: if the ingress instant falls before the end of *madhyahna*, i.e. before
#: ``sunrise + FRACTION * daylight``; otherwise it begins on the next day.  The
#: traditional fivefold division of daylight puts the start of *aparahna* at 3/5
#: of the day, hence 0.6.  This reproduces every rank-B 2027 month start in
#: ``content/reference/malayalam-2027-month-starts.csv``, including the 2026
#: Mithuna case (12:53 same day) and the 2027 Kanya case (14:02 next day), which
#: together rule out both a noon and a sunset cutoff.  Conflict A-03: a native
#: reviewer must confirm the convention; only this constant should need changing.
MALAYALAM_DAYLIGHT_CUTOFF_FRACTION = 0.6

#: Gujarat (Uttarayan) rule: Makara sankranti is observed on the day of ingress,
#: but if the ingress happens after sunset the observance moves to the next day
#: (Drik "observation date" convention; IMD gives the transit day).
GUJARAT_SANKRANTI_SUNSET_CUTOFF = True


# --------------------------------------------------------------------------- #
# Regions
# --------------------------------------------------------------------------- #


@dataclass(frozen=True)
class ReferenceLocation:
    name: str
    latitude_degrees: float
    longitude_degrees: float
    elevation_m: float

    def as_dict(self) -> dict:
        return {
            "name": self.name,
            "lat": self.latitude_degrees,
            "lon": self.longitude_degrees,
            "elevationM": self.elevation_m,
        }


@dataclass(frozen=True)
class RegionConfig:
    key: str
    dataset_id: str
    locale: str
    calendar_name_native: str
    calendar_name_english: str
    location: ReferenceLocation
    native_date_style: str
    extra: dict = field(default_factory=dict)

    @property
    def content_dir(self) -> Path:
        return DATASETS_DIR / self.key

    @property
    def output_paths(self) -> dict[str, Path]:
        base = self.content_dir
        return {
            "json": base / "calendar-2027.json",
            "csv": base / "days.csv",
            "festivals_csv": base / "festivals.csv",
            "sqlite": base / "calendar-2027.sqlite",
            "manifest": base / "manifest.json",
        }


MALAYALAM = RegionConfig(
    key="malayalam",
    dataset_id="malayalam-2027.5",
    locale="ml-IN",
    calendar_name_native="മലയാളം കലണ്ടർ",
    calendar_name_english="Malayalam Calendar",
    location=ReferenceLocation(
        name="Thiruvananthapuram",
        latitude_degrees=8.5241,
        longitude_degrees=76.9366,
        elevation_m=10.0,
    ),
    native_date_style="kollavarsham",
)

GUJARATI = RegionConfig(
    key="gujarati",
    dataset_id="gujarati-2027.5",
    locale="gu-IN",
    calendar_name_native="ગુજરાતી કેલેન્ડર",
    calendar_name_english="Gujarati Calendar",
    location=ReferenceLocation(
        name="Ahmedabad",
        latitude_degrees=23.0225,
        longitude_degrees=72.5714,
        elevation_m=53.0,
    ),
    native_date_style="vikram-samvat-amanta",
)

REGIONS: dict[str, RegionConfig] = {
    MALAYALAM.key: MALAYALAM,
    GUJARATI.key: GUJARATI,
}


def get_region(key: str) -> RegionConfig:
    try:
        return REGIONS[key]
    except KeyError:  # pragma: no cover - CLI argument validation
        raise SystemExit(
            f"unknown region {key!r}; choose one of: {', '.join(sorted(REGIONS))}"
        ) from None


def coverage_dates(start: date | None = None, end: date | None = None) -> list[date]:
    """Inclusive list of civil dates in the coverage window."""
    start = start or DEFAULT_COVERAGE_START
    end = end or DEFAULT_COVERAGE_END
    if end < start:  # pragma: no cover - CLI validation
        raise SystemExit(f"coverage end {end} is before start {start}")
    days = (end - start).days + 1
    return [start + timedelta(days=i) for i in range(days)]
