# AGENTS.md

이 저장소에서 문서를 읽고, 코드를 고치고, 문서를 쓰는 **AI 에이전트**(Claude Code, Codex, Copilot, Cursor, Gemini 등)가 따르는 규칙입니다. 규칙 자체를 다시 적기보다 **어느 규칙이 어디에 있는지**를 알려 주는 진입점이며, 4절에 PR 전 순서, 5절에 코드 작업 컨벤션을 둡니다.

## 1. 저장소가 단일 진실 공급원(SSOT)

이 저장소에 커밋된 Markdown 문서가 프로젝트의 **단일 진실 공급원(SSOT)**입니다. 앱이 무엇이고, 어떻게 빌드·릴리스하며, 코드를 어떻게 조직하고, 기여가 무엇을 따라야 하고, 문서를 어떻게 쓰는지는 이 파일들에서만 정합니다. 문서는 소스와 함께 저장소에 있습니다.

문서는 두 층으로 나뉘고, 원본은 첫째 층뿐입니다.

- **SSOT — 정본 문서 (1.1).** 저장소 루트와 `docs/` 아래의 프로젝트 Markdown입니다. 규칙, 버전, 경로, 결정은 여기서 정의하고 다른 곳에는 없습니다.
- **파생·가이드 문서 (1.2).** `AGENTS.md`와 GitHub Wiki입니다. SSOT를 따르고, 그 규칙이나 값을 가져와야 하면 인용하거나 링크하며, SSOT가 비워 둔 부분 — 작업을 어떻게 수행하는지, 체크리스트, 작업 방법 — 은 자유롭게 정의할 수 있습니다. 다만 SSOT가 소유한 사실을 결정하는 자리가 되어서는 안 됩니다. 둘이 어긋나면 SSOT가 옳고 가이드 문서를 고칩니다.

### 1.1 SSOT 문서

| 저장소 문서 | 무엇의 원본인가 |
| --- | --- |
| `README.md`, `README_ko.md` | English·한국어 README: 앱 소개, 주요 기능, 스크린샷, 다운로드, 빌드·릴리스 요약 |
| `docs/game-guide.en.md`, `docs/game-guide.ko.md` | 게임 가이드: 연습 범위, 답 입력 방식, 게임 모드, 구구단 표, 화면별 사용법, 오답 노트, 소리·진동 설정 |
| `docs/scoring-stars-and-ranking.en.md`, `docs/scoring-stars-and-ranking.ko.md` | 점수·콤보 공식, 단별 정복 별점, 60초 타임어택 명예의 전당·10문제 최단시간 랭킹 규칙 |
| `docs/architecture.en.md`, `docs/architecture.ko.md` | 아키텍처 및 DB 스키마: 기술 스택, 저장소·패키지 구조와 계층 규칙, 수동 DI, Room DB v1→v4 테이블·마이그레이션, `SharedPreferences`, 테스트 전략, 빌드·CI |
| `docs/release-history.en.md`, `docs/release-history.ko.md` | 릴리스 태그·versionCode·날짜·주요 변경사항 |
| `LICENSE` | GPL-3.0 라이선스 |

### 1.2 파생·가이드 문서

| 문서 | 하는 일 |
| --- | --- |
| `AGENTS.md` | 이 파일: 규칙이 어디 있는지 가리키는 지도, PR 전에 따르는 순서(4절), 코드 작업 컨벤션(5절) |
| GitHub Wiki | SSOT 문서를 열람용으로 요약한 미러. SSOT를 뒤따라 유지합니다(2절) |

## 2. GitHub Wiki는 미러이지 정본이 아니다

- 위키(`gugudan.wiki`)는 GitHub만 제공하는 별도 git 저장소입니다. 클론·릴리스 tarball·오프라인 체크아웃에는 들어오지 않으므로 코드를 오프라인에서 읽는 사람에게는 닿지 않습니다.
- 저장소 문서를 열람용으로 요약한 미러로 읽고, 저장소 문서보다 늦을 수 있다고 여기세요.
- 위키 페이지와 저장소 문서가 어긋나면 **저장소 문서가 이깁니다.** 위키를 고칩니다.
- 프로젝트 규칙·아키텍처 결정·기여 정책을 위키에만 적지 않습니다. 먼저 저장소 문서를 바꾸고, 이어서 맞는 위키 페이지에 반영합니다.

## 3. 문서 규칙

