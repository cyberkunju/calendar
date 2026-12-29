# India Calendar 2027 — Batch 5 Research: Himalayan & Northeast Calendars

> **Prepared:** 2026-12-29  
> **Scope:** Full calendar year **2027** (plus **Dec 2026** and **Jan–Apr 2028** boundary transitions) for 7 Himalayan, Eastern Tribal, and Northeast Indian calendars.  
> **Verification Protocol:** Every Gregorian weekday was independently verified programmatically via Python `datetime.date`. Calendar arithmetic (BS month sums, Tibetan Phugpa 384-day year sum, Amanta lunar spans) was verified for gap-free continuity. No date was invented; unverified, village-decided, provisional, and conflicting dates are explicitly tagged.  
> **Source URL Note:** Search returned Google Vertex redirect links resolving to the named source domains. Both the canonical source name/domain and exact search-returned URLs are cited.

---

## Source Reliability Ranking Key

| Rank | Definition | Examples in This Report |
| :--- | :--- | :--- |
| **A** | Official government gazettes/notifications, primary astronomical/monastic calendar bodies, official tourism/university portals | Govt of Sikkim (`Notification No. 07/Home/2026` / `sikkim.gov.in`), Govt of Manipur GAD (`manipur.gov.in`), Govt of Assam GAD, Govt of Tripura, Men-Tsee-Khang Phugpa (`tibetancalendar.org`), `cus.ac.in`, `manipurtourism.gov.in`, `mygov.in` |
| **B** | Established Panchang/almanac portals, scholarly/cultural archives, encyclopedic references, regional media reporting official dates | `drikpanchang.com`, `mypanchang.com`, `samvat.in`, `mandalaatlas.org`, `zangli.org`, `wikipedia.org`, `wikibooks.org`, `e-pao.net`, `banglapedia.org`, `englishnepalidate.com`, `nepalicalendar.com`, `ramropatro.com`, `trisambat.com`, `bhitta.app`, `aajapatro.com`, `saralpatro.com`, `eastmojo.com`, `indiatodayne.in`, `assamtribune.com`, `sentinelassam.com`, `tripurainfo.com`, `boroktimes.com`, `centreforcontemporaryfolklore.org`, `e-jecoenv.org`, `daricha.org`, `aiswacs.org`, `manipuricalendar.in`, `bodopedia.com`, `kokborokedu.in`, `bhartiyaheritage.org`, `wesantal.org`, `tripura.org.in`, `sikkimexpress.com`, `voiceofsikkim.com` |
| **C** | Secondary holiday aggregators, HR/payroll mirrors of gazettes, travel blogs, YouTube/Quora/WordPress/app listings (used only to cross-check or flagged explicitly) | `savi3hr.in`, `labourcodes360.com`, `offdays.io`, `mylabourcodes.com`, `complianceage.com`, `comply4hr.com`, `comply360.in`, `instapdf.in`, `yatrigo.com`, `qppstudio.net`, `officeholidays.com`, `timeanddate.com`, `indiago.app`, `lokoon.com`, `dharmatool.com`, `dharmayana.in`, `bhaktibharat.com`, `bhaktiras.net`, `vedicgods.com`, `meromiti.com`, `nepcalendar.com`, `nepalidate.today`, `nepalhrm.com`, `calendarnepali.com`, `vedicmarga.com`, `tithipatra.com`, `careerkyt.com`, `nakhatra.com`, `goreto.edu.np`, `ju-lehadventure.com`, `tibetanevents.com`, `kechara.com`, `dalailama.ca`, `masteranylanguage.com`, `lovable.app`, `gosikkimtours.com`, `breeziah.com`, `hyring.com`, `factohr.com`, `nkonehrsolutions.com`, `getsleet.cloud`, `teamleaseregtech.com`, `truehrsolutions.in`, `bohikitap.in`, `khabardarjeeling.in`, `insightnenews.in`, `tripurastarnews.com`, `tripuramail.com`, `hindufestivalhub.com`, `hindutone.com`, `nakshtratak.com`, `odiapanjika.in`, `wbcalendar.co.in`, `calendarific.com`, `testbook.com`, `wixsite.com`, `suvidhaapki.com`, `bluesilktravel.com` |

## Honesty & Status Tags

- `[VERIFIED]` — Supported by Rank A/B source(s) or multi-source agreement with exact astronomical/gazette backing.
- `[PROVISIONAL]` — Calculated astronomically or mirrored from HR gazette aggregators; pending direct inspection of official PDF gazette / Panchanga Nirnayak Bikash Samiti BS 2084 book.
- `[CONFLICT]` — Two or more sources disagree materially; both values are preserved and explained.
- `[COMMUNITY/VILLAGE-DECIDED]` — No single fixed pan-regional date; each village/priest/committee announces annually.
- `[FIXED-SOLAR]` — Fixed Gregorian date every year.
- `[UNVERIFIED]` — Insufficient reliable primary evidence found; left blank rather than guessed.

---

## Executive Summary & Major Cross-Calendar Conflicts

| # | Calendar | Era / Year in 2027 | Type | Verified Month Starts | Major Conflicts / Gotchas Found |
| :-: | :--- | :--- | :--- | :--- | :--- |
| 13 | **Manipuri (Meitei)** | Maliyapham Palcha Kumshing (MPK) **3424–3425** *(conflict: 3425–3426 also cited)* | Lunar / Lunisolar (Imphal, IST) | 12 (aligned to Amanta lunar cycle; **no** leap month in 2027) | MPK formula `CE+1397` yields **3424** for 2027, yet Manipuri 2027 calendars cite **3425** (and some **3425–3426**); **Sajibu Cheiraoba** lunar Apr 7 vs solar Apr 14–15; **Kang** Jul 5 (`Dwitiya` tithi starts 04:51 IST Jul 5 — same day as `Ingen 1`!). |
| 14 | **Nepali (Bikram Sambat)** | **BS 2083–2084** (Baisakh 1, 2084 = Wed Apr 14, 2027) | Solar sidereal (Sikkim/Darjeeling IST +05:30 vs Nepal NPT +05:45) | 16 boundary months (Poush 2083–Chaitra 2084) | **BS 2084 total days = 365 vs 366!** `Shrawan` = 31 vs 32 days shifts every month from Bhadra 2084 through Baisakh 2085 by 1 day (`bhitta.app` internally contradicts itself); **15-min IST/NPT offset** can shift Sankranti & tithi-sunrise rules; **Gyalpo Lhosar** is **Mar 9, 2027** in Nepal vs Tibetan Phugpa **Losar Feb 7, 2027** (1-month gap due to leap month!); **Tamu Lhosar** Dec 30 (Sikkim) vs Dec 31 (Nepal, 15 Poush 2084). |
| 20 | **Santali** | No single universal numeric era | Seasonal / Lunisolar (*Chando*; leap month *Sarcha Chando*) | 12 *Chando* (village/regionally mapped) | **Sohrae** split: Santal Parganas/Dumka (**mid-Jan 2027**, main day ~Tue Jan 12) vs Odisha/WB/other Jharkhand (**late Oct 2027**, ~Sat Oct 30 post-Diwali); **Baha Parab**, **Erok Sim**, **Haria Sim**, **Janthar** are **village-decided** (`Naeke`/sacred grove). |
| 22 | **Tibetan / Ladakhi** | **Year 2154** — Female Fire Sheep (*Me Mo Lug*) | Lunisolar (Phugpa primary; Tsurphu variant) | **13 Phugpa months** (incl. **Leap 2nd Month** Mar 9–Apr 6, 2027 = **384 days**!) | **2027 HAS AN INTERCALARY LEAP 2ND MONTH** (*zla-shol*), pushing Saga Dawa to **Jun 18, 2027**; **Ladakhi Losar** is on 1st day of **11th Tibetan month** → **Dec 9, 2026** AND **Dec 28, 2027** (NOT Feb 7, 2027!); **Tsurphu 2027** exact leap-month placement/dates **not independently published** in search results; Nepal **Gyalpo Lhosar** falls on **Mar 9, 2027** (start of Phugpa Leap 2nd month!). |
| 23 | **Tripuri / Kokborok** | **Tring / Tripurabda 1436–1437** *(and Dec 22, 2027 → 1438 in Tring movement!)* | Solar (*Tripurabda* = CE−590) + revival *Tring* | 12 (*Bangabda*-parallel traditional **and** modern Kokborok `Tal*` neologisms) | **Huge New Year split:** Historical `Tripurabda` starts mid-April (`1 Baisakh` = Apr 14, 2027 → **T.E. 1437**, 3 yrs ahead of Bangabda 1434); modern TTAADC **Tring Festival** starts **Dec 22** (Dec 22, 2026 welcomed **T.E. 1437**, Dec 22, 2027 → **T.E. 1438**); **Ashokastami 2027** erroneous `Mar 16` (`Phalguna`) in secondary blogs vs true **`Apr 14, 2027`** (`Chaitra Shukla Ashtami`). |
| 26 | **Bodo** | No separate numeric era; tracks Assamese *Bhaskarabda*/solar cycle | Solar (Assamese-aligned) + lunar/community rituals | 12 (`Maghw`..`Push` / Assamese cognates) | **Kherai** and **Garja** have **no fixed single pan-Bodo date** (community/Bathou-committee decided); **Gwthar Bathou San** follows "2nd Tuesday of Magh" → **Tue Jan 26, 2027** (coinciding with Republic Day!). |
| 30 | **Lepcha (Rong)** | No verified standardized numeric era year | Agroecological lunar (*Lavo* — flora/fauna/crop cues) | 12 *Lavo* (`Kurnit`..`Maar`) | **Namsoong / Nambun** aligns with **Losoong** (1st day of 11th Tibetan month): **Dec 9–14, 2026** AND **Dec 28, 2027–Jan 1, 2028** (Sikkim govt); traditional **Muk Zek Ding**, **Lyang**, **Chu Rum Faat** are ecological/shaman-led (`Boongthing`/`Mun`), NOT fixed Gregorian dates (only **Tendong Lho Rum Faat** is fixed **Aug 8**). |

---

## 1. #13 Manipuri (Meitei) Calendar 2027

### System, Reference & Era Metadata
- **Region / Reference Point:** Manipur (Imphal, IST UTC+05:30).
- **Calendar System:** Traditional **Meitei / Manipuri lunar calendar** (*Kangleipak calendar*). Months end on the new moon (parallel to the pan-Indian **Amanta** reckoning) with 12 lunar months (*Thaa*) per ordinary year; New Year begins on the 1st lunar day (*Nongma Panba*) of **Sajibu**. Sources: [Wikipedia — Meitei calendar](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHIFBNBhHf_zP1No3iB_XohQJjbgrSZyscGfgTrsmiaKzQVtbuNA_QctXmVhCTUsC9BAW2Er5ZfLGKrr799VoFVucazR_PhGwXTU4Sqkk1BLEr-A52bJOX5rParSyUjdkJxA==) (B), [Wikipedia — Meitei calendar formula](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQH--Pwu5DSJ1zwtdmjKYMH3JuRr11GeQtEVI-Jmh12ERaoZKzkQXTO9gwrWiaXddhelML1j4RvsF02IpXn1-fxXnNcaHdQUsHHos_664lagzBYdXnmAAHUVXv1aHPOIQZlp7Dg=) (B).
- **Scripts:** **Meitei Mayek** (indigenous) + **Bengali script** (widely retained in printed *panjikas* since the 18th century) + Latin transliteration. Source: [e-pao.net](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFe2bHZDYxArZJKygEuynAZIKXdyuLX45khtnppAbav_sekYXOxluvHozpQl3Judz8ycfnpiwH01dMdas6WQunDbdBlLn6xtQG10CL8Dn9V0YofQpQ7RDXTBCFEy5aOSnovq5rH1HrQDfLlb5jB2-lUhonVdMdpYeFK-jY2Ootn1yaTQudh46MYxSjwlLOcRZlwU4QkxmGNGPPgsgGFK4S6NDdv-J8oaF32g2gYT2l5Z3yN7_BxEVICCOwQgC9zEXAdSvPvdu8iMUYM_VAXSkfE6g==) (B).
- **Era — `[CONFLICT]` Maliyapham Palcha Kumshing (MPK):**
  - Wikipedia states Emperor Maliyapham Palcha introduced the era in **1397 BCE**, giving the formula `MPK ≈ CE + 1397` → **3424** for 2027 (3423–3424).
  - Contemporary Manipuri calendars (e.g., *Singjamei 360 Calendar 2027*, released late 2026) label 2027 **Maliyapham Palcha Kumsing 3425** (reflecting inclusive/1398 BCE-offset counting; some sources show **3425–3426** spanning 2027–2028). Sources: [YouTube — Singjamei 360 Calendar 2027](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGyMZ6UUues1DWY8PrW-M_E7X-9z9KkqsxhAI5T9h73nkVj-KadN-TM-OpATjAeHBSGLcYEcbraDLpuowqEBlXqnKyLCVquK6dqJwm64wBEhUnO9oTdzT4hkFVeVsfLyMY=) (C), [Wikipedia](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQH--Pwu5DSJ1zwtdmjKYMH3JuRr11GeQtEVI-Jmh12ERaoZKzkQXTO9gwrWiaXddhelML1j4RvsF02IpXn1-fxXnNcaHdQUsHHos_664lagzBYdXnmAAHUVXv1aHPOIQZlp7Dg=) (B).
  - **Also check Chandrabda:** No 2027 Chandrabda number was independently confirmed in search results (`[UNVERIFIED]`; note Bengali/Manipur *Chandrabda* historically differs from MPK — verify locally before publishing in UI).
- **Intercalary / Leap Month in 2027:** None confirmed in the Amanta lunar year **Chaitra 2084 → Phalguna 2084** (2026 had *Adhika Jyeshtha*; 2027 aligns cleanly 1:1 across 12 lunar months — note Tibetan Phugpa differs by adding a Leap 2nd month!).

### All 12 Manipuri Months & 2027 Start Dates (Amanta-Aligned; Verify Printed Imphal Panjika)

> **Important Honesty Note:** Official Govt of Manipur digital tables publish festival holidays, not a 12-row lunar-month start JSON. Every 2027 start date below is cross-anchored to **Drik Panchang Amanta lunar month starts** (`Shukla Pratipada`, Rank B) AND confirmed against **Manipur Govt 2027 festival dates** (notice: `Wakching 12` = Jan 19, `Wakching 13` = Jan 20, `Lamta 15` = Mar 22, `Sajibu 1` = Apr 7, `Ingen 1/2` = Jul 5, `Langban 11` = Sep 11, `Mera 1` = Oct 1, `Mera 15` = Oct 15, `Hiyangei 2` = Oct 31 — exact match on **9 of 9** anchors!). Marked `[PROVISIONAL — AMANTA-ALIGNED]` pending a printed 2027 Imphal *panjika* scan.

