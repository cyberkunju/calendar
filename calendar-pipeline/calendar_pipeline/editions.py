"""Builds the 2027 dataset for every edition described under ``content/editions/<id>/``.

The research pack is the source for names, month starts and festival dates.
Sunrise, sunset, tithi and nakshatra are calculated with the same astronomy as the
Malayalam and Gujarati pipeline. Those two editions keep their own build.

    python -m calendar_pipeline.editions [id ...]
"""
from __future__ import annotations

import json
import sys
from datetime import date, timedelta

from .astronomy import get_astronomy
from .config import CONTENT_DIR, DATASETS_DIR, ReferenceLocation
from .lunar import LunarCalendar, Panchanga
from .segments import named_day_segments

EDITIONS_DIR = CONTENT_DIR / "editions"
START, END = date(2027, 1, 1), date(2027, 12, 31)
CHAITRADI = ["Chaitra", "Vaishakha", "Jyeshtha", "Ashadha", "Shravana", "Bhadrapada",
             "Ashwin", "Kartika", "Margashirsha", "Pausha", "Magha", "Phalguna"]
CATEGORIES = {"religious", "national", "cultural"}


class EditionError(ValueError):
    pass


def _need(condition, message):
    if not condition:
        raise EditionError(message)


def _digits(value, zero):
    text = str(value)
    if not zero:
        return text
    return "".join(chr(ord(zero) + int(c)) if c.isdigit() else c for c in text)


def _lunar_index(name):
    """0..11 (Chaitra first) from whatever spelling the lunar calendar uses."""
    aliases = {"ashwina": "ashwin", "aswayuja": "ashwin", "asvina": "ashwin", "kartik": "kartika",
               "margashirsh": "margashirsha", "pausa": "pausha", "phalgun": "phalguna"}
    key = name.lower()
    key = aliases.get(key, key)
    return [m.lower() for m in CHAITRADI].index(key)


def _year_for(years, day):
    current = None
    for entry in years:
        if date.fromisoformat(entry["from"]) <= day:
            current = entry
    _need(current is not None, f"no year entry covers {day}")
    return current


