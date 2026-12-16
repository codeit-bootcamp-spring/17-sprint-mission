# 17-sprint-mission
Spring 백엔드 트랙 17기 스프린트 미션 제출 리포지토리입니다.

## 서비스 구현체 분석: JCF*Service vs File*Service

### 1. 구분 기준

코드 한 줄마다 **"저장소를 DB로 바꿔도 이 줄이 그대로 남는가?"**를 기준으로 나눴다.

| 구분 | 의미 | 예 |
| --- | --- | --- |
| 비즈니스 로직 | 저장 방식과 상관없는 서비스의 규칙 | 객체 생성, 엔티티 수정 규칙, 없는 id면 예외, 연관 데이터 존재 확인 |
| 저장 로직 | 데이터를 넣고, 꺼내고, 지우는 방법 | `Map.put/get/remove`, 파일 쓰기·읽기·삭제 |

### 2. 메서드별 분석 (UserService 기준)

| 메서드 | 비즈니스 로직 | 저장 로직 (JCF) | 저장 로직 (File) |
| --- | --- | --- | --- |
| 필드·생성자 | - | `Map<UUID, User> data` 초기화 | 저장 폴더 경로 `data/user` 지정, 폴더 생성 |
| create | `new User(...)`로 객체 생성 후 반환 | `data.put(id, user)` | `[id].ser` 파일에 직렬화해서 쓰기 |
| find | 없으면 `NoSuchElementException` | `data.get(id)` | `Files.notExists`로 확인 후 역직렬화 |
| findAll | - | `data.values().stream().toList()` | `Files.list`로 `.ser` 파일을 모두 읽기 |
| update | `find`로 찾고 `user.update(...)` 호출 후 반환 | 없음 (Map 안의 객체를 직접 고쳐서 자동 반영) | 수정한 객체를 파일에 다시 쓰기 |
| delete | 없었으면 `NoSuchElementException` | `data.remove(id)` | `Files.deleteIfExists` |

ChannelService도 같은 구조이고, MessageService는 `create`에 비즈니스 로직이 하나 더 있다.

| 메서드 | 비즈니스 로직 |
| --- | --- |
| MessageService.create | `userService.find(authorId)`, `channelService.find(channelId)`로 작성자와 채널이 존재하는지 확인 |

### 3. 공통점

- 같은 서비스 인터페이스를 구현해서, `Application`은 구현체를 만드는 줄만 바꾸면 그대로 동작한다.
- **비즈니스 로직은 두 구현체에서 똑같다.** 객체 생성, `entity.update(...)` 호출, 예외를 던지는 조건과 메시지까지 같다.
- 저장 로직이 하는 일의 종류도 같다: 저장하기, 하나 꺼내기, 전부 꺼내기, 있는지 확인하기, 지우기.

### 4. 차이점

| 항목 | JCF*Service | File*Service |
| --- | --- | --- |
| 저장 위치 | 메모리 (`Map`) | 디스크 (`data/[도메인]/[id].ser`) |
| 데이터 수명 | 프로그램을 끄면 사라짐 | 프로그램을 꺼도 남음 (영속화) |
| 조회 결과 | Map 안의 **같은 객체** | 파일에서 읽어 **새로 만든 객체** |
| 수정 반영 | 객체만 고치면 끝 | 고친 뒤 **다시 저장해야** 반영됨 |
| 예외 처리 | 없음 | 파일 작업의 `IOException` 처리 필요 |
| 자원 관리 | 없음 | 파일·폴더 스트림을 `try-with-resources`로 닫아야 함 |

가장 큰 차이는 **update**다.

```java
// JCF: find가 Map 안의 객체를 그대로 돌려주므로 고치기만 하면 반영된다
User user = find(id);
user.update(username, email, password);
return user;

// File: find가 파일을 읽어 복사본을 만들므로, 고친 뒤 다시 저장해야 한다
User user = find(id);
user.update(username, email, password);
save(user);
return user;
```

