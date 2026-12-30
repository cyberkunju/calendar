# India Calendar 2027 — offline data pipeline

Builds the data for the *India Calendar 2027* apps. `python -m calendar_pipeline` builds the
Malayalam and Gujarati datasets described below. `python -m calendar_pipeline.editions` builds
the other 30 from [`content/editions/`](../content/editions/README.md). Output is in
`content/datasets/<app>/`.

The two rule-based datasets:

| region | dataset id | locale | reference location | calendar |
|---|---|---|---|---|
| Malayalam | `malayalam-2027.5` | `ml-IN` | Thiruvananthapuram (8.5241 N, 76.9366 E, 10 m) | Kollavarsham solar (12 sidereal months) |
| Gujarati | `gujarati-2027.5` | `gu-IN` | Ahmedabad (23.0225 N, 72.5714 E, 53 m) | Vikram Samvat, amanta lunar, Kartakadi |

Coverage: **2026-01-01 … 2028-12-31 inclusive (1,096 days)** — "today" (2026‑11‑01), the
whole of 2027 and both year transitions. Output shapes and accuracy rules are fixed by
[`docs/architecture/technical-contract.md`](../docs/architecture/technical-contract.md).

Dataset revision **`.5`** (generator `1.2.2`) corrects festival dates and rules, applies the
official Gujarat and Kerala holiday lists for 2026 and 2027, adds `altDate` to disputed rows
and writes every description in the native language as well as English.

**Calendar values are computed.** All planetary positions come from JPL DE421 through
Skyfield; month boundaries, tithis, nakshatras and sunrise/sunset are solved numerically.
The date *inputs* are the researched 2027 reference CSVs, the official holiday-list
corrections (`content/reference/official-holiday-overrides.csv`) and fixed statutory dates
such as 26 January.

---

## 1. Quick start

```powershell
# from the repository root
$env:PYTHONPATH = "$PWD\.pylibs;$PWD\calendar-pipeline"   # deps + package dir
python -m calendar_pipeline build --all   # build both regions (~15 s total)
python -m calendar_pipeline validate --all
python -m pytest tests/pipeline -q         # 178 tests, ~45 s
```

Reproduce from a clean checkout:

```powershell
# 1. dependencies into .pylibs (no pip temp files; see note below)
python calendar-pipeline/tools/bootstrap_pylibs.py

# 2. JPL DE421 ephemeris into .toolchain/skyfield (16.8 MB)
python calendar-pipeline/tools/fetch_ephemeris.py

# 3. build, validate, test
$env:PYTHONPATH = "$PWD\.pylibs;$PWD\calendar-pipeline"
python -m calendar_pipeline build --all
python -m calendar_pipeline validate --all
python -m pytest tests/pipeline -q
```

(`cd calendar-pipeline` first works too; then `PYTHONPATH` only needs `.pylibs`.)

### Environment notes

* **Why `bootstrap_pylibs.py` instead of pip.** `python -m pip install --target .pylibs`
  fails on this build machine: pip writes ephemeral `*.whl.metadata` files into its temp
  directory and the OS sandbox denies those writes (even with `TMPDIR` inside the
  workspace). The bootstrap script asks the PyPI JSON API for the newest compatible wheel
  of each dependency, downloads it and unzips it into `.pylibs` — equivalent to installing
  these packages, with no pip temp-file machinery. Verified contents: `numpy 2.5.4`,
  `skyfield 1.55`, `pytest 9.2.0` (+ jplephem, sgp4, certifi, pytest deps).
* **Why the ephemeris comes from PyPI.** The JPL hosts (`ssd.jpl.nasa.gov` and
  `naif.jpl.nasa.gov`) are TLS-intercepted on this machine and fail certificate
  verification. `tools/fetch_ephemeris.py` therefore extracts `de421.bsp` from the
  `skyfield-data` 7.0.0 wheel (the same JPL file, SHA‑256
  `a20a7139da04cbc462454634918e9a9ca69127044e2cc9d4f9c16e238d2deedc`, 16,788,480 bytes)
  into `.toolchain/skyfield/`, which is where Skyfield's `Loader` data directory points.
  Nothing depends on a user-home cache.
