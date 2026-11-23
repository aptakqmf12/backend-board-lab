# board-lab

프론트엔드 개발자가 백엔드와 인프라를 직접 만들어 보며 배우는 실습 레포입니다.
로그인 게시판 API에서 시작해 Docker, nginx, AWS(EC2·RDS) 배포, CI/CD까지 단계별로 쌓아 갑니다.

## 진행 상황

| 단계 | 내용 | 상태 |
| --- | --- | --- |
| 0 | 개발 환경 준비 (JDK 17, Docker, 레포 구조) | 완료 |
| 1 | Spring Boot 게시판 CRUD API (H2) | 진행 중 |
| 2 | MySQL 연결, 회원가입·로그인 (Spring Security, 세션) | |
| 3 | Next.js 화면 연결 (CORS, 쿠키, CSRF) | |
| 4 | 리눅스 컨테이너에 Java 직접 설치해 실행 | |
| 5 | Dockerfile, docker compose | |
| 6 | nginx 리버스 프록시, 서버 2대와 세션 공유 (Redis) | |
| 7 | AWS EC2 서버 구축 (VPC, 보안 그룹, systemd) | |
| 8 | RDS, 도메인, HTTPS | |
| 9 | GitHub Actions CI/CD | |
| 10 | 운영과 확장 (로그, 모니터링, ALB) | |

단계를 마칠 때마다 `step-N` 태그를 답니다. 예: `git checkout step-0`

## 기술 스택

| 구분 | 사용 기술 |
| --- | --- |
| 언어 | Java 17 |
| 프레임워크 | Spring Boot 4.2 (Spring Web MVC, Spring Data JPA, Validation) |
| 빌드 | Gradle (Groovy) |
| DB | H2 메모리 DB (1단계) → MySQL (2단계부터) |
| 기타 | Lombok, Docker (OrbStack) |

## 폴더 구조

```
board-lab/
├── backend/          # Spring Boot 서버
│   └── src/main/java/com/example/backend/
│       ├── health/   # 헬스체크 API
│       └── post/     # 게시글 기능 (Controller, Service, Repository, Entity, DTO)
├── frontend/         # Next.js (3단계)
├── infra/            # nginx, docker compose (5~6단계)
├── .github/workflows # CI/CD (9단계)
└── docs/til/         # 단계별 학습 노트
```

코드는 기능별로 나눕니다. 게시글 관련 코드는 모두 `post/` 패키지에 둡니다.

## 실행 방법

필요한 것: JDK 17

```bash
cd backend
./gradlew bootRun
```

`Tomcat started on port 8080`이 보이면 서버가 뜬 것입니다.

```bash
curl -i http://localhost:8080/api/health
```

### H2 콘솔

서버가 켜져 있을 때 `http://localhost:8080/h2-console`에서 DB를 볼 수 있습니다.

| 항목 | 값 |
| --- | --- |
| JDBC URL | `jdbc:h2:mem:board` |
| User Name | `sa` |
| Password | (비워 둠) |

메모리 DB라서 서버를 다시 실행하면 데이터가 사라집니다.

## API

| 메서드 | 주소 | 설명 | 성공 응답 |
| --- | --- | --- | --- |
| GET | `/api/health` | 서버 상태 확인 | 200 |
| POST | `/api/posts` | 글 작성 | 201 + `Location` 헤더 |
| GET | `/api/posts?page=0&size=20` | 글 목록 (최신 글 먼저) | 200 |
| GET | `/api/posts/{id}` | 글 단건 조회 | 200 |
| PATCH | `/api/posts/{id}` | 글 수정 (보낸 항목만 바뀜) | 200 |
| DELETE | `/api/posts/{id}` | 글 삭제 | 204 |

### 요청 예시

```bash
# 글 작성
curl -i -X POST http://localhost:8080/api/posts \
  -H 'Content-Type: application/json' \
  -d '{"title":"첫 글","content":"안녕하세요"}'

# 목록
curl -i "http://localhost:8080/api/posts?page=0&size=20"

# 수정 (제목만)
curl -i -X PATCH http://localhost:8080/api/posts/1 \
  -H 'Content-Type: application/json' \
  -d '{"title":"수정된 제목"}'

# 삭제
curl -i -X DELETE http://localhost:8080/api/posts/1
```

### 응답 예시

```json
{
  "id": 1,
  "title": "첫 글",
  "content": "안녕하세요",
  "createdAt": "2026-11-23T19:00:00",
  "updatedAt": "2026-11-23T19:00:00"
}
```

## 학습 노트

단계마다 겪은 에러와 해결 방법, 배운 개념을 [`docs/til/`](docs/til/)에 기록합니다.
