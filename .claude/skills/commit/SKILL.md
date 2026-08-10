---
name: commit
description: "Git 커밋 메시지를 프로젝트 표준 양식(type: 제목, 본문 글머리 기호, IssueNum 꼬리말)에 맞게 작성합니다."
allowed-tools: Bash, Read
---

# Commit Convention Skill

## 목적

작업 완료 후 Git 커밋 메시지가 프로젝트 표준 구조를 따르도록 합니다.

이 스킬은 커밋 메시지를 제안하거나 커밋이 필요한 상황에서 사용합니다.

사용자가 명시적으로 승인하기 전에는 `git add`와 `git commit`을 실행하지 않습니다.

---

## 커밋 템플릿 참조

커밋 메시지를 작성하기 전에 아래 템플릿 파일을 먼저 읽습니다.

- `.claude/templates/commit_template.txt`

템플릿의 기본 형식을 유지하되, 실제 커밋 메시지는 이 스킬의 규칙에 따라 완성합니다.

템플릿 파일은 커밋 메시지의 뼈대만 제공합니다.

Stage 대상 파일 판단, Issue 번호 확인, 민감정보 제외, 사용자 승인 절차는 이 스킬의 규칙을 우선합니다.

---

## 커밋 메시지 구조

커밋 메시지는 반드시 아래 3단 구조를 따릅니다.

```text
<type>: <제목>

- <작업 내용 1>
- <작업 내용 2>
- <작업 내용 3>

IssueNum: #<이슈번호>
```

---

## 1. 제목

형식:

```text
<type>: <제목>
```

허용 type:

```text
feat / fix / refactor / style / docs / test / chore
```

규칙:

- 제목은 한 줄로 작성합니다.
- 끝에 마침표를 붙이지 않습니다.
- 가능하면 50자 이내로 작성합니다.
- 무엇을 변경했는지 명확히 드러냅니다.
- 브랜치명이 `{type}/{short-slug}` 형식이면 type은 브랜치명에서 우선 추출합니다.
- 브랜치명에서 type을 판단할 수 없으면 GitHub Issue, evidence, 변경 내용을 기준으로 추론합니다.
- type을 확정할 수 없으면 사용자에게 확인합니다.

예:

```text
feat: 영상 생성 작업 디렉토리 격리 적용
fix: 로그인 토큰 만료 처리 오류 수정
refactor: 영상 병합 서비스 경로 생성 책임 분리
```

---

## 2. 본문

제목 아래에 빈 줄 1개를 둡니다.

변경 내용을 글머리 기호로 작성합니다.

```text
- VideoTaskWorker에서 jobId 기반 작업 디렉토리 생성
- 영상 생성 중간 산출물을 temp_jobs/{jobId} 하위로 격리
- 작업 성공/실패 시 임시 디렉토리 정리 보장
```

규칙:

- 각 항목은 `- `로 시작합니다.
- 구현 파일명보다 변경 의도를 우선 설명합니다.
- 너무 사소한 변경까지 과도하게 나열하지 않습니다.
- 가능하면 2~5개 항목으로 요약합니다.
- 테스트 또는 검증 방식이 중요한 작업이면 본문에 검증 내용을 1개 항목으로 포함할 수 있습니다.

---

## 3. Footer

본문 아래에 빈 줄 1개를 둡니다.

반드시 관련 GitHub Issue 번호를 포함합니다.

```text
IssueNum: #12
```

Issue 번호 확인 우선순위:

1. 현재 브랜치에 해당하는 evidence 파일
    - `/`를 `__`로 치환
    - 예: `feat/video-export-api` → `.claude/evidence/feat__video-export-api.md`
2. evidence에 기록된 GitHub Issue 번호
3. 최근 커밋 메시지의 `IssueNum: #숫자`
4. 최근 커밋 메시지의 `Closes #숫자`
5. 사용자에게 직접 확인

Issue를 닫는 문구가 필요한 경우에는 PR 본문에서 `Closes #12`를 사용하고, 커밋 메시지에는 `IssueNum: #12`를 유지합니다.

---

## Stage 대상 파일 판단 원칙

커밋 전 변경 파일을 반드시 분류합니다.

분류 기준으로 아래 자료를 확인합니다.

- 현재 브랜치명
- 현재 GitHub Issue
- `implementation_plan.md`
- `.claude/evidence/{branch}.md`
- `git status`
- `git diff --stat`
- 실제 변경 내용

---

### 1. 기본 포함 가능 파일

