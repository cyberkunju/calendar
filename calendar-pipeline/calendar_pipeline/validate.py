"""Dataset validation: the invariants the pytest suite and the CLI both enforce.

The validator works on the *serialised* contract JSON (not the in-memory model) so
that it checks exactly what the Android app will consume.  It also cross-checks the
SQLite QA artifact against the JSON and writes a machine-readable validation report
plus a Markdown summary under ``calendar-pipeline/reports/``.
"""

from __future__ import annotations

import json
import re
import sqlite3
from dataclasses import dataclass, field
from datetime import date, timedelta
from pathlib import Path

from .config import (
    DEFAULT_COVERAGE_END,
    DEFAULT_COVERAGE_START,
    EXPECTED_COVERAGE_DAYS,
    LEGACY_COVERAGE_END,
    LEGACY_COVERAGE_START,
    OFFICIAL_REFERENCE_UNTIL,
    PROJECT_ROOT,
)
from .context import load_official_overrides
from .segments import (
    GULIKAKALAM_SEGMENT,
    RAHUKALAM_SEGMENT,
    SEGMENT_COUNT,
    YAMAGANDAM_SEGMENT,
    segment_boundaries,
)

JAVA_EPOCH = date(1970, 1, 1)

#: Day-record keys added by the day-segment feature (Rahukalam/Gulikakalam/Yamagandam).
DAY_SEGMENT_KEYS = (
    "rahukalamStart",
    "rahukalamEnd",
    "gulikakalamStart",
    "gulikakalamEnd",
    "yamagandamStart",
    "yamagandamEnd",
)

MALAYALAM_SCRIPT = "\u0d00-\u0d7f"
GUJARATI_SCRIPT = "\u0a80-\u0aff"
MALAYALAM_DIGITS = "൦൧൨൩൪൫൬൭൮൯"
GUJARATI_DIGITS = "૦૧૨૩૪૫૬૭૮૯"

DAY_REQUIRED_KEYS = {
    "epochDay": int,
    "date": str,
    "gregorianYear": int,
    "gregorianMonth": int,
    "gregorianDay": int,
    "weekdayIso": int,
    "traditionalYear": int,
    "traditionalYearLabelNative": str,
    "traditionalMonthIndex": int,
    "traditionalMonthNative": str,
    "traditionalMonthEnglish": str,
    "traditionalDay": int,
    "traditionalDateNative": str,
    "traditionalDateEnglish": str,
    "isHoliday": bool,
    "isFestival": bool,
    "festivalCount": int,
    "dataStatus": str,
}

FESTIVAL_REQUIRED_KEYS = {
    "id": str,
    "epochDay": int,
    "date": str,
    "nameNative": str,
    "nameEnglish": str,
    "category": str,
    "isPublicHoliday": bool,
    "sourceId": str,
    "verificationStatus": str,
}

SOURCE_REQUIRED_KEYS = {"id", "title", "publisher", "url", "accessedOn", "notes"}
DATASET_REQUIRED_KEYS = {
    "schemaVersion",
    "datasetId",
    "region",
    "locale",
    "timezone",
    "referenceLocation",
    "calendarNameNative",
    "calendarNameEnglish",
    "coverage",
    "generatedAt",
    "generatorVersion",
    "verification",
    "days",
    "festivals",
    "sources",
}


@dataclass
class CheckResult:
    name: str
    passed: bool
    detail: str = ""


@dataclass
class ValidationReport:
    dataset_id: str
    checks: list[CheckResult] = field(default_factory=list)
    #: ``generatedAt`` of the validated dataset; dates the written report
    dataset_generated_at: str = ""

    def add(self, name: str, passed: bool, detail: str = "") -> None:
        self.checks.append(CheckResult(name=name, passed=passed, detail=detail))

    def extend(self, other: "ValidationReport") -> None:
        self.checks.extend(other.checks)

    @property
    def passed(self) -> bool:
        return all(check.passed for check in self.checks)

    @property
    def failures(self) -> list[CheckResult]:
        return [check for check in self.checks if not check.passed]

    def as_dict(self) -> dict:
        return {
            "datasetId": self.dataset_id,
            "passed": self.passed,
            "checkCount": len(self.checks),
            "failures": [
                {"check": check.name, "detail": check.detail} for check in self.failures
            ],
            "checks": [
                {"name": check.name, "passed": check.passed, "detail": check.detail}
                for check in self.checks
            ],
        }

    def to_markdown(self) -> str:
        lines = [
            f"# Validation report - {self.dataset_id}",
            "",
            f"**Result: {'PASS' if self.passed else 'FAIL'}** "
            f"({len(self.checks) - len(self.failures)}/{len(self.checks)} checks passed)",
            "",
            "| Check | Result | Detail |",
            "|---|---|---|",
        ]
        for check in self.checks:
            status = "PASS" if check.passed else "**FAIL**"
            detail = check.detail.replace("|", "\\|")
            lines.append(f"| `{check.name}` | {status} | {detail} |")
        lines.append("")
        return "\n".join(lines)


def load_dataset(path: Path) -> dict:
    with path.open(encoding="utf-8") as handle:
        return json.load(handle)


