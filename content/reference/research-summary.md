# Research Summary — India Calendar 2027 (Stage 0)

Prepared 2026-11-01 (Asia/Kolkata) by the accuracy research role. Evidence and audit trail:
`docs/data/accuracy-notes.md`; rules/schemas: `docs/data/calendar-data-spec.md`; sources:
`docs/data/sources.md` + `content/reference/sources.json`.

## 1. Headline

- Official IMD *Rashtriya Panchang* exists only for **Saka 1948 = 2026-03-22 .. 2027-04-20**.
  The **Saka 1949 (2027-28) edition is not published** as of 2026-11-01.
- Therefore everything after **2027-04-20** is *calculated and cross-checked*, not
  officially verified. The dataset `verification` must say
  `calculated-and-cross-checked`, and the provenance screen must say this plainly.
- 2027 web sources are computed panchang publications (future data), not gazettes. We
  recorded access dates and require **two independent publishers** to agree before
  marking a post-April date `reference-verified`. A single aggregator is never enough.

## 2. Confirmed anchors (working dataset values)

| Anchor | Working date | Status |
|---|---|---|
| Makar Sankranti transit | 2027-01-14, 21:10 IST | official (IMD) |
| Makaram 1 / Makaravilakku / Pongal | 2027-01-15 | official (IMD month table + festival list) |
| Uttarayan (Gujarat observance) | **2027-01-15** (Vasi Uttarayan 16 Jan) | rank-B ×2; 14 Jan is the transit day |
| Republic Day | 2027-01-26 | official |
| Maha Shivaratri | 2027-03-06 | official |
| Id-ul-Fitr / Ramzan Id | 2027-03-10 | official |
| Holika Dahan / Holi (Dhuleti) | 2027-03-22 / 2027-03-23 | official |
| Mesha Sankranti transit | 2027-04-14, 15:28 IST | official |
| Vishu / Medam 1 | **2027-04-15** (IMD list says 14 Apr) | **review-needed** |
| Ram Navami | 2027-04-15 | official |
| Chingam 1 / Kollavarsham 1203 | **2027-08-18** (IMD-rule reading 17 Aug) | **review-needed** |
| Ashtami Rohini (Kerala) | 2027-08-24 | rank-B ×2 |
| Krishna Janmashtami | 2027-08-25 | rank-B ×2 + aggregator |
| Ganesh Chaturthi | 2027-09-04 | rank-B ×2 |
| First Onam / Thiruvonam | 2027-09-11 / **2027-09-12** | rank-B ×2 (+aggregator) |
| Shardiya Navratri begins | 2027-09-30 | rank-B ×2 |
| Kerala Vijayadashami | 2027-10-10 | rank-B ×2 |
| Gujarat Dussehra | **2027-10-09** (10 Oct also listed) | **review-needed** |
| Diwali / Lakshmi Puja | 2027-10-29 | rank-B ×2 |
| Bestu Varas / VS 2084 begins | 2027-10-30 | rank-B ×2 + official era rule |
| Christmas | 2027-12-25 | fixed statutory date |

Quotes/locations for each: `docs/data/accuracy-notes.md` §2.

## 3. Unresolved conflicts (never silently pick)

| ID | Issue | Working value | Resolve by |
|---|---|---|---|
| A-01 | Chingam 1 2027 / Kollavarsham 1203: 18 Aug (Drik+Prokerala) vs 17 Aug (IMD rule-A projection); year boundary moves with it | 18 Aug | native reviewer / printed Kerala panchangam |
| A-02 | Vishu 2027: IMD festival list 14 Apr vs Drik/Prokerala/CalendarLabs 15 Apr | 15 Apr | native reviewer |
| A-03 | Malayalam month-boundary cutoff: rule A (before sunset; IMD 1948 table) vs rule C (before ~end of *madhyāhna*; only rule consistent with all 2027 rank-B starts) | rule C, daylight fraction 0.6 | native reviewer; constant is parameterised |
| A-04 | Kerala Deepavali: 28 Oct (Prokerala, Naraka Chaturdasi) vs 29 Oct (CalendarLabs Kerala) | 28 Oct | native reviewer |
| A-05 | Gujarat Makar Sankranti: observance 15 Jan (Drik+Prokerala) vs transit/aggregator 14 Jan | 15 Jan | convention note in UI |
| A-06 | Gujarat Dussehra: 9 Oct (Drik Gujarati+Prokerala) vs 10 Oct (CalendarLabs) | 9 Oct | a second Gujarati panchang |
| A-09 | Islamic dates beyond official coverage (Bakrid, Milad) depend on sighting | as listed | state gazette / sighting announcement |

