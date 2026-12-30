# Publishing the 32 apps

## Build

    python tools/make_editions.py
    $env:PYTHONPATH=".pylibs;calendar-pipeline"; python -m calendar_pipeline.editions
    python tools/make_store_listings.py
    powershell -ExecutionPolicy Bypass -File tools\gradle.ps1 :app:bundleRelease

Bundles are written to `android/app/build/outputs/bundle/<app>Release/`.

## Sign with your upload key (once)

Create the key and keep it somewhere safe, outside the repository as a second copy:

    .toolchain\jdk-21\bin\keytool -genkeypair -v -keystore upload.jks -alias upload -keyalg RSA -keysize 4096 -validity 10000

Then create `keystore.properties` in the repository root (both files are ignored by git):

    storeFile=upload.jks
    storePassword=...
    keyAlias=upload
    keyPassword=...

Run `bundleRelease` again. The bundles are now signed. Turn on **Play App Signing** in the
console, so a lost upload key can be reset.

## Test builds on GitHub

The [releases page](https://github.com/cyberkunju/calendar/releases) holds all 32 APKs in one
release, for installing and testing. See [branches and releases](../development/branching.md).
They are signed with a test key: a phone that has one must uninstall it before installing the
Play version.

## Per app in Play Console

| Item | Where |
|---|---|
| Name, descriptions | `store/<app>/en-IN/` |
| Icon 512x512 | `store/<app>/icon-512.png` |
| Feature graphic 1024x500 | `store/<app>/feature-graphic-1024x500.png` |
| Phone screenshots | `store/<app>/screenshots/` |
| Privacy policy | host [the privacy policy](privacy-policy.md) on a public web page and add its link |
| Data safety | no data collected, no data shared (announcements are downloads that send nothing about the user) |
| Ads | none |
| Exact alarm declaration | calendar app with user-set event reminders (`USE_EXACT_ALARM`) |
| Target audience, content rating | general audience; answer the questionnaire |

## Before you press publish

- **Upload the admin page** ([server guide](../../server/README.md)) and send a test.
- **Announcements are for app news and calendar matters.** Play does not allow advertising or
  promotion through notifications unless the user has chosen to receive it.
- **Language review.** The text for the new languages was written by AI. Have a native reader
  open each app, above all Maithili, Sindhi, Konkani, Kashmiri, Manipuri, Santali and the
  Northeast apps.
- **Repetitive content.** Google Play can reject many near-identical apps from one account. Release
  a few strong ones first and see how review goes, with
  [Play's spam and minimum functionality policy](https://support.google.com/googleplay/android-developer/answer/9899034) in hand.
- **Testing requirement.** A new personal developer account must run a closed test before its
  first production release. Check what your account type requires.
- **Supplied artwork.** The logo concepts contain lettering in each script; check it is spelled
  correctly before it ships.