JCF에서는 "고친 객체를 저장한다"는 단계가 Map의 특성 때문에 드러나지 않았을 뿐이다. 저장소에 상관없이 동작하려면 이 단계를 항상 거쳐야 한다.

### 5. 문제점과 개선 방향

- 비즈니스 로직이 두 구현체에 **복사**되어 있다. 규칙을 하나 바꾸면 두 클래스를 모두 고쳐야 하고, 저장 방식이 늘어날수록 고칠 곳도 늘어난다.
- 저장 방식을 바꾸려면 비즈니스 로직까지 포함된 서비스 클래스를 통째로 새로 만들어야 한다.

그래서 저장 로직을 도메인별 **Repository**로 분리한다.

| 저장 로직이 하는 일 | Repository 메서드 |
| --- | --- |
| 저장하기 (`put` / 파일 쓰기) | `save` |
| 하나 꺼내기 (`get` / 파일 읽기) | `findById` |
| 전부 꺼내기 (`values` / 폴더 목록 읽기) | `findAll` |
| 있는지 확인 (`containsKey` / `Files.exists`) | `existsById` |
| 지우기 (`remove` / 파일 삭제) | `deleteById` |

- "있는지 확인하는 방법"은 Repository가, "없으면 예외를 던진다"는 결정은 서비스가 맡는다. 그래서 `findById`는 예외 대신 `Optional`을 돌려준다.
- 서비스는 Repository 인터페이스만 사용하고, 비즈니스 로직은 한 곳(`Basic*Service`)에만 둔다.


## 관심사 분리: 이전 서비스 구현체와 Basic*Service 비교

### 1. 구조 비교

```
[이전] 서비스 하나에 비즈니스 로직 + 저장 로직
JCFUserService   = 비즈니스 로직 + Map 저장
FileUserService  = 비즈니스 로직(복사본) + 파일 저장

[이후] 서비스와 저장소를 분리하고 생성자로 주입
BasicUserService (비즈니스 로직만)
        │ UserRepository 인터페이스에 저장을 부탁
        ▼
UserRepository
 ├─ JCFUserRepository   (Map 저장만)
 └─ FileUserRepository  (파일 저장만)
```

| 항목 | JCF*Service / File*Service | Basic*Service + Repository |
| --- | --- | --- |
| 비즈니스 로직 위치 | 구현체마다 복사되어 있음 | `Basic*Service` 한 곳 |
| 저장 로직 위치 | 서비스 안 (`Map`, 파일 입출력) | `*Repository` 구현체 |
| 서비스가 의존하는 것 | `Map`, `Path`, `ObjectOutputStream` 등 구체적인 저장 방식 | `*Repository` 인터페이스 |
| 저장 방식을 정하는 곳 | 어떤 서비스 클래스를 `new` 하느냐 | 서비스에 어떤 Repository를 넣어 주느냐 |
| 서비스 안의 `try-catch`, `IOException` 처리 | File*Service에 있음 | 없음 (Repository가 처리) |

### 2. 변경이 생겼을 때 고치는 곳

| 상황 | 이전 | 이후 |
| --- | --- | --- |
| 저장 방식을 메모리 → 파일로 변경 | File*Service 3개를 새로 작성 (비즈니스 로직까지 다시 작성) | `JavaApplication`에서 Repository를 만드는 3줄만 변경 |
| 저장 방식 추가 (예: DB) | 비즈니스 로직을 복사한 서비스 3개를 또 작성 | Repository 구현체 3개만 작성 |
| 규칙 추가·수정 (예: 이메일 중복 금지) | JCF*Service, File*Service **모두** 수정 | `Basic*Service` **하나만** 수정 |
| 저장 위치 변경 (예: `data` 폴더 경로) | File*Service 3개 수정 | File*Repository 3개만 수정, 서비스는 그대로 |

JCF Repository에서 File Repository로 바꿨을 때 `git diff --stat` 결과 **`JavaApplication.java`만 변경**되었고, `Basic*Service`는 한 줄도 바뀌지 않았다.