| # | Romanized (Alt) | Meitei Mayek | Bengali Script | 2027 Start Date (Weekday) | Amanta Equivalent | Status & Source |
| :-: | :--- | :--- | :--- | :--- | :--- | :--- |
| 10 | **Wakching** | ꯋꯥꯛꯆꯤꯡ | ৱাকচিং | **Fri, Jan 8, 2027** *(MPK prior yr)* | Pausha (Amanta) | `[PROVISIONAL]` [samvat.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQF33PFxHq331R8IE7XT0dX66l-5wWrOFA5K9YcVvzX3MP562zLKL98SFI4j8sk2qPEMfTo8BtQURtFmYtguZk5D-6XpqsZXtqUyLB2yyKnXIxBJYQdWxOj1WBk=) (B) |
| 11 | **Fairen** *(Phairen / Failel)* | ꯐꯥꯢꯔꯦꯟ | ফাইরেন | **Sun, Feb 7, 2027** *(MPK prior yr)* | Magha (Amanta) | `[PROVISIONAL]` [mypanchang.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQG4oVOjw3qChSoErwWmXe4dbcwV-iqp5esliMGwsJr-gal6IjHQyqPSRAs56x905iL10kQ4tbSpadMTcscp3OKe81epA9Mly0_ccRqRsUXwsLfsVcFp0XChL29rxGZ5IfH2Mwl9txHFSB5yaQg=) (B) |
| 12 | **Lamta** | ꯂꯝꯇꯥ | লমতা | **Tue, Mar 9, 2027** *(MPK prior yr)* | Phalguna (Amanta) | `[PROVISIONAL]` [samvat.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEoyQ_xuzlt-xpVCALJbm3ts8Uoks6lSgtmOAeRq5lNgtt9ylHZOXViuktkcSgi2kxe_pD5JOKvgzWyO9bIQ7La2yC42vSGUFzyiV3QPz12UmGHNvnOpisMECE4g==) (B) |
| 1 | **Sajibu** *(Sachifu)* | ꯁꯖꯤꯕꯨ | সজিবু / সচিফু | **Wed, Apr 7, 2027** *(New Year!)* | Chaitra (Amanta) | `[VERIFIED]` Manipur Govt Cheiraoba [savi3hr.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFJMJSMYTwk8W1ow_wO9Ax4CDbw7Eh9VWO9LqvZ2sZPmqM8e2mx8mbvDhxqqsorW0Ia9hw5f7OZuQSpjdwJYZbQCmrdimk-P2YXAzfRdTCWTS2uytCCjPllKY4=) (C) + [mypanchang.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQG4oVOjw3qChSoErwWmXe4dbcwV-iqp5esliMGwsJr-gal6IjHQyqPSRAs56x905iL10kQ4tbSpadMTcscp3OKe81epA9Mly0_ccRqRsUXwsLfsVcFp0XChL29rxGZ5IfH2Mwl9txHFSB5yaQg=) (B) |
| 2 | **Kalen** *(Kaalen / Kalel)* | ꯀꯥꯂꯦꯟ | কালেন | **Fri, May 7, 2027** | Vaisakha (Amanta) | `[PROVISIONAL]` [hindutone.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQG_Vu2deHaeWntwdFjHI97UYqUEEpDwUxnexuu4fsK08TbH2QhEABKuDgdoTB9HFI49avImkWtfgLGIipwXVuxDpUU0iygVudR_Jrmyacr4d_RmxbIHnKOxtsVLaGPEPFxzWfcSdwWSzxamaIoJs8JFaS1E) (C) |
| 3 | **Inga** *(Eenga)* | ꯏꯪꯥ | ইঙা | **Sat, Jun 5, 2027** | Jyeshtha (Amanta) | `[PROVISIONAL]` [sakalam.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFHWBjPc8NLKBcl9R5DphbaN4P5gkW7WwD2hLoo0gK0ISMUVAa8EwMjeuxJWEnQwTQIpXHNKt9BReH5F2bBCvTyqpB1D827OiK4lr3HAzmBdvQyNmpAR9A=) (B) |
| 4 | **Ingen** *(Eengen)* | ꯏꯪꯉꯟ | ইঙেন | **Mon, Jul 5, 2027** | Ashadha (Amanta) | `[PROVISIONAL]` [varanasipanchang.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGVybZipTehTWCvFqJWWOHq1UBy24U6aboKcoka3sHOYT6KT4nqSQEaytWJjVENgY6AQ9fa3aREW7nrDXxArMteazZiMffWPGZz6gfElVtDaqxBnqSe7xgW-okk90ftCuhAxWxyGDnqV6j_L3E=) (B) |
| 5 | **Thawan** *(Thouwan)* | ꯊꯋꯥꯟ | থৱান | **Tue, Aug 3, 2027** | Shravana (Amanta) | `[PROVISIONAL]` [varanasipanchang.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFNMl3Z3z6OACItc-Tp3aqk5gOtuOtb4y5Mceu91pYaiqz8nLfatXdqNM29fuWRT-EVNCqkpys3Lh-N9fNscfQgRfaD-ZSl7qfEjOp8TWhw1wWShvH9HNovyC0GpwVRscI5eWBU2MCbweU16wegSQg==) (B) |
| 6 | **Langban** *(Langpal)* | ꯂꯥꯡꯕꯟ | লাংবন | **Wed, Sep 1, 2027** | Bhadrapada (Amanta) | `[PROVISIONAL]` [drrpsharma.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGORZ_ITBNjb_HnGdbK7Tnt_oOoKYN3iWcIuk_rXNRHi9PA6vLXbNdJNzVdyl3D4y5MFlKn3FUZ5eUzwcwY6pLL3p-35s0QvXPomjy4KX2ocIjj1UxQF0evCtVQfbvmw5nsMYFYCDLzaidY__51i4=) (B) |
| 7 | **Mera** *(Mela)* | ꯃꯔꯥ | মরা | **Fri, Oct 1, 2027** | Ashwin (Amanta) | `[VERIFIED]` [offdays.io](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHVwNZFIFt7ACmgwJMbgw_0JMv6Em8qhyZqk2k9vCllz2bqwE_6xYYU9pEQHwCrXAU2e3DDPwqrTG-AcrsFnwmFJM9BMKVIQLUM8IzRsFv8ninA4KNVNgfnjCc3PVSSugZvaMVlKNS_xf7yW1yKziy95oTR2irY=) (C) + [aauram.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGD928-fkqmXzBfCGn9U0-hepkcymPujNTJK7MKloJBSgsMNpEQ898OmrtDk-T5XUDXZmthBgVgDWcpnr43vAW4eimu8rgYY9z-ziOEsF14q4PfM0flBvKvEbLCqrnfbIEHLkx5uNV0GvBqmw==) (C) |
| 8 | **Hiyangei** *(Heeyangkei)* | ꯍꯤꯌꯥꯡꯀꯩ | হিয়াংগৈ | **Sat, Oct 30, 2027** | Kartika (Amanta) | `[PROVISIONAL]` [rashikamittal.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQF7Rw04C2l28xoJwD3UjimqPH18XiWePA9_-OSAk4tuQgt-DdAQTAnFleV6q0ag6VGhIWFnw0EkldAPXNDcvEuqIXcpOrBzX42dkBr6zAr2YzVcqT2sUI7UBnUnygSHbewTMkK1vJuB4HZK5_fKmcq9EjPKzZs4HQiLXOLFiIx6mg==) (C) |
| 9 | **Poinu** *(Poinoo)* | ꯄꯣꯏꯅꯨ | পৈনু | **Sun, Nov 28, 2027** | Margashirsha (Amanta) | `[PROVISIONAL]` [drikpanchang.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHMhq1VSmW8LOGJbpX2RZDq5lEOQ2XH9nyK6YFtTb2fjDIFrPrQ9pWIiG1g1tZaE1_NM5TjdIu7otrulfwbsZwcseVG7dvSBou37cHBTio5oJ87A9vfGkS6yvf9Q1VOe39CTPGqLPKONhpdXSEARNg0PMf4ESI=) (B) |
| 10 | **Wakching** *(Dec 2027)* | ꯋꯥꯛꯆꯤꯡ | ৱাকচিং | **Tue, Dec 28, 2027** *(boundary)* | Pausha (Amanta) | `[PROVISIONAL]` [drikpanchang.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHSKezwOYa7ZHiy8mRGrR4lhRS_UU8BI6mGCRYaQcirxzWm4xfg4vK0f-gESGxkkkxa5i3ajEZfe_rvTKJFVVp-DTsh0AcUNZyA0zFvPa6Wzn_77n13aDFJfb9YM8Wk75Xehjhv3hhA2eUikmTJ7EhME0XRa9w=) (B) |

*(Note: **Poinu 2026** boundary prior to Jan 8, 2027 began around Dec 9, 2026 — **unverified** exact Imphal date, aligns with Margashirsha Amanta Dec 9, 2026. Also note Bengali script glyph variants appear in print: e.g. `ইঙা` vs `ইেঙন`, `ৱাকচিং` vs `ৱাকিচং`.)*

### Major Manipuri Festivals 2027

| Festival | 2027 Date(s) | Weekday(s) | Lunar / Fixed Rule | Holiday Type / Notes | Status & Source |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Imoinu Iratpa** *(Emoinu Eratpa)* | **Jan 19, 2027** | **Tue** | Wakching 12 (Pausha Shukla Dwadashi) | General Holiday (Manipur); honors Emoinu (manifestation of Ema Leimarel Sidabi) | `[VERIFIED]` [qppstudio.net](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQE0cRB3z6miHmYiGRYqoA04jaoLbttljAWNq0meQMwlKDD7LMD7L3msnJ5DOykit1m-DriQ0NRKdLQQJIK95ojo5uEU5YOZh3jt_QLm1ONvYUuCvm3ApdH84JhEeRe2rMPUu38IXiF63RhZJ8OMZSDPBQ==) (C) |
| **Gaan-Ngai** | **Jan 20, 2027** | **Wed** | Wakching 13 (Zeliangrong post-harvest) | General Holiday (Manipur) | `[VERIFIED]` [labourcodes360.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGmAy5wME3CxSAw3OqizZg5qHF4X6L5WG6WKnu7oFqRJ4XvbUJGd5XGmtDe2n831v7DREfi1odlUBc3E-iTpZTG6lePX0RIy5cBYQl4B9sscirYhTrnBuFwnphTsJCC9oUHnuxcAAc=) (C) |
| **Maheigi Lairembi Khurumba (Ema Leimarel)** | *Unconfirmed 2027 exact* (~Feb 11, 2027) | — | Fairen 5 (5th day of Phairel) | Devotional observance for Leimarel Sidabi; confirm printed Imphal panjika | `[PROVISIONAL]` [Wikipedia — Leimarel Sidabi](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFGZrtGRaKqFOgeFKJffJl4OcGCwwA0jRSit9Sr-yLcXpq59awuVXWyZxfAXIe2kNzGtDpgeKp5WgXb-WEPzM-bL3cMPAAY2iUpCHiJ_c3KlJm-x3OtSY5Skr8LAlZTDkUuwaM=) (B) |
| **Yaosang (Doljatra) & Lamta Thabal Chongba** | **Mar 22 – Mar 26, 2027** *(5 days; main holidays Mar 22–23)* | **Mon – Fri** | Lamta 15 (Phalguna Purnima) × 5 days | General Holiday (Manipur); *Thabal Chongba* circle dances run during Yaosang nights | `[VERIFIED]` [savi3hr.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFJMJSMYTwk8W1ow_wO9Ax4CDbw7Eh9VWO9LqvZ2sZPmqM8e2mx8mbvDhxqqsorW0Ia9hw5f7OZuQSpjdwJYZbQCmrdimk-P2YXAzfRdTCWTS2uytCCjPllKY4=) (C), [manipurtourism.gov.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHM-adHwU1BIaISGK9L6NEjIcRLD2ObNGEdBZ6YTsjPNUFgV7jdPSlmM9jsR6xTwKx6FX00H9oN2lne5c_uGzUCsxDbf55yHEmZknRzCpquGZN098K3FJPQqAZDXnZISl4aNiY3jQMVGB0=) (A) |
| **Sajibu Nongmapanba Cheiraoba** | **Apr 7, 2027** *(Solar alt: Apr 14, 2027)* | **Wed** | Sajibu 1 (Meitei Lunar New Year) | `[CONFLICT]` Lunar **Apr 7** is Manipur General Holiday; solar Cheiraoba (`mygov.in` / Bengali-aligned) cited **Apr 14** | `[VERIFIED]` [savi3hr.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQF6eR0TGYz9cxIcVW05ogPmOa_IFF1AZ2shLQSDO4w0zV9Iq9ZtvV07qy4HBg_u3H3_GdBV1b4v7k528d-GqI5fvvaeyO45xrlCUX-CSuMp3Px0J37trLBEdH4=) (C), [mygov.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFTp_zs7AZgMYzDyTYmktFYCbQ6l-tEK2bfW39tk08aIBpSa9VPKBl4YgU1BICUsX4Xktr7YssggAfLC4sashVNKOQrAcepXH8LTQd3aT5-fTxM13n8NrAeUBHa-R4VVCupuS7nsZgN-x3mGjw==) (A) |
| **Khongjom Day** | **Apr 23, 2027** | **Fri** | `[FIXED-SOLAR]` Apr 23 | General Holiday (Manipur); commemorates 1891 Battle of Khongjom | `[VERIFIED]` [offdays.io](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHVwNZFIFt7ACmgwJMbgw_0JMv6Em8qhyZqk2k9vCllz2bqwE_6xYYU9pEQHwCrXAU2e3DDPwqrTG-AcrsFnwmFJM9BMKVIQLUM8IzRsFv8ninA4KNVNgfnjCc3PVSSugZvaMVlKNS_xf7yW1yKziy95oTR2irY=) (C) |
| **Kang Chingba (Rath Yatra)** | **Jul 5, 2027** | **Mon** | Ashadha Shukla Dwitiya *(tithi starts 04:51 IST Jul 5, ends 01:13 IST Jul 6)* | General Holiday (Manipur); note Pratipada kshaya/short on Jul 4 so Dwitiya aligns with Ingen 1 sunrise! | `[VERIFIED]` [drikpanchang.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEi9-I4jZWNOboQKBedvje2apHWAeBAkinxzbpkq7AoB0hGGl0J_JqU5DXTOhajf-c6fJCuRqfhJ-et3FRiPaH_pjBT_Dci9l8-OLeWgEy-36ZWQx8WQ1qD3kBU6O5U0YZD7IwSwEjVRH2WdRArD54ujdgAwFqOzv7wQTMElyzuLY=) (B), [hindufestivalhub.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQE85J2Fw3xROEPAujHvOsGxNkLGqF9db_D-uEwUKNKofTwQMnvkLmKrMTC55KOzxWdBKoLxDwWNjCeprbL_9b8yFeGFT9GgI5S0vcgH-b6xi1yHyyxeKKYDVG1bt-oAvqUSHgm44VoZc2nbtaRu) (C) |
| **Heikru Hidongba** | **Sep 11, 2027** | **Sat** | Langban 11 (Bhadrapada Shukla Ekadashi) | Restricted / Optional Holiday (Manipur); traditional boat race at Bijoy Govinda moat | `[VERIFIED]` [savi3hr.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEqNStpjU591qFXKtHdy_UyfczzPVhPXGatLEjmH6OZbO_3ntuPpS0OE-hbd15McmtrGUGXrY9sFZo5YeE-Bs59RjCAL1aPbSlmWxfkpVyif0uN1nf4nQ1bMsc=) (C) |
| **Mera Chaoren Houba** | **Oct 1, 2027** | **Fri** | Mera 1 (Ashwin Shukla Pratipada) | General Holiday (Manipur); offerings to Sanamahi & Leimarel Sidabi | `[VERIFIED]` [mylabourcodes.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFHS9RAYpytN_LAwV96WJwVJ-oPW8CkbjsdySQKMDySdePrB-bQQng2GiZoyl871qVhxVfUWrvNpljKJEt8XBplABBd-O7qR1lvaiDQql2pIRDs-Hk67ST6tVumemOBZjNkQ==) (C) |
| **Mera Houchongba** | **Oct 15, 2027** | **Fri** | Mera 15 (Mera Purnima) | General Holiday (Manipur); hills–valley solidarity festival | `[VERIFIED]` [savi3hr.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEqNStpjU591qFXKtHdy_UyfczzPVhPXGatLEjmH6OZbO_3ntuPpS0OE-hbd15McmtrGUGXrY9sFZo5YeE-Bs59RjCAL1aPbSlmWxfkpVyif0uN1nf4nQ1bMsc=) (C) |
| **Ningol Chakouba** | **Oct 31, 2027** | **Sun** | Hiyangei 2 (Kartika Shukla Dwitiya) | General Holiday (Manipur); married daughters invited home for feast | `[VERIFIED]` [hrinformative.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEVwa0kFwCsQ7H2_Irn7vyS5hpJbP1Mo8CMuaOFtH_eeCXdwSJV73_F-uRVLuXjIlTmIEQG6lodXh7x-00XS8gHKlZRGgiyxnJ71Wc_-MI4kcI1uyW2dMQUqXikmJEk628CNP-aAvEkzgxnrg==) (C), [mylabourcodes.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFHS9RAYpytN_LAwV96WJwVJ-oPW8CkbjsdySQKMDySdePrB-bQQng2GiZoyl871qVhxVfUWrvNpljKJEt8XBplABBd-O7qR1lvaiDQql2pIRDs-Hk67ST6tVumemOBZjNkQ==) (C) |
| **Kut Festival (Chavang Kut)** | **Nov 1, 2027** | **Mon** | `[FIXED-SOLAR]` Nov 1 | General Holiday (Manipur); Kuki-Chin-Mizo post-harvest festival | `[VERIFIED]` [mylabourcodes.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFHS9RAYpytN_LAwV96WJwVJ-oPW8CkbjsdySQKMDySdePrB-bQQng2GiZoyl871qVhxVfUWrvNpljKJEt8XBplABBd-O7qR1lvaiDQql2pIRDs-Hk67ST6tVumemOBZjNkQ==) (C), [offdays.io](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHVwNZFIFt7ACmgwJMbgw_0JMv6Em8qhyZqk2k9vCllz2bqwE_6xYYU9pEQHwCrXAU2e3DDPwqrTG-AcrsFnwmFJM9BMKVIQLUM8IzRsFv8ninA4KNVNgfnjCc3PVSSugZvaMVlKNS_xf7yW1yKziy95oTR2irY=) (C) |
| **Sangai Festival** | **Nov 21 – Nov 30, 2027** *(traditional window)* | **Sun – Tue** | `[FIXED-SOLAR]` Nov 21–30 annually | State tourism festival; official 2027 dates pending annual Manipur Tourism announcement | `[PROVISIONAL]` [indiago.app](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEx9G_SR_HjDk_eGeToxZ1vJ9P8EBJtpA9yGK6aMo7mvgO2VwCa26P93PLffjAvi04mL1BDeekGoy6DHMqvKHK78l2z_lnnpK8H8ipULhtDg0Ik3BqozpmwI-hgaLxgyCzSg5aNgYA=) (C) |

