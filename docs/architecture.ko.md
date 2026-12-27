**한국어** | [English](architecture.en.md) | [README](../README_ko.md)

# 아키텍처 및 DB 스키마

## 1. 프로젝트 개요

- **단일 모듈** `:app` 안에서 `ui` / `domain` / `data` / `model` 네 패키지로 나눈 MVVM 구조입니다.
- 런처에 보이는 앱 이름은 한국어 `구구단 게임`, 영어 `Times Table`입니다.
- 화면 상태는 `GugudanViewModel`의 `StateFlow<GugudanUiState>` 하나가 유일한 진실 공급원(SSOT)이고, UI는 상태를 읽고 콜백으로만 위로 알립니다.
- DI는 `GugudanApplication`이 만드는 **수동 DI**입니다. 서버·계정·네트워크가 없고 모든 기록이 기기 안 Room DB와 `SharedPreferences`에 남습니다.

## 2. 기술 스택

| 항목 | 실제 값 | 근거 파일 |
| --- | --- | --- |
| 언어 | Kotlin 2.4.21 | `gradle/libs.versions.toml` |
| UI | Jetpack Compose (BOM `2026.09.00`), Material 3 `1.4.0`, `material-icons-extended` `1.7.8` | `gradle/libs.versions.toml` |
| 아키텍처 | `AndroidViewModel` + `StateFlow<GugudanUiState>` 단방향 데이터 흐름 | `ui/GugudanViewModel.kt` |
| 빌드 | Android Gradle Plugin 9.4.1, Gradle 9.6.0, JDK 17 | `gradle/wrapper/gradle-wrapper.properties`, `app/build.gradle.kts` |
| SDK | `compileSdk` 37 / `targetSdk` 37 / `minSdk` 26 | `app/build.gradle.kts` |
| 네임스페이스 | `me.blog.korn123.gugudan` (`applicationId` 동일) | `app/build.gradle.kts` |
| 버전 | `versionCode` 13 / `versionName` `v0.12.0` (`-PversionCode`·`-PversionName`으로 덮어쓰기 가능) | `app/build.gradle.kts` |
| 데이터 | Room 2.8.5 + KSP 2.3.15, DB `gugudan.db`, 버전 4, 테이블 4개 | `data/local/GugudanDatabase.kt` |
| 설정 | `SharedPreferences` `gugudan_prefs` | `GugudanViewModel.kt`, `data/feedback/FeedbackSettingsRepository.kt`, `data/HallOfFameNicknameRepository.kt` |
| 피드백 | `SoundPool` + `res/raw/sfx_*.wav`, `VibrationEffect`, `VIBRATE` 권한 | `data/feedback/FeedbackPlayer.kt` |
| 테스트 | JUnit 4.13.2, Robolectric 4.18.1, `androidx.test:core` 1.7.0 — 모두 `app/src/test`(JVM) | `gradle/libs.versions.toml` |
| CI | GitHub Actions — `v*` 태그 시 테스트·서명 APK 빌드·Release 첨부 | `.github/workflows/gugudan-release-apk.yml` |
| 라이선스 | GPL-3.0 | `LICENSE` |

## 3. 저장소 구조

README가 보여 주던 폴더 구성 전체입니다. `app/src/main/java` 아래 패키지별 파일과 역할은 4절, DB 스키마·마이그레이션은 8절, 테스트 구성은 12절에 있습니다.

