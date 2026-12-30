# India Calendar 2027 — Calendar Data Specification & Accuracy Contract

> Scope: the **Malayalam and Gujarati** datasets. Written on 1 November 2026. The other 30 editions are described in [README.md](README.md).

**Stage 0 deliverable** (reference research + accuracy contract), owned by the accuracy
research role. Version **1.0**, prepared **2026-11-01** (Asia/Kolkata).

This document expands `docs/architecture/technical-contract.md` §2–§4 into an auditable specification
for the two regional calendars shipped by the app. It is the single source of truth for
**what a date means**, **where it came from**, and **how it was verified**. If this file and
the technical contract ever disagree, raise it with the Lead before changing either.

Companion files (all owned by this role):

| File | Purpose |
|---|---|
| `docs/data/calendar-data-spec.md` | this document — rules + contract |
| `docs/data/accuracy-notes.md` | conflict log, decisions, open questions |
| `docs/data/sources.md` | human-readable source registry |
| `content/reference/sources.json` | machine-readable `SourceRecord[]` |
| `content/reference/malayalam-2027-festivals.csv` | Kerala festival reference rows |
| `content/reference/gujarati-2027-festivals.csv` | Gujarat festival reference rows |
| `content/reference/malayalam-2027-month-starts.csv` | Kollavarsham 1202/1203 month boundaries for 2027 |
| `content/reference/research-summary.md` | ≤2-page executive summary |

---

## 1. Purpose and scope

1. Define, precisely and reproducibly, the two calendars the app renders:
   **Malayalam Kollavarsham** (a sidereal solar calendar) and **Gujarati Vikram Samvat**
   (a lunisolar, amanta, Kartikadi calendar).
2. Fix the conventions that make a date unambiguous: time zone, reference location,
   day boundary, ayanamsa, tithi/nakshatra reckoning, and month/year numbering.
3. Fix the verification vocabulary and evidence standard, so a native reviewer can audit
   every claim in the dataset.
4. Specify the machine-readable reference files that the Python pipeline
   (`calendar-pipeline/`, task-2) consumes and the pytest suite asserts against.
5. Record honestly what is verified, what is calculated, and what is unresolved for 2027.

**Out of scope:** rendering/UI implementation, Room schema, exact sahitya/description
copy, and astronomical ephemeris internals (owned by the pipeline). The pipeline may use
Skyfield/JPL where we only require documented agreement with this spec.

---

## 2. Binding constraints from the technical contract

These are non-negotiable and restated here for emphasis:

- Coverage: **2026-12-01 .. 2028-01-31**, contiguous, unique dates.
- Timezone **Asia/Kolkata** (+05:30), no network, no location permission.
- Every calculated festival carries a **rule ID** and a **source reference**.
- Never invent a festival date. Omit or mark `review-needed`.
- A date is not `reference-verified` unless compared against a citable external authority
  and the evidence is recorded in the source registry (technical contract §4.7).
- Tithi/nakshatra/sankranti boundaries are computed as **instants** and mapped to the
  civil day with the documented regional rule (technical contract §4.4).
- Tithi/nakshatra/sunrise values are **location-dependent** and must be labelled as such
  in the app.

---

## 3. Source hierarchy and evidence standard

Sources are ranked by how much they can support.

| Rank | Class | Examples | May support |
|---|---|---|---|
| A | **Official government panchang / gazette** | IMD Positional Astronomy Centre *Rashtriya Panchang* (Saka 1948/1949 editions, all languages); state holiday gazettes | `reference-verified` |
| B | **Independent panchang publishers** | Drik Panchang, Prokerala, established printed panchangams | `reference-verified` only when ≥2 independent publishers agree and the agreement is recorded; otherwise `calculated` |
| C | **Reputable calendar aggregators / encyclopaedic references** | CalendarLabs, TimeandDate, Wikipedia | corroboration only; never sufficient alone for `reference-verified` |
| D | **Unverified/social sources** (blogs, Facebook/Instagram posts, content farms) | — | excluded from citations; may only point to a stronger source |

Rules:
1. **Every** date, rule and convention in a CSV/JSON row must trace to a URL in
   `content/reference/sources.json` (`source_url` in CSVs, `sourceId` in pipeline output).
2. Quotes/values copied from a source must name the precise page and, where useful, the
   section (e.g. "IMD 1948 SE, p. i, Principal Festivals, entry 85").
3. If rank-A evidence does not exist, the row is **not** `reference-verified`.
4. A source that is only available as a search snippet is recorded as such and ranked C.
5. Access facts: every source records `accessedOn` (ISO date) and what exactly it supports.
6. `content/reference/_raw/` is scratch space for downloaded PDFs; it is **not** part of
   the dataset. Record archive checksums in `docs/data/sources.md` and delete the binaries.

### 3.1 The 2027 coverage gap (critical)

As of **2026-11-01** the official IMD *Rashtriya Panchang* is available only for
**Saka 1948 = 2026-03-22 .. 2027-04-20** (edition published 2025). The **Saka 1949
(2027-2028) edition is not published yet** (it is expected around mid-2027).

Consequences, which the pipeline and app must reflect:

| Date window in dataset | Maximum achievable status |
|---|---|
| 2026-12-01 .. 2027-04-20 | `reference-verified` possible (IMD rank A) |
| 2027-04-21 .. 2028-01-31 | `calculated` / `reference-verified` by ≥2 rank-B publishers where they agree |
| All Islamic/harvest/lunar observance dates | location/sighting dependent; `calculated` unless official |