- `README.md`(English)와 `README_ko.md`(한국어)는 1:1로 유지합니다. 한쪽을 바꾸면 같은 변경에서 다른 쪽도 같은 섹션·링크·이미지로 바꿉니다.
- `docs/*.en.md`와 `docs/*.ko.md`도 1:1 쌍입니다. 한쪽을 바꾸면 다른 쪽도 같은 변경에서 바꿉니다.
- 복사하지 말고 링크합니다. 규칙은 하나의 집만 있습니다(1.1절 표). 다른 문서는 가리키기만 하며, 규칙이 옮겨지면 두 벌을 남기지 말고 포인터를 고칩니다.
- `docs/architecture.*.md`의 기술 스택·저장소 구조·DB 스키마 표처럼 사실을 담은 표는 그 문서 하나에만 둡니다. `AGENTS.md`는 그 문서를 인용·링크합니다.
- 화면 문구는 문서가 아닙니다. 사용자에게 보이는 문구는 `app/src/main/res/values/strings.xml`과 `values-en/strings.xml`(1:1)에 있습니다(5.6절).
- 저장소 Markdown은 GitHub에서 렌더링됩니다. 상대 링크는 저장소 기준 경로(`./docs/...`)로 씁니다.

## 4. PR 전에

1. 손대는 영역의 정본 문서를 먼저 읽습니다 — 사용법·규칙은 `docs/game-guide.*.md`·`docs/scoring-stars-and-ranking.*.md`, 구조·스택·DB는 `docs/architecture.*.md`, 릴리스는 `docs/release-history.*.md`.
2. 기준 브랜치는 `main`입니다. `origin/main`에서 브랜치를 따고 PR base도 `main`입니다. 머지는 사람이 합니다. (사용자가 요청한 문서 작업은 예외로 `main`에 직접 반영할 수 있습니다 — 5.7절)
3. 코드를 바꾸면 `./gradlew testDebugUnitTest assembleDebug`가 통과해야 하고, 바꾼 로직에 대응하는 테스트를 같은 PR에 넣습니다.
4. 사용자에게 보이는 문구는 `values/strings.xml`과 `values-en/strings.xml`에 같은 키·포맷 인자로 함께 넣습니다.
5. DB 스키마를 바꾸면 `version` 증가 · `Migration` · `app/schemas/*.json` · 마이그레이션 테스트를 함께 넣습니다.
6. 버전(`versionCode`/`versionName`)은 요청받지 않았으면 올리지 않습니다.
7. 문서가 바뀌면 `README.md` ↔ `README_ko.md`, `docs/*.en.md` ↔ `docs/*.ko.md`의 1:1과 깨진 링크가 없는지 확인하고, 위키 요약도 바뀌면 위키 미러를 고치거나 PR 본문에 남깁니다.
8. 계층 방향(`ui → data/domain/model`, `data → domain/model`, `domain → model`)을 거스르는 참조가 없는지, `model/`·`domain/`에 `import android` / `import androidx`가 새로 들어가지 않았는지 확인합니다.

## 5. 코드 작업 컨벤션

아래는 코드를 고칠 때 따르는 작업 방법입니다. 구조·기술 스택·DB 스키마 같은 사실의 원본은 [아키텍처 및 DB 스키마](./docs/architecture.ko.md)입니다.

### 5.1 손대기 전에

- [docs/architecture.ko.md](./docs/architecture.ko.md)의 1·2·4·5절(개요, 기술 스택, 패키지 구조, 계층 규칙)과 손대는 기능의 정본 문서를 먼저 읽습니다.
- `git fetch origin` 후 `origin/main`에서 브랜치를 땁니다: `feat/`·`fix/`·`docs/`·`build/`·`test/`·`refactor/` 접두사 + kebab-case (예: `feat/wrong-answer-notebook`).
- 손대기 전에 `./gradlew testDebugUnitTest`로 기준선이 통과하는지 확인합니다.
- 요청 범위를 넘는 리팩터링·의존성 추가·버전업은 하지 않습니다. 필요해 보이면 PR 설명에 제안으로 적습니다.
- 이 저장소에 없는 기술(Hilt, Navigation Compose, UseCase 클래스 계층, Retrofit·OkHttp, DataStore, WorkManager, 멀티모듈, `app/src/androidTest`, `@Preview`)은 만들지 않습니다. 목록과 기준은 [docs/architecture.ko.md §14](./docs/architecture.ko.md)에 있습니다.

### 5.2 계층과 의존성