# --------------------------------------------------------------------------- #
# Individual checks
# --------------------------------------------------------------------------- #


def validate_dataset_shape(dataset: dict) -> ValidationReport:
    report = ValidationReport(dataset_id=dataset.get("datasetId", "<missing>"))
    missing = DATASET_REQUIRED_KEYS - set(dataset)
    report.add("dataset.required_keys", not missing, f"missing: {sorted(missing)}" if missing else "ok")
    report.add(
        "dataset.verification_label",
        dataset.get("verification") == "calculated-and-cross-checked",
        f"verification={dataset.get('verification')!r}",
    )
    report.add(
        "dataset.timezone",
        dataset.get("timezone") == "Asia/Kolkata",
        f"timezone={dataset.get('timezone')!r}",
    )
    report.add(
        "dataset.schema_version",
        dataset.get("schemaVersion") == 1,
        f"schemaVersion={dataset.get('schemaVersion')!r}",
    )
    location = dataset.get("referenceLocation") or {}
    report.add(
        "dataset.reference_location",
        all(key in location for key in ("name", "lat", "lon", "elevationM")),
        str(location),
    )
    dataset_id = dataset.get("datasetId") or ""
    report.add(
        "dataset.id_format",
        bool(re.fullmatch(r"[a-z]+-2027\.\d+", dataset_id)),
        f"datasetId={dataset_id!r} (expected <region>-2027.<revision>)",
    )
    return report


def validate_days(dataset: dict) -> ValidationReport:
    report = ValidationReport(dataset_id=dataset.get("datasetId", "<missing>"))
    days = dataset.get("days", [])
    coverage = dataset.get("coverage", {})
    start = date.fromisoformat(coverage["start"])
    end = date.fromisoformat(coverage["end"])
    expected_days = (end - start).days + 1

    report.add(
        "days.coverage_count",
        len(days) == expected_days,
        f"{len(days)} days for {start}..{end} (expected {expected_days})",
    )
    report.add(
        "days.expected_contract_count",
        expected_days == EXPECTED_COVERAGE_DAYS and start == DEFAULT_COVERAGE_START and end == DEFAULT_COVERAGE_END,
        f"coverage {start}..{end}; contract requires 2026-01-01..2028-12-31 (1,096 days)",
    )
    report.add(
        "days.legacy_coverage_subset",
        start <= LEGACY_COVERAGE_START and end >= LEGACY_COVERAGE_END,
        f"{start}..{end} contains legacy 2026-12-01..2028-01-31",
    )

    dates = [day["date"] for day in days]
    report.add("days.unique_dates", len(set(dates)) == len(dates), f"{len(set(dates))} unique of {len(dates)}")

    contiguous = True
    detail = "ok"
    for index, day in enumerate(days):
        expected = start + timedelta(days=index)
        if day["date"] != expected.isoformat():
            contiguous = False
            detail = f"index {index}: {day['date']} != {expected}"
            break
    report.add("days.contiguous", contiguous, detail)

    epoch_ok = True
    weekday_ok = True
    gregorian_ok = True
    for day in days:
        current = date.fromisoformat(day["date"])
        if day["epochDay"] != (current - JAVA_EPOCH).days:
            epoch_ok = False
        if day["weekdayIso"] != current.isoweekday():
            weekday_ok = False
        if (day["gregorianYear"], day["gregorianMonth"], day["gregorianDay"]) != (
            current.year,
            current.month,
            current.day,
        ):
            gregorian_ok = False
    report.add("days.epoch_day_consistency", epoch_ok, "epochDay == days since 1970-01-01")
    report.add("days.weekday_consistency", weekday_ok, "weekdayIso == ISO weekday")
    report.add("days.gregorian_fields", gregorian_ok, "gregorian* match date")

    # schema types
    type_errors = []
    for day in days:
        for key, expected_type in DAY_REQUIRED_KEYS.items():
            value = day.get(key)
            if not isinstance(value, expected_type) or (
                expected_type is int and isinstance(value, bool)
            ):
                type_errors.append(f"{day['date']}:{key}={value!r}")
        for key in ("tithiIndex", "nakshatraIndex"):
            if day.get(key) is not None and not isinstance(day[key], int):
                type_errors.append(f"{day['date']}:{key}={day[key]!r}")
        for key in ("pakshaNative", "tithiNative", "nakshatraNative", "sunrise", "sunset"):
            if day.get(key) is not None and not isinstance(day[key], str):
                type_errors.append(f"{day['date']}:{key}")
        for key in DAY_SEGMENT_KEYS:
            if not isinstance(day.get(key), str):
                type_errors.append(f"{day['date']}:{key}")
    report.add(
        "days.schema_types",
        not type_errors,
        "ok" if not type_errors else "; ".join(type_errors[:5]),
    )

    # ranges and names
    index_errors = []
    for day in days:
        if not 1 <= day["traditionalMonthIndex"] <= 12:
            index_errors.append(f"{day['date']} monthIndex={day['traditionalMonthIndex']}")
        if day.get("tithiIndex") is not None and not 1 <= day["tithiIndex"] <= 30:
            index_errors.append(f"{day['date']} tithiIndex={day['tithiIndex']}")
        if day.get("nakshatraIndex") is not None and not 1 <= day["nakshatraIndex"] <= 27:
            index_errors.append(f"{day['date']} nakshatraIndex={day['nakshatraIndex']}")
        if day["traditionalDay"] < 1:
            index_errors.append(f"{day['date']} traditionalDay={day['traditionalDay']}")
        if day["traditionalDay"] > 32:
            index_errors.append(f"{day['date']} traditionalDay={day['traditionalDay']} > 32")
    report.add(
        "days.index_ranges",
        not index_errors,
        "ok" if not index_errors else "; ".join(index_errors[:5]),
    )

    report.add(
        "days.data_status_values",
        all(day["dataStatus"] in {"verified", "calculated", "review-needed"} for day in days),
        "dataStatus in {verified, calculated, review-needed}",
    )

    # sunrise/sunset ordering
    sun_errors = []
    for day in days:
        sunrise, sunset = day.get("sunrise"), day.get("sunset")
        if sunrise is None or sunset is None:
            sun_errors.append(f"{day['date']} missing sun times")
            continue
        if not (sunrise.endswith("+05:30") and sunset.endswith("+05:30")):
            sun_errors.append(f"{day['date']} sun times not IST-offset")
        elif sunrise >= sunset:
            sun_errors.append(f"{day['date']} sunrise >= sunset")
    report.add(
        "days.sunrise_sunset",
        not sun_errors,
        "ok" if not sun_errors else "; ".join(sun_errors[:5]),
    )

    # festival flags consistent with festivals table
    counts: dict[int, int] = {}
    for festival in dataset.get("festivals", []):
        counts[festival["epochDay"]] = counts.get(festival["epochDay"], 0) + 1
    flag_errors = []
    for day in days:
        expected = counts.get(day["epochDay"], 0)
        if day["festivalCount"] != expected:
            flag_errors.append(f"{day['date']} festivalCount {day['festivalCount']} != {expected}")
        if day["isFestival"] != (expected > 0):
            flag_errors.append(f"{day['date']} isFestival mismatch")
    report.add(
        "days.festival_flags",
        not flag_errors,
        "ok" if not flag_errors else "; ".join(flag_errors[:5]),
    )
    return report