```text
gugudan/
├── app/
│   ├── build.gradle.kts                     # 앱 모듈 설정 (SDK, 릴리스 서명, 버전, 의존성)
│   ├── schemas/
│   │   └── me.blog.korn123.gugudan.data.local.GugudanDatabase/
│   │       ├── 1.json                       # 버전 1 · wrong_answers
│   │       ├── 2.json                       # 버전 2 · table_mastery 추가 (MIGRATION_1_2)
│   │       ├── 3.json                       # 버전 3 · hall_of_fame_entries 추가 (MIGRATION_2_3)
│   │       └── 4.json                       # 버전 4 · speed_ranking_entries 추가 (MIGRATION_3_4)
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/me/blog/korn123/gugudan/ # 4절 패키지 구조 참고
│       │   └── res/                          # 화면 문구(한/영), 아이콘, 테마, 효과음(raw/sfx_*.wav)
│       └── test/java/me/blog/korn123/gugudan/
│           ├── FakeHallOfFameDao.kt          # 명예의 전당 DAO 테스트용 페이크 구현
│           ├── FakeSpeedRankingDao.kt        # 최단시간 랭킹 DAO 테스트용 페이크 구현
│           ├── FakeTableMasteryDao.kt        # 단별 정복 DAO 테스트용 페이크 구현
│           ├── FakeWrongAnswerDao.kt         # 오답 노트 DAO 테스트용 페이크 구현
│           ├── FeedbackRulesTest.kt          # 정답·오답·콤보·신기록 피드백 판정 테스트
│           ├── FeedbackSettingsRepositoryTest.kt # 소리·진동 설정 저장·유지 테스트
│           ├── GugudanDatabaseMigrationTest.kt # 버전 1→2·2→3·3→4 마이그레이션 테스트
│           ├── GugudanEngineTest.kt          # 문제 생성·점수 계산 단위 테스트
│           ├── HallOfFameNicknameRepositoryTest.kt # 최근 닉네임 저장·정규화 테스트
│           ├── HallOfFameRepositoryTest.kt   # 명예의 전당 등록·Top 10 유지·조합 분리 테스트
│           ├── HallOfFameRoomTest.kt         # Robolectric 위 명예의 전당 영속성 테스트
│           ├── HallOfFameRulesTest.kt        # 순위 정렬·Top 10 컷오프·닉네임 규칙 테스트
│           ├── HallOfFameSessionTest.kt      # 명예의 전당 등록 가능 조건·정확도 계산 테스트
│           ├── InputModeTest.kt             # 답 입력 방식(2×2·3×3·4×4·직접 입력) 보기 수·저장 이름 호환 테스트
│           ├── MultiplicationTableTest.kt    # 구구단 표 데이터 테스트
│           ├── SpeedRankingRepositoryTest.kt # 최단시간 등록·Top 10 유지·조합 분리 테스트
│           ├── SpeedRankingRoomTest.kt       # Robolectric 위 최단시간 영속성 테스트
│           ├── SpeedRankingRulesTest.kt      # 소요 시간 포맷·10/10 만점 조건·정렬·Top 10 테스트
│           ├── SpeedRankingSessionTest.kt    # 최단시간 측정·등록 가능 상태 판정 테스트
│           ├── SpeedStopwatchTest.kt         # 단조 시계 기반 소요 시간 측정 테스트
│           ├── TableMasteryRepositoryTest.kt # 단별 최고 기록 갱신·매핑 테스트
│           ├── TableMasteryRoomTest.kt       # Robolectric 위 단별 정복 영속성 테스트
│           ├── TableMasteryRulesTest.kt      # 별점 기준·퇴행 방지 규칙 테스트
│           ├── TableMasterySessionTest.kt    # 단별 연습 완료 판정 테스트
│           ├── TableScopeTest.kt             # 연습 범위 전환·키패드 3자리 테스트
│           ├── WrongAnswerDaoTest.kt         # 오답 누적·재활성화·복습 해제·정렬 테스트
│           ├── WrongAnswerRepositoryTest.kt  # Entity→Summary 매핑 테스트
│           ├── WrongAnswerReviewTest.kt      # 복습 문제 구성·세션 전환 테스트
│           └── WrongAnswerRoomTest.kt        # Robolectric 위 실제 Room DB 영속성 테스트
├── docs/                                     # 정본 문서 (영어·한국어 1:1 쌍)
│   ├── game-guide.ko.md / game-guide.en.md  # 게임 가이드
│   ├── scoring-stars-and-ranking.ko.md / .en.md # 점수·별점·랭킹 규칙
│   ├── architecture.ko.md / architecture.en.md # 아키텍처 및 DB 스키마 (이 문서)
│   ├── release-history.ko.md / release-history.en.md # 릴리스 히스토리
│   └── images/                              # README 스크린샷 (홈·오답 노트·플레이·결과·명예의 전당, 한국어/영어)
├── gradle/
│   ├── libs.versions.toml                    # 의존성 버전 카탈로그
│   └── wrapper/gradle-wrapper.properties
├── .github/workflows/gugudan-release-apk.yml # 릴리스 APK 빌드·배포 워크플로
├── AGENTS.md                                 # AI 코딩 에이전트용 SSOT 규약과 작업 컨벤션
├── README.md                                 # README (English)
├── README_ko.md                              # README (한국어)
├── LICENSE                                   # GPL-3.0
├── build.gradle.kts
├── settings.gradle.kts
└── gradlew / gradlew.bat
```

