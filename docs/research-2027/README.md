# India Calendar 2027 — Master Deep-Research Pack (All 32 Planned Apps)

**Prepared:** 2026-12-30 (IST, `Asia/Kolkata`)  
**Scope:** Complete end-to-end 2027 calendar research (with Dec 2026 & Jan 2028 boundary transitions) for **all 32 apps** in the India Calendar 2027 blueprint (kept by the owner, not in the repository), backed by:
- **Local JPL DE421 + Skyfield ephemeris** (Lahiri/Chitrapaksha ayanamsa)
- **DoPT Central Govt Holidays 2027** (`F.No. 12/2/2023-JCA`, 16 Jul 2026 — 17 Gazetted + 32 Restricted)
- **26/26 Indian State & UT 2027 official holiday notifications**
- **512 KB+ of URL-cited, Python-weekday-verified regional research reports**

> [!IMPORTANT]
> **Saka 1949 Rashtriya Panchang Status (checked 2026-12-29/30):**  
> As of 2026-12-30, `packolkata.imd.gov.in` still lists **Saka 1948 (2026–27)** as the latest downloadable PDF (`EnglishRP2627.zip`). Saka 1949 (`2027-03-22..2028-04-20`) PDF is **not yet published**. Every post-`2027-04-20` astronomical date below is therefore **calculated & cross-checked** (`JPL DE421` + ≥2 Rank-B publishers + official 2027 state holiday notifications), never falsely claimed as IMD-1949-verified.

---

## Navigation — Complete Research Files

| File | Coverage | Size |
|---|---|---|
| [astronomical-backbone-2027.md](astronomical-backbone-2027.md) | **JPL DE421 exact seconds** for all 14 sankrantis, 5 equinoxes/solstices, 29 lunar phases, 14 amanta/purnimanta months, **all 5 eclipses** (incl. **Aug 2 India partial solar eclipse city timings**), Blue Moon / Black Moon / Supermoons, and **sunrise kshaya/vriddhi Ekadasi/Purnima/Amavasya audit** | 9.2 KB |
| [01-north-lunisolar.md](01-north-lunisolar.md) | **#1 Hindi**, **#12 Maithili**, **#17 Sindhi**, **#18 Kashmiri Pandit**, **#19 Jain Panchang** | 79.6 KB |
| [02-deccan-west.md](02-deccan-west.md) | **#3 Marathi**, **#5 Telugu**, **#6 Kannada**, **#21 Konkani (Hindu + Catholic)**, **#24 Kutchi** | 104.6 KB |
| [03-south-solar-and-verify.md](03-south-solar-and-verify.md) | **#4 Tamil**, **#16 Tulu**, **#25 Kodava**, plus **#2 Gujarati & #7 Malayalam** 2027 verification | 53.1 KB |
| [04-east-solar-punjabi.md](04-east-solar-punjabi.md) | **#8 Bengali (WB/Drik/Surya/BD)**, **#9 Odia**, **#10 Assamese**, **#11 Punjabi (Nanakshahi 2003 & SGPC 2010)** | 49.0 KB |
| [05-himalayan-northeast.md](05-himalayan-northeast.md) | **#13 Manipuri**, **#14 Nepali (BS 2083–84)**, **#20 Santali**, **#22 Tibetan / Ladakhi**, **#23 Tripuri / Kokborok**, **#26 Bodo**, **#30 Lepcha** | 90.8 KB |
| [06-meghalaya-parsi-hijri-gaudiya.md](06-meghalaya-parsi-hijri-gaudiya.md) | **#15 Urdu / Hijri**, **#27 Khasi**, **#28 Garo**, **#29 Jaintia / Pnar**, **#31 Parsi (3 variants)**, **#32 Gaudiya Vaishnava** | 79.5 KB |
| [07-official-holidays-and-astro.md](07-official-holidays-and-astro.md) | **DoPT 17 Gazetted + 32 RH**, **26/26 State & UT 2027 G.O. notifications**, cross-state collisions, eclipses, supermoons, meteor showers | 56.0 KB |
| [../../content/reference/calendars-2027-master.json](../../content/reference/calendars-2027-master.json) | Machine-readable 32-calendar master catalog for scaling `calendar-pipeline/` | 55.2 KB |

