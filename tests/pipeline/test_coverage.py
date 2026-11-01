"""Coverage invariants: contiguous unique days, per-year counts, epoch days, boundaries."""

from __future__ import annotations

from datetime import date, timedelta

import pytest

from conftest import COVERAGE_END, COVERAGE_START, REGIONS

JAVA_EPOCH = date(1970, 1, 1)


@pytest.mark.parametrize("region", REGIONS)
def test_coverage_is_exactly_the_contract_window(datasets, region):
    dataset = datasets[region]
    assert dataset["coverage"] == {"start": "2026-01-01", "end": "2028-12-31"}
    assert len(dataset["days"]) == 1096


@pytest.mark.parametrize("region", REGIONS)
def test_days_are_contiguous_and_unique(datasets, region):
    days = datasets[region]["days"]
    dates = [day["date"] for day in days]
    assert len(set(dates)) == len(dates), "duplicate dates"
    for index, day in enumerate(days):
        expected = COVERAGE_START + timedelta(days=index)
        assert day["date"] == expected.isoformat(), f"index {index} not contiguous"
    assert days[0]["date"] == COVERAGE_START.isoformat()
    assert days[-1]["date"] == COVERAGE_END.isoformat()


@pytest.mark.parametrize("region", REGIONS)
def test_epoch_day_and_calendar_fields(datasets, region):
    for day in datasets[region]["days"]:
        current = date.fromisoformat(day["date"])
        assert day["epochDay"] == (current - JAVA_EPOCH).days
        assert day["weekdayIso"] == current.isoweekday()
        assert (day["gregorianYear"], day["gregorianMonth"], day["gregorianDay"]) == (
            current.year,
            current.month,
            current.day,
        )


@pytest.mark.parametrize("region", REGIONS)
def test_day_count_per_gregorian_year(datasets, region):
    counts = {}
    for day in datasets[region]["days"]:
        counts[day["gregorianYear"]] = counts.get(day["gregorianYear"], 0) + 1
    assert counts == {2026: 365, 2027: 365, 2028: 366}


@pytest.mark.parametrize("region", REGIONS)
def test_legacy_window_is_covered(datasets, region):
    dates = {day["date"] for day in datasets[region]["days"]}
    assert "2026-12-01" in dates
    assert "2028-01-31" in dates


@pytest.mark.parametrize("region", REGIONS)
def test_year_transition_boundaries(datasets, region):
    dates = {day["date"] for day in datasets[region]["days"]}
    for probe in ("2026-12-31", "2027-01-01", "2027-12-31", "2028-01-01"):
        assert probe in dates
    # epochDay must advance by exactly one across each new-year boundary.
    by_date = {day["date"]: day for day in datasets[region]["days"]}
    for first, second in (
        ("2026-12-31", "2027-01-01"),
        ("2027-12-31", "2028-01-01"),
    ):
        assert by_date[second]["epochDay"] - by_date[first]["epochDay"] == 1


@pytest.mark.parametrize("region", REGIONS)
def test_traditional_day_advances_within_month(datasets, region):
    """Traditional day numbers advance by one per civil day inside a month."""
    days = datasets[region]["days"]
    for previous, current in zip(days, days[1:]):
        same_month = (
            previous["traditionalYear"] == current["traditionalYear"]
            and previous["traditionalMonthIndex"] == current["traditionalMonthIndex"]
            and previous["traditionalMonthEnglish"] == current["traditionalMonthEnglish"]
        )
        if same_month:
            expected = previous["traditionalDay"] + 1
            if region == "gujarati":
                # Amanta day numbers follow tithis, so kshaya/vriddhi can skip or repeat.
                assert current["traditionalDay"] in {
                    previous["traditionalDay"],
                    expected,
                    expected + 1,
                }
            else:
                assert current["traditionalDay"] == expected, (
                    f"{current['date']} day {current['traditionalDay']} != {expected}"
                )


@pytest.mark.parametrize("region", REGIONS)
def test_no_gaps_in_epoch_day_sequence(datasets, region):
    epoch_days = [day["epochDay"] for day in datasets[region]["days"]]
    assert epoch_days == list(range(epoch_days[0], epoch_days[0] + len(epoch_days)))


@pytest.mark.parametrize("region", REGIONS)
def test_every_day_has_sun_and_panchanga(datasets, region):
    for day in datasets[region]["days"]:
        assert day["sunrise"] and day["sunset"]
        assert 1 <= day["tithiIndex"] <= 30
        assert 1 <= day["nakshatraIndex"] <= 27
        assert day["tithiNative"] and day["nakshatraNative"]
        assert day["pakshaNative"] in {"ശുക്ലപക്ഷം", "കൃഷ്ണപക്ഷം", "સુદ", "વદ"}