---

## 2. #14 Nepali Calendar (Bikram Sambat 2083–2084) 2027

### System, Reference & Time-Zone Offset (`IST` vs `NPT`)
- **Region / Reference Point:** Sikkim (Gangtok), Darjeeling & Kalimpong hills (West Bengal), and Nepali diaspora — using **Bikram Sambat (BS) 2083–2084** solar sidereal calendar.
- **Critical Time-Zone Note (`+05:30` vs `+05:45`):**
  - **India (Gangtok / Darjeeling):** Indian Standard Time (**IST, UTC+05:30**).
  - **Nepal (Kathmandu):** Nepal Standard Time (**NPT, UTC+05:45**) — **15 minutes ahead of IST**.
  - **Impact on 2027:** Solar *Sankranti* instants (determining BS month length 29–32 days) and sunrise *tithi* checks (Dashain/Tihar/Lhosar) evaluated in NPT vs IST can occasionally shift a month boundary or festival by **1 day** when a Sankranti or tithi occurs inside a 15-minute window around local sunrise or midnight. Official Nepal dates follow the *Nepal Panchanga Nirnayak Bikash Samiti* (NPT); Sikkim/Darjeeling follow Govt of Sikkim / *Drik* Indian Panchangas (IST) — see **Tamu Lhosar** (Dec 30 vs Dec 31, 2027) below. Source: [timeanddate.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQF79z8SwGUY5B3JiqeNxHMbfsq9Sq464eHWfELXTshRQytrEH4mGao9ya969E2EyrtjVeuf8RD1DwKZSmTUZfmJEpLvT1sZibJd0UETcYy56JK_b-ai8vyRmPPpXo8eJNnmpd3y2Kzdo0dD7IruUOqBhW8LdoqBUKVE1g==) (C).

### All 12 Nepali Months — BS 2083 (Late) & BS 2084 Full Cycle

> **CRITICAL `[CONFLICT]` CAUGHT BY ARITHMETIC CHECK (BS 2084 = 366 vs 365 days):**  
> Gregorian 2028 is a leap year (`Feb 29, 2028`). Therefore:  
> - **Option A (366 days — matches `Baisakh 1, 2085 = Fri Apr 14, 2028`, `Shrawan 2084 = 32d`, and `Poush 15, 2084 = Fri Dec 31, 2027`!):** Lengths `[31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 30, 30]`, sum = **366 days** (`saralpatro.com`, `aajapatro.com`, `nakhatra.com`, `nepalicalendar.com`).  
> - **Option B (365 days — matches `Baisakh 1, 2085 = Thu Apr 13, 2028`, `Shrawan 2084 = 31d`, `Kartik 1 = Sun Oct 17, 2027`):** Lengths `[31, 32, 31, 31, 31, 30, 30, 30, 29, 30, 30, 30]`, sum = **365 days** (`goreto.edu.np`, `englishnepalidate.com`, partial `calendarnepali.com`).  
> - Note: `bhitta.app` **contradicts itself** by listing `Shrawan = 32d` and `Poush 15 = Dec 31, 2027` while printing total days = `365`. Official *Nepal Panchanga Nirnayak Bikash Samiti* gazette for BS 2084 must be checked upon release to lock **Option A vs Option B** (`[PROVISIONAL — PENDING BS 2084 OFFICIAL GAZETTE]`).

| BS Year | # | Month (Nepali / Devanagari) | Days | Start Date (Option A — 366d, Primary) | End Date (Option A) | Alt Start (Option B — 365d) | Status |
| :--- | :-: | :--- | :-: | :--- | :--- | :--- | :--- |
| **2083** | 9 | **Poush** (पौष / पुस) | **30** | **Wed, Dec 16, 2026** | Thu, Jan 14, 2027 | — | `[VERIFIED]` |
| **2083** | 10 | **Magh** (माघ) | **29** | **Fri, Jan 15, 2027** | Fri, Feb 12, 2027 | — | `[VERIFIED]` |
| **2083** | 11 | **Falgun** (फाल्गुन / फागुन) | **30** | **Sat, Feb 13, 2027** | Sun, Mar 14, 2027 | — | `[VERIFIED]` |
| **2083** | 12 | **Chaitra** (चैत्र / चैत) | **30** | **Mon, Mar 15, 2027** | Tue, Apr 13, 2027 | — | `[VERIFIED]` |
| **2084** | 1 | **Baisakh** (बैशाख / वैशाख) | **31** | **Wed, Apr 14, 2027** *(New Year!)* | Fri, May 14, 2027 | Wed, Apr 14, 2027 | `[VERIFIED]` |
| **2084** | 2 | **Jestha** (जेष्ठ / जेठ) | **32** | **Sat, May 15, 2027** | Tue, Jun 15, 2027 | Sat, May 15, 2027 | `[PROVISIONAL]` *(one snippet erred May 15–Jun 14)* |
| **2084** | 3 | **Asar / Ashadh** (असार / आषाढ) | **31** | **Wed, Jun 16, 2027** | Fri, Jul 16, 2027 | Wed, Jun 16, 2027 | `[CONFLICT]` *(`englishnepalidate` said Jun 15)* |
| **2084** | 4 | **Shrawan** (श्रावण / साउन) | **32** *(alt: 31)* | **Sat, Jul 17, 2027** | Tue, Aug 17, 2027 | Sat, Jul 17, 2027 *(ends Aug 16)* | `[CONFLICT]` *(32d vs 31d!)* |
| **2084** | 5 | **Bhadra** (भाद्र / भदौ) | **31** | **Wed, Aug 18, 2027** | Fri, Sep 17, 2027 | Tue, Aug 17, 2027 | `[CONFLICT]` *(shifted 1d)* |
| **2084** | 6 | **Asoj / Ashwin** (आश्विन / असोज) | **30** | **Sat, Sep 18, 2027** | Sun, Oct 17, 2027 | Fri, Sep 17, 2027 | `[CONFLICT]` *(shifted 1d)* |
| **2084** | 7 | **Kartik** (कार्तिक) | **30** | **Mon, Oct 18, 2027** | Tue, Nov 16, 2027 | Sun, Oct 17, 2027 | `[CONFLICT]` *(shifted 1d)* |
| **2084** | 8 | **Mangsir** (मार्ग / मंसिर) | **30** | **Wed, Nov 17, 2027** | Thu, Dec 16, 2027 | Tue, Nov 16, 2027 | `[CONFLICT]` *(shifted 1d)* |
| **2084** | 9 | **Poush** (पौष / पुस) | **29** | **Fri, Dec 17, 2027** | Fri, Jan 14, 2028 | Thu, Dec 16, 2027 | `[CONFLICT]` *(Poush 15 = Dec 31 matches Option A!)* |
| **2084** | 10 | **Magh** (माघ) | **30** | **Sat, Jan 15, 2028** *(boundary)* | Sun, Feb 13, 2028 | Fri, Jan 14, 2028 | `[CONFLICT]` *(shifted 1d)* |
| **2084** | 11 | **Falgun** (फाल्गुन / फागुन) | **30** | **Mon, Feb 14, 2028** *(boundary)* | Tue, Mar 14, 2028 | Sun, Feb 13, 2028 | `[CONFLICT]` *(shifted 1d)* |
| **2084** | 12 | **Chaitra** (चैत्र / चैत) | **30** | **Wed, Mar 15, 2028** *(boundary)* | Thu, Apr 13, 2028 | Tue, Mar 14, 2028 | `[CONFLICT]` *(shifted 1d)* |
| **2085** | 1 | **Baisakh** (next year boundary) | — | **Fri, Apr 14, 2028** | — | Thu, Apr 13, 2028 | `[CONFLICT]` *(shifted 1d)* |

### Major Nepali Festivals 2027 (Sikkim / Darjeeling / Nepal)

| Festival | 2027 Date(s) | Weekday(s) | BS Date / Rule | Notes & Conflicts | Status & Source |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Maghe Sankranti** | **Jan 15, 2027** | **Fri** | 1 Magh 2083 | Makar Sankranti (solar Magh start) | `[VERIFIED]` `lokoon.com` (C) |
| **Sonam Lhosar (Tamang)** | **Feb 7, 2027** | **Sun** | 24 Magh 2083 / Magh Shukla Pratipada | Coincides with **Phugpa Tibetan Losar 2154** & **Sikkim Sonam Lochhar** | `[VERIFIED]` `complianceage.com` (Sikkim 07/Home/2026) (C), `ecotournepal.com` (C) |
| **Basant Panchami (Sri Panchami)** | **Feb 11, 2027** | **Thu** | Magh Shukla Panchami | Saraswati Puja | `[VERIFIED]` `wikipedia.org` / `samvat.in` (B) |
| **Maha Shivaratri** | **Mar 6, 2027** | **Sat** | 22 Falgun 2083 | Nationwide holiday (Nepal) | `[VERIFIED]` `lokoon.com` (C) |
| **Gyalpo Lhosar (Sherpa)** | **Mar 9, 2027** | **Tue** | 25 Falgun 2083 / Falgun Shukla Pratipada | `[CONFLICT]` Nepal puts **Gyalpo Lhosar 1 month after Tibetan Phugpa Losar (Feb 7)** — coincides with Phugpa **Leap 2nd Month Day 1**! | `[VERIFIED]` `nepalicalendar.com` (B), `nepal-tourism.com` (C) |
| **Fagu Purnima (Holi)** | **Mar 21 (Hill) / Mar 22 (Terai), 2027** | **Sun / Mon** | Falgun Purnima | Regional 2-day split (Kathmandu/hills Mar 21; Terai Mar 22) | `[VERIFIED]` `lokoon.com` (C) |
| **Ghode Jatra** | **Apr 6, 2027** | **Tue** | Chaitra Krishna Chaturdashi | Kathmandu Valley horse racing festival | `[VERIFIED]` `lokoon.com` (C) |
| **Nepali New Year (Baisakh 1, 2084)** | **Apr 14, 2027** | **Wed** | **1 Baisakh 2084** | Mesha Sankranti / Bisket Jatra | `[VERIFIED]` `englishnepalidate.com` (B), `saralpatro.com` (B) |
| **Ram Navami** | **Apr 15, 2027** | **Thu** | 2 Baisakh 2084 / Chaitra Shukla Navami | Verified BS alignment | `[VERIFIED]` `nepalidate.today` (C) |
| **Bhanu Jayanti** | **Jul 13, 2027** | **Tue** | `[FIXED-SOLAR]` Jul 13 *(29 Asar 2084)* | Birth anniv of Adikavi Bhanubhakta Acharya; **Sikkim Public Holiday** & **Assam Restricted Holiday** | `[VERIFIED]` `savi3hr.in` / `khabardarjeeling.in` / `bohikitap.in` (C) |
| **Guru Purnima** | **Jul 18, 2027** | **Sun** | Ashadha Purnima | Teachers/guru reverence | `[VERIFIED]` `dharmatool.com` (C), `astro-fusion.com` (C) |
| **Janai Purnima / Raksha Bandhan** | **Aug 17, 2027** | **Tue** | Shrawan Purnima | Kwati festival & sacred thread renewal | `[VERIFIED]` `astro-fusion.com` (C), `time.now` (C) |
| **Gai Jatra** | **Aug 18, 2027** | **Wed** | Bhadra Krishna Pratipada | Day after Janai Purnima (Newar festival) | `[VERIFIED]` `calendarnepali.com` (B) |
| **Krishna Janmashtami** | **Aug 25, 2027** | **Wed** | Bhadra Krishna Ashtami | — | `[VERIFIED]` `calendarnepali.com` (B) |
| **Haritalika Teej** | **Sep 3, 2027** | **Fri** | Bhadra Shukla Tritiya | Women's fasting festival | `[VERIFIED]` `astro-fusion.com` (C) |
| **Indra Jatra** | **Sep 14, 2027** *(main day)* | **Tue** | Bhadra Shukla Chaturdashi (Ananta Chaturdashi) | 8-day Kathmandu chariot festival (Kumari Jatra) | `[VERIFIED]` `hopnepal.com` (C) |
| **Dashain — Ghatasthapana** | **Sep 30, 2027** | **Thu** | Asoj 14, 2084 (Opt B) / Asoj 13 (Opt A) | `[CONFLICT]` Reject `meromiti.com` typo "`Kartik 26 / Oct 12`" & "`Oct 18–20`"! Correct lunar Navaratri starts **Sep 30, 2027** | `[PROVISIONAL]` `time.now` (C), `nepcalendar.com` (B) |
| **Dashain — Fulpati** | **Oct 6, 2027** | **Wed** | Ashwin Shukla Saptami | 7th day of Dashain | `[PROVISIONAL]` `time.now` (C) |
| **Dashain — Maha Ashtami** | **Oct 7, 2027** | **Thu** | Ashwin Shukla Ashtami | 8th day of Dashain | `[PROVISIONAL]` `time.now` (C) |
| **Dashain — Maha Navami** | **Oct 8, 2027** | **Fri** | Ashwin Shukla Navami | 9th day of Dashain | `[PROVISIONAL]` `time.now` (C) |
| **Dashain — Vijaya Dashami (Tika)** | **Oct 9, 2027** | **Sat** | Ashwin Shukla Dashami | Main Dashain Tika day *(reject `meromiti.com` Oct 20 error!)* | `[PROVISIONAL]` `wonderhikesnepal.com` (C), `time.now` (C) |
| **Dashain — Kojagrat Purnima** | **Oct 14, 2027** | **Thu** | Ashwin Purnima | Formal conclusion of Dashain | `[PROVISIONAL]` `wonderhikesnepal.com` (C), `rashifal.io` (C) |
| **Tihar — Kaag Tihar** | **Oct 27, 2027** | **Wed** | Kartik Krishna Trayodashi | Day 1 of Yamapanchak | `[PROVISIONAL]` `lokoon.com` (C) |
| **Tihar — Kukur Tihar** | **Oct 28, 2027** | **Thu** | Kartik Krishna Chaturdashi | Day 2 of Yamapanchak | `[PROVISIONAL]` `lokoon.com` (C) |
| **Tihar — Gai Tihar & Laxmi Puja** | **Oct 29, 2027** | **Fri** | Kartik Amavasya *(13 Kartik 2084 in Opt B / 12 Kartik in Opt A)* | Day 3 of Yamapanchak | `[PROVISIONAL]` `lokoon.com` (C), `calendarnepali.com` (B) |
| **Tihar — Govardhan / Mha Puja** | **Oct 30, 2027** | **Sat** | Kartik Shukla Pratipada (Nepal Sambat New Year) | Day 4 of Yamapanchak | `[PROVISIONAL]` `lokoon.com` (C) |
| **Tihar — Bhai Tika** | **Oct 31, 2027** | **Sun** | Kartik Shukla Dwitiya *(15 Kartik Opt B / 14 Kartik Opt A)* | Day 5 of Yamapanchak | `[PROVISIONAL]` `lokoon.com` (C), `calendarnepali.com` (B) |
| **Chhath Puja** | **Nov 2 – Nov 5, 2027** *(main evening Arghya: **Nov 4**)* | **Tue – Fri** *(Thu)* | Kartik Shukla Shashthi | Verified evening Arghya Nov 4 | `[PROVISIONAL]` `mypanchang.com` (B), `nepgram.com` (C) |
| **Yomari Punhi** | **Dec 13, 2027** | **Mon** | Margashirsha Purnima *(27 Mangsir Opt A)* | Newar harvest/rice-dumpling full moon | `[PROVISIONAL]` `aajapatro.com` (B) |
| **Tamu Lhosar (Gurung)** | **Dec 30 (Sikkim) / Dec 31 (Nepal), 2027** | **Thu / Fri** | **15 Poush 2084** *(Opt A!)* | `[CONFLICT]` **Sikkim** (`07/Home/2026`): **Thu Dec 30, 2027**; **Nepal** (`trisambat.com`/`bhitta.app`): **Fri Dec 31, 2027** (`15 Poush 2084`)! *(Dec 30, 2026 was 2026 boundary)* | `[CONFLICT]` `complianceage.com` (C) vs `trisambat.com` (B) |