def _script_check(value: str, pattern: str) -> bool:
    import re

    return bool(re.search(f"[{pattern}]", value or ""))


def validate_native_scripts(dataset: dict) -> ValidationReport:
    report = ValidationReport(dataset_id=dataset.get("datasetId", "<missing>"))
    region = dataset.get("region")
    pattern = MALAYALAM_SCRIPT if region == "malayalam" else GUJARATI_SCRIPT
    other = GUJARATI_SCRIPT if region == "malayalam" else MALAYALAM_SCRIPT
    errors = []
    for day in dataset.get("days", []):
        for key in ("traditionalMonthNative", "traditionalDateNative", "traditionalYearLabelNative"):
            if not _script_check(day.get(key, ""), pattern):
                errors.append(f"{day['date']}:{key} not {region} script")
        if day.get("nakshatraNative") and not _script_check(day["nakshatraNative"], pattern):
            errors.append(f"{day['date']}:nakshatraNative")
        for key in ("traditionalMonthNative", "traditionalDateNative"):
            if _script_check(day.get(key, ""), other):
                errors.append(f"{day['date']}:{key} contains the other region's script")
        if not day["traditionalDateNative"]:
            errors.append(f"{day['date']}:empty traditionalDateNative")
    report.add(
        "native.script_consistency",
        not errors,
        "ok" if not errors else "; ".join(errors[:5]),
    )

    if region == "gujarati":
        digit_errors = [
            day["date"]
            for day in dataset.get("days", [])
            if not any(ch in day["traditionalYearLabelNative"] for ch in GUJARATI_DIGITS)
        ]
        report.add(
            "native.gujarati_numerals",
            not digit_errors,
            "ok" if not digit_errors else f"years without Gujarati digits: {digit_errors[:5]}",
        )
    return report


