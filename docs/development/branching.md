# Branches and releases

One shared application and one `main` branch. Every app is a flavour; its differences are data and
resources, never a forked code base. A change to the shared code reaches all 32 apps at once.

| Branch | Purpose |
|---|---|
| `main` | all code, all 32 editions, data and documentation |
| `app/malayalam`, `app/gujarati` | release branches: `main` plus `.release/app.env` and `release/README.md` |
| `feature/*`, `design/*`, `chore/*` | short-lived work, merged into `main` |

The other 30 apps are released from `main`. Give an app its own `app/<name>` branch only if it
needs its own release history.

## Why not one branch per language
Every fix would have to be repeated on 32 branches, most of them would be forgotten, and the
differences would not show up in review.

## Cutting a release

```powershell
git switch app/malayalam
git merge main
.\tools\gradle.ps1 :app:bundleMalayalamRelease
git tag malayalam-vX.Y.Z
git push origin app/malayalam malayalam-vX.Y.Z
```

Signing and Play Console steps are in [publishing](../release/publishing.md). APKs and bundles are
never committed. The workflow templates are in [`ci/`](../../ci/README.md).
