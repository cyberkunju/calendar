"""Developer probe: print selected day/festival records from the built datasets."""

from __future__ import annotations

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]

PROBES = {
    "malayalam": ["2026-01-01", "2027-01-15", "2027-08-18", "2027-10-29", "2028-12-31"],
    "gujarati": ["2026-01-01", "2027-01-01", "2027-10-30", "2027-11-13", "2028-12-31"],
}


def main() -> int:
    for region, dates in PROBES.items():
        dataset = json.loads(
            (ROOT / "content" / "datasets" / region / "calendar-2027.json").read_text(encoding="utf-8")
        )
        by_date = {day["date"]: day for day in dataset["days"]}
        print(f"== {region} ({dataset['datasetId']}, verification={dataset['verification']})")
        for day_iso in dates:
            day = by_date[day_iso]
            print(
                f"  {day_iso} wd={day['weekdayIso']} "
                f"T={day['traditionalDateNative']} ({day['traditionalDateEnglish']}) "
                f"tithi={day['tithiNative']}/{day['tithiEnglish']} "
                f"nak={day['nakshatraNative']}/{day['nakshatraEnglish']} "
                f"sun={day['sunrise']}..{day['sunset']} "
                f"status={day['dataStatus']} fest={day['primaryFestivalEnglish']}"
            )
        print("  festivals in 2027:")
        for festival in dataset["festivals"]:
            if festival["date"].startswith("2027-"):
                print(
                    f"    {festival['date']} {festival['id']:<44} "
                    f"{festival['nameEnglish']:<46} {festival['verificationStatus']:<18} "
                    f"{festival['sourceId']}"
                )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
