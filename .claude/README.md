# Claude Harness

개인 프로젝트용 Claude Code 하네스입니다.

## 기본 규칙

- 기본 브랜치: `main`
- 작업 브랜치: `{type}/{short-slug}`
  - 예: `feat/video-export-api`
  - 예: `fix/login-token-error`
- GitHub Issue는 사용합니다.
- Jira는 사용하지 않습니다.
- PR 대상 브랜치는 `main`입니다.
- 사용자가 승인하기 전에는 커밋, PR 생성, 파괴적 Git 명령을 실행하지 않습니다.

## 주요 커맨드

- `/start`: `implementation_plan.md`를 기반으로 GitHub Issue를 생성하거나 기존 Issue를 사용하고, 작업 브랜치를 준비한 뒤 구현을 시작합니다.
- `/verify`: 빌드/테스트/API 수동 검증을 수행하고 evidence에 기록합니다.
- `/pr`: 현재 브랜치를 push하고 `main` 대상 Pull Request를 생성합니다.

## 파일 구조

```text
.claude/
├─ commands/
│  ├─ start.md
│  ├─ verify.md
│  └─ pr.md
├─ skills/
│  ├─ issue/
│  │  └─ SKILL.md
│  └─ local-dev/
│     └─ SKILL.md
├─ templates/
│  └─ pull_request.md
└─ evidence/
   └─ .gitkeep
```
