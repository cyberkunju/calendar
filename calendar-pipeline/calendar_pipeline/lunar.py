"""Lunar calendar machinery shared by both regional calendars.

This module provides:

* :class:`Panchanga` - per-day tithi/nakshatra at sunrise plus the *muhurta
  windows* (midday, aparahna, pradosh, nishita) that the traditional festival
  rules are defined in, and new-moon instants.
* :class:`LunarCalendar` - the amanta lunar month table.  The amanta month that
  opens at a new moon is named after the sidereal zodiac sign the Sun occupies at
  that new moon (new moon with the Sun in Meena opens Chaitra, Mesha opens
  Vaishakha, ...).  That rule is what Gujarati panchangs use and it reproduces
  every month start quoted by the 2027 references (Posh 1 = 2027-01-08,
  Phaguna 1 = 2027-03-09, Kartak 1 = 2027-10-30).
* :func:`easter_sunday` - Gregorian computus (exact, no astronomy needed).
* :func:`islamic_tabular_date` - arithmetic (tabular) Hijri calendar used only to
  place the sighting-dependent Islamic observances; the dataset always marks
  those ``calculated`` with a sighting caveat.
"""

from __future__ import annotations

from dataclasses import dataclass
from datetime import date, datetime, timedelta

import numpy as np

from .astronomy import Astronomy
from .config import IST, ReferenceLocation
from .names import CLASSICAL_MONTHS

#: Pradosh kaala: the traditional window after sunset in which the amavasya of
#: Diwali must be current (3 muhurtas either side is the widest common reading;
#: we test sunset-30 min .. sunset+96 min, which is where the published 2027
#: Diwali date is decided).
PRADOSH_BEFORE = timedelta(minutes=30)
PRADOSH_AFTER = timedelta(minutes=96)


@dataclass(frozen=True)
class SunWindow:
    day: date
    sunrise: datetime
    sunset: datetime


