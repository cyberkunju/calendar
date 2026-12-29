# India Calendar 2027 — Batch 3 Deep Research Report (South Solar New Calendars & Gujarati/Malayalam Verification)

**Compiled:** 2026-12-29  
**Coverage:** Full Gregorian year **2027** plus boundary transitions in **December 2026** and **January 2028**  
**Scope:**
1. **#4 Tamil Calendar 2027** *(New)*
2. **#16 Tulu Calendar 2027** *(New)*
3. **#25 Kodava Calendar 2027** *(New)*
4. **Verify #2 Gujarati Calendar 2027** *(Verification & gap fill)*
5. **Verify #7 Malayalam Calendar 2027** *(Verification & gap fill)*

**Weekday Verification:** Every Gregorian weekday and solar-month day count in this report was independently checked via Python `datetime.date` arithmetic.

### Source-Rank Legend
- **Rank A:** Official State/UT Government Gazette & Holiday Notifications (`G.O.` / `GAD` / `DPAR`), authoritative astronomical ephemeris (`drikpanchang.com`, `timeanddate.com`).
- **Rank B:** Reputable regional calendars/newspapers/cultural bodies (`thehindu.com`, `onmanorama.com`, `srirangaminfo.com`, `kodagu.nic.in`, `codavanationalcouncil.in`, `kodagufirst.in`, `jathaka.com`, `keralamcalendar.in`, `karnatakacalendar.in`, `mangaloreheritage.com`, `mypanchang.com`, `wikipedia.org`, `publicholidays.in`, `officeholidays.com`, `calendarkerala.com`, `py.gov.in`, `comply4hr.com`, `praansconsultech.com`, `hrminfostore.in`, `hrtailor.com`, `sankhlaco.com`, `sdcet.org.in`, `sgcservicesblog.com`, `valuefirstconsultancy.com`, `kppha.in`).
- **Rank C:** Secondary panchang/astrology blogs & aggregators (explicitly flagged where they disagree with Rank A/B sources or contain errors).

> **URL note:** Web search returned vertex-redirect URLs; canonical site/document identifiers retrieved in results are listed per row. No unverified deep URL paths are fabricated.

---

## Cross-Calendar Astronomical Anchor: All 12 Sidereal Solar Sankrantis in 2027 (IST)

Reference: Drik Panchang, Chennai (`13.0827° N, 80.2707° E`, IST = UTC+05:30) — **Rank A** (`drikpanchang.com`, cross-checked against `findmyastro.com` within 1–6 min).  
Boundary anchors: **Dhanu Sankranti 2026** = Wed `2026-12-16` 10:29 AM IST (`drikpanchang.com` / `cycle.in`); **Makara Sankranti 2028** = Sat `2028-01-15` (transit timing not pulled; check exact Jan 2028 ingress moment for Tamil vs Kerala — see Honest Gaps).

| # | Sankranti (Rashi Entry) | Transit Date & Weekday | Transit Time (IST, Drik/Chennai) | Alternate Ephemeris (`findmyastro.com`) | Tamil Month 1 (Sunset Rule) | Malayalam Month 1 (Aparahna / 3⁄5 Day Rule) | Split? |
|---|---|---|---|---|---|---|---|
| 0 | Dhanu (2026 boundary) | Wed 2026-12-16 | 10:29 AM | — | Margazhi 1 = Wed 2026-12-16 | Dhanu 1 = Wed 2026-12-16 *(inferred; verify)* | No |
| 1 | **Makara** (Capricorn) | Thu 2027-01-14 | **09:14 PM** | 09:10 PM | **Thai 1 = Fri 2027-01-15** | **Makaram 1 = Fri 2027-01-15** | No |
| 2 | **Kumbha** (Aquarius) | Sat 2027-02-13 | 10:13 AM | — | Maasi 1 = Sat 2027-02-13 | Kumbham 1 = Sat 2027-02-13 | No |
| 3 | **Meena** (Pisces) | Mon 2027-03-15 | 07:04 AM | — | Panguni 1 = Mon 2027-03-15 | Meenam 1 = Mon 2027-03-15 | No |
| 4 | **Mesha** (Aries) | Wed 2027-04-14 | **03:33 PM** | 03:28 PM | **Chithirai 1 = Wed 2027-04-14** | **Medam 1 = Thu 2027-04-15** | **YES (+1d ML)** |
| 5 | **Vrishabha** (Taurus) | Sat 2027-05-15 | 12:24 PM | — | Vaikasi 1 = Sat 2027-05-15 | Edavam 1 = Sat 2027-05-15 | No |
| 6 | **Mithuna** (Gemini) | Tue 2027-06-15 | **07:00 PM** | — | Aani 1 = Wed 2027-06-16 | Mithunam 1 = Wed 2027-06-16 | No |
| 7 | **Karka** (Cancer) | Sat 2027-07-17 | 05:52 AM | — | Aadi 1 = Sat 2027-07-17 | Karkidakam 1 = Sat 2027-07-17 | No |
| 8 | **Simha** (Leo) | Tue 2027-08-17 | **02:16 PM** | 02:13 PM | **Aavani 1 = Tue 2027-08-17** | **Chingam 1 = Wed 2027-08-18** | **YES (+1d ML)** |
| 9 | **Kanya** (Virgo) | Fri 2027-09-17 | **02:14 PM** | — | **Purattasi 1 = Fri 2027-09-17** | **Kanni 1 = Sat 2027-09-18** | **YES (+1d ML)** |
| 10 | **Tula** (Libra) | Mon 2027-10-18 | 02:12 AM | 02:08 AM | Aippasi 1 = Mon 2027-10-18 | Thulam 1 = Mon 2027-10-18 | No |
| 11 | **Vrishchika** (Scorpio) | Wed 2027-11-17 | 02:02 AM | — | Karthigai 1 = Wed 2027-11-17 | Vrischikam 1 = Wed 2027-11-17 | No |
| 12 | **Dhanu** (Sagittarius) | Thu 2027-12-16 | **04:42 PM** | — | **Margazhi 1 = Thu 2027-12-16** | **Dhanu 1 = Fri 2027-12-17** | **YES (+1d ML)** |
| 13 | Makara (2028 boundary) | ~Sat 2028-01-15 | *(time unverified)* | — | Thai 1 ≈ Sat 2028-01-15 | Makaram 1 ≈ Sat 2028-01-15 | *(verify exact IST time)* |

> **Why exactly those 4 months split (`Mesha`, `Simha`, `Kanya`, `Dhanu`)**: All four ingresses happen between ~14:14 IST and ~16:42 IST — **after** Kerala's *aparahna* (3⁄5 of daytime, roughly 13:15–13:45 IST) cutoff, yet **before** Tamil Nadu's local **sunset** cutoff (~17:45–18:30 IST). That mathematical signature cross-validates both the Drik Sankranti table and `jathaka.com`'s Kollavarsham 1202–1203 month list independently.

---

## 1. #4 Tamil Calendar 2027 (தமிழ் நாட்காட்டி)

