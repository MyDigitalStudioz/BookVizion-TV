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

## Continuation — 1.0.1 remote pass (2026-12-03)

Closet stick only: `192.168.0.222:5555` (AFTSSS / sheldonp). Every check was a key event. No coordinate taps.

### Shelf focus (engine + Full channel)

`3D-Flip-BookVizon` `bookvizion-app-v1` is `d843a99`. `origin/main` is still `87d9d9ca22919f89b85996dceffe478395939e0e`. Pages on that repo were not touched.

`BookVizion-Library` `main` is `17fa6d9`. Same `channel.json` and four-book catalog. Only `index.html` changed. Live https://mydigitalstudioz.github.io/BookVizion-Library/

Browser key probe of that URL: two rows (Helping Paws, Marmalade, Accidental Journey / Santa). Down moved the gold outline to The Night I Met Santa. Up returned it to Harlow's Helping Paws. Enter opened Helping Paws. Console errors on the library shelf: 0. After the book opened, Helping Paws logged one 404 for `images/pages-data.js` (that request is on the book site).

Stable probed again: https://mydigitalstudioz.github.io/3D-Flip-BookVizon/ still 8 books, same order, stamp `v13.65 · Build 2026-11-12 13:55`, no row-focus script, 0 console errors. The BookVizion landing-page repo was not touched.

### Wrapper 1.0.1

Repo `MyDigitalStudioz/BookVizion-TV`, commit `9433254`, tag `v1.0.1`. Package `com.digitalstudioz.bookvizion`, versionName `1.0.1`, versionCode `2`. Same JDK 21, SDK, Gradle 8.13, and in-place lab signer (CN=JBeatz Lab, O=JonBeatz, C=US). The keystore was not copied and is not in the repo.

- Menu (`KEYCODE_MENU`) opens the native settings panel.
- The gear is a focusable control. Up from the top shelf row lands on it (gold ring). Down returns to the shelf.
- In the panel, Up/Down move focus and Select activates. Focus landed on the channel radios, Refresh content, and Check for updates. Choosing Stable closed the panel and reloaded that shelf.
- While a channel reloads, the cozy-library wallpaper stays up. The shelf then replaces it. No blank beige screen in the captures.
- APK (gitignored, on the release): `dist/BookVizion-TV-1.0.1.apk`, 654230 bytes, SHA-256 `42BBEF42BA7230F18B4E243A6B72F59739B613E95ADFB49FE069B912BA8FBC0A`.
- `version.json` on `main`: `latestVersionCode` 2, apkUrl `https://github.com/MyDigitalStudioz/BookVizion-TV/releases/download/v1.0.1/BookVizion-TV-1.0.1.apk`.

### Update offer, then the stick

The stick was still on 1.0.0. Settings → Check for updates showed "Version 2 is available." and focused Download update. Select opened the system resolver "Open with Silk Browser". Just Once opened Silk to a blank github.com page. versionName stayed 1.0.0. The offer did not install the package.

Fallback: `adb install -r` of that APK. Success. versionName `1.0.1`, versionCode 2. That is the path that shipped it.

On 1.0.1, remote only:

