# Accuracy Notes — India Calendar 2027 (Stage 0, 2026-11-01)

> Scope: the **Malayalam and Gujarati** datasets. The other 30 editions are described in [README.md](README.md).

Companion to `docs/data/calendar-data-spec.md`. This file is the audit trail: what was checked,
what conflicts, what was decided, and what still needs a human. A native reviewer should
be able to follow every claim to a URL and exact text.

Access date for all web sources below: **2026-11-01**. Time zone for all times: **IST
(+05:30)**. "IMD 1948 SE" = *Rashtriya Panchang, Saka Era 1948 (2026–2027 A.D.)*,
Positional Astronomy Centre / India Meteorological Department, published 2025.

---

## Update for dataset `.5` (2026-12-29)

The sections below record the 2026-11-01 research. Since then:

- State holiday lists were applied to 2026 and 2027: Gujarat GS/22/2025/JSR/2025/509/GH and
  GS/34/2026/GAD/PBH/e-file/1/2026/4611, Kerala G.O.(P) No. 14/2025/GAD and 22/2026/GAD
  (source ids `*-gad-holidays-*`). The corrections are listed in
  `content/reference/official-holiday-overrides.csv`.
- **A-05 changed:** Uttarayan 2027 is now **14 January** (Gujarat's notified holiday) and Vasi
  Uttarayan 15 January. The row is `review-needed` with 15 January as `altDate`.
- Kerala Milad-un-Nabi 2027 is **14 August** (Kerala list); Gujarat stays 15 August.
- Rules changed for Navratri, Ram Navami, Ganesh Chaturthi, Durga Ashtami, Vishu and
  Makaravilakku; see `calendar-pipeline/README.md` section 7.

---

## 1. What "official for 2027" means right now

- Official latest edition: **Saka 1948 (2026-03-22 .. 2027-04-20)**.
  - English: https://packolkata.imd.gov.in/download/EnglishRP2627.zip
    (SHA-256 `FE3CB9FC27647FAFC92CEDFAB3E25D53D19BBFB49E4949A8436312641174A835`,
    16,221,458 bytes; contains `RP 1948 SE Final.pdf`, 193 pp.)
  - Malayalam: https://packolkata.imd.gov.in/download/MalayalamRP2627.zip
    (SHA-256 `16B6AD5472A7D1BD5A3AED870F343FA4F9E1AA354B610D3BCEA14130471B121A`)
  - Gujarati: https://packolkata.imd.gov.in/download/GujaratiRP2627.zip
    (SHA-256 `FC4F3DB02E7A931349F25B25FC2011759BDE9035498E2B0811F4A2BE2AFAF6F3`)
  - Download links index: https://packolkata.imd.gov.in/rashtriya-panchang-english.php,
    https://packolkata.imd.gov.in/rashtriya-panchang-others.php
- **The Saka 1949 edition (2027-03-22 .. 2028-04-20) is not listed on the IMD download
  pages as of 2026-11-01.** Therefore:
  - 2027 dates through **2027-04-20** can be `reference-verified` against rank-A.
  - Dates after that are `calculated` or `reference-verified` only through ≥2 independent
    rank-B publishers.
- The online panchang at https://packolkata.imd.gov.in/panchang/en only serves "today"
  and is time-scrolled to the 1948 SE year; it cannot be used for arbitrary 2027 dates.
- A small caveat: downloaded PDFs were acquired from the live IMD site on 2026-11-01. If
  IMD revises the edition later, the checksums above no longer match — re-download and
  re-verify before relying on the extracts in this file.

**Publishing every quote:** page numbers below refer to the printed page numbers of the
English 1948 SE PDF (the `RP 1948 SE Final.pdf`); the text was extracted with
`pdftotext -layout` (MiKTeX build).

---

## 2. Confirmed anchors with evidence (2027)

### 2.1 Makara sankranti / Makaram 1 / Uttarayan — January 2027

- **Instant:** Sun enters nirayana Makara at **h. 21-10 on 14 January 2027** (IMD 1948 SE,
  daily panchang, printed p. 79: "Sun enters Nirayana Makara h. 21-10"; the entry belongs
  to Thursday 24 Pausha 1948 SE / 14 January 2027). This is in the evening after sunset
  (sunset printed h. 17-34, central station), so it is a **night sankranti**.
- **Kerala month start:** IMD's Regional Calendar – Kerala table says **Makara month
  begins 25 Pausha = 15 January 2027** (printed p. xi). Consistent with "after sunset →
  next sunrise-day". The fact that this matches the rank-B panchangs shows IMD's rule-A
  reading is correct in this instance.
- **Pongal / Thai 1 / Tai Pongal (Kerala):** IMD principal festivals, entries 67–68: Makara
  Samkranti (N.India) 14 Jan, and "Makara Snana, Tila Sankranti, Pongal (S.India), Tai
  Pongal (Kerala)" on 15 Jan 2027 (printed pp. ii–iii). That is an official statement that
  the N.India transit day and the S.India observance day differ in 2027.
- **Gujarat observance:** Drik Panchang says "Makar Sankranti **moment 09:14 PM, Jan 14**",
  "Observation Date: **January 15, 2027**", "Transit Date: January 14, 2027"
  (https://www.drikpanchang.com/sankranti/makar-sankranti-date-time.html?year=2027).
  Prokerala Gujarati calendar for January 2027 lists "15 Fri … Makar Sankranti" and
  "16 Sat Vassi Uttarayan"
  (https://www.prokerala.com/general/calendar/gujaraticalendar.php?year=2027&month=1).
  → **Uttarayan 2027 = 15 January**, Vasi Uttarayan = 16 January. Conflict A-05 below:
  CalendarLabs' Gujarat list says Makar Sankranti 14 Jan; that is the transit day, not the
  Gujarat observance. The app should use 15 Jan and note the convention.
- Prokerala Malayalam January 2027 also lists **Makaravilakku 15 January 2027** (Drik:
  "Makaravilakku January 15, 2027, based on Solar calendar",
  https://www.drikpanchang.com/malayalam/calendar/malayalam-calendar.html?year=2027).
  The date is Makaram 1, which IMD confirms (rank-A), so the Makaravilakku row can be
  `reference-verified` for the date with the festival attribution noted as rank-B.

### 2.2 Mesha sankranti / Vishu / Medam 1 — April 2027 (CONFLICT A-02)

- **Instant:** Sun enters nirayana Mesha at **h. 15-28 on 14 April 2027** (IMD 1948 SE,
  daily panchang p. 102: "Sun enters Asvini Nakshatra & Nirayana Mesha h. 15-28"),
  i.e. mid-afternoon.
- **IMD principal festivals:** entry 94 prints, for **14 April 2027** (24 Chaitra 1948 SE /
  ni 01 Vaisakha 5128 KE): "Annapurna Puja, Vaishakhi …, Mesha Samkranti (Odisha),
  **Visu (Kerala)**, … Meshadi (Tamilnadu), Tamil New Year's Day, Chaitra Samkranti, …
  Beginning of 5128 K.E." (printed p. iii). This is rank-A evidence for **14 Apr**.
- **Rank-B publishers:** Drik Panchang Vishu page: "Vishu Kani on **Thursday, April 15,
  2027**; Sankranti Moment on Vishu Kani – 03:33 PM, Apr 14"
  (https://www.drikpanchang.com/festivals/vishu/vishu-kani-date-time.html?geoname-id=1273874).
  Prokerala Malayalam April 2027: "14 Wed, … Meda Sankramam, Tamil New Year, …";
  "15 Thu, Vishu, …" (https://www.prokerala.com/general/calendar/en-calendar.php?year=2027&month=4).
  CalendarLabs Kerala 2027 state holidays: "Thursday Apr 15, 2027 — Vishu"
  (https://www.calendarlabs.com/kerala-state-holidays-2027/).
- **Why they differ:** 14 April 2027 is the transit day; 15 April is Medam 1 under the
  Malayalam month-start convention used by the rank-B sources (rule C, after-noon-cutoff).
  IMD labels the festival on the transit day (its own rule A would also say 15 April for
  the month start, but its festival list uses the transit date for "Visu").
- **Decision:** CSV row `2027-04-15` Vishu, status `review-needed`, notes both dates.
  The native reviewer must confirm which date printed Kerala calendars use for 2027;
  flipping the single row is trivial. Do not change the month-start rule silently.

### 2.3 Chingam 1 / Kollavarsham 1203 — August 2027 (CONFLICT A-01)

- **External month starts:** Drik Panchang: "Malayalam New Year — **August 18, 2027**,
  Wednesday — first day of Chingam Masam"
  (https://www.drikpanchang.com/malayalam/calendar/malayalam-calendar.html?year=2027).
  Prokerala: "Chingam 1, 2027 falls on **August 18**"
  (https://www.prokerala.com/general/calendar/en-calendar.php?year=2027&month=8) and the
  August grid labels 18 Aug as "1 Chingam".
- **Transit:** Simha sankranti 2027 = **17 August 2027, moment 02:16 PM** (Drik:
  https://www.drikpanchang.com/sankranti/simha-sankranti-date-time.html?year=2027).
  IMD's 1948 SE daily panchang gives the 2026 Simha ingress as 17 Aug 2026 h. 07:59
  (p. 39–40), with "Simhadi (Kerala), Beginning of Kollam Era" on 17 Aug 2026. Adding one
  sidereal year gives 2027-08-17 ≈ 14:08–14:16 IST (Drik's 14:16 is consistent).
- **Conflict:** under IMD's published 1948 SE rule A (before sunset) the month start would
  be **17 Aug 2027**; under the rank-B convention (rule C) it is **18 Aug 2027**.
  The 2026 case had a morning ingress (07:59) and cannot discriminate.
- **Decision:** CSV row `2027-08-18` "Chingam 1 / Malayalam New Year", `review-needed`.
  Month-start file also carries 18 Aug as the recommended working value. The app should
  be able to flip this one date after native review. Kollavarsham numbering boundary
  therefore sits at 17 vs 18 Aug 2027 (review-needed).

### 2.4 Thiruvonam / Onam — 12 September 2027

- Drik Panchang: "Thiruvonam on **Sunday, September 12, 2027**; Thiruvonam Nakshathram
  Begins – 02:58 AM on Sep 12, 2027; Ends – 06:04 AM on Sep 13, 2027"
  (https://www.drikpanchang.com/festivals/onam/onam-thiruvonam-date.html?geoname-id=1254163).
- Prokerala Malayalam September 2027: 11 Sep First Onam, **12 Sep Thiruvonam**, 13 Sep
  Third Onam, 14 Sep Fourth Onam
  (https://www.prokerala.com/general/calendar/en-calendar.php?year=2027&month=9).
- CalendarLabs Kerala: "Saturday Sep 11, 2027 — First Onam; Sunday Sep 12, 2027 —
  Thiruvonam" (https://www.calendarlabs.com/kerala-state-holidays-2027/).
  → Two independent rank-B publishers + one aggregator agree; status
  `reference-verified` (rank-B ×2), not in IMD 1948 SE coverage.

### 2.5 Vishu/Onam rule context: why Onam is Sep 12 (not August)

- Onam is the **Thiruvonam (Shravana) nakshatra day within the solar month Chingam**
  (Drik's description; consistent with IMD placing 2026 Onam on 26 Aug 2026, entry 33).
- In 2027, the first Thiruvonam after Chingam 1 (18 Aug) is 12 Sep; the earlier Thiruvonam
  (16 Aug 2027) falls before Chingam 1, so it is not Onam. This is why 2027 Onam is late.
  This is a good sanity test for the pipeline's "nakshatra in solar month" rule.

### 2.6 Gujarati year boundary / Bestu Varas — 30 October 2027

- Drik: "Gujarati New Year on **Saturday, October 30, 2027**; Pratipada Tithi Begins –
  07:05 PM on Oct 29, 2027; Ends – 05:51 PM on Oct 30, 2027"
  (https://www.drikpanchang.com/festivals/gujarati-newyear/gujarati-newyear-date-time.html?year=2027).
- Prokerala Gujarati October 2027: "Kartak 1, 2027 falls on **October 30**"; grid 30 Oct
  = "1 Kartak, Sud Padvo, Gujarati New Year"
  (https://www.prokerala.com/general/calendar/gujaraticalendar.php?year=2027&month=10).
- IMD 1948 SE chronology: "Vikram Samvat 2083 — 19 Kartika (ni) 26 Kartika — 10 Nov 2026 —
  Nirayana Luni-solar (Kartikadi)" (p. ix) → confirms the Kartikadi year start and that
  VS 2083 is the year current at the start of 2027. Next Kartikadi new year = 30 Oct 2027.
  → Bestu Varas = 2027-10-30, VS 2084 begins; status `reference-verified` (rank-B ×2;
  era rule rank-A).

### 2.7 Diwali 2027, Janmashtami 2027, Navratri/Dussehra 2027

- **Diwali/Lakshmi Puja 2027-10-29** — Drik ("Diwali October 29, 2027, Ashwina, Krishna
  Amavasi"; Lakshmi Puja & Diwali both 29 Oct) and Prokerala Gujarati ("29 Fri … Diwali";
  "30 Sat Gujarati New Year"). Rank-B ×2 → `reference-verified`.
- **Krishna Janmashtami 2027-08-25** — Drik "Krishna Janmashtami on Wednesday, August 25,
  2027" (https://www.drikpanchang.com/dashavatara/lord-krishna/krishna-janmashtami-date-time.html);
  Prokerala Malayalam Aug 2027 "25 Wed … Krishna Janmashtami"; CalendarLabs Gujarat
  "Aug 25, 2027 — Janmashtami (Shravan Vad-8)". Rank-B ×2 + aggregator →
  `reference-verified` for the date (Gujarat observance).
- **Kerala Ashtami Rohini 2027-08-24** — Drik "Ashtami Rohini August 24, 2027"; Prokerala
  "24 Tue … Sri Krishna Jayanthi". Two outlets, but note that Drik names it for the solar
  (Kerala) reckoning. Status `reference-verified` (rank-B ×2) with note.
- **Shardiya Navratri begins 2027-09-30** — Drik Malayalam list "Navarathri September 30,
  2027"; Prokerala Gujarati Sep 2027 "30 Thu … Navratri Begins"; calendardate.com
  "Navratri for the year 2027 starts on Thursday, September 30th". → `reference-verified`.
- **Gujarat Dussehra 2027-10-09** vs **Kerala Vijayadashami 2027-10-10** — Drik Gujarati
  October 2027 lists "Vijayadashami October 9, 2027, Saturday, Aso Sud Dasham" and
  "Dussehra October 9, 2027"; Prokerala Gujarati lists "09 Sat … Dussehra (Vijaya Dashmi)".
  Prokerala Malayalam October 2027 lists "09 Sat Mahanavami" and "10 Sun Vijayadashami,
  Vidyarambham"; CalendarLabs Kerala "Oct 09 Mahanavami; Oct 10 Vijaya Dasami".
  Regional difference is real (Gujarat observes Dashami on 9 Oct, Kerala/Bengal on 10 Oct).
  Gujarat row is `review-needed` because CalendarLabs Gujarat says 10 Oct (A-06).

---

## 3. Conflict register

| ID | Subject | Values in conflict | Preferred / action |
|---|---|---|---|
| A-01 | Chingam 1 2027 / Kollavarsham 1203 | **18 Aug** (Drik, Prokerala) vs **17 Aug** (IMD rule-A projection from the official 2026 sankranti instant + one sidereal year) | Working value 18 Aug, status `review-needed`; month-start rule C is the decision, native review required |
| A-02 | Vishu 2027 | **14 Apr** (IMD 1948 SE principal festival list "Visu (Kerala)") vs **15 Apr** (Drik, Prokerala, CalendarLabs Kerala) | Working value 15 Apr, status `review-needed`; consistent with rule C month start |
| A-03 | Malayalam month-start cutoff rule | rule A (before sunset; IMD 1948 SE table) vs rule C (before ~end of madhyāhna; reproduces 2027 rank-B dates) vs rule B (noon; rejected by two datapoints) | Use rule C parameterised at 0.6 of daylight; see spec §6.3 |
| A-04 | Kerala Deepavali 2027 | **28 Oct** (Prokerala Malayalam "Deepavali" on Naraka Chaturdasi day) vs **29 Oct** (CalendarLabs Kerala) | Working value 28 Oct, status `review-needed`; Kerala traditionally observes Naraka Chaturdasi, confirm with native reviewer |
| A-05 | Gujarat Makar Sankranti date | **15 Jan observance** (Drik, Prokerala) vs **14 Jan** (IMD transit day; CalendarLabs Gujarat holiday list) | Working value 15 Jan for Uttarayan, status `reference-verified` (rank-B ×2) with convention note; the 14 Jan value is the transit day and must not be used as Uttarayan |
| A-06 | Gujarat Dussehra 2027 | **9 Oct** (Drik Gujarati, Prokerala Gujarati) vs **10 Oct** (CalendarLabs Gujarat) | Working value 9 Oct, status `review-needed` |
| A-07 | Malayalam month-start dates implied by rank-B vs IMD rule-A for 2027 after April | Apr 15 vs 14; Aug 18 vs 17; Sep 18 vs 17; Dec 17 vs 16 (also May 15 same under A; Jun 15 vs 16 is not a conflict: rank-B says 16 Jun) | Accepted rank-B month starts for 2027 in the month-start CSV (rule C); flag each as calculated except Jan–Mar |
| A-08 | Avani Avittam 2027 | **16 Aug** (Drik) vs **17 Aug** (Prokerala) | Omitted from the CSV; low value for the app, unresolved |
| A-09 | Islamic observances | Prokerala/CalendarLabs/Drik agree on 2027 civil dates, but sighting can shift ±1 day; Kerala/Gujarat gazettes pending | Keep `calculated` + "subject to moon sighting" note for all except Id-ul-Fitr (IMD 1948 SE entry 83 fixes 10 Mar 2027) |

Rules for closing a conflict: two independent rank-B sources that agree + a documented
rule beats one outlet; a rank-A source beats everything for its coverage window; if rank-A
and rank-B disagree, **do not** silently choose — keep `review-needed` and tell the Lead.

---

## 4. Reference instants for pipeline tests (from IMD 1948 SE)

Extracted from the official English edition (`pdftotext -layout`); values are IST.
These are the ground truth for `pytest` comparisons inside the official coverage window
(2027-01-01 .. 2027-04-20). Tolerance for the pipeline's own computation: **±2 minutes**
for tithi/nakshatra and **±5 minutes** for sankranti (ayanamsa/ephemeris differences);
larger deltas indicate a model bug.

| Ingress (nirayana) | Date & time (IST) | Official page | 2027 relevance |
|---|---|---|---|
| Mesha | 2026-04-14 09:33 | p. 1 | — |
| Vrisha | 2026-05-15 06:22 | p. 9 | projection base for Itavam 2027 |
| Mithuna | 2026-06-15 12:53 | p. 23 | key rule datapoint (same-day under A and C) |
| Karkata | 2026-07-16 23:39 | p. 31 | projection base |
| Simha | 2026-08-17 07:59 | p. 39–40 | projection base for Chingam 1 2027 |
| Kanya | 2026-09-17 07:53 | p. 47 | projection base |
| Tula | 2026-10-17 19:52 | p. 55 | projection base |
| Vrischika | 2026-11-16 19:43 | p. 63 | projection base |
| Dhanus | 2026-12-16 10:25 | p. 71 | projection base |
| **Makara** | **2027-01-14 21:10** | p. 79 | Uttarayan/Pongal |
| Kumbha | 2027-02-13 10:09 | p. 87 | Kumbham 1 |
| Mina | 2027-03-15 07:00 | p. 95 | Meenam 1 |
| **Mesha** | **2027-04-14 15:28** | p. 102 | Vishu conflict |

**Projected 2027 moments** (official 2026 value + one sidereal year = 365 d 06 h 09 m 09 s;
uncertainty ≈ ±0.2 h at these dates, which is why Feb/May/… class decisions must be tested
against rank-B month starts rather than against my projection alone):

| Month 2027 | Ingress instant (projected) | Rule C month start | Rank-B month start |
|---|---|---|---|
| Medam | 2027-04-14 15:28 (official) | 2027-04-15 | 2027-04-15 (Prokerala: Vishu 15 Apr; Meda Sankramam 14) |
| Itavam/Edavam | 2027-05-15 12:31 | 2027-05-15 | 2027-05-15 (Prokerala: "Edavam 1, 2027 falls on May 15") |
| Mithunam | 2027-06-15 19:02 | 2027-06-16 | not separately fetched; both rules agree |
| Karkidakam | 2027-07-17 05:48 | 2027-07-17 | not separately fetched; both rules agree |
| Chingam | 2027-08-17 ~14:08 (Drik: 14:16) | 2027-08-18 | 2027-08-18 (Drik + Prokerala) |
| Kanni | 2027-09-17 14:02 | 2027-09-18 | 2027-09-18 (Prokerala) |
| Thulam | 2027-10-18 02:01 | 2027-10-18 | 2027-10-18 (Prokerala: "Thulam 1, 2027 falls on October 18") |
| Vrischikam | 2027-11-17 01:52 | 2027-11-17 | not separately fetched; both rules agree |
| Dhanu | 2027-12-16 16:34 | 2027-12-17 | 2027-12-17 (Prokerala: "Dhanu 1, 2027 falls on December 17") |

Note the pattern that validates rule C: same-day for 12:31/12:53, next-day for 14:02+.

---

## 5. Month-boundary rule derivation detail (for the reviewer)

Definitions used:
- "sunrise-day" for civil date D = `[sunrise(D), sunrise(D+1))`.
- Rule A (as published by IMD 1948 SE regional table for Kerala): if the sankranti instant
  is in `[sunrise(D), sunset(D))`, month day 1 is D; if it is at night (after sunset or
  before sunrise), month day 1 is the next sunrise-day.
- Rule B (assumed "noon" convention): same data as A but cutoff at 12:00 IST.
- Rule C (this project): same data as A but cutoff at `sunrise + 0.6 × (sunset − sunrise)`
  (end of the middle fifth of the day = start of *aparahṇa* in the five-fold Hindu day).

Why A and B fail, in one line each:
- A fails the 2027 rank-B month starts (would make Aug 17, Sep 17, Apr 14 the first days;
  rank-B says Aug 18, Sep 18, Apr 15).
- B fails 2026-06-15 (12:53 noon+: IMD and Prokerala both keep 15 Jun) and 2027-05-15
  (12:31: Prokerala keeps 15 May).
- C fits all six discriminating datapoints known to us. It is still an inference; see G2.

The pipeline must expose the fraction as a constant (e.g.
`MALAYALAM_MONTH_BOUNDARY_DAY_FRACTION = 0.6`) and pytest must record the month starts in
§4; if the native reviewer supplies a different documented convention, only this constant
plus the month-start CSV should change.

---

## 6. Cultural and localization cautions (for UI copy and review)

1. **Two "new years" in Kerala.** Chingam 1 is the Kollavarsham year start (Kerala New
   Year); Vishu (Medam 1) is the traditional astronomical new year and the more widely
   celebrated new-year day. The app must not call Vishu "the" Malayalam new year without
   the Chingam 1 context, and vice versa.
2. **Onam is a season, not one date.** The ten-day sequence: Atham (first day) → Chithira →
   Chodhi → Vishakham → Anizham → Thrikketta → Moolam → Pooradam → Uthradam (First Onam) →
   Thiruvonam (main day). The app may show only Thiruvonam + First Onam in 2027 for
   simplicity, but the description copy should say so.
3. **Vishu and Makaravilakku** are Kerala-wide but temple-linked (Sabarimala for
   Makaravilakku). Avoid claiming a public-holiday status that the state has not notified.
4. **Gujarati day names** use Sud/Vad and native day-number words (Padvo, Beej, …). The
   English UI should transliterate, not translate ("Aso Sud Padvo", not "Aso bright first").
5. **Uttarayan** is Gujarat's biggest kite-flying day; in 2027 the panchang observance is
   15 Jan (transit 14 Jan, after sunset). Marketing text saying "14 January" would be
   locally contested — note both.
6. **Bestu Varas** is a business/accounting new year (Chopda Pujan). Do not conflate it
   with the Gregorian new year in the app's copy or sorting.
7. **Janmashtami**: Gujarat observes Krishna Ashtami at midnight (25 Aug 2027); Kerala's
   Guruvayur tradition observes Ashtami-Rohini (24 Aug 2027). These are different rows in
   the two regional datasets — do not merge or cross-fall back.
8. **Islamic observances** in 2027: the civil dates from panchang publishers may differ by
   a day from the state gazette/notification. Label with "subject to moon sighting" and do
   not mark them as certain public holidays until notified.
9. **Script and names**: `name_native` fields were prepared from standard spellings and
   must be confirmed by a native reviewer; Malayalam/Gujarati PDF text extraction has
   legacy-font artifacts and is not a reliable source for spelling.
10. **No religious iconography** (technical contract §6); festival copy must stay neutral
    and factual.

---

## 7. Open questions / next actions

| # | Action | Owner | When |
|---|---|---|---|
| 1 | Native reviewer confirms Malayalam month-cutoff convention (rule C, 0.6 fraction) | Lead / native reviewer | before release 1.0 |
| 2 | Confirm Vishu 2027 = 14 or 15 Apr, and Chingam 1 = 17 or 18 Aug, against a printed Kerala calendar/panchangam | native reviewer | before release 1.0 |
| 3 | Obtain/attach the Kerala and Gujarat 2027 public-holiday gazettes; update `is_public_holiday` flags | Lead | when published (usually Dec 2026) |
| 4 | Re-verify all 2027 dates against Saka 1949 Rashtriya Panchang when it appears (~mid-2027); upgrade/downgrade statuses; bump dataset id | pipeline + research | mid-2027 |
| 5 | Confirm Gujarat Dussehra 9 vs 10 Oct 2027 with a second Gujarati panchang (preferably printed) | research | before release |
| 6 | Confirm Kerala Deepavali 28 vs 29 Oct 2027 | native reviewer | before release |
| 7 | Decide whether the app shows nakshatra/tithi at sunrise or at "current time"; if current, add live computation per row instead of static value | app + pipeline | design sign-off |

---

## 8. Source list used in this file

Full registry (with publisher, URL, access date, exact support): `docs/data/sources.md` and
`content/reference/sources.json`. Rank-A evidence: IMD Rashtriya Panchang 1948 SE
(English PDF; Malayalam/Gujarati editions for native month tables). Rank-B evidence: Drik
Panchang 2027 pages, Prokerala 2026/2027 Malayalam and Gujarati calendar pages. Rank-C
corroboration: CalendarLabs 2027 state holiday pages, TimeandDate 2027 India holidays,
Wikipedia Malayalam-calendar article (background only). Social-media posts encountered in
search were **not** used as evidence.
