**한국어** | [English](release-history.en.md) | [README](../README_ko.md)

# 릴리스 히스토리

`hanjoongcho/gugudan`은 SemVer 형식의 `v*` 태그로 배포합니다. 태그를 푸시하면 GitHub Actions가 단위 테스트와 서명된 릴리스 APK 빌드를 수행하고 `app-release.apk`를 Release에 첨부합니다. 아래 날짜는 GitHub Release 공개 시각을 한국 시간(Asia/Seoul)으로 옮긴 값이고, versionCode·DB 버전은 각 태그의 `app/build.gradle.kts`와 `GugudanDatabase.kt`에서 확인했습니다.

| 버전 | versionCode | 배포(KST) | DB 버전 | 주요 변경 | PR |
| --- | --- | --- | --- | --- | --- |
| [v0.0.1](https://github.com/hanjoongcho/gugudan/releases/tag/v0.0.1) | 1 | 2026-12-04 11:56 | — | 첫 릴리스. 서명 Release APK 빌드 설정. | [#7](https://github.com/hanjoongcho/gugudan/pull/7) |
| [v0.1.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.1.0) | 2 | 2026-12-04 13:51 | — | 구구단 표(2\~9단 학습표) 화면 추가. README에 스크린샷·기능·빌드 안내 추가와 스크린샷 4장 크기 통일. | [#8](https://github.com/hanjoongcho/gugudan/pull/8), [#9](https://github.com/hanjoongcho/gugudan/pull/9), [#10](https://github.com/hanjoongcho/gugudan/pull/10) |
| [v0.2.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.2.0) | 3 | 2026-12-04 17:58 | 1 | 오답 노트(Room) 저장과 오답 집중 연습 모드 추가. `wrong_answers` 테이블 도입. | [#11](https://github.com/hanjoongcho/gugudan/pull/11) |
| [v0.3.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.3.0) | 4 | 2026-12-05 13:49 | 2 | 단별 정복 별점·최고 정확도 저장과 홈/결과 화면 표시. `table_mastery` 테이블과 `MIGRATION_1_2` 추가. AI 코딩 에이전트용 `AGENTS.md` 컨벤션 추가. | [#12](https://github.com/hanjoongcho/gugudan/pull/12), [#13](https://github.com/hanjoongcho/gugudan/pull/13) |
| [v0.4.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.4.0) | 5 | 2026-12-05 15:01 | 2 | 정답·오답·콤보·신기록 효과음·진동 피드백과 음소거 토글 (이슈 #4). | [#14](https://github.com/hanjoongcho/gugudan/pull/14) |
| [v0.5.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.5.0) | 6 | 2026-12-05 15:35 | 2 | 10\~19단 확장 범위와 3자리 정답 지원 (이슈 #5). 최대 정답 `19 × 19 = 361`. | [#15](https://github.com/hanjoongcho/gugudan/pull/15) |
| [v0.6.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.6.0) | 7 | 2026-12-05 15:56 | 2 | 화면 문구를 `strings.xml`(한/영)로 추출해 다국어 지원. | [#16](https://github.com/hanjoongcho/gugudan/pull/16) |
| [v0.7.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.7.0) | 8 | 2026-12-05 17:18 | 3 | 60초 타임어택 로컬 명예의 전당과 Room DB 3 마이그레이션(`hall_of_fame_entries`, `MIGRATION_2_3`). README·`AGENTS.md`를 v0.6.0 기준으로 현행화. | [#17](https://github.com/hanjoongcho/gugudan/pull/17), [#20](https://github.com/hanjoongcho/gugudan/pull/20) |
| [v0.8.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.8.0) | 9 | 2026-12-05 18:59 | 4 | 10문제 최단시간 측정과 범위·입력 방식별 최단시간 랭킹(이슈 #19). `speed_ranking_entries` 테이블과 `MIGRATION_3_4` 추가. | [#21](https://github.com/hanjoongcho/gugudan/pull/21) |
| [v0.9.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.9.0) | 10 | 2026-12-05 20:03 | 4 | 영문 명예의 전당 보드 탭·기록 요약 줄바꿈 정리, README·`AGENTS.md` 현행화, README 스크린샷을 최신 홈·명예의 전당 화면으로 교체. | [#22](https://github.com/hanjoongcho/gugudan/pull/22), [#23](https://github.com/hanjoongcho/gugudan/pull/23), [#24](https://github.com/hanjoongcho/gugudan/pull/24) |
| [v0.10.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.10.0) | 11 | 2026-12-23 05:58 | 4 | 고양이 `3×4` 런처 아이콘 적용과 앱 primary 색을 런처 청록 계열로 맞춘 테마 변경. README에 런처 아이콘 추가. | [#25](https://github.com/hanjoongcho/gugudan/pull/25) |
| [v0.11.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.11.0) | 12 | 2026-12-23 06:40 | 4 | 앱 테마를 원래 코랄(`#FF6B35`)로 되돌리고 고양이 `3×4` 런처 아이콘을 코랄 컬러로 맞춤. | [#27](https://github.com/hanjoongcho/gugudan/pull/27) |
| [v0.12.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.12.0) | 13 | 2026-12-23 07:05 | 4 | 런처 앱 이름 변경 — 한국어 `구구단 게임`, 영어 `Times Table`. **현재 최신 릴리스.** | [#28](https://github.com/hanjoongcho/gugudan/pull/28) |

## 흐름 요약

- **2026-12-04** — 프로젝트 시작과 첫 배포(v0.0.1), 구구단 표(v0.1.0), 오답 노트(v0.2.0)까지 하루에 세 번 배포했습니다.
- **2026-12-05** — 단별 정복(v0.3.0) → 소리·진동(v0.4.0) → 10\~19단 확장(v0.5.0) → 다국어(v0.6.0) → 명예의 전당(v0.7.0) → 최단시간 랭킹(v0.8.0) → 문서·스크린샷 정비(v0.9.0) 순으로 일곱 번 배포했습니다.
- **2026-12-23** — 고양이 `3×4` 런처 아이콘과 청록 테마(v0.10.0) → 코랄 테마 원복과 코랄 고양이 아이콘(v0.11.0) → 런처 앱 이름 `구구단 게임`·`Times Table` 변경(v0.12.0) 순으로 세 번 배포했습니다.
- **DB는 v0.2.0의 1 → v0.3.0의 2 → v0.7.0의 3 → v0.8.0의 4**로 세 번 확장했고, 이후 v0.9.0~v0.12.0 릴리스는 DB 버전 4를 그대로 유지했습니다. 매 확장마다 `CREATE TABLE IF NOT EXISTS` 마이그레이션과 스키마 JSON(`app/schemas/.../N.json`), Robolectric 마이그레이션 테스트를 함께 넣었습니다. 자세한 스키마는 [아키텍처 및 DB 스키마](architecture.ko.md)에 있습니다.

## 릴리스 만들기

```bash
git tag v0.12.0
git push origin v0.12.0
```

1. GitHub Actions가 JDK 17과 Android SDK(플랫폼 37)를 준비하고 `KEYSTORE_BASE64` 시크릿을 디코딩해 키스토어를 만듭니다.
2. 태그 이름에서 `v`를 뗀 값을 `versionName`으로 사용해 `./gradlew testDebugUnitTest assembleRelease`를 실행합니다(`v0.12.0` → `0.12.0`).
3. `apksigner`로 APK 서명을 검증하고 `app-release.apk`를 아티팩트로 올린 뒤, 태그 이름으로 GitHub Release를 만들어 APK와 자동 생성된 릴리스 노트를 첨부합니다.

각 릴리스의 전체 변경 목록은 Release 페이지의 `Full Changelog` 링크(예: [v0.11.0...v0.12.0](https://github.com/hanjoongcho/gugudan/compare/v0.11.0...v0.12.0))에서 볼 수 있습니다.
