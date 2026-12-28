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
    """An amanta month begins on the day Shukla Pratipada is current.

    Normally that is the first sunrise after the new moon (sunrise tithi 1).  When
    Pratipada is *kshaya* (it begins after that sunrise and ends before the next
    one, touching no sunrise) the month begins on the new-moon day itself: the
    sunrise tithi there is Amavasya (30) but the regional date is day 1 (Sud 1),
    exactly as Drik Panchang and Prokerala's Gujarati grid print it.
    """
    ctx = contexts["gujarati"]
    checked = 0
    kshaya = []
    for start in ctx.gujarati.month_starts:
        if not (2026 <= start.start_day.year <= 2028):
            continue
        checked += 1
        tithi = ctx.panchanga.tithi_at_sunrise(start.start_day)
        assert tithi in {1, 30}, f"{start.start_day}: first tithi {tithi}"
        if tithi == 30:
            kshaya.append(start.start_day)
            # The month must start on the new-moon day, not the day after.
            assert start.start_day == start.lunar_month.new_moon.date(), (
                f"{start.start_day}: kshaya start must be the new-moon day"
            )
            assert ctx.panchanga.tithi_at_sunrise(start.start_day + timedelta(days=1)) == 2
            day = ctx.gujarati.day(start.start_day)
            assert day.traditional_day == 1
            assert day.traditional_paksha_index == 1
            assert day.traditional_tithi_in_paksha == 1
            assert day.tithi_index == 30  # sunrise tithi stays Amavasya
    assert checked >= 36
    assert kshaya == [
        date(2026, 3, 19),
        date(2026, 6, 15),
        date(2027, 7, 4),
        date(2027, 9, 30),
        date(2028, 7, 22),
        date(2028, 10, 18),
        date(2028, 12, 16),
    ], f"unexpected kshaya-Pratipada starts: {kshaya}"


def test_every_month_starts_at_day_one_and_never_skips(contexts):
    """No month may skip day 1 (the pre-fix bug produced 30 then 2).

    Day numbers start at 1, never jump by more than one (a *vriddhi* tithi may
    repeat a number) and end at 29 or 30.
    """
    ctx = contexts["gujarati"]
    for start in ctx.gujarati.month_starts:
        if not (2026 <= start.start_day.year <= 2028):
            continue
        days = ctx.gujarati.days_in_month(start)
        if days[-1] > date(2028, 12, 31):
            continue  # last month runs past the coverage window
        day_numbers = [ctx.gujarati.day(d).traditional_day for d in days]
        assert day_numbers[0] == 1, f"{start.start_day} {start.english_name}: starts {day_numbers[0]}"
        assert day_numbers[-1] in {29, 30}, f"{start.start_day}: ends {day_numbers[-1]}"
        for previous, current in zip(day_numbers, day_numbers[1:]):
            assert current - previous in {0, 1, 2}, (
                f"{start.start_day} {start.english_name}: jump {previous}->{current}"
            )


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
    """Adhika Jyeshtha 2026 runs 2026-05-17..2026-06-14; Nija Jeth starts 06-15.

    The new moon of 2026-06-15 08:24 IST has a kshaya Shukla Pratipada, so Jeth
    begins on the new-moon day itself (the old rule started it on 06-16).
    """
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
        if start.start_day == date(2026, 6, 15)
    ]
    assert following and following[0].english_name == "Jeth"
    assert not following[0].is_adhika
    assert ctx.gujarati.days_in_month(adhika[0])[-1] == date(2026, 6, 14)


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

    # Gujarat's 2027 holiday list puts Uttarayan on 14 Jan (the after-sunset
    # ingress rule alone would give 15 Jan, which is kept as altDate).
    assert has("2027-01-14", "Uttarayan (Makar Sankranti)")
    assert not has("2027-01-15", "Uttarayan (Makar Sankranti)")
    assert has("2027-01-15", "Vasi Uttarayan")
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


