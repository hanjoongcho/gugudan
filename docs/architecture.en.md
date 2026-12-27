**English** | [한국어](architecture.ko.md) | [README](../README.md)

# Architecture & Database

## 1. Project overview

- **A single module**, `:app`, split into four packages: `ui` / `domain` / `data` / `model`, in an MVVM arrangement.
- The launcher app name is `구구단 게임` in Korean and `Times Table` in English.
- One `StateFlow<GugudanUiState>` in `GugudanViewModel` is the single source of truth (SSOT) for screen state; the UI reads it and reports back only through callbacks.
- Dependency injection is **manual**, wired in `GugudanApplication`. There is no server, account, or network; every record stays on the device in a Room DB and `SharedPreferences`.

## 2. Tech stack

| Item | Actual value | Source file |
| --- | --- | --- |
| Language | Kotlin 2.4.21 | `gradle/libs.versions.toml` |
| UI | Jetpack Compose (BOM `2026.09.00`), Material 3 `1.4.0`, `material-icons-extended` `1.7.8` | `gradle/libs.versions.toml` |
| Architecture | `AndroidViewModel` + `StateFlow<GugudanUiState>`, unidirectional data flow | `ui/GugudanViewModel.kt` |
| Build | Android Gradle Plugin 9.4.1, Gradle 9.6.0, JDK 17 | `gradle/wrapper/gradle-wrapper.properties`, `app/build.gradle.kts` |
| SDK | `compileSdk` 37 / `targetSdk` 37 / `minSdk` 26 | `app/build.gradle.kts` |
| Namespace | `me.blog.korn123.gugudan` (same `applicationId`) | `app/build.gradle.kts` |
| Version | `versionCode` 13 / `versionName` `v0.12.0` (overridable with `-PversionCode`·`-PversionName`) | `app/build.gradle.kts` |
| Data | Room 2.8.5 + KSP 2.3.15, DB `gugudan.db`, version 4, four tables | `data/local/GugudanDatabase.kt` |
| Settings | `SharedPreferences` `gugudan_prefs` | `GugudanViewModel.kt`, `data/feedback/FeedbackSettingsRepository.kt`, `data/HallOfFameNicknameRepository.kt` |
| Feedback | `SoundPool` + `res/raw/sfx_*.wav`, `VibrationEffect`, `VIBRATE` permission | `data/feedback/FeedbackPlayer.kt` |
| Tests | JUnit 4.13.2, Robolectric 4.18.1, `androidx.test:core` 1.7.0 — all under `app/src/test` (JVM) | `gradle/libs.versions.toml` |
| CI | GitHub Actions — tests, signed APK build, and Release upload on a `v*` tag | `.github/workflows/gugudan-release-apk.yml` |
| License | GPL-3.0 | `LICENSE` |

## 3. Repository layout

The whole folder layout the README used to show. Files and roles under `app/src/main/java` are in section 4, the DB schema and migrations in section 8, and the test arrangement in section 12.