```java
// 바꾼 곳은 이 3줄뿐
UserRepository userRepository = new FileUserRepository();       // JCFUserRepository → FileUserRepository
ChannelRepository channelRepository = new FileChannelRepository();
MessageRepository messageRepository = new FileMessageRepository();
```

### 3. 역할을 나누면서 정한 것

**Repository는 판단하지 않고 저장만 한다**

| 동작 | Repository | Basic*Service |
| --- | --- | --- |
| 객체 생성 (`new User(...)`) | - | 함 |
| 없는 id 조회 | `Optional.empty()` 반환 | `orElseThrow`로 `NoSuchElementException` |
| 없는 id 삭제 | 아무 일도 하지 않음 | `existsById`로 먼저 확인 후 예외 |
| 엔티티 수정 (`entity.update(...)`) | - | 함 |
| 저장 | `save` (없으면 추가, 있으면 교체) | 생성과 수정 후 `save` 호출 |

**수정 후에는 항상 `save`를 호출한다**

JCF 방식에서는 조회한 객체가 Map 안의 객체와 같아서 수정만 해도 반영됐다. File 방식에서는 조회할 때마다 파일에서 새 객체를 만들기 때문에 다시 저장해야 반영된다. `Basic*Service`는 어떤 Repository가 들어올지 모르므로 `update`에서 항상 `save`를 호출하도록 했다.

**MessageService는 다른 Service가 아니라 Repository를 주입받는다**

- 메시지 생성 시 필요한 것은 작성자와 채널이 "존재하는가"뿐이라 `existsById`로 충분하다.
- 서비스끼리 서로 의존하는 구조(순환 의존)가 생기지 않는다.

### 4. 테스트하면서 확인한 점

- 같은 Repository 객체를 여러 서비스에 **함께** 넣어 줘야 한다. `BasicUserService`와 `BasicMessageService`에 서로 다른 `JCFUserRepository`를 넣으면, 사용자를 만들어도 메시지 서비스는 그 사용자를 찾지 못한다.
- 같은 서비스 코드라도 끼운 Repository에 따라 데이터 수명이 달라진다. JCF Repository는 실행할 때마다 비어서 시작하고, File Repository는 이전 실행의 데이터가 남는다.
- 기존 테스트 메서드(`userTest` 등)가 서비스 인터페이스 타입으로 서비스를 받기 때문에, Basic*Service로 바꿔도 테스트 코드를 고칠 필요가 없었다.

### 5. 단점과 생각해 볼 점

- 클래스 수가 늘었다. 도메인 하나당 서비스 인터페이스, Basic 서비스, Repository 인터페이스, JCF·File Repository 구현체가 필요하다.
- 지금처럼 규칙이 단순하고 저장 방식이 하나뿐이라면 분리의 이점이 크지 않다. 저장 방식이 여러 개이거나 규칙이 자주 바뀔수록 이점이 커진다.
- File Repository 3개는 타입 이름만 다르고 코드가 거의 같다. 제네릭으로 공통 부분을 묶는 방법을 고려해 볼 수 있다.

## 스프린트 미션 3: Spring 전환과 비즈니스 로직 고도화

### 1. 객체를 만드는 방식의 변화: JavaApplication vs DiscodeitApplication

```java
// [미션 2] JavaApplication: 개발자가 직접 만들고 연결한다
UserRepository userRepository = new FileUserRepository();
UserService userService = new BasicUserService(userRepository);

// [미션 3] DiscodeitApplication: Spring이 만들고, 꺼내 쓰기만 한다
ConfigurableApplicationContext context = SpringApplication.run(DiscodeitApplication.class, args);
UserService userService = context.getBean(UserService.class);
```