* `.pylibs/` and `.toolchain/` are machine-local and git-ignored; `content/` is committed.

---

## 2. Outputs

Per region, in `content/datasets/<region>/`:

| file | purpose |
|---|---|
| `calendar-2027.json` | canonical seed consumed by the app (~1.3 MB) |
| `days.csv` | human-reviewable day dump (1,096 rows) |
| `festivals.csv` | human-reviewable festival dump |
| `manifest.json` | dataset id, coverage, counts, status histogram, SHA‑256 of every data file, provenance notes |
| `calendar-2027.sqlite` | optional QA artifact (not shipped): tables `day`, `festival`, `source`, `metadata`, snake_case columns |

Pipeline QA artifacts:

* `calendar-pipeline/reports/validation-report.json` — machine-readable, per-check results
  for both datasets (`validate`: 50 checks Malayalam / 51 Gujarati; `build` adds one for
  rule findings).
* `calendar-pipeline/reports/validation-report.md` — same, human-readable.
* `calendar-pipeline/reports/build-report.json` — every rule/reference finding of the last
  build (mismatches, omissions, statutory additions) with severity and audit message.

CLI:

```
python -m calendar_pipeline build --all
python -m calendar_pipeline build --region malayalam [--start 2026-01-01 --end 2028-12-31]
python -m calendar_pipeline build --region gujarati --no-write      # compute, don't touch content/
python -m calendar_pipeline validate --all
python -m calendar_pipeline ayanamsa-check                        # ayanamsa regression fixture
```

Run it from the repository root with `calendar-pipeline` importable
(`PYTHONPATH=.pylibs` plus the package directory; `python -m` from the repo root works
because `calendar-pipeline/` contains the package).

---

## 3. Architecture

```
calendar-pipeline/
  calendar_pipeline/
    config.py        coverage, regions, locations, the 0.6 daylight-cutoff constant, dataset ids
    ayanamsa.py      Lahiri/Chitrapaksha ayanamsa (IAU 2006 precession anchored on the published 2000.0 value)
    astronomy.py     Skyfield wrapper: sidereal Sun/Moon longitude, ingress/tithi/nakshatra root-finding,
                     sunrise/sunset (USNO definition, 0.8333 deg)
    lunar.py         Panchanga per-day values + muhurta windows, amanta month table (incl. Adhika),
                     Easter computus, tabular Hijri
    malayalam.py     Kollavarsham months (sankranti + rule C), year numbering, day numbering
    gujarati.py      Vikram Samvat amanta months, paksha/tithi days, Kartakadi year numbering
    names.py         native Malayalam/Gujarati month, nakshatra, tithi, paksha names
    segments.py      Rahukalam/Gulikakalam/Yamagandam: 8-way daytime division + weekday cycle
    context.py       per-region context + reference-CSV and official-override loaders
    festivals.py     festival rule engine + 2027 reference and official-list layers
    anchors.py       confirmed 2027 anchors used only by validation/tests
    model.py         contract-shaped records and the day-table builder
    output.py        JSON / CSV / SQLite / manifest writers
    validate.py      invariants, reference cross-checks, SQLite parity, report writer
    build.py         orchestration; cli.py / __main__.py  CLI
  tools/             bootstrap, ephemeris fetch, probes, rule-calibration audit
  reports/           validation report artifacts
tests/pipeline/      pytest suite (astronomy, coverage, schema, per-region rules, festivals, SQLite, reports, reproducibility)
```

Pipeline flow: `CalendarContext` (astronomy + panchanga + month tables) → festival rules
(+ 2027 reference, then official lists) → day records (+ day segments) → writers → validator → report.

---

## 4. Astronomy and conventions

