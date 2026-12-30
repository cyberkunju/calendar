"""Contract validator for generated India Calendar seed JSON.

Usage:
  python tools/validate_seed.py content/datasets/malayalam/calendar-2027.json [...]
  python tools/validate_seed.py --full content/datasets/malayalam/calendar-2027.json

This is deliberately independent of the builder: it only trusts the contract in
docs/architecture/technical-contract.md and the generated files.
"""
from __future__ import annotations

import argparse
import datetime as dt
import hashlib
import json
import re
import sys
from pathlib import Path

REQUIRED_TOP = [
    "schemaVersion", "datasetId", "region", "locale", "timezone",
    "referenceLocation", "calendarNameNative", "calendarNameEnglish",
    "coverage", "generatedAt", "generatorVersion", "verification",
    "days", "festivals", "sources",
]
REQUIRED_DAY = [
    "epochDay", "date", "gregorianYear", "gregorianMonth", "gregorianDay",
    "weekdayIso", "traditionalYear", "traditionalYearLabelNative",
    "traditionalMonthIndex", "traditionalMonthNative", "traditionalMonthEnglish",
    "traditionalDay", "traditionalDateNative", "traditionalDateEnglish",
    "isHoliday", "isFestival", "festivalCount", "dataStatus",
]
REQUIRED_FESTIVAL = [
    "id", "epochDay", "date", "nameNative", "nameEnglish", "category",
    "isPublicHoliday", "sourceId", "verificationStatus",
]
REQUIRED_SOURCE = ["id", "title", "publisher", "url", "accessedOn"]
CATEGORIES = {"religious", "national", "harvest", "cultural", "observance"}
STATUSES = {"verified", "calculated", "review-needed"}
FESTIVAL_STATUSES = {"reference-verified", "calculated", "review-needed"}
EXPECTED_COVERAGE = ("2026-01-01", "2028-12-31")
FULL_COVERAGE = True
ML_RE = re.compile(r"[\u0D00-\u0D7F]")
GU_RE = re.compile(r"[\u0A80-\u0AFF]")


class Failure(Exception):
    pass


def fail(msg: str) -> None:
    raise Failure(msg)


def require(condition: bool, msg: str) -> None:
    if not condition:
        fail(msg)


def report_path(path: Path) -> str:
    """Forward slashes, relative to the working directory when possible."""
    try:
        return path.resolve().relative_to(Path.cwd().resolve()).as_posix()
    except ValueError:
        return path.as_posix()


def write_report(out: Path, reports: list[dict]) -> bool:
    """Merge ``reports`` into ``out`` by region; write only if something changed."""
    try:
        previous = json.loads(out.read_text(encoding="utf-8"))["reports"]
    except (OSError, ValueError, KeyError):
        previous = []
    merged = {entry["region"]: entry for entry in previous}
    merged.update({entry["region"]: entry for entry in reports})
    order = ["malayalam", "gujarati"]
    result = [merged[region] for region in order if region in merged]
    if result == previous:
        return False
    out.write_text(json.dumps({"reports": result}, indent=2) + "\n", encoding="utf-8", newline="\n")
    return True


