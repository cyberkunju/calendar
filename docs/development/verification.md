# Verification

## Run it

```powershell
$env:PYTHONPATH = "$PWD\.pylibs;$PWD\calendar-pipeline"
python -m pytest tests/pipeline -q
python tools\validate_seed.py --full content\datasets\malayalam\calendar-2027.json content\datasets\gujarati\calendar-2027.json
.\tools\gradle.ps1 :app:testMalayalamDebugUnitTest :app:testGujaratiDebugUnitTest :app:lintMalayalamDebug :app:lintGujaratiDebug
```

The [CI workflow](../../.github/workflows/ci.yml) runs the same checks on every push to `main`
and `development`.

## Latest record (2026-12-30)

| Check | Result |
|---|---|
| Pipeline tests | 178 passed |
| Android unit and screenshot tests (Malayalam, Gujarati) | 102 passed |
| Lint (Malayalam, Gujarati, Hindi, Urdu) | no errors |
| Release APK and bundle for all 32 apps | built; APKs about 2 MB |
| Notification admin page | 32 security and behaviour checks passed against a local PHP server |
| Notifications on the emulator (Tamil) | arrive with the app open and closed; taps open the day or page |
| Emulator, all apps | see [device testing](device-testing.md) |

Not verified: native-speaker review of the translations, a physical phone, the admin page on the
real website, and dates of the 30 generated editions beyond the spot check in
[data](../data/README.md).

Older records: [history](../history/verification-v2.md).
