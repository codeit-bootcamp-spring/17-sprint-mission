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