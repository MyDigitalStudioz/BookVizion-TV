# BookVizion TV

Fire TV wrapper for the BookVizion shelves. Package `com.digitalstudioz.bookvizion`.

Current release is [v1.0.13](https://github.com/MyDigitalStudioz/BookVizion-TV/releases/tag/v1.0.13) (versionCode 15, minSdk 25, targetSdk 35). The tag sits on `df43468`. `version.json` on `main` points at that APK (1,168,008 bytes). 1.0.12 opened on the splash plate with a live loader and handed off when the shelf was painted. 1.0.11 lowered the floor from 28 to 25 and makes Full the channel on a fresh install. A channel already saved on the device is left alone.

The Full URL is `https://mydigitalstudioz.github.io/BookVizion-Library/?app=<versionCode>`. That query splits the WebView HTTP cache from the previous build. GitHub Pages' CDN ignores the query string, so `?app=` does not refresh the edge cache. The first launch after a versionCode change clears the WebView cache once (`WebView.clearCache(true)`) before loading the Library. Later launches in that version keep the cache. Refresh content clears it and loads the channel URL once with the cache bypassed, so a newer Library actually arrives. DOM storage is not cleared, so the saved channel and reading place stay.

- Full, the fresh-install channel: https://mydigitalstudioz.github.io/BookVizion-Library/
- Stable, still selectable in the gear on the shelf: https://mydigitalstudioz.github.io/3D-Flip-BookVizon/

The launcher icon and the Fire TV banner are the charcoal v2 art. The navy masters stay in `assets/graphics/` and are not part of the build commit. The lab keystore stays outside this repo. The Amazon home tile can keep showing the old navy icon from its own cache (see `notes/fix-run-2026-12-08-evening.md`).

The shelf and reader behaviour (TV mode, Select toggles the page-text sheet, Santa seam crop) lives in `MyDigitalStudioz/BookVizion-Library` (`tv.js`, `tv.css`), not in this wrapper.

Notes: the build record is `notes/wrapper-build-2026-12-02.md`; the 2026-12-08 follow-up decisions are `notes/followup-2026-12-08.md`; the evening fix run is `notes/fix-run-2026-12-08-evening.md`; the 1.0.11 record is `notes/release-1.0.11-2026-12-16.md`. The closet stick used for self-update checks is `192.168.0.223:5555`. J2 (`192.168.0.246:5555`, mantis, Fire OS 6) is the floor stick.
