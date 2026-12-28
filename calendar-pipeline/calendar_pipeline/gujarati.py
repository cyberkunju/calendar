"""Gujarati / Vikram Samvat (amanta, Kartakadi) lunar calendar.

Rules implemented (all astronomy-derived):

* **Amanta months.**  A Gujarati month begins on the first civil day whose
  sunrise occurs after the new moon (``amavasya``); the month is named after the
  sidereal zodiac sign occupied by the Sun at that new moon (new moon with the Sun
  in Meena opens Chaitra, Mesha opens Vaishakha, ... - see
  :mod:`calendar_pipeline.lunar`).  This reproduces the 2027 references
  "Posh 1 = Jan 8", "Phaguna 1 = Mar 9", "Kartak 1 = Oct 30".
* **Kartakadi year order.**  Gujarati months are numbered 1..12 starting at
  Kartak (Kartika), the month that begins the day after Diwali.
* **Paksha / tithi at sunrise.**  The day's tithi is the tithi current at local
  sunrise, which is the convention printed in Gujarati panchangs.  Consequently a
  *kshaya* tithi does not touch a sunrise (the day number skips) and a *vriddhi*
  tithi spans two sunrises (the day number repeats) - exactly as in a printed
  Gujarati calendar.  ``traditionalDay`` is the 1..30 amanta day number
  (Sud 1..15 then Vad 1..15).
* **Vikram Samvat year.**  VS 1 began in 57 BCE, so a Gujarati date in the Kartak
  .. Aso year that began with Kartak 1 in Gregorian year *Y* has
  ``samvat = Y + 57`` for dates on/after Kartak 1 and ``Y + 56`` before it.
  Kartak 1 2027-10-30 therefore starts Vikram Samvat 2084, and 2027-01-15 is in
  Vikram Samvat 2083 - matching the official panchang era rows.
* **Nakshatra at sunrise** is the day nakshatra.
"""

from __future__ import annotations

from dataclasses import dataclass
from datetime import date, timedelta

from .lunar import LunarCalendar, LunarMonth, Panchanga
from .names import (
    GUJARATI_MONTH_INDEX_BY_CLASSICAL,
    GUJARATI_MONTHS,
)

#: Kartak is the first month of the Gujarati year.
KARTAK_CLASSICAL_INDEX = 7


@dataclass(frozen=True)
class GujaratiMonthStart:
    start_day: date
    month_index: int  # 1 = Kartak ... 12 = Aso
    samvat_year: int
    lunar_month: LunarMonth

    @property
    def is_adhika(self) -> bool:
        return self.lunar_month.is_adhika

    @property
    def native_name(self) -> str:
        base = GUJARATI_MONTHS[self.month_index - 1].native
        return f"અધિક {base}" if self.is_adhika else base

    @property
    def english_name(self) -> str:
        base = GUJARATI_MONTHS[self.month_index - 1].english
        return f"Adhika {base}" if self.is_adhika else base


@dataclass(frozen=True)
class GujaratiDay:
    day: date
    month: GujaratiMonthStart
    tithi_index: int  # 1..30 (sunrise tithi)
    paksha_index: int  # 1 = Shukla (Sud), 2 = Krishna (Vad)
    tithi_in_paksha: int  # 1..15
    traditional_day: int  # 1..30 amanta day number
    nakshatra_index: int  # 1..27
    #: Paksha / tithi printed in the *regional date* (e.g. "Aso Sud 1").  Differs
    #: from the sunrise paksha only on a kshaya-Pratipada month-start day, where
    #: the sunrise tithi is Amavasya (30) but the regional date is Shukla 1.
    traditional_paksha_index: int = 1
    traditional_tithi_in_paksha: int = 1


class GujaratiCalendar:
    """Vikram Samvat month and day table for the coverage window."""

    def __init__(self, panchanga: Panchanga, lunar: LunarCalendar):
        self.panchanga = panchanga
        self.lunar = lunar
        starts: list[GujaratiMonthStart] = []
        for month in lunar.months:
            month_index = GUJARATI_MONTH_INDEX_BY_CLASSICAL[month.classical_name]
            starts.append(
                GujaratiMonthStart(
                    start_day=month.start_day,
                    month_index=month_index,
                    samvat_year=0,
                    lunar_month=month,
                )
            )
        starts.sort(key=lambda s: s.start_day)
        self.month_starts = self._assign_samvat(starts)

    # ------------------------------------------------------------------ #
    # Vikram Samvat year numbering
    # ------------------------------------------------------------------ #

    def _assign_samvat(self, starts: list[GujaratiMonthStart]) -> list[GujaratiMonthStart]:
        """Assign Vikram Samvat years.

        The Gujarati year turns over at Kartak 1: the Kartak that begins in Gregorian
        year ``Y`` opens ``Y + 57``.  The month list can begin before the first Kartak
        inside the computed window, so months before it take the previous samvat
        rather than falling back to ``Y + 56`` (which would be wrong for November and
        December of the previous Gregorian year).
        """
        kartak_starts = sorted(
            (s for s in starts if s.month_index == 1 and not s.is_adhika),
            key=lambda s: s.start_day,
        )
        if not kartak_starts:  # pragma: no cover - a 3-year window always has one
            raise RuntimeError("no Kartak month start in the computed window")
        first_samvat = kartak_starts[0].start_day.year + 57
        out: list[GujaratiMonthStart] = []
        for start in starts:
            previous = [
                kartak for kartak in kartak_starts if kartak.start_day <= start.start_day
            ]
            if previous:
                samvat = previous[-1].start_day.year + 57
            else:
                samvat = first_samvat - 1
            out.append(
                GujaratiMonthStart(
                    start_day=start.start_day,
                    month_index=start.month_index,
                    samvat_year=samvat,
                    lunar_month=start.lunar_month,
                )
            )
        return out

    # ------------------------------------------------------------------ #
    # Accessors
    # ------------------------------------------------------------------ #

    def month_for(self, day: date) -> GujaratiMonthStart:
        current = None
        for start in self.month_starts:
            if start.start_day <= day:
                current = start
            else:
                break
        if current is None:  # pragma: no cover - padded window guarantees a match
            raise KeyError(f"no Gujarati month for {day}")
        return current

    def day(self, when: date) -> GujaratiDay:
        month = self.month_for(when)
        tithi = self.panchanga.tithi_at_sunrise(when)
        paksha = 1 if tithi <= 15 else 2
        in_paksha = tithi if tithi <= 15 else tithi - 15
        # Kshaya-Pratipada month start: the sunrise tithi is still Amavasya (30),
        # but the regional date is the new month's Shukla Pratipada (day 1).
        kshaya_start = when == month.start_day and tithi == 30
        return GujaratiDay(
            day=when,
            month=month,
            tithi_index=tithi,
            paksha_index=paksha,
            tithi_in_paksha=in_paksha,
            traditional_day=1 if kshaya_start else tithi,
            nakshatra_index=self.panchanga.nakshatra_at_sunrise(when),
            traditional_paksha_index=1 if kshaya_start else paksha,
            traditional_tithi_in_paksha=1 if kshaya_start else in_paksha,
        )

    def days_in_month(self, start: GujaratiMonthStart) -> list[date]:
        index = self.month_starts.index(start)
        end = (
            self.month_starts[index + 1].start_day
            if index + 1 < len(self.month_starts)
            else start.start_day + timedelta(days=30)
        )
        return [start.start_day + timedelta(days=i) for i in range((end - start.start_day).days)]

    def months_in_samvat(self, samvat_year: int) -> list[GujaratiMonthStart]:
        return [m for m in self.month_starts if m.samvat_year == samvat_year]