def validate_festivals(dataset: dict) -> ValidationReport:
    report = ValidationReport(dataset_id=dataset.get("datasetId", "<missing>"))
    festivals = dataset.get("festivals", [])
    sources = {source["id"] for source in dataset.get("sources", [])}
    ids = [festival["id"] for festival in festivals]

    report.add("festivals.unique_ids", len(set(ids)) == len(ids), f"{len(set(ids))} unique of {len(ids)}")
    report.add("festivals.non_empty", len(festivals) > 0, f"{len(festivals)} records")

    type_errors = []
    for festival in festivals:
        for key, expected_type in FESTIVAL_REQUIRED_KEYS.items():
            value = festival.get(key)
            if not isinstance(value, expected_type):
                type_errors.append(f"{festival.get('id')}:{key}")
    report.add(
        "festivals.schema_types",
        not type_errors,
        "ok" if not type_errors else "; ".join(type_errors[:5]),
    )

    fk_errors = [f["id"] for f in festivals if f["sourceId"] not in sources]
    report.add(
        "festivals.source_referential_integrity",
        not fk_errors,
        "ok" if not fk_errors else f"{len(fk_errors)} unknown source ids: {fk_errors[:5]}",
    )

    epoch_errors = []
    for festival in festivals:
        current = date.fromisoformat(festival["date"])
        if festival["epochDay"] != (current - JAVA_EPOCH).days:
            epoch_errors.append(festival["id"])
    report.add(
        "festivals.epoch_day_consistency",
        not epoch_errors,
        "ok" if not epoch_errors else f"{len(epoch_errors)} mismatches",
    )

    coverage = dataset.get("coverage", {})
    start = date.fromisoformat(coverage["start"])
    end = date.fromisoformat(coverage["end"])
    outside = [
        f["id"]
        for f in festivals
        if not start <= date.fromisoformat(f["date"]) <= end
    ]
    report.add(
        "festivals.within_coverage",
        not outside,
        "ok" if not outside else f"{len(outside)} outside coverage: {outside[:5]}",
    )

    report.add(
        "festivals.verification_values",
        all(
            f["verificationStatus"] in {"reference-verified", "calculated", "review-needed", "verified"}
            for f in festivals
        ),
        "verificationStatus values valid",
    )
    report.add(
        "festivals.category_values",
        all(
            f["category"] in {"religious", "national", "harvest", "cultural", "observance"}
            for f in festivals
        ),
        "category values valid",
    )
    report.add(
        "festivals.has_rule_id",
        all(f.get("ruleId") for f in festivals),
        "every festival carries a rule id (contract accuracy rule 1)",
    )

    # Reference CSVs must be reflected exactly for 2027.
    reference_findings = _check_reference_csv(dataset)
    report.add(
        "festivals.reference_2027_coverage",
        reference_findings is None,
        reference_findings or "all reference CSV rows present with matching date",
    )
    source_findings = _check_reference_source_urls(dataset)
    report.add(
        "festivals.reference_source_urls",
        source_findings is None,
        source_findings or "each 2027 row points at a source whose URL matches the CSV",
    )

    # Islamic observances must never be marked reference-verified without evidence.
    islamic = [
        f
        for f in festivals
        if f.get("ruleId") in {"MOON-SIGHTING"}
        and f["verificationStatus"] == "reference-verified"
        and date.fromisoformat(f["date"]) > OFFICIAL_REFERENCE_UNTIL
    ]
    report.add(
        "festivals.sighting_claims_honest",
        not islamic,
        "ok" if not islamic else f"{len(islamic)} sighting festivals claimed verified outside official coverage",
    )

    alt_errors = [f["id"] for f in festivals if not _alt_date_ok(f)]
    report.add(
        "festivals.alt_date",
        not alt_errors,
        "ok" if not alt_errors else f"invalid altDate: {alt_errors[:5]}",
    )

    script = MALAYALAM_SCRIPT if dataset.get("region") == "malayalam" else GUJARATI_SCRIPT
    undescribed = [
        f["id"]
        for f in festivals
        if f.get("descriptionEnglish")
        and not _script_check(f.get("descriptionNative") or "", script)
    ]
    report.add(
        "festivals.native_descriptions",
        not undescribed,
        "ok" if not undescribed else f"{len(undescribed)} without native text: {undescribed[:5]}",
    )

    override_findings = _check_official_overrides(dataset)
    report.add(
        "festivals.official_holiday_lists",
        override_findings is None,
        override_findings or "every official-list override is reflected",
    )
    return report


def _alt_date_ok(festival: dict) -> bool:
    """``altDate`` is optional; when present it is another day of a disputed row."""
    value = festival.get("altDate")
    if value is None:
        return True
    try:
        date.fromisoformat(value)
    except (TypeError, ValueError):
        return False
    return value != festival["date"] and festival["verificationStatus"] == "review-needed"


def _overrides_by_name(dataset: dict, year: int) -> dict:
    return {
        o.name_english: o
        for o in load_official_overrides(dataset.get("region"))
        if o.year == year
    }


def _expected_2027_date(row: dict, overrides: dict) -> str:
    """The reference CSV date, unless an official holiday list moved it."""
    override = overrides.get(row["name_english"])
    if override is not None and override.day is not None:
        return override.day.isoformat()
    return row["date_iso"]


def _check_official_overrides(dataset: dict) -> str | None:
    errors = []
    for override in load_official_overrides(dataset.get("region")):
        matches = [
            f
            for f in dataset.get("festivals", [])
            if f["nameEnglish"] == override.name_english
            and f["date"].startswith(f"{override.year}-")
        ]
        if len(matches) != 1:
            errors.append(f"{override.year} {override.name_english}: {len(matches)} rows")
            continue
        festival = matches[0]
        expected = (
            ("date", override.day and override.day.isoformat()),
            ("isPublicHoliday", override.is_public_holiday),
            ("verificationStatus", override.verification_status),
            ("altDate", override.alt_date and override.alt_date.isoformat()),
            ("sourceId", override.source_id),
        )
        errors.extend(
            f"{festival['id']}.{key}={festival.get(key)!r}, list says {value!r}"
            for key, value in expected
            if value is not None and festival.get(key) != value
        )
    return f"{len(errors)} mismatch(es): {errors[:5]}" if errors else None