The Lead must schedule a **dataset re-verification pass when the 1949 SE edition is
published**; see §13.5.

---

## 4. Verification vocabulary (exact meanings)

These strings are used identically in `FestivalRecord.verificationStatus`,
`DayRecord.dataStatus`, and the reference CSVs.

| Value | Meaning | Who may set it |
|---|---|---|
| `reference-verified` | Date/observance compared against a **rank-A official** source for the exact 2027 instance, **or** against ≥2 independent rank-B publishers that agree, with all URLs and access dates recorded in `sources.json`. | Research role only |
| `calculated` | Derived by the documented astronomical rule (sankranti instant, tithi/nakshatra, fixed-date statute, moon-sighting rule) and cross-checked with ≥1 citable reference, but without rank-A confirmation for the 2027 instance. | Pipeline may set; research role may pre-approve |
| `review-needed` | Sources conflict, only a single rank-B/C source exists, or the regional rule itself is unresolved. **Never ship such a date as final without the conflict note.** | Anyone; must include the conflict in `notes` |

Rules of thumb:
- Fixed statutory dates (26 Jan, 15 Aug, 2 Oct, 25 Dec) are `reference-verified` because
  they are law, not astronomy — record the statute/notification source when available.
- A `calculated` date that later gets official confirmation is upgraded, never silently
  kept as two values.
- `DayRecord.dataStatus` is the **maximum** of its component statuses: a day carrying any
  `review-needed` festival is `review-needed`; else any `calculated` → `calculated`;
  else `verified`.

---

## 5. Shared conventions (both calendars)

### 5.1 Time and place

| Item | Value |
|---|---|
| Time zone | `Asia/Kolkata`, fixed +05:30, no DST |
| Malayalam reference location | **Thiruvananthapuram**, 8.5241 N / 76.9366 E / ~10 m (per technical contract) |
| Gujarati reference location (recommended) | **Ahmedabad**, 23.0225 N / 72.5714 E / ~53 m — the location Prokerala's Gujarati panchang and most Gujarat printed calendars use; the pipeline must record whichever it chooses in `manifest.json` and the app must label it |
| Central panchang station (for IMD data) | 82°30′ E / 23°11′ N (Ujjain latitude), IST |
| Festival dates | published for the reference location; may differ by ±1 day elsewhere (see §10) |

**Do not** mix IMD central-station sunrise times with Kerala/Gujarat sunrise times.
IMD's tithi/nakshatra **ending instants** are geocentric and location-independent, but
the **day on which they are printed/applied** is sunrise-based and location-dependent.

### 5.2 Day boundary

- The traditional day for both calendars is **sunrise to sunrise**, as in the IMD
  Rashtriya Panchang ("days begin at sunrise"; phenomena between sunrise and next
  sunrise are printed under that day; post-midnight times appear as 25h, 26h, …).
- Sunrise/sunset convention: **upper limb** of the Sun on the horizon, **refraction 31′**
  + semidiameter 16′ (Sun centre 47′ below horizon at apparent rise/set), as specified by
  IMD/PAC. Implementations using standard −0.833° altitude produce equivalent times within
  ≲1 minute and are acceptable if the difference is documented.
- The **civil date** shown in the app is Gregorian local date. A traditional date element
  is mapped onto the sunrise-day that contains it.
- Consequence for the UI: the traditional date changes at **sunrise**, not midnight. The
  app must not imply that it changes at 00:00.

### 5.3 Ayanamsa (sidereal frame)

- Malayalam months and all nakshatra/rasi values use the **variable (increasing)
  Lahiri/Chitrapaksha ayanamsa** — the frame IMD calls "nirayana with variable ayanamsa".
  IMD prints the ayanamsa on the first day of each month; on **22 March 2026** it is
  **24°13′30″** (from the 1948 SE edition).
- **Do not** use IMD's fixed 23°15′ ayanamsa that is reserved for the separate
  "All-India Nirayana (saura) calendar" month names; it is not the traditional regional
  calendar. Mixing the two shifts sankranti dates by hours and can move a month start by
  a day.
- 2027 working value: ≈ **24°14′20″**; the pipeline must compute, not hard-code.
- The UTC→IST conversion is irrelevant to the instant but matters for printing times.

### 5.4 Sun & Moon positions

- Sun/Moon geocentric apparent sidereal longitudes, true equinox of date minus ayanamsa.
- Tithi = 12° of Moon−Sun elongation. Nakshatra = 13°20′ sidereal Moon longitude.
- Boundaries are computed as **instants** with ≥1-minute precision for day mapping.
  Accuracy expectations: tithi/nakshatra end instants within ~2 minutes of IMD/PAC values
  (rank-A comparison window). Longer disagreements indicate an ayanamsa or ephemeris bug.

---

## 6. Malayalam Kollavarsham specification

### 6.1 Nature of the calendar

**Solar, sidereal.** Twelve months, named after the zodiac sign the Sun is in. The year
begins with **Chingam 1** (Simha sankranti). It is the official regional calendar of
Kerala and the civil calendar behind Kerala government holiday lists.

