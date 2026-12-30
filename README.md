# India Calendar 2027

Offline Android calendar apps for the year 2027: **32 apps**, one per language or community, built
from one Kotlin and Jetpack Compose code base.

<p>
  <img src="docs/screenshots/malayalam-calendar-light.png" width="260" alt="Malayalam month page">
  <img src="docs/screenshots/gujarati-calendar-light.png" width="260" alt="Gujarati month page">
  <img src="docs/screenshots/malayalam-calendar-dark.png" width="260" alt="Malayalam month page, dark">
</p>

**[Download the APKs](https://github.com/cyberkunju/calendar/releases/latest)**: all 32 apps are
in one release. They are test builds, signed with a test key.

## What the apps do

- A month page that shows the date, the traditional date, the star where the calendar uses it, and
  festivals in each day box. Tapping a day opens the rest.
- Festivals and public holidays with search.
- Sunrise, sunset, tithi, nakshatra and Rahu Kalam for one reference city per app (not in the
  community, civil and Hijri editions).
- Your own events and reminders, birthdays by star or tithi, and Today and Month widgets.
- Native language, English or both; large text; light and dark.
- Announcements you send from an [admin page](server/README.md) on your own website, to any or
  all apps.
- No account, no ads, no location permission. The calendar works offline; the internet is used
  for announcements, and for the Horoscope tab in Malayalam and Gujarati.

Each release APK is about 2 MB.

## The apps

| App | Application id | Interface | Reference city | Entries in 2027 |
|---|---|---|---|---:|
| Assamese | `com.bharatcalendar.assamese` | Assamese | Guwahati | 49 |
| Bengali | `com.bharatcalendar.bengali` | Bengali | Kolkata | 54 |
| Bodo | `com.bharatcalendar.bodo` | English | Kokrajhar | 35 |
| Garo | `com.bharatcalendar.garo` | English | Tura | 34 |
| Gaudiya | `com.bharatcalendar.gaudiya` | Bengali | Mayapur | 104 |
| Gujarati | `com.bharatcalendar.gujarati` | Gujarati | Ahmedabad | 31 |
| Hindi | `com.bharatcalendar.hindi` | Hindi | New Delhi | 114 |
| Jain | `com.bharatcalendar.jain` | Hindi | New Delhi | 55 |
| Jaintia | `com.bharatcalendar.jaintia` | English | Jowai | 37 |
| Kannada | `com.bharatcalendar.kannada` | Kannada | Bengaluru | 77 |
| Kashmiri | `com.bharatcalendar.kashmiri` | Hindi | Srinagar | 93 |
| Khasi | `com.bharatcalendar.khasi` | English | Shillong | 34 |
| Kodava | `com.bharatcalendar.kodava` | Kannada | Madikeri | 32 |
| Konkani | `com.bharatcalendar.konkani` | Konkani | Panaji | 74 |
| Kutchi | `com.bharatcalendar.kutchi` | Gujarati | Bhuj | 78 |
| Lepcha | `com.bharatcalendar.lepcha` | English | Gangtok | 37 |
| Maithili | `com.bharatcalendar.maithili` | Maithili | Darbhanga | 110 |
| Malayalam | `com.bharatcalendar.malayalam` | Malayalam | Thiruvananthapuram | 26 |
| Manipuri | `com.bharatcalendar.manipuri` | English | Imphal | 32 |
| Marathi | `com.bharatcalendar.marathi` | Marathi | Mumbai | 106 |
| Nepali | `com.bharatcalendar.nepali` | Nepali | Gangtok | 55 |
| Odia | `com.bharatcalendar.odia` | Odia | Bhubaneswar | 62 |
| Parsi | `com.bharatcalendar.parsi` | Gujarati | Mumbai | 70 |
| Punjabi | `com.bharatcalendar.punjabi` | Punjabi | Amritsar | 49 |
| Santali | `com.bharatcalendar.santali` | English | Dumka | 23 |
| Sindhi | `com.bharatcalendar.sindhi` | Sindhi | Ulhasnagar | 91 |
| Tamil | `com.bharatcalendar.tamil` | Tamil | Chennai | 140 |
| Telugu | `com.bharatcalendar.telugu` | Telugu | Hyderabad | 87 |
| Tibetan | `com.bharatcalendar.tibetan` | English | Leh | 33 |
| Tripuri | `com.bharatcalendar.tripuri` | English | Agartala | 28 |
| Tulu | `com.bharatcalendar.tulu` | Kannada | Mangaluru | 64 |
| Urdu | `com.bharatcalendar.urdu` | Urdu | Delhi | 38 |

Editions whose language has no interface translation use English or a related language.

## Repository layout

```
android/app/        the one Android app; each edition is a product flavour
  editions.json       generated list of the 30 generated flavours
  src/main/           shared code and resources
  src/<app>/          per-app strings, fonts and icons
content/
  editions/<app>/     hand-edited source of 30 editions
  reference/          Malayalam and Gujarati reference tables
  datasets/<app>/     generated data each app bundles
calendar-pipeline/  Python and Skyfield data builder
tools/              build, generator and validation scripts
server/             notification admin page to upload to the website
tests/pipeline/     data tests
store/<app>/        Play Store text and graphics
branding/           logo artwork
docs/               documentation (start at docs/README.md)
.github/workflows/  checks run on every push
```

## Build

Needs JDK 21, Android SDK 36 and Python 3.12. `tools\gradle.ps1` uses the local toolchain in the
repository folder.

```powershell
# Data (only after changing content/ or the pipeline)
$env:PYTHONPATH = "$PWD\.pylibs;$PWD\calendar-pipeline"
python -m calendar_pipeline build --all        # Malayalam and Gujarati
python -m calendar_pipeline.editions           # the other 30

# Android folders and store listings (only after changing content/editions/)
Remove-Item Env:PYTHONPATH
python -m pip install -r tools\requirements.txt
python tools\make_editions.py
python tools\make_store_listings.py

# Apps
.\tools\gradle.ps1 :app:assembleHindiDebug     # one app
.\tools\gradle.ps1 :app:bundleRelease          # Play bundles for all 32
```

## Test

```powershell
$env:PYTHONPATH = "$PWD\.pylibs;$PWD\calendar-pipeline"
python -m pytest tests/pipeline -q
.\tools\gradle.ps1 :app:testMalayalamDebugUnitTest :app:testGujaratiDebugUnitTest
```

## Publish

Follow [docs/release/publishing.md](docs/release/publishing.md). Release bundles are unsigned until
you add your own upload key.

## How far to trust the data

- **Malayalam and Gujarati** dates were checked against reference tables and state holiday lists.
  See [docs/data/](docs/data/README.md).
- **The other 30** take month starts and festival dates from the
  [2027 research pack](docs/research-2027/README.md) as it is. It has been spot-checked only.
- Sunrise, sunset, tithi and nakshatra are calculated for the reference city. They differ elsewhere.
- No translation has been reviewed by a native speaker. The text of the 30 newer editions was
  written by AI.

Check important dates locally. These apps are not government publications.

## More

[Documentation](docs/README.md) · [Contributing](CONTRIBUTING.md)