def _check_reference_source_urls(dataset: dict) -> str | None:
    """Every 2027 reference row's sourceId must point at a source cited by the CSV."""
    import csv

    region = dataset.get("region")
    path = PROJECT_ROOT / "content" / "reference" / f"{region}-2027-festivals.csv"
    if not path.exists():
        return None
    sources = {source["id"]: source.get("url", "") for source in dataset.get("sources", [])}
    by_date_name: dict[tuple[str, str], dict] = {}
    by_date_native: dict[tuple[str, str], dict] = {}
    for festival in dataset.get("festivals", []):
        key = (festival["date"], festival["nameEnglish"])
        by_date_name[key] = festival
        by_date_native[(festival["date"], festival["nameNative"])] = festival

    def normalise(url: str) -> str:
        return url.split("#", 1)[0].split("?", 1)[0].rstrip("/").lower()

    errors = []
    overrides = _overrides_by_name(dataset, 2027)
    for row in csv.DictReader(path.open(encoding="utf-8")):
        day = _expected_2027_date(row, overrides)
        festival = by_date_name.get((day, row["name_english"])) or by_date_native.get(
            (day, row["name_native"])
        )
        if festival is None:
            continue
        override = overrides.get(row["name_english"])
        if override is not None and festival["sourceId"] == override.source_id:
            continue  # the official list is the source now
        cited = [normalise(part.strip()) for part in row["source_url"].split(";") if part.strip()]
        actual = normalise(sources.get(festival["sourceId"], ""))
        if actual not in cited:
            errors.append(
                f"{row['date_iso']} {row['name_english']}: sourceId {festival['sourceId']} "
                f"({actual}) not among cited {cited}"
            )
    if errors:
        return f"{len(errors)} source mismatch(es): {errors[:5]}"
    return None


def _check_reference_csv(dataset: dict) -> str | None:
    """Return an error string if any 2027 reference row is missing/mismatched."""
    import csv

    region = dataset.get("region")
    path = PROJECT_ROOT / "content" / "reference" / f"{region}-2027-festivals.csv"
    if not path.exists():
        return "reference CSV absent (skipped)"
    rows = list(csv.DictReader(path.open(encoding="utf-8")))
    by_date_name = {(f["date"], f["nameEnglish"]) for f in dataset.get("festivals", [])}
    by_date_native = {(f["date"], f["nameNative"]) for f in dataset.get("festivals", [])}
    overrides = _overrides_by_name(dataset, 2027)
    missing = [
        f"{_expected_2027_date(row, overrides)} {row['name_english']}"
        for row in rows
        if (_expected_2027_date(row, overrides), row["name_english"]) not in by_date_name
        and (_expected_2027_date(row, overrides), row["name_native"]) not in by_date_native
    ]
    if missing:
        return f"{len(missing)} reference rows missing: {missing[:5]}"
    return None


def validate_month_starts(dataset: dict) -> ValidationReport:
    """Malayalam month starts must match the research CSV (Kollavarsham 2027)."""
    report = ValidationReport(dataset_id=dataset.get("datasetId", "<missing>"))
    if dataset.get("region") != "malayalam":
        return report
    import csv

    path = PROJECT_ROOT / "content" / "reference" / "malayalam-2027-month-starts.csv"
    if not path.exists():
        report.add("month_starts.reference_available", False, "reference CSV absent")
        return report
    rows = list(csv.DictReader(path.open(encoding="utf-8")))
    by_day: dict[str, dict] = {}
    for day in dataset["days"]:
        by_day[day["date"]] = day
    errors = []
    for row in rows:
        day = by_day.get(row["date_iso"])
        if day is None:
            errors.append(f"{row['date_iso']} not in dataset")
            continue
        if day["traditionalMonthIndex"] != int(row["month_index"]):
            errors.append(
                f"{row['date_iso']} month index {day['traditionalMonthIndex']} != {row['month_index']}"
            )
        if day["traditionalDay"] != 1:
            errors.append(f"{row['date_iso']} traditionalDay {day['traditionalDay']} != 1")
        if day["traditionalMonthNative"] != row["month_native"]:
            errors.append(
                f"{row['date_iso']} native month {day['traditionalMonthNative']} != {row['month_native']}"
            )
    report.add(
        "month_starts.match_reference",
        not errors,
        f"{len(rows)} 2027 month starts checked",
    )
    report.add(
        "month_starts.reference_available",
        True,
        "content/reference/malayalam-2027-month-starts.csv",
    )
    if errors:
        report.add("month_starts.errors", False, "; ".join(errors[:5]))
    return report


