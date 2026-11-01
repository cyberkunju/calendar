"""Malayalam / Kollavarsham calendar rules (month boundaries, year numbering, festivals)."""

from __future__ import annotations

import csv
from datetime import date

import pytest

from calendar_pipeline.config import (
    MALAYALAM_DAYLIGHT_CUTOFF_FRACTION,
    MALAYALAM,
    REFERENCE_DIR,
)
from calendar_pipeline.names import MALAYALAM_MONTHS


def _reference_month_starts() -> list[dict]:
    path = REFERENCE_DIR / "malayalam-2027-month-starts.csv"
    with path.open(encoding="utf-8", newline="") as handle:
        return list(csv.DictReader(handle))


def test_month_start_rule_constant_is_documented():
    assert MALAYALAM_DAYLIGHT_CUTOFF_FRACTION == 0.6
    assert MALAYALAM_DAYLIGHT_CUTOFF_FRACTION < 1.0


def test_sign_to_month_mapping_is_complete_and_bijective():
    signs = [month.sign_index for month in MALAYALAM_MONTHS]
    assert sorted(signs) == list(range(12))
    assert len({month.english for month in MALAYALAM_MONTHS}) == 12
    assert MALAYALAM_MONTHS[0].english == "Chingam"
    assert MALAYALAM_MONTHS[0].sign_index == 4  # Simha
    assert MALAYALAM_MONTHS[-1].english == "Karkidakam"


def test_all_2027_month_starts_match_reference(contexts):
    """The 12 published Kollavarsham 2027 month starts must be reproduced exactly."""
    ctx = contexts["malayalam"]
    rows = _reference_month_starts()
    assert len(rows) == 12
    for row in rows:
        expected = date.fromisoformat(row["date_iso"])
        month_index = int(row["month_index"])
        start = ctx.malayalam.month_start(month_index, expected.year)
        assert start.start_day == expected, (
            f"{row['month_english']}: computed {start.start_day}, reference {expected}"
        )
        assert start.native_name == row["month_native"]
        assert start.english_name == row["month_english"]
        if "kollavarsham_year" in row and row["kollavarsham_year"]:
            assert start.kollavarsham_year == int(row["kollavarsham_year"])


def test_ingress_instants_are_bracketed_by_rule_c(contexts):
    """Every 2027 month start is consistent with the rule-C cutoff decision."""
    ctx = contexts["malayalam"]
    for start in ctx.malayalam.month_starts:
        if start.start_day.year != 2027:
            continue
        ingress_day = start.ingress.instant.date()
        cutoff = ctx.panchanga.daylight_fraction_time(
            ingress_day, MALAYALAM_DAYLIGHT_CUTOFF_FRACTION
        )
        if ingress_day == start.start_day:
            assert start.ingress.instant < cutoff
        else:
            assert start.ingress.instant >= cutoff


def test_month_sequence_is_contiguous(contexts):
    ctx = contexts["malayalam"]
    starts = [s for s in ctx.malayalam.month_starts if 2026 <= s.start_day.year <= 2028]
    for previous, current in zip(starts, starts[1:]):
        assert current.start_day > previous.start_day
        assert (current.start_day - previous.start_day).days in range(29, 33), (
            f"{previous.start_day} -> {current.start_day}: ambiguous month length"
        )
        assert current.month_index == previous.month_index % 12 + 1


def test_kollavarsham_year_numbering(contexts):
    ctx = contexts["malayalam"]
    # Chingam 1 of Gregorian year Y starts Kollavarsham Y - 824.
    for year, expected in ((2026, 1202), (2027, 1203), (2028, 1204)):
        start = ctx.malayalam.new_year_start(expected)
        assert start.start_day.year == year
        assert start.month_index == 1
    # The year turns over exactly once per coverage window.
    years = sorted({s.kollavarsham_year for s in ctx.malayalam.month_starts})
    assert years == list(range(years[0], years[-1] + 1))