- 테스트는 `app/src/test`(JVM)에만 있고, 테스트 클래스 26개(25개 파일)와 메모리 Fake DAO 4개로 이루어져 있습니다.
- 스키마 JSON은 KSP의 `room.schemaLocation`이 `app/schemas`로 내보내고, DB를 바꿀 때마다 새 `N+1.json`을 같은 커밋에 넣습니다.

## 4. 패키지 구조

```text
app/src/main/java/me/blog/korn123/gugudan/
├── GugudanApplication.kt          # 수동 DI 진입점 (Room DB → Repository·Player 생성)
├── MainActivity.kt                # Compose 진입점, ViewModel 연결
├── model/                         # 순수 Kotlin 모델·상수·화면 상태
│   ├── GugudanModels.kt           # TABLE_RANGE(2..9)·EXTENDED_TABLE_RANGE(10..19), MULTIPLIER_RANGE,
│   │                              #   MAX_TABLE_ANSWER(361), KEYPAD_MAX_DIGITS(3), QUIZ_QUESTION_COUNT(10), DEFAULT_CHOICE_COUNT(4),
│   │                              #   GameMode·InputMode(2×2·3×3·4×4·직접 입력)·TableScope, Question·AnswerRecord·MultiplicationRow,
│   │                              #   Screen(sealed interface), FeedbackState, GugudanUiState, 상태 확장 함수
│   ├── TableMastery.kt            # 단별 최고 별점·정확도 모델
│   ├── HallOfFame.kt              # 60초 타임어택 기록·조합·등록 결과·보드 타입
│   ├── SpeedRanking.kt            # 최단시간 기록·조합·등록 결과
│   ├── FeedbackSettings.kt        # FeedbackCue, FeedbackSettings, FeedbackPlan
│   └── WrongAnswerSummary.kt      # 오답 노트 화면용 요약
├── domain/                        # 순수 Kotlin 규칙 (Android 의존 없음)
│   ├── GugudanEngine.kt           # 문제·보기 생성, 점수 계산, TIME_ATTACK_SECONDS(60)
│   ├── FeedbackRules.kt           # 정답·오답·콤보 마일스톤(5)·신기록 판정, 설정 반영
│   ├── TableMasteryRules.kt       # 별점 기준(100/80), 최고 기록 갱신
│   ├── HallOfFameRules.kt         # 순위 정렬·Top 10·닉네임 정규화
│   ├── SpeedRankingRules.kt       # 10/10 게이트·소요 시간 포맷·정렬
│   ├── SpeedStopwatch.kt          # ElapsedTimeSource 단조 시계 스톱워치
│   └── WrongAnswerReview.kt       # WrongAnswerRules, buildReviewQuestions
├── data/
│   ├── WrongAnswerRepository.kt   # 인터페이스 + Default 구현 + Entity→Summary 매퍼
│   ├── TableMasteryRepository.kt  # 인터페이스 + Default 구현 + 매퍼
│   ├── HallOfFameRepository.kt    # 등록·Top 10 조회·초기화
│   ├── HallOfFameNicknameRepository.kt # 최근 닉네임 (SharedPreferences)
│   ├── SpeedRankingRepository.kt  # 등록·Top 10 조회·초기화
│   ├── SystemElapsedTimeSource.kt # SystemClock.elapsedRealtime() 기반 시계
│   ├── feedback/
│   │   ├── FeedbackPlayer.kt      # SoundPool·VibrationEffect (모든 경로 runCatching)
│   │   └── FeedbackSettingsRepository.kt # 소리·진동 설정 (SharedPreferences)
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
    ├── GugudanApp.kt              # 루트 Stateful 컴포저블 + private Stateless 화면들
    ├── GugudanViewModel.kt        # 게임 진행·타이머·스톱워치·기록 연동
    └── theme/Theme.kt             # 색 토큰 + Material 3 colorScheme

app/schemas/me.blog.korn123.gugudan.data.local.GugudanDatabase/
├── 1.json   # 버전 1 · wrong_answers
├── 2.json   # 버전 2 · table_mastery 추가
├── 3.json   # 버전 3 · hall_of_fame_entries 추가
└── 4.json   # 버전 4 · speed_ranking_entries 추가
```

