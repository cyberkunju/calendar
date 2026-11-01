"""Developer probe: Gujarati month starts vs tithi at sunrise (kshaya Pratipada cases)."""

from __future__ import annotations

import sys
from datetime import date
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from calendar_pipeline.context import CalendarContext  # noqa: E402


def main() -> int:
    ctx = CalendarContext("gujarati", date(2026, 1, 1), date(2028, 12, 31))
    print("start_day   index  name            adhika  tithi@sunrise  previous day tithi")
    anomalies = 0
    for start in ctx.gujarati.month_starts:
        if not (2026 <= start.start_day.year <= 2028):
            continue
        tithi = ctx.panchanga.tithi_at_sunrise(start.start_day)
        prev = ctx.panchanga.tithi_at_sunrise(start.start_day.replace(day=1)) if False else None
        flag = "" if tithi == 1 else "  <-- kshaya Pratipada"
        if tithi != 1:
            anomalies += 1
        print(
            f"{start.start_day}  {start.month_index:>2}    {start.english_name:<15} "
            f"{str(start.is_adhika):<7} {tithi:>2}{flag}   {prev}"
        )
    print(f"\nmonths whose first daylight tithi is not 1: {anomalies}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