def test_month_days_are_numbered_from_one(datasets):
    days = datasets["malayalam"]["days"]
    # Every (Kollavarsham year, month) pair recorded in the window has a dense,
    # gap-free day sequence starting at 1; the first month may be partially covered
    # by the window.
    index: dict[tuple[int, int], list[int]] = {}
    for day in days:
        index.setdefault(
            (day["traditionalYear"], day["traditionalMonthIndex"]), []
        ).append(day["traditionalDay"])
    first_month = (days[0]["traditionalYear"], days[0]["traditionalMonthIndex"])
    for key, numbers in index.items():
        start = numbers[0]
        if key == first_month:
            assert start > 1
        else:
            assert start == 1, f"{key} does not start at day 1 (starts {start})"
        assert numbers == list(range(start, start + len(numbers))), (
            f"{key} day numbering not dense: {numbers[:5]}..."
        )


def test_malayalam_festival_anchors_2027(datasets):
    by_date = {day["date"]: day for day in datasets["malayalam"]["days"]}
    festivals = datasets["malayalam"]["festivals"]
    by_date_festivals: dict[str, list[dict]] = {}
    for festival in festivals:
        by_date_festivals.setdefault(festival["date"], []).append(festival)

    def has(date_iso: str, fragment: str) -> bool:
        return any(
            fragment.lower() in festival["nameEnglish"].lower()
            for festival in by_date_festivals.get(date_iso, [])
        )

    # Kollavarsham 1203 / Chingam 1 (conflict A-01 working value, review-needed)
    assert by_date["2027-08-18"]["traditionalDay"] == 1
    assert by_date["2027-08-18"]["traditionalMonthEnglish"] == "Chingam"
    assert by_date["2027-08-18"]["traditionalYear"] == 1203
    assert has("2027-08-18", "Chingam 1")

    # Makaram 1 = Makaravilakku; Medam 1 = Vishu.
    assert by_date["2027-01-15"]["traditionalMonthEnglish"] == "Makaram"
    assert by_date["2027-01-15"]["traditionalDay"] == 1
    assert has("2027-01-15", "Makaravilakku")
    assert by_date["2027-04-15"]["traditionalMonthEnglish"] == "Medam"
    assert has("2027-04-15", "Vishu")

    # Onam season: Thiruvonam 2027-09-12 with Shravana nakshatra at sunrise.
    assert has("2027-09-12", "Thiruvonam")
    assert by_date["2027-09-12"]["nakshatraEnglish"] == "Thiruvonam"
    assert has("2027-09-11", "First Onam")

    # Karkidaka Vavu is the Karkidakam amavasya.
    assert has("2027-08-02", "Karkidaka Vavu")
    assert by_date["2027-08-02"]["tithiEnglish"] == "Amavasya"
    assert by_date["2027-08-02"]["traditionalMonthEnglish"] == "Karkidakam"


def test_malayalam_disputed_rows_are_review_needed(datasets):
    festivals = {
        festival["id"]: festival for festival in datasets["malayalam"]["festivals"]
    }
    disputed = [
        "ml-chingam-1-malayalam-new-year-2027",  # conflict A-01
        "ml-vishu-2027",  # conflict A-02
        "ml-deepavali-kerala-2027",  # conflict A-04
    ]
    for festival_id in disputed:
        assert festivals[festival_id]["verificationStatus"] == "review-needed"


def test_guruvayur_mandala_cycle(datasets):
    """Mandala Pooja is the 41st day of the Sabarimala Mandalam (Vrischikam 1 + 40)."""
    by_date = {day["date"]: day for day in datasets["malayalam"]["days"]}
    vrischikam_1 = [
        day
        for day in datasets["malayalam"]["days"]
        if day["date"].startswith("2027-11") and day["traditionalMonthEnglish"] == "Vrischikam"
        and day["traditionalDay"] == 1
    ]
    assert len(vrischikam_1) == 1
    assert vrischikam_1[0]["date"] == "2027-11-17"
    mandala = [
        festival
        for festival in datasets["malayalam"]["festivals"]
        if festival["nameEnglish"] == "Mandala Pooja" and festival["date"].startswith("2027-")
    ]
    assert len(mandala) == 1
    assert mandala[0]["date"] == "2027-12-27"
    _ = by_date