```text
gugudan/
├── app/
│   ├── build.gradle.kts                     # app module setup (SDK, release signing, version, dependencies)
│   ├── schemas/
│   │   └── me.blog.korn123.gugudan.data.local.GugudanDatabase/
│   │       ├── 1.json                       # version 1 · wrong_answers
│   │       ├── 2.json                       # version 2 · table_mastery added (MIGRATION_1_2)
│   │       ├── 3.json                       # version 3 · hall_of_fame_entries added (MIGRATION_2_3)
│   │       └── 4.json                       # version 4 · speed_ranking_entries added (MIGRATION_3_4)
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/me/blog/korn123/gugudan/ # see the package structure in section 4
│       │   └── res/                          # screen text (Korean/English), icons, theme, sfx (raw/sfx_*.wav)
│       └── test/java/me/blog/korn123/gugudan/
│           ├── FakeHallOfFameDao.kt          # in-memory fake Hall of Fame DAO
│           ├── FakeSpeedRankingDao.kt        # in-memory fake fastest-time ranking DAO
│           ├── FakeTableMasteryDao.kt        # in-memory fake table-mastery DAO
│           ├── FakeWrongAnswerDao.kt         # in-memory fake wrong-answer DAO
│           ├── FeedbackRulesTest.kt          # correct, wrong, combo and new-record feedback decisions
│           ├── FeedbackSettingsRepositoryTest.kt # sound and vibration settings persistence
│           ├── GugudanDatabaseMigrationTest.kt # 1→2, 2→3 and 3→4 migrations
│           ├── GugudanEngineTest.kt          # question generation and scoring
│           ├── HallOfFameNicknameRepositoryTest.kt # last-nickname persistence and normalisation
│           ├── HallOfFameRepositoryTest.kt   # registration, top 10 retention, combination split
│           ├── HallOfFameRoomTest.kt         # Hall of Fame persistence under Robolectric
│           ├── HallOfFameRulesTest.kt        # ordering, top 10 cut-off and nickname rules
│           ├── HallOfFameSessionTest.kt      # registration eligibility and accuracy
│           ├── InputModeTest.kt             # answer-input modes (2×2·3×3·4×4·Keypad) choice counts and stored-name compatibility
│           ├── MultiplicationTableTest.kt    # times-table data
│           ├── SpeedRankingRepositoryTest.kt # registration, top 10 retention, combination split
│           ├── SpeedRankingRoomTest.kt       # fastest-time persistence under Robolectric
│           ├── SpeedRankingRulesTest.kt      # time format, 10/10 gate, ordering and top 10
│           ├── SpeedRankingSessionTest.kt    # timing and registration-state decisions
│           ├── SpeedStopwatchTest.kt         # elapsed time over a monotonic clock
│           ├── TableMasteryRepositoryTest.kt # best-record retention and mapping
│           ├── TableMasteryRoomTest.kt       # table-mastery persistence under Robolectric
│           ├── TableMasteryRulesTest.kt      # star thresholds and the no-regression rule
│           ├── TableMasterySessionTest.kt    # single-table practice completion
│           ├── TableScopeTest.kt             # range switching and the three-digit keypad
│           ├── WrongAnswerDaoTest.kt         # accumulation, reactivation, release and ordering
│           ├── WrongAnswerRepositoryTest.kt  # Entity→Summary mapping
│           ├── WrongAnswerReviewTest.kt      # review question building and session flow
│           └── WrongAnswerRoomTest.kt        # real Room DB persistence under Robolectric
├── docs/                                     # canonical documents (1:1 English/Korean pairs)
│   ├── game-guide.ko.md / game-guide.en.md  # Game Guide
│   ├── scoring-stars-and-ranking.ko.md / .en.md # Scoring, Stars & Ranking
│   ├── architecture.ko.md / architecture.en.md # Architecture & Database (this document)
│   ├── release-history.ko.md / release-history.en.md # Release History
│   └── images/                              # README screenshots (home, wrong answers, play, result, Hall of Fame; Korean/English)
├── gradle/
│   ├── libs.versions.toml                    # dependency version catalog
│   └── wrapper/gradle-wrapper.properties
├── .github/workflows/gugudan-release-apk.yml # release APK build and publish workflow
├── AGENTS.md                                 # SSOT rules and working conventions for AI coding agents
├── README.md                                 # README (English)
├── README_ko.md                              # README (Korean)
├── LICENSE                                   # GPL-3.0
├── build.gradle.kts
├── settings.gradle.kts
└── gradlew / gradlew.bat
```

- Tests live only in `app/src/test` (JVM): 26 test classes across 25 files and 4 in-memory fake DAOs.
- The schema JSON is exported to `app/schemas` by KSP's `room.schemaLocation`; every DB change commits the new `N+1.json` along with it.

## 4. Package structure

