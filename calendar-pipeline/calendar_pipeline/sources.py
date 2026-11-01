"""Source registry for the pipeline.

The research pass delivered 34 citable ``SourceRecord``s in
``content/reference/sources.json`` (official IMD panchang editions, Drik Panchang,
Prokerala, CalendarLabs, Wikipedia background).  This module adds the sources that
justify the *pipeline's own* algorithm choices - ephemeris, ayanamsa, precession
model, native-name tables, calendar arithmetics - so that every festival record and
every dataset can point at recorded evidence as the contract requires.
"""

from __future__ import annotations

from .model import SourceRecord

ACCESSED_ON = "2026-11-01"

PIPELINE_SOURCES: tuple[SourceRecord, ...] = (
    SourceRecord(
        id="pipeline-jpl-de421",
        title="JPL Planetary and Lunar Ephemeris DE421 (de421.bsp)",
        publisher="Jet Propulsion Laboratory, California Institute of Technology / NASA",
        url="https://ssd.jpl.nasa.gov/ftp/eph/planets/bsp/de421.bsp",
        accessedOn=ACCESSED_ON,
        notes=(
            "Numerical integration DE421 (1900-2050) used by Skyfield for the Sun, "
            "Moon and Earth positions. Bundled in-repo at .toolchain/skyfield/de421.bsp "
            "(SHA-256 a20a7139da04cbc462454634918e9a9ca69127044e2cc9d4f9c16e238d2deedc); "
            "the JPL host is TLS-intercepted on the build machine, so the identical file "
            "was extracted from the PyPI 'skyfield-data' 7.0.0 data package."
        ),
    ),
    SourceRecord(
        id="pipeline-skyfield",
        title="Skyfield: high-precision astronomy for Python",
        publisher="Brandon Rhodes",
        url="https://rhodesmill.org/skyfield/",
        accessedOn=ACCESSED_ON,
        notes=(
            "Library used for apparent positions, almanac sunrise/sunset (USNO "
            "definition: Sun centre 0.8333 deg below the horizon) and root-finding."
        ),
    ),
    SourceRecord(
        id="pipeline-swisseph-lahiri-table",
        title="Lahiri (Chitrapaksha) ayanamsa values 1900-2030 (Swiss Ephemeris tabulation)",
        publisher="Vastu Guruji (values computed with Swiss Ephemeris 2.10)",
        url="https://vastuguruji.com/ayanamsa-calculation/",
        accessedOn=ACCESSED_ON,
        notes=(
            "Reference ayanamsa table used as a regression fixture: 2000-01-01 "
            "23 deg 51' 26\", 2025 24 deg 12' 23\", 2026 24 deg 13' 13\", 2027 24 deg "
            "14' 03\", 2028 24 deg 14' 54\" (1 January 00:00 UT). The pipeline anchors "
            "the Lahiri definition on the 2000 value and propagates it with IAU 2006 "
            "precession; agreement is <1 arcsecond (asserted by the test suite)."
        ),
    ),
    SourceRecord(
        id="pipeline-iau2006-precession",
        title="Expressions for IAU 2000 precession corrections (accumulated general precession)",
        publisher="Capitaine, N.; Wallace, P. T.; Chapront, J. - Astronomy & Astrophysics 412, 567",
        url="https://doi.org/10.1051/0004-6361:20031541",
        accessedOn=ACCESSED_ON,
        notes=(
            "IAU 2006 accumulated general precession in longitude, used to propagate the "
            "Lahiri ayanamsa: p_A = 5028.796195 T + 1.1054348 T^2 + ... arcsec."
        ),
    ),
    SourceRecord(
        id="pipeline-imd-definitions",
        title="Rashtriya Panchang - Explanation (tithi, nakshatra, ayanamsa and day definitions)",
        publisher="Positional Astronomy Centre, India Meteorological Department",
        url="https://packolkata.imd.gov.in/panchang/en/explanation",
        accessedOn=ACCESSED_ON,
        notes=(
            "Definitions followed by the pipeline: tithi = 12 deg Sun-Moon elongation, "
            "nakshatra = 13 deg 20 min, sunrise-to-sunrise day, increasing nirayana "
            "ayanamsa for rasi/nakshatra transits, amanta lunar month."
        ),
    ),
    SourceRecord(
        id="pipeline-native-name-tables",
        title="Malayalam and Gujarati month / nakshatra / tithi name tables",
        publisher="Project pipeline (compiled from Drik Panchang regional calendars and Wikipedia)",
        url="https://www.drikpanchang.com/gujarati/panchang/gujarati-month-panchang.html",
        accessedOn=ACCESSED_ON,
        notes=(
            "Native-script month, nakshatra, paksha and tithi names in "
            "calendar_pipeline/names.py. Gujarati tithi names follow printed Gujarati "
            "panchang usage (Sud Padvo, Vad Amas, ...). Orthography has NOT been signed "
            "off by a native reviewer; flagged in the manifest and validation report."
        ),
    ),
    SourceRecord(
        id="pipeline-gregorian-computus",
        title="Computus (Gregorian Easter) algorithm",
        publisher="Wikipedia contributors",
        url="https://en.wikipedia.org/wiki/Computus",
        accessedOn=ACCESSED_ON,
        notes=(
            "Anonymous Gregorian algorithm used for Easter Sunday and Good Friday; "
            "exact arithmetic, no astronomy. Cross-checked against the IMD 1948 SE "
            "entries: Good Friday 2027-03-26, Easter 2027-03-28."
        ),
    ),
    SourceRecord(
        id="pipeline-tabular-islamic-calendar",
        title="Tabular Islamic calendar (Kuwaiti algorithm)",
        publisher="Wikipedia contributors",
        url="https://en.wikipedia.org/wiki/Tabular_Islamic_calendar",
        accessedOn=ACCESSED_ON,
        notes=(
            "Arithmetic Hijri calendar used only for sighting-dependent observances "
            "(Id-ul-Fitr, Bakrid, Milad). Reproduces the 2027 cross-checked dates "
            "(2027-03-10, 2027-05-17, 2027-08-15) with zero offset, but Indian dates "
            "can shift +/-1 day with local crescent sighting, so these records are "
            "always labelled calculated and never reference-verified."
        ),
    ),
    SourceRecord(
        id="pipeline-day-segments",
        title="Rahu Kaal, Gulika Kaal and Yamaganda Kaal (daytime eight-fold division)",
        publisher="Drik Panchang (panchang rule reference)",
        url="https://www.drikpanchang.com/panchang/rahu-kaal.html",
        accessedOn=ACCESSED_ON,
        notes=(
            "Rule used for DayRecord.rahukalam*/gulikakalam*/yamagandam*: the local "
            "sunrise-to-sunset day is divided into 8 equal segments and the classical "
            "weekday cycle selects one segment for each period (weekday letters "
            "Sun..Sat, segment numbers 1-8). Rahukalam: Sun 8, Mon 2, Tue 7, Wed 5, "
            "Thu 6, Fri 4, Sat 3. Gulikakalam: Sun 7, Mon 6, Tue 5, Wed 4, Thu 3, "
            "Fri 2, Sat 1. Yamagandam: Sun 5, Mon 4, Tue 3, Wed 2, Thu 1, Fri 7, "
            "Sat 6. The instants are computed by this pipeline from its own "
            "sunrise/sunset calculation for the regional reference location; only "
            "the rule/mapping is taken from the reference, never a time."
        ),
    ),
)


def all_sources(reference_sources: list[dict]) -> list[SourceRecord]:
    """Research registry first, then pipeline additions (deduplicated by id)."""
    seen: set[str] = set()
    out: list[SourceRecord] = []
    for row in reference_sources:
        if row["id"] in seen:
            continue
        seen.add(row["id"])
        out.append(
            SourceRecord(
                id=row["id"],
                title=row.get("title", ""),
                publisher=row.get("publisher", ""),
                url=row.get("url", ""),
                accessedOn=row.get("accessedOn", ACCESSED_ON),
                notes=row.get("notes", ""),
            )
        )
    for source in PIPELINE_SOURCES:
        if source.id in seen:
            continue
        seen.add(source.id)
        out.append(source)
    out.sort(key=lambda s: s.id)
    return out