| # | Malayalam | Transliteration | Zodiac (sidereal) | Typical Gregorian |
|---|---|---|---|---|
| 1 | ചിങ്ങം | Chingam | Simha (Leo) | 17–18 Aug |
| 2 | കന്നി | Kanni | Kanya (Virgo) | 17–18 Sep |
| 3 | തുലാം | Thulam | Tula (Libra) | 17–18 Oct |
| 4 | വൃശ്ചികം | Vrischikam | Vrischika (Scorpio) | 16–17 Nov |
| 5 | ധനു | Dhanu | Dhanus (Sagittarius) | 16–17 Dec |
| 6 | മകരം | Makaram | Makara (Capricorn) | 14–15 Jan |
| 7 | കുംഭം | Kumbham | Kumbha (Aquarius) | 13–14 Feb |
| 8 | മീനം | Meenam | Mina (Pisces) | 14–15 Mar |
| 9 | മേടം | Medam | Mesha (Aries) | 14–15 Apr |
| 10 | ഇടവം | Itavam / Edavam | Vrisha (Taurus) | 15–16 May |
| 11 | മിഥുനം | Mithunam | Mithuna (Gemini) | 15–16 Jun |
| 12 | കർക്കിടകം | Karkidakam | Karkata (Cancer) | 16–17 Jul |

### 6.2 Year numbering

- **Kollam Era (Kollavarsham) year 1 began in 825 CE.** Current-year derivation:
  - from Chingam 1 through 31 December: `Kollavarsham = Gregorian year − 824`
  - from 1 January through the day before Chingam 1: `Kollavarsham = Gregorian year − 825`
- Therefore 2027-01-01 .. 2027-08-17 is **1202**; from **Chingam 1 2027** it is **1203**.
  The exact boundary date is one of the open questions in §6.3 (17 vs 18 Aug 2027).
- `DayRecord.traditionalYearLabelNative` = `കൊല്ലവർഷം 1202` (or 1203); English label
  `Kollavarsham 1202`. Use Western digits in the English string and Malayalam digits
  (൧൨൦൩) only if a reviewer approves; simplified Malayalam digits ൧൨൦൨ are acceptable.

### 6.3 Month-boundary rule (the single most sensitive rule)

A Malayalam month starts on the **sunrise-to-sunrise day determined by the exact moment
the Sun enters the corresponding sidereal rasi (sankranti)**. The open part is the cutoff
that decides "same day vs next day". Evidence gathered for this project:

| Candidate rule | Same-day condition | Evidence for | Evidence against |
|---|---|---|---|
| **A. Before sunset** (used in IMD 1948 SE "Regional Calendar – Kerala" table) | sankranti between sunrise and sunset | Reproduces every IMD 1948 SE Kerala month start (Simha 17 Aug 2026, Kanya 17 Sep 2026, Thula 18 Oct 2026, Vrischika 17 Nov 2026, Dhanus 16 Dec 2026, Makara 15 Jan 2027, Kumbha 13 Feb 2027, Meena 15 Mar 2027); 2026 Mithuna sankranti 12:53 → same day 15 Jun 2026 | Contradicts Drik/Prokerala 2027 month starts (below) |
| **B. Before 12:00 noon** (a commonly assumed "noon rule") | sankranti between sunrise and noon | Fits 2027 Aug/Sep/Apr next-day cases | **Fails** 2026-06-15 12:53 (both IMD and Prokerala keep it same-day) and 2027-05-15 12:31 (Prokerala keeps Edavam 1 on 15 May) |
| **C. Before ~end of *madhyāhna*** (≈3/5 of the sunrise–sunset day; ≈13:15–13:45 IST in Kerala) | sankranti in the first three fifths of daylight | Fits **every** datapoint available: same-day for 2026-06-15 12:53, 2027-05-15 12:31; next-day for 2027-04-14 15:28, 2027-08-17 ~14:1x, 2027-09-17 14:02, 2027-12-16 16:34; consistent with 2019/2023 Vishu being on 15 April after afternoon sankrantis | Rule itself is **inferred**, not stated in any source we could load; needs native-panchang confirmation |

**Project decision for 2027:**
- Use **rule C** as the pipeline's Malayalam month-boundary rule, parameterised as a
  daylight fraction (`boundary_fraction = 0.6` of sunrise→sunset, i.e. start of
  *aparahṇa*). It is the only candidate consistent with all external month starts we could
  verify. Implement the fraction as a constant with a unit test so a native reviewer can
  fix it later without touching code.
- For the **2027 calendar months that are directly published** by Drik/Prokerala, we
  accept their dates (they are observationally identical to rule C here):
  Medam 15 Apr, Edavam 15 May, Mithunam 16 Jun, Karkidakam 17 Jul, Chingam 18 Aug,
  Kanni 18 Sep, Thulam 18 Oct, Vrischikam 17 Nov, Dhanu 17 Dec.
- Jan–Mar 2027 month starts are **reference-verified** from IMD's 1948 SE table:
  Makaram 15 Jan, Kumbham 13 Feb, Meenam 15 Mar.
- **Chingam 1 2027 is `review-needed` in the CSV**: Drik + Prokerala say **18 Aug**
  (rule C: same), while the IMD rule-A reading of the published 2026 sankranti instant
  projects **17 Aug**. See `docs/data/accuracy-notes.md` A-01. The app must be able to flip this
  one date by configuration; flag it to the Lead and native reviewer.
- **Vishu / Medam 1 2027 is `review-needed`**: IMD's 1948 SE principal-festival list
  prints "Visu (Kerala)" on **14 Apr 2027** (the transit day), while Drik, Prokerala and
  calendar aggregators say **15 Apr 2027** (the rule-C month start). See A-02. The CSV
  uses 15 Apr with the conflict noted.

Exact 2027 sankranti instants (needed for tests) are in `docs/data/accuracy-notes.md` §4 and in
`content/reference/malayalam-2027-month-starts.csv`.