```text
app/src/main/java/me/blog/korn123/gugudan/
├── GugudanApplication.kt          # manual DI entry point (Room DB → repositories and player)
├── MainActivity.kt                # Compose entry point, ViewModel wiring
├── model/                         # pure Kotlin models, constants, screen state
│   ├── GugudanModels.kt           # TABLE_RANGE(2..9)·EXTENDED_TABLE_RANGE(10..19), MULTIPLIER_RANGE,
│   │                              #   MAX_TABLE_ANSWER(361), KEYPAD_MAX_DIGITS(3), QUIZ_QUESTION_COUNT(10), DEFAULT_CHOICE_COUNT(4),
│   │                              #   GameMode·InputMode (2×2·3×3·4×4·Keypad)·TableScope, Question·AnswerRecord·MultiplicationRow,
│   │                              #   Screen (sealed interface), FeedbackState, GugudanUiState, state extensions
│   ├── TableMastery.kt            # per-table best stars and accuracy model
│   ├── HallOfFame.kt              # time-attack record, board combination, submission, board type
│   ├── SpeedRanking.kt            # fastest-time record, combination, submission
│   ├── FeedbackSettings.kt        # FeedbackCue, FeedbackSettings, FeedbackPlan
│   └── WrongAnswerSummary.kt      # summary model for the notebook screen
├── domain/                        # pure Kotlin rules (no Android dependency)
│   ├── GugudanEngine.kt           # question and choice generation, scoring, TIME_ATTACK_SECONDS(60)
│   ├── FeedbackRules.kt           # correct/wrong/combo milestone(5)/new-record decisions, settings plan
│   ├── TableMasteryRules.kt       # star thresholds (100/80), best-record retention
│   ├── HallOfFameRules.kt         # ranking order, top 10, nickname normalisation
│   ├── SpeedRankingRules.kt       # 10/10 gate, time formatting, ordering
│   ├── SpeedStopwatch.kt          # stopwatch over a monotonic ElapsedTimeSource
│   └── WrongAnswerReview.kt       # WrongAnswerRules, buildReviewQuestions
├── data/
│   ├── WrongAnswerRepository.kt   # interface + Default implementation + Entity→Summary mapper
│   ├── TableMasteryRepository.kt  # interface + Default implementation + mapper
│   ├── HallOfFameRepository.kt    # register, read top 10, clear
│   ├── HallOfFameNicknameRepository.kt # last nickname (SharedPreferences)
│   ├── SpeedRankingRepository.kt  # register, read top 10, clear
│   ├── SystemElapsedTimeSource.kt # clock over SystemClock.elapsedRealtime()
│   ├── feedback/
│   │   ├── FeedbackPlayer.kt      # SoundPool·VibrationEffect (every path wrapped in runCatching)
│   │   └── FeedbackSettingsRepository.kt # sound and vibration settings (SharedPreferences)
│   └── local/
│       ├── GugudanDatabase.kt     # @Database(version = 4, exportSchema = true), MIGRATION_1_2·2_3·3_4
│       ├── WrongAnswerDao.kt      # abstract class DAO
│       ├── WrongAnswerEntity.kt
│       ├── TableMasteryDao.kt
│       ├── TableMasteryEntity.kt
│       ├── HallOfFameDao.kt
│       ├── HallOfFameEntryEntity.kt
│       ├── SpeedRankingDao.kt
│       └── SpeedRankingEntryEntity.kt
└── ui/
    ├── GugudanApp.kt              # root stateful composable plus private stateless screens
    ├── GugudanViewModel.kt        # game flow, timers, stopwatch, record wiring
    └── theme/Theme.kt             # colour tokens and Material 3 colorScheme

app/schemas/me.blog.korn123.gugudan.data.local.GugudanDatabase/
├── 1.json   # version 1 · wrong_answers
├── 2.json   # version 2 · table_mastery added
├── 3.json   # version 3 · hall_of_fame_entries added
└── 4.json   # version 4 · speed_ranking_entries added
```

## 5. Layer rules

| Layer | Responsibility | May reference | Must not |
| --- | --- | --- | --- |
| `model` | Pure immutable data, domain constants, screen state | Kotlin standard library | `android.*`, `androidx.*`, other layers |
| `domain` | Game, review, scoring, and ranking rules (pure functions) | `model`, `kotlin.random.Random` | `android.*`, Room, Compose, `data`, `ui` |
| `data` | Room entities, DAOs, database, repository implementations, Entity↔Model mapping, device I/O | `model`, `domain` constants, Room·Coroutines·Flow | Compose, `ui` |
| `ui` | Compose screens, ViewModel, theme | `model`, `domain`, repository interfaces | DAOs and entities directly |

```text
ui     →  model, domain, data (repository interfaces)
data   →  model, domain
domain →  model
model  →  (nothing)
```

- Values crossing layers are always `model` types, and Entity→Model mapping happens in `data`.
- The command below finds any Android import in `model`·`domain`. Its output must be empty.

```bash
grep -rn "import android\|import androidx" \
  app/src/main/java/me/blog/korn123/gugudan/model \
  app/src/main/java/me/blog/korn123/gugudan/domain
```

