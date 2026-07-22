---

name: issue
description: GitHub Issue를 생성하거나 기존 Issue를 조회하고, main 브랜치 기준으로 작업 브랜치를 준비합니다. 개인 프로젝트 기준으로 Jira는 사용하지 않으며 브랜치명은 이슈 번호가 아니라 기능 요약 slug를 사용합니다.
allowed-tools: Bash, Read, Write, Edit
--------------------------------------

# Issue Skill

## 목적

작업 시작 전 GitHub Issue를 생성하거나 기존 Issue를 조회하고, `main` 브랜치에서 작업 브랜치를 생성합니다.

이 프로젝트의 규칙:

* 기본 브랜치: `main`
* 브랜치명: `{type}/{short-slug}`
* 브랜치명에 GitHub Issue 번호를 사용하지 않습니다.
* Jira는 사용하지 않습니다.
* GitHub Issue 본문은 가능하면 `.github/ISSUE_TEMPLATE/livsi-issue.md` 템플릿을 사용합니다.

예:

```text
feat/video-export-api
fix/login-error
refactor/video-service-cleanup
docs/readme-setup-guide
```

---

## 사전 확인

항상 먼저 아래 상태를 확인합니다.

```bash
git status
git branch --show-current
gh auth status
git remote -v
```

작업 트리에 미커밋 변경사항이 있으면 중단하고 사용자에게 확인합니다.

사용자 승인 없이 아래 명령을 실행하지 않습니다.

```bash
git stash
git restore
git reset
git clean
```

특히 `.env`, API Key, DB Password, JWT Secret, SSH Key 경로 등 민감정보는 출력하지 않습니다.

---

## 분기

### 절차 A. 기존 Issue 사용

`/start 12`처럼 Issue 번호가 전달된 경우 기존 GitHub Issue를 사용합니다.

#### A-1. Issue 조회

현재 저장소 기준으로 Issue를 조회합니다.

```bash
gh issue view {issue_number} --json number,title,body,labels
```

특정 repository를 하드코딩하지 않습니다.
현재 `git remote`가 가리키는 GitHub 저장소를 사용합니다.

#### A-2. type 추론

조회한 Issue 제목 또는 label에서 type을 추론합니다.

우선순위:

1. 제목이 `[feat] 제목` 형식이면 `feat`
2. 제목이 `feat: 제목` 형식이면 `feat`
3. label에 `feat`, `fix`, `refactor`, `docs`, `test`, `chore`가 있으면 해당 label
4. 판단이 어려우면 사용자에게 질문

허용 type:

```text
feat / fix / refactor / docs / test / chore
```

#### A-3. 브랜치 slug 생성

Issue 제목을 기반으로 짧은 영문 kebab-case slug를 만듭니다.

규칙:

* 소문자 사용
* 공백은 `-`로 변경
* 특수문자는 제거
* 너무 길면 3~5개 단어로 축약
* 의미가 애매하면 사용자에게 확인

예:

```text
영상 분석 상태 조회 API 추가
→ video-analysis-status-api

로그인 토큰 만료 오류 수정
→ login-token-expiration-fix
```

브랜치명:

```text
{type}/{short-slug}
```

예:

```text
feat/video-analysis-status-api
```

#### A-4. 브랜치 준비

`main` 브랜치를 최신화합니다.

```bash
git switch main
git pull origin main
```

브랜치 존재 여부를 확인합니다.

```bash
git branch --list "{type}/{short-slug}"
```

브랜치가 없으면 생성합니다.

```bash
git switch -c {type}/{short-slug}
```

브랜치가 이미 있으면 이동합니다.

```bash
git switch {type}/{short-slug}
```

#### A-5. Evidence 생성

브랜치명에서 `/`를 `__`로 치환한 evidence 파일을 사용합니다.

예:

```text
feat/video-analysis-status-api
→ .claude/evidence/feat__video-analysis-status-api.md
```

