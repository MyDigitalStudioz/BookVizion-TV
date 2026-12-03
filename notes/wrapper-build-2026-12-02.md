# BookVizion Full channel and TV wrapper

2026-12-02. The first attempt stopped before publishing, because `MyDigitalStudioz/BookVizion` is the live landing page. Jon then locked the Full channel to a new repo, `MyDigitalStudioz/BookVizion-Library`. The continuation below is what shipped. The stop record is kept so the landing-page fence stays visible.

## Engine (pushed)

Repo `3D-Flip-BookVizon`, branch `bookvizion-app-v1`, commit `580401bf9eec8fb7ef1937d22929bd4e112808f0`.

`index.html` only. The branch `catalog.json` (8 published books) was not changed. `origin/main` is still `87d9d9ca22919f89b85996dceffe478395939e0e`. Pages settings on that repo were not touched.

- `channel.json` at the site root. Absent, or `{"channel":"stable"}`, shows `status: "published"` only. `{"channel":"full"}` also shows `status: "in-progress"`.
- `info.status` and `bookStatus()` are unchanged. Catalog `status` is the library flag.
- A catalog row with `url` is a shelf tile (its own cover and title). Choosing it opens that URL in the same view. No book files are copied.

## Local proof (not the live Full URL)

Four-book catalog used only by the local probe, then published byte-for-byte to the library repo:

| Order | Title | Status | Home |
|---|---|---|---|
| 1 | Harlow's Helping Paws | in-progress | Helping Paws flipbook `#book=helping-paws-our-spreads` |
| 2 | Marmalade — The Hero | in-progress | Marmalade flipbook `#book=cleanbook` |
| 3 | Harlow's Accidental Journey | published | Helping Paws flipbook `#book=harlows-accidental-journey` |
| 4 | The Night I Met Santa | published | 3D-Flip-BookVizon `#book=the-night-i-met-santa` |

Covers are the current front art on those sites (`book2-spreads/00-cover.jpg`, `clean-images/01-front-storm.jpg`, `shelf/book1/01-front.jpg`, `shelf/santa/01.jpg`).

- Branch catalog, no `channel.json`: 8 books, same order as Stable, 8/8 covers loaded. Pippa still opens and turns (Page 1 → Page 2–3). The missing `channel.json` logs one network 404; the shelf still paints.
- Same four-book catalog, channel `full`: exactly those 4 titles, in that order, 4/4 covers loaded. Each opens its own site and turns one page: Marmalade Page 1 of 36 → 2–3; Helping Paws Page 1 of 36 → 2–3; Santa Page 1 of 36 → 2–3; Accidental Journey Page 1 of 60 → 2–3.
- Same four-book catalog, channel `stable`: 2 books, Accidental Journey then Santa. Console errors on that shelf: 0.
- Live Stable https://mydigitalstudioz.github.io/3D-Flip-BookVizon/ : still 8 books, same order, covers loaded, stamp `v13.65 · Build 2026-11-12 13:55`.

The destination readers already request `images/pages-data.js` and that file 404s on Helping Paws and Marmalade. Santa's `shelf/santa/00.jpg` 404s on the Stable site. Those requests are on the book sites. Page turns still completed.

## Stop (landing page left alone)

`gh repo create MyDigitalStudioz/BookVizion` was not run. The repo already exists and Pages already serves `main`: https://mydigitalstudioz.github.io/BookVizion/ — title "BookVizion — Custom illustrated books". Nothing was pushed there, and its Pages settings were not changed. `Harlows-Helping-Paws` and `Marmalade-The-Hero` were not modified.

## Continuation — Full shelf published

Repo created: https://github.com/MyDigitalStudioz/BookVizion-Library (public). Description: "BookVizion Library — Jon's family bookshelf (published + in-progress)".

`main` commit `c019d71393780db4f9ec0a67aeae07d4fbb626ae` — "Publish the Full channel shelf for the four family books." Tree is `bookvizion-app-v1` at `580401bf` plus `channel.json` `{"channel":"full"}` plus the four-book catalog above, plus an empty `.nojekyll`.