def validate_file(path: Path, full_coverage: bool) -> dict:
    text = path.read_text(encoding="utf-8")
    try:
        seed = json.loads(text)
    except json.JSONDecodeError as exc:
        fail(f"{path}: invalid JSON: {exc}")

    for key in REQUIRED_TOP:
        require(key in seed, f"{path}: missing top-level key {key!r}")
    require(seed["schemaVersion"] == 1, f"{path}: schemaVersion must be 1")
    require(seed["timezone"] == "Asia/Kolkata", f"{path}: timezone must be Asia/Kolkata")
    region = seed["region"]
    require(region in {"malayalam", "gujarati"}, f"{path}: unknown region {region!r}")
    native_re = ML_RE if region == "malayalam" else GU_RE
    for key in ("calendarNameNative",):
        require(native_re.search(seed[key]) is not None, f"{path}: {key} lacks native script")

    start = dt.date.fromisoformat(seed["coverage"]["start"])
    end = dt.date.fromisoformat(seed["coverage"]["end"])
    if full_coverage:
        require(
            (start.isoformat(), end.isoformat()) == EXPECTED_COVERAGE,
            f"{path}: full coverage is {start}..{end}, expected {EXPECTED_COVERAGE}",
        )

    days = seed["days"]
    require(isinstance(days, list) and days, f"{path}: days must be a non-empty list")
    expected_count = (end - start).days + 1
    require(len(days) == expected_count, f"{path}: {len(days)} days, expected {expected_count}")

    seen_epochs: set[int] = set()
    day_by_epoch: dict[int, dict] = {}
    prev: int | None = None
    for i, day in enumerate(days):
        for key in REQUIRED_DAY:
            require(key in day, f"{path}: day[{i}] missing {key!r}")
        epoch = day["epochDay"]
        expected_date = start + dt.timedelta(days=i)
        require(
            day["date"] == expected_date.isoformat(),
            f"{path}: day[{i}] date {day['date']} != expected {expected_date}",
        )
        require(
            epoch == expected_date.toordinal() - dt.date(1970, 1, 1).toordinal(),
            f"{path}: day[{i}] epochDay {epoch} does not match date",
        )
        require(epoch not in seen_epochs, f"{path}: duplicate epochDay {epoch}")
        seen_epochs.add(epoch)
        require(prev is None or epoch == prev + 1, f"{path}: day sequence gap at {day['date']}")
        prev = epoch
        require(
            (day["gregorianYear"], day["gregorianMonth"], day["gregorianDay"])
            == (expected_date.year, expected_date.month, expected_date.day),
            f"{path}: day[{i}] Gregorian components mismatch",
        )
        require(day["weekdayIso"] == expected_date.isoweekday(), f"{path}: day[{i}] weekday mismatch")
        require(1 <= day["traditionalMonthIndex"] <= 13, f"{path}: day[{i}] month index")
        require(1 <= day["traditionalDay"] <= 32, f"{path}: day[{i}] traditional day")
        require(day["dataStatus"] in STATUSES, f"{path}: day[{i}] bad dataStatus {day['dataStatus']!r}")
        require(native_re.search(day["traditionalMonthNative"]) is not None,
                f"{path}: day[{i}] month lacks native script")
        require(native_re.search(day["traditionalYearLabelNative"]) is not None,
                f"{path}: day[{i}] year label lacks native script")
        require(isinstance(day["festivalCount"], int) and day["festivalCount"] >= 0,
                f"{path}: day[{i}] festivalCount")
        day_by_epoch[epoch] = day

    sources = seed["sources"]
    require(isinstance(sources, list), f"{path}: sources must be a list")
    source_ids = set()
    for i, source in enumerate(sources):
        for key in REQUIRED_SOURCE:
            require(key in source, f"{path}: source[{i}] missing {key!r}")
        require(source["id"] not in source_ids, f"{path}: duplicate source id {source['id']}")
        source_ids.add(source["id"])

    festivals = seed["festivals"]
    require(isinstance(festivals, list), f"{path}: festivals must be a list")
    festival_ids = set()
    festivals_by_day: dict[int, list] = {}
    for i, festival in enumerate(festivals):
        for key in REQUIRED_FESTIVAL:
            require(key in festival, f"{path}: festival[{i}] missing {key!r}")
        require(festival["id"] not in festival_ids, f"{path}: duplicate festival id {festival['id']}")
        festival_ids.add(festival["id"])
        epoch = festival["epochDay"]
        require(epoch in day_by_epoch, f"{path}: festival {festival['id']} outside coverage")
        require(festival["date"] == day_by_epoch[epoch]["date"],
                f"{path}: festival {festival['id']} date != day date")
        require(festival["category"] in CATEGORIES,
                f"{path}: festival {festival['id']} bad category {festival['category']!r}")
        require(festival["verificationStatus"] in FESTIVAL_STATUSES,
                f"{path}: festival {festival['id']} bad verificationStatus")
        require(festival["sourceId"] in source_ids,
                f"{path}: festival {festival['id']} refers to missing source {festival['sourceId']}")
        require(native_re.search(festival["nameNative"]) is not None,
                f"{path}: festival {festival['id']} lacks native name")
        if festival.get("descriptionEnglish"):
            require(native_re.search(festival.get("descriptionNative") or "") is not None,
                    f"{path}: festival {festival['id']} lacks a native description")
        alt = festival.get("altDate")
        if alt is not None:
            try:
                dt.date.fromisoformat(alt)
            except (TypeError, ValueError):
                fail(f"{path}: festival {festival['id']} bad altDate {alt!r}")
            require(alt != festival["date"], f"{path}: festival {festival['id']} altDate equals date")
            require(festival["verificationStatus"] == "review-needed",
                    f"{path}: festival {festival['id']} has altDate but is not review-needed")
        festivals_by_day.setdefault(epoch, []).append(festival)

    # Cross-check derived flags.
    for epoch, day in day_by_epoch.items():
        row_festivals = festivals_by_day.get(epoch, [])
        require(day["festivalCount"] == len(row_festivals),
                f"{path}: {day['date']} festivalCount {day['festivalCount']} != {len(row_festivals)}")
        require(day["isFestival"] == bool(row_festivals),
                f"{path}: {day['date']} isFestival mismatch")
        holiday = any(f["isPublicHoliday"] for f in row_festivals)
        require(day["isHoliday"] == holiday, f"{path}: {day['date']} isHoliday mismatch")
        if row_festivals:
            primary = row_festivals[0]
            require(day.get("primaryFestivalNative") is not None,
                    f"{path}: {day['date']} missing primaryFestivalNative")
            require(day.get("primaryFestivalEnglish") is not None,
                    f"{path}: {day['date']} missing primaryFestivalEnglish")

    # Dataset-level honesty checks.
    if seed["verification"] not in {"verified", "reference-verified", "calculated-and-cross-checked"}:
        fail(f"{path}: unexpected dataset verification {seed['verification']!r}")

    digest = hashlib.sha256(text.encode("utf-8")).hexdigest()
    return {
        "path": report_path(path),
        "region": region,
        "days": len(days),
        "festivals": len(festivals),
        "sources": len(sources),
        "coverage": f"{start}..{end}",
        "sha256": digest,
        "verification": seed["verification"],
        "review_needed_festivals": sum(
            1 for f in festivals if f["verificationStatus"] == "review-needed"
        ),
    }


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("files", nargs="+", type=Path)
    parser.add_argument("--full", action="store_true", help="Require full 2026-2028 coverage")
    args = parser.parse_args()
    failed = False
    reports = []
    for path in args.files:
        if not path.exists():
            print(f"FAIL {path}: file not found", file=sys.stderr)
            failed = True
            continue
        try:
            report = validate_file(path, args.full)
            reports.append(report)
            print(
                f"OK {path}: {report['days']} days, {report['festivals']} festivals, "
                f"{report['sources']} sources, {report['coverage']}, "
                f"sha256={report['sha256'][:16]}…, "
                f"review-needed={report['review_needed_festivals']}"
            )
        except Failure as exc:
            print(f"FAIL {exc}", file=sys.stderr)
            failed = True
    if reports:
        out = Path("content/datasets/validation-report.json")
        changed = write_report(out, reports)
        print(f"report {'->' if changed else 'unchanged:'} {out.as_posix()}")
    return 1 if failed else 0


if __name__ == "__main__":
    raise SystemExit(main())
