"""Developer probe: validate the astronomy core against published anchors.

Not part of the shipped pipeline.  Run it while developing (or after changing an
ephemeris/ayanamsa convention) to see how the computed values compare with the
values recorded in ``docs/accuracy-notes.md`` and
``content/reference/malayalam-2027-month-starts.csv``::

    python calendar-pipeline/tools/probe_astronomy.py
"""

from __future__ import annotations

import sys
from datetime import date, datetime, timedelta
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from calendar_pipeline import ayanamsa  # noqa: E402
from calendar_pipeline.astronomy import get_astronomy  # noqa: E402
from calendar_pipeline.config import IST, MALAYALAM, REFERENCE_DIR  # noqa: E402

# Published Lahiri (Chitrapaksha) ayanamsa, 1 January 00:00 UT, arcsec table from
# the Swiss Ephemeris as tabulated in the project source registry.
AYANAMSA_TABLE = {
    2000: (23, 51, 26),
    2025: (24, 12, 23),
    2026: (24, 13, 13),
    2027: (24, 14, 3),
    2028: (24, 14, 54),
}

# Official / rank-B sidereal ingress anchors for 2027 (IST), from the research
# pass: IMD Rashtriya Panchang 1948 SE where official, Drik/Prokerala otherwise.
INGRESS_ANCHORS = {
    (2027, 1, 14): ("21:10", "Makara", "official IMD"),
    (2027, 2, 13): ("10:09", "Kumbha", "official IMD"),
    (2027, 3, 15): ("07:00", "Meena", "official IMD"),
    (2027, 4, 14): ("15:28", "Mesha", "official IMD"),
    (2027, 5, 15): ("12:31", "Vrishabha", "projected (IMD 2026 + 1 sidereal yr)"),
    (2027, 6, 15): ("19:02", "Mithuna", "projected"),
    (2027, 7, 17): ("05:48", "Karkata", "projected"),
    (2027, 8, 17): ("14:16", "Simha", "Drik"),
    (2027, 9, 17): ("14:02", "Kanya", "projected / Drik"),
    (2027, 10, 18): ("02:01", "Tula", "projected"),
    (2027, 11, 17): ("01:52", "Vrischika", "projected"),
    (2027, 12, 16): ("16:34", "Dhanu", "projected"),
}

SIGNS = [
    "Mesha", "Vrishabha", "Mithuna", "Karkata", "Simha", "Kanya",
    "Tula", "Vrischika", "Dhanu", "Makara", "Kumbha", "Meena",
]


