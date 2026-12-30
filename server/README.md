# Server

`appadmin/apppush.php` is the admin page for sending notifications to the apps. It is one file
with no database, no Firebase and no cron. It needs PHP 7.4 or newer and HTTPS.

## Put it online

1. Upload `appadmin/apppush.php` to the website, so it opens at
   `https://thekextimes.com/appadmin/apppush.php`.
2. Open that address once. It creates two folders beside itself: `apppush-data/` (private) and
   `apppush-feed/` (the messages the apps read). PHP must be able to write there.
3. In the hosting file manager, open `apppush-data/setup-code.php` and copy the setup code.
4. Enter the code on the page and choose a password of at least 10 characters.

Forgot the password? Delete `apppush-data/config.php` and repeat steps 2 to 4.

## Check it works

Install a debug build of any app on a phone (a "test phone"), open it, then use
**Send to test phones only**. It should arrive within 30 seconds. Release builds ignore test sends.

## How it reaches the phones

The page writes `apppush-feed/<app>.json`. Each app reads its own file:

| When | How soon |
|---|---|
| The app is open | within 30 seconds |
| The app is closed | about every 15 minutes, often later when the phone saves battery |
| Rarely used app | may wait until the phone is charging or the app is opened |

This is not instant push. Android only allows that through Google's Firebase service, which this
setup does not use.

- A new install does not show older messages, and one check raises at most three.
- **Remove** stops phones that have not fetched a message from getting it.
- The feed files are public. Do not put anything private in a message.
- If phones get nothing, make sure the host or Cloudflare does not challenge or cache requests
  to `apppush-feed/`.

The apps read `https://thekextimes.com/appadmin/apppush-feed`. To move it, build with
`-PnewsUrl=https://...` or change the default in `android/app/build.gradle.kts`.

The list of apps inside the page is written by `python tools/make_push_panel.py`. Run it after
adding or renaming an app, then upload the page again.
