# India Calendar 2027 — Deep Source-Verified Research (Batch 6)

**Scope:** Full year **2027** plus **Dec 2026 & Jan 2028 boundary transitions** across 6 calendars:
1. **#15 Urdu / Hijri Calendar 2027** (Hijri 1448–1449 AH)
2. **#31 Parsi / Zoroastrian Calendar 2027** (Yazdegerdi Era 1396–1397 YZ — Shahenshahi, Kadmi, and Fasli)
3. **#32 Gaudiya Vaishnava Calendar 2027** (ISKCON / Gaurabda Era 540–541 — Mayapur & New Delhi reference)
4. **#27 Khasi Calendar 2027** (Meghalaya — Shillong / Ïewduh 8-day market week)
5. **#28 Garo Calendar 2027** (Meghalaya — Tura / A'chik agricultural & Christian calendar)
6. **#29 Jaintia / Pnar Calendar 2027** (Meghalaya — Jowai / Iawmusiang 8-day market week)

**Verification Standards:**
- Every weekday computed programmatically via Python `datetime.date` (zero manual weekday guesses).
- **Source Rank Legend:**
  - **Rank A:** Official government gazette/statutory notification (e.g., DoPT OM `F.No.12/2/2023-JCA`, Meghalaya `GAA.87/2026/18`, Kerala `G.O.(P) No.22/2026/GAD`, Maharashtra/Gujarat GAD 2027) or authoritative primary calendar authority (Umm al-Qura, Drik Panchang, Hormaz Daruwala / PalV's Kasti, Seiñraij Jowai).
  - **Rank B:** Established astronomical/community/news/encyclopedic references (Moonsighting.com, Habibur.com, The Shillong Times, Numoksha.in, USC, Avesta.org, Wikimedia/Wikipedia, KhasiJaintiaCalendar.com).
  - **Rank C:** Secondary regional/travel/holiday aggregators (used only as corroborating context, never as sole authority).
- **Day-start convention note:** Islamic days begin at **sunset (Maghrib)** on the preceding Gregorian evening; Zoroastrian *Roj* days begin at **sunrise**; Hindu/Vaishnava *tithi*-based observances follow **local sunrise / Arunodaya**; Meghalaya civic dates follow standard midnight–midnight Gregorian reckoning.
- **No repository files in `d:\Calendar` were modified.**

---

## 1. #15 Urdu / Hijri Calendar 2027 (1448–1449 AH)

**Community / Geography:** Muslim communities across India (**Delhi / Hyderabad** reference; regional moon-sighting variance noted for **Kerala** and South India).  
**Scripts:** Urdu (Nastaliq), Arabic, Latin transliteration.  
**Era:** **1448 AH** (Jan–Jun 2027) → **1449 AH** (Jun–Dec 2027).

### 1.1 Calculation Systems Compared (CRITICAL ±1 Day Rule)

| System | Methodology | Use in India 2027 | Typical Drift vs Indian Hilal |
| :--- | :--- | :--- | :--- |
| **Indian Hilal / Central Ruet-e-Hilal Committee** | Actual naked-eye crescent sighting (*Ruet-e-Hilal*) at local Maghrib across Indian centres (Jama Masjid Delhi / Imarat-e-Shariah / Lucknow / Hyderabad) | Official religious basis for DoPT & Indian Muslim observances (subject to moon-sighting notice) | Baseline for North/Central India; typically **0 to +1 day later** than Saudi/Umm al-Qura |
| **Umm al-Qura (Saudi Arabia)** | Calculated solar-altitude / sunset criteria at Makkah (post-1423 AH rules: conjunction before sunset and moonset after sunset at Makkah) | Global reference baseline; closely tracked by **Kerala** (Hilal/local Qazi committees frequently align closer to astronomical visibility / Gulf) | Usually **0 to −1 day earlier** than North India |
| **Tabular Civil (Kuwaiti / Microsoft, Epoch JDN 1948440)** | Purely arithmetic alternating 30/29-day months, 11 leap days in 30-year cycle (`622-07-16` Julian epoch) | Software/civil fallback tables (e.g., `habibur.com` variants, Windows/.NET Hijri) | **±1 day** vs Umm al-Qura and actual sighting |
| **Tabular Astronomical (Epoch JDN 1948439)** | Same alternating 30/29-day table anchored 1 day earlier (`622-07-15` Julian epoch) | Astronomical software (e.g., older libraries) | Typically **−1 day** vs Civil Tabular |

> **Engineering Caution:** Always display a **"Subject to moon sighting (±1 day)"** disclaimer on every Islamic observance in India Calendar 2027. DoPT OM `F.No.12/2/2023-JCA` explicitly states Islamic holidays may shift upon local crescent visibility.

### 1.2 All 12 Hijri Months + 2027 Start Dates (with Dec 2026 & Jan 2028 Boundaries)

*(Umm al-Qura lengths & starts cross-checked for exact day-count continuity: all `next_start = start + length` verified OK via Python. Tabular Civil & Astronomical verified mathematically via Kuwaiti algorithm.)*

| # | Urdu Name (Nastaliq) | Arabic | Transliteration | Hijri Year | Umm al-Qura Start (Weekday, Length) | Tabular Civil Start (JDN 1948440) | Tabular Astro Start (JDN 1948439) | Source / Rank |
| ---: | :--- | :--- | :--- | :---: | :--- | :--- | :--- | :--- |
| 7 | **رجب** *(boundary)* | رجب | **Rajab** *(al-Murajjab)* | 1448 AH | Thu, 10 Dec 2026 (30d) | Fri, 11 Dec 2026 | Thu, 10 Dec 2026 | [moonsighting.live](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFfVVQLkLfVLCpI3abYO8HbSqWlFSLOiHVIpGd2LAGGx_qPgV7pQKWltX9mxpenL6POfharHyZJ9X7y3mnD3ZNnpe6Ta4_R_cLmfSy9UmR4sBApiXTh7PgvYtuqNChrl4t-uAGDDamybG2i00zxQ==) / [habibur.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQF5y-MjF0Dgilr5nOllXlIgDY6n4eoj34yAJ44ufDk9opHDkOTW24mD_dZdsT3LVRsKEdh5mxmLqG9KpvANpEGGlPyYHvJFNJ31mNdCd5CLoYhTlpOoPF8=) (**B**) |
| 8 | **شعبان** | شعبان | **Sha'ban** *(al-Mu'azzam)* | 1448 AH | **Sat, 09 Jan 2027** (30d) | Sun, 10 Jan 2027 | Sat, 09 Jan 2027 | [muslimcalendar.app](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGiGyJ2OEklJl6EKpCitSR-n1zCq4Xc56qIMBlz2IXz11Gapo3FEM93oJ__uRthdPkX8xV6uVj9pBpXPRD1oNn7Pxf4XE-U4-QAbXXXYlO8Npnis6SaefLKjTBD6horOar00P6WMOg=) / [habibur.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFnuEnBCcR32MEC1Cuywqb3z0bH9lCW3r3BQl8oVQnbPxq4bFA2uo3HHLc4F6kWa7YCqc7t0bf1oPPbZOD_jqm6Yz6fnsAvvzlf2HAbwEUhJwoKUpzB1LUXkg=) (**B**) |
| 9 | **رمضان** | رمضان | **Ramadan** *(Ramzan / al-Mubarak)* | 1448 AH | **Mon, 08 Feb 2027** (29d) | Mon, 08 Feb 2027 | Sun, 07 Feb 2027 | [muslimcalendar.app](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGiGyJ2OEklJl6EKpCitSR-n1zCq4Xc56qIMBlz2IXz11Gapo3FEM93oJ__uRthdPkX8xV6uVj9pBpXPRD1oNn7Pxf4XE-U4-QAbXXXYlO8Npnis6SaefLKjTBD6horOar00P6WMOg=) / [habibur.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHjzd4M91uTLZThV6Ji2-HKQgxEeqShkYondtkSAfl2-gFIWi0CKptaFLqfwU4XXU-4197-msreXWRMDc5AETOULDwqXSixH385KaA0R8THCA59N0K4) (**B** — note: Tabular Civil gives 30d ending Tue 9 Mar!) |
| 10 | **شوال** | شوّال | **Shawwal** *(al-Mukarram)* | 1448 AH | **Tue, 09 Mar 2027** (30d) | **Wed, 10 Mar 2027** | Tue, 09 Mar 2027 | [ummalquracalendar.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFTd2WCBrJ7dWfvfigYUnlZxTgGZHsAL2HXMl2Yjp8V7DBum3s4kPdUcuzyVrb0U74WYRTV-zoj5H8O4cc187D2Kf8DGC93v6pd4QKTPB9M0N2p6EeTDsNW2aYC3ryMhRYOt_bHU0qAVoU4CkEgGVJ2_w==) (**A**) / [moonsighting.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEcr1dpsQ2VwYI5SmyORve-UMgpblSS1DXP_DlVtRXRsOxgUMoPHk-NtOU7R8bPBWFUMKgYXLBwRBT18cOKZuaObIgmd3b-5pBdn72jVGBJf2Rm4EQswpVkj-YzdEaX) (**B**) |
| 11 | **ذوالقعدہ** | ذو القعدة | **Dhu al-Qi'dah** *(Zilqad)* | 1448 AH | **Thu, 08 Apr 2027** (29d) | Thu, 08 Apr 2027 | Wed, 07 Apr 2027 | [muslimcalendar.app](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGiGyJ2OEklJl6EKpCitSR-n1zCq4Xc56qIMBlz2IXz11Gapo3FEM93oJ__uRthdPkX8xV6uVj9pBpXPRD1oNn7Pxf4XE-U4-QAbXXXYlO8Npnis6SaefLKjTBD6horOar00P6WMOg=) (**B**) |
| 12 | **ذوالحجہ** | ذو الحجة | **Dhu al-Hijjah** *(Zilhajj)* | 1448 AH | **Fri, 07 May 2027** (30d) | **Sat, 08 May 2027** | Fri, 07 May 2027 | [muslimcalendar.app](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGiGyJ2OEklJl6EKpCitSR-n1zCq4Xc56qIMBlz2IXz11Gapo3FEM93oJ__uRthdPkX8xV6uVj9pBpXPRD1oNn7Pxf4XE-U4-QAbXXXYlO8Npnis6SaefLKjTBD6horOar00P6WMOg=) (**B**) / [moonsighting.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQH7j1sTM_pWHgadgmluEHcYyF1tnW-c3sIeAwr8R3rZLQ-qckvKDyt1HFc-dSKykE-wu26Ob4uaUmfbWQcg_H9OIpb3CKWu5e7Emgw8jGQVN5mMJ75XbEBr6n2Cd7Pf) (**B**) |
| 1 | **محرم** | محرّم | **Muharram** *(al-Haram)* | **1449 AH** | **Sun, 06 Jun 2027** (29d) | Sun, 06 Jun 2027 | Sat, 05 Jun 2027 | [ummalquracalendar.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFTd2WCBrJ7dWfvfigYUnlZxTgGZHsAL2HXMl2Yjp8V7DBum3s4kPdUcuzyVrb0U74WYRTV-zoj5H8O4cc187D2Kf8DGC93v6pd4QKTPB9M0N2p6EeTDsNW2aYC3ryMhRYOt_bHU0qAVoU4CkEgGVJ2_w==) (**A**) / [hijricalendar.info](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEnIcFrWPy9fdcT9FIrb60jy1JUXAsFDzEBuQvLCxrXAjlDGRmqFt_wdqK9HZJfGNG_qs4N4M2Kgz1g5nLud83A3rCO3S4c8U73bv-1mgeH7JQ51ZxQFPVJiLeE8CBS6o2v) (**B**) |
| 2 | **صفر** | صفر | **Safar** *(al-Muzaffar)* | 1449 AH | **Mon, 05 Jul 2027** (29d) | Tue, 06 Jul 2027 | Mon, 05 Jul 2027 | [muslimcalendar.app](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGiGyJ2OEklJl6EKpCitSR-n1zCq4Xc56qIMBlz2IXz11Gapo3FEM93oJ__uRthdPkX8xV6uVj9pBpXPRD1oNn7Pxf4XE-U4-QAbXXXYlO8Npnis6SaefLKjTBD6horOar00P6WMOg=) (**B**) |
| 3 | **ربیع الاول** | ربيع الأول | **Rabi' al-Awwal** | 1449 AH | **Tue, 03 Aug 2027** (30d) | Wed, 04 Aug 2027 | Tue, 03 Aug 2027 | [muslimcalendar.app](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGiGyJ2OEklJl6EKpCitSR-n1zCq4Xc56qIMBlz2IXz11Gapo3FEM93oJ__uRthdPkX8xV6uVj9pBpXPRD1oNn7Pxf4XE-U4-QAbXXXYlO8Npnis6SaefLKjTBD6horOar00P6WMOg=) (**B**) |
| 4 | **ربیع الثانی** | ربيع الثاني | **Rabi' al-Thani** *(al-Akhir)* | 1449 AH | **Thu, 02 Sep 2027** (29d) | Fri, 03 Sep 2027 | Thu, 02 Sep 2027 | [muslimcalendar.app](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGiGyJ2OEklJl6EKpCitSR-n1zCq4Xc56qIMBlz2IXz11Gapo3FEM93oJ__uRthdPkX8xV6uVj9pBpXPRD1oNn7Pxf4XE-U4-QAbXXXYlO8Npnis6SaefLKjTBD6horOar00P6WMOg=) (**B**) |
| 5 | **جمادی الاول** | جمادى الأولى | **Jumada al-Ula** *(al-Awwal)* | 1449 AH | **Fri, 01 Oct 2027** (30d) | Sat, 02 Oct 2027 | Fri, 01 Oct 2027 | [muslimcalendar.app](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGiGyJ2OEklJl6EKpCitSR-n1zCq4Xc56qIMBlz2IXz11Gapo3FEM93oJ__uRthdPkX8xV6uVj9pBpXPRD1oNn7Pxf4XE-U4-QAbXXXYlO8Npnis6SaefLKjTBD6horOar00P6WMOg=) (**B**) |
| 6 | **جمادی الثانی** | جمادى الآخرة | **Jumada al-Akhirah** *(al-Thani)* | 1449 AH | **Sun, 31 Oct 2027** (29d) | Mon, 01 Nov 2027 | Sun, 31 Oct 2027 | [muslimcalendar.app](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGiGyJ2OEklJl6EKpCitSR-n1zCq4Xc56qIMBlz2IXz11Gapo3FEM93oJ__uRthdPkX8xV6uVj9pBpXPRD1oNn7Pxf4XE-U4-QAbXXXYlO8Npnis6SaefLKjTBD6horOar00P6WMOg=) (**B**) |
| 7 | **رجب** | رجب | **Rajab** | 1449 AH | **Mon, 29 Nov 2027** (30d) | Tue, 30 Nov 2027 | Mon, 29 Nov 2027 | [muslimcalendar.app](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGiGyJ2OEklJl6EKpCitSR-n1zCq4Xc56qIMBlz2IXz11Gapo3FEM93oJ__uRthdPkX8xV6uVj9pBpXPRD1oNn7Pxf4XE-U4-QAbXXXYlO8Npnis6SaefLKjTBD6horOar00P6WMOg=) (**B**) |
| 8 | **شعبان** | شعبان | **Sha'ban** | 1449 AH | **Wed, 29 Dec 2027** (30d) | Thu, 30 Dec 2027 | Wed, 29 Dec 2027 | [muslimcalendar.app](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGiGyJ2OEklJl6EKpCitSR-n1zCq4Xc56qIMBlz2IXz11Gapo3FEM93oJ__uRthdPkX8xV6uVj9pBpXPRD1oNn7Pxf4XE-U4-QAbXXXYlO8Npnis6SaefLKjTBD6horOar00P6WMOg=) (**B**) |
| 9 | **رمضان** *(boundary)* | رمضان | **Ramadan** | 1449 AH | Fri, 28 Jan 2028 (29d) | Fri, 28 Jan 2028 | Thu, 27 Jan 2028 | [hijricalendar.info](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEnIcFrWPy9fdcT9FIrb60jy1JUXAsFDzEBuQvLCxrXAjlDGRmqFt_wdqK9HZJfGNG_qs4N4M2Kgz1g5nLud83A3rCO3S4c8U73bv-1mgeH7JQ51ZxQFPVJiLeE8CBS6o2v) (**B**) |