- 계층별 책임·참조 가능 목록과 의존성 방향은 [docs/architecture.ko.md §5](./docs/architecture.ko.md)가 원본입니다. 요약하면 `ui → model, domain, data(Repository 인터페이스)`, `data → model, domain`, `domain → model`, `model → (없음)`입니다.
- 계층을 가로지르는 값은 항상 `model/` 타입으로 주고받고, Entity↔Model 매핑은 `data/`에서 합니다.
- `data/local/WrongAnswerDao.kt`는 복습 해제 기준으로 `domain.WrongAnswerRules.REVIEW_CORRECT_STREAK_TO_RELEASE`를 참조합니다. 규칙 상수를 `data`에 복제하지 말고 이 방향(`data → domain`)을 유지합니다.
- `ui/GugudanViewModel.kt`의 `private fun Application.default*()` 폴백 8개는 기존 코드 호환용입니다. 새 의존성은 이 폴백을 늘리지 않고 `GugudanApplication` 프로퍼티로 추가합니다.
- 새 기능을 넣을 위치: 문제 생성·채점·점수·복습·랭킹 규칙 → `domain/`(순수 함수 또는 `object`), 화면 데이터 구조·상수·화면 상태 → `model/`, DB 스키마·쿼리·영속화 → `data/local/`, 소리·진동·설정 저장 → `data/feedback/`(인터페이스 + `Default*` 구현, 수동 DI는 `GugudanApplication`), 저장소 조합·매핑 → `data/`, 화면·입력·상태 전이 → `ui/`.

### 5.3 Jetpack Compose UI 컨벤션

- `GugudanApp`은 **Stateful 진입점**입니다. `GugudanUiState`·`List<WrongAnswerSummary>`·개수·`onXxx` 콜백만 받고 ViewModel을 직접 참조하지 않습니다. 구독은 `MainActivity`가 `collectAsStateWithLifecycle()`로 하고, 상태와 콜백을 `GugudanApp`에 넘깁니다. 새 상태는 `GugudanViewModel` → `MainActivity` → `GugudanApp` 순으로 연결합니다.
- 화면 컴포저블(`HomeScreen`, `TableScreen`, `WrongAnswerScreen`, `HallOfFameScreen`, `PlayScreen`, `ResultScreen`)과 부품은 **Stateless**이며 화면 컴포저블은 `private`을 유지합니다. ViewModel을 컴포저블 인자로 넘기거나 컴포저블 안에서 `viewModel()`을 호출하지 않습니다.
- 게임 진행 상태의 **단일 진실 공급원은 `GugudanViewModel._uiState`** 하나입니다. 상태 변경은 `_uiState.update { ... }`로만 하고, UI는 `StateFlow<GugudanUiState>`를 읽기만 합니다. 콤보·점수·문제 인덱스·타이머를 컴포저블 안에 따로 두지 않습니다.
- 화면에서 필요한 파생 값은 상태의 계산 프로퍼티(`correctCount`, `wrongRecords`) 또는 `remember(key)`로 계산합니다. 화면 로컬 `remember { mutableStateOf(...) }`는 저장할 필요 없는 일시적 UI 상태(예: 확인 다이얼로그 노출)에만 씁니다.
- 타이머와 지연 이동은 ViewModel의 `timerJob` / `advanceJob`이 담당합니다. 컴포저블에서 `LaunchedEffect`로 게임 루프를 돌리지 않습니다.
- 컴포저블이 `Modifier`를 받으면 **첫 번째 선택 파라미터**로 `modifier: Modifier = Modifier`를 두고 내부 최상위 레이아웃에 그대로 적용합니다. 새로 만드는 컴포저블은 반드시 받고, 기존 컴포저블은 그 화면을 고치는 김에 함께 맞춥니다. 전면 개편 PR은 따로 만들지 않습니다.
- 색은 `ui/theme/Theme.kt`의 토큰(`CoralPrimary`, `CoralContainer`, `TealSecondary`, `TealContainer`, `SunnyTertiary`, `WarmBackground`, `CardSurface`, `InkDark`, `InkMuted`, `CorrectGreen`, `WrongRed`) 또는 `MaterialTheme.colorScheme`을 씁니다. `Color(0xFF...)` 리터럴은 **`Theme.kt` 안에서만** 씁니다. 현재 테마는 **라이트 스킴 하나**이고 다크 테마는 별도 PR로 추가합니다.
- 화면 식별자는 `model/GugudanModels.kt`의 `sealed interface Screen`(`Home`, `Table`, `WrongAnswers`, `HallOfFame`, `Play`, `Result`)입니다. 화면 이동은 ViewModel 함수(`openTable()`, `openWrongAnswers()`, `startGame()`, `exitToHome()`, `exitReviewToNotebook()`)가 `screen`을 바꾸고 `GugudanApp`이 `when (state.screen)`으로 분기합니다.
- 시스템 뒤로 가기는 `GugudanApp`의 `BackHandler` **한 곳**에서만 처리합니다. `enabled = state.screen != Screen.Home`이고, 오답 집중 연습 중이면 `onExitReview`, 그 외에는 `onExitToHome`입니다. 화면별 `BackHandler`를 추가하지 않습니다.
- 새 화면을 추가하는 순서: `Screen`에 `data object` 추가 → ViewModel 함수로 상태 전이 → `GugudanApp`의 `when` 분기 → `private` Stateless 컴포저블 작성.

