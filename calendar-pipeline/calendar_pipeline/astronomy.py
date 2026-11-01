"""Astronomical core: sidereal longitudes, boundary instants, sunrise/sunset.

Everything the calendar rules need is computed here from the JPL DE421 ephemeris
(Skyfield) with the Lahiri/Chitrapaksha ayanamsa.  No planetary table, tithi or
sankranti date is hard-coded anywhere in this project; this module is the single
source of astronomical truth for both regional calendars.

Design notes
------------
* Sun/Moon longitudes are **apparent geocentric** positions reduced to the
  **mean** ecliptic and equinox of date (precession applied, nutation removed),
  then converted to the Lahiri sidereal zodiac by subtracting the ayanamsa.
  This convention was chosen empirically against the official anchors: the four
  official IMD Rashtriya Panchang 1948-SE ingress instants for 2027 are
  reproduced within 0.6 minutes with nutation removed, but would be ~4 minutes
  early if nutation were left in.  That is expected, because the ayanamsa is a
  purely precessional quantity and the nirayana longitude is measured from the
  mean equinox.  See ``docs/accuracy-notes.md`` and
  ``calendar-pipeline/tools/probe_astronomy.py``.
* Boundary instants are found by bracketing on a coarse grid and bisecting to
  one second of TT.  The Sun's sidereal longitude is strictly increasing, so a
  single bracket per crossing suffices.
* Sunrise/sunset use Skyfield's USNO definition (Sun centre 0.8333 deg below the
  geometric horizon: 34' mean refraction + 16' semidiameter) for the regional
  reference location, in Asia/Kolkata.
"""

from __future__ import annotations

from dataclasses import dataclass
from datetime import date, datetime, timedelta
from functools import lru_cache
from pathlib import Path

import numpy as np
from skyfield import almanac
from skyfield.api import Loader, Topos
from skyfield.framelib import mean_equator_and_equinox_of_date

from . import ayanamsa
from .config import EPHEMERIS_DIR, EPHEMERIS_FILE, IST, ReferenceLocation

#: Degrees covered by one nakshatra (27 equal divisions of the ecliptic).
NAKSHATRA_SPAN_DEG = 360.0 / 27.0
#: Degrees of Sun-Moon elongation covered by one tithi.
TITHI_SPAN_DEG = 12.0
#: Degrees covered by one zodiac sign.
SIGN_SPAN_DEG = 30.0

#: Bisection tolerance expressed in days (1 second).
_TOL_DAYS = 1.0 / 86400.0

_EPHEMERIS_URL = (
    "https://ssd.jpl.nasa.gov/ftp/eph/planets/bsp/de421.bsp"
)


@dataclass(frozen=True)
class SunEvents:
    """Sunrise and sunset for one civil date at the reference location."""

    day: date
    sunrise: datetime
    sunset: datetime

    @property
    def daylight(self) -> timedelta:
        return self.sunset - self.sunrise

    def daylight_fraction_time(self, fraction: float) -> datetime:
        """Instant ``fraction`` of the way through daylight (0=sunrise, 1=sunset)."""
        return self.sunrise + self.daylight * fraction


@dataclass(frozen=True)
class Ingress:
    """Instant at which the Sun enters a sidereal zodiac sign."""

    instant: datetime
    sign_index: int  # 0 = Mesha ... 11 = Meena