### 1.3 Astronomical Visibility Check (`moonsighting.com`)
- **Shawwal 1448 (Eid-ul-Fitr):** Conjunction **Mon, 08 Mar 2027 at 09:30 UT**. Not visible anywhere on 08 Mar. On **Tue, 09 Mar 2027**, visibility curve crosses Asia (including India), Africa, Europe, and Americas → **India crescent sighted evening of 09 Mar → 1 Shawwal = Wed, 10 Mar 2027** (matches DoPT & Kerala!). [moonsighting.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEcr1dpsQ2VwYI5SmyORve-UMgpblSS1DXP_DlVtRXRsOxgUMoPHk-NtOU7R8bPBWFUMKgYXLBwRBT18cOKZuaObIgmd3b-5pBdn72jVGBJf2Rm4EQswpVkj-YzdEaX) (**B**).
- **Dhu al-Hijjah 1448 (Eid-ul-Adha):** Conjunction **Thu, 06 May 2027 at 11:00 UT**. Visible with difficulty only in North America on 06 May; sweeps across most of the world including India on **Fri, 07 May 2027** → **1 Dhu al-Hijjah = Sat, 08 May 2027 → 10 Dhu al-Hijjah (Eid-ul-Adha) = Mon, 17 May 2027** (matches DoPT & Kerala!). [moonsighting.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQH7j1sTM_pWHgadgmluEHcYyF1tnW-c3sIeAwr8R3rZLQ-qckvKDyt1HFc-dSKykE-wu26Ob4uaUmfbWQcg_H9OIpb3CKWu5e7Emgw8jGQVN5mMJ75XbEBr6n2Cd7Pf) (**B**).

### 1.4 All Major Islamic Observances in 2027 (with Disagreements Flagged)