### 5.4 DI와 영속성

- DI는 `GugudanApplication`이 담당하는 **수동 DI**입니다. ViewModel은 생성자 주입 + 기본 인자를 쓰고 `@JvmOverloads`와 기본 인자를 지우지 않습니다(`MainActivity`의 `by viewModels()`가 인자 없는 생성자를 요구). 새 의존성은 `GugudanApplication`의 `by lazy` 프로퍼티 → ViewModel 생성자 기본 인자 → 테스트 Fake/실제 구현 주입 순서로 추가합니다. Hilt를 도입하지 않습니다.
- Room: `GugudanDatabase.getInstance(context)` 싱글턴(`@Volatile` + `synchronized`)만 사용합니다. 테이블·컬럼·인덱스는 [docs/architecture.ko.md](./docs/architecture.ko.md)의 8절이 원본입니다.
- **스키마 변경 절차** (하나라도 빠지면 안 됨): ① Entity 수정 → ② `@Database(version = N + 1)` → ③ `Migration` 작성 후 `addMigrations(...)` 등록 → ④ KSP가 새로 만든 `app/schemas/me.blog.korn123.gugudan.data.local.GugudanDatabase/N+1.json`을 커밋에 포함 → ⑤ Robolectric 마이그레이션 테스트 추가. `fallbackToDestructiveMigration()`을 추가하지 않습니다. 스키마 내보내기 설정(`exportSchema = true`, `room.schemaLocation`)을 끄지 않습니다.
- DAO는 **`abstract class`** 입니다(`interface` 아님). `@Transaction open suspend fun` 기본 구현을 테스트용 Fake가 상속해 검증합니다. 조회는 `Flow<T>`(관찰) 또는 `suspend`(단발), 쓰기는 `suspend`입니다. `allowMainThreadQueries()`는 테스트에서만 허용합니다.
- 순위 유지(`insert` + `trim`)는 `@Transaction` 안에서 한 번에 처리합니다. 앱의 순위 계산(`domain/HallOfFameRules.kt`, `domain/SpeedRankingRules.kt`)과 DAO의 `ORDER BY`가 같은 순서여야 합니다. 초기화는 지금 고른 조합만 지우고 다른 조합·오답 노트·단별 정복 기록은 건드리지 않습니다.
- `SharedPreferences`는 `gugudan_prefs` 하나이고 키 목록은 [docs/architecture.ko.md](./docs/architecture.ko.md)의 9절이 원본입니다. 키 이름은 쓰는 쪽 `companion object` 상수로만 관리하고 문자열을 직접 적지 않습니다.
- 소리·진동: 피드백 종류는 `FeedbackCue` 하나로 관리하고 어떤 큐를 낼지는 `domain/FeedbackRules.kt`의 순수 함수가 정합니다. 설정을 반영한 재생 계획은 `FeedbackRules.plan(cue, settings)`이 만들고 `FeedbackPlayer.play(plan)`은 그 계획대로만 재생합니다. 콤보 마일스톤 숫자를 화면·ViewModel에 흘리지 않습니다.
- 효과음은 외부 음원 없이 앱 안에서 합성한 `res/raw/sfx_*.wav`(16-bit PCM 모노 22050 Hz)를 씁니다. 새 소리는 같은 규칙의 WAV로 넣고 `SoundHapticFeedbackPlayer`의 `sampleIds`에 등록합니다. 재생 경로는 전부 `runCatching`으로 감싸 장치가 없거나 실패해도 게임이 끊기지 않게 하고, `FeedbackPlayer`는 `GugudanViewModel.onCleared()`에서 `release()`로 반납합니다.

### 5.5 테스트·빌드

