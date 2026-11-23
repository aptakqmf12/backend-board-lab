# 0단계 TIL: 개발 환경 준비

## 설치한 것

| 도구 | 설치 방법 | 비고 |
| --- | --- | --- |
| JDK 17 (Temurin) | `brew install --cask temurin@17` | 회사 백엔드(`sourceCompatibility = '17'`)와 같은 버전 |
| Docker | `brew install --cask orbstack` | Docker Desktop 대신 OrbStack. `docker` 명령은 같음 |
| GitHub CLI | `brew install gh` | `.github/workflows` 푸시 권한 때문에 설치 |
| IntelliJ IDEA | 기존 설치 | Ultimate 기능이 잠겨 있어 무료 기능만 사용 |

## 만난 문제와 해결

### SDKMAN 설치 실패
- **증상:** `SDKMAN requires Bash 4 or higher, but you are running Bash 3.2`
- **원인:** 맥 기본 Bash가 3.2라서 SDKMAN 설치 스크립트가 멈춤
- **해결:** SDKMAN 대신 Homebrew로 JDK 17 설치

### OrbStack 설치 직후 `docker: command not found`
- **원인:** 설치 전에 열어 둔 터미널이 새 PATH를 모름
- **해결:** 새 터미널 창을 열면 해결

### IntelliJ 새 프로젝트에 Spring Boot가 없음
- **원인:** 오른쪽 위에 "Ultimate 해제" 버튼. Ultimate 기능(Spring 마법사, `.http` 파일, Database 탭)이 잠긴 상태
- **해결:** start.spring.io에서 프로젝트를 만들어 IntelliJ로 열기. API 호출은 curl, DB 조회는 H2 콘솔(2단계부터 DBeaver)

### heredoc(`<<'EOF'`)에서 터미널이 멈춘 것처럼 보임
- **원인:** 끝 표시 `EOF` 줄에 한글 입력 상태로 `ㅊ`가 붙어서 끝을 인식하지 못함. `EOF`가 파일 내용으로 들어감
- **해결:** 터미널에서는 영문 입력으로 바꾸고, 코드 블록 전체를 한 번에 붙여 넣기

### `.github/workflows/.gitkeep` 푸시 거부
- **증상:** `refusing to allow a Personal Access Token to create or update workflow ... without workflow scope`
- **원인:** `.github/workflows/` 아래 파일은 GitHub Actions가 실행하는 파일이라, 토큰에 `workflow` 권한이 있어야 올릴 수 있음
- **해결:** `gh auth login -s workflow`로 다시 로그인하고 `gh auth setup-git`

## 배운 것

- **`~`는 홈 폴더**(`/Users/kimtaewan`). 코드 프로젝트는 바탕화면보다 홈 아래 작업 폴더에 두기. 바탕화면은 iCloud 동기화나 Docker 권한 문제가 생길 수 있음
- **같은 404라도 응답 모양이 다름.** 브라우저는 `Accept: text/html`을 보내서 HTML 에러 페이지(Whitelabel)를, curl은 `Accept: */*`라서 JSON을 받음 (콘텐츠 협상)
- **HTTP 헤더의 시각은 GMT.** 한국 시간보다 9시간 이르게 보임
- **Spring Boot 4에서 바뀐 이름:** `spring-boot-starter-web` → `spring-boot-starter-webmvc`. H2 콘솔은 `spring-boot-h2console` 의존성을 따로 추가해야 함
- **OrbStack과 Docker Desktop은 같은 Docker 엔진을 돌림.** 맥에서는 둘 다 보이지 않는 리눅스 VM 안에서 컨테이너를 실행함
