"""SQLite QA artifact consistency with the canonical JSON."""

from __future__ import annotations

import sqlite3

import pytest

from conftest import REGIONS, dataset_path

EXPECTED_TABLES = {"day", "festival", "source", "metadata"}


@pytest.fixture(scope="module")
def connections():
    handles = {}
    for region in REGIONS:
        path = dataset_path(region, "calendar-2027.sqlite")
        assert path.exists(), f"missing SQLite artifact {path}"
        connection = sqlite3.connect(path)
        connection.row_factory = sqlite3.Row
        handles[region] = connection
    yield handles
    for connection in handles.values():
        connection.close()


@pytest.mark.parametrize("region", REGIONS)
def test_tables_exist(connections, region):
    tables = {
        row[0]
        for row in connections[region].execute(
            "SELECT name FROM sqlite_master WHERE type='table'"
        )
    }
    assert EXPECTED_TABLES <= tables


@pytest.mark.parametrize("region", REGIONS)
def test_row_counts(connections, datasets, region):
    connection = connections[region]
    dataset = datasets[region]
    assert connection.execute("SELECT COUNT(*) FROM day").fetchone()[0] == len(dataset["days"])
    assert connection.execute("SELECT COUNT(*) FROM festival").fetchone()[0] == len(
        dataset["festivals"]
    )
    assert connection.execute("SELECT COUNT(*) FROM source").fetchone()[0] == len(
        dataset["sources"]
    )


@pytest.mark.parametrize("region", REGIONS)
def test_snake_case_columns(connections, region):
    connection = connections[region]
    day_columns = {row[1] for row in connection.execute("PRAGMA table_info(day)")}
    for column in (
        "epoch_day",
        "date",
        "traditional_year",
        "traditional_month_index",
        "traditional_day",
        "tithi_index",
        "nakshatra_index",
        "sunrise",
        "sunset",
        "rahukalam_start",
        "rahukalam_end",
        "gulikakalam_start",
        "gulikakalam_end",
        "yamagandam_start",
        "yamagandam_end",
        "data_status",
    ):
        assert column in day_columns, f"day table missing column {column}"
    festival_columns = {row[1] for row in connection.execute("PRAGMA table_info(festival)")}
    for column in ("id", "epoch_day", "name_native", "source_id", "verification_status", "rule_id"):
        assert column in festival_columns


@pytest.mark.parametrize("region", REGIONS)
def test_day_rows_match_json(connections, datasets, region):
    connection = connections[region]
    json_days = {day["epochDay"]: day for day in datasets[region]["days"]}
    rows = list(connection.execute("SELECT * FROM day"))
    assert len(rows) == len(json_days)
    for row in rows:
        expected = json_days[row["epoch_day"]]
        assert row["date"] == expected["date"]
        assert row["traditional_year"] == expected["traditionalYear"]
        assert row["traditional_month_index"] == expected["traditionalMonthIndex"]
        assert row["traditional_day"] == expected["traditionalDay"]
        assert row["tithi_index"] == expected["tithiIndex"]
        assert row["nakshatra_index"] == expected["nakshatraIndex"]
        assert row["sunrise"] == expected["sunrise"]
        assert row["sunset"] == expected["sunset"]
        assert row["rahukalam_start"] == expected["rahukalamStart"]
        assert row["rahukalam_end"] == expected["rahukalamEnd"]
        assert row["gulikakalam_start"] == expected["gulikakalamStart"]
        assert row["gulikakalam_end"] == expected["gulikakalamEnd"]
        assert row["yamagandam_start"] == expected["yamagandamStart"]
        assert row["yamagandam_end"] == expected["yamagandamEnd"]
        assert row["data_status"] == expected["dataStatus"]
        assert bool(row["is_holiday"]) == expected["isHoliday"]
        assert bool(row["is_festival"]) == expected["isFestival"]


@pytest.mark.parametrize("region", REGIONS)
def test_festival_rows_match_json(connections, datasets, region):
    connection = connections[region]
    json_festivals = {festival["id"]: festival for festival in datasets[region]["festivals"]}
    rows = list(connection.execute("SELECT * FROM festival"))
    assert len(rows) == len(json_festivals)
    for row in rows:
        expected = json_festivals[row["id"]]
        assert row["date"] == expected["date"]
        assert row["epoch_day"] == expected["epochDay"]
        assert row["name_native"] == expected["nameNative"]
        assert row["name_english"] == expected["nameEnglish"]
        assert row["category"] == expected["category"]
        assert row["source_id"] == expected["sourceId"]
        assert row["verification_status"] == expected["verificationStatus"]
        assert row["rule_id"] == expected["ruleId"]
        assert bool(row["is_public_holiday"]) == expected["isPublicHoliday"]


@pytest.mark.parametrize("region", REGIONS)
def test_metadata_table(connections, datasets, region):
    connection = connections[region]
    metadata = {row["key"]: row["value"] for row in connection.execute("SELECT * FROM metadata")}
    assert metadata["dataset_id"] == datasets[region]["datasetId"]
    assert metadata["region"] == region
    assert metadata["coverage_start"] == "2026-01-01"
    assert metadata["coverage_end"] == "2028-12-31"
    assert metadata["day_count"] == str(len(datasets[region]["days"]))
    assert metadata["verification"] == datasets[region]["verification"]
    assert metadata["schema_version"] == "1"


@pytest.mark.parametrize("region", REGIONS)
def test_sqlite_foreign_keys_resolve(connections, datasets, region):
    connection = connections[region]
    source_ids = {source["id"] for source in datasets[region]["sources"]}
    rows = connection.execute("SELECT id, source_id FROM festival").fetchall()
    for row in rows:
        assert row["source_id"] in source_ids, f"{row['id']} dangling source_id"