class Panchanga:
    """Per-day panchanga values and muhurta windows for one reference location."""

    def __init__(
        self,
        astronomy: Astronomy,
        location: ReferenceLocation,
        start: date,
        end: date,
        pad_days: int = 4,
    ):
        self.astronomy = astronomy
        self.location = location
        self.start = start - timedelta(days=pad_days)
        self.end = end + timedelta(days=pad_days)
        self.coverage_start = start
        self.coverage_end = end
        raw = astronomy.sunrise_sunset(self.start, self.end, location)
        self._sun: dict[date, SunWindow] = {
            day: SunWindow(day=day, sunrise=ev.sunrise, sunset=ev.sunset)
            for day, ev in raw.items()
        }
        self._tithi_cache: dict[datetime, int] = {}
        self._nak_cache: dict[datetime, int] = {}
        # Vectorised sunrise values for the whole coverage window.
        days = self.days
        times = astronomy.times([self._sun[d].sunrise for d in days])
        tithi = astronomy.tithi_index(times)
        nak = astronomy.nakshatra_index(times)
        self._tithi_sunrise = {d: int(t) for d, t in zip(days, tithi)}
        self._nak_sunrise = {d: int(n) for d, n in zip(days, nak)}

    # ------------------------------------------------------------------ #
    # Basic accessors
    # ------------------------------------------------------------------ #

    @property
    def days(self) -> list[date]:
        count = (self.coverage_end - self.coverage_start).days + 1
        return [self.coverage_start + timedelta(days=i) for i in range(count)]

    def sun(self, day: date) -> SunWindow:
        try:
            return self._sun[day]
        except KeyError:  # pragma: no cover - defensive
            raise KeyError(f"sunrise/sunset not computed for {day}") from None

    def sunrise(self, day: date) -> datetime:
        return self._sun[day].sunrise

    def sunset(self, day: date) -> datetime:
        return self._sun[day].sunset

    def daylight(self, day: date) -> timedelta:
        window = self._sun[day]
        return window.sunset - window.sunrise

    def tithi_at(self, when: datetime) -> int:
        key = when.replace(microsecond=0)
        if key not in self._tithi_cache:
            self._tithi_cache[key] = int(self.astronomy.tithi_index(self.astronomy.time(when))[0])
        return self._tithi_cache[key]

    def nakshatra_at(self, when: datetime) -> int:
        key = when.replace(microsecond=0)
        if key not in self._nak_cache:
            self._nak_cache[key] = int(
                self.astronomy.nakshatra_index(self.astronomy.time(when))[0]
            )
        return self._nak_cache[key]

    def tithi_at_sunrise(self, day: date) -> int:
        return self._tithi_sunrise[day]

    def nakshatra_at_sunrise(self, day: date) -> int:
        return self._nak_sunrise[day]

    # ------------------------------------------------------------------ #
    # Muhurta windows
    # ------------------------------------------------------------------ #

    def midday(self, day: date) -> datetime:
        """Solar noon: the midpoint of sunrise and sunset."""
        window = self._sun[day]
        return window.sunrise + (window.sunset - window.sunrise) / 2

    def aparahna(self, day: date) -> datetime:
        """Midpoint of aparahna, the 4th fifth of daylight (0.7 of the day)."""
        window = self._sun[day]
        return window.sunrise + (window.sunset - window.sunrise) * 0.7

    def nishita(self, day: date) -> datetime:
        """Vedic midnight belonging to ``day``: midpoint of sunset(D)..sunrise(D+1)."""
        return self.sunset(day) + (self.sunrise(day + timedelta(days=1)) - self.sunset(day)) / 2

    def pradosh_window(self, day: date) -> tuple[datetime, datetime]:
        return self.sunset(day) - PRADOSH_BEFORE, self.sunset(day) + PRADOSH_AFTER

    def daylight_fraction_time(self, day: date, fraction: float) -> datetime:
        window = self._sun[day]
        return window.sunrise + (window.sunset - window.sunrise) * fraction

    # ------------------------------------------------------------------ #
    # Presence tests used by festival rules
    # ------------------------------------------------------------------ #

    def tithi_present(self, tithi_index: int, start: datetime, end: datetime) -> bool:
        """Whether ``tithi_index`` is current at any instant in ``[start, end]``.

        Tithis last 19-26 hours, so a 15-minute sampling grid cannot step over
        one; the endpoints are always sampled.
        """
        if end < start:
            start, end = end, start
        step = timedelta(minutes=15)
        moment = start
        while moment <= end:
            if self.tithi_at(moment) == tithi_index:
                return True
            moment += step
        return self.tithi_at(end) == tithi_index

    def nakshatra_present(self, nakshatra_index: int, start: datetime, end: datetime) -> bool:
        if end < start:
            start, end = end, start
        step = timedelta(minutes=15)
        moment = start
        while moment <= end:
            if self.nakshatra_at(moment) == nakshatra_index:
                return True
            moment += step
        return self.nakshatra_at(end) == nakshatra_index

    # ------------------------------------------------------------------ #
    # New moons
    # ------------------------------------------------------------------ #

    def new_moon_instants(self) -> list[datetime]:
        """Instants of new moon (tithi 30 -> 1) inside the padded window."""

        def elongation(t):
            return (
                self.astronomy.moon_sidereal_longitude(t)
                - self.astronomy.sun_sidereal_longitude(t)
            ) % 360.0

        crossings = self.astronomy._find_crossings(
            elongation,
            360.0,
            datetime(self.start.year, self.start.month, self.start.day, tzinfo=IST),
            datetime(self.end.year, self.end.month, self.end.day, tzinfo=IST),
            step_days=1.0,
            label="new moon",
        )
        return [instant for instant, _ in crossings]


@dataclass(frozen=True)
class LunarMonth:
    """One amanta lunar month.

    ``is_adhika`` marks an intercalary (Adhika) month: a lunar month during which
    the Sun does not enter a new sidereal sign.  It keeps the name of the neighbouring
    regular month (printed as "Adhika Jeth" / "અધિક જેઠ") and occurs *before* the
    regular month of the same name.
    """

    start_day: date
    new_moon: datetime
    classical_index: int  # 0 = Chaitra ... 11 = Phalguna
    sun_sign_index: int  # sidereal sign occupied by the Sun at the new moon
    is_adhika: bool = False
    #: Last civil date belonging to the month (inclusive).  None only transiently
    #: before the calendar table has been built.
    end_day: date | None = None

    @property
    def classical_name(self) -> str:
        return CLASSICAL_MONTHS[self.classical_index]


