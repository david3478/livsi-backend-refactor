---
description: 현재 작업 브랜치를 commit, push하고 main 브랜치 대상으로 GitHub PR을 생성합니다.
usage: /pr
---

# 🚀 GitHub Pull Request Generator

현재 작업 브랜치의 변경사항을 필요한 경우 커밋한 뒤, 원격 저장소에 push하고 `main` 브랜치를 대상으로 GitHub Pull Request를 생성합니다.

---

## 사전 조건

- 현재 브랜치는 `main`이 아니어야 합니다.
- 현재 브랜치는 `{type}/{short-slug}` 형식을 따르는 것을 권장합니다.
- GitHub CLI `gh`가 로그인되어 있어야 합니다.
- 커밋되지 않은 변경사항이 있을 수 있습니다.
- 커밋이 필요한 경우 `commit` 스킬을 사용합니다.
- 사용자 승인 없이 `git add`, `git commit`, `git push`, `gh pr create`를 실행하지 않습니다.

---

## 1. 현재 상태 확인

```bash
git branch --show-current
git status
gh auth status
```

현재 브랜치가 `main`이면 중단합니다.

작업 트리에 커밋되지 않은 변경사항이 있으면 중단하지 않고 `Commit Skill 실행` 단계로 이동합니다.

단, 사용자 승인 없이 아래 명령을 실행하지 않습니다.

```bash
git add
git commit
git push
gh pr create
git reset
git restore
git clean
git stash
```

---

## 2. Commit Skill 실행

PR 생성 전 커밋되지 않은 변경사항이 있는 경우 `commit` 스킬을 사용합니다.

먼저 아래 파일을 읽고 커밋 메시지 규칙, stage 대상 파일 판단 원칙, 사용자 승인 절차를 따릅니다.

- `.claude/skills/commit/SKILL.md`

분기:

- 커밋되지 않은 변경사항이 없으면 이 단계를 건너뛰고 push 단계로 이동합니다.
- 커밋되지 않은 변경사항이 있으면 commit 스킬 기준으로 커밋 메시지를 작성하고 stage 대상 파일을 분류합니다.

`commit` 스킬은 다음 작업을 수행합니다.

1. `git status`로 변경 파일을 확인합니다.
2. `git diff --stat`으로 변경 규모를 확인합니다.
3. 현재 브랜치에 해당하는 evidence 파일을 확인합니다.
   - `/`를 `__`로 치환합니다.
   - 예: `feat/video-export-api` → `.claude/evidence/feat__video-export-api.md`
4. evidence에서 GitHub Issue 번호를 확인합니다.
5. Issue 번호를 찾지 못하면 최근 커밋 메시지에서 `IssueNum: #숫자` 또는 `Closes #숫자`를 확인합니다.
6. 그래도 Issue 번호를 찾지 못하면 사용자에게 질문합니다.
7. commit 스킬 규칙에 맞춰 stage 대상 파일을 분류합니다.
8. 관련성이 불명확한 파일이 있으면 사용자에게 포함 여부를 확인합니다.
9. commit 스킬 규칙에 맞춰 커밋 메시지 초안을 작성합니다.
10. 사용자에게 커밋 메시지와 stage 예정 파일을 보여주고 승인받습니다.
11. 사용자가 승인한 경우에만 필요한 파일을 `git add` 합니다.
12. 사용자가 승인한 경우에만 `git commit`을 실행합니다.

확인 필요 파일이 하나라도 있으면 사용자 답변 전까지 `git add`를 실행하지 않습니다.

사용자에게 보여줄 커밋 승인 형식:

```md
## 생성 예정 Commit

### Stage 예정 파일
- `src/...`
- `.claude/...`

### 제외 예정 파일
- `.claude/evidence/...`: evidence는 커밋 대상이 아님
- `api-test-output/...`: API 테스트 산출물

### 확인 필요 파일
- `파일경로`: 현재 작업과 관련성이 불명확함

### 커밋 메시지

```text
<type>: <제목>

- <작업 내용 1>
- <작업 내용 2>
- <작업 내용 3>