## 6. State management and navigation

- `GugudanViewModel._uiState` is the only source of truth for game progress. Combo, score, question index, and timers are never kept separately inside composables.
- `MainActivity` subscribes with `collectAsStateWithLifecycle()` and passes state and callbacks to `GugudanApp` (stateful). The screen composables (`HomeScreen`, `TableScreen`, `WrongAnswerScreen`, `HallOfFameScreen`, `PlayScreen`, `ResultScreen`) are all `private` and stateless.
- Screens are identified by the `sealed interface Screen` in `model/GugudanModels.kt` (`Home`, `Table`, `WrongAnswers`, `HallOfFame`, `Play`, `Result`), and `GugudanApp` branches with `when (state.screen)`. Navigation Compose is not used.
- Timers and delayed transitions belong to the ViewModel's `timerJob`·`advanceJob`, and system back is handled in one place, the `BackHandler` in `GugudanApp`: during focused wrong-answer practice it returns to the notebook, otherwise it returns home.
- Only transient UI state that need not be stored (for example whether the clear-records confirmation dialog is showing) uses `remember { mutableStateOf(...) }`.

## 7. Manual dependency injection

```kotlin
class GugudanApplication : Application() {
    val wrongAnswerRepository: WrongAnswerRepository by lazy {
        DefaultWrongAnswerRepository(GugudanDatabase.getInstance(this).wrongAnswerDao())
    }
}

class GugudanViewModel @JvmOverloads constructor(
    application: Application,
    private val wrongAnswerRepository: WrongAnswerRepository = application.defaultWrongAnswerRepository(),
) : AndroidViewModel(application)
```

- `GugudanApplication` builds the wrong-answer, table-mastery, Hall of Fame, and fastest-time repositories, the feedback settings repository and player, and the monotonic clock from the Room DB.
- The ViewModel takes dependencies through constructor injection with default arguments; `@JvmOverloads` lets `by viewModels()` in `MainActivity` construct it without arguments.
- Eight legacy `private fun Application.default*()` fallbacks remain for compatibility. New dependencies go on `GugudanApplication` as properties rather than adding more fallbacks.

## 8. Room DB schema (v1 → v4)

`@Database(exportSchema = true)` plus `ksp { arg("room.schemaLocation", "$projectDir/schemas") }` exports the schema into `app/schemas/`. The database file is `gugudan.db` and is opened only through the `GugudanDatabase.getInstance(context)` singleton (`@Volatile` + `synchronized`).

| DB version | Table added | Migration | Schema file | Release |
| --- | --- | --- | --- | --- |
| 1 | `wrong_answers` | (initial) | `1.json` | v0.2.0 |
| 2 | `table_mastery` | `MIGRATION_1_2` | `2.json` | v0.3.0 |
| 3 | `hall_of_fame_entries` | `MIGRATION_2_3` | `3.json` | v0.7.0 |
| 4 | `speed_ranking_entries` | `MIGRATION_3_4` | `4.json` | v0.8.0 |

- Each migration only creates the new table with `CREATE TABLE IF NOT EXISTS`; rows of existing tables are left untouched.
- `fallbackToDestructiveMigration()` is never used, because it would wipe the user's wrong-answer notebook.
- Changing the schema means, in one PR: ① edit the entity ② bump `version` ③ write and register the `Migration` ④ commit the new `N+1.json` ⑤ add a Robolectric migration test.

### `wrong_answers` — wrong-answer notebook

| Column | Type | Description |
| --- | --- | --- |
| `left` | INTEGER | Left operand (table). **Composite primary key 1** |
| `right` | INTEGER | Multiplier. **Composite primary key 2** |
| `wrong_count` | INTEGER | Accumulated miss count |
| `review_correct_streak` | INTEGER | Consecutive correct answers in review |
| `is_active` | INTEGER | Whether it is due for review (1 = shown in the list) |
| `last_user_answer` | INTEGER (nullable) | Most recent answer given |
| `last_wrong_at` | INTEGER | Time of the last miss |
| `updated_at` | INTEGER | Time of the last update |

- One row per problem (`left × right`). One correct answer in review (`REVIEW_CORRECT_STREAK_TO_RELEASE = 1`) sets `is_active` to 0 while the accumulated history stays.
- Queries read `is_active = 1` ordered by `wrong_count DESC, last_wrong_at DESC, left ASC, right ASC`.

