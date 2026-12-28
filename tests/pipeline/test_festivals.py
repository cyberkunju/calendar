"""Festival integrity: reference authority for 2027, honesty for 2026/2028, anchors."""

from __future__ import annotations

import csv
from datetime import date

import pytest

from calendar_pipeline.anchors import (
    DISPUTED_ANCHORS,
    MALAYALAM_ANCHORS,
    GUJARATI_ANCHORS,
    anchors_for,
)
from calendar_pipeline.config import OFFICIAL_REFERENCE_UNTIL, REFERENCE_DIR
from calendar_pipeline.context import load_official_overrides
from conftest import REGIONS

STATUTORY_RULE_IDS = {"FIXED-NATIONAL", "FIXED-DATE", "EASTER-COMPUTATIO"}


def _reference_rows(region: str) -> list[dict]:
    path = REFERENCE_DIR / f"{region}-2027-festivals.csv"
    with path.open(encoding="utf-8", newline="") as handle:
        return list(csv.DictReader(handle))


def _expected_rows(region: str) -> list[dict]:
    """Reference rows with the official holiday list corrections applied."""
    overrides = {o.name_english: o for o in load_official_overrides(region) if o.year == 2027}
    rows = _reference_rows(region)
    for row in rows:
        override = overrides.get(row["name_english"])
        if override is None:
            continue
        if override.day is not None:
            row["date_iso"] = override.day.isoformat()
        if override.is_public_holiday is not None:
            row["is_public_holiday"] = str(override.is_public_holiday).lower()
        if override.verification_status is not None:
            row["verification_status"] = override.verification_status
        row["official_source_id"] = override.source_id
    return rows


def _normalise(url: str) -> str:
    return url.split("#", 1)[0].split("?", 1)[0].rstrip("/").lower()


@pytest.mark.parametrize("region", REGIONS)
def test_every_reference_2027_row_is_present(datasets, region):
    rows = _expected_rows(region)
    assert len(rows) >= 25
    festivals = datasets[region]["festivals"]
    by_date: dict[str, list[dict]] = {}
    for festival in festivals:
        by_date.setdefault(festival["date"], []).append(festival)
    for row in rows:
        candidates = by_date.get(row["date_iso"], [])
        match = [
            festival
            for festival in candidates
            if festival["nameEnglish"] == row["name_english"]
            or festival["nameNative"] == row["name_native"]
        ]
        assert match, f"{region}: reference row {row['date_iso']} {row['name_english']} missing"
        festival = match[0]
        assert festival["category"] == row["category"]
        assert festival["isPublicHoliday"] == (
            row["is_public_holiday"].strip().lower() == "true"
        )
        assert festival["verificationStatus"] == row["verification_status"]
        assert festival["nameNative"] == row["name_native"], (
            f"{row['date_iso']} native name changed: {festival['nameNative']!r} != {row['name_native']!r}"
        )


@pytest.mark.parametrize("region", REGIONS)
def test_reference_source_ids_point_at_the_reference_urls(datasets, region):
    sources = {source["id"]: source["url"] for source in datasets[region]["sources"]}
    by_date_name: dict[tuple[str, str], dict] = {}
    by_date_native: dict[tuple[str, str], dict] = {}
    for festival in datasets[region]["festivals"]:
        by_date_name[(festival["date"], festival["nameEnglish"])] = festival
        by_date_native[(festival["date"], festival["nameNative"])] = festival
    for row in _expected_rows(region):
        festival = by_date_name.get((row["date_iso"], row["name_english"])) or by_date_native.get(
            (row["date_iso"], row["name_native"])
        )
        assert festival is not None
        if row.get("official_source_id"):
            assert festival["sourceId"] == row["official_source_id"]
            continue
        cited = {_normalise(part.strip()) for part in row["source_url"].split(";") if part.strip()}
        assert _normalise(sources[festival["sourceId"]]) in cited, (
            f"{row['name_english']}: sourceId {festival['sourceId']} not cited by the CSV"
        )


@pytest.mark.parametrize("region", REGIONS)
def test_anchor_dates_present(datasets, region):
    anchors = anchors_for(region)
    by_date: dict[str, list[dict]] = {}
    for festival in datasets[region]["festivals"]:
        by_date.setdefault(festival["date"], []).append(festival)
    missing = []
    for date_iso, fragment in anchors.items():
        if not any(
            fragment.lower() in festival["nameEnglish"].lower()
            for festival in by_date.get(date_iso, [])
        ):
            missing.append(f"{date_iso} {fragment}")
    assert not missing, f"missing anchors: {missing}"


