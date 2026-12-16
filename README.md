# 스프린트 미션 4: 컨트롤러 레이어와 웹 API

## 1. 호출하는 쪽의 변화: main → Controller

```
[미션 3]  DiscodeitApplication.main ──자바 메서드 호출──▶ Service ──▶ Repository

[미션 4]  Postman / 브라우저 ──HTTP──▶ Controller ──▶ Service ──▶ Repository
                                     (요청 → DTO 변환, 응답·상태 코드 결정)
```

- 미션 3까지 서비스를 호출하던 main의 테스트 코드를 지우고, main에는 `SpringApplication.run`만 남겼다.
- `spring-boot-starter`를 `spring-boot-starter-webmvc`로 바꿔 내장 Tomcat, Spring MVC, Jackson을 추가했다. 이제 main이 끝나도 서버가 8080 포트에서 요청을 기다린다.
- 컨트롤러는 **요청을 받아 서비스가 이해하는 형태로 바꾸고, 결과를 HTTP 응답으로 만드는 일**만 한다. "PRIVATE 채널은 수정 불가" 같은 규칙은 서비스에 그대로 둔다. 컨트롤러에 두면 HTTP로 들어온 요청만 막히고, 다른 곳에서 서비스를 직접 호출하면 규칙이 통과되기 때문이다.

## 2. API 목록

| 기능 | 메서드 | URL | 요청 | 응답 |
| --- | --- | --- | --- | --- |
| 사용자 등록 | POST | `/api/user/create` | multipart: `userCreateRequest`(JSON), `profile`(파일, 선택) | 201 `UserDto` |
| 사용자 수정 | PUT | `/api/user/update?userId=` | multipart: `userUpdateRequest`(JSON), `profile`(파일, 선택) | 200 `UserDto` |
| 사용자 삭제 | DELETE | `/api/user/delete?userId=` | - | 204 |
| 사용자 전체 조회 | GET | `/api/user/findAll` | - | 200 `List<UserDto>` |
| 온라인 상태 업데이트 | PUT | `/api/user/updateUserStatusByUserId?userId=` | JSON: `UserStatusUpdateRequest` | 200 `UserStatus` |
| 로그인 | POST | `/api/auth/login` | JSON: `LoginRequest` | 200 `UserDto` |
| 공개 채널 생성 | POST | `/api/channel/createPublic` | JSON: `PublicChannelCreateRequest` | 201 `Channel` |
| 비공개 채널 생성 | POST | `/api/channel/createPrivate` | JSON: `PrivateChannelCreateRequest` | 201 `Channel` |
| 공개 채널 수정 | PUT | `/api/channel/update?channelId=` | JSON: `ChannelUpdateRequest` | 200 `Channel` |
| 채널 삭제 | DELETE | `/api/channel/delete?channelId=` | - | 204 |
| 사용자가 볼 수 있는 채널 목록 | GET | `/api/channel/findAll?userId=` | - | 200 `List<ChannelDto>` |
| 메시지 보내기 | POST | `/api/message/create` | multipart: `messageCreateRequest`(JSON), `attachments`(파일 여러 개, 선택) | 201 `Message` |
| 메시지 수정 | PUT | `/api/message/update?messageId=` | JSON: `MessageUpdateRequest` | 200 `Message` |
| 메시지 삭제 | DELETE | `/api/message/delete?messageId=` | - | 204 |
| 채널의 메시지 목록 | GET | `/api/message/findAllByChannelId?channelId=` | - | 200 `List<Message>` (작성 시간순) |
| 수신 정보 생성 | POST | `/api/readStatus/create` | JSON: `ReadStatusCreateRequest` | 201 `ReadStatus` |
| 수신 정보 수정 | PUT | `/api/readStatus/update?readStatusId=` | JSON: `ReadStatusUpdateRequest` | 200 `ReadStatus` |
| 사용자의 수신 정보 목록 | GET | `/api/readStatus/findAllByUserId?userId=` | - | 200 `List<ReadStatus>` |
| 파일 단건 조회 | GET | `/api/binaryContent/find?binaryContentId=` | - | 200 `BinaryContent` |
| 파일 여러 개 조회 | GET | `/api/binaryContent/findAllByIdIn?binaryContentIds=id1,id2` | - | 200 `List<BinaryContent>` |

모든 매핑은 요구사항대로 `@GetMapping` 같은 축약형 없이 `@RequestMapping(value, method, consumes)`만 사용했다.

## 3. API를 설계하면서 정한 규칙

