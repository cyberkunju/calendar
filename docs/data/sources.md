# Source Registry — India Calendar 2027

> Scope: the **Malayalam and Gujarati** datasets. The other 30 editions use the [research pack](../research-2027/README.md).

Human-readable registry for every source cited in `docs/data/calendar-data-spec.md`,
`docs/data/accuracy-notes.md`, `content/reference/*.csv`, and the machine-readable twin
`content/reference/sources.json`.

**Access date for all web sources: 2026-11-01** (Asia/Kolkata). Registry version 1.0.
Source IDs are stable slugs and are the FK target for `FestivalRecord.sourceId` in the
pipeline output.

Rank definitions (from `docs/data/calendar-data-spec.md` §3):
**A** official government panchang/gazette · **B** independent panchang publisher ·
**C** reputable aggregator/reference (corroboration only) · **D** unverified (never cited).

---

## 1. Official / rank A

### 1.1 IMD Rashtriya Panchang, Saka Era 1948 (2026–2027 AD)

Publisher: **Positional Astronomy Centre (PAC), India Meteorological Department,
Ministry of Earth Sciences, Government of India**. Published 2025.

| Source ID | Language | URL | Local artifact (downloaded 2026-11-01) | SHA-256 |
|---|---|---|---|---|
| `imd-rp-1948se-en` | English | https://packolkata.imd.gov.in/download/EnglishRP2627.zip | `RP 1948 SE Final.pdf` (193 pp., 17,113,702 B) inside 16,221,458 B zip | `FE3CB9FC27647FAFC92CEDFAB3E25D53D19BBFB49E4949A8436312641174A835` |
| `imd-rp-1948se-ml` | Malayalam | https://packolkata.imd.gov.in/download/MalayalamRP2627.zip | `Malayalam 1948SE.pdf` inside 6,650,237 B zip | `16B6AD5472A7D1BD5A3AED870F343FA4F9E1AA354B610D3BCEA14130471B121A` |
| `imd-rp-1948se-gu` | Gujarati | https://packolkata.imd.gov.in/download/GujaratiRP2627.zip | `Gujarati 1948SE.pdf` inside 8,233,059 B zip | `FC4F3DB02E7A931349F25B25FC2011759BDE9035498E2B0811F4A2BE2AFAF6F3` |

Download indexes (used to establish which editions exist and that Saka 1949 is not yet
published):

| Source ID | URL | What it establishes |
|---|---|---|
| `imd-rp-download-en` | https://packolkata.imd.gov.in/rashtriya-panchang-english.php | Latest English edition listed = 2026-27 (Saka 1948); no Saka 1949 edition as of 2026-11-01 |
| `imd-rp-download-others` | https://packolkata.imd.gov.in/rashtriya-panchang-others.php | Malayalam + Gujarati 2026-27 editions exist; no Saka 1949 |
| `imd-rp-preface` | https://packolkata.imd.gov.in/panchang/en/preface | Official statement that the 1948 Saka (2026–27 AD) edition was prepared at PAC Kolkata; edition purpose/scope |
| `imd-panchang-explanation` | https://packolkata.imd.gov.in/panchang/en/explanation | Authoritative definitions: tithi/nakshatra/yoga/karana, sunrise-day convention, variable vs fixed ayanamsa, sunrise refraction model, lunar-month (amanta) definition, ahoratra notation |
| `imd-panchang-online` | https://packolkata.imd.gov.in/panchang/en | Online panchang quantised to "today" (2026-11-01); confirms it is not an archive for arbitrary 2027 dates |

**What the 1948 SE English PDF supports (exact locations, all printed page numbers):**
- Principal festivals and anniversaries, 2026-03-22 .. 2027-04-20 — **pp. i–iii**.
  Examples used: entry 67–68 Makara sankranti/Pongal (14/15 Jan 2027); entry 73 Republic
  Day (26 Jan 2027); entry 81 Maha Shivaratri (6 Mar 2027); entry 83 Id-ul-Fitr
  (10 Mar 2027); entry 85–86 Indian New Year/Holikadahana/Holi (22/23 Mar 2027);
  entry 94–95 "Visu (Kerala)"/Ram Navami (14/15 Apr 2027).
