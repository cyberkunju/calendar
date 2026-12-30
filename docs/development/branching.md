# Branches and releases

Two branches. One shared application builds all 32 apps, so no app needs a branch of its own.

| Branch | Purpose |
|---|---|
| `main` | what is released. Only takes merges from `development`. |
| `development` | daily work. |

```powershell
git switch development
# work, commit, push
git switch main
git merge --ff-only development
git push origin main development
git switch development
```

## Releasing

One release holds all 32 apps. Set `versionName` and `versionCode` in
`android/app/build.gradle.kts`, merge to `main`, then from a clean `main`:

```powershell
git tag v3.0.0
.\tools\gradle.ps1 :app:assembleRelease :app:bundleRelease
python tools\make_release.py 3.0.0 --keystore <your.jks> --alias <name>
git push origin v3.0.0
$apks = (Get-ChildItem releases\3.0.0\apk\*.apk).FullName
gh release create v3.0.0 $apks releases\3.0.0\SHA256SUMS.txt --title "India Calendar 2027 v3.0.0"
```

`make_release.py` reads the keystore password from the `KS_PASS` environment variable. Signing and
Play Console steps are in [publishing](../release/publishing.md). APKs and bundles are never
committed.

Releases before the 32-app one were per app (`malayalam-v*`, `gujarati-v*` tags).
