"""Malayalam / Kollavarsham solar calendar.

Rules implemented (all astronomy-derived - no hard-coded month dates):

* The year has 12 **sidereal solar** months; month ``i`` begins when the Sun
  enters the corresponding zodiac sign (Chingam = Simha, Kanni = Kanya, ...,
  Karkidakam = Karkata).  Month boundaries are therefore sankranti instants
  computed from the ephemeris.
* **Month-start day (rule "C", conflict A-03):** the month begins on the civil
  day of the ingress if the ingress instant is before the end of *madhyahna*
  (``sunrise + MALAYALAM_DAYLIGHT_CUTOFF_FRACTION * daylight``); otherwise on the
  next civil day.  The fraction (0.6, i.e. the start of aparahna) is the only
  tunable constant; it reproduces all twelve 2027 month starts in
  ``content/reference/malayalam-2027-month-starts.csv`` and the 2026 datapoints
  (Mithuna 2026-06-15 12:53 same day, Kanya 2027-09-17 14:02 next day).
* **Year numbering:** Kollavarsham 1 began in 825 CE, so the Chingam 1 of Gregorian
  year *Y* starts Kollavarsham year ``Y - 824`` (Chingam 1 2026-08-17 starts
  Kollavarsham 1202; Chingam 1 2027-08-18 starts 1203).
* **Day of month:** the Malayalam day runs sunrise to sunrise but the civil date
  is used for display, so day-of-month = (civil date - month start date) + 1.
* **Nakshatra at sunrise** is the traditional day nakshatra (Kerala panchangam
  convention, same as Tamil).  Tithi at sunrise is also recorded (nullable in
  the contract, present here because it is computed anyway and the app shows it).
"""

from __future__ import annotations

from dataclasses import dataclass
from datetime import date, datetime, timedelta

from .astronomy import Ingress
from .config import (
    MALAYALAM_DAYLIGHT_CUTOFF_FRACTION,
    IST,
)
from .lunar import Panchanga
from .names import MALAYALAM_MONTHS, MALAYALAM_MONTH_BY_SIGN
from .astronomy import Astronomy


@dataclass(frozen=True)
class MalayalamMonthStart:
    """One Kollavarsham month, starting at a sankranti instant."""

    start_day: date
    month_index: int  # 1 = Chingam ... 12 = Karkidakam
    kollavarsham_year: int
    ingress: Ingress

    @property
    def native_name(self) -> str:
        return MALAYALAM_MONTHS[self.month_index - 1].native

    @property
    def english_name(self) -> str:
        return MALAYALAM_MONTHS[self.month_index - 1].english


@dataclass(frozen=True)
class MalayalamDay:
    day: date
    month: MalayalamMonthStart
    traditional_day: int


class SolarIngressTable:
    """Sidereal sign ingress instants (sankrantis) covering the padded window."""

    def __init__(self, astronomy: Astronomy, start: date, end: date, pad_days: int = 45):
        self.astronomy = astronomy
        self.ingresses = astronomy.sun_ingresses(
            datetime(start.year, start.month, start.day, tzinfo=IST)
            - timedelta(days=pad_days),
            datetime(end.year, end.month, end.day, tzinfo=IST)
            + timedelta(days=pad_days + 1),
        )