| Observance (Urdu / Common Name) | Hijri Date | Umm al-Qura / Saudi | India DoPT / North India | Kerala Gazette (`G.O.(P) 22/2026/GAD`) | Disagreement & Sect Note | Source / Rank |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Ajmer Sharif Urs — Chhati Sharif** *(boundary 1448)* | 6 Rajab 1448 | Tue, 15 Dec 2026 | Tue 15 / Wed 16 Dec 2026 | Regional (Rajasthan) | Annual Urs of Khwaja Moinuddin Chishti (1–6 Rajab, Bada Qul 9 Rajab). Occurs **again** in Dec 2027! | [habibur.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQF5y-MjF0Dgilr5nOllXlIgDY6n4eoj34yAJ44ufDk9opHDkOTW24mD_dZdsT3LVRsKEdh5mxmLqG9KpvANpEGGlPyYHvJFNJ31mNdCd5CLoYhTlpOoPF8=) (**B**) |
| **Shab-e-Meraj (Isra and Mi'raj) — #1** | 27 Rajab 1448 | **Tue, 05 Jan 2027** (eve Mon 4 Jan) | **Tue, 05 Jan 2027** (eve; some regions Wed 6 Jan) | — | **Occurs TWICE in Gregorian 2027!** Night starts at sunset preceding day. | [hdfund.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQErfbVN3-LxpwGPW44mLqG9KpvANpEGGlPyYHvJFNJ31mNdCd5CLoYhTlpOoPF8=) / [zainart.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHYNQ0kmeHhIHf-uxOdKNZo62cgkEciVNonNDH2mM03GImgClDq24Om6njligZycwoGzN7dBIX_HGogxEcphCa0vm3uneNscqdR3PrsylE6P-emDCab1YOH51cfr9iTfgrFvvFcY5MDdu5kVt0-3P4RglzaMNkLJxiTHDomrQ==) (**B/C**) |
| **Shab-e-Barat (Mid-Sha'ban)** | 15 Sha'ban 1448 | **Sat, 23 Jan 2027** (night of 22/23 or 23/24 Jan) | **Sat, 23 Jan 2027** (eve) / Sun 24 Jan (Civil) | — | **Sunni:** Night of forgiveness. **Shia (Twelver):** Also birth anniversary of **Imam Mahdi (AJTF)** (15 Sha'ban). | [hdfund.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQErfbVN3-LxpwGPW44mLqG9KpvANpEGGlPyYHvJFNJ31mNdCd5CLoYhTlpOoPF8=) / [wirdbook.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQE83y2Cjgkl-R3RVKwnGTttR-Bp30C-v-gucg1fY6O7Za0fhRJ_RdaN2lB2dJskktp5ibhXlYZ11rmuXCHQ8ZDDBl7jBR0LpdZcKXeC-882m7OzQhrwWiaeQpRrfSxTy1oPRPO) (**B**) |
| **Ramadan 1448 Begins (1st Roza)** | 1 Ramadan 1448 | **Mon, 08 Feb 2027** (Tarawih Sun 7 Feb) | **Mon, 08 Feb 2027** *(±1d: Tue 09 Feb if 30d Sha'ban)* | — | Subject to crescent sighting on eve of Sun 7 Feb (29 Sha'ban). | [ummalquracalendar.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFTd2WCBrJ7dWfvfigYUnlZxTgGZHsAL2HXMl2Yjp8V7DBum3s4kPdUcuzyVrb0U74WYRTV-zoj5H8O4cc187D2Kf8DGC93v6pd4QKTPB9M0N2p6EeTDsNW2aYC3ryMhRYOt_bHU0qAVoU4CkEgGVJ2_w==) (**A**) |
| **19 Ramadan (Shia: Injury of Imam Ali / Qadr Night 1)** | 19 Ramadan 1448 | Fri, 26 Feb 2027 *(eve Thu 25–Fri 26)* | Fri 26 / Sat 27 Feb 2027 | — | **Shia:** First *Laylat al-Qadr* vigil & Zarbat-e-Haideri (assault on Imam Ali AS). | [al-habib.info](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEQVvDdQsFMi37ga8pKEsMdnkNHRbDG4ROeQ8UrBmtN97xSqVZT8wYiiPJJODAEbqigYtmnUBDveU9eTUmUWwoWJiJewQpQc8kDwHVUQDTsKckC5lux0JAY9K8vp2HOGHJIxpJhTRh5NQ9XoR6KxM1nk3Nq5nH5aVMewQsYthoN4d3E50ySoBK9tGThAVy2eyA=) (**B**) |
| **21 Ramadan (Shia: Martyrdom of Imam Ali / Qadr Night 2)** | 21 Ramadan 1448 | Sun, 28 Feb 2027 *(eve Sun 28 Feb–Mon 1 Mar)* | Sun 28 Feb / Mon 01 Mar 2027 | — | **Shia:** Shahadat of Hazrat Ali AS (public holiday in UP/selected states if notified); 2nd odd night / Qadr vigil. | [al-habib.info](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEQVvDdQsFMi37ga8pKEsMdnkNHRbDG4ROeQ8UrBmtN97xSqVZT8wYiiPJJODAEbqigYtmnUBDveU9eTUmUWwoWJiJewQpQc8kDwHVUQDTsKckC5lux0JAY9K8vp2HOGHJIxpJhTRh5NQ9XoR6KxM1nk3Nq5nH5aVMewQsYthoN4d3E50ySoBK9tGThAVy2eyA=) (**B**) |
| **23 Ramadan (Shia: Major Laylat al-Qadr Night 3)** | 23 Ramadan 1448 | Tue, 02 Mar 2027 *(eve Tue 2–Wed 3 Mar)* | Tue 02 / Wed 03 Mar 2027 | — | **Shia:** Most widely emphasized *Laylat al-Qadr* night. | [al-habib.info](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEQVvDdQsFMi37ga8pKEsMdnkNHRbDG4ROeQ8UrBmtN97xSqVZT8wYiiPJJODAEbqigYtmnUBDveU9eTUmUWwoWJiJewQpQc8kDwHVUQDTsKckC5lux0JAY9K8vp2HOGHJIxpJhTRh5NQ9XoR6KxM1nk3Nq5nH5aVMewQsYthoN4d3E50ySoBK9tGThAVy2eyA=) (**B**) |
| **Jumu'at-ul-Wida (Alvida Jumma)** | Last Friday, Ramadan 1448 | **Fri, 05 Mar 2027** | **Fri, 05 Mar 2027** | — | Final Friday of Ramadan; Jumu'ah congregational prayer holds heightened significance. | [chandkitarikh.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFfJD6WMQ8W-NZyKMiQpaoretzmiGmDDFhmt38E_VB2RKppVjieouwr11KOZPqMZhKvGbYgok6k3A9Akde4n0gMKOYLvcgf-96oo3iJKzpWlIYr3G8m65t9ZnO2CMPmMkm9dLOuSgvYuNN1nPGs_aJRx4Xl0H5AoJmh6jqotUTR) (**C**) — verified Fri in Python! |
| **Laylat al-Qadr (Shab-e-Qadr, 27th Night)** | 27 Ramadan 1448 | **Sat, 06 Mar 2027** (eve Fri 05 Mar!) | **Sat, 06 Mar 2027** (eve Fri 05 Mar) | — | **Sunni:** 27th night most commonly observed (*actually sought across odd nights 21/23/25/27/29*). Falls on **Friday night** in 2027! | [ummalquracalendar.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFTd2WCBrJ7dWfvfigYUnlZxTgGZHsAL2HXMl2Yjp8V7DBum3s4kPdUcuzyVrb0U74WYRTV-zoj5H8O4cc187D2Kf8DGC93v6pd4QKTPB9M0N2p6EeTDsNW2aYC3ryMhRYOt_bHU0qAVoU4CkEgGVJ2_w==) (**A**) |
| **Eid-ul-Fitr (Meethi Eid / 1 Shawwal)** | 1 Shawwal 1448 | **Tue, 09 Mar 2027** | **Wed, 10 Mar 2027** (Gazetted!) | **Wed, 10 Mar 2027** | **CONFLICT: −1 day Saudi (Mar 9) vs India/Kerala/Civil Tabular (Mar 10).** Visibility curve confirms India sighting eve of Mar 9 → **Mar 10**! | DoPT OM `F.No.12/2/2023-JCA` [hrminfostore.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGFl2PPuUc9F5Yv7tNv7ohkNtEfPYpkgtJh8uaG3FO03LRv6Bh25bBzvpHQ7R3Xpvs--eHNxdWS_Ghbdnr8XBavCqp7g92B9rlRaHeVcy4p1cov5KJYhexeDPEPoVsXXdXfQek4oF0SqluxuAjcEIl_v0c4) (**A**); Kerala [kppha.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGyCAK44SYo4hGwLveiG2iH0JtFfpIDXOWVF5mNJ-8lCAP5VKRDT0cPDlenfqJ1gQ1RdIOaLarprQy_4pfvafl_dP7mBLAmluFrt1P6cN-qALtX8mY1El9xdvhpdFKZqFQNStGadF8uqHQYezYJuw_meYn14fyUB8kKK-JPXIJcON1O9BPRm2D9yZOWvhfWaG4=) (**A**); UaQ (**A**) |
| **Day of Arafah (Yaum-e-Arafah)** | 9 Dhu al-Hijjah 1448 | **Sat, 15 May 2027** | Sun, 16 May 2027 *(local reckoning)* | — | **−1 day Saudi vs India!** Hajj pilgrims stand at Arafat on Saudi date (15 May). | [ummalquracalendar.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFTd2WCBrJ7dWfvfigYUnlZxTgGZHsAL2HXMl2Yjp8V7DBum3s4kPdUcuzyVrb0U74WYRTV-zoj5H8O4cc187D2Kf8DGC93v6pd4QKTPB9M0N2p6EeTDsNW2aYC3ryMhRYOt_bHU0qAVoU4CkEgGVJ2_w==) (**A**) |
| **Eid-ul-Adha / Bakrid (Id-ul-Zuha)** | 10 Dhu al-Hijjah 1448 | **Sun, 16 May 2027** | **Mon, 17 May 2027** (Gazetted!) | **Mon, 17 May 2027** | **CONFLICT: −1 day Saudi (May 16) vs India/Kerala/Civil Tabular (May 17).** Visibility curve confirms **May 17** for India! | DoPT (**A**); Kerala (**A**); UaQ (**A**); Moonsighting.com (**B**) |
| **Eid-e-Ghadeer (Ghadeer-e-Khum)** | 18 Dhu al-Hijjah 1448 | **Mon, 24 May 2027** *(derived: May 7 + 17)* | **Tue, 25 May 2027** *(India/Civil)* | — | **Shia major feast** (sermon at Ghadir Khumm). Note **±1 day** Saudi vs India! | [imangrid.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGsUccLX0kEYbFWVDHW5lOIPV0JNlPsuq7BmRxrbbJ2ibLjRJIJ17LXcptEB2UnXN4COnlPfObnahhQlvb_TR-zCyLTmHJcHkSomLtBA5qnjrTtmkEIKMIGoq31Wuuf63_MsvLXL-4NCvBsTeo=) (**C**) — Python-checked! |
| **Islamic New Year (1 Muharram 1449 AH)** | 1 Muharram 1449 | **Sun, 06 Jun 2027** | **Sun, 06 Jun 2027** *(±1d: Mon 07 Jun)* | — | Opens **Hijri year 1449 AH** (Hijri New Year / Ra's as-Sana). | [ummalquracalendar.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFTd2WCBrJ7dWfvfigYUnlZxTgGZHsAL2HXMl2Yjp8V7DBum3s4kPdUcuzyVrb0U74WYRTV-zoj5H8O4cc187D2Kf8DGC93v6pd4QKTPB9M0N2p6EeTDsNW2aYC3ryMhRYOt_bHU0qAVoU4CkEgGVJ2_w==) (**A**) |
| **Youm-e-Ashura / Muharram (10th)** | 10 Muharram 1449 | **Tue, 15 Jun 2027** | **Wed, 16 Jun 2027** (Gazetted!) | **Tue, 15 Jun 2027** | **CONFLICT: DoPT & Meghalaya RH = Wed 16 Jun vs UaQ & Kerala = Tue 15 Jun!** **Shia:** Peak mourning of Karbala (Imam Husayn AS), Ta'ziya processions, Majlis. **Sunni:** Voluntary fast (9–10 or 10–11 Muharram). | DoPT (**A**); Kerala (**A**); UaQ (**A**); Meghalaya GAA.87/2026/18 RH (**A**) |
| **Chehlum / Arbaeen (40th Day after Ashura)** | 20 Safar 1449 | **Sat, 24 Jul 2027** | **Sat, 24 Jul 2027** *(or Sun 25 Jul)* | — | **Shia & Sufi devotion:** 40th day of mourning after Karbala. | [hamariweb.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEsWs97f2MmUpPoFmFlV3uO6l1x89Pgic0YM_nkP7Njs77nE-eVue_9rpb7J4K31zYyLzdLlpsAIAUiw5CslJ3Oib47yDZ2RJQ0SmMLF5edREwCMVbRFi45fjQ4GCeIVkNtakFem7VS6OmSTzHZKA==) (**C**) — Python-checked (Jul 5 + 19 = Jul 24)! |
| **Milad-un-Nabi / Eid-e-Milad (Mawlid)** | 12 Rabi' al-Awwal 1449 | **Sat, 14 Aug 2027** | **Sun, 15 Aug 2027** (Gazetted!) | **Sat, 14 Aug 2027** *(2nd Sat)* | **CONFLICT: DoPT & Meghalaya RH = Sun 15 Aug (CLASHES with Independence Day & Parsi Navroz!) vs UaQ & Kerala = Sat 14 Aug!** *Shia:* Many observe **17 Rabi' al-Awwal** (Thu 19 / Fri 20 Aug 2027) during *Week of Unity*. | DoPT (**A**); Kerala (**A**); [islamic-relief.org.uk](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEp5tnz4zdcri_Bj0jPiYrqe-wcPRVuItKu-deRZFJ07D-bLfqGwpVp7AjVhvbjpEkbFcPUXU7XjYrFvA8vo-mrd3hx-bU3qFR_U_tVPV6UBR8_jOvX8xy-Tri3HdTzEZ9yoaB1fp8IOloVNDxHWL7hZWNi) (**B**) |
| **Gyarhvi Sharif (Fatiha-e-Yazdahum)** | 11 Rabi' al-Thani 1449 | **Sun, 12 Sep 2027** | **Mon, 13 Sep 2027** *(Civil / ±1d)* | — | **Sunni / Sufi (Qadiriyya):** Urs of Sheikh Abdul Qadir Jilani (Ghaus-e-Azam). | [dedaandsons.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQF76PdLnXprVbpua3YO5soNme1OmvrEDhbMZ2J9O97uRY29vJK_knoZjgEHOZs0xjhuNCGu3X3Y0_hpXHwONRFmMsa5cKiXKOg7dRyD_c0aKDZOU6NrnhJi8OUYSJSNJzs2OmhcZK_bw==) / [hamariweb.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGxyfJmlOGVNTeIcvOTNJheNaqe9ZntpgwK3cBMaeRbFviHuGUlknMaU0QWpE1yyK3aEmCn4Q6gmDsy3bUTbxfGrdun5h89Gxugd9kvO1hMj-tZqk_czAIiFbvPd2bjEuHn7n7k-emxeovAJos=) (**C**) |
| **Ajmer Sharif Urs — Chhati Sharif** *(1449 AH)* | 6 Rajab 1449 | **Sat, 04 Dec 2027** *(UaQ)* | **Sun, 05 / Mon, 06 Dec 2027** *(subject to sighting)* | Regional (Rajasthan) | Urs begins 1 Rajab (**29/30 Nov–1 Dec 2027**); Bada Qul on 9 Rajab (**7–9 Dec 2027**). | [hotelroyalsuitesplus.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGlfrk5FY47rnltb8HP-BXuc1CXWr4zn5dSSWTCl5fgVulRnwdIToDKPj7-1TWKfRZXbfbqyOirLpehXmbvpVN0Vj9Im7IB90ivQnLvKq0uWs6v_XAPeg3uJVbvYnffvVP-Swv69gOr) (**C**) / Python check |
| **Shab-e-Meraj (Isra and Mi'raj) — #2** | 27 Rajab 1449 | **Sat, 25 Dec 2027** | **Sat, 25 / Sun, 26 Dec 2027** | — | **2nd occurrence in Gregorian 2027!** Coincides with **Christmas Day**. | [hdfund.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQErfbVN3-LxpwGPW44mLqG9KpvANpEGGlPyYHvJFNJ31mNdCd5CLoYhTlpOoPF8=) (**B**) |

- **Friday (*Jumu'ah*):** Weekly congregational prayer day (mandatory *Salat al-Jumu'ah* replacing Zuhr), **53 Fridays** in 2027 (Jan 1, 2027 through Dec 31, 2027).
- **Sunni vs Shia summary note:** Major shared holidays (**Eid-ul-Fitr, Eid-ul-Adha, Ramadan**) can still differ by ±1 day due to local Marja/Hilal guidance. Distinct **Shia (Twelver)** observances include **13 Rajab** (*Birth of Imam Ali AS*: 22 Dec 2026 & 11/12 Dec 2027), **19/21/23 Ramadan**, **18 Dhu al-Hijjah** (*Eid-e-Ghadeer*), **10 Muharram** (*Ashura*), **20 Safar** (*Arbaeen/Chehlum*), and **17 Rabi' al-Awwal** (birth of Prophet Muhammad SAW & Imam Ja'far al-Sadiq AS). Distinct **Sunni/Sufi** observances include **Gyarhvi Sharif**, **Ajmer Urs** (Khwaja Moinuddin Chishti), and numerous regional dargah Urs (Nizamuddin Auliya — 18 Rabi' al-Thani, Haji Ali, Sabir Pak, etc., announced locally).

### 1.5 Major Edge Cases & 2027 Highlights
- **Aug 15, 2027 (Sunday) triple collision:** **Independence Day + DoPT Milad-un-Nabi + Parsi Shahenshahi Navroz (1397 YZ)** — all fall on the same Sunday (no compensatory holiday under DoPT rules).
- **Double Isra & Mi'raj (27 Rajab):** Tue 5 Jan 2027 (1448 AH) **and** Sat 25 Dec 2027 (1449 AH).
- **Double Ajmer Urs boundary:** 6 Rajab 1448 fell in Dec 2026 (15 Dec 2026); 6 Rajab 1449 falls in Dec 2027 (4–6 Dec 2027).
- **No Ramadan 1449 overlap with 2027:** Ramadan 1449 AH begins **Fri 28 Jan 2028** (boundary verified).

---

## 2. #31 Parsi / Zoroastrian Calendar 2027 (1396–1397 YZ)

**Community / Geography:** Parsi & Irani Zoroastrian communities in India (Mumbai / Surat / Navsari / Udvada / Pune / Gujarat / Maharashtra).  
**Era:** **Yazdegerdi Era (YZ)** — transitions from **1396 YZ → 1397 YZ** on each tradition's respective *Navroz*.  
**Structure:** 12 months × 30 days (*Roz*) = 360 days + **5 *Gatha* days** (*Hamaspathmaedem*) = **365 days**.

### 2.1 The Three Zoroastrian Calendars (DO NOT MERGE!)

| Calendar Tradition | Followers in India | Leap Year Rule | 2027 Navroz (1 Farvardin 1397 YZ) | Offset vs Shahenshahi |
| :--- | :--- | :--- | :--- | :--- |
| **Shahenshahi (Shenshai)** | **Majority of Indian Parsis** (Maharashtra & Gujarat official holidays follow this!) | **NO leap year** (pure 365 days; drifts backward ~1 day every 4 years relative to Gregorian) | **Sun, 15 Aug 2027** | Baseline (`0 days`) |
| **Kadmi (Qadimi)** | Minority Parsi community (mainly Surat / parts of Mumbai & Gujarat) | **NO leap year** (365 days; follows older Iranian reckoning) | **Fri, 16 Jul 2027** | **30 days ahead** (1 full month earlier!) |
| **Fasli (Faslī / Seasonal)** | Reformist Parsis & Irani Zoroastrians globally | **YES — Solar leap day** (*Avardad-sal-Gah* added in leap years; stays pinned to **March 21** Vernal Equinox!) | **Sun, 21 Mar 2027** | Fixed seasonal (**Jamshedi Navroz**) |

> **Critical Note on "Pateti" Terminology:** Strictly in Zoroastrian religion, **Pateti** is the **last day of the old year** (*Gatha Vahishtoisht*, day 365 — day of repentance: **Sat, 14 Aug 2027** in Shahenshahi). However, Gujarat Government's official holiday gazette labels **Sun, 15 Aug 2027** as *"Parsi New Year Day – Pateti (Parsi Shahenshahi)"*! Display both clearly in the UI.
> **2027–2028 Fasli note:** 2027 is NOT a leap year; the Gregorian leap day occurs in **Feb 2028**, so Fasli 1397 YZ ends on **20 Mar 2028** (or with *Avardad-sal-Gah* inserted depending on whether Fasli keeps Mar 21 fixed).

### 2.2 Master Reference: 12 Months (*Mah*), 30 Day Names (*Roz*), and 5 *Gatha* Days

**12 Months (*Mah*)** *(Verified correct order via `persiandna.com`, `wikipedia.org`, `hormazdaruwala.com`, and `palvkasti.com` — **B/A**)*:
1. **Farvardin** (*Fravardin* — Guardian Spirits)
2. **Ardibehesht** (*Ordibehesht* — Truth & Righteousness)
3. **Khordad** (Perfection & Wholeness)
4. **Tir** (Tishtrya / Star & Rain)
5. **Amardad** (Immortality)
6. **Shehrevar** (*Shahrewar* — Desirable Power)
7. **Meher** (*Mehr* — Light, Friendship & Covenant)
8. **Avan** (*Aban* — Waters)
9. **Adar** (Fire / Atar)
10. **Dae** (The Creator Ahura Mazda)
11. **Bahman** (Good Mind / Vohu Manah)
12. **Aspandarmad** (*Spandarmad / Asfandarmad* — Holy Devotion)

**30 Day Names (*Roz*)** *(identical sequence in every month; when `Roz == Mah`, it is a major **Parab / Jashan** feast day!)*:
1. Hormuzd (*Ohrmazd*) · 2. Bahman · 3. Ardibehesht · 4. Shehrevar · 5. Aspandarmad · 6. Khordad · 7. Amardad · 8. Daepadar · 9. Adar · 10. Avan · 11. Khorshed · 12. Mohor · 13. Tir · 14. Gosh · 15. Daepmeher · 16. Meher · 17. Sarosh · 18. Rashna · 19. Farvardin · 20. Behram · 21. Ram · 22. Govad · 23. Daepdin · 24. Din · 25. Ashishvangh · 26. Ashtad · 27. Asman · 28. Zamyad · 29. Mahrespand · 30. Aneran.

**5 *Gatha* Days** *(epact days 361–365 after 30 Aspandarmad, forming Hamaspathmaedem / end of Muktad)*:
1. **Ahunavad** (*Ahunavaiti*) · 2. **Ushtavad** (*Ushtavaiti*) · 3. **Spentomad** (*Spenta Mainyu*) · 4. **Vohuxshathra** (*Vohu Khshathra*) · 5. **Vahishtoisht** (*Vahishtoishti* — **Pateti**).

### 2.3 Complete 2027 Month Start Dates — ALL THREE Traditions (incl. Dec 2026 & Jan 2028)

*(Cross-verified against [hormazdaruwala.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEaumDp5MIuKjp4ETAGdVAOlfhOjvaC5NO9VrzjcDliI7oi9xmeiY9SjeLrdueziTQpoEOsftaajhDsXyYg02_BtkuBZxmY3i_6xFN70nohJyFUhWy_kldFjy8U0m5kpS6vNduaQddbplkLWxgWxMhirjs4vSbJ_Rjf0AsH7480) (**A**), [palvkasti.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGcNubXBvgiJI1LryAMspyyIUmibT3MNPo29gLwhArK6xVl3TTTCOujYzmVrGn1w0aMNOtp51R-jHR39gUTHymg2afUrFo7UymzzsTNcGqoQLOWwBiRtDkNvtN5YOEV5t6h2op1) (**A**), and exact 30-day + 5-Gatha Python arithmetic.)*

#### (a) Shahenshahi Calendar (1396–1397 YZ) — Majority Indian Parsis
| YZ Year | Month / Gatha | Start Date (Weekday) | End Date (Weekday) | Days |
| :---: | :--- | :--- | :--- | :---: |
| 1396 YZ | *Amardad* *(boundary)* | Sun, 13 Dec 2026 | Mon, 11 Jan 2027 | 30 |
| 1396 YZ | **Shehrevar** | **Tue, 12 Jan 2027** | Wed, 10 Feb 2027 | 30 |
| 1396 YZ | **Meher** | **Thu, 11 Feb 2027** | Fri, 12 Mar 2027 | 30 |
| 1396 YZ | **Avan** | **Sat, 13 Mar 2027** | Sun, 11 Apr 2027 | 30 |
| 1396 YZ | **Adar** | **Mon, 12 Apr 2027** | Tue, 11 May 2027 | 30 |
| 1396 YZ | **Dae** | **Wed, 12 May 2027** | Thu, 10 Jun 2027 | 30 |
| 1396 YZ | **Bahman** | **Fri, 11 Jun 2027** | Sat, 10 Jul 2027 | 30 |
| 1396 YZ | **Aspandarmad** | **Sun, 11 Jul 2027** | Mon, 09 Aug 2027 | 30 |
| 1396 YZ | **5 Gathas** *(Ahunavad → Vahishtoisht)* | **Tue, 10 Aug 2027** | **Sat, 14 Aug 2027** *(Pateti)* | 5 |
| **1397 YZ** | **Farvardin** *(Navroz!)* | **Sun, 15 Aug 2027** | Mon, 13 Sep 2027 | 30 |
| 1397 YZ | **Ardibehesht** | **Tue, 14 Sep 2027** | Wed, 13 Oct 2027 | 30 |
| 1397 YZ | **Khordad** | **Thu, 14 Oct 2027** | Fri, 12 Nov 2027 | 30 |
| 1397 YZ | **Tir** | **Sat, 13 Nov 2027** | Sun, 12 Dec 2027 | 30 |
| 1397 YZ | **Amardad** | **Mon, 13 Dec 2027** | Tue, 11 Jan 2028 | 30 |
| 1397 YZ | *Shehrevar* *(boundary)* | Wed, 12 Jan 2028 | Thu, 10 Feb 2028 | 30 |

#### (b) Kadmi Calendar (1396–1397 YZ) — 30 Days Ahead of Shahenshahi
| YZ Year | Month / Gatha | Start Date (Weekday) | End Date (Weekday) | Days |
| :---: | :--- | :--- | :--- | :---: |
| 1396 YZ | *Shehrevar* *(boundary)* | Sun, 13 Dec 2026 | Mon, 11 Jan 2027 | 30 |
| 1396 YZ | **Meher** | **Tue, 12 Jan 2027** | Wed, 10 Feb 2027 | 30 |
| 1396 YZ | **Avan** | **Thu, 11 Feb 2027** | Fri, 12 Mar 2027 | 30 |
| 1396 YZ | **Adar** | **Sat, 13 Mar 2027** | Sun, 11 Apr 2027 | 30 |
| 1396 YZ | **Dae** | **Mon, 12 Apr 2027** | Tue, 11 May 2027 | 30 |
| 1396 YZ | **Bahman** | **Wed, 12 May 2027** | Thu, 10 Jun 2027 | 30 |
| 1396 YZ | **Aspandarmad** | **Fri, 11 Jun 2027** | Sat, 10 Jul 2027 | 30 |
| 1396 YZ | **5 Gathas** *(Ahunavad → Vahishtoisht)* | **Sun, 11 Jul 2027** | **Thu, 15 Jul 2027** *(Pateti)* | 5 |
| **1397 YZ** | **Farvardin** *(Kadmi Navroz!)* | **Fri, 16 Jul 2027** | Sat, 14 Aug 2027 | 30 |
| 1397 YZ | **Ardibehesht** | **Sun, 15 Aug 2027** | Mon, 13 Sep 2027 | 30 |
| 1397 YZ | **Khordad** | **Tue, 14 Sep 2027** | Wed, 13 Oct 2027 | 30 |
| 1397 YZ | **Tir** | **Thu, 14 Oct 2027** | Fri, 12 Nov 2027 | 30 |
| 1397 YZ | **Amardad** | **Sat, 13 Nov 2027** | Sun, 12 Dec 2027 | 30 |
| 1397 YZ | **Shehrevar** | **Mon, 13 Dec 2027** | Tue, 11 Jan 2028 | 30 |
| 1397 YZ | *Meher* *(boundary)* | Wed, 12 Jan 2028 | Thu, 10 Feb 2028 | 30 |

#### (c) Fasli Calendar (1396–1397 YZ) — Fixed Solar (March 21 Vernal Equinox)
| YZ Year | Month / Gatha | Start Date (Weekday) | End Date (Weekday) | Days |
| :---: | :--- | :--- | :--- | :---: |
| 1396 YZ | *Dae* *(boundary)* | Wed, 16 Dec 2026 | Thu, 14 Jan 2027 | 30 |
| 1396 YZ | **Bahman** | **Fri, 15 Jan 2027** | Sat, 13 Feb 2027 | 30 |
| 1396 YZ | **Aspandarmad** | **Sun, 14 Feb 2027** | Mon, 15 Mar 2027 | 30 |
| 1396 YZ | **5 Gathas** *(Ahunavad → Vahishtoisht)* | **Tue, 16 Mar 2027** | **Sat, 20 Mar 2027** *(Pateti)* | 5 |
| **1397 YZ** | **Farvardin** *(Jamshedi Navroz!)* | **Sun, 21 Mar 2027** | Mon, 19 Apr 2027 | 30 |
| 1397 YZ | **Ardibehesht** | **Tue, 20 Apr 2027** | Wed, 19 May 2027 | 30 |
| 1397 YZ | **Khordad** | **Thu, 20 May 2027** | Fri, 18 Jun 2027 | 30 |
| 1397 YZ | **Tir** | **Sat, 19 Jun 2027** | Sun, 18 Jul 2027 | 30 |
| 1397 YZ | **Amardad** | **Mon, 19 Jul 2027** | Tue, 17 Aug 2027 | 30 |
| 1397 YZ | **Shehrevar** | **Wed, 18 Aug 2027** | Thu, 16 Sep 2027 | 30 |
| 1397 YZ | **Meher** | **Fri, 17 Sep 2027** | Sat, 16 Oct 2027 | 30 |
| 1397 YZ | **Avan** | **Sun, 17 Oct 2027** | Mon, 15 Nov 2027 | 30 |
| 1397 YZ | **Adar** | **Tue, 16 Nov 2027** | Wed, 15 Dec 2027 | 30 |
| 1397 YZ | **Dae** | **Thu, 16 Dec 2027** | Fri, 14 Jan 2028 | 30 |
| 1397 YZ | *Bahman* *(boundary)* | Sat, 15 Jan 2028 | Sun, 13 Feb 2028 | 30 |

### 2.4 All Major Festivals, Jashans/Parabs & 6 Gahambars in 2027 — Side-by-Side Comparison

*(Every single row verified via `palvkasti.com` (**A**), `hormazdaruwala.com` (**A**), `usc.edu` (**B**), Gujarat/Maharashtra GAD 2027 (**A**), and exact `Roj-Mah` Python offset check!)*

| Festival / Jashan / Gahambar | Roz & Mah | **Shahenshahi 2027** | **Kadmi 2027** | **Fasli 2027** |
| :--- | :--- | :--- | :--- | :--- |
| **Navroz (New Year, 1397 YZ)** | 1 Farvardin | **Sun, 15 Aug 2027** *(MH/GJ Gazette!)* | **Fri, 16 Jul 2027** | **Sun, 21 Mar 2027** *(Jamshedi Navroz)* |
| **Pateti (New Year's Eve)** | Gatha 5 (*Vahishtoisht*) | **Sat, 14 Aug 2027** *(civic GJ labels 15 Aug)* | Thu, 15 Jul 2027 | Sat, 20 Mar 2027 |
| **Khordad Sal** *(Prophet's Birthday)* | 6 Farvardin | **Fri, 20 Aug 2027** *(note: PalV AI summary had "Thu" typo; Aug 20, 2027 is Friday!)* | **Wed, 21 Jul 2027** *(GJ GR!)* | **Fri, 26 Mar 2027** |
| **Farvardin Jashan / Parab** | 19 Farvardin | **Thu, 02 Sep 2027** | Tue, 03 Aug 2027 | Thu, 08 Apr 2027 |
| **Ardibehesht Jashan / Parab** | 3 Ardibehesht | Thu, 16 Sep 2027 | Tue, 17 Aug 2027 | Thu, 22 Apr 2027 |
| **Maidyozarem Gahambar** *(Mid-Spring)* | 11–15 Ardibehesht | Fri 24 – Tue 28 Sep 2027 | Wed 25 – Sun 29 Aug 2027 | Fri 30 Apr – Tue 04 May 2027 |
| **Khordad Jashan / Parab** | 6 Khordad | Tue, 19 Oct 2027 | Sun, 19 Sep 2027 | Tue, 25 May 2027 |
| **Tir Jashan / Tirgan** | 13 Tir | Thu, 25 Nov 2027 | Tue, 26 Oct 2027 | Thu, 01 Jul 2027 |
| **Maidyoshahem Gahambar** *(Mid-Summer)* | 11–15 Tir | Tue 23 – Sat 27 Nov 2027 | Sun 24 – Thu 28 Oct 2027 | Tue 29 Jun – Sat 03 Jul 2027 |
| **Amardad Jashan / Parab** | 7 Amardad | Sun, 19 Dec 2027 | Fri, 19 Nov 2027 | Sun, 25 Jul 2027 |
| **Shehrevar Jashan / Parab** | 4 Shehrevar | **Fri, 15 Jan 2027** *(1396 YZ)* | Thu, 16 Dec 2027 *(1397 YZ; also 16 Dec 2026)* | **Sat, 21 Aug 2027** *(1397 YZ)* |
| **Paitishahem Gahambar** *(Harvest)* | 26–30 Shehrevar | **Sat 06 – Wed 10 Feb 2027** *(1396)* | **Thu 07 – Mon 11 Jan 2027** *(1396)* | **Sun 12 – Thu 16 Sep 2027** *(1397)* |
| **Meher Jashan / Mehergan** | 16 Meher | **Fri, 26 Feb 2027** *(1396)* | **Wed, 27 Jan 2027** *(1396)* | **Sat, 02 Oct 2027** *(1397)* |
| **Ayathrem Gahambar** *(Herding)* | 26–30 Meher | **Mon 08 – Fri 12 Mar 2027** *(1396)* | **Sat 06 – Wed 10 Feb 2027** *(1396)* | **Tue 12 – Sat 16 Oct 2027** *(1397)* |
| **Avan Jashan / Parab** *(Waters)* | 10 Avan | **Mon, 22 Mar 2027** *(1396)* | **Sat, 20 Feb 2027** *(1396)* | **Tue, 26 Oct 2027** *(1397)* |
| **Adar Jashan / Parab** *(Holy Fire)* | 9 Adar | **Tue, 20 Apr 2027** *(1396)* | **Sun, 21 Mar 2027** *(1396)* | **Wed, 24 Nov 2027** *(1397)* |
| **Zarathosht no Diso** *(Prophet's Passing)* | 11 Dae | **Sat, 22 May 2027** *(1396)* | Thu, 22 Apr 2027 *(1396)* | **Sun, 26 Dec 2027** *(1397)* |
| **Maidyarem Gahambar** *(Mid-Winter)* | 16–20 Dae | Thu 27 – Mon 31 May 2027 *(1396)* | Tue 27 Apr – Sat 01 May 2027 *(1396)* | Ends Mon 04 Jan 2027 *(1396)*; starts Fri 31 Dec 2027 *(1397)* |
| **Bahman Jashan / Parab** | 2 Bahman | Sat, 12 Jun 2027 *(1396)* | Thu, 13 May 2027 *(1396)* | Sat, 16 Jan 2027 *(1396)* |
| **Aspandarmad Jashan / Parab** | 5 Aspandarmad | Thu, 15 Jul 2027 *(1396)* | Tue, 15 Jun 2027 *(1396)* | Thu, 18 Feb 2027 *(1396)* |
| **Muktad (Fravardegan — 10 Days)** | 26 Aspandarmad – Gatha 5 | **Thu 05 – Sat 14 Aug 2027** *(1396)* | Tue 06 – Thu 15 Jul 2027 *(1396)* | Thu 11 – Sat 20 Mar 2027 *(1396)* |
| **Hamaspathmaedem Gahambar** | Gatha 1–5 | **Tue 10 – Sat 14 Aug 2027** *(1396)* | Sun 11 – Thu 15 Jul 2027 *(1396)* | Tue 16 – Sat 20 Mar 2027 *(1396)* |

*(Muktad nuance: Some orthodox priests observe an extended **18-day Muktad**, adding days 1–8 Farvardin to the core 10 days. Core 10 days verified at `hormazdaruwala.com` and `palvkasti.com`.)*

### 2.5 Indian State Government Gazettes (2027)
- **Maharashtra GAD 2027:** *Parsi New Year (Shahenshahi)* = **Sun, 15 Aug 2027** (overlaps Independence Day & Id-e-Milad; weekend, no substitute holiday). [mahayashada.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGpZtfx2iNLkUZOUI6-MFJEc5_MM6dfZLnTo0jZ1-qQwwtTbCMUF6xwLQmhlV35JC09ox00VF2lJp1Y41QYdn0c8BdkHSfJBXYBw6MnQKLZZc2oq4OTmBvmHo7FhqbTpnXdxVQ==) (**A/B**).
- **Gujarat GAD 2027:** *Parsi New Year Day – Pateti (Parsi Shahenshahi)* = **Sun, 15 Aug 2027**; restricted/community optional dates include **Kadmi Khordad Sal (Wed, 21 Jul 2027)** and *Jamshedi Navroz* (Mar 21). [ccilifsc.co.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGeSdA8AlEI9vEAqQK1boj33j85JHf3_D2ndw6zOxdh67DBLy6o-sepPTx39E0oPYUpK9BaqORE54y00KhBKkY9Rzt8d--6X0NhyX3pbi83PMGTNFk5329z1xTICg1WhATLu8TbQi5FL6ptEYCGv6TWuM9vS9cQ4tP5uuBYQ8kzVUnMisBP) / [gujaratgr.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEAxFj6R9tbn1Qo5oaA8VhwVDKkswmLeeinID5m0As2YpbNasgnktXS_FRC6NzSdX9OK95-TGn3Z8LcFz2eJ_50SKTKd61diZq0338hox1TpOmQD96Z4Rt1uMITNWE5Dpkp_PSNdr9fx_D2smJIXMZFTS4o4JsM7Or7BbRzDDe6GZbvHcbXEl8NGHwepXs3xUA=) (**A**).

---

## 3. #32 Gaudiya Vaishnava Calendar 2027 (Gaurabda 540–541)

**Community / Geography:** ISKCON & Gaudiya Vaishnavas across India.  
**Reference City:** **Sri Mayapur / Navadvipa, West Bengal** (IST, `23.42°N, 88.39°E`); cross-checked against **New Delhi** (Drik Panchang / Numoksha).  
**Era:** **Gaurabda 540** (through Mon 22 Mar 2027 — *Gaura Purnima*) → **Gaurabda 541** (begins **Tue, 23 Mar 2027**, *Pratipat / Jagannatha Mishra Festival*).  
**Purushottama / Adhika Masa Check for 2027:** **NONE.** No Adhika Masa occurs in 2027 (the previous one was *Adhika Jyeshtha* in May–Jun 2026). All 12 lunar months run sequentially. [sanatans.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEZMAecD3DOYOYS8pzp00WGuKRGsmn4ENWqfUWxIWg8uaJyMHCKavQBNwdbne2YV_DiM9RDC3KY8wv1B3mEJEYB1wAbcyp4CGzcpgxjh3aFnx_oWFC9Wi3qBWRpsmb7) (**B**).

> **Location-Dependency Warning (CRITICAL):** ISKCON GCal computes **Arunodaya** (96 min before local sunrise) and **tithi-viddha** (*Dashami* contamination) strictly per city latitude/longitude. Eastern cities (**Mayapur/Kolkata**) experience sunrise ~35–45 minutes earlier than **Delhi/Mumbai**, so Ekadashi fasting dates & *Parana* windows can occasionally shift by **1 day** between Mayapur, Delhi, and abroad. Always confirm final *Parana* minutes via local temple **GCal**!

### 3.1 All 12 Vaishnava Months (*Masa*) — 2027 Start/End Dates

*(Verified from [numoksha.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGBN9wnAv_mT8QzFIRCmKZbozsCAyCXkBbWU2iuGc5RV1uP4oZOpb5Uul3wJznxVT1F_wnmUSgEKuebsmKqMf78mr5LRyOVoXY7sgTZ1T6D8tJvgemBG2mExmlmlOxR0YbKP__r_19vC0o=) (**B**), New Delhi reference; Mayapur/Kolkata is typically identical or −1 day on Purnima-cutoffs.)*

| # | Vaishnava Masa | Corresponding Purnimanta Masa | Gaurabda | Start Date (Weekday) | End Date (Weekday) |
| ---: | :--- | :--- | :---: | :--- | :--- |
| 10 | **Narayana** *(boundary)* | Pausha | 540 | Thu, 24 Dec 2026 | Fri, 22 Jan 2027 |
| 11 | **Madhava** | Magha | 540 | **Sat, 23 Jan 2027** | Sat, 20 Feb 2027 |
| 12 | **Govinda** | Phalguna | 540 | **Sun, 21 Feb 2027** | Mon, 22 Mar 2027 *(Gaura Purnima)* |
| **1** | **Vishnu** *(New Year!)* | Chaitra | **541** | **Tue, 23 Mar 2027** | Tue, 20 Apr 2027 |
| 2 | **Madhusudana** | Vaishakha | 541 | **Wed, 21 Apr 2027** | Thu, 20 May 2027 |
| 3 | **Trivikrama** | Jyeshtha | 541 | **Fri, 21 May 2027** | Sat, 19 Jun 2027 |
| 4 | **Vamana** | Ashadha | 541 | **Sun, 20 Jun 2027** | Sun, 18 Jul 2027 |
| 5 | **Sridhara** | Shravana | 541 | **Mon, 19 Jul 2027** | Tue, 17 Aug 2027 |
| 6 | **Hrishikesha** | Bhadrapada | 541 | **Wed, 18 Aug 2027** | Wed, 15 Sep 2027 |
| 7 | **Padmanabha** | Ashvina | 541 | **Thu, 16 Sep 2027** | Fri, 15 Oct 2027 |
| 8 | **Damodara** *(Kartik)* | Kartika | 541 | **Sat, 16 Oct 2027** | Sun, 14 Nov 2027 |
| 9 | **Kesava** | Margashirsha | 541 | **Mon, 15 Nov 2027** | Mon, 13 Dec 2027 |
| 10 | **Narayana** | Pausha | 541 | **Tue, 14 Dec 2027** | Wed, 12 Jan 2028 *(boundary)* |

### 3.2 All 25 Ekadasis in 2027 — ISKCON / Vaishnava vs Smarta Dates & Parana Windows

*(25 Ekadasis occur in 2027 because **Saphala Ekadashi** falls twice: Jan 3 & Dec 23! Parana times shown are New Delhi IST reference from Drik Panchang / Swarnsiddhi / Samvat — adjust ~35–40 min earlier for Mayapur sunrise!)*

| # | Ekadashi Name | Paksha & Purnimanta Month | **Smarta Fast Date** | **Vaishnava / ISKCON Fast Date** | Difference / Rule Flag | Verified Parana (Break Fast) Window (IST, Delhi ref) |
| ---: | :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | **Saphala Ekadashi** *(1st)* | Krishna, Pausha | Sun, 03 Jan 2027 | **Sun, 03 Jan 2027** | Same *(note: some US centres Jan 2)* | Mon 04 Jan, 07:15–09:19 AM |
| 2 | **Pausha Putrada Ekadashi** | Shukla, Pausha | **Mon, 18 Jan 2027** | **Tue, 19 Jan 2027** | **DIFF (+1d)!** *Dashami-viddha on Mon 18 (Ekadashi starts 10:26 AM)* | Wed 20 Jan *(Smarta: Tue 19 Jan)* |
| 3 | **Shattila Ekadashi** | Krishna, Magha | Tue, 02 Feb 2027 | **Tue, 02 Feb 2027** | Same | Wed 03 Feb, 07:08–09:19 AM |
| 4 | **Jaya Ekadashi** | Shukla, Magha | Wed, 17 Feb 2027 | **Wed, 17 Feb 2027** | Same | Thu 18 Feb, 06:57–09:12 AM |
| 5 | **Vijaya Ekadashi** | Krishna, Phalguna | Thu, 04 Mar 2027 | **Thu, 04 Mar 2027** | Same | Fri 05 Mar, 06:43–09:03 AM |
| 6 | **Amalaki Ekadashi** | Shukla, Phalguna | Thu, 18 Mar 2027 | **Thu, 18 Mar 2027** | Same | Fri 19 Mar, 07:13–08:52 AM |
| 7 | **Papamochani Ekadashi** | Krishna, Chaitra | Fri, 02 Apr 2027 | **Fri, 02 Apr 2027** | Same | Sat 03 Apr, 01:40–04:10 PM |
| 8 | **Kamada Ekadashi** | Shukla, Chaitra | Sat, 17 Apr 2027 | **Sat, 17 Apr 2027** | Same | Sun 18 Apr, 05:53–07:43 AM |
| 9 | **Varuthini Ekadashi** | Krishna, Vaishakha | Sun, 02 May 2027 | **Sun, 02 May 2027** | Same | Mon 03 May, 05:39–08:19 AM |
| 10 | **Mohini Ekadashi** | Shukla, Vaishakha | Sun, 16 May 2027 | **Sun, 16 May 2027** | Same | Mon 17 May, 05:30–08:13 AM |
| 11 | **Apara Ekadashi** | Krishna, Jyeshtha | Tue, 01 Jun 2027 | **Tue, 01 Jun 2027** | Same | Wed 02 Jun, 05:24–08:10 AM |
| 12 | **Nirjala (Pandava) Ekadashi** | Shukla, Jyeshtha | **Mon, 14 Jun 2027** | **Tue, 15 Jun 2027** | **DIFF (+1d)!** *Pure sunrise/Vaishnava Gauna rule* | Wed 16 Jun *(Smarta: Tue 15 Jun, 01:45–04:33 PM)* |
| 13 | **Yogini Ekadashi** | Krishna, Ashadha | Wed, 30 Jun 2027 | **Wed, 30 Jun 2027** | Same | Thu 01 Jul *(verify local GCal)* |
| 14 | **Devshayani (Sayana) Ekadashi** | Shukla, Ashadha | Wed, 14 Jul 2027 | **Wed, 14 Jul 2027** | Same *(tithi Jul 13 12:08 PM–Jul 14 01:10 PM)* | Thu 15 Jul, 05:33–08:19 AM *(Dwadashi ends 02:40 PM)* |
| 15 | **Kamika Ekadashi** | Krishna, Shravana | **Thu, 29 Jul 2027** | **Fri, 30 Jul 2027** | **DIFF (+1d)!** *Dashami-viddha on Thu 29 (Ekadashi starts 07:33 AM)* | Sat 31 Jul *(verify local GCal)* |
| 16 | **Shravana Putrada (Pavitropana)** | Shukla, Shravana | Thu, 12 Aug 2027 | **Thu, 12 Aug 2027** | Same | Fri 13 Aug *(verify local GCal)* |
| 17 | **Aja Ekadashi** *(Annada)* | Krishna, Bhadrapada | Sat, 28 Aug 2027 | **Sat, 28 Aug 2027** | Same | Sun 29 Aug *(verify local GCal)* |
| 18 | **Parsva (Parivartini) Ekadashi** | Shukla, Bhadrapada | **Sat, 11 Sep 2027** | **Sat, 11 Sep 2027** *(alt GCal: Sun 12 Sep)* | **CHECK!** *Drik unified Sat 11 Sep (Vijaya Mahadwadashi); `jit-app.com` lists Mayapur **Sun 12 Sep**!* | Sun 12 Sep / Mon 13 Sep *(city-dependent!)* |
| 19 | **Indira Ekadashi** | Krishna, Ashvina | Sun, 26 Sep 2027 | **Sun, 26 Sep 2027** | Same | Mon 27 Sep *(verify local GCal)* |
| 20 | **Papankusha (Pashankusha) Ekadashi** | Shukla, Ashvina | **Mon, 11 Oct 2027** | **Mon, 11 Oct 2027** *(alt: Sun 10 Oct)* | **CHECK!** *Tithi Oct 10 11:40 AM–Oct 11 02:08 PM; Drik = Mon 11 Oct; one blog = Sun 10 Oct!* | Tue 12 Oct, 06:31–08:52 AM |
| 21 | **Rama Ekadashi** | Krishna, Kartika | **Mon, 25 Oct 2027** | **Tue, 26 Oct 2027** *(Drik alt: Mon 25)* | **DIFF (+1d)!** *Tithi Oct 25 05:40 AM–Oct 26 03:22 AM; check local sunrise vs Arunodaya!* | Wed 27 Oct *(Smarta: Tue 26 Oct, 08:47–08:54 AM)* |
| 22 | **Devutthana (Utthana / Prabodhini)** | Shukla, Kartika | Wed, 10 Nov 2027 | **Wed, 10 Nov 2027** *(note: one summary gave Nov 9 — error!)* | Tithi Nov 9 07:34 AM–Nov 10 09:11 AM → **Wed 10 Nov**! | Thu 11 Nov, 06:40–08:50 AM *(Dwadashi ends 10:07 AM)* |
| 23 | **Utpanna Ekadashi** | Krishna, Margashirsha | Wed, 24 Nov 2027 | **Wed, 24 Nov 2027** | Tithi Nov 23 01:45 PM–Nov 24 12:12 PM → **Wed 24 Nov**! | Thu 25 Nov, 06:51–09:04 AM |
| 24 | **Mokshada Ekadashi** *(Gita Jayanti)* | Shukla, Margashirsha | Thu, 09 Dec 2027 | **Thu, 09 Dec 2027** | Same | Fri 10 Dec, 01:37–03:49 PM |
| 25 | **Saphala Ekadashi** *(2nd)* | Krishna, Pausha | Thu, 23 Dec 2027 | **Thu, 23 Dec 2027** | Same | Fri 24 Dec, 07:08–09:20 AM |

*Sources:* [drikpanchang.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEMAQQkkUGZjog65XgN1KdJ7_jx_kdOq0qUMFKc0XVdxvnToy1i7cpVcXn1Xz2k2RPLTfHiYJ7CZpa8p64_5IBVDQ8aMUWxPffgnlcTvzUkFLHktGOwTb4XdFJ9djqbWFRfOyjrKd-duKJajUFRKptfKNw5e9vsFe_XXU3) (**A**), [kabo.co.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQG6JfaIkTeqg_MczKNSjXfZRqbFz-OIaoA7z4MwC7GURniNr_YBKHBhBulli6yhsvIC-ZIA2ITG5tjaJONhMEJIKJjmLBp-omVN_Nk3k8Br1_oS7NSMQ7TJDjajR_nn4OfqrjxTmudlLsYw7_iZw77_nzJ8QhvW8eE=) (**B**), [samvat.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEc2TzvAwH2khRf6hMVjf2PY5Ssod0DYD98ny4B_a-45GLcda3ilglbdVyXRe9p8569i4WTLk5XbccaRzxpWmqjpplo2KCIph6ysvFlwQOiTSGfbbutN1LJ0mgwxzDhnmI=) (**B**), [yatratotemples.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHzDPvEWsFeFP0VJpaXHid9_PpD4F16QMrJ1H5NRGUHHrV2l-gbHSkDjwDS5PyIs4m0Ezh5C2UDz49MRj_twdC9SoB8WyveRGfTgZGioa8pmwJluufci35PFk4-4-hm1DtIgKpFMYsdqSE8pg-lfidO) (**B/C**), [jit-app.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQH_CVD9rzE26dFuvGZoaYU3GVsMwsRlhZSjUabcHUCljYZQUWdCMrMHkpUu3FzC-O5xWklsdAcm3Coancdl5Uaf5bzfQxCSLT59oGTrDVN4hDOwkZxWlCkaaRc=) (**B**).  
*Parana Rule:* Break fast on Dwadashi **strictly after sunrise**, **after Hari Vasara** (first ¼ of Dwadashi tithi) ends, and **before Dwadashi tithi ends**. Avoid grains, beans, and cereals on Ekadashi.

### 3.3 All Major Gaudiya Vaishnava Festivals, Appearances & Disappearances (2027)

| Date (2027) | Weekday | Festival / Observance | Significance / Fast Rule | Source / Rank |
| :--- | :--- | :--- | :--- | :--- |
| **13 Feb 2027** | Saturday | **Sri Advaita Acharya Appearance** | Fast till noon | [drikpanchang.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFsEghccSa_W-5QgIzO-R_UCwtWJRKjomQH4xLdQXUiIAidfA5U5bHxnCNi1E6XHJN9bGlU_jFCfwtSHrYcAtSTZNcvkw57NGQGQfyiOKlSTXBI-GrvpENrS-42b_6fPD1DDn4IUDMyFYQiYJ8y0hXuF1Ns2xqmzp57qa7bnrrTWLa09mc=) (**A**) |
| **14 Feb 2027** | Sunday | **Bhishma Ashtami** | Magha Shukla Ashtami (tarpana/oblation for Bhishma) | [ourtemples.info](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHb3fEaBtyubzVT0sncCnKaoeAHjj6qZCUgEzai38G_BYwVUwgPdJNHOItvGfXdUeeaBLbi4Z-OC0kixyrr0N1i95DdAefh2GSj3qTk7iuGp4Q_lewOj91BHzKIAauH2Zc8BMu6jj_z6w==) (**B**) |
| **19 Feb 2027** | Friday | **Nityananda Trayodasi** | Appearance of Sri Nityananda Prabhu; fast till noon | [iskconguwahati.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGphnCGY9I-5XtU5-t39-2aKycKmi2-elEk06O6iV9jqRVU-fNCnmEphww2DtDX-a5R9TDNuvnLHi26NVU5q5HKzcgoSqhysJUf_XM7PwuLGLIynkdM8d6PIuVF3ielyEhVUNSxQsRxhhMhIbcSOSQH) (**A**) |
| **22 Mar 2027** | Monday | **Sri Gaura Purnima** | **541st Appearance of Sri Chaitanya Mahaprabhu**; fast till moonrise! | [drikpanchang.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQH_rGRZ2ILkPQlbIyVKLoNf5ciDTDrCdxUZeQLeGnyQso-Se2obP-XArTQm0pnG1vdEC2SCll436zQ9YuX756sqvStg2oGusGpwQT5INwjYRJHsj4NMrvmYB2c8xP4O9qojxC4xwqXI1bdbCxUKuwF20c35IB-OOZZRMGvddv4=) (**A**) |
| **23 Mar 2027** | Tuesday | **Gaurabda 541 New Year** *(Festival of Jagannatha Mishra)* | Break Gaura Purnima fast; Vishnu Masa starts! | [numoksha.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHXvOd-pxwFg1PLGh24uhwGj77vXaJ3vVijWaarzeXlN3YdyYufEBoEWpYtTcE2Co3pVlxdGn3PXUuiMhG2CZHqFqNvYoFV-IBLY5_6Fe_-dxBgMSSTp0cE3eVyi6pY1A61eIoEqFCOGg==) (**B**) |
| **15 Apr 2027** | Thursday | **Rama Navami** | Appearance of Lord Sri Ramachandra; fast till sunset | [srimayapurdhama.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFrAnROP2oKUXIK9IBh_pnvFLPyOnB35YE2Fc47bdxE1-qu-cPkouTJpFhNP4pEI23Zpd8ZqThgFJYmjhNg_iArVOJZ18lmTrP6E5DYEwhJRYuY6T52DMBFw6hIRxefQ2OU4Fszmyc=) (**A**) |
| **14 May 2027** | Friday | **Sita Navami** | Appearance of Srimati Sita Devi | [drikpanchang.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFUDzykmWa1JDhKrvb1XzELTiFoeoVzmMrRrOynVmfnQIYyNWIHLlTKqx3N1IVa2S4MB81bC-nN6fWt5rOhMBXCmyCPVrmwlmB4fZ66YzAJoHklsQSI8fdYVjQ9htAh-eroJxyjfsv0kCVor00RWCjHA1ULL7b0OdlraxYFPNL0OrU=) (**A**) |
| **19 May 2027** | Wednesday | **Nrsimha Chaturdasi** | Appearance of Lord Narasimhadeva; fast till dusk | [newvrindaban.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFoNgtroKIfAaQP10d-Q6nA6Lz3gtdnalwaIoRkmci9k_2ltj8O86lgL8n4Ab3gb6aQwLbMMsWZrLELZw5bZSrK1pibJnhGPgUtS03mHQaCLCXuz1tqM9_wxka_Q==) (**A**) |
| **05 Jul 2027** | Monday | **Jagannatha Ratha Yatra** | Ashadha Shukla Dwitiya (Puri & ISKCON Mayapur!) | [samvat.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGZ2MaPyeSrMT2pLVtkf4t-Bj8Cc9o7pLrNZZ6VtMOicF_vEonSeoZoQt-Uie7FWQkekCoS4C86RawqJBejw995YCC2TO0BtmArlKGXVALtjNNhpavNQtXVCF_b4a-Pmt7WwkF_vatFW9v0qw==) (**B**) |
| **18 Jul 2027** | Sunday | **Guru Purnima (Vyasa Purnima)** | **Chaturmasya Month 1 begins** (fast from *shak*/greens) | [samvat.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFb1h1QZJGInaZG0vS4fQawJ9g8ScL1WZxf9k1dfyABO6wDPoxgukLSGCy-qb1PHtpvtL4kgutdYkuuyJCaNsX9xEjiAufhBxrafapqVpfzruoZXCy11Zvzn3ach80XL7x02vHQ) / [drikpanchang.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQECnIGAgz74onkG7VSbZz_ltDkw5sB0R_O44QpHFiNxvDMSxChc9iT3ydBXAEqFWLJNflUnmDGv80ONB7PJn3bMB9XHrnicVwSqRl6Q3X6qqzTUfudMGlaNz30bH0e-NeOiVTEuT0qKglebQeN3JeTMdOkuN28iTNHOKALOx3lQ4j_ZNyM=) (**A**) |
| **12–17 Aug 2027** | Thu–Tue | **Jhulan Yatra** | 5-day swing festival (starts Pavitropana Ekadashi) | [vrindavanmathuraguide.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGKLVc6Ktq4ctO2YO_ZvTOBSv0hYMF1XNxN5obymupNlEVxUQFxRRzw6WOygbnEjFKHJznUoe3B5lr52crc7BPANqVxGYgYX5LkPftDtgxf29JoPdXiBrVkkwupGijqZXI46qzWzyBzUHPh0CU1jGtxb3ocskSwSLDtvXC58nRP8-Y=) (**B**) |
| **17 Aug 2027** | Tuesday | **Balarama Purnima** | Appearance of Lord Balarama (fast till noon); **Chaturmasya Month 2 begins** (no yogurt) | [iskconkurukshetra.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGfKDtbV28u0c2vH6FT-fWn1-_mcjwJRVvg6bVoWYJ52GG4dm0VMMVOU0FfqDOHsRRvk3vMpqyvgmu4scO3ZsjpTHsIi7zuU8Abu6b2Zaqp4WnLGbRXnHCFLh8O1xjqo3P16Vzs5NTz4lUyhMM=) (**A**) |
| **25 Aug 2027** | Wednesday | **Sri Krishna Janmashtami** | Fast till midnight; Nishita Puja (also Meghalaya Gazette holiday!) | [iskconhyderabad.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHObBGnF5FE3LrJoYSsVGC3lOFSxJh4nCGGZ6oBtWdqi3JJCH4L12_SwYz9riqhW4XHqNmTM21sEswui6vjItFR9AeQMNq_omUyAOZCljKKmbij2YP2dJTK7oHq7eYfVyV6KYaha3G1ug==) (**A**) |
| **26 Aug 2027** | Thursday | **Nandotsava & Srila Prabhupada Vyasa Puja** | Appearance of AC Bhaktivedanta Swami Prabhupada; fast till noon | [radhamadanmohan.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQG2dzKxz3pXyVTRvUPWQftemxby4-mU17yCBN0CJlpIg1CIOFoCTyOHZ8MB5OrT8G-BAvfWGSl7poc8LSPyAxQuCvP1Gq3ayPNi68_KNzfLtruXUu2JkK4iSZK81WkErTZd2mGVpBP1pw==) (**A**) |
| **08 Sep 2027** | Wednesday | **Radhashtami** | Appearance of Srimati Radharani; fast till noon | [iskconkurukshetra.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQE_OdiT-GlXCgfSDaVGx74Wd_9aCQ-D55TYp3XOqzal1S6qfET0JHt1MocpGZ6OLonvJyzEHVW5SnuKTvCRj0EHBKyoSNXOnvFphU9HdZipwRsRlhiN9CED587dB9896qPqmGCvkPuVM2w=) (**A**) |
| **12 Sep 2027** | Sunday | **Vamana Dwadashi** *(Bhadrapada)* | Appearance of Lord Vamanadeva (*primary Vaishnava observance*; Chaitra Shukla Dwadashi also Apr 17) | [drikpanchang.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEEcBr-YCsDAabESROIQ9TyuGeaqoeOpEQ653ZG-K8nd4quKPfXrcr0vU54UB402Xy3mpO0vrrSnPeD5otZfhcAqm9in0ijKCqpN9sS35ijdZk0YVdlcqb7tAt1EirWqq0fTrvXv3g8So08Gmpsn_fOY4EnbZlUVcGm7Binmc7OwefU) (**A**) |
| **15 Sep 2027** | Wednesday | **Bhadrapada Purnima** | **Chaturmasya Month 3 begins** (fast from milk); Prabhupada Sannyasa day | [drikpanchang.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEFZ9mp-YPCqL6phOORP4FM9uzsXSu8nNZBOzDmDvC-oRgGh2lQPlSPJmBw1TJUZ_0Gve5EjjY-CxQeEwRZXLqF90W5Gv77cOR3PNIWu5w0dEDpTTwU0U2SkBUJi-nY_Le8pmf2NBgRo93wvIjMP1H4SGTUI5IGZNq_8-J7DWI=) (**A**) |
| **14 Oct 2027** | Thursday | **Sharad Purnima (Kojagiri)** | **Chaturmasya Month 4 begins** (Oct 15; no urad dal); *Kartik Vrata* (Purnima–Purnima) starts | [samvat.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEQPsXhBxq9U9z9wt2P13SkW23BLRQ0mkY4rDgwwoQCduKsoIt356WNIM4YBFzRFwE9U_QoKJCK7xQ0uZ65y2ZX6V-TwM45U2UaDZV7OLnvSRRTCnBjBz-SpxhtfJsgpb6J37274H65iA==) (**B**) |
| **16 Oct – 14 Nov 2027** | Sat–Sun | **Damodara / Kartik Masa** *(Vaishnava month)* | Daily *Deepdaan* & *Damodarashtaka* offerings (*Purnima–Purnima* window Oct 15–Nov 14) | [numoksha.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGBN9wnAv_mT8QzFIRCmKZbozsCAyCXkBbWU2iuGc5RV1uP4oZOpb5Uul3wJznxVT1F_wnmUSgEKuebsmKqMf78mr5LRyOVoXY7sgTZ1T6D8tJvgemBG2mExmlmlOxR0YbKP__r_19vC0o=) (**B**) |
| **29 Oct 2027** | Friday | **Diwali / Deepavali** | Kartika Krishna Amavasya (Damodara-lila offering of ghee lamps) | [drikpanchang.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGeoLI7XGy-MLffu4QudH2QG1OZ6HBzPPOjEtwSOqMTNd5YvSKazwSnR0RG1BtYtc1mycL-kSUOOC_D5RfiR5dv37sXYNUHyV2XF1YQ7mkMLIR87cABElbxrS984G6yPw5ls0hYrH946lnGEzrj0LkNEbyryg==) (**A**) |
| **30 Oct 2027** | Saturday | **Govardhan Puja (Annakut)** | Kartika Shukla Pratipada; Go Puja & Giriraj feast | [drrpsharma.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGC2YBpNg1i2zxcio5pP5jb4CtEE4vdktkydSD_9HPkdRzmErwC0Qmim70k4p7A5T3y5HV8HyWbiJfJ7JWqHTNuwmpxII_3tw_36mEcniiRL99IdZSh6Jc0cYAa3A0HG71llVZBLuMyAcA=) (**B**) |
| **02 Nov 2027** | Tuesday | **Srila Prabhupada Disappearance Day** | Kartika Shukla Chaturthi; fast till noon | [iskconkurukshetra.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHWthzBS0DXEdJFYI2EZhJ92x4fiaQ7_DzrHitGxGHkRNgkB_4s3ondin4o9BXXn2ePbIoGYPlWabK4dDXtBrSkwYRXFlf6NttFKPgTH8_yKW898FHlP1lrKNv6KNTObSgZKMAJrEoYXRFqiPgR-MOesJkMjkkkIZLtvZPf4y8=) (**A**) |
| **06 Nov 2027** | Saturday | **Gopastami** | Kartika Shukla Ashtami; Go Puja | [sanatanhinducalendar.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGoodGVSl8OOjNv3IxbBErnp89PYCd2BCNc7b63qMYgL8X-agj3MdVC24ZOgbVSBOLhRyA_FM697-DQLafu5fk_i_HN8XmSkA-evNiHtFLI3CSQN2SXLTOoIcPojvS6ffHwKSvVkKwXphaC0ZTME988Pwyr6uPPloF30JdC9IpRyMmnfEEp4TjMmUiVs1uxWX8M) (**C**) |
| **10–14 Nov 2027** | Wed–Sun | **Bhishma Panchaka** | Final 5 days of Kartik (Devutthana Ekadashi → Kartik Purnima) | [drikpanchang.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQH_dBVNWluNXYC5TbU-k1hBjBBVQzb_n6-mD00VeMtdrQHNyMhc5WgxbZrCBu3xwiGUHmwDymZKdtGwNvtOaroa13Q_qKQXYZoOGHfETfp71w0P-qlpLJPPlFkyG4yfebt1f_PFGEKXntO5mPzSv3TukFepW7aVioNiywRr-aU21uiExKfarpFEBhB-K1pXLhw=) (**A**) |
| **14 Nov 2027** | Sunday | **Kartik Purnima (Rasa Purnima)** | **Chaturmasya ends**; Udaya-vyapini Purnima (upavasa Sat 13 Nov) | [drikpanchang.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQH_dBVNWluNXYC5TbU-k1hBjBBVQzb_n6-mD00VeMtdrQHNyMhc5WgxbZrCBu3xwiGUHmwDymZKdtGwNvtOaroa13Q_qKQXYZoOGHfETfp71w0P-qlpLJPPlFkyG4yfebt1f_PFGEKXntO5mPzSv3TukFepW7aVioNiywRr-aU21uiExKfarpFEBhB-K1pXLhw=) (**A**) |
| **09 Dec 2027** | Thursday | **Gita Jayanti** | Coincides with **Mokshada Ekadashi** | [drikpanchang.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHWIhMioaEfpXo1_Wnn6GsaNvjxzBFRsxXGHoKDTwDKpJrk7Fw1YRI6b2TKnWC3d3uqLy_suWsg8eR5qSHRqjgX3QbDNqdxntYrTAwvfGz265qwAcu0i15hbI01_lBOIKd8qwphsIZLyZWL0H_fjVaGmlTSl7LhnwTkMS4Xfkwj) (**A**) |

---

## 4. Meghalaya Official Holiday Gazette Baseline (2027)

**Primary Rank A Authority:** Government of Meghalaya, General Administration (A) Department, **Notification No. GAA.87/2026/18**, dated **October 15, 2026** ([meghalaya.gov.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGkuB0bVyy7T3UQQaXD8SxR-wQeUHIr5PtlHc4ThcrwIGZE0aDtCQLhFN05mLn7yHn5qlJPVkJTcqWbhK0lIrlNGYsi43RjCz1PlIOkovSRMv3ZWTPfujhON6YvBWkrLagK6oJ-55tdYmKZOeJ5SogQzElirA8wRLK8xF2COaaUrNcWhQ==) / [toolninja.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGbzq35TEKEtKJ2pMStYbtRu8SrzsRZp9U25A4Zm3QkUoI6slZMdkEuVurjtmubxJ9QGuITd91YTfGm4o0F2SvudMdZniwA0qUtOC1FUsuulyoBcPLN941_XHWtk9-IB7glSNv_pAc5iO_9a78=)):
- **23 General Holidays** (all offices, courts, schools; **22 Bank Holidays** omitting Mon 27 Dec) — key Meghalaya-specific dates: **Beh Deinkhlam** (Mon 12 Jul), **U Tirot Sing Day** (Sat 17 Jul), **Wangala Festival** (Fri 12 Nov), **Seng Kut Snem** (Tue 23 Nov), **Pa-Togan Nengminja Sangma Day** (Sun 12 Dec), **U SoSo Tham Day** (Sat 18 Dec), **Christmas Festival** (Fri 24–Mon 27 Dec), **U Kiang Nangbah Day** (Thu 30 Dec).
- **Special Holiday:** **Rev. Thomas Jones Day** (Tue 22 Jun 2027) — Khasi & Jaiñtia Hills districts only (all 7 districts: East/West/SW/Eastern West Khasi Hills, Ri-Bhoi, East/West Jaiñtia Hills).
- **Local Holidays (up to 3 per district):** Declared separately by Deputy Commissioners (or GAD directly for East Khasi Hills) for ***Shad Suk Mynsiem*, *Shad Nongkrem*, *Garo Labour Corps Day*, *Unitarian Anniversary Day***, and *Chad Sukra*.
- **Restricted Holidays (pick any 2):** Ambedkar Jayanti (14 Apr), Assamese Bihu (15 Apr), May Day (1 May), Buddha Purnima (20 May), Muharram (16 Jun), Id-e-Milad (15 Aug), Ganesh Chaturthi (4 Sep), Tithi of Sankar Dev (12 Sep), All Souls' Day (2 Nov), Guru Nanak's Birthday (24 Nov).

---

## 5. #27 Khasi Calendar 2027 (Shillong / Ïewduh)

**Community / Geography:** Khasi community of Meghalaya (East/West/SW/Eastern West Khasi Hills & Ri-Bhoi; **Shillong / Ïewduh** reference).

### 5.1 The 8-Day Khasi Traditional Market Week (*Ka 8 Sngi Ïew*) — **100% Verified Anchor!**

The Khasi & Jaiñtia hills share a continuous, unbroken **8-day rotating market week** running concurrently with the 7-day Gregorian week; the combined `(weekday, market-day)` pair repeats every **56 days** (`lcm(7, 8) = 56`).

| Cycle Index | Khasi Name (Shillong) | Parallel Pnar Name (Jowai) | Historical / Cultural Role |
| :---: | :--- | :--- | :--- |
| **0** | **Ïewduh** | Hat | Main central market day (Bara Bazaar, Shillong); **Nongkrem *Pomblang Iewduh* day** |
| **1** | **Lyngka** | Khyllaw | Day after Ïewduh; **Nongkrem final dance day (*Pomblang Lyngka*)** |
| **2** | **Nongkrem** | Pynsiñ | Behdeiñkhlam Day 1 (*Ka Sngi Pynsin*) |
| **3** | **Mawlong** | Mulong | Behdeiñkhlam Day 2 (*Ka Sngi Mulong*) |
| **4** | **Rynghep** | Musiang | Jowai *Iawmusiang* major market; Behdeiñkhlam Day 3 |
| **5** | **Shyllong** | Muchai | **Behdeiñkhlam Day 4 / Grand Finale (*Ka Sngi Muchai*)** |
| **6** | **Pomtiah** | Pyngkat | Nongkrem opening ritual (*Pomtiah*) |
| **7** | **Umni** | Thymbleiñ | Nongkrem private ritual (*Umni*) |

**Mathematical Anchor Verification (5 Independent Dates ALL Locked to `0 mod 8`!!):**

| Date | Weekday | Festival / Ritual Event (Source) | Days Since 2024-07-03 | `mod 8` | Computed Cycle Day | Match? |
| :--- | :--- | :--- | ---: | :---: | :--- | :---: |
| **2024-07-03** | Wed | Behdeiñkhlam 2024 Day 4 (*Muchai*) — `utsav.gov.in` (**A/B**) | 0 | **0** | Shyllong / Muchai (`idx=5`) | EXACT |
| **2025-07-14** | Mon | Behdeiñkhlam 2025 Day 4 (*Muchai*) — *The Shillong Times* (**B**) | 376 (`47×8`) | **0** | Shyllong / Muchai (`idx=5`) | EXACT |
| **2026-07-09** | Thu | Behdeiñkhlam 2026 Day 4 (*Muchai*) — `dionfest.com` / `breeziah.com` (**C**) | 736 (`92×8`) | **0** | Shyllong / Muchai (`idx=5`) | EXACT |
| **2026-10-30 → 11-02** | Fri–Mon | Nongkrem 2026: *Pomtiah* (Oct 30), *Umni* (Oct 31), *Iewduh* (Nov 1), *Lyngka* (Nov 2) — *The Shillong Times* (**B**) | 849–852 | **1,2,3,4** | Pomtiah, Umni, Ïewduh, Lyngka | EXACT |
| **2027-07-12** | Mon | **Beh Deinkhlam 2027** — Meghalaya Gazette `GAA.87/2026/18` (**A**) | 1104 (`138×8`) | **0** | **Shyllong / Muchai (`idx=5`)** | **EXACT!** |

> **Formula for ANY date `d`:** `idx = (5 + (d - date(2027, 7, 12)).days) % 8`  
> **2027 Opening Cycle (Full 8 Days):** Fri 1 Jan = *Shyllong* · Sat 2 Jan = *Pomtiah* · Sun 3 Jan = *Umni* · **Mon 4 Jan = *Ïewduh*** · Tue 5 Jan = *Lyngka* · Wed 6 Jan = *Nongkrem* · Thu 7 Jan = *Mawlong* · Fri 8 Jan = *Rynghep*.  
> **1st Day of Each Month in 2027 (Khasi):** Jan 1 *Shyllong* · Feb 1 *Rynghep* · Mar 1 *Ïewduh* · Apr 1 *Umni* · May 1 *Shyllong* · Jun 1 *Rynghep* · Jul 1 *Nongkrem* · Aug 1 *Lyngka* · Sep 1 *Ïewduh* · Oct 1 *Pomtiah* · Nov 1 *Shyllong* · Dec 1 *Mawlong*. (Boundary: Thu 31 Dec 2026 = *Rynghep*; Sat 1 Jan 2028 = *Nongkrem*.)

### 5.2 All 12 Khasi Months (1:1 Mapped to Gregorian Calendar)
*(Verified via [khasijaintiacalendar.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQG3JDri7bGCAOay3acVE0pPaHcbJI0YhI76EJ9GXVpC8Evagq-xBQUkcDO9lUog3OgmGaz5GK7gU1pyTQinNuz3s7WRRuE30c1PotQGLL_711CqqJltaew=) (**B**).)*

| # | Khasi Month | Gregorian Month (2027) | # | Khasi Month | Gregorian Month (2027) |
| ---: | :--- | :--- | ---: | :--- | :--- |
| 1 | **Kyllalyngkot** | January (31d) | 7 | **Naitung** | July (31d) |
| 2 | **Rymphang** | February (28d) | 8 | **Nailar** | August (31d) |
| 3 | **Lber** | March (31d) | 9 | **Nailur** | September (30d) |
| 4 | **Ïaïong** | April (30d) | 10 | **Risaw** | October (31d) |
| 5 | **Jymmang** | May (31d) | 11 | **Naiwieng** | November (30d) |
| 6 | **Jylliew** | June (30d) | 12 | **Nohprah** | December (31d) |

### 5.3 Major Khasi Festivals & Observances in 2027

| Observance | 2027 Date / Window | Weekday | Status (Fixed / Gazette vs Community-Announced) | Source / Rank |
| :--- | :--- | :--- | :--- | :--- |
| **Shad Suk Mynsiem** *(Weiking Ground, Shillong)* | **Mid-April 2027** *(exact 3 days TBA)* | TBA | **COMMUNITY-ANNOUNCED** by *Seng Khasi Kmie*; East Khasi Hills DC/GAD declares Local Holiday! *(Ref: 2025 Apr 7; 2026 Apr 11–13.)* | *The Shillong Times* (**B**); Meghalaya `GAA.87/2026/18` (**A**) |
| **Rev. Thomas Jones Day** | **22 Jun 2027** | Tuesday | **Fixed Special Holiday** (Khasi & Jaiñtia districts) | Meghalaya `GAA.87/2026/18` (**A**) |
| **U Tirot Sing Day** | **17 Jul 2027** | Saturday | **Fixed General Holiday** (statewide; death anniversary of freedom fighter) | Meghalaya `GAA.87/2026/18` (**A**) |
| **Ka Pomblang Nongkrem (Nongkrem Dance)** *(Smit, Hima Khyrim)* | **Late Oct / Nov 2027** *(5 days TBA)* | TBA | **VILLAGE/SYIEM-ANNOUNCED** by Hima Khyrim according to traditional market-week sequence (*Pomtiah → Umni → Ïewduh → Lyngka*). *(Ref: 2026 was Oct 30–Nov 2.)* | *The Shillong Times* (**B**); Meghalaya `GAA.87/2026/18` (**A**) |
| **Seng Kut Snem** | **23 Nov 2027** | Tuesday | **Fixed General Holiday** (Seng Khasi Foundation Day, est. 1899) | Meghalaya `GAA.87/2026/18` (**A**) |
| **U SoSo Tham Day** | **18 Dec 2027** | Saturday | **Fixed General Holiday** (Khasi poet laureate) | Meghalaya `GAA.87/2026/18` (**A**) |
| **Christmas Festival** | **24–27 Dec 2027** | Fri–Mon | **Fixed General Holiday** (banks closed Dec 24–26 only) | Meghalaya `GAA.87/2026/18` (**A**) |
| **U Kiang Nangbah Day** | **30 Dec 2027** | Thursday | **Fixed General Holiday** (shared Khasi–Jaiñtia freedom fighter) | Meghalaya `GAA.87/2026/18` (**A**) |

*(Note: **Chad Sukra** is a **Jaiñtia/Pnar** festival, NOT Khasi — see Section 7!)*

---

## 6. #28 Garo Calendar 2027 (Tura / A'chik)

**Community / Geography:** Garo (*A'chik Mande*) community of Meghalaya (West, East, North, South & South West Garo Hills; **Tura** reference).  
**Script:** Roman / Latin (**A'chik** orthography using raised dot `•` or apostrophe `'` for glottal stop).  
**Religious Demographics Note:** Today the **Garo community is overwhelmingly Christian** (largely Baptist & Catholic), so **Christmas (Dec 24–27)** and **New Year's Day (Jan 1)** are the largest community-wide holidays, while traditional *Songsarek* (*Wangala*, *Agalmaka*, *Rongchugala*, *Den'bilsia*, *A'seiroka*) agricultural rites are preserved as vibrant cultural heritage festivals!

### 6.1 Traditional 12 A'chik (Garo) Month Names (*Ja bimingrang*)
*(Cross-verified via [Wikimedia Incubator](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHCOJY1mbzBPWK_QjEkBOrnlo9iCrM4rkay6LB8Jj4tAFkAuvEzps4fz6D2zvaYyDXCNj1B2vjmr46Uyz1FraHQ7vVYY3xFX1nJsYh8QAA_AOPsuk85iGfSkuGzmGflOsRKq8bg-6OyCFk9bFTds-hsIXlJnSja9K2vnSa3r-LVMrHwQ=) (**B**) and [masteranylanguage.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQH0XBEscgB80ls0zu-GuhOVvyT_mi0jifbG4egKS0bqNqxFpEZW-yrOiS1s3QZXkUmnU6P0omjJbuLlkf-nHTr5pLAhFStyM4by04Emdb8mu0P2Y07lmacsc5LRFW2L-OcmdRiHrCTm__d6a34kxetRX597jdXN07EzXR-qbZcbZ2gEdZ5M8pfF4F58pokdjEB8aUcWdXSkNWmyASPX9cxZBF3COfTFGlEDWdx8=) (**C**). Tied to the *jhum* shifting-cultivation cycle — note **Jabilsi** / Nov marks field planning!)*

| # | A'chik Month | Gregorian Month (2027) | # | A'chik Month | Gregorian Month (2027) |
| ---: | :--- | :--- | ---: | :--- | :--- |
| 1 | **Roro** | January (31d) | 7 | **Wasosi** | July (31d) |
| 2 | **Dongro** | February (28d) | 8 | **Sampang** | August (31d) |
| 3 | **Gal•mak** (*Gal'mak*) | March (31d) | 9 | **Miraa** | September (30d) |
| 4 | **Mige** | April (30d) | 10 | **Wanma** | October (31d) |
| 5 | **Kilge** | May (31d) | 11 | **Jabilsi** | November (30d) |
| 6 | **Bandoni** | June (30d) | 12 | **Salginchi** | December (31d) |

### 6.2 Major Garo Festivals & Observances in 2027

| Observance | 2027 Date / Season | Weekday | Status (Gazetted / Fixed vs Village-Decided) | Source / Rank |
| :--- | :--- | :--- | :--- | :--- |
| **New Year's Day** | **01 Jan 2027** | Friday | **Fixed General Holiday** (major Christian-majority celebration) | Meghalaya `GAA.87/2026/18` (**A**) |
| **Den'bilsia** | **Feb 2027** *(Dongro)* | TBA | **VILLAGE-DECIDED** traditional Songsarek winter-end/spring-transition ritual | [megartsculture.gov.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQF4lVFB5qvTzQq_KKZtxdBN7Wpu0Ohj6ojo15yFH_na_Xf0eSdJFs7tKHL7OVqdMdDID9uO4QFRXo8Fhi6or5KlrxEpAIXKy7jfXYIdqrg8op6cY_yaMqGPvcKdnnjGwAJfnDxmrfsF5WsxzQ==) (**A**) |
| **Agalmaka** *(with **A'seiroka** folk song/dance)* | **Mar 2027** *(Gal•mak)* | TBA | **VILLAGE-DECIDED** (*Nokma*-led *jhum* clearing/burning ritual honoring *Misi Saljong*) | [wikipedia.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHszixUiRxRWIUY71FIs7-K85ZdNF4tC0lqPNhd_bifFKJbnBmtp1O4FP73gJzmZ6TqY0lM4rkay6LB8Jj4tAFkAuvEzps4fz6D2zvaYyDXCNj1B2vjmr46Uyz1FraHQ7vVYY3xFX1nJsYh8Q==) (**B**) |
| **Good Friday / Easter** | **26 Mar / 28 Mar 2027** | Fri / Sun | **Good Friday: Fixed General Holiday** (major Christian observance) | Meghalaya `GAA.87/2026/18` (**A**) |
| **Garo Labour Corps Day** | **16 Jul 2027** | Friday | **Fixed Local Holiday** (Tura / Garo Hills — 69th Garo Labour Corps, WWI 1917–18) | Meghalaya `GAA.87/2026/18` (**A**); *The Shillong Times* (**B**) |
| **Rongchugala** | **Autumn / Post-Harvest 2027** | TBA | **VILLAGE-DECIDED** (*Nokma*-led first-crop *rongchu* flattened rice offering) | [megartsculture.gov.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHnat6BAoDSGFuT00v55vebZ2kKnD6pzKF1CHiX1LQWfgOxIDBZVLtuPlUt0HUkaUyMKh83gOHlCt6pj5FLMzcuDqBmqMxqZ30OPPaufao3t1-g078sWv8Erz7T1R68WPSapSYd0Qo7F85H1Q==) (**A**) |
| **Wangala (100 Drums Festival)** *(Asanang, near Tura)* | **Fri, 12 Nov 2027** *(main gazetted day; multi-day ~11–13 Nov TBA)* | Friday | **GAZETTED GENERAL HOLIDAY** for **12 Nov 2027**! Village-level Wangala feasts vary Sep–Dec; state 100 Drums Wangala Festival schedule confirmed by committee. | Meghalaya `GAA.87/2026/18` (**A**); [meghalaya.gov.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHGg0PykcBfjnGQ7SqNwVHaKpKOxX6o6lh31vh1LRP7bkk0qx5X64sllUSGpWoBl03MCp6v0810WUD0owuSASxgGEs9TbesSkSGoPl2baSNdYTPvvgU-Q==) (**A**) |
| **Pa-Togan Nengminja Sangma Day** | **12 Dec 2027** | Sunday | **Fixed General Holiday** (Garo warrior/freedom fighter; note: NOT "Galo" — Galo is Arunachal Pradesh!) | Meghalaya `GAA.87/2026/18` (**A**) |
| **Christmas Festival** | **24–27 Dec 2027** | Fri–Mon | **Fixed General Holiday** (major Garo Hills celebration; banks closed Dec 24–26) | Meghalaya `GAA.87/2026/18` (**A**) |

---

## 7. #29 Jaintia / Pnar Calendar 2027 (Jowai / Iawmusiang)

**Community / Geography:** Jaiñtia / Pnar community of Meghalaya (West & East Jaiñtia Hills; **Jowai / Iawmusiang** reference).

### 7.1 The 8-Day Pnar / Jaiñtia Market Week (*Ka 8 Sngi Iaw*) — **100% Verified Anchor!**

Identical continuous 8-day phase as the Khasi calendar (see Section 5.1 for the 5-date mathematical proof locked to `2027-07-12` Mon = **Muchai**, `idx=5`!).

| Cycle Index | Pnar / Jaiñtia Name | Parallel Khasi Name | Key Jowai Significance |
| :---: | :--- | :--- | :--- |
| **0** | **Hat** | Ïewduh | Traditional market day |
| **1** | **Khyllaw** | Lyngka | Traditional market day |
| **2** | **Pynsiñ** (*Pynsin*) | Nongkrem | **Behdeiñkhlam Day 1** (*Bam Tyngkong*, *Khnong* setup) |
| **3** | **Mulong** | Mawlong | **Behdeiñkhlam Day 2** (*Knia Aitnar*; Raliang/Nartiang market) |
| **4** | **Musiang** (*Iawmusiang*) | Rynghep | **Main Jowai market day (*Iawmusiang*)**; **Behdeiñkhlam Day 3** |
| **5** | **Muchai** (*Mushai*) | Shyllong | **Behdeiñkhlam Day 4 / Finale** (*Rot* procession & *Datlawakor* at Aitnar pool!) |
| **6** | **Pyngkat** | Pomtiah | Traditional market day |
| **7** | **Thymbleiñ** (*Thymblein*) | Umni | Traditional market day |

**1st Day of Each Month in 2027 (Pnar):** Jan 1 *Muchai* · Feb 1 *Musiang* · Mar 1 *Hat* · Apr 1 *Thymbleiñ* · May 1 *Muchai* · Jun 1 *Musiang* · Jul 1 *Pynsiñ* · Aug 1 *Khyllaw* · Sep 1 *Hat* · Oct 1 *Pyngkat* · Nov 1 *Muchai* · Dec 1 *Mulong*.

### 7.2 Traditional 12 Pnar Month Names (vs Khasi)
*(Verified via [speakyourroots.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFa00iJuYlWBqMgd7JdAl9piekJjlmjcwvNh1cmgdWirotDOFIxLz5sxHWwsznqUgy23Crdq9OkZDz1tBjv6sU0SXsL0ivQFGkwTsYjC1jlC6QUt0zkHvhdBJdnnBwh0wmiYMadztKc1C2eMQd7LyHr8szFDJ4gIY=) (**B**) and *The Shillong Times* (**B**). Note: Some modern/official documents reuse standard Khasi names; indigenous rural Pnar reckoning historically counted lunar cycles up to 13 moons, with numbered prefixes `Nai-` = moon!)*

| # | Traditional Pnar Month | Standard Khasi Equivalent | Notes / Meaning |
| ---: | :--- | :--- | :--- |
| 1 | **Duiatra** *(Jan)* | Kyllalyngkot | Cold winter transition |
| 2 | **Thohlakhmi** *(Feb)* | Rymphang | Pre-spring transition |
| 3 | **Wisu** *(Mar)* | Lber | Spring / windy onset |
| 4 | **Naitung** *(Apr)* | Ïaïong | *Note: "Naitung" maps to July in Khasi — regional dialect shift!* |
| 5 | **Naisan** *(May)* | Jymmang | 5th moon (*san* = five) |
| 6 | **Naiynru** *(Jun)* | Jylliew | 6th moon (*ynru* = six) |
| 7 | **Naiyññiaw** *(Jul)* | Naitung | 7th moon (*yññiaw* = seven) |
| 8 | **Naisaphra** *(Aug)* | Nailar | 8th moon (*phra* = eight) |
| 9 | **Naikhynde** *(Sep)* | Nailur | 9th moon (*khynde* = nine) |
| 10 | **Naichiphaw** *(Oct)* | Risaw | 10th moon (*chiphaw* = ten) |
| 11 | **Khonchonglad** *(Nov)* | Naiwieng | "Minor leisure/rest" post-harvest |
| 12 | **Kmaichonglad** *(Dec)* | Nohprah | "Major leisure/rest" full winter halt |

### 7.3 Major Jaiñtia / Pnar Festivals & Observances in 2027

| Observance | 2027 Date / Window | Weekday | Status (Fixed / Gazette vs Committee-Announced) | Source / Rank |
| :--- | :--- | :--- | :--- | :--- |
| **Chad Sukra** *(Jowai, West Jaiñtia Hills)* | **April 2027** *(early–mid Apr TBA)* | TBA | **COMMITTEE-ANNOUNCED** (*Seiñraij Jowai* — pre-sowing agricultural dance; ref 2026: Apr 3–5) | *The Shillong Times* (**B**); [exploreshareinspire.com](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFKAAdGTEXHotQQUKDPM36N2curIUy6AuVU9NX3Yw20nVJNjxxuwgl_jmNpD3nKfaBLE6B4YkyQVAZPt9ke4oDgZJYxxdJm8HFVa1k6g58BHUg3jp7kC7LFRpB3QAey4JjaI_7hObj5MYRSimhJ9rsN-vmpeDd22oQbtuqe9oViB4Vl6y-oU8rfg2c=) (**C**) |
| **Rev. Thomas Jones Day** | **22 Jun 2027** | Tuesday | **Fixed Special Holiday** (includes East & West Jaiñtia Hills) | Meghalaya `GAA.87/2026/18` (**A**) |
| **Behdeiñkhlam** *(Jowai — 4-day *Ki Soo Sngi Le Iaw*)* | **Mon, 12 Jul 2027** *(Gazetted Day 4 *Muchai*; **derived 4-day window: Fri 09 – Mon 12 Jul 2027**)* | **Mon** *(climax)* | **GAZETTED GENERAL HOLIDAY: 12 Jul 2027!** Days 1–3 (*Pynsiñ* Fri 9, *Mulong* Sat 10, *Musiang* Sun 11) derived from fixed 4-day sequence anchored to 12 Jul — *pending official Seiñraij Jowai confirmation!* | Meghalaya `GAA.87/2026/18` (**A**); [seinraijjowai.org](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGgytTgaWAbeJnmUYcn5IJOdTnUTFbaLaINDvc2LOSdR-fHoBrMa1x-VOZMwLi3FjxLGhMbXUdO5o3RHFgl8CGZ3R5y0ab-CkSAcYGlvFXxpOIlW9YK1MNyJ-jUu6OK9jFJ7ssAmioibRRhNFrELUHH5Soo) (**A**) |
| **Chad Laho (Laho Dance)** | Performed during **Behdeiñkhlam (Jul)** & cultural gatherings | Various | **Not a standalone fixed date** — social folk dance (1 woman between 2 men, witty rhyming couplets, no drums) performed at festivals & village gatherings | [bookmydance.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHLe1OBWQlMf5gVFE7awtiah7R5B-IqUMIygH6SM3_Qg5czM5p4mFo4e2Z7mvQCrDdF92Z8rcaMluQJh7dEd_OwqimPH6clTTMDsRRdiIaOe7CWrFvMTRi9k3EktNSVVXuY0O7mKi) (**C**) |
| **U Kiang Nangbah Day** | **30 Dec 2027** | Thursday | **Fixed General Holiday** (Jaiñtia freedom fighter executed 1862) | Meghalaya `GAA.87/2026/18` (**A**) |
| **Kyllang Rock / Regional Fairs** | No fixed annual calendar date | — | **Geography correction:** *Kyllang Rock* is in **West Khasi Hills** (near Mairang), NOT Jaiñtia Hills; regional winter tourism/cultural fairs are ad-hoc state-announced. | [meghalayatourism.in](https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHJfNsh_bOg7EbZdgKJQ3xWFJ_EeLavXQqlKYzPWh_EkB8HfxPbjXrfFKp9XsBIgnqUKhv6CYHX7M7JYtA6C0cZt9Y1Tfl4fiQwWCEghxQHyCxirVDbtSoykXfc6VzJ5O6XTgZQZsbb8VUh0et8BR2GTvZ6qnBiMITEc_UFJy2uHRBK8ii-LvQOxTAGJMgu) (**A**) |

---

## 8. Cross-Calendar Conflicts, Edge Cases & Honest Gaps Summary

1. **Major 2027 Date Conflicts Flagged:**
   - **Islamic (Umm al-Qura vs India DoPT vs Kerala):**
     - *Eid-ul-Fitr:* Tue 09 Mar (Saudi/UaQ) vs **Wed 10 Mar (DoPT, Kerala, `moonsighting.com` India curve)**.
     - *Eid-ul-Adha:* Sun 16 May (Saudi/UaQ) vs **Mon 17 May (DoPT, Kerala, `moonsighting.com` India curve)**.
     - *Ashura (10 Muharram 1449):* **Tue 15 Jun (UaQ & Kerala)** vs **Wed 16 Jun (DoPT & Meghalaya RH)**.
     - *Milad-un-Nabi:* **Sat 14 Aug (UaQ & Kerala)** vs **Sun 15 Aug (DoPT & Meghalaya RH — collides with Independence Day & Shahenshahi Navroz!)**.
     - *Double Isra & Mi'raj (27 Rajab):* Tue 05 Jan 2027 **and** Sat 25 Dec 2027.
   - **Parsi (3 Distinct Systems — never merge!):**
     - *Navroz (1397 YZ):* **Sun 21 Mar** (Fasli) vs **Fri 16 Jul** (Kadmi) vs **Sun 15 Aug** (Shahenshahi / MH+GJ gazettes).
     - *Pateti:* Strictly **Gatha 5** (Sat 14 Aug Shahenshahi), though Gujarat gazette names Sun 15 Aug *"Pateti"*.
     - *Khordad Sal weekday check:* Fri 20 Aug 2027 (Shahenshahi; one web snippet mislabeled it Thursday).
   - **Gaudiya Vaishnava (Smarta vs ISKCON + City-Dependent GCal):**
     - Verified **+1d Vaishnava shifts** in 2027: **Pausha Putrada** (Jan 18→19), **Nirjala** (Jun 14→15), **Kamika** (Jul 29→30), **Rama** (Oct 25→26).
     - **Location/source check needed closer to date:** **Parsva Ekadashi** (Drik Sep 11 vs `jit-app.com` Mayapur Sep 12) and **Papankusha Ekadashi** (Drik Oct 11 vs alt Oct 10).
     - **Exact Mayapur-specific *Parana* minutes** were not publicly indexed in 2027 search results; Delhi IST *Parana* windows are reported above (~35–40 min offset vs Mayapur).
   - **Meghalaya (Fixed/Gazetted vs Village/Committee-Announced):**
     - **8-day Khasi & Pnar market week anchor is 100% locked** across 5 independent sources (2024–2027, all `0 mod 8`), anchoring `2027-07-12` = *Shyllong / Muchai*.
     - **Confirmed gaps (honestly unannounced as of Dec 2026):** Exact 2027 dates for *Shad Suk Mynsiem* (mid-Apr), *Ka Pomblang Nongkrem* (late Oct/Nov), *Chad Sukra* (Apr), *Den'bilsia* (Feb), *Agalmaka/A'seiroka* (Mar), *Rongchugala* (autumn), and multi-day *Wangala* sub-days around gazetted Fri 12 Nov 2027. These are traditionally set weeks prior by *Seng Khasi Kmie*, *Hima Khyrim*, *Seiñraij Jowai*, and village *Nokmas*.