---

## Master 32-Calendar 2027 Matrix

### Category A — Core Calendar Apps (15)

| # | Calendar | Region | System | Script | 2027 Era Transition | 2027 New Year | Ref City | Official 2027 G.O. | File |
|---:|---|---|---|---|---|---|---|---|---|
| 1 | **Hindi** | North & Central India | Purnimanta Lunisolar | Devanagari | VS `2083→2084` / Saka `1948→1949` (`Plavanga`) | `2027-04-07` Wed (Chaitra Shukla 1) | New Delhi / Varanasi | DoPT `F.No. 12/2/2023-JCA` | [01](01-north-lunisolar.md) |
| 2 | **Gujarati** *(shipped `.5`)* | Gujarat | Amanta Lunisolar (Kartikadi) | Gujarati | VS `2083→2084` | `2027-10-30` Sat (Bestu Varas) | Ahmedabad | `GS/34/2026/GAD/.../4611` | [03](03-south-solar-and-verify.md) |
| 3 | **Marathi** | Maharashtra | Amanta Lunisolar (Chaitradi) | Devanagari | Saka `1948→1949` (`Plavanga`) | `2027-04-07` Wed (Gudi Padwa) | Pune / Mumbai | `Sarvasu-1126/C.R.146/Japuk (29)` | [02](02-deccan-west.md) |
| 4 | **Tamil** | TN, Puducherry | Solar Sidereal (Thirukanitha / Vakya) | Tamil | `Parabhava→Plavanga` (#41); Tiruvalluvar `2057→2058` (Jan 15) | `2027-04-14` Wed (Puthandu) | Chennai | TN `G.O.(Ms.) 613` / PY `G.O. Ms. 109` | [03](03-south-solar-and-verify.md) |
| 5 | **Telugu** | AP, Telangana | Amanta Lunisolar (Chaitradi) | Telugu | Saka `1948→1949` (`Plavanga`) | `2027-04-07` Wed (Ugadi) | Hyderabad / Vijayawada | TS `G.O.Rt. 1743` / AP `G.O.Rt. 2231` | [02](02-deccan-west.md) |
| 6 | **Kannada** | Karnataka | Amanta Lunisolar (Chaitradi) | Kannada | Saka `1948→1949` (`Plavanga`) | `2027-04-07` Wed (Ugadi) | Bengaluru | KA `DPAR 12 HHL 2026` | [02](02-deccan-west.md) |
| 7 | **Malayalam** *(shipped `.5`)* | Kerala | Solar Sidereal (Kollavarsham) | Malayalam | Kollavarsham `1202→1203` | `2027-08-18` Wed (Chingam 1; alt `08-17`) | Thiruvananthapuram | KL `G.O.(P) No. 22/2026/GAD` | [03](03-south-solar-and-verify.md) |
| 8 | **Bengali** | WB, Tripura (+ BD ref) | Solar Sidereal (Bangabda) | Bengali | Bangabda `1433→1434` | `2027-04-15` Thu (WB) / `2027-04-14` Wed (BD) | Kolkata (Dhaka alt) | See [07](07-official-holidays-and-astro.md) | [04](04-east-solar-punjabi.md) |
| 9 | **Odia** | Odisha | Solar Sidereal (Amli / Sal / Anka) | Odia | `1434→1435` (Pana) / Sunia `2027-09-12` | `2027-04-14` Wed (Pana Sankranti) | Bhubaneswar / Puri | See [07](07-official-holidays-and-astro.md) | [04](04-east-solar-punjabi.md) |
| 10 | **Assamese** | Assam | Solar Sidereal (Bhaskarabda) | Assamese | Bhaskarabda `1433→1434` | `2027-04-15` Thu (Bohag Bihu; Goru `04-14`) | Guwahati | See [07](07-official-holidays-and-astro.md) | [04](04-east-solar-punjabi.md) |
| 11 | **Punjabi** | Punjab | Nanakshahi (2003 Mool / 2010 SGPC) + Bikrami | Gurmukhi | Nanakshahi `558→559` | `2027-03-14` Sun (2003) / `2027-03-15` Mon (SGPC) | Amritsar | See [07](07-official-holidays-and-astro.md) | [04](04-east-solar-punjabi.md) |
| 12 | **Maithili** | Bihar, Mithila | Hybrid Solar + Purnimanta Lunar (Tirhuta) | Devanagari / Tirhuta | Saka `1949` / Fasli `1434→1435` / Lakshman `908` (alt `919`) | `2027-04-15` Thu (Jur Sital; Satuani `04-14`) | Darbhanga | See [07](07-official-holidays-and-astro.md) | [01](01-north-lunisolar.md) |
| 13 | **Manipuri** | Manipur | Lunisolar (Amanta-aligned) | Meitei Mayek / Bengali | MPK `3425` (alt `3424`/`3425–26` flagged) | `2027-04-07` Wed (Sajibu Cheiraoba; solar alt `04-14`) | Imphal | See [07](07-official-holidays-and-astro.md) | [05](05-himalayan-northeast.md) |
| 14 | **Nepali** | Sikkim, Darjeeling (+ NP) | Solar Bikram Sambat | Devanagari | BS `2083→2084` | `2027-04-14` Wed (Baisakh 1) | Gangtok (IST) / Kathmandu (NPT) | See [07](07-official-holidays-and-astro.md) | [05](05-himalayan-northeast.md) |
| 15 | **Urdu / Hijri** | Pan-India Muslim | Lunar (UaQ / Tabular / Hilal Sighting) | Urdu / Arabic / Latin | AH `1448→1449` | `2027-06-06` / `06-07` (1 Muharram) | New Delhi / Hyderabad | DoPT + State lists | [06](06-meghalaya-parsi-hijri-gaudiya.md) |

### Category B — Expansion Calendar Apps (8)

| # | Calendar | Region | System | Script | 2027 Era Transition | 2027 New Year | Ref City | Key Note / Variant | File |
|---:|---|---|---|---|---|---|---|---|---|
| 16 | **Tulu** | Coastal KA, Kasaragod | Solar Sidereal (Sauramana) | Kannada / Tigalari | Solar cycle | `2027-04-14` / `04-15` (Bisu Parba) | Mangaluru / Udupi | Sunset vs aparahna split; Aati Amavasye `2027-08-02` | [03](03-south-solar-and-verify.md) |
| 17 | **Sindhi** | Pan-India Sindhi | Dual Amanta-Lunar / Solar (Tipno) | Devanagari / Sindhi | VS `2083→2084` | `2027-04-08` Thu (Cheti Chand; US alt `04-07`) | Ulhasnagar / Ahmedabad | Chaliho Sahib circular pending (`Jul 16` vs `Jul 29`) | [01](01-north-lunisolar.md) |
| 18 | **Kashmiri Pandit** | J&K, diaspora | Purnimanta Lunar (Jantri) | Sharada / Devanagari / Latin | Saptarshi `5102→5103` | `2027-04-07` Wed (Navreh) | Srinagar | **Herath `2027-03-05` Fri** (Trayodashi!) | [01](01-north-lunisolar.md) |
| 19 | **Jain Panchang** | Pan-India Jain | Lunisolar (Shwetambara / Digambara) | Devanagari / Gujarati | Veer Nirvana Samvat `2553→2554` | `2027-10-30` Sat (post-Diwali) | Ahmedabad / Jaipur | Paryushan `Aug 28–Sep 4`, Das Lakshan `Sep 5–14` | [01](01-north-lunisolar.md) |
| 20 | **Santali** | JH, OD, WB | Seasonal / Lunar (*Chando*) | Ol Chiki | Community/seasonal | Village-decided (*Magha*/*Baha*) | Ranchi / Dumka / Mayurbhanj | Sohrae split: Jan (Dumka) vs `Oct 30` (OD/WB) | [05](05-himalayan-northeast.md) |
| 21 | **Konkani** | Goa, Coastal KA | Dual: Hindu Amanta + Goan Catholic | Devanagari / Romi | Saka `1948→1949` + Liturgical 2027 | `2027-04-07` Wed (Yugadi / Gudi Padwa) | Panaji | Carnival `Feb 6–9`, Chavath `Sep 4`, SFX `Dec 3` | [02](02-deccan-west.md) |
| 22 | **Tibetan / Ladakhi** | Ladakh, SK, AR | Lunisolar (Phugpa / Tsurphu / Ladakhi) | Tibetan / Ladakhi | Year `2154` (Female Fire Sheep) | `2027-02-07` Sun (Phugpa); `Mar 9` (Gyalpo); `Dec 9 2026` & `Dec 28 2027` (Ladakh/Losoong) | Leh / Dharamshala | **INTERCALARY Leap 2nd Month `Mar 9–Apr 6, 2027` (384 d)!** | [05](05-himalayan-northeast.md) |
| 23 | **Tripuri / Kokborok** | Tripura | Solar / Tring (Tripurabda) | Kokborok / Bengali / Latin | Tring `1436→1437→1438` (`CE−590`) | `2027-04-14` Wed (Buisu) / `2027-12-22` Wed (Tring) | Agartala | Garia `Apr 21`, Kharchi `Jul 11`, Ker `Jul 27` | [05](05-himalayan-northeast.md) |

### Category C — Other Community Calendar Apps (9)

| # | Calendar | Region | System | Script | 2027 Era Transition | 2027 New Year | Ref City | Key Note | File |
|---:|---|---|---|---|---|---|---|---|---|
| 24 | **Kutchi** | Kutch, Gujarat | Amanta Lunisolar (**Ashadadi!**) | Gujarati / Kutchi | VS `2083→2084` (**4 mo before GJ!**) | **`2027-07-05` Mon (Ashadhi Beej)** | Bhuj | Haji Pir `Apr 12`; Pratipada kshaya confirms Jul 5 | [02](02-deccan-west.md) |
| 25 | **Kodava** | Kodagu, KA | Solar / Seasonal | Kannada / Kodava Takk | Solar cycle | `2027-04-14` Wed (Edmyar 1) | Madikeri | KA `DPAR 12 HHL 2026`: Kailpodh `Sep 3`, Tula `Oct 18`, Huttari `Dec 13` | [03](03-south-solar-and-verify.md) |
| 26 | **Bodo** | Assam, Bodoland | Solar-aligned / Bathou | Devanagari / Bodo | Solar cycle (aligns w/ AS) | `2027-04-14..15` (Bwisagu) | Kokrajhar | **Gwthar Bathou San `2027-01-26` Tue** (2nd Tue Magh) | [05](05-himalayan-northeast.md) |
| 27 | **Khasi** | Meghalaya | Gregorian 1:1 + **8-day market week** | Khasi (Latin) | Civil 2027 | Civil Jan 1; Seng Kut Snem `Nov 23` | Shillong (*Ïewduh*) | **8-day cycle mathematically locked** (`0 mod 8`, 2024–2027) | [06](06-meghalaya-parsi-hijri-gaudiya.md) |
| 28 | **Garo** | Meghalaya | Seasonal / Agricultural (Christian maj.) | Garo / A'chik (Latin) | Civil 2027 | Civil Jan 1; Wangala `Fri 2027-11-12` | Tura | *Songsarek* rites village-announced | [06](06-meghalaya-parsi-hijri-gaudiya.md) |
| 29 | **Jaintia / Pnar** | Meghalaya | Pnar months + **8-day market week** | Pnar (Latin) | Civil 2027 | Civil Jan 1; Behdeiñkhlam `Mon 2027-07-12` | Jowai (*Iawmusiang*) | **8-day cycle locked** (`idx=(5+(d-2027-07-12))%8`) | [06](06-meghalaya-parsi-hijri-gaudiya.md) |
| 30 | **Lepcha** | Sikkim, Darjeeling | Lunisolar / *Róng* | Lepcha / Róng / Latin | Traditional cycle | Namsoong `Dec 9 2026` & `Dec 28 2027` | Kalimpong / Gangtok | Tendong Lho Rum Faat `2027-08-08` Sun | [05](05-himalayan-northeast.md) |
| 31 | **Parsi / Zoroastrian** | Pan-India Parsi | 3 calendars: Shahenshahi, Kadmi, Fasli | Gujarati / English | YZ `1396→1397` | Fasli `Mar 21` / Kadmi `Jul 16` / Shah. `Aug 15` | Mumbai | **Shahenshahi & Kadmi have NO leap year!** | [06](06-meghalaya-parsi-hijri-gaudiya.md) |
| 32 | **Gaudiya Vaishnava** | ISKCON / Pan-India | Lunisolar (*Arunodaya-viddha* rules) | Bengali / English / Sanskrit | Gaurabda `540→541` | `2027-03-22` Mon (Gaura Purnima) | Mayapur / Navadvipa | **25 Ekadasis** (+1d Vaishnava splits flagged!) | [06](06-meghalaya-parsi-hijri-gaudiya.md) |

---

## Biggest 2027 Cross-Calendar Discoveries & Traps Caught

1. **NO Adhika Masa & NO Kshaya Masa in Indic calendars in 2027** (confirmed by JPL DE421 — prior: Adhika Jyeshtha 2026; next: Adhika Chaitra 2029). **HOWEVER, Tibetan Phugpa 2154 DOES have an intercalary Leap 2nd Month (`Tue Mar 9 – Tue Apr 6, 2027`, 384-day year)!**
2. **NO Vaikuntha Ekadashi & NO Arudra Darshan in calendar year 2027** (both occur in Dec 2026 and Jan 2028!). Reject any blog claiming otherwise!
3. **Triple Collision on Sun `2027-08-15`:** India Independence Day + DoPT/GJ/TN Milad-un-Nabi + Parsi Shahenshahi Navroz (`1397 YZ`). *(Meanwhile Kerala `G.O.(P) No. 22/2026/GAD` notifies Milad-i-Sherif on **Sat `2027-08-14`**!)*
4. **Total Solar Eclipse on Mon `2027-08-02` — Partially Visible Across India** (~6% Kolkata, ~8% Delhi, ~32% Mumbai, ~34% Chennai, ~39% Bengaluru, ~15:47–17:43 IST), coinciding with **Aadi Amavasai / Karkidaka Vavu / Somvati Amavasya**!
5. **The 4 Afternoon Sankrantis of 2027** explain *every* Tamil vs Malayalam vs Bengali vs Odia 1-day split:
   - `Mesha` `2027-04-14 15:28:36 IST` (TN/OD/NP `Apr 14` vs KL/WB/AS/ML `Apr 15`)
   - `Simha` `2027-08-17 14:13:58 IST` (TN/OD `Aug 17` vs KL `Aug 18`)
   - `Kanya` `2027-09-17 14:10:47 IST` (TN/OD `Sep 17` vs KL `Sep 18`)
   - `Dhanus` `2027-12-16 16:39:11 IST` (TN/OD `Dec 16` vs KL `Dec 17`)
6. **`Shaka 1949` & Tamil 60-year cycle = `Plavanga (#41)`** (NOT `Plava`, NOT `Prabhava`!).
7. **Major regional festival splits (do NOT flatten across apps!):**
   - **Makar Sankranti / Pongal / Uttarayan:** `Jan 14` (GJ govt, UP, OD, JH, TR) vs `Jan 15` (TN, PY, KA, AP, TS, SK, AS Magh Bihu, Drik observance — transit `Jan 14 21:10:38 IST`).
   - **Holi:** `Mar 22` (MH, AP, WB, OD, AS, GA, SK, MN) vs `Mar 23` (DoPT, DL, GJ, TS, UP, MP, RJ, PB, BR, JH, TR, ML, AR, LA).
   - **Deepavali / Kali Puja:** `Oct 28 Thu` (KL, TN, PY/Karaikal, WB Kali Puja, AS) vs `Oct 29 Fri` (DoPT, DL, MH, AP, TS, GJ, OD, North/NE).
   - **Dussehra / Vijayadashami:** `Oct 9 Sat` (most states, MH, AP, TS, GA, GJ, TN) vs `Oct 10 Sun` (KA Mysuru Dasara, KL Vidyarambham, WB).
   - **Janmashtami:** `Aug 24 Tue` (KL Ashtami Rohini, Smarta, AP, OD, UP) vs `Aug 25 Wed` (DoPT, TN, GJ, WB, MP, RJ, PB, BR, AS) vs `Aug 26 Thu` (TS).
   - **Muharram:** `Jun 15 Tue` (KL, TN, UaQ) vs `Jun 16 Wed` (DoPT, rest of India).
   - **Eid-ul-Fitr:** `Mar 9 Tue` (Saudi/UaQ) vs `Mar 10 Wed` (DoPT, India curve).
   - **Eid-ul-Adha:** `May 16 Sun` (Saudi/UaQ) vs `May 17 Mon` (DoPT, India curve).
   - **Guru Gobind Singh Ji Prakash Purab:** `Jan 5` (2003 Nanakshahi) vs `Jan 15` (SGPC 2010) — none in Dec 2026!
   - **Meghalaya 8-day market week** is **mathematically locked** (`0 mod 8`) for every single day of 2027!
   - **Saphala Ekadashi occurs TWICE in 2027** (`Sun Jan 3` & `Thu Dec 23`).

---

## Remaining Primary-Source / Human-Review Gates Before Shipping Each Flavour

1. **Official printed/PDF editions still pending online** (re-check in early–mid 2027):
   - IMD **Rashtriya Panchang Saka 1949** (`packolkata.imd.gov.in`)
   - **KSDSU University Panchang** (Maithili/Darbhanga), **Gupta Press / P.M. Bagchi** (WB Surya Siddhanta), **Kohinoor / Biraja / Radharaman** (Odia), **Kalnirnay / Mahalaxmi / Date** (Marathi), **Ontikoppal** (Kannada), **Vakya** (Tamil), **SGPC Jantri 559** (Punjabi), **Nepal Panchanga Nirnayak Bikash Samiti BS 2084** (`Shrawan` 31d vs 32d!), **Tsurphu 2027** Tibetan table, **Kashmiri Jantri 2027**, **Puj Chaliha Sahib Mandir** 2027 circular (Sindhi).
2. **Community / village-announced dates (never invent!):**
   - Santali (*Magha, Baha, Erok Sim, Haria Sim, Janthar, Dasae*), Khasi (*Shad Suk Mynsiem, Nongkrem*), Jaintia (*Chad Sukra*, *Behdeiñkhlam* Days 1–3), Garo (*Den'bilsia, Agalmaka, Rongchugala*), Bodo (*Kherai, Garja*), Lepcha (*Muk Zek Ding, Lyang/Chu Rum Faat*), Kodava (*Padi Igguthappa Puthari* ritual night), Konkani (*Consolação* parish, final Shigmo parade), Kutchi (*Rann Utsav 2027–28*, local Sufi fairs), Telugu (*TTD Brahmotsavam 2027*, *Bonalu* final temple dates), Assamese (*Kamakhya Ambubachi* exact times).
3. **Native-speaker script & orthography review** across all 32 languages (especially Sharada, Tirhuta/Mithilakshar, Tigalari, Ol Chiki, Meitei Mayek, Róng/Lepcha, Urdu Nastaliq, and regional transliterations).
4. **Play Store policy check** (per blueprint §8): verify each Category B/C release has standalone regional value; combine thin seasonal profiles into regional modes if needed.