* **Ephemeris:** JPL DE421 (`de421.bsp`, 1900–2050) via Skyfield.
* **Sidereal longitudes:** apparent geocentric position reduced to the **mean** ecliptic and
  equinox of date (precession applied, nutation removed), then minus the Lahiri ayanamsa.
  The mean-equinox convention was selected empirically: it reproduces the four official
  **IMD Rashtriya Panchang Saka-1948 ingress instants within 0.6 minutes**, whereas keeping
  nutation in makes them ~4 minutes early.
* **Ayanamsa:** anchored on the published Lahiri (Chitrapaksha) value for 2000-01-01
  (23°51′26″) and propagated with the IAU 2006 accumulated general precession. Agreement
  with the published Swiss Ephemeris Lahiri table 2000/2025/2026/2027/2028 is **< 1 arcsecond**
  (`pytest tests/pipeline/test_astronomy.py`, `python -m calendar_pipeline ayanamsa-check`).
* **Boundary instants** are found by bracketing on a coarse grid and bisecting to one second:
  sankrantis (Sun crossing 30° multiples), tithi changes (Sun–Moon elongation crossing 12°
  multiples), nakshatra changes (Moon crossing 13°20′ multiples).
* **Sunrise/sunset** for the regional reference location using the USNO definition
  (Sun centre 0.8333° below the horizon), reported in Asia/Kolkata (+05:30, no DST).
* Independent validation of the Moon/tithi engine: Drik Panchang's published Thiruvonam
  nakshatra begin/end (02:58 IST 12 Sep → 06:04 IST 13 Sep 2027) and Pratipada begin
  (19:05 IST 29 Oct 2027) are reproduced within 2 minutes (asserted in tests).

---

## 5. Regional rules

### Malayalam (Kollavarsham)

* 12 sidereal solar months, Chingam = Simha … Karkidakam = Karkata; a month starts at the
  corresponding sankranti.
* **Month-start rule "C"** (conflict A‑03): the month begins on the civil day of the ingress
  if the ingress is before the end of *madhyahna* — `sunrise + 0.6 × daylight` — otherwise on
  the next day. The 0.6 is the single tunable constant
  (`config.MALAYALAM_DAYLIGHT_CUTOFF_FRACTION`, traditional start of *aparahna*); it
  reproduces **all 12 published 2027 month starts** and the 2026 datapoints that rule out a
  noon or sunset cutoff (Mithuna 2026‑06‑15 12:53 same day, Kanya 2027‑09‑17 14:02 next day).
* **Year numbering:** Chingam 1 of Gregorian year *Y* starts Kollavarsham *Y* − 824
  (Chingam 1 2026‑08‑17 → 1202; 2027‑08‑18 → 1203).
* Day of month = civil date − month start + 1 (dense 1..32 numbering).
* Nakshatra and tithi are the values at local sunrise (Kerala panchangam convention).

### Gujarati (Vikram Samvat, amanta)

* A month begins on the first sunrise after the new moon. If Shukla Pratipada is *kshaya*
  (it touches no sunrise), the month begins on the new-moon day itself, so day 1 always
  exists (7 months in the window; the sunrise tithi that day is Amas). The month name is fixed
  by the sidereal solar sign the Sun occupies **at that new moon** (new moon in Meena →
  Chaitra, Mesha → Vaishakha, …). This reproduces the published Gujarati starts Posh 1 =
  2027‑01‑08, Phaguna 1 = 2027‑03‑09, Kartak 1 = 2027‑10‑30.
* **Adhika (intercalary) months:** a lunar month during which the Sun does not change sign.
  Detected on the new-moon interval, so **Adhika Jyeshtha 2026 = 2026‑05‑17…2026‑06‑15**
  (followed by Nija Jyeshtha) matches the published panchang; the month name is rendered
  `અધિક જેઠ` / "Adhika Jeth". Festival rules anchor on the regular (Nija) month.
* Printed day tithi = tithi at sunrise. Consequently a *kshaya* tithi is skipped and a
  *vriddhi* tithi repeats, as a printed Gujarati calendar shows.
