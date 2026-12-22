# 스프린트 미션 5: RESTful API, Swagger 문서, 프론트엔드 연동, 배포

- 배포 주소: [https://(배포 주소).up.railway.app](https://17-sprint-mission-production-e94f6b3d.up.railway.app/)
- API 문서(Swagger UI): [https://(배포 주소).up.railway.app/](https://17-sprint-mission-production-e94f6b3d.up.railway.app/swagger-ui/index.html)
- Postman 컬렉션: `postman/discodeit.postman_collection.json`

> 배포 환경은 데이터를 서버 디스크(`data/`)에 저장해서, 재배포하면 데이터가 초기화된다. 접속했을 때 비어 있으면 회원가입부터 해 주세요.

## 1. 미션 5에서 바뀐 것

```
[미션 4]  Postman ──HTTP──▶ Controller(/api/도메인/동작?id=) ──▶ Service ──▶ Repository

[미션 5]  브라우저(제공된 프론트엔드) ─┐
          Postman / Swagger UI ───────┼─HTTP─▶ Controller(/api/자원들/{id}) ──▶ Service ──▶ Repository
                                      │          └─ springdoc이 읽어서 /v3/api-docs 문서 생성
          Railway(배포) ───────────────┘
```

- 컨트롤러 URL을 제공된 API 스펙에 맞춰 RESTful하게 다시 설계했다. 서비스와 DTO는 거의 그대로고, 컨트롤러가 요청을 **어떤 주소로 받는지**만 바뀌었다.
- springdoc-openapi로 API 문서를 자동 생성하고, Swagger UI로 테스트했다.
- 제공된 프론트엔드(`fe_1.0.0.zip`)를 정적 리소스로 서빙해서 서버 하나로 화면과 API를 함께 띄운다.
- Railway에 배포했다.

## 2. RESTful 재설계

### 규칙

| # | 규칙 | 예 |
| --- | --- | --- |
| 1 | URL은 자원 이름(복수형)으로 시작한다 | `/api/user` → `/api/users`, `/api/readStatus` → `/api/readStatuses` |
| 2 | URL에서 동작 이름을 뺀다. 동작은 HTTP 메서드가 나타낸다 | `POST /api/user/create` → `POST /api/users` |
| 3 | 자원 **하나**를 가리키면 경로 변수(`@PathVariable`), 목록을 **거르면** 쿼리 파라미터(`@RequestParam`) | `DELETE /api/users/{userId}`, `GET /api/channels?userId=` |
| 4 | 수정은 PUT → PATCH. 수정 DTO는 바꿀 값만 보내는 부분 수정이기 때문이다 | `PATCH /api/messages/{messageId}` |
| 5 | 생성 종류가 둘이면 종류를 URL에, 딸린 자원은 하위 경로로 | `POST /api/channels/public`, `PATCH /api/users/{userId}/userStatus` |

- 로그인(`POST /api/auth/login`)은 저장된 자원이 아니라 인증 동작이라 그대로 두었다.
- 상태 코드(생성 201, 조회·수정 200, 삭제 204)와 요청·응답 DTO의 필드 이름은 미션 4에서 이미 스펙과 같았다.
- 수정 요청 DTO 이름만 스펙에 맞춰 `ChannelUpdateRequest` → `PublicChannelUpdateRequest`로 바꿨다. 비공개 채널은 수정할 수 없어서 이 이름이 뜻에도 더 맞는다.

### API 목록

| 기능 | 메서드 | URL | 요청 | 응답 |
| --- | --- | --- | --- | --- |
| 사용자 등록 | POST | `/api/users` | multipart: `userCreateRequest`(JSON), `profile`(파일, 선택) | 201 `UserDto` |
| 사용자 목록 | GET | `/api/users` | - | 200 `List<UserDto>` |
| 사용자 수정 | PATCH | `/api/users/{userId}` | multipart: `userUpdateRequest`(JSON), `profile`(파일, 선택) | 200 `UserDto` |
| 사용자 삭제 | DELETE | `/api/users/{userId}` | - | 204 |
| 온라인 상태 업데이트 | PATCH | `/api/users/{userId}/userStatus` | JSON: `UserStatusUpdateRequest` | 200 `UserStatus` |
| 로그인 | POST | `/api/auth/login` | JSON: `LoginRequest` | 200 `UserDto` |
| 공개 채널 생성 | POST | `/api/channels/public` | JSON: `PublicChannelCreateRequest` | 201 `Channel` |
| 비공개 채널 생성 | POST | `/api/channels/private` | JSON: `PrivateChannelCreateRequest` | 201 `Channel` |
| 공개 채널 수정 | PATCH | `/api/channels/{channelId}` | JSON: `PublicChannelUpdateRequest` | 200 `Channel` |
| 채널 삭제 | DELETE | `/api/channels/{channelId}` | - | 204 |
| 사용자가 볼 수 있는 채널 목록 | GET | `/api/channels?userId=` | - | 200 `List<ChannelDto>` |
| 메시지 보내기 | POST | `/api/messages` | multipart: `messageCreateRequest`(JSON), `attachments`(파일 여러 개, 선택) | 201 `Message` |
| 채널의 메시지 목록 | GET | `/api/messages?channelId=` | - | 200 `List<Message>` |
| 메시지 수정 | PATCH | `/api/messages/{messageId}` | JSON: `MessageUpdateRequest` | 200 `Message` |
| 메시지 삭제 | DELETE | `/api/messages/{messageId}` | - | 204 |
| 수신 정보 생성 | POST | `/api/readStatuses` | JSON: `ReadStatusCreateRequest` | 201 `ReadStatus` |
| 사용자의 수신 정보 목록 | GET | `/api/readStatuses?userId=` | - | 200 `List<ReadStatus>` |
| 수신 정보 수정 | PATCH | `/api/readStatuses/{readStatusId}` | JSON: `ReadStatusUpdateRequest` | 200 `ReadStatus` |
| 파일 단건 조회 | GET | `/api/binaryContents/{binaryContentId}` | - | 200 `BinaryContent` |
| 파일 여러 개 조회 | GET | `/api/binaryContents?binaryContentIds=id1,id2` | - | 200 `List<BinaryContent>` |

### 제공된 스펙과 비교

oasdiff로 제공된 스펙(Base)과 우리 `/v3/api-docs`(Revision)를 비교해서 **Breaking change 0개**를 확인했다. 처음 비교했을 때 채널 생성(201)·삭제(204) 응답이 200으로 문서화돼 Breaking 3개가 나왔고, `ChannelController`에 `@ApiResponse`를 추가해서 해결했다.

### 스펙과 일부러 다르게 둔 것

- **사용자 등록·수정·로그인 응답은 스펙의 `User` 대신 `UserDto`를 쓴다.** 비밀번호가 응답에 실려 브라우저 개발자 도구, 로그, 프론트엔드 저장소에 남지 않게 하기 위해서다. `UserDto`에는 password를 뺀 `User`의 필드가 모두 있어서 프론트엔드 연동에는 영향이 없다.
- **로그인 실패는 "사용자 없음"과 "비밀번호 틀림"을 구분하지 않고 둘 다 401로 응답한다.** 스펙은 404와 400으로 나뉘어 있지만, 응답 코드로 가입된 username을 알아낼 수 없게(사용자 열거 방지) 하나로 두었다. 중복 가입 같은 다른 400과 구분되도록 인증 실패 전용 예외(`AuthenticationFailedException`)를 만들어 401로 매핑했다. 제공된 프론트엔드도 401일 때 "아이디 또는 비밀번호가 올바르지 않습니다."를 보여 준다. (미션 4 리뷰 반영)
- **채널 생성·수정 응답은 스펙의 `Channel` 대신 `ChannelDto`를 쓴다.** 조회와 같은 모양으로 맞춰 클라이언트가 채널 응답을 한 가지로 다룰 수 있게 했다. 필드가 늘어나기만 해서 프론트엔드와 호환된다. (미션 4 리뷰 반영)
- **문서의 서버 주소(`servers`)를 비워 두었다.** 스펙은 `http://localhost:8080`이지만, 그렇게 적으면 배포 주소의 Swagger UI에서 보낸 요청이 보는 사람의 컴퓨터로 간다. 비워 두면 springdoc이 접속한 주소를 자동으로 넣는다.

## 3. Swagger 문서 (springdoc-openapi)

- 의존성: `org.springdoc:springdoc-openapi-starter-webmvc-ui:3.2.1`. Spring Boot 4는 springdoc 3.x를 써야 한다.
- 주소: 문서 JSON `/v3/api-docs`, 화면 `/swagger-ui/index.html`
- `config/SwaggerConfig`: `OpenAPI` Bean으로 제목("Discodeit API 문서"), 설명, 버전을 설정했다.
- 컨트롤러 어노테이션
  - `@Tag`: 컨트롤러 그룹 이름과 설명 (User, Channel, Message, ReadStatus, BinaryContent, Auth)
  - `@Operation(summary)`: API 하나의 이름 (스펙의 summary와 같게)
  - `@ApiResponse`: API마다 실제로 나오는 응답 코드만 적었다. 오류 응답에는 `content = @Content(schema = @Schema(implementation = ErrorResponse.class))`를 붙여, 오류일 때 성공 DTO가 아니라 `ErrorResponse`가 온다는 걸 문서에 남겼다.
  - `@Parameter`: 경로 변수, 쿼리 파라미터, multipart 파트 설명
- `springdoc.override-with-generic-response: false`: 이 설정이 없으면 springdoc이 `GlobalExceptionHandler`의 예외 응답(400·404·405·500)을 **모든 API**에 붙인다. 끄고 API마다 직접 적었다.

### multipart 요청의 415 문제

Swagger UI에서 사용자 등록을 보내면 415(`Content-Type 'application/octet-stream' is not supported`)가 났다. Swagger UI가 multipart의 JSON 파트(`userCreateRequest`)를 Content-Type 없이(= octet-stream) 보내서, Spring이 그 파트를 DTO로 읽지 못했기 때문이다.

JSON 파트에 `@Parameter(content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE))`를 붙여 문서에 "이 파트는 JSON"이라고 적었다. springdoc이 문서에 `encoding.contentType: application/json`을 만들고, Swagger UI가 그대로 `type=application/json`을 붙여 보내서 해결됐다.

## 4. Postman 테스트

- 컬렉션: `postman/discodeit.postman_collection.json`
- 요청의 URL과 메서드를 새 API에 맞게 바꾸고, Runner로 두 번 연속 실행해 모두 통과했다.
- 사용자 등록 요청이 실행할 때마다 `runId`(타임스탬프)로 고유한 username을 만들어서, 데이터가 남아 있어도 반복 실행할 수 있다.
- 응답에서 받은 id는 After response 스크립트가 컬렉션 변수(`userId`, `publicChannelId` 등)에 저장하고, `pm.test`로 상태 코드와 핵심 값을 검사한다.
- 실행 전에 컬렉션 변수 `baseUrl`을 확인한다. 기본값은 `http://localhost:8080`이다.

## 5. 프론트엔드 연동

```
src/main/resources/static/
├── index.html
├── favicon.ico
└── assets/
    ├── index-CRrRqFH4.js
    └── index-kQJbKSsj.css
```

- Spring Boot는 `static` 폴더의 파일을 주소와 1:1로 내려주고, `index.html`은 `/`로 접속하면 열린다.
- 미션 4의 화면 파일(`user-list.html` 등)은 예전 URL을 불러서 삭제했다. 미션 4 결과물은 `홍현석-sprint4` 브랜치에 남아 있다.
- 프론트엔드는 API를 `/api`(상대 경로)로 부른다. 그래서 로컬에서는 `localhost:8080/api`, 배포 환경에서는 배포 주소의 `/api`로 자동으로 바뀐다.
- 화면이 부르는 API와 응답에서 꺼내 쓰는 필드를 빌드된 JS에서 찾아 우리 컨트롤러·DTO와 맞는지 확인했다.

## 6. 배포 (Railway)

Railway는 GitHub 레포의 `홍현석-sprint5` 브랜치를 받아 Railpack으로 빌드하고 실행한다. 배포 전에 아래를 설정했다.

| 설정 | 이유 |
| --- | --- |
| `server.port: ${PORT:8080}` | Railway가 앱이 열 포트를 `PORT` 환경 변수로 알려 준다. 없으면(로컬) 8080 |
| `tasks.named('jar') { enabled = false }` | `build/libs`에 실행 가능한 jar 하나만 만든다. plain jar가 있으면 실행할 jar를 잘못 고를 수 있다 |
| `gradlew` 실행 권한(`100755`) | Windows에서 만든 파일은 Git에 실행 권한 없이 기록된다. Linux 빌드 환경에서 `./gradlew`가 실행되도록 맞췄다 |
| Custom Start Command: `java -jar build/libs/17-sprint-mission-1.0-SNAPSHOT.jar` | Railpack의 기본 실행 명령은 jar를 `*/build/libs/`(하위 모듈 폴더)에서 찾는다. 모듈이 하나인 이 프로젝트는 jar가 `build/libs/`에 있어서 직접 지정했다 |
| Networking → Generate Domain | 바깥에서 접속할 주소(`*.up.railway.app`)를 만들고, 앱의 포트로 연결한다 |

- Java는 Railpack 기본값인 21로 빌드된다. Spring Boot 4는 Java 17 이상이면 된다.
- File Repository가 서버 디스크에 저장해서 재배포하면 데이터가 초기화된다. 이번 미션에서는 그대로 두었고, 이후 DB를 붙이면 해결된다.
- 무료 사용량 제한이 있어서 코드 리뷰가 끝나면 배포 인스턴스를 삭제한다.

## 7. 로컬 실행

1. `DiscodeitApplication` 실행
2. 화면: http://localhost:8080
3. API 문서: http://localhost:8080/swagger-ui/index.html