## 5. 계층 규칙

| 계층 | 책임 | 참조 가능 | 금지 |
| --- | --- | --- | --- |
| `model` | 순수 불변 데이터, 도메인 상수, 화면 상태 | Kotlin 표준 라이브러리 | `android.*`, `androidx.*`, 다른 계층 |
| `domain` | 게임·복습·점수·랭킹 규칙 (순수 함수) | `model`, `kotlin.random.Random` | `android.*`, Room, Compose, `data`, `ui` |
| `data` | Room Entity·DAO·Database, Repository 구현, Entity↔Model 매핑, 기기 장치 연동 | `model`, `domain` 상수, Room·Coroutines·Flow | Compose, `ui` |
| `ui` | Compose 화면, ViewModel, 테마 | `model`, `domain`, Repository 인터페이스 | DAO·Entity 직접 사용 |

```text
ui     →  model, domain, data(Repository 인터페이스)
data   →  model, domain
domain →  model
model  →  (없음)
```

- 계층을 가로지르는 값은 항상 `model` 타입으로 주고받고, Entity→Model 매핑은 `data`에서 합니다.
- `model`·`domain`에 Android import가 없는지 확인하는 명령입니다. 출력이 비어 있어야 합니다.

```bash
grep -rn "import android\|import androidx" \
  app/src/main/java/me/blog/korn123/gugudan/model \
  app/src/main/java/me/blog/korn123/gugudan/domain
```

## 6. 상태 관리와 화면 전환

- `GugudanViewModel._uiState`가 게임 진행 상태의 유일한 진실 공급원입니다. 콤보·점수·문제 인덱스·타이머를 컴포저블 안에 따로 저장하지 않습니다.
- `MainActivity`가 `collectAsStateWithLifecycle()`로 구독하고, 상태와 콜백을 `GugudanApp`(Stateful)에 넘깁니다. 화면 컴포저블(`HomeScreen`, `TableScreen`, `WrongAnswerScreen`, `HallOfFameScreen`, `PlayScreen`, `ResultScreen`)은 모두 `private` Stateless입니다.
- 화면 식별자는 `model/GugudanModels.kt`의 `sealed interface Screen`(`Home`, `Table`, `WrongAnswers`, `HallOfFame`, `Play`, `Result`)이고, `GugudanApp`이 `when (state.screen)`으로 분기합니다. Navigation Compose를 쓰지 않습니다.
- 타이머·지연 이동은 ViewModel의 `timerJob`·`advanceJob`이 담당하고, 시스템 뒤로 가기는 `GugudanApp`의 `BackHandler` 한 곳에서 처리합니다. 오답 집중 연습 중이면 오답 노트로, 그 외에는 홈으로 돌아갑니다.
- 저장할 필요 없는 일시적 UI 상태(기록 초기화 확인 다이얼로그 노출 등)만 `remember { mutableStateOf(...) }`로 둡니다.

## 7. 수동 DI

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

- `GugudanApplication`이 Room DB에서 오답 노트·단별 정복·명예의 전당·최단시간 Repository와 피드백 설정 저장소·플레이어·단조 시계를 만들어 둡니다.
- ViewModel은 생성자 주입 + 기본 인자로 받고, `@JvmOverloads` 덕분에 `MainActivity`의 `by viewModels()`가 인자 없이 생성할 수 있습니다.
- 기존 코드 호환용 `private fun Application.default*()` 폴백 8개가 남아 있습니다. 새 의존성은 이 폴백을 늘리지 않고 `GugudanApplication` 프로퍼티로 추가합니다.

## 8. Room DB 스키마 (v1 → v4)

`@Database(exportSchema = true)` + `ksp { arg("room.schemaLocation", "$projectDir/schemas") }`로 스키마를 `app/schemas/`에 내보냅니다. DB 파일 이름은 `gugudan.db`이고 `GugudanDatabase.getInstance(context)` 싱글턴(`@Volatile` + `synchronized`)으로만 엽니다.