### `table_mastery` — table mastery

| Column | Type | Description |
| --- | --- | --- |
| `dan` | INTEGER | Table (2–9). **Primary key** |
| `best_accuracy` | INTEGER | Best accuracy (%) |
| `best_stars` | INTEGER | Best stars (0–3) |
| `attempt_count` | INTEGER | Completed practice runs |
| `last_played_at` | INTEGER | Time of the last practice |

- `best_accuracy`·`best_stars` keep only the highest values, so a worse run never lowers them.

### `hall_of_fame_entries` — 60-second time-attack top 10

| Column | Type | Description |
| --- | --- | --- |
| `id` | INTEGER | Auto-increment primary key |
| `nickname` | TEXT | Registered nickname (up to 12 characters) |
| `score` | INTEGER | Score |
| `accuracy` | INTEGER | Accuracy (%) |
| `max_combo` | INTEGER | Max combo |
| `achieved_at` | INTEGER | Achievement time |
| `table_scope` | TEXT | Practice range (`BASIC` / `EXTENDED`) |
| `input_mode` | TEXT | Answer input (`MULTIPLE_CHOICE` (2×2) / `GRID_3X3` / `GRID_4X4` / `KEYPAD`) |

- Only the top 10 are kept per `(table_scope, input_mode)` combination (`insertAndTrim`).
- Ordering: `score DESC, accuracy DESC, max_combo DESC, achieved_at ASC, id ASC`.
- Clearing (`clear`) removes one combination only and leaves the other combinations, the notebook, and the stars alone.

### `speed_ranking_entries` — fastest 10-question top 10

| Column | Type | Description |
| --- | --- | --- |
| `id` | INTEGER | Auto-increment primary key |
| `nickname` | TEXT | Registered nickname |
| `elapsed_ms` | INTEGER | Elapsed time (milliseconds) |
| `game_mode` | TEXT | Mode of that run (`STAGE_PRACTICE` / `RANDOM_QUIZ`) |
| `achieved_at` | INTEGER | Achievement time |
| `table_scope` | TEXT | Practice range |
| `input_mode` | TEXT | Answer input |

- Only the top 10 are kept per `(table_scope, input_mode)` combination.
- Ordering: `elapsed_ms ASC, achieved_at ASC, id ASC`.
- Only runs with all 10 questions correct can be registered.

### DAO rules

- DAOs are **`abstract class`** (not `interface`), so test fakes can inherit the `@Transaction open suspend fun` default implementations.
- Reads are `Flow<T>` (observed) or `suspend` (one-shot); writes are `suspend`. The app code never uses `allowMainThreadQueries()` (only tests do).
- Keeping the top 10 (`insert` + `trim`) runs inside one `@Transaction`.

## 9. SharedPreferences

| Key | Stored value | Written by |
| --- | --- | --- |
| `best_time_attack_score` | Best time-attack score | `GugudanViewModel` |
| `feedback_sound_enabled` | Whether sound is on (default true) | `DefaultFeedbackSettingsRepository` |
| `feedback_vibration_enabled` | Whether vibration is on (default true) | `DefaultFeedbackSettingsRepository` |
| `hall_of_fame_nickname` | Last registered nickname | `DefaultHallOfFameNicknameRepository` |

The file is a single `gugudan_prefs`, and key strings live only in `companion object` constants on the writing side.

## 10. Sound and vibration

- Feedback kinds are managed as `FeedbackCue` (`CORRECT`·`WRONG`·`COMBO`·`GAME_OVER`·`NEW_RECORD`), and which cue to emit is decided by pure functions in `domain/FeedbackRules.kt`. The combo milestone interval is `COMBO_MILESTONE_STEP = 5`.
- `FeedbackRules.plan(cue, settings)` turns the settings into a playback plan, and `FeedbackPlayer.play(plan)` plays exactly that plan. With both toggles off, `plan` is `null`.
- Sound effects are five 16-bit PCM mono 22050 Hz WAV files synthesized inside the app (`sfx_correct.wav`, `sfx_wrong.wav`, `sfx_combo.wav`, `sfx_game_over.wav`, `sfx_new_record.wav`) played through `SoundPool`.
- Vibration uses only `VibrationEffect.createWaveform`, available from `minSdk 26`, and keeps the `VIBRATE` permission.
- Every playback path is wrapped in `runCatching`, so a missing device or a failed playback never interrupts the game. `FeedbackPlayer` is released in `ViewModel.onCleared()`.