class Astronomy:
    """Lazily-loaded Skyfield wrapper shared by the whole pipeline."""

    def __init__(self, ephemeris_file: Path = EPHEMERIS_FILE):
        self.ephemeris_file = Path(ephemeris_file)
        if not self.ephemeris_file.exists():
            raise FileNotFoundError(
                f"ephemeris not found: {self.ephemeris_file}. "
                f"Run calendar-pipeline/tools/fetch_ephemeris.py "
                f"(expected source: {_EPHEMERIS_URL})"
            )
        loader = Loader(str(EPHEMERIS_DIR), verbose=False)
        self.ts = loader.timescale()
        self.eph = loader(self.ephemeris_file.name)
        self.earth = self.eph["earth"]
        self.sun = self.eph["sun"]
        self.moon = self.eph["moon"]
        self._topos_cache: dict[tuple, Topos] = {}

    # ------------------------------------------------------------------ #
    # Time helpers
    # ------------------------------------------------------------------ #

    def time(self, dt: datetime):
        """Scalar Skyfield time from a timezone-aware datetime."""
        if dt.tzinfo is None:
            raise ValueError("datetime must be timezone-aware")
        return self.ts.from_datetime(dt)

    def times(self, dts: list[datetime]):
        """Vectorised Skyfield time from a list of timezone-aware datetimes."""
        if not dts:
            raise ValueError("need at least one datetime")
        if any(d.tzinfo is None for d in dts):
            raise ValueError("datetimes must be timezone-aware")
        return self.ts.from_datetimes(dts)

    def topos(self, location: ReferenceLocation) -> Topos:
        key = (
            location.latitude_degrees,
            location.longitude_degrees,
            location.elevation_m,
        )
        if key not in self._topos_cache:
            self._topos_cache[key] = Topos(
                location.name,
                latitude_degrees=location.latitude_degrees,
                longitude_degrees=location.longitude_degrees,
                elevation_m=location.elevation_m,
            )
        return self._topos_cache[key]

    # ------------------------------------------------------------------ #
    # Longitudes
    # ------------------------------------------------------------------ #

    def _mean_tropical_longitude(self, body, t) -> np.ndarray:
        """Geocentric tropical longitude referred to the *mean* equinox of date.

        ``ecliptic_frame`` yields longitudes from the true equinox (nutation
        included).  The Laliri/Chitrapaksha ayanamsa is a pure precession
        quantity, so the sidereal longitude must be measured from the mean
        equinox: we obtain mean equatorial coordinates of date and rotate them
        into the mean ecliptic with the mean obliquity.  (Equivalently, and to
        < 0.01 arcsecond for the 1900-2100 range, subtract the nutation in
        longitude ``delta-psi`` from the true-equinox longitude; both were
        checked against the IMD ingress anchors.)
        """
        apparent = self.earth.at(t).observe(body).apparent()
        dec, ra, _ = apparent.frame_latlon(mean_equator_and_equinox_of_date)
        obliquity = np.atleast_1d(np.asarray(t._mean_obliquity_radians, dtype=float))
        alpha = np.deg2rad(np.asarray(ra.degrees, dtype=float))
        delta = np.deg2rad(np.asarray(dec.degrees, dtype=float))
        lam = np.arctan2(
            np.sin(alpha) * np.cos(obliquity) + np.tan(delta) * np.sin(obliquity),
            np.cos(alpha),
        )
        return np.rad2deg(lam) % 360.0

    def sun_tropical_longitude(self, t) -> np.ndarray:
        """Geocentric tropical ecliptic longitude of the Sun (mean equinox), degrees."""
        return self._mean_tropical_longitude(self.sun, t)

    def moon_tropical_longitude(self, t) -> np.ndarray:
        """Geocentric tropical ecliptic longitude of the Moon (mean equinox), degrees."""
        return self._mean_tropical_longitude(self.moon, t)

    def _ayanamsa_for(self, t) -> np.ndarray:
        return np.atleast_1d(np.asarray(ayanamsa.lahiri_ayanamsa_deg(t.tt), dtype=float))

    def sun_sidereal_longitude(self, t) -> np.ndarray:
        """Lahiri sidereal longitude of the Sun in [0, 360)."""
        return (self.sun_tropical_longitude(t) - self._ayanamsa_for(t)) % 360.0

    def moon_sidereal_longitude(self, t) -> np.ndarray:
        """Lahiri sidereal longitude of the Moon in [0, 360)."""
        return (self.moon_tropical_longitude(t) - self._ayanamsa_for(t)) % 360.0

    # ------------------------------------------------------------------ #
    # Derived panchanga values
    # ------------------------------------------------------------------ #

    def tithi_index(self, t) -> np.ndarray:
        """Tithi number 1..30 (16..30 are the Krishna paksha)."""
        elongation = (self.moon_sidereal_longitude(t) - self.sun_sidereal_longitude(t)) % 360.0
        return np.floor(elongation / TITHI_SPAN_DEG).astype(int) + 1

    def nakshatra_index(self, t) -> np.ndarray:
        """Nakshatra number 1..27 (1 = Ashwini)."""
        return np.floor(self.moon_sidereal_longitude(t) / NAKSHATRA_SPAN_DEG).astype(int) + 1

    def tithi_fraction(self, t) -> np.ndarray:
        """Position within the current tithi, [0, 1)."""
        elongation = (self.moon_sidereal_longitude(t) - self.sun_sidereal_longitude(t)) % 360.0
        return (elongation % TITHI_SPAN_DEG) / TITHI_SPAN_DEG

    # ------------------------------------------------------------------ #
    # Sunrise / sunset
    # ------------------------------------------------------------------ #

    def sunrise_sunset(
        self,
        start: date,
        end: date,
        location: ReferenceLocation,
        pad_days: int = 1,
    ) -> dict[date, SunEvents]:
        """Sunrise/sunset per civil date for ``start..end`` at ``location``.

        A one-day pad on each side makes sure every civil date in the requested
        window gets both events even though the search is in absolute time.
        """
        t0 = self.time(
            datetime(start.year, start.month, start.day, tzinfo=IST)
            - timedelta(days=pad_days)
        )
        t1 = self.time(
            datetime(end.year, end.month, end.day, tzinfo=IST)
            + timedelta(days=pad_days + 1)
        )
        f = almanac.sunrise_sunset(self.eph, self.topos(location))
        # Sunrise/sunset pairs are ~24 h apart, but at low latitudes daylight can
        # exceed 12 h, so a half-day sampling grid can land twice inside daytime
        # and miss both events.  0.4 day (9.6 h) is shorter than the shortest
        # night in the 8-24 N band covered by this project.
        f.step_days = 0.4
        t_events, values = almanac.find_discrete(t0, t1, f)
        events: dict[date, dict[str, datetime]] = {}
        for t, is_rise in zip(t_events, values):
            dt = t.utc_datetime().astimezone(IST)
            slot = events.setdefault(dt.date(), {})
            slot["sunrise" if int(is_rise) == 1 else "sunset"] = dt
        out: dict[date, SunEvents] = {}
        for day, slot in events.items():
            if "sunrise" in slot and "sunset" in slot:
                out[day] = SunEvents(day=day, sunrise=slot["sunrise"], sunset=slot["sunset"])
        missing = [
            d
            for d in (start + timedelta(days=i) for i in range((end - start).days + 1))
            if d not in out
        ]
        if missing:  # pragma: no cover - defensive
            raise RuntimeError(
                f"missing sunrise/sunset for {len(missing)} date(s): {missing[:5]}"
            )
        # Return exactly the requested civil dates; padding is an internal detail.
        return {day: events for day, events in out.items() if start <= day <= end}

    # ------------------------------------------------------------------ #
    # Boundary finding
    # ------------------------------------------------------------------ #

    def _sample(self, t0, t1, step_days: float):
        span = t1.tt - t0.tt
        count = int(span / step_days) + 2
        jds = np.linspace(t0.tt, t1.tt, count)
        return jds, self.ts.tt_jd(jds)

    @staticmethod
    def _unwrap(degrees: np.ndarray) -> np.ndarray:
        """Unwrap a modular angle series into a monotonically increasing one.

        ``np.unwrap`` expects radians and a discontinuity threshold in radians
        (default pi); passing a value in degrees here would silently disable the
        wrap correction at 360 -> 0.
        """
        return np.rad2deg(np.unwrap(np.deg2rad(np.asarray(degrees, dtype=float))))

    def _bisect_crossing(
        self,
        value_at_jd,
        lo: float,
        hi: float,
        lo_value: float,
        hi_value: float,
    ) -> float:
        """Bisect for the JD in (lo, hi) where a monotone value crosses zero."""
        if not (lo_value < 0.0 <= hi_value):  # pragma: no cover - defensive
            raise ValueError(f"bad bracket: f(lo)={lo_value} f(hi)={hi_value}")
        while (hi - lo) > _TOL_DAYS:
            mid = 0.5 * (lo + hi)
            if value_at_jd(mid) < 0.0:
                lo = mid
            else:
                hi = mid
        return 0.5 * (lo + hi)

    def _find_crossings(
        self,
        value_deg_fn,
        period_deg: float,
        start: datetime,
        end: datetime,
        step_days: float,
        label: str,
        index_modulus: int | None = None,
    ) -> list[tuple[datetime, int]]:
        """Find all crossings of ``value_deg_fn`` through multiples of ``period_deg``.

        Returns ``(instant, index)`` pairs where ``index`` is the 1-based number of
        the period that *starts* at the crossing.  For an unbounded series such as
        the Sun's longitude the index is ``bucket % 12`` (zodiac sign); for the
        modular Moon longitude and Sun-Moon elongation pass ``index_modulus``
        (27 for nakshatras, 30 for tithis) so the returned index is the tithi or
        nakshatra number that begins.
        """
        t0 = self.time(start)
        t1 = self.time(end)
        jds, tt = self._sample(t0, t1, step_days)
        raw = np.asarray(value_deg_fn(tt), dtype=float)
        unwrapped = self._unwrap(raw)
        buckets = np.floor(unwrapped / period_deg)

        results: list[tuple[datetime, int]] = []

        def make_value_fn(reference: float):
            def f(jd: float) -> float:
                scalar = float(np.atleast_1d(value_deg_fn(self.ts.tt_jd(jd)))[0])
                # Put the raw modular value on the branch nearest the bracket.
                branch = 360.0 * round((reference - scalar) / 360.0)
                return scalar + branch

            return f

        for i in range(len(buckets) - 1):
            if buckets[i + 1] <= buckets[i]:
                continue
            target = period_deg * (buckets[i] + 1)
            reference = unwrapped[i]
            f = make_value_fn(reference)
            lo = float(jds[i])
            hi = float(jds[i + 1])
            lo_value = unwrapped[i] - target
            # Re-evaluate the right edge on the same branch instead of trusting the
            # sample (a sample can land on the far side of a wrap).
            hi_value = f(hi) - target
            if hi_value < 0.0:  # pragma: no cover - defensive; step too coarse
                raise RuntimeError(f"{label}: bracket at JD {hi} did not cross")
            jd_cross = self._bisect_crossing(
                lambda jd: f(jd) - target, lo, hi, lo_value, hi_value
            )
            instant = self.ts.tt_jd(jd_cross).utc_datetime().astimezone(IST)
            new_bucket = int(buckets[i] + 1)
            if index_modulus is None:
                index = new_bucket % 12
            else:
                index = new_bucket % index_modulus + 1
            results.append((instant, index))
        results.sort(key=lambda item: item[0])
        return results

    def sun_ingresses(
        self,
        start: datetime,
        end: datetime,
        step_days: float = 2.0,
    ) -> list[Ingress]:
        """Sidereal sign ingress (sankranti) instants in ``start..end``."""
        crossings = self._find_crossings(
            self.sun_sidereal_longitude,
            SIGN_SPAN_DEG,
            start,
            end,
            step_days,
            label="sun ingress",
        )
        return [
            Ingress(instant=instant, sign_index=index)
            for instant, index in crossings
        ]

    def tithi_boundaries(self, start: datetime, end: datetime) -> list[tuple[datetime, int]]:
        """Tithi change instants; index is the tithi number that begins."""
        return self._find_crossings(
            lambda t: (self.moon_sidereal_longitude(t) - self.sun_sidereal_longitude(t)) % 360.0,
            TITHI_SPAN_DEG,
            start,
            end,
            step_days=0.4,
            label="tithi boundary",
            index_modulus=30,
        )

    def nakshatra_boundaries(self, start: datetime, end: datetime) -> list[tuple[datetime, int]]:
        """Nakshatra change instants; index is the nakshatra number that begins."""
        return self._find_crossings(
            self.moon_sidereal_longitude,
            NAKSHATRA_SPAN_DEG,
            start,
            end,
            step_days=0.4,
            label="nakshatra boundary",
            index_modulus=27,
        )


@lru_cache(maxsize=1)
def get_astronomy() -> Astronomy:
    """Process-wide singleton so the 17 MB ephemeris is opened once."""
    return Astronomy()
