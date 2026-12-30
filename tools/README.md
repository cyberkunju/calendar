# Tools

Run from the repository root.

| Script | What it does |
|---|---|
| `gradle.ps1 <tasks>` | Gradle with the local JDK, Android SDK and temp folders |
| `make_editions.py` | Android folders for the 30 generated editions, from `content/editions/` |
| `make_store_listings.py` | Play Store text and graphics for all 32 apps, into `store/` |
| `make_push_panel.py` | Writes the list of apps into `server/appadmin/apppush.php` |
| `make_release.py <version>` | Signs the built APKs and collects all 32 into `releases/<version>/` |
| `validate_seed.py` | Checks dataset files against the data contract |
| `validate_reference.py` | Checks the Malayalam and Gujarati reference tables |

The two `make_` scripts need `python -m pip install -r tools/requirements.txt`. The first run
downloads fonts into `.toolchain/fonts`, and drawn icons need Microsoft Edge on Windows. Fonts and
icons are only created when missing: delete a file to redraw it.
