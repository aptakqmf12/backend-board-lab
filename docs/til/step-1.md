# 1단계 TIL: Spring Boot로 게시판 CRUD API 만들기

## 만든 것

| API | 성공 | 실패 |
| --- | --- | --- |
| `POST /api/posts` | 201 + `Location` 헤더 | 400 (제목·내용 비었거나 너무 김) |
| `GET /api/posts/{id}` | 200 | 404 (없는 글) |
| `GET /api/posts?page=0&size=20` | 200 (`PagedModel`, 최신순) | |
| `PATCH /api/posts/{id}` | 200 (보낸 필드만 수정) | 400, 404 |
| `DELETE /api/posts/{id}` | 204 | 404 |

- 구조: `PostController` → `PostService` → `PostRepository`(`JpaRepository`) → H2
- DTO: `PostCreateRequest`, `PostUpdateRequest`, `PostResponse` (`record`). 폴더는 기능별(`post/`)로 둠
- 에러: `GlobalExceptionHandler`(`@RestControllerAdvice`)가 `ErrorResponse(status, message, errors)` 한 모양으로 응답
- 테스트 6개: Service 단위 테스트 2, MockMvc 통합 테스트 3, 컨텍스트 로드 1
- `./gradlew bootJar`로 만든 jar를 `java -jar`로 띄워도 같은 API가 동작함

## 만난 문제와 해결

### 서버를 켰는데 테이블이 안 생김
- **원인:** `application.yaml` 들여쓰기 실수로 `jpa`, `h2`가 `datasource` 아래에 들어가 있었음. YAML은 들여쓰기가 곧 구조
- **해결:** `jpa`, `h2`를 `datasource`와 같은 깊이로 옮김

### H2 콘솔 로그인 안 됨
- **원인:** 콘솔 기본 JDBC URL이 내 설정과 다름
- **해결:** JDBC URL을 `jdbc:h2:mem:board`로 바꿔서 접속 (`application.yaml`의 `datasource.url`과 같아야 함)

### SQL로 직접 수정했더니 `updated_at`이 그대로
- **원인:** `@PreUpdate`는 JPA를 거쳐 수정할 때만 실행됨. H2 콘솔에서 `UPDATE` 문을 치면 JPA를 거치지 않음
- **배운 점:** 엔티티의 콜백·규칙은 애플리케이션 코드를 지날 때만 지켜짐. DB를 직접 고치면 우회됨

### 목록 API가 405
- **원인:** 컨트롤러에 `GET` 목록 메서드를 추가하고 서버를 다시 띄우지 않음. 실행 중인 서버는 예전 코드 그대로
- **해결:** 서버 재시작. 프론트의 핫 리로드와 달리 Java 코드는 다시 컴파일하고 다시 띄워야 반영됨

### 컴파일 에러: 반환 타입 불일치
- **원인:** 컨트롤러 반환 타입을 `PostResponse`로 바꾸고 `return`은 엔티티(`Post`)를 그대로 돌려줌. `returnnew` 오타도 있었음
- **해결:** `return PostResponse.from(post)`로 변환해서 돌려줌

### 빈 제목으로 보냈는데 201
- **원인 1:** `@Valid`를 안 붙임. DTO에 `@NotBlank`를 달아도 `@Valid`가 없으면 검사하지 않음
- **원인 2:** `@Valid`를 `@PathVariable` 앞에 붙임. `@Valid`는 **바로 뒤 매개변수 하나**에만 적용됨
- **해결:** `@Valid @RequestBody PostUpdateRequest request` 형태로 수정

### 없는 글 조회가 500
- **원인:** `PostNotFoundException`을 던지기만 하고 처리하는 곳이 없음. 처리기가 없는 예외는 전부 500
- **해결:** `GlobalExceptionHandler`에 `@ExceptionHandler(PostNotFoundException.class)` 추가해서 404로 응답

### 검증 메시지와 실제 규칙이 다름
- **증상:** `@Size(max = 100, message = "제목은 10자 이내로.")`
- **해결:** 메시지를 규칙에 맞춰 "제목은 100자 이하로 입력해 주세요."로 수정
- **배운 점:** 숫자를 규칙과 메시지 두 곳에 쓰면 한쪽만 바뀌기 쉬움. 회사 CLAUDE.md도 같은 이유로 제약값을 상수로 빼서 메시지 인자로 넘기라고 함

## 배운 것

- **세 계층의 역할:** Controller는 HTTP(요청 받기, 상태 코드, DTO 변환), Service는 규칙과 트랜잭션, Repository는 DB 읽기·쓰기. 식당으로 치면 홀 직원 / 주방장 / 창고 관리인
- **`JpaRepository`는 인터페이스만 써도 구현이 생김.** `save`, `findById`, `findAll(Pageable)`, `delete`를 Spring Data가 만들어 줌
- **변경 감지(dirty checking):** `@Transactional` 안에서 조회한 엔티티의 필드를 바꾸면 `save()`를 안 불러도 트랜잭션이 끝날 때 `UPDATE`가 나감
- **`@Transactional(readOnly = true)`를 클래스에 두고 쓰기 메서드에만 `@Transactional`을 덧붙임.** 기본은 읽기 전용, 쓰는 곳만 명시
- **DTO를 따로 두는 이유:** 엔티티(DB 모양)와 API 모양을 분리. FE에서 API 요청·응답 타입을 따로 정의하는 것과 같음
- **`PATCH`는 보낸 필드만 수정.** 그래서 `PostUpdateRequest`는 `@NotBlank` 대신 `@Size(min = 1)`로 "보냈다면 비어 있으면 안 됨"만 검사하고, 엔티티 `update()`는 `null`이 아닌 값만 반영
- **`201 Created`에는 `Location` 헤더로 새 글 주소를 알려줌.** `204 No Content`는 본문이 없음
- **H2 메모리 DB는 Spring 프로세스 안에 있음.** 서버(또는 jar)를 끄면 데이터도 사라짐. 2단계에서 MySQL로 바꾸는 이유
- **테스트 두 종류:** Mockito 단위 테스트는 DB 없이 Service 규칙만 빠르게 검사(`when().thenReturn()`으로 Repository 흉내). `@SpringBootTest` + MockMvc는 서버 전체를 띄워 실제 HTTP 흐름을 검사
- **`./gradlew bootJar`는 코드 + 라이브러리 + 내장 톰캣을 jar 하나로 묶음(fat jar).** Java만 있으면 어디서든 `java -jar`로 실행됨. 4단계부터 이 jar가 컨테이너와 서버로 옮겨짐
- **회사 코드와 다른 점:** 회사 `external-api`는 WebFlux라 컨트롤러가 `Mono`를 돌려주고, 엔티티·리포지토리는 `domain` 모듈에 따로 있음. 사용자에게 보이는 에러는 `PostypeRuntimeException` + `ErrorCode`. Spring Boot 버전도 회사 3.2.12, 실습 4.2.0으로 다름