@pytest.mark.parametrize("region", REGIONS)
def test_disputed_anchors_remain_review_needed(datasets, region):
    relevant = {
        date_iso: message
        for date_iso, message in DISPUTED_ANCHORS.items()
        if (
            (region == "malayalam" and date_iso in {"2027-08-18", "2027-04-15", "2027-10-28"})
            or (region == "gujarati" and date_iso in {"2027-01-14", "2027-10-09"})
        )
    }
    for date_iso in relevant:
        festivals = [
            festival
            for festival in datasets[region]["festivals"]
            if festival["date"] == date_iso
        ]
        assert any(
            festival["verificationStatus"] == "review-needed" for festival in festivals
        ), f"{region} {date_iso} should carry a review-needed festival ({relevant[date_iso]})"


@pytest.mark.parametrize("region", REGIONS)
def test_source_referential_integrity(datasets, region):
    source_ids = {source["id"] for source in datasets[region]["sources"]}
    for festival in datasets[region]["festivals"]:
        assert festival["sourceId"] in source_ids, f"{festival['id']} has unknown sourceId"


@pytest.mark.parametrize("region", REGIONS)
def test_days_flags_match_festivals(datasets, region):
    counts: dict[int, int] = {}
    holidays: dict[int, bool] = {}
    for festival in datasets[region]["festivals"]:
        counts[festival["epochDay"]] = counts.get(festival["epochDay"], 0) + 1
        holidays[festival["epochDay"]] = holidays.get(festival["epochDay"], False) or festival[
            "isPublicHoliday"
        ]
    for day in datasets[region]["days"]:
        assert day["festivalCount"] == counts.get(day["epochDay"], 0)
        assert day["isFestival"] == (day["festivalCount"] > 0)
        assert day["isHoliday"] == holidays.get(day["epochDay"], False)
        if day["festivalCount"] == 0:
            assert day["primaryFestivalEnglish"] is None
        else:
            assert day["primaryFestivalEnglish"]


@pytest.mark.parametrize("region", REGIONS)
def test_2026_and_2028_are_honestly_labelled(datasets, region):
    """No 2026/2028 festival may claim external verification.

    Those years are rule-generated; the cited 2027 authorities (IMD Saka 1948 SE
    covers 2026-03-22..2027-04-20, CalendarLabs is a 2027 page) do not cover them.
    Even fixed statutory dates are labelled ``calculated`` from their rule.
    """
    for festival in datasets[region]["festivals"]:
        year = date.fromisoformat(festival["date"]).year
        if year == 2027:
            continue
        assert festival["verificationStatus"] in {"calculated", "review-needed"}, (
            f"{festival['id']} claims {festival['verificationStatus']} without a reference"
        )


@pytest.mark.parametrize("region", REGIONS)
def test_day_status_is_the_weakest_component(datasets, region):
    """A day is verified only when every festival on it is reference-verified."""
    by_day: dict[int, list[dict]] = {}
    for festival in datasets[region]["festivals"]:
        by_day.setdefault(festival["epochDay"], []).append(festival)
    for day in datasets[region]["days"]:
        components = by_day.get(day["epochDay"], [])
        statuses = {f["verificationStatus"] for f in components}
        if not components:
            expected = "calculated"
        elif "review-needed" in statuses:
            expected = "review-needed"
        elif "calculated" in statuses:
            expected = "calculated"
        else:
            expected = "verified"
        assert day["dataStatus"] == expected, (
            f"{region} {day['date']}: dataStatus {day['dataStatus']} but components {statuses}"
        )


@pytest.mark.parametrize("region", REGIONS)
def test_every_review_needed_festival_has_notes(datasets, region):
    """Every review-needed row across all years must explain the conflict."""
    for festival in datasets[region]["festivals"]:
        if festival["verificationStatus"] == "review-needed":
            note = (festival.get("notes") or "").strip()
            assert note, f"{festival['id']} is review-needed without conflict notes"


@pytest.mark.parametrize("region", REGIONS)
def test_every_moon_sighting_festival_has_sighting_note(datasets, region):
    """Every moon-sighting observance (including 2027) must note sighting dependence."""
    for festival in datasets[region]["festivals"]:
        if festival["ruleId"] == "MOON-SIGHTING":
            desc = (festival.get("descriptionEnglish") or "").lower()
            assert "sighting" in desc, (
                f"{festival['id']} (MOON-SIGHTING) lacks a moon-sighting description"
            )


