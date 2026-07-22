---
description: 현재 작업 브랜치를 push하고 main 브랜치 대상으로 GitHub PR을 생성합니다.
usage: /pr
---

# 🚀 GitHub Pull Request Generator

현재 작업 브랜치를 원격 저장소에 push하고 `main` 브랜치를 대상으로 GitHub Pull Request를 생성합니다.

---

## 사전 조건

- 사용자가 이미 `git add`와 `git commit`을 완료한 상태여야 합니다.
- 현재 브랜치는 `main`이 아니어야 합니다.
- 현재 브랜치는 `{type}/{short-slug}` 형식을 따르는 것을 권장합니다.
- GitHub CLI `gh`가 로그인되어 있어야 합니다.

---

## 1. 현재 상태 확인

```bash
git branch --show-current
git status
gh auth status
```

현재 브랜치가 `main`이면 중단합니다.

작업 트리에 커밋되지 않은 변경사항이 있으면 중단하고 사용자에게 커밋을 요청합니다.

---

## 2. 현재 브랜치 push

현재 브랜치를 확인합니다.

```bash
git branch --show-current
```

원격으로 push합니다.

```bash
git push -u origin {current_branch}
```

---

## 3. 관련 Issue 찾기

우선순위:

1. 현재 브랜치에 해당하는 evidence 파일 확인
   - `/`를 `__`로 치환
   - 예: `feat/video-export-api` → `.claude/evidence/feat__video-export-api.md`
2. evidence에 기록된 GitHub Issue 번호 사용
3. evidence가 없으면 최근 커밋 메시지에서 `IssueNum: #숫자` 또는 `Closes #숫자` 검색
4. 그래도 없으면 사용자에게 관련 Issue 번호를 질문

---

## 4. PR 제목 생성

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
```

---

## 5. PR 본문 생성

`.claude/templates/pull_request.md` 템플릿을 읽고 내용을 채웁니다.

PR 본문에는 다음을 포함합니다.

- 작업 내용 요약
- 변경 파일 요약
- 테스트 결과
- 관련 Issue
- 리뷰어가 확인해야 할 점

민감정보는 포함하지 않습니다.

---

## 6. 사용자 승인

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

## 7. PR 생성

사용자 승인 후 GitHub PR을 생성합니다.

```bash
gh pr create \
  --base main \
  --head {current_branch} \
  --title "{pr_title}" \
  --body "{pr_body}"
```

---

## 8. Evidence 정리

PR 생성이 완료되면 evidence 파일 정리 여부를 사용자에게 확인합니다.

- 사용자가 원하면 evidence 파일을 삭제합니다.
- 사용자가 원하지 않으면 유지합니다.
- 사용자 승인 없이 evidence 파일을 삭제하지 않습니다.

---

## 9. 완료 보고

PR 생성 후 다음을 보고합니다.

- PR URL
- base branch
- head branch
- 관련 Issue
- 다음 단계

---

## 주의사항

- `main`에 직접 push하지 않습니다.
- 사용자 승인 없이 PR을 생성하지 않습니다.
- 사용자 승인 없이 커밋 메시지를 수정하지 않습니다.
- `Co-Authored-By` 문구를 자동으로 추가하지 않습니다.
- `.env`, DB Password, API Key, JWT Secret 등 민감정보를 PR 본문에 포함하지 않습니다.