| 항목 | JavaApplication | DiscodeitApplication |
| --- | --- | --- |
| 객체를 만드는 주체 | 개발자 (`new`) | Spring (IoC Container) |
| 의존 객체를 넣어 주는 곳 | main에서 생성자에 직접 전달 | Spring이 생성자를 보고 알맞은 Bean을 찾아 주입 |
| 만드는 순서 | 개발자가 신경 써야 함 (Repository → Service) | Spring이 의존 관계를 보고 정함 |
| 구현체를 바꾸는 곳 | main의 `new` 코드 | 어떤 클래스에 `@Repository`를 붙이느냐 |
| 객체 개수 | `new` 할 때마다 새로 생김 | 기본적으로 하나 (싱글톤) |

미션 2에서는 "구현체를 바꿀 때 `JavaApplication`의 3줄만 바뀐다"는 것이 장점이었다. 미션 3에서는 그 3줄마저 사라지고, **어떤 구현체를 Bean으로 등록하느냐**가 그 역할을 대신한다.

### 2. Spring 핵심 개념

| 개념 | 뜻 | 이 프로젝트에서 |
| --- | --- | --- |
| IoC (제어의 역전) | 객체를 만들고 연결하는 제어권이 개발자에서 프레임워크로 넘어가는 것 | main에서 `new`가 사라지고 `getBean`만 남음 |
| IoC Container | Bean을 만들고 보관하고 연결하는 곳 | `SpringApplication.run`이 돌려주는 `ApplicationContext` |
| Bean | IoC Container가 관리하는 객체 | `@Repository`를 붙인 `File*Repository`, `@Service`를 붙인 `Basic*Service` |
| DI (의존성 주입) | 필요한 객체를 직접 만들지 않고 밖에서 받는 것 | `Basic*Service`는 생성자로 Repository 인터페이스를 받기만 하고, 실제 객체는 Spring이 넣어 줌 |

**확인한 점**
- `context.getBean(UserService.class)`를 두 번 호출해도 같은 객체가 나온다 (`first == second`가 `true`). Bean은 기본적으로 싱글톤이다.
- 꺼낸 객체의 실제 클래스는 `BasicUserService`다. main은 `UserService` 인터페이스만 알고 있어도 된다.
- JCF Repository에는 `@Repository`를 붙이지 않았다. 같은 인터페이스를 구현한 Bean이 2개가 되면 Spring이 어느 것을 주입할지 정하지 못해 실행이 실패한다.

### 3. Lombok 적용

| 대상 | 적용 | 없어진 코드 |
| --- | --- | --- |
| 엔티티 (User, Channel, Message 등) | `@Getter` | 필드마다 직접 쓴 getter 메서드 |
| `Basic*Service` | `@RequiredArgsConstructor` | `final` 필드를 받는 생성자 |

- `@RequiredArgsConstructor`는 `final` 필드만 받는 생성자를 만든다. 그래서 서비스에 새 Repository가 필요할 때 `private final` 필드 한 줄만 추가하면 생성자와 주입이 함께 해결된다.
- `@Getter`를 쓰려면 필드가 `private`이어야 의미가 있다. `public` 필드는 getter 없이도 밖에서 바로 바꿀 수 있기 때문이다.

### 4. 도메인 구조

```
User ──(profileId)──────────▶ BinaryContent
 │
 ├── UserStatus (userId)        사람당 1개: 마지막 활동 시간 → 온라인 여부
 │
 └── ReadStatus (userId, channelId)  사람 × 채널마다 1개: 마지막으로 읽은 시간
                    │
Channel ◀───────────┘
 │
 └── Message (channelId, authorId) ──(attachmentIds)──▶ BinaryContent (여러 개)
```

| 엔티티 | 역할 | 개수 규칙 | 수정 |
| --- | --- | --- | --- |
| BinaryContent | 프로필 이미지, 첨부파일 | - | 불가 (`updatedAt` 없음, 바꿀 땐 새로 저장 후 옛것 삭제) |
| UserStatus | 마지막 활동 시간, 5분 이내면 온라인 | 사람당 1개 | `lastActiveAt` |
| ReadStatus | 채널을 마지막으로 읽은 시간, PRIVATE 채널 참여자 판단 | 사람 + 채널 조합당 1개 | `lastReadAt` |

