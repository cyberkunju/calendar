# Demo APKs

Signed APKs are not committed. The last published demo builds are Malayalam and Gujarati v2.1.2,
attached to GitHub Releases:

- [Malayalam Calendar 2027 v2.1.2](https://github.com/cyberkunju/calendar/releases/tag/malayalam-v2.1.2)
- [Gujarati Calendar 2027 v2.1.2](https://github.com/cyberkunju/calendar/releases/tag/gujarati-v2.1.2)

They are older than the current code. Check a download against [SHA256SUMS.txt](SHA256SUMS.txt):

```powershell
Get-FileHash .\MalayalamCalendar-2027-v2.1.2-release.apk -Algorithm SHA256
```

Demo builds are signed with a local demo key. A Play release needs your own upload key
([publishing](publishing.md)).
