**English** | [한국어](game-guide.ko.md) | [README](../README.md)

# Game Guide

This page walks through what the app does and how, in the same order as the screens. The calculation rules for scores, stars, and rankings live in [Scoring, Stars & Ranking](scoring-stars-and-ranking.en.md).

## 1. Practice range

On the home screen, pick one of two options under `Practice range`. Changing the range at once changes the table chips on the home screen, the times table, and the questions drawn by table practice, random quiz, and the 60-second time attack.

| Range | Tables | Multipliers | Largest possible answer |
| --- | --- | --- | --- |
| `2~9` (basic) | 2–9 | ×1\~×9 | `9 × 9 = 81` |
| `10~19` (extended) | 10–19 | ×1\~×19 | `19 × 19 = 361` |

- Switching the range starts with every table of that range selected; if the table you were viewing in the times table is not in the new range, the view moves to the first table of that range.
- Table mastery stars cover the 2–9 tables only, so extended-range practice earns no stars. In the extended range the table chips show table names without stars.

## 2. Answer input

Pick the mode for the next game with the 2-column × 2-row `Answer input` buttons on the home screen (a mini grid icon plus label for the three grid modes, label only for `Keypad`). Practice started from the times table follows the same setting.

| Mode | Screen | Input | Notes |
| --- | --- | --- | --- |
| `2×2` | A 2×2 grid of four buttons | Tap one choice | Four different choices including the correct answer. Distractors come from easily confused values such as the answer ±1, ±2, ±10 and the product of a neighboring table. |
| `3×3` | A 3×3 grid of nine buttons | Tap one choice | One correct answer and eight unique wrong answers, freshly shuffled for every question. |
| `4×4` | A 4×4 grid of sixteen buttons | Tap one choice | One correct answer and fifteen unique wrong answers, freshly shuffled for every question. All sixteen cells change to new numbers after each correct answer. |
| `Keypad` | Digits 0–9 plus delete (⌫) and OK | Type digits, then `OK` | Up to three digits (enough for `19 × 19 = 361`). The digits entered are graded as they are. |

- In the 10–19 range, `2×2`, `3×3`, and `4×4` build their choices the same way even though the answer can reach `361`. No two choices are the same number, and exactly one of them is the correct answer.
- When the usual candidates run short for a larger grid, the remaining wrong answers are filled with nearby positive integers so no duplicates appear.
- On the number pad a leading `0` cannot be entered, and no more than three digits are accepted.
- While the grading feedback is on screen, neither choices nor keypad accept input (to prevent double submission).

## 3. Game modes

| Mode | Questions | Questions drawn from | Notes |
| --- | --- | --- | --- |
| Table practice | 10 | The selected tables (several at once allowed) | At least one table always stays selected. `Select all` picks every table in the range in one tap. |
| Random quiz | 10 | The whole selected range, at random | A different order every round. |
| 60-second time attack | 60-second limit | The whole selected range, at random, back to back | The time badge turns red once 10 seconds or less remain. |
| Focused wrong-answer practice | Up to 10 | Active wrong answers, shuffled without duplicates | A correct answer removes that question from the notebook. |

- Table practice and the random quiz move to the result screen automatically after all 10 questions. The time attack moves there when the 60 seconds end.
- The same question is not repeated back to back: when more than one question is possible, the previous one is redrawn.
- The best time-attack score is shown on the home screen card, and beating it changes the result screen title to `New record!`.

## 4. Times table (study chart)

The `Times table` card on the home screen opens the tables of the practice range chosen there, showing every expression and answer on one screen.

- The 2–9 tables show `N × 1` to `N × 9`; the 10–19 tables show `N × 1` to `N × 19`.
- Tapping an expression highlights that row.
- The `Practice this table` button below starts 10 questions for that table with the answer-input mode you already chose.

### 2–9 tables

| × | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| ×1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 |
| ×2 | 4 | 6 | 8 | 10 | 12 | 14 | 16 | 18 |
| ×3 | 6 | 9 | 12 | 15 | 18 | 21 | 24 | 27 |
| ×4 | 8 | 12 | 16 | 20 | 24 | 28 | 32 | 36 |
| ×5 | 10 | 15 | 20 | 25 | 30 | 35 | 40 | 45 |
| ×6 | 12 | 18 | 24 | 30 | 36 | 42 | 48 | 54 |
| ×7 | 14 | 21 | 28 | 35 | 42 | 49 | 56 | 63 |
| ×8 | 16 | 24 | 32 | 40 | 48 | 56 | 64 | 72 |
| ×9 | 18 | 27 | 36 | 45 | 54 | 63 | 72 | 81 |

### Extended-range example: the 19 table

In the extended range the multiplier runs to ×19. Below is the largest table, 19.