### Metadata & Eras
- **Regions:** Tamil Nadu & Puducherry (also Sri Lanka / diaspora).
- **Reference city:** Chennai, Tamil Nadu (`13.0827° N, 80.2707° E`, IST).
- **Script:** Tamil (`தமிழ்`).
- **Calendar type:** **Solar sidereal** (*Nirayana Sauramana*), Lahiri/Chitrapaksha ayanamsa for Thirukanitha/Drik; fixed traditional mean-motion tables (*Surya Siddhanta* derivatives) for Vakya.
- **60-Year Jovian Cycle (*Samvatsara*) transition in 2027:**
  - `2027-01-01` to `2027-04-13`: **Parabhava** (`பராபவ`, **#40** of 60; began Apr 2026).
  - `2027-04-14` (`Chithirai 1`, Puthandu) to Apr 2028: **Plavanga / Pilavanga** (`பிலவங்க`, **#41** of 60).
  - *Confirmed NOT Prabhava (#1).* Source: `srirangaminfo.com` (**Rank B**), `verified.realestate` (**Rank C**), `omcalendar.in` (**Rank C**). Note one search summary erroneously mixed in "Shobhakrit" (2023–24) and claimed Plavanga was 2021–22 (that was **Plava** `#35`, NOT **Plavanga** `#41`!).
- **Tiruvalluvar Year (`திருவள்ளுவர் ஆண்டு`):** Formula `Gregorian + 31`. **Official TN Government epoch increments on Thai 1 (Pongal), NOT Chithirai 1:**
  - `2027-01-01` to `2027-01-14`: **Tiruvalluvar Year 2057**.
  - `2027-01-15` (Thai 1 / Pongal) to `2028-01-14`: **Tiruvalluvar Year 2058**.
  - *Source:* `tamilcalendartoday.in` (**Rank C**), `wikipedia.org` (**Rank B**), `tamilnadudata.org` (**Rank B**). *(Caveat: Several popular blogs mistakenly link 2058 to Puthandu on Apr 14 instead of Thai 1 on Jan 15.)*
- **Kali Yuga Year:** `5127 → 5128` at Mesha Sankranti (`2027-04-14`; `5128` runs 2027–28, `5129` starts Apr 2028). Source: `srirangaminfo.com` (**Rank B**), `dharmasthan.in` (**Rank C**).

### Month-Boundary Rule: Thirukanitha/Drik vs Vakya vs Malayalam
| Aspect | Tamil **Thirukanitha / Drik** | Tamil **Vakya** (*Srirangam / Pambu*) | Malayalam (Comparison) |
|---|---|---|---|
| Astronomy engine | True planetary ephemeris (Lahiri ayanamsa) | Static scriptural tables / classical approximations (accumulates slight drift vs sky) | Mostly true ephemeris (Drik) |
| Month-start cutoff | **Local sunset (*Asthamana*):** ingress before sunset → same day is Day 1; after sunset → next sunrise is Day 1 | Same sunset rule concept, evaluated on Vakya ingress time | **Daytime fraction (*Aparahna*, 3⁄5 of daytime)** (~1:15–1:45 PM IST); after cutoff → next day is Day 1 |
| Usage | Modern daily calendars, apps, Drik Panchang, Prokerala | Major orthodox temples (e.g. Srirangam, Palani, Tiruchendur, Kanchi) & traditional wall calendars (*Pambu Panchangam*) | Kerala Govt, Mathrubhumi/Manorama calendars |
| 2027 Divergence | Exact Mesha Sankranti `2027-04-14` **03:33 PM IST** (Punya Kala 11:24 AM–06:21 PM; Maha Punya Kala 01:29–05:37 PM; **Rank A**, Drik Panchang Chennai) → Puthandu **Wed 2027-04-14**. | Minor time shift (minutes–hours); **exact Vakya table times for all 12 2027 ingresses could NOT be verified online** *(see Honest Gaps)*. Note: *Karthigai Deepam* and *Aani Thirumanjanam* frequently show 1-day splits between Vakya temple calendars and Drik. | Splits on **4 months** in 2027 (`Medam`, `Chingam`, `Kanni`, `Dhanu`). |

### Official Government Holiday Notifications (2027)
- **Tamil Nadu:** `G.O.(Ms.) No. 613`, Public (Miscellaneous) Department, dated **6 October 2026** (**Rank A** via `hrminfostore.in` & `thehindu.com` **Rank B**). Key TN holidays: New Year `Jan 1 (Fri)`, **Pongal `Jan 15 (Fri)`**, **Thiruvalluvar Day `Jan 16 (Sat)`**, **Uzhavar Thirunal `Jan 17 (Sun)`**, **Thai Poosam `Jan 22 (Fri)`**, Republic Day `Jan 26 (Tue)`, Ramzan `Mar 10 (Wed)`, Good Friday `Mar 26 (Fri)`, Bank Closing `Apr 1 (Thu, banks only)`, Telugu New Year `Apr 7 (Wed)`, **Tamil New Year / Ambedkar Jayanti `Apr 14 (Wed)`**, Mahaveer Jayanti `Apr 19 (Mon)`, May Day `May 1 (Sat)`, Bakrid `May 17 (Mon)`, Muharram `Jun 15 (Tue)`, Independence Day / Milad-un-Nabi `Aug 15 (Sun)`, **Krishna Jayanthi `Aug 25 (Wed)`**, **Vinayakar Chathurthi `Sep 4 (Sat)`**, Gandhi Jayanti `Oct 2 (Sat)`, **Ayudha Pooja `Oct 8 (Fri)`**, **Vijaya Dasami `Oct 9 (Sat)`**, **Deepavali `Oct 28 (Thu)`**, Christmas `Dec 25 (Sat)`.
- **Puducherry:** `G.O. Ms. No. 109`, Home Department, dated **5 November 2026** (Gazette **6 Nov 2026**) (**Rank A**, `py.gov.in`): Pongal `Jan 15 (Fri)`, Thiruvalluvar Day / Mattu Pongal `Jan 16 (Sat)`, Tamil New Year / Ambedkar Birthday `Apr 14 (Wed)`, Deepavali `Oct 28 (Thu)`. *(17 public/gazetted holidays per region with Yanam/Mahe/Karaikal variants.)*

### All 12 Tamil Months — 2027 Cycle (Chennai, Sunset Rule)
*(Sum `Thai..Margazhi` = `29+30+30+31+32+31+31+31+31+30+29+30 = 365 days`. **Note:** Vaikasi = **32 days** in 2027 because Mithuna Sankranti hits `Jun 15 07:00 PM IST`, after sunset near aphelion.)*

| Tamil Order (Year order) | Month Name (Tamil Script) | Rashi | Start Date (Day 1) | End Date | Days | Tamil Year | Source (Rank) |
|---|---|---|---|---|---|---|---|
| 9 *(2026–27)* | Margazhi (`மார்கழி`) | Dhanu | Wed `2026-12-16` | Thu `2027-01-14` | 30 | Parabhava | `drikpanchang.com` (A) |
| 10 | **Thai** (`தை`) | Makara | Fri `2027-01-15` | Fri `2027-02-12` | 29 | Parabhava | `drikpanchang.com` (A), `modernastro.com` (C) |
| 11 | **Maasi** (`மாசி`) | Kumbha | Sat `2027-02-13` | Sun `2027-03-14` | 30 | Parabhava | `drikpanchang.com` (A), `modernastro.com` (C) |
| 12 | **Panguni** (`பங்குனி`) | Meena | Mon `2027-03-15` | Tue `2027-04-13` | 30 | Parabhava | `drikpanchang.com` (A), `modernastro.com` (C) |
| **1** | **Chithirai** (`சித்திரை`) | Mesha | **Wed `2027-04-14`** | Fri `2027-05-14` | 31 | **Plavanga** | `drikpanchang.com` (A), TN GO 613 (A) |
| 2 | **Vaikasi** (`வைகாசி`) | Vrishabha | Sat `2027-05-15` | Tue `2027-06-15` | **32** | Plavanga | `drikpanchang.com` (A), `modernastro.com` (C) |
| 3 | **Aani** (`ஆனி`) | Mithuna | Wed `2027-06-16` | Fri `2027-07-16` | 31 | Plavanga | `drikpanchang.com` (A), `modernastro.com` (C) |
| 4 | **Aadi** (`ஆடி`) | Karka | Sat `2027-07-17` | Mon `2027-08-16` | 31 | Plavanga | `drikpanchang.com` (A), `modernastro.com` (C) |
| 5 | **Aavani** (`ஆவணி`) | Simha | Tue `2027-08-17` | Thu `2027-09-16` | 31 | Plavanga | `drikpanchang.com` (A), `modernastro.com` (C) |
| 6 | **Purattasi** (`புரட்டாசி`) | Kanya | Fri `2027-09-17` | Sun `2027-10-17` | 31 | Plavanga | `drikpanchang.com` (A), `modernastro.com` (C) |
| 7 | **Aippasi** (`ஐப்பசி`) | Tula | Mon `2027-10-18` | Tue `2027-11-16` | 30 | Plavanga | `drikpanchang.com` (A), `modernastro.com` (C) |
| 8 | **Karthigai** (`கார்த்திகை`) | Vrishchika | Wed `2027-11-17` | Wed `2027-12-15` | 29 | Plavanga | `drikpanchang.com` (A), `modernastro.com` (C) |
| 9 | **Margazhi** (`மார்கழி`) | Dhanu | Thu `2027-12-16` | Fri `2028-01-14` | 30 | Plavanga | `drikpanchang.com` (A), `modernastro.com` (C) |
| 10 *(2028)* | Thai (`தை`) | Makara | Sat `2028-01-15` | *(Jan 2028+)* | — | Plavanga | `astratva.com` (C) *(verify exact ingress time)* |

### Major Tamil Festivals & Special Star Days (Dec 2026 – Jan 2028)

| Festival / Observance (Tamil) | Date (2027 unless noted) | Weekday | Source (Rank) & Notes / Conflicts |
|---|---|---|---|
| *Boundary: Vaikuntha Ekadashi (2026)* | `2026-12-20` | Sun | `drikpanchang.com` (A). **NO Vaikuntha Ekadashi in 2027!** |
| *Boundary: Arudra Darshan (2026)* | `2026-12-24` | Thu | `drikpanchang.com` (A). **NO Arudra Darshan in 2027!** |
| Bhogi Pongal (`போகிப் பொங்கல்`) | `2027-01-14` | Thu | `drikpanchang.com` (A) / `redbus.in` (C). Last day of Margazhi. |
| **Thai Pongal / Surya Pongal** (`தைப் பொங்கல்`) | **`2027-01-15`** | Fri | TN GO 613 (A), PY GO 109 (A), `drikpanchang.com` (A). Thai 1; Tiruvalluvar 2058 starts. |
| **Mattu Pongal / Thiruvalluvar Day** (`மாட்டுப் பொங்கல் / திருவள்ளுவர் தினம்`) | **`2027-01-16`** | Sat | TN GO 613 (A), PY GO 109 (A). |
| **Kaanum Pongal / Uzhavar Thirunal** (`காணும் பொங்கல் / உழவர் திருநாள்`) | **`2027-01-17`** | Sun | TN GO 613 (A). |
| **Thaipusam** (`தைப்பூசம்`) | **`2027-01-22`** | Fri | TN GO 613 (A), `drikpanchang.com` (A). |
| **Thai Amavasai** (`தை அமாவாசை`) | **`2027-02-06`** | Sat | `drikpanchang.com` (A), `dharmayana.in` (C). Also Shani Amavasya. |
| **Maha Shivaratri** (`மகா சிவராத்திரி`) | **`2027-03-06`** | Sat | `drikpanchang.com` (A), `astrotamil.co.in` (C). Chaturdashi 12:03 PM Mar 6 – 01:46 PM Mar 7. |
| **Karadayan Nombu** (`காரடையான் நோன்பு`) | **`2027-03-15`** | Mon | `epanchang.com` (B). Meena Sankranti at 07:04 AM IST (`drikpanchang.com` A). |
| **Panguni Uthiram** (`பங்குனி உத்திரம்`) | **`2027-03-22`** | Mon | `drikpanchang.com` (A), `bhaktiras.in` (C). Coincides with Purnima / Holi. |
| **Tamil Puthandu** (`தமிழ்ப் புத்தாண்டு`, Chithirai 1) | **`2027-04-14`** | Wed | TN GO 613 (A), PY GO 109 (A), `drikpanchang.com` (A). Plavanga #41 begins; Mesha Sankranti 03:33 PM IST. |
| **Chitra Pournami** (`சித்ரா பௌர்ணமி`) | **`2027-04-20`** | Tue | `drikpanchang.com` (A). *(One blog summary mistakenly listed Apr 21 for Pournami.)* |
| **Vaikasi Visakam** (`வைகாசி விசாகம்`) | **`2027-05-20`** | Thu | `drikpanchang.com` (A). |
| **Aani Thirumanjanam** (`ஆனி திருமஞ்சனம்`, Aani Uthiram) | **`2027-07-09`** | Fri | `hindu-blog.com` (B), `smukti.com` (C). **CONFLICT:** Some calendars/locations spill into Sat `2027-07-10` — verify Chidambaram temple Vakya announcement. |
| **Aadi Velli** (`ஆடி வெள்ளி`, 4 Fridays) | `2027-07-23`, `07-30`, `08-06`, `08-13` | Fri | `nilatamilcalendar.com` (C). All 4 Fridays inside Aadi (`Jul 17 – Aug 16`). |
| **Aadi Krithigai** (`ஆடி கிருத்திகை`) | **`2027-07-28`** | Wed | `mypanchang.com` (B), `drikpanchang.com` (A). |
| **Aadi Amavasai** (`ஆடி அமாவாசை`) | **`2027-08-02`** | Mon | `drikpanchang.com` (A), `mypanchang.com` (B). Partial solar eclipse visible in India ~3:34–5:53 PM IST! |
| **Aadi Perukku** (`ஆடிப் பெருக்கு`, Aadi 18) | **`2027-08-03`** | Tue | `drikpanchang.com` (A). Math: `Jul 17 + 17 = Aug 3`. |
| **Aadi Pooram / Andal Jayanthi** (`ஆடிப் பூரம்`) | **`2027-08-05`** | Thu | `drikpanchang.com` (A). |
| **Avani Avittam — Rig Veda** (`ரிக் ஆவணி அவிட்டம்`) | `2027-08-16` | Mon | `drikpanchang.com` (A), `swaaminarayanantemple.com` (B). |
| **Avani Avittam — Yajur Veda** (`யஜுர் ஆவணி அவிட்டம்`) | **`2027-08-17`** | Tue | `drikpanchang.com` (A), `hindupanjang.com` (C). Also Aavani 1! |
| **Gayatri Japam** (`காயத்ரி ஜபம்`) | `2027-08-18` | Wed | `mypanchang.com` (B). |
| **Krishna Jayanthi / Gokulashtami** (`கிருஷ்ண ஜெயந்தி`) | **`2027-08-25`** | Wed | TN GO 613 (A). *(Note: Kerala observes Ashtami Rohini on **Tue `2027-08-24`**.)* |
| **Avani Avittam — Sama Veda** (`சாம ஆவணி அவிட்டம்`) | `2027-09-03` | Fri | `drikpanchang.com` (A). |
| **Vinayagar Chaturthi** (`விநாயகர் சதுர்த்தி`) | **`2027-09-04`** | Sat | TN GO 613 (A), `drikpanchang.com` (A). |
| **Purattasi Saturdays** (`புரட்டாசி சனி`, 5 Saturdays) | `09-18`, `09-25`, `10-02`, `10-09`, `10-16` | Sat | `nilatamilcalendar.com` (C). Verified all 5 Saturdays fall inside Purattasi (`Sep 17 – Oct 17`)! |
| **Mahalaya Amavasai** (`மஹாளய அமாவாசை`) | `2027-09-30` | Thu | `drikpanchang.com` (A). **CONFLICT:** `calendartamil.co.in` (C) lists Wed `2027-09-29` (tithi begins Sep 29 evening). |
| **Ayudha Pooja / Saraswati Pooja** (`ஆயுத பூஜை / சரஸ்வதி பூஜை`) | **`2027-10-08`** | Fri | TN GO 613 (A). **CONFLICT:** Karnataka & Kerala observe Sat `2027-10-09` per sunrise tithi rules (`divinehindu.in` C). |
| **Vijayadashami** (`விஜயதசமி`) | **`2027-10-09`** | Sat | TN GO 613 (A). |
| **Deepavali (Naraka Chaturdashi)** (`தீபாவளி`) | **`2027-10-28`** | Thu | TN GO 613 (A), PY GO 109 (A). **CONFLICT:** North/West India Lakshmi Puja = Fri `2027-10-29`. |
| **Skanda Sashti Viratham Start** (`கந்த சஷ்டி`) | `2027-10-30` | Sat | `indiago.app` (C), `bloomsynth.com` (C). |
| **Skanda Sashti / Soorasamharam** (`சூரசம்ஹாரம்`) | **`2027-11-04`** | Thu | `drikpanchang.com` (A), `mypanchang.com` (B). Shashthi tithi: Nov 3 07:31 PM – Nov 4 09:37 PM IST (Tiruchendur rule pairs Panchami+Shashthi). |
| **Thirukalyanam** (`திருக்கல்யாணம்`) | `2027-11-05` | Fri | `indiago.app` (C). |
| **Karthigai Deepam** (`கார்த்திகை தீபம்`, Tiruvannamalai) | **`2027-12-11`** | Sat | `drikpanchang.com` (A), `astroyogi.com` (B). Krittika: Dec 11 05:37 PM – Dec 12 04:41 PM IST (prevails at dusk Dec 11). **CONFLICT:** Some secondary/Vakya calendars list Sun `2027-12-12` (`arunachalamtemple.org` C). |
| *Boundary: Vaikuntha Ekadashi (2028)* | `2028-01-08` | Sat | `drikpanchang.com` (A). Next occurrence after Dec 20, 2026! |
| *Boundary: Arudra Darshan (2028)* | `2028-01-11` | Tue | `drikpanchang.com` (A). Next occurrence after Dec 24, 2026! |

### Recurring 2027 Observance Tables (Pradosham, Amavasai, Pournami, Krithigai)
- **Amavasai (New Moon — `drikpanchang.com`, Rank A):** Jan 7 (Thu), Feb 6 (Sat — *Thai*), Mar 8 (Mon), Apr 6 (Tue), May 6 (Thu), Jun 4 (Fri), Jul 4 (Sun; tithi starts Jul 3), Aug 2 (Mon — *Aadi*), Aug 31 (Tue), Sep 30 (Thu — *Mahalaya*, tithi starts Sep 29), Oct 29 (Fri), Nov 28 (Sun; tithi starts Nov 27), Dec 27 (Mon). *(13 Amavasyas in 2027.)*
- **Pournami (Full Moon — `drikpanchang.com`, Rank A, New Delhi IST):** Jan 22 (Fri), Feb 20 (Sat), Mar 22 (Mon), Apr 20 (Tue — *Chitra*), May 20 (Thu — *Vaikasi Visakam*), Jun 18 (Fri), Jul 18 (Sun), Aug 17 (Tue; vrat Aug 16), Sep 15 (Wed), Oct 15 (Fri; tithi Oct 14 06:49 PM – Oct 15 07:16 PM), Nov 13/14 (Sat vrat / Sun snan; tithi Nov 13 09:55 AM – Nov 14 08:55 AM), Dec 13 (Mon; tithi Dec 12 11:54 PM – Dec 13 09:38 PM).
- **Pradosham (Trayodashi — `panjangam.in` / `sgkbksamajam.com`, Rank C; double-check exact evening dusk window per city):** Jan 5 (Tue), Jan 20 (Wed), Feb 3 (Wed), Feb 18 (Thu), Mar 5 (Fri), Mar 20 (Sat — *Sani*), Apr 4 (Sun), Apr 18 (Sun), May 4 (Tue), May 17 (Mon — *Soma*), Jun 2 (Wed), Jun 16 (Wed), Jul 1 (Thu), Jul 15 (Thu), Jul 31 (Sat — *Sani*), Aug 14 (Sat — *Sani*), Aug 29 (Sun), Sep 13 (Mon — *Soma*), Sep 27 (Mon — *Soma*), Oct 12 (Tue), Oct 27 (Wed), Nov 11 (Thu), Nov 26 (Fri), Dec 11 (Sat — *Sani*), Dec 25 (Sat — *Sani*). *(Weekday labels verified.)*
- **Krithigai / Masik Karthigai (`livechennai.com`, Rank B/C):** Jan 18 (Mon), Feb 14 (Sun), Mar 13 (Sat), Apr 9 (Fri), May 7 (Fri), Jun 3 (Thu), Jul 1 (Thu), Jul 28 (Wed — *Aadi Krithigai*), Aug 24 (Tue), Sep 21 (Tue), Oct 18 (Mon), Nov 14 (Sun), Dec 11 (Sat — *Karthigai Deepam*).
- **Monthly Sashti (Shukla):** Not separately tabulated for all 12 months in this batch — **honest gap**; only main Aippasi Skanda Sashti (`Nov 4`) and Jun 9 (`drikpanchang.com`) were retrieved.

---

## 2. #16 Tulu Calendar 2027 (ತುಳು ಪಂಚಾಂಗ / ತುಳು ತಿಂಗೊಲು)

### Metadata, Scripts & Rule Notes
- **Regions:** Tulu Nadu — Dakshina Kannada & Udupi districts (Karnataka) plus Kasaragod district (north Kerala, south of Chandragiri/Payaswini border).
- **Reference cities:** Mangaluru (`12.9141° N, 74.8560° E`, IST) & Udupi (`13.3409° N, 74.7421° E`, IST).
- **Scripts:** Historically **Tigalari** (`ತುಳು / ತಿಗಳಾರಿ`, Southern Brahmic script related to Malayalam & Grantha; **no standard everyday print adoption today**); predominantly **Kannada** script (`ಕನ್ನಡ`) and Latin transliteration today.
- **Calendar type:** **Tulu Sauramana** (sidereal solar calendar), synchronized with the 12 *Rashis*. Each month begins on *Thingade / Singade* (day after *Sankramana*). **Era:** No single distinct Tulu year-number is universally enforced; Karnataka Panchangas track *Shalivahana Shaka* (`1948 → 1949`), *Samvatsara* (`Parabhava → Plavanga`), and Kerala Kasaragod follows *Kollavarsham* (`1202 → 1203`).
- **CRITICAL Month-Boundary Rule Conflict / Honest Gap:**  
  No single statutory Tulu-only almanac publishes an official 2027 table. Coastal almanacs (Udupi/Mangaluru Mathas, `Drik Siddhanta` + *Dharmasindhu* guidelines) evaluate *Sankramana* against local sunrise/sunset (`Mangaluru` sunset is ~21 minutes later than `Chennai`, though IST is shared). Where sources align Tulu with **Kerala/Malayalam aparahna rules** vs **Tamil/Kannada Souramana sunset rules**, **4 months in 2027 (`Paggu/Bisu`, `Sona`, `Nirnaala`, `Peraarde`) shift by 1 day!** Both dates are explicitly listed below.

### All 12 Tulu Months — 2027 Cycle
*(Kannada/Tulu script names verified via `wikipedia.org` **Rank B** & `shivallibrahmins.com` **Rank B**.)*

| Order | Tulu Month Name (Variants) | Kannada Script | Rashi | Derived 2027 Start Date (Sunset vs Aparahna) | Seasonal / Cultural Note |
|---|---|---|---|---|---|
| 9 *(2026–27)* | Peraarde (`Perārde`) | ಪೆರಾರ್ದೆ | Dhanu | Wed `2026-12-16` | Peak *Daiva Narthana / Kola* season |
| 10 | **Ponny / Puyinthel** | ಪುಯಿಂತೆಲ್ / ಪೊನ್ನಿ | Makara | Fri `2027-01-15` | Ends with **Keddasa** (last 3 days) |
| 11 | **Maayi** | ಮಾಯಿ | Kumbha | Sat `2027-02-13` | *Maayi Kandelu*, late winter folk rituals |
| 12 | **Suggi** | ಸುಗ್ಗಿ | Meena | Mon `2027-03-15` | Harvest season, *Suggi Kunitha* |
| **1** | **Paggu** | ಪಗ್ಗು | Mesha | **Wed `2027-04-14` (sunset) / Thu `2027-04-15` (aparahna)** | **Tulu New Year — Bisu Parba** |
| 2 | **Besha / Beshya / Bēsa** | ಬೇಶ / ಬೇಸ | Vrishabha | Sat `2027-05-15` | **Pattanaje** (10th day) closes festive season |
| 3 | **Kartel / Kaarthelu** | ಕಾರ್ತೆಲ್ | Mithuna | Wed `2027-06-16` | SW monsoon onset |
| 4 | **Aati** | ಆಟಿ | Karka | Sat `2027-07-17` | Heavy monsoon; *Aati Kanjee*, **Aati Amavasye** |
| 5 | **Sona** | ಸೋಣ | Simha | Tue `2027-08-17` (sunset) / Wed `2027-08-18` (aparahna) | *Sona Jogi*, *Nagaradhane* prep |
| 6 | **Nirnaala / Nirnālo** | ನಿರ್ನಾಲ / ನಿರ್ನಾಲೊ | Kanya | Fri `2027-09-17` (sunset) / Sat `2027-09-18` (aparahna) | Post-monsoon; harvest rituals |
| 7 | **Bontel / Bonthiyolu** | ಬೊಂತೆಲ್ / ಬೊಂತಿಂಗೊಲು | Tula | Mon `2027-10-18` | Deepavali / **Baliyendra Puja** |
| 8 | **Jaarde / Jārde** | ಜಾರ್ದೆ | Vrishchika | Wed `2027-11-17` | Start of *Kola / Nema* & *Kambala* season |
| 9 | **Peraarde** | ಪೆರಾರ್ದೆ | Dhanu | Thu `2027-12-16` (sunset) / Fri `2027-12-17` (aparahna) | Winter *Daiva* worship peak |

### Distinctive Tulu Festivals & Observances (2027)

| Festival / Event | Date (2027) | Weekday | Source (Rank) & Conflict / Rule Notes |
|---|---|---|---|
| **Yellu Amavasye** (*Ellu Amavasye*) | `2027-01-07` | Thu | `drikpanchang.com` (A — Pausha Amavasya), `samvat.in` (C). Sesame/jaggery thanksgiving to Mother Earth. |
| **Keddasa** (*Bhumi Habba* — 3 days: *Kodi*, *Nadu*, *Kade*) | **`2027-02-10` to `2027-02-12`** *(rule-derived)* | Wed–Fri | Rule: **Last 3 days of Ponny (Makara)** — 27th, 28th, 29th of 29-day Ponny leading into Kumbha Sankramana (`Feb 13 10:13 AM IST`)! (`mangaloreheritage.com` B, `wikipedia.org` B, `tulunadamahathme.in` B confirming 2026 was Feb 10–12). **CONFLICT:** `vedicgods.com` (C) states "begins around Feb 13, 2027" — disagrees with the 3-days-before-Kumbha-Sankramana rule. Verify on Udupi/Mangaluru printed Panchanga! |
| **Bisu Parba** (*Bisu Kani* / Souramana Ugadi) | **`2027-04-14` OR `2027-04-15`** | Wed / Thu | **CONFLICT (A-02 parallel):** `mangaloreheritage.com` (B) & Tamil rule → **Wed `2027-04-14`**; Kerala/Kasaragod Vishu & `mypanchang.com` (B) → **Thu `2027-04-15`**. Check Mangaluru/Udupi local temple (Kadri / Udupi Krishna Matha) announcements closer to Apr 2027! |
| **Pattanaje** (*10th day of Besha*) | **`2027-05-24`** *(rule-derived)* | Mon | `mangaloreheritage.com` (B), `wikipedia.org` (B). Math: `Besha 1 (May 15) + 9 = May 24`! *(Note: Secondary blogs say "May 24 or 25" — May 25 applies only if Vrishabha Sankranti shifts to May 16.)* Marks hard deadline closing *Kola/Nema*, *Kambala*, and touring *Yakshagana*. |
| **Aati Amavasye** (*Aatida Amaase*) | **`2027-08-02`** | Mon | `drikpanchang.com` (A — Karkataka Amavasya), `purohitconnect.in` (C), `samvat.in` (C). *Paaleda Kashaya* (*Alstonia scholaris* bark decoction). **TRAP/CONFLICT:** One search summary erroneously listed `2027-07-04` (Ashadha Amavasya, which actually falls inside *Kartel* month, NOT *Aati*!). |
| **Nagara Panchami** (*Nag Panchami*) | `2027-08-06` | Fri | `drikpanchang.com` (A — Shravana Shukla 5), `todaypanchang.in` (C). Coastal serpent-stone worship (*Nagaradhane*). |
| **Sona Sankramana** (*Sona 1*) | `2027-08-17` or `2027-08-18` | Tue / Wed | Exact *Simha Sankranti* `Aug 17 02:16 PM IST` (`drikpanchang.com` A). Ends austere *Aati* month. |
| **Udupi Krishna Ashtami / Mosaru Kudike (*Vittla Pindi*)** | Ashtami: `2027-08-24` (Tue) / **`2027-08-25` (Wed)**; Mosaru Kudike: **`2027-08-25` or `2027-08-26`** | Tue–Thu | `karnatakacalendar.in` (B), `udupitourism.com` (B). **CONFLICT:** Udupi Matha sets Ashtami by *Sauramana* **Simha month** + Rohini/Ashtami (independent of lunar Chandramana; **verify Udupi Puttige/Paryaya Matha 2027 calendar** — Kasaragod/Kerala observes `Aug 24`!). |
| **Chouthi** (*Ganesh Chaturthi*) | `2027-09-04` | Sat | `drikpanchang.com` (A). |
| **Pili Yesa / Mangaluru Dasara (Navaratri)** | Oct 1–9, 2027 *(Dashami `2027-10-09` Sat)* | — | Exact Navaratri start `2027-10-01` (verify Kudroli Gokarnanatheshwara temple schedule — **gap**). |
| **Tulu Deepavali & Baliyendra Puja** | Deepavali: `2027-10-29` (Fri); **Baliyendra / Bali Padyami: `2027-10-30` (Sat)** | Fri–Sat | `sanatanpedia.in` (C), `rotaryindia.org` (C). Note coastal Naraka Chaturdashi = `2027-10-28` (Thu). |
| **Kola / Nema & Kambala Season** | **Active window:** ~Nov (`Jaarde`) to **May 24 (`Pattanaje`)**; closed during monsoon (`Kartel`–`Nirnaala`) | Seasonal | `mangaloreheritage.com` (B), `wikipedia.org` (B). Specific Kambala race dates are announced by local committees seasonally — **no fixed 2027 list exists**. |

**Regional split note:** **Kasaragod** (northern Kerala) follows **Kerala G.O.(P) No. 22/2026/GAD** (`Vishu Apr 15`, `Chingam 1 Aug 18`, `Ashtami Rohini Aug 24`, `Deepavali Oct 28`), whereas **Dakshina Kannada & Udupi** follow Karnataka State holidays + local temple mathas (`Ashtami` & `Bisu` may diverge by 1 day!). **Kodagu** borders Tulu Nadu (Sullia/Puttur) and shares *Kaveri/Tula* and *Bisu* heritage.

---

## 3. #25 Kodava Calendar 2027 (ಕೊಡವ ಪಂಚಾಂಗ / Kodavad Thingaped)

### Metadata, Scripts & Official Anchors
- **Region:** Kodagu (Coorg) district, Karnataka.
- **Reference city:** Madikeri (`12.4244° N, 75.7382° E`, IST).
- **Script:** **Kodava Takk** — spoken Dravidian language with **no widely adopted standard Unicode script**; written in **Kannada script** (`ಕನ್ನಡ`) and English/Latin today *(historical Coorg Cox script exists in proposal/community use, not standardized in Unicode — honest note)*.
- **Calendar type:** **Solar sidereal** agrarian calendar aligned to the 12 *Rashis* and paddy cycle.
- **Official Government Verification:** **Karnataka Notification No. DPAR 12 HHL 2026**, issued **21 November 2026** (**Rank A** via `karnatakacalendar.in`, `sgcservicesblog.com`, `valuefirstconsultancy.com` **Rank B**). It officially designates **all three major Kodava festivals** as **Kodagu District Local Holidays** for 2027!

### All 12 Kodava Month Names
*(Spelling variants vary across Kodava heritage sources: `codavanationalcouncil.in` **Rank B**, `coorgnews.in` **Rank B**, `kodagufirst.in` **Rank B**, `grokipedia.com` **Rank C**.)*

| Order | Kodava Month Name (`codavanationalcouncil.in`) | Known Spelling Variants | Rashi | Approx. Start (2027)* | Key Festival / Seasonal Role |
|---|---|---|---|---|---|
| 1 | **Edmyar** | *Edamyaar, Edmyaar* | Mesha | `2027-04-14` (or `04-15`) | **Edmyar 1 / Bisu Changrandi** (Kodava New Year; ritual ploughing) |
| 2 | **Kadyar** | *Kadyaar* | Vrishabha | `2027-05-15` | Pre-monsoon paddy prep |
| 3 | **Adare** | *Aadiyare* | Mithuna | `2027-06-16` | Monsoon onset |
| 4 | **Kakkada** | — | Karka | **`2027-07-17`** | Peak monsoon; **Kakkada Padinett** (18th = `Aug 3`) |
| 5 | **Chinniyar** | *Chingyar, Chingyaar, Chinyaar* | Simha | `2027-08-17` (note: `Chingyar 18 = Sep 3`!) | **Kailpodh** (`Sep 3`) |
| 6 | **Kanyar** | *Kanyyar* | Kanya | `2027-09-17` (or `09-18`) | Post-monsoon |
| 7 | **Tholyar** | — | Tula | **`2027-10-18`** | **Kaveri / Tula Sankramana** (`Oct 18`) |
| 8 | **Birchiyar** | *Birchyar* | Vrishchika | `2027-11-17` | **Puthari / Huttari** harvest festival window |
| 9 | **Dhalmyar** | *Dalmiyar, Danniyar* | Dhanu | `2027-12-16` (or `12-17`) | Post-harvest / winter |
| 10 | **Malyar** | *Makkyar* | Makara | `2027-01-15` | Dry season |
| 11 | **Kumbiyar** | — | Kumbha | `2027-02-13` | Village temple *Namme* / fairs begin |
| 12 | **Meenyar** | *Meena* | Meena | `2027-03-15` | Year-end before *Edmyar 1* |

*\*Month-start cutoff note:* Traditional Kodava community announcements commonly cite fixed mid-month anchors (`Edmyar 1 = Apr 14`, `Kakkada 1 = Jul 17`, `Chingyar 18 = Sep 3`). Notice `Aug 17 + 17 days = Sep 3` (`Chingyar 18` matches sunset/Chennai rule `Aug 17`, whereas Malayalam `Chingam 1 = Aug 18` would yield `Sep 4`!).

### Major Kodava Festivals in 2027

| Festival (Kodava / Kannada) | 2027 Date | Weekday | Holiday Status (KA DPAR 12 HHL 2026) | Source (Rank) & Rule / Caveat |
|---|---|---|---|---|
| **Edmyar 1 / Bisu Changrandi** (Kodava New Year) | **`2027-04-14`** *(note `04-15` if aparahna)* | Wed | — *(Ambedkar Jayanti state holiday)* | `coorgnews.in` (B), `thehansindia.com` (B). Sun enters Mesha `Apr 14 03:33 PM IST`. |
| **Kakkada Padinett** (`18th of Kakkada`) | **`2027-08-03`** | Tue | Not a govt holiday | `wikipedia.org` (B), `kodagufirst.in` (B). Math: `Jul 17 + 17 = Aug 3`. *(One summary wrote "Aug 1–2" — incorrect if Kakkada 1 = Jul 17!)* *Maddh payasa* (*Justicia wynaadensis*). |
| **Kailpodh / Kail Muhurtha** (`Festival of Arms`) | **`2027-09-03`** | Fri | **Local Holiday — Kodagu District** *(coincides with Swarna Gowri Vrata RH)* | KA DPAR 12 HHL 2026 (A/B), `kodavas.org` (B), `indiago.app` (C). Fixed Gregorian date **`Sep 3`** AND `18th of Chingyar` (`Aug 17 + 17 = Sep 3`). |
| **Kaveri Sankramana / Tula Sankramana** (`Theerthodbhava` at Talakaveri) | **`2027-10-18`** | Mon | **Local Holiday — Kodagu District + State RH** | KA DPAR 12 HHL 2026 (A/B), `drikpanchang.com` (A — transit **`Oct 18 02:12 AM IST`**; `hindu-blog.com` B lists ~02:06–02:09 AM). Exact *Theerthodbhava* minute is traditionally finalized by Talakaveri priests/almanac. |
| **Puthari / Huttari** (Harvest Festival) | **`2027-12-13`** *(official KA holiday)* — **CHECK night of `2027-12-12` vs `2027-12-13`!** | Mon | **Local Holiday — Kodagu District + State RH** | KA DPAR 12 HHL 2026 (A/B), `drikpanchang.com` (A): **Margashirsha Purnima** `Dec 12 11:54 PM – Dec 13 09:38 PM IST`; **Rohini Nakshatra** `Dec 12 04:41 PM – Dec 13 03:14 PM IST`! *(Note: **2026 Puthari** was finalized by Padi Sri Igguthappa Temple as `2026-11-25` under Rohini! For 2027, **official evening ritual timings** — *Nere Kattuva* & *Kadiru Tegeyuva* — are **NOT finalized** until Padi Sri Igguthappa Temple committee convenes in late autumn 2027! Also note **conflict/caveat**: Rohini ends **03:14 PM on Dec 13**, BEFORE evening harvest ritual hours on Dec 13, whereas on Dec 12 evening Rohini IS active but Purnima hasn't started until 11:54 PM! Watch the temple announcement!)* |
| **Karthika / Local temple fairs (*Namme*)** | Seasonal (`Nov–Apr`) | — | None | **Honest gap:** Village-specific *Kola / Bolakat / Temple Namme* dates are decentralized and not published a year in advance. |

---

## 4. Verification of #2 Gujarati Calendar 2027 (ગુજરાતી પંચાંગ)

### Official Notification Verified
- **Notification:** Government of Gujarat, General Administration Department (GAD), **No. GS/34/2026/GAD/PBH/e-file/1/2026/4611/Protocol**, dated **4 November 2026** (**Rank A** via `getsleet.cloud`, `praansconsultech.com`, `comply4hr.com`, `sankhlaco.com`, `sdcet.org.in`, `gujaratgoverment.com` **Rank B**).
  - **Part-I (Public Holidays, State Offices):** **18** days.
  - **Part-II (Optional / Restricted Holidays):** **38** days (state employees may pick 2).
  - **Part-III (Bank Holidays, NI Act / RBI Ahmedabad):** **17** days.
  - **Note (1) Exclusions:** Festivals falling on **Sundays** or **2nd/4th Saturdays** are **omitted** from separate Part-I holiday status (`May 8` Parshuram Jayanti = 2nd Sat, `Aug 15` Independence Day / Parsi New Year / Eid-e-Milad = Sun, `Oct 9` Dussehra = 2nd Sat, `Oct 31` Bhai Bij / Sardar Patel Jayanti = Sun, `Nov 14` Guru Nanak Jayanti = Sun, `Dec 25` Christmas = 4th Sat). *(Verified mathematically! Note `Sep 4` Samvatsari is **1st Saturday**, so it IS included in Part-I.)*

### Partial Part-I Holiday Verification Table (Items Retrieved)
| Date (2027) | Weekday | Festival / Day | GAD Part | Source |
|---|---|---|---|---|
| `2027-01-14` | Thu | **Makar Sankranti (Uttarayan)** | Part-I & Part-III | GS/34/2026/GAD |
| `2027-01-15` | Fri | Vassi Uttarayan | **Part-II (Optional)** | GS/34/2026/GAD (`gujaratgr.in`) |
| `2027-01-26` | Tue | Republic Day | Part-I | GS/34/2026/GAD |
| `2027-03-06` | Sat | Maha Shivratri | Part-I | GS/34/2026/GAD |
| `2027-03-10` | Wed | Ramzan-Eid | Part-I | GS/34/2026/GAD |
| `2027-03-23` | Tue | Holi 2nd Day (Dhuleti) | Part-I | GS/34/2026/GAD |
| `2027-03-26` | Fri | Good Friday | Part-I | GS/34/2026/GAD |
| `2027-04-07` | Wed | Cheti Chand | Part-I | GS/34/2026/GAD |
| `2027-04-14` | Wed | Dr. B.R. Ambedkar Jayanti | Part-I | GS/34/2026/GAD |
| `2027-04-15` | Thu | Shree Ram Navmi | Part-I | GS/34/2026/GAD |
| `2027-04-19` | Mon | Mahavir Janma Kalyanak | Part-I | GS/34/2026/GAD |
| `2027-05-17` | Mon | Bakri-Eid | Part-I | GS/34/2026/GAD |
| `2027-06-16` | Wed | Muharram (Ashoora) *(note TN = Jun 15!)* | Part-I | GS/34/2026/GAD |
| `2027-08-17` | Tue | Raksha Bandhan | Part-I | GS/34/2026/GAD |
| `2027-08-25` | Wed | Janmashtami (*Shravan Vad 8*) | Part-I | GS/34/2026/GAD |
| `2027-09-04` | Sat *(1st)* | Samvatsari (Chaturthi Paksha) | Part-I | GS/34/2026/GAD |
| `2027-10-02` | Sat *(1st)* | Gandhi Jayanti | Part-I | GS/34/2026/GAD |
| `2027-10-27` | Wed | Dhanteras | Part-II (Optional) | GS/34/2026/GAD |
| `2027-10-28` | Thu | Kali Chaudash | Part-II (Optional) | GS/34/2026/GAD |
| **`2027-10-29`** | Fri | **Diwali (*Asho Amas*)** | **Part-I & Part-III** | GS/34/2026/GAD |
| **`2027-10-30`** | Sat *(5th)* | **Vikram Samvat 2084 New Year (*Bestu Varas*)** | **Part-I & Part-III** | GS/34/2026/GAD |

> *(17 of 18 Part-I dates listed above; **honest gap:** 18th Part-I entry — likely `Pancham / Bank` or `Chaitri Navaratri` / `Rath Yatra` — could not be confirmed from the snippet without full PDF OCR. Download the official GAD e-file PDF to verify the 18th entry and all 38 Part-II rows!)*

### Conflict Audit Results (2027)
- **A-05 — Uttarayan (`14` vs `15 Jan 2027`):** **EXPLAINED & CONFIRMED.** **Gujarat GAD** declares **Thu `2027-01-14`** as Public & Bank Holiday (kite-flying tradition, fixed Jan 14) and **Fri `2027-01-15`** as **Optional Holiday (*Vassi Uttarayan*)**. Astronomically (*Drik*), Makara Sankranti transit is `Thu Jan 14 09:14 PM IST`, so **astronomical Punya Kaal / Pongal** falls on **Fri `2027-01-15`**.
- **A-06 — Dussehra (`9` vs `10 Oct 2027`):** **CONFIRMED `2027-10-09` (Sat).** Gujarat GAD Note (1) explicitly lists Dussehra as **Saturday `2027-10-09`** (omitted only because it is a 2nd Saturday!), matching TN GO 613 (`Oct 9`). *(Keep flagging any North/aggregator source showing Oct 10.)*
- **Dev Diwali (`13` vs `14 Nov 2027`):** **CONFIRMED SPLIT (evening vs morning tithi).** Kartika Purnima tithi runs **`Sat 2027-11-13 09:55 AM` → `Sun 2027-11-14 08:55 AM IST`** (`drikpanchang.com` A). Therefore: **Dev Diwali / Purnima Vrat (Pradosh/evening lamps) = Sat `2027-11-13`** (`mypanchang.com` B, `samvat.in` C), while **Kartika Purnima Udaya-tithi snan / Guru Nanak Jayanti = Sun `2027-11-14`** (Gujarat GAD Note 1!).
- **Adhika Masa Check (Vikram Samvat `2083 → 2084`):** **NO Adhika Masa in 2027!** (`2026` had Adhika Jyeshtha; 2027 has 12 standard lunar months.) Vikram Samvat **2083** runs through `Fri 2027-10-29` (*Asho Amas*); **2084** begins `Sat 2027-10-30` (*Kartak Sud 1*).
- **Regional Amanta vs Purnimanta Trap — Nag Panchami & Randhan Chhath / Shitla Satam:**
  - Standard Gujarati (*Shravan Vad*): **Nag Pancham = Sun `2027-08-22`**, **Randhan Chhath = Mon `2027-08-23`**, **Shitla Satam = Tue `2027-08-24`** *(followed by Janmashtami Wed `Aug 25`)*.
  - **South Gujarat / Shravan Sud exception** (`calendarmitra.com` C, `hindu-blog.com` B): `Aug 6` (Nag Panchami Shukla 5), `Aug 7` (Randhan Chhath Sud 6), `Aug 8` (Shitla Satam Sud 7).

### Additional Major Festivals, Vratas & 2027 Eclipses Check
- **Akshaya Tritiya (*Akha Teej*):** Sun `2027-05-09` (`shubhpanchang.in` C).
- **Vat Savitri / Vat Purnima:** Sat `2027-06-19` (`shubhpanchang.in` C; note `drikpanchang.com` lists Jyeshtha Purnima as **Fri `2027-06-18`** — **1-day conflict to watch**, likely tithi spillover!).
- **Guru Purnima (*Vyasa Purnima*):** Sun `2027-07-18` (`drikpanchang.com` A).
- **Sharad Purnima (*Kojagiri*):** **Thu `2027-10-14`** (evening Kaumudi; tithi Oct 14 06:49 PM – Oct 15 07:16 PM IST, `drikpanchang.com` A — Vrat on Oct 15).
- **Vaikuntha Chaturdashi:** Fri `2027-11-12` (`dharmayana.in` C).
- **Shani Amavasya:** **Sat `2027-02-06`** (*Pausha/Thai Amavasya*, confirmed!). *(Note: One blog `amavasya.net` also claims `Jul 3` Sat — `drikpanchang.com` A confirms Ashadha Amavasya tithi starts Jul 3 and Udaya-tithi is **Sun `2027-07-04`**!)*
- **Complete 2027 Ekadashi List (`drikpanchang.com` A — Smarta; Vaishnava +1d noted where flagged):**
  `Jan 3` (Sun, Saphala), `Jan 18` (Mon, Pausha Putrada), `Feb 2` (Tue, Shattila), `Feb 17` (Wed, Jaya), `Mar 4` (Thu, Vijaya), `Mar 18` (Thu, Amalaki), `Apr 2` (Fri, Papamochani), `Apr 17` (Sat, Kamada), `May 2` (Sun, Varuthini), `May 16` (Sun, Mohini), `Jun 14` (Mon, Nirjala), `Jun 30` (Wed, Yogini), `Jul 14` (Wed, Devshayani), `Jul 29` (Thu, Kamika; Vaishnava `Jul 30`), `Aug 12` (Thu, Shravana Putrada), `Aug 28` (Sat, Aja), `Sep 11` (Sat, Parivartini/Parsva), `Sep 26` (Sun, Indira), `Oct 11` (Mon, Papankusha), `Oct 25` (Mon, Rama; Vaishnava `Oct 26`), `Nov 10` (Wed, Prabodhini/Devutthana), `Dec 9` (Thu, Mokshada), `Dec 23` (Thu, Saphala #2). *(Verify **May 31 / Nov 24** — missing 2 Ekadashis! **Honest gap:** Apara Ekadashi [~late May/early Jun] and Utpanna Ekadashi [~Nov 24] were not returned by search and should be pulled directly from Drik Panchang!)*
- **Complete 2027 Sankashti Chaturthi List (12/12 — `drikpanchang.com` A / `vedictemple.in` B, moonrise Delhi IST):**
  `Jan 25` (Mon, Lambodara/Sakat), `Feb 24` (Wed, Dwijapriya), `Mar 25` (Thu, Bhalachandra), `Apr 24` (Sat, Vikata), `May 23` (Sun, Ekadanta), `Jun 22` (Tue, **Angarki** Krishnapingala), `Jul 22` (Thu, Gajanana), `Aug 20` (Fri, Heramba), `Sep 19` (Sun, Vighnaraja), `Oct 18` (Mon, Vakratunda), `Nov 17` (Wed, Ganadhipa), `Dec 16` (Thu, Akhuratha). *(Exact moonrise shifts slightly for Ahmedabad.)*
- **All 5 Solar & Lunar Eclipses in 2027 (`timeanddate.com` A, `drikpanchang.com` A, `nakshtratak.com` C):**
  1. `Sat 2027-02-06` — **Annular Solar Eclipse:** **NOT visible in India** (S. America / S. Atlantic / W. Africa). No Sutak.
  2. `Sun 2027-02-21` — **Penumbral Lunar Eclipse:** Faint penumbral in India (not naked-eye). **No religious Sutak.**
  3. `Sun 2027-07-18` — **Penumbral Lunar Eclipse:** Faint penumbral in India (not naked-eye). **No religious Sutak.**
  4. **`Mon 2027-08-02` — Total Solar Eclipse (PARTIAL in India!):** **VISIBLE across most of India ~03:34 PM – 05:53 PM IST** (exact city timings vary; **Sutak DOES apply**, 12 hours prior!). *Major 2027 astronomical & ritual event — note it coincides with Aadi Amavasye / Karkidaka Vavu / Shravana Amavasya!*
  5. `Tue 2027-08-17` — **Penumbral Lunar Eclipse:** **NOT visible in India.** No Sutak.

---

## 5. Verification of #7 Malayalam Calendar 2027 (മലയാളം കലണ്ടർ / Kollavarsham 1202–1203)

### Official Kerala Notification Verified
- **Notification:** Government of Kerala, General Administration (Co-ordination) Department, **G.O.(P) No. 22/2026/GAD**, dated **1 October 2026** (Kerala Gazette Extraordinary **18 October 2026**) (**Rank A** via `praansconsultech.com`, `hrminfostore.in`, `comply4hr.com`, `hrtailor.com`, `kppha.in`, `key4comply.com` **Rank B**).
- **Complete 21-Holiday Table (working-day/gazetted public holidays; all Sundays & 2nd Saturdays auto-closed):**

| # | Holiday | Date (2027) | Weekday | Notes |
|---|---|---|---|---|
| 1 | **Mannam Jayanthi** | `2027-01-02` | Sat *(1st)* | Confirmed |
| 2 | Republic Day | `2027-01-26` | Tue | Confirmed |
| 3 | Maha Sivarathri | `2027-03-06` | Sat *(1st)* | Confirmed |
| 4 | Id-ul-Fitr (Ramzan)* | `2027-03-10` | Wed | Moon-dependent |
| 5 | Maundy Thursday | `2027-03-25` | Thu | Confirmed |
| 6 | Good Friday | `2027-03-26` | Fri | Confirmed |
| 7 | Dr. B.R. Ambedkar Jayanthi | `2027-04-14` | Wed | Confirmed |
| 8 | **Vishu** (*Medam 1, 1202*) | **`2027-04-15`** | Thu | **A-02 CONFIRMED!** |
| 9 | May Day | `2027-05-01` | Sat *(1st)* | Confirmed |
| 10 | Id-ul-Ad'ha (Bakrid)* | `2027-05-17` | Mon | Moon-dependent |
| 11 | Muharram* | `2027-06-15` | Tue | Matches TN; Gujarat = Jun 16 |
| 12 | **Karkadaka Vavu** | **`2027-08-02`** | Mon | Same day as partial solar eclipse! |
| 13 | **Sreekrishna Jayanthi** (*Ashtami Rohini*) | **`2027-08-24`** | Tue | **CONFLICT vs TN/KA/GJ (`Aug 25`)!** |
| 14 | **Ayyan Kali Jayanthi** | `2027-08-28` | Sat *(4th)* | Included in Kerala G.O. |
| 15 | **Third Onam** (*Avittam*) | `2027-09-13` | Mon | *(First Onam `Sep 11` = 2nd Sat, Thiruvonam `Sep 12` = Sun → 5-day break `Sep 11–15`!)* |
| 16 | **Fourth Onam** (*Chathayam*) | `2027-09-14` | Tue | Confirmed |
| 17 | **Sree Narayana Guru Jayanthi** | `2027-09-15` | Wed | Confirmed |
| 18 | **Sree Narayana Guru Samadhi** | `2027-09-22` | Wed | Confirmed |
| 19 | Gandhi Jayanthi | `2027-10-02` | Sat *(1st)* | Confirmed |
| 20 | **Deepavali** (*11-3-1203*) | **`2027-10-28`** | Thu | **A-04 CONFIRMED!** |
| 21 | Christmas | `2027-12-25` | Sat *(4th)* | Included in Kerala G.O. (omitted in Gujarat Part-I) |

### All 12 Malayalam Months — 2027 Cycle (`Kollavarsham 1202 → 1203`, Aparahna Rule)
*(Sum `Makaram..Dhanu` = `29+30+31+30+32+31+32+31+30+30+30+29 = 365 days`. Verified against `jathaka.com` **Rank B** and Drik Sankranti table!)*

| Malayalam Month | Malayalam Script | Era | Start Date | End Date | Days | vs Tamil |
|---|---|---|---|---|---|---|
| Makaram | മകരം | 1202 | Fri `2027-01-15` | Fri `2027-02-12` | 29 | Same |
| Kumbham | കുംഭം | 1202 | Sat `2027-02-13` | Sun `2027-03-14` | 30 | Same |
| Meenam | മീനം | 1202 | Mon `2027-03-15` | Wed `2027-04-14` | 31 | Same |
| **Medam** | മേടം | 1202 | **Thu `2027-04-15`** | Fri `2027-05-14` | 30 | **+1d** |
| Edavam | ഇടവം | 1202 | Sat `2027-05-15` | Tue `2027-06-15` | **32** | Same |
| Mithunam | മിഥുനം | 1202 | Wed `2027-06-16` | Fri `2027-07-16` | 31 | Same |
| Karkidakam | കർക്കടകം | 1202 | Sat `2027-07-17` | Tue `2027-08-17` | **32** | Same |
| **Chingam** | ചിങ്ങം | **1203** | **Wed `2027-08-18`** | Fri `2027-09-17` | 31 | **+1d** |
| **Kanni** | കന്നി | 1203 | **Sat `2027-09-18`** | Sun `2027-10-17` | 30 | **+1d** |
| Thulam | തുലാം | 1203 | Mon `2027-10-18` | Tue `2027-11-16` | 30 | Same |
| Vrischikam | വൃശ്ചികം | 1203 | Wed `2027-11-17` | Thu `2027-12-16` | 30 | Same |
| **Dhanu** | ധനു | 1203 | **Fri `2027-12-17`** | Fri `2028-01-14` | 29 | **+1d** |

### Conflict Audit Results (2027)
- **A-01 — Chingam 1 (`17` vs `18 Aug 2027`):** **CONFIRMED `Wed 2027-08-18`** (*Kollavarsham 1203 begins*). Simha Sankranti is `Tue Aug 17 02:16 PM IST` (after *aparahna* cutoff → next day in Kerala!). `17 Aug` is **Tamil Aavani 1** only.
- **A-02 — Vishu (`14` vs `15 Apr 2027`):** **CONFIRMED `Thu 2027-04-15`** (`G.O.(P) No. 22/2026/GAD`, `drikpanchang.com`, `jathaka.com`). Mesha Sankranti is `Wed Apr 14 03:33 PM IST` (after *aparahna* cutoff!). `14 Apr` is **Tamil Puthandu** only.
- **A-04 — Deepavali (`28` vs `29 Oct 2027`):** **CONFIRMED `Thu 2027-10-28`** (`G.O.(P) No. 22/2026/GAD`, matches TN GO 613 & PY GO 109 — Naraka Chaturdashi sunrise rule). `29 Oct` is North/West India Lakshmi Puja.
- **Milad-un-Nabi (`14` vs `15 Aug 2027`):** **EXPLAINED & CONFIRMED (corrected after direct Gazette cross-check).** **Kerala State `G.O.(P) No. 22/2026/GAD`** places **Milad-i-Sherif / Nabi Dinam** on **`Sat 2027-08-14`** (2nd Saturday; matches `official-holiday-overrides.csv` and Umm al-Qura!). **DoPT Central Govt (`F.No. 12/2/2023-JCA`)**, **TN `G.O.(Ms.) No. 613`**, and **Gujarat `GS/34/2026/GAD`** place **Milad-un-Nabi** on **`Sun 2027-08-15`** (coinciding with Independence Day).
- **Ashtami Rohini / Sreekrishna Jayanthi (`24` vs `25 Aug 2027`):** **CONFIRMED `Tue 2027-08-24`** in Kerala (`G.O.(P) No. 22/2026/GAD`, `keralamcalendar.in` **Rank B**). Contrast: Tamil Nadu, Gujarat, & Karnataka observe **`Wed 2027-08-25`**. *(Kerala follows Simha-month Ashtami/Rohini rule.)*
- **Dhanu Thiruvathira (`Arudra`) 2027 — HALLUCINATION CAUGHT!**  
  - **TRUE (`drikpanchang.com` A, `drrpsharma.com` C):** **NO Dhanu Thiruvathira in Gregorian year 2027!** Boundaries: **`Thu 2026-12-24`** and **`Tue 2028-01-11`**. *(One blog `ghumakkadi.com` **Rank C** falsely claimed "Dec 23, 2027 (Wednesday)" — wrong weekday AND wrong nakshatra!)*

### Additional Key Kerala Festivals & Observances (Dec 2026 – Jan 2028)
| Festival / Observance | Date | Weekday | Source (Rank) & Notes |
|---|---|---|---|
| *Boundary: Sabarimala Mandala Pooja (2026)* | `2026-12-27` | Sun | `dailytemple.in` (C), `vskarunachal.in` (C). |
| **Sabarimala Makaravilakku** | **`2027-01-14`** | Thu | `bloomsynth.com` (C), `magizhhandicrafts.com` (C) *(verify TDB confirmation — note Makara Sankranti is `Jan 14 09:14 PM IST`, **Makaram 1 is `Jan 15`**!)*. Season closes `Jan 20`. |
| **Attukal Pongala** | **`2027-02-22`** | Mon | `onmanorama.com` (B), `padmanabhaswamy.in` (C). Day 9 of 10-day festival (`Feb 14–23`). |
| **Thrissur Pooram** | **`2027-04-17`** | Sat | `astroyogi.com` (B), `eventifyplus.com` (C). Medam Pooram star. |
| **Pathamudayam** (*Medam 10*) | **`2027-04-24`** | Sat | `calendarkerala.com` (B). Math: `Apr 15 + 9 = Apr 24`! |
| **Avani Avittam** (Rig / Yajur) | `2027-08-16` / `08-17` | Mon / Tue | `drikpanchang.com` (A) (Sama Veda `Sep 3`). |
| **Onam — Atham** (Day 1) | `2027-09-03` | Fri | `indiabonds.com` (B). |
| **Onam — Uthradam** (*First Onam*) | `2027-09-11` | Sat *(2nd)* | `indiabonds.com` (B), Kerala GO (A). |
| **Onam — Thiruvonam** (*Main Onam*) | **`2027-09-12`** | Sun | `astrosage.com` (B), `indiabonds.com` (B). |
| **Onam — Avittam** (*Third Onam*) | `2027-09-13` | Mon | Kerala GO (A). |
| **Onam — Chathayam** (*Fourth Onam*) | `2027-09-14` | Tue | Kerala GO (A). |
| **Guruvayur Ekadashi** (*Vrischikam Shukla*) | **`2027-12-09`** | Thu | `drikpanchang.com` (A — Mokshada Ekadashi), `hindu-blog.com` (B). |
| **Thrikarthika** (*Karthika Vilakku*) | **`2027-12-11`** | Sat | `cosmiqeai.com` (C), `hindu-blog.com` (B). Same dusk Krittika as Tamil Karthigai Deepam! |
| **Sabarimala Mandala Pooja** (*41st day of Vrischikam*) | **`2027-12-27`** | Mon | `drikpanchang.com` (A). Math: `Vrischikam 1 (Nov 17) + 40 = Dec 27`! Temple opens ~`Nov 16` evening. |
| *Boundary: Makaravilakku (2028)* | `~2028-01-14` | Fri | Pending Jan 2028 exact Makara Sankranti transit check. |

### Kerala Monthly Observances (2027)
- **Ayilyam (*Ashlesha* Nakshatra, Mannarasala / serpent worship — `ganeshaspeaks.com` B, IST start–end):**  
  `Jan 23–24` (07:36 AM–04:48 AM), `Feb 19–20` (06:40 PM–04:02 PM, *major*), `Mar 19–20` (03:26 AM–01:26 AM), `Apr 15–16` (09:38 AM–08:13 AM), `May 12–13` (03:00 PM–01:35 PM), `Jun 8–9` (09:41 PM–07:42 PM), `Jul 6–7` (06:38 AM–03:58 AM), `Aug 2–3` (05:14 PM–02:11 PM), `Aug 30–31` (03:49 AM–12:57 AM), `Sep 26–27` (12:42 PM–10:28 AM), `Oct 23–24` (07:12 PM–05:36 PM), `Nov 20` (12:32 AM–11:07 PM), `Dec 17` *(exact end-time pending verification)*.
- **Ekadashi / Pradosham:** Same core Drik Panchang lists in Sections 4 and 1 apply (with Kerala sunrise/longitude shift of ~20 min vs Chennai/Delhi — check Mathrubhumi/Manorama Panchangam for boundary Ekadashis like Kamika `Jul 29/30`, Rama `Oct 25/26`, plus missing Apara & Utpanna).
- **Shashti:** Monthly Shukla Shashti not individually enumerated (honest gap).

---

## Summary of Remaining Honest Gaps & Actionable Verification Checklist

| Calendar | Gap / Unresolved Item | Action Needed |
|---|---|---|
| **Tamil (#4)** | Exact **Vakya Panchangam** (*Srirangam / Pambu*) 2027 ingress minutes & 1-day splits for all 12 months; **monthly Sashti** full 12-month list; **Jan 2028 Makara Sankranti** exact IST time; Chidambaram temple announcement for **Aani Thirumanjanam** (`Jul 9` vs `10`); Tiruvannamalai confirmation for **Karthigai Deepam** (`Dec 11` vs `12`). | Inspect printed Srirangam/Pambu 2027–28 Plavanga Panchangam & Drik Chennai pages directly. |
| **Tulu (#16)** | No single unified statutory Tulu almanac: **4 months** (`Paggu`, `Sona`, `Nirnaala`, `Peraarde`) diverge by 1 day depending on sunset vs aparahna cutoff; **Keddasa 2027** (`Feb 10–12` rule vs blog `Feb 13`); **Udupi Krishna Matha** Paryaya/Puttige 2027 exact *Bisu* & *Ashtami/Mosaru Kudike* announcements; **Kambala** & **Kudroli Dasara** seasonal schedules. | Check Mangaluru/Udupi 2027 Panchanga (e.g., Udupi Krishna Matha / Sri Durgaparameshwari Kateel / Daijiworld). |
| **Kodava (#25)** | **Puthari 2027** exact ritual night & timings (**`Dec 12` vs `Dec 13`**, since Rohini ends 03:14 PM Dec 13 while KA holiday = `Dec 13`); Talakaveri exact *Theerthodbhava* minute (`Oct 18`); decentralized village *Namme* dates. | Monitor Padi Sri Igguthappa Temple committee notice (typically issued Nov 2027) & Talakaveri priest notice. |
| **Gujarati (#2)** | 18th **Part-I** holiday + full **38 Part-II** optional + **17 Part-III** bank entries of `GS/34/2026/GAD` not fully extracted from search snippets; **Apara** (~May 31) & **Utpanna** (~Nov 24) Ekadashis missing; **Vat Purnima** `Jun 18` vs `Jun 19` conflict. | Download official GAD `GS/34/2026/GAD` PDF & pull exact Drik Ahmedabad Ekadashi/Purnima pages. |
| **Malayalam (#7)** | Exact `Dec 17, 2027` Ayilyam end-time; **monthly Shashti** list; Travancore Devaswom Board formal notice for **Makaravilakku** (`2027-01-14` vs `15` & `2028-01-14`); confirm **Dhanu 1 (2026)** = `Dec 16` vs `Dec 17` (transit was `Dec 16 10:29 AM` → should be `Dec 16`). | Cross-check Mathrubhumi/Manorama 2027 Panchangam & TDB press release. |
