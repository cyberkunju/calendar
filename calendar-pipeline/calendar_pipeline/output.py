"""Output writers: contract JSON, human-reviewable CSVs, SQLite QA artifact, manifest."""

from __future__ import annotations

import csv
import hashlib
import json
import sqlite3
from dataclasses import replace
from datetime import datetime
from pathlib import Path

from .config import GENERATOR_VERSION, IST, SCHEMA_VERSION
from .model import Dataset, DayRecord, FestivalRecord, SourceRecord


def _camel_to_snake(name: str) -> str:
    out: list[str] = []
    for index, char in enumerate(name):
        if char.isupper():
            if index and (not name[index - 1].isupper()):
                out.append("_")
            out.append(char.lower())
        else:
            out.append(char)
    return "".join(out)


def sha256_file(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for chunk in iter(lambda: handle.read(65536), b""):
            digest.update(chunk)
    return digest.hexdigest()


def write_json(dataset: Dataset, path: Path) -> Path:
    path.parent.mkdir(parents=True, exist_ok=True)
    payload = dataset.as_dict()
    path.write_text(
        json.dumps(payload, ensure_ascii=False, separators=(",", ":")),
        encoding="utf-8",
        newline="\n",
    )
    return path


def _write_csv(rows: list[dict], fields: list[str], path: Path) -> Path:
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", encoding="utf-8", newline="") as handle:
        writer = csv.DictWriter(handle, fieldnames=fields, lineterminator="\n")
        writer.writeheader()
        for row in rows:
            writer.writerow(
                {
                    field: (
                        ""
                        if row.get(field) is None
                        else str(row.get(field)).lower()
                        if isinstance(row.get(field), bool)
                        else row.get(field)
                    )
                    for field in fields
                }
            )
    return path


def write_days_csv(days: list[DayRecord], path: Path) -> Path:
    fields = list(DayRecord.__dataclass_fields__)
    return _write_csv([d.as_dict() for d in days], fields, path)


def write_festivals_csv(festivals: list[FestivalRecord], path: Path) -> Path:
    fields = list(FestivalRecord.__dataclass_fields__)
    return _write_csv([f.as_dict() for f in festivals], fields, path)


_DAY_COLUMNS = {name: _camel_to_snake(name) for name in DayRecord.__dataclass_fields__}
_FESTIVAL_COLUMNS = {name: _camel_to_snake(name) for name in FestivalRecord.__dataclass_fields__}
_SOURCE_COLUMNS = {name: _camel_to_snake(name) for name in SourceRecord.__dataclass_fields__}

_TYPE_MAP = {int: "INTEGER", bool: "INTEGER", str: "TEXT"}


def _column_type(value) -> str:
    if isinstance(value, bool):
        return "INTEGER"
    if isinstance(value, int):
        return "INTEGER"
    return "TEXT"


def _sqlite_dump(path: Path) -> str | None:
    connection = sqlite3.connect(path)
    try:
        return "\n".join(connection.iterdump())
    except sqlite3.DatabaseError:
        return None
    finally:
        connection.close()


def write_sqlite(dataset: Dataset, path: Path) -> Path:
    """Write the SQLite artifact, leaving the file alone if its content is equal.

    The bytes of a SQLite file depend on the library version that wrote it, so a
    rebuild on another machine would otherwise always show as a change.
    """
    path.parent.mkdir(parents=True, exist_ok=True)
    staging = path.with_name(path.name + ".tmp")
    _build_sqlite(dataset, staging)
    if path.exists() and _sqlite_dump(path) == _sqlite_dump(staging):
        staging.unlink()
    else:
        staging.replace(path)
    return path


def _build_sqlite(dataset: Dataset, path: Path) -> None:
    """SQLite QA artifact (not shipped) mirroring the JSON with snake_case columns.

    Ethics note: this file exists for QA/diffing only; the app ships the JSON.
    """
    path.parent.mkdir(parents=True, exist_ok=True)
    if path.exists():
        path.unlink()
    connection = sqlite3.connect(path)
    try:
        # --- day -----------------------------------------------------------------
        day_rows = dataset.days
        # _DAY_COLUMNS already contains epoch_day / id style column names.
        day_columns = list(_DAY_COLUMNS.values())
        day_types = {}
        for name in _DAY_COLUMNS:
            day_types[_DAY_COLUMNS[name]] = _column_type(getattr(day_rows[0], name))
        day_defs = ", ".join(
            f"{column} {day_types[column]}" for column in day_columns
        )
        connection.execute(f"CREATE TABLE day ({day_defs})")
        connection.executemany(
            f"INSERT INTO day ({', '.join(day_columns)}) VALUES "
            f"({', '.join('?' for _ in day_columns)})",
            [
                [
                    int(getattr(row, name)) if isinstance(getattr(row, name), bool) else getattr(row, name)
                    for name in _DAY_COLUMNS
                ]
                for row in day_rows
            ],
        )

        # --- festival ------------------------------------------------------------
        festival_columns = list(_FESTIVAL_COLUMNS.values())
        festival_types = {}
        for name in _FESTIVAL_COLUMNS:
            sample = getattr(dataset.festivals[0], name) if dataset.festivals else ""
            festival_types[_FESTIVAL_COLUMNS[name]] = _column_type(sample)
        festival_defs = ", ".join(
            f"{column} {festival_types[column]}" for column in festival_columns
        )
        connection.execute(f"CREATE TABLE festival ({festival_defs})")
        connection.executemany(
            f"INSERT INTO festival ({', '.join(festival_columns)}) VALUES "
            f"({', '.join('?' for _ in festival_columns)})",
            [
                [
                    int(getattr(row, name)) if isinstance(getattr(row, name), bool) else getattr(row, name)
                    for name in _FESTIVAL_COLUMNS
                ]
                for row in dataset.festivals
            ],
        )

        # --- source --------------------------------------------------------------
        source_columns = list(_SOURCE_COLUMNS.values())
        connection.execute(f"CREATE TABLE source ({', '.join(f'{c} TEXT' for c in source_columns)})")
        connection.executemany(
            f"INSERT INTO source ({', '.join(source_columns)}) VALUES "
            f"({', '.join('?' for _ in source_columns)})",
            [[getattr(row, name) for name in _SOURCE_COLUMNS] for row in dataset.sources],
        )

        # --- metadata ------------------------------------------------------------
        connection.execute("CREATE TABLE metadata (key TEXT PRIMARY KEY, value TEXT)")
        metadata = {
            "dataset_id": dataset.region.dataset_id,
            "region": dataset.region.key,
            "schema_version": str(SCHEMA_VERSION),
            "generator_version": GENERATOR_VERSION,
            "coverage_start": dataset.coverage_start.isoformat(),
            "coverage_end": dataset.coverage_end.isoformat(),
            "generated_at": dataset.generated_at,
            "verification": dataset.verification,
            "day_count": str(len(dataset.days)),
            "festival_count": str(len(dataset.festivals)),
            "source_count": str(len(dataset.sources)),
        }
        connection.executemany(
            "INSERT INTO metadata (key, value) VALUES (?, ?)", list(metadata.items())
        )
        connection.commit()
    finally:
        connection.close()


def write_manifest(dataset: Dataset, data_paths: dict[str, Path], path: Path) -> Path:
    files = []
    for kind, file_path in data_paths.items():
        files.append(
            {
                "kind": kind,
                "path": file_path.name,
                "bytes": file_path.stat().st_size,
                "sha256": sha256_file(file_path),
            }
        )
    status_counts: dict[str, int] = {}
    for day in dataset.days:
        status_counts[day.dataStatus] = status_counts.get(day.dataStatus, 0) + 1
    festival_status_counts: dict[str, int] = {}
    for festival in dataset.festivals:
        festival_status_counts[festival.verificationStatus] = (
            festival_status_counts.get(festival.verificationStatus, 0) + 1
        )
    manifest = {
        "datasetId": dataset.region.dataset_id,
        "region": dataset.region.key,
        "schemaVersion": SCHEMA_VERSION,
        "generatorVersion": GENERATOR_VERSION,
        "generatedAt": dataset.generated_at,
        "coverage": {
            "start": dataset.coverage_start.isoformat(),
            "end": dataset.coverage_end.isoformat(),
            "days": len(dataset.days),
        },
        "counts": {
            "days": len(dataset.days),
            "festivals": len(dataset.festivals),
            "sources": len(dataset.sources),
            "holidays": sum(1 for day in dataset.days if day.isHoliday),
        },
        "verification": dataset.verification,
        "dataStatus": status_counts,
        "festivalVerification": festival_status_counts,
        "files": files,
        "notes": dataset.extra_notes,
    }
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(
        json.dumps(manifest, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
        newline="\n",
    )
    return path


def generated_at_now() -> str:
    return datetime.now(IST).isoformat(timespec="seconds")


def preserve_generated_at(dataset: Dataset, json_path: Path) -> Dataset:
    """Keep the previous ``generatedAt`` when nothing else in the dataset changed."""
    try:
        previous = json.loads(json_path.read_text(encoding="utf-8"))
    except (OSError, ValueError):
        return dataset
    stamp = previous.pop("generatedAt", None)
    current = json.loads(json.dumps(dataset.as_dict()))
    current.pop("generatedAt")
    if stamp and previous == current:
        return replace(dataset, generated_at=stamp)
    return dataset


def write_all(dataset: Dataset) -> dict[str, Path]:
    """Write every artefact for one region; returns kind -> path."""
    paths = dataset.region.output_paths
    written: dict[str, Path] = {}
    written["json"] = write_json(dataset, paths["json"])
    written["days_csv"] = write_days_csv(dataset.days, paths["csv"])
    written["festivals_csv"] = write_festivals_csv(dataset.festivals, paths["festivals_csv"])
    written["sqlite"] = write_sqlite(dataset, paths["sqlite"])
    written["manifest"] = write_manifest(
        dataset,
        {
            "json": written["json"],
            "days_csv": written["days_csv"],
            "festivals_csv": written["festivals_csv"],
            "sqlite": written["sqlite"],
        },
        paths["manifest"],
    )
    return written