---

## 3. #20 Santali Calendar 2027

### System, Reference & Honesty Statement
- **Region / Reference Point:** Jharkhand (Dumka / Ranchi / Santal Parganas), Odisha (Mayurbhanj), West Bengal (Purulia / Bankura / Paschim Medinipur / Jhargram).
- **Script:** **Ol Chiki** (created by Pandit Raghunath Murmu in 1925).
- **Calendar Nature:** Traditional **Santali seasonal/lunisolar calendar** (*Chando* = moon/month) with **12 primary months** and an intercalary leap month called **Sarcha Chando** in leap years. Sources: [bhartiyaheritage.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHNEoX5S--V313ZMdq19hctvx_9SXUcFnTk0R1bOMTsDPdSxUtH_pF4HmGTnSWffeYesKH7HNU-Wf53Pcr81Pc6IoZXa3lRoPBX1o5hEh-87mNVXjC6AGbXSbPoW9PT-jOZcz9DZvFJYTjjkyOwgjA64h-T_3gwu_7MOevL2jgCt2LQ8wflQW2eV5hJMuZjfZdJDWnKwF0m8YQVrA==) (B), [pub.dev Santali calendar](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQElG_PfqPZ3Ao_-oeR2mi-zENqq7GZLMAGOaTvisDuyS0DeJ6-s0U4Ce7QhWMQ6StCHJRLKBkE9cm77Mz6FN9VpLae6PYo0FUghW5IgbGLH7gPTNt_ie5gfmsvYY0Leg_eddo9EJkHF-w9G28y-3w==) (C).
- **Critical Honesty Rule:** Unlike BS or Tibetan Phugpa, **there is NO centralized astronomical Santali almanac issuing exact 2027 day-1 start dates for all 12 *Chando* or village rituals**. Most traditional Santal festivals (`Magha Sim`, `Baha Parab`, `Erok Sim`, `Haria Sim`, `Janthar`, `Dasae`) are **decided locally by the village priest (`Naeke`) and headman (`Manjhi`)** based on flowering trees, moon phase, and crop ripeness (`[COMMUNITY/VILLAGE-DECIDED]`). Exact Gregorian 2027 dates exist ONLY where fixed civil dates (Hul Diwas) or state-notified lunisolar holidays (Raghunath Murmu Jayanti, Karam, Sarhul, Diwali-linked Sohrae) apply!

### All 12 Santali Months (*Chando* / ᱪᱟᱸᱫᱚ)

| # | Santali Month (Alt) | Ol Chiki Script | Approximate Gregorian Window | Season / Festival Link |
| :-: | :--- | :--- | :--- | :--- |
| 1 | **Mag** *(Magh)* | ᱢᱟᱜᱽ | Jan – Feb | Magha / Maghe Sim (start of agricultural year) |
| 2 | **Phagun** | ᱯᱷᱟᱹᱜᱩᱱ | Feb – Mar | **Baha Parab** (Sal & Mahua blossom) |
| 3 | **Chait** *(Chaat)* | ᱪᱟᱹᱛ | Mar – Apr | Spring rituals; Sarhul overlap |
| 4 | **Baisakh** *(Baisak)* | ᱵᱟᱹᱭᱥᱟᱹᱠ | Apr – May | Pre-monsoon prep; Raghunath Murmu Jayanti (Buddha Purnima) |
| 5 | **Jhet** *(Jhent)* | ᱡᱷᱮᱸᱴ | May – Jun | Early paddy sowing (*Erok Sim* window) |
| 6 | **Asar** *(Ashar)* | ᱟᱥᱟᱲ | Jun – Jul | **Erok Sim** (seed sowing); **Hul Diwas** (Jun 30 fixed) |
| 7 | **San** | ᱥᱟᱱ | Jul – Aug | **Haria Sim** (green paddy sprouting) |
| 8 | **Bhador** | ᱵᱷᱟᱫᱚᱨ | Aug – Sep | **Karam** (Karam Raja worship) |
| 9 | **Dasae** *(Dasain)* | ᱫᱟᱥᱟᱸᱭ | Sep – Oct | **Dasae** (autumn *Ojha* guru-disciple dance) |
| 10 | **Sohrae** *(Sohray)* | ᱥᱚᱦᱨᱟᱭ | Oct – Nov | **Sohrae** (Odisha/WB/parts of Jharkhand post-Diwali) |
| 11 | **Aghar** *(Aghad)* | ᱟᱜᱷᱟᱲ | Nov – Dec | **Janthar** (winter paddy first-fruits / *Nabanna*) |
| 12 | **Pus** | ᱯᱩᱥ | Dec – Jan | **Sakrat** (mid-Jan), **Sohrae** (Santal Parganas/Dumka mid-Jan) |

*(Note: Leap month when inserted: **Sarcha Chando**.)*

### Major Santali Festivals & Observances 2027

| Festival | 2027 Date / Window | Weekday | Nature / Rule | Regional Differences & Status | Source |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Sohrae — Santal Parganas (Dumka, Jharkhand)** | **~Jan 11 – Jan 15, 2027** *(main day ~Tue Jan 12)* | **Mon – Fri** | `[COMMUNITY/VILLAGE-DECIDED]` *Pus* harvest window | `[CONFLICT]` **Major regional split!** Santal Parganas celebrates 5-day Sohrae in **mid-January**, NOT October | `[PROVISIONAL]` `vedicgods.com` (C) |
| **Sakrat** | **~Jan 14 – Jan 15, 2027** | **Thu – Fri** | Transition from *Pus* to *Mag* (Makar Sankranti window) | Archery, *pitha*, feasting; exact village day may shift ±1 day | `[PROVISIONAL]` `bhartiyaheritage.org` (B), `wesantal.org` (B) |
| **Magh / Magha Parab (Magh Sim)** | **Jan – Feb 2027** *(no single fixed date)* | — | `[COMMUNITY/VILLAGE-DECIDED]` Month of *Mag* | Marks turn of Santal agricultural year & annual village office renewal | `[COMMUNITY/VILLAGE-DECIDED]` `wesantal.org` (B) |
| **Baha Parab (Flower Festival)** | **Feb – Mar 2027** *(no single fixed date)* | — | `[COMMUNITY/VILLAGE-DECIDED]` *Phagun* (when Sal trees bloom; sometimes early *Chait*) | *Sarhul* state holiday in Jharkhand is **Fri, Apr 9, 2027** (`Chaitra Shukla Tritiya`, [officeholidays.com (Sarhul)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHI9vt_7FigQ0i0BW3RV7c2UZp0uCyVE523RzIPhLpEVP1yk1LGOHtDb1Z9llTjTO858Vz1U09LDckZXIijZ9QLQ98RdqTR-Z_36JXkrNjhA5mbjGaQzlwwpe_3qqfP9y-WFPdYQlVg_64uiPSuq6lR6B8I61fPq91)), **distinct** from village Baha dates | `[COMMUNITY/VILLAGE-DECIDED]` `wikipedia.org` / `wesantal.org` (B) |
| **Pandit Raghunath Murmu Jayanti** | **Thu, May 20, 2027** | **Thu** | Lunar: **Baisakha Purnima** (coincides with Buddha Purnima) | Official/restricted holiday in **Odisha, Jharkhand, West Bengal**; creator of Ol Chiki | `[VERIFIED]` `odiapanjika.in` (C), `outr.ac.in` (A), `jagranjosh.com` (C) |
| **Erok Sim** | **May – Jul 2027** *(typically Jun, Asar)* | — | `[COMMUNITY/VILLAGE-DECIDED]` Start of paddy sowing | Village-announced before monsoon seeding | `[COMMUNITY/VILLAGE-DECIDED]` `aiswacs.org` (B), `adda247.com` (C) |
| **Hul Diwas** | **Wed, Jun 30, 2027** | **Wed** | `[FIXED-SOLAR]` **Jun 30** | Commemorates 1855 Santal Rebellion (Sidhu & Kanhu Murmu); WB/Jharkhand observance | `[VERIFIED]` `wbcalendar.co.in` (C), `calendarific.com` (C) |
| **Haria Sim (Hariar Sim)** | **Jul – Aug 2027** *(San month)* | — | `[COMMUNITY/VILLAGE-DECIDED]` Green paddy sprouting | Prayers for lush monsoon crop | `[COMMUNITY/VILLAGE-DECIDED]` `aiswacs.org` (B), `ensembledrms.in` (B) |
| **Karam (Karma Puja)** | **Sat, Sep 11, 2027** *(Jharkhand govt holiday)* | **Sat** | Lunar: **Bhadrapada Shukla Ekadashi** | Widely observed across Jharkhand, Odisha, WB; village Karam may vary slightly | `[VERIFIED]` `labourcodes360.com` (C), `nakshtratak.com` (C) |
| **Dasae (Dansai)** | **Late Sep – Oct 2027** *(overlaps Durga Puja / Dashain ~Sep 30–Oct 9)* | — | `[COMMUNITY/VILLAGE-DECIDED]` *Dasae* month | Culmination of *Ojha* medicinal/lore apprenticeship | `[COMMUNITY/VILLAGE-DECIDED]` `daricha.org` (B) |
| **Sohrae — Odisha / WB / Non-SP Jharkhand** | **Sat, Oct 30, 2027** *(post-Diwali window Oct 29–Nov 2)* | **Sat** | Kartika Amavasya / day after Kali Puja (Diwali = Fri Oct 29, 2027) | `[CONFLICT]` Contrast with **Santal Parganas Jan 11–15, 2027**! | `[PROVISIONAL]` `vedicgods.com` (C) |
| **Janthar** | **Nov – Dec 2027** *(Aghar month)* | — | `[COMMUNITY/VILLAGE-DECIDED]` First-fruit winter paddy harvest | Village offering (*Nabanna* equivalent) | `[COMMUNITY/VILLAGE-DECIDED]` `jhargramtourism.com` (B), `aiswacs.org` (B) |

---

## 4. #22 Tibetan / Ladakhi Calendar 2027

### System, Year Metadata & Leap Month Discovery
- **Region / Reference Point:** Ladakh (Leh), Sikkim (Gangtok), Arunachal Pradesh (Tawang/Monpa), Dharamshala (Men-Tsee-Khang).
- **Tibetan Year:** **2154** (Royal Era / Rabjung **17**, year **41**) — **Female Fire Sheep** (*Me Mo Lug lo* / མེ་མོ་ལུག).
- **Primary Tradition — Phugpa (Men-Tsee-Khang, Dharamshala):**
  - **Losar 2154:** **Sun, Feb 7, 2027** (same day as Bhutanese Losar Feb 7–8, Mongolian Tsagaan Sar Feb 7–9, and Nepal Tamang Sonam Lhosar Feb 7!).
  - **CRITICAL — INTERCALARY LEAP MONTH IN 2027:** Tibetan Year **2154** in the **Phugpa** system contains **13 lunar months** (**384 days exact**, `2027-02-07` to `2028-02-25`!) due to an extra **Leap 2nd Month** (*zla-shol* / ཟླ་བཤོལ): **Tue, Mar 9 – Tue, Apr 6, 2027** (29 days). This pushes **Saga Dawa Düchen** late into **Fri, Jun 18, 2027**!
  - **Next Year Boundary — Losar 2155 (Male Earth Monkey / *Sa-spre*):** **Sat, Feb 26, 2028**.
- **Tradition Comparisons & Conflicts (`[CONFLICT]`):**
  - **Tsurphu (*Tsurluk* — Karma Kagyu):** Uses distinct Kālacakra/karaṇa astronomical constants and can place leap months differently (shifting Düchen dates by ~30 days vs Phugpa). **2027 Tsurphu-specific published leap-month/festival table:** `[UNVERIFIED]` in web searches — do NOT assume Tsurphu equals Phugpa without pulling an official Karma Kagyu/Tsurphu 2027 almanac!
  - **Ladakhi Losar (1st day of 11th Tibetan month):** Celebrated **~2 months before** Tibetan Phugpa Losar! Therefore **two** Ladakhi Losars bracket calendar year 2027: **Wed, Dec 9, 2026** (2026 winter) AND **Tue, Dec 28, 2027** (2027 winter)!
  - **Bhutanese Losar 2027:** **Sun, Feb 7 – Mon, Feb 8, 2027** (public holiday, aligns with Phugpa in 2027).
  - **Mongolian Tsagaan Sar 2027:** **Sun, Feb 7 – Tue, Feb 9, 2027** (aligns with Phugpa in 2027).
  - **Nepal Gyalpo Lhosar 2027:** **Tue, Mar 9, 2027** (`Falgun Shukla Pratipada` = **Phugpa Leap 2nd Month Day 1**, one full month later than Phugpa Losar!).

### All 13 Phugpa Lunar Months — Tibetan Year 2154 (2027–2028)

Source: Men-Tsee-Khang Phugpa via [tibetancalendar.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEzOTx-rSjAriGLUOoppPq1Zl_eiLwrysA3g41UZBeFQAF4SQa51qDHLg87nBGjxCueJX1c54ZSLrVXEc0KYKokFibMbYyPeRLDJoguNUeWwauGhptAFJs=) (B) and [mandalaatlas.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHOf96tDK5cMmgHHpoIPYjoef3F6DynXXXwt8voYe7fLuBo2Q9zvJgpXqCwgAvSQ8zK8HjsIlmPmAHQwQ4a-fCJEZHhOWa2hWOAFIuRh-l3kV3GXVTSIZJbAv0FMu7-F_P2HI31au7bIA==) (B). All date spans mathematically verified gap-free = **384 days**.