class LunarCalendar:
    """Amanta month table for the coverage window."""

    def __init__(self, panchanga: Panchanga):
        self.panchanga = panchanga
        months: list[LunarMonth] = []
        for new_moon in panchanga.new_moon_instants():
            start_day = self._month_start_day(new_moon)
            sign = int(
                np.floor(
                    float(
                        panchanga.astronomy.sun_sidereal_longitude(
                            panchanga.astronomy.time(new_moon)
                        )[0]
                    )
                    / 30.0
                )
            )
            months.append(
                LunarMonth(
                    start_day=start_day,
                    new_moon=new_moon,
                    classical_index=(sign + 1) % 12,
                    sun_sign_index=sign,
                )
            )
        months.sort(key=lambda m: m.start_day)
        self.months = self._mark_adhika(months)
        self._by_start = {m.start_day: m for m in self.months}

    def _mark_adhika(self, months: list[LunarMonth]) -> list[LunarMonth]:
        """Mark intercalary months.

        An Adhika month is a lunar month during which the Sun does not enter a new
        sidereal sign.  The test is made on the **new-moon interval**
        ``[new_moon(M), new_moon(M+1))``, not on the sunrise-day span: a sankranti can
        fall after the new moon synthetically but within the same sunrise day, and it
        then belongs to the following month.  Equivalently, the Sun's sidereal sign at
        two consecutive new moons is the same.

        This is what makes 2026's intercalary month come out as *Adhika Jyeshtha*
        (2026-05-17..2026-06-15) followed by Nija Jyeshtha, matching the published
        panchang (and 2023's Adhika Shravana as a cross-check).
        """
        marked: list[LunarMonth] = []
        for index, month in enumerate(months):
            if index + 1 >= len(months):  # last padded month: cannot decide, treat regular
                marked.append(
                    LunarMonth(
                        start_day=month.start_day,
                        new_moon=month.new_moon,
                        classical_index=month.classical_index,
                        sun_sign_index=month.sun_sign_index,
                        end_day=month.start_day + timedelta(days=29),
                    )
                )
                continue
            following = months[index + 1]
            marked.append(
                LunarMonth(
                    start_day=month.start_day,
                    new_moon=month.new_moon,
                    classical_index=month.classical_index,
                    sun_sign_index=month.sun_sign_index,
                    is_adhika=month.sun_sign_index == following.sun_sign_index,
                    end_day=following.start_day - timedelta(days=1),
                )
            )
        return marked

    def _month_start_day(self, new_moon: datetime) -> date:
        """Civil day on which an amanta month begins.

        Normally this is the first civil day whose sunrise is after the new-moon
        instant (its sunrise tithi is Shukla Pratipada, 1).

        When Shukla Pratipada is *kshaya* — it begins after that sunrise and ends
        before the next one, so it touches no sunrise — the month still begins on
        the civil day on which Pratipada starts, i.e. the new-moon day itself.
        Drik Panchang and Prokerala's Gujarati calendar both print that day as the
        new month's day 1 (with the sunrise tithi still shown as Amavasya); the
        following day is day 2.  Without this rule the month would start on day 2
        and day 1 would never exist (e.g. Aso 1 2027-09-30, Kartak 1 2028-10-18).
        """
        day = new_moon.date() - timedelta(days=1)
        for _ in range(6):
            if self.panchanga.sunrise(day) > new_moon:
                break
            day += timedelta(days=1)
        else:  # pragma: no cover - defensive
            raise RuntimeError(f"could not find month start for new moon {new_moon}")
        try:
            sunrise_tithi = self.panchanga.tithi_at_sunrise(day)
        except KeyError:
            # The padded window only caches sunrise tithis for coverage days;
            # months that begin just before coverage need a direct lookup.
            sunrise_tithi = self.panchanga.tithi_at(self.panchanga.sunrise(day))
        if sunrise_tithi != 1:
            # Pratipada is kshaya: the month starts on the day it begins.
            return new_moon.date()
        return day

    def month_for(self, day: date) -> LunarMonth:
        current = None
        for month in self.months:
            if month.start_day <= day:
                current = month
            else:
                break
        if current is None:  # pragma: no cover - padded window guarantees a match
            raise KeyError(f"no lunar month for {day}")
        return current

    def month_end_day(self, month: LunarMonth) -> date:
        """Last civil day belonging to ``month`` (inclusive)."""
        if month.end_day is not None:
            return month.end_day
        for other in self.months:  # pragma: no cover - end_day is always populated
            if other.start_day > month.start_day:
                return other.start_day - timedelta(days=1)
        raise KeyError(f"no following month after {month.start_day}")

    def days_in_month(self, month: LunarMonth) -> list[date]:
        end = self.month_end_day(month)
        return [
            month.start_day + timedelta(days=i)
            for i in range((end - month.start_day).days + 1)
        ]

    def months_with_classical_name(self, classical_name: str) -> list[LunarMonth]:
        return [m for m in self.months if m.classical_name == classical_name]


