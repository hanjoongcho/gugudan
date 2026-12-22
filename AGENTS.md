# AGENTS.md

이 저장소에서 코드를 고치는 **AI 코딩 에이전트**(Claude Code, Codex, Gemini CLI, Cursor 등)가 따르는 규칙입니다.
사람을 위한 소개·설치·빌드 안내는 [README.md](./README.md)에, 사용법과 규칙·구조 설명은 [위키](https://github.com/hanjoongcho/gugudan/wiki)에 있고, 이 문서는 "어디에 무엇을 어떤 규칙으로 넣을지"만 다룹니다.

문서와 실제 코드가 어긋나는 항목은 **현재 상태**로 표시했습니다. 표시가 없으면 지금 코드가 이미 그렇게 되어 있는 규칙입니다.
규칙을 바꾸고 싶으면 코드를 고치는 PR과 규칙을 고치는 변경을 같은 PR에 섞지 말고, PR 설명에 근거를 적어 주세요.

---

## 0. 작업 전 30초 체크

1. `README.md`의 `주요 기능` · `기술 스택` · `프로젝트 구조`를 먼저 읽고 이 앱이 무엇을 하는지 확인합니다.
2. 기준 브랜치는 `main`입니다. `git fetch origin` 후 `origin/main`에서 새 브랜치를 땁니다.
3. 손대기 전에 `./gradlew testDebugUnitTest`로 기준선이 통과하는지 확인합니다. 빨간 상태에서 시작하면 내 변경 때문인지 구분할 수 없습니다.
4. 요청 범위를 넘는 리팩터링·의존성 추가·버전업은 하지 않습니다. 필요해 보이면 PR 설명에 제안으로 적고 이번 변경에는 넣지 않습니다.

---

## 1. 프로젝트 개요 & 기술 스택

2단~9단과 확장 도전 범위 10~19단을 연습하는 오프라인 안드로이드 구구단 게임입니다. 단별 연습·랜덤 퀴즈·60초 타임어택 세 가지 게임 모드와 4지선다·직접 입력 두 가지 입력 방식을 제공하고, 틀린 문제는 Room DB에 남겨 오답 노트로 다시 풉니다. 서버·계정·네트워크가 없고 모든 상태가 기기 안에 있습니다.

| 항목 | 실제 값 | 근거 파일 |
| --- | --- | --- |
| 언어 | Kotlin 2.4.21 | `gradle/libs.versions.toml` |
| UI | Jetpack Compose (Compose BOM `2026.09.00`), Material 3 `1.4.0`, `material-icons-extended` `1.7.8` | `gradle/libs.versions.toml` |
| AndroidX | `core-ktx` 1.16.0, `activity-compose` 1.13.0, `lifecycle-*` 2.11.0 (`runtime-ktx` · `viewmodel-compose` · `runtime-compose`) | `gradle/libs.versions.toml` |
| 아키텍처 | MVVM — `AndroidViewModel` + `StateFlow<GugudanUiState>` 단방향 데이터 흐름, 단일 모듈 `:app` | `app/src/main/java/me/blog/korn123/gugudan/ui/GugudanViewModel.kt` |
| 빌드 | Android Gradle Plugin 9.4.1, Gradle 9.6.0, JDK 17 (`sourceCompatibility`/`targetCompatibility` 17) | `gradle/wrapper/gradle-wrapper.properties`, `app/build.gradle.kts` |
| SDK | `compileSdk` 37 / `targetSdk` 37 / `minSdk` 26 | `app/build.gradle.kts` |
| 네임스페이스 | `me.blog.korn123.gugudan` (`applicationId` 동일) | `app/build.gradle.kts` |
| 버전 | `versionCode` 10 / `versionName` v0.9.0 (기본값, `-PversionCode` / `-PversionName`으로 덮어씀) | `app/build.gradle.kts` |
| 데이터 | Room 2.8.5 (`room-runtime` · `room-ktx` · `room-compiler`) + KSP 2.3.15, DB `gugudan.db`, 테이블 `wrong_answers` · `table_mastery` · `hall_of_fame_entries` · `speed_ranking_entries` (DB 버전 4, `MIGRATION_1_2` · `MIGRATION_2_3` · `MIGRATION_3_4`) | `app/build.gradle.kts`, `app/src/main/java/me/blog/korn123/gugudan/data/local/GugudanDatabase.kt` |
| 설정 저장 | `SharedPreferences` (`gugudan_prefs` / `best_time_attack_score`, `feedback_sound_enabled`, `feedback_vibration_enabled`, `hall_of_fame_nickname`) | `GugudanViewModel.kt`, `data/feedback/FeedbackSettingsRepository.kt`, `data/HallOfFameNicknameRepository.kt` |
| 피드백 | `SoundPool`로 `res/raw/sfx_*.wav`(직접 합성한 16-bit PCM) 재생 + `VibrationEffect` 파형 진동, `VIBRATE` 권한 | `data/feedback/FeedbackPlayer.kt`, `AndroidManifest.xml` |
| 테스트 | JUnit 4.13.2, Robolectric 4.18.1, `androidx.test:core` 1.7.0 — 모두 `app/src/test`(JVM) | `gradle/libs.versions.toml` |
| CI | GitHub Actions — `v*` 태그 푸시 시 `./gradlew testDebugUnitTest assembleRelease` 후 서명 APK를 Release에 첨부 | `.github/workflows/gugudan-release-apk.yml` |
| 라이선스 | GPL-3.0 | `LICENSE` |

### 이 저장소에 **없는** 것

아래 기술은 현재 코드·의존성에 존재하지 않습니다. "있는 것처럼" 쓰거나 설명하지 마세요.

- Hilt / Dagger — DI는 `GugudanApplication` 기반 **수동 DI**입니다.
- Navigation Compose / Type-safe routes — 화면 전환은 `model/Screen` sealed interface + `when` 분기입니다.
- UseCase 클래스 계층 — 도메인 규칙은 `object`/top-level 함수와 상태 확장 함수로 표현합니다.
- Retrofit·OkHttp 등 네트워크, DataStore, WorkManager, 멀티모듈, `app/src/androidTest` 소스셋, `@Preview` 함수.

---

## 2. 패키지 구조

```text
app/src/main/java/me/blog/korn123/gugudan/
├── GugudanApplication.kt          # 수동 DI 진입점 (Room DB → Repository 생성)
├── MainActivity.kt                # Compose 진입점, ViewModel 연결
├── model/                         # 순수 Kotlin 데이터 모델 · 상수 · 화면 상태
│   ├── GugudanModels.kt           # TABLE_RANGE·EXTENDED_TABLE_RANGE·TableScope, MULTIPLIER_RANGE,
│   │                              #   KEYPAD_MAX_DIGITS, GameMode, InputMode,
│   │                              #   Question, AnswerRecord, MultiplicationRow, Screen,
│   │                              #   FeedbackState, GugudanUiState, startPracticeForDan, startReviewSession,
│   │                              #   completedPracticeDan
│   ├── TableMastery.kt            # 단별 최고 별점·정확도 모델(TableMastery, TableMasteryUpdate)
│   ├── HallOfFame.kt              # 명예의 전당 기록·조합·등록 결과(HallOfFameEntry, HallOfFameBoard, HallOfFameSubmission), 화면 보드 전환(HallOfFameBoardType)
│   ├── SpeedRanking.kt            # 최단시간 기록·조합·등록 결과(SpeedRankingEntry, SpeedRankingBoard, SpeedRankingSubmission)
│   ├── FeedbackSettings.kt        # FeedbackCue, FeedbackSettings(토글), FeedbackPlan
│   └── WrongAnswerSummary.kt      # 오답 노트 화면용 요약 모델
├── domain/                        # 순수 Kotlin 비즈니스 규칙 (Android 의존 없음)
│   ├── GugudanEngine.kt           # 문제·보기 생성(정답 최대 361), 점수 계산, DEFAULT_QUIZ_COUNT, TIME_ATTACK_SECONDS
│   ├── FeedbackRules.kt           # 정답·오답·콤보 마일스톤·신기록 피드백 판정과 설정 반영(plan)
│   ├── TableMasteryRules.kt       # 단별 별점 기준·최고 기록 갱신 규칙
│   ├── HallOfFameRules.kt         # 순위 정렬·Top 10 컷오프·순위 계산·닉네임 정규화 규칙
│   ├── SpeedRankingRules.kt       # 10/10 만점 조건·소요 시간 포맷·최단시간 정렬·Top 10 컷오프 규칙
│   ├── SpeedStopwatch.kt          # ElapsedTimeSource(단조 시계)와 한 판 소요 시간 스톱워치
│   └── WrongAnswerReview.kt       # WrongAnswerRules, buildReviewQuestions
├── data/
│   ├── WrongAnswerRepository.kt   # 인터페이스 + DefaultWrongAnswerRepository + toSummary() 매퍼
│   ├── TableMasteryRepository.kt  # 인터페이스 + DefaultTableMasteryRepository + Entity↔Model 매퍼
│   ├── HallOfFameRepository.kt    # 인터페이스 + DefaultHallOfFameRepository(등록·Top 10 조회·초기화) + Entity↔Model 매퍼
│   ├── HallOfFameNicknameRepository.kt # 최근 등록 닉네임 저장 (SharedPreferences, 타임어택·최단시간 공유)
│   ├── SpeedRankingRepository.kt  # 인터페이스 + DefaultSpeedRankingRepository(등록·Top 10 조회·초기화) + Entity↔Model 매퍼
│   ├── SystemElapsedTimeSource.kt # SystemClock.elapsedRealtime() 기반 ElapsedTimeSource 구현
│   ├── feedback/                  # 소리·진동 피드백 (모든 경로 runCatching)
│   │   ├── FeedbackPlayer.kt      # 인터페이스 + SoundHapticFeedbackPlayer (SoundPool · VibrationEffect)
│   │   └── FeedbackSettingsRepository.kt # 인터페이스 + DefaultFeedbackSettingsRepository (SharedPreferences)
│   └── local/
│       ├── GugudanDatabase.kt     # @Database(version = 4, exportSchema = true), MIGRATION_1_2·MIGRATION_2_3·MIGRATION_3_4, getInstance()
│       ├── WrongAnswerDao.kt      # abstract class DAO (Flow 조회 · suspend 쓰기 · @Transaction)
│       ├── WrongAnswerEntity.kt   # @Entity("wrong_answers"), 복합 기본키 (left, right)
│       ├── TableMasteryDao.kt     # abstract class DAO (단별 정복 기록)
│       ├── TableMasteryEntity.kt  # @Entity("table_mastery"), 기본키 dan
│       ├── HallOfFameDao.kt       # abstract class DAO (순위 조회·Top 10 유지 trim·조합별 clear)
│       ├── HallOfFameEntryEntity.kt # @Entity("hall_of_fame_entries"), 자동 증가 기본키 id
│       ├── SpeedRankingDao.kt     # abstract class DAO (최단시간 순위 조회·Top 10 유지 trim·조합별 clear)
│       └── SpeedRankingEntryEntity.kt # @Entity("speed_ranking_entries"), 자동 증가 기본키 id
└── ui/
    ├── GugudanApp.kt              # 루트 Stateful 컴포저블 + private Stateless 화면들
    ├── GugudanViewModel.kt        # 게임 진행 · 타이머 · 최고 점수 · 오답 노트 연동
    └── theme/Theme.kt             # 색 토큰 + Material 3 colorScheme

app/src/test/java/me/blog/korn123/gugudan/   # 단위 테스트 (JVM · Robolectric)
app/schemas/me.blog.korn123.gugudan.data.local.GugudanDatabase/1.json   # Room 스키마 내보내기 (버전 1)
app/schemas/me.blog.korn123.gugudan.data.local.GugudanDatabase/2.json   # Room 스키마 내보내기 (버전 2 · table_mastery 추가)
app/schemas/me.blog.korn123.gugudan.data.local.GugudanDatabase/3.json   # Room 스키마 내보내기 (버전 3 · hall_of_fame_entries 추가)
app/schemas/me.blog.korn123.gugudan.data.local.GugudanDatabase/4.json   # Room 스키마 내보내기 (버전 4 · speed_ranking_entries 추가)
```

---

## 3. 클린 아키텍처 계층과 의존성 규칙

### 3.1 계층별 책임

| 계층 | 위치 | 책임 | import 해도 되는 것 | 금지 |
| --- | --- | --- | --- | --- |
| `model` | `model/` | 순수 Kotlin 불변 데이터 모델, 도메인 상수, 화면 상태(`GugudanUiState`)·화면 식별자(`Screen`) | Kotlin 표준 라이브러리 | `android.*`, `androidx.*`, 다른 계층 전체 |
| `domain` | `domain/` | 게임 규칙·복습 규칙·점수 계산 등 순수 비즈니스 로직. 테스트만으로 검증 가능해야 함 | `model/`, Kotlin 표준 라이브러리(`kotlin.random.Random`) | `android.*`, `androidx.room.*`, Compose, `data/`, `ui/` |
| `data` | `data/`, `data/local/`, `data/feedback/` | Room Entity·DAO·Database, Repository 구현, **Entity ↔ Model 매핑**, 기기 장치(소리·진동) 재생과 설정 저장 | `model/`, `domain/`(규칙 상수), Room·Coroutines·Flow, `android.media.*`·`android.os.*` | Compose, `ui/` |
| `ui` | `ui/`, `ui/theme/` | Compose 화면, ViewModel, 테마 | `model/`, `domain/`, `data/`의 Repository 인터페이스, AndroidX Compose·Lifecycle | `data/local`의 DAO·Entity 직접 사용 (아래 예외 참고) |

`model`·`domain`은 Android 프레임워크에 의존하지 않습니다. 아래 명령의 출력이 **비어 있어야** 합니다.

```bash
grep -rn "import android\|import androidx" \
  app/src/main/java/me/blog/korn123/gugudan/model \
  app/src/main/java/me/blog/korn123/gugudan/domain
```

### 3.2 의존성 방향

```text
ui     →  model, domain, data(Repository 인터페이스)
data   →  model, domain
domain →  model
model  →  (없음)
```

- 화살표 **반대 방향 참조를 만들지 않습니다.** `model`이 `domain`을, `domain`이 `data`를, `data`가 `ui`를 알면 안 됩니다.
- 계층을 가로지르는 값은 항상 `model/`의 타입으로 주고받습니다. `WrongAnswerEntity`가 UI로 새어 나가면 안 되고, 매핑은 `data`에서 합니다(현재 `WrongAnswerEntity.toSummary()`가 `data/WrongAnswerRepository.kt`에 있음).
- **현재 상태**: `data/local/WrongAnswerDao.kt`는 복습 해제 기준을 위해 `domain.WrongAnswerRules.REVIEW_CORRECT_STREAK_TO_RELEASE`를 참조합니다. 규칙 상수를 `data`에 복제하지 말고 이 방향(`data → domain`)을 유지하세요.
- **현재 상태**: `ui/GugudanViewModel.kt` 끝의 `private fun Application.default*()` 폴백 8개(오답 노트·단별 정복·명예의 전당·닉네임·최단시간·피드백 설정·피드백 플레이어·단조 시계)가 `GugudanApplication` 프로퍼티를 우선 쓰고, 없을 때만 `GugudanDatabase`·`SharedPreferences`를 직접 만들어 넘깁니다. 기존 코드 호환용이므로 이 패턴을 새로 늘리지 말고, 새 의존성은 `GugudanApplication`에 프로퍼티로 추가해 주입하세요.

### 3.3 새 기능을 넣을 위치

| 하려는 일 | 넣을 곳 |
| --- | --- |
| 문제 생성·채점·점수·복습 규칙 같은 계산 | `domain/` (순수 함수 또는 `object`의 함수) |
| 소요 시간 측정·포맷·최단시간 순위 규칙 | `domain/` (`SpeedRankingRules`, `SpeedStopwatch` + `ElapsedTimeSource`) |
| 화면에 그릴 데이터 구조, 상수, 화면 상태 필드 | `model/` |
| 피드백 종류·재생 여부 판정 같은 규칙 | `domain/` (`FeedbackRules`) |
| DB 스키마·쿼리·영속화 | `data/local/` |
| 소리·진동 재생, 설정 저장 같은 기기 연동 | `data/feedback/` (인터페이스 + `Default*` 구현, 수동 DI는 `GugudanApplication`) |
| 저장소 조합, Entity↔Model 변환 | `data/` |
| 화면 구성·입력 처리·상태 전이 | `ui/` |

---

## 4. Jetpack Compose UI 컨벤션

### 4.1 Stateful / Stateless 분리

- `GugudanApp`은 **Stateful 진입점**입니다. `GugudanUiState`·`List<WrongAnswerSummary>`·개수와 `onXxx` 콜백만 받고 ViewModel을 직접 참조하지 않습니다.
- 구독은 `MainActivity`가 `collectAsStateWithLifecycle()`로 하고, 상태와 콜백을 `GugudanApp`에 넘깁니다. 새 상태를 추가하면 `GugudanViewModel` → `MainActivity` → `GugudanApp` 순서로 연결합니다.
- 화면 컴포저블(`HomeScreen`, `TableScreen`, `WrongAnswerScreen`, `HallOfFameScreen`, `PlayScreen`, `ResultScreen`)과 부품(`ModeOptionCard`, `WrongAnswerSummaryCard`, `WrongAnswerCard`, `EmptyWrongAnswerCard`, `HallOfFameEntryCard`, `HallOfFameBoardTypeSelector`, `HallOfFameRow`, `SpeedRankingRow`, `EmptyHallOfFameCard`, `HallOfFameResultCard`, `SpeedRankingResultCard`, `FeedbackBanner`, `FeedbackToggleButtons`, `TableScopeSelector`, `InputModeSelector`, `MultipleChoiceGrid`, `KeypadPanel`, `StatBadge`, `ResultMetric`)은 **Stateless**입니다. 값을 받고 콜백으로만 위로 알립니다. 화면 컴포저블은 `private`를 유지합니다.
- ViewModel을 컴포저블 인자로 넘기거나 컴포저블 안에서 `viewModel()`을 호출하지 않습니다.

### 4.2 상태 · 단방향 데이터 흐름 · SSOT

- 게임 진행 상태의 **단일 진실 공급원은 `GugudanViewModel._uiState`** 하나입니다. 콤보·점수·문제 인덱스·타이머를 컴포저블 안에 따로 두지 않습니다.
- 상태 변경은 `_uiState.update { ... }`로만 하고, UI는 `val uiState: StateFlow<GugudanUiState>`를 읽기만 합니다.
- 화면에서 필요한 파생 값은 상태의 계산 프로퍼티(`GugudanUiState.correctCount`, `wrongRecords`) 또는 `remember(key)`로 계산합니다(예: `val rows = remember(state.tableDan) { GugudanEngine.multiplicationRows(state.tableDan) }`).
- 화면 로컬 `remember { mutableStateOf(...) }`는 **저장할 필요 없는 일시적 UI 상태**에만 씁니다. 현재 예: `WrongAnswerScreen`·`HallOfFameScreen`의 `showClearDialog`(확인 다이얼로그 노출). 게임 진행·설정·영속 데이터에는 쓰지 않습니다.
- 타이머와 지연 이동은 ViewModel의 `timerJob` / `advanceJob`이 담당합니다. 컴포저블에서 `LaunchedEffect`로 게임 루프를 돌리지 않습니다.

### 4.3 `Modifier` 규칙

- 컴포저블이 `Modifier`를 받으면 **첫 번째 선택 파라미터**로 `modifier: Modifier = Modifier`를 두고, 내부 최상위 레이아웃에 그대로 적용합니다.
- **현재 상태**: `FeedbackToggleButtons`, `TableScopeSelector`, `TableMasterySummary`, `InputModeSelector`, `HallOfFameEntryCard`, `HallOfFameBoardTypeSelector`, `HallOfFameRow`, `HallOfFameResultCard`, `SpeedRankingRow`, `SpeedRankingResultCard`, `EmptyHallOfFameCard`, `TableMasteryResultCard`, `EmptyWrongAnswerCard`가 `modifier: Modifier = Modifier`를 첫 선택 파라미터로 받아 최상위 레이아웃에 적용합니다. `HomeScreen`·`TableScreen`·`WrongAnswerScreen`·`HallOfFameScreen`·`PlayScreen`·`ResultScreen` 같은 화면 컴포저블과 나머지 부품은 아직 받지 않습니다. 새로 만드는 컴포저블은 반드시 `modifier`를 받고, 기존 컴포저블은 그 화면을 고치는 김에 함께 맞춥니다. 전면 개편 PR은 따로 만들지 않습니다.

### 4.4 테마와 색

- 색은 `ui/theme/Theme.kt`의 토큰(`TealPrimary`, `OnTealPrimary`, `TealPrimaryContainer`, `CoralSecondary`, `CoralSecondaryContainer`, `OnCoralSecondaryContainer`, `SunnyTertiary`, `SunnyTertiaryContainer`, `OnSunnyTertiaryContainer`, `WarmBackground`, `CardSurface`, `WarmSurfaceVariant`, `WarmOutline`, `WarmOutlineVariant`, `InkDark`, `InkMuted`, `CorrectGreen`, `WrongRed`) 또는 `MaterialTheme.colorScheme`을 씁니다.
- `Color(0xFF...)` 리터럴은 **`Theme.kt` 안에서만** 씁니다. 화면 코드에서 새 색을 만들지 말고 토큰을 추가하세요.
- 글자는 `MaterialTheme.typography`를 기본으로 쓰고, 기존 화면의 `fontWeight`·`sp` 직접 지정은 그 화면을 고칠 때만 손댑니다.
- 현재 테마는 **라이트 스킴 하나**입니다(`GugudanTheme`이 `lightColorScheme`만 사용). 다크 테마는 요청받았을 때 별도 PR로 추가합니다.

### 4.5 화면 전환과 뒤로 가기

- 화면 식별자는 `model/GugudanModels.kt`의 `sealed interface Screen`입니다(`Home`, `Table`, `WrongAnswers`, `HallOfFame`, `Play`, `Result`는 `data object`).
- 화면 이동은 `GugudanViewModel`의 함수(`openTable()`, `openWrongAnswers()`, `startGame()`, `exitToHome()`, `exitReviewToNotebook()`)가 `screen`을 바꾸고, `GugudanApp`이 `when (state.screen)`으로 분기합니다.
- 시스템 뒤로 가기는 `GugudanApp`의 `BackHandler` **한 곳**에서만 처리합니다. `enabled = state.screen != Screen.Home`이고, 오답 집중 연습 중이면 `onExitReview`, 그 외에는 `onExitToHome`입니다. 화면별 `BackHandler`를 추가하지 않습니다.
- 새 화면을 추가하는 순서: `Screen`에 `data object` 추가 → ViewModel 함수로 상태 전이 → `GugudanApp`의 `when` 분기 → `private` Stateless 컴포저블 작성.

### 4.6 문자열과 로케일

- 리소스는 `app/src/main/res/values/strings.xml`(한국어 기본)과 `app/src/main/res/values-en/strings.xml`(영어) **두 벌**입니다. 같은 `name`을 양쪽에 추가하고, 한쪽만 고치면 안 됩니다. `<string>`·`<plurals>` 개수와 포맷 인자(`%1$d`, `%2$s`)도 두 파일이 1:1로 같아야 합니다.
- 앱 이름은 `app_name` 하나뿐이고, 화면에 보이는 모든 문구는 `strings.xml` 리소스에 있습니다(한국어 하드코딩 없음). `ui/`에 문자열을 새로 적지 말고 `stringResource(...)`, 수량에 따라 달라지는 문구는 `pluralStringResource(...)`로 참조합니다. 날짜처럼 기기 로케일을 따라야 하는 값은 로케일 기반 포맷터를 씁니다(`formatWrongAt`의 `MMMd` 스켈레톤).
- `model`·`domain`·`ViewModel`은 화면 문구를 갖지 않습니다. 문구를 고르는 조건(게임 모드·정확도·오답 수 등)만 상태로 넘기고, 어떤 리소스를 쓸지는 `ui/`가 정합니다.
- 접근성: 아이콘에는 `contentDescription`을 답니다(기존 관례: `stringResource(R.string.action_back_to_home)` = "홈으로"). 장식용 아이콘은 `contentDescription = null`.

---

## 5. DI와 영속성 규칙

### 5.1 수동 DI

- DI는 `GugudanApplication`이 담당합니다.

  ```kotlin
  class GugudanApplication : Application() {
      val wrongAnswerRepository: WrongAnswerRepository by lazy {
          DefaultWrongAnswerRepository(GugudanDatabase.getInstance(this).wrongAnswerDao())
      }
  }
  ```

- ViewModel은 생성자 주입 + 기본 인자를 씁니다.

  ```kotlin
  class GugudanViewModel @JvmOverloads constructor(
      application: Application,
      private val wrongAnswerRepository: WrongAnswerRepository = application.defaultWrongAnswerRepository(),
  ) : AndroidViewModel(application)
  ```

  `@JvmOverloads`와 기본 인자를 지우지 마세요. `MainActivity`의 `by viewModels()`가 인자 없는 생성자를 요구합니다.
- 새 의존성 추가 순서: `GugudanApplication`에 `by lazy` 프로퍼티 → ViewModel 생성자 기본 인자 → 테스트에서 Fake/실제 구현 주입.
- **Hilt를 도입하지 않습니다.** 필요하다고 판단되면 코드가 아니라 PR 설명에 제안으로 적으세요(도입 기준은 9장).

### 5.2 Room

- `GugudanDatabase.getInstance(context)` 싱글턴(`@Volatile` + `synchronized`)만 사용합니다. ViewModel·컴포저블에서 `Room.databaseBuilder`를 새로 호출하지 않습니다.
- 스키마 내보내기는 켜져 있습니다: `@Database(exportSchema = true)` + `app/build.gradle.kts`의 `ksp { arg("room.schemaLocation", "$projectDir/schemas") }`. 이 설정을 끄지 마세요.
- **스키마 변경 절차** (하나라도 빠지면 안 됨):
  1. `WrongAnswerEntity` 수정 → `@Database(version = N + 1)`
  2. `Migration` 작성 후 `Room.databaseBuilder(...).addMigrations(...)`에 등록
  3. KSP가 새로 만든 `app/schemas/me.blog.korn123.gugudan.data.local.GugudanDatabase/N+1.json`을 **커밋에 포함**
  4. Robolectric 마이그레이션 테스트 추가(`app/src/test`)
- `fallbackToDestructiveMigration()`을 추가하지 않습니다. 사용자의 오답 노트가 사라집니다.
- DAO는 **`abstract class`** 입니다(`interface` 아님). `@Transaction open suspend fun` 기본 구현을 테스트에서 `FakeWrongAnswerDao`가 상속해 검증하기 때문입니다. 새 DAO도 같은 형태로 만들고 `interface`로 바꾸지 마세요.
- 조회는 `Flow<T>`(관찰) 또는 `suspend`(단발), 쓰기는 `suspend`입니다. 블로킹 DB 호출을 UI 스레드에서 하지 않습니다. 현재 앱 코드에 `Dispatchers.IO` 직접 사용은 없고, suspend DAO가 Room 실행기에 맡깁니다.
- `allowMainThreadQueries()`는 **테스트에서만**(`WrongAnswerRoomTest`) 허용합니다.
- 테이블 `wrong_answers`의 기본키는 `(left, right)` 복합키입니다. 같은 문제는 한 행만 유지하고 `wrong_count`·`review_correct_streak`·`is_active`로 이력을 관리합니다.
- 테이블 `table_mastery`는 단(`dan`) 하나당 한 행이고, `best_accuracy`·`best_stars`는 최고값만 유지해 연습이 더 나빠도 내려가지 않습니다. 갱신 규칙은 `domain/TableMasteryRules.kt`에 있습니다. 별점은 2~9단 정복 기준이라 확장 범위(10~19단) 연습은 기록하지 않습니다(스키마 변경 없음).
- 테이블 `hall_of_fame_entries`는 60초 타임어택 기록이고, `table_scope`·`input_mode`(열거형 이름 문자열) 조합마다 Top 10만 유지합니다. `HallOfFameDao.insertAndTrim()`이 한 트랜잭션에서 insert와 trim을 함께 수행하며, 순위 기준(점수 → 정확도 → 최대 콤보 → 먼저 달성한 시각)은 `domain/HallOfFameRules.kt`와 SQL `ORDER BY`가 같아야 합니다. 초기화는 지금 고른 조합(`clear`)만 지우고 다른 조합·오답 노트·단별 정복 기록은 건드리지 않습니다.
- 테이블 `speed_ranking_entries`는 10문제 모드(단별 연습·랜덤 퀴즈)를 10문제 모두 맞혀 끝낸 판의 최단시간 기록이고, `hall_of_fame_entries`와 같은 `table_scope`·`input_mode` 조합마다 Top 10만 유지합니다. 순위 기준(소요 시간 → 먼저 달성한 시각)은 `domain/SpeedRankingRules.kt`와 SQL `ORDER BY`(`elapsed_ms ASC, achieved_at ASC, id ASC`)가 같아야 합니다. `game_mode`에는 그 판의 모드(`STAGE_PRACTICE`/`RANDOM_QUIZ`) 이름을 저장합니다. 10문제 최단시간 기능은 부팅 후 흐른 시간(`SystemClock.elapsedRealtime()`)을 쓰는 단조 시계(`domain/ElapsedTimeSource` + `data/SystemElapsedTimeSource`)로 재고, 구간 시작·종료는 `domain/SpeedStopwatch`가 맡습니다.

### 5.3 SharedPreferences

- `gugudan_prefs` 파일에 키 네 개를 씁니다: 최고 점수 `best_time_attack_score`( `GugudanViewModel`의 `companion object` 상수), 소리·진동 설정 `feedback_sound_enabled`·`feedback_vibration_enabled`(`DefaultFeedbackSettingsRepository`의 `companion object` 상수), 최근 명예의 전당 닉네임 `hall_of_fame_nickname`(`DefaultHallOfFameNicknameRepository`의 `companion object` 상수). 키 이름은 쓰는 쪽 상수로만 관리하고 문자열을 직접 적지 않습니다.
- 소리·진동 설정은 `FeedbackSettingsRepository` 인터페이스로 읽고 쓰며, 토글을 누를 때마다 `save()`로 바로 저장합니다. 기본값은 둘 다 켜짐입니다.
- 설정 항목이 늘어나 관찰이 필요해지면 DataStore 전환을 별도 PR로 제안합니다(9장).

### 5.4 소리·진동 피드백

- 피드백 종류는 `model/FeedbackSettings.kt`의 `FeedbackCue`(`CORRECT`·`WRONG`·`COMBO`·`GAME_OVER`·`NEW_RECORD`) 하나로 관리하고, 어떤 큐를 낼지는 `domain/FeedbackRules.kt`의 순수 함수가 정합니다. 화면이나 ViewModel 안에 콤보 마일스톤 숫자를 흘리지 마세요(`COMBO_MILESTONE_STEP = 5`).
- 설정을 반영한 실제 재생 계획은 `FeedbackRules.plan(cue, settings)`이 만들고, `FeedbackPlayer.play(plan)`은 그 계획대로만 재생합니다. 토글 확인을 재생 쪽에 넣지 않습니다.
- 효과음은 외부 음원 파일을 넣지 않고 앱 안에서 합성한 `res/raw/sfx_*.wav`(16-bit PCM 모노 22050 Hz)를 씁니다. 소리를 바꾸거나 추가하면 16-bit PCM WAV를 같은 규칙으로 넣고 `SoundHapticFeedbackPlayer`의 `sampleIds`에 등록하세요. 파일은 압축하지 않고 STORED로 APK에 들어가야 `SoundPool`이 바로 읽습니다(`.wav`는 aapt 기본 noCompress 목록).
- 소리·진동 재생 경로는 전부 `runCatching`으로 감싸 장치가 없거나 재생이 실패해도 게임 진행이 끊기지 않아야 합니다. 진동은 `minSdk 26`에서 쓸 수 있는 `VibrationEffect.createWaveform`만 쓰고 `VIBRATE` 권한을 유지하세요.
- `FeedbackPlayer`는 `GugudanViewModel.onCleared()`에서 `release()`로 반납합니다.

---

## 6. 테스트 & 빌드 검증

### 6.1 계층별 테스트 전략

| 대상 | 방식 | 참고 파일 |
| --- | --- | --- |
| `model` · `domain` | 순수 JUnit. Android 없이 초 단위로 실행 | `GugudanEngineTest`, `MultiplicationTableTest`, `TableScopeTest`, `WrongAnswerReviewTest`, `FeedbackRulesTest`, `HallOfFameRulesTest`, `SpeedRankingRulesTest`, `SpeedStopwatchTest`, `SpeedRankingSessionTest` |
| `data` (DAO 트랜잭션 로직 · Repository 매핑) | `FakeWrongAnswerDao`·`FakeHallOfFameDao`·`FakeSpeedRankingDao`(메모리 구현)로 SQL 없이 규칙 검증 | `WrongAnswerDaoTest`, `WrongAnswerRepositoryTest`, `HallOfFameRepositoryTest`, `SpeedRankingRepositoryTest` |
| `data/local` (실제 SQL · 영속성) | Robolectric + in-memory Room (`@RunWith(RobolectricTestRunner::class)`, `@Config(sdk = [34])`) | `WrongAnswerRoomTest`, `TableMasteryRoomTest`, `HallOfFameRoomTest`, `SpeedRankingRoomTest`, `GugudanDatabaseMigrationTest` |
| `data/feedback` · 설정 영속성 | Robolectric + 실제 `SharedPreferences` | `FeedbackSettingsRepositoryTest`, `HallOfFameNicknameRepositoryTest` |
| `ui` | 컴포즈 UI 테스트 없음. 상태 전이는 `model`의 확장 함수(`startPracticeForDan`, `startReviewSession`)로 빼서 단위 테스트 | `MultiplicationTableTest`, `WrongAnswerReviewTest` |

- 무작위성이 끼는 로직은 `Random(seed)`를 인자로 주입해 재현 가능하게 테스트합니다(`GugudanEngine.generateQuestion(random = Random(42))`).
- 시간이 끼는 로직은 `ElapsedTimeSource`를 가짜 시계로 바꿔 테스트합니다(`SpeedStopwatchTest`). `SystemClock`을 직접 호출하는 코드를 테스트에 넣지 마세요.
- 새 상태 전이는 가능하면 `model/`의 순수 확장 함수로 구현해 테스트를 붙입니다. ViewModel에만 있는 로직은 테스트하기 어렵습니다.
- 로직 변경과 테스트는 **같은 PR**에 넣습니다.

### 6.2 명령

```bash
# 단위 테스트 전체 (변경 후 필수)
./gradlew testDebugUnitTest

# 특정 테스트만
./gradlew :app:testDebugUnitTest --tests "me.blog.korn123.gugudan.WrongAnswerReviewTest"

# 디버그 APK 빌드 (컴파일 오류·리소스 오류 확인)
./gradlew assembleDebug
```

- PR을 올리기 전 최소 검증은 `./gradlew testDebugUnitTest assembleDebug`입니다. CI(`.github/workflows/gugudan-release-apk.yml`)는 릴리스에서 `testDebugUnitTest assembleRelease`를 돌립니다.
- 환경: JDK 17, Android SDK 플랫폼 37. `compileSdk`가 37이므로 플랫폼 미설치 시 빌드가 먼저 실패합니다.
- `app/build.gradle.kts`의 `testOptions.unitTests.all { systemProperty("java.io.tmpdir", ...) }`는 Robolectric 임시 파일을 빌드 디렉터리로 옮기는 설정입니다. 작은 `/tmp` 환경에서 테스트가 실패하지 않게 하려는 것이므로 삭제하지 마세요.
- 릴리스 서명은 환경 변수 `ANDROID_KEYSTORE_PATH` · `ANDROID_KEYSTORE_PASSWORD` · `ANDROID_KEY_ALIAS` · `ANDROID_KEY_PASSWORD`가 모두 있을 때만 켜집니다. 없으면 서명되지 않은 APK가 나오고, 이는 정상 동작입니다.

---

## 7. Git · PR 규칙

- **기준 브랜치는 `main`** 입니다. `origin/main`에서 브랜치를 따고, PR base도 `main`입니다.
- 브랜치 이름: `feat/`, `fix/`, `docs/`, `build/`, `test/`, `refactor/` 접두사 + kebab-case (예: `feat/wrong-answer-notebook`, `docs/add-agents-convention`).
- 커밋 메시지: `type: 한국어 요약` — Conventional Commits 접두사를 쓰고 본문·요약은 한국어로 씁니다.

  ```text
  feat: 오답 노트 화면과 오답 집중 연습 모드 추가
  test: 오답 노트 DAO·복습 로직·Room DB 테스트 추가
  build: 앱 버전 기본값을 versionCode 3 / versionName 0.2.0으로 변경
  docs: README에 오답 노트·오답 집중 연습과 Room·KSP 스택 반영
  ```

- 커밋 작성자: `Bulbasaur <hanjoongcho@gmail.com>`.
- PR 하나에는 **논리적 변경 하나**만 담습니다. 무관한 포맷팅·이름 변경·의존성 업그레이드를 섞지 않습니다.
- **머지는 하지 않습니다.** PR을 열고 리뷰 가능한 상태로 두면 사람이 판단합니다.
- PR 본문은 한국어로: 무엇을 왜 바꿨는지, 검증 명령과 결과, 스크린샷(UI 변경 시), 남은 리스크.

### 커밋하면 안 되는 것

`git add -A` / `git add .`를 쓰지 말고 **경로를 지정해서** 스테이징합니다.

- JVM 크래시 덤프·리플레이 로그: `hs_err_pid*.log`, `replay_pid*.log`
- 빌드 산출물·캐시: `build/`, `app/build/`, `.gradle/`, `.kotlin/`
- 로컬 설정: `local.properties`
- 서명 정보: `*.jks`, `*.keystore`, `keystore.properties`, 비밀번호가 적힌 파일
- 임시 작업 파일: PR 본문 초안(`pr-body*.md`), 스크래치 스크립트, `?/` 처럼 이름이 깨진 디렉터리

---

## 8. Do / Don't

| DO | DON'T |
| --- | --- |
| 계산·규칙은 `domain/`의 순수 함수로 만들고 단위 테스트를 붙인다 | `domain/`에 `Context`, Compose, Room, `android.*`를 import 한다 |
| `Entity` → `model` 매핑을 `data/`에서 한다(`toSummary()`) | `WrongAnswerEntity`를 `ui`/`domain`으로 넘긴다 |
| 화면 상태는 `GugudanViewModel._uiState` 하나로 관리한다 | 콤보·점수·문제 인덱스를 컴포저블 안에 따로 저장한다 |
| 새 화면 텍스트는 `values/strings.xml` + `values-en/strings.xml`에 함께 넣는다 | 한쪽 로케일만 고치거나, 화면 문구를 새로 하드코딩한다 |
| 색은 `Theme.kt` 토큰 또는 `MaterialTheme.colorScheme`을 쓴다 | `GugudanApp.kt`에 `Color(0xFF...)`를 새로 적는다 |
| DB 스키마를 바꾸면 Migration + `app/schemas/N+1.json` 커밋 + 테스트를 함께 넣는다 | `fallbackToDestructiveMigration()`으로 넘긴다 |
| DAO 조회는 `Flow`/`suspend`, 쓰기는 `suspend`로 둔다 | UI 스레드에서 블로킹 쿼리를 실행하거나 앱 코드에 `allowMainThreadQueries()`를 쓴다 |
| 변경 범위에 맞는 테스트를 같은 PR에 넣는다 | 테스트 없이 로직을 바꾸고 "다음 PR에서 추가"라고 적는다 |
| 요청 범위만 고치고, 더 나은 구조는 PR 설명에 제안한다 | 요청과 무관한 리팩터링·의존성 추가·버전업을 끼워 넣는다 |
| `main`에서 브랜치를 따 PR을 연다 | `main`에 직접 push 하거나 PR을 스스로 머지한다 |

---

## 9. 확장 기준 (Future Evolution)

지금 규모에서 먼저 도입하지 않습니다. 아래 신호가 실제로 나타났을 때, 별도 PR로 도입하고 이 문서를 함께 갱신합니다.

| 도입할 것 | 도입 신호 | 그때의 형태 |
| --- | --- | --- |
| Repository 인터페이스 분리 | **이미 적용됨** — `WrongAnswerRepository` + `DefaultWrongAnswerRepository` | 새 데이터 소스도 인터페이스 + `Default*` 구현 + `data`에서 매핑 |
| `UseCase` 클래스 승격 | 같은 도메인 조합이 ViewModel·다른 곳에서 2회 이상 중복될 때 | 먼저 `domain/`의 순수 함수로 추출(현재 `buildReviewQuestions` 방식), 상태 전이까지 필요해지면 클래스로 승격 |
| Hilt | ViewModel 3개 이상, 주입 의존성 5개 이상, 또는 스코프(`@Singleton` 외) 관리가 필요할 때 | `@HiltAndroidApp` + `@HiltViewModel`, `GugudanApplication`의 수동 프로퍼티 제거 |
| Navigation Compose (type-safe routes) | 화면이 5개를 넘거나, 딥링크·백스택 세분화가 필요할 때 | `Screen` sealed interface를 `@Serializable` route로 이전, `GugudanApp`의 `when` 분기 대체 |
| DataStore | `SharedPreferences` 키가 5개를 넘거나 설정을 `Flow`로 관찰해야 할 때 | `gugudan_prefs` 이관 마이그레이션 포함 |
| 계측 테스트(`app/src/androidTest`) | Robolectric으로 재현되지 않는 기기 동작(실제 IME, DB I/O 성능)을 다뤄야 할 때 | `testInstrumentationRunner`는 이미 선언되어 있으므로 의존성만 추가 |
| 기능별 멀티모듈 | 단일 모듈 빌드 시간이 문제가 되거나 기능을 병렬로 개발할 때 | `:core:model`, `:core:domain`, `:core:data`, `:feature:*`로 분리, 계층 규칙은 그대로 유지 |

---

## 10. PR 올리기 전 체크리스트

1. `./gradlew testDebugUnitTest assembleDebug`가 통과하는가?
2. 바꾼 로직에 대응하는 테스트가 같은 PR에 있는가?
3. `domain/`·`model/`에 `import android` / `import androidx`가 새로 들어가지 않았는가?
4. 계층 방향(`ui → data/domain/model`, `data → domain/model`, `domain → model`)을 거스르는 참조가 없는가?
5. DB 스키마를 바꿨다면 `version` 증가 · `Migration` · `app/schemas/*.json` · 마이그레이션 테스트가 모두 있는가?
6. 새 화면 문구를 `values/strings.xml`과 `values-en/strings.xml`에 함께 넣었는가?
7. `git status`에 `hs_err_pid*.log`, `replay_pid*.log`, `build/`, `?/` 같은 파일이 스테이징되지 않았는가?
8. PR base가 `main`이고, 머지하지 않았는가?