- 엔티티는 다른 엔티티를 객체로 들지 않고 **id만** 가진다. 파일로 직렬화할 때 연관 객체까지 통째로 저장되지 않게 하기 위해서다.
- 시간 타입은 `Long` → `Instant`로 바꿨다. 숫자보다 "시각"이라는 뜻이 드러나고, `isAfter`, `minus(Duration)`처럼 시간 계산을 바로 할 수 있다.

### 5. DTO 설계 기준

| 구분 | 만든 것 | 만든 이유 |
| --- | --- | --- |
| 생성 요청 | `UserCreateRequest`, `PublicChannelCreateRequest`, `PrivateChannelCreateRequest`, `MessageCreateRequest`, `BinaryContentCreateRequest`, `ReadStatusCreateRequest`, `UserStatusCreateRequest` | 같은 타입(`UUID`) 파라미터를 순서대로 넘기면 바꿔 넣어도 컴파일 에러가 나지 않는다. 이름으로 꺼내면 이런 실수가 없다. |
| 수정 요청 | `UserUpdateRequest`, `ChannelUpdateRequest`, `MessageUpdateRequest`, `ReadStatusUpdateRequest`, `UserStatusUpdateRequest` | 수정할 필드가 늘어나도 메서드 시그니처를 바꾸지 않아도 된다. `new` 접두사로 "바꿀 값"임을 표시했다. |
| 응답 | `UserDto` | 비밀번호를 빼고, 온라인 여부를 더하기 위해 |
| 응답 | `ChannelDto` | 최근 메시지 시간과 참여자 id 목록을 더하기 위해 |

- 첨부파일처럼 **선택 사항**인 값은 DTO에 넣지 않고 따로 받았다. 0~1개인 프로필은 `Optional<BinaryContentCreateRequest>`, 0개 이상인 첨부파일은 `List<BinaryContentCreateRequest>`다.
- Message, ReadStatus, UserStatus, BinaryContent는 숨기거나 더할 정보가 없어서 엔티티를 그대로 돌려준다.

### 6. 서비스별 고도화 내용

| 서비스 | 메서드 | 내용 |
| --- | --- | --- |
| UserService | create | username·email 중복 검사, 프로필 이미지(선택) 저장, UserStatus 함께 생성 |
| | find / findAll | `UserDto`로 반환 (비밀번호 제외, 온라인 여부 포함) |
| | update | 바꾸려는 값이 지금 값과 다를 때만 중복 검사, 새 프로필 저장 후 옛 프로필 삭제 |
| | delete | 프로필 이미지, UserStatus 함께 삭제 |
| AuthService | login | username·password 확인. 둘 중 무엇이 틀렸는지 알려 주지 않도록 같은 메시지 사용 |
| ChannelService | createPublic / createPrivate | PRIVATE는 이름·설명 없이 만들고, 참여자마다 ReadStatus 생성 |
| | find / findAllByUserId | 최근 메시지 시간, PRIVATE 참여자 포함. 목록은 PUBLIC 전체 + 내가 참여한 PRIVATE |
| | update | PRIVATE 채널은 수정 불가 |
| | delete | 메시지(+첨부파일), ReadStatus 함께 삭제 |
| MessageService | create | 첨부파일 여러 개 저장 후 id 목록을 메시지에 저장 |
| | findAllByChannelId | 채널별 조회 (`findAll` 대체) |
| | delete | 첨부파일 함께 삭제 |
| ReadStatusService | create | User·Channel 존재 확인, 같은 사람 + 같은 채널 중복 금지 |
| UserStatusService | create / updateByUserId | 사람당 1개만 생성, userId로 바로 찾아 활동 시간 갱신 |
| BinaryContentService | findAllByIdIn | id 목록으로 한 번에 조회 (메시지의 `attachmentIds`를 그대로 넘김), update 없음 |

### 7. 구현하면서 정한 규칙

