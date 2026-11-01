"""Gujarati / Vikram Samvat (amanta, Kartakadi) calendar rules."""

from __future__ import annotations

from datetime import date, timedelta

import pytest

from calendar_pipeline.names import (
    GUJARATI_MONTHS,
    GUJARATI_MONTH_INDEX_BY_CLASSICAL,
    GUJARATI_TITHIS_SUD,
    GUJARATI_TITHIS_VAD,
)


def test_month_table_is_complete():
    assert len(GUJARATI_MONTHS) == 12
    assert GUJARATI_MONTHS[0].english == "Kartak"
    assert GUJARATI_MONTHS[0].classical == "Kartika"
    assert GUJARATI_MONTHS[-1].english == "Aso"
    assert len({month.classical for month in GUJARATI_MONTHS}) == 12
    assert set(GUJARATI_MONTH_INDEX_BY_CLASSICAL.values()) == set(range(1, 13))


def test_tithi_name_tables():
    assert len(GUJARATI_TITHIS_SUD) == 15
    assert len(GUJARATI_TITHIS_VAD) == 15
    assert GUJARATI_TITHIS_SUD[0][1] == "Padvo"
    assert GUJARATI_TITHIS_VAD[-1][1] == "Amas"


def test_amanta_month_starts_match_prokerala_references(contexts):
    """Prokerala Gujarati month starts reproduced by the amanta naming rule."""
    ctx = contexts["gujarati"]
    expected = {
        (2027, 3): date(2027, 1, 8),  # Posh 1  (Kartak=1, Magshar=2, Posh=3)
        (2027, 5): date(2027, 3, 9),  # Phaguna 1
        (2027, 1): date(2027, 10, 30),  # Kartak 1
    }
    for (year, month_index), expected_day in expected.items():
        matches = [
            start
            for start in ctx.gujarati.month_starts
            if start.month_index == month_index
            and start.start_day.year == year
            and not start.is_adhika
        ]
        assert any(start.start_day == expected_day for start in matches), (
            f"month {month_index}/{year} starts {[s.start_day for s in matches]}, "
            f"expected {expected_day}"
        )


def test_month_start_day_is_pratipada_or_kshaya(contexts):
    """An amanta month begins on the first sunrise after the new moon.

    Its printed tithi is Shukla Pratipada (1), or Sud 2 when Pratipada is *kshaya*
    (shorter than 24 h and touching no sunrise), in which case the previous day must
    be Amavasya - exactly the printed-panchang behaviour.
    """
    ctx = contexts["gujarati"]
    checked = 0
    for start in ctx.gujarati.month_starts:
        if not (2026 <= start.start_day.year <= 2028):
            continue
        checked += 1
        tithi = ctx.panchanga.tithi_at_sunrise(start.start_day)
        assert tithi in {1, 2}, f"{start.start_day}: first tithi {tithi}"
        if tithi == 2:
            previous = ctx.panchanga.tithi_at_sunrise(start.start_day - timedelta(days=1))
            assert previous == 30, (
                f"{start.start_day}: kshaya Pratipada must follow Amavasya, got {previous}"
            )
    assert checked >= 36


def test_month_sequence_and_lengths(contexts):
    ctx = contexts["gujarati"]
    starts = [s for s in ctx.gujarati.month_starts if 2026 <= s.start_day.year <= 2028]
    adhika_count = sum(1 for start in starts if start.is_adhika)
    # Intercalary (Adhika) months duplicate the following month's name and must be
    # marked as such, never silently renamed.
    assert adhika_count in {0, 1, 2}, f"unexpected number of Adhika months: {adhika_count}"
    for previous, current in zip(starts, starts[1:]):
        length = (current.start_day - previous.start_day).days
        assert 28 <= length <= 32, f"{previous.start_day}->{current.start_day}: {length} days"
        if current.month_index == previous.month_index:
            # Only legal for an Adhika pair: the intercalary month comes first.
            assert previous.is_adhika and not current.is_adhika
        else:
            assert current.month_index == previous.month_index % 12 + 1


def test_adhika_month_has_no_sankranti(contexts):
    """An Adhika month is exactly one during which the Sun does not change sign."""
    ctx = contexts["gujarati"]
    ingresses = [ingress.instant for ingress in ctx.ingresses.ingresses]
    for start, following in zip(ctx.lunar.months, ctx.lunar.months[1:]):
        if not (2026 <= start.start_day.year <= 2028):
            continue
        has_ingress = any(start.new_moon <= moment < following.new_moon for moment in ingresses)
        assert start.is_adhika is (not has_ingress), (
            f"{start.start_day} ({start.classical_name}): adhika={start.is_adhika} "
            f"but ingress present in the new-moon interval = {has_ingress}"
        )


def test_2026_adhika_jyeshtha_dates(contexts):
    """Published panchang: Adhika Jyeshtha 2026 runs 2026-05-17..2026-06-15."""
    ctx = contexts["gujarati"]
    adhika = [
        start
        for start in ctx.gujarati.month_starts
        if start.is_adhika and start.start_day.year == 2026
    ]
    assert len(adhika) == 1, f"expected one Adhika month in 2026, got {adhika}"
    assert adhika[0].start_day == date(2026, 5, 17)
    assert adhika[0].english_name == "Adhika Jeth"
    following = [
        start
        for start in ctx.gujarati.month_starts
        if start.start_day == date(2026, 6, 16)
    ]
    assert following and following[0].english_name == "Jeth"
    assert not following[0].is_adhika


