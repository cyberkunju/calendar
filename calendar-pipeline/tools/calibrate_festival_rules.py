"""Developer probe: calibrate festival muhurta criteria against 2027 references.

For each referenced 2027 festival row this prints the tithi and nakshatra that
prevail at the candidate muhurta windows (sunrise, midday, aparahna, pradosh,
and the nishita of the preceding/following night).  The rule parameter chosen for
each festival in :mod:`calendar_pipeline.festivals` is the window that reproduces
the 2027 cross-checked reference date; this probe is the audit trail for that
choice.

Usage::

    python calendar-pipeline/tools/calibrate_festival_rules.py
"""

from __future__ import annotations

import csv
import sys
from datetime import date, datetime, timedelta
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from calendar_pipeline.astronomy import get_astronomy  # noqa: E402
from calendar_pipeline.config import GUJARATI, IST, MALAYALAM, REFERENCE_DIR  # noqa: E402

FILES = [
    ("malayalam", "malayalam-2027-festivals.csv", MALAYALAM.location),
    ("gujarati", "gujarati-2027-festivals.csv", GUJARATI.location),
]


def main() -> int:
    ast = get_astronomy()
    for region, filename, location in FILES:
        path = REFERENCE_DIR / filename
        rows = list(csv.DictReader(path.open(encoding="utf-8")))
        days = sorted({date.fromisoformat(r["date_iso"]) for r in rows})
        start = min(days) - timedelta(days=2)
        end = max(days) + timedelta(days=2)
        sun = ast.sunrise_sunset(start, end, location)

        def tithi_at(dt: datetime) -> int:
            return int(ast.tithi_index(ast.time(dt))[0])

        def nak_at(dt: datetime) -> int:
            return int(ast.nakshatra_index(ast.time(dt))[0])

        print(f"== {region} ({len(rows)} rows) ==")
        header = (
            "date       name                                  rule                  "
            "tithi@rise mid apar pradosh nish(prev) nish(next)  nak@rise nak@nish(prev)"
        )
        print(header)
        for day in days:
            ev = sun[day]
            prev = sun[day - timedelta(days=1)]
            aparahna = ev.sunrise + (ev.sunset - ev.sunrise) * 0.7
            midday = ev.sunrise + (ev.sunset - ev.sunrise) * 0.5
            pradosh = ev.sunset + timedelta(minutes=72)
            nish_prev = prev.sunset + (ev.sunrise - prev.sunset) / 2
            nish_next = ev.sunset + (sun[day + timedelta(days=1)].sunrise - ev.sunset) / 2
            names = [
                (r["name_english"], r["rule_id"])
                for r in rows
                if date.fromisoformat(r["date_iso"]) == day
            ]
            for name, rule_id in names:
                print(
                    f"{day} {name[:36]:<36} {rule_id:<20} "
                    f"{tithi_at(ev.sunrise):>2} {tithi_at(midday):>3} {tithi_at(aparahna):>4} "
                    f"{tithi_at(pradosh):>7} {tithi_at(nish_prev):>10} {tithi_at(nish_next):>10}  "
                    f"{nak_at(ev.sunrise):>8} {nak_at(nish_prev):>12}"
                )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