**검증은 저장보다 먼저**
- 존재 확인과 중복 검사를 먼저 하고, 통과한 다음에 저장한다. 순서가 반대면 실패한 요청인데도 첨부파일이나 프로필만 저장되고 남는다.

**삭제는 딸린 데이터부터, 본체는 마지막에**
- 예: 채널 삭제 = 메시지의 첨부파일 → 메시지 → ReadStatus → 채널
- 본체를 먼저 지우고 중간에 실패하면, 가리킬 대상이 없는 데이터만 남는다.

**예외 종류**

| 상황 | 예외 |
| --- | --- |
| 없는 id로 조회·수정·삭제 | `NoSuchElementException` |
| 중복, PRIVATE 채널 수정처럼 허용되지 않는 요청 | `IllegalArgumentException` |

**`update`와 `updateByUserId`를 둘 다 둔 이유 (UserStatus)**
- 두 메서드는 찾는 방법만 다르고, 찾은 뒤 수정·저장은 같다.
- 로그인이나 메시지 전송처럼 활동 시간을 갱신하는 곳은 UserStatus의 id가 아니라 **userId**만 안다. 그래서 userId로 바로 찾는 메서드가 필요하다.
- ReadStatus에는 없다. 사람 한 명이 여러 채널의 ReadStatus를 가지므로 userId만으로 하나를 정할 수 없다.

**Repository 추가 메서드의 반환 타입**

| 메서드 | 반환 | 이유 |
| --- | --- | --- |
| `UserStatusRepository.findByUserId` | `Optional` | 사람당 1개 |
| `ReadStatusRepository.findAllByUserId` | `List` | 사람당 여러 개 (채널 수만큼) |

두 메서드 모두 `findAll().stream().filter(...)`까지 같고, 끝이 `.findFirst()`냐 `.toList()`냐만 다르다. JCF와 File 구현체에서 이 추가 메서드 코드는 완전히 같다. `findAll()`이 메모리에서 읽든 파일에서 읽든 상관없기 때문이다.

### 8. 테스트하면서 확인한 점

- **컴파일 성공이 동작을 보장하지 않는다.** 메시지 생성에서 첨부파일 id를 모아 놓고 `Message` 생성자에는 `List.of()`(빈 목록)를 넘긴 실수가 있었는데, 컴파일은 정상이었다. 시나리오 테스트에서 `attachmentIds`를 출력해 확인하는 단계를 넣었다.
- **인터페이스와 구현체의 시그니처는 함께 바꿔야 한다.** 호출하는 쪽은 인터페이스를 보고 컴파일되므로, 구현체만 바꾸면 호출하는 쪽에서 에러가 난다.
- **엔티티의 `final`은 "수정하지 않는 값"이라는 결정이다.** UserStatus의 `lastActiveAt`을 처음에 `final`로 만들었다가, 활동 시간을 갱신하는 서비스를 만들면서 `final`을 빼고 `update` 메서드를 추가했다.
- **직렬화한 파일은 클래스 모양이 바뀌면 읽을 수 없다.** `createdAt`을 `Long`에서 `Instant`로 바꾼 뒤에는 미션 2 때 저장한 파일을 지우고 실행해야 한다.
- **File Repository는 데이터가 남는다.** 같은 시나리오를 다시 실행하면 username 중복 검사에 걸린다. 시나리오를 처음부터 확인하려면 실행 전에 `data` 폴더를 지워야 한다.
- 막혀야 하는 경우(PRIVATE 채널 수정, 중복 ReadStatus)는 `try-catch`로 예외 메시지가 나오는지, 삭제는 지운 뒤 다시 조회해서 예외가 나오는지 확인했다.

### 9. 단점과 생각해 볼 점

