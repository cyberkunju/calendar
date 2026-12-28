"""Build orchestration: region context -> dataset -> artefacts -> validation."""

from __future__ import annotations

import json
import time
from dataclasses import dataclass
from datetime import date
from pathlib import Path

from .anchors import anchors_for
from .config import (
    DATASET_VERIFICATION,
    DEFAULT_COVERAGE_END,
    DEFAULT_COVERAGE_START,
    REPORTS_DIR,
    RegionConfig,
    get_region,
)
from .context import CalendarContext
from .festivals import Finding, build_festivals
from .model import Dataset, build_day_records, build_festival_records
from .output import generated_at_now, preserve_generated_at, write_all
from .sources import all_sources
from .validate import ValidationReport, validate_payload, write_reports

#: Honest provenance notes repeated in every manifest.
BASE_NOTES = (
    "Dates are computed from JPL DE421 via Skyfield with the Lahiri/Chitrapaksha "
    "ayanamsa (IAU 2006 precession anchored on the published 2000.0 value); no "
    "calendar date is hard-coded.",
    "Official Indian government panchang data (Rashtriya Panchang, Saka 1948) covers "
    "only 2026-03-22..2027-04-20, so the dataset verification is "
    "'calculated-and-cross-checked' rather than 'reference-verified'.",
    "2027 festival dates and their verification statuses are copied from the "
    "researched reference CSVs in content/reference/; 2026 and 2028 festival dates "
    "are produced by the same rules and are labelled calculated or review-needed.",
    "Where an official Gujarat or Kerala holiday list for 2026 or 2027 differs from "
    "the calculated or researched value, the list is applied from "
    "content/reference/official-holiday-overrides.csv.",
    "Sunrise/sunset, tithi, nakshatra and month boundaries are calculated for the "
    "regional reference location only and will differ elsewhere; the app must label "
    "them accordingly.",
    "Native-script orthography is standard printed-calendar usage but has not been "
    "signed off by a native reviewer.",
    "The Gujarati amanta calendar marks the 2026 intercalary month (Adhika Jeth, "
    "2026-05-17..2026-06-15) in the month name; festival rules anchor on the regular "
    "(Nija) month, so Adhika-month festival duplications are not generated.",
    "rahukalam*/gulikakalam*/yamagandam* are the 8 equal divisions of the local "
    "sunrise-to-sunset day selected by the classical weekday cycle (source "
    "pipeline-day-segments); they are location-dependent exactly like sunrise/sunset.",
)


@dataclass
class BuildResult:
    region: RegionConfig
    dataset: Dataset
    findings: list[Finding]
    report: ValidationReport
    paths: dict[str, Path]
    elapsed_seconds: float


def write_build_report(results: list[BuildResult], output_dir: Path) -> Path:
    """Persist the rule/reference findings so every decision is auditable."""
    payload = {
        "generatedAt": generated_at_now(),
        "datasets": [
            {
                "datasetId": result.region.dataset_id,
                "region": result.region.key,
                "verification": result.dataset.verification,
                "coverage": {
                    "start": result.dataset.coverage_start.isoformat(),
                    "end": result.dataset.coverage_end.isoformat(),
                },
                "counts": {
                    "days": len(result.dataset.days),
                    "festivals": len(result.dataset.festivals),
                    "sources": len(result.dataset.sources),
                },
                "elapsedSeconds": round(result.elapsed_seconds, 2),
                "findings": [
                    {
                        "severity": finding.severity,
                        "code": finding.code,
                        "message": finding.message,
                    }
                    for finding in result.findings
                ],
                "notes": result.dataset.extra_notes,
            }
            for result in results
        ],
    }
    output_dir.mkdir(parents=True, exist_ok=True)
    path = output_dir / "build-report.json"

    def stable(report: dict) -> dict:
        """The report without its timestamp and timings."""
        return {
            "datasets": [
                {key: value for key, value in entry.items() if key != "elapsedSeconds"}
                for entry in report.get("datasets", [])
            ]
        }

    try:
        previous = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, ValueError):
        previous = None
    if previous is None or stable(previous) != stable(json.loads(json.dumps(payload))):
        path.write_text(
            json.dumps(payload, ensure_ascii=False, indent=2) + "\n",
            encoding="utf-8",
            newline="\n",
        )
    return path


def build_region(
    region_key: str,
    start: date | None = None,
    end: date | None = None,
    write: bool = True,
    validate: bool = True,
) -> BuildResult:
    began = time.time()
    region = get_region(region_key)
    coverage_start = start or DEFAULT_COVERAGE_START
    coverage_end = end or DEFAULT_COVERAGE_END

    ctx = CalendarContext(region, coverage_start, coverage_end)
    instances, findings = build_festivals(ctx, coverage_start, coverage_end)
    festival_records = build_festival_records(ctx, instances)
    day_records = build_day_records(ctx, festival_records)
    sources = all_sources(ctx.reference_sources)

    dataset = Dataset(
        region=region,
        days=day_records,
        festivals=festival_records,
        sources=sources,
        coverage_start=coverage_start,
        coverage_end=coverage_end,
        generated_at=generated_at_now(),
        verification=DATASET_VERIFICATION,
        extra_notes=list(BASE_NOTES),
    )

    paths: dict[str, Path] = {}
    if write:
        dataset = preserve_generated_at(dataset, region.output_paths["json"])
        paths = write_all(dataset)

    report = ValidationReport(dataset_id=region.dataset_id)
    if validate:
        report = validate_payload(
            dataset.as_dict(),
            paths.get("sqlite") if write else None,
            anchors_for(region_key),
        )
        report.add(
            "build.reference_findings",
            not [f for f in findings if f.severity == "error"],
            f"{len(findings)} reference/rule findings recorded",
        )
    return BuildResult(
        region=region,
        dataset=dataset,
        findings=findings,
        report=report,
        paths=paths,
        elapsed_seconds=time.time() - began,
    )


def build_all(
    regions: tuple[str, ...] = ("malayalam", "gujarati"),
    start: date | None = None,
    end: date | None = None,
    write: bool = True,
    validate: bool = True,
) -> list[BuildResult]:
    results = [build_region(key, start, end, write, validate) for key in regions]
    if validate and write:
        write_reports([result.report for result in results], REPORTS_DIR)
        write_build_report(results, REPORTS_DIR)
    return results