def validate_boundaries(dataset: dict) -> ValidationReport:
    """New-year transitions around Jan 2027 / Jan 2028 must be testable."""
    report = ValidationReport(dataset_id=dataset.get("datasetId", "<missing>"))
    dates = {day["date"] for day in dataset["days"]}
    by_date = {day["date"]: day for day in dataset["days"]}
    probes = [
        "2026-12-31",
        "2027-01-01",
        "2027-12-31",
        "2028-01-01",
        "2026-01-01",
        "2028-12-31",
    ]
    missing = [probe for probe in probes if probe not in dates]
    report.add(
        "boundaries.year_transitions_present",
        not missing,
        f"checked {len(probes)} boundary dates" if not missing else f"missing {missing}",
    )
    if "2027-01-01" in by_date and "2027-12-31" in by_date:
        day = by_date["2027-01-01"]
        # Vikram Samvat 2083 runs from 2026-11-10; on 2027-01-01 it must be 2083.
        if dataset.get("region") == "gujarati":
            report.add(
                "boundaries.gujarati_samvat_2027_01_01",
                day["traditionalYear"] == 2083,
                f"VS year on 2027-01-01 = {day['traditionalYear']} (expected 2083)",
            )
        else:
            report.add(
                "boundaries.malayalam_kollavarsham_2027_01_01",
                day["traditionalYear"] == 1202,
                f"KV year on 2027-01-01 = {day['traditionalYear']} (expected 1202)",
            )
    # Coverage must not silently extend beyond the contract.
    report.add(
        "boundaries.coverage_exact",
        dataset["coverage"]["start"] == "2026-01-01" and dataset["coverage"]["end"] == "2028-12-31",
        str(dataset["coverage"]),
    )

    # Era boundaries that must hold in 2026 and 2028 as well (the wider coverage exists
    # precisely so the app can display "today" and both year transitions correctly).
    era_expectations = {
        "malayalam": {
            "2026-01-01": 1201,
            "2026-08-17": 1202,  # Chingam 1 2026 (Prokerala + IMD 1948 SE)
            "2027-01-01": 1202,
            "2027-08-18": 1203,
            "2028-01-01": 1203,
            "2028-08-17": 1204,
        },
        "gujarati": {
            "2026-01-01": 2082,
            "2026-11-10": 2083,  # Vikram Samvat 2083 begins (IMD 1948 SE chronological eras)
            "2027-01-01": 2083,
            "2027-10-30": 2084,
            "2028-01-01": 2084,
        },
    }[dataset.get("region", "malayalam")]
    era_errors = []
    for date_iso, expected in era_expectations.items():
        day = by_date.get(date_iso)
        if day is None:
            era_errors.append(f"{date_iso} missing")
        elif day["traditionalYear"] != expected:
            era_errors.append(f"{date_iso}: {day['traditionalYear']} != {expected}")
    report.add(
        "boundaries.era_years",
        not era_errors,
        f"{len(era_expectations)} era rows checked" if not era_errors else "; ".join(era_errors),
    )
    return report


def validate_anchors(dataset: dict, anchors: dict[str, str]) -> ValidationReport:
    """Known anchor dates must be present with the expected festival name."""
    report = ValidationReport(dataset_id=dataset.get("datasetId", "<missing>"))
    by_date: dict[str, list[dict]] = {}
    for festival in dataset["festivals"]:
        by_date.setdefault(festival["date"], []).append(festival)
    errors = []
    for date_iso, name_fragment in anchors.items():
        found = by_date.get(date_iso, [])
        if not any(name_fragment.lower() in f["nameEnglish"].lower() for f in found):
            errors.append(f"{date_iso} '{name_fragment}' not found ({[f['nameEnglish'] for f in found]})")
    report.add(
        "anchors.expected_dates",
        not errors,
        f"{len(anchors)} anchors checked" if not errors else "; ".join(errors[:5]),
    )
    return report


def validate_sqlite(dataset: dict, sqlite_path: Path) -> ValidationReport:
    report = ValidationReport(dataset_id=dataset.get("datasetId", "<missing>"))
    if not sqlite_path.exists():
        report.add("sqlite.exists", False, str(sqlite_path))
        return report
    report.add("sqlite.exists", True, sqlite_path.name)
    connection = sqlite3.connect(sqlite_path)
    try:
        tables = {
            row[0]
            for row in connection.execute("SELECT name FROM sqlite_master WHERE type='table'")
        }
        expected = {"day", "festival", "source", "metadata"}
        report.add("sqlite.tables", expected <= tables, f"tables={sorted(tables)}")
        day_count = connection.execute("SELECT COUNT(*) FROM day").fetchone()[0]
        festival_count = connection.execute("SELECT COUNT(*) FROM festival").fetchone()[0]
        source_count = connection.execute("SELECT COUNT(*) FROM source").fetchone()[0]
        report.add(
            "sqlite.row_counts",
            day_count == len(dataset["days"])
            and festival_count == len(dataset["festivals"])
            and source_count == len(dataset["sources"]),
            f"day={day_count}/{len(dataset['days'])} festival={festival_count}/"
            f"{len(dataset['festivals'])} source={source_count}/{len(dataset['sources'])}",
        )
        mismatched = 0
        for row in connection.execute(
            "SELECT date, epoch_day, tithi_index, rahukalam_start, gulikakalam_start, "
            "yamagandam_start FROM day"
        ):
            day = next((d for d in dataset["days"] if d["date"] == row[0]), None)
            if (
                day is None
                or day["epochDay"] != row[1]
                or day["tithiIndex"] != row[2]
                or day["rahukalamStart"] != row[3]
                or day["gulikakalamStart"] != row[4]
                or day["yamagandamStart"] != row[5]
            ):
                mismatched += 1
        report.add("sqlite.day_consistency", mismatched == 0, f"{mismatched} mismatched rows")
        metadata = dict(connection.execute("SELECT key, value FROM metadata"))
        report.add(
            "sqlite.metadata",
            metadata.get("dataset_id") == dataset.get("datasetId")
            and metadata.get("day_count") == str(len(dataset["days"])),
            f"dataset_id={metadata.get('dataset_id')!r}",
        )
    finally:
        connection.close()
    return report


