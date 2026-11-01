"""Command line interface for the India Calendar 2027 data pipeline.

Examples::

    python -m calendar_pipeline build --all
    python -m calendar_pipeline build --region malayalam
    python -m calendar_pipeline validate --all
    python -m calendar_pipeline ayanamsa-check
"""

from __future__ import annotations

import argparse
import sys
from datetime import date
from pathlib import Path

# Make ``calendar-pipeline`` importable when run from the repository root.
_PIPELINE_ROOT = Path(__file__).resolve().parents[1]
if str(_PIPELINE_ROOT) not in sys.path:  # pragma: no cover - import bootstrap
    sys.path.insert(0, str(_PIPELINE_ROOT))

from .anchors import anchors_for  # noqa: E402
from .build import build_all, build_region  # noqa: E402
from .config import REPORTS_DIR, REGIONS  # noqa: E402
from .validate import validate_region_files, write_reports  # noqa: E402


def _configure_stdout() -> None:
    """Windows consoles default to cp1252 and cannot print Malayalam/Gujarati."""
    for stream in (sys.stdout, sys.stderr):
        reconfigure = getattr(stream, "reconfigure", None)
        if reconfigure is not None:
            try:
                reconfigure(encoding="utf-8", errors="replace")
            except Exception:  # pragma: no cover - best effort
                pass


def _parse_date(value: str) -> date:
    return date.fromisoformat(value)


def cmd_build(args: argparse.Namespace) -> int:
    regions = tuple(REGIONS) if args.all else (args.region,)
    results = build_all(
        regions=regions,
        start=_parse_date(args.start) if args.start else None,
        end=_parse_date(args.end) if args.end else None,
        write=not args.no_write,
        validate=not args.no_validate,
    )
    exit_code = 0
    for result in results:
        print(f"\n== {result.region.key}: {result.region.dataset_id}")
        print(
            f"   days={len(result.dataset.days)} festivals={len(result.dataset.festivals)} "
            f"sources={len(result.dataset.sources)} in {result.elapsed_seconds:.1f}s"
        )
        for kind, path in result.paths.items():
            print(f"   {kind:<14} {path.relative_to(_PIPELINE_ROOT.parent)}")
        for finding in result.findings:
            if finding.severity != "info":
                print(f"   [{finding.severity}] {finding.code}: {finding.message}")
        if result.report.checks:
            failures = result.report.failures
            print(
                f"   validation: {'PASS' if result.report.passed else 'FAIL'} "
                f"({len(result.report.checks) - len(failures)}/{len(result.report.checks)} checks)"
            )
            for failure in failures:
                print(f"     FAIL {failure.name}: {failure.detail}")
            exit_code = exit_code or (0 if result.report.passed else 1)
    print(f"\nvalidation reports: {REPORTS_DIR}")
    return exit_code


def cmd_validate(args: argparse.Namespace) -> int:
    regions = tuple(REGIONS) if args.all else (args.region,)
    reports = []
    exit_code = 0
    for region_key in regions:
        dataset, report = validate_region_files(region_key)
        reports.append(report)
        print(
            f"{region_key}: {'PASS' if report.passed else 'FAIL'} "
            f"({len(report.checks) - len(report.failures)}/{len(report.checks)} checks)"
        )
        for failure in report.failures:
            print(f"  FAIL {failure.name}: {failure.detail}")
        exit_code = exit_code or (0 if report.passed else 1)
        _ = dataset
    write_reports(reports, REPORTS_DIR)
    print(f"reports written to {REPORTS_DIR}")
    return exit_code


def cmd_ayanamsa_check(args: argparse.Namespace) -> int:
    """Regression check of the Lahiri ayanamsa implementation."""
    from datetime import datetime

    from . import ayanamsa
    from .astronomy import get_astronomy
    from .config import IST

    astronomy = get_astronomy()
    table = {
        2000: (23, 51, 26),
        2025: (24, 12, 23),
        2026: (24, 13, 13),
        2027: (24, 14, 3),
        2028: (24, 14, 54),
    }
    worst = 0.0
    for year, (degrees, minutes, seconds) in table.items():
        jd = astronomy.time(datetime(year, 1, 1, tzinfo=IST)).tt
        expected = degrees + minutes / 60 + seconds / 3600
        actual = ayanamsa.lahiri_ayanamsa_deg(jd)
        delta = (actual - expected) * 3600
        worst = max(worst, abs(delta))
        print(f"{year}: computed={actual:.6f} deg expected={expected:.6f} deg delta={delta:+.2f}\"")
    print(f"worst |delta| = {worst:.2f} arcsec")
    return 0 if worst < 3.0 else 1


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(
        prog="python -m calendar_pipeline",
        description="India Calendar 2027 offline dataset pipeline (Malayalam & Gujarati).",
    )
    sub = parser.add_subparsers(dest="command", required=True)

    build = sub.add_parser("build", help="build the regional datasets and artefacts")
    target = build.add_mutually_exclusive_group(required=True)
    target.add_argument("--region", choices=sorted(REGIONS))
    target.add_argument("--all", action="store_true", help="build every region")
    build.add_argument("--start", help="coverage start (ISO date, default 2026-01-01)")
    build.add_argument("--end", help="coverage end (ISO date, default 2028-12-31)")
    build.add_argument("--no-write", action="store_true", help="compute but do not write files")
    build.add_argument("--no-validate", action="store_true", help="skip validation checks")
    build.set_defaults(func=cmd_build)

    validate = sub.add_parser("validate", help="re-validate already-written datasets")
    target = validate.add_mutually_exclusive_group(required=True)
    target.add_argument("--region", choices=sorted(REGIONS))
    target.add_argument("--all", action="store_true")
    validate.set_defaults(func=cmd_validate)

    ayanamsa_cmd = sub.add_parser("ayanamsa-check", help="Lahiri ayanamsa regression check")
    ayanamsa_cmd.set_defaults(func=cmd_ayanamsa_check)
    return parser


def main(argv: list[str] | None = None) -> int:
    _configure_stdout()
    parser = build_parser()
    args = parser.parse_args(argv)
    return args.func(args)


if __name__ == "__main__":  # pragma: no cover
    raise SystemExit(main())