파일이 없으면 생성합니다.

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

### 절차 B. 새 Issue 생성

인자가 없는 경우 새 GitHub Issue를 생성합니다.

#### B-1. implementation_plan.md 확인

`implementation_plan.md`가 있으면 읽습니다.

자동 추출:

* 제목: 최상단 `#` 헤더
* 타입: 제목과 내용에서 추론

  * 기능 추가: `feat`
  * 버그 수정: `fix`
  * 구조 개선: `refactor`
  * 문서: `docs`
  * 테스트: `test`
  * 기타 작업: `chore`
* 설명: 제목 아래의 설명 문단
* 작업 내용: 체크박스 항목
* 참고 자료: `참고`, `관련 자료`, `링크`, `메모` 등의 섹션이 있으면 추출

`implementation_plan.md`가 없으면 사용자에게 한 번에 질문합니다.

```text
다음 정보를 알려주세요.

1. 타입: feat / fix / refactor / docs / test / chore
2. 제목: 한 줄 요약
3. 설명: 작업 목적
4. 작업 내용: 체크리스트
5. 참고 자료: 링크, API 명세, 관련 파일 등
6. 원하는 브랜치명 slug: 예) video-export-api
```

#### B-2. slug 생성

제목을 기반으로 짧은 영문 kebab-case slug를 만듭니다.

규칙:

* 소문자 사용
* 공백은 `-`로 변경
* 특수문자는 제거
* 너무 길면 3~5개 단어로 축약
* 의미가 애매하면 사용자에게 확인

예:

```text
영상 분석 API 응답 구조 개선
→ video-analysis-response
```

#### B-3. GitHub Issue 템플릿 확인

아래 경로에 Issue 템플릿이 있는지 확인합니다.

```text
.github/ISSUE_TEMPLATE/livsi-issue.md
```

템플릿이 있으면 먼저 읽습니다.

```bash
cat .github/ISSUE_TEMPLATE/livsi-issue.md
```

템플릿이 존재하면 해당 구조를 유지한 채 Issue 본문을 생성합니다.

기본 매핑:

* `## 📝 설명` 아래에 `implementation_plan.md`의 설명 문단을 넣습니다.
* `## ✅ 작업할 내용` 아래에 `implementation_plan.md`의 체크박스 항목을 넣습니다.
* `## 📎 참고 자료` 아래에 참고 자료가 있으면 넣습니다.
* 참고 자료가 없으면 `- 없음`으로 작성합니다.

템플릿이 없으면 아래 기본 형식으로 Issue 본문을 생성합니다.

```md
## 📝 설명

{description}

## ✅ 작업할 내용

- [ ] {task1}
- [ ] {task2}

## 📎 참고 자료

- 없음
```

주의:

* `.github/ISSUE_TEMPLATE/livsi-issue.md`의 frontmatter 영역은 GitHub 웹 템플릿용입니다.
* `gh issue create --body`에는 실제 Issue 본문만 넣습니다.
* 민감정보는 Issue 본문에 포함하지 않습니다.

#### B-4. Issue 생성 전 사용자 승인

Issue 생성 전에 사용자에게 아래 정보를 보여주고 승인받습니다.

```md
## 생성 예정 GitHub Issue

- 타입: {type}
- 제목: [{type}] {title}
- 브랜치명: {type}/{short-slug}
- 템플릿: .github/ISSUE_TEMPLATE/livsi-issue.md 사용 여부

### 본문 미리보기

## 📝 설명

...

## ✅ 작업할 내용

- [ ] ...
- [ ] ...

## 📎 참고 자료

...
```

사용자가 승인하면 진행합니다.

사용자가 제목, type, 브랜치명, 작업 내용을 수정하면 수정 내용을 반영한 뒤 다시 확인합니다.

#### B-5. GitHub label 확인

Issue 생성 전 `{type}` label이 존재하는지 확인합니다.