# --------------------------------------------------------------------------- #
# Top-level entry point
# --------------------------------------------------------------------------- #


def validate_gujarati_month_structure(dataset: dict) -> ValidationReport:
    """Amanta month sequence, Adhika (intercalary) month handling and samvat rollover."""
    report = ValidationReport(dataset_id=dataset.get("datasetId", "<missing>"))
    if dataset.get("region") != "gujarati":
        return report
    # Detect month boundaries by the month identity changing, not by traditionalDay==1:
    # when Shukla Pratipada is kshaya (touches no sunrise) the month's first printed
    # day is Sud 2, exactly as in a printed Gujarati panchang.
    starts = [dataset["days"][0]]
    for previous, current in zip(dataset["days"], dataset["days"][1:]):
        if (
            current["traditionalYear"],
            current["traditionalMonthIndex"],
            current["traditionalMonthEnglish"],
        ) != (
            previous["traditionalYear"],
            previous["traditionalMonthIndex"],
            previous["traditionalMonthEnglish"],
        ):
            starts.append(current)
    errors = []
    adhika_count = 0
    for index, day in enumerate(starts):
        english = day["traditionalMonthEnglish"]
        is_adhika = english.startswith("Adhika ")
        native = day["traditionalMonthNative"]
        if is_adhika:
            adhika_count += 1
            if not native.startswith("અધિક "):
                errors.append(f"{day['date']} native name lacks અધિક prefix")
            if index + 1 >= len(starts):
                errors.append(f"{day['date']} Adhika month has no following month")
                continue
            following = starts[index + 1]
            if following["traditionalMonthIndex"] != day["traditionalMonthIndex"]:
                errors.append(
                    f"{day['date']} Adhika month not followed by its nija month "
                    f"({following['date']} index {following['traditionalMonthIndex']})"
                )
            if following["traditionalMonthEnglish"].startswith("Adhika "):
                errors.append(f"{following['date']} two consecutive Adhika months")
        if index + 1 < len(starts):
            following = starts[index + 1]
            same_index = following["traditionalMonthIndex"] == day["traditionalMonthIndex"]
            if same_index and not is_adhika:
                errors.append(
                    f"{day['date']}/{following['date']} repeated month index "
                    f"{day['traditionalMonthIndex']} without an Adhika month"
                )
            expected = day["traditionalMonthIndex"] % 12 + 1
            if not same_index and following["traditionalMonthIndex"] != expected:
                errors.append(
                    f"{following['date']} month index {following['traditionalMonthIndex']} "
                    f"!= {expected}"
                )
    report.add(
        "gujarati.month_sequence",
        not errors,
        f"{len(starts)} month starts, {adhika_count} Adhika month(s)"
        if not errors
        else "; ".join(errors[:5]),
    )
    # Samvat must increase only on Kartak 1.
    samvat_errors = []
    for day, following in zip(starts, starts[1:]):
        if day["traditionalYear"] != following["traditionalYear"]:
            if following["traditionalMonthIndex"] != 1:
                samvat_errors.append(
                    f"samvat changes at {following['date']} month "
                    f"{following['traditionalMonthIndex']}, not Kartak"
                )
            if following["traditionalYear"] != day["traditionalYear"] + 1:
                samvat_errors.append(f"samvat jump at {following['date']}")
    report.add("gujarati.samvat_rollover", not samvat_errors, "; ".join(samvat_errors[:5]) or "ok")
    return report


