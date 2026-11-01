"""Dataset model: contract-shaped records and the day-table builder."""

from __future__ import annotations

from dataclasses import dataclass
from datetime import date

from .config import GENERATOR_VERSION, SCHEMA_VERSION, TIMEZONE_NAME, RegionConfig
from .context import CalendarContext
from .festivals import FestivalInstance, epoch_day
from .names import (
    GUJARATI_MONTHS,
    MALAYALAM_MONTHS,
    gujarati_number,
    malayalam_number,
    nakshatra_names,
    tithi_display_names,
)
from .segments import named_day_segments

#: Festival statuses ordered by increasing uncertainty (used for day aggregation).
_STATUS_RANK = {"reference-verified": 0, "calculated": 1, "review-needed": 2, "verified": 0}


@dataclass(frozen=True)
class DayRecord:
    epochDay: int
    date: str
    gregorianYear: int
    gregorianMonth: int
    gregorianDay: int
    weekdayIso: int
    traditionalYear: int
    traditionalYearLabelNative: str
    traditionalMonthIndex: int
    traditionalMonthNative: str
    traditionalMonthEnglish: str
    traditionalDay: int
    traditionalDateNative: str
    traditionalDateEnglish: str
    pakshaNative: str | None
    pakshaEnglish: str | None
    tithiIndex: int | None
    tithiNative: str | None
    tithiEnglish: str | None
    nakshatraIndex: int | None
    nakshatraNative: str | None
    nakshatraEnglish: str | None
    sunrise: str | None
    sunset: str | None
    #: Inauspicious daytime segments for the print-style day page (see
    #: :mod:`calendar_pipeline.segments`).  ISO-8601 with +05:30, second precision,
    #: contiguous with ``sunrise``/``sunset``.
    rahukalamStart: str
    rahukalamEnd: str
    gulikakalamStart: str
    gulikakalamEnd: str
    yamagandamStart: str
    yamagandamEnd: str
    isHoliday: bool
    isFestival: bool
    festivalCount: int
    primaryFestivalNative: str | None
    primaryFestivalEnglish: str | None
    dataStatus: str

    def as_dict(self) -> dict:
        return dict(self.__dict__)


@dataclass(frozen=True)
class FestivalRecord:
    id: str
    epochDay: int
    date: str
    nameNative: str
    nameEnglish: str
    category: str
    isPublicHoliday: bool
    sourceId: str
    verificationStatus: str
    descriptionNative: str | None = None
    descriptionEnglish: str | None = None
    ruleId: str = ""

    def as_dict(self) -> dict:
        return dict(self.__dict__)


@dataclass(frozen=True)
class SourceRecord:
    id: str
    title: str
    publisher: str
    url: str
    accessedOn: str
    notes: str

    def as_dict(self) -> dict:
        return dict(self.__dict__)


def _iso_ist(moment) -> str:
    return moment.isoformat(timespec="seconds")


def _region_prefix(region: RegionConfig) -> str:
    return "ml" if region.key == "malayalam" else "gu"


def build_festival_records(
    ctx: CalendarContext, instances: list[FestivalInstance]
) -> list[FestivalRecord]:
    """Convert festival instances into contract records with stable ids."""
    prefix = _region_prefix(ctx.region)
    records: list[FestivalRecord] = []
    for instance in instances:
        records.append(
            FestivalRecord(
                id=f"{prefix}-{instance.key}-{instance.year}",
                epochDay=epoch_day(instance.day),
                date=instance.day.isoformat(),
                nameNative=instance.name_native,
                nameEnglish=instance.name_english,
                category=instance.category,
                isPublicHoliday=instance.is_public_holiday,
                sourceId=instance.source_id,
                verificationStatus=instance.verification_status,
                descriptionNative=instance.description_native,
                descriptionEnglish=instance.description_english,
                ruleId=instance.rule_id,
            )
        )
    records.sort(key=lambda r: (r.epochDay, r.id))
    return records


def _day_status(festivals: list[FestivalRecord]) -> str:
    """Aggregate per-day status using the maximum-status rule.

    Contract vocabulary for ``DayRecord.dataStatus`` is ``verified``,
    ``calculated`` or ``review-needed``.  A day with no festival has no externally
    verified content (its panchang fields are astronomically calculated for the
    reference location), so it is ``calculated``.  A day that carries a
    reference-verified festival is ``verified`` unless something on it is
    ``review-needed``, which wins.
    """
    if not festivals:
        return "calculated"
    if any(f.verificationStatus == "review-needed" for f in festivals):
        return "review-needed"
    if any(
        f.verificationStatus in {"reference-verified", "verified"} for f in festivals
    ):
        return "verified"
    return "calculated"