| DB 버전 | 추가된 테이블 | 마이그레이션 | 스키마 파일 | 도입 릴리스 |
| --- | --- | --- | --- | --- |
| 1 | `wrong_answers` | (최초) | `1.json` | v0.2.0 |
| 2 | `table_mastery` | `MIGRATION_1_2` | `2.json` | v0.3.0 |
| 3 | `hall_of_fame_entries` | `MIGRATION_2_3` | `3.json` | v0.7.0 |
| 4 | `speed_ranking_entries` | `MIGRATION_3_4` | `4.json` | v0.8.0 |

- 각 마이그레이션은 `CREATE TABLE IF NOT EXISTS`로 새 테이블만 만들고, 기존 테이블의 행은 그대로 남깁니다.
- `fallbackToDestructiveMigration()`은 쓰지 않습니다. 사용자의 오답 노트가 사라지기 때문입니다.
- 스키마를 바꿀 때는 ① Entity 수정 ② `version` 증가 ③ `Migration` 작성·등록 ④ 새 `N+1.json` 커밋 ⑤ Robolectric 마이그레이션 테스트 추가를 한 PR에 함께 넣습니다.

### `wrong_answers` — 오답 노트

| 컬럼 | 타입 | 설명 |
| --- | --- | --- |
| `left` | INTEGER | 왼쪽 수(단). **복합 기본키 1** |
| `right` | INTEGER | 곱하는 수. **복합 기본키 2** |
| `wrong_count` | INTEGER | 누적 오답 횟수 |
| `review_correct_streak` | INTEGER | 복습 연속 정답 횟수 |
| `is_active` | INTEGER | 복습 대상 여부(1이면 목록에 표시) |
| `last_user_answer` | INTEGER (nullable) | 최근에 낸 답 |
| `last_wrong_at` | INTEGER | 마지막 오답 시각 |
| `updated_at` | INTEGER | 마지막 갱신 시각 |

- 문제(`left × right`)당 한 행만 유지합니다. 복습에서 한 번 맞히면(`REVIEW_CORRECT_STREAK_TO_RELEASE = 1`) `is_active`가 0이 되고 누적 이력은 남습니다.
- 조회는 `is_active = 1`을 `wrong_count DESC, last_wrong_at DESC, left ASC, right ASC` 순으로 정렬합니다.

### `table_mastery` — 단별 정복

| 컬럼 | 타입 | 설명 |
| --- | --- | --- |
| `dan` | INTEGER | 단(2\~9). **기본키** |
| `best_accuracy` | INTEGER | 최고 정확도(%) |
| `best_stars` | INTEGER | 최고 별 수(0\~3) |
| `attempt_count` | INTEGER | 연습 완료 횟수 |
| `last_played_at` | INTEGER | 마지막 연습 시각 |

- `best_accuracy`·`best_stars`는 최고값만 유지해 연습이 더 나빠도 내려가지 않습니다.

### `hall_of_fame_entries` — 60초 타임어택 Top 10

| 컬럼 | 타입 | 설명 |
| --- | --- | --- |
| `id` | INTEGER | 자동 증가 기본키 |
| `nickname` | TEXT | 등록 닉네임(최대 12자) |
| `score` | INTEGER | 점수 |
| `accuracy` | INTEGER | 정확도(%) |
| `max_combo` | INTEGER | 최대 콤보 |
| `achieved_at` | INTEGER | 달성 시각 |
| `table_scope` | TEXT | 연습 범위(`BASIC` / `EXTENDED`) |
| `input_mode` | TEXT | 답 입력 방식(`MULTIPLE_CHOICE`(2×2) / `GRID_3X3` / `GRID_4X4` / `KEYPAD`) |

- `(table_scope, input_mode)` 조합마다 Top 10만 유지합니다(`insertAndTrim`).
- 정렬: `score DESC, accuracy DESC, max_combo DESC, achieved_at ASC, id ASC`.
- 초기화(`clear`)는 한 조합만 지우고 다른 조합·오답 노트·별점은 건드리지 않습니다.

### `speed_ranking_entries` — 10문제 최단시간 Top 10

