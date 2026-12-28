"""Festival rules for the Malayalam and Gujarati 2026-2028 datasets.

Two layers:

1. **Rule engine (all years).**  Each festival has a stable ``key``, a rule id and
   a generator that derives its date(s) from the astronomical/calendrical context
   (:class:`calendar_pipeline.context.CalendarContext`).  Muhurta criteria were
   calibrated against the 2027 cross-checked references (see
   ``calendar-pipeline/tools/calibrate_festival_rules.py`` for the audit table).
2. **Reference authority (2027 only).**  The researches reference CSVs in
   ``content/reference`` are authoritative for 2027: their dates, names,
   verification status and sources are copied verbatim into the 2027 festival
   records.  The rule engine still computes 2027 dates so that any disagreement
   is reported as a validation finding instead of being silently reconciled.

Outside 2027 every festival is ``calculated`` (or ``review-needed`` where the
underlying convention is itself disputed, e.g. Chingam 1 / Vishu / Kerala
Deepavali / Gujarat Dussehra), because no citable external reference exists for
2026 or 2028 in this workspace.  Nothing is invented: festivals whose rule cannot
be stated precisely are omitted for those years and listed in the validation
report (currently only Kerala *Ashtami Rohini*).
"""

from __future__ import annotations

import re
from dataclasses import dataclass
from datetime import date, timedelta
from typing import Callable

from .config import GUJARATI, MALAYALAM, RegionConfig
from .context import CalendarContext, ReferenceFestival
from .lunar import easter_sunday, islamic_observance

# --------------------------------------------------------------------------- #
# Data types
# --------------------------------------------------------------------------- #

Generator = Callable[[CalendarContext, int], "list[date]"]

#: Reference epoch for ``epochDay`` (java.time.LocalDate.toEpochDay()).
JAVA_EPOCH = date(1970, 1, 1)


def epoch_day(day: date) -> int:
    return (day - JAVA_EPOCH).days


def slugify(text: str) -> str:
    text = text.lower()
    text = text.replace("(", " ").replace(")", " ").replace("/", " ")
    text = re.sub(r"[^a-z0-9]+", "-", text)
    return text.strip("-")


@dataclass(frozen=True)
class FestivalRule:
    key: str
    name_native: str
    name_english: str
    category: str
    is_public_holiday: bool
    rule_id: str
    source_id: str
    generator: Generator
    #: status used for years without an external reference
    status_other_years: str = "calculated"
    #: include in years without an external reference
    include_in_other_years: bool = True
    #: keep this entry even if the 2027 reference CSV omits it (statutory dates)
    statutory: bool = False
    description_native: str | None = None
    description_english: str | None = None
    notes: str | None = None


@dataclass(frozen=True)
class FestivalInstance:
    day: date
    key: str
    name_native: str
    name_english: str
    category: str
    is_public_holiday: bool
    rule_id: str
    source_id: str
    verification_status: str
    description_native: str | None = None
    description_english: str | None = None
    notes: str | None = None
    notes: str | None = None

    @property
    def year(self) -> int:
        return self.day.year


@dataclass(frozen=True)
class Finding:
    code: str
    severity: str  # "error" | "warning" | "info"
    message: str


# --------------------------------------------------------------------------- #
# Search helpers
# --------------------------------------------------------------------------- #


def _month_days_extended(
    ctx: CalendarContext, classical_name: str, gregorian_year: int, pad: int = 3
) -> list[date]:
    """Days of a classical amanta month, padded on both sides.

    Festivals such as Shardiya Navratri can begin on the amavasya day *before* the
    amanta month's first sunrise, so the month's day list is widened by ``pad`` days.
    """
    days = ctx.classical_month_days(classical_name, gregorian_year)
    return [
        days[0] - timedelta(days=i) for i in range(pad, 0, -1)
    ] + days + [days[-1] + timedelta(days=i) for i in range(1, pad + 1)]


def _first_day_with_sunrise_tithi(
    ctx: CalendarContext, days: list[date], tithi_index: int
) -> date | None:
    """First day whose sunrise tithi is ``tithi_index``.

    When a tithi is *kshaya* (it touches no sunrise) the strict test finds nothing;
    the traditional calendar then observes it on the day it does touch, so a
    daytime-presence fallback is applied.  The fallback only runs when the strict
    search is empty, which keeps the 2027 calibration intact.
    """
    for day in days:
        if ctx.panchanga.tithi_at_sunrise(day) == tithi_index:
            return day
    for day in days:
        if ctx.panchanga.tithi_present(
            tithi_index, ctx.panchanga.sunrise(day), ctx.panchanga.sunset(day)
        ):
            return day
    return None


def _first_day_with_midday_tithi(
    ctx: CalendarContext, days: list[date], tithi_index: int
) -> date | None:
    for day in days:
        if ctx.panchanga.tithi_at(ctx.panchanga.midday(day)) == tithi_index:
            return day
    return None


def _first_day_with_aparahna_tithi(
    ctx: CalendarContext, days: list[date], tithi_index: int
) -> date | None:
    for day in days:
        if ctx.panchanga.tithi_at(ctx.panchanga.aparahna(day)) == tithi_index:
            return day
    return None


def _first_day_with_nishita_tithi(
    ctx: CalendarContext, days: list[date], tithi_index: int
) -> date | None:
    for day in days:
        if ctx.panchanga.tithi_at(ctx.panchanga.nishita(day)) == tithi_index:
            return day
    return None


def _first_day_with_tithi_at_sunrise_or_early(
    ctx: CalendarContext, days: list[date], tithi_index: int
) -> date | None:
    """Ghatasthapana-style rule: tithi current at sunrise or by the end of the
    first third of daylight."""
    for day in days:
        window = ctx.panchanga
        start = window.sunrise(day)
        end = start + wire_daylight(ctx, day) / 3
        if window.tithi_at(start) == tithi_index or window.tithi_present(
            tithi_index, start, end
        ):
            return day
    return None


def wire_daylight(ctx: CalendarContext, day: date) -> timedelta:
    return ctx.panchanga.daylight(day)


def _day_with_amavasya_at_pradosh(ctx: CalendarContext, days: list[date]) -> date | None:
    for day in days:
        start, end = ctx.panchanga.pradosh_window(day)
        if ctx.panchanga.tithi_present(30, start, end):
            return day
    return None


def _day_with_last_sunrise_nakshatra(
    ctx: CalendarContext, days: list[date], nakshatra_index: int
) -> date | None:
    found = None
    for day in days:
        if ctx.panchanga.nakshatra_at_sunrise(day) == nakshatra_index:
            found = day
    return found