**URL: `/api/도메인/동작?파라미터=`**
- 심화 요구사항이 `/api/user/findAll`, `/api/binaryContent/find?binaryContentId=`를 지정해서, 나머지도 같은 모양으로 통일했다.
- 실무에서 많이 쓰는 REST 스타일(`DELETE /api/users/{id}`)은 동작을 HTTP 메서드로 표현하고 URL에는 자원 이름만 둔다. 이번 미션에서는 지정된 URL과 맞추는 것을 우선했다.

**HTTP 메서드와 상태 코드**

| 동작 | 메서드 | 성공 코드 |
| --- | --- | --- |
| 조회 | GET | 200 |
| 생성 | POST | 201 |
| 수정 | PUT | 200 |
| 삭제 | DELETE | 204 (본문 없음, `ResponseEntity<Void>`) |
| 로그인 | POST | 200 (새로 만드는 것이 없으므로 201이 아님) |

- 로그인을 GET으로 하면 password가 URL에 남아 브라우저 기록과 서버 로그에 기록된다. 그래서 본문에 담는 POST를 썼다.
- 반환값을 그대로 돌려주면 항상 200이 나가므로, 상태 코드를 정하기 위해 모든 메서드가 `ResponseEntity`를 반환한다.

**요청 값을 받는 방법**

| 어노테이션 | 어디서 꺼내나 | 쓴 곳 |
| --- | --- | --- |
| `@RequestParam` | URL의 `?key=value` | 누구를(id) 대상으로 할지 |
| `@RequestBody` | 본문 전체(JSON) | 파일 없이 값만 보낼 때 |
| `@RequestPart` | multipart 본문의 각 칸 | 파일과 JSON을 함께 보낼 때 (프로필, 첨부파일) |

- 수정 API는 "누구를"은 URL(`@RequestParam`)에, "무엇으로"는 본문에 담는다. 미션 3 서비스의 `update(id, request)` 모양과 그대로 맞는다.
- 본문에 없는 필드는 Jackson이 `null`로 채우고, 엔티티의 `update`가 `null`을 건너뛰므로 **부분 수정**이 된다. 의미로는 PATCH에 가깝지만 이번에는 PUT으로 통일했다.
- `List<MultipartFile>`은 같은 이름(`attachments`)의 칸 여러 개를, `@RequestParam List<UUID>`는 `?ids=a,b`나 `?ids=a&ids=b`를 리스트로 받는다.

## 4. 컨트롤러를 만들면서 바꾼 것

- **사용자 등록·수정 응답을 `User` → `UserDto`로 바꿨다.** `User`에 `@Getter`가 있어서 그대로 응답하면 Jackson이 `password`까지 JSON에 넣는다. `UserService.create/update`의 반환 타입을 `UserDto`로 바꿔, 온라인 여부 계산(`toDto`)도 서비스에서 한 번에 하도록 했다.
- **`MultipartFileConverter`를 따로 만들었다.** `MultipartFile`은 웹 계층의 타입이라 서비스에 넘기지 않고, 컨트롤러에서 `BinaryContentCreateRequest`로 바꿔 넘긴다. 사용자 프로필과 메시지 첨부 두 곳에서 같은 변환이 필요해서, 상태가 없는 static 메서드로 분리했다.
- **`UserDto.online`을 `boolean` → `Boolean`으로 바꿨다.** 심화 요구사항의 `UserDto`와 타입을 맞췄다. `from(User, boolean)`은 그대로 두고 오토박싱으로 넣는다.
- **채널 메시지 목록을 작성 시간순으로 정렬했다.** File Repository는 파일 목록을 읽는 순서대로 돌려주기 때문에 보낸 순서와 다르게 나왔다. 채팅 화면은 시간순이 필요하므로 서비스에서 `createdAt` 기준으로 정렬한다.
- 컨트롤러는 클라이언트가 보는 기능 단위로 나눴다. 온라인 상태 업데이트는 UserStatusService를 쓰지만 "사용자 관리" 기능이라 `UserController`에 두었고, 로그인은 데이터가 아닌 인증 기능이라 `AuthController`로 분리했다.

## 5. 전역 예외 처리

`@RestControllerAdvice`를 붙인 `GlobalExceptionHandler` 하나에서 모든 컨트롤러의 예외를 처리한다.