- **여러 저장소를 지우다 중간에 실패하면 일부만 지워진다.** 채널 삭제는 Repository 4종을 순서대로 호출한다. DB에서는 트랜잭션으로 한 번에 처리할 수 있지만, 파일 저장 방식에는 그런 장치가 없다.
- **id가 아닌 필드로 찾을 때 전체를 읽는다.** `findByUserId`, `findAllByChannelId` 등은 모든 파일을 읽은 뒤 거른다. 데이터가 많아지면 느려진다.
- **응답 타입이 섞여 있다.** User·Channel은 DTO, 나머지는 엔티티를 그대로 반환한다. 엔티티를 그대로 반환하면 나중에 엔티티에 숨겨야 할 필드가 생겼을 때 응답에 그대로 노출된다.
- **서비스는 Repository만 의존하도록 했다.** 채널 삭제에서 메시지의 첨부파일까지 지우려고 `MessageService`를 부르는 대신 `MessageRepository`, `BinaryContentRepository`를 직접 사용했다. 순환 의존은 피했지만, 메시지 삭제 규칙이 `BasicMessageService`와 `BasicChannelService` 두 곳에 나뉘었다.

## 스프린트 미션 4: 컨트롤러 레이어와 웹 API

### 1. 호출하는 쪽의 변화: main → Controller

```
[미션 3]  DiscodeitApplication.main ──자바 메서드 호출──▶ Service ──▶ Repository

[미션 4]  Postman / 브라우저 ──HTTP──▶ Controller ──▶ Service ──▶ Repository
                                     (요청 → DTO 변환, 응답·상태 코드 결정)
```

- 미션 3까지 서비스를 호출하던 main의 테스트 코드를 지우고, main에는 `SpringApplication.run`만 남겼다.
- `spring-boot-starter`를 `spring-boot-starter-webmvc`로 바꿔 내장 Tomcat, Spring MVC, Jackson을 추가했다. 이제 main이 끝나도 서버가 8080 포트에서 요청을 기다린다.
- 컨트롤러는 **요청을 받아 서비스가 이해하는 형태로 바꾸고, 결과를 HTTP 응답으로 만드는 일**만 한다. "PRIVATE 채널은 수정 불가" 같은 규칙은 서비스에 그대로 둔다. 컨트롤러에 두면 HTTP로 들어온 요청만 막히고, 다른 곳에서 서비스를 직접 호출하면 규칙이 통과되기 때문이다.

### 2. API 목록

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

### 3. API를 설계하면서 정한 규칙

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

### 4. 컨트롤러를 만들면서 바꾼 것

- **사용자 등록·수정 응답을 `User` → `UserDto`로 바꿨다.** `User`에 `@Getter`가 있어서 그대로 응답하면 Jackson이 `password`까지 JSON에 넣는다. `UserService.create/update`의 반환 타입을 `UserDto`로 바꿔, 온라인 여부 계산(`toDto`)도 서비스에서 한 번에 하도록 했다.
- **`MultipartFileConverter`를 따로 만들었다.** `MultipartFile`은 웹 계층의 타입이라 서비스에 넘기지 않고, 컨트롤러에서 `BinaryContentCreateRequest`로 바꿔 넘긴다. 사용자 프로필과 메시지 첨부 두 곳에서 같은 변환이 필요해서, 상태가 없는 static 메서드로 분리했다.
- **`UserDto.online`을 `boolean` → `Boolean`으로 바꿨다.** 심화 요구사항의 `UserDto`와 타입을 맞췄다. `from(User, boolean)`은 그대로 두고 오토박싱으로 넣는다.
- **채널 메시지 목록을 작성 시간순으로 정렬했다.** File Repository는 파일 목록을 읽는 순서대로 돌려주기 때문에 보낸 순서와 다르게 나왔다. 채팅 화면은 시간순이 필요하므로 서비스에서 `createdAt` 기준으로 정렬한다.
- 컨트롤러는 클라이언트가 보는 기능 단위로 나눴다. 온라인 상태 업데이트는 UserStatusService를 쓰지만 "사용자 관리" 기능이라 `UserController`에 두었고, 로그인은 데이터가 아닌 인증 기능이라 `AuthController`로 분리했다.

### 5. 전역 예외 처리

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

