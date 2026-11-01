"""Developer probe: print generated festivals and reference findings per region."""

from __future__ import annotations

import sys
import time
from datetime import date
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from calendar_pipeline.context import CalendarContext
from calendar_pipeline.festivals import build_festivals, generate_year


def main() -> int:
    start, end = date(2026, 1, 1), date(2028, 12, 31)
    for region in ("malayalam", "gujarati"):
        began = time.time()
        ctx = CalendarContext(region, start, end)
        print(f"== {region} (context {time.time() - began:.1f}s)")
        for year in (2026, 2027, 2028):
            generated = generate_year(ctx, year)
            entries = ", ".join(
                f"{item.day:%m-%d} {item.name_english}" for item in generated
            )
            print(f"  {year} ({len(generated)}): {entries}")
        instances, findings = build_festivals(ctx, start, end)
        print(f"  final instances: {len(instances)}")
        for finding in findings:
            print(f"  [{finding.severity}] {finding.code}: {finding.message}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