Pages: legacy build, source branch `main`, path `/`, status built. Live URL https://mydigitalstudioz.github.io/BookVizion-Library/

Live probe of that URL: footer "4 books", titles in the order above, 4/4 covers loaded, each book opened its own site and a page turn completed, 0 console errors on the library shelf.

Stable probed again after publish: https://mydigitalstudioz.github.io/3D-Flip-BookVizon/ still 8 books, stamp `v13.65 · Build 2026-11-12 13:55`. `origin/main` still `87d9d9ca22919f89b85996dceffe478395939e0e`.

## Continuation — wrapper APK 1.0.0

Repo `MyDigitalStudioz/BookVizion-TV`, commit `a84e6777501a61b2e115413303f6627d0426f1d3` — "Add the BookVizion TV shell for the Stable and Full shelves." Graphics masters are in `assets/graphics/`.

- Package `com.digitalstudioz.bookvizion`, versionName `1.0.0`, versionCode `1`, minSdk 28, targetSdk 35, compileSdk 35.
- Java WebView shell. JavaScript and DOM storage on. Hardware acceleration on. Screen stays awake. External book links stay in the same WebView.
- Stable (fresh-install default) `https://mydigitalstudioz.github.io/3D-Flip-BookVizon/`
- Full `https://mydigitalstudioz.github.io/BookVizion-Library/`
- Channel choice is stored on the device. Refresh clears the WebView cache and reloads. Check for updates reads `version.json` on this repo. About shows BookVizion 1.0.0.
- Art shipped: launcher icon 432×432 from `bookvizion-icon-v1.png`; TV banner 320×180 from `bookvizion-banner-wide.png`; splash background `bookvizion-wallpaper-cozy-library.jpg`.
- Toolchain for the build process: JDK `D:\Hermes\sdks\jdk-21`, SDK `D:\Hermes\sdks\android-sdk`, Gradle 8.13. BUILD SUCCESSFUL.
- Signed in place with the lab keystore. Signer CN=JBeatz Lab, O=JonBeatz, C=US. The keystore was not copied and is not in the repo.
- APK (gitignored, attached to the release): `dist/BookVizion-TV-1.0.0.apk`, 647946 bytes, SHA-256 `1DA30A92F83C03F7A95A8CD294851210994596910516DB8243A7C1CD41EAD6C2`.
- `version.json` on `main`: `latestVersionCode` 1, apkUrl `https://github.com/MyDigitalStudioz/BookVizion-TV/releases/download/v1.0.0/BookVizion-TV-1.0.0.apk`.

## Continuation — closet stick

Only `192.168.0.222:5555` (AFTSSS / sheldonp). `adb install -r` of that APK succeeded. Navigation was key events.

- Fresh path opened Stable. Shelf showed the 8 published books and their covers. Stamp v13.65.
- Settings, Channel Full: the shelf showed exactly the four family books, in order, with covers. Footer "4 books".
- Marmalade opened inside the WebView. Log: `hardcover|Hardcover|sheets=18|perspective=1600px`. That is the CSS 3D hardcover sheet engine, not the simple fallback. Two Right presses moved Page 1 of 36 to Page 4–5 of 36.
- Back returned to the four-book shelf.
- Check for updates: "You're up to date." About: BookVizion 1.0.0.
- Channel set back to Stable: the 8-book shelf returned.

Launcher tile: Fire TV home → Your Apps & Channels, row 4 column 4, label BookVizion. The tile is focused in `notes/wrapper-caps-2026-12-02/21-bookvizion-tile.png`. This home grid draws the launcher icon for every app (Netflix, Prime Video, and YouTube are icons in the same grid). The 320×180 banner is on the package (`android:banner` on the application and the activity). This grid does not paint banners.

Screenshots (not committed):

- `21-bookvizion-tile.png` — launcher tile
- `04-full-shelf.png` — four-book shelf inside the app
- `05-marmalade-open.png` — book open
- `06-marmalade-turned.png` — page turned
- `08-updates.png` — settings, Full selected, "You're up to date."

The stick was left on the Fire TV home. The app was not uninstalled.
