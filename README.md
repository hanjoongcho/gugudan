# 구구단 게임 (Gugudan)

2단부터 9단까지 연습할 수 있는 Jetpack Compose 기반 안드로이드 구구단 게임 앱입니다.

## 주요 기능

- **단별 연습**: 원하는 단만 골라서 10문제 풀기
- **랜덤 퀴즈**: 2~9단 전체에서 무작위 10문제 풀기
- **60초 타임어택**: 제한 시간 60초 안에 연속 콤보로 최고 점수 도전 (`SharedPreferences` 최고 점수 저장)
- **답 입력 방식 전환**: 4지선다 / 직접 숫자 키패드 입력
- **오답 복습**: 게임 종료 후 틀린 문제와 내 답을 모아 확인

## 프로젝트 구성

- Package: `me.blog.korn123.gugudan`
- Min SDK: `26` / Target & Compile SDK: `37`
- UI: Jetpack Compose + Material 3
