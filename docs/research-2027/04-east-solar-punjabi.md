# Batch 4 Research Report: East Indian Solar & Punjabi Calendars (2027)

**Scope:** Full Gregorian year **2027** plus **Dec 2026** and **Jan 2028** boundary transitions for 4 regional calendars:
1. **#8 Bengali Calendar** (`বাংলা পঞ্জিকা / বঙ্গাব্দ ১৪৩৩–১৪৩৪`)
2. **#9 Odia Calendar** (`ଓଡ଼ିଆ ପାଞ୍ଜି / ଉତ୍କଳାବ୍ଦ/ସନ୍/ଅମଲି ୧୪୩୪–୧୪୩୫`)
3. **#10 Assamese Calendar** (`অসমীয়া পঞ্জিকা / ভাস্কৰাব্দ ১৪৩৩–১৪৩৪`)
4. **#11 Punjabi / Nanakshahi Calendar** (`ਨਾਨਕਸ਼ਾਹੀ ਕੈਲੰਡਰ / ਸੰਮਤ ੫੫੮–੫੫੯` + Bikrami `2083–2084`)

**Verification Notes:**
- All **weekdays** below were verified programmatically against Python's `datetime.date`.
- **Source Rank Legend:**
  - **Rank A:** Official government notifications, institutional/authoritative primary references (e.g., Assam GAD holiday notifications, `drikpanchang.com`, `purewal.biz`, Wikipedia articles citing primary statutes/texts, `prothomalo.com`).
  - **Rank B:** Established panjika/calendar engines & public-holiday trackers (`myastrology.in`, `mypanchang.com`, `numoksha.in`, `bangladatetoday.com`, `calendarodia.co.in`, `punjabicalendar.in`, `haryanacalendar.in`, `gursikhsatthmedia.org`, `samvat.in`, `publicholidays.in`, `timeanddate.com`, `officeholidays.com`, `qppstudio.net`, `bengalicalendar.com`).
  - **Rank C:** Secondary regional/blog/astrology portals (used only where cross-checked or flagged as lower confidence).
- **Important URL Note:** Search returned Google Vertex grounding redirect links; direct canonical domains observed in results are cited with their exact host/path where available (plus full search-verified redirect provenance).

---

## Astronomical Anchor: 2027 Sidereal Sankrantis (IST, UTC+05:30)

All three East Indian solar calendars (WB/Drik, Odisha, Assam) and the SGPC/Bikrami Punjabi calendar depend on the 12 sidereal solar ingresses (*Sankranti*, Lahiri Ayanamsa). Note minor ±2–6 min differences across engines (`astrovachmi.com`, `drikpanchang.com`, `mypanchang.com`, `punjabicalendar.in`):

| # | Sankranti (Rashi) | 2026/2027/2028 Date (IST) | Approx. Time (IST) | Source & Rank |
|---|---|---|---|---|
| 0 | Dhanu (Sagittarius) — *Dec 2026* | Wed, 16 Dec 2026 | — (day/evening; exact min not fetched) | `mypanchang.com` (B) |
| 1 | Makara (Capricorn) | Thu, 14 Jan 2027 | 21:10–21:17 (Kolkata Drik: 21:14) | `astrovachmi.com` (C), `mcrg.in` quoting Drik (B) |
| 2 | Kumbha (Aquarius) | Sat, 13 Feb 2027 | 10:09 | `astrovachmi.com` (C) |
| 3 | Meena (Pisces) | Mon, 15 Mar 2027 | 06:49–07:00 | `punjabicalendar.in` (B), `astrovachmi.com` (C) |
| 4 | Mesha (Aries) | Wed, 14 Apr 2027 | 15:28–15:33 | `drikpanchang.com` (A), `astrovachmi.com` (C) |
| 5 | Vrishabha (Taurus) | Sat, 15 May 2027 | 12:19 | `astrovachmi.com` (C) |
| 6 | Mithuna (Gemini) | Tue, 15 Jun 2027 | 18:55 | `astrovachmi.com` (C) |
| 7 | Karka (Cancer) | Sat, 17 Jul 2027 | 05:48–05:52 | `astrovachmi.com` (C), `drikpanchang.com` (A) |
| 8 | Simha (Leo) | Tue, 17 Aug 2027 | 14:13 | `astrovachmi.com` (C) |
| 9 | Kanya (Virgo) | Fri, 17 Sep 2027 | 14:10 | `astrovachmi.com` (C) |
| 10 | Tula (Libra) | Mon, 18 Oct 2027 | 02:08 *(see Odia conflict note)* | `astrovachmi.com` (C) |
| 11 | Vrishchika (Scorpio) | Wed, 17 Nov 2027 | 01:58 | `astrovachmi.com` (C) |
| 12 | Dhanu (Sagittarius) | Thu, 16 Dec 2027 | 16:38–16:42 | `drikpanchang.com` (A), `mantrajyoti.com` (C) |
| 13 | Makara (Capricorn) — *Jan 2028* | Sat, 15 Jan 2028 | 03:17 (night of 14/15 Jan) | `mypanchang.com` (B) |

---

## 1. #8 Bengali Calendar 2027 (`বাংলা পঞ্জিকা / বঙ্গাব্দ ১৪৩৩–১৪৩৪`)

