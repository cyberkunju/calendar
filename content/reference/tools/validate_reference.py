"""Validate the stage-0 reference files.

Checks:
- festival CSVs: exact header, 9 fields per row, ISO dates, boolean values,
  verification_status enum, known rule_id, source URLs registered in sources.json
- sources.json: valid JSON, unique ids, exact SourceRecord keys, URLs unique
- malayalam-2027-month-starts.csv: header, ISO dates, month sequencing, intro ai
- cross-file: every URL referenced by a CSV exists in sources.json

Exit code 0 = all good. Run:  .venv\\Scripts\\python.exe content/reference/tools/validate_reference.py
"""
import csv
import json
import os
import re
import sys
from datetime import date

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", "..", ".."))
REF = os.path.join(ROOT, "content", "reference")
SOURCES = os.path.join(REF, "sources.json")

FESTIVAL_HEADER = [
    "date_iso", "name_native", "name_english", "category", "is_public_holiday",
    "rule_id", "source_url", "verification_status", "notes",
]
MONTH_HEADER = [
    "date_iso", "kollavarsham_year", "month_index", "month_native", "month_english",
    "ingress_iso", "ingress_time_ist", "boundary_rule", "verification_status",
    "source_url", "notes",
]
CATEGORIES = {"religious", "national", "harvest", "cultural", "observance"}
STATUSES = {"reference-verified", "calculated", "review-needed"}
RULE_IDS = {
    "ML-SANKRANTI-MONTH-START", "ML-SANKRANTI-RULE-C", "ML-SANKRANTI-SUNSET",
    "ML-ONAM-THIRUVONAM", "ML-MAKARAM-1", "ML-KARKIDAKA-VAVU", "ML-AMAVASYA-SUNRISE",
    "ML-EKADASI-SUNRISE", "ML-NAKSHATRA-SUNRISE", "ML-MANDALA-POOJA", "ML-VISHU",
    "GUJ-UTTARAYAN", "GUJ-HOLI", "GUJ-NAVRATRI", "GUJ-DUSSEHRA", "GUJ-DIWALI",
    "GUJ-BESTU-VARAS", "GUJ-JANMASHTAMI", "LUNAR-TITHI-SUNRISE", "LUNAR-FESTIVAL-TITHI",
    "FIXED-NATIONAL", "FIXED-DATE", "EASTER-COMPUTATIO", "MOON-SIGHTING",
}

errors = []


def err(msg):
    errors.append(msg)


def check_iso(value, where):
    if not re.fullmatch(r"\d{4}-\d{2}-\d{2}", value or ""):
        err(f"{where}: bad ISO date {value!r}")
        return
    try:
        date.fromisoformat(value)
    except ValueError:
        err(f"{where}: invalid calendar date {value!r}")


def load_sources():
    with open(SOURCES, encoding="utf-8") as fh:
        data = json.load(fh)
    if not isinstance(data, list):
        err("sources.json: top level must be a list")
        return []
    ids, urls = set(), set()
    for i, rec in enumerate(data):
        where = f"sources.json[{i}]"
        if not isinstance(rec, dict):
            err(f"{where}: not an object")
            continue
        keys = set(rec)
        expected = {"id", "title", "publisher", "url", "accessedOn", "notes"}
        if keys != expected:
            err(f"{where}: keys {sorted(keys)} != {sorted(expected)}")
        if rec.get("id") in ids:
            err(f"{where}: duplicate id {rec.get('id')!r}")
        ids.add(rec.get("id"))
        u = rec.get("url", "")
        if not u.startswith("http"):
            err(f"{where}: url not http(s): {u!r}")
        base = u.rstrip("/")
        if base in {x.rstrip("/") for x in urls}:
            err(f"{where}: duplicate url {u!r}")
        urls.add(u)
        if not re.fullmatch(r"\d{4}-\d{2}-\d{2}", rec.get("accessedOn", "")):
            err(f"{where}: bad accessedOn")
    return data


