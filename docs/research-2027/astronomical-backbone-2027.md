# Astronomical Backbone 2027 — JPL DE421 + Skyfield Truth Table

**Source:** Computed locally using `Skyfield` + **JPL DE421** (`de421.bsp`) + variable **Lahiri / Chitrapaksha ayanamsa** (`calendar-pipeline/calendar_pipeline/ayanamsa.py`), cross-checked against Drik Panchang, IMD Rashtriya Panchang Saka 1948 (through `2027-04-20`), NASA/timeanddate eclipse data, and Batch 7.  
**Time zone:** `Asia/Kolkata` (`+05:30`, IST).  
**Coverage:** `2026-12-01` .. `2028-01-31` (plus eclipse & equinox context).

---

## 1. All 14 Sidereal Sankrantis (Dec 2026 – Jan 2028)

Exact solar ingress instants (Sun nirayana longitude crossing `30° × sign_index`). Compare with Drik Panchang (~3–6 min faster due to minor ayanamsa/delta-T model difference; **every single date matches** except where sunset vs aparahna cutoff differs — shown explicitly!).

| # | Rasi | Exact Instant (IST) | Day | Lahiri Ayanamsa (°) | Sunset Rule (TN/OD/NP) | Aparahna 0.6 (KL) |
|---:|---|---|---|---:|---|---|
| 8 | **Dhanus** | `2026-12-16 10:25:14` | Wed | `24.23381` | `2026-12-16` | `2026-12-16` |
| 9 | **Makara** | `2027-01-14 21:10:38` | Thu | `24.23494` | `2027-01-15` | `2027-01-15` |
| 10 | **Kumbha** | `2027-02-13 10:09:17` | Sat | `24.23607` | `2027-02-13` | `2027-02-13` |
| 11 | **Mina** | `2027-03-15 07:00:18` | Mon | `24.23721` | `2027-03-15` | `2027-03-15` |
| 0 | **Mesha** | `2027-04-14 15:28:36` | Wed | `24.23837` | `2027-04-14` | **`2027-04-15`** *(split!)* |
| 1 | **Vrisha** | `2027-05-15 12:19:57` | Sat | `24.23955` | `2027-05-15` | `2027-05-15` |
| 2 | **Mithuna** | `2027-06-15 18:56:10` | Tue | `24.24075` | `2027-06-16` | `2027-06-16` |
| 3 | **Karkata** | `2027-07-17 05:49:09` | Sat | `24.24195` | `2027-07-17` | `2027-07-17` |
| 4 | **Simha** | `2027-08-17 14:13:58` | Tue | `24.24315` | `2027-08-17` | **`2027-08-18`** *(split!)* |
| 5 | **Kanya** | `2027-09-17 14:10:47` | Fri | `24.24433` | `2027-09-17` | **`2027-09-18`** *(split!)* |
| 6 | **Tula** | `2027-10-18 02:09:10` | Mon | `24.24550` | `2027-10-18` | `2027-10-18` |
| 7 | **Vrischika** | `2027-11-17 01:58:48` | Wed | `24.24665` | `2027-11-17` | `2027-11-17` |
| 8 | **Dhanus** | `2027-12-16 16:39:11` | Thu | `24.24778` | `2027-12-16` | **`2027-12-17`** *(split!)* |
| 9 | **Makara** | `2028-01-15 03:24:15` | Sat | `24.24891` | `2028-01-15` | `2028-01-15` |

*IMD Saka 1948 comparison (4 official 2026–27 points): Dhanus `10:25` (`Δ +0.2m`), Makara `21:10` (`Δ +0.6m`), Kumbha `10:09` (`Δ +0.3m`), Mina `07:00` (`Δ +0.3m`), Mesha `15:28` (`Δ +0.6m`) — **all within 0.6 minutes!**

---

## 2. Tropical Equinoxes & Solstices (JPL DE421, IST)

| Event | Exact Instant (IST) | Day |
|---|---|---|
| Winter Solstice (Dec 2026) | `2026-12-22 02:20:14` | Tue |
| **Vernal Equinox (Mar 2027)** | `2027-03-21 01:54:41` | Sun |
| **Summer Solstice (Jun 2027)** | `2027-06-21 19:40:50` | Mon |
| **Autumnal Equinox (Sep 2027)** | `2027-09-23 11:31:43` | Thu |
| **Winter Solstice (Dec 2027)** | `2027-12-22 08:12:09` | Wed |

