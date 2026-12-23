**English** | [한국어](release-history.ko.md) | [README](../README.md)

# Release History

`hanjoongcho/gugudan` ships as SemVer `v*` tags. Pushing a tag makes GitHub Actions run the unit tests and a signed release build, then attach `app-release.apk` to the Release. The dates below are the GitHub Release publication times converted to Korea time (Asia/Seoul); versionCode and DB version were checked in each tag's `app/build.gradle.kts` and `GugudanDatabase.kt`.

| Version | versionCode | Published (KST) | DB version | Highlights | PRs |
| --- | --- | --- | --- | --- | --- |
| [v0.0.1](https://github.com/hanjoongcho/gugudan/releases/tag/v0.0.1) | 1 | 2026-12-04 11:56 | — | First release. Signed release APK build setup. | [#7](https://github.com/hanjoongcho/gugudan/pull/7) |
| [v0.1.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.1.0) | 2 | 2026-12-04 13:51 | — | Times table (2–9 study chart) screen. README screenshots, feature and build notes, and four screenshots resized to match. | [#8](https://github.com/hanjoongcho/gugudan/pull/8), [#9](https://github.com/hanjoongcho/gugudan/pull/9), [#10](https://github.com/hanjoongcho/gugudan/pull/10) |
| [v0.2.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.2.0) | 3 | 2026-12-04 17:58 | 1 | Wrong-answer notebook (Room) and focused wrong-answer practice. Introduced the `wrong_answers` table. | [#11](https://github.com/hanjoongcho/gugudan/pull/11) |
| [v0.3.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.3.0) | 4 | 2026-12-05 13:49 | 2 | Per-table mastery stars and best accuracy, shown on the home and result screens. Added the `table_mastery` table and `MIGRATION_1_2`. Added the `AGENTS.md` conventions for AI coding agents. | [#12](https://github.com/hanjoongcho/gugudan/pull/12), [#13](https://github.com/hanjoongcho/gugudan/pull/13) |
| [v0.4.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.4.0) | 5 | 2026-12-05 15:01 | 2 | Sound and vibration feedback on correct answers, misses, combos, and new records, with mute toggles (issue #4). | [#14](https://github.com/hanjoongcho/gugudan/pull/14) |
| [v0.5.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.5.0) | 6 | 2026-12-05 15:35 | 2 | Extended 10–19 range and three-digit answers (issue #5). Largest answer `19 × 19 = 361`. | [#15](https://github.com/hanjoongcho/gugudan/pull/15) |
| [v0.6.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.6.0) | 7 | 2026-12-05 15:56 | 2 | On-screen text extracted to `strings.xml` (Korean/English) for localisation. | [#16](https://github.com/hanjoongcho/gugudan/pull/16) |
| [v0.7.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.7.0) | 8 | 2026-12-05 17:18 | 3 | Local Hall of Fame for the 60-second time attack, with Room DB migration 3 (`hall_of_fame_entries`, `MIGRATION_2_3`). README and `AGENTS.md` refreshed for v0.6.0. | [#17](https://github.com/hanjoongcho/gugudan/pull/17), [#20](https://github.com/hanjoongcho/gugudan/pull/20) |
| [v0.8.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.8.0) | 9 | 2026-12-05 18:59 | 4 | Fastest 10-question timing and a fastest-time ranking split by range and answer input (issue #19). Added the `speed_ranking_entries` table and `MIGRATION_3_4`. | [#21](https://github.com/hanjoongcho/gugudan/pull/21) |
| [v0.9.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.9.0) | 10 | 2026-12-05 20:03 | 4 | English Hall of Fame board tabs and record-summary line breaks tidied, README and `AGENTS.md` refreshed, and the README screenshots replaced with the latest home and Hall of Fame screens. | [#22](https://github.com/hanjoongcho/gugudan/pull/22), [#23](https://github.com/hanjoongcho/gugudan/pull/23), [#24](https://github.com/hanjoongcho/gugudan/pull/24) |
| [v0.10.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.10.0) | 11 | 2026-12-23 05:58 | 4 | Minimal cat `3×4` launcher icon and the app primary color aligned to the launcher teal tone. Added the launcher icon to the README. | [#25](https://github.com/hanjoongcho/gugudan/pull/25) |
| [v0.11.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.11.0) | 12 | 2026-12-23 06:40 | 4 | Restored the app theme to its original coral (`#FF6B35`) and recolored the cat `3×4` launcher icon to match. | [#27](https://github.com/hanjoongcho/gugudan/pull/27) |
| [v0.12.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.12.0) | 13 | 2026-12-23 07:05 | 4 | Launcher app name changed — `구구단 게임` in Korean, `Times Table` in English. **Current latest release.** | [#28](https://github.com/hanjoongcho/gugudan/pull/28) |

## The shape of it

- **2026-12-04** — The project launched and shipped three times in one day: the first release (v0.0.1), the times table (v0.1.0), and the wrong-answer notebook (v0.2.0).
- **2026-12-05** — Seven releases in order: table mastery (v0.3.0) → sound and vibration (v0.4.0) → 10–19 range (v0.5.0) → localisation (v0.6.0) → Hall of Fame (v0.7.0) → fastest-time ranking (v0.8.0) → docs and screenshots (v0.9.0).
- **2026-12-23** — Three more releases: cat `3×4` launcher icon and teal theme (v0.10.0) → coral theme restored with a coral cat icon (v0.11.0) → launcher app name changed to `구구단 게임` / `Times Table` (v0.12.0).
- **The DB grew from 1 in v0.2.0 → 2 in v0.3.0 → 3 in v0.7.0 → 4 in v0.8.0**, and v0.9.0 through v0.12.0 stayed on DB version 4. Each growth came with a `CREATE TABLE IF NOT EXISTS` migration, an exported schema JSON (`app/schemas/.../N.json`), and a Robolectric migration test. Details are in [Architecture & Database](architecture.en.md).

## Publishing a release

```bash
git tag v0.12.0
git push origin v0.12.0
```

1. GitHub Actions sets up JDK 17 and the Android SDK (platform 37) and decodes the `KEYSTORE_BASE64` secret into a keystore.
2. It runs `./gradlew testDebugUnitTest assembleRelease` with the tag name minus `v` as `versionName` (`v0.12.0` → `0.12.0`).
3. It verifies the APK signature with `apksigner`, uploads `app-release.apk` as an artifact, then creates a GitHub Release under the tag name with the APK and auto-generated release notes.

The full change list of each release is behind the `Full Changelog` link on its Release page (for example [v0.11.0...v0.12.0](https://github.com/hanjoongcho/gugudan/compare/v0.11.0...v0.12.0)).
