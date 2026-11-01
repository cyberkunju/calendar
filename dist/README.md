# Release artifacts

The signed APKs are **not committed** here. They are published as GitHub Release
assets so the repository stays source-only and every download has a checksum.

- [Download latest Malayalam Calendar 2027](https://github.com/cyberkunju/calendar/releases/latest)
- [Download latest Gujarati Calendar 2027](https://github.com/cyberkunju/calendar/releases)

Verify a downloaded APK:

```powershell
Get-FileHash .\MalayalamCalendar-2027-release.apk -Algorithm SHA256
```

The current checksums are in [`SHA256SUMS.txt`](SHA256SUMS.txt). APKs are signed
with a local **demo** key for installability; a Play Store release must be signed
with the team's production key.