```bash
gh label list --search "{type}"
```

label이 존재하면 Issue 생성 시 `--label "{type}"`을 사용합니다.

label이 존재하지 않으면 사용자에게 확인합니다.

선택지:

1. label 없이 Issue 생성
2. label을 새로 생성한 뒤 Issue 생성
3. 사용자가 지정한 다른 label 사용

사용자 승인 없이 label을 새로 생성하지 않습니다.

#### B-6. GitHub Issue 생성

현재 저장소 기준으로 GitHub Issue를 생성합니다.

label이 존재하는 경우:

```bash
gh issue create \
  --title "[{type}] {title}" \
  --body "{issue_body}" \
  --label "{type}"
```

label을 사용하지 않는 경우:

```bash
gh issue create \
  --title "[{type}] {title}" \
  --body "{issue_body}"
```

특정 repository를 하드코딩하지 않습니다.
현재 `git remote`가 가리키는 GitHub 저장소를 사용합니다.

생성 후 출력된 URL 또는 `gh` 결과에서 Issue 번호를 확인합니다.

#### B-7. main 최신화

Issue 생성 후 `main` 브랜치를 최신화합니다.

```bash
git switch main
git pull origin main
```

#### B-8. 작업 브랜치 생성

브랜치 존재 여부를 확인합니다.

```bash
git branch --list "{type}/{short-slug}"
```

브랜치가 없으면 생성합니다.

```bash
git switch -c {type}/{short-slug}
```

브랜치가 이미 있으면 이동합니다.

```bash
git switch {type}/{short-slug}
```

#### B-9. Evidence 생성

브랜치명에서 `/`를 `__`로 치환해 evidence 파일명을 만듭니다.

```text
{type}/{short-slug}
→ .claude/evidence/{type}__{short-slug}.md
```

Evidence 내용:

```md
# Evidence: {branch}

> 브랜치: {branch}
> 시작일: {오늘 날짜}

## GitHub Issue
- Issue: #{issue_number}
- Title: [{type}] {title}

## 작업 로그
```

파일이 이미 존재하면 초기화하지 않고 이어서 누적합니다.

---

## 반환 정보

호출한 `/start` 커맨드가 이어서 사용할 수 있도록 아래 내용을 보고합니다.

```md
## 작업 시작 준비 완료

- GitHub Issue: #{issue_number}
- 브랜치: {type}/{short-slug}
- 기준 브랜치: main
- Evidence: .claude/evidence/{type}__{short-slug}.md

### 작업 내용
- [ ] ...
- [ ] ...
```

---

## 실패 처리

### gh 인증 실패

`gh auth status`가 실패하면 작업을 중단하고 사용자에게 GitHub CLI 로그인을 안내합니다.

```bash
gh auth login
```

### 원격 저장소 없음

`git remote -v`에서 `origin`이 없으면 작업을 중단하고 사용자에게 원격 저장소 설정을 요청합니다.

### main 브랜치 pull 실패

`git pull origin main`이 실패하면 작업을 중단하고 충돌 또는 네트워크 오류 내용을 보고합니다.

사용자 승인 없이 강제 병합, reset, clean을 실행하지 않습니다.

### 브랜치 생성 실패

동일 브랜치가 있거나 브랜치명이 부적절하면 사용자에게 새 slug를 요청합니다.

---

## 보안 원칙

* `.env` 값은 출력하지 않습니다.
* API Key, DB Password, JWT Secret, SSH Key 경로는 출력하지 않습니다.
* 사용자 승인 없이 destructive command를 실행하지 않습니다.
* 사용자 승인 없이 커밋하지 않습니다.
* `Co-Authored-By` 문구를 커밋 메시지에 자동으로 추가하지 않습니다.
* GitHub Issue 본문에 민감정보를 포함하지 않습니다.
* GitHub Issue 생성 전에 제목, 본문, 브랜치명을 사용자에게 보여주고 승인받습니다.
