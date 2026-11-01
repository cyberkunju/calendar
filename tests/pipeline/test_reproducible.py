"""Reproducibility: recomputing from astronomy reproduces the committed artefacts.

This is the anti-hardcoding guard: the committed JSON must be exactly what the rule
engine produces today, and a full build must stay well under the two-minute budget.
"""

from __future__ import annotations

import time

import pytest

from calendar_pipeline.build import build_region
from conftest import COVERAGE_END, COVERAGE_START, REGIONS

#: Contract/mission runtime budget for a full two-region rebuild.
RUNTIME_BUDGET_SECONDS = 120.0


@pytest.fixture(scope="module")
def rebuilt():
    results = {}
    for region in REGIONS:
        began = time.time()
        result = build_region(region, COVERAGE_START, COVERAGE_END, write=False, validate=False)
        results[region] = (result, time.time() - began)
    return results


@pytest.mark.parametrize("region", REGIONS)
def test_rebuild_is_fast_enough(rebuilt, region):
    _, elapsed = rebuilt[region]
    assert elapsed < RUNTIME_BUDGET_SECONDS, (
        f"{region} rebuild took {elapsed:.1f}s (budget {RUNTIME_BUDGET_SECONDS:.0f}s)"
    )


@pytest.mark.parametrize("region", REGIONS)
def test_committed_days_match_fresh_computation(datasets, rebuilt, region):
    fresh = rebuilt[region][0].dataset.days
    committed = datasets[region]["days"]
    assert len(fresh) == len(committed)
    for new, old in zip(fresh, committed):
        assert new.as_dict() == old, f"{region} {old['date']} differs from fresh computation"


@pytest.mark.parametrize("region", REGIONS)
def test_committed_festivals_match_fresh_computation(datasets, rebuilt, region):
    fresh = rebuilt[region][0].dataset.festivals
    committed = datasets[region]["festivals"]
    assert [record.id for record in fresh] == [record["id"] for record in committed]
    for new, old in zip(fresh, committed):
        assert new.as_dict() == old, f"{region} {old['id']} differs from fresh computation"


@pytest.mark.parametrize("region", REGIONS)
def test_committed_sources_match_fresh_computation(datasets, rebuilt, region):
    fresh = [source.as_dict() for source in rebuilt[region][0].dataset.sources]
    committed = datasets[region]["sources"]
    assert fresh == committed


@pytest.mark.parametrize("region", REGIONS)
def test_dataset_metadata_matches_config(datasets, region):
    from calendar_pipeline.config import GENERATOR_VERSION, get_region

    region_config = get_region(region)
    dataset = datasets[region]
    assert dataset["datasetId"] == region_config.dataset_id
    assert dataset["calendarNameNative"] == region_config.calendar_name_native
    assert dataset["calendarNameEnglish"] == region_config.calendar_name_english
    assert dataset["generatorVersion"] == GENERATOR_VERSION
    assert dataset["referenceLocation"]["lat"] == region_config.location.latitude_degrees
    assert dataset["referenceLocation"]["lon"] == region_config.location.longitude_degrees
