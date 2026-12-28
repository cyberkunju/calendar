"""Day-segment tests: Rahukalam / Gulikakalam / Yamagandam.

Covers both the pure rule implementation (mapping tables, 8-way division arithmetic) and
the shipped dataset fields, recomputed independently from each day's sunrise/sunset and
``weekdayIso``.
"""

from __future__ import annotations

import csv
from datetime import datetime, timedelta

import pytest

from calendar_pipeline.config import IST, get_region
from calendar_pipeline.segments import (
    GULIKAKALAM_SEGMENT,
    RAHUKALAM_SEGMENT,
    SEGMENT_COUNT,
    WEEKDAY_ENGLISH,
    YAMAGANDAM_SEGMENT,
    daytime_segments,
    named_day_segments,
    segment_boundaries,
)
from conftest import REGIONS

DAY_SEGMENT_KEYS = (
    "rahukalamStart",
    "rahukalamEnd",
    "gulikakalamStart",
    "gulikakalamEnd",
    "yamagandamStart",
    "yamagandamEnd",
)

#: The standard panchang weekday cycle, transcribed from the task/rule description.
EXPECTED_RAHU = {1: 2, 2: 7, 3: 5, 4: 6, 5: 4, 6: 3, 7: 8}
EXPECTED_GULIKA = {1: 6, 2: 5, 3: 4, 4: 3, 5: 2, 6: 1, 7: 7}
EXPECTED_YAMAGANDA = {1: 4, 2: 3, 3: 2, 4: 1, 5: 7, 6: 6, 7: 5}


def test_mapping_tables_are_the_standard_weekday_cycle():
    assert RAHUKALAM_SEGMENT == EXPECTED_RAHU
    assert GULIKAKALAM_SEGMENT == EXPECTED_GULIKA
    assert YAMAGANDAM_SEGMENT == EXPECTED_YAMAGANDA
    assert SEGMENT_COUNT == 8
    assert set(WEEKDAY_ENGLISH) == set(range(1, 8))


@pytest.mark.parametrize("weekday", range(1, 8))
def test_named_segments_pick_the_mapped_segment(weekday):
    sunrise = datetime(2027, 1, 3, 6, 0, tzinfo=IST)  # 12-hour day for round numbers
    sunset = datetime(2027, 1, 3, 18, 0, tzinfo=IST)
    segments = daytime_segments(sunrise, sunset)
    named = named_day_segments(weekday, sunrise, sunset)
    assert named.rahukalam == segments[EXPECTED_RAHU[weekday] - 1]
    assert named.gulikakalam == segments[EXPECTED_GULIKA[weekday] - 1]
    assert named.yamagandam == segments[EXPECTED_YAMAGANDA[weekday] - 1]
    # And the three periods never coincide.
    assert len(
        {named.rahukalam.index, named.gulikakalam.index, named.yamagandam.index}
    ) == 3


def test_twelve_hour_day_round_numbers_sunday():
    """Hand-checkable example: Sunday, 06:00→18:00, 8 × 90-minute segments."""
    sunrise = datetime(2027, 1, 3, 6, 0, tzinfo=IST)
    sunset = datetime(2027, 1, 3, 18, 0, tzinfo=IST)
    named = named_day_segments(7, sunrise, sunset)  # Sunday
    assert (named.rahukalam.index, named.rahukalam.start, named.rahukalam.end) == (
        8,
        datetime(2027, 1, 3, 16, 30, tzinfo=IST),
        datetime(2027, 1, 3, 18, 0, tzinfo=IST),
    )
    assert (named.gulikakalam.index, named.gulikakalam.start, named.gulikakalam.end) == (
        7,
        datetime(2027, 1, 3, 15, 0, tzinfo=IST),
        datetime(2027, 1, 3, 16, 30, tzinfo=IST),
    )
    assert (named.yamagandam.index, named.yamagandam.start, named.yamagandam.end) == (
        5,
        datetime(2027, 1, 3, 12, 0, tzinfo=IST),
        datetime(2027, 1, 3, 13, 30, tzinfo=IST),
    )


def test_boundaries_partition_the_day_exactly():
    sunrise = datetime(2027, 3, 14, 6, 23, 45, 123456, tzinfo=IST)
    sunset = datetime(2027, 3, 14, 18, 34, 12, 987654, tzinfo=IST)
    boundaries = segment_boundaries(sunrise, sunset)
    assert len(boundaries) == SEGMENT_COUNT + 1
    assert boundaries[0] == sunrise
    assert boundaries[-1] == sunset
    total_us = (sunset - sunrise) // timedelta(microseconds=1)
    expected = total_us / SEGMENT_COUNT
    for start, end in zip(boundaries, boundaries[1:]):
        assert start < end
        length = (end - start) // timedelta(microseconds=1)
        assert abs(length - expected) <= 1
    # Contiguous: the end of one segment is the start of the next (same instant).
    segments = daytime_segments(sunrise, sunset)
    for current, following in zip(segments, segments[1:]):
        assert current.end == following.start


def test_boundaries_reject_invalid_input():
    with pytest.raises(ValueError):
        segment_boundaries(
            datetime(2027, 1, 1, 18, 0, tzinfo=IST),
            datetime(2027, 1, 1, 6, 0, tzinfo=IST),
        )
    with pytest.raises(ValueError):
        named_day_segments(0, datetime(2027, 1, 1, 6, 0, tzinfo=IST), datetime(2027, 1, 1, 18, 0, tzinfo=IST))


@pytest.mark.parametrize("region", REGIONS)
def test_every_day_has_all_six_segment_fields(datasets, region):
    for day in datasets[region]["days"]:
        for key in DAY_SEGMENT_KEYS:
            assert isinstance(day.get(key), str) and day[key], (
                f"{region} {day['date']} missing {key}"
            )
            assert day[key].endswith("+05:30"), f"{day['date']} {key} not IST"