- Regional Calendar — Kerala (solar) month beginnings for 1948 SE — **p. xi**:
  Simha 17 Aug 2026 (year beginning), Kanya 17 Sep 2026, Thula 18 Oct 2026,
  Vrischika 17 Nov 2026, Dhanus 16 Dec 2026, **Makara 15 Jan 2027**, **Kumbha 13 Feb
  2027**, **Meena 15 Mar 2027**.
- Regional Calendar — luni-solar, "Maharashtra, Gujarat, Andhra & Karnataka (Mukhya Mana)"
  and "UP/Bihar/MP/Rajasthan (Gauna Mana)" — **pp. xii–xiii**: gives the amanta month
  starts and marks the **Kartikadi year beginning in Gujarat** (+ footnote) — used for the
  Vikram Samvat year-start convention.
- Chronological Eras table — **p. ix**: "Vikram Samvat 2083 — 19 Kartika — 10 Nov 2026 —
  Nirayana Luni-solar (Kartikadi)"; "Kollam 1202 — 26 Sravana — 17 Aug 2026 — Nirayana
  Solar (Simhadi)"; "Saka (Traditional) 1948 — 24 Chaitra — 14 Apr 2026 — Meshadi".
- Daily panchang pages — exact Sun ingress moments used in `docs/data/accuracy-notes.md` §4:
  Mesha 2026-04-14 09:33 (p. 1); Vrisha 2026-05-15 06:22 (p. 9); Mithuna 2026-06-15 12:53
  (p. 23); Karkata 2026-07-16 23:39 (p. 31); Simha 2026-08-17 07:59 (pp. 39–40);
  Kanya 2026-09-17 07:53 (p. 47); Tula 2026-10-17 19:52 (p. 55); Vrischika 2026-11-16
  19:43 (p. 63); Dhanus 2026-12-16 10:25 (p. 71); **Makara 2027-01-14 21:10** (p. 79);
  Kumbha 2027-02-13 10:09 (p. 87); Mina 2027-03-15 07:00 (p. 95); **Mesha 2027-04-14
  15:28** (p. 102).
- Ayanamsa value on 1 Chaitra 1948 (2026-03-22): **24° 13′ 30″** — star-chart page for
  April 2026 (printed p. 1 area; text line "Ayanamsa on 1st Chaitra : 24° 13′ 30″").
- Methodology confirmation that the regional solar months use variable (increasing)
  nirayana ayanamsa, while the separate "All-India Nirayana (saura) calendar" uses a fixed
  23°15′ ayanamsa — **p. vii / explanation page**.

**Regional-language editions (`-ml`, `-gu`)** duplicate the same tables in native script;
they were used to cross-check the Kollam-era and Vikram-Samvat rows above (e.g. the
Malayalam PDF's Kollam 1202 row and the Gujarati PDF's "વિક્રમ સંવત ૨૦૮૩" row, both
2026-11-10). **Caveat:** both PDFs use legacy fonts; `pdftotext` output has systematic
glyph-mapping errors (e.g. Malayalam `ാ`/`മ` confusion). Do not trust raw extracted native
strings as spelling evidence; use them only for numbers and visual spot-checks.

**Not yet available (important):** Saka 1949 edition (2027-03-22 .. 2028-04-20). The
download pages list only up to 2026-27 as of 2026-11-01. This is why most 2027 dates after
20 April are `calculated` rather than `reference-verified`.

### 1.2 State holiday gazettes (not yet published for 2027)

| Source ID | Publisher | URL | Status 2026-11-01 |
|---|---|---|---|
| `gujarat-gad-holidays` | General Administration Department, Government of Gujarat | https://gad.gujarat.gov.in/personnel/holidays.htm | Page exists; 2027 notification not issued as of access date. **Do not** use 2026 list for 2027 holidays; re-check in Dec 2026. |
| `kerala-govt-holidays` | Government of Kerala (General Administration Dept.) | not located for 2027 | 2027 gazette not published as of access date. Holiday flags in the CSVs are therefore provisional; see `docs/data/accuracy-notes.md` §6–7. |

---

## 2. Rank B — independent panchang publishers

### 2.1 Drik Panchang (drikpanchang.com)

