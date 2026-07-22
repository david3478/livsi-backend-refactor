---
description: 현재 작업 변경사항을 빌드/테스트/API 관점에서 검증하고 evidence에 기록합니다.
usage: /verify
---

# ✅ Verification

현재 작업 브랜치의 변경사항을 검증합니다.

---

## 0. 상태 확인

```bash
git branch --show-current
git status
```

현재 브랜치가 `main`이면 중단하고 사용자에게 확인합니다.

---

## 1. Evidence 파일 확인

현재 브랜치명을 확인하고, `/`를 `__`로 치환한 evidence 파일을 사용합니다.

예:

```text
feat/video-export-api
→ .claude/evidence/feat__video-export-api.md
```

파일이 없으면 새로 만들지 말고 사용자에게 확인합니다.  
단, 사용자가 승인하면 새 evidence 파일을 생성합니다.

---

## 2. 프로젝트 검증 방식 확인

다음 파일을 우선 확인합니다.

- `build.gradle`
- `settings.gradle`
- `gradlew`
- `gradlew.bat`
- `README.md`
- `.env.example`
- 기존 테스트 디렉터리

Spring Boot/Gradle 프로젝트면 Windows 기준으로 아래 명령을 우선 사용합니다.

```powershell
.\gradlew test
```

필요한 경우 전체 빌드를 수행합니다.

```powershell
.\gradlew clean build
```

---

## 3. API 수동 검증이 필요한 경우

API 검증이 필요한 기능이면 다음 원칙을 지킵니다.

- 운영 서버나 운영 DB에는 접근하지 않습니다.
- `.env`, DB_PASSWORD, JWT_SECRET, API_KEY 등 민감정보를 출력하지 않습니다.
- 서버 실행 전 사용 중인 포트와 실행 환경을 확인합니다.
- 데이터 변경이 필요한 API 테스트는 사용자 승인을 먼저 받습니다.
- 가능하면 로컬 개발 DB 또는 테스트 DB에서만 진행합니다.

Windows PowerShell 예시:

```powershell
$jsonBody = @{
    key = "value"
} | ConvertTo-Json

$bodyBytes = [System.Text.Encoding]::UTF8.GetBytes($jsonBody)

$response = Invoke-RestMethod -Uri "http://localhost:8080/api/example" `
                             -Method Post `
                             -Body $bodyBytes `
                             -ContentType "application/json; charset=utf-8"

$response | ConvertTo-Json
```

파일 다운로드 API는 바이너리 응답이므로 `Invoke-WebRequest -OutFile` 사용을 우선 검토합니다.

---

## 4. Evidence 기록

검증 결과를 evidence에 아래 형식으로 기록합니다.

```md
## 🔍 Verification

**실행 명령**
- `...`

**결과**
- 성공/실패

**주요 로그**
- 민감정보 없는 범위에서 요약

**추가 확인 필요**
- 없으면 생략
```

---

## 5. 완료 보고

사용자에게 다음을 보고합니다.

- 실행한 검증 명령
- 성공/실패 여부
- 실패 시 원인
- 다음 추천 단계