- 테스트 전략은 [docs/architecture.ko.md](./docs/architecture.ko.md) 12절, 빌드·CI는 13절, 명령은 [README_ko.md](./README_ko.md)가 원본입니다. 최소 검증은 `./gradlew testDebugUnitTest assembleDebug`입니다.
- 무작위성이 끼는 로직은 `Random(seed)`를 인자로 주입해 재현 가능하게 테스트합니다(`GugudanEngine.generateQuestion(random = Random(42))`).
- 시간이 끼는 로직은 `ElapsedTimeSource`를 가짜 시계로 바꿔 테스트합니다(`SpeedStopwatchTest`). `SystemClock`을 직접 호출하는 코드를 테스트에 넣지 않습니다.
- 새 상태 전이는 가능하면 `model/`의 순수 확장 함수(`startPracticeForDan`, `startReviewSession` 등)로 구현해 테스트를 붙입니다. ViewModel에만 있는 로직은 테스트하기 어렵습니다.
- 로직 변경과 테스트는 **같은 PR**에 넣습니다. `app/build.gradle.kts`의 `testOptions.unitTests.all { systemProperty("java.io.tmpdir", ...) }`는 Robolectric 임시 파일 설정이므로 삭제하지 않습니다.

### 5.6 문자열과 로케일

- 리소스는 `app/src/main/res/values/strings.xml`(한국어 기본)과 `values-en/strings.xml`(영어) **두 벌**입니다. 같은 `name`을 양쪽에 같은 `<string>`·`<plurals>` 개수와 포맷 인자(`%1$d`, `%2$s`)로 1:1 유지합니다. 앱 이름은 `app_name` 하나뿐이고 런처 이름은 한국어 `구구단 게임`, 영어 `Times Table`입니다.
- 화면에 보이는 모든 문구는 `strings.xml` 리소스에 있고 `ui/`에 하드코딩하지 않습니다. `stringResource(...)`, 수량 문구는 `pluralStringResource(...)`로 참조하고, 날짜처럼 기기 로케일을 따라야 하는 값은 로케일 기반 포맷터를 씁니다.
- `model`·`domain`·`ViewModel`은 화면 문구를 갖지 않습니다. 문구를 고르는 조건만 상태로 넘기고 어떤 리소스를 쓸지는 `ui/`가 정합니다.
- 접근성: 아이콘에는 `contentDescription`을 답니다(기존 관례: `stringResource(R.string.action_back_to_home)` = "홈으로"). 장식용 아이콘은 `contentDescription = null`.

### 5.7 Git·커밋 규칙

- 기준 브랜치는 `main`입니다. `origin/main`에서 브랜치를 따고 PR base도 `main`입니다.
- 브랜치 이름: `feat/`, `fix/`, `docs/`, `build/`, `test/`, `refactor/` 접두사 + kebab-case (예: `feat/wrong-answer-notebook`, `docs/add-agents-convention`).
- 커밋 메시지: `type: 한국어 요약` — Conventional Commits 접두사(`feat:`, `fix:`, `docs:`, `build:`, `test:`, `chore:`)를 쓰고 요약은 한국어로 씁니다.
- 커밋 작성자: `Bulbasaur <hanjoongcho@gmail.com>`.
- PR 하나에는 **논리적 변경 하나**만 담습니다. 무관한 포맷팅·이름 변경·의존성 업그레이드를 섞지 않습니다. **머지는 하지 않습니다.** PR 본문은 한국어로: 무엇을 왜 바꿨는지, 검증 명령과 결과, 스크린샷(UI 변경 시), 남은 리스크.
- 사용자가 "PR 없이 `main`에 바로" 반영하라고 하면 문서 변경은 `main`에 직접 커밋할 수 있습니다. 그 밖에는 `main`에 직접 push하거나 PR을 스스로 머지하지 않습니다.
- `git add -A` / `git add .`를 쓰지 말고 **경로를 지정해서** 스테이징합니다. 커밋하면 안 되는 것: JVM 크래시 덤프·리플레이 로그(`hs_err_pid*.log`, `replay_pid*.log`), 빌드 산출물·캐시(`build/`, `app/build/`, `.gradle/`, `.kotlin/`), `local.properties`, 서명 정보(`*.jks`, `*.keystore`, `keystore.properties`, 비밀번호가 적힌 파일), PR 본문 초안·스크래치 파일.

### 5.8 Do / Don't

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
| `main`에서 브랜치를 따 PR을 연다(사용자가 `main` 직접 반영을 요청한 문서 변경은 예외) | PR을 스스로 머지한다 |
