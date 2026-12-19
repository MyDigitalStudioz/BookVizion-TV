# BookVizion TV

Fire TV wrapper for the BookVizion shelves. Package `com.digitalstudioz.bookvizion`.

Current release is [v1.0.14](https://github.com/MyDigitalStudioz/BookVizion-TV/releases/tag/v1.0.14) (versionCode 16, minSdk 25, targetSdk 35). The tag sits on `5feb163`. `version.json` on `main` points at that release. 1.0.12 opened on the splash plate with a live loader and handed off when the shelf was painted. 1.0.11 lowered the floor from 28 to 25 and makes Full the channel on a fresh install. A channel already saved on the device is left alone.

The wrapper does not bundle the Library. It loads the live GitHub Pages page for the saved channel. The channel preference defaults to `full`, so a fresh install is Full.

- Full: `https://mydigitalstudioz.github.io/BookVizion-Library/?app=16`
- Stable, still selectable from the gear: `https://mydigitalstudioz.github.io/3D-Flip-BookVizon/`

`configureWebView` registers `window.BookVizionAndroid` with `addJavascriptInterface` before `loadUrl`. The Library head script turns TV mode on when that object is present (`html.bv-tv`), which is how a Google TV box gets the TV shelf when its WebView user agent has no television word. `?tv=0` on the page still forces TV mode off.

The `?app=16` query is still on the Full URL. It is this build's WebView HTTP cache key. GitHub Pages ignores the query string, so it does not refresh the CDN. Separately, before the first load, `clearWebViewCacheOnVersionChange` compares `seenVersionCode` with the installed versionCode. When they differ it calls `WebView.clearCache(true)` once and stores the new code. Later launches of the same version keep the cache. The clear does not touch DOM storage, so a saved channel and a reading place stay.

Refresh content clears the cache, sets `LOAD_NO_CACHE` for that one navigation, and loads the channel URL with a `bv=<timestamp>` query (`&bv=` when the URL already has a query, otherwise `?bv=`). `onPageFinished` puts the cache mode back to `LOAD_DEFAULT`.

The launcher icon and the Fire TV banner are the charcoal v2 art. The navy masters stay in `assets/graphics/` and are not part of the build commit. The lab keystore stays outside this repo. The Amazon home tile can keep showing the old navy icon from its own cache (see `notes/fix-run-2026-12-08-evening.md`).

The shelf and reader behaviour (TV mode, Select toggles the page-text sheet, Santa seam crop) lives in `MyDigitalStudioz/BookVizion-Library` (`tv.js`, `tv.css`), not in this wrapper.

Notes: the build record is `notes/wrapper-build-2026-12-02.md`; the 2026-12-08 follow-up decisions are `notes/followup-2026-12-08.md`; the evening fix run is `notes/fix-run-2026-12-08-evening.md`; the 1.0.11 record is `notes/release-1.0.11-2026-12-16.md`. The closet stick used for self-update checks is `192.168.0.223:5555`. J2 (`192.168.0.246:5555`, mantis, Fire OS 6) is the floor stick.