def check_festival_csv(name, known_urls):
    path = os.path.join(REF, name)
    with open(path, encoding="utf-8", newline="") as fh:
        rows = list(csv.reader(fh))
    if not rows:
        err(f"{name}: empty")
        return 0
    if rows[0] != FESTIVAL_HEADER:
        err(f"{name}: header mismatch\n  got {rows[0]}\n  exp {FESTIVAL_HEADER}")
        return 0
    prev = ""
    for n, row in enumerate(rows[1:], start=2):
        where = f"{name}:{n}"
        if len(row) != len(FESTIVAL_HEADER):
            err(f"{where}: {len(row)} fields, expected {len(FESTIVAL_HEADER)}")
            continue
        date_iso, native, english, cat, holiday, rule, urls, status, notes = row
        check_iso(date_iso, where)
        if date_iso and not date_iso.startswith("2027-"):
            err(f"{where}: date outside 2027: {date_iso}")
        if date_iso < prev:
            err(f"{where}: rows not sorted by date ({date_iso} after {prev})")
        prev = date_iso
        for label, val in (("name_native", native), ("name_english", english), ("notes", notes)):
            if not val.strip():
                err(f"{where}: empty {label}")
        if cat not in CATEGORIES:
            err(f"{where}: bad category {cat!r}")
        if holiday not in {"true", "false"}:
            err(f"{where}: bad boolean {holiday!r}")
        if rule not in RULE_IDS:
            err(f"{where}: unknown rule_id {rule!r}")
        if status not in STATUSES:
            err(f"{where}: bad verification_status {status!r}")
        if status == "review-needed" and "CONFLICT" not in notes.upper():
            err(f"{where}: review-needed row must state the CONFLICT in notes")
        if status == "reference-verified" and "http" not in urls:
            err(f"{where}: reference-verified row needs source URL")
        for u in [x.strip() for x in urls.split(";") if x.strip()]:
            if u not in known_urls:
                err(f"{where}: source URL not in sources.json: {u}")
    return len(rows) - 1


def check_month_csv(known_urls):
    path = os.path.join(REF, "malayalam-2027-month-starts.csv")
    with open(path, encoding="utf-8", newline="") as fh:
        rows = list(csv.reader(fh))
    if rows[0] != MONTH_HEADER:
        err(f"month-starts: header mismatch\n  got {rows[0]}\n  exp {MONTH_HEADER}")
        return 0
    expected = [(1202, i) for i in range(6, 13)] + [(1203, i) for i in range(1, 6)]
    got = []
    for n, row in enumerate(rows[1:], start=2):
        where = f"month-starts:{n}"
        if len(row) != len(MONTH_HEADER):
            err(f"{where}: {len(row)} fields")
            continue
        check_iso(row[0], where)
        check_iso(row[5], where)
        if row[8] not in STATUSES:
            err(f"{where}: bad status {row[8]!r}")
        if row[7] not in RULE_IDS:
            err(f"{where}: unknown rule {row[7]!r}")
        got.append((int(row[1]), int(row[2])))
        for u in [x.strip() for x in row[9].split(";") if x.strip()]:
            if u not in known_urls:
                err(f"{where}: source URL not in sources.json: {u}")
    if got != expected:
        err(f"month-starts: sequence mismatch\n  got {got}\n  exp {expected}")
    # year must tick exactly at Chingam 1
    chingam = [r for r in rows[1:] if r[3] == "ചിങ്ങം"]
    if len(chingam) != 1 or chingam[0][1] != "1203":
        err("month-starts: expected exactly one Chingam row starting Kollavarsham 1203")
    return len(rows) - 1


def main():
    sources = load_sources()
    known_urls = {rec["url"] for rec in sources if rec.get("url")}
    n_ml = check_festival_csv("malayalam-2027-festivals.csv", known_urls)
    n_gu = check_festival_csv("gujarati-2027-festivals.csv", known_urls)
    n_ms = check_month_csv(known_urls)
    if errors:
        print(f"FAIL: {len(errors)} problem(s)")
        for e in errors:
            print(" -", e)
        return 1
    print(f"OK: sources.json {len(sources)} records; malayalam {n_ml} rows; "
          f"gujarati {n_gu} rows; month-starts {n_ms} rows")
    return 0


if __name__ == "__main__":
    sys.exit(main())