If unresolved before release: keep `review-needed`, show the alternate date in the festival
detail, never present it as certain.

## 4. What the app must label

- **Dataset:** `verification = calculated-and-cross-checked`; provenance screen states the
  official window (to 2027-04-20) and that later dates are astronomical calculations
  cross-checked against two panchang publishers.
- **Per day:** `dataStatus` = maximum of component statuses (spec §4).
- **Per festival:** `review-needed` entries visibly marked in the detail (text/semantics, not
  colour only); every festival detail shows its verification note/source hint.
- **Sunrise/sunset, tithi, nakshatra:** labelled "calculated for Thiruvananthapuram /
  Ahmedabad" — they differ elsewhere.
- High-visibility festivals (Onam, Vishu, Chingam 1, Diwali, Bestu Varas, Uttarayan) each
  need a one-line provenance note; the reference CSVs already carry it.

## 5. Delivered inputs

- `content/reference/malayalam-2027-festivals.csv` — 25 Kerala rows, exact required columns,
  conflicts annotated in `notes`.
- `content/reference/gujarati-2027-festivals.csv` — 31 Gujarat rows, same schema.
- `content/reference/malayalam-2027-month-starts.csv` — 12 Kollavarsham month starts with
  ingress instants/rule (audit + pytest aid).
- `content/reference/sources.json` — 34 `SourceRecord`s (rank A/B/C, access dates, exact
  support notes).
- `tools/validate_reference.py` — stdlib validator, run before shipping.
- `docs/data/calendar-data-spec.md`, `docs/data/accuracy-notes.md`, `docs/data/sources.md`.

Only supported dates included. Deliberately omitted/flagged: Avani Avittam (16 vs 17 Aug
conflict, omitted); Sree Narayana Guru Jayanti/Samadhi (conflicting values, omitted);
Labh Pancham/Dev Diwali (single source → `calculated`).

## 6. Cultural / localization cautions

1. Kerala has two new-year concepts: **Chingam 1** (Kollavarsham year start) and **Vishu**
   (Medam 1, traditional astronomical new year). Do not conflate them in copy.
2. **Onam is a ten-day season**; 2027's Thiruvonam is late (12 Sep) because the earlier
   Thiruvonam falls before Chingam begins. Label "Thiruvonam (Onam); First Onam 11 Sep".
3. **Uttarayan** (Gujarat kite festival) is observed **15 Jan 2027** even though the
   astronomical transit is 14 Jan evening. Saying "14 January" will be locally contested.
4. **Bestu Varas** is a business/accounting new year (Chopda Pujan), not the Gregorian new
   year; keep it separate from 1 Jan.
5. **Janmashtami is regional:** Kerala/Guruvayur Ashtami-Rohini 24 Aug 2027 vs
   Gujarat/North Krishna Ashtami 25 Aug 2027. Never cross-fill between the two datasets.
6. **Gujarati day names** (`Aso Sud Padvo`, `Kartak Vad Amas`) must be transliterated, not
   translated; native-script spellings need native-review sign-off.
7. **Islamic observances** can shift ±1 day with local sighting; keep `calculated` and
   subject to gazette notification.
8. No religious iconography; festival copy neutral and factual (design contract §6).

## 7. Future/simulated web data + rule-based fallbacks

- 2027 is future data; web results may be computed, cached or simulated. We prefer the
  government PDF where it exists, require two-publisher agreement outside it, record access
  dates, and keep every conflict visible.
- Fallback order when a source changes: **statute/gazette → IMD edition → two-publisher
  agreement → rule computation + single publisher → `review-needed`**. Never invent a date.
- Fully rule-reproducible parts: sankranti instants, tithi, nakshatra, fixed statutory
  dates. The 2027 instants and month starts needed to regenerate the calendar are in
  `docs/data/accuracy-notes.md` §4 and the month-starts CSV.

## 8. Still needed from research/humans (pipeline is not blocked)

- Resolve A-01..A-06; attach Kerala/Gujarat 2027 gazettes when published (Dec 2026);
  re-verify against Saka 1949 Rashtriya Panchang when it appears (mid-2027).
- Pipeline must expose the Malayalam boundary fraction (`0.6` of daylight, rule C) as a
  constant and assert the 12 month starts. If the native reviewer changes the convention,
  only that constant + affected festival rows change.
