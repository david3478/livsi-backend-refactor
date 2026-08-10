---
description: 현재 작업 변경사항을 빌드/테스트/API/Docker 관점에서 검증하고 evidence에 기록합니다.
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

사용자 승인 없이 아래 명령을 실행하지 않습니다.

```bash
git reset
git restore
git clean
git stash
```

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
- `Dockerfile`
- `../../compose.local.yml`
- 기존 테스트 디렉터리
- `.claude/skills/local-dev/SKILL.md`

Spring Boot/Gradle 프로젝트면 Windows 기준으로 아래 명령을 우선 검토합니다.

```powershell
.\gradlew test
```

필요한 경우 전체 빌드를 수행합니다.

```powershell
.\gradlew clean build
```

테스트가 외부 의존성 때문에 불안정하거나 오래 걸리는 경우, 컴파일 중심 검증을 먼저 수행합니다.

```powershell
.\gradlew clean build -x test
```

---

## 3. Docker 검증이 필요한 경우

다음 작업은 Docker Compose 기준으로 최종 검증합니다.

- ffmpeg 사용 작업
- 영상 생성/병합/자막 처리 작업
- 파일 업로드/다운로드 작업
- 임시 디렉토리 생성/삭제 작업
- 컨테이너 내부 경로(`/app`, `temp_jobs`)에 영향을 받는 작업
- Dockerfile 또는 docker-compose.yml 변경 작업
- 로컬 실행과 컨테이너 실행의 차이가 발생할 수 있는 작업

### 3-1. Compose 서비스 확인

서비스명을 임의로 가정하지 말고 먼저 확인합니다.

```powershell
docker compose config --services
```

예상 서비스명은 프로젝트마다 다를 수 있습니다.

예:

```text
app
db
mysql
livsi-app
livsi-db
```

서비스명이 불명확하면 사용자에게 확인합니다.

### 3-2. Docker Compose 실행 검증

```powershell
docker compose up --build -d
docker compose ps
```

### 3-3. 서비스 로그 확인

```powershell
docker compose logs -f <service-name>
```

민감정보가 포함될 수 있는 로그는 원문 전체를 evidence에 기록하지 않고 요약합니다.

### 3-4. 컨테이너 내부 파일 확인

컨테이너 내부 경로 검증이 필요한 경우:

```powershell
docker compose exec <service-name> sh -c "pwd && ls"
```

임시 작업 디렉토리 확인 예시:

```powershell
docker compose exec <service-name> sh -c "find temp_jobs -maxdepth 2 -type d 2>/dev/null || true"
```

### 3-5. Docker 검증 주의사항

- 운영 서버와 운영 DB에는 접근하지 않습니다.
- `.env`, API Key, DB Password, JWT Secret, AWS Secret Key, Gemini API Key는 출력하지 않습니다.
- 컨테이너 종료, 볼륨 삭제, 데이터 초기화는 사용자 승인 없이 실행하지 않습니다.
- `docker compose down -v`는 사용자 승인 없이 실행하지 않습니다.
- API 요청은 로컬 PC에서 `localhost:8080`으로 수행하되, 실제 파일 생성/삭제는 컨테이너 내부 기준으로 확인합니다.

---

## 4. API 수동 검증이 필요한 경우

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

파일 업로드 API는 실제 endpoint, multipart field name, 테스트 파일 경로를 확인한 뒤 진행합니다.

---

## 5. Evidence 기록

검증 결과를 evidence에 아래 형식으로 기록합니다.

```md
## 🔍 Verification

**실행 명령**
- `...`

**결과**
- 성공/실패

**주요 로그**
- 민감정보 없는 범위에서 요약

**Docker 확인**
- 서비스명:
- 컨테이너 실행 여부:
- 컨테이너 내부 파일 확인 결과:

**추가 확인 필요**
- 없으면 생략
```

기록 금지:

- `.env` 전체 내용
- DB 비밀번호
- JWT 토큰 원문
- API Key
- AWS Secret Key
- Gemini API Key
- SSH Key 경로

---

## 6. 완료 보고

사용자에게 다음을 보고합니다.

- 실행한 검증 명령
- 성공/실패 여부
- 실패 시 원인
- Docker 검증 여부
- API 검증 여부
- 다음 추천 단계