- **Native Name:** বঙ্গাব্দ (Bangabda) / বাংলা সন (Bangla San) / বাংলা পঞ্জিকা (Bangla Panjika)
- **Calendar Type:** Sidereal solar months (India) + lunar *tithi*-based festivals; **fixed tropical-aligned solar** (Bangladesh Bangla Academy 2019 revision)
- **Reference City (India):** Kolkata, West Bengal — `22.5726°N, 88.3639°E` (IST, UTC+05:30). *(Also official in Tripura — Agartala.)*
- **Reference City (Bangladesh):** Dhaka — `23.8103°N, 90.4125°E` (BST, UTC+06:00).
- **Era Math:** Epoch **593 CE** (Shaka 515 / traditional Shashanka attribution; popularized by Akbar's *Tarikh-e-Elahi* convergence).
  - Before *Pohela Boishakh* 2027: `2027 − 594 = 1433 BS`
  - From *Pohela Boishakh* 2027 onward: `2027 − 593 = 1434 BS`

### 1.1 Three Variants Documented

| Variant | System / Authority | Cutoff Rule & Structure | Pohela Boishakh 1434 | Primary Users |
|---|---|---|---|---|
| **(a) WB Surya Siddhanta** | *Gupta Press Directory Panjika*, *P.M. Bagchi*, *Benimadhab Sil* (via Raghunandan's *Ashtabingshatitatwa*) | Classical fixed-constant *Surya Siddhanta*; **sunrise-to-midnight** Sankranti → next day start (after midnight → +2 days). No precession correction vs. modern astronomy. | **Thu, 15 Apr 2027** (`myastrology.in` / `bangladatetoday.com` (B); note some secondary aggregators wrongly print 14 Apr by conflating BD!) | Majority of traditional WB households, community *barowari* Durga Pujas |
| **(b) WB Drik / Bisuddha Siddhanta** | *Bisuddha Siddhanta Panjika* (1890, Madhabchandra Chattopadhyay), aligned with Lahiri Ayanamsa / GoI Calendar Reform Committee (note: **Rashtriya Panchang** itself is Saka/tropical starting Chaitra 1 = Mar 22/21, whereas Bisuddha Siddhanta is sidereal!) | Modern observational (*Drik*) Sankranti times for Kolkata. If Sankranti falls between **sunrise and midnight** → month begins **next day**; after midnight (before sunrise) → **day after next** (exact ±24 min tie-breaker rules apply around midnight). | **Thu, 15 Apr 2027** (`drikpanchang.com` (A): Mesha Sankranti 14 Apr ~15:33 IST) | Belur Math / Ramakrishna Math & Mission, reformist WB households, `drikpanchang.com` |
| **(c) Bangladesh Revised (Bangla Academy)** | Reformed national calendar (1966 Shahidullah committee, **revised 2019** effective 1426 BS) | **Fixed solar** synced to Gregorian: Pohela Boishakh locked to **14 Apr**. First **6 months = 31 days** (Ashwin raised 30→31 in 2019 so `8 Falgun` = 21 Feb); **Kartik–Magh = 30 days**; **Falgun = 29 days** (30 in Gregorian leap years: 2028!); **Choitro = 30 days**. | **Wed, 14 Apr 2027** (`bangladatetoday.com` (B), `dhakatribune.com` (A/B), `jaduz.com` (B)) | Government & public observances in Bangladesh |

> **Flagged Variant Conflicts (WB Surya Siddhanta vs. Bisuddha Siddhanta vs. Bangladesh):**
> 1. **Pohela Boishakh 1434:** BD = **Wed, 14 Apr 2027** vs. WB (Drik/Bisuddha & traditional Surya Siddhanta) = **Thu, 15 Apr 2027** (1-day split).
> 2. **Monthly boundaries:** BD differs by 1–2 days from WB across almost every month of 1433–1434 (e.g., BD Ashadh = 31 d vs. WB 1434 Ashadh = 32 d; BD Ashwin 1 = 16 Sep vs. WB 18 Sep; BD Kartik 1 = 17 Oct vs. WB 19 Oct).
> 3. **Rabindra Jayanti (25 Boishakh):** Arithmetic from 1 Boishakh gives **Sat, 8 May 2027** in BD vs. **Sun, 9 May 2027** in WB. Secondary Indian sites (`sanatanjyoti.com`) claim both observe May 9; **flag as unverified for BD** pending Bangla Academy / BD Govt 2027 circular.
> 4. **Surya Siddhanta vs. Bisuddha Siddhanta exact 2027 month/tithi table:** **Honest gap** — full printed 1433/1434 *Gupta Press* / *P.M. Bagchi* daily tables are NOT published verbatim online; only structural differences and major consensus dates could be confirmed. Exact Surya Siddhanta *tithi* end-times can differ by minutes to hours, occasionally shifting Durga Puja Ashtami/Sandhi Puja/Navami or Kali Puja by a day relative to Drik (verified structural rule via `wikipedia.org` (A) & `myastrology.in` (B)).

### 1.2 All 12 Bengali Months — 1433 Tail (Dec 2026–Apr 2027), Full 1434 (Apr 2027–Apr 2028)

*Note: **WB Bisuddha Siddhanta (Drik)** dates verified from `myastrology.in` (B) and cross-checked against 2027 IST Sankrantis (`astrovachmi.com` (C)); **BD Revised (2019)** dates derived deterministically from the 2019 Bangla Academy rule (`dhakatribune.com` / `ponjika.us` / `bangladatetoday.com` (B)) and verified in Python (`8 Falgun 1433 = 21 Feb 2027`, `1 Boishakh 1435 = 14 Apr 2028` because 2028 is a leap year → Falgun 1434 = 30 d).*

| # | Bengali Script | Transliteration | Era | WB Drik / Bisuddha (Kolkata) | Days | BD Revised 2019 (Fixed) | Days |
|---|---|---|---|---|---|---|---|
| 9 | পৌষ | Poush | 1433 | Thu 17 Dec 2026 – Thu 14 Jan 2027 | 29 | Wed 16 Dec 2026 – Thu 14 Jan 2027 | 30 |
| 10 | মাঘ | Magh | 1433 | Fri 15 Jan 2027 – Sat 13 Feb 2027 | 30 | Fri 15 Jan 2027 – Sat 13 Feb 2027 | 30 |
| 11 | ফাল্গুন | Falgun | 1433 | Sun 14 Feb 2027 – Mon 15 Mar 2027 | 30 | Sun 14 Feb 2027 – Sun 14 Mar 2027 | 29 |
| 12 | চৈত্র | Choitro (Chaitra) | 1433 | Tue 16 Mar 2027 – Wed 14 Apr 2027 | 30 | Mon 15 Mar 2027 – Tue 13 Apr 2027 | 30 |
| **1** | **বৈশাখ** | **Boishakh** | **1434** | **Thu 15 Apr 2027 – Sat 15 May 2027** | **31** | **Wed 14 Apr 2027 – Fri 14 May 2027** | **31** |
| 2 | জ্যৈষ্ঠ | Joishtho (Jyaishtha) | 1434 | Sun 16 May 2027 – Tue 15 Jun 2027 | 31 | Sat 15 May 2027 – Mon 14 Jun 2027 | 31 |
| 3 | আষাঢ় | Ashar (Ashadh) | 1434 | Wed 16 Jun 2027 – Sat 17 Jul 2027 | 32 | Tue 15 Jun 2027 – Thu 15 Jul 2027 | 31 |
| 4 | শ্রাবণ | Srabon (Shrabon) | 1434 | Sun 18 Jul 2027 – Tue 17 Aug 2027 | 31 | Fri 16 Jul 2027 – Sun 15 Aug 2027 | 31 |
| 5 | ভাদ্র | Bhadro (Bhadra) | 1434 | Wed 18 Aug 2027 – Fri 17 Sep 2027 | 31 | Mon 16 Aug 2027 – Wed 15 Sep 2027 | 31 |
| 6 | আশ্বিন | Ashwin (Ashshin) | 1434 | Sat 18 Sep 2027 – Mon 18 Oct 2027 | 31 | Thu 16 Sep 2027 – Sat 16 Oct 2027 | 31 |
| 7 | কার্তিক | Kartik | 1434 | Tue 19 Oct 2027 – Wed 17 Nov 2027 | 30 | Sun 17 Oct 2027 – Mon 15 Nov 2027 | 30 |
| 8 | অগ্রহায়ণ | Ogrohayon (Agrahayan) | 1434 | Thu 18 Nov 2027 – Thu 16 Dec 2027 | 29 | Tue 16 Nov 2027 – Wed 15 Dec 2027 | 30 |
| 9 | পৌষ | Poush | 1434 | Fri 17 Dec 2027 – Sat 15 Jan 2028 | 30 | Thu 16 Dec 2027 – Fri 14 Jan 2028 | 30 |
| 10 | মাঘ | Magh | 1434 | Sun 16 Jan 2028 – Sun 13 Feb 2028 | 29 | Sat 15 Jan 2028 – Sun 13 Feb 2028 | 30 |
| 11 | ফাল্গুন | Falgun | 1434 | Mon 14 Feb 2028 – Tue 14 Mar 2028 | 30 | Mon 14 Feb 2028 – Tue 14 Mar 2028 | **30** *(2028 leap)* |
| 12 | চৈত্র | Choitro (Chaitra) | 1434 | Wed 15 Mar 2028 – Thu 13 Apr 2028 | 30 | Wed 15 Mar 2028 – Thu 13 Apr 2028 | 30 |

*Sanity check on WB 1434:* `31+31+32+31+31+31+30+29+30+29+30+30 = 365 days` (15 Apr 2027 – 13 Apr 2028, wait: 15 Apr 2027 to 13 Apr 2028 inclusive = 365 days because 2028 includes 29 Feb! Exact!). Note: **Surya Siddhanta** individual month lengths for 1434 were NOT independently retrieved online.

### 1.3 Major Bengali Festivals & Events (2027)

| Festival / Event | Bengali Script | 2027 Date & Weekday | Conflict / Tithi / Notes | Source & Rank |
|---|---|---|---|---|
| **Poush Sankranti / Makar Sankranti** | পৌষ সংক্রান্তি / মকর সংক্রান্তি | **Fri, 15 Jan 2027** *(transit Thu 14 Jan, 21:14 IST)* | **Conflict:** Some civil lists print Thu 14 Jan (transit date), but Kolkata Drik Punya Kaal (06:19–17:13 IST) shifts observance to **Fri 15 Jan** (= 1 Magh 1433!). | `mcrg.in` quoting `drikpanchang.com` (B/A) |
| **Netaji Subhas Jayanti** | নেতাজি সুভাষ জয়ন্তী | **Sat, 23 Jan 2027** | Fixed Gregorian date (WB state holiday / Parakram Diwas). | Standard statutory date |
| **Saraswati Puja / Vasant Panchami** | সরস্বতী পূজা / বসন্ত পঞ্চমী | **Thu, 11 Feb 2027** | Magha Shukla Panchami; Kolkata muhurat ~06:11–11:51 IST. Same date in BD (optional holiday). | `drikpanchang.com` via `bloomsynth.com` / `karmajyotisha.com` (C), `jaduz.com` (B) |
| **Ekushey February** *(BD)* | একুশে ফেব্রুয়ারি / শহীদ দিবস | **Sun, 21 Feb 2027** | Fixed `8 Falgun` in BD revised 2019 calendar; BD public holiday. | `timeanddate.com` (B), Python verified |
| **Dol Yatra / Dol Purnima** | দোলযাত্রা / দোল পূর্ণিমা | **Mon, 22 Mar 2027** | Purnima ends ~16:13 IST. Holi played Tue 23 Mar in North India. | `drikpanchang.com` (A), `myastrology.in` (B) |
| **Charak Puja / Choitro Sankranti** | চড়ক পূজা / চৈত্র সংক্রান্তি | **Wed, 14 Apr 2027** | Last day of WB 1433 (`30 Choitro`). | `bhaktiras.net` (C), `myastrology.in` (B) |
| **Pohela Boishakh 1434** | পহেলা বৈশাখ / নববর্ষ ১৪৩৪ | **WB: Thu, 15 Apr 2027** / **BD: Wed, 14 Apr 2027** | **Major 1-day split** (WB Drik & traditional panjika vs. BD fixed 14 Apr). | `drikpanchang.com` (A), `bangladatetoday.com` (B) |
| **Rabindra Jayanti (25 Boishakh)** | রবীন্দ্র জয়ন্তী (পঁচিশে বৈশাখ) | **WB: Sun, 9 May 2027** *(BD rule yields **Sat, 8 May 2027**)* | Fixed `25 Boishakh 1434`; Gregorian birth date is 7 May 1861. **Flag:** secondary sites merge BD into May 9 without Bangla Academy proof. | `dharmayana.in` (C), `publicholidays.in` (B), Python verified |
| **Jamai Shashti** | জামাই ষষ্ঠী | **Thu, 10 Jun 2027** | Jyeshtha Shukla Shashthi (`26 Joishtho 1434` WB). | `myastrology.in` (B) |
| **Rath Yatra** | রথযাত্রা | **Mon, 5 Jul 2027** | Ashadha Shukla Dwitiya. | `samvat.in` (B) |
| **Ulto Rath (Bahuda Yatra)** | উল্টো রথ | **Tue, 13 Jul 2027** | Ashadha Shukla Dashami. | `myastrology.in` (B) |
| **Guru Purnima** | গুরু পূর্ণিমা | **Sun, 18 Jul 2027** | Ashadha Purnima. | `samvat.in` (B) |
| **Rakhi (Raksha Bandhan)** | রাখী পূর্ণিমা | **Tue, 17 Aug 2027** | Shravana Purnima. | `samvat.in` (B) |
| **Janmashtami** | জন্মাষ্টমী | **Wed, 25 Aug 2027** | Bhadrapada Krishna Ashtami. | `samvat.in` (B) |
| **Vishwakarma Puja** | বিশ্বকর্মা পূজা | **Fri, 17 Sep 2027** | Kanya Sankranti (`31 Bhadro 1434` WB, ~14:10 IST). | `samvat.in` (B), `astrovachmi.com` (C) |
| **Mahalaya** | মহালয়া | **Wed, 29 Sep 2027** | Ashwin Amavasya; start of Devi Paksha. | `drikpanchang.com` via `tripians.com` / `omdivyadarshan.org` (B/C) |
| **Durga Puja — Maha Shashthi** | মহাষষ্ঠী | **Tue, 5 Oct 2027** | Ashwin Shukla Shashthi. | `indiabonds.com` / `omdivyadarshan.org` (B/C) |
| **Durga Puja — Maha Saptami** | মহাসপ্তমী | **Wed, 6 Oct 2027** | Nabapatrika Puja. | `drikpanchang.com` (A) |
| **Durga Puja — Maha Ashtami** | মহাষ্টমী | **Thu, 7 Oct 2027** | Extended/spanning Ashtami boundary into early Fri 8 Oct! | `drikpanchang.com` (A) |
| **Durga Puja — Sandhi Puja** | সন্ধিপূজা | **Fri, 8 Oct 2027** *(~06:03–06:51 IST)* | Verify exact Kolkata minute window in printed *Gupta Press* / *Bisuddha Siddhanta* panjika! | `tripians.com` / `indiabonds.com` (C) |
| **Durga Puja — Maha Navami** | মহানবমী | **Fri, 8 Oct / Sat, 9 Oct 2027** | **Conflict / dual-day:** Some lists mark Fri 8 Oct (`wbcalendar.co.in`); Drik & **BD govt holiday** (executive order) mark **Sat, 9 Oct 2027**! | `drikpanchang.com` (A), `prothomalo.com` (A) |
| **Durga Puja — Bijoya Dashami** | বিজয়া দশমী | **Sun, 10 Oct 2027** | Visarjan & Sindoor Khela. BD general public holiday. | `drikpanchang.com` (A), `qppstudio.net` (B) |
| **Kojagari Lakshmi Puja** | কোজাগরী লক্ষ্মী পূজা | **Fri, 15 Oct 2027** | Ashwin Purnima (evening/night worship). *(Separate Dipanwita Lakshmi Puja on Fri 29 Oct.)* | `drikpanchang.com` (A), `tripians.com` (C) |
| **Kali Puja / Shyama Puja** | কালী পূজা / শ্যামা পূজা | **Thu, 28 Oct 2027** | *Nishita Kaal* (midnight Amavasya); Bhoot Chaturdashi also Thu 28 Oct. Same in BD. | `myastrology.in` (B), `ashr.am` (C) |
| **Deepavali / Dipanwita Lakshmi** | দীপাবলি / দীপান্বিতা লক্ষ্মী পূজা | **Fri, 29 Oct 2027** | Daytime/evening Amavasya observance (matches pan-India Diwali). | `drikpanchang.com` (A), `myastrology.in` (B) |
| **Bhai Phonta** | ভাইফোঁটা | **Sun, 31 Oct 2027** | Kartika Shukla Dwitiya. | `myastrology.in` (B), `calendarbengali.com` (C) |
| **Jagaddhatri Puja** | জগদ্ধাত্রী পূজা | **Sun, 7 Nov 2027** *(main Navami)* | Kartika Shukla Navami (starts ~02:49 IST Nov 7 → ~05:23 IST Nov 8). Chandannagar/Krishnanagar span ~5–8 Nov; Dashami/Visarjan **Mon, 8 Nov 2027**. | `bengalcalendar.in` (B/C), `myastrology.in` (B) |
| **Ras Yatra** | রাসযাত্রা | **Sun, 14 Nov 2027** | Kartika Purnima (Nabadwip/Santipur spans ~13–15 Nov). | `indiago.app` / `travelites.co.in` (C) |
| **Poush Mela (Santiniketan)** | পৌষ মেলা | **Thu, 23 Dec 2027** *(typical 3–6 day window: 23–26/28 Dec)* | Traditional opening fixed on **7 Poush** (`1 Poush 1434 = 17 Dec 2027` → `7 Poush = 23 Dec 2027`). Official Visva-Bharati schedule announced late 2027. | `wikipedia.org` (A), Python verified |

---

## 2. #9 Odia Calendar 2027 (`ଓଡ଼ିଆ ପାଞ୍ଜି / ଉତ୍କଳାବ୍ଦ/ସନ୍/ଅମଲି ୧୪୩୪–୧୪୩୫`)

- **Native Name:** ଓଡ଼ିଆ ପାଞ୍ଜି (Odia Panji) / ଉତ୍କଳାବ୍ଦ (Utkalabda) / ସନ୍ / ଅମଲି (Sal / Amli / Vilayati San)
- **Calendar Type:** Sidereal solar months (*Saura Masa*) paired with *Purnimanta* lunar months for festivals/tithis (`wikipedia.org` (A)).
- **Reference Cities:** Bhubaneswar — `20.2961°N, 85.8245°E`; Puri (Sri Jagannath Temple / *Madala Panji*) — `19.8135°N, 85.8312°E` (IST, UTC+05:30).
- **Era Math (CRITICAL Dual-New-Year Distinction!):**
  - **Epoch:** **592 CE** (*Utkaliya* era, Bhadrapada Shukla Dwadashi — traditional birthday of King Indradyumna, founder of Puri Jagannath shrine; `wikipedia.org` (A)).
  - **Solar New Year (*Pana Sankranti / Maha Vishuba Sankranti*):** **Wed, 14 Apr 2027** (`1 Baisakha`). Many Drik/popular sites increment `1434 → 1435` here (`drikpanchang.com` (A)).
  - **Fiscal/Royal New Year (*Sunia*):** **Sun, 12 Sep 2027** (*Bhadrapada Shukla Dwadashi*). Strictly, **Amli / Sal / Vilayati San** and the **Gajapati Anka** regnal year increment on *Sunia* (`1434 → 1435 Sal`; `prameyanews.com`, `wikipedia.org` (A)). *(Note: Anka skips year 1 and every year ending in 6! Search snippet reports Puri Gajapati Maharaja Dibyasingha Deba enters **72nd Anka** on 12 Sep 2027 after 71st Anka in Sep 2026 — **flag for primary SJTA/palace confirmation** since Anka arithmetic skips digits ending in 6!)*

### 2.1 Panjika Conventions & Sankranti Cutoff Rule

| Panjika Tradition | Description | Notes / Conflict Risk |
|---|---|---|
| **Kohinoor Press Panjika** | Most widely circulated commercial Odia almanac; household & govt reference | Can differ by ±1 day from Biraja/Drik when a tithi borders sunrise (`Udaya Tithi`) or Sankranti borders midnight |
| **Biraja Panjika** | Traditional *Siddhanta* / *Khadiratna* lineage linked to Jajpur/Puri priesthood | Follows classical ephemeris values |
| **Radharaman Panjika** | *Radharaman Pustakalaya* (*Khadiratna* / *Biraja* editions); aligns closely with Puri *Madala Panji* rituals | Slight tithi-boundary variance vs. Kohinoor & Drik |
| **Drik Panchang (`drikpanchang.com`)** | Modern observational (*Drik*, Lahiri Ayanamsa) for Bhubaneswar/Puri | **Honest gap:** Full 2027 printed Kohinoor, Biraja & Radharaman daily PDFs/tables are NOT publicly indexed online; festival-level comparisons show agreement on core 2027 dates listed below. |

- **Odisha Sankranti Cutoff Rule (`drikpanchang.com` (A)):** A solar month/festival begins the **same day** if Sankranti occurs **before Hindu midnight**; if after sunset, *Punya Kaal* (bathing/ritual window) shifts to the **next sunrise**.

### 2.2 All 12 Odia Months — Boundary Dec 2026 to Jan 2028

*Note on `Tula` & `Vrishchika`: `astrovachmi.com` gives Tula = Mon 18 Oct 2027 02:08 IST (before sunrise, counted as same Hindu day/Mon 18 Oct per `mypanchang.com`!), Vrishchika = Wed 17 Nov 2027 01:58 IST (`mypanchang.com`!). Note that an earlier search snippet from a generic aggregator wrote "Oct 17" and "Nov 16" — likely confusing UTC/previous-day Sankranti date vs. Bhubaneswar observance. Flagged below!*

| # | Odia Script | Transliteration | Sankranti | 2026/2027/2028 Start (Bhubaneswar) | Era (Strict Sunia / Popular Solar) | Source & Rank |
|---|---|---|---|---|---|---|
| 9 | ପୌଷ | Pausha | Dhanu | **Wed, 16 Dec 2026** *(boundary)* | 1434 | `mypanchang.com` (B) |
| 10 | ମାଘ | Magha | Makara | **Fri, 15 Jan 2027** *(ingress 14 Jan 21:14 IST)* | 1434 | `mypanchang.com` (B) *(conflict: civil lists 14 Jan)* |
| 11 | ଫାଲ୍ଗୁନ | Phalguna | Kumbha | **Sat, 13 Feb 2027** | 1434 | `mypanchang.com` (B) |
| 12 | ଚୈତ୍ର | Chaitra | Meena | **Mon, 15 Mar 2027** | 1434 | `mypanchang.com` / `myastrology.in` (B) |
| **1** | **ବୈଶାଖ** | **Baisakha** | **Mesha (Maha Vishuba)** | **Wed, 14 Apr 2027** | **1434 (Sunia) / 1435 (Solar)** | `drikpanchang.com` (A), `calendarodia.co.in` (B) |
| 2 | ଜ୍ୟେଷ୍ଠ | Jyeshtha | Vrisha | **Sat, 15 May 2027** | 1434 / 1435 | `myastrology.in` (B) |
| 3 | ଆଷାଢ଼ | Ashadha | Mithuna (Raja) | **Tue, 15 Jun 2027** | 1434 / 1435 | `incredibleodisha.in` (B/C) |
| 4 | ଶ୍ରାବଣ | Shravana | Karka | **Sat, 17 Jul 2027** *(ingress 05:52 IST)* | 1434 / 1435 | `drikpanchang.com` (A), `myastrology.in` (B) *(reject wrong snippet "20 Jul"!)* |
| 5 | ଭାଦ୍ରବ | Bhadraba (Bhadrapada) | Simha | **Tue, 17 Aug 2027** | 1434 → **1435 on 12 Sep (Sunia)** | `myastrology.in` (B) |
| 6 | ଆଶ୍ୱିନ | Ashwina | Kanya | **Fri, 17 Sep 2027** | 1435 | `astrovachmi.com` (C) |
| 7 | କାର୍ତ୍ତିକ | Kartika | Tula | **Mon, 18 Oct 2027** *(flag: 1 site says 17 Oct)* | 1435 | `mypanchang.com` (B) |
| 8 | ମାର୍ଗଶିର | Margasira (Margashirsha) | Vrishchika | **Wed, 17 Nov 2027** *(flag: 1 site says 16 Nov)* | 1435 | `mypanchang.com` (B) |
| 9 | ପୌଷ | Pausha | Dhanu | **Thu, 16 Dec 2027** *(16:42 IST)* | 1435 | `drikpanchang.com` (A), `mypanchang.com` (B) |
| 10 | ମାଘ | Magha | Makara — *Jan 2028* | **Sat, 15 Jan 2028** *(ingress 03:17 IST)* | 1435 | `mypanchang.com` (B) |

### 2.3 Major Odisha Festivals & Events (2027)

| Festival / Event | Odia Script | 2027 Date & Weekday | Tithi / Conflict / Notes | Source & Rank |
|---|---|---|---|---|
| **Bargarh Dhanu Yatra** | ବରଗଡ଼ ଧନୁଯାତ୍ରା | **Tue, 12 Jan – Fri, 22 Jan 2027** | 11-day open-air theatre ending on Pausha Purnima. | `indiago.app` (C), YouTube local announcements (C) |
| **Makar Sankranti** | ମକର ସଂକ୍ରାନ୍ତି | **Fri, 15 Jan 2027** *(some lists: Thu 14 Jan)* | **Conflict:** `calendarodia.co.in` & `drikpanchang.com/oriya` list Thu 14 Jan (ingress date); `mypanchang.com` shifts *Punya Kaal*/observance to **Fri 15 Jan** (ingress 21:14 IST). | `mypanchang.com` (B), `drikpanchang.com` (A), `calendarodia.co.in` (B) |
| **Saraswati Puja / Basant Panchami** | ସରସ୍ୱତୀ ପୂଜା | **Thu, 11 Feb 2027** | Magha Shukla Panchami. | `odishacalendar.in` / `samvat.in` (B) |
| **Maha Shivaratri (Jagara)** | ମହାଶିବରାତ୍ରି / ଜାଗର | **Sat, 6 Mar 2027** | Phalguna Krishna Chaturdashi (Lingaraj *Mahadeepa*). | `theodiacalendar.com` (B), `calendarodia.co.in` (B) |
| **Dola Purnima / Holi** | ଦୋଳ ପୂର୍ଣ୍ଣିମା / ହୋଲି | **Mon, 22 Mar 2027** *(Holi: Tue, 23 Mar)* | Phalguna Purnima (*Dola Melana*). | `incredibleodisha.in` (B/C) |
| **Pana Sankranti / Maha Vishuba** | ପଣା ସଂକ୍ରାନ୍ତି / ମହାବିଷୁବ ସଂକ୍ରାନ୍ତି | **Wed, 14 Apr 2027** | Odia New Year (`1 Baisakha`), *Bela Pana*. | `drikpanchang.com` (A), `mypanchang.com` (B) |
| **Ram Navami** | ରାମ ନବମୀ | **Thu, 15 Apr 2027** | Chaitra Shukla Navami (`2 Baisakha`). | `samvat.in` (B), `drikpanchang.com` (A) |
| **Akshaya Tritiya / Chandan Yatra** | ଅକ୍ଷୟ ତୃତୀୟା / ଚନ୍ଦନ ଯାତ୍ରା | **Sun, 9 May 2027** | Baisakha Shukla Tritiya; *Muthi Anukula* + 42-day Chandan Yatra starts. | `mypanchang.com` (B), `myastrology.in` (B) |
| **Sabitri Brata (Savitri Amavasya)** | ସାବିତ୍ରୀ ବ୍ରତ | **Fri, 4 Jun 2027** | Jyeshtha Amavasya. | `officeholidays.com` (B), `calendarodia.co.in` (B) |
| **Sital Sasthi** | ଶୀତଳଷଷ୍ଠୀ | **Thu, 10 Jun 2027** *(main wedding)* | Jyeshtha Shukla Shashthi (Sambalpur; multi-day ~8–10 Jun). | `bhaktiras.net` / `indiago.app` (C) |
| **Raja Parba (4 days)** | ରଜ ପର୍ବ | **Mon 14 – Thu 17 Jun 2027** | Pahili Raja: **Mon 14 Jun**; Raja Sankranti (Mithuna): **Tue 15 Jun**; Bhumi Dahana / Basi Raja: **Wed 16 Jun**; Vasumati Snana: **Thu 17 Jun**. | `incredibleodisha.in` (B/C), `calendarodia.co.in` (B) |
| **Snana Purnima** | ସ୍ନାନ ପୂର୍ଣ୍ଣିମା | **Fri, 18 Jun 2027** | Jyeshtha Purnima (Puri 108-pot bath → *Anasara*). | `bhaktiras.net` (C), `astronath.com` (C) |
| **Puri Rath Yatra** | ରଥଯାତ୍ରା (ଶ୍ରୀଗୁଣ୍ଡିଚା) | **Mon, 5 Jul 2027** | Ashadha Shukla Dwitiya. *(Hera Panchami ≈ Ashadha Shukla Shashthi ~9 Jul; confirm SJTA.)* | `calendarodia.co.in` (B), `purohitjan.com` (C) |
| **Bahuda Yatra** | ବାହୁଡ଼ା ଯାତ୍ରା | **Tue, 13 Jul 2027** | Ashadha Shukla Dashami. | `justkalinga.com` / `newslensodisha.com` (C) |
| **Suna Besha** | ସୁନାବେଶ | **Wed, 14 Jul 2027** | Ashadha Shukla Ekadashi. *(Adhara Pana ≈ Thu 15 Jul, Dwadashi — verify SJTA.)* | `justkalinga.com` / `astronath.com` (C) |
| **Niladri Bije** | ନୀଳାଦ୍ରି ବିଜେ | **Fri, 16 Jul 2027** | Ashadha Shukla Trayodashi (*Rasagola Divas*). | `justkalinga.com` / `caleind.com` (C) |
| **Rakhi / Gamha Purnima** | ଗହ୍ମା ପୂର୍ଣ୍ଣିମା / ରାକ୍ଷୀ | **Tue, 17 Aug 2027** | Shravana Purnima (Balabhadra Janma). | `samvat.in` (B) |
| **Janmashtami** | ଜନ୍ମାଷ୍ଟମୀ | **Wed, 25 Aug 2027** | Bhadrapada Krishna Ashtami. | `samvat.in` (B) |
| **Ganesh Chaturthi** | ଗଣେଶ ଚତୁର୍ଥୀ | **Sat, 4 Sep 2027** | Bhadrapada Shukla Chaturthi. | `samvat.in` (B) |
| **Nuakhai** | ନୂଆଖାଇ | **Sun, 5 Sep 2027** | Bhadrapada Shukla Panchami (Western Odisha harvest festival). | `calendarodia.co.in` (B), `gitachat.in` (C) |
| **Sunia** | ସୁନିଆଁ | **Sun, 12 Sep 2027** | Bhadrapada Shukla Dwadashi; resets Amli/Sal (`1434→1435`) & Puri Gajapati Anka. | `hindu-blog.com` / `odishacalendar.com` (C) |
| **Mahalaya** | ମହାଳୟା | **Wed, 29 Sep 2027** | Ashwin Amavasya. | `mypanchang.com` (B), `theodiacalendar.com` (B) |
| **Durga Puja / Dussehra** | ଦୁର୍ଗାପୂଜା / ଦଶହରା | **Thu 7 Oct (Ashtami) – Sun 10 Oct 2027 (Dashami)** | Shashthi: Tue 5 Oct; Saptami: Wed 6 Oct; Navami: Fri 8 / Sat 9 Oct *(same boundary nuance as Bengal)*. | `calendarodia.co.in` (B), `drikpanchang.com` (A) |
| **Kumar Purnima** | କୁମାର ପୂର୍ଣ୍ଣିମା | **Fri, 15 Oct 2027** | Ashwin Purnima. | `calendarodia.co.in` (B) |
| **Kali Puja / Diwali / Payashraddha / Badabadua Daka** | ଦୀପାବଳି / ପୟାଶ୍ରାଦ୍ଧ / ବଡ଼ବଡ଼ୁଆ ଡାକ | **Fri, 29 Oct 2027** *(Kali Puja night: Thu 28 Oct)* | *Kaunria Kathi* ancestral ritual at dusk on Diwali Amavasya. | `calendarodia.co.in` (B), `nimantranaa.in` (C) |
| **Kartik Purnima / Boita Bandana / Bali Yatra** | କାର୍ତ୍ତିକ ପୂର୍ଣ୍ଣିମା / ବୋଇତ ବନ୍ଦାଣ / ବାଲିଯାତ୍ରା | **Sun, 14 Nov 2027** *(Bali Yatra: 14–21 Nov)* | Cuttack Mahanadi riverfront fair. | `calendarodia.co.in` (B), `indiago.app` (C) |
| **Prathamastami** | ପ୍ରଥମାଷ୍ଟମୀ | **Sun, 21 Nov 2027** | Margasira Krishna Ashtami (eldest child blessing). | `odiapanjika.in` (B/C) |
| **Manabasa Gurubara** | ମାଣବସା ଗୁରୁବାର | **Thu 18 Nov, Thu 25 Nov, Thu 2 Dec, Thu 9 Dec 2027** | All 4 Thursdays of lunar Margasira (`18 Nov` = Margasira 2 per `nimantranaa.in`). *(One snippet listed start 25 Nov; verify 5th/first Thursday in Kohinoor!)* | `nimantranaa.in` / `theodiacalendar.com` (B/C) |
| **Dhanu Sankranti** | ଧନୁ ସଂକ୍ରାନ୍ତି | **Thu, 16 Dec 2027** | Start of Dhanu Muan month (`16:42 IST`). | `drikpanchang.com` (A), `mypanchang.com` (B) |

---

## 3. #10 Assamese Calendar 2027 (`অসমীয়া পঞ্জিকা / ভাস্কৰাব্দ ১৪৩৩–১৪৩৪`)

- **Native Name:** অসমীয়া পঞ্জিকা (Oxomiya Panjika) / ভাস্কৰাব্দ (Bhaskarabda) / অসমীয়া চন (Assamese San)
- **Calendar Type:** Sidereal solar months (*Saura Masa*, Kamarupa/Bengal ingress rule) + lunar *tithi*-based religious observances (also paired with *Saka* era in Assam govt circulars, e.g., `1949 SE`).
- **Reference City:** Guwahati, Assam — `26.1445°N, 91.7362°E` (IST, UTC+05:30).
- **Era Math:** Epoch **593/594 CE** (accession of Kamarupa King Kumar Bhaskara Varman; `wikipedia.org` (A)).
  - Before Bohag Bihu / `1 Bohag` 2027: `2027 − 594 = 1433 Bhaskarabda`
  - From `1 Bohag` (Thu, 15 Apr 2027) onward: `2027 − 593 = 1434 Bhaskarabda`
- **Kamarupa / Assam Sankranti Cutoff Rule:** Civil days run **sunrise-to-sunrise**; the day of Sankranti itself is the **last day (*Domahi*)** of the outgoing month (e.g., *Goru Bihu* on 14 Apr), and the **new solar month starts the next sunrise** (*Manuh Bihu* = `1 Bohag` on 15 Apr). If Sankranti occurs **after sunset**, *Punya Kaal* / main festival shifts to the **next sunrise** (e.g., Magh Bihu = 15 Jan 2027). Result matches WB Bisuddha Siddhanta month starts identically in 2027!
- **Flagged Discrepancy:** An `nrcpig.res.in` Assam circular referenced Tirubhav Tithi (2 Sep 2027) as `"15th Bhada 1434"`, whereas `1 Bhado 1434 = 18 Aug 2027` (`numoksha.in`) makes 2 Sep the **16th Bhado**! Likely either a 1-day Surya Siddhanta vs. Bisuddha Siddhanta shift (1 Bhado = 19 Aug) or an error in the circular. Flagged for verification against Assam printed *Kamarupa / Purna Chandra / Assam Directory Panjika* (not indexed online — **honest gap**).

### 3.1 All 12 Assamese Months — 1433 Tail (Dec 2026–Apr 2027) & Full 1434 (Apr 2027–Apr 2028)

*Verified via `numoksha.in` (B) — cross-checked against 2027 IST Sankrantis (`astrovachmi.com` (C)).*

| # | Assamese Script | Transliteration | Era | Start Date (Guwahati) | Weekday |
|---|---|---|---|---|---|
| 9 | পুহ | Puh | 1433 | 17 Dec 2026 *(boundary)* | Thu |
| 10 | মাঘ | Magh | 1433 | 15 Jan 2027 | Fri |
| 11 | ফাগুন | Phagun | 1433 | 14 Feb 2027 | Sun |
| 12 | চ'ত | Sot (Chot) | 1433 | 16 Mar 2027 | Tue |
| **1** | **ব'হাগ** | **Bohag** | **1434** | **15 Apr 2027** *(Goru Bihu: 14 Apr)* | **Thu** |
| 2 | জেঠ | Jeth | 1434 | 16 May 2027 | Sun |
| 3 | আহাৰ | Ahar | 1434 | 16 Jun 2027 | Wed |
| 4 | শাওণ | Xaon (Saon) | 1434 | 18 Jul 2027 | Sun |
| 5 | ভাদ | Bhado (Bhada) | 1434 | 18 Aug 2027 | Wed |
| 6 | আহিন | Ahin | 1434 | 18 Sep 2027 | Sat |
| 7 | কাতি | Kati | 1434 | 19 Oct 2027 | Tue |
| 8 | আঘোণ | Aghun (Aghon) | 1434 | 18 Nov 2027 | Thu |
| 9 | পুহ | Puh | 1434 | 17 Dec 2027 | Fri |
| 10 | মাঘ | Magh | 1434 | 16 Jan 2028 *(boundary)* | Sun |
| 11 | ফাগুন | Phagun | 1434 | 14 Feb 2028 *(boundary)* | Mon |
| 12 | চ'ত | Sot (Chot) | 1434 | 15 Mar 2028 *(boundary)* | Wed |

### 3.2 Major Assamese Festivals & Events (2027)

*Officially cross-checked against **Assam Govt GAD 2027 Holiday List (e-file No. 221561/445)** via `truehrsolutions.in` / `assamjobalerts.com` / `dailyhunt.in` (A/B).*

| Festival / Event | Assamese Script | 2027 Date & Weekday | Notes / Conflict | Source & Rank |
|---|---|---|---|---|
| **Magh Bihu (Bhogali Bihu)** | মাঘ বিহু (ভোগালী বিহু) | **Uruka: Thu, 14 Jan 2027**; **Magh Bihu: Fri, 15 Jan 2027** | **Conflict:** Some central/admin lists show restricted holiday on 14 Jan (ingress date); Assamese traditional panjika observes Bihu on **15 Jan** (Meji burning). | `caclubindia.com` (C), `astrospeaks.me` (C), `numoksha.in` (B) |
| **Saraswati Puja** | সৰস্বতী পূজা | **Thu, 11 Feb 2027** | Magha Shukla Panchami. | `drikpanchang.com` (A), `mypanchang.com` (B) |
| **Doul Utsav / Phakuwa** | দৌল উৎসৱ / ফাকুৱা | **Mon, 22 Mar 2027** *(Barpeta ≈ 21–24 Mar)* | Phalguna Purnima (Holi Tue 23 Mar). | `hrminfostore.in` / `breeziah.com` (C) |
| **Bohag Bihu / Rongali Bihu (7 Days)** | ব'হাগ বিহু / ৰঙালী বিহু (সাত বিহু) | **Wed, 14 Apr – Tue, 20 Apr 2027** *(Govt holidays: 14–16 Apr)* | Day 1 **Wed 14 Apr:** গৰু বিহু (*Goru Bihu*); Day 2 **Thu 15 Apr:** মানুহ বিহু (*Manuh Bihu*, New Year `1 Bohag 1434`); Day 3 **Fri 16 Apr:** গোসাঁই বিহু (*Gosain Bihu*); Days 4–7 (regional order varies): তাঁতৰ বিহু (*Tator*), নাঙলৰ বিহু (*Nangalar* / কুটুম *Kutum*), জীয়ৰী/চেনেহী বিহু (*Jiyori/Senehi*), চেৰা বিহু (*Sera Bihu*, **Tue 20 Apr**). | `wikipedia.org` (A), `indiatimes.com` (A/B), `indianhrm.com` (B) |
| **Baisagu** *(Bodo)* | বৈশাগু | **~Wed 14 – Fri 16 Apr 2027** | Concurrent with Bohag Bihu / Assamese New Year. | `officeholidays.com` (B) |
| **Buddha Purnima** | বুদ্ধ পূৰ্ণিমা | **Thu, 20 May 2027** | Assam govt holiday. | Assam GAD 2027 (A/B) |
| **Ambubachi Mela** | অম্বুবাচী মেলা | **Tue, 22 Jun – Sat, 26 Jun 2027** *(expected)* | Kamakhya Temple, Guwahati (*Pravritti* ≈ 22 Jun, *Nivritti* reopening ≈ 26 Jun; final temple trust timing announced in Jun 2027). | `maakamakhyamandir.org` / `maa-kamakhya.com` (B/C) |
| **Janmashtami** | জন্মাষ্টমী | **Wed, 25 Aug 2027** | Assam govt holiday. | Assam GAD 2027 (A/B) |
| **Srimanta Sankardeva Tirubhav Tithi** | শ্ৰীমন্ত শংকৰদেৱৰ তিৰোভাৱ তিথি | **Thu, 2 Sep 2027** | Bhadra Shukla Dwitiya (`11 Bhadra 1949 SE`; Assam govt holiday). *(Flag: `nrcpig.res.in` prints `15th Bhada 1434` vs. computed `16th Bhado`.)* | Assam GAD 2027 / `etvbharat.com` (A/B) |
| **Biswakarma Puja** | বিশ্বকৰ্মা পূজা | **Fri, 17 Sep 2027** | Kanya Sankranti (last day of Bhado). | `samvat.in` (B) |
| **Durga Puja** | দুৰ্গাপূজা | **Thu 7 Oct – Sat 9 Oct 2027** *(govt)*; **Bijoya Dashami: Sun 10 Oct 2027** | Saptami Wed 6 Oct; Ashtami Thu 7 Oct; Navami Sat 9 Oct (dual-day Oct 8/9 note). | Assam GAD 2027 (A/B) |
| **Srimanta Sankardeva Janmotsava** | শ্ৰীমন্ত শংকৰদেৱৰ জন্মোৎসৱ | **Sun, 10 Oct 2027** | Ashwin Shukla Dashami (coincides with Bijoya Dashami in 2027; Assam govt holiday). | Assam GAD 2027 (A/B) |
| **Lakshmi Puja** | লক্ষ্মী পূজা | **Fri, 15 Oct 2027** | Half-holiday from 13:00 in Assam govt offices/courts. | Assam GAD 2027 (A/B) |
| **Kati Bihu (Kongali Bihu)** | কাতি বিহু (কঙালী বিহু) | **Mon, 18 Oct 2027** | Last day (*Domahi*) of Ahin (`Tula Sankranti`). Assam govt holiday. | `visitindia.co` (C), `mypanchang.com` (B) |
| **Kali Puja / Diwali** | কালী পূজা / দীপাৱলী | **Thu, 28 Oct 2027** *(Assam govt holiday)* | Pan-India Diwali daylight Amavasya is Fri 29 Oct; Assam govt notifies **Thu 28 Oct** (Kali Puja night). | Assam GAD 2027 (A/B) |
| **Raas Mahotsava** | ৰাস মহোৎসৱ | **Sun, 14 Nov 2027** *(multi-day around Kartik Purnima)* | Majuli / Nalbari / Barpeta celebrations. | `thepalanquin.co.in` (C) |
| **Guru Nanak Jayanti** | গুৰু নানক জয়ন্তী | **Sun, 14 Nov 2027** | Assam govt holiday. | Assam GAD 2027 (A/B) |
| **Lachit Divas** | লাচিত দিৱস | **Wed, 24 Nov 2027** | Fixed full Assam state holiday. | Assam GAD 2027 (A/B) |
| **Asom Divas (Sukaphaa Divas)** | অসম দিৱস (চুকাফা দিৱস) | **Thu, 2 Dec 2027** | Fixed full Assam state holiday. | Assam GAD 2027 (A/B) |

---

## 4. #11 Punjabi / Nanakshahi Calendar 2027 (`ਨਾਨਕਸ਼ਾਹੀ ਕੈਲੰਡਰ / ਸੰਮਤ ੫੫੮–੫੫੯`)

- **Native Name:** ਨਾਨਕਸ਼ਾਹੀ ਕੈਲੰਡਰ (Nanakshahi Calendar) / ਸੰਮਤ ੫੫੮–੫੫੯ (Samvat 558–559); traditional **Bikrami Samvat** `ਬਿਕ੍ਰਮੀ ਸੰਮਤ 2083–2084`
- **Reference City:** Amritsar, Punjab (Sri Harmandir Sahib / SGPC) — `31.6340°N, 74.8723°E` (IST, UTC+05:30).
- **Era Math:**
  - **Nanakshahi:** Epoch **1469 CE** (birth of Sri Guru Nanak Dev Ji). Before Chet 1 (Mar 2027): `2027 − 1469 = 558`; from Chet 1 onward: `2027 − 1468 = 559`.
  - **Bikrami Samvat (Lunar *Chaitra Shukla Pratipada*):** **2083 → 2084** on **Wed, 7 Apr 2027** (`samvat.in` (B); Ugadi/Gudi Padwa day). *(Note: Punjabi **solar** Bikrami starts 1 Vaisakh / 14 Apr 2027 or 1 Chet / 15 Mar 2027 depending on regional usage.)*

### 4.1 Original 2003 (Mool) vs. Amended 2010 (SGPC) Nanakshahi

| Dimension | Original 2003 "Mool" Nanakshahi (Pal Singh Purewal) | Amended 2010 SGPC Nanakshahi |
|---|---|---|
| **Type** | **Fixed tropical solar** anchored to Gregorian dates | **Hybrid sidereal solar (Sangrands) + Bikrami lunar (Gurpurabs)** |
| **Month Lengths** | First 5 (Chet–Sawan) = **31 d**; next 6 (Bhadon–Magh) = **30 d**; Phagun = **30 d** (normal) / **31 d** (leap year: **2028!** → `559 Phagun = 31 d`) | Sidereal *Sankranti*-driven (moves ±1–2 days year to year) |
| **Chet 1 (New Year 559)** | **Sun, 14 Mar 2027** (always 14 Mar) | **Mon, 15 Mar 2027** (Meena Sankranti 06:49 IST) |
| **Key Gurpurabs** | Fixed solar dates (except Hola Mohalla, Bandi Chhor Divas, Guru Nanak Prakash Purab — lunar!) | Reverted Guru Gobind Singh Prakash, Guru Arjan Dev Shaheedi, Guru Tegh Bahadur Shaheedi, Guru Granth Sahib Pehla Prakash, etc. back to **Bikrami lunar *tithis*** |
| **Adopters** | PSGPC (Pakistan), diaspora Gurdwaras, *Mool Nanakshahi* advocates | SGPC (Amritsar), majority of Gurdwaras in Punjab/India |

### 4.2 All 12 Nanakshahi Months & Sangrands — 2003 Fixed vs. 2010 SGPC (Dec 2026–Mar 2028)

*Source notes: 2003 dates verified via `purewal.biz` (A), `wikipedia.org` (A), Python leap-year sum (`31×5 + 30×6 + 31 = 366 d`, ending 13 Mar 2028 → `1 Chet 560 = 14 Mar 2028`). 2010 SGPC dates verified via `haryanacalendar.in` (B, for 558), `gursikhsatthmedia.org` (B, for 559), `punjabicalendar.in` (B), cross-checked against IST Sankrantis.*

| # | Gurmukhi | Transliteration | Era | 2003 Fixed (Start – End, Days) | 2010 SGPC / Bikrami Sangrand (Weekday) |
|---|---|---|---|---|---|
| 10 | ਪੋਹ | Poh | 558 | Mon 14 Dec 2026 – Tue 12 Jan 2027 (30) | **Wed, 16 Dec 2026** *(boundary)* |
| 11 | ਮਾਘ | Magh | 558 | Wed 13 Jan 2027 – Thu 11 Feb 2027 (30) | **Thu, 14 Jan 2027** |
| 12 | ਫੱਗਣ | Phagun | 558 | Fri 12 Feb 2027 – Sat 13 Mar 2027 (30) | **Sat, 13 Feb 2027** |
| **1** | **ਚੇਤ** | **Chet** | **559** | **Sun 14 Mar 2027 – Tue 13 Apr 2027 (31)** | **Mon, 15 Mar 2027** |
| 2 | ਵੈਸਾਖ | Vaisakh | 559 | Wed 14 Apr 2027 – Fri 14 May 2027 (31) | **Wed, 14 Apr 2027** |
| 3 | ਜੇਠ | Jeth | 559 | Sat 15 May 2027 – Mon 14 Jun 2027 (31) | **Sat, 15 May 2027** *(⚠️ flag below)* |
| 4 | ਹਾੜ੍ਹ | Harh | 559 | Tue 15 Jun 2027 – Thu 15 Jul 2027 (31) | **Tue, 15 Jun 2027** |
| 5 | ਸਾਵਣ | Sawan | 559 | Fri 16 Jul 2027 – Sun 15 Aug 2027 (31) | **Sat, 17 Jul 2027** |
| 6 | ਭਾਦੋਂ | Bhadon | 559 | Mon 16 Aug 2027 – Tue 14 Sep 2027 (30) | **Tue, 17 Aug 2027** |
| 7 | ਅੱਸੂ | Assu | 559 | Wed 15 Sep 2027 – Thu 14 Oct 2027 (30) | **Fri, 17 Sep 2027** |
| 8 | ਕੱਤਕ | Katak | 559 | Fri 15 Oct 2027 – Sat 13 Nov 2027 (30) | **Mon, 18 Oct 2027** |
| 9 | ਮੱਘਰ | Maghar | 559 | Sun 14 Nov 2027 – Mon 13 Dec 2027 (30) | **Wed, 17 Nov 2027** |
| 10 | ਪੋਹ | Poh | 559 | Tue 14 Dec 2027 – Wed 12 Jan 2028 (30) | **Thu, 16 Dec 2027** |
| 11 | ਮਾਘ | Magh | 559 | Thu 13 Jan 2028 – Fri 11 Feb 2028 (30) | **Sat, 15 Jan 2028** *(boundary)* |
| 12 | ਫੱਗਣ | Phagun | 559 | Sat 12 Feb 2028 – Mon 13 Mar 2028 (**31**, leap) | **Sun, 13 Feb 2028** *(boundary)* |

> **⚠️ Source-Error Flag:** A single subpage of `gursikhsatthmedia.org` wrote `"Sangrand Jeth: 12 May 2027"`, contradicting the same site's own main 559 table (`15 May 2027`) and astronomical Vrishabha Sankranti (`Sat 15 May 2027, 12:19 IST`). **Use Sat, 15 May 2027.**

### 4.3 Major Sikh & Punjabi Festivals (2027 — Side-by-Side 2003 vs. 2010 SGPC)

| Festival / Gurpurab | Gurmukhi | Original 2003 Mool | Amended 2010 SGPC / Lunar | Notes / Conflict | Source & Rank |
|---|---|---|---|---|---|
| **Guru Gobind Singh Ji Prakash Purab** *(Dec 2026 / Jan 2027 / Jan 2028)* | ਗੁਰੂ ਗੋਬਿੰਦ ਸਿੰਘ ਜੀ ਪ੍ਰਕਾਸ਼ ਪੁਰਬ | **Tue, 5 Jan 2027** (`23 Poh 558`); **Wed, 5 Jan 2028** (`23 Poh 559`). *(Dec 2026: **NONE**.)* | **Fri, 15 Jan 2027** (`Poh Sudi 7` = `2 Magh 558`); **Tue, 4 Jan 2028** *(2028 lunar)*. *(Dec 2026 & Dec 2027: **NONE**.)* | **10-day split in Jan 2027!** 2027 marks 360th Prakash Purab. Note: SGPC's Poh Sangrand (16 Dec 2027) puts Mool `5 Jan 2028` at `21 Poh 559`. | `purewal.biz` (A), `astroapp.in` (B), `publicholidays.in` (B), `desimonthdatetoday.net` (B) |
| **Lohri** | ਲੋਹੜੀ | **Wed, 13 Jan 2027** | **Wed, 13 Jan 2027** *(eve of Makara)* | **Minor flag:** A few Panchang sites list Thu 14 Jan (eve of Jan 15 Makar observance). | `divinetalk.in` / `ayozan.com` (B/C) |
| **Maghi (Mela Maghi)** | ਮਾਘੀ | **Thu, 14 Jan 2027** *(vs. 2003 `1 Magh = 13 Jan`)* | **Thu, 14 Jan 2027** (`1 Magh 558`) | Muktsar Mela Maghi. Note: WB/Assam Makar observance is Fri 15 Jan. | `haryanacalendar.in` (B), `ayozan.com` (B/C) |
| **Basant Panchami** | ਬਸੰਤ ਪੰਚਮੀ | *(Hindu/seasonal)* | **Thu, 11 Feb 2027** | Magha Shukla Panchami. | `samvat.in` (B) |
| **Guru Ravidas Jayanti** | ਗੁਰੂ ਰਵਿਦਾਸ ਜਯੰਤੀ | *(lunar)* | **Sat, 20 Feb 2027** | Magha Purnima (Punjab govt holiday). | `publicholidays.in` (B) |
| **Maha Shivaratri** | ਮਹਾਸ਼ਿਵਰਾਤਰੀ | *(Hindu/lunar)* | **Sat, 6 Mar 2027** | Phalguna Krishna Chaturdashi. | `theodiacalendar.com` (B) |
| **Chet 1 / Sikh New Year 559** | ਨਵਾਂ ਸਾਲ (1 ਚੇਤ 559) | **Sun, 14 Mar 2027** | **Mon, 15 Mar 2027** | **1-day split** (fixed tropical vs. sidereal Meena Sankranti). | `wikipedia.org` (A), `punjabicalendar.in` (B) |
| **Hola Mohalla** | ਹੋਲਾ ਮਹੱਲਾ | **Tue 23 – Thu 25 Mar 2027** *(lunar)* | **Tue 23 – Thu 25 Mar 2027** *(Anandpur Sahib)* | Follows Holika Dahan (Mon 22 Mar). | `holikabhai.co.in` / `ayozan.com` (C) |
| **Bikrami Samvat 2084** | ਬਿਕ੍ਰਮੀ ਸੰਮਤ 2084 | *(N/A)* | **Wed, 7 Apr 2027** *(lunar Chaitra Shukla 1)* | Pan-Indian lunar Samvat rollover. | `samvat.in` (B) |
| **Vaisakhi / Khalsa Sajna Divas** | ਵੈਸਾਖੀ / ਖ਼ਾਲਸਾ ਸਾਜਨਾ ਦਿਵਸ | **Wed, 14 Apr 2027** (`1 Vaisakh 559`) | **Wed, 14 Apr 2027** (`1 Vaisakh 559`) | **Full agreement in 2027!** | `gursikhsatthmedia.org` (B), `punjabicalendar.in` (B) |
| **Guru Arjan Dev Ji Shaheedi Purab** | ਗੁਰੂ ਅਰਜਨ ਦੇਵ ਜੀ ਸ਼ਹੀਦੀ ਪੁਰਬ | **Wed, 16 Jun 2027** (`2 Harh 559`) | **Tue, 8 Jun 2027** (`Jeth Sudi 4` lunar) — **⚠️ conflict: `gursikhsatthmedia` prints Fri 18 Jun (`4 Harh 559`)!** | **3-way conflict flagged!** Verify SGPC's official printed 559 Jantri (`Jeth Sudi 4` = 8 Jun 2027 per `myzodiaq.in`/`swarnsiddhi.com`!). | `purewal.biz` / `holidaycalendar.io` (A/B), `myzodiaq.in` (B), `gursikhsatthmedia.org` (B) |
| **Rakhi (Raksha Bandhan)** | ਰੱਖੜੀ | *(Hindu/cultural)* | **Tue, 17 Aug 2027** | Shravana Purnima. | `samvat.in` (B) |
| **Pehla Prakash Sri Guru Granth Sahib Ji** | ਪਹਿਲਾ ਪ੍ਰਕਾਸ਼ ਸ੍ਰੀ ਗੁਰੂ ਗ੍ਰੰਥ ਸਾਹਿਬ ਜੀ | **Wed, 1 Sep 2027** (`17 Bhadon 559`) | **Wed, 1 Sep 2027** (`Bhadon Sudi 1` lunar) | **2027 coincidence: exact match!** (Both systems land on **1 Sep 2027**!) | `khalsaspirit.com` (B), `dharmasthan.in` (B), `alfaazo.com` (C) |
| **Bandi Chhor Divas / Diwali** | ਬੰਦੀ ਛੋੜ ਦਿਵਸ / ਦੀਵਾਲੀ | **Fri, 29 Oct 2027** *(lunar)* | **Fri, 29 Oct 2027** *(lunar)* | Both systems keep Bandi Chhor Divas on Diwali Amavasya. | `ayozan.com` / `mypanchang.app` (B) |
| **Guru Nanak Dev Ji Gurpurab** | ਗੁਰੂ ਨਾਨਕ ਦੇਵ ਜੀ ਗੁਰਪੁਰਬ | **Sun, 14 Nov 2027** *(Katak Puranmashi)* | **Sun, 14 Nov 2027** *(Katak Puranmashi)* | Note: Both 2003 (as amended in 2003 itself? No, `wikipedia` notes 2003 kept Katak Puranmashi!) and 2010 follow full moon! | `indiabonds.com` (B), Assam GAD 2027 (A/B) |
| **Guru Tegh Bahadur Ji Shaheedi Purab** | ਗੁਰੂ ਤੇਗ਼ ਬਹਾਦਰ ਜੀ ਸ਼ਹੀਦੀ ਪੁਰਬ | **Wed, 24 Nov 2027** (`11 Maghar` fixed Gregorian) | **Fri, 3 Dec 2027** (`Maghar Sudi 5` lunar) | **9-day split!** Widely observed publicly in India on fixed 24 Nov. | `calendardate.com` (B), `samvat.in` (B) |
| **Sahibzade Shaheedi Jor Mela** *(Poh)* | ਸ਼ਹੀਦੀ ਜੋੜ ਮੇਲਾ / ਛੋਟੇ ਤੇ ਵੱਡੇ ਸਾਹਿਬਜ਼ਾਦੇ | **6 Poh:** Sun 19 Dec *(Anandpur)*; **8 Poh:** Tue 21 Dec *(Chamkaur)*; **13 Poh:** Sun 26 Dec *(Sirhind / Veer Bal Diwas)* | **6 Poh:** Tue 21 Dec; **8 Poh:** Thu 23 Dec; **13 Poh:** Tue 28 Dec (`1 Poh 559 = 16 Dec`!) — *civil Jor Mela listed 26–28 Dec 2027* | **2-day Poh offset proven mathematically!** Some sites misattribute `21/23/28 Dec` to "2003 fixed" because `1 Poh` moved from 14 Dec (2003) → 16 Dec (2010 SGPC). | `purewal.biz` (A), `gursikhsatthmedia.org` (B), `punjabicalendar.in` (B), Python verified |

---

## 5. Honest Gaps & Items Requiring Primary Almanac Print Check

1. **Printed WB *Gupta Press* / *P.M. Bagchi* (Surya Siddhanta) 1433–1434:** Complete month-by-month start dates and exact Durga Puja *Sandhi Puja* / *Navami* minute windows are **not** indexed verbatim online; obtain physical 1434 editions before finalizing Surya Siddhanta vs. Drik day splits.
2. **Bangladesh Bangla Academy 2027 Official Circular:** Month tables above are deterministically verified from the 2019 statutory rule (and verified for Ekushey 21 Feb & Pohela Boishakh 14 Apr), **except** whether BD officially observes Rabindra Jayanti on **8 May** (`25 Boishakh`) vs. **9 May** (merged on Indian sites).
3. **Printed Odia *Kohinoor* / *Biraja* / *Radharaman* Panjikas (1434–1435):** Not published verbatim online. Also confirm via **SJTA Puri**: (a) Dibyasingha Deba's exact **Anka** number for Sunia 12 Sep 2027 (search says **72nd**; verify against Anka digit-6 skip rule), (b) exact **Hera Panchami** & **Adhara Pana** timings, and (c) **Manabasa Gurubara** count (4 Thursdays: 18 Nov – 9 Dec vs. alternative panji listing starting 25 Nov).
4. **Printed Assamese Panjika (Bhaskarabda 1433–1434):** Verify the 1-day `"15th Bhada"` (`nrcpig.res.in`) vs. `"16th Bhado"` (`numoksha.in`) offset on 2 Sep 2027 and final Kamakhya Temple Trust **Ambubachi Mela 2027** *Pravritti/Nivritti* times.
5. **Official SGPC Printed Jantri Samvat 559 (2027–2028):** Not yet indexed directly from `sgpc.net`. Verify the **3-way conflict** on **Guru Arjan Dev Ji Shaheedi Purab 2027** (`8 Jun` lunar `Jeth Sudi 4` vs. `16 Jun` Mool vs. `18 Jun` `gursikhsatthmedia.org` `4 Harh`) and confirm **Sahibzade** civil Jantri dates.
6. **Non-2027 Checks:** Dec 2026 & Jan 2028 Sankranti exact minutes (except Dec 2027 Dhanu 16:42 & Jan 2028 Makara 03:17) were not fetched; day-level starts are verified via `mypanchang.com`, `haryanacalendar.in`, and `numoksha.in`.

---

*Report complete. No files in `d:\Calendar` were modified.*
