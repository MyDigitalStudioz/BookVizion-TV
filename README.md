# BookVizion TV

Fire TV wrapper for the BookVizion shelves. Package `com.digitalstudioz.bookvizion`.

Current release is [v1.0.11](https://github.com/MyDigitalStudioz/BookVizion-TV/releases/tag/v1.0.11) (versionCode 13, minSdk 25, targetSdk 35). The tag sits on `bb15fc8`. `version.json` on `main` (`57e6686`) points at that APK (480,932 bytes). 1.0.11 lowers the floor from 28 to 25 and makes Full the channel on a fresh install. A channel already saved on the device is left alone. 1.0.10 gave the window a charcoal background with the icon so the first frame is the loader.

- Full, the fresh-install channel: https://mydigitalstudioz.github.io/BookVizion-Library/
- Stable, still selectable in the gear: https://mydigitalstudioz.github.io/3D-Flip-BookVizon/

The launcher icon and the Fire TV banner are the charcoal v2 art. The navy masters stay in `assets/graphics/` and are not part of the build commit. The lab keystore stays outside this repo. The Amazon home tile can keep showing the old navy icon from its own cache (see `notes/fix-run-2026-12-08-evening.md`).

The shelf and reader behaviour (TV mode, page text Sheet, Santa seam crop) lives in `MyDigitalStudioz/BookVizion-Library` (`tv.js`, `tv.css`), not in this wrapper.

Notes: the build record is `notes/wrapper-build-2026-12-02.md`; the 2026-12-08 follow-up decisions are `notes/followup-2026-12-08.md`; the evening fix run is `notes/fix-run-2026-12-08-evening.md`; the 1.0.11 record is `notes/release-1.0.11-2026-12-16.md`. The closet stick used for self-update checks is `192.168.0.223:5555`. J2 (`192.168.0.246:5555`, mantis, Fire OS 6) is the floor stick.