@pytest.mark.parametrize("region", REGIONS)
def test_shipped_segments_match_independent_recomputation(datasets, region):
    """Recompute every segment from sunrise/sunset + weekday and compare strings."""
    for day in datasets[region]["days"]:
        sunrise = datetime.fromisoformat(day["sunrise"])
        sunset = datetime.fromisoformat(day["sunset"])
        boundaries = segment_boundaries(sunrise, sunset)
        weekday = day["weekdayIso"]
        for name, table in (
            ("rahukalam", EXPECTED_RAHU),
            ("gulikakalam", EXPECTED_GULIKA),
            ("yamagandam", EXPECTED_YAMAGANDA),
        ):
            index = table[weekday]
            assert day[f"{name}Start"] == boundaries[index - 1].isoformat(timespec="seconds")
            assert day[f"{name}End"] == boundaries[index].isoformat(timespec="seconds")


@pytest.mark.parametrize("region", REGIONS)
def test_segments_lie_inside_the_day_and_are_ordered(datasets, region):
    for day in datasets[region]["days"]:
        sunrise, sunset = day["sunrise"], day["sunset"]
        for name in ("rahukalam", "gulikakalam", "yamagandam"):
            start, end = day[f"{name}Start"], day[f"{name}End"]
            assert sunrise <= start < end <= sunset, (
                f"{day['date']} {name} {start}..{end} outside {sunrise}..{sunset}"
            )


@pytest.mark.parametrize("region", REGIONS)
def test_segments_are_eight_equal_divisions(datasets, region):
    for day in datasets[region]["days"]:
        sunrise = datetime.fromisoformat(day["sunrise"])
        sunset = datetime.fromisoformat(day["sunset"])
        expected_us = (sunset - sunrise) // timedelta(microseconds=1) / SEGMENT_COUNT
        for name in ("rahukalam", "gulikakalam", "yamagandam"):
            start = datetime.fromisoformat(day[f"{name}Start"])
            end = datetime.fromisoformat(day[f"{name}End"])
            length = (end - start) // timedelta(microseconds=1)
            assert abs(length - expected_us) <= 1_500_000, (
                f"{day['date']} {name} length {length}us vs expected {expected_us:.0f}us"
            )


@pytest.mark.parametrize("region", REGIONS)
def test_weekday_mapping_is_used_consistently(datasets, region):
    """For each weekday the period must start at the mapped 1/8 offset of daylight."""
    seen: set[int] = set()
    for day in datasets[region]["days"]:
        weekday = day["weekdayIso"]
        sunrise = datetime.fromisoformat(day["sunrise"])
        sunset = datetime.fromisoformat(day["sunset"])
        daylight_us = (sunset - sunrise) // timedelta(microseconds=1)
        for name, table in (
            ("rahukalam", EXPECTED_RAHU),
            ("gulikakalam", EXPECTED_GULIKA),
            ("yamagandam", EXPECTED_YAMAGANDA),
        ):
            start = datetime.fromisoformat(day[f"{name}Start"])
            offset_us = (start - sunrise) // timedelta(microseconds=1)
            expected_us = daylight_us * (table[weekday] - 1) // SEGMENT_COUNT
            assert abs(offset_us - expected_us) <= 1_500_000, (
                f"{day['date']} {WEEKDAY_ENGLISH[weekday]} {name} offset {offset_us} "
                f"!= segment {table[weekday]} ({expected_us})"
            )
            seen.add(weekday)
    assert seen == set(range(1, 8)), f"not every weekday covered: {sorted(seen)}"


def test_known_verified_example_2027_01_15(datasets):
    """Hand-verified example for the Lead report (Friday, Thiruvananthapuram).

    sunrise 06:41:07, sunset 18:21:55, daylight 11:40:48 = 700.8 min -> segment 87.6 min.
    Friday mapping: Rahu 4, Gulika 2, Yamaganda 7.
    """
    day = next(
        item for item in datasets["malayalam"]["days"] if item["date"] == "2027-01-15"
    )
    assert day["weekdayIso"] == 5  # Friday
    assert day["sunrise"] == "2027-01-15T06:41:07+05:30"
    assert day["sunset"] == "2027-01-15T18:21:55+05:30"
    # Segments: 1h27m36s each.
    assert day["rahukalamStart"] == "2027-01-15T11:03:55+05:30"
    assert day["rahukalamEnd"] == "2027-01-15T12:31:31+05:30"
    assert day["gulikakalamStart"] == "2027-01-15T08:08:43+05:30"
    assert day["gulikakalamEnd"] == "2027-01-15T09:36:19+05:30"
    assert day["yamagandamStart"] == "2027-01-15T15:26:43+05:30"
    assert day["yamagandamEnd"] == "2027-01-15T16:54:19+05:30"


@pytest.mark.parametrize("region", REGIONS)
def test_csv_contains_segment_columns(datasets, region):
    path = get_region(region).output_paths["csv"]
    with path.open(encoding="utf-8", newline="") as handle:
        reader = csv.DictReader(handle)
        header = reader.fieldnames or []
        row = next(reader)
    for key in DAY_SEGMENT_KEYS:
        assert key in header, f"days.csv missing {key}"
        assert row[key], "segment value empty in CSV"


@pytest.mark.parametrize("region", REGIONS)
def test_dataset_revision_bumped(datasets, region):
    dataset = datasets[region]
    assert dataset["datasetId"] == f"{region}-2027.5"
    assert dataset["generatorVersion"] == "1.2.2"