다음 파일은 현재 작업 내용과 직접 관련이 명확한 경우 stage 후보에 포함할 수 있습니다.

- `src/**`
- `build.gradle`
- `settings.gradle`
- `Dockerfile`
- `../../../compose.local.yml`
- `.github/**`
- `.claude/commands/**`
- `.claude/skills/**`
- `.claude/templates/**`
- 테스트 코드 및 테스트 리소스
- 문서 작업 Issue에서 명시된 문서 파일

단, 위 경로에 있어도 현재 Issue 또는 `implementation_plan.md`와 관련이 불명확하면 사용자에게 확인합니다.

---

### 2. 기본 제외 파일

다음 파일은 사용자 승인 없이 stage하지 않습니다.

- `.env`
- `.env.*`
- `.claude/evidence/*.md`
- `.claude/settings.json`
- `.claude/settings.local.json`
- `.claude/local-secrets.json`
- `implementation_plan.md`
- `walkthrough.md`
- 로그 파일
- API 테스트 결과 파일
- 임시 다운로드 파일
- 빌드 산출물
- IDE 개인 설정 파일
- 영상/이미지/오디오 테스트 산출물
- 생성 출처가 불명확한 untracked 파일

---

### 3. 관련성 불명확 파일

다음 경우에는 AI가 임의로 판단하지 않고 사용자에게 확인합니다.

- 현재 Issue 또는 evidence와 직접 관련이 불명확한 파일
- 사용자가 요청한 작업 범위를 벗어난 파일
- 다른 기능의 변경으로 보이는 파일
- 실수로 수정된 설정 파일로 보이는 파일
- 자동 포맷팅으로 변경된 대량 파일
- 생성 출처가 불명확한 untracked 파일
- `.claude` 또는 `.github` 내부 파일이지만 이번 작업 목적과 직접 관련이 불명확한 파일
- Docker, Gradle, 설정 파일처럼 영향 범위가 큰 파일

사용자 확인 형식:

```md
## Stage 여부 확인 필요

다음 파일은 현재 작업과의 관련성이 불명확합니다.

- `파일경로`: 관련성이 애매한 이유
- `파일경로`: 관련성이 애매한 이유

이 파일들을 이번 커밋에 포함할까요?

선택:
1. 포함
2. 제외
3. 파일별로 지정
```

사용자 답변 전에는 해당 파일을 stage하지 않습니다.

---

## Commit 승인 요청 형식

커밋 실행 전에 사용자에게 아래 형식으로 보여주고 승인을 받습니다.

```md
## 생성 예정 Commit

### Stage 예정 파일
- `파일경로`
- `파일경로`

### 제외 예정 파일
- `파일경로`: 제외 사유
- `파일경로`: 제외 사유

### 확인 필요 파일
- `파일경로`: 확인 필요 사유

### 커밋 메시지

```text
<type>: <제목>

- <작업 내용 1>
- <작업 내용 2>
- <작업 내용 3>

IssueNum: #<이슈번호>
```


확인 필요 파일이 하나라도 있으면 사용자 답변 전까지 `git add`를 실행하지 않습니다.

---

## 커밋 명령 예시

PowerShell에서는 여러 `-m` 옵션을 사용하는 방식을 권장합니다.

```powershell
git add <file1> <file2>

git commit `
  -m "feat: 영상 생성 작업 디렉토리 격리 적용" `
  -m "- VideoTaskWorker에서 jobId 기반 작업 디렉토리 생성
- 영상 생성 중간 산출물을 temp_jobs/{jobId} 하위로 격리
- 작업 성공/실패 시 임시 디렉토리 정리 보장

IssueNum: #12"
```

---

## 금지 사항

- 사용자 승인 없이 `git add`를 실행하지 않습니다.
- 사용자 승인 없이 `git commit`을 실행하지 않습니다.
- `git add .`는 사용하지 않는 것을 원칙으로 하며, 필요한 파일만 명시적으로 stage합니다.
- 현재 작업과 관련성이 불명확한 파일은 사용자 확인 없이 stage하지 않습니다.
- untracked 파일은 생성 목적이 명확하지 않으면 사용자 확인 없이 stage하지 않습니다.
- `.env`, `.env.*`, 로그 파일, API 테스트 산출물, 빌드 산출물은 사용자 승인 없이 stage하지 않습니다.
- `Co-Authored-By` 문구를 자동으로 추가하지 않습니다.
- 민감정보를 커밋 메시지에 포함하지 않습니다.
- Issue 번호를 모르면 사용자에게 확인합니다.