| # | Tibetan Month | Tibetan Script | Start Date (Weekday) | End Date (Weekday) | Calendar Days | Doubled (*lhag*) / Skipped (*chad*) Days |
| :-: | :--- | :--- | :--- | :--- | :-: | :--- |
| 1 | **1st Month** | ཟླ་བ་དང་པོ། | **Sun, Feb 7, 2027** *(Losar!)* | Mon, Mar 8, 2027 | **30** | 1 doubled, 1 skipped |
| 2L | **Leap 2nd Month** *(zla-shol)* | ཟླ་བ་གཉིས་པ། (ཟླ་ལྷག) | **Tue, Mar 9, 2027** | Tue, Apr 6, 2027 | **29** | 1 skipped |
| 2 | **2nd Month (Regular)** | ཟླ་བ་གཉིས་པ། | **Wed, Apr 7, 2027** | Thu, May 6, 2027 | **30** | 1 doubled, 1 skipped |
| 3 | **3rd Month** | ཟླ་བ་གསུམ་པ། | **Fri, May 7, 2027** | Fri, Jun 4, 2027 | **29** | 1 skipped |
| 4 | **4th Month** *(Saga Dawa)* | ཟླ་བ་བཞི་པ། | **Sat, Jun 5, 2027** | Sun, Jul 4, 2027 | **30** | 1 doubled, 1 skipped |
| 5 | **5th Month** | ཟླ་བ་ལྔ་པ། | **Mon, Jul 5, 2027** | Mon, Aug 2, 2027 | **29** | 1 skipped |
| 6 | **6th Month** | ཟླ་བ་དྲུག་པ། | **Tue, Aug 3, 2027** | Tue, Aug 31, 2027 | **29** | 1 doubled, 2 skipped |
| 7 | **7th Month** | ཟླ་བ་བདུན་པ། | **Wed, Sep 1, 2027** | Thu, Sep 30, 2027 | **30** | 0 doubled, 0 skipped |
| 8 | **8th Month** | ཟླ་བ་བརྒྱད་པ། | **Fri, Oct 1, 2027** | Fri, Oct 29, 2027 | **29** | 1 doubled, 2 skipped |
| 9 | **9th Month** | ཟླ་བ་དགུ་པ། | **Sat, Oct 30, 2027** | Sat, Nov 27, 2027 | **29** | 1 doubled, 2 skipped |
| 10 | **10th Month** | ཟླ་བ་བཅུ་པ། | **Sun, Nov 28, 2027** | Mon, Dec 27, 2027 | **30** | 1 doubled, 1 skipped |
| 11 | **11th Month** *(Ladakhi Losar / Losoong!)* | ཟླ་བ་བཅུ་གཅིག་པ། | **Tue, Dec 28, 2027** | Wed, Jan 26, 2028 | **30** | 1 doubled, 1 skipped |
| 12 | **12th Month** | ཟླ་བ་བཅུ་གཉིས་པ། | **Thu, Jan 27, 2028** | Fri, Feb 25, 2028 | **30**\* | 1 doubled, 1 skipped |

> **\*Note on 12th Month:** Search snippet from `tibetancalendar.org` wrote "`27 January to 25 February 2028 (29 days, 1 doubled, 1 skipped)`" — mathematically `2028-01-27` to `2028-02-25` inclusive is **30 calendar days** (and `1 doubled + 1 skipped` on a 30-tithi month yields 30 days!). Verify exact day numbering on `tibetancalendar.org`.  
> **Prior-year boundary (2153 Fire Male Horse):** 11th Month began **Wed, Dec 9, 2026** (Ladakhi Losar 2026 / Losoong 2026).

### Major Tibetan, Ladakhi, Monpa & Sikkimese Buddhist Festivals (Dec 2026 – Jan 2028)

| Festival | Date(s) | Weekday(s) | Tibetan Lunar Day | Region / Notes | Status & Source |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Galdan Namchot (2026 boundary)** | **Thu, Dec 3, 2026** | **Thu** | M10, D25 (2153) | Ladakh (Tsongkhapa butter lamps) | `[VERIFIED]` `deshvideshtravels.com` / `bhaktiras.net` (C) |
| **Kagyed Dance (2026 boundary)** | **Mon, Dec 7, 2026** | **Mon** | M10, D29 (2153) | Sikkim (`89/Home/2025` Public Holiday) | `[VERIFIED]` `sikkim.co` (C) |
| **Ladakhi Losar / Losoong (2026 boundary)** | **Wed, Dec 9, 2026** *(Sikkim holiday Dec 9–14)* | **Wed** *(–Mon)* | M11, D1 (2153) | Ladakh & Sikkim New Year | `[VERIFIED]` `tripmyindia.in` / `sikkim.co` (C) |
| **Torgya Festival (Tawang)** | **Tue, Jan 5 – Thu, Jan 7, 2027** | **Tue – Thu** | M11, D28–30 (2153) | Arunachal Pradesh (Monpa, Tawang Monastery) | `[VERIFIED]` `indiago.app` (C) |
| **Tibetan Losar 2154 (Fire Female Sheep)** | **Sun, Feb 7, 2027** *(core 3 days Feb 7–9)* | **Sun** | M1, D1 (2154) | Phugpa / Men-Tsee-Khang; matches Bhutanese Losar & Tsagaan Sar | `[VERIFIED]` `tibetancalendar.org` / `mandalaatlas.org` (B) |
| **Chotrul Düchen** | **Sat, Feb 20, 2027** | **Sat** | M1, D15 (2154) | Great Day of Miracles (10M× merit) | `[VERIFIED]` `mandalaatlas.org` (B) |
| **Saga Dawa Düchen** | **Fri, Jun 18, 2027** | **Fri** | M4, D15 (2154) | Buddha's Birth, Enlightenment & Parinirvana; Sikkim Public Holiday | `[VERIFIED]` `mandalaatlas.org` (B), `complianceage.com` (C) |
| **H.H. 14th Dalai Lama Birthday** | **Tue, Jul 6, 2027** | **Tue** | `[FIXED-SOLAR]` Jul 6 | 92nd birthday | `[VERIFIED]` `dalailama.ca` (C) |
| **Hemis Festival (Ladakh)** | **Tue, Jul 13 – Wed, Jul 14, 2027** | **Tue – Wed** | M5, D10–11 (2154) | Hemis Monastery (Guru Rinpoche Cham dance) | `[VERIFIED]` `breakbag.com` / `greenlimonholidays.com` (C) |
| **Chökhor Düchen** | **Fri, Aug 6, 2027** | **Fri** | M6, D4 (2154) | First Turning of the Dharma Wheel | `[VERIFIED]` `zangli.org` / `mandalaatlas.org` (B) |
| **Pang Lhabsol** | **Wed, Sep 15, 2027** | **Wed** | M7, D15 (2154) | Sikkim state festival (Mt. Khangchendzonga); `07/Home/2026` | `[VERIFIED]` `complianceage.com` / `breeziah.com` (C) |
| **Lhabab Düchen** | **Sat, Nov 20, 2027** | **Sat** | M9, D22 (2154) | Descent from Trayastrimsha heaven | `[VERIFIED]` `zangli.org` / `mandalaatlas.org` (B) |
| **Galdan Namchot / Gaden Ngamchoe** | **Wed, Dec 22, 2027** | **Wed** | M10, D25 (2154) | Je Tsongkhapa Day / Butter Lamp Festival (Ladakh & Tibetan) | `[VERIFIED]` `ju-lehadventure.com` (C), `kechara.com` (C), `zangli.org` (B) |
| **Kagyed Dance (2027)** | **Sun, Dec 26, 2027** | **Sun** | M10, D29 (2154) | Sikkim `07/Home/2026` Public Holiday | `[VERIFIED]` `complianceage.com` (C) |
| **Ladakhi Losar / Losoong (2027)** | **Tue, Dec 28, 2027** *(Sikkim holiday Dec 28–Jan 1, 2028)* | **Tue** *(–Sat)* | M11, D1 (2154) | Ladakh & Sikkim New Year (`07/Home/2026`); Nyenpa Guzom **Jan 3–4, 2028 (Mon–Tue)** | `[VERIFIED]` `ju-lehadventure.com` (C), `complianceage.com` (C), `instapdf.in` (C) |
| **Tibetan Losar 2155 (boundary)** | **Sat, Feb 26, 2028** | **Sat** | M1, D1 (2155) | Male Earth Monkey year (*Sa-spre*) | `[VERIFIED]` `tibetancalendar.org` (B) |