| 컬럼 | 타입 | 설명 |
| --- | --- | --- |
| `id` | INTEGER | 자동 증가 기본키 |
| `nickname` | TEXT | 등록 닉네임 |
| `elapsed_ms` | INTEGER | 소요 시간(밀리초) |
| `game_mode` | TEXT | 그 판의 모드(`STAGE_PRACTICE` / `RANDOM_QUIZ`) |
| `achieved_at` | INTEGER | 달성 시각 |
| `table_scope` | TEXT | 연습 범위 |
| `input_mode` | TEXT | 답 입력 방식 |

- `(table_scope, input_mode)` 조합마다 Top 10만 유지합니다.
- 정렬: `elapsed_ms ASC, achieved_at ASC, id ASC`.
- 10문제를 모두 맞힌 판만 등록됩니다.

### DAO 규칙

- DAO는 **`abstract class`** 입니다(`interface` 아님). `@Transaction open suspend fun` 기본 구현을 테스트용 Fake가 상속해 검증합니다.
- 조회는 `Flow<T>`(관찰) 또는 `suspend`(단발), 쓰기는 `suspend`입니다. 앱 코드에 `allowMainThreadQueries()`는 없습니다(테스트에서만 허용).
- 순위 유지(`insert` + `trim`)는 `@Transaction` 안에서 한 번에 처리합니다.

## 9. SharedPreferences

| 키 | 저장 값 | 쓰는 곳 |
| --- | --- | --- |
| `best_time_attack_score` | 최고 타임어택 점수 | `GugudanViewModel` |
| `feedback_sound_enabled` | 소리 켜짐 여부(기본 true) | `DefaultFeedbackSettingsRepository` |
| `feedback_vibration_enabled` | 진동 켜짐 여부(기본 true) | `DefaultFeedbackSettingsRepository` |
| `hall_of_fame_nickname` | 최근 등록 닉네임 | `DefaultHallOfFameNicknameRepository` |

파일 이름은 `gugudan_prefs` 하나이고, 키 문자열은 쓰는 쪽 `companion object` 상수로만 관리합니다.

## 10. 소리·진동 구현

- 피드백 종류는 `FeedbackCue`(`CORRECT`·`WRONG`·`COMBO`·`GAME_OVER`·`NEW_RECORD`)로 관리하고, 어떤 큐를 낼지는 `domain/FeedbackRules.kt`의 순수 함수가 정합니다. 콤보 마일스톤 간격은 `COMBO_MILESTONE_STEP = 5`입니다.
- 설정을 반영한 재생 계획은 `FeedbackRules.plan(cue, settings)`이 만들고, `FeedbackPlayer.play(plan)`은 그 계획대로만 재생합니다. 둘 다 꺼져 있으면 `plan`이 `null`입니다.
- 효과음은 외부 음원 없이 앱 안에서 합성한 16-bit PCM 모노 22050 Hz WAV 5개(`sfx_correct.wav`, `sfx_wrong.wav`, `sfx_combo.wav`, `sfx_game_over.wav`, `sfx_new_record.wav`)를 `SoundPool`로 재생합니다.
- 진동은 `minSdk 26`에서 쓸 수 있는 `VibrationEffect.createWaveform`만 쓰고 `VIBRATE` 권한을 유지합니다.
- 재생 경로는 전부 `runCatching`으로 감싸 장치가 없거나 실패해도 게임이 끊기지 않습니다. `FeedbackPlayer`는 `ViewModel.onCleared()`에서 `release()`로 반납합니다.

## 11. 문자열과 다국어

- 화면 문구는 `res/values/strings.xml`(한국어)과 `res/values-en/strings.xml`(영어) 두 벌이고, `<string>`·`<plurals>` 개수와 포맷 인자가 1:1로 같습니다(각 123개 `<string>`, 2026-12-27 기준).
- 화면 문구는 전부 리소스에 있고 `ui/`에 하드코딩하지 않습니다. 수량 문구는 `pluralStringResource()`, 날짜는 기기 로케일 포맷터를 씁니다.
- `model`·`domain`·ViewModel은 화면 문구를 갖지 않고, 문구를 고르는 조건만 상태로 넘깁니다.

## 12. 테스트 전략