* **Vikram Samvat year** turns over at Kartak (Kartak 1 of Gregorian year *Y* opens
  *Y* + 57): 2026‑11‑10 → 2083, 2027‑10‑30 → 2084, 2028‑10‑18 → 2085.
* `traditionalDay` is the 1..30 amanta day number (Sud 1–15 then Vad 1–15), i.e. the printed
  tithi number.

---

## 6. Day segments: Rahukalam / Gulikakalam / Yamagandam

The print-style day page shows the three inauspicious daytime periods. They are the eight
equal divisions of the **local sunrise → sunset** day, selected by the classical weekday
cycle (same order as the weekday rulers, Sun…Sat):

| weekday | Rahukalam | Gulikakalam | Yamagandam |
|---|---|---|---|
| Sunday | 8th | 7th | 5th |
| Monday | 2nd | 6th | 4th |
| Tuesday | 7th | 5th | 3rd |
| Wednesday | 5th | 4th | 2nd |
| Thursday | 6th | 3rd | 1st |
| Friday | 4th | 2nd | 7th |
| Saturday | 3rd | 1st | 6th |

**Fields** added to every `DayRecord` (dataset revision `.2`, generator `1.1.0`):

* `rahukalamStart`, `rahukalamEnd`
* `gulikakalamStart`, `gulikakalamEnd`
* `yamagandamStart`, `yamagandamEnd`

Values are ISO‑8601 with `+05:30`, second precision, exactly like `sunrise`/`sunset`.

**Computation** (`calendar_pipeline/segments.py`): boundary *k* = sunrise + k ×
(sunset − sunrise) / 8, computed with integer-microsecond arithmetic so the eight segments
partition the day exactly. The segments are derived from the **published second-precision
sunrise/sunset fields**, so any consumer can re-derive them exactly from the same record
(`test_day_segments.py` recomputes all 1,096 days of both regions and compares strings).

**Verified example** — 2027‑01‑15, Friday, Thiruvananthapuram:

```
sunrise 06:41:07   sunset 18:21:55   daylight 11:40:48  ->  segment 1:27:36
Rahukalam  (Friday -> 4th) 11:03:55 .. 12:31:31
Gulikakalam(Friday -> 2nd) 08:08:43 .. 09:36:19
Yamagandam (Friday -> 7th) 15:26:43 .. 16:54:19
```

**Rule/source:** recorded as `pipeline-day-segments` in the dataset source registry
(panchang rule reference, Drik Panchang Rahu Kaal page); only the rule and mapping are taken
from the reference — every instant is computed by this pipeline and is location-dependent
exactly like sunrise/sunset. Festival dates and statuses are unaffected by this feature.

---

## 7. Festivals: rules, 2027 reference, official holiday lists

**Three layers, applied in order.**

1. **Rule engine** (all years). Each festival has a stable key, a rule id and a generator that
   derives dates from the calendar context.

   | festival | rule |
   |---|---|
   | Chaitra and Shardiya Navratri | day 1 of the Chaitra / Aso month |
   | Ram Navami, Ganesh / Vinayaka Chaturthi | tithi at midday, else in *madhyahna* (middle fifth of daylight), else at sunrise |
   | Durga Ashtami, Janmashtami, Kerala Vijayadashami | tithi at sunrise |
   | Gujarat Dussehra | Dashami in *aparahna* |
   | Maha Shivaratri | Magha Krishna Chaturdashi at Vedic midnight |
   | Diwali | Amavasya during *pradosh* |
   | Vishu | first sunrise after the Mesha sankranti |
   | Uttarayan, Makaravilakku | Makara sankranti day, or the next day if the ingress is after sunset |

2. **2027 reference.** The researched CSVs in `content/reference/` supply names, dates,
   `verificationStatus`, holiday flags and source ids for 2027. The rule engine still computes
   2027, and any disagreement is reported as `REFERENCE_RULE_DATE_MISMATCH`. There is none in
   revision `.5`.