### Standard Monthly Tibetan Observance Days (Practice Days)
Every Phugpa lunar month (`D` = Tibetan lunar day *tshes*, accounting for *lhag*/*chad* — exact Gregorian mappings must be generated from the full Men-Tsee-Khang 2154 ephemeris table):
- **D4:** Turning of the Wheel / Avalokiteshvara practice (Medicine/Dharma day; major in M6 = Chökhor Düchen)
- **D8:** Medicine Buddha Day (*Sangye Menla* / Guru/Tara day)
- **D10:** Guru Rinpoche Day (*Tsog* / Padmasambhava — major in M5 = Hemis)
- **D15:** Full Moon / Amitabha & Shakyamuni (*Sojong* / Precepts day — major in M1, M4, M7)
- **D25:** Dakini Day (*Khandro Tsog* — major in M10 = Gaden Ngamchoe)
- **D29:** Protector Day (*Gutor* / Mahakala — major in M10 = Kagyed, M12 = Gutor)
- **D30:** New Moon (*Namgang* / Shakyamuni / Precepts day)

---

## 5. #23 Tripuri / Kokborok Calendar (*Tring / Tripurabda*) 2027

### System, Formula & Huge New Year Split (`[CONFLICT]`)
- **Region / Reference Point:** Tripura (Agartala & Khumulwng/TTAADC, IST UTC+05:30).
- **Era Formula:** **Tripurabda / Tipra Era (T.E.) = CE − 590** (epoch traditionally **April 15, 590 CE**, reign of King Hamtorfa / Jujharufa).
  - **Comparison with Bangabda (Bengali Era):** Bangabda epoch is **593/594 CE**, making **Tripurabda exactly 3 years ahead of Bangabda** (`2027`: Bangabda 1433→1434; Tripurabda 1436→1437!). Source: [Wikipedia — Tripurabda](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFnCEczNI1ZX_WdqY2zAu3RT1RXsot6C55sgdkTCUzG1HMO4wQkXj6SY7B6Smfmq6RBn0oRPNB-BX3HzmCF3XwOBzTDQOjj4dn32EPE8WX9z5yFfBqQgD5nHZ1ujiKSbKZdxMpa) (B), [Banglapedia](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQECIlYHhpH8BaQpSS8K72wJ9EfwSW0BnkxgZGQh3TcsFWDKyjOs8r8hYE4WQJh3TcvbPOSKlwTsDlg==) (B).
- **`[CONFLICT]` Two Competing New Year Dates:**
  1. **Historical Solar Tripurabda New Year (`1 Baisakh` / Buisu):** **Wed, Apr 14, 2027** → **Jan–Apr 13, 2027 = T.E. 1436**; **Apr 14, 2027–Apr 13, 2028 = T.E. 1437**.
  2. **Modern TTAADC *Tring* Festival (`Tring Bisi Kwtal`):** Celebrated on **Dec 22** (midnight countdown Dec 21→22)! Community news (`boroktimes.com`, `tripurastarnews.com`) explicitly reports **Dec 21–22, 2026 welcomed T.E. 1437**, which implies **Dec 22, 2027 welcomes T.E. 1438** (1 year count discrepancy vs April-start `Tripurabda` during Dec 22–Apr 13!). **Always disclose which convention the app displays.**

### 12 Tring / Kokborok Month Names (`Tal` = Month/Moon)

> **Honesty Flag:** Traditional Tripuri royal documents used Sanskrit/Bengali solar months (*Baisakh*..*Chaitra*, `1 Baisakh` = mid-April). Contemporary Kokborok calendar revival apps/lists (`masteranylanguage.com`, *Tring Calendar*) assign 12 native **`Tal*`** names mapped 1:1 to Jan–Dec (starting with **Talhing** in late Dec for the modern *Tring* year). Both traditions are documented below — exact 2027 `Tal*` lunar start dates remain **`[UNVERIFIED]`** (modern digital Tring apps map them either to Gregorian months or to regional solar Sankrantis).

| # | Kokborok `Tal*` Name (Modern Tring) | Mapped Month (Modern) | Traditional Solar Month (Tripurabda) | Notes |
| :-: | :--- | :--- | :--- | :--- |
| 1 | **Talrung** | January | Poush / Magh | Tirthamukh, Kokborok Day |
| 2 | **Talslang** | February | Magh / Falgun | — |
| 3 | **Tallang** | March | Falgun / Chaitra | — |
| 4 | **Taltung** | April | Chaitra / **Baisakh** | **Buisu**, **Garia Puja** (`7 Baisakh`), traditional T.E. New Year |
| 5 | **Talkran** | May | Baisakh / Jaistha | — |
| 6 | **Talyung** | June | Jaistha / Ashadh | *Ambubachi / Ama Pechi* |
| 7 | **Taltuk** | July | Ashadh / Sraban | **Kharchi Puja**, **Ker Puja** |
| 8 | **Talbang** | August | Sraban / Bhadra | — |
| 9 | **Talumai** | September | Bhadra / Ashwin | — |
| 10 | **Taluang** | October | Ashwin / Kartik | **Hojagiri** |
| 11 | **Talbung** | November | Kartik / Agrahayan | **Mamita** (harvest window) |
| 12 | **Talhing** | December | Agrahayan / Poush | **Tring Festival** (Dec 22) |

### Major Tripuri Festivals 2027

| Festival | 2027 Date(s) | Weekday(s) | Rule / Notes | Holiday Status & Conflict | Status & Source |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Tring Festival (2026 boundary)** | **Tue, Dec 22, 2026** *(eve Dec 21)* | **Tue** | `[FIXED-SOLAR]` Dec 22 | TTAADC holiday; welcomed **T.E. 1437** | `[VERIFIED]` `boroktimes.com` (B), `insightnenews.in` (C) |
| **Tirthamukh (Poush Sankranti Mela)** | **Wed, Jan 13 – Thu, Jan 14, 2027** *(main dip Thu Jan 14)* | **Wed – Thu** | Poush Sankranti (Gomati/Dumboor) | Regional Tripura observance | `[VERIFIED]` `yatrigo.com` (C) |
| **Kokborok Day (Tripuri Language Day)** | **Tue, Jan 19, 2027** | **Tue** | `[FIXED-SOLAR]` Jan 19 | Commemorates 1979 official recognition of Kokborok | `[VERIFIED]` `instapdf.in` (C), `drishtiias.com` (B) |
| **Ashokastami (Unakoti Mela)** | **Wed, Apr 14, 2027** | **Wed** | **Chaitra Shukla Ashtami** | **`[CONFLICT]`** `bhaktibharat`/`yatrigo` erred **Mar 16, 2027** (which is *Phalguna* Shukla Ashtami / Holashtak!); Drik Panchang confirms **Apr 14, 2027** | `[VERIFIED]` `dharmayana.in` (C) + Amanta check |
| **Buisu / Biju (Hari Buisu, Buisuma, Bisi Kwtal)** | **Wed, Apr 14, 2027** *(multi-day Apr 13–15+)* | **Wed** | Solar New Year / 1 Baisakh (**T.E. 1437**) | Tripura State Holiday; Hari Buisu (animals/nature), Buisuma (main), Bisi Kwtal (New Year) | `[VERIFIED]` `labourcodes360.com` (C), `wikipedia.org` (B) |
| **Garia Puja** | **Wed, Apr 21, 2027** *(addl break Thu Apr 22)* | **Wed** *(Thu)* | **7 Baisakh** (solar) | Tripura State Holiday (Lord Garia) | `[VERIFIED]` `labourcodes360.com` (C), `nkonehrsolutions.com` (C) |
| **Kharchi Puja (14 Gods)** | **Sun, Jul 11, 2027** | **Sun** | **Ashadha Shukla Ashtami** (week-long) | Major state festival (Chaturdasa Devata); falls on Sunday | `[VERIFIED]` `hyring.com` / `leapbusiness.in` (C) + Amanta check (`Ashadha 1` = Jul 5!) |
| **Ker Puja** | **Tue, Jul 27, 2027** | **Tue** | Traditionally ~14–16 days after Kharchi Puja (Tue/Sat) | Tripura State Holiday (guardian deity Ker) | `[VERIFIED]` `labourcodes360.com` (C) |
| **Hojagiri Festival** | **Sat, Oct 16, 2027** | **Sat** | Reang/Bru cultural calendar slot | Listed on Tripura school/cultural calendar | `[PROVISIONAL]` `tripurainfo.com` (B) |
| **Mamita Festival** | **Oct – Nov 2027** *(post-harvest window)* | — | `[COMMUNITY/VILLAGE-DECIDED]` | Autumn harvest thanksgiving; no fixed Gregorian date | `[COMMUNITY/VILLAGE-DECIDED]` `safarmentor.com` (C) |
| **Lampra Wathop** | *No fixed annual date* | — | `[COMMUNITY/VILLAGE-DECIDED]` | Ritual to *Lampra* before major events/household blessings | `[COMMUNITY/VILLAGE-DECIDED]` general cultural refs |
| **Tring Festival (2027)** | **Wed, Dec 22, 2027** *(eve Dec 21)* | **Wed** | `[FIXED-SOLAR]` Dec 22 | TTAADC holiday (welcomes **T.E. 1438** per Dec-start movement) | `[VERIFIED]` `insightnenews.in` (C), `eastmojo.com` (B) |

---

## 6. #26 Bodo Calendar 2027

### System, Reference & Era Metadata
- **Region / Reference Point:** Bodoland Territorial Region (BTR), Kokrajhar, Assam (IST UTC+05:30).
- **Script:** **Devanagari** (official Bodo script) + Latin transliteration.
- **Calendar System:** No separate indigenous numeric year era is used in mainstream Bodo calendars; the **Bodo calendar tracks the Assamese solar Sankranti cycle** (*Bhaskarabda* / regional solar months), using Bodo-adapted Sanskrit/Assamese month names (`Dan` = month). Source: [bodopedia.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHTmkS-mzx8eCJfwiXxhXcrnglHLekPMRluj3NDnJyjMFGMZ0kDujo2bQsMMJiAmLuwk4fbfcsLz7W7sesyViFypB1K6nqlm51oinMMxfX7FERC5NtWAzNK0v0IRzs1W404bx0IuZ2ZttUhw6m-fDE3XCjEF1R9kg==) (B).
- **Honesty Statement:** Religious rituals of **Bathouism** (*Kherai Puja* and *Garja*) are **NOT fixed to a single pan-Bodo Gregorian date** — they are set by village *Bathou* committees / priests (*Douri* / *Oja*). Only **Assam state solar/fixed holidays** (`Domashi`/`Magh Bihu`, `Gwthar Bathou San`, `Bodo Accord Day`, `Bodofa`, `Bwisagu`, `Kati Gasa`) have exact 2027 dates!

### All 12 Bodo Months (*Dan* / दान)

| # | Bodo Name (Romanized) | Devanagari | Assamese Cognate | Approx Gregorian Window | Exact 2027 Boundary Status |
| :-: | :--- | :--- | :--- | :--- | :--- |
| 1 | **Bwisag / Bwisagw** | बैसागो / बैसाग | Bohag (ব’হাগ) | Mid-Apr – Mid-May | **~Wed Apr 14 / Thu Apr 15, 2027** *(Mesha Sankranti Apr 14; check Assam panjika for sunrise rule!)* |
| 2 | **Jethw / Jeth** | जेथो | Jeth | Mid-May – Mid-Jun | Mid-May 2027 `[PROVISIONAL]` |
| 3 | **Aasar** | आसार | Ahar | Mid-Jun – Mid-Jul | Mid-Jun 2027 `[PROVISIONAL]` |
| 4 | **Sawan** | सावन | Xaon | Mid-Jul – Mid-Aug | Mid-Jul 2027 `[PROVISIONAL]` |
| 5 | **Bhadra** | भाद्र | Bhado | Mid-Aug – Mid-Sep | Mid-Aug 2027 `[PROVISIONAL]` |
| 6 | **Aasin** | आसिन | Ahin | Mid-Sep – Mid-Oct | Mid-Sep 2027 `[PROVISIONAL]` |
| 7 | **Kati** | खाथि | Kati | Mid-Oct – Mid-Nov | **~Mon Oct 18, 2027** *(Kati Bihu / Kati Gasa)* |
| 8 | **Aghon** | आघन | Aghon | Mid-Nov – Mid-Dec | Mid-Nov 2027 `[PROVISIONAL]` |
| 9 | **Push** | फुष | Puh | Mid-Dec – Mid-Jan | Mid-Dec 2027 `[PROVISIONAL]` |
| 10 | **Maghw / Magh** | माघ | Magh | Mid-Jan – Mid-Feb | **~Fri Jan 15, 2027** *(Magh Bihu / Domashi)* |
| 11 | **Fagun** | फागुन | Phagun | Mid-Feb – Mid-Mar | Mid-Feb 2027 `[PROVISIONAL]` |
| 12 | **Chaitra** | चैत्र | Sot | Mid-Mar – Mid-Apr | Mid-Mar 2027 `[PROVISIONAL]` |

*(Exact Assamese solar day-1 start dates for all 12 months should be cross-linked with Batch 4 / Assamese Calendar 2027 rather than duplicated from unverified tables.)*

### Major Bodo Festivals & Observances 2027

| Festival / Observance | 2027 Date(s) | Weekday(s) | Rule / Notes | Status & Source |
| :--- | :--- | :--- | :--- | :--- |
| **Domashi / Magw Domashi (Magh Bihu)** | **Fri, Jan 15 – Sat, Jan 16, 2027** *(Uruka/eve Jan 14)* | **Fri – Sat** | Harvest festival coinciding with Magh Bihu (Assam Holiday) | `[VERIFIED]` `niyuk.ai` (C), `sijouac.in` (C) |
| **Gwthar Bathou San (Bathou Puja)** | **Tue, Jan 26, 2027** | **Tue** | **2nd Tuesday of Magh** *(Assam State Holiday! Coincides with Republic Day 2027!)* | `[VERIFIED]` `labourcodes360.com` (C), `indiatodayne.in` (B), `assamtimes.org` (B) |
| **Bodo Accord Day (BTR Day)** | **Wed, Jan 27, 2027** | **Wed** | `[FIXED-SOLAR]` **Jan 27** (3rd Bodo Peace Accord signed Jan 27, 2020) | `[VERIFIED]` `assamtribune.com` (B), `byjus.com` (C) |
| **Bodofa Upendra Nath Brahma Birth Anniversary (*Students' Day / Chatra Divas*)** | **Wed, Mar 31, 2027** | **Wed** | `[FIXED-SOLAR]` **Mar 31** (born Mar 31, 1956); Assam official observance | `[VERIFIED]` `wikipedia.org` (B), `indiatodayne.in` (B) |
| **Bwisagu (Bodo New Year)** | **Wed, Apr 14 – Thu, Apr 15, 2027+** *(week-long)* | **Wed – Thu+** | Solar New Year / Bohag Bihu overlap (Bagurumba dance, *Gwkha* greens, cattle day) | `[VERIFIED]` `niyuk.ai` (C), `numoksha.in` (C), `wikipedia.org` (B) |
| **Bodofa Upendra Nath Brahma Death Anniversary** | **Sat, May 1, 2027** | **Sat** | `[FIXED-SOLAR]` **May 1** (died May 1, 1990; overlaps May Day) | `[VERIFIED]` `hrminfostore.in` (C), `wikipedia.org` (B) |
| **Kati Gasa (Kati Bihu / Kongali Bihu)** | **Mon, Oct 18, 2027** | **Mon** | Solar start of *Kati* month (lamp lighting in paddy fields) | `[VERIFIED]` `niyuk.ai` (C) |
| **Kherai Puja** | *Seasonal / committee-set* | — | `[COMMUNITY/VILLAGE-DECIDED]` Supreme Bathou ritual (e.g., *Ashu Kherai* / *Sali Kherai* / *Fagun Kherai* — seasonal) | `[COMMUNITY/VILLAGE-DECIDED]` `wikipedia.org` (B) |
| **Garja** | *Seasonal / village-set* | — | `[COMMUNITY/VILLAGE-DECIDED]` Village purification/protection ritual (often post-Bwisagu or seasonal) | `[COMMUNITY/VILLAGE-DECIDED]` `wikipedia.org` (B) |

---

## 7. #30 Lepcha (*Rong*) Calendar 2027

### System, Reference & Honesty Statement
- **Region / Reference Point:** Sikkim (Dzongu, Gangtok, Namchi), Kalimpong & Darjeeling hills (West Bengal).
- **Script:** **Lepcha / Róng** (Unicode block U+1C00–U+1C4F; *Róng ríng* ᰛᰩᰵᰛᰧᰵ).
- **Calendar Nature:** Traditional **agroecological lunar calendar** (*Dungkit Karchu*, *Lavo* = month), tracking floral phenology, bird migration, weather cues, and crop cycles rather than purely mathematical astronomy. **No standardized numeric era year** was verified in official sources (`[UNVERIFIED]`). Sources: [e-jecoenv.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFlpjZSPQFReQ2Fjg8eErDsOJUxIgROSYGOD7hNc-CKX7FEoqZrQxOVBtZC-g7qMueMcQcJ3ZemgTS05LfdYkVQl0xQVxOVPGTunZVkuXCU6qs1_32KGr5jp-sxXQ5xS0jKq4IpV86dMGSH8ZFdWLTxdJBVu4PqePs=) (B), [cus.ac.in (Sikkim University)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHMYEJrLT9PZM3iRbbdONOvz-G5zMLzVUl6CNEWkKbE7NCb59dvEIjwZoOcF7DWuM9GHtek_I7YjlRBlwDl97ayApGwasHo1wyviVCr4qN7zKLWk-oPj62KTIBwHVINhVLkMolCcsII8U_zNXNjPVS3uA5fLTd_EgsS3bVbjW9jbx) (A).
- **Honesty Statement:** Only **Tendong Lho Rum Faat** (Aug 8 fixed) and **Sikkim govt-aligned Namsoong / Pang Lhabsol** have exact 2027 dates! **Muk Zek Ding**, **Lyang Rum Faat**, and **Chu Rum Faat** are ecological/shaman-performed (`Boongthing`/`Mun`) seasonal rituals without a single fixed Gregorian date.

### All 12 Lepcha Months (*Lavo*)

> **Lepcha Script Note:** Unicode Rong spellings for individual month names were **not verified** in retrieved text (older web sources use legacy non-Unicode ASCII font hacks like `kRuiJ^ lav`), so only verified romanizations are listed below rather than inventing Unicode spellings.

| # | Lepcha Month (*Lavo*) | Approximate Gregorian Mapping | Notes |
| :-: | :--- | :--- | :--- |
| 1 | **Kurnit** *(Kurnyit / Karnyt)* | January | First month; **Namsoong / Nambun** marks its opening (aligned to Dec/11th Tibetan month in Sikkim!) |
| 2 | **Kursaong** | February | Etymology tied to Kurseong; **Muk Zek Ding** window |
| 3 | **Thaon** | March | Spring; **Lyang Rum Faat** window begins |
| 4 | **Sam** | April | Agricultural sowing season |
| 5 | **Tafaa / Naomchaam** | May | Late spring / early rains |
| 6 | **Bloong** | June | Monsoon onset |
| 7 | **Naamkum** | July | Peak monsoon |
| 8 | **Purvim** | August | **Tendong Lho Rum Faat** (Aug 8 fixed) |
| 9 | **Gloo** | September | Late monsoon; **Pang Lhabsol** shared Sikkim |
| 10 | **It** | October | Autumn; **Chu Rum Faat** window |
| 11 | **Raa** | November | Post-monsoon / harvest |
| 12 | **Maar** | December | Year-end; **Namsoong** transition |

*(Source: [cus.ac.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHMYEJrLT9PZM3iRbbdONOvz-G5zMLzVUl6CNEWkKbE7NCb59dvEIjwZoOcF7DWuM9GHtek_I7YjlRBlwDl97ayApGwasHo1wyviVCr4qN7zKLWk-oPj62KTIBwHVINhVLkMolCcsII8U_zNXNjPVS3uA5fLTd_EgsS3bVbjW9jbx) (A), [wordpress.com Lepcha months](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGT4VUe2ER0HlfEXxbeLkdme2Qjwu9_xRvxLi9YIk-_MIZhcHjAS-Cet819d_SoKqccLmO0Rx2Sx8CryOaMJumdvkIrHCWOgsrp5Djt2vy2lkNkmdynMtkafkezDuptT-z6ErpejDYSMsPiLt01QIOBuDG9o7Hmny6Z1g1MZ8VkuQv3klnrSw==) (C) — **note:** 2nd source is Rank C; cross-verify all 12 names against Sikkim University / Plaisier Lepcha grammar before final UI lock!)*

### Major Lepcha Festivals & Observances (Dec 2026 – Jan 2028)

| Festival | Date(s) | Weekday(s) | Rule / Nature | Status & Source |
| :--- | :--- | :--- | :--- | :--- |
| **Namsoong / Nambun (2026 boundary)** | **Wed, Dec 9 – Mon, Dec 14, 2026** | **Wed – Mon** | 1st day of 11th Tibetan month (co-celebrated with **Losoong**); Sikkim `89/Home/2025` Public Holiday | `[VERIFIED]` `sikkim.co` (C), `nkonehrsolutions.com` (C) |
| **Muk Zek Ding Rum Faat** | **Feb 2027** *(mid-to-late Feb window)* | — | `[COMMUNITY/VILLAGE-DECIDED]` *"Greenery sprouting prayer"* (Boongthing/Mun ritual) | `[COMMUNITY/VILLAGE-DECIDED]` `centreforcontemporaryfolklore.org` (B), `sikkimexpress.com` (B) |
| **Lyang Rum Faat** | **Mar – Apr 2027** *(spring window)* | — | `[COMMUNITY/VILLAGE-DECIDED]` Worship of Mother Earth / soil for rains & fertility | `[COMMUNITY/VILLAGE-DECIDED]` `ijarm.com` (C), `lbp.world` (C) |
| **Tendong Lho Rum Faat** | **Sun, Aug 8, 2027** | **Sun** | `[FIXED-SOLAR]` **Aug 8**; Sikkim Public Holiday (`07/Home/2026`); prayer to Mt. Tendong | `[VERIFIED]` `sikkim.gov.in` (A), `complianceage.com` (C) |
| **Pang Lhabsol** *(shared Sikkim)* | **Wed, Sep 15, 2027** | **Wed** | 7th Tibetan month, 15th day; Mt. Khangchendzonga blood-brotherhood oath (Lepcha–Bhutia) | `[VERIFIED]` `complianceage.com` (C) |
| **Chu Rum Faat** | **Autumn 2027** *(Sep – Nov window)* | — | `[COMMUNITY/VILLAGE-DECIDED]` Worship of mountain deities (*Kingtsoomzaongboo* / Khangchendzonga) | `[COMMUNITY/VILLAGE-DECIDED]` `lbp.world` (C) |
| **Namsoong / Nambun (2027)** | **Tue, Dec 28, 2027 – Sat, Jan 1, 2028** | **Tue – Sat** | 1st day of 11th Tibetan month (co-celebrated with **Losoong**); Sikkim `07/Home/2026` Public Holiday *(Dec 30 shares Tamu Lochar; followed by Nyenpa Guzom Jan 3–4, 2028)* | `[VERIFIED]` `complianceage.com` (C), `instapdf.in` (C) |

---

## 8. Cross-Calendar Boundary Timeline (Dec 2026 – Apr 2028)

| Date | Weekday | Events Across Batch 5 Calendars |
| :--- | :--- | :--- |
| **2026-12-03** | Thu | Tibetan/Ladakhi **Galdan Namchot 2026** (M10 D25, 2153) |
| **2026-12-07** | Mon | Sikkim **Kagyed Dance 2026** |
| **2026-12-09** | Wed | **Ladakhi Losar 2026** & Sikkim **Losoong / Namsoong Day 1** (Dec 9–14; Tibetan 2153 M11 D1) |
| **2026-12-16** | Wed | **Poush 1, 2083 BS** (Nepali) |
| **2026-12-22** | Tue | **Tring New Year 2026** (Tripura TTAADC → T.E. 1437) |
| **2026-12-30** | Wed | **Tamu Lhosar 2026** (Sikkim) |
| **2027-01-05–07** | Tue–Thu | **Torgya Festival** (Tawang, Arunachal Pradesh) |
| **2027-01-08** | Fri | **Wakching 1** (Manipuri) / Amanta Pausha start |
| **2027-01-11–15** | Mon–Fri | **Sohrae** (Santal Parganas/Dumka window; main day ~Tue Jan 12) |
| **2027-01-14** | Thu | **Tirthamukh / Sakrat / Poush end 2083** |
| **2027-01-15** | Fri | **Magh 1, 2083 BS / Maghe Sankranti / Domashi / Magh Bihu** |
| **2027-01-19** | Tue | **Imoinu Iratpa** (Manipur) & **Kokborok Day** (Tripura) |
| **2027-01-20** | Wed | **Gaan-Ngai** (Manipur) |
| **2027-01-26** | Tue | **Gwthar Bathou San** (Assam/Bodo — 2nd Tue of Magh) |
| **2027-01-27** | Wed | **Bodo Accord Day** |
| **2027-02-07** | Sun | **Tibetan Phugpa Losar 2154** + **Sonam Lhosar** + **Bhutanese Losar** + **Tsagaan Sar** + **Fairen 1** |
| **2027-02-20** | Sat | **Chotrul Düchen** (Tibetan M1 D15) |
| **2027-03-09** | Tue | **Tibetan Phugpa Leap 2nd Month 1** + **Nepal Gyalpo Lhosar** + **Lamta 1** |
| **2027-03-22** | Mon | **Yaosang Day 1** (Manipur, ×5 days) & **Fagu Purnima** (Nepal Terai; Hill Mar 21) |
| **2027-04-07** | Wed | **Sajibu Cheiraoba** (Manipur Lunar New Year) + Tibetan Regular 2nd Month 1 |
| **2027-04-14** | Wed | **Baisakh 1, 2084 BS** + **Buisu (T.E. 1437)** + **Bwisagu** + **Ashokastami** + solar Cheiraoba alt |
| **2027-04-21** | Wed | **Garia Puja** (Tripura, 7 Baisakh; addl holiday Apr 22) |
| **2027-05-20** | Thu | **Pandit Raghunath Murmu Jayanti** (Ol Chiki / Buddha Purnima) |
| **2027-06-18** | Fri | **Saga Dawa Düchen** (Tibetan M4 D15 — late due to Leap 2nd Month!) |
| **2027-06-30** | Wed | **Hul Diwas** (Santali) |
| **2027-07-05** | Mon | **Kang / Rath Yatra** & **Ingen 1** (Manipur) & Tibetan M5 D1 |
| **2027-07-11** | Sun | **Kharchi Puja** (Tripura) |
| **2027-07-13** | Tue | **Bhanu Jayanti** (Sikkim/Darjeeling/Assam) & **Hemis Festival Day 1** (Jul 13–14) |
| **2027-07-27** | Tue | **Ker Puja** (Tripura) |
| **2027-08-06** | Fri | **Chökhor Düchen** (Tibetan M6 D4) |
| **2027-08-08** | Sun | **Tendong Lho Rum Faat** (Lepcha / Sikkim) |
| **2027-09-11** | Sat | **Heikru Hidongba** (Manipur) & **Karam Puja** (Jharkhand) |
| **2027-09-15** | Wed | **Pang Lhabsol** (Sikkim — Tibetan M7 D15) |
| **2027-09-30** | Thu | **Dashain Ghatasthapana** (Nepali, → Oct 9 Vijaya Dashami, Oct 14 Kojagrat) |
| **2027-10-01** | Fri | **Mera 1 / Mera Chaoren Houba** (Manipur) & Tibetan M8 D1 |
| **2027-10-15** | Fri | **Mera Houchongba** (Manipur) |
| **2027-10-18** | Mon | **Kati Gasa / Kati Bihu** (Assam/Bodo) |
| **2027-10-27–31** | Wed–Sun | **Tihar 2027** (Laxmi Puja Oct 29, Mha Puja Oct 30, Bhai Tika Oct 31) |
| **2027-10-30** | Sat | **Hiyangei 1** + **Sohrae** (Odisha/WB/non-SP) + Tibetan M9 D1 |
| **2027-10-31** | Sun | **Ningol Chakouba** (Manipur) |
| **2027-11-01** | Mon | **Kut Festival** (Manipur) |
| **2027-11-20** | Sat | **Lhabab Düchen** (Tibetan M9 D22) |
| **2027-12-22** | Wed | **Galdan Namchot / Gaden Ngamchoe** + **Tring New Year 2027** (→ T.E. 1438!) |
| **2027-12-28** | Tue | **Ladakhi Losar 2027** + **Losoong / Namsoong Day 1** (Dec 28–Jan 1, 2028) + **Wakching 1** + Tibetan M11 D1 |
| **2027-12-30 / 31** | Thu / Fri | **Tamu Lochar** (Sikkim Dec 30) / **Tamu Lhosar** (Nepal Dec 31, `15 Poush 2084`) |
| **2028-02-26** | Sat | **Tibetan Phugpa Losar 2155** (Male Earth Monkey) |
| **2028-04-13 / 14** | Thu / Fri | **Baisakh 1, 2085 BS** (`Opt B: Apr 13` vs `Opt A: Apr 14`) |

---

## 9. Explicit Gaps & Recommended Follow-Up Checks Before UI Freeze

1. **Manipuri:** Pull a printed 2027 Imphal *panjika* scan to confirm (a) exact **MPK 3424 vs 3425 vs 3426** convention and Chandrabda number, (b) exact Imphal lunar day-1 dates for all 12 months (verify no ±1 day sunrise shift vs Amanta New Delhi), and (c) official `Maheigi Lairembi Khurumba` date.
2. **Nepali:** Confirm official **Nepal Panchanga Nirnayak Bikash Samiti BS 2084** release to resolve the **365 vs 366 day** / `Shrawan 31 vs 32` discrepancy AND verify any **IST (+05:30) vs NPT (+05:45)** shift affecting Gangtok/Darjeeling Sankrantis.
3. **Tibetan / Tsurphu:** Check an official **Karma Kagyu / Tsurphu (*Tsurluk*) 2027 almanac** to confirm whether Tsurphu places the 2027 leap month differently from Phugpa, and double-check Phugpa `12th Month` day count (`29` printed vs `30` calendar days `2028-01-27`–`2028-02-25`).
4. **Santali:** Keep `Baha Parab`, `Magha`, `Erok Sim`, `Haria Sim`, `Janthar`, `Dasae` tagged as **window / village-decided** (never hardcoded fake dates), and explicitly surface the **two Sohrae dates** (Santal Parganas Jan vs Odisha/WB Oct).
5. **Tripuri:** Expose an explicit era toggle or footnote for **April `Tripurabda` (T.E. 1437)** vs **December `Tring` (T.E. 1437 → 1438 on Dec 22, 2027)**, and confirm whether Tripura's official 2027 holiday PDF lists `Ashokastami` as **Apr 14, 2027** (and not the erroneous `Mar 16`).
6. **Bodo:** Cross-link all 12 solar month start dates with Batch 4's Assamese 2027 ephemeris; mark `Kherai` and `Garja` seasonal/community-decided.
7. **Lepcha:** Verify all 12 *Lavo* names & Unicode **Róng** spellings against Sikkim University / Helen Plaisier (*A Grammar of Lepcha*) before displaying native script labels; confirm no standardized Lepcha numeric era exists.

---

## 10. Consolidated Source URL Index (Returned by Search)

- **Manipur / Manipuri:** [labourcodes360.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGmAy5wME3CxSAw3OqizZg5qHF4X6L5WG6WKnu7oFqRJ4XvbUJGd5XGmtDe2n831v7DREfi1odlUBc3E-iTpZTG6lePX0RIy5cBYQl4B9sscirYhTrnBuFwnphTsJCC9oUHnuxcAAc=), [savi3hr.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEqNStpjU591qFXKtHdy_UyfczzPVhPXGatLEjmH6OZbO_3ntuPpS0OE-hbd15McmtrGUGXrY9sFZo5YeE-Bs59RjCAL1aPbSlmWxfkpVyif0uN1nf4nQ1bMsc=), [offdays.io](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHVwNZFIFt7ACmgwJMbgw_0JMv6Em8qhyZqk2k9vCllz2bqwE_6xYYU9pEQHwCrXAU2e3DDPwqrTG-AcrsFnwmFJM9BMKVIQLUM8IzRsFv8ninA4KNVNgfnjCc3PVSSugZvaMVlKNS_xf7yW1yKziy95oTR2irY=), [mylabourcodes.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFHS9RAYpytN_LAwV96WJwVJ-oPW8CkbjsdySQKMDySdePrB-bQQng2GiZoyl871qVhxVfUWrvNpljKJEt8XBplABBd-O7qR1lvaiDQql2pIRDs-Hk67ST6tVumemOBZjNkQ==), [hrinformative.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEVwa0kFwCsQ7H2_Irn7vyS5hpJbP1Mo8CMuaOFtH_eeCXdwSJV73_F-uRVLuXjIlTmIEQG6lodXh7x-00XS8gHKlZRGgiyxnJ71Wc_-MI4kcI1uyW2dMQUqXikmJEk628CNP-aAvEkzgxnrg==), [manipur.gov.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEgzSmnJLgLYdA0g4PvorClFscA5BGOsWmEVm3DqNFQsRCinTdN_7tnzDDh36cVGIvz9hfHi_bn_wOr0iyxCzCymFhROMUhU1MN4r-SYmMfjEfNyr5AYsIiJonygLou2xE4unorYZR0fSEd1RLwKy6RQB4qAIxffnRqupI5qQ==), [mygov.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFTp_zs7AZgMYzDyTYmktFYCbQ6l-tEK2bfW39tk08aIBpSa9VPKBl4YgU1BICUsX4Xktr7YssggAfLC4sashVNKOQrAcepXH8LTQd3aT5-fTxM13n8NrAeUBHa-R4VVCupuS7nsZgN-x3mGjw==), [manipurtourism.gov.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHM-adHwU1BIaISGK9L6NEjIcRLD2ObNGEdBZ6YTsjPNUFgV7jdPSlmM9jsR6xTwKx6FX00H9oN2lne5c_uGzUCsxDbf55yHEmZknRzCpquGZN098K3FJPQqAZDXnZISl4aNiY3jQMVGB0=), [manipuricalendar.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFV5aD053tE_eYZ_B0lxHjhQ7lFTm7ldjm7jedPK7kSzLey4A8hToU1fzlfh6e-g1pqnOPQLxj8AG-NSLAvbyzF5bm9EPOt3aLkJR92ZSvclZzsqCWtk4_k70N-xCqeTpI9hFXsND2-1QTS_B2VfPB1GYVX2ASeekwl2w==), [e-pao.net](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFe2bHZDYxArZJKygEuynAZIKXdyuLX45khtnppAbav_sekYXOxluvHozpQl3Judz8ycfnpiwH01dMdas6WQunDbdBlLn6xtQG10CL8Dn9V0YofQpQ7RDXTBCFEy5aOSnovq5rH1HrQDfLlb5jB2-lUhonVdMdpYeFK-jY2Ootn1yaTQudh46MYxSjwlLOcRZlwU4QkxmGNGPPgsgGFK4S6NDdv-J8oaF32g2gYT2l5Z3yN7_BxEVICCOwQgC9zEXAdSvPvdu8iMUYM_VAXSkfE6g==), [Wikipedia — Meitei calendar](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHIFBNBhHf_zP1No3iB_XohQJjbgrSZyscGfgTrsmiaKzQVtbuNA_QctXmVhCTUsC9BAW2Er5ZfLGKrr799VoFVucazR_PhGwXTU4Sqkk1BLEr-A52bJOX5rParSyUjdkJxA==), [Wikibooks](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEB-UIVQozNl9HyhKMEGldphRGR_I8hHzBZptqUJFSYPDGO_B5QJ3Mypv3M02PPxF8i-IOvYQ9CoSoPj1oeivxxxqykWPnaYIVkyZK1i_ZIQTbh2LjfDZkoffiYF-vLeeWXQMfZ-vj879KoxLh_FtPvgg==)
- **Nepali (BS 2083–2084):** [englishnepalidate.com (2083)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHoVIgkbR3e-WAI_UWshHJ_vHArLI67IsU_uLi3YGu8di3-pmksv-ygcP340DozZAB-MZZTv_yEXWbbygDmCoh83lsWB2Hi3tHCC7KPuyzjnk__uRwyFvSifhrNnqo=), [englishnepalidate.com (2084)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQErZ9WtPxgC97PilvVhMTxf1HIEnbroiLtgeyIbrw9LWXUW8RcO37PBTkz2RMQ6R6peOZQTDs0wlGOvT6bgC9ADN_fgjFnAPjacw7_5cQ3J3h94aAHy_XqGNb6-qJaBKpWBbw==), [nepalicalendar.com (2084)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHrDXByZf0tIwooGhAmlCIULH6JC-gWtz4jaFDJl5VMmyiby8j2k7QOVxTexcs7oG83ZtK5XnmH0zkq3hEOaDgSKl5uHOI8Gm6tBUQ8s2lJB3Ip47AV0QRQoF1BrVbsA-LCCkkFEtzpXKEYR70WCkdD), [saralpatro.com (2084)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFR68B6-R3qDA5xCrE0Hg_Ks2CO7GS6koRZut3AcAPYdn6dG0XQP0uq0Ci4Hw8XHKTvQxYm3K9aXuN6jI6-Z0DawYNHI3VTwpfQxpCAh7WsjS4gwDg=), [goreto.edu.np](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGiJoYGHbF4r5O2meH9zPypDdv4YGOnfOq3p4xXKCkTXK4Xs3E0mg2GOO61na7FtU2mvx6zbfLWV37DdATeRscSUFvSPDxkIFMY_zWKffh3x1RM1VRJQOfbbAXK1haZsVtoJ7AJZlFYHrW1JA==), [bhitta.app](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFca3GsUSC9J_sBhA7tp6jIuOgWtxwxhqGQ4hqZs_d140RLRNViVOKeRWimxH9TdjNgJZb_NBuDITJfcEAOxGUIh3rRJyXdr9KslQ57_1abRIullcEX3th9KkV7bzg=), [nakhatra.com (2085)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHE4cIBWYMYd2Ki3IBWQKJKzRHLL4K2c0o6Hv9KCN7VM_OHRE4dP6FYRNT9iz3e06bIEzbJxiIrs0y6mBGD3XHvr2qo9lB1Blf2tm6C3AtyrzdkqIy852s4DLs2VDg1g==), [trisambat.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEuvdIUsXHHHpDrzbSpwA5L1ls5k3xy8xknqM2vGO3mAL9-T7xk4qsOlicaFkGl5E5UXNHk8ziDeIWHAYuMSixK8wR3lrHFvlm7PyT2NRe1jAO6SH7yVDKdcZWUKrKZJBtnzpnwNvk2WOvUOQrqUg==), [aajapatro.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGuLPw5GN8ekfZQwE53EKByenCoZTiEhzRPm6YD7tVu21UZ69sVJzVzxnsEH-jHjqhP0IdzaVVXzbck4fHtHOtBjAD0oX-oe43IszBh1IKo9_YFrHVYUp6DQ73RHX5YfqqWOHPZ-W6_kBY=), [lokoon.com (early 2027)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGTMFgynjp8dxz7Yf_ArWSZ9SkSwT5uR8ASrNBpGHr637vsC5r-4fqw0Hr0hSIu1Eg___F8uS8fofaq-bgNPc0DI26FxSNmXnRAKX7N3B3urxD5DndscprbuIO6dihYgKd3rS3TGRPfH9OF_pk=), [lokoon.com (Tihar)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGKxdH4es8EU6Ar8aKdGtzk36vLz8FKTFvVyxH8J2tVZvaZOKBCHCDEBDFrWaeAU7x3NFquTcLphNj2rds8928-TdiPPwOOaVFjgmINXRSP7DGsLDFiOa4p4ys=), [time.now](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEwOmibqGApSzH3NZXP0N6hu2HFG-ewFrV1MaJKkQ428SW0xOewa26ac2ubMaxXFtjrlfjDfagrxxA-N2U_Yr6c1ttB7jmYDcTotVmHS8iN7cmmFQzwxi_savop9dfaXX0=), [wonderhikesnepal.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHMvHnidqM6JgoOQbleQ5WxlZn5-wm90hENGS_47OLRYaXsKQR0S7wqOvXjVEDYvN9AdlWHwC2el9MAnLboBhc1RSfaHpizUEKlgPaOg2VybnA4Xu3X-h8y_-GoP9R7QmuwvS0fXUcpWpomTXMV), [mypanchang.com (Amanta)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQG4oVOjw3qChSoErwWmXe4dbcwV-iqp5esliMGwsJr-gal6IjHQyqPSRAs56x905iL10kQ4tbSpadMTcscp3OKe81epA9Mly0_ccRqRsUXwsLfsVcFp0XChL29rxGZ5IfH2Mwl9txHFSB5yaQg=), [timeanddate.com (IST vs NPT)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQF79z8SwGUY5B3JiqeNxHMbfsq9Sq464eHWfELXTshRQytrEH4mGao9ya969E2EyrtjVeuf8RD1DwKZSmTUZfmJEpLvT1sZibJd0UETcYy56JK_b-ai8vyRmPPpXo8eJNnmpd3y2Kzdo0dD7IruUOqBhW8LdoqBUKVE1g==)
- **Santali:** [bhartiyaheritage.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHNEoX5S--V313ZMdq19hctvx_9SXUcFnTk0R1bOMTsDPdSxUtH_pF4HmGTnSWffeYesKH7HNU-Wf53Pcr81Pc6IoZXa3lRoPBX1o5hEh-87mNVXjC6AGbXSbPoW9PT-jOZcz9DZvFJYTjjkyOwgjA64h-T_3gwu_7MOevL2jgCt2LQ8wflQW2eV5hJMuZjfZdJDWnKwF0m8YQVrA==), [wesantal.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQE6sIldpo6ahouX0KVCu0MFXExzTTw3igIB-f0GQg3N2bhGVxmfJ1phEiAl2ynMSANq-1i63vKmqkr0uJr2tqnAP9iWxJJ96f2QlMPrzmEYfgv3dtLeFzAhX5L-qA==), [vedicgods.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFqhoXSIEx5kyjwF4IVM7mNpHrbPyiHaZ4r4LbrCmWqYWEpEOWppq6xbg7_mEHJz_mgkuyRfCi7JofDuYkpQJGF4jSzBw9up9FOtGgG_zCpa3z8NiGlb2Fc4nNhYqhyPQ==), [odiapanjika.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFjKpeu7NROQ37tKCyGyt--DpRwtW6J9YsSd0uKXKb8erVwY4_-CMlSKZwUYlxgcWXHUAOlsQKJGsb4deYwZan54zt2Ey3LLVLctNsANLDhLtu8Ed_7-YC92jSW-N7Z8kVguuSuJOrCnLAnw4zUZLSgG5KTIY8Ubcj6mFmkK4rw98O9VszvWQM1), [outr.ac.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEMGzjnKgv9-pIH6RO45_P6p94O6SQ55-0xP-U1bdUzAw77w5zkFy5QP0ng00EuWDIkMXgpkuHadaz2H4TDj6qFVr25FiweGm5MR1INNGdqdJdRlww_g_2gL6AsPID0BghbuijDbx3U0aw7Biw2Vwbm-PrBybGnRA53NktbUKA=), [wbcalendar.co.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHM_ZJAgrmW9n7yvO6I9-ogsHHoq3DlzP676fdlWWl8ENOTEWMN-BZsvLG-wrVPkVIUrNOndSWtTJxrdbDf62Cb4nL2KriwgLooy4X-zzo=), [labourcodes360.com (Jharkhand)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHsmw3nFUa8zs-qg67-dQ6ymRxc5DNQsLpByS4L_g5Aab5MxTpKJ7XeSdAwBQeO7Ylat2szovq4NMg4uvAcQ9DD5o5NJDjAYPOgEtc-Oq3EflrM9X3mDNoUFdLACKCYaPXeXbWuPOt8), [aiswacs.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHFQayUXdKoPKBJm7o_JA_pnsOpcStajhM0nh65dO1S4E0z7DFOINlyPTvwTkZIjLa9cs6yk3fBgm924HCDrkoNllKKDQz9PMbvys-x0-G2bj_a10_ULjdmsixLyheFkmyE), [jhargramtourism.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHCHuLa4B-UjGxMT1n2BZJ6_u5fKOYv3dZiAWSB-8BWKWVF1UTLNcAoB4LKEG9jBbxQe6nyTJEDJTZTMolw4QcTqJIlYqeGtQopE_fDwJ01xh15kpShxRDiqWLLfcDoSIdbSCK1y8IMSg==)
- **Tibetan / Ladakhi / Sikkim:** [tibetancalendar.org (2027 months 1–4)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQG7AXQjPg_dPnBJPQ-BaEBWhR-BCWRWzhOArK-Swsf4mHOVRdQdN9eln0P_eXaOa0FJ4t3BC8b1KKS3kJtV92plCyGFnBYVlWKMdRotfZXiyoPG8D-M-c=), [tibetancalendar.org (months 5–12)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEzOTx-rSjAriGLUOoppPq1Zl_eiLwrysA3g41UZBeFQAF4SQa51qDHLg87nBGjxCueJX1c54ZSLrVXEc0KYKokFibMbYyPeRLDJoguNUeWwauGhptAFJs=), [tibetancalendar.org (2028)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFzYbSK0a-kxuYmlCBETEPLN80OOcmBM1oVq5uYwxTmc80Zf7-pETmDTDVluWlRa5oXgdZVcNMMmswKDfKnTyHz3OCC0JOC4CAajAjXiaHEbXYS3FCwlFn9), [mandalaatlas.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQG9VHOH9GogGmOzVzxc6bfeNX2RrTiHfA1DIqV-YU4x3UnSLLkEaYqkC_95c8gdnEK6XosaUp38mdapsEbA1uUxCs_m0QvWB_fG2kF6WR8J2XveVM4hEEBluRyYeiOsfhl81yfjkrBKmHHo), [zangli.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHAzTgY-B5cLsXpgyDkABTri7QsipP7t5suSDJRgEQIcREPV1tWKqIjPwA_8VSW3BCAefbQ1uINHsBloVRsouiis656AfUCZtHd_Y6fq3yi9u8=), [ju-lehadventure.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGc-ajEkTLacjgY3Ye0IdCcTFjkViLlftCgRCyXU6pN0gLNDFJLlAubvOP8zs7qjDOtVqSGXFiDA59qwLNhaLylKjbZwIButBt2B7nFFhC8Hd9-R-IqcLtszFK6c0WnJlT7pzwKKDbzAbeqjhppBqx6RBnkQFVTzCUkCB), [complianceage.com (Sikkim 07/Home/2026)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFbIqiO8W0xm3BBYCHekE0j27oLhbijRjvVo3y60zzPNXfbpTq8ZfSjPUnmypoLBVqOKA9YSti4_C9RsJbNbCfWNW-MIHurHHTq30Qye75v4akaEYieESgZfjKwcWHioX5LUQSrJpw9JO-yTeovDYlXNEsVUwDk99A7ZTL2Sj3tO1A7), [instapdf.in (Sikkim)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGjvug4baWKMG3k8bWiROnIzODJOj6CxdgLfxM7PwjrPp9NV8tG6UtdL3CjFG3NcEnO6c9cgYzJFvki1pAHTqU1oLOO5VNTi0n9GAhpEFvJ0fGLQoDK6Lc6niXoCS7e728kpoepiFDwEaw6daaEA==), [dalailama.ca](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEafwP9hCj8hE1WBS9dX6_qY6fvxnoAfZuMBXB1En2v9dbsbwVSWxsGXDgbWCGCUts7xLTJ22hKxZwRzghwTl3frulWyRl6O8MVifZoEaVV9Trkj3pA==)
- **Tripuri / Kokborok:** [Wikipedia — Tripurabda](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFnCEczNI1ZX_WdqY2zAu3RT1RXsot6C55sgdkTCUzG1HMO4wQkXj6SY7B6Smfmq6RBn0oRPNB-BX3HzmCF3XwOBzTDQOjj4dn32EPE8WX9z5yFfBqQgD5nHZ1ujiKSbKZdxMpa), [Banglapedia](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQECIlYHhpH8BaQpSS8K72wJ9EfwSW0BnkxgZGQh3TcsFWDKyjOs8r8hYE4WQJh3TcvbPOSKlwTsDlg==), [labourcodes360.com (Tripura)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQG0lYBuesUlJtiMZWOZ5fLPCZ7M7tY11cu8hbGMjiqMHeQaB96tTGbp8igLEaM89abjGe-LjNXfuBsICPSKaD624T7ljCNGlsP1Zf5uQ39kKKsQYAtMQc27MFgmfaZkRHSqYN0SMw==), [hyring.com (Kharchi)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHCvqn2ybic8eu0jOD2hf5sxRBJeX7ULg2SN9OxPhE5iAcqaJE22mNhgS4rO7wfTED4O5C9T6QN7m9Fc0-KTAF7mFX6lxoBa-ah5UGsZLD56kg-N3VS4rop4i0ROXdoeMzM9dngJ6QQ=), [dharmayana.in (Ashokastami)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEstCWMqC1RT6AQWW94lgK5mci3_BBO832SgKrjzKBIk1pLrdjgtBwnuGJMOxLRfv3SC4mnDkBaqD9v5Dzz4EC0SClJoMMlAjqQEJohU0wtCa2prh2wgjoyGbcmwmYQB_XaEg==), [tripurainfo.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEpROoNnuXGAfoKoGX4SMSC6TVnxADQX-v-jiYYS8V7TGl4LkeOlMFF9oPnqqVXZhwW2M6xZQiCGpGHze-4BpitjP8AlGwJiEiI_1G_itUXg0t3h2s809QxuaYEgsA8Eff9VFfbqFv3FLVjsgFbDTgTdlEncgfayB31FIjN4RHl5LqvI4QzEeOP0PkvLexEPKe8Gc53eyhV3EfOWHXMrYjadjy-LQxucRxhyZBgaldwHUlPccVCGY1uN_y7cyUxyTCj1MALrkn-F8QGsO5BoYODcWqZW5wosWWiUf3FwnT0or7K0pkb6Sy6SAk9OzMzYWXUsQ2DXA31XEJxGS2l), [boroktimes.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHXjKgC-nshtlkS_6yCGBs0V8IltBYf7-8eOu-6D6T5ZS7cT9MQLv95XPSgM0q8tXb3p_pkMeyeuu6POuDHYjQGqdKFe_CbSlO9m4BzOljlTIro3S_UKwBFTuj2iF9pXRx7DPKAbY2icXvELDH9p8_0dnieYCzzidz-uJo1sI6V7DUst1xu1wkSVZd2dssa3nKpOG_4NG67lV4-SRPppy19_1xEcoPD27Pr4F190w==), [masteranylanguage.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGjh4afBxFraTibxBZhNusjdJKPev1sm5B67X1tPB4FfH87U2dPvBWYt1G7J4Lf5K1qQO4mGSTnosZ1FSpcHSKrdNfTbCrV9o2eGJqnkPnQpEkPSGTzzK43uEh70q7vLtwYGvkZ7m1CGbUpLiQ7tz9imbkrXOI=)
- **Bodo:** [bodopedia.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHTmkS-mzx8eCJfwiXxhXcrnglHLekPMRluj3NDnJyjMFGMZ0kDujo2bQsMMJiAmLuwk4fbfcsLz7W7sesyViFypB1K6nqlm51oinMMxfX7FERC5NtWAzNK0v0IRzs1W404bx0IuZ2ZttUhw6m-fDE3XCjEF1R9kg==), [labourcodes360.com (Assam)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQErdg83C_jjC-0C4rNNzU4486IAQV7EMql0N_Yg-gCJBmPGtWjGaD-XYfnn4b6pHKJInB7JlB9ItYCMYgAuNBkA-P2rqywZEhvg6ZpokLcX9VfeGmFpmpm9-KZxwgnQjDzRf7vV), [indiatodayne.in (Bathou)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFdMoJiqr16uS6CstfPuPVkxJQANObqAKEkQj-QuiczZwMwWGwBGoq3IOJhuamy28pGp8guhM_qskYReW-LlQJlEvNTuRMVw0w4UdfjRa55R4ZkjmkAjH8duEQjN_vn7oz26qNwk_RiML9YF3KhoX9MJnIy1B1K_-s2w==), [assamtribune.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHe7W3wLUfExrrjQgm936Xsd2nDX1IprEEoEiAU2jjISW-hRKzgCUN5yQMZy5HG7sIhm4x17YgPDGquE7vHC-ZAp2LXjNfxkNE6F3v5jxiFllWPKOUGgsYjN-thyR64XYyi_a_rkoK8se88MbsS5nlFeb3A-cPJnBPf0BX3E9ygpSHssYv_csSNegHdJy_i_KYnwKDSUShJ0xK3JxN_2Q1WiSI=), [niyuk.ai](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEma8WdHRD-HPn0r11IIb_YUo9uoXN9824C_ymSxqmsBuBboDT3_8_5Ag8f8BtguywwLPNnTKtWJ4kHMoLNdOfZ2mD1dAyHRPVpBqUbnYffu_9bCy8oagtb21qFJ2lkrWl4ti8=), [Wikipedia — Upendranath Brahma](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGpKrgSbJF7Y2nAvXEe5tlThsrOMpAuCKRge7TUgeoT1QvbYSe7zsCWrYLOV1eMKaKKjU5vfDAnKQd6qNJIOrfiLxJOXpN-TyiQ7vfADZwyFibEXe_6a_CZxRU_tuXR4-z78IIzgvM=)
- **Lepcha:** [cus.ac.in (Sikkim University)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHMYEJrLT9PZM3iRbbdONOvz-G5zMLzVUl6CNEWkKbE7NCb59dvEIjwZoOcF7DWuM9GHtek_I7YjlRBlwDl97ayApGwasHo1wyviVCr4qN7zKLWk-oPj62KTIBwHVINhVLkMolCcsII8U_zNXNjPVS3uA5fLTd_EgsS3bVbjW9jbx), [e-jecoenv.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFlpjZSPQFReQ2Fjg8eErDsOJUxIgROSYGOD7hNc-CKX7FEoqZrQxOVBtZC-g7qMueMcQcJ3ZemgTS05LfdYkVQl0xQVxOVPGTunZVkuXCU6qs1_32KGr5jp-sxXQ5xS0jKq4IpV86dMGSH8ZFdWLTxdJBVu4PqePs=), [sikkim.gov.in (Tendong)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFZup1H8LGbThnQFyZlf6IJTbJ9vFCdb_7g_AxZCm73wZb5aM-JnDSFSQq7f3DFUwFIc0oZI3PVkpucDVNksr_C1SBLedKlyMl7Ge_l1x7IH3SpfaEap0LrR22wYrcFOeYmPNV_bLtf9HBlMT11HGYCpvY0DJRV7B-a_e3T2s_rcDl3iXbGUtAabcl8xDyUeOs3mfq1Xa1RjdDLku4VyJ-0k5k2EDMNGOhhia77cgeptSvb7e_HObOZtvPhoiO4XckxDAx), [centreforcontemporaryfolklore.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQH0LZelu3U4FxnymkyGTfHu1NNqjgJplSZwjFPRGJb7hU6jLKJrL2owhinO1EE4dSEfeAWRMRRLONhbHkwJfvzEFcPobTeDHNA2atr5LkYw62TCbIj1t3aM0RPVZrl2BAQCB-QoZpaFhyhnD2XXAst3gqO0XPNk6Vvyk9oeI53CyuaoV6e6sW2EVLehOKZcXr9h_ARSoedXNT382iYWsq4Un-OY3Yd3Q75KNpZybq20I2jV6Bg=), [sikkimexpress.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEnPQ-jrEsxfEMGIJSAxQR51mlqldxsIwGZ2kZZFWqyfBrYr5Cq3x6swNrH2N3kbYWiemFLjX9Le7WYlI9xFPeKtq15b2d6c4nJ5d3wUqkcwGspz96X799yuKRXVGOFitHbq5729bKnafmdRVo3NIIumAMk9vIh8nCVh2felMZPwUjgQawrh5-NxmSwzyTUfi5O6QDSjjqrbFuOTJ), [sikkim.co (2026–2027)](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFyWOIrpfXImvtNJiNryDH13KcOlUS4HfCcOrg5H8WOUzikRQ5rdc_Ma5W9M9m_Q0uuxntVne1P0hwBVAGpCZAdm_Yhj-rr5yMkvLlQ3OKVGZXoeTMQ)
