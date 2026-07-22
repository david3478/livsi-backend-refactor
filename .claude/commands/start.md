---
description: implementation_plan.md를 기반으로 GitHub Issue를 생성하고 main에서 작업 브랜치를 생성한 뒤 구현을 시작합니다.
usage: /start [issue_number]
---

# 🛠️ Implementation Start

`implementation_plan.md`를 기반으로 작업을 시작합니다.

이 프로젝트는 개인 프로젝트이므로 다음 규칙을 사용합니다.

- 기본 브랜치: `main`
- 작업 브랜치: `{type}/{short-slug}`
  - 예: `feat/video-export-api`
  - 예: `fix/login-token-error`
  - 예: `refactor/video-service-cleanup`
- GitHub Issue는 생성하거나 기존 Issue를 사용합니다.
- Jira는 사용하지 않습니다.
- 한 번에 하나의 체크박스 항목만 구현합니다.
- 커밋은 사용자가 명시적으로 요청하기 전까지 실행하지 않습니다.

---

## 0. 현재 상태 확인

먼저 현재 브랜치와 작업 상태를 확인합니다.

```bash
git branch --show-current
git status
gh auth status
```

작업 트리에 사용자의 미커밋 변경사항이 있으면 즉시 중단하고 사용자에게 확인합니다.

사용자 승인 없이 아래 명령을 실행하지 않습니다.

```bash
git stash
git restore
git reset
git clean
```

---

## 1. Issue Skill 실행

작업 시작 시 `issue` 스킬을 사용합니다.

분기:

- `/start 12`처럼 Issue 번호가 인자로 전달된 경우: 기존 GitHub Issue를 사용합니다.
- 인자가 없는 경우: `implementation_plan.md`를 읽고 새 GitHub Issue를 생성합니다.

`issue` 스킬은 다음 작업을 수행합니다.

1. GitHub Issue 생성 또는 기존 Issue 조회
2. `main` 브랜치 최신화
3. `{type}/{short-slug}` 형식의 작업 브랜치 생성 또는 이동
4. Evidence 파일 초기화

---

## 2. Evidence 파일 확인

현재 브랜치명을 확인합니다.

```bash
git branch --show-current
```

브랜치명에서 `/`를 `__`로 치환한 evidence 파일을 사용합니다.

예:

```text
feat/video-export-api
→ .claude/evidence/feat__video-export-api.md
```

파일이 없으면 새로 생성합니다.

```md
# Evidence: {branch}

> 브랜치: {branch}
> 시작일: {오늘 날짜}

## GitHub Issue
- Issue: #{issue_number}
- Title: {issue_title}

## 작업 로그
```

파일이 이미 존재하면 초기화하지 않고 이어서 누적합니다.

---

## 3. 계획 스캔

`implementation_plan.md`를 읽고 미완료 체크박스(`[ ]`) 항목을 찾습니다.

가장 상단의 미완료 항목 하나만 이번 작업 목표로 삼습니다.

---

## 4. 구현

선택한 체크박스 항목과 관련된 코드를 분석한 뒤 최소 범위로 구현합니다.

원칙:

- 한 번에 하나의 체크박스 항목만 구현합니다.
- 사용자가 요청하지 않은 대규모 리팩토링은 하지 않습니다.
- 기존 동작을 깨뜨릴 가능성이 있으면 구현을 중단하고 사용자에게 보고합니다.
- `.env`, API Key, DB Password, JWT Secret 등 민감정보는 출력하거나 evidence에 기록하지 않습니다.
- 커밋은 사용자가 승인하기 전까지 하지 않습니다.
- 불필요한 테스트 파일을 만들지 않습니다. 프로젝트의 기존 테스트 스타일을 먼저 확인합니다.

---

## 5. 검증

구현 후 필요한 검증을 수행합니다.

우선순위:

1. 관련 단위 테스트
2. 필요한 경우 전체 테스트
3. 필요한 경우 로컬 API 테스트

검증은 가능하면 `/verify` 커맨드의 기준을 따릅니다.

Windows 환경 예시:

```powershell
.\gradlew test
```

검증 결과는 evidence에 기록합니다.

---

## 6. 체크박스 업데이트

검증이 통과하면 `implementation_plan.md`의 해당 항목을 `[ ]`에서 `[x]`로 변경합니다.

---

## 7. Evidence 누적

작업 단위마다 evidence에 아래 형식으로 기록합니다.

```md
## ✅ {작업 제목}

**구현 내용**
- 수정/생성 파일
- 핵심 변경 사항

**검증 결과**
- 실행한 명령
- 성공/실패 결과

**특이사항**
- 설계 변경, 트레이드오프, 후속 작업
```

---

## 8. 완료 보고

사용자에게 다음을 보고합니다.

- 완료한 체크박스 항목
- 수정/생성한 파일
- 실행한 테스트
- 남은 작업
- 추천 커밋 메시지

커밋은 사용자가 명시적으로 요청하기 전까지 실행하지 않습니다.