IssueNum: #<이슈번호>
```


금지사항:

- 사용자 승인 없이 `git add`를 실행하지 않습니다.
- 사용자 승인 없이 `git commit`을 실행하지 않습니다.
- `.env`, `.env.*`, `.claude/evidence/*.md`, 로그 파일, API 테스트 결과 파일을 커밋하지 않습니다.
- `Co-Authored-By` 문구를 자동으로 추가하지 않습니다.
- 민감정보를 커밋 메시지에 포함하지 않습니다.
- 불필요한 파일을 전체 stage하지 않습니다.
- `git add .`는 사용하지 않는 것을 원칙으로 하며, 필요한 파일만 명시적으로 stage합니다.
- 현재 작업과 관련성이 불명확한 파일은 사용자 확인 없이 stage하지 않습니다.
- untracked 파일은 생성 목적이 명확하지 않으면 사용자 확인 없이 stage하지 않습니다.

---

## 3. 현재 브랜치 push

현재 브랜치를 확인합니다.

```bash
git branch --show-current


push 전에 다시 상태를 확인합니다.

```bash
git status
```

커밋되지 않은 변경사항이 남아 있으면 push를 중단하고 사용자에게 확인합니다.

원격으로 push하기 전에 사용자에게 아래 내용을 보여주고 승인받습니다.

```md
## Push 예정

- remote: origin
- branch: {current_branch}

실행 예정 명령:

```bash
git push -u origin {current_branch}
```


사용자가 승인하면 현재 브랜치를 원격으로 push합니다.

```bash
git push -u origin {current_branch}
```

---

## 4. 관련 Issue 찾기

우선순위:

1. 현재 브랜치에 해당하는 evidence 파일 확인
   - `/`를 `__`로 치환
   - 예: `feat/video-export-api` → `.claude/evidence/feat__video-export-api.md`
2. evidence에 기록된 GitHub Issue 번호 사용
3. evidence가 없으면 최근 커밋 메시지에서 `IssueNum: #숫자` 또는 `Closes #숫자` 검색
4. 그래도 없으면 사용자에게 관련 Issue 번호를 질문

---

## 5. PR 제목 생성

브랜치명에서 type을 추출합니다.

예:

```text
feat/video-export-api
→ type: feat
```

PR 제목 형식:

```text
{type}: {작업 제목}
```

예:

```text
feat: 영상 Excel 내보내기 API 구현
fix: 로그인 토큰 만료 오류 수정
refactor: 영상 생성 작업 디렉토리 격리 적용
```

작업 제목은 아래 정보를 참고해 생성합니다.

1. GitHub Issue 제목
2. 최근 커밋 제목
3. evidence의 작업 로그
4. 브랜치 slug

---

## 6. PR 본문 생성

`.claude/templates/pull_request.md` 템플릿을 읽고 내용을 채웁니다.

PR 본문에는 다음을 포함합니다.

- 작업 내용 요약
- 변경 파일 요약
- 테스트 결과
- Docker 검증 결과
- 관련 Issue
- 리뷰어가 확인해야 할 점

다음 자료를 참고합니다.

- `.claude/evidence/{branch}.md`
- `git diff --stat main...HEAD`
- 최근 커밋 메시지
- 관련 GitHub Issue

민감정보는 포함하지 않습니다.

포함 금지:

- `.env` 전체 내용
- DB Password
- API Key
- JWT Secret
- AWS Secret Key
- Gemini API Key
- SSH Key 경로
- 실제 토큰 원문

---

## 7. 사용자 승인

PR 생성 전에 사용자에게 아래 내용을 보여주고 승인받습니다.

```md
## 생성 예정 PR

- base: main
- head: {current_branch}
- title: {pr_title}

{pr_body}
```

사용자가 승인하기 전에는 PR을 생성하지 않습니다.

---

## 8. PR 생성

사용자 승인 후 GitHub PR을 생성합니다.

```bash
gh pr create \
  --base main \
  --head {current_branch} \
  --title "{pr_title}" \
  --body "{pr_body}"
```

PR 생성 후 PR URL을 확인합니다.

---

## 9. Evidence 정리

PR 생성이 완료되면 evidence 파일 정리 여부를 사용자에게 확인합니다.

- 사용자가 원하면 evidence 파일을 삭제합니다.
- 사용자가 원하지 않으면 유지합니다.
- 사용자 승인 없이 evidence 파일을 삭제하지 않습니다.

evidence 파일을 삭제할 경우에도 사용자 승인 없이 커밋하지 않습니다.

---

## 10. 완료 보고

PR 생성 후 다음을 보고합니다.

- PR URL
- base branch
- head branch
- 관련 Issue
- 생성한 커밋
- 다음 단계

---

## 주의사항

- `main`에 직접 push하지 않습니다.
- 사용자 승인 없이 `git add`를 실행하지 않습니다.
- 사용자 승인 없이 `git commit`을 실행하지 않습니다.
- 사용자 승인 없이 `git push`를 실행하지 않습니다.
- 사용자 승인 없이 PR을 생성하지 않습니다.
- 사용자 승인 없이 커밋 메시지를 수정하지 않습니다.
- 사용자 승인 없이 evidence 파일을 삭제하지 않습니다.
- `Co-Authored-By` 문구를 자동으로 추가하지 않습니다.
- `.env`, DB Password, API Key, JWT Secret 등 민감정보를 커밋 메시지나 PR 본문에 포함하지 않습니다.
- `git add .`는 사용하지 않는 것을 원칙으로 하며, 필요한 파일만 명시적으로 stage합니다.
- 현재 작업과 관련성이 불명확한 파일은 사용자 확인 없이 stage하지 않습니다.
- untracked 파일은 생성 목적이 명확하지 않으면 사용자 확인 없이 stage하지 않습니다.