### 6. Postman 테스트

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

### 7. 정적 리소스 서빙 (심화)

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

### 8. 테스트하면서 확인한 점

- **400·415는 응답이 아니라 서버 로그에 이유가 있었다.** (전역 예외 처리 전) `MissingServletRequestParameterException`은 URL에 `?userId`가 빠진 것, `HttpMessageNotReadableException`은 JSON 형식 오류, 메시지 없는 415는 본문이 아예 없다는 뜻이었다. 로그의 `Resolved [...]` 한 줄로 원인을 바로 찾을 수 있었다.
- **404와 400은 확인할 곳이 다르다.** 404는 URL(경로 오타), 400은 파라미터와 본문을 먼저 본다.
- **Postman은 체크된 줄만 보낸다.** form-data의 체크가 꺼져 있으면 필수 part가 없다는 400이나 본문이 없다는 415가 난다.
- **컬렉션 변수는 그 컬렉션에 저장된 요청에서만 바뀐다.** 저장하지 않은 요청에서는 `{{userId}}`가 글자 그대로 서버로 가서 UUID 변환 에러가 났다.
- **Runner는 Working Directory 밖의 파일을 에러 없이 빼고 보낸다.** 그래서 201인데 첨부가 0개였다. 변수를 저장하는 요청에 "첨부 개수" 검사를 넣어 두니 문제가 생긴 요청에서 바로 FAIL이 났다. 검사가 없을 때는 한참 뒤 다른 요청에서 엉뚱한 400으로 드러났다.
- **multipart의 같은 이름 칸이 여러 개면, 파라미터가 `MultipartFile` 하나일 때 첫 번째만 쓰인다.** 프로필을 2개 보내도 에러 없이 첫 번째만 저장된다.

### 9. 단점과 생각해 볼 점

- **요청한 사람이 누구인지 확인하지 않는다.** id만 알면 누구든 다른 사람의 메시지를 수정·삭제하고 파일을 조회할 수 있다. 로그인 상태를 유지하는 기능(세션, 토큰)이 생긴 뒤에 "작성자 본인인가"를 검사해야 한다.
- **로그인 실패가 401이 아니라 400이다.** `AuthService`가 중복 검사와 같은 `IllegalArgumentException`을 던져서 구분할 수 없다. 인증 실패용 예외를 따로 만들면 401로 나눌 수 있다.
- **수신 정보 생성 API로 비공개 채널에 참여자를 추가할 수 있다.** 비공개 채널의 참여자를 ReadStatus로 판단하기 때문에, 참여자가 아닌 사람의 ReadStatus를 만들면 그 사람에게 채널이 보이게 된다. "비공개 채널은 이미 참여한 사람만 만들 수 있다" 같은 규칙이 필요하다.
- **존재 확인이 API마다 다르다.** 메시지 목록은 없는 채널이면 404지만, 채널 목록은 없는 userId여도 공개 채널을 돌려준다. 빈 결과와 잘못된 id를 클라이언트가 구분할 수 있도록 한쪽으로 맞추는 것이 좋다.
- **프로필 파일을 여러 개 보내도 에러가 나지 않는다.** `List<MultipartFile>`로 받아 2개 이상이면 400으로 막으면 실수를 바로 알 수 있다.
- **파일을 JSON(Base64)으로 보내면 크기가 약 1.33배가 된다.** 이미지를 화면에 띄울 때마다 JSON 전체를 파싱해야 한다. 파일은 `Content-Type: image/png`로 바이트를 그대로 응답하는 별도 API가 더 효율적이다.
- **제공된 화면 코드는 사용자 이름을 `innerHTML`로 넣어 XSS에 취약하다.** AI로 만든 화면은 `textContent`로 바꿨다.
- **여러 id를 URL에 담는 방식은 URL 길이 제한이 있다.** 첨부파일 몇 개를 조회하는 데는 충분하지만, 수백 개를 한 번에 조회하는 용도로는 맞지 않는다.