- Menu opened settings. About read BookVizion 1.0.1. Check for updates: "You're up to date."
- Channel Stable: the 8-book shelf, stamp v13.65. Channel Full: the four family books, footer "4 books".
- From the Full shelf, Down moved the gold outline to The Night I Met Santa on the second row. Up returned it to Harlow's Helping Paws. Log: `key down move`.
- Right moved to Marmalade. Select opened it. Log: `key select open`, then `hardcover|Hardcover|sheets=18|perspective=1600px`.
- Two Right presses turned pages. The counter went from Page 8–9 of 36 (the book site's saved place) to Page 12–13 of 36. Log: `key right turn` twice.

The stick was left in the app on that Marmalade spread. The app was not uninstalled. Screenshots (not committed) are in `notes/wrapper-caps-2026-12-02/` from `22-offer-silk.png` through `36-marmalade-turned.png`.

## Continuation — 1.0.2 install hand-off (2026-12-03)

Delivery only. No shelf or engine change. `3D-Flip-BookVizon` main and BookVizion-Library were not touched.

Repo `MyDigitalStudioz/BookVizion-TV`, commit `169e436`, tag `v1.0.2`. versionName `1.0.2`, versionCode `3`. Same toolchain and in-place lab signer. The keystore is not in the repo.

- Download update no longer opens a browser. It downloads the APK into app storage and hands that file to the system package installer. `REQUEST_INSTALL_PACKAGES` is declared. If the unknown-apps grant is missing, the app opens the system screen for BookVizion and continues when the user comes back.
- The version check is unchanged: `version.json`, "You're up to date" when current, the offer when newer.
- APK on the release: `dist/BookVizion-TV-1.0.2.apk`, 660662 bytes, SHA-256 `E98B66A3789088E2804680A1B04025563ACF5EFCBEB07B758EB137CDCA6A267D`.
- `version.json` on `main`: `latestVersionCode` 3, apkUrl `https://github.com/MyDigitalStudioz/BookVizion-TV/releases/download/v1.0.2/BookVizion-TV-1.0.2.apk`.

### Stick test — stopped

Closet stick only, `192.168.0.222:5555`, still running 1.0.1 (versionCode 2). Key events only. No `adb install`.

- Menu opened settings. About read BookVizion 1.0.1. Full was focused.
- Down, Down, Select on Check for updates. The panel said "Version 3 is available." and focused Download update.
- Select on Download update did not download inside the app. The system resolver came up: "Open with Silk Browser", buttons JUST ONCE and ALWAYS, plus "Use a different app" (Amazon Music was listed). That is the same browser hand-off 1.0.1 already had.
- Back dismissed the resolver. No choice was made. Silk did not open. The package installer never appeared. versionName stayed 1.0.1.

The new download code is inside the 1.0.2 APK. The stick is still running 1.0.1, whose Download button opens the URL in a browser. Installing 1.0.2 would have required `adb install`, which this test does not allow. The stick was left on 1.0.1, in the app.

Prompts a person would have had to answer on this path: the "Open with Silk Browser" resolver (JUST ONCE or ALWAYS). Neither was pressed.

## Continuation — 1.0.2 bootstrap and 1.0.3 self-update (2026-12-03)

No shelf, engine, or Library change. `3D-Flip-BookVizon` main was not touched. The keystore stayed in place and is not in the repo.

### Bootstrap

`adb install -r` of the v1.0.2 release APK was authorized this once, on `192.168.0.222:5555` only. Success. dumpsys: versionCode 3, versionName 1.0.2. Menu opened settings. About read BookVizion 1.0.2. Full was focused.

### Version 1.0.3

Version bump only. versionName `1.0.3`, versionCode `4`. Commit `df0c3fc`, tag `v1.0.3`. Same JDK 21, SDK, Gradle 8.13, and in-place lab signer (certificate SHA-256 `f6a9e8dd2543f6a88e00468ac160bf8ab316e1e3d4eb8640d47e775772ecdac8`).

- APK on the release: `dist/BookVizion-TV-1.0.3.apk`, 660666 bytes, SHA-256 `7DF662D3102C508360467541DF81CEF50E4713ED168D85D460CD3C0928F99A18`.
- `version.json` on `main`: `latestVersionCode` 4, apkUrl `https://github.com/MyDigitalStudioz/BookVizion-TV/releases/download/v1.0.3/BookVizion-TV-1.0.3.apk`.
- Release: https://github.com/MyDigitalStudioz/BookVizion-TV/releases/tag/v1.0.3

### Stick proof — installed from inside 1.0.2

The stick was on 1.0.2. No `adb install` of 1.0.3. Key events only.

- Down, Down, Select on Check for updates. The panel said "Version 4 is available." and focused Download update.
- Select on Download update did not open a browser. The download finished inside the app, and Fire OS opened My Fire TV → Developer options with the row "Install unknown apps" focused. The side text read: "Turning on this setting enables you to install apps from unknown sources on your device. Be aware that installing or using apps from unknown sources may make your device and personal data more vulnerable to security risks or damage."
- Select opened the Install unknown apps list. BookVizion was focused and OFF. The side text read: "Allow BookVizion to install other applications that are not from Appstore. Turn this option ON only if you install apps from reliable sources as a developer."
- Select turned BookVizion ON.
- Back returned to Developer options. Back returned to the app.
- The system then showed "Open with". The list was Explore, Package installer, Open in…, Ultimate File Manager Pro, with JUST ONCE and ALWAYS. The highlight started on Explore.
- Down highlighted Package installer. Select stayed on that dialog. Three more Downs moved past Open in… and Ultimate File Manager Pro and focused JUST ONCE. Select opened the package installer.
- The installer said: "Do you want to install an update to this application? Your existing data will not be lost. It does not require any special access." Focus started on the message. Down focused CANCEL. Right focused INSTALL. Select installed it.
- The next screen said "App installed." DONE was focused, with OPEN beside it. Right, then Select on OPEN, returned to the app.
- Menu opened settings. About read BookVizion 1.0.3. dumpsys: versionCode 4, versionName 1.0.3.
- Down, Down, Select on Check for updates: "You're up to date."

The stick was left in the app, on 1.0.3, with that panel open.

Presses Lois answers on a first self-update, in order: Check for updates, Download update, Install unknown apps, BookVizion OFF → ON, Back, Back, Down onto Package installer, Select, Down until JUST ONCE, Select, Down onto CANCEL, Right onto INSTALL, Select, Right onto OPEN, Select. A later update skips the unknown-apps screens, because that grant is now ON. The Open with choice was JUST ONCE, so that resolver can appear again.

## Continuation — 1.0.4 explicit installer (2026-12-03)

Update delivery only. No shelf, engine, or Library change. `3D-Flip-BookVizon` main was not touched. The keystore stayed in place and is not in the repo.

Repo `MyDigitalStudioz/BookVizion-TV`, commit `57dac92`, tag `v1.0.4`. versionName `1.0.4`, versionCode `5`. Same toolchain and in-place lab signer (certificate SHA-256 `f6a9e8dd2543f6a88e00468ac160bf8ab316e1e3d4eb8640d47e775772ecdac8`).

- Download update still fetches the APK in the app. The hand-off is no longer a generic view. The intent names `com.android.packageinstaller` and its install activity (`InstallStart` when the package does not resolve). The manifest also declares that package so the explicit start is visible.
- APK on the release: `dist/BookVizion-TV-1.0.4.apk`, 661110 bytes, SHA-256 `70EC66AF4F359DF4688EA38651F30B1BCBCFC0F7E505BECBEAADE5B5DC87A920`.
- `version.json` on `main`: `latestVersionCode` 5, apkUrl `https://github.com/MyDigitalStudioz/BookVizion-TV/releases/download/v1.0.4/BookVizion-TV-1.0.4.apk`.
- Release: https://github.com/MyDigitalStudioz/BookVizion-TV/releases/tag/v1.0.4

### Stick test — stopped on the resolver

Closet stick only, `192.168.0.222:5555`, still running 1.0.3 (versionCode 4). The unknown-apps grant for BookVizion was already ON. Key events only. No `adb install`.

- Settings was already open. About read BookVizion 1.0.3. Select on Check for updates. The panel said "Version 5 is available." and focused Download update.
- Select on Download update did not open the install confirmation. The system resolver came up: "Open with Package installer", buttons JUST ONCE and ALWAYS, plus "Use a different app" (Explore and Open in…). That is still the chooser.
- Back dismissed the resolver. Neither button was pressed. The package installer never appeared. versionName stayed 1.0.3. The panel status read "Confirm the install on the next screen." which is the text 1.0.3 sets after it fires the generic view.

The explicit installer intent is inside the 1.0.4 APK. The stick is still running 1.0.3, whose Download button opens a generic view, and that view is what raises the resolver. Installing 1.0.4 would have required `adb install`, which this test does not allow. The stick was left on 1.0.3, in the app, settings still open.

## Continuation — 1.0.5 resolver proof and the music strip (2026-12-03)

### Stage 1 — resolver fix. Pass.

1a. `adb install -r` of the v1.0.4 release APK, closet stick only. Success. dumpsys versionCode 5, versionName 1.0.4. Menu opened settings. About read BookVizion 1.0.4.

1b. Version bump only. versionName `1.0.5`, versionCode `6`. Commit `0b86c99`, tag `v1.0.5`. Same toolchain and in-place lab signer. APK `dist/BookVizion-TV-1.0.5.apk`, 661110 bytes, SHA-256 `7FE8674039740852052A69CBDED3B42E556E8730094B0D708B31134E07658628`. `version.json` latestVersionCode 6, apkUrl `https://github.com/MyDigitalStudioz/BookVizion-TV/releases/download/v1.0.5/BookVizion-TV-1.0.5.apk`. Release: https://github.com/MyDigitalStudioz/BookVizion-TV/releases/tag/v1.0.5

1c. Stick was on 1.0.4. No `adb install` of 1.0.5. The unknown-apps grant was already ON, and that screen did not appear.

- Down, Down, Select on Check for updates. The panel said "Version 6 is available." and focused Download update.
- Select downloaded inside the app. The next screen was the package installer itself (`com.android.packageinstaller.PackageInstallerActivity`). No "Open with" list.
- The installer said: "Do you want to install an update to this application? Your existing data will not be lost. It does not require any special access." Focus started on the message. Down focused CANCEL. Right focused INSTALL. Select installed it.
- "App installed." DONE was focused, with OPEN beside it. Right, then Select on OPEN.
- Menu opened settings. About read BookVizion 1.0.5. dumpsys versionCode 6.
- Down, Down, Select on Check for updates: "You're up to date."

The stick was left in the app, on 1.0.5, with that panel open.

### Stage 2 — background music removed from the Full branch. Pass.

`3D-Flip-BookVizon` branch `bookvizion-app-v1` only, commit `c785ceb`. `origin/main` is still `87d9d9ca22919f89b85996dceffe478395939e0e`. Page-turn sound and Read to me stayed. The music controls, the music player, and the embedded music tracks came out. The page-turn path still owns the audio context.

- `index.html` before: 13686189 bytes. After: 6348450 bytes.
- Published to BookVizion-Library commit `d7743c4`. `channel.json` and the four-book catalog were not changed.

Live Full shelf https://mydigitalstudioz.github.io/BookVizion-Library/ :

- Four books, in order, covers loaded: Harlow's Helping Paws, Marmalade — The Hero, Harlow's Accidental Journey, The Night I Met Santa.
- Settings opened. The Sound group shows Page-turn sound, Turn effect, and Turn volume. No music control. Read to me is still in the panel. Shelf console errors: 0.
- Each book opened and one page turned. Helping Paws Page 8–9 of 36 → 10–11. Marmalade Page 4–5 of 36 → 6–7. Accidental Journey Page 4–5 of 60 → 6–7. Santa Page 4–5 of 36 → 6–7.
- Those book sites still log the known 404s: `images/pages-data.js` on Helping Paws and Marmalade, and `shelf/santa/00.jpg` on Santa. Those requests are not on the library shelf.

Live Stable https://mydigitalstudioz.github.io/3D-Flip-BookVizon/ : 8 books, same order, stamp v13.65, Background music still in the settings panel, shelf console errors 0.

## Continuation — 2026-12-03 evening

Stable `3D-Flip-BookVizon` `main` and the landing repo were not touched. `catalog.json` and `channel.json` on the Library repo were not changed after the Full shelf publish.

### Wrapper

| Version | Code | Code commit | Tag | Updater commit |
|---|---|---|---|---|
| 1.0.6 | 7 | `aa93af2` | v1.0.6 | `5cffc96` |
| 1.0.7 | 8 | `12859be` | v1.0.7 | `39e3ca5` |
| 1.0.8 | 9 | `a0e34b0` | v1.0.8 | `0a68301` |

- 1.0.6: on the Library page, Menu opens the page settings. On Stable, Menu still opens the wrapper dialog.
- 1.0.7: from the books, Up lands on the page SETTINGS button. Right, while that button has `tv-focus`, moves focus to the corner gear. Select opens the wrapper dialog. The Library repo was not changed for this.
- 1.0.8: the launcher icon and the Fire TV banner the build uses are the charcoal v2 art. The navy masters in `assets/graphics/` stay untracked. Release https://github.com/MyDigitalStudioz/BookVizion-TV/releases/tag/v1.0.8 . APK 651,895 bytes, SHA-256 `6561320F1E21610F48D62C21B63ADFB8835F0BDA60EDB0379E259830EA67CDD2`. The closet stick updated itself from 1.0.7. No resolver. No `adb install`.
- 1.0.7 release APK was 669,875 bytes, SHA-256 `F9BA8513043C4FCF83A6FA860BF290BBB49C3A56B63D0CEB6210B64B29B71BD0`.

### Library page

Live Full shelf https://mydigitalstudioz.github.io/BookVizion-Library/ . `main` is `f18a5a9`.

- `8554d6c` TV shell. `fac5460` panel Back, header icon, solid SETTINGS button.
- `2049ad0` adds Wooden Shelves and Storybook Shelves. Default stays Cozy Library. Both header tiles use the charcoal icon.
- `17e3804` puts SETTINGS on the wordmark line. The header is one row. Icon 48px, wordmark 34.5px, button 24px, centered on the wordmark's cap height. The settings panel header is unchanged.
- `f18a5a9` puts the book row back at the pre-tuck height. At 1920×1080 the focused cover starts at 413px. The caption under the book moves with it.

The closet stick's WebView kept the raised shelf after a relaunch. Refresh content in the wrapper dialog loaded `f18a5a9`. The stick was left on Full, Cozy Library, shelf up, ring on Harlow's Helping Paws. About read BookVizion 1.0.8.

## Continuation — 2026-12-08 (fix batch from the hands-on walkthrough)

Prompt saved as `notes/bookvizion-fix-batch-prompt-2026-12-08.md`. Target: the closet stick only, 192.168.0.223. Evidence: `D:\Hermes\work\bv-2026-12-08\shots` and `...\launch`. The stick's app data was never cleared. The wrapper's Refresh content (HTTP cache only) was used three times.

### Wrapper 1.0.9 (code 10)

Code commit `c88bd91`, tag `v1.0.9`, updater commit `6c5abc6`. APK 504,931 bytes, SHA-256 `D52F60A19D6154D785973EA233E33E17406D10259194B871D74F8B6A228217FD`, same lab signer (`f6a9e8dd…ecdac8`). The closet stick updated itself from 1.0.8 through gear, Check for updates, Download update, package installer (channel Full). No `adb install`.

- Native loading screen: charcoal `#161310`, gold icon, "BookVizion" wordmark, gold spinner, 420 ms crossfade. Window background is charcoal.
- `PageBridge.shelfReady()`: on channel Full the veil stays until the page signals the shelf and its covers are up. The paint poll is only a safety net (14 s after the shelf paints, 60 s overall). Stable keeps the old paint-poll behaviour.
- `PageBridge.focusGear()` and the gear's Left/Back/Down now ask the page (`__bvGearReturn`) first, so the reader chrome row (magnifier, Bookshelf button, gear) is one D-pad path.

### Library page (`MyDigitalStudioz/BookVizion-Library`, main `df91378`)

`79a8580` cover URL versioned, dim 0–100, single pages kept centred. `94ad95e` dim applies. `5e11b4d` 3D shelf. `f0d3842` reader chrome on the D-pad. `4902f22` and `9c8fe0f` cold launch. `df91378` page focus released after the gear hands focus back.

### Cold launch on the stick (force-stop, launch, shelf visible)

Before (1.0.8, old page): about 19.5 s and 23 s of empty blurred backdrop. After (1.0.9, new page): the loading screen is up from the first frame and the shelf is visible 5.0 to 5.5 s after launch with a warm HTTP cache. The first two launches after the update, which re-fetched the changed files, took 8.75 s and 7.5 s.
