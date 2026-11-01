"""Contract JSON schema, manifest checksum and native-script tests."""

from __future__ import annotations

import hashlib
import json
import re
from datetime import date

import pytest

from conftest import REGIONS, dataset_path

MALAYALAM_RANGE = "\u0d00-\u0d7f"
GUJARATI_RANGE = "\u0a80-\u0aff"

DATA_STATUS = {"verified", "calculated", "review-needed"}
FESTIVAL_STATUS = {"reference-verified", "calculated", "review-needed", "verified"}
CATEGORIES = {"religious", "national", "harvest", "cultural", "observance"}


@pytest.mark.parametrize("region", REGIONS)
def test_top_level_contract_keys(datasets, region):
    dataset = datasets[region]
    for key in (
        "schemaVersion",
        "datasetId",
        "region",
        "locale",
        "timezone",
        "referenceLocation",
        "calendarNameNative",
        "calendarNameEnglish",
        "coverage",
        "generatedAt",
        "generatorVersion",
        "verification",
        "days",
        "festivals",
        "sources",
    ):
        assert key in dataset, f"missing top-level key {key}"
    assert dataset["schemaVersion"] == 1
    assert dataset["region"] == region
    assert dataset["timezone"] == "Asia/Kolkata"
    assert dataset["verification"] == "calculated-and-cross-checked"
    assert dataset["datasetId"] == f"{region}-2027.2"
    assert dataset["locale"] in {"ml-IN", "gu-IN"}
    location = dataset["referenceLocation"]
    assert set(location) == {"name", "lat", "lon", "elevationM"}
    if region == "malayalam":
        assert location["name"] == "Thiruvananthapuram"
        assert dataset["locale"] == "ml-IN"
    else:
        assert location["name"] == "Ahmedabad"
        assert dataset["locale"] == "gu-IN"


@pytest.mark.parametrize("region", REGIONS)
def test_day_record_schema(datasets, region):
    optional_text = (str, type(None))
    required = {
        "epochDay": int,
        "date": str,
        "gregorianYear": int,
        "gregorianMonth": int,
        "gregorianDay": int,
        "weekdayIso": int,
        "traditionalYear": int,
        "traditionalYearLabelNative": str,
        "traditionalMonthIndex": int,
        "traditionalMonthNative": str,
        "traditionalMonthEnglish": str,
        "traditionalDay": int,
        "traditionalDateNative": str,
        "traditionalDateEnglish": str,
        # Contract marks the panchanga/festival-display fields optional; the pipeline
        # fills them whenever they are computable.
        "pakshaNative": optional_text,
        "pakshaEnglish": optional_text,
        "tithiIndex": (int, type(None)),
        "tithiNative": optional_text,
        "tithiEnglish": optional_text,
        "nakshatraIndex": (int, type(None)),
        "nakshatraNative": optional_text,
        "nakshatraEnglish": optional_text,
        "sunrise": optional_text,
        "sunset": optional_text,
        # Day-segment times (Rahukalam / Gulikakalam / Yamagandam) are always present.
        "rahukalamStart": str,
        "rahukalamEnd": str,
        "gulikakalamStart": str,
        "gulikakalamEnd": str,
        "yamagandamStart": str,
        "yamagandamEnd": str,
        "isHoliday": bool,
        "isFestival": bool,
        "festivalCount": int,
        "primaryFestivalNative": optional_text,
        "primaryFestivalEnglish": optional_text,
        "dataStatus": str,
    }
    for day in datasets[region]["days"]:
        missing = set(required) - set(day)
        assert not missing, f"{day['date']} missing {missing}"
        for key, expected_type in required.items():
            value = day[key]
            assert isinstance(value, expected_type), f"{day['date']}.{key} type"
            if expected_type is int:
                assert not isinstance(value, bool)
        assert day["dataStatus"] in DATA_STATUS
        assert 1 <= day["traditionalMonthIndex"] <= 12
        assert 1 <= day["traditionalDay"] <= 32
        assert 1 <= day["tithiIndex"] <= 30
        assert 1 <= day["nakshatraIndex"] <= 27
        assert day["sunrise"].endswith("+05:30")
        assert day["sunset"].endswith("+05:30")
        assert day["weekdayIso"] in range(1, 8)
        date.fromisoformat(day["date"])