Publisher: Drik Panchang (well-established Hindu panchang publisher, India). Pages are
rendered for a **selected city**; the default in fetches was New Delhi unless a geoname-id
was specified. That matters for sunrise/tithi-day mapping — the date conclusions drawn
from it are location-robust for the anchors used, but re-check city-sensitive entries for
Ahmedabad/Thiruvananthapuram when the pipeline locates its reference.

| Source ID | URL | What exactly it supports | Used for |
|---|---|---|---|
| `drik-malayalam-calendar-2027` | https://www.drikpanchang.com/malayalam/calendar/malayalam-calendar.html?year=2027 | 2027 Malayalam festival list incl. "Malayalam New Year — August 18, 2027 — first day of Chingam Masam"; Onam Sep 12; Makaravilakku Jan 15; Mandalakala Nov 17; Guruvayur Ekadasi Dec 9 | Chingam 1 conflict, Onam, Kerala festival dates |
| `drik-gujarati-calendar-2027` | https://www.drikpanchang.com/gujarati/calendar/gujarati-calendar.html?year=2027 | 2027 Gujarati festival list incl. Uttarayana Jan 15; Vasant Panchami Feb 11; Maha Shivaratri Mar 6; Holi/Holika Dahan/Dhuleti; Guru Purnima Jul 18; Raksha Bandhan Aug 17; Ganesh Chaturthi Sep 4; Navratri Begins Sep 30; Dussehra/Vijayadashami Oct 9; Vagh Baras Oct 26; Dhanteras Oct 27; Diwali Oct 29; Govardhan/Bestu Varsh Oct 30; Bhai Beej Oct 31; Labh Pancham Nov 3; Dev Diwali Nov 13 | Gujarati festival rows |
| `drik-onam-2027` | https://www.drikpanchang.com/festivals/onam/onam-thiruvonam-date.html?geoname-id=1254163 | "Thiruvonam on Sunday, September 12, 2027"; nakshatra begins 02:58 IST Sep 12, ends 06:04 IST Sep 13 (Thiruvananthapuram) | Onam anchor (nakshatra timing) |
| `drik-simha-sankranti-2027` | https://www.drikpanchang.com/sankranti/simha-sankranti-date-time.html?year=2027 | "Simha Sankranti Moment — 02:16 PM, Aug 17, 2027"; transit date Aug 17 | Chingam 1 rule evidence |
| `drik-makar-sankranti-2027` | https://www.drikpanchang.com/sankranti/makar-sankranti-date-time.html?year=2027 | "Makar Sankranti Moment — 09:14 PM, Jan 14"; "Observation Date: January 15, 2027; Transit Date: January 14, 2027" | Uttarayan anchor + after-sunset rule |
| `drik-vishu-2027` | https://www.drikpanchang.com/festivals/vishu/vishu-kani-date-time.html?geoname-id=1273874 | "Vishu Kani on Thursday, April 15, 2027"; "Sankranti Moment on Vishu Kani — 03:33 PM, Apr 14" (Cochin) | Vishu conflict |
| `drik-janmashtami-2027` | https://www.drikpanchang.com/dashavatara/lord-krishna/krishna-janmashtami-date-time.html | Search-result snippet: "Krishna Janmashtami on Wednesday, August 25, 2027" (full page not fetched) — treat as rank-B snippet | Janmashtami corroboration |
| `drik-gujarati-newyear-2027` | https://www.drikpanchang.com/festivals/gujarati-newyear/gujarati-newyear-date-time.html?year=2027 | Search-result snippet: "Gujarati New Year on Saturday, October 30, 2027; Pratipada Tithi Begins 07:05 PM Oct 29; Ends 05:51 PM Oct 30" — treat as rank-B snippet | Bestu Varas corroboration |
| `drik-gujarati-diwali-calendar-2027` | https://www.drikpanchang.com/gujarati/diwali/gujarati-diwali-calendar.html?year=2027 | Search-result snippet: "Vijayadashami on Saturday, October 9, 2027 …" — treat as rank-B snippet | Gujarat Dussehra conflict |

### 2.2 Prokerala (prokerala.com)