테스트는 모두 `app/src/test`(JVM)에 있고 `app/src/androidTest` 소스셋과 Compose UI 테스트는 없습니다. 2026-12-27 기준 **테스트 클래스 26개(25개 파일)와 메모리 Fake DAO 4개, `@Test` 147개**입니다.

| 대상 | 방식 | 대표 파일 |
| --- | --- | --- |
| `model`·`domain` | 순수 JUnit. Android 없이 초 단위로 실행 | `GugudanEngineTest`, `MultiplicationTableTest`, `TableScopeTest`, `InputModeTest`, `TableMasteryRulesTest`, `HallOfFameRulesTest`, `SpeedRankingRulesTest`, `SpeedStopwatchTest`, `WrongAnswerReviewTest`, `FeedbackRulesTest` |
| `data` (DAO 트랜잭션·Repository 매핑) | 메모리 Fake DAO로 SQL 없이 규칙 검증 | `WrongAnswerDaoTest`, `HallOfFameRepositoryTest`, `SpeedRankingRepositoryTest`, `TableMasteryRepositoryTest` |
| `data/local` (실제 SQL·영속성) | Robolectric + in-memory Room | `WrongAnswerRoomTest`, `TableMasteryRoomTest`, `HallOfFameRoomTest`, `SpeedRankingRoomTest`, `GugudanDatabaseMigrationTest` |
| `data/feedback`·설정 영속성 | Robolectric + 실제 `SharedPreferences` | `FeedbackSettingsRepositoryTest`, `HallOfFameNicknameRepositoryTest` |
| `ui` 상태 전이 | 컴포저블 대신 `model`의 확장 함수로 빼서 단위 테스트 | `MultiplicationTableTest`, `WrongAnswerReviewTest`, `TableMasterySessionTest`, `SpeedRankingSessionTest`, `HallOfFameSessionTest` |

- 무작위성이 끼는 로직은 `Random(seed)`를 주입해 재현 가능하게 테스트합니다(`GugudanEngine.generateQuestion(random = Random(42))`).
- 시간이 끼는 로직은 `ElapsedTimeSource`를 가짜 시계로 바꿔 테스트합니다. `SystemClock`을 직접 호출하는 코드를 테스트에 넣지 않습니다.
- DB 마이그레이션 테스트 3개가 1→2·2→3·3→4 경로를 모두 확인합니다.

```bash
./gradlew testDebugUnitTest        # 전체 단위 테스트
./gradlew testDebugUnitTest assembleDebug   # PR 전 최소 검증
```

## 13. 빌드와 CI

- JDK 17과 Android SDK 플랫폼 37이 필요합니다. `compileSdk`가 37이라 플랫폼이 없으면 빌드가 먼저 실패합니다.
- 릴리스 서명은 환경 변수 `ANDROID_KEYSTORE_PATH`·`ANDROID_KEYSTORE_PASSWORD`·`ANDROID_KEY_ALIAS`·`ANDROID_KEY_PASSWORD`가 모두 있을 때만 켜지고, 없으면 서명되지 않은 APK가 나옵니다(정상 동작).
- `.github/workflows/gugudan-release-apk.yml`은 `v*` 태그 푸시(또는 수동 실행) 시 JDK 17·SDK 37을 준비하고 `./gradlew testDebugUnitTest assembleRelease`를 실행한 뒤, `apksigner`로 서명을 검증하고 `app-release.apk`를 GitHub Release에 첨부합니다. 필요한 시크릿은 `KEYSTORE_BASE64`·`KEYSTORE_PASSWORD`·`KEY_ALIAS`·`KEY_PASSWORD` 네 가지입니다.
- 태그 이름에서 `v`를 뗀 값이 `versionName`이 됩니다(`v0.12.0` → `0.12.0`).

## 14. 이 저장소에 없는 것

아래 기술은 현재 코드·의존성에 없습니다. 있는 것처럼 설명하지 않습니다.

- Hilt / Dagger (DI는 수동)
- Navigation Compose / Type-safe routes (화면 전환은 `Screen` + `when`)
- UseCase 클래스 계층 (규칙은 `object`·top-level 함수)
- Retrofit·OkHttp 등 네트워크, DataStore, WorkManager
- 멀티모듈, `app/src/androidTest`, `@Preview` 함수