def build(edition_id: str) -> dict:
    folder = EDITIONS_DIR / edition_id
    cfg = json.loads((folder / "edition.json").read_text(encoding="utf-8"))
    festivals_in = json.loads((folder / "festivals.json").read_text(encoding="utf-8"))
    _need(cfg["id"] == edition_id, "id does not match folder")

    city = cfg["city"]
    location = ReferenceLocation(city["english"], city["lat"], city["lon"], city.get("elevationM", 0.0))
    astronomy = get_astronomy()
    panchanga = Panchanga(astronomy, location, START, END, pad_days=50)

    months = cfg["months"]
    mode = months["mode"]
    if mode in ("amanta", "purnimanta"):
        _need(len(months["names"]) == 12, "months.names needs 12 [native, english] pairs, Chaitra first")
        lunar = LunarCalendar(panchanga)
        # Amanta month start days, then (for purnimanta) the day after each full moon.
    elif mode == "list":
        starts = sorted(months["starts"], key=lambda s: s["date"])
        _need(starts and date.fromisoformat(starts[0]["date"]) <= START,
              "months.starts must include the month already running on 2027-01-01")
        for a, b in zip(starts, starts[1:]):
            gap = (date.fromisoformat(b["date"]) - date.fromisoformat(a["date"])).days
            _need(1 <= gap <= 62, f"month starting {a['date']} lasts {gap} days")
        _need((END - date.fromisoformat(starts[-1]["date"])).days < 62, "month starts stop before 2027 ends")
    else:
        raise EditionError(f"unknown months.mode {mode}")

    panchang = cfg.get("panchang", True)
    if panchang:
        _need(len(cfg["tithiNames"]) == 16, "tithiNames needs 16: 1..14, Purnima, Amavasya")
        _need(len(cfg["pakshaNames"]) == 2, "pakshaNames needs [shukla, krishna]")
        _need(len(cfg["nakshatraNames"]) == 27, "nakshatraNames needs 27")

    def tithi_names(index):
        paksha = cfg["pakshaNames"][0 if index <= 15 else 1]
        name = cfg["tithiNames"][14 if index == 15 else 15 if index == 30 else (index - 1) % 15]
        return paksha, name

    # Festivals
    records, seen = [], {}
    for item in festivals_in:
        day = date.fromisoformat(item["date"])
        if not START <= day <= END:
            continue
        _need(item.get("native", "").strip() and item.get("english", "").strip(), f"festival without a name on {day}")
        _need(item.get("category", "religious") in CATEGORIES, f"bad category {item.get('category')} on {day}")
        slug = "".join(c if c.isalnum() else "-" for c in item["english"].lower()).strip("-")
        fid = f"{edition_id}-{slug}-{day.isoformat()}"
        if fid in seen:
            continue
        seen[fid] = True
        records.append({
            "id": fid, "epochDay": (day - date(1970, 1, 1)).days, "date": day.isoformat(),
            "nameNative": item["native"].strip(), "nameEnglish": item["english"].strip(),
            "category": item.get("category", "religious"), "isPublicHoliday": bool(item.get("holiday", False)),
            "descriptionNative": item.get("descNative") or None,
            "descriptionEnglish": item.get("descEnglish") or None,
            "sourceId": "research-2027", "verificationStatus": item.get("status", "calculated"),
            "priority": 100 if item.get("major") else 50, "ruleId": "RESEARCH-2027",
            "notes": item.get("note") or None, "altDate": item.get("altDate") or None,
        })
    records.sort(key=lambda r: (r["epochDay"], -r["priority"], not r["isPublicHoliday"], r["nameEnglish"]))
    _need(records, "no 2027 festivals")
    by_day: dict[int, list] = {}
    for record in records:
        by_day.setdefault(record["epochDay"], []).append(record)

    cycle = cfg.get("cycleLine")
    overrides = cfg.get("dayNumbers", {})
    zero = cfg.get("digits")
    days, day = [], START
    while day <= END:
        sunrise = panchanga.sunrise(day).replace(microsecond=0)
        sunset = panchanga.sunset(day).replace(microsecond=0)
        tithi = panchanga.tithi_at_sunrise(day)
        star = panchanga.nakshatra_at_sunrise(day)

        if mode == "list":
            position = max(i for i, s in enumerate(starts) if date.fromisoformat(s["date"]) <= day)
            entry = starts[position]
            month_native, month_english = entry["native"], entry["english"]
            month_index = entry.get("index", position % 12 + 1)
            number = (day - date.fromisoformat(entry["date"])).days + entry.get("firstDay", 1)
        else:
            lunar_month = lunar.month_for(day)
            index = _lunar_index(lunar_month.classical_name)
            adhika = lunar_month.is_adhika
            # A Krishna-paksha day belongs to the following month in the purnimanta reckoning.
            if mode == "purnimanta" and tithi > 15 and day != lunar_month.start_day:
                index = (index + 1) % 12
            month_native, month_english = months["names"][index]
            if adhika:
                month_native = f"{cfg['adhikaPrefix'][0]} {month_native}"
                month_english = f"Adhika {month_english}"
            month_index = index + 1
            # Printed lunisolar calendars number the day by the sunrise tithi; the first day of an
            # amanta month is Shukla 1 even when Pratipada touches no sunrise.
            number = 1 if day == lunar_month.start_day and tithi == 30 else tithi
        if cfg.get("dayNumber", "tithi" if mode != "list" else "sequential") == "tithi" and mode == "list":
            number = tithi
        number = overrides.get(day.isoformat(), number)

        year = _year_for(cfg["years"], day)
        tithi_mode = cfg.get("dayNumber") == "tithi" or (mode != "list" and "dayNumber" not in cfg)
        if tithi_mode:
            mark = cfg["pakshaMarks"][0 if number <= 15 else 1]
            in_paksha = number if number <= 15 else number - 15
            date_native = f"{_digits(year['number'], zero)} {month_native} {mark[0]} {_digits(in_paksha, zero)}"
            date_english = f"{month_english} {mark[1]} {in_paksha}, {year['number']}"
        else:
            date_native = f"{_digits(year['number'], zero)} {month_native} {_digits(number, zero)}"
            date_english = f"{number} {month_english} {year['number']}"

        paksha, tithi_name = tithi_names(tithi) if panchang else ([None, None], [None, None])
        if cycle:
            offset = (day - date.fromisoformat(cycle["anchorDate"])).days
            star_name = cycle["names"][(cycle["anchorIndex"] + offset) % len(cycle["names"])]
            star_index = None
        elif panchang:
            star_name, star_index = cfg["nakshatraNames"][star - 1], star
        else:
            star_name, star_index = [None, None], None
        segments = named_day_segments(day.isoweekday(), sunrise, sunset) if panchang else None
        key = (day - date(1970, 1, 1)).days
        today = by_day.get(key, [])
        iso = lambda moment: moment.replace(microsecond=0).isoformat()
        days.append({
            "epochDay": key, "date": day.isoformat(), "gregorianYear": day.year,
            "gregorianMonth": day.month, "gregorianDay": day.day, "weekdayIso": day.isoweekday(),
            "traditionalYear": year["number"], "traditionalYearLabelNative": year["native"],
            "traditionalMonthIndex": month_index, "traditionalMonthNative": month_native,
            "traditionalMonthEnglish": month_english, "traditionalDay": number,
            "traditionalDateNative": date_native, "traditionalDateEnglish": date_english,
            "pakshaNative": paksha[0], "pakshaEnglish": paksha[1],
            "tithiIndex": tithi if panchang else None,
            "tithiNative": tithi_name[0], "tithiEnglish": tithi_name[1],
            "nakshatraIndex": star_index,
            "nakshatraNative": star_name[0], "nakshatraEnglish": star_name[1],
            "sunrise": iso(sunrise), "sunset": iso(sunset),
            "rahukalamStart": iso(segments.rahukalam_start) if segments else None,
            "rahukalamEnd": iso(segments.rahukalam_end) if segments else None,
            "gulikakalamStart": iso(segments.gulikakalam_start) if segments else None,
            "gulikakalamEnd": iso(segments.gulikakalam_end) if segments else None,
            "yamagandamStart": iso(segments.yamagandam_start) if segments else None,
            "yamagandamEnd": iso(segments.yamagandam_end) if segments else None,
            "isHoliday": any(f["isPublicHoliday"] for f in today), "isFestival": bool(today),
            "festivalCount": len(today),
            "primaryFestivalNative": today[0]["nameNative"] if today else None,
            "primaryFestivalEnglish": today[0]["nameEnglish"] if today else None,
            "dataStatus": "calculated",
        })
        day += timedelta(days=1)

    return {
        "schemaVersion": 1, "datasetId": f"{edition_id}-2027.1", "region": edition_id,
        "locale": cfg["locale"], "timezone": "Asia/Kolkata",
        "referenceLocation": {"name": city["english"], "lat": city["lat"], "lon": city["lon"],
                              "elevationM": city.get("elevationM", 0.0)},
        "calendarNameNative": cfg["calendarNameNative"], "calendarNameEnglish": cfg["calendarNameEnglish"],
        "coverage": {"start": START.isoformat(), "end": END.isoformat()},
        "generatedAt": "2026-12-30T00:00:00+05:30", "generatorVersion": "editions-1",
        "verification": "calculated", "days": days, "festivals": records,
        "sources": [{"id": "research-2027", "title": "India Calendar 2027 research pack",
                     "publisher": "India Calendar", "url": "", "accessedOn": "2026-12-30",
                     "notes": "Festival and month-start dates from the 2027 research pack; "
                              "sunrise, sunset, tithi and nakshatra calculated with JPL DE421."}],
    }


def main(argv: list[str]) -> int:
    ids = argv or sorted(p.parent.name for p in EDITIONS_DIR.glob("*/edition.json"))
    failed = 0
    for edition_id in ids:
        try:
            dataset = build(edition_id)
        except Exception as error:  # report every edition, then fail
            failed += 1
            print(f"FAIL {edition_id}: {type(error).__name__}: {error}")
            continue
        out = DATASETS_DIR / edition_id / "calendar-2027.json"
        out.parent.mkdir(parents=True, exist_ok=True)
        out.write_text(json.dumps(dataset, ensure_ascii=False, separators=(",", ":")) + "\n",
                       encoding="utf-8", newline="\n")
        holidays = sum(f["isPublicHoliday"] for f in dataset["festivals"])
        print(f"ok   {edition_id}: {len(dataset['festivals'])} festivals, {holidays} holidays, "
              f"Jan 1 = {dataset['days'][0]['traditionalDateEnglish']}")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
