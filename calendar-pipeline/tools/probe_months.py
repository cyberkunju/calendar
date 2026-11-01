"""Developer probe: inspect amanta month table, Adhika months and month lookups."""

from __future__ import annotations

import sys
from datetime import date
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from calendar_pipeline.context import CalendarContext  # noqa: E402


def main() -> int:
    ctx = CalendarContext("gujarati", date(2026, 1, 1), date(2028, 12, 31))
    print("amanta months:")
    for month in ctx.lunar.months:
        if 2026 <= month.start_day.year <= 2028:
            print(
                f"  {month.start_day}  {month.classical_name:<14} "
                f"adhika={month.is_adhika!s:<5} "
                f"sun_sign_at_new_moon={month.sun_sign_index}"
            )
    print("\nGujarati month starts:")
    for start in ctx.gujarati.month_starts:
        if 2026 <= start.start_day.year <= 2028:
            print(
                f"  {start.start_day}  index={start.month_index:<2} "
                f"{start.english_name:<24} adhika={start.is_adhika} samvat={start.samvat_year}"
            )
    for name in ("Phalguna", "Shravana", "Ashwina"):
        for year in (2026, 2027, 2028):
            try:
                month = ctx.classical_month(name, year)
                days = ctx.lunar.days_in_month(month)
                print(f"\n{name} {year}: {days[0]}..{days[-1]} adhika={month.is_adhika}")
            except KeyError as exc:
                print(f"\n{name} {year}: MISSING ({exc})")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