*(Fixed **Indian National Calendar Saka 1949**: `Chaitra 1 = Mon 2027-03-22` — non-leap year 2027, 365 days.)*

---

## 3. All 5 Eclipses in 2027 (+ India Visibility)

| Date | Day | Type | Visible in India? | Notes / Sutak |
|---|---|---|---|---|
| `2027-02-06` | Sat | Annular Solar Eclipse | **No** | S. America / Atlantic / W. Africa; no India Sutak |
| `2027-02-20 / 21` | Sat–Sun | Penumbral Lunar Eclipse | **Geometrically visible (pre-dawn)** | `02:42:20–06:43:19 IST` (Max `04:42:51`, Pen. Mag `0.9286`); faint dimming, no Sutak |
| `2027-07-18` | Sun | Penumbral Lunar Eclipse (tiny, ~12 min) | **Marginal / imperceptible** | `21:26:57–21:38:45 IST` (Pen. Mag `0.0014`); no Sutak |
| **`2027-08-02`** | **Mon** | **Total Solar Eclipse (Partial in India)** | **YES — all India** | Coincides with **Aadi Amavasai / Karkidaka Vavu / Somvati Amavasya**; Sutak applies |
| `2027-08-17` | Tue | Penumbral Lunar Eclipse | **No (daytime)** | `10:54:29–14:33:03 IST` (Max `12:43:43`); daytime in India, no Sutak |

### `Mon 2027-08-02` Partial Solar Eclipse — Major Indian City Timings (IST)

*(Secondary source corroborated; ISO 12312-2 eclipse glasses required — India is NOT in totality!)*

| City | Partial Begins (IST) | Maximum Eclipse (IST) | Partial Ends (IST) | Sun Covered |
|---|---:|---:|---:|---:|
| **New Delhi** | `15:54` | `16:29` | `17:03` | ~8% |
| **Mumbai** | `15:47` | `16:42` | `17:32` | ~32% |
| **Bengaluru** | `15:59` | `16:53` | `17:43` | ~39% |
| **Chennai** | `16:03` | `16:54` | `17:42` | ~34% |
| **Kolkata** | `16:15` | `16:44` | `17:12` | ~6% |

*(Cross-check exact contact seconds against NASA GSFC / timeanddate / IMD before shipping UI alerts.)*

---

## 4. All New Moons & Full Moons (Dec 2026 – Jan 2028, JPL DE421, IST)

| Phase | Exact Instant (IST) | Day | Amanta Start (Delhi) | Classical Month | Adhika? |
|---|---|---|---|---|---|
| New Moon | `2026-12-09 06:21:51` | Wed | `2026-12-09` Wed | Margashirsha | No |
| Full Moon | `2026-12-24 06:58:14` | Thu | — | — | — |
| New Moon | `2027-01-08 01:54:23` | Fri | `2027-01-08` Fri | Pausha | No |
| Full Moon *(Supermoon)* | `2027-01-22 17:47:23` | Fri | — | — | — |
| New Moon *(Mauni + Shani)* | `2027-02-06 21:26:07` | Sat | `2027-02-07` Sun | Magha | No |
| Full Moon *(Supermoon)* | `2027-02-21 04:53:39` | Sun | — | — | — |
| New Moon *(Somvati)* | `2027-03-08 14:59:28` | Mon | `2027-03-09` Tue | Phalguna | No |
| Full Moon *(Holi / Gaura Purnima)* | `2027-03-22 16:13:47` | Mon | — | — | — |
| New Moon | `2027-04-07 05:21:09` | Wed | `2027-04-07` Wed | **Chaitra** *(Shaka 1949)* | No |
| Full Moon | `2027-04-21 03:57:09` | Wed | — | — | — |
| New Moon | `2027-05-06 16:28:38` | Thu | `2027-05-07` Fri | Vaishakha | No |
| Full Moon *(Seasonal Blue Moon)* | `2027-05-20 16:29:01` | Thu | — | — | — |
| New Moon | `2027-06-05 01:10:21` | Sat | `2027-06-05` Sat | Jyeshtha | No |
| Full Moon | `2027-06-19 06:14:21` | Sat | — | — | — |
| New Moon *(Pratipada Kshaya!)* | `2027-07-04 08:32:05` | Sun | `2027-07-04` Sun | Ashadha *(Kutchi Beej `Jul 5`)* | No |
| Full Moon *(Guru Purnima)* | `2027-07-18 21:14:55` | Sun | — | — | — |
| New Moon *(Somvati + Solar Eclipse)* | `2027-08-02 15:35:14` | Mon | `2027-08-03` Tue | Shravana | No |
| Full Moon *(Raksha Bandhan)* | `2027-08-17 12:58:41` | Tue | — | — | — |
| New Moon *(Monthly Black Moon)* | `2027-08-31 23:11:11` | Tue | `2027-09-01` Wed | Bhadrapada | No |
| Full Moon | `2027-09-16 04:33:31` | Thu | — | — | — |
| New Moon *(Pratipada Kshaya!)* | `2027-09-30 08:06:05` | Thu | `2027-09-30` Thu | Ashwina *(Navratri starts)* | No |
| Full Moon *(Sharad Purnima)* | `2027-10-15 19:17:00` | Fri | — | — | — |
| New Moon *(Diwali)* | `2027-10-29 19:06:34` | Fri | `2027-10-30` Sat | **Kartika** *(VS 2084)* | No |
| Full Moon *(Dev Diwali / Guru Nanak)* | `2027-11-14 08:55:55` | Sun | — | — | — |
| New Moon | `2027-11-28 08:54:26` | Sun | `2027-11-29` Mon | Margashirsha | No |
| Full Moon | `2027-12-13 21:38:48` | Mon | — | — | — |
| New Moon *(Somvati)* | `2027-12-28 01:42:19` | Tue | `2027-12-28` Tue | Pausha | No |
| Full Moon | `2028-01-12 09:33:05` | Wed | — | — | — |
| New Moon | `2028-01-26 20:42:31` | Wed | `2028-01-27` Thu | Magha | No |

