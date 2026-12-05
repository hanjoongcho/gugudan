**한국어** | [English](README.en.md) | [위키](https://github.com/hanjoongcho/gugudan/wiki)

# 구구단 게임 (Gugudan)

[![GitHub Release](https://img.shields.io/github/v/release/hanjoongcho/gugudan?sort=semver&label=release)](https://github.com/hanjoongcho/gugudan/releases)
[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](./LICENSE)
[![Wiki](https://img.shields.io/badge/docs-wiki-blue)](https://github.com/hanjoongcho/gugudan/wiki)

2단부터 9단까지, 그리고 도전 범위에서는 10단부터 19단까지 연습할 수 있는 Jetpack Compose 기반 안드로이드 구구단 게임 앱입니다. 단별 연습·랜덤 퀴즈·60초 타임어택 세 가지 모드와 4지선다·직접 입력 두 가지 답 입력 방식을 제공하며, 점수와 콤보, 정답률, 구구단 표를 한 화면에서 확인할 수 있습니다. 정답·오답·콤보 달성·신기록 순간에는 짧은 효과음과 진동으로 피드백을 주고, 홈·플레이 화면에서 소리와 진동을 각각 끌 수 있습니다. 틀린 문제는 오답 노트에 저장해 두었다가 오답 집중 연습으로 다시 풀어 볼 수 있고, 60초 타임어택 결과는 닉네임과 함께 기기 안 명예의 전당에 남겨 연습 범위·답 입력 방식별 Top 10을 겨룰 수 있습니다. 단별 연습·랜덤 퀴즈를 10문제 모두 맞혀 끝내면 소요 시간을 재어 같은 명예의 전당의 최단시간 Top 10에도 남길 수 있습니다. 화면 문구는 한국어·영어 두 언어를 지원하고, 기기 언어 설정에 따라 자동으로 바뀝니다.

## 문서

더 자세한 사용법과 규칙, 내부 구조는 [위키](https://github.com/hanjoongcho/gugudan/wiki)에 정리해 두었습니다. 이 README는 앱 소개와 설치·빌드를 다루고, 위키는 규칙과 구현 설명을 더 깊게 다룹니다.

| 페이지 | 내용 |
| --- | --- |
| [게임 가이드](https://github.com/hanjoongcho/gugudan/wiki/게임-가이드) | 연습 범위, 답 입력 방식, 게임 모드, 구구단 표, 화면별 사용법, 오답 노트, 소리·진동 설정 |
| [점수·별점·랭킹 규칙](https://github.com/hanjoongcho/gugudan/wiki/점수-별점-및-랭킹-규칙) | 점수·콤보 공식, 단별 정복 별점 기준, 60초 타임어택 명예의 전당과 10문제 최단시간 랭킹 규칙 |
| [아키텍처 및 DB 스키마](https://github.com/hanjoongcho/gugudan/wiki/아키텍처-및-DB-스키마) | 패키지 구조와 계층 규칙, 수동 DI, Room DB v1→v4 테이블·마이그레이션, 테스트 전략, 빌드·CI |
| [릴리스 히스토리](https://github.com/hanjoongcho/gugudan/wiki/릴리스-히스토리) | 릴리스 태그·날짜·주요 변경사항 |

## 다운로드

[![Download APK](https://img.shields.io/badge/Download-APK-FF6B35)](https://github.com/hanjoongcho/gugudan/releases)

- 최신 APK는 [GitHub Releases](https://github.com/hanjoongcho/gugudan/releases/latest)에서 내려받을 수 있습니다. 최신 릴리스는 [v0.9.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.9.0), 첫 릴리스는 [v0.0.1](https://github.com/hanjoongcho/gugudan/releases/tag/v0.0.1)이며, 릴리스마다 `app-release.apk` 파일이 첨부됩니다.
- 릴리스는 SemVer 형식의 `v*` 태그로 배포합니다. 태그를 푸시하면 GitHub Actions가 단위 테스트와 서명된 릴리스 APK 빌드를 수행하고, APK를 GitHub Release에 자동으로 첨부합니다.
- 최소 지원 버전은 Android 8.0(API 26)입니다.

## 스크린샷

<table>
  <tr>
    <td align="center" width="20%"><img src="./docs/images/ko-01-home.png" height="420" alt="홈 화면 - 구구단 표·오답 노트·명예의 전당 카드와 연습 범위, 게임 모드 선택"></td>
    <td align="center" width="20%"><img src="./docs/images/ko-02-wrong-notes.png" height="420" alt="오답 노트 - 틀린 문제 목록과 오답 집중 연습"></td>
    <td align="center" width="20%"><img src="./docs/images/ko-03-play.png" height="420" alt="플레이 화면 - 점수·콤보·진행률과 숫자 키패드"></td>
    <td align="center" width="20%"><img src="./docs/images/ko-04-result.png" height="420" alt="결과 화면 - 점수, 정답, 정확도, 최대 콤보와 5단 정복"></td>
    <td align="center" width="20%"><img src="./docs/images/ko-05-hall-of-fame.png" height="420" alt="명예의 전당 - 60초 타임어택·10문제 최단시간 Top 10과 연습 범위·답 입력 방식 필터"></td>
  </tr>
  <tr>
    <td align="center" width="20%"><b>홈 · 모드 선택</b><br>연습 범위와 게임 모드,<br>구구단 표·명예의 전당</td>
    <td align="center" width="20%"><b>오답 노트</b><br>틀린 문제 목록과<br>오답 집중 연습 시작</td>
    <td align="center" width="20%"><b>플레이 · 직접 입력</b><br>점수·콤보·진행률과<br>숫자 키패드</td>
    <td align="center" width="20%"><b>결과 · 단별 정복</b><br>점수·정확도·최대 콤보와<br>받은 별</td>
    <td align="center" width="20%"><b>명예의 전당</b><br>60초 타임어택·최단시간<br>Top 10과 필터</td>
  </tr>
</table>

## 주요 기능

아래는 기능 요약입니다. 화면별 사용법 전체는 [게임 가이드](https://github.com/hanjoongcho/gugudan/wiki/게임-가이드), 점수·별점·랭킹 계산 규칙은 [점수·별점·랭킹 규칙](https://github.com/hanjoongcho/gugudan/wiki/점수-별점-및-랭킹-규칙)에 정리해 두었습니다.

### 게임 모드

- **연습 범위 선택** — 홈의 `연습 범위`에서 `2~9단`(기본)과 `10~19단`(확장) 중 하나를 고릅니다. `10~19단`을 고르면 단 선택 칩이 `10단`\~`19단`으로 바뀌고, 단별 연습·랜덤 퀴즈·60초 타임어택이 모두 그 범위에서 출제돼요. 확장 범위는 `19 × 19 = 361`까지 나오고, 구구단 표도 `10 × 1` \~ `19 × 19` 전체를 보여 줍니다.
- **단별 연습 (10문제)** — 고른 범위(2\~9단 또는 10\~19단) 안에서 원하는 단을 골라 10문제를 풀어요. 여러 단을 동시에 고를 수 있고, 최소 한 단은 항상 선택된 상태로 유지됩니다. `전체 선택`으로 그 범위의 모든 단을 한 번에 고를 수도 있습니다.
- **구구단 표 (학습표)** — 홈의 `구구단 표` 카드로 들어가면 홈에서 고른 연습 범위(2\~9단 또는 10\~19단)의 단을 골라 `N × 1` \~ `N × 9`(10\~19단은 `N × 19`까지) 전체 식과 답을 한 화면에서 볼 수 있어요. 식을 탭하면 그 줄이 강조되고, 아래 `이 단 연습하기` 버튼으로 지금 고른 답 입력 방식 그대로 해당 단 10문제 연습을 바로 시작합니다.
- **랜덤 퀴즈 (10문제)** — 고른 범위(2\~9단 또는 10\~19단) 전체에서 무작위로 10문제가 출제됩니다.
- **60초 타임어택** — 고른 범위에서 60초 동안 문제가 계속 이어지고, 남은 시간 10초 이하가 되면 시간 배지가 빨간색으로 강조됩니다. 최고 점수는 `SharedPreferences`(`gugudan_prefs` / `best_time_attack_score`)에 저장되어 홈 화면 카드에 표시되고, 기록을 갱신하면 결과 화면 제목이 `신기록 달성!`으로 바뀝니다.
- 단별 연습·랜덤 퀴즈는 10문제를 모두 풀면 자동으로 결과 화면으로 이동합니다.

### 단별 정복 · 별점

- 한 단만 골라 10문제를 끝까지 풀면 정확도에 따라 그 단의 별을 받아요. 100% `★★★`, 80% 이상 `★★☆`, 그 외에는 완료한 것만으로 `★☆☆`입니다.
- 별점과 최고 정확도는 그 단의 최고 기록으로 기기 안 Room DB(`gugudan.db`의 `table_mastery` 테이블)에 저장돼요. 다음 연습이 더 낮은 정확도로 끝나도 이미 받은 별과 최고 정확도는 내려가지 않고 연습 횟수만 늘어납니다.
- 홈 화면의 `2단`\~`9단` 선택 칩에 그 단에 받은 별이 함께 보이고, 칩 아래에 2\~9단 전체에서 모은 별(`N / 24`)과 진행률 막대가 표시돼요.
- 단별 연습 결과 화면에는 `N단 정복` 카드로 이번 정확도·최고 정확도·최고 기록 갱신 여부와 모은 별 합계를 함께 보여 줍니다.
- 여러 단을 한꺼번에 고른 연습, 랜덤 퀴즈, 60초 타임어택, 오답 집중 연습은 한 단의 정확도를 매길 수 없어 별점에 반영되지 않아요.
- 별점은 2\~9단 정복 기준이라 `10~19단` 확장 범위 연습에는 매기지 않습니다. 확장 범위에서는 단 선택 칩에 별 대신 단 이름만 보이고, 모은 별 진행률도 2\~9단 기준(`N / 24`) 그대로입니다.

### 로컬 명예의 전당

- **4개 조합별 Top 10** — 60초 타임어택 결과를 연습 범위(`2~9단` / `10~19단`) × 답 입력 방식(`4지선다` / `직접 입력`) 4개 조합으로 나눠 각각 Top 10을 기기 안 Room DB(`gugudan.db`의 `hall_of_fame_entries` 테이블)에 저장합니다. 점수가 높은 순서로 정렬하고, 점수가 같으면 정확도 → 최대 콤보 → 먼저 달성한 시각 순으로 순위를 정합니다.
- **결과 화면에서 닉네임 등록** — 타임어택이 0점보다 높게 끝나면 결과 화면에 `명예의 전당 등록` 카드가 나타납니다. 닉네임(최대 12자)을 입력해 `등록하기`를 누르면 순위를 알려 주고, 마지막에 입력한 닉네임은 `SharedPreferences`(`gugudan_prefs` / `hall_of_fame_nickname`)에 저장되어 다음 등록 때 미리 채워집니다. 한 판은 한 번만 등록할 수 있고, Top 10에 들지 못하면 점수와 함께 그 사실만 안내합니다.
- **명예의 전당 화면** — 홈의 `명예의 전당` 카드로 들어가면 화면 위쪽 탭에서 `60초 타임어택`과 `10문제 최단시간` 보드를 전환하고, `2~9단`/`10~19단`과 `4지선다`/`직접 입력` 필터를 바꿔 가며 Top 10을 봅니다. 각 항목에 순위, 닉네임, 점수, 정확도, 최대 콤보, 달성 날짜가 기기 로케일에 맞춰 표시되고, 기록이 없으면 빈 상태 안내가 나옵니다.
- **기록 초기화** — 화면 아래 `기록 전체 지우기`는 확인 다이얼로그를 거쳐 지금 고른 보드·조합의 Top 10만 지웁니다. 오답 노트·단별 정복 기록은 그대로 남습니다.

### 10문제 최단시간 랭킹

- **소요 시간 측정** — 단별 연습·랜덤 퀴즈(10문제)를 시작하면 플레이 화면 상단에 소요 시간이 `0.0초`부터 0.1초 단위로 표시됩니다. 시간은 첫 문제가 나온 순간부터 마지막 문제의 답을 제출한 순간까지 세고, 정답 피드백을 기다리는 시간은 넣지 않습니다. 기기 시간을 바꿔도 기록이 튀지 않도록 부팅 후 흐른 시간(`SystemClock.elapsedRealtime()`)을 쓰는 단조 시계로 잽니다.
- **10문제 만점(10/10)만 등록** — 오답을 누르며 빨리 끝내는 꼼수를 막기 위해, 10문제를 **모두 맞혔을 때만** 최단시간 랭킹에 등록할 수 있습니다. 오답이 섞이면 결과 화면에 이번 소요 시간은 그대로 보여 주고, 10문제를 모두 맞혀야 등록할 수 있다고 안내합니다.
- **결과 화면** — 이번 판의 소요 시간과 모드를 카드로 보여 주고, 10문제를 모두 맞혔으면 닉네임을 입력해 랭킹에 남깁니다. 등록한 기록이 1위면 `최단시간 신기록!` 배지가 함께 나오고, Top 10 밖이면 그 사실만 안내합니다. 닉네임은 60초 타임어택과 같은 최근 닉네임(`SharedPreferences` / `hall_of_fame_nickname`)을 함께 씁니다.
- **4개 조합별 Top 10** — 연습 범위(`2~9단` / `10~19단`) × 답 입력 방식(`4지선다` / `직접 입력`) 4개 조합마다 Top 10을 기기 안 Room DB(`gugudan.db`의 `speed_ranking_entries` 테이블)에 저장합니다. 소요 시간이 짧은 순서로 정렬하고, 시간이 같으면 먼저 달성한 시각 순으로 순위를 정합니다.
- **명예의 전당에서 함께 조회** — 명예의 전당 화면 위쪽 탭에서 `10문제 최단시간`을 고르면 범위·입력 방식 필터에 맞는 최단시간 Top 10이 순위, 닉네임, 모드(`단별 연습`/`랜덤 퀴즈`), 달성 날짜, 소요 시간과 함께 표시됩니다.

### 소리 · 진동 피드백

- 정답·오답·콤보 달성·게임 종료/신기록 순간에 짧은 합성 효과음과 진동이 함께 재생됩니다. 정답은 맑게 올라가는 두 음, 오답은 낮게 내려가는 두 음, 5콤보마다(5·10·15…) 짧은 아르페지오, 게임이 끝나면 내려가는 종지음, 최고 점수·최고 별을 갱신하면 팡파르가 울립니다.
- 효과음은 외부 음원 파일 없이 앱 안에서 직접 합성한 16-bit WAV(`res/raw/sfx_*.wav`)를 `SoundPool`로 재생해 지연을 줄였고, 진동은 `VibrationEffect` 파형으로 냅니다. 소리·진동 장치가 없거나 재생에 실패해도 게임은 그대로 진행됩니다.
- 홈 화면 제목 옆과 플레이 화면 상단의 스피커·진동 아이콘으로 **소리**와 **진동**을 각각 끄고 켤 수 있습니다. 설정은 `SharedPreferences`(`gugudan_prefs` / `feedback_sound_enabled`·`feedback_vibration_enabled`)에 저장되어 앱을 다시 켜도 유지되고, 둘 다 끄면 아무 소리·진동도 나지 않습니다.

### 답 입력 방식

- **4지선다** — 정답을 포함한 서로 다른 4개의 보기가 2×2 버튼으로 표시됩니다. 오답 보기는 정답 ±1, ±2, ±10과 이웃한 단의 곱처럼 헷갈리기 쉬운 값에서 뽑아, 눈으로만 찍지 않고 계산하게 만듭니다. 10\~19단에서도 정답 최대 `361`까지 같은 규칙으로 서로 다른 보기 4개를 만듭니다.
- **직접 입력** — 0부터 9까지 숫자 키패드, 지우기(⌫), 확인 버튼으로 답을 입력합니다. 최대 세 자리(`19 × 19 = 361` 대응)까지 입력할 수 있고, 답은 입력한 숫자를 그대로 채점합니다.
- 홈 화면의 분할 버튼에서 다음 게임에 쓸 입력 방식을 미리 고릅니다.

### 점수 · 콤보

- 정답 1문제당 기본 **10점**에 콤보 보너스 **(`콤보-1`) × 2점**이 더해집니다.
- 콤보 보너스는 최대 **+10점**(6콤보 이상)까지만 올라가므로 문제당 최대 **20점**입니다.
- 오답이면 점수를 얻지 못하고 콤보가 0으로 초기화됩니다. 10문제를 모두 맞히고 콤보를 이어 가면 최대 **170점**입니다.
- 정답은 초록색, 오답은 빨간색으로 보기와 피드백 배너가 표시되며, 정답은 0.32초, 오답은 0.7초 뒤 다음 문제로 넘어갑니다. 오답일 때는 정답도 함께 알려 줍니다.

### 결과 · 오답 복습

- 결과 화면에서 **점수 · 정답 수 · 정확도 · 최대 콤보**를 한 장의 카드로 확인합니다. 정확도는 `정답 수 ÷ 푼 문제 수`를 백분율로 표시합니다.
- 정확도에 따라 격려 문구가 달라집니다. (100% · 80% 이상 · 그 외)
- 틀린 문제는 `다시 볼 문제` 목록에 `7 × 4 = 28`, `내 답: 27` 형태로 모아 보여 주어 바로 복습할 수 있습니다.
- `다시 하기`로 같은 설정에서 새 게임을, `홈으로`로 설정 화면을 다시 열 수 있습니다.

### 오답 노트 · 오답 집중 연습

- **오답 노트 (Room 영구 저장)** — 단별 연습·랜덤 퀴즈·타임어택에서 틀린 문제는 기기 안 Room DB(`gugudan.db`의 `wrong_answers` 테이블)에 저장되어 앱을 껐다 켜도 그대로 남습니다. 같은 문제를 또 틀리면 누적 오답 횟수와 최근에 낸 답, 마지막 오답 시각이 갱신되고, 복습에서 맞혀 해제된 뒤 다시 틀리면 목록에 다시 올라옵니다.
- **홈 화면 배지** — 홈의 `오답 노트` 카드에 지금 복습할 오답 개수가 `N개`로 표시되고, `틀린 문제 N개를 모아 다시 풀어요`라고 안내합니다. 복습할 오답이 없으면 `지금은 복습할 오답이 없어요`로 표시됩니다.
- **오답 노트 화면** — 오답을 많이 낸 순서로 목록을 보여 주고, 각 항목에 `7 × 8 = 56` 식과 답, `누적 N회 오답`, 최근에 낸 답, 마지막 오답 날짜를 함께 표시합니다. 항목별로 복습 완료(해제)할 수 있고, `전체 비우기`는 확인 다이얼로그를 거쳐 목록에서만 지웁니다. 누적 오답 기록은 그대로 남습니다.
- **오답 집중 연습** — `오답 집중 연습 시작`을 누르면 복습할 오답에서 중복 없이 섞어 최대 10문제를 출제합니다. 정답을 맞히면 그 문제는 오답 노트에서 해제되고, 틀리면 다시 누적됩니다. 고른 4지선다·직접 입력 방식은 그대로 유지되며, 끝나면 `오답 연습 결과` 화면에서 점수·정확도를 확인하고 `오답 노트`나 `다시 연습`으로 이어 갈 수 있습니다.

## 기술 스택

| 항목 | 내용 |
| --- | --- |
| 언어 | Kotlin 2.4.21 |
| UI | Jetpack Compose (Compose BOM 2026.09.00), Material 3 1.4.0, material-icons-extended 1.7.8 |
| 아키텍처 | MVVM — `AndroidViewModel` + `StateFlow` 기반 단방향 상태 관리, 게임 규칙은 `GugudanEngine`, 오답 노트·복습 규칙은 `WrongAnswerReview`로 분리 |
| 빌드 | Android Gradle Plugin 9.4.1, Gradle 9.6.0, JDK 17 |
| SDK | `compileSdk` 37 / `targetSdk` 37 / `minSdk` 26 |
| 패키지 | `me.blog.korn123.gugudan` |
| 데이터 | Room 2.8.5 (`room-runtime`·`room-ktx`·`room-compiler`) + KSP 2.3.15 — 오답 노트·단별 정복·명예의 전당·최단시간 랭킹 기록을 `gugudan.db`에 영구 저장하고 `app/schemas`에 스키마를 내보냅니다(현재 DB 버전 4, `MIGRATION_1_2`·`MIGRATION_2_3`·`MIGRATION_3_4`). |
| 피드백 | `SoundPool`(합성 WAV `res/raw/sfx_*.wav`) + `VibrationEffect`, 설정은 `SharedPreferences` |
| 테스트 | JUnit 4.13.2, Robolectric 4.18.1, `androidx.test:core` 1.7.0 — 모두 `app/src/test`(JVM), 테스트 클래스 24개와 Fake DAO 4개에 `@Test` 137개 |
| 다국어 | 화면 문구는 `res/values/strings.xml`(한국어)·`res/values-en/strings.xml`(영어)에 1:1로 분리하고 Compose `stringResource()`·`pluralStringResource()`로 참조합니다. |
| CI | GitHub Actions — `v*` 태그 푸시 시 테스트·서명 APK 빌드·Release 자동 배포 |
| 라이선스 | GPL-3.0 |

## 프로젝트 구조

아래는 폴더 요약입니다. 패키지별 역할과 계층 규칙, DB 테이블·마이그레이션은 [아키텍처 및 DB 스키마](https://github.com/hanjoongcho/gugudan/wiki/아키텍처-및-DB-스키마)에 정리해 두었습니다.

```text
gugudan/
├── app/
│   ├── build.gradle.kts                     # 앱 모듈 설정 (SDK, 릴리스 서명, 버전, 의존성)
│   ├── schemas/
│   │   └── me.blog.korn123.gugudan.data.local.GugudanDatabase/
│   │       ├── 1.json                       # Room 스키마 내보내기 (마이그레이션 이력)
│   │       ├── 2.json                       # 단별 정복 테이블 추가 버전
│   │       ├── 3.json                       # 명예의 전당 테이블 추가 버전
│   │       └── 4.json                       # 10문제 최단시간 랭킹 테이블 추가 버전
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/me/blog/korn123/gugudan/
│       │   │   ├── GugudanApplication.kt     # 수동 DI 진입점 (Room DB·오답 노트·단별 정복·피드백 Repository와 플레이어 생성)
│       │   │   ├── MainActivity.kt           # Compose 진입점, ViewModel 연결
│       │   │   ├── data/
│       │   │   │   ├── WrongAnswerRepository.kt  # 오답 저장·복습 해제·전체 비우기
│       │   │   │   ├── TableMasteryRepository.kt # 단별 최고 별점·정확도 기록
│       │   │   │   ├── HallOfFameRepository.kt   # 60초 타임어택 기록 등록·Top 10 조회·초기화
│       │   │   │   ├── HallOfFameNicknameRepository.kt # 최근 등록 닉네임 저장 (SharedPreferences)
│       │   │   │   ├── SpeedRankingRepository.kt # 10문제 최단시간 기록 등록·Top 10 조회·초기화
│       │   │   │   ├── SystemElapsedTimeSource.kt # 부팅 후 흐른 시간 기반 단조 시계
│       │   │   │   ├── feedback/
│       │   │   │   │   ├── FeedbackPlayer.kt     # SoundPool·VibrationEffect로 소리·진동 재생
│       │   │   │   │   └── FeedbackSettingsRepository.kt # 소리·진동 설정 저장 (SharedPreferences)
│       │   │   │   └── local/
│       │   │   │       ├── GugudanDatabase.kt    # Room DB (version 4, 1→2·2→3·3→4 마이그레이션)
│       │   │   │       ├── WrongAnswerDao.kt     # 오답 노트 SQL 쿼리
│       │   │   │       ├── WrongAnswerEntity.kt  # 오답 노트 엔티티 (복합 키 left·right)
│       │   │   │       ├── TableMasteryDao.kt    # 단별 정복 기록 SQL 쿼리
│       │   │   │       ├── TableMasteryEntity.kt # 단별 정복 엔티티 (키 dan)
│       │   │   │       ├── HallOfFameDao.kt      # 명예의 전당 순위 조회·Top 10 유지 SQL
│       │   │   │       ├── HallOfFameEntryEntity.kt # 명예의 전당 기록 엔티티 (자동 증가 id)
│       │   │   │       ├── SpeedRankingDao.kt    # 최단시간 순위 조회·Top 10 유지 SQL
│       │   │   │       └── SpeedRankingEntryEntity.kt # 최단시간 기록 엔티티 (자동 증가 id)
│       │   │   ├── domain/
│       │   │   │   ├── GugudanEngine.kt      # 문제·보기 생성, 점수 계산 규칙
│       │   │   │   ├── FeedbackRules.kt      # 정답·오답·콤보·신기록 피드백 판정 규칙
│       │   │   │   ├── TableMasteryRules.kt  # 단별 별점 기준·최고 기록 갱신 규칙
│       │   │   │   ├── HallOfFameRules.kt    # 명예의 전당 순위 정렬·Top 10 컷오프·닉네임 규칙
│       │   │   │   ├── SpeedRankingRules.kt  # 최단시간 만점 조건·소요 시간 포맷·순위 정렬·Top 10 규칙
│       │   │   │   ├── SpeedStopwatch.kt     # 단조 시계(ElapsedTimeSource) 기반 소요 시간 측정
│       │   │   │   └── WrongAnswerReview.kt  # 복습 문제 구성 규칙 (중복 제거·최대 10문제)
│       │   │   ├── model/
│       │   │   │   ├── GugudanModels.kt      # 게임 모드·입력 방식·화면·UI 상태
│       │   │   │   ├── FeedbackSettings.kt   # 피드백 종류·소리/진동 설정·재생 계획 모델
│       │   │   │   ├── TableMastery.kt       # 단별 최고 별점·정확도 모델
│       │   │   │   ├── HallOfFame.kt         # 명예의 전당 기록·조합·등록 결과 모델
│       │   │   │   ├── SpeedRanking.kt       # 최단시간 기록·조합·등록 결과 모델
│       │   │   │   └── WrongAnswerSummary.kt # 오답 노트 화면용 요약 모델
│       │   │   └── ui/
│       │   │       ├── GugudanApp.kt         # 홈 / 구구단 표 / 오답 노트 / 명예의 전당 / 플레이 / 결과 화면
│       │   │       ├── GugudanViewModel.kt   # 게임 진행, 타이머, 최고 점수·오답 노트·명예의 전당 연동
│       │   │       └── theme/Theme.kt        # 색상 및 Material 3 테마
│       │   └── res/                          # 화면 문구(한/영), 아이콘, 테마, 효과음(raw/sfx_*.wav)
│       └── test/java/me/blog/korn123/gugudan/
│           ├── FakeHallOfFameDao.kt          # 명예의 전당 DAO 테스트용 페이크 구현
│           ├── FakeSpeedRankingDao.kt        # 최단시간 랭킹 DAO 테스트용 페이크 구현
│           ├── FakeTableMasteryDao.kt        # 단별 정복 DAO 테스트용 페이크 구현
│           ├── FakeWrongAnswerDao.kt         # DAO 테스트용 페이크 구현
│           ├── FeedbackRulesTest.kt          # 정답·오답·콤보·신기록 피드백 판정 테스트
│           ├── FeedbackSettingsRepositoryTest.kt # 소리·진동 설정 저장·유지 테스트
│           ├── GugudanDatabaseMigrationTest.kt # 버전 1→2·2→3·3→4 마이그레이션 테스트
│           ├── GugudanEngineTest.kt          # 문제 생성·점수 계산 단위 테스트
│           ├── HallOfFameNicknameRepositoryTest.kt # 최근 닉네임 저장·정규화 테스트
│           ├── HallOfFameRepositoryTest.kt   # 명예의 전당 등록·Top 10 유지·조합 분리 테스트
│           ├── HallOfFameRoomTest.kt         # Robolectric 위 명예의 전당 영속성 테스트
│           ├── HallOfFameRulesTest.kt        # 순위 정렬·Top 10 컷오프·닉네임 규칙 테스트
│           ├── HallOfFameSessionTest.kt      # 명예의 전당 등록 가능 조건·정확도 계산 테스트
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
├── docs/images/                              # README 스크린샷 (홈·오답 노트·플레이·결과·명예의 전당, 한국어/영어)
├── gradle/
│   ├── libs.versions.toml                    # 의존성 버전 카탈로그
│   └── wrapper/gradle-wrapper.properties
├── .github/workflows/gugudan-release-apk.yml # 릴리스 APK 빌드·배포 워크플로
├── AGENTS.md                                 # AI 코딩 에이전트용 작업 컨벤션
├── README.md                                 # README (한국어)
├── README.en.md                              # README (English)
├── LICENSE                                   # GPL-3.0
├── build.gradle.kts
├── settings.gradle.kts
└── gradlew / gradlew.bat
```

## 빌드 및 테스트

Android SDK(플랫폼 37)와 JDK 17이 필요합니다.

```bash
# 단위 테스트 (문제 생성, 보기 중복 여부, 점수 계산 규칙, 피드백 판정, 설정 저장, 명예의 전당 순위)
./gradlew testDebugUnitTest

# 디버그 APK 빌드 → app/build/outputs/apk/debug/
./gradlew assembleDebug

# 릴리스 APK 빌드 → app/build/outputs/apk/release/
./gradlew assembleRelease
```

릴리스 빌드는 다음 네 가지 환경 변수가 모두 있을 때만 서명됩니다. 값이 없으면 서명되지 않은 APK가 만들어집니다.

```bash
export ANDROID_KEYSTORE_PATH=/path/to/release.jks
export ANDROID_KEYSTORE_PASSWORD=********
export ANDROID_KEY_ALIAS=********
export ANDROID_KEY_PASSWORD=********
./gradlew assembleRelease
```

버전은 `-PversionCode`, `-PversionName`으로 지정할 수 있습니다. 값이 없으면 현재 앱 버전인 `versionCode 10`, `versionName v0.9.0`으로 빌드됩니다.

```bash
./gradlew assembleRelease -PversionCode=8 -PversionName=v0.7.0
```

## 릴리스 배포

지금까지의 릴리스 태그·날짜·주요 변경사항은 [릴리스 히스토리](https://github.com/hanjoongcho/gugudan/wiki/릴리스-히스토리)에 정리해 두었습니다.

`v*` 형식의 SemVer 태그를 푸시하면 `.github/workflows/gugudan-release-apk.yml` 워크플로가 실행됩니다.

```bash
git tag v0.9.0
git push origin v0.9.0
```

1. JDK 17과 Android SDK(플랫폼 37)를 준비하고, `KEYSTORE_BASE64` 시크릿을 디코딩해 키스토어를 만듭니다.
2. 태그 이름에서 `v`를 뗀 값을 `versionName`으로 사용해 `./gradlew testDebugUnitTest assembleRelease`를 실행합니다. (`v0.9.0` → `versionName 0.9.0`)
3. `apksigner`로 APK 서명을 검증한 뒤 `app-release.apk`를 아티팩트로 업로드하고, 태그 이름으로 GitHub Release를 만들어 APK와 자동 생성된 릴리스 노트를 첨부합니다.

워크플로를 수동 실행할 때는 `release_tag` 입력에 태그를 넣으면 같은 과정을 거쳐 Release가 만들어지고, 비워 두면 APK 아티팩트만 업로드됩니다. 필요한 시크릿은 `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` 네 가지입니다.

## 라이선스

이 프로젝트는 [GNU General Public License v3.0](./LICENSE)을 따릅니다.