Publisher: Prokerala (Kerala-based astrology/calendar portal; long-running panchang
computations). Malayalam pages are rendered for **Thiruvananthapuram**; Gujarati pages
for **Ahmedabad** (both stated on the pages), which makes it directly useful for our
reference locations. Festival lists in these pages are also a source of the "month N begins
on date X" statements quoted in `docs/data/accuracy-notes.md`.

| Source ID | URL | What exactly it supports |
|---|---|---|
| `prokerala-ml-2026-06` | https://www.prokerala.com/general/calendar/en-calendar.php?year=2026&month=6 | "Midhunam 1, 2026 falls on June 15"; Mithuna Ravi Samkramam Jun 15 — key rule datapoint |
| `prokerala-ml-2026-08` | https://www.prokerala.com/general/calendar/en-calendar.php?year=2026&month=8 | "Chingam 1, 2026 falls on August 17"; Kolla Varsham Aarambam Aug 17 (matches IMD 1948 SE) |
| `prokerala-ml-2027-04` | https://www.prokerala.com/general/calendar/en-calendar.php?year=2027&month=4 | Search-result snippet: "14 Wed … Meda Sankramam, Tamil New Year, …; 15 Thu, Vishu, …" |
| `prokerala-ml-2027-05` | https://www.prokerala.com/general/calendar/en-calendar.php?year=2027&month=5 | "Edavam 1, 2027 falls on May 15" (rules out noon cutoff) |
| `prokerala-ml-2027-08` | https://www.prokerala.com/general/calendar/en-calendar.php?year=2027&month=8 | "Chingam 1, 2027 falls on August 18"; Karkidaka Vavu Aug 2; Sri Krishna Jayanthi Aug 24; Krishna Janmashtami Aug 25 |
| `prokerala-ml-2027-09` | https://www.prokerala.com/general/calendar/en-calendar.php?year=2027&month=9 | "Kanni 1, 2027 falls on September 18"; First Onam Sep 11; Thiruvonam Sep 12; Third/Fourth Onam Sep 13/14; Vinayaka Chathurthi Sep 4; Navratri Begins Sep 30 |
| `prokerala-ml-2027-10` | https://www.prokerala.com/general/calendar/en-calendar.php?year=2027&month=10 | "Thulam 1, 2027 falls on October 18"; Durga Ashtami Oct 7; Mahanavami Oct 9; Vijayadashami/Vidyarambham Oct 10; Deepavali Oct 28 |
| `prokerala-ml-2027-12` | https://www.prokerala.com/general/calendar/en-calendar.php?year=2027&month=12 | "Dhanu 1, 2027 falls on December 17"; Guruvayur Ekadashi Dec 9; Mandala Pooja Dec 27 |
| `prokerala-gu-2027-01` | https://www.prokerala.com/general/calendar/gujaraticalendar.php?year=2027&month=1 | "Posh 1, 2027 falls on January 8"; Makar Sankranti Jan 15; Vassi Uttarayan Jan 16; Republic Day Jan 26 |
| `prokerala-gu-2027-03` | https://www.prokerala.com/general/calendar/gujaraticalendar.php?year=2027&month=3 | "Phaguna 1, 2027 falls on March 9"; Maha Shivratri Mar 6; Holika Dahan Mar 22; Holi Mar 23; Good Friday Mar 26 |
| `prokerala-gu-2027-10` | https://www.prokerala.com/general/calendar/gujaraticalendar.php?year=2027&month=10 | "Kartak 1, 2027 falls on October 30"; Navratri/Vijaya Dashmi Oct 9; Dhan Terash Oct 27; Diwali Oct 29; Gujarati New Year Oct 30; Bhai Bij Oct 31 |

---

## 3. Rank C — corroboration / background

