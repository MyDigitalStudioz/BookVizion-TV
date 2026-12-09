# BookVizion TV fix run, 2026-12-08 (evening) — what was found, what changed

Target: closet stick `192.168.0.223` only. No app-data clears, no uninstall, no `adb install`. Wrapper stays on 1.0.10 (versionCode 11): nothing in the wrapper changed. All code changes are in `MyDigitalStudioz/BookVizion-Library` (`tv.js`, `tv.css`, generated asset stamps). Evidence: `D:\Hermes\work\bv-fixrun\shots` (names below).

## Library commits (main, pushed)
| Commit | What |
|---|---|
| `0c4af9b` | Santa gutter-bleed crop (Part 1) |
| `6b866f6` | Drop `.sbookOpen.bvRemote` outline (Part 3). Also carries the Sheet 45% height rule, because the two CSS edits were folded into one commit |
| `1bf3b32` | Text Sheet behaviour (Part 2) |
| `ba751f8` | Back with the page rail up closes the rail |
| `7db6be8`, `fade315` | Asset stamps (`?v=` hashes) |

## Part 0 — gate
Stick showed the rebuilt Santa (36 uniform 1600×1600 pages, flipbook `858235a`). Live `tv-pages.js` Santa cover hash `3099fb22`, no longer `1fde3305`. Refresh Content (HTTP cache only) was enough.

## Part 1 — Santa middle seam
- **Cause is data, not TV layout.** Every Santa page file carries a 9 pt bleed at the gutter, so neighbouring halves overlap by exactly 45 px of 1600 (22.5 px, 1.406% per side). A ~23 px strip is drawn twice at the seam (doubled garland/bow). Halves are positioned within ±2 px of correct. The web reader shows the same overlap, and so did the files before the rebuild. Only Santa has it (Helping Paws, Marmalade, Accidental Journey have none).
- **Fix (TV side):** `tv.js` sets `html[data-bv-book]`; `tv.css` crops the strip with `object-view-box` on the inner edge of each half (`#baseL/#baseR` images and the zoom images), Santa only, fit and zoom.
- **Measure:** search for a duplicated strip at the seam. Before 23 px on 12–13, 16–17, 22–23 (local before/after); after none. On the stick, 22–23 before 23 px, after none; 12–13 and 16–17 after none, 12–13 zoomed none. A plain seam colour-jump metric was too noisy on painted art and was dropped.
- **Pictures:** `p1-stick-seam-before-after-22.png` (before `p2-0-state.png`, after `p1-after-22-fit.png`), `p1-after-12-zoom1.png`.
- **Follow-up (outside this repo):** crop the gutter bleed in the Santa files in the flipbook repo, then the TV crop can go. Not done here (book repos stay read-only).
- Not checked: Santa overview/rail thumbnails. A slight tone change across the middle on some spreads is in the art.

## Part 2 — text Sheet
- Header Text button is a remote stop (Up, then Left to it) with the gold ring; Select toggles the sheet. Only in Page text = Sheet.
- Back closes only the sheet. Back with the page rail up now closes the rail (the wrapper sends Back through `__bvAct`, not as a key, and the rail case used to fall through to the shelf).
- Up/Down scroll the sheet when its text overflows; at its top/bottom they go on to the header/rail. Left/Right still turn pages; new page text starts at the top.
- Sheet is at most 45% of the screen height, bottom-anchored.
- State `sheetWant`: set when the sheet opens, cleared only by a manual close (Text button, X, Back, swipe). The rail, overview and shelf take it down without clearing it, so it returns after them only if it was open when Jon left. A new book session opens it again. Supersedes the "Sheet returns after rail/overview" rule of `372820e`.
- Evidence: `p2-4` to `p2-38` (Helping Paws), `p5-3` to `p5-12` (Marmalade). X was closed by an ADB tap (no remote path to it).

## Part 3 — square stroke on the first shelf book
Cause: the engine's `.sbookOpen.bvRemote` 3 px gold outline (4 px offset) sits on the invisible button behind the cover and does not follow the lifted, scaled cover. TV already draws its own ring on `.covWrap`; the button outline is removed under `html.bv-tv`. Verified Small/Medium/Large, first and middle book: `p3-stick-{small,medium,large}-{first,mid}.png`. Cover size left on Medium.

## Part 4 — light launch screen with old gold icon
Not reproduced; no wrapper change, so no 1.0.11.
- Installed APK icon is the charcoal set (`apk-icons.png`); no old-icon resources in the package. Launcher window background is charcoal.
- Launch from the Amazon home tile recorded: dark from the first frame, loader (icon, wordmark, spinner) about 5.75 s, no light frame (`p4-launch-A-contact.png`).
- The Amazon home tile itself shows the OLD navy-background icon, not the package's charcoal icon (`p4-tile-vs-icons.png`). That is the Amazon launcher's own icon cache; the app cannot clear it.
- Options if Jon wants it gone: ship a renamed icon resource (Amazon may or may not re-read it), or a one-time reinstall from outside the app. Not done (no uninstall allowed in this run). Jon's light screen may be how his TV/camera shows the dark loader; not confirmed.

## Part 5 — regression
All four books open from the shelf. Text works in Sheet, On art, Off (restored to Sheet). Rail and overview return to the exact spread. 3D shelf fine (restored to Classic). Settings match the as-found values (`z-final-*`). Launch from the Amazon tile is dark.

**Places.** On first open this run Helping Paws read 4–5 and Marmalade 22–23, not the recorded 6–7 and 32–33. Not set through storage; cause unknown. They were paged back with the remote to Helping Paws 6–7, Marmalade 32–33. Santa left at 22–23. Accidental Journey opened at 16–17 and was left there.

**Cosmetic, not new:** a gold ring sometimes lingers on the page counter or page tab after the settings panel or rail closes.

## End state
Wrapper 1.0.10 (versionCode 11), channel Full, Classic shelf, Cozy Library, dim 73%, Cover Medium, Show logo Off, Hardcover, Auto, Page text Sheet / Medium, Slideshow/Guides/Sound Off. Shelf up, ring on Helping Paws.
