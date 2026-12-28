"""Region context: everything the rules need for one region and coverage window."""

from __future__ import annotations

import csv
import json
from dataclasses import dataclass
from datetime import date
from functools import cached_property
from pathlib import Path

from .astronomy import Astronomy, get_astronomy
from .config import REFERENCE_DIR, RegionConfig, get_region
from .gujarati import GujaratiCalendar
from .lunar import LunarCalendar, Panchanga
from .malayalam import MalayalamCalendar, SolarIngressTable


@dataclass(frozen=True)
class ReferenceFestival:
    """One row of the researched 2027 reference CSV (authoritative for 2027)."""

    day: date
    name_native: str
    name_english: str
    category: str
    is_public_holiday: bool
    rule_id: str
    source_urls: tuple[str, ...]
    verification_status: str
    notes: str


def load_reference_festivals(region_key: str) -> list[ReferenceFestival]:
    """Load ``content/reference/<region>-2027-festivals.csv`` if present."""
    path = REFERENCE_DIR / f"{region_key}-2027-festivals.csv"
    if not path.exists():
        return []
    rows: list[ReferenceFestival] = []
    with path.open(encoding="utf-8", newline="") as fh:
        for row in csv.DictReader(fh):
            rows.append(
                ReferenceFestival(
                    day=date.fromisoformat(row["date_iso"]),
                    name_native=row["name_native"],
                    name_english=row["name_english"],
                    category=row["category"],
                    is_public_holiday=row["is_public_holiday"].strip().lower() == "true",
                    rule_id=row["rule_id"],
                    source_urls=tuple(
                        part.strip() for part in row["source_url"].split(";") if part.strip()
                    ),
                    verification_status=row["verification_status"],
                    notes=row.get("notes", ""),
                )
            )
    return rows


@dataclass(frozen=True)
class OfficialOverride:
    """A correction backed by an official state holiday list.

    Empty CSV cells are ``None`` and leave the generated value untouched.
    """

    year: int
    name_english: str
    day: date | None
    is_public_holiday: bool | None
    verification_status: str | None
    alt_date: date | None
    source_id: str | None
    notes: str | None


def load_official_overrides(region_key: str) -> list[OfficialOverride]:
    """Rows of ``content/reference/official-holiday-overrides.csv`` for a region."""
    path = REFERENCE_DIR / "official-holiday-overrides.csv"
    if not path.exists():
        return []

    def day_or_none(value: str) -> date | None:
        return date.fromisoformat(value) if value else None

    with path.open(encoding="utf-8", newline="") as fh:
        return [
            OfficialOverride(
                year=int(row["year"]),
                name_english=row["name_english"],
                day=day_or_none(row["date_iso"]),
                is_public_holiday=(
                    row["is_public_holiday"] == "true" if row["is_public_holiday"] else None
                ),
                verification_status=row["verification_status"] or None,
                alt_date=day_or_none(row["alt_date_iso"]),
                source_id=row["source_id"] or None,
                notes=row["notes"] or None,
            )
            for row in csv.DictReader(fh)
            if row["region"] == region_key
        ]


def load_reference_sources() -> list[dict]:
    """Load the researched source registry (list of contract ``SourceRecord``s)."""
    path = REFERENCE_DIR / "sources.json"
    if not path.exists():
        return []
    with path.open(encoding="utf-8") as fh:
        return json.load(fh)


def load_reference_month_starts() -> list[dict]:
    path = REFERENCE_DIR / "malayalam-2027-month-starts.csv"
    if not path.exists():
        return []
    with path.open(encoding="utf-8", newline="") as fh:
        return list(csv.DictReader(fh))


class CalendarContext:
    """Astronomy + regional calendar tables for one region and coverage window."""

    def __init__(
        self,
        region: RegionConfig | str,
        start: date,
        end: date,
        astronomy: Astronomy | None = None,
    ):
        self.region = get_region(region) if isinstance(region, str) else region
        self.start = start
        self.end = end
        self.astronomy = astronomy or get_astronomy()
        # Pad generously: the Kollavarsham builder needs sunrise/sunset for ingress
        # dates up to 45 days outside the coverage window.
        self.panchanga = Panchanga(
            self.astronomy, self.region.location, start, end, pad_days=50
        )
        self.ingresses = SolarIngressTable(self.astronomy, start, end, pad_days=46)
        self.lunar = LunarCalendar(self.panchanga)
        self.malayalam = MalayalamCalendar(self.panchanga, self.ingresses)
        self.gujarati = GujaratiCalendar(self.panchanga, self.lunar)

    @cached_property
    def reference_festivals(self) -> list[ReferenceFestival]:
        return load_reference_festivals(self.region.key)

    @cached_property
    def official_overrides(self) -> list[OfficialOverride]:
        return load_official_overrides(self.region.key)

    @cached_property
    def reference_sources(self) -> list[dict]:
        return load_reference_sources()

    @cached_property
    def reference_month_starts(self) -> list[dict]:
        return load_reference_month_starts()

    # ------------------------------------------------------------------ #
    # Convenience lookups used by festival rules
    # ------------------------------------------------------------------ #

    def days(self) -> list[date]:
        return self.panchanga.days

    def malayalam_month_days(self, month_index: int, gregorian_year: int) -> list[date]:
        start = self.malayalam.month_start(month_index, gregorian_year)
        return self.malayalam.days_in_month(start)

    def classical_month(self, classical_name: str, gregorian_year: int):
        """The regular amanta month with ``classical_name`` overlapping ``gregorian_year``.

        During an Adhika (intercalary) month two consecutive months share a name; the
        festival rules always anchor on the *regular* (Nija) month.  A Gregorian year
        can contain two months with the same classical name only across a very long
        span, so searching by overlap with the Gregorian year is enough.
        """
        candidates = []
        for month in self.lunar.months:
            if month.classical_name != classical_name:
                continue
            end = self.lunar.month_end_day(month)
            if month.start_day.year <= gregorian_year <= end.year:
                candidates.append(month)
        if not candidates:
            raise KeyError(f"{classical_name} amanta month not found in {gregorian_year}")
        regular = [month for month in candidates if not month.is_adhika]
        pool = regular if regular else candidates
        starting_in_year = [m for m in pool if m.start_day.year == gregorian_year]
        return starting_in_year[-1] if starting_in_year else pool[0]

    def classical_month_days(self, classical_name: str, gregorian_year: int) -> list[date]:
        return self.lunar.days_in_month(self.classical_month(classical_name, gregorian_year))