def build_day_records(
    ctx: CalendarContext, festivals: list[FestivalRecord]
) -> list[DayRecord]:
    """One contract-shaped DayRecord per civil date in the coverage window."""
    by_epoch: dict[int, list[FestivalRecord]] = {}
    for festival in festivals:
        by_epoch.setdefault(festival.epochDay, []).append(festival)

    records: list[DayRecord] = []
    for day in ctx.panchanga.days:
        key = epoch_day(day)
        day_festivals = sorted(by_epoch.get(key, []), key=lambda f: f.id)
        tithi_index = ctx.panchanga.tithi_at_sunrise(day)
        nakshatra_index = ctx.panchanga.nakshatra_at_sunrise(day)
        paksha_native, paksha_english, tithi_native, tithi_english = tithi_display_names(
            ctx.region.key, tithi_index
        )
        nak_native, nak_english = nakshatra_names(ctx.region.key, nakshatra_index)
        sun = ctx.panchanga.sun(day)

        if ctx.region.key == "malayalam":
            mal = ctx.malayalam.day(day)
            month = MALAYALAM_MONTHS[mal.month.month_index - 1]
            traditional = dict(
                traditionalYear=mal.month.kollavarsham_year,
                traditionalYearLabelNative=(
                    f"കൊല്ലവർഷം {malayalam_number(mal.month.kollavarsham_year)}"
                ),
                traditionalMonthIndex=mal.month.month_index,
                traditionalMonthNative=month.native,
                traditionalMonthEnglish=month.english,
                traditionalDay=mal.traditional_day,
                traditionalDateNative=(
                    f"{malayalam_number(mal.month.kollavarsham_year)} "
                    f"{month.native} {malayalam_number(mal.traditional_day)}"
                ),
                traditionalDateEnglish=(
                    f"{mal.traditional_day} {month.english} "
                    f"{mal.month.kollavarsham_year}"
                ),
            )
        else:
            guj = ctx.gujarati.day(day)
            guj_month = GUJARATI_MONTHS[guj.month.month_index - 1]
            traditional = dict(
                traditionalYear=guj.month.samvat_year,
                traditionalYearLabelNative=(
                    f"વિક્રમ સંવત {gujarati_number(guj.month.samvat_year)}"
                ),
                traditionalMonthIndex=guj.month.month_index,
                traditionalMonthNative=guj.month.native_name,
                traditionalMonthEnglish=guj.month.english_name,
                traditionalDay=guj.traditional_day,
                traditionalDateNative=(
                    f"{gujarati_number(guj.month.samvat_year)} {guj.month.native_name} "
                    f"{paksha_native} {gujarati_number(guj.tithi_in_paksha)}"
                ),
                traditionalDateEnglish=(
                    f"{guj.tithi_in_paksha} {guj.month.english_name} "
                    f"({paksha_english}) {guj.month.samvat_year}"
                ),
            )
            _ = guj_month

        primary = day_festivals[0] if day_festivals else None
        weekday_iso = day.isoweekday()
        # Day-segment times are derived from the *published* second-precision sunrise and
        # sunset, so a consumer can re-derive the eight divisions exactly from the
        # sunrise/sunset fields in the same record (no sub-second mismatch).
        sunrise_seconds = sun.sunrise.replace(microsecond=0)
        sunset_seconds = sun.sunset.replace(microsecond=0)
        day_segments = named_day_segments(weekday_iso, sunrise_seconds, sunset_seconds)
        records.append(
            DayRecord(
                epochDay=key,
                date=day.isoformat(),
                gregorianYear=day.year,
                gregorianMonth=day.month,
                gregorianDay=day.day,
                weekdayIso=weekday_iso,
                **traditional,
                pakshaNative=paksha_native,
                pakshaEnglish=paksha_english,
                tithiIndex=tithi_index,
                tithiNative=tithi_native,
                tithiEnglish=tithi_english,
                nakshatraIndex=nakshatra_index,
                nakshatraNative=nak_native,
                nakshatraEnglish=nak_english,
                sunrise=_iso_ist(sunrise_seconds),
                sunset=_iso_ist(sunset_seconds),
                rahukalamStart=_iso_ist(day_segments.rahukalam_start),
                rahukalamEnd=_iso_ist(day_segments.rahukalam_end),
                gulikakalamStart=_iso_ist(day_segments.gulikakalam_start),
                gulikakalamEnd=_iso_ist(day_segments.gulikakalam_end),
                yamagandamStart=_iso_ist(day_segments.yamagandam_start),
                yamagandamEnd=_iso_ist(day_segments.yamagandam_end),
                isHoliday=any(f.isPublicHoliday for f in day_festivals),
                isFestival=bool(day_festivals),
                festivalCount=len(day_festivals),
                primaryFestivalNative=primary.nameNative if primary else None,
                primaryFestivalEnglish=primary.nameEnglish if primary else None,
                dataStatus=_day_status(day_festivals),
            )
        )
    return records


@dataclass(frozen=True)
class Dataset:
    """The full per-region output, serialisable to the contract JSON shape."""

    region: RegionConfig
    days: list[DayRecord]
    festivals: list[FestivalRecord]
    sources: list[SourceRecord]
    coverage_start: date
    coverage_end: date
    generated_at: str
    verification: str
    extra_notes: list[str]

    def as_dict(self) -> dict:
        return {
            "schemaVersion": SCHEMA_VERSION,
            "datasetId": self.region.dataset_id,
            "region": self.region.key,
            "locale": self.region.locale,
            "timezone": TIMEZONE_NAME,
            "referenceLocation": self.region.location.as_dict(),
            "calendarNameNative": self.region.calendar_name_native,
            "calendarNameEnglish": self.region.calendar_name_english,
            "coverage": {
                "start": self.coverage_start.isoformat(),
                "end": self.coverage_end.isoformat(),
            },
            "generatedAt": self.generated_at,
            "generatorVersion": GENERATOR_VERSION,
            "verification": self.verification,
            "days": [d.as_dict() for d in self.days],
            "festivals": [f.as_dict() for f in self.festivals],
            "sources": [s.as_dict() for s in self.sources],
        }
