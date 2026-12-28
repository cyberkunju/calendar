"""Regression tests for festival rules, official holiday lists, altDate and descriptions.

Expected values are transcribed from the state notifications:

* Gujarat 2026: GS/22/2025/JSR/2025/509/GH, 27 November 2025
* Kerala 2026: G.O.(P) No. 14/2025/GAD, 31 October 2025
* Gujarat 2027: GS/34/2026/GAD/PBH/e-file/1/2026/4611, 4 November 2026
* Kerala 2027: G.O.(P) No. 22/2026/GAD, 1 October 2026
"""

from __future__ import annotations

import re

import pytest
from calendar_pipeline.build import build_region
from calendar_pipeline.config import get_region
from calendar_pipeline.context import load_official_overrides
from calendar_pipeline.festivals import generate_year
from calendar_pipeline.output import preserve_generated_at, write_sqlite

from conftest import COVERAGE_END, COVERAGE_START, REGIONS

NATIVE = {"malayalam": "[\u0d00-\u0d7f]", "gujarati": "[\u0a80-\u0aff]"}

#: (rule key, year) -> date the rule engine alone must produce
RULE_DATES = {
    "gujarati": {
        ("ram-navami", 2026): "2026-03-26",
        ("ram-navami", 2027): "2027-04-15",
        ("ram-navami", 2028): "2028-04-03",
        ("chaitra-navratri-begins", 2026): "2026-03-19",
        ("chaitra-navratri-begins", 2027): "2027-04-07",
        ("chaitra-navratri-begins", 2028): "2028-03-27",
        ("ganesh-chaturthi", 2026): "2026-09-14",
        ("ganesh-chaturthi", 2027): "2027-09-04",
        ("ganesh-chaturthi", 2028): "2028-08-23",
        ("shardiya-navratri-begins", 2026): "2026-10-11",
        ("shardiya-navratri-begins", 2027): "2027-09-30",
        ("shardiya-navratri-begins", 2028): "2028-09-19",
        ("durga-ashtami", 2026): "2026-10-19",
        ("durga-ashtami", 2027): "2027-10-07",
        ("durga-ashtami", 2028): "2028-09-26",
    },
    "malayalam": {
        ("vishu", 2026): "2026-04-15",
        ("vishu", 2027): "2027-04-15",
        ("vishu", 2028): "2028-04-14",
        ("makaravilakku", 2026): "2026-01-14",
        ("makaravilakku", 2027): "2027-01-15",
        ("makaravilakku", 2028): "2028-01-15",
        ("kerala-vinayaka-chaturthi", 2026): "2026-09-14",
        ("kerala-vinayaka-chaturthi", 2027): "2027-09-04",
        ("kerala-vinayaka-chaturthi", 2028): "2028-08-23",
    },
}

