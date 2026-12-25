# PoolCommand

Aquatics operations board for the park's seven pools: Splash Landing, Aviator, F-15, Jet Stream, Puddle Jumper, Maverick and Runway 35.

- **Home**: a card per pool with photo, pH, chlorine, temperature and a badge (OK, Adjust, Act now, Test due, Closed, Maintenance, On hold).
- **Pools**: open, close or set each pool to maintenance.
- **+**: start a weather hold, log a reading or part, or add a shift log entry.
- **Schedule**: when each open pool's next water test is due, plus the daily opening checks.
- **Alerts**: out-of-range readings and overdue tests, plus the shift log.
- **Settings**: initials, °F or °C, ranges to match your local health code, CSV export, backup and restore.

Tap a pool to log readings, see trends, record parts, change its description or use your own photo.

Everything works offline and is stored on the phone.

## Updates
Works the same way as Park Universe.
- Every push to `main` builds the app and publishes it under **Releases** (the newest 5 are kept).
- The app checks for a newer build at most every 6 hours and shows "A newer PoolCommand is ready" with an **Update** button. **Settings > Check for update** checks right away.
- Every build is signed with `PoolCommand/app/debug.keystore`, so updates install over the old app and keep its data. Don't delete or replace that file.
- To update from a phone, edit a file on GitHub, or upload `PoolCommand-repo.zip` to the main page of the repo; it unpacks itself and rebuilds.

Newest APK: https://github.com/bombarules/PoolCommand/releases/latest/download/PoolCommand.apk

## Code
The app is a WebView shell (`MainActivity.kt`) around `PoolCommand/app/src/main/assets/index.html`. For a new version, edit that file and bump `versionName` in `PoolCommand/app/build.gradle.kts`. The build number goes up by itself.