def _single_required(value: date | None, what: str, year: int) -> list[date]:
    if value is None:  # pragma: no cover - defensive
        raise RuntimeError(f"could not locate {what} in {year}")
    return [value]


# --------------------------------------------------------------------------- #
# Generators: Malayalam
# --------------------------------------------------------------------------- #


def _ml_month_start_factory(month_index: int):
    def generate(ctx: CalendarContext, year: int) -> list[date]:
        return [ctx.malayalam.month_start(month_index, year).start_day]

    return generate


def _gen_onam(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.malayalam_month_days(1, year)  # Chingam
    day = _day_with_last_sunrise_nakshatra(ctx, days, 22)  # Shravana = Thiruvonam
    return _single_required(day, "Thiruvonam", year)


def _gen_first_onam(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.malayalam_month_days(1, year)
    day = _day_with_last_sunrise_nakshatra(ctx, days, 21)  # Uttara Ashadha = Uthradam
    return _single_required(day, "First Onam", year)


def _gen_karkidaka_vavu(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.malayalam_month_days(12, year)  # Karkidakam
    day = _first_day_with_sunrise_tithi(ctx, days, 30)
    return _single_required(day, "Karkidaka Vavu", year)


def _gen_shivaratri(ctx: CalendarContext, year: int) -> list[date]:
    # Maha Shivaratri is the Magha Krishna Chaturdashi; in amanta reckoning it is
    # always inside the Magha month, so no padding is applied (padding would pick
    # up the previous month's masik Shivaratri Chaturdashi).
    days = ctx.classical_month_days("Magha", year)
    day = _first_day_with_nishita_tithi(ctx, days, 29)  # Krishna Chaturdashi
    return _single_required(day, "Maha Shivaratri", year)


def _gen_janmashtami(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.classical_month_days("Shravana", year)
    day = _first_day_with_sunrise_tithi(ctx, days, 23)  # Krishna Ashtami at sunrise
    return _single_required(day, "Krishna Janmashtami", year)


def _gen_vinayaka(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.classical_month_days("Bhadrapada", year)
    day = _first_day_with_sunrise_tithi(ctx, days, 4)
    return _single_required(day, "Vinayaka Chaturthi", year)


def _gen_mahanavami(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.classical_month_days("Ashwina", year)
    day = _first_day_with_sunrise_tithi(ctx, days, 9)
    return _single_required(day, "Mahanavami", year)


def _gen_vijayadashami_kerala(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.classical_month_days("Ashwina", year)
    day = _first_day_with_sunrise_tithi(ctx, days, 10)
    return _single_required(day, "Vijayadashami", year)


def _gen_deepavali_kerala(ctx: CalendarContext, year: int) -> list[date]:
    # Kerala observes Naraka Chaturdashi: the Krishna Chaturdashi at the end of the
    # Ashwina amanta month (the purnimanta "Kartika" Krishna Chaturdashi).
    days = ctx.classical_month_days("Ashwina", year)
    window = days[-5:]
    day = _first_day_with_sunrise_tithi(ctx, window, 29)
    if day is None:  # pragma: no cover - defensive fallback
        day = days[-2]
    return [day]


def _gen_guruvayur_ekadasi(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.malayalam_month_days(4, year)  # Vrischikam
    day = _first_day_with_sunrise_tithi(ctx, days, 11)
    return _single_required(day, "Guruvayur Ekadasi", year)


def _gen_mandala_pooja(ctx: CalendarContext, year: int) -> list[date]:
    start = ctx.malayalam.month_start(4, year).start_day  # Vrischikam 1
    return [start + timedelta(days=40)]


def _fixed_date_factory(month: int, day: int):
    def generate(ctx: CalendarContext, year: int) -> list[date]:
        return [date(year, month, day)]

    return generate


def _gen_good_friday(ctx: CalendarContext, year: int) -> list[date]:
    return [easter_sunday(year) - timedelta(days=2)]


def _gen_easter(ctx: CalendarContext, year: int) -> list[date]:
    return [easter_sunday(year)]


def _islamic_factory(hijri_month: int, hijri_day: int):
    def generate(ctx: CalendarContext, year: int) -> list[date]:
        return [islamic_observance(hijri_month, hijri_day, year)]

    return generate


# --------------------------------------------------------------------------- #
# Generators: Gujarati
# --------------------------------------------------------------------------- #


def _makar_sankranti_day(ctx: CalendarContext, year: int) -> date:
    """Gujarat Uttarayan: Makara ingress day unless it happens after sunset."""
    for ingress in ctx.ingresses.ingresses:
        if ingress.sign_index == 9 and ingress.instant.year == year:  # Makara
            day = ingress.instant.date()
            if ingress.instant >= ctx.panchanga.sunset(day):
                return day + timedelta(days=1)
            return day
    raise RuntimeError(f"no Makara sankranti in {year}")  # pragma: no cover


def _gen_uttarayan(ctx: CalendarContext, year: int) -> list[date]:
    return [_makar_sankranti_day(ctx, year)]


def _gen_vasi_uttarayan(ctx: CalendarContext, year: int) -> list[date]:
    return [_makar_sankranti_day(ctx, year) + timedelta(days=1)]


def _gen_vasant_panchami(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.classical_month_days("Magha", year)
    day = _first_day_with_sunrise_tithi(ctx, days, 5)
    return _single_required(day, "Vasant Panchami", year)


def _gen_holika_dahan(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.classical_month_days("Phalguna", year)
    day = _first_day_with_sunrise_tithi(ctx, days, 15)  # Purnima
    return _single_required(day, "Holika Dahan", year)


def _gen_holi(ctx: CalendarContext, year: int) -> list[date]:
    return [day + timedelta(days=1) for day in _gen_holika_dahan(ctx, year)]


def _gen_ram_navami(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.classical_month_days("Chaitra", year)
    day = _first_day_with_sunrise_tithi(ctx, days, 9)
    return _single_required(day, "Ram Navami", year)


def _gen_chaitra_navratri(ctx: CalendarContext, year: int) -> list[date]:
    days = _month_days_extended(ctx, "Chaitra", year)
    day = _first_day_with_tithi_at_sunrise_or_early(ctx, days, 1)
    return _single_required(day, "Chaitra Navratri", year)


def _gen_rakhi(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.classical_month_days("Shravana", year)
    day = _first_day_with_sunrise_tithi(ctx, days, 15)  # Purnima
    return _single_required(day, "Raksha Bandhan", year)


def _gen_ganesh_chaturthi(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.classical_month_days("Bhadrapada", year)
    day = _first_day_with_sunrise_tithi(ctx, days, 4)
    return _single_required(day, "Ganesh Chaturthi", year)


def _gen_navratri(ctx: CalendarContext, year: int) -> list[date]:
    days = _month_days_extended(ctx, "Ashwina", year)
    day = _first_day_with_tithi_at_sunrise_or_early(ctx, days, 1)
    return _single_required(day, "Shardiya Navratri", year)


def _gen_durga_ashtami(ctx: CalendarContext, year: int) -> list[date]:
    start = _gen_navratri(ctx, year)[0]
    window = [start + timedelta(days=i) for i in range(5, 10)]
    day = _first_day_with_aparahna_tithi(ctx, window, 8)
    return _single_required(day, "Durga Ashtami", year)


def _gen_dussehra(ctx: CalendarContext, year: int) -> list[date]:
    start = _gen_navratri(ctx, year)[0]
    window = [start + timedelta(days=i) for i in range(8, 12)]
    day = _first_day_with_aparahna_tithi(ctx, window, 10)
    return _single_required(day, "Dussehra", year)


def _gen_bestu_varas(ctx: CalendarContext, year: int) -> list[date]:
    return [_kartak_start(ctx, year)]


def _kartak_start(ctx: CalendarContext, year: int) -> date:
    for start in ctx.gujarati.month_starts:
        if start.month_index == 1 and not start.is_adhika and start.start_day.year == year:
            return start.start_day
    raise RuntimeError(f"no Kartak month start in {year}")  # pragma: no cover


def _gen_diwali(ctx: CalendarContext, year: int) -> list[date]:
    """Diwali = the day whose pradosh window contains Kartika Amavasya.

    Not simply "the day before Kartak 1": when the new moon falls during the
    daytime (2026-11-09 12:32 IST, 2028-10-18 08:26 IST) Amavasya is current at
    the previous evening's pradosh and the next sunset is already Shukla
    Pratipada.  Drik, Prokerala and the Gujarat holiday lists put Diwali on that
    pradosh day (2026-11-08, 2028-10-17); 2027 coincides because the new moon is
    after sunset (19:06 IST).
    """
    start = _kartak_start(ctx, year)
    window = [start - timedelta(days=i) for i in range(4, -1, -1)]
    day = _day_with_amavasya_at_pradosh(ctx, window)
    return _single_required(day, "Diwali", year)


def _gen_bhai_beej(ctx: CalendarContext, year: int) -> list[date]:
    return [_kartak_start(ctx, year) + timedelta(days=1)]


def _gen_labh_pancham(ctx: CalendarContext, year: int) -> list[date]:
    start = _kartak_start(ctx, year)
    window = [start + timedelta(days=i) for i in range(0, 8)]
    day = _first_day_with_sunrise_tithi(ctx, window, 5)
    return _single_required(day, "Labh Pancham", year)


def _gen_dev_diwali(ctx: CalendarContext, year: int) -> list[date]:
    start = _kartak_start(ctx, year)
    window = [start + timedelta(days=i) for i in range(8, 20)]
    day = _first_day_with_midday_tithi(ctx, window, 15)
    return _single_required(day, "Dev Diwali", year)


def _first_day_with_pradosh_tithi(
    ctx: CalendarContext, days: list[date], tithi_index: int
) -> date | None:
    """First day on which ``tithi_index`` is current at any time in pradosh."""
    for day in days:
        start, end = ctx.panchanga.pradosh_window(day)
        if ctx.panchanga.tithi_present(tithi_index, start, end):
            return day
    return None


def _gen_pre_diwali_tithi(tithi_index: int):
    def generate(ctx: CalendarContext, year: int) -> list[date]:
        diwali = _gen_diwali(ctx, year)[0]
        window = [diwali - timedelta(days=i) for i in range(5, -1, -1)]
        # Vagh Baras / Dhanteras / Kali Chaudas are observed on the day whose
        # *pradosh* contains Krishna Dwadashi / Trayodashi / Chaturdashi.  Sunrise
        # tithi is one day early whenever the tithi begins during the day (e.g.
        # Dhanteras 2026-11-06, 2028-10-15).
        day = _first_day_with_pradosh_tithi(ctx, window, tithi_index)
        return _single_required(day, f"pre-Diwali tithi {tithi_index}", year)

    return generate


# --------------------------------------------------------------------------- #
# Rule tables
# --------------------------------------------------------------------------- #


def malayalam_rules() -> list[FestivalRule]:
    return [
        FestivalRule(
            key="chingam-1",
            name_native="ചിങ്ങം 1",
            name_english="Chingam 1 (Malayalam New Year)",
            category="cultural",
            is_public_holiday=False,
            rule_id="ML-SANKRANTI-MONTH-START",
            source_id="drik-malayalam-calendar-2027",
            generator=_ml_month_start_factory(1),
            status_other_years="review-needed",
            description_native="കൊല്ലവർഷത്തിലെ ആദ്യ ദിവസം; സിംഹ സംക്രാന്തിയോട് തുടങ്ങുന്നു.",
            description_english="First day of the Kollavarsham year, starting at Simha sankranti.",
            notes=(
                "CONFLICT A-01 / A-03: Month-start cutoff convention (rule C at 0.6 of "
                "daylight vs IMD rule A sunset cutoff) can shift Chingam 1 by 1 day; "
                "native reviewer confirmation required."
            ),
        ),
        FestivalRule(
            key="makaravilakku",
            name_native="മകരവിളക്ക്",
            name_english="Makaravilakku",
            category="religious",
            is_public_holiday=False,
            rule_id="ML-MAKARAM-1",
            source_id="imd-rp-1948se-en",
            generator=_ml_month_start_factory(6),
            description_english="Sabarimala Makaravilakku, on the first day of Makaram.",
            description_native="ശബരിമല മകരവിളക്ക്; മകരം ഒന്നിന്.",
        ),
        FestivalRule(
            key="vishu",
            name_native="വിഷു",
            name_english="Vishu",
            category="religious",
            is_public_holiday=True,
            rule_id="ML-VISHU",
            source_id="drik-vishu-2027",
            generator=_ml_month_start_factory(9),
            status_other_years="review-needed",
            description_native="മേടം ഒന്ന്; കേരളത്തിലെ വിഷു.",
            description_english="Medam 1, the Kerala astronomical new year.",
            notes=(
                "CONFLICT A-02: Transit-day observance (IMD festival list convention) "
                "vs Medam 1 solar month-start convention can differ by 1 day; "
                "native reviewer confirmation required."
            ),
        ),
        FestivalRule(
            key="first-onam",
            name_native="ഉത്രാടം ഓണം",
            name_english="First Onam (Uthradam)",
            category="cultural",
            is_public_holiday=True,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="prokerala-ml-2027-09",
            generator=_gen_first_onam,
            description_english="Uthradam nakshatra day in the month of Chingam, the first Onam day.",
            description_native="ചിങ്ങത്തിലെ ഉത്രാടം നക്ഷത്രദിവസം; ഓണത്തിന്റെ ഒന്നാം ദിവസം.",
        ),
        FestivalRule(
            key="thiruvonam-onam",
            name_native="തിരുവോണം",
            name_english="Thiruvonam (Onam)",
            category="cultural",
            is_public_holiday=True,
            rule_id="ML-ONAM-THIRUVONAM",
            source_id="drik-onam-2027",
            generator=_gen_onam,
            description_native="ചിങ്ങത്തിലെ തിരുവോണം നക്ഷത്രദിവസം; ഓണത്തിന്റെ പ്രധാന ദിവസം.",
            description_english="Shravana (Thiruvonam) nakshatra day in Chingam, the main Onam day.",
        ),
        FestivalRule(
            key="karkidaka-vavu",
            name_native="കർക്കിടക വാവ്",
            name_english="Karkidaka Vavu",
            category="religious",
            is_public_holiday=False,
            rule_id="ML-KARKIDAKA-VAVU",
            source_id="prokerala-ml-2027-08",
            generator=_gen_karkidaka_vavu,
            description_english="Amavasya of the month of Karkidakam (Bali offerings).",
            description_native="കർക്കിടക മാസത്തിലെ അമാവാസി.",
        ),
        FestivalRule(
            key="ashtami-rohini-kerala-sri-krishna-jayanthi",
            name_native="അഷ്ടമി രോഹിണി",
            name_english="Ashtami Rohini (Kerala Sri Krishna Jayanthi)",
            category="religious",
            is_public_holiday=False,
            rule_id="ML-NAKSHATRA-SUNRISE",
            source_id="drik-malayalam-calendar-2027",
            generator=lambda ctx, year: [],
            include_in_other_years=False,
            description_english=(
                "Kerala solar-calendar Sri Krishna Jayanthi. The published 2027 date "
                "does not follow from a simple Ashtami+Rohini combination, so it is "
                "omitted for 2026/2028 rather than guessed."
            ),
        ),
        FestivalRule(
            key="krishna-janmashtami",
            name_native="കൃഷ്ണ ജന്മാഷ്ടമി",
            name_english="Krishna Janmashtami",
            category="religious",
            is_public_holiday=False,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="prokerala-ml-2027-08",
            generator=_gen_janmashtami,
            description_english="Shravana Krishna Ashtami prevailing at sunrise (Smarta date).",
            description_native="ശ്രാവണ കൃഷ്ണ അഷ്ടമി.",
        ),
        FestivalRule(
            key="kerala-vinayaka-chaturthi",
            name_native="വിനായക ചതുർത്ഥി",
            name_english="Kerala Vinayaka Chaturthi",
            category="religious",
            is_public_holiday=False,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="drik-malayalam-calendar-2027",
            generator=_gen_vinayaka,
            description_english="Bhadrapada Shukla Chaturthi at sunrise.",
            description_native="ഭാദ്രപദ ശുക്ല ചതുർത്ഥി.",
        ),
        FestivalRule(
            key="mahanavami",
            name_native="മഹാനവമി",
            name_english="Mahanavami",
            category="religious",
            is_public_holiday=True,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="prokerala-ml-2027-10",
            generator=_gen_mahanavami,
            description_english="Ashwina Shukla Navami at sunrise.",
            description_native="ആശ്വിന ശുക്ല നവമി.",
        ),
        FestivalRule(
            key="vijayadashami-vidyarambham",
            name_native="വിജയദശമി",
            name_english="Vijayadashami (Vidyarambham)",
            category="religious",
            is_public_holiday=True,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="prokerala-ml-2027-10",
            generator=_gen_vijayadashami_kerala,
            description_english="Ashwina Shukla Dashami at sunrise (Kerala Vidyarambham).",
            description_native="ആശ്വിന ശുക്ല ദശമി; വിദ്യാരംഭം.",
        ),
        FestivalRule(
            key="deepavali-kerala",
            name_native="ദീപാവലി",
            name_english="Deepavali (Kerala)",
            category="religious",
            is_public_holiday=True,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="prokerala-ml-2027-10",
            generator=_gen_deepavali_kerala,
            status_other_years="review-needed",
            description_english="Kerala Naraka Chaturdashi (Kartika Krishna Chaturdashi).",
            description_native="കേരളത്തിൽ നരക ചതുർദശി.",
            notes=(
                "CONFLICT A-04: Kerala Naraka Chaturdashi vs Lakshmi Puja day can "
                "differ by 1 day across calendars; native reviewer confirmation required."
            ),
        ),
        FestivalRule(
            key="maha-shivaratri",
            name_native="മഹാശിവരാത്രി",
            name_english="Maha Shivaratri",
            category="religious",
            is_public_holiday=True,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="imd-rp-1948se-en",
            generator=_gen_shivaratri,
            description_english="Magha Krishna Chaturdashi prevailing at Vedic midnight.",
            description_native="മാഘ കൃഷ്ണ ചതുർദശി; രാത്രിയുടെ നിശീഥകാലത്ത്.",
        ),
        FestivalRule(
            key="good-friday",
            name_native="ദുഃഖവെള്ളി",
            name_english="Good Friday",
            category="religious",
            is_public_holiday=True,
            rule_id="EASTER-COMPUTATIO",
            source_id="imd-rp-1948se-en",
            generator=_gen_good_friday,
            status_other_years="calculated",
            description_english="Friday before Western Easter (Gregorian computus).",
        ),
        FestivalRule(
            key="easter-sunday",
            name_native="ഈസ്റ്റർ",
            name_english="Easter Sunday",
            category="religious",
            is_public_holiday=True,
            rule_id="EASTER-COMPUTATIO",
            source_id="imd-rp-1948se-en",
            generator=_gen_easter,
            status_other_years="calculated",
            description_english="Western Easter Sunday (Gregorian computus).",
        ),
        FestivalRule(
            key="id-ul-fitr",
            name_native="ഈദുൽ ഫിത്ർ",
            name_english="Id-ul-Fitr",
            category="religious",
            is_public_holiday=True,
            rule_id="MOON-SIGHTING",
            source_id="imd-rp-1948se-en",
            generator=_islamic_factory(10, 1),
            description_english="1 Shawwal (arithmetic Hijri; subject to crescent sighting +/-1 day).",
        ),
        FestivalRule(
            key="bakrid-id-ul-adha",
            name_native="ബക്റീദ്",
            name_english="Bakrid (Id-ul-Adha)",
            category="religious",
            is_public_holiday=True,
            rule_id="MOON-SIGHTING",
            source_id="prokerala-ml-2027-05",
            generator=_islamic_factory(12, 10),
            description_english="10 Dhu al-Hijjah (arithmetic Hijri; sighting dependent).",
        ),
        FestivalRule(
            key="milad-un-nabi",
            name_native="നബിദിനം",
            name_english="Milad-un-Nabi",
            category="religious",
            is_public_holiday=True,
            rule_id="MOON-SIGHTING",
            source_id="calendarlabs-kerala-2027",
            generator=_islamic_factory(3, 12),
            description_english="12 Rabi al-Awwal (arithmetic Hijri; sighting dependent).",
        ),
        FestivalRule(
            key="guruvayur-ekadasi",
            name_native="ഗുരുവായൂർ ഏകാദശി",
            name_english="Guruvayur Ekadasi",
            category="religious",
            is_public_holiday=False,
            rule_id="ML-EKADASI-SUNRISE",
            source_id="drik-malayalam-calendar-2027",
            generator=_gen_guruvayur_ekadasi,
            description_english="Vrischikam Shukla Ekadashi at sunrise.",
            description_native="വൃശ്ചിക ശുക്ല ഏകാദശി.",
        ),
        FestivalRule(
            key="mandala-pooja",
            name_native="മണ്ഡല പൂജ",
            name_english="Mandala Pooja",
            category="religious",
            is_public_holiday=False,
            rule_id="ML-MANDALA-POOJA",
            source_id="prokerala-ml-2027-12",
            generator=_gen_mandala_pooja,
            description_english="Forty-first day of the Sabarimala Mandalam (Vrischikam 1 + 40).",
        ),
        FestivalRule(
            key="republic-day",
            name_native="റിപ്പബ്ലിക് ദിനം",
            name_english="Republic Day",
            category="national",
            is_public_holiday=True,
            rule_id="FIXED-NATIONAL",
            source_id="imd-rp-1948se-en",
            generator=_fixed_date_factory(1, 26),
            status_other_years="calculated",
            statutory=True,
        ),
        FestivalRule(
            key="independence-day",
            name_native="സ്വാതന്ത്ര്യ ദിനം",
            name_english="Independence Day",
            category="national",
            is_public_holiday=True,
            rule_id="FIXED-NATIONAL",
            source_id="imd-rp-1948se-en",
            generator=_fixed_date_factory(8, 15),
            status_other_years="calculated",
            statutory=True,
        ),
        FestivalRule(
            key="gandhi-jayanti",
            name_native="ഗാന്ധി ജയന്തി",
            name_english="Gandhi Jayanti",
            category="national",
            is_public_holiday=True,
            rule_id="FIXED-NATIONAL",
            source_id="imd-rp-1948se-en",
            generator=_fixed_date_factory(10, 2),
            status_other_years="calculated",
            statutory=True,
        ),
        FestivalRule(
            key="ambedkar-jayanti",
            name_native="അംബേദ്കർ ജയന്തി",
            name_english="Ambedkar Jayanti",
            category="national",
            is_public_holiday=True,
            rule_id="FIXED-NATIONAL",
            source_id="imd-rp-1948se-en",
            generator=_fixed_date_factory(4, 14),
            status_other_years="calculated",
            statutory=True,
        ),
        FestivalRule(
            key="may-day",
            name_native="മേയ് ദിനം",
            name_english="May Day",
            category="national",
            is_public_holiday=True,
            rule_id="FIXED-NATIONAL",
            source_id="calendarlabs-kerala-2027",
            generator=_fixed_date_factory(5, 1),
            status_other_years="calculated",
            statutory=True,
        ),
        FestivalRule(
            key="christmas",
            name_native="ക്രിസ്മസ്",
            name_english="Christmas",
            category="religious",
            is_public_holiday=True,
            rule_id="FIXED-DATE",
            source_id="imd-rp-1948se-en",
            generator=_fixed_date_factory(12, 25),
            status_other_years="calculated",
            statutory=True,
        ),
    ]


def gujarati_rules() -> list[FestivalRule]:
    return [
        FestivalRule(
            key="uttarayan-makar-sankranti",
            name_native="ઉત્તરાયણ",
            name_english="Uttarayan (Makar Sankranti)",
            category="cultural",
            is_public_holiday=True,
            rule_id="GUJ-UTTARAYAN",
            source_id="drik-makar-sankranti-2027",
            generator=_gen_uttarayan,
            description_english="Day of the Sun's entry into Makara; moved to the next day if the ingress is after sunset.",
            description_native="સૂર્ય મકર રાશિમાં પ્રવેશે તે દિવસે; સૂર્યાસ્ત પછી પ્રવેશ હોય તો બીજા દિવસે.",
        ),
        FestivalRule(
            key="vasi-uttarayan",
            name_native="વસી ઉત્તરાયણ",
            name_english="Vasi Uttarayan",
            category="cultural",
            is_public_holiday=False,
            rule_id="GUJ-UTTARAYAN",
            source_id="prokerala-gu-2027-01",
            generator=_gen_vasi_uttarayan,
            description_english="Second day of the Uttarayan observance.",
        ),
        FestivalRule(
            key="vasant-panchami",
            name_native="વસંત પંચમી",
            name_english="Vasant Panchami",
            category="religious",
            is_public_holiday=False,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="imd-rp-1948se-en",
            generator=_gen_vasant_panchami,
            description_english="Magha Shukla Panchami at sunrise.",
        ),
        FestivalRule(
            key="maha-shivaratri",
            name_native="મહાશિવરાત્રી",
            name_english="Maha Shivaratri",
            category="religious",
            is_public_holiday=True,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="imd-rp-1948se-en",
            generator=_gen_shivaratri,
            description_english="Magha Krishna Chaturdashi prevailing at Vedic midnight.",
        ),
        FestivalRule(
            key="ramzan-id-ramazan-idul-fitr",
            name_native="રમઝાન ઈદ",
            name_english="Ramzan Id (Id-ul-Fitr)",
            category="religious",
            is_public_holiday=True,
            rule_id="MOON-SIGHTING",
            source_id="imd-rp-1948se-en",
            generator=_islamic_factory(10, 1),
            description_english="1 Shawwal (arithmetic Hijri; subject to crescent sighting +/-1 day).",
        ),
        FestivalRule(
            key="holika-dahan",
            name_native="હોળી દહન",
            name_english="Holika Dahan",
            category="religious",
            is_public_holiday=False,
            rule_id="GUJ-HOLI",
            source_id="imd-rp-1948se-en",
            generator=_gen_holika_dahan,
            description_english="Phalguna Purnima evening bonfire (rule checks sunrise Purnima).",
        ),
        FestivalRule(
            key="holi-dhuleti",
            name_native="હોળી ધૂળેટી",
            name_english="Holi / Dhuleti",
            category="cultural",
            is_public_holiday=True,
            rule_id="GUJ-HOLI",
            source_id="imd-rp-1948se-en",
            generator=_gen_holi,
            description_english="The day after Holika Dahan (Dhulandi).",
        ),
        FestivalRule(
            key="good-friday",
            name_native="ગુડ ફ્રાઇડે",
            name_english="Good Friday",
            category="religious",
            is_public_holiday=True,
            rule_id="EASTER-COMPUTATIO",
            source_id="imd-rp-1948se-en",
            generator=_gen_good_friday,
            status_other_years="calculated",
        ),
        FestivalRule(
            key="chaitra-navratri-begins",
            name_native="ચૈત્રી નવરાત્રિ",
            name_english="Chaitra Navratri begins",
            category="religious",
            is_public_holiday=False,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="imd-rp-1948se-en",
            generator=_gen_chaitra_navratri,
            description_english="Chaitra Shukla Pratipada (Gudi Padwa / Ugadi day).",
        ),
        FestivalRule(
            key="ram-navami",
            name_native="રામ નવમી",
            name_english="Ram Navami",
            category="religious",
            is_public_holiday=True,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="imd-rp-1948se-en",
            generator=_gen_ram_navami,
            description_english="Chaitra Shukla Navami at sunrise.",
        ),
        FestivalRule(
            key="bakrid-id-ul-adha",
            name_native="બકરીદ",
            name_english="Bakrid (Id-ul-Adha)",
            category="religious",
            is_public_holiday=True,
            rule_id="MOON-SIGHTING",
            source_id="calendarlabs-gujarat-2027",
            generator=_islamic_factory(12, 10),
            description_english="10 Dhu al-Hijjah (arithmetic Hijri; sighting dependent).",
        ),
        FestivalRule(
            key="raksha-bandhan",
            name_native="રક્ષાબંધન",
            name_english="Raksha Bandhan",
            category="religious",
            is_public_holiday=True,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="drik-gujarati-calendar-2027",
            generator=_gen_rakhi,
            description_english="Shravana Purnima at sunrise.",
        ),
        FestivalRule(
            key="janmashtami",
            name_native="જન્માષ્ટમી",
            name_english="Janmashtami",
            category="religious",
            is_public_holiday=True,
            rule_id="GUJ-JANMASHTAMI",
            source_id="drik-janmashtami-2027",
            generator=_gen_janmashtami,
            description_english="Shravana Krishna Ashtami (rule checks sunrise; Gujarat observes midnight).",
        ),
        FestivalRule(
            key="milad-un-nabi",
            name_native="નબી દિન",
            name_english="Milad-un-Nabi",
            category="religious",
            is_public_holiday=True,
            rule_id="MOON-SIGHTING",
            source_id="calendarlabs-gujarat-2027",
            generator=_islamic_factory(3, 12),
            description_english="12 Rabi al-Awwal (arithmetic Hijri; sighting dependent).",
        ),
        FestivalRule(
            key="ganesh-chaturthi",
            name_native="ગણેશ ચતુર્થી",
            name_english="Ganesh Chaturthi",
            category="religious",
            is_public_holiday=False,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="drik-gujarati-calendar-2027",
            generator=_gen_ganesh_chaturthi,
            description_english="Bhadrapada Shukla Chaturthi at sunrise.",
        ),
        FestivalRule(
            key="shardiya-navratri-begins",
            name_native="નવરાત્રિ આરંભ",
            name_english="Shardiya Navratri begins",
            category="religious",
            is_public_holiday=False,
            rule_id="GUJ-NAVRATRI",
            source_id="drik-gujarati-calendar-2027",
            generator=_gen_navratri,
            description_english="Ashwina Shukla Pratipada (Ghatasthapana).",
        ),
        FestivalRule(
            key="durga-ashtami",
            name_native="દુર્ગાષ્ટમી",
            name_english="Durga Ashtami",
            category="religious",
            is_public_holiday=False,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="drik-gujarati-calendar-2027",
            generator=_gen_durga_ashtami,
            description_english="Ashwina Shukla Ashtami in the aparahna (Gujarat observance).",
        ),
        FestivalRule(
            key="dussehra-vijayadashami",
            name_native="દશેરા",
            name_english="Dussehra (Vijayadashami)",
            category="religious",
            is_public_holiday=True,
            rule_id="GUJ-DUSSEHRA",
            source_id="drik-gujarati-calendar-2027",
            generator=_gen_dussehra,
            status_other_years="review-needed",
            description_english="Ashwina Shukla Dashami in the aparahna (Gujarat Vijayadashami).",
            notes=(
                "CONFLICT A-06: Aparahna Dashami (Gujarat convention) vs sunrise "
                "Dashami can differ by 1 day across calendars; native reviewer confirmation required."
            ),
        ),
        FestivalRule(
            key="vagh-baras",
            name_native="વાઘ બારસ",
            name_english="Vagh Baras",
            category="religious",
            is_public_holiday=False,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="drik-gujarati-calendar-2027",
            generator=_gen_pre_diwali_tithi(27),
            description_english="Krishna Dwadashi before Diwali (Govatsa Dwadashi).",
        ),
        FestivalRule(
            key="dhanteras",
            name_native="ધનતેરસ",
            name_english="Dhanteras",
            category="religious",
            is_public_holiday=False,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="drik-gujarati-calendar-2027",
            generator=_gen_pre_diwali_tithi(28),
            description_english="Krishna Trayodashi before Diwali.",
        ),
        FestivalRule(
            key="kali-chaudas-roop-chaudas-naraka-chaturdashi",
            name_native="કાળી ચૌદસ",
            name_english="Kali Chaudas (Roop Chaudas / Naraka Chaturdashi)",
            category="religious",
            is_public_holiday=False,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="drik-gujarati-calendar-2027",
            generator=_gen_pre_diwali_tithi(29),
            description_english="Krishna Chaturdashi before Diwali.",
        ),
        FestivalRule(
            key="diwali-lakshmi-puja",
            name_native="દિવાળી",
            name_english="Diwali (Lakshmi Puja)",
            category="religious",
            is_public_holiday=True,
            rule_id="GUJ-DIWALI",
            source_id="drik-gujarati-diwali-calendar-2027",
            generator=_gen_diwali,
            description_english="Kartika amavasya at pradosh.",
        ),
        FestivalRule(
            key="bestu-varas-gujarati-new-year",
            name_native="બેસતું વરસ",
            name_english="Bestu Varas (Gujarati New Year)",
            category="cultural",
            is_public_holiday=True,
            rule_id="GUJ-BESTU-VARAS",
            source_id="drik-gujarati-newyear-2027",
            generator=_gen_bestu_varas,
            description_english="Kartak Shukla Pratipada; the Gujarati accounting new year.",
        ),
        FestivalRule(
            key="bhai-beej",
            name_native="ભાઈ બીજ",
            name_english="Bhai Beej",
            category="religious",
            is_public_holiday=True,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="drik-gujarati-calendar-2027",
            generator=_gen_bhai_beej,
            description_english="Kartika Shukla Dwitiya, the day after the Gujarati new year.",
        ),
        FestivalRule(
            key="labh-pancham",
            name_native="લાભ પાંચમ",
            name_english="Labh Pancham",
            category="religious",
            is_public_holiday=False,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="drik-gujarati-calendar-2027",
            generator=_gen_labh_pancham,
            description_english="Kartika Shukla Panchami after the new year.",
        ),
        FestivalRule(
            key="dev-diwali",
            name_native="દેવ દિવાળી",
            name_english="Dev Diwali",
            category="religious",
            is_public_holiday=False,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="drik-gujarati-calendar-2027",
            generator=_gen_dev_diwali,
            description_english="Kartika Purnima.",
        ),
        FestivalRule(
            key="republic-day",
            name_native="પ્રજાસત્તાક દિવસ",
            name_english="Republic Day",
            category="national",
            is_public_holiday=True,
            rule_id="FIXED-NATIONAL",
            source_id="imd-rp-1948se-en",
            generator=_fixed_date_factory(1, 26),
            status_other_years="calculated",
            statutory=True,
        ),
        FestivalRule(
            key="independence-day",
            name_native="સ્વાતંત્ર્ય દિવસ",
            name_english="Independence Day",
            category="national",
            is_public_holiday=True,
            rule_id="FIXED-NATIONAL",
            source_id="imd-rp-1948se-en",
            generator=_fixed_date_factory(8, 15),
            status_other_years="calculated",
            statutory=True,
        ),
        FestivalRule(
            key="gandhi-jayanti",
            name_native="ગાંધી જયંતિ",
            name_english="Gandhi Jayanti",
            category="national",
            is_public_holiday=True,
            rule_id="FIXED-NATIONAL",
            source_id="imd-rp-1948se-en",
            generator=_fixed_date_factory(10, 2),
            status_other_years="calculated",
            statutory=True,
        ),
        FestivalRule(
            key="dr-b-r-ambedkar-jayanti",
            name_native="અંબેડકર જયંતિ",
            name_english="Dr. B. R. Ambedkar Jayanti",
            category="national",
            is_public_holiday=True,
            rule_id="FIXED-NATIONAL",
            source_id="imd-rp-1948se-en",
            generator=_fixed_date_factory(4, 14),
            status_other_years="calculated",
            statutory=True,
        ),
        FestivalRule(
            key="christmas",
            name_native="નાતાલ",
            name_english="Christmas",
            category="religious",
            is_public_holiday=True,
            rule_id="FIXED-DATE",
            source_id="imd-rp-1948se-en",
            generator=_fixed_date_factory(12, 25),
            status_other_years="calculated",
            statutory=True,
        ),
    ]


def rules_for(region: RegionConfig) -> list[FestivalRule]:
    if region.key == "malayalam":
        return malayalam_rules()
    if region.key == "gujarati":
        return gujarati_rules()
    raise SystemExit(f"no festival rules for region {region.key!r}")  # pragma: no cover


# --------------------------------------------------------------------------- #
# Assembly: rules + reference authority
# --------------------------------------------------------------------------- #


def _reference_instance(
    row: ReferenceFestival,
    source_id: str,
    fallback_rule: FestivalRule | None = None,
) -> FestivalInstance:
    return FestivalInstance(
        day=row.day,
        key=slugify(row.name_english),
        name_native=row.name_native,
        name_english=row.name_english,
        category=row.category,
        is_public_holiday=row.is_public_holiday,
        rule_id=row.rule_id,
        source_id=source_id,
        verification_status=row.verification_status,
        description_native=fallback_rule.description_native if fallback_rule else None,
        description_english=fallback_rule.description_english if fallback_rule else None,
        notes=row.notes or None,
    )


def generate_year(ctx: CalendarContext, year: int) -> list[FestivalInstance]:
    """Rule-engine output for one Gregorian year (no reference override)."""
    out: list[FestivalInstance] = []
    for rule in rules_for(ctx.region):
        if not rule.include_in_other_years:
            continue
        try:
            days = rule.generator(ctx, year)
        except KeyError:
            continue
        for day in days:
            if day.year != year:
                continue
            out.append(
                FestivalInstance(
                    day=day,
                    key=rule.key,
                    name_native=rule.name_native,
                    name_english=rule.name_english,
                    category=rule.category,
                    is_public_holiday=rule.is_public_holiday,
                    rule_id=rule.rule_id,
                    source_id=rule.source_id,
                    verification_status=rule.status_other_years,
                    description_native=rule.description_native,
                    description_english=rule.description_english,
                    notes=rule.notes,
                )
            )
    return out


def build_festivals(
    ctx: CalendarContext, start: date, end: date
) -> tuple[list[FestivalInstance], list[Finding]]:
    """Festival records for the coverage window, with reference authority for 2027."""
    findings: list[Finding] = []
    reference_by_year: dict[int, list[ReferenceFestival]] = {}
    for row in ctx.reference_festivals:
        reference_by_year.setdefault(row.day.year, []).append(row)

    source_ids = {s["id"] for s in ctx.reference_sources}
    url_to_source = _build_url_lookup(ctx.reference_sources)
    fallback_source = "pipeline-native-name-tables"

    instances: list[FestivalInstance] = []
    years = range(start.year, end.year + 1)
    # Rules deliberately not generated for years without an external reference must
    # leave a visible audit trail rather than disappearing silently.
    for rule in rules_for(ctx.region):
        if rule.include_in_other_years:
            continue
        omitted_years = [year for year in years if year not in reference_by_year]
        if omitted_years:
            findings.append(
                Finding(
                    code="RULE_OMITTED_FOR_UNREFERENCED_YEARS",
                    severity="info",
                    message=(
                        f"{rule.name_english} ({rule.key}) omitted for "
                        f"{omitted_years}: the rule cannot be stated precisely from a "
                        f"citable source, so no date is invented"
                    ),
                )
            )
    for year in years:
        generated = generate_year(ctx, year)
        in_coverage = [
            i
            for i in generated
            if start <= i.day <= end
        ]
        if year not in reference_by_year:
            instances.extend(in_coverage)
            continue

        reference = reference_by_year[year]
        rules_by_key = {rule.key: rule for rule in rules_for(ctx.region)}
        by_name = {slugify(row.name_english): row for row in reference}
        generated_by_name = {slugify(i.name_english): i for i in in_coverage}

        # 1. Reference rows are authoritative for this year.
        for row in reference:
            source_id = _resolve_source_id(row.source_urls, source_ids, url_to_source)
            if source_id is None:
                findings.append(
                    Finding(
                        code="REFERENCE_SOURCE_UNMAPPED",
                        severity="warning",
                        message=(
                            f"no source registry entry for reference row "
                            f"{row.name_english} ({row.day}); referenced URL(s): "
                            f"{'; '.join(row.source_urls)}"
                        ),
                    )
                )
                source_id = fallback_source
            # Also match Ramzan Id key differences (e.g. id-ul-fitr alias).
            row_key = slugify(row.name_english)
            fallback_rule = rules_by_key.get(row_key)
            if fallback_rule is None and "id-ul-fitr" in row_key:
                fallback_rule = rules_by_key.get("ramzan-id-ramazan-idul-fitr")
            instance = _reference_instance(row, source_id, fallback_rule=fallback_rule)
            if start <= row.day <= end:
                instances.append(instance)

            # 2. Compare with the rule engine.
            generated_match = generated_by_name.get(row_key)
            if generated_match is None:
                findings.append(
                    Finding(
                        code="REFERENCE_WITHOUT_RULE",
                        severity="info",
                        message=(
                            f"reference row {row.name_english} ({row.day}) has no "
                            f"matching rule-engine output for {year}"
                        ),
                    )
                )
            elif generated_match.day != row.day:
                findings.append(
                    Finding(
                        code="REFERENCE_RULE_DATE_MISMATCH",
                        severity="warning",
                        message=(
                            f"{row.name_english} {year}: reference {row.day} vs "
                            f"rule engine {generated_match.day} "
                            f"({abs((generated_match.day - row.day).days)} day(s))"
                        ),
                    )
                )

        # 3. Rule-engine entries the reference CSV omits: keep only statutory ones
        #    (fixed national dates), which are definitional rather than observed.
        for instance in in_coverage:
            if slugify(instance.name_english) in by_name:
                continue
            rule = rules_by_key.get(instance.key)
            if rule is not None and rule.statutory:
                instances.append(instance)
                findings.append(
                    Finding(
                        code="STATUTORY_ADDED",
                        severity="info",
                        message=(
                            f"{instance.name_english} ({instance.day}) added for "
                            f"{year} as a fixed statutory holiday not present in the "
                            f"reference CSV"
                        ),
                    )
                )
            else:
                findings.append(
                    Finding(
                        code="RULE_EXTRA_NOT_IN_REFERENCE",
                        severity="info",
                        message=(
                            f"rule-engine entry {instance.name_english} "
                            f"({instance.day}) is not in the 2027 reference CSV; "
                            f"dropped for {year}"
                        ),
                    )
                )

    # Validate the Kollavarsham month starts against the research CSV.
    findings.extend(validate_month_starts(ctx))

    instances.sort(key=lambda i: (i.day, i.key))
    return instances, findings


def validate_month_starts(ctx: CalendarContext) -> list[Finding]:
    findings: list[Finding] = []
    for row in ctx.reference_month_starts:
        expected = date.fromisoformat(row["date_iso"])
        month_index = int(row["month_index"])
        try:
            start = ctx.malayalam.month_start(month_index, expected.year)
        except KeyError:
            findings.append(
                Finding(
                    code="MONTH_START_MISSING",
                    severity="error",
                    message=f"reference month start {row['date_iso']} not computed",
                )
            )
            continue
        if start.start_day != expected:
            findings.append(
                Finding(
                    code="MONTH_START_MISMATCH",
                    severity="error",
                    message=(
                        f"Malayalam month {row['month_english']} starts "
                        f"{start.start_day} from astronomy, reference says {expected}"
                    ),
                )
            )
    return findings


def _build_url_lookup(sources: list[dict]) -> dict[str, str]:
    """Map normalised URLs to source ids.

    Two keys per source: the full URL including its query string, and the
    query-stripped URL.  The query matters: Prokerala URLs for different months share
    the same path and differ only in ``?year=../&month=..``.
    """
    lookup: dict[str, str] = {}
    for source in sources:
        url = source.get("url") or ""
        lookup[_normalise_url(url, keep_query=True)] = source["id"]
        lookup.setdefault(_normalise_url(url, keep_query=False), source["id"])
    return lookup


def _normalise_url(url: str, keep_query: bool = False) -> str:
    stripped = url.split("#", 1)[0]
    if not keep_query:
        stripped = stripped.split("?", 1)[0]
    return stripped.rstrip("/").lower()


def _resolve_source_id(
    urls: tuple[str, ...], source_ids: set[str], url_to_source: dict[str, str]
) -> str | None:
    # 1. Exact URL (including query string) - unambiguous.
    for url in urls:
        full = _normalise_url(url, keep_query=True)
        if full in url_to_source:
            return url_to_source[full]
    # 2. Query-stripped URL, but only if it maps to a single source id.
    path_map: dict[str, set[str]] = {}
    for key, source_id in url_to_source.items():
        path_map.setdefault(key.split("?", 1)[0], set()).add(source_id)
    for url in urls:
        path = _normalise_url(url, keep_query=False)
        candidates = path_map.get(path, set())
        if len(candidates) == 1:
            return next(iter(candidates))
    # 3. Unique prefix match (last resort, e.g. a trailing slash difference).
    for url in urls:
        full = _normalise_url(url, keep_query=True)
        matches = {
            source_id
            for key, source_id in url_to_source.items()
            if full.startswith(key) or key.startswith(full)
        }
        if len(matches) == 1:
            return next(iter(matches))
    return None
