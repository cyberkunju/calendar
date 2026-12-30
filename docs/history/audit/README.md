# Deep audit — v1.1.3 → v1.2.0

Five independent read-only audits plus a lead-run emulator matrix were carried out on
25 December 2026 against v1.1.3. This folder holds the full reports; this page is the
index and the disposition of every finding.

| Report | Scope | Findings |
|---|---|---:|
| [data-correctness.md](data-correctness.md) | Pipeline, calendar rules, datasets, Room/DataStore, seeding | 11 (2 Critical, 1 High, 4 Medium, 4 Low) |
| [ui-ux.md](ui-ux.md) | Screens, typography, layout, copy, interaction affordances | 32 (1 Critical, 10 High, 15 Medium, 6 Low) |
| [accessibility-i18n.md](accessibility-i18n.md) | Screen-reader semantics, touch targets, contrast, font scaling, i18n | 33 (2 Critical, 6 High, 12 Medium, 13 Low) |
| [state-robustness.md](state-robustness.md) | ViewModel state machine, errors, boundaries, process death, persistence | 15 (1 Critical, 3 High, 7 Medium, 4 Low) |
| [performance-build.md](performance-build.md) | APK composition, startup, R8, lint, CI, release provenance | 29 (2 Critical, 9 High, 9 Medium, 9 Low) |

**Total: 120 findings.** The lead also ran a 36-month UI-dump sweep, a 200 % system
font-scale run, a 2029-01-01 clock run, a process-death restore and a fresh-install
matrix on the Android 16 emulator (see [../device-testing.md](../../development/device-testing.md)).

## Fixed in v1.2.0

### Data (pipeline + dataset `.3`)

| ID | Fix |
|---|---|
| DATA-01 | Gujarati Diwali now uses **Kartika Amavasya at pradosh** (was "day before Kartak 1"): 2026-11-08 (was 11-09), 2028-10-17 (was 10-18). Vagh Baras / Dhanteras / Kali Chaudas now use the pradosh tithi, giving 2026-11-05/06/07 and 2028-10-15/15/16. |
| DATA-02 | Gujarati amanta months begin on the day Shukla Pratipada starts when it is *kshaya*: 7 starts fixed (2026-03-19, 2026-06-15, 2027-07-04, 2027-09-30, 2028-07-22, 2028-10-18, 2028-12-16). Aso 1 2027-09-30, Kartak 1 / VS 2085 / Bestu Varas 2028-10-18, Bhai Beej 2028-10-19. |
| DATA-03 | 2026/2028 rule-generated festivals are `calculated` again (14 rules downgraded); no out-of-window `reference-verified` claims. |
| DATA-04 | `dataStatus` is the weakest component: 2027-08-15 is `calculated` (Milad-un-Nabi is calculated), not `verified`. |
| DATA-05 | Primary festival ordering: regional major (100) > national day (60) > other (50). Onam 2026 and Vishu 2026/2028 are the grid label again; Independence Day still leads 2027-08-15. |
| DATA-06 | `priority`, `ruleId` and `notes` now reach Room; review-needed rows show the conflict note quoting both candidate dates. |
| DATA-11 | Seeder validates contiguity, uniqueness, date↔epoch, festival counts and source references; an unhealthy DB is re-seeded from assets; SQLite corruption triggers close → delete → rebuild. |

### State & robustness

| ID | Fix |
|---|---|
| STATE-01 | Errors are caught inside each `flatMapLatest`; `MonthUiState.error`, `TodayUiState.error`, `FestivalsUiState.error`, `datasetInfoError` are reachable; `retry()` restarts the flows. |
| STATE-02 | Coverage constants clamp navigation; on 2029-01-01 the app opens December 2028 and Today shows an explicit out-of-range card; "Go to today" no longer loops. |
| STATE-03 | Payloads carry their request key; the header uses `monthState.month`, so new month + old data can never be shown together. |
| STATE-04 | Integrity check + corruption recovery (see DATA-11). |
| STATE-05 | `previousMonth`/`nextMonth`/`showMonth` clamp in the ViewModel. |
| STATE-06 | `SavedStateHandle` restores month, festival query/filter and open day after process death. |
| STATE-07 | Midnight ticker + `ACTION_DATE_CHANGED` / `TIME_CHANGED` / `TIMEZONE_CHANGED` receiver refresh "today" in the foreground. |
| STATE-08 | `followingToday` flag: resume only advances the month when the user was following today; no first-of-month hijack. |
| STATE-09 | `openDay` rejects out-of-coverage dates; missing rows are repaired by the integrity check. |
| STATE-10 | "Cultural" filters `category == "cultural"` (Onam, Vishu, Chingam 1, Uttarayan, Holi, Bestu Varas …). |
| STATE-11 | DataStore `ReplaceFileCorruptionHandler`; writes return `Result` and surface a non-fatal banner instead of crashing. |
| STATE-13 | Search normalisation: NFC, ZWNJ/ZWJ-insensitive, whitespace-collapsed, case-folded. |
| STATE-14 | Gujarati Settings "Contents" uses regional copy (no hardcoded Malayalam). |
| STATE-15 | Settings back arrow pops Settings idempotently. |