**Confirmed:** **0 Adhika months & 0 Kshaya months** in Indic lunisolar calendars in 2027. *(Contrast: **Tibetan Phugpa 2154** DOES insert a **Leap 2nd Month** from `2027-03-09` to `2027-04-06` — see [05-himalayan-northeast.md](05-himalayan-northeast.md).)*

---

## 5. Sunrise Kshaya & Vriddhi Tithi Audit — Ekadasi / Purnima / Amavasya (2027, New Delhi)

Computed via JPL DE421 + Skyfield (`Panchanga.tithi_at`, New Delhi `28.6139°N, 77.2090°E`, `Asia/Kolkata`):

| Type | Event | Tithi | Exact IST Span | Duration | New Delhi Sunrises | Classification |
|---|---|---:|---|---:|---|---|
| **Purnima** | Magha Purnima | `15` | `2027-02-20 08:00:22 Sat` → `2027-02-21 04:53:39 Sun` | `20.89 h` | `Feb 20 06:55:31`, `Feb 21 06:54:36` | **Kshaya** *(0 sunrises)* — overlaps pre-dawn penumbral lunar eclipse |
| **Ekadashi** | Vijaya Ekadashi | `26` | `2027-03-03 04:44:49 Wed` → `2027-03-04 07:24:42 Thu` | `26.66 h` | `Mar 3 06:44:41`, `Mar 4 06:43:37` | **Vriddhi** *(2 sunrises)* — Smarta (`Mar 3`) vs Vaishnava (`Mar 4`) split |
| **Purnima** | Jyeshtha / Vat Purnima | `15` | `2027-06-18 04:35:14 Fri` → `2027-06-19 06:14:22 Sat` | `25.65 h` | `Jun 18 05:23:18`, `Jun 19 05:23:28` | **Vriddhi** *(2 sunrises)* — check city-specific sunrise/aparahna rules |
| **Ekadashi** | Kamika Ekadashi | `26` | `2027-07-29 07:34:37 Thu` → `2027-07-30 05:13:30 Fri` | `21.65 h` | `Jul 29 05:40:40`, `Jul 30 05:41:14` | **Kshaya** *(0 sunrises)* — midday falls on `Thu 2027-07-29` |
| **Amavasya** | All 13 Amavasyas | `30` | — | — | 1 sunrise each | **Regular** *(0 kshaya, 0 vriddhi)* |

*(All other Ekadasis and Purnimas in 2027 touch exactly one New Delhi sunrise. Note: cities east/west of Delhi with earlier/later sunrise can shift borderline tithis near dawn — re-run per reference city during flavour generation.)*

Raw JSON dump: `scratch/research/jpl_de421_2027_backbone.json`.
