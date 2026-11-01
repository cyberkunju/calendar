# Branch and release model

## Decision

One shared application, one shared data contract, one `main` branch. Regional
products are Gradle flavours plus separately verified datasets — **not** one
forked Android codebase per calendar.

```
main ─────────────●────────────●────────────●──────▶ shared platform + both refs
                   \            \            \
        app/malayalam╲────────────╲────────────╲──▶ release manifest + release workflow
        app/gujarati  ╲────────────╲────────────╲─▶ release manifest + release workflow
```

Each `app/<region>` branch contains the **same history and code** as `main` plus:

- `.release/app.env` — application ID, flavour, dataset ID and release asset name.
- `release/README.md` — the app's release checklist.
- The shared app-release workflow template in
  [`ci/github-actions/app-release.yml`](../ci/github-actions/app-release.yml) is
  activated on the release branch once the repository's CI token has the
  `workflow` scope (see [ci/README.md](../ci/README.md)).

Branch names are for release ownership, not for code isolation. This prevents the
classic 32-app failure mode where each app drifts, has its own bugs, and receives
shared fixes years late.

## Why not one source branch per calendar?

If each calendar lived only on its own branch:

- every accessibility fix, security patch and Compose migration would have to be
  replayed 32 times;
- 31 apps would be forgotten;
- branch-only differences would be invisible in review;
- the shared UI/date contract would immediately diverge.

The blueprint's own rule wins: **one exceptional shared foundation, 32
independently verified regional experiences**. A flavour is the implementation of
that rule; an app release branch is where the flavour is packaged and signed.

## Creating a new app release branch

```powershell
$region = "tamil"
git switch main
git pull --ff-only
git switch -c "app/$region"
New-Item -ItemType Directory -Force .release | Out-Null
Set-Content ".release/app.env" "FLAVOR=$region`nAPPLICATION_ID=com.bharatcalendar.$region"
git add .release/app.env
git commit -m "release: initialize $region app branch"
git push -u origin "app/$region"
```

Add the regional flavour to `android/app/build.gradle.kts` on `main` first. Keep the
branch's only unique files under `.release/`, `.github/workflows/` and `release/`.

## Cutting a release

```powershell
git switch "app/malayalam"
git merge main
.\scripts\gradle.ps1 :app:assembleMalayalamRelease
git tag "malayalam-v1.0.0"
git push origin "app/malayalam" "malayalam-v1.0.0"
gh release create "malayalam-v1.0.0" `
  "dist/MalayalamCalendar-2027-release.apk" `
  --title "Malayalam Calendar 2027 v1.0.0" `
  --notes-file release/README.md
```

The app-release workflow does the same build in CI when a matching tag is pushed.
APKs are never committed to a branch; they live in Releases.
