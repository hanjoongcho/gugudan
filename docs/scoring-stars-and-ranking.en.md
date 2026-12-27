**English** | [한국어](scoring-stars-and-ranking.ko.md) | [README](../README.md)

# Scoring, Stars & Ranking

Every number on this page was verified against the actual constants and formulas in `origin/main`. The files that define each rule are collected under [Where the rules live](#where-the-rules-live) at the bottom.

## 1. Score and combo

A correct answer is worth **10 base points plus a combo bonus**. The bonus is `(combo - 1) × 2` points, capped at **+10** (combo 6 and above), so a question is worth at most **20 points**.

| Consecutive-correct combo | Points earned |
| --- | --- |
| 1 | 10 |
| 2 | 12 |
| 3 | 14 |
| 4 | 16 |
| 5 | 18 |
| 6 | 20 |
| 7 or more | 20 (bonus cap) |

- A miss earns nothing and resets the combo to 0.
- Answering all 10 questions correctly while keeping the combo going gives `10 + 12 + 14 + 16 + 18 + 20 × 5 =` **at most 170 points**.
- The 60-second time attack keeps scoring with the same formula for 60 seconds. There is no question limit, so it has no theoretical ceiling; only the best score is stored in `SharedPreferences` (`gugudan_prefs` / `best_time_attack_score`).

## 2. Accuracy

- Accuracy (%) is `correct answers ÷ questions answered × 100`, truncated to a whole number. With nothing answered it is 0.
- The encouraging message on the result screen follows accuracy: 100% / 80% or more / otherwise.

## 3. Table mastery stars

Finish a single-table practice of 10 questions and earn that table's stars by accuracy.

| Stars | Condition |
| --- | --- |
| ★★★ | 100% accuracy |
| ★★☆ | 80% or more and below 100% |
| ★☆☆ | Practice finished but accuracy below 80% |

- **Runs that earn stars** — game mode `table practice`, exactly one table selected, all 10 questions answered, and that table in 2–9.
- **Runs that do not** — practice with several tables, the random quiz, the 60-second time attack, and focused wrong-answer practice. Extended 10–19 practice is not eligible either (the range was extended without a schema change).
- **Only the best record stays** — the `table_mastery` table holds one row per table (`dan`), and `best_accuracy` and `best_stars` keep the highest values. A worse run never lowers the stars or best accuracy; it only adds to the attempt count (`attempt_count`).
- **Stars collected** — 8 tables in 2–9 × up to 3 stars = **24**. The home screen shows `N / 24` with a progress bar.

## 4. 60-second time-attack Hall of Fame

### Entry conditions

- The entry card appears on the result screen when the mode is `60-second time attack`, the run is not focused wrong-answer practice, and the **score is above 0**.
- A round can be registered **once**. After registering, that round's card does not come back.
- A nickname is **up to 12 characters**; leading and trailing spaces are trimmed, runs of spaces collapse to one, and the result is cut to 12 characters. If nothing is left, the entry cannot be registered.
- The last nickname registered is stored in `SharedPreferences` (`gugudan_prefs` / `hall_of_fame_nickname`) and filled in next time. The fastest 10-question ranking shares the same nickname.

### Combinations and ordering

| Item | Rule |
| --- | --- |
| Boards | Practice range (`2~9` / `10~19`) × answer input (`2×2` / `3×3` / `4×4` / `Keypad`) = **8 combinations** |
| Records kept | **Top 10** per combination. From 11th place nothing is stored. |
| Sort 1 | Higher score first |
| Sort 2 | Higher accuracy first (on a tie) |
| Sort 3 | Higher max combo first (on a tie) |
| Sort 4 | Earlier achievement time first, then lower stored id |

- The app's ranking (`HallOfFameRules`) uses the same order as the DB query's `ORDER BY score DESC, accuracy DESC, max_combo DESC, achieved_at ASC, id ASC`.
- Existing `4 choices` (`MULTIPLE_CHOICE`) and `number pad` (`KEYPAD`) records keep their `input_mode` names and are listed as they are on the `2×2` and `Keypad` boards.
- Inserting a record and deleting rows pushed out of the top 10 happen in one transaction (`insertAndTrim`).
- The registration result reports the rank; a score outside the top 10 is answered with the score and that fact only.
- On the Hall of Fame screen each record shows **rank, nickname, score, accuracy, max combo, and achievement date** (device locale), with an empty-state card when nothing is recorded.

### Clearing

- `Clear all records` asks for confirmation and then clears **only the top 10 of the board and combination currently selected**.
- The wrong-answer notebook, table mastery stars, and the other combinations' records stay.

## 5. Fastest 10-question ranking

### Scope and gate

- **Timed runs** — table practice and the random quiz (10 questions) only. The 60-second time attack and focused wrong-answer practice are not timed.
- **Entry gate** — a run can be registered only when **all 10 questions are correct (10/10)**. This keeps fast runs from cutting corners with wrong answers. With any miss the result screen still shows this run's time, with a note that all 10 must be correct to register it.

### How time is measured

- The clock runs from **the moment the first question appears to the moment the tenth answer is submitted**. The feedback wait after the last answer and the transition to the result screen are not counted.
- It uses a **monotonic clock** (time since boot, `SystemClock.elapsedRealtime()`) so changing the device time never skews a record.
- The play screen shows it from `0.0s` in **0.1-second steps**; the stored and displayed value is the millisecond time rounded to one decimal (for example `12.4s`).

### Combinations and ordering

| Item | Rule |
| --- | --- |
| Boards | Practice range (`2~9` / `10~19`) × answer input (`2×2` / `3×3` / `4×4` / `Keypad`) = **8 combinations** |
| Records kept | **Top 10** per combination. From 11th place nothing is stored. |
| Sort 1 | Shorter elapsed time first |
| Sort 2 | On a tie, earlier achievement time first, then lower stored id |
| Extra stored value | The run's game mode (`table practice` / `random quiz`) |

- The app's ranking (`SpeedRankingRules`) uses the same order as the DB query's `ORDER BY elapsed_ms ASC, achieved_at ASC, id ASC`.
- A registered run that lands at **#1** also shows the `New fastest record!` badge; a time outside the top 10 is answered with that fact only.
- Choosing the `Fastest 10` tab on the Hall of Fame screen shows **rank, nickname, mode, achievement date, and elapsed time**.

## 6. The two rankings side by side

| | 60-second time-attack Hall of Fame | Fastest 10-question ranking |
| --- | --- | --- |
| Measured value | Score accumulated over 60 seconds | Time taken to answer 10 questions correctly |
| Entry condition | Score > 0 (time-attack result screen, once per round) | All 10 questions correct (10/10) |
| Ordering | Score↓ → accuracy↓ → max combo↓ → earlier achievement | Shorter time↑ → earlier achievement |
| Combinations | Range × answer input, 4 boards | Range × answer input, 4 boards |
| Records kept | Top 10 per combination | Top 10 per combination |
| Table | `hall_of_fame_entries` | `speed_ranking_entries` |
| Where to view | Hall of Fame, `60s Time Attack` tab | Hall of Fame, `Fastest 10` tab |

## 7. Where records are stored

| Record | Storage |
| --- | --- |
| Best time-attack score | `SharedPreferences` `gugudan_prefs` / `best_time_attack_score` |
| Last registered nickname | `SharedPreferences` `gugudan_prefs` / `hall_of_fame_nickname` |
| Sound and vibration settings | `SharedPreferences` `gugudan_prefs` / `feedback_sound_enabled`·`feedback_vibration_enabled` |
| Wrong-answer notebook | Room `gugudan.db` / `wrong_answers` |
| Table mastery stars and best accuracy | Room `gugudan.db` / `table_mastery` |
| 60-second time-attack top 10 | Room `gugudan.db` / `hall_of_fame_entries` |
| Fastest 10-question top 10 | Room `gugudan.db` / `speed_ranking_entries` |

## Where the rules live

| Rule | File | Constants and functions |
| --- | --- | --- |
| Score and combo bonus | `domain/GugudanEngine.kt` | `calculatePoints()` (base 10, bonus cap of 5 steps × 2 points) |
| Star criteria and best-record retention | `domain/TableMasteryRules.kt` | `THREE_STAR_ACCURACY = 100`, `TWO_STAR_ACCURACY = 80`, `MAX_STARS_PER_TABLE = 3`, `evaluate()` |
| Hall of Fame ordering, top 10, nickname | `domain/HallOfFameRules.kt` | `TOP_SIZE = 10`, `NICKNAME_MAX_LENGTH = 12`, `normalizeNickname()`, `rankingOrder()` |
| Fastest-time gate, ordering, formatting | `domain/SpeedRankingRules.kt` | `isEligible()`, `formatSeconds()`, `rankingOrder()` |
| Elapsed-time measurement | `domain/SpeedStopwatch.kt` | stopwatch over `ElapsedTimeSource` |
| Accuracy calculation | `model/GugudanModels.kt` | `GugudanUiState.accuracyPercent` |
| Which runs earn stars | `model/GugudanModels.kt` | `completedPracticeDan()` |
| DB ranking queries | `data/local/HallOfFameDao.kt`, `data/local/SpeedRankingDao.kt` | `ORDER BY` clauses, `insertAndTrim()` |