3. **Official holiday lists (2026 and 2027).**
   `content/reference/official-holiday-overrides.csv` corrects dates and holiday flags from the
   state notifications and records the other date for disputed rows. Columns: `region`,
   `year`, `name_english`, `date_iso`, `is_public_holiday`, `verification_status`,
   `alt_date_iso`, `source_id`, `notes`. An empty cell keeps the generated value. An override
   that matches no festival fails the build. A festival counts as a public holiday when the
   list notifies it, or names it as falling on a Sunday or second/fourth Saturday.

`altDate` (ISO date or null) is set only on `review-needed` rows for which another source or
convention gives a different date. Moon-sighting observances never carry one.

**Honesty rules.**

* Dataset `verification` is `calculated-and-cross-checked`, because the official IMD
  panchang (Saka 1948) only covers 2026‑03‑22…2027‑04‑20 and the Saka 1949 edition is not
  published yet (as of 2026‑11‑01).
* 2027 rows carry the reference CSV status (`reference-verified`, `calculated`,
  `review-needed`) unless an override changes it. **2026 and 2028 festivals are `calculated`
  or `review-needed`**, including fixed statutory dates. Asserted in tests.
* Islamic observances (`MOON-SIGHTING`) are placed with the arithmetic Hijri calendar and
  then corrected from the official lists where they differ. Indian dates depend on local
  crescent sighting (±1 day).
* Nothing is invented: Kerala *Ashtami Rohini* is omitted for 2026/2028 because the published
  2027 date (2027‑08‑24) does not follow from the simple Ashtami+Rohini combination, so the
  rule cannot be stated precisely; it is included for 2027 from the reference CSV. The
  omission is recorded as a finding in the validation report.

**Preserved conflicts (do not silently resolve).** All are `review-needed`.

| id | issue | shown | `altDate` |
|---|---|---|---|
| A‑01 | Chingam 1 2027: rule C (Drik, Prokerala) vs IMD rule A | 18 Aug | 17 Aug |
| A‑02 | Vishu: 2027 (Drik, Prokerala) and 2026 vs the transit day | 15 Apr | 14 Apr |
| A‑03 | Malayalam month-cutoff convention (rule A sunset vs rule C aparahna) | rule C, constant 0.6 | — |
| A‑04 | Kerala Deepavali 2027: Naraka Chaturdashi vs Lakshmi Puja day | 28 Oct | 29 Oct |
| A‑05 | Uttarayan 2027: Gujarat holiday list vs Drik (ingress after sunset) | 14 Jan | 15 Jan |
| A‑06 | Gujarat Dussehra: aparahna vs sunrise Dashami (2026, 2027, 2028) | 20 Oct, 9 Oct, 27 Sep | +1 day |
| — | Dhanteras and Kali Chaudas 2026: panchang vs Gujarat optional holiday list | 6 and 7 Nov | 7 and 8 Nov |
| — | Dev Diwali 2027: Drik vs Gujarat optional holiday list | 13 Nov | 14 Nov |

---

## 8. Accuracy caveats

1. **Location dependence.** Sunrise/sunset, the sunrise-based tithi/nakshatra day labels and
   therefore "day X" for locations other than the reference city differ elsewhere in India,
   especially near sunrise boundaries. The app must label them as calculated for the
   reference city (contract §4.3).
2. **Sunrise vs muhurta criteria.** Festival dates use the traditional muhurta window where
   the rule requires one (midnight, pradosh, aparahna, madhyahna). Published panchangs can
   still disagree for a given year when their publisher uses a different muhurta preference;
   disputed rows are `review-needed`.
3. **2026 is only partly checked and 2028 is unchecked.** 2026 public holidays match the
   state lists. Other 2026 festivals and all of 2028 are rule-derived.
4. **Native orthography** (month/nakshatra/tithi names, festival names and descriptions) is
   standard printed usage but has **not** been signed off by a native reviewer; the reference research files
   flag the same need.
