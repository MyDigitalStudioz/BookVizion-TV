# BookVizion TV

Fire TV wrapper for the BookVizion shelves. Package `com.digitalstudioz.bookvizion`.

Current release is [v1.0.10](https://github.com/MyDigitalStudioz/BookVizion-TV/releases/tag/v1.0.10) (versionCode 11). The tag sits on `4c764da`. `version.json` on `main` (`37eae65`) points at that APK. 1.0.9 added the native charcoal loading screen (icon, wordmark, spinner) that crossfades to the shelf when the Full page reports it is ready; 1.0.10 gives the window a charcoal background with the icon so the first frame is the loader.

- Stable, the fresh-install channel: https://mydigitalstudioz.github.io/3D-Flip-BookVizon/
- Full: https://mydigitalstudioz.github.io/BookVizion-Library/

The launcher icon and the Fire TV banner are the charcoal v2 art. The navy masters stay in `assets/graphics/` and are not part of the build commit. The lab keystore stays outside this repo. The Amazon home tile can keep showing the old navy icon from its own cache (see `notes/fix-run-2026-12-08-evening.md`).

The shelf and reader behaviour (TV mode, page text Sheet, Santa seam crop) lives in `MyDigitalStudioz/BookVizion-Library` (`tv.js`, `tv.css`), not in this wrapper.

Notes: the build record is `notes/wrapper-build-2026-12-02.md`; the 2026-12-08 follow-up decisions are `notes/followup-2026-12-08.md`; the evening fix run is `notes/fix-run-2026-12-08-evening.md`. The closet stick used for checks is `192.168.0.223:5555` only.
