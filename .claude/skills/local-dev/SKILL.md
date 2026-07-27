---
name: local-dev
description: 개인 Spring Boot/Gradle 프로젝트의 Docker/로컬 빌드, 테스트, 서버 실행, API 검증 시 사용합니다.
allowed-tools: Bash, Read
---

# Local Dev & Docker Skill

## 목적

로컬 개발 환경에서 `.env` 외부 의존성을 안전하게 다루고, Docker Compose 및 Gradle을 활용해 빌드, 테스트, 서버 실행, API 검증을 수행합니다.

이 스킬은 특히 다음 상황에서 사용합니다.

- Spring Boot 서버 실행
- Gradle 빌드 및 테스트
- Docker 이미지 빌드 검증
- Docker Compose 기반 실행 검증
- 로컬 API 수동 검증
- 영상/파일 처리처럼 컨테이너 내부 경로 검증이 필요한 작업

---

## 기본 원칙

- 운영 서버와 운영 DB에는 접근하지 않습니다.
- `.env`, DB_PASSWORD, JWT_SECRET, API_KEY, AWS_SECRET_KEY, GEMINI_API_KEY 등 민감정보를 출력하지 않습니다.
- Docker Compose를 사용할 때는 먼저 서비스명을 확인합니다.
- 삭제, 초기화, 데이터 변경 명령은 사용자 승인 없이 실행하지 않습니다.
- Windows PowerShell 환경을 우선 고려합니다.
- 사용자가 승인하기 전에는 커밋하지 않습니다.

---

## Docker Compose 서비스 확인

Docker Compose 명령을 실행하기 전에 현재 프로젝트의 서비스명을 확인합니다.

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

서비스명이 불명확하면 임의로 `app`, `db`를 가정하지 말고 사용자에게 확인합니다.

---

## Gradle 빌드 및 테스트

### 1. 컴파일 중심 검증

테스트가 오래 걸리거나 외부 의존성이 강한 경우 우선 컴파일 검증을 수행합니다.

```powershell
.\gradlew clean build -x test
```

### 2. 테스트 실행

테스트가 안정적으로 구성되어 있으면 다음을 실행합니다.

```powershell
.\gradlew test
```

### 3. 전체 빌드

최종 검증이 필요한 경우 전체 빌드를 수행합니다.

```powershell
.\gradlew clean build
```

---

## Docker 이미지 빌드 검증

Dockerfile 변경 또는 컨테이너 환경 검증이 필요한 경우 이미지를 빌드합니다.

```powershell
docker build -t livsi-backend:test .
```

빌드 성공 여부를 evidence에 기록합니다.

---

## Docker Compose 기반 실행 검증

영상 처리, ffmpeg, 파일 경로, 임시 디렉토리, 컨테이너 내부 작업 디렉토리와 관련된 기능은 Docker Compose 기준으로 최종 검증합니다.

### 1. 컨테이너 실행

```powershell
docker compose up --build -d
```

### 2. 컨테이너 상태 확인

```powershell
docker compose ps
```

### 3. 로그 확인

서비스명을 먼저 확인한 뒤 로그를 확인합니다.

```powershell
docker compose logs -f <service-name>
```

예:

```powershell
docker compose logs -f app
```

또는:

```powershell
docker compose logs -f livsi-app
```

### 4. 컨테이너 내부 파일 확인

컨테이너 내부 파일 경로 검증이 필요한 경우 서비스명을 확인한 뒤 실행합니다.

```powershell
docker compose exec <service-name> sh
```

임시 디렉토리 확인 예시:

```powershell
docker compose exec <service-name> sh -c "find temp_jobs -maxdepth 2 -type d 2>/dev/null || true"
```

---

## Gradle bootRun 실행

Docker 없이 로컬 JVM에서 서버를 실행해야 하는 경우 사용합니다.

### 1. 8080 포트 확인

```powershell
netstat -ano | findstr :8080
```

이미 사용 중이면 사용자에게 종료 여부를 확인합니다.

### 2. 서버 실행

```powershell
.\gradlew bootRun
```

`application.yml`이 `${DB_URL}`, `${DB_USERNAME}`, `${DB_PASSWORD}`를 사용하는 경우, 실행 전 환경변수 로드 여부를 확인합니다.

값 자체는 출력하지 않습니다.

```powershell
if ($env:DB_URL) { "DB_URL loaded" } else { "DB_URL not loaded" }
if ($env:DB_USERNAME) { "DB_USERNAME loaded" } else { "DB_USERNAME not loaded" }
if ($env:DB_PASSWORD) { "DB_PASSWORD loaded" } else { "DB_PASSWORD not loaded" }
```

---

## API 검증

API 검증은 로컬 서버 또는 Docker Compose로 실행된 서버에 대해 수행합니다.

기본 URL:

```text
http://localhost:8080
```

### JSON 요청

PowerShell에서는 한글 인코딩 문제를 줄이기 위해 UTF-8 바이트 배열로 요청합니다.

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

### 파일 업로드 요청

파일 업로드 API는 프로젝트의 실제 endpoint와 multipart field name을 확인한 뒤 진행합니다.

민감정보나 실제 사용자 데이터를 임의로 사용하지 않습니다.

### 파일 다운로드 요청

바이너리 응답은 `Invoke-WebRequest -OutFile` 사용을 우선 검토합니다.

```powershell
New-Item -ItemType Directory -Force -Path "api-test-output" | Out-Null

Invoke-WebRequest -Uri "http://localhost:8080/api/example/download" `
                  -Method Get `
                  -OutFile "api-test-output/result.bin"
```

---

## Evidence 기록 원칙

검증 결과는 evidence에 기록합니다.

기록 가능:

- 실행 명령
- 빌드 성공/실패 여부
- 테스트 성공/실패 여부
- HTTP 상태 코드
- 민감정보 없는 로그 요약
- Docker 컨테이너 실행 여부
- 컨테이너 내부 임시 파일 생성/삭제 확인 결과

기록 금지:

- `.env` 전체 내용
- DB 비밀번호
- JWT 토큰 원문
- API Key
- AWS Secret Key
- Gemini API Key
- SSH Key 경로