def test_vikram_samvat_year_rule(datasets):
    by_date = {day["date"]: day for day in datasets["gujarati"]["days"]}
    # Kartak 1 2027-10-30 begins Vikram Samvat 2084; the day before is VS 2083.
    assert by_date["2027-10-30"]["traditionalYear"] == 2084
    assert by_date["2027-10-29"]["traditionalYear"] == 2083
    assert by_date["2027-01-01"]["traditionalYear"] == 2083
    # Vikram Samvat 2083 begins 2026-11-10 (official Rashtriya Panchang era row).
    assert by_date["2026-11-10"]["traditionalYear"] == 2083
    assert by_date["2026-11-09"]["traditionalYear"] == 2082
    # And VS 2085 begins in October 2028.
    assert by_date["2028-01-01"]["traditionalYear"] == 2084
    assert by_date["2028-12-31"]["traditionalYear"] == 2085


def test_samvat_turns_only_at_kartak(datasets):
    days = datasets["gujarati"]["days"]
    changes = []
    for previous, current in zip(days, days[1:]):
        if current["traditionalYear"] != previous["traditionalYear"]:
            changes.append((previous, current))
    # Nov 2026, Oct 2027 and Oct 2028 transitions inside the coverage window.
    assert len(changes) == 3, f"expected three samvat transitions, got {len(changes)}"
    for previous, change in changes:
        assert change["traditionalMonthIndex"] == 1  # Kartak
        assert change["traditionalMonthEnglish"] == "Kartak"
        assert previous["traditionalMonthIndex"] == 12  # Aso
        assert previous["traditionalMonthEnglish"] == "Aso"


def test_paksha_and_tithi_are_consistent(datasets):
    for day in datasets["gujarati"]["days"]:
        tithi = day["tithiIndex"]
        if tithi <= 15:
            assert day["pakshaEnglish"] == "Shukla"
            assert day["pakshaNative"] == "સુદ"
            assert day["tithiNative"] in {native for native, _ in GUJARATI_TITHIS_SUD}
        else:
            assert day["pakshaEnglish"] == "Krishna"
            assert day["pakshaNative"] == "વદ"
            assert day["tithiNative"] in {native for native, _ in GUJARATI_TITHIS_VAD}
        if tithi == 1:
            assert day["traditionalDay"] == 1
            assert day["tithiEnglish"] == "Padvo"


def test_gujarati_festival_anchors_2027(datasets):
    by_date = {day["date"]: day for day in datasets["gujarati"]["days"]}
    by_date_festivals: dict[str, list[dict]] = {}
    for festival in datasets["gujarati"]["festivals"]:
        by_date_festivals.setdefault(festival["date"], []).append(festival)

    def has(date_iso: str, fragment: str) -> bool:
        return any(
            fragment.lower() in festival["nameEnglish"].lower()
            for festival in by_date_festivals.get(date_iso, [])
        )

    # Uttarayan is the day after the (after-sunset) Makara ingress: 15 Jan, not 14 Jan.
    assert has("2027-01-15", "Uttarayan")
    assert not has("2027-01-14", "Uttarayan")
    assert has("2027-01-16", "Vasi Uttarayan")
    # Bestu Varas starts Vikram Samvat 2084 on 2027-10-30 (Kartak Sud 1).
    assert has("2027-10-30", "Bestu Varas")
    assert by_date["2027-10-30"]["traditionalMonthEnglish"] == "Kartak"
    assert by_date["2027-10-30"]["traditionalDay"] == 1
    assert by_date["2027-10-30"]["traditionalYear"] == 2084
    # Diwali is the amavasya the day before the Gujarati new year.
    assert has("2027-10-29", "Diwali")
    assert by_date["2027-10-29"]["tithiEnglish"] == "Amas"
    # Navratri and Dussehra.
    assert has("2027-09-30", "Navratri")
    assert has("2027-10-09", "Dussehra")
    # Janmashtami / Ganesh Chaturthi.
    assert has("2027-08-25", "Janmashtami")
    assert has("2027-09-04", "Ganesh Chaturthi")


def test_diwali_sequence_is_ordered(datasets):
    """Vagh Baras < Dhanteras < Kali Chaudas < Diwali < Bestu Varas < Bhai Beej."""
    order = [
        "Vagh Baras",
        "Dhanteras",
        "Kali Chaudas",
        "Diwali (Lakshmi Puja)",
        "Bestu Varas (Gujarati New Year)",
        "Bhai Beej",
    ]
    found: dict[str, str] = {}
    for festival in datasets["gujarati"]["festivals"]:
        if not festival["date"].startswith("2027-"):
            continue
        for name in order:
            if festival["nameEnglish"].startswith(name):
                found[name] = festival["date"]
    dates = [found.get(name) for name in order]
    assert all(dates), f"missing Diwali sequence entries: {found}"
    assert dates == sorted(dates)
    assert dates == [
        "2027-10-26",
        "2027-10-27",
        "2027-10-28",
        "2027-10-29",
        "2027-10-30",
        "2027-10-31",
    ]


def test_gujarati_disputed_rows_are_review_needed(datasets):
    festivals = {festival["id"]: festival for festival in datasets["gujarati"]["festivals"]}
    assert festivals["gu-dussehra-vijayadashami-2027"]["verificationStatus"] == "review-needed"