| 예외 | 상황 | 응답 |
| --- | --- | --- |
| `NoSuchElementException` | 없는 id로 조회·수정·삭제 | 404 |
| `IllegalArgumentException` | 중복, PRIVATE 채널 수정, 로그인 실패 | 400 |
| `MethodArgumentTypeMismatchException` | `?userId=abc`처럼 형식이 틀린 파라미터 | 400 |
| `HttpMessageNotReadableException` | JSON 문법 오류 | 400 |
| Spring의 요청 오류 (`org.springframework.web.ErrorResponse` 구현체) | 파라미터 누락, 없는 URL, 지원하지 않는 Content-Type 등 | Spring이 정한 코드 (400, 404, 415 …) |
| 그 밖의 모든 예외 | 파일 읽기 실패 등 서버 문제 | 500 |

모든 에러는 같은 모양으로 응답한다.

```json
{
  "timestamp": "2026-12-16T06:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "User를 찾을 수 없습니다. id=…"
}
```

- 처리 전에는 서비스 예외가 모두 500이었고, 응답만 보고는 이유를 알 수 없어서 서버 로그를 봐야 했다.
- `@ExceptionHandler(Exception.class)`는 Spring의 요청 오류까지 잡는다. 그대로 두면 원래 400·404인 오류가 500으로 바뀌어서, Spring이 상태 코드를 알고 있는 예외는 그 코드를 그대로 쓰도록 분기했다.
- 500일 때는 예외 메시지 대신 "서버 내부 오류가 발생했습니다."만 보낸다. 파일 경로 같은 서버 내부 정보가 메시지에 들어 있기 때문이다. 자세한 내용은 `log.error`로 서버 로그에만 남긴다.

## 6. Postman 테스트

`postman/discodeit.postman_collection.json` (요청 35개, 테스트 63개)

```
discodeit
 ├ 1. 사용자      등록 2명 → 목록 → 수정 → 온라인 상태 → 삭제용 등록 → 삭제
 ├ 2. 권한        로그인
 ├ 3. 채널        공개·비공개 생성 → 수정 → 목록 → 삭제용 생성 → 삭제
 ├ 4. 메시지      첨부 2개 메시지 → 첨부 없는 메시지 → 수정 → 목록 → 삭제용 메시지 → 삭제
 ├ 5. 수신 정보   생성 → 수정 → 사용자별 목록
 ├ 6. 파일        단건 조회 → 여러 개 조회
 └ 7. 실패 케이스  중복(400), 없는 id(404), 형식 오류(400), 로그인 실패(400), PRIVATE 수정(400),
                  삭제된 채널·첨부파일 조회(404) 등 10개
```

- id를 손으로 복사하지 않도록, 응답을 받으면 `pm.collectionVariables.set`으로 id를 컬렉션 변수에 저장하고 다음 요청이 `{{userId}}`처럼 쓴다.
- 요청마다 `pm.test`로 상태 코드와 핵심 값(password 없음, 첨부 개수, 정렬 순서, 로그인 실패 메시지가 같은지)을 검사한다.
- 주소는 `{{baseUrl}}` 변수 하나로 관리한다.
- 실패 케이스 폴더는 "실패해야 할 때 정확히 실패하는지"를 검사한다. 메시지를 지운 뒤 그 첨부파일을 조회해 404가 나오는지 확인해서, 삭제할 때 딸린 데이터도 지워지는지 검증했다.

**실행 방법**
1. 앱을 중지하고 `data` 폴더를 지운 뒤 다시 실행한다. (테스트가 빈 상태를 가정한다)
2. Postman에서 컬렉션을 Import하고 `baseUrl`이 `http://localhost:8080`인지 확인한다.
3. 파일 필드(사용자 등록의 `profile`, 메시지의 `attachments`)는 export 파일에 파일 자체가 들어가지 않는다. Postman 설정의 Working Directory에 이미지를 넣고 파일을 다시 선택한다.
4. Run collection → 전체 실행

## 7. 정적 리소스 서빙 (심화)

`src/main/resources/static` 안의 파일은 코드 없이 URL 경로 그대로 서빙된다.

| 화면 | 주소 | 설명 |
| --- | --- | --- |
| 제공된 화면 | `/user-list.html` | `user-list.html`, `script.js`, `styles.css` |
| 생성형 AI로 만든 화면 | `/` | `index.html` 하나 (CSS·JS 포함). `index.html`은 웰컴 페이지라 `/`로 접속된다 |

두 화면 모두 `/api/user/findAll`로 목록을 받고, `profileId`가 있으면 `/api/binaryContent/find`로 이미지를 받는다. JSON은 텍스트라 `byte[]`를 담을 수 없어서 Jackson이 `bytes`를 **Base64 문자열**로 보내고, 브라우저는 `data:{contentType};base64,{bytes}`로 이미지를 바로 그린다.