### UI / accessibility

| ID | Fix |
|---|---|
| UI-01 / A11Y-02 | Extra-large text keeps festival days visible with a red dot marker (legend explains it); key-date strip unchanged. |
| UI-02 | Day-page dialog window sets its own status-bar appearance (white icons on vermilion) and navigation-bar appearance. |
| UI-03 | Day-page scroll viewport is inset above the navigation bar. |
| UI-05 | At larger text sizes a single long word is no longer split mid-word; it ellipsizes on one line. |
| UI-06 | "At sunrise" is now a caption: "Tithi, paksha and nakshatra at sunrise". |
| UI-07 | Singular/plural counts in English and both native languages ("1 holiday", "1 അവധി", "1 રજા"). |
| UI-08 | English "Key dates" uses English festival names; English grid uses English nakshatra names. |
| UI-09 | Gujarati Settings contents fixed (STATE-14). |
| UI-10 / A11Y-04 | Festival filter tabs are 48 dp tall, `selectable` with `selectableGroup` and selected semantics. |
| A11Y-05 | Search field has an accessible name and an IME Search action. |
| A11Y-06 | Gujarati contents fixed. |
| A11Y-08 | Top-bar eyebrow hidden at ≥1.5× font scale and when it would duplicate the title; English month eyebrow hidden in English mode. |
| — | Day-cell description no longer repeats the weekday. |
| — | Review-needed festivals show their conflict note. |

### Performance / build

| ID | Fix |
|---|---|
| PERF-01 | v1.2.0 is built from a clean tree at the tagged commit; the embedded VCS revision is checked against `HEAD`. |
| PERF-05 | One `TextMeasurer` per month grid instead of one per cell. |
| PERF-07 | Month switch no longer composes the grid twice with stale data. |
| PERF-08 | Launcher artwork and About logo are WebP q88: ~435–446 KB smaller per APK (~20 %). |
| PERF-14 | Screenshot tests assert colour diversity, masthead colour and bottom-bar presence, not just file size. |
| PERF-19 | Lint is blocking (`abortOnError`, `checkReleaseBuilds`); code/resource warnings reduced from 9 to 5 per flavour. |
| PERF-02 | CI templates now trigger on `app/**` and `*-v*` tags; they still need a token with `workflow` scope to activate. |
| PERF-18 | `.release/app.env`, `release.json` tag names and docs corrected. |

## Deferred (documented, not fixed in v1.2.0)

- **DATA-08** — Festivals destination lists the curated 2027 edition only (labelled "2027"); 2026/2028 observances appear in month pages and day details.
- **DATA-09** — day-segment boundaries are truncated to whole seconds (≤0.875 s from exact eighths).
- **DATA-10** — latent rule/doc drift (Janmashtami/Holi timing criteria, Adhika-Kartak edge, spelling variants).
- **STATE-12** — saved theme/language flashes defaults for a frame on cold start (DataStore not gated).
- **A11Y-01** — at 200 % system font scale the grid numerals were measured to fit on 411 dp; the top bar was fixed, but very narrow devices (320 dp) and 200 % remain untested.
- **A11Y-07** — bilingual mode is still partial (native primary everywhere; English secondary only in some components).
- **A11Y-08** — 200 % font scale still truncates some long labels (bottom-nav labels, section bands).
- **UI-04** — on a 411×914 dp phone only four of five/six grid rows are visible without scrolling; the page is scrollable and the key-date strip is above the fold.
- **UI-11** — public-holiday state is a 1.11:1 wash plus red text; no left rule.
- **PERF-03** — no app baseline/startup profile (library-only profile ships).
- **PERF-04** — first-launch import is unmeasured on low-end hardware (debug cold start after data clear ≈1.7 s on the emulator).
- **PERF-06** — state flows are still collected at the app root.
- **PERF-09** — grid rows still use `IntrinsicSize.Min`.
- **PERF-10** — both flavours are signed with the same local demo key.
- **PERF-12/13/16/17** — R8 keep rules, Gradle config cache, icon dependency, 46 MB branding sources in git.
- **PERF-02** — workflows remain templates until the GitHub token has `workflow` scope.

## How to read a finding

Each report uses IDs (`DATA-01`, `UI-01`, `A11Y-01`, `STATE-01`, `PERF-01`), a severity,
`file:line`, evidence and a suggested fix. Reports are the audit snapshot of v1.1.3;
line numbers refer to that revision.