#: festival id -> (date, isPublicHoliday) as notified by the state lists.  Rows the
#: lists name only as falling on a Sunday or second Saturday count as holidays.
OFFICIAL = {
    "gujarati": {
        "gu-uttarayan-makar-sankranti-2026": ("2026-01-14", True),
        "gu-republic-day-2026": ("2026-01-26", True),
        "gu-maha-shivaratri-2026": ("2026-02-15", True),
        "gu-holi-dhuleti-2026": ("2026-03-04", True),
        "gu-ramzan-id-ramazan-idul-fitr-2026": ("2026-03-21", True),
        "gu-ram-navami-2026": ("2026-03-26", True),
        "gu-good-friday-2026": ("2026-04-03", True),
        "gu-dr-b-r-ambedkar-jayanti-2026": ("2026-04-14", True),
        "gu-bakrid-id-ul-adha-2026": ("2026-05-27", True),
        "gu-independence-day-2026": ("2026-08-15", True),
        "gu-milad-un-nabi-2026": ("2026-08-26", True),
        "gu-raksha-bandhan-2026": ("2026-08-28", True),
        "gu-janmashtami-2026": ("2026-09-04", True),
        "gu-gandhi-jayanti-2026": ("2026-10-02", True),
        "gu-dussehra-vijayadashami-2026": ("2026-10-20", True),
        "gu-diwali-lakshmi-puja-2026": ("2026-11-08", True),
        "gu-bestu-varas-gujarati-new-year-2026": ("2026-11-10", True),
        "gu-bhai-beej-2026": ("2026-11-11", True),
        "gu-christmas-2026": ("2026-12-25", True),
        "gu-uttarayan-makar-sankranti-2027": ("2027-01-14", True),
        "gu-vasi-uttarayan-2027": ("2027-01-15", False),
        "gu-republic-day-2027": ("2027-01-26", True),
        "gu-maha-shivaratri-2027": ("2027-03-06", True),
        "gu-ramzan-id-id-ul-fitr-2027": ("2027-03-10", True),
        "gu-holi-dhuleti-2027": ("2027-03-23", True),
        "gu-good-friday-2027": ("2027-03-26", True),
        "gu-dr-b-r-ambedkar-jayanti-2027": ("2027-04-14", True),
        "gu-ram-navami-2027": ("2027-04-15", True),
        "gu-bakrid-id-ul-adha-2027": ("2027-05-17", True),
        "gu-independence-day-2027": ("2027-08-15", True),
        "gu-milad-un-nabi-2027": ("2027-08-15", True),
        "gu-raksha-bandhan-2027": ("2027-08-17", True),
        "gu-janmashtami-2027": ("2027-08-25", True),
        "gu-gandhi-jayanti-2027": ("2027-10-02", True),
        "gu-dussehra-vijayadashami-2027": ("2027-10-09", True),
        "gu-diwali-lakshmi-puja-2027": ("2027-10-29", True),
        "gu-bestu-varas-gujarati-new-year-2027": ("2027-10-30", True),
        "gu-bhai-beej-2027": ("2027-10-31", True),
        "gu-christmas-2027": ("2027-12-25", True),
    },
    "malayalam": {
        "ml-republic-day-2026": ("2026-01-26", True),
        "ml-maha-shivaratri-2026": ("2026-02-15", True),
        "ml-id-ul-fitr-2026": ("2026-03-20", True),
        "ml-good-friday-2026": ("2026-04-03", True),
        "ml-easter-sunday-2026": ("2026-04-05", True),
        "ml-ambedkar-jayanti-2026": ("2026-04-14", True),
        "ml-vishu-2026": ("2026-04-15", True),
        "ml-may-day-2026": ("2026-05-01", True),
        "ml-bakrid-id-ul-adha-2026": ("2026-05-27", True),
        "ml-karkidaka-vavu-2026": ("2026-08-12", True),
        "ml-independence-day-2026": ("2026-08-15", True),
        "ml-first-onam-2026": ("2026-08-25", True),
        "ml-milad-un-nabi-2026": ("2026-08-25", True),
        "ml-thiruvonam-onam-2026": ("2026-08-26", True),
        "ml-krishna-janmashtami-2026": ("2026-09-04", True),
        "ml-gandhi-jayanti-2026": ("2026-10-02", True),
        "ml-mahanavami-2026": ("2026-10-20", True),
        "ml-vijayadashami-vidyarambham-2026": ("2026-10-21", True),
        "ml-deepavali-kerala-2026": ("2026-11-08", True),
        "ml-christmas-2026": ("2026-12-25", True),
        "ml-republic-day-2027": ("2027-01-26", True),
        "ml-maha-shivaratri-2027": ("2027-03-06", True),
        "ml-id-ul-fitr-2027": ("2027-03-10", True),
        "ml-good-friday-2027": ("2027-03-26", True),
        "ml-easter-sunday-2027": ("2027-03-28", True),
        "ml-ambedkar-jayanti-2027": ("2027-04-14", True),
        "ml-vishu-2027": ("2027-04-15", True),
        "ml-may-day-2027": ("2027-05-01", True),
        "ml-bakrid-id-ul-adha-2027": ("2027-05-17", True),
        "ml-karkidaka-vavu-2027": ("2027-08-02", True),
        "ml-milad-un-nabi-2027": ("2027-08-14", True),
        "ml-independence-day-2027": ("2027-08-15", True),
        "ml-ashtami-rohini-kerala-sri-krishna-jayanthi-2027": ("2027-08-24", True),
        "ml-first-onam-uthradam-2027": ("2027-09-11", True),
        "ml-thiruvonam-onam-2027": ("2027-09-12", True),
        "ml-gandhi-jayanti-2027": ("2027-10-02", True),
        "ml-mahanavami-2027": ("2027-10-09", True),
        "ml-vijayadashami-vidyarambham-2027": ("2027-10-10", True),
        "ml-deepavali-kerala-2027": ("2027-10-28", True),
        "ml-christmas-2027": ("2027-12-25", True),
    },
}

#: every row that carries an alternative date
ALT_DATES = {
    "gujarati": {
        "gu-dussehra-vijayadashami-2026": "2026-10-21",
        "gu-dhanteras-2026": "2026-11-07",
        "gu-kali-chaudas-roop-chaudas-naraka-chaturdashi-2026": "2026-11-08",
        "gu-uttarayan-makar-sankranti-2027": "2027-01-15",
        "gu-dussehra-vijayadashami-2027": "2027-10-10",
        "gu-dev-diwali-2027": "2027-11-14",
        "gu-dussehra-vijayadashami-2028": "2028-09-28",
    },
    "malayalam": {
        "ml-vishu-2026": "2026-04-14",
        "ml-vishu-2027": "2027-04-14",
        "ml-chingam-1-malayalam-new-year-2027": "2027-08-17",
        "ml-deepavali-kerala-2027": "2027-10-29",
    },
}