### 6.4 Day-of-month rule

- `traditionalDay` = 1 + number of sunrises elapsed since the month-start sunrise.
- Because months are solar, lengths vary 29–32 days; **do not assume 30**.
- For the sunrise-day that contains the sankranti when the month starts that same day,
  day 1 begins at that day's sunrise (even if the sankranti occurs later in the day). The
  month start instant is NOT the day start; the day start is sunrise.
- The final day before a new month start belongs to the old month; do not renumber it.
- Cross-check invariant: `traditionalDay` on the day before the next month start must be
  the last day number of the month, and the next day must be day 1.

### 6.5 Tithi / nakshatra conventions for the Malayalam product

- Display is optional but must never contradict the festival dates. Conventions we fix:
  - **Nakshatra shown for a day = the nakshatra prevailing at sunrise** at the reference
    location. The prevailing nakshatra's end time may be shown as a secondary detail.
  - **Tithi shown for a day = the tithi prevailing at sunrise**; name in Kerala style
    (`പ്രഥമ`, `ദ്വിതീയ`, …, `പൗർണമി`, `അമാവാസി`) and paksha (`ശുക്ല` / `കൃഷ്ണ`).
  - Paksha on a solar calendar day is informational only; `pakshaNative` may be null on
    days where the app chooses not to show lunar data (technical contract allows null).
- Festival rules override the sunrise convention where a festival has its own timing rule
  (Onam: Thiruvonam nakshatra prevailing in Chingam at sunrise at Thiruvananthapuram;
  Karkidaka Vavu: Karkidakam amavasya).
- Malayalam nakshatra name list (27, Kerala spellings) — use exactly this order:
  Aswathi, Bharani, Karthika, Rohini, Makayiram, Thiruvathira, Punartham, Pooyam,
  Aayilyam, Makam, Pooram, Uthram, Atham, Chittira, Chothi, Vishakam, Anizham,
  Thrikketta, Moolam, Pooraadam, Uthraadam, Thiruvonam, Avittam, Chathayam,
  Pooruruttathi, Uthrattathi, Revathi.
- Malayalam tithi names: Prathama, Dvitiya, Trithiya, Chathurthi, Panchami, Shashti,
  Sapthami, Ashtami, Navami, Dashami, Ekadashi, Dwadashi, Trayodashi, Chaturdashi,
  Pournami/Amavasi (15th of each paksha).

### 6.6 Sunrise/sunset for the Malayalam product

- Computed per day for Thiruvananthapuram, shown as ISO-8601 with `+05:30`.
- Labelled in the app as "calculated for Thiruvananthapuram" (technical contract §4.3).
- Values in `DayRecord.sunrise`/`sunset` are allowed to be null; if present they must be
  consistent with the sunrise used for day mapping (same location, same model).

---

## 7. Gujarati Vikram Samvat specification

### 7.1 Nature of the calendar

**Lunisolar, amanta, Kartikadi.** Gujarat (with Maharashtra, Karnataka, Andhra and parts
of Rajasthan) uses the *amanta/mukhya-mana* scheme: the lunar month ends at **amavasya**,
so Shukla Paksha comes first. The Gujarati year begins with **Kartika Shukla 1**, the day
after Diwali amavasya — the **Bestu Varas**.

- The year is **not** the Chaitra-year used in North India (that is *purnimanta/gauna
  mana* in UP/Bihar/Rajasthan and is explicitly out of scope for this app).
- Gujarat's month sequence: **Kartak, Magshar, Posh, Maha, Fagan, Chaitra, Vaishakh,
  Jeth, Ashadh, Shravan, Bhadarvo, Aso**.
- Vikram Samvat is a historical era; its year number ticks at Kartika Shukla 1 in Gujarat.
- Gujarati day label form: `Aso Sud Padvo`, `Aso Vad Amas` etc. — paksha = **Sud**
  (shukla) / **Vad** (krishna); day names: Padvo/Beej/Treej/Choth/Pancham/Chhath/Satam/
  Atham/Nom/Dasham/Agiyaras/Baras/Teras/Chaudas/Amas (15th) and Punam (full moon).

### 7.2 Year numbering

- From **Kartika Shukla 1** of the year through the day before the next Kartika Shukla 1:
  `Vikram Samvat = Gregorian year + 57`.
- From 1 January through the day before Kartika Shukla 1:
  `Vikram Samvat = Gregorian year + 56`.