class MalayalamCalendar:
    """Kollavarsham month and day table for the coverage window."""

    def __init__(
        self,
        panchanga: Panchanga,
        ingresses: SolarIngressTable,
        daylight_fraction: float = MALAYALAM_DAYLIGHT_CUTOFF_FRACTION,
    ):
        self.panchanga = panchanga
        self.daylight_fraction = daylight_fraction
        starts: list[MalayalamMonthStart] = []
        for ingress in ingresses.ingresses:
            month_index = MALAYALAM_MONTH_BY_SIGN[ingress.sign_index]
            start_day = self._month_start_day(ingress)
            starts.append(
                MalayalamMonthStart(
                    start_day=start_day,
                    month_index=month_index,
                    kollavarsham_year=0,  # filled in by _assign_years
                    ingress=ingress,
                )
            )
        starts.sort(key=lambda s: s.start_day)
        self.month_starts = self._assign_years(starts)
        self._lookup: dict[date, MalayalamDay] = {}
        for index, start in enumerate(self.month_starts):
            if index + 1 < len(self.month_starts):
                end = self.month_starts[index + 1].start_day
            else:  # pragma: no cover - padded window always has a following month
                end = start.start_day + timedelta(days=32)
            day = start.start_day
            while day < end:
                self._lookup[day] = MalayalamDay(
                    day=day, month=start, traditional_day=(day - start.start_day).days + 1
                )
                day += timedelta(days=1)

    # ------------------------------------------------------------------ #
    # Rule C
    # ------------------------------------------------------------------ #

    def _month_start_day(self, ingress: Ingress) -> date:
        """Rule C: ingress before the end of madhyahna -> same day, else next day."""
        day = ingress.instant.date()
        cutoff = self.panchanga.daylight_fraction_time(day, self.daylight_fraction)
        return day if ingress.instant < cutoff else day + timedelta(days=1)

    # ------------------------------------------------------------------ #
    # Year numbering
    # ------------------------------------------------------------------ #

    def _assign_years(self, starts: list[MalayalamMonthStart]) -> list[MalayalamMonthStart]:
        if not starts:  # pragma: no cover - defensive
            raise RuntimeError("no Malayalam month starts computed")
        chingam_positions = [i for i, s in enumerate(starts) if s.month_index == 1]
        if not chingam_positions:  # pragma: no cover - padded window always has one
            raise RuntimeError("no Chingam month start in the computed window")
        assign: list[int] = [0] * len(starts)
        # Seed from the Kollam era epoch: Chingam 1 of Gregorian year Y starts KV Y-824.
        seed = chingam_positions[0]
        assign[seed] = starts[seed].start_day.year - 824
        for i in range(seed + 1, len(starts)):
            assign[i] = assign[i - 1] + (1 if starts[i].month_index == 1 else 0)
        for i in range(seed - 1, -1, -1):
            assign[i] = assign[i + 1] - (1 if starts[i + 1].month_index == 1 else 0)
        return [
            MalayalamMonthStart(
                start_day=s.start_day,
                month_index=s.month_index,
                kollavarsham_year=assign[i],
                ingress=s.ingress,
            )
            for i, s in enumerate(starts)
        ]

    # ------------------------------------------------------------------ #
    # Accessors
    # ------------------------------------------------------------------ #

    def day(self, when: date) -> MalayalamDay:
        try:
            return self._lookup[when]
        except KeyError:  # pragma: no cover - defensive
            raise KeyError(f"no Malayalam day computed for {when}") from None

    def month_start_for(self, when: date) -> MalayalamMonthStart:
        return self.day(when).month

    def new_year_start(self, kollavarsham_year: int) -> MalayalamMonthStart:
        for start in self.month_starts:
            if start.month_index == 1 and start.kollavarsham_year == kollavarsham_year:
                return start
        raise KeyError(f"Chingam 1 for Kollavarsham {kollavarsham_year} not in window")

    def month_start(self, month_index: int, gregorian_year: int) -> MalayalamMonthStart:
        """Month start whose ``month_index`` falls in the given Gregorian year."""
        for start in self.month_starts:
            if start.month_index == month_index and start.start_day.year == gregorian_year:
                return start
        raise KeyError(f"month {month_index} not found in {gregorian_year}")

    def days_in_month(self, start: MalayalamMonthStart) -> list[date]:
        out: list[date] = []
        day = start.start_day
        while day in self._lookup and self._lookup[day].month.start_day == start.start_day:
            out.append(day)
            day += timedelta(days=1)
        return out
