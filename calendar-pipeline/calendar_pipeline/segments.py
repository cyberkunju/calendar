"""Rahukalam / Gulikakalam / Yamagandam day segments.

The three inauspicious day-periods printed in Indian calendars are the 1st, 2nd, …
8th equal division of the **daytime** (local sunrise to local sunset).  Which of the
eight segments is which is fixed by a classical weekday cycle (the same order in which
the seven weekday rulers appear: Sun, Mon, Tue, Wed, Thu, Fri, Sat):

======  ==========  ==========  ===========
weekday  Rahukalam   Gulikakalam Yamagandam
======  ==========  ==========  ===========
Sunday  8th         7th         5th
Monday  2nd         6th         4th
Tuesday 7th         5th         3rd
Wednesday 5th      4th         2nd
Thursday 6th       3rd         1st
Friday  4th         2nd         7th
Saturday 3rd        1st         6th
======  ==========  ==========  ===========

Rule and source
----------------
* The eight-fold division of sunrise-to-sunset is the standard panchang definition of
  Rahu Kaal / Gulika Kaal / Yamaganda Kaal (see the reference ``drik-rahu-kaal`` page
  recorded in the dataset source registry and the classical weekday cycle those pages
  tabulate).
* Segment boundaries are computed with integer microsecond arithmetic so the eight
  segments partition ``[sunrise, sunset]`` exactly: segment *i* spans boundary *i-1* to
  boundary *i*, where boundary *k* = sunrise + k × (sunset − sunrise) / 8.
* Times are derived from the published whole-second ``sunrise``/``sunset`` values
  in Asia/Kolkata (+05:30) and formatted with integer-microsecond floor division
  truncated to second precision, so consumers can reproduce each segment from the
  same record's sunrise/sunset within < 1 s.

This module is deliberately isolated from the festival engine: the day-segment fields are
additive UI data and never change a festival date or status.
"""

from __future__ import annotations

from dataclasses import dataclass
from datetime import datetime, timedelta

#: Number of equal daytime segments used by the classical panchang.
SEGMENT_COUNT = 8

#: ISO weekday (Monday = 1 … Sunday = 7) -> 1-based segment index.
RAHUKALAM_SEGMENT: dict[int, int] = {
    1: 2,  # Monday
    2: 7,  # Tuesday
    3: 5,  # Wednesday
    4: 6,  # Thursday
    5: 4,  # Friday
    6: 3,  # Saturday
    7: 8,  # Sunday
}

GULIKAKALAM_SEGMENT: dict[int, int] = {
    1: 6,  # Monday
    2: 5,  # Tuesday
    3: 4,  # Wednesday
    4: 3,  # Thursday
    5: 2,  # Friday
    6: 1,  # Saturday
    7: 7,  # Sunday
}

YAMAGANDAM_SEGMENT: dict[int, int] = {
    1: 4,  # Monday
    2: 3,  # Tuesday
    3: 2,  # Wednesday
    4: 1,  # Thursday
    5: 7,  # Friday
    6: 6,  # Saturday
    7: 5,  # Sunday
}

WEEKDAY_ENGLISH: dict[int, str] = {
    1: "Monday",
    2: "Tuesday",
    3: "Wednesday",
    4: "Thursday",
    5: "Friday",
    6: "Saturday",
    7: "Sunday",
}


@dataclass(frozen=True)
class DaySegment:
    """One of the eight equal daytime segments."""

    index: int  # 1..8
    start: datetime
    end: datetime


@dataclass(frozen=True)
class NamedDaySegments:
    """The three named inauspicious periods for one civil day."""

    rahukalam: DaySegment
    gulikakalam: DaySegment
    yamagandam: DaySegment

    @property
    def rahukalam_start(self) -> datetime:
        return self.rahukalam.start

    @property
    def rahukalam_end(self) -> datetime:
        return self.rahukalam.end

    @property
    def gulikakalam_start(self) -> datetime:
        return self.gulikakalam.start

    @property
    def gulikakalam_end(self) -> datetime:
        return self.gulikakalam.end

    @property
    def yamagandam_start(self) -> datetime:
        return self.yamagandam.start

    @property
    def yamagandam_end(self) -> datetime:
        return self.yamagandam.end


def segment_boundaries(sunrise: datetime, sunset: datetime) -> list[datetime]:
    """Nine boundaries partitioning ``[sunrise, sunset]`` into eight equal segments.

    Integer-microsecond arithmetic guarantees an exact partition (the last boundary is
    exactly ``sunset`` and consecutive segments share the same boundary instant).
    """
    if sunset <= sunrise:
        raise ValueError(f"sunset {sunset} must be after sunrise {sunrise}")
    span = sunset - sunrise
    span_microseconds = span // timedelta(microseconds=1)
    return [
        sunrise + timedelta(microseconds=span_microseconds * k // SEGMENT_COUNT)
        for k in range(SEGMENT_COUNT + 1)
    ]


def daytime_segments(sunrise: datetime, sunset: datetime) -> list[DaySegment]:
    """All eight daytime segments, 1-based."""
    boundaries = segment_boundaries(sunrise, sunset)
    return [
        DaySegment(index=i + 1, start=boundaries[i], end=boundaries[i + 1])
        for i in range(SEGMENT_COUNT)
    ]


def named_day_segments(weekday_iso: int, sunrise: datetime, sunset: datetime) -> NamedDaySegments:
    """Rahukalam, Gulikakalam and Yamagandam for one civil day.

    ``weekday_iso`` is Java/ISO style: Monday = 1 … Sunday = 7.
    """
    if weekday_iso not in RAHUKALAM_SEGMENT:
        raise ValueError(f"weekdayIso out of range: {weekday_iso}")
    segments = daytime_segments(sunrise, sunset)
    return NamedDaySegments(
        rahukalam=segments[RAHUKALAM_SEGMENT[weekday_iso] - 1],
        gulikakalam=segments[GULIKAKALAM_SEGMENT[weekday_iso] - 1],
        yamagandam=segments[YAMAGANDAM_SEGMENT[weekday_iso] - 1],
    )