| × | 19 table |
| --- | --- |
| ×1 | 19 |
| ×2 | 38 |
| ×3 | 57 |
| ×4 | 76 |
| ×5 | 95 |
| ×6 | 114 |
| ×7 | 133 |
| ×8 | 152 |
| ×9 | 171 |
| ×10 | 190 |
| ×11 | 209 |
| ×12 | 228 |
| ×13 | 247 |
| ×14 | 266 |
| ×15 | 285 |
| ×16 | 304 |
| ×17 | 323 |
| ×18 | 342 |
| ×19 | 361 |

## 5. How a round runs

1. On the home screen choose `Practice range` → `tables` → `Answer input` → `Game mode`, then press `Start`.
2. The top of the play screen shows score, combo, and progress (or time left in the time attack); 10-question modes also show elapsed time.
3. Submitting an answer shows grading feedback. Choices and the banner turn green when correct and red when wrong, and a miss reveals the correct answer.
4. The wait before the next question is `0.32` seconds after a correct answer and `0.7` seconds after a miss.
5. After the last question the result screen shows score, correct count, accuracy, and max combo. Missed questions are collected under `Review these` as `7 × 4 = 28` with `Your answer: 27`.
6. `Play again` starts a new game with the same settings; `Back to home` returns to the setup screen.

## 6. Screen by screen

| Screen | Contents |
| --- | --- |
| Home | Practice range, table chips (with earned stars for 2–9, overall `N / 24` and a progress bar), answer input, game mode, best time-attack score, wrong-answer card, Hall of Fame card, times-table card, sound and vibration toggles |
| Times table | Every expression and answer of the chosen table, row highlight, `Practice this table` |
| Play | Score, combo, progress (or time left), elapsed time, the question, choices or keypad, correct/wrong feedback banner, sound and vibration toggles at the top |
| Result | Score, correct count, accuracy, max combo card; an encouraging message by accuracy (100% · 80% or more · otherwise); review list; table mastery card; Hall of Fame entry card; fastest-time card |
| Wrong answers | The review list, per-entry `Mark as reviewed`, `Clear all`, `Start wrong-answer practice` |
| Hall of Fame | `60s Time Attack`/`Fastest 10` board tabs, `2~9`/`10~19` and `2×2`/`3×3`/`4×4`/`Keypad` filters, the top 10 list, clearing records |

## 7. Wrong-answer notebook and focused practice

- Questions missed in table practice, the random quiz, or the time attack are stored in the on-device Room DB (the `wrong_answers` table of `gugudan.db`), so they survive closing and reopening the app.
- Missing the same question again updates the accumulated miss count, the most recent answer, and the last-missed time, and puts it back on the active list.
- The wrong-answer card on the home screen shows how many answers are waiting as `N`, and `Nothing to review right now` when there are none.
- The notebook screen lists questions most-missed first (then most recently missed) and shows each expression and answer, `Missed N times`, the most recent answer, and the last-missed date.
- Each entry can be `Mark as reviewed` to remove it from the list, and `Clear all` empties the list only after a confirmation dialog. The accumulated miss history stays.
- `Start wrong-answer practice` draws up to 10 questions from the active answers, shuffled without duplicates. A correct answer clears that question; a miss adds to its count again. When it ends, `Wrong-answer practice result` shows the score and accuracy, with paths on to `Wrong answers` or `Practice again`.

## 8. Table mastery stars in the UI

- The 2–9 table chips on the home screen show the stars earned for that table, and beneath the chips the stars collected across all 2–9 tables (`N / 24`) with a progress bar.
- Finishing a single-table practice of 10 questions adds a `Table N mastered` card to the result screen, showing this run's accuracy, the best accuracy, whether a new best was set, and the star total.
- Practice with several tables selected, the random quiz, the 60-second time attack, and focused wrong-answer practice cannot be scored per table and do not affect stars.
- The star criteria and the best-record rule are in [Scoring, Stars & Ranking](scoring-stars-and-ranking.en.md).

## 9. Sound and vibration

- A short synthesized cue and a vibration play on correct answers, misses, every 5-combo milestone (5, 10, 15…), and at game over or a new record.
- The speaker and vibration icons beside the home screen title and at the top of the play screen switch sound and vibration off and on separately. Both are on by default.
- The settings are stored in `SharedPreferences` (`gugudan_prefs` / `feedback_sound_enabled`·`feedback_vibration_enabled`) and survive a restart. With both off, nothing plays.
- Sound effects are 16-bit WAV files synthesized inside the app (`res/raw/sfx_*.wav`) played through `SoundPool`, and vibration uses a `VibrationEffect` waveform. If a device lacks the hardware or playback fails, the game carries on.

## 10. Language and back navigation

- On-screen text is kept in two matching sets, `res/values/strings.xml` (Korean) and `res/values-en/strings.xml` (English), and follows the device language.
- System back is handled in one place for the whole app. On the home screen the app closes; elsewhere it returns home, and during focused wrong-answer practice it returns to the notebook.