@pytest.mark.parametrize("region", REGIONS)
def test_festival_record_schema(datasets, region):
    for festival in datasets[region]["festivals"]:
        for key in (
            "id",
            "epochDay",
            "date",
            "nameNative",
            "nameEnglish",
            "category",
            "isPublicHoliday",
            "sourceId",
            "verificationStatus",
        ):
            assert key in festival, f"{festival.get('id')} missing {key}"
        assert isinstance(festival["id"], str) and festival["id"]
        assert isinstance(festival["epochDay"], int)
        assert isinstance(festival["isPublicHoliday"], bool)
        assert festival["verificationStatus"] in FESTIVAL_STATUS
        assert festival["category"] in CATEGORIES
        assert festival["ruleId"], "contract rule 1: every festival carries a rule id"
        assert (date.fromisoformat(festival["date"]) - date(1970, 1, 1)).days == festival["epochDay"]


@pytest.mark.parametrize("region", REGIONS)
def test_source_record_schema(datasets, region):
    sources = datasets[region]["sources"]
    assert len(sources) >= 40
    ids = [source["id"] for source in sources]
    assert len(set(ids)) == len(ids)
    for source in sources:
        assert set(source) == {"id", "title", "publisher", "url", "accessedOn", "notes"}
        assert source["url"].startswith("http")
        assert re.fullmatch(r"\d{4}-\d{2}-\d{2}", source["accessedOn"])


@pytest.mark.parametrize("region", REGIONS)
def test_native_scripts_are_correct(datasets, region):
    dataset = datasets[region]
    native = MALAYALAM_RANGE if region == "malayalam" else GUJARATI_RANGE
    foreign = GUJARATI_RANGE if region == "malayalam" else MALAYALAM_RANGE
    for day in dataset["days"]:
        for key in ("traditionalMonthNative", "traditionalDateNative", "traditionalYearLabelNative"):
            value = day[key]
            assert re.search(f"[{native}]", value), f"{day['date']}.{key} lacks native script"
            assert not re.search(f"[{foreign}]", value), f"{day['date']}.{key} has foreign script"
        assert re.search(f"[{native}]", day["nakshatraNative"])
        assert re.search(f"[{native}]", day["tithiNative"])
        assert re.search(f"[{native}]", day["pakshaNative"])
    for festival in dataset["festivals"]:
        assert re.search(f"[{native}]", festival["nameNative"])


@pytest.mark.parametrize("region", REGIONS)
def test_manifest_matches_files(datasets, region):
    dataset = datasets[region]
    manifest = json.loads(dataset_path(region, "manifest.json").read_text(encoding="utf-8"))
    assert manifest["datasetId"] == dataset["datasetId"]
    assert manifest["coverage"]["days"] == len(dataset["days"])
    assert manifest["counts"]["days"] == len(dataset["days"])
    assert manifest["counts"]["festivals"] == len(dataset["festivals"])
    assert manifest["verification"] == dataset["verification"]
    assert manifest["schemaVersion"] == dataset["schemaVersion"]
    assert manifest["generatorVersion"] == dataset["generatorVersion"]
    checked = set()
    for entry in manifest["files"]:
        path = dataset_path(region, entry["path"])
        assert path.exists(), f"manifest lists missing file {entry['path']}"
        digest = hashlib.sha256(path.read_bytes()).hexdigest()
        assert digest == entry["sha256"], f"checksum mismatch for {entry['path']}"
        assert entry["bytes"] == path.stat().st_size
        checked.add(entry["path"])
    assert {"calendar-2027.json", "days.csv", "festivals.csv", "calendar-2027.sqlite"} <= checked
    assert manifest["dataStatus"] and set(manifest["dataStatus"]) <= DATA_STATUS


@pytest.mark.parametrize("region", REGIONS)
def test_csv_dumps_match_json(datasets, region):
    import csv

    dataset = datasets[region]
    with dataset_path(region, "days.csv").open(encoding="utf-8", newline="") as handle:
        rows = list(csv.DictReader(handle))
    assert len(rows) == len(dataset["days"])
    assert rows[0]["date"] == dataset["days"][0]["date"]
    assert int(rows[0]["epochDay"]) == dataset["days"][0]["epochDay"]
    assert int(rows[0]["traditionalYear"]) == dataset["days"][0]["traditionalYear"]

    with dataset_path(region, "festivals.csv").open(encoding="utf-8", newline="") as handle:
        festival_rows = list(csv.DictReader(handle))
    assert len(festival_rows) == len(dataset["festivals"])
    assert {row["id"] for row in festival_rows} == {f["id"] for f in dataset["festivals"]}