def _by_id(dataset: dict) -> dict[str, dict]:
    return {festival["id"]: festival for festival in dataset["festivals"]}


@pytest.mark.parametrize("region", REGIONS)
def test_rule_engine_dates(contexts, region):
    """The rules themselves give these dates; no override or reference is involved."""
    years = {year for _, year in RULE_DATES[region]}
    produced = {
        (instance.key, year): instance.day.isoformat()
        for year in years
        for instance in generate_year(contexts[region], year)
    }
    assert {key: produced.get(key) for key in RULE_DATES[region]} == RULE_DATES[region]


@pytest.mark.parametrize("year", (2026, 2027, 2028))
def test_navratri_starts_on_day_one_of_its_month(datasets, year):
    days = {day["date"]: day for day in datasets["gujarati"]["days"]}
    festivals = _by_id(datasets["gujarati"])
    for key, month in (("chaitra-navratri-begins", "Chaitra"), ("shardiya-navratri-begins", "Aso")):
        day = days[festivals[f"gu-{key}-{year}"]["date"]]
        assert (day["traditionalMonthEnglish"], day["traditionalDay"]) == (month, 1)


@pytest.mark.parametrize("region", REGIONS)
def test_official_holiday_list_dates_and_flags(datasets, region):
    festivals = _by_id(datasets[region])
    actual = {
        fid: (festivals[fid]["date"], festivals[fid]["isPublicHoliday"])
        for fid in OFFICIAL[region]
    }
    assert actual == OFFICIAL[region]


@pytest.mark.parametrize("region", REGIONS)
def test_overrides_cite_a_recorded_official_source(datasets, region):
    sources = {source["id"] for source in datasets[region]["sources"]}
    overrides = load_official_overrides(region)
    assert overrides
    for override in overrides:
        if override.day is not None or override.is_public_holiday is not None:
            assert override.source_id in sources, override.name_english
        assert override.notes, override.name_english


@pytest.mark.parametrize("region", REGIONS)
def test_alt_dates(datasets, region):
    for festival in datasets[region]["festivals"]:
        assert "altDate" in festival
        if festival["altDate"] is not None:
            assert festival["verificationStatus"] == "review-needed", festival["id"]
            assert festival["altDate"] != festival["date"], festival["id"]
        if festival["ruleId"] == "MOON-SIGHTING":
            assert festival["altDate"] is None, festival["id"]
    actual = {f["id"]: f["altDate"] for f in datasets[region]["festivals"] if f["altDate"]}
    assert actual == ALT_DATES[region]


@pytest.mark.parametrize("region", REGIONS)
def test_descriptions_are_bilingual_and_plain(datasets, region):
    jargon = re.compile(r"(?i)conflict|computus|arithmetic|hijri|shawwal|\brule\b|\brank\b")
    rule_code = re.compile(r"\b[A-Z]{2,}-[A-Z]{2,}")
    for festival in datasets[region]["festivals"]:
        english = festival["descriptionEnglish"]
        if not english:
            continue
        native = festival["descriptionNative"]
        assert native and re.search(NATIVE[region], native), festival["id"]
        assert not re.search("[A-Za-z]", native), festival["id"]
        assert not jargon.search(english), festival["id"]
        assert not rule_code.search(english), festival["id"]


def test_rows_for_one_festival_share_a_description_across_years(datasets):
    """2027 rows come from the reference CSV; they must still be described."""
    festivals = _by_id(datasets["malayalam"])
    assert festivals["ml-chingam-1-malayalam-new-year-2027"]["descriptionNative"] == (
        festivals["ml-chingam-1-2026"]["descriptionNative"]
    )
    assert festivals["ml-first-onam-uthradam-2027"]["descriptionNative"] == (
        festivals["ml-first-onam-2026"]["descriptionNative"]
    )


@pytest.mark.parametrize("region", REGIONS)
def test_unchanged_rebuild_keeps_generated_at_and_sqlite_bytes(datasets, tmp_path, region):
    result = build_region(region, COVERAGE_START, COVERAGE_END, write=False, validate=False)
    kept = preserve_generated_at(result.dataset, get_region(region).output_paths["json"])
    assert kept.generated_at == datasets[region]["generatedAt"]

    path = write_sqlite(kept, tmp_path / "calendar.sqlite")
    first = (path.read_bytes(), path.stat().st_mtime_ns)
    write_sqlite(kept, path)
    assert (path.read_bytes(), path.stat().st_mtime_ns) == first
    assert not list(tmp_path.glob("*.tmp"))