| Source ID | Publisher | URL | What it supports (corroboration only) |
|---|---|---|---|
| `calendarlabs-kerala-2027` | CalendarLabs (aggregator) | https://www.calendarlabs.com/kerala-state-holidays-2027/ | Kerala 2027 state-holiday list used as provisional `is_public_holiday` evidence: Vishu 15 Apr; Sivarathri 6 Mar; Idul-Fitr 10 Mar; Good Friday 26 Mar; Easter 28 Mar; May Day 1 May; Bakrid 17 May; Independence Day 15 Aug; Milad 15 Aug; First Onam 11 Sep; Thiruvonam 12 Sep; Gandhi Jayanti 2 Oct; Mahanavami 9 Oct; Vijaya Dasami 10 Oct; Deepavali 29 Oct; Christmas 25 Dec |
| `calendarlabs-gujarat-2027` | CalendarLabs (aggregator) | https://www.calendarlabs.com/gujarat-state-holidays-2027/ | Gujarat 2027 provisional holiday list: Makar Sankranti 14 Jan (transit-day value — conflicts with rank-B observance 15 Jan); Holi 22 Mar; Ram Navmi 15 Apr; Janmashtami 25 Aug; Vijayadashami 10 Oct (conflicts); Diwali 29 Oct; Vikram Samvat New Year 30 Oct |
| `timeanddate-india-2027` | TimeandDate | https://www.timeanddate.com/holidays/india/2027 | Search-result snippet only: lists Janmashtami (Smarta) 25 Aug 2027; Diwali/Deepavali gazetted; Govardhan Puja 30 Oct. Snapshot-level corroboration, not used for any verified claim |
| `calendardate-navratri-2027` | calendardate.com | https://www.calendardate.com/navratri_2027.htm | Search-result snippet: Navratri 2027 starts Thursday, September 30, ends October 8 |
| `wikipedia-malayalam-calendar` | Wikipedia | https://en.wikipedia.org/wiki/Malayalam_calendar | Background only: Kollam era origin 825 CE, month order, zodiac mapping, Vishu/Onam/Makaravilakku significance. **Not** used for any date claim |

---

## 4. Derived artifacts (not sources in the citation sense)

- `pdftotext -layout` output of the IMD 1948 SE English PDF was used to extract page-level
  facts; the extract is reproducible from the PDF with MiKTeX `pdftotext` (or poppler).
- A small stdlib Python parser mapped "Sun enters Nirayana <rasi> h. HH-MM" lines to the
  daily-entry dates and projected 2027 ingress moments by adding one sidereal year
  (365 d 06 h 09 m 09 s). The **projected** instants are audit aids; only the official
  2026–27 instants in `docs/data/accuracy-notes.md` §4 are citable facts.
- Raw downloads and extracts were **deleted** from `content/reference/` after capture to keep
  the repository free of 30+ MB binaries; the SHA-256 values in §1.1 let anyone reproduce
  the exact files.

Reproduce:

```powershell
# 1) download (plain HTTP worked for this host; HTTPS failed in one sandbox)
Invoke-WebRequest http://packolkata.imd.gov.in/download/EnglishRP2627.zip -OutFile EnglishRP2627.zip
Get-FileHash EnglishRP2627.zip -Algorithm SHA256   # must equal §1.1
# 2) extract + text
Expand-Archive EnglishRP2627.zip -DestinationPath rp
pdftotext -layout "rp/RP 1948 SE Final.pdf" rp.txt
# 3) verify the anchors above by searching rp.txt for e.g.
#    "Sun enters Nirayana Makara", "Visu (Kerala)", "PRINCIPAL FESTIVALS"
```

---

## 5. Sources deliberately excluded

- Facebook/Instagram posts, question-and-answer pages, and content farms encountered in
  search results (e.g. generic "2027 festival calendar" reels/posts). They contained
  unverifiable claims and were used only as leads to the publishers above.
- Any site that displayed a 2027 date without a documented computation rule or location.
- Social-media "Uttarayan 14 January 2027" posts: contradicted by rank-B panchang
  observance (15 Jan) and superseded by the transit-vs-observance note (A-05).

---

## 6. Maintenance

- Re-check the IMD download index at least monthly until the Saka 1949 edition appears.
- When a state gazette publishes 2027 holidays, add the source plus its rank-A rows to
  §1.2, and update `is_public_holiday` flags in the CSVs (keep the old value in `notes`
  history if it changes).
- If a rank-B publisher changes a 2027 date, add a row to `docs/data/accuracy-notes.md` §3 with
  both values and the access date; never silently update the CSV.
- Registry changes must be mirrored in `content/reference/sources.json` in the same commit.