- Verified boundaries:
  - **VS 2083 begins 2026-11-10** (19 Kartika 1948 Saka; IMD 1948 SE "Chronological
    Eras" table; Prokerala October 2027 calendar header "Aso 2083 – Kartak 2084").
  - **VS 2084 begins 2027-10-30** (Kartika Shukla 1 / Bestu Varas; Drik + Prokerala).
- Therefore every 2027 date up to **2027-10-29** has `traditionalYear = 2083`; from
  **2027-10-30** it is **2084**. Gujarati month **Kartak 2084** starts 2027-10-30.
- Native label: `વિક્રમ સંવત ૨૦૮૩` / `૨૦૮૪` (Gujarati digits are required by the
  contract example; keep a locale-safe conversion table).

### 7.3 Month boundary rule

- A lunar month runs from the **first sunrise after the amavasya (new-moon instant)** to
  the next such sunrise. That first sunrise-day is **Shukla 1 (Sud Padvo)**.
- If the new moon instant falls after sunrise on day D, the month begins on D+1;
  if it falls before sunrise on D, the month begins on D. The whole month sequence is
  checked for **adhika (intercalary) and kshaya months**; either must be handled by the
  pipeline and verified against rank-B panchangs.
- For 2027 the notable boundaries (verified): **Posh 1 = 2027-01-08**; **Phaguna 1 =
  2027-03-09**; **Kartak 1 = 2027-10-30** (Prokerala Gujarati month pages, accessed
  2026-11-01). The pipeline computes the rest and should snapshot them for reviewer audit.
- Display `traditionalMonthIndex` 1–12 in Gujarati order (Kartak = 1 … Aso = 12), as
  required by the technical contract ("region order").

### 7.4 Day-of-month / paksha rule

- Day numbering restarts at 1 on Shukla Pratipada; 1–15 = Sud, then 1–15 = Vad; the 15th
  of Vad is **Amas** (amavasya). `tithiIndex` 1–30 as in the contract (1 = Shukla
  Pratipada, 30 = Amavasya) is the canonical machine value; `pakshaNative` is display.
- A day takes the tithi **prevailing at sunrise** for display, but festival rules can
  override (see §7.5/§11). Never derive a festival date from the display label alone.

### 7.5 Festival rules (selected, normative)

| rule_id | Festival | Rule |
|---|---|---|
| `GUJ-UTTARAYAN` | Uttarayan / Makar Sankranti | Sun's sidereal entry into Makara. If the sankranti instant is **after sunset**, the observance/Observation Date is the next sunrise-day (punya-kaal rule); Drik and Prokerala both take **2027-01-15**, with Vasi Uttarayan next day |
| `GUJ-HOLI` | Holi / Dhuleti | Holika Dahan on Phalguna Purnima evening; Dhuleti on the following day (Chaitra Krishna Pratipada). 2027: Holika Dahan 22 Mar, Holi/Dhuleti 23 Mar (IMD-confirmed) |
| `GUJ-NAVRATRI` | Shardiya Navratri begins | Ashwin Shukla Pratipada; 2027-09-30 |
| `GUJ-DUSSEHRA` | Dussehra / Vijayadashami | Ashwin Shukla Dashami; Gujarat observances take the Dashami day = 2027-10-09 here (Drik Gujarati + Prokerala Gujarati). Note some calculators (CalendarLabs) list 10 Oct — see A-06 |
| `GUJ-DIWALI` | Diwali / Lakshmi Puja | Kartika amavasya at pradosh; 2027-10-29 |
| `GUJ-BESTU-VARAS` | Bestu Varas / Gujarati New Year | Kartika Shukla Pratipada (day after Diwali amavasya); 2027-10-30 |
| `GUJ-JANMASHTAMI` | Janmashtami | Krishna Ashtami, with **Nishita (midnight) puja** criterion (standard for Gujarat/North India); 2027-08-25. Kerala's Ashtami-Rohini observance is separate (2027-08-24) |
| `LUNAR-TITHI-SUNRISE` | generic | Tithi prevailing at sunrise; only for observances with no more specific rule |
| `MOON-SIGHTING` | Islamic observances | Civil date fixed by local moon sighting / government notification; never purely calculable. Keep `calculated` unless a government list fixes the date |

### 7.6 Tithi / nakshatra / paksha conventions for the Gujarati product

- Tithi = 12° elongation; ending instants computed; day assignment by sunrise (except
  festival-specific rules).
- Paksha display `સુદ` / `વદ`; tithi names `પડવો, બીજ, ત્રીજ, ચોથ, પાંચમ, છઠ, સાતમ, આઠમ,
  નોમ, દશમ, અગિયારસ, બારસ, તેરસ, ચૌદસ, અમાસ/પૂનમ`.
- Nakshatra names (27, Gujarati convention): Ashwini, Bharani, Krutika, Rohini,
  Mrigashir, Ardra, Punarvasu, Pushya, Ashlesha, Magha, Purva Phalguni, Uttara Phalguni,
  Hasta, Chitra, Swati, Vishakha, Anuradha, Jyeshtha, Mula, Purvashadha, Uttarashadha,
  Shravan, Dhanishtha, Shatabhisha, Purva Bhadrapada, Uttara Bhadrapada, Revati.
- Yoga/karana: compute per IMD definitions (`yoga` = sum of longitudes / 13°20′;
  `karana` = half-tithi) even though the app may not display them; they are cheap and
  useful for review.

---

## 8. What a "date" means in the app (mapping rules)

1. `epochDay` and `date` are the **Gregorian civil date** in Asia/Kolkata.
2. `traditionalDateNative/English` is the set of traditional values for the **sunrise-day**
   that contains the civil date's sunrise (for a civil date, the sunrise-day is that same
   date's sunrise→next sunrise interval).
3. Tithi/nakshatra values shown are the ones **prevailing at sunrise** unless the app
   labels them as "current" from a moment computation. Do not mix the two conventions in
   one row.
4. `isFestival` is true iff the day carries at least one `FestivalRecord`; `festivalCount`
   equals the number of rows mapped to that `epochDay`.
5. A festival whose rule uses a specific moment (e.g. Janmashtami Nishita, Diwali pradosh)
   is mapped to the sunrise-day in which that moment falls, unless the rule says otherwise
   (Uttarayan after sunset → next day). This mapping rule must be recorded per rule_id in
   the pipeline docs.
6. Two festivals on the same Gregorian date are allowed; ordering is by priority list
   maintained by the pipeline (public holiday first, then regional major, then observance).

---

## 9. What differs by location (and what the app must say)

| Difference | Magnitude | Rule in this project |
|---|---|---|
| Sunrise/sunset times | minutes; ±1–2 min across a state | fixed reference location; label "calculated for <city>" |
| Tithi/nakshatra day assignment near sunrise | ±1 day for a day's label | fixed reference location; label location-dependent |
| Sankranti month start near the cutoff | ±1 day for Malayalam month starts | fixed rule C; **never claim pan-India validity** |
| Festival dates with location rules (e.g. tithi at sunrise) | ±1 day | use the region capital reference; note in festival detail |
| Islamic observances | ±1 day by sighting | label "subject to moon sighting"; use government list when available |
| Public holiday gazette | state-specific | provisional until the 2027 state gazettes are published |

The app must:
- show sunrise/sunset in the Today screen only with a "calculated for <reference city>"
  caption;
- show a **dataset provenance screen** (Settings → About data) with dataset id, coverage,
  verification level, and the source registry from `sources.json`;
- mark `review-needed` festivals visually/textually (not only by colour) and never present
  them as certain.

---

## 10. Machine-readable reference files

All reference files are UTF-8, comma-separated, RFC-4180, LF line endings, no BOM.
`date_iso` = `yyyy-MM-dd` in Asia/Kolkata. Boolean = `true`/`false` (lowercase).
`source_url` may contain multiple URLs separated by `; ` when a row is cross-checked; the
first URL is the primary support.

### 10.1 `content/reference/malayalam-2027-festivals.csv`
### 10.2 `content/reference/gujarati-2027-festivals.csv`

Columns, in this exact order (technical contract / task requirements):

| column | type | rules |
|---|---|---|
| `date_iso` | ISO date | required; must exist in the dataset coverage |
| `name_native` | Malayalam/Gujarati script | required; native reviewer must confirm spelling |
| `name_english` | English transliteration | required |
| `category` | enum | `religious`, `national`, `harvest`, `cultural`, `observance` |
| `is_public_holiday` | bool | `true` only for statutory / notified public holidays; provisional state entries are noted in `notes` |
| `rule_id` | string | required; must exist in §11 registry |
| `source_url` | URL(s) | required; must appear in `sources.json` |
| `verification_status` | enum | `reference-verified`, `calculated`, `review-needed` |
| `notes` | free text | required when `review-needed`; quote the conflicting values with dates |

Rows must be sorted by `date_iso`, then by category priority. Only supported dates are
included; uncertain dates are included only when useful, clearly marked `review-needed`.

### 10.3 `content/reference/malayalam-2027-month-starts.csv`

Internal audit aid (not shipped): `date_iso, kollavarsham_year, month_index,
month_native, month_english, ingress_iso, ingress_time_ist, boundary_rule,
verification_status, source_url, notes`. This is what the pytest anchor tests should
compare against.

### 10.4 `content/reference/sources.json`

A JSON array of `SourceRecord` objects with exactly the contract keys:
`id`, `title`, `publisher`, `url`, `accessedOn`, `notes`. Ids are stable slugs
(`imd-rp-1948se-en`, `drik-malayalam-calendar-2027`, …) and are the FK target of
`FestivalRecord.sourceId`.

---

## 11. Rule ID registry

| rule_id | Meaning | Owner |
|---|---|---|
| `ML-SANKRANTI-MONTH-START` | Malayalam solar month start from sidereal rasi ingress + rule C cutoff (summary/portable id) | pipeline |
| `ML-SANKRANTI-RULE-C` | Malayalam solar month start at the rule-C cutoff; used in the 2027 month-start reference CSV | research |
| `ML-SANKRANTI-SUNSET` | Alternative IMD 1948 SE rule A cutoff (used where IMD's own table is the evidence) | research |
| `ML-ONAM-THIRUVONAM` | Thiruvonam nakshatra prevailing in Chingam at sunrise, Thiruvananthapuram | pipeline |
| `ML-MAKARAM-1` | Makaravilakku: Makaram 1 (2027 reference row) | pipeline |
| `ML-MAKARA-SANKRANTI` | Makaravilakku: Makara sankranti day; after sunset → next day | pipeline |
| `ML-KARKIDAKA-VAVU` | Karkidakam amavasya | pipeline |
| `ML-AMAVASYA-SUNRISE` | generic amavasya at sunrise | pipeline |
| `ML-EKADASI-SUNRISE` | generic Ekadasi at sunrise (e.g. Guruvayur Ekadasi) | pipeline |
| `ML-NAKSHATRA-SUNRISE` | nakshatra at sunrise (e.g. Ashtami Rohini) | pipeline |
| `ML-MANDALA-POOJA` | Mandala Pooja / end of the 41-day Sabarimala Mandalam | pipeline |
| `ML-VISHU` | Medam 1 / Mesha sankranti | pipeline |
| `GUJ-UTTARAYAN` | Makara sankranti; after-sunset → next day | pipeline |
| `GUJ-HOLI` | Phalguna Purnima + Dhuleti | pipeline |
| `GUJ-NAVRATRI` | Ashwin Shukla 1..9 | pipeline |
| `GUJ-DUSSEHRA` | Ashwin Shukla Dashami | pipeline |
| `GUJ-DIWALI` | Kartika amavasya pradosh | pipeline |
| `GUJ-BESTU-VARAS` | Kartika Shukla Pratipada | pipeline |
| `GUJ-JANMASHTAMI` | Krishna Ashtami at Nishita | pipeline |
| `LUNAR-TITHI-SUNRISE` | generic tithi-at-sunrise observance | pipeline |
| `LUNAR-FESTIVAL-TITHI` | lunar festival with a festival-specific tithi criterion stated in the CSV `notes` (e.g. Shivaratri, Navami/Dashami) | pipeline |
| `FIXED-NATIONAL` | statutory fixed date (26 Jan, 15 Aug, 2 Oct, 25 Dec) | pipeline |
| `FIXED-DATE` | fixed month/day religious or civil date (e.g. Christmas) | pipeline |
| `EASTER-COMPUTATIO` | Good Friday / Easter from the Western computus | pipeline |
| `MOON-SIGHTING` | Islamic observance fixed by sighting/notification | pipeline |

The pipeline must ship a machine-readable copy of this registry (e.g.
`calendar-pipeline/rules.py` constants) and pytest must assert that every festival row's
rule_id is known.

---

## 12. Verification workflow (stage 0 → release)

### 12.1 Acquisition

1. Prefer official sources: IMD/PAC Rashtriya Panchang (all relevant languages), state
   gazettes. Download, record URL, date, SHA-256, and extract the text (pdftotext
   -layout worked for the 1948 SE PDFs; the regional-language editions use legacy fonts
   whose Unicode mapping is imperfect — verify visually, do not trust naive text extraction
   for Malayalam/Gujarati glyphs).
2. Capture the pages/entries that support each claim (page number + entry text).
3. Record everything in `docs/data/sources.md` and `sources.json` **before** using it.

### 12.2 Cross-check matrix

For each anchor/festival, build a matrix of ≥2 independent sources (or 1 official):
`date | source A | source B | agree? | chosen | status | notes`. Disagreements are logged
in `docs/data/accuracy-notes.md` with the exact conflicting values and URLs. A conflict is
**never** resolved by silently picking the article's favourite source.

### 12.3 Native review

The native reviewer (Malayalam and Gujarati) must sign off on:
- `name_native` spellings and the `traditionalDateNative` format;
- month-boundary rule C (or correct it — only the rule constant should change);
- Vishu 14/15 Apr and Chingam 1 17/18 Aug 2027 (the two review-needed anchors);
- public-holiday flags against the actual state gazette when published;
- cultural notes (see `docs/data/accuracy-notes.md` §6).

### 12.4 Automated checks (pytest, task-2 owns the suite)

Required assertions, in addition to the technical contract §4.6 invariants:
1. Coverage contiguous 2026-12-01..2028-01-31, unique dates, `epochDay` matches `date`.
2. Every `traditionalDay >= 1` and `<= month length`; month start days are day 1 with
   `traditionalMonthIndex` incremented; no gaps/duplicates.
3. Malayalam month starts on 2027 **match `malayalam-2027-month-starts.csv`** (at minimum:
   Makaram 15 Jan, Kumbham 13 Feb, Meenam 15 Mar, Medam 15 Apr, Edavam 15 May,
   Mithunam 16 Jun, Karkidakam 17 Jul, Chingam 18 Aug, Kanni 18 Sep, Thulam 18 Oct,
   Vrischikam 17 Nov, Dhanu 17 Dec 2027).
4. Year numbering: Kollavarsham 1202→1203 exactly at Chingam 1; Vikram Samvat 2083→2084
   exactly at 2027-10-30.
5. Anchor festival dates present with the status in the reference CSVs (Onam 12 Sep,
   Janmashtami 25 Aug, Navratri 30 Sep, Diwali 29 Oct, Bestu Varas 30 Oct, Uttarayan
   15 Jan, Republic Day 26 Jan, Maha Shivaratri 6 Mar, Id-ul-Fitr 10 Mar).
6. Tithi/sankranti instants within 2 minutes of the IMD values in
   `docs/data/accuracy-notes.md` §4 where covered (2027-01-14 21:10 Makara, 2027-02-13 10:09
   Kumbha, 2027-03-15 07:00 Mina, 2027-04-14 15:28 Mesha).
7. Every festival's `sourceId` exists in `sources.json`; every `rule_id` is registered.
8. `dataStatus` aggregation rule from §4 holds for sampled days.

### 12.5 Re-verification when Saka 1949 SE is published (~mid-2027)

1. Re-run the anchors and every `calculated` 2027 date against the official edition
   (English, Malayalam, Gujarati).
2. Upgrade/downgrade statuses; record the diff in `docs/data/accuracy-notes.md`.
3. Bump dataset `datasetId`/`generatorVersion`, regenerate checksums/manifest, notify app
   release.

---

## 13. Non-negotiable accuracy rules (expanded)

1. No festival date may exist without a registered rule and a source.
2. Do not fabricate "known" dates to fill a grid. Missing is acceptable; wrong is not.
3. Tithi/nakshatra/sankranti are instants, then mapped by a documented rule.
4. A date only becomes `reference-verified` with recorded evidence.
5. Any location-dependent value is labelled location-dependent.
6. Conflicts are logged with both values; no silent choice.
7. Public-holiday flags are provisional until gazetted; the app must not promise a
   holiday that the state has not notified.
8. Names must be native-reviewed; machine transliteration is not sufficient for release.
9. Where the 2027 official edition is unavailable, say so in the dataset `verification`
   field (`calculated-and-cross-checked`) and in the provenance screen.
10. Do not mix IMD fixed-ayanamsa "saura" month names with traditional calendars.

---

## 14. Known gaps and honest limitations (as of 2026-11-01)

| # | Gap | Impact | Mitigation |
|---|---|---|---|
| G1 | Saka 1949 official panchang not published | 2027-04-21..2028-01-31 cannot be officially verified | rank-B cross-checks; mark calculated; re-verify later |
| G2 | Malayalam cutoff rule not authoritatively documented | month starts 15 Apr/15 May/18 Aug/18 Sep/17 Dec 2027 could move ±1 day under another accepted rule | rule C parameterised; native review; review-needed flags on Vishu & Chingam 1 |
| G3 | Kerala/Gujarat 2027 holiday gazettes not published | public-holiday flags are provisional | use prior-year pattern + aggregator lists; mark notes; update after gazette |
| G4 | Drik/Prokerala are computed sources, not statutes | they can contain errors; future data may be simulated | never sole evidence for rank-A claims for Jan-Apr 2027; independent agreement required |
| G5 | Islamic dates depend on sighting | ±1 day possible | government notification takes precedence; `calculated` + note |
| G6 | Regional-language PDF text extraction is lossy | native PDF tables are hard to machine-audit | visual spot-checks; English edition is authoritative for numbers we cite |
| G7 | Public holiday nuance (restricted vs public) | app flag may over/under-state | keep two levels in notes; consider `isPublicHoliday` only for declared holidays |

---

## 15. Appendix A — 2027 anchor dates (summary; evidence in accuracy-notes)

| Anchor | Date | Status | Evidence |
|---|---|---|---|
| Makara sankranti (instant) | 2027-01-14 21:10 IST | reference-verified | IMD 1948 SE daily panchang, p. 78 |
| Makaram 1 / Thai 1 (Kerala/Tamil) | 2027-01-15 | reference-verified | IMD 1948 SE Regional Calendar – Kerala |
| Uttarayan (Gujarat observance) | 2027-01-14 (alt 15 Jan) | review-needed | Gujarat 2027 holiday list; Drik + Prokerala give 15 Jan |
| Republic Day | 2027-01-26 | reference-verified | IMD 1948 SE principal festivals, entry 73 |
| Maha Shivaratri | 2027-03-06 | reference-verified | IMD 1948 SE entry 81 |
| Id-ul-Fitr | 2027-03-10 | reference-verified | IMD 1948 SE entry 83 |
| Holi / Dhuleti | 2027-03-23 | reference-verified | IMD 1948 SE entry 86 |
| Mesha sankranti (instant) | 2027-04-14 15:28 IST | reference-verified | IMD 1948 SE daily panchang, p. 102 |
| Vishu / Medam 1 | 2027-04-15 (conflict: 14 Apr) | review-needed | Drik/Prokerala vs IMD festival list |
| Ram Navami | 2027-04-15 | reference-verified | IMD 1948 SE entry 95 |
| Chingam 1 / Kollavarsham 1203 | 2027-08-18 (conflict: 17 Aug) | review-needed | Drik + Prokerala vs IMD rule-A projection |
| Ashtami Rohini (Kerala) | 2027-08-24 | reference-verified (rank-B ×2) | Drik + Prokerala |
| Krishna Janmashtami | 2027-08-25 | reference-verified (rank-B ×2+) | Drik + Prokerala + CalendarLabs |
| Ganesh Chaturthi | 2027-09-04 | reference-verified (rank-B ×2) | Drik + Prokerala |
| First Onam / Thiruvonam | 2027-09-11 / 2027-09-12 | reference-verified (rank-B ×2+) | Drik + Prokerala + CalendarLabs |
| Navaratri begins | 2027-09-30 | reference-verified (rank-B ×2) | Drik + Prokerala |
| Vijayadashami (Kerala) | 2027-10-10 | reference-verified (rank-B ×2) | Prokerala + CalendarLabs |
| Dussehra (Gujarat) | 2027-10-09 | review-needed (10 Oct also listed) | Drik Gujarati + Prokerala Gujarati vs CalendarLabs |
| Diwali | 2027-10-29 | reference-verified (rank-B ×2) | Drik + Prokerala |
| Bestu Varas / VS 2084 | 2027-10-30 | reference-verified (rank-B ×2) | Drik + Prokerala |
| Christmas | 2027-12-25 | reference-verified | fixed statutory date |

## 16. Appendix B — Malayalam 2027 month starts

See `content/reference/malayalam-2027-month-starts.csv` (machine-readable). Summary:
Makaram 15 Jan, Kumbham 13 Feb, Meenam 15 Mar, Medam 15 Apr, Edavam 15 May,
Mithunam 16 Jun, Karkidakam 17 Jul, Chingam 18 Aug, Kanni 18 Sep, Thulam 18 Oct,
Vrischikam 17 Nov, Dhanu 17 Dec 2027. Jan–Mar are IMD-verified; the rest are rule-C
calculated against rank-B month tables.

## 17. Appendix C — Gujarati 2027 year/lunar boundary facts

- VS 2083: 2026-11-10 .. 2027-10-29; VS 2084 begins 2027-10-30 (Kartak 1).
- Verified month starts: Posh 1 = 2027-01-08; Phaguna 1 = 2027-03-09;
  Kartak 1 = 2027-10-30. Other months to be computed by the pipeline and snapshotted.
- 2027 has no adhika month in the Gujarati year per the rank-B panchangs consulted; the
  pipeline must still implement adhika/kshaya detection and assert none occur inside the
  dataset window (or handle them if a later check finds one).

## Change log

| Version | Date | Change |
|---|---|---|
| 1.0 | 2026-11-01 | First issued as the stage-0 accuracy contract; official 1948 SE evidence acquired; 2027 anchors documented; conflicts A-01..A-09 opened in accuracy-notes |
