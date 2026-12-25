# Release artifacts

The signed APKs are **not committed** here. They are published as GitHub Release
assets so the repository stays source-only and every download has a checksum.

- [Download Malayalam Calendar 2027 v1.2.0](https://github.com/cyberkunju/calendar/releases/tag/malayalam-v1.2.0)
- [Download Gujarati Calendar 2027 v1.2.0](https://github.com/cyberkunju/calendar/releases/tag/gujarati-v1.2.0)
- [All releases](https://github.com/cyberkunju/calendar/releases)

Verify a downloaded APK:

```powershell
Get-FileHash .\MalayalamCalendar-2027-v1.2.0-release.apk -Algorithm SHA256
```

The current checksums are in [`SHA256SUMS.txt`](SHA256SUMS.txt). APKs are signed
with a local **demo** key for installability; a Play Store release must be signed
with the team's production key.



