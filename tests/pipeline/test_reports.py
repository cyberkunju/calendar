"""Validation-report artifacts and independent re-validation of the committed datasets."""

from __future__ import annotations

import json

import pytest

from calendar_pipeline.config import REPORTS_DIR, get_region
from calendar_pipeline.validate import (
    load_dataset,
    validate_payload,
    validate_sqlite,
)
from conftest import REGIONS, dataset_path


@pytest.fixture(scope="module")
def report_payload() -> dict:
    path = REPORTS_DIR / "validation-report.json"
    assert path.exists(), f"missing validation report: {path}"
    return json.loads(path.read_text(encoding="utf-8"))


def test_validation_report_artifact_passes(report_payload):
    assert report_payload["passed"] is True
    datasets = report_payload["datasets"]
    assert {entry["datasetId"] for entry in datasets} == {
        "malayalam-2027.2",
        "gujarati-2027.2",
    }
    for entry in datasets:
        assert entry["checkCount"] >= 43, f"{entry['datasetId']} only {entry['checkCount']} checks"
        assert entry["failures"] == []
        check_names = {check["name"] for check in entry["checks"]}
        for required in (
            "days.coverage_count",
            "days.contiguous",
            "days.epoch_day_consistency",
            "days.day_segment_mapping",
            "days.day_segment_format",
            "days.day_segment_geometry",
            "festivals.source_referential_integrity",
            "festivals.reference_2027_coverage",
            "festivals.reference_source_urls",
            "boundaries.era_years",
            "anchors.expected_dates",
            "sqlite.row_counts",
        ):
            assert required in check_names, f"{entry['datasetId']} report missing {required}"
        if entry["datasetId"].startswith("malayalam"):
            assert "month_starts.match_reference" in check_names


def test_markdown_report_artifact_exists(report_payload):
    path = REPORTS_DIR / "validation-report.md"
    assert path.exists()
    text = path.read_text(encoding="utf-8")
    assert "FAIL" not in text
    assert "malayalam-2027.2" in text and "gujarati-2027.2" in text


@pytest.mark.parametrize("region", REGIONS)
def test_revalidate_committed_dataset(region):
    """Independent re-validation of what actually shipped (not the in-memory model)."""
    region_config = get_region(region)
    dataset = load_dataset(region_config.output_paths["json"])
    report = validate_payload(dataset, region_config.output_paths["sqlite"])
    failures = report.failures
    assert not failures, "\n".join(f"{check.name}: {check.detail}" for check in failures)


@pytest.mark.parametrize("region", REGIONS)
def test_sqlite_artifact_is_consistent(region):
    region_config = get_region(region)
    dataset = load_dataset(region_config.output_paths["json"])
    report = validate_sqlite(dataset, region_config.output_paths["sqlite"])
    assert report.passed


@pytest.mark.parametrize("region", REGIONS)
def test_manifest_lists_real_sizes(region):
    manifest = json.loads(dataset_path(region, "manifest.json").read_text(encoding="utf-8"))
    for entry in manifest["files"]:
        path = dataset_path(region, entry["path"])
        assert entry["bytes"] == path.stat().st_size
    assert manifest["notes"], "manifest must carry provenance notes"
    assert any("calculated-and-cross-checked" in note for note in manifest["notes"]) or (
        manifest["verification"] == "calculated-and-cross-checked"
    )