def main() -> int:
    ast = get_astronomy()
    print("ephemeris:", ast.ephemeris_file)
    print("\n== Lahiri ayanamsa vs Swiss Ephemeris table ==")
    worst = 0.0
    for year, (d, m, s) in AYANAMSA_TABLE.items():
        jd = ast.time(datetime(year, 1, 1, 0, 0, tzinfo=IST)).tt
        expected = d + m / 60 + s / 3600
        actual = ayanamsa.lahiri_ayanamsa_deg(jd)
        delta_as = (actual - expected) * 3600
        worst = max(worst, abs(delta_as))
        print(
            f"  {year}: computed {actual:.6f} deg  table {expected:.6f} deg  "
            f"delta {delta_as:+.2f}\""
        )
    print(f"  worst |delta| = {worst:.2f} arcsec")

    print("\n== 2027 sidereal ingress instants (IST) ==")
    start = datetime(2026, 12, 20, tzinfo=IST)
    end = datetime(2028, 1, 10, tzinfo=IST)
    ingresses = ast.sun_ingresses(start, end)
    for ing in ingresses:
        key = (ing.instant.year, ing.instant.month, ing.instant.day)
        label = SIGNS[ing.sign_index]
        anchor = INGRESS_ANCHORS.get(key)
        stamp = ing.instant.strftime("%Y-%m-%d %H:%M:%S")
        if anchor:
            hh, mm = anchor[0].split(":")
            expected_dt = datetime(
                key[0], key[1], key[2], int(hh), int(mm), tzinfo=IST
            )
            delta_min = (ing.instant - expected_dt).total_seconds() / 60.0
            print(
                f"  {stamp}  {label:<10} anchor {anchor[0]} ({anchor[2]:<8}) "
                f"delta {delta_min:+7.1f} min"
            )
        else:
            print(f"  {stamp}  {label}")

    print("\n== Sunrise/sunset, Thiruvananthapuram ==")
    s0 = date(2027, 1, 1)
    sun = ast.sunrise_sunset(s0, date(2027, 12, 31), MALAYALAM.location)
    for probe in (date(2027, 1, 15), date(2027, 4, 15), date(2027, 8, 18), date(2027, 9, 12)):
        ev = sun[probe]
        cutoff = ev.daylight_fraction_time(0.6)
        print(
            f"  {probe}: sunrise {ev.sunrise:%H:%M:%S} sunset {ev.sunset:%H:%M:%S} "
            f"daylight {ev.daylight} 0.6-cutoff {cutoff:%H:%M:%S}"
        )

    print("\n== Panchanga at sunrise on anchor days (Thiruvananthapuram) ==")
    probes = [
        date(2027, 1, 15),
        date(2027, 2, 11),
        date(2027, 3, 6),
        date(2027, 3, 22),
        date(2027, 3, 23),
        date(2027, 4, 7),
        date(2027, 4, 15),
        date(2027, 8, 2),
        date(2027, 8, 24),
        date(2027, 8, 25),
        date(2027, 9, 4),
        date(2027, 9, 12),
        date(2027, 9, 30),
        date(2027, 10, 9),
        date(2027, 10, 10),
        date(2027, 10, 29),
        date(2027, 10, 30),
        date(2027, 12, 9),
        date(2027, 12, 27),
    ]
    t = ast.times([sun[d].sunrise for d in probes])
    tithi = ast.tithi_index(t)
    nakshatra = ast.nakshatra_index(t)
    for d, ti, na in zip(probes, tithi, nakshatra):
        print(f"  {d}: tithi {ti:>2}  nakshatra {na:>2}")

    print("\n== Malayalam month starts, rule C (0.6 daylight) ==")
    fraction = 0.6
    # Month starts depend on the cutoff within the ingress civil date.
    ayan = get_astronomy()
    for ing in ayan.sun_ingresses(
        datetime(2026, 12, 20, tzinfo=IST), datetime(2028, 1, 10, tzinfo=IST)
    ):
        d = ing.instant.date()
        if d not in sun:
            continue
        cutoff = sun[d].daylight_fraction_time(fraction)
        start_day = d if ing.instant < cutoff else d + timedelta(days=1)
        print(
            f"  ingress {SIGNS[ing.sign_index]:<10} {ing.instant:%Y-%m-%d %H:%M} "
            f"-> month 1 on {start_day}"
        )

    print("\n== Reference month-start CSV cross-check ==")
    csv_path = REFERENCE_DIR / "malayalam-2027-month-starts.csv"
    if csv_path.exists():
        import csv as _csv

        computed = []
        for ing in ayan.sun_ingresses(
            datetime(2026, 12, 20, tzinfo=IST), datetime(2028, 1, 10, tzinfo=IST)
        ):
            d = ing.instant.date()
            if d not in sun:
                continue
            cutoff = sun[d].daylight_fraction_time(fraction)
            computed.append(
                (SIGNS[ing.sign_index], d if ing.instant < cutoff else d + timedelta(days=1))
            )
        computed_map = {}
        for sign, start_day in computed:
            computed_map.setdefault(start_day.year * 100 + start_day.month, []).append(
                (sign, start_day)
            )
        rows = list(_csv.DictReader(csv_path.open(encoding="utf-8")))
        for row in rows:
            expected = date.fromisoformat(row["date_iso"])
            matched = None
            for sign, start_day in computed:
                if start_day == expected:
                    matched = (sign, start_day)
            status = "OK" if matched else "MISMATCH"
            print(
                f"  {status:<8} {expected} {row['month_native']} "
                f"({row['month_english']}) ingress {row['ingress_iso']} {row['ingress_time_ist']}"
            )
    else:
        print("  (reference CSV not present)")

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
