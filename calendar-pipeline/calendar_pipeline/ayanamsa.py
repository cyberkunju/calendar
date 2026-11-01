"""Lahiri (Chitrapaksha) ayanamsa.

The ayanamsa is the angle between the tropical (sayana) zodiac measured from the
equinox of date and the fixed sidereal (nirayana) zodiac::

    sidereal_longitude = apparent_tropical_longitude - ayanamsa

The Lahiri / Chitrapaksha system is the one recommended by the Indian Calendar
Reform Committee (1955) and used by the Indian national ephemeris
(*Rashtriya Panchang*, IMD) and by the *Indian Astronomical Ephemeris*.

Implementation
--------------
Rather than tabulating the ayanamsa, we anchor the definition at a published
value and propagate it with the IAU 2006 accumulated general precession in
longitude.  The Lahiri ayanamsa *is* the accumulated precession of the equinox
since the sidereal zero point was fixed, so this is the definitional quantity,
not an approximation specific to this project:

    A(t) = A_ref + p_A(T_t) - p_A(T_ref)        [degrees]

where ``p_A`` is the IAU 2006 accumulated general precession in longitude
(Capitaine, Wallace & Chapront 2003):

    p_A(T) = 5028.796195 T + 1.1054348 T^2 + 0.00007964 T^3
             - 0.000023857 T^4 - 0.0000000383 T^5      [arcseconds]

``T`` is Julian centuries of TT from J2000.0.  The reference value is the
Lahiri ayanamsa on 2000-01-01 00:00 UT, 23 deg 51' 26", as tabulated from the
Swiss Ephemeris (see ``content/reference/sources.json`` id
``swisseph-lahiri-ayanamsa-table``); the same table is used as a regression
fixture in ``tests/pipeline/test_astronomy.py``.  Because the two anchor epochs
differ by only 12 hours, the ``p_A(T_ref)`` term is sub-milliarcsecond in
practice but is kept for exactness.

Accuracy: the propagated model agrees with the published Swiss Ephemeris Lahiri
table for 2025-01-01 .. 2028-01-01 to better than 2 arcseconds (asserted by the
test suite).  A 1-arcsecond ayanamsa error moves a sankranti instant by at most
about 25 seconds of time, far below the one-minute tolerance used against the
IMD ingress anchors.
"""

from __future__ import annotations

J2000_JD = 2451545.0

#: Lahiri (Chitrapaksha) ayanamsa at the reference epoch, degrees.
#: 23 deg 51' 26" as tabulated by the Swiss Ephemeris for 2000-01-01 00:00 UT.
LAHIRI_REFERENCE_DEG = 23.0 + 51.0 / 60.0 + 26.0 / 3600.0

#: Julian date (UT) of the reference epoch, 2000-01-01 00:00 UT.
LAHIRI_REFERENCE_JD = 2451544.5

#: Arcseconds per degree.
_ARCSEC_PER_DEG = 3600.0


def accumulated_general_precession_arcsec(T: float) -> float:
    """IAU 2006 accumulated general precession in longitude, arcseconds.

    ``T`` is Julian centuries of TT since J2000.0.  This is the motion of the
    mean equinox along the ecliptic, i.e. exactly the quantity that defines a
    precession-based ayanamsa.
    """
    return (
        5028.796195 * T
        + 1.1054348 * T * T
        + 0.00007964 * T**3
        - 0.000023857 * T**4
        - 0.0000000383 * T**5
    )


def centuries_since_j2000(jd: float) -> float:
    return (jd - J2000_JD) / 36525.0


def lahiri_ayanamsa_deg(jd: float) -> float:
    """Lahiri (Chitrapaksha) ayanamsa in degrees at Julian date ``jd`` (UT/TT).

    The 0.0004-day offset between the UT and TT reference epochs is irrelevant
    at the arcsecond level for the 1900-2100 range of this project (the TT-UT
    difference was about 64 s in 2000 and ayanamsa drift is ~50 arcsec/year, so
    the epoch mismatch contributes ~0.0001 arcsec).
    """
    t = centuries_since_j2000(jd)
    t_ref = centuries_since_j2000(LAHIRI_REFERENCE_JD)
    precession_delta = (
        accumulated_general_precession_arcsec(t)
        - accumulated_general_precession_arcsec(t_ref)
    )
    return LAHIRI_REFERENCE_DEG + precession_delta / _ARCSEC_PER_DEG


def to_sidereal(tropical_deg: float, jd: float) -> float:
    """Convert an apparent tropical ecliptic longitude to Lahiri sidereal."""
    return (tropical_deg - lahiri_ayanamsa_deg(jd)) % 360.0
