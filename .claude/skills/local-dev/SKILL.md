---
name: local-dev
description: 개인 Spring Boot/Gradle 프로젝트의 로컬 개발, 빌드, 테스트, 서버 실행, API 검증 시 사용합니다.
allowed-tools: Bash, Read
---

# Local Dev Skill

## 목적

로컬 개발 환경에서 안전하게 빌드, 테스트, 서버 실행, API 검증을 수행합니다.

---

## 기본 원칙

- 운영 서버와 운영 DB에는 접근하지 않습니다.
- `.env`, DB_PASSWORD, JWT_SECRET, API_KEY 등 민감정보를 출력하지 않습니다.
- 삭제/초기화/데이터 변경 명령은 사용자 승인 없이 실행하지 않습니다.
- Windows PowerShell 환경을 우선 고려합니다.
- 실행 전 현재 위치가 프로젝트 루트인지 확인합니다.

```bash
pwd
git status
```

---

## Gradle 명령

Windows:

```powershell
.\gradlew test
.\gradlew clean build
.\gradlew bootRun
```

macOS/Linux:

```bash
./gradlew test
./gradlew clean build
./gradlew bootRun
```

---

## 서버 실행

Spring Boot 서버 실행 전 확인합니다.

- 현재 브랜치
- 작업 트리 상태
- 8080 포트 사용 여부
- `application.properties` 또는 profile 설정
- `.env` 필요 여부

Windows 포트 확인 예시:

```powershell
netstat -ano | findstr :8080
```

서버 실행:

```powershell
.\gradlew bootRun
```

서버 실행 터미널은 계속 점유됩니다.  
API 테스트는 별도 터미널에서 진행합니다.

---

## 환경변수 주의

Spring Boot는 기본적으로 `.env` 파일을 직접 읽지 않습니다.

`application.properties`가 아래처럼 환경변수를 참조할 때만 환경변수 로드가 필요합니다.

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

PowerShell에서 환경변수 존재 여부만 확인하는 예시:

```powershell
if ($env:DB_URL) { "DB_URL loaded" } else { "DB_URL not loaded" }
if ($env:DB_USERNAME) { "DB_USERNAME loaded" } else { "DB_USERNAME not loaded" }
if ($env:DB_PASSWORD) { "DB_PASSWORD loaded" } else { "DB_PASSWORD not loaded" }
```

값 자체는 출력하지 않습니다.

---

## API 검증

JSON 요청은 PowerShell `Invoke-RestMethod`를 사용합니다.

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

파일 다운로드 API는 `Invoke-WebRequest -OutFile` 사용을 우선 검토합니다.

```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/example/download" `
                  -Method Get `
                  -OutFile ".\download-result.bin"
```

---

## Evidence 기록 원칙

검증 결과는 evidence에 기록할 수 있습니다.

기록 가능:

- 실행 명령
- 성공/실패 여부
- HTTP 상태 코드
- 민감정보 없는 로그 요약

기록 금지:

- `.env` 전체 내용
- DB 비밀번호
- JWT 토큰 원문
- API Key
- SSH 키 경로
- 개인정보 원문