**AI로 만든 화면에서 달라진 점** (Claude에게 같은 API를 쓰는 디스코드 스타일 화면을 요청한 뒤 검토)
- 프로필이 없으면 기본 이미지 파일 대신 이름 첫 글자가 들어간 색 동그라미를 보여 준다. (제공된 코드는 `default-avatar.png`를 쓰는데 zip에 파일이 없어 깨진다)
- 프로필 이미지를 한 명씩 기다리지 않고 `Promise.all`로 동시에 요청한다.
- 이름·이메일을 `innerHTML` 대신 `textContent`로 넣는다. username이 `<img src=x onerror=alert(1)>`인 사용자로 확인했을 때 스크립트가 실행되지 않고 글자로 보였다.
- 온라인 사용자를 먼저 보여 주고, 전체·온라인 인원 수와 새로고침 버튼을 추가했다.

## 8. 테스트하면서 확인한 점

- **400·415는 응답이 아니라 서버 로그에 이유가 있었다.** (전역 예외 처리 전) `MissingServletRequestParameterException`은 URL에 `?userId`가 빠진 것, `HttpMessageNotReadableException`은 JSON 형식 오류, 메시지 없는 415는 본문이 아예 없다는 뜻이었다. 로그의 `Resolved [...]` 한 줄로 원인을 바로 찾을 수 있었다.
- **404와 400은 확인할 곳이 다르다.** 404는 URL(경로 오타), 400은 파라미터와 본문을 먼저 본다.
- **Postman은 체크된 줄만 보낸다.** form-data의 체크가 꺼져 있으면 필수 part가 없다는 400이나 본문이 없다는 415가 난다.
- **컬렉션 변수는 그 컬렉션에 저장된 요청에서만 바뀐다.** 저장하지 않은 요청에서는 `{{userId}}`가 글자 그대로 서버로 가서 UUID 변환 에러가 났다.
- **Runner는 Working Directory 밖의 파일을 에러 없이 빼고 보낸다.** 그래서 201인데 첨부가 0개였다. 변수를 저장하는 요청에 "첨부 개수" 검사를 넣어 두니 문제가 생긴 요청에서 바로 FAIL이 났다. 검사가 없을 때는 한참 뒤 다른 요청에서 엉뚱한 400으로 드러났다.
- **multipart의 같은 이름 칸이 여러 개면, 파라미터가 `MultipartFile` 하나일 때 첫 번째만 쓰인다.** 프로필을 2개 보내도 에러 없이 첫 번째만 저장된다.

## 9. 단점과 생각해 볼 점

- **요청한 사람이 누구인지 확인하지 않는다.** id만 알면 누구든 다른 사람의 메시지를 수정·삭제하고 파일을 조회할 수 있다. 로그인 상태를 유지하는 기능(세션, 토큰)이 생긴 뒤에 "작성자 본인인가"를 검사해야 한다.
- **로그인 실패가 401이 아니라 400이다.** `AuthService`가 중복 검사와 같은 `IllegalArgumentException`을 던져서 구분할 수 없다. 인증 실패용 예외를 따로 만들면 401로 나눌 수 있다.
- **수신 정보 생성 API로 비공개 채널에 참여자를 추가할 수 있다.** 비공개 채널의 참여자를 ReadStatus로 판단하기 때문에, 참여자가 아닌 사람의 ReadStatus를 만들면 그 사람에게 채널이 보이게 된다. "비공개 채널은 이미 참여한 사람만 만들 수 있다" 같은 규칙이 필요하다.
- **존재 확인이 API마다 다르다.** 메시지 목록은 없는 채널이면 404지만, 채널 목록은 없는 userId여도 공개 채널을 돌려준다. 빈 결과와 잘못된 id를 클라이언트가 구분할 수 있도록 한쪽으로 맞추는 것이 좋다.
- **프로필 파일을 여러 개 보내도 에러가 나지 않는다.** `List<MultipartFile>`로 받아 2개 이상이면 400으로 막으면 실수를 바로 알 수 있다.
- **파일을 JSON(Base64)으로 보내면 크기가 약 1.33배가 된다.** 이미지를 화면에 띄울 때마다 JSON 전체를 파싱해야 한다. 파일은 `Content-Type: image/png`로 바이트를 그대로 응답하는 별도 API가 더 효율적이다.
- **제공된 화면 코드는 사용자 이름을 `innerHTML`로 넣어 XSS에 취약하다.** AI로 만든 화면은 `textContent`로 바꿨다.
- **여러 id를 URL에 담는 방식은 URL 길이 제한이 있다.** 첨부파일 몇 개를 조회하는 데는 충분하지만, 수백 개를 한 번에 조회하는 용도로는 맞지 않는다.