# --------------------------------------------------------------------------- #
# Non-Hindu calendars needed for statutory / civic holiday entries
# --------------------------------------------------------------------------- #


def easter_sunday(year: int) -> date:
    """Gregorian Easter Sunday (anonymous Gregorian computus, exact)."""
    a = year % 19
    b, c = divmod(year, 100)
    d, e = divmod(b, 4)
    f = (b + 8) // 25
    g = (b - f + 1) // 3
    h = (19 * a + b - d - g + 15) % 30
    i, k = divmod(c, 4)
    ell = (32 + 2 * e + 2 * i - h - k) % 7
    m = (a + 11 * h + 22 * ell) // 451
    month = (h + ell - 7 * m + 114) // 31
    day = ((h + ell - 7 * m + 114) % 31) + 1
    return date(year, month, day)


#: Julian day of the civil (tabular) Islamic epoch, 1 Muharram 1 AH.
ISLAMIC_EPOCH_JD = 1948439.5


def julian_day(day: date) -> float:
    """Julian day number at 00:00 UT for a proleptic Gregorian date."""
    a = (14 - day.month) // 12
    y = day.year + 4800 - a
    m = day.month + 12 * a - 3
    jdn = (
        day.day
        + (153 * m + 2) // 5
        + 365 * y
        + y // 4
        - y // 100
        + y // 400
        - 32045
    )
    return float(jdn) - 0.5


def date_from_julian_day(jd: float) -> date:
    """Proleptic Gregorian date from a Julian day number (Meeus, ch. 7)."""
    jdn = int(jd + 0.5)
    a = jdn + 32044
    b = (4 * a + 3) // 146097
    c = a - (146097 * b) // 4
    d = (4 * c + 3) // 1461
    e = c - (1461 * d) // 4
    m = (5 * e + 2) // 153
    day = e - (153 * m + 2) // 5 + 1
    month = m + 3 - 12 * (m // 10)
    year = 100 * b + d - 4800 + m // 10
    return date(year, month, day)


def islamic_tabular_date(hijri_year: int, hijri_month: int, hijri_day: int) -> date:
    """Arithmetic (tabular type II) Hijri date as a proleptic Gregorian date.

    This is the "Kuwaiti algorithm" civil calendar.  It is **not** an observation:
    Indian Islamic dates depend on crescent sighting and can differ by a day.
    """
    jd = (
        hijri_day
        + int(np.ceil(29.5 * (hijri_month - 1)))
        + (hijri_year - 1) * 354
        + (3 + 11 * hijri_year) // 30
        + ISLAMIC_EPOCH_JD
        - 1
    )
    return date_from_julian_day(jd)


#: Civil offset applied to the tabular Hijri date to obtain the Indian customary
#: date.  The arithmetic (Kuwaiti) calendar already reproduces every Islamic
#: observance this project can check against a cited source for 2027 with no
#: offset: 1 Shawwal 1448 -> 2027-03-10 (Rashtriya Panchang 1948 SE Id-ul-Fitr),
#: 10 Dhu al-Hijjah 1448 -> 2027-05-17 (Bakrid reference), 12 Rabi al-Awwal 1449
#: -> 2027-08-15 (Milad reference).  Sighting can still move an Indian date by
#: +/-1 day, which is why every such festival is labelled ``calculated`` with a
#: sighting caveat and never ``reference-verified`` by this pipeline.
ISLAMIC_INDIA_OFFSET_DAYS = 0


def islamic_observance(hijri_month: int, hijri_day: int, gregorian_year: int) -> date:
    """Indian customary date of a Hijri observance occurring in ``gregorian_year``.

    The Hijri year that overlaps the requested Gregorian year is chosen by
    searching the two candidate Hijri years.
    """
    candidates = []
    for hijri_year in (gregorian_year - 580, gregorian_year - 579, gregorian_year - 578):
        civil = islamic_tabular_date(hijri_year, hijri_month, hijri_day)
        civil = civil + timedelta(days=ISLAMIC_INDIA_OFFSET_DAYS)
        if civil.year == gregorian_year:
            candidates.append(civil)
    if not candidates:  # pragma: no cover - defensive
        raise ValueError(
            f"no Islamic observance {hijri_month}/{hijri_day} in {gregorian_year}"
        )
    return candidates[0]