def validate_day_segments(dataset: dict) -> ValidationReport:
    """Rahukalam/Gulikakalam/Yamagandam: mapping, formatting and 8-way geometry.

    Recomputes the expected instants from each day's own ``sunrise``/``sunset`` and
    ``weekdayIso`` using the mapping tables in :mod:`calendar_pipeline.segments`, then
    compares against the serialised strings - so this checks the shipped values, not the
    in-memory model.
    """
    report = ValidationReport(dataset_id=dataset.get("datasetId", "<missing>"))
    days = dataset.get("days", [])
    mapping_errors: list[str] = []
    format_errors: list[str] = []
    geometry_errors: list[str] = []
    named_by_index = {
        "rahukalam": RAHUKALAM_SEGMENT,
        "gulikakalam": GULIKAKALAM_SEGMENT,
        "yamagandam": YAMAGANDAM_SEGMENT,
    }
    import datetime as _datetime

    for day in days:
        weekday = day.get("weekdayIso")
        sunrise_raw, sunset_raw = day.get("sunrise"), day.get("sunset")
        if sunrise_raw is None or sunset_raw is None:
            format_errors.append(f"{day.get('date')}: missing sunrise/sunset")
            continue
        for key in DAY_SEGMENT_KEYS:
            value = day.get(key)
            if not isinstance(value, str) or not value:
                format_errors.append(f"{day.get('date')}:{key} missing")
            elif not value.endswith("+05:30"):
                format_errors.append(f"{day.get('date')}:{key} lacks +05:30")
        if format_errors and format_errors[-1].startswith(f"{day.get('date')}:rahukalamStart"):
            continue
        sunrise = _datetime.datetime.fromisoformat(sunrise_raw)
        sunset = _datetime.datetime.fromisoformat(sunset_raw)
        boundaries = segment_boundaries(sunrise, sunset)

        # Geometry: 8 equal segments covering exactly [sunrise, sunset].
        if len(boundaries) != SEGMENT_COUNT + 1:
            geometry_errors.append(f"{day.get('date')}: wrong boundary count")
        if boundaries[0] != sunrise or boundaries[-1] != sunset:
            geometry_errors.append(f"{day.get('date')}: boundaries do not match sunrise/sunset")
        daylight_us = (sunset - sunrise) // timedelta(microseconds=1)
        expected_us = daylight_us / SEGMENT_COUNT
        for index in range(SEGMENT_COUNT):
            segment_us = (boundaries[index + 1] - boundaries[index]) // timedelta(
                microseconds=1
            )
            if abs(segment_us - expected_us) > 1:
                geometry_errors.append(
                    f"{day.get('date')}: segment {index + 1} length {segment_us}us "
                    f"!= {expected_us:.0f}us"
                )

        # Mapping: the named period must be the mapped segment of this weekday.
        for name, table in named_by_index.items():
            segment_index = table[weekday]
            expected_start = boundaries[segment_index - 1].isoformat(timespec="seconds")
            expected_end = boundaries[segment_index].isoformat(timespec="seconds")
            actual_start = day.get(f"{name}Start")
            actual_end = day.get(f"{name}End")
            if actual_start != expected_start or actual_end != expected_end:
                mapping_errors.append(
                    f"{day.get('date')} {name}: {actual_start}..{actual_end} != "
                    f"segment {segment_index} {expected_start}..{expected_end}"
                )
        # The three periods must be distinct segments.
        indices = {table[weekday] for table in named_by_index.values()}
        if len(indices) != 3:
            mapping_errors.append(f"{day.get('date')}: named periods overlap")

    report.add(
        "days.day_segment_mapping",
        not mapping_errors,
        f"{len(days)} days checked"
        if not mapping_errors
        else "; ".join(mapping_errors[:5]),
    )
    report.add(
        "days.day_segment_format",
        not format_errors,
        "ok" if not format_errors else "; ".join(format_errors[:5]),
    )
    report.add(
        "days.day_segment_geometry",
        not geometry_errors,
        "8 equal segments from sunrise to sunset"
        if not geometry_errors
        else "; ".join(geometry_errors[:5]),
    )
    return report


def validate_payload(
    dataset: dict, sqlite_path: Path | None = None, anchors: dict[str, str] | None = None
) -> ValidationReport:
    report = ValidationReport(
        dataset_id=dataset.get("datasetId", "<missing>"),
        dataset_generated_at=dataset.get("generatedAt", ""),
    )
    report.extend(validate_dataset_shape(dataset))
    report.extend(validate_days(dataset))
    report.extend(validate_day_segments(dataset))
    report.extend(validate_native_scripts(dataset))
    report.extend(validate_festivals(dataset))
    report.extend(validate_month_starts(dataset))
    report.extend(validate_gujarati_month_structure(dataset))
    report.extend(validate_boundaries(dataset))
    if anchors:
        report.extend(validate_anchors(dataset, anchors))
    if sqlite_path is not None:
        report.extend(validate_sqlite(dataset, sqlite_path))
    return report


def validate_region_files(region_key: str) -> tuple[dict, ValidationReport]:
    from .anchors import anchors_for
    from .config import get_region

    region = get_region(region_key)
    paths = region.output_paths
    dataset = load_dataset(paths["json"])
    report = validate_payload(dataset, paths["sqlite"], anchors_for(region_key))
    return dataset, report


def write_reports(reports: list[ValidationReport], output_dir: Path) -> dict[str, Path]:
    output_dir.mkdir(parents=True, exist_ok=True)
    written: dict[str, Path] = {}
    # Dated by the data, not the clock, so that an unchanged rebuild is unchanged.
    stamps = [report.dataset_generated_at[:10] for report in reports]
    payload = {
        "generatedAt": max(stamps, default="") or date.today().isoformat(),
        "passed": all(report.passed for report in reports),
        "datasets": [report.as_dict() for report in reports],
    }
    json_path = output_dir / "validation-report.json"
    json_path.write_text(
        json.dumps(payload, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
        newline="\n",
    )
    written["json"] = json_path
    markdown = "\n\n".join(report.to_markdown() for report in reports)
    md_path = output_dir / "validation-report.md"
    md_path.write_text(markdown, encoding="utf-8", newline="\n")
    written["markdown"] = md_path
    return written
