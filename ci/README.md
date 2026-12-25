# CI workflow templates

GitHub blocks OAuth-app pushes that create or modify `.github/workflows/*` unless the
token has the `workflow` scope. The token available in this session has `repo`,
`gist` and `read:org` only, so the working workflows are kept as templates here
instead of being inactive or missing.

## Activate

Choose one route:

1. **Give the CLI the scope** (recommended):

   ```powershell
   gh auth refresh -h github.com -s workflow
   git mv ci/github-actions/ci.yml .github/workflows/ci.yml
   git commit -m "ci: activate workflows"
   git push
   ```

   For an app branch, also copy `ci/github-actions/app-release.yml` to
   `.github/workflows/app-release.yml`.

2. **Paste through GitHub web UI**: create the same path via *Add file → Create new
   file* in the repository. Web sessions are not subject to the OAuth-app scope
   restriction.

## What runs where

| Template | Where | Trigger | What it verifies |
|---|---|---|---|
| `ci.yml` | `main` | push / PR | pipeline rebuild, 158 pytest checks, seed validator, Android lint/tests, debug + minified release builds |
| `app-release.yml` | each `app/<region>` branch | `*-v*` tag or manual | builds only that flavour and uploads an unsigned APK artifact |

Production APKs are signed locally with the release key and attached to GitHub
Releases; the workflow intentionally does not pretend to sign without the key.