5. **Islamic dates** are sighting-dependent; `calculated` with a documented ±1 day risk.
6. **Ayanamsa choice.** Lahiri/Chitrapaksha (the Indian national panchang standard) is used;
   other systems (True Chitra ≈ 1′ smaller, Raman, KP) would shift boundaries. The IAU 2006
   vs. Newcomb precession difference over 2000–2028 is sub-arcsecond.
7. **Adhika-month festivals.** During 2026's Adhika Jyeshtha, festivals are anchored on the
   Nija month only; Adhika-month observances are not duplicated. This affects no 2027 row.
8. **When new evidence arrives** (e.g. the Saka 1949 Rashtriya Panchang publishes mid‑2027):
   update the CSVs in `content/reference/`, flip the relevant statuses, rebuild and re-run
   `pytest`. The reference-authority layer makes that a data change, not a code change.

---

## 9. Test suite

`tests/pipeline/` — **178 tests, ~45 s** (requires Skyfield/numpy for the astronomy tests):

| file | covers |
|---|---|
| `test_astronomy.py` | ayanamsa regression vs published table, IMD ingress anchors (±2 min), all 12 signs per year, Drik boundary anchors, sunrise/sunset sanity, ranges |
| `test_coverage.py` | 1,096 contiguous unique days, epochDay/weekday/Gregorian consistency, per-year counts (365/365/366), legacy window, new-year boundaries, traditional day numbering, IST sun times |
| `test_schema.py` | contract JSON schema/types, required keys, native script and numeral checks, manifest SHA‑256 parity, CSV dumps vs JSON |
| `test_day_segments.py` | weekday mapping cycle, exact 8-way partition arithmetic, hand-checked examples, all 1,096 days × 2 regions re-derived from published sunrise/sunset, CSV columns, dataset revision |
| `test_malayalam.py` | rule C constant, sign↔month mapping, all 12 2027 month starts vs reference CSV, month contiguity/lengths, Kollavarsham numbering, festival anchors (Onam/Vishu/Makaravilakku/Karkidaka Vavu), disputed rows, Mandala cycle |
| `test_gujarati.py` | amanta naming, month starts vs Prokerala, kshaya Pratipada, Adhika Jyeshtha 2026, VS rollover at Kartak, paksha/tithi consistency, Diwali order, disputed rows |
| `test_festivals.py` | every 2027 reference row present with matching status/source URL, anchors, review-needed preservation, source FK integrity, day flags, 2026/2028 honesty, sighting honesty, regional separation, counts |
| `test_official_lists.py` | rule-engine dates for 2026–2028, official-list dates and holiday flags, `altDate`, bilingual descriptions, unchanged rebuild |
| `test_sqlite.py` | tables, columns (incl. the six segment columns), row counts, field-by-field parity with JSON, metadata, FK integrity |
| `test_reports.py` | validation-report artifacts, independent re-validation of shipped files, manifest sizes |
| `test_reproducible.py` | committed JSON == fresh recomputation (anti-hardcoding guard), < 2 min runtime budget |

Validation report: all checks pass; they include coverage, contiguity, schema, native
scripts and descriptions, day-segment mapping/format/geometry, reference-row and source-URL
parity, official-list parity, `altDate`, month starts, Adhika handling, era boundaries,
anchors and SQLite parity.

---

## 10. Runtime and size

* Full two-region rebuild: **~15 s** (6 s Malayalam, 9 s Gujarati), well inside the 2‑minute
  budget. Most of it is sunrise/sunset solving for two locations over 1,196 padded days.
* Outputs per region: JSON ~1.3 MB, `days.csv` ~0.52 MB, `festivals.csv` ~35 KB,
  SQLite ~0.63 MB, manifest ~3 KB.
* Rebuilds are reproducible: if nothing else in a dataset changed, the previous
  `generatedAt` is kept, and the SQLite file is rewritten only when its content differs.
  CI relies on this (`git diff --exit-code -- content/`).
