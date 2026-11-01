"""Astronomy core tests: ayanamsa, sidereal ingress anchors, boundaries, daylight."""

from __future__ import annotations

from datetime import date, datetime, timedelta

import pytest

from calendar_pipeline import ayanamsa
from calendar_pipeline.config import GUJARATI, IST, MALAYALAM

#: Lahiri (Chitrapaksha) ayanamsa, 1 January 00:00 UT, from the published Swiss
#: Ephemeris tabulation recorded in the project source registry.
AYANAMSA_TABLE = {
    2000: (23, 51, 26),
    2025: (24, 12, 23),
    2026: (24, 13, 13),
    2027: (24, 14, 3),
    2028: (24, 14, 54),
}

#: Official IMD Rashtriya Panchang 1948-SE sidereal ingress instants for 2027 (IST).
OFFICIAL_INGRESS_ANCHORS = {
    "2027-01-14": ("21:10", 9),  # Makara
    "2027-02-13": ("10:09", 10),  # Kumbha
    "2027-03-15": ("07:00", 11),  # Meena
    "2027-04-14": ("15:28", 0),  # Mesha
}


def test_ayanamsa_matches_published_swisseph_table(astronomy):
    worst = 0.0
    for year, (degrees, minutes, seconds) in AYANAMSA_TABLE.items():
        jd = astronomy.time(datetime(year, 1, 1, tzinfo=IST)).tt
        expected = degrees + minutes / 60 + seconds / 3600
        delta_arcsec = (ayanamsa.lahiri_ayanamsa_deg(jd) - expected) * 3600
        worst = max(worst, abs(delta_arcsec))
    assert worst < 3.0, f"Lahiri ayanamsa deviates {worst:.2f} arcsec from the published table"


def test_precession_is_monotonic_increasing():
    values = [ayanamsa.lahiri_ayanamsa_deg(jd) for jd in range(2451545, 2462500, 365)]
    assert all(b > a for a, b in zip(values, values[1:]))
    # ~50.3 arcsec/year => ~0.014 degrees/year
    deltas = [b - a for a, b in zip(values, values[1:])]
    for delta in deltas:
        assert 0.0135 < delta < 0.0145


def test_official_imd_ingress_anchors(astronomy):
    ingresses = astronomy.sun_ingresses(
        datetime(2026, 12, 20, tzinfo=IST), datetime(2027, 5, 1, tzinfo=IST)
    )
    by_sign = {}
    for ingress in ingresses:
        by_sign.setdefault(ingress.sign_index, ingress.instant)
    assert set(OFFICIAL_INGRESS_ANCHORS) == {
        instant.date().isoformat() for instant in by_sign.values()
    }
    for date_iso, (time_iso, sign_index) in OFFICIAL_INGRESS_ANCHORS.items():
        computed = by_sign[sign_index]
        expected = datetime.fromisoformat(f"{date_iso}T{time_iso}:00").replace(tzinfo=IST)
        delta = abs((computed - expected).total_seconds()) / 60.0
        assert delta <= 2.0, f"sign {sign_index} ingress {computed} vs IMD {expected} ({delta:.1f} min)"


def test_sidereal_ingress_covers_all_twelve_signs(astronomy):
    ingresses = astronomy.sun_ingresses(
        datetime(2027, 1, 1, tzinfo=IST), datetime(2028, 1, 1, tzinfo=IST)
    )
    signs = [ingress.sign_index for ingress in ingresses]
    assert sorted(signs) == list(range(12)), f"expected every sign once in 2027, got {signs}"


def test_nakshatra_boundary_matches_drik_thiruvonam(astronomy):
    """Drik publishes Thiruvonam (Shravana) 02:58 IST 12 Sep -> 06:04 IST 13 Sep 2027."""
    boundaries = astronomy.nakshatra_boundaries(
        datetime(2027, 9, 10, tzinfo=IST), datetime(2027, 9, 15, tzinfo=IST)
    )
    shravana_entries = [instant for instant, index in boundaries if index == 22]
    assert len(shravana_entries) == 1
    begins = shravana_entries[0]
    expected_begin = datetime(2027, 9, 12, 2, 58, tzinfo=IST)
    assert abs((begins - expected_begin).total_seconds()) <= 120.0

    next_boundary = min(
        instant for instant, _ in boundaries if instant > begins
    )
    expected_end = datetime(2027, 9, 13, 6, 4, tzinfo=IST)
    assert abs((next_boundary - expected_end).total_seconds()) <= 120.0


def test_tithi_boundary_matches_drik_pratipada(astronomy):
    """Drik: Pratipada begins 19:05 IST 2027-10-29, ends 17:51 IST 2027-10-30."""
    boundaries = astronomy.tithi_boundaries(
        datetime(2027, 10, 29, tzinfo=IST), datetime(2027, 10, 31, tzinfo=IST)
    )
    pratipada = [instant for instant, index in boundaries if index == 1]
    assert len(pratipada) == 1
    begins = pratipada[0]
    expected_begin = datetime(2027, 10, 29, 19, 5, tzinfo=IST)
    assert abs((begins - expected_begin).total_seconds()) <= 120.0


@pytest.mark.parametrize("location", [MALAYALAM.location, GUJARATI.location])
def test_sunrise_sunset_sanity(astronomy, location):
    events = astronomy.sunrise_sunset(date(2027, 1, 1), date(2027, 12, 31), location)
    assert len(events) == 365
    daylight_hours = []
    for day, event in events.items():
        assert event.sunrise < event.sunset
        assert event.sunrise.utcoffset() == timedelta(hours=5, minutes=30)
        assert 5 <= event.sunrise.hour <= 7
        assert 17 <= event.sunset.hour <= 19
        daylight_hours.append(event.daylight.total_seconds() / 3600)
    # Ahmedabad (23 N) has a ~13.5 h longest day; Thiruvananthapuram (8.5 N) ~12.6 h.
    assert all(10.5 < hours < 13.9 for hours in daylight_hours)
    # Longest day near the June solstice, shortest near the December solstice.
    summer = (date(2027, 6, 21) - date(2027, 1, 1)).days
    winter = (date(2027, 12, 21) - date(2027, 1, 1)).days
    assert daylight_hours[summer] > daylight_hours[winter]


def test_tithi_and_nakshatra_ranges(astronomy):
    moments = [
        datetime(2027, 1, 1, 6, 0, tzinfo=IST) + timedelta(days=offset)
        for offset in range(0, 365, 17)
    ]
    times = astronomy.times(moments)
    tithis = astronomy.tithi_index(times)
    nakshatras = astronomy.nakshatra_index(times)
    assert all(1 <= int(value) <= 30 for value in tithis)
    assert all(1 <= int(value) <= 27 for value in nakshatras)