@pytest.mark.parametrize("region", REGIONS)
def test_primary_festival_prefers_regional_major(datasets, region):
    """Onam 2026 and Vishu must be the grid label, not the alphabetically first name."""
    by_date = {d["date"]: d for d in datasets[region]["days"]}
    if region == "malayalam":
        assert "Thiruvonam" in by_date["2026-08-26"]["primaryFestivalEnglish"]
        assert "Vishu" in by_date["2026-04-15"]["primaryFestivalEnglish"]
        assert "Vishu" in by_date["2028-04-14"]["primaryFestivalEnglish"]
    # National days still lead over a co-occurring religious observance.
    assert "Independence Day" in by_date["2027-08-15"]["primaryFestivalEnglish"]


@pytest.mark.parametrize("region", REGIONS)
def test_moon_sighting_never_claims_verification_outside_official_coverage(datasets, region):
    for festival in datasets[region]["festivals"]:
        if festival["ruleId"] != "MOON-SIGHTING":
            continue
        if festival["verificationStatus"] == "reference-verified":
            assert date.fromisoformat(festival["date"]) <= OFFICIAL_REFERENCE_UNTIL
        else:
            assert festival["verificationStatus"] == "calculated"


@pytest.mark.parametrize("region", REGIONS)
def test_every_festival_has_rule_and_source(datasets, region):
    for festival in datasets[region]["festivals"]:
        assert festival["ruleId"], f"{festival['id']} lacks a rule id"
        assert festival["sourceId"], f"{festival['id']} lacks a source id"
        assert festival["nameEnglish"] and festival["nameNative"]


@pytest.mark.parametrize("region", REGIONS)
def test_festival_ids_are_stable_and_unique(datasets, region):
    ids = [festival["id"] for festival in datasets[region]["festivals"]]
    assert len(ids) == len(set(ids))
    for festival in datasets[region]["festivals"]:
        year = date.fromisoformat(festival["date"]).year
        assert festival["id"].endswith(str(year)), (
            f"{festival['id']} should be year-scoped"
        )


def test_malayalam_2027_expected_count(datasets):
    reference = len(_reference_rows("malayalam"))
    festivals_2027 = [
        festival
        for festival in datasets["malayalam"]["festivals"]
        if festival["date"].startswith("2027-")
    ]
    # 25 reference rows + Gandhi Jayanti added as a fixed statutory national holiday.
    assert len(festivals_2027) == reference + 1


def test_gujarati_2027_expected_count(datasets):
    reference = len(_reference_rows("gujarati"))
    festivals_2027 = [
        festival
        for festival in datasets["gujarati"]["festivals"]
        if festival["date"].startswith("2027-")
    ]
    assert len(festivals_2027) == reference


def test_independent_onam_and_ashtami_rohini_distinction(datasets):
    """Kerala keeps Ashtami Rohini (Aug 24) and Janmashtami (Aug 25) separate."""
    festivals = {
        festival["nameEnglish"]: festival
        for festival in datasets["malayalam"]["festivals"]
        if festival["date"].startswith("2027-")
    }
    assert festivals["Ashtami Rohini (Kerala Sri Krishna Jayanthi)"]["date"] == "2027-08-24"
    assert festivals["Krishna Janmashtami"]["date"] == "2027-08-25"


def test_regional_dussehra_is_not_cross_filled(datasets):
    """Gujarat Dussehra 9 Oct; Kerala Vijayadashami 10 Oct - never merged."""
    gujarati = {
        festival["nameEnglish"]: festival["date"]
        for festival in datasets["gujarati"]["festivals"]
        if festival["date"].startswith("2027-")
    }
    malayalam = {
        festival["nameEnglish"]: festival["date"]
        for festival in datasets["malayalam"]["festivals"]
        if festival["date"].startswith("2027-")
    }
    assert gujarati["Dussehra (Vijayadashami)"] == "2027-10-09"
    assert malayalam["Vijayadashami (Vidyarambham)"] == "2027-10-10"


@pytest.mark.parametrize("region", REGIONS)
def test_no_festival_outside_coverage(datasets, region):
    dataset = datasets[region]
    start = date.fromisoformat(dataset["coverage"]["start"])
    end = date.fromisoformat(dataset["coverage"]["end"])
    for festival in dataset["festivals"]:
        assert start <= date.fromisoformat(festival["date"]) <= end


@pytest.mark.parametrize("region", REGIONS)
def test_anchor_tables_are_non_trivial(region):
    table = MALAYALAM_ANCHORS if region == "malayalam" else GUJARATI_ANCHORS
    assert len(table) >= 20
    for date_iso in table:
        assert date.fromisoformat(date_iso).year == 2027