## 11. Strings and localisation

- On-screen text comes in two matching sets, `res/values/strings.xml` (Korean) and `res/values-en/strings.xml` (English), with the same number of `<string>`·`<plurals>` entries and the same format arguments (123 `<string>` entries each as of 2026-12-27).
- All on-screen text lives in resources; `ui/` hardcodes no strings. Counts use `pluralStringResource()`, and dates use a device-locale formatter.
- `model`·`domain`·the ViewModel carry no on-screen text; they only pass the condition that chooses wording.

## 12. Test strategy

All tests live in `app/src/test` (JVM); there is no `app/src/androidTest` source set and no Compose UI test. As of 2026-12-27 there are **26 test classes across 25 files plus 4 in-memory fake DAOs, with 147 `@Test` methods**.

| Target | Approach | Representative files |
| --- | --- | --- |
| `model`·`domain` | Plain JUnit, runs in seconds without Android | `GugudanEngineTest`, `MultiplicationTableTest`, `TableScopeTest`, `InputModeTest`, `TableMasteryRulesTest`, `HallOfFameRulesTest`, `SpeedRankingRulesTest`, `SpeedStopwatchTest`, `WrongAnswerReviewTest`, `FeedbackRulesTest` |
| `data` (DAO transactions and repository mapping) | In-memory fake DAOs, rules checked without SQL | `WrongAnswerDaoTest`, `HallOfFameRepositoryTest`, `SpeedRankingRepositoryTest`, `TableMasteryRepositoryTest` |
| `data/local` (real SQL and persistence) | Robolectric with in-memory Room | `WrongAnswerRoomTest`, `TableMasteryRoomTest`, `HallOfFameRoomTest`, `SpeedRankingRoomTest`, `GugudanDatabaseMigrationTest` |
| `data/feedback` and settings persistence | Robolectric with real `SharedPreferences` | `FeedbackSettingsRepositoryTest`, `HallOfFameNicknameRepositoryTest` |
| `ui` state transitions | Extracted into `model` extension functions instead of composables | `MultiplicationTableTest`, `WrongAnswerReviewTest`, `TableMasterySessionTest`, `SpeedRankingSessionTest`, `HallOfFameSessionTest` |

- Randomised logic takes an injected `Random(seed)` so it can be reproduced (`GugudanEngine.generateQuestion(random = Random(42))`).
- Time-dependent logic swaps `ElapsedTimeSource` for a fake clock; tests never call `SystemClock` directly.
- Three migration tests cover the 1→2, 2→3, and 3→4 paths.

```bash
./gradlew testDebugUnitTest        # all unit tests
./gradlew testDebugUnitTest assembleDebug   # minimum check before a PR
```

## 13. Build and CI

- JDK 17 and Android SDK platform 37 are required. Because `compileSdk` is 37, a missing platform fails the build first.
- Release signing turns on only when all of `ANDROID_KEYSTORE_PATH`·`ANDROID_KEYSTORE_PASSWORD`·`ANDROID_KEY_ALIAS`·`ANDROID_KEY_PASSWORD` are set; otherwise an unsigned APK is produced, which is expected.
- `.github/workflows/gugudan-release-apk.yml` runs on a `v*` tag push (or manually), sets up JDK 17 and SDK 37, runs `./gradlew testDebugUnitTest assembleRelease`, verifies the signature with `apksigner`, and attaches `app-release.apk` to the GitHub Release. The required secrets are `KEYSTORE_BASE64`·`KEYSTORE_PASSWORD`·`KEY_ALIAS`·`KEY_PASSWORD`.
- The tag name minus `v` becomes the `versionName` (`v0.12.0` → `0.12.0`).

## 14. What this repository does not have

The following are absent from the current code and dependencies. Do not describe them as present.

- Hilt / Dagger (DI is manual)
- Navigation Compose / type-safe routes (navigation is `Screen` + `when`)
- A UseCase class layer (rules are `object`s and top-level functions)
- Retrofit/OkHttp or any network, DataStore, WorkManager
- Multi-module build, `app/src/androidTest`, `@Preview` functions