def test_diwali_is_amavasya_at_pradosh_all_years(datasets):
    """Diwali follows Kartika Amavasya at pradosh, not 'the day before Kartak 1'.

    2026 new moon = 2026-11-09 12:32 IST and 2028 new moon = 2028-10-18 08:26 IST,
    so Amavasya is current at the *previous* evening's pradosh.  Drik, Prokerala
    and the Gujarat holiday lists put Diwali on 2026-11-08 and 2028-10-17.
    """
    by_date = {d["date"]: d for d in datasets["gujarati"]["days"]}
    diwali = {
        f["date"]
        for f in datasets["gujarati"]["festivals"]
        if f["id"].startswith("gu-diwali-lakshmi-puja")
    }
    assert diwali == {"2026-11-08", "2027-10-29", "2028-10-17"}
    # 2026-11-09 is the sunrise-Amavasya gap day, not Diwali.
    assert by_date["2026-11-09"]["tithiEnglish"] == "Amas"
    assert by_date["2026-11-08"]["tithiEnglish"] == "Chaudas"
    # 2028-10-18 is Kartak 1 (kshaya Pratipada), VS 2085 and Bestu Varas.
    assert by_date["2028-10-18"]["traditionalDay"] == 1
    assert by_date["2028-10-18"]["traditionalMonthEnglish"] == "Kartak"
    assert by_date["2028-10-18"]["traditionalYear"] == 2085
    assert by_date["2028-10-18"]["tithiEnglish"] == "Amas"  # sunrise tithi stays Amavasya
    assert by_date["2028-10-18"]["traditionalDateEnglish"].endswith("(Shukla) 2085")


def test_diwali_sequence_2026_and_2028(datasets):
    """Vagh Baras <= Dhanteras < Kali Chaudas < Diwali < Bestu Varas < Bhai Beej."""
    order = [
        "Vagh Baras",
        "Dhanteras",
        "Kali Chaudas",
        "Diwali (Lakshmi Puja)",
        "Bestu Varas (Gujarati New Year)",
        "Bhai Beej",
    ]
    for year, expected in {
        2026: ["2026-11-05", "2026-11-06", "2026-11-07", "2026-11-08", "2026-11-10", "2026-11-11"],
        2028: ["2028-10-15", "2028-10-15", "2028-10-16", "2028-10-17", "2028-10-18", "2028-10-19"],
    }.items():
        found: dict[str, str] = {}
        for festival in datasets["gujarati"]["festivals"]:
            if not festival["date"].startswith(f"{year}-"):
                continue
            for name in order:
                if festival["nameEnglish"].startswith(name):
                    found[name] = festival["date"]
        dates = [found.get(name) for name in order]
        assert all(dates), f"{year}: missing Diwali sequence entries: {found}"
        assert dates == sorted(dates), f"{year}: {dates}"
        assert dates == expected, f"{year}: {dates}"


def test_kshaya_pratipada_month_starts(datasets):
    """The seven kshaya-Pratipada starts begin on the new-moon day as day 1."""
    by_date = {d["date"]: d for d in datasets["gujarati"]["days"]}
    expected = {
        "2026-03-19": ("Chaitra", 1),
        "2026-06-15": ("Jeth", 1),
        "2027-07-04": ("Ashadh", 1),
        "2027-09-30": ("Aso", 1),
        "2028-07-22": ("Shravan", 1),
        "2028-10-18": ("Kartak", 1),
        "2028-12-16": ("Posh", 1),
    }
    for iso, (month, day) in expected.items():
        row = by_date[iso]
        assert row["traditionalMonthEnglish"] == month, f"{iso}: {row['traditionalMonthEnglish']}"
        assert row["traditionalDay"] == day, f"{iso}: day {row['traditionalDay']}"
        assert row["tithiEnglish"] == "Amas", f"{iso}: sunrise tithi {row['tithiEnglish']}"
        assert row["traditionalDateEnglish"].startswith(f"1 {month} (Shukla)")
    # Aso 1 2027-09-30 is the Navratri start; Kartak 1 2028-10-18 is Bestu Varas.
    assert any(
        f["date"] == "2027-09-30" and "Navratri" in f["nameEnglish"]
        for f in datasets["gujarati"]["festivals"]
    )
    assert any(
        f["date"] == "2028-10-18" and "Bestu Varas" in f["nameEnglish"]
        for f in datasets["gujarati"]["festivals"]
    )


def test_gujarati_disputed_rows_are_review_needed(datasets):
    festivals = {festival["id"]: festival for festival in datasets["gujarati"]["festivals"]}
    assert festivals["gu-dussehra-vijayadashami-2027"]["verificationStatus"] == "review-needed"
