# 17-sprint-mission
Spring 백엔드 트랙 17기 스프린트 미션 제출 리포지토리입니다.

---

# Sprint Mission 2
## JCF와 File IO 비교
### JCF방식
- 데이터 영속성 없음
- 간단한 구현(직렬화 불필요)
- 처리 속도 빠름
### File IO 방식
- 데이터 영속성
- 구현 복잡함(직렬화, 예외처리)
- 처리 리소스 필요
- 파일 변조 가능성


## Repository 방식
- **디자인 패턴**이다.
- 비즈니스로직과 접근 로직을 분리하여 비즈니스 로직이 구체적인 데이터 저장 방식에 의존하지 않도록 한다.
	- 비즈니스 로직: 프로그램이 제공하는 기능과 그 기능이 따라야 하는 규칙을 구현한 로직
	- 접근 로직: 데이터를 저장소에 저장, 조회, 갱신, 삭제하는 로직
- 저장소에 있는 도메인 객체들을 마치 메모리에 존재하는 컬렉션처럼 다룰 수 있도록 하는 것.

### 변경 시
- 기존 Create, Update에서 객체 생성, 수정(비즈니스 로직)을 분리해서 save로 통합시킴
- 객체의 생성 및 상태 변경은 Repository 외부에서 수행하도록 함
- Repository는 전달받은 객체를 저장소에 저장, 조회, 갱신, 삭제하는 역할만 담당함
- 저장소가 아닌 객체와 직접 상호작용하는 로직이 main에 노출됨

## Basic \* Service 추가
- Repository 패턴 적용으로 main에 노출되었던 객체와 직접 상호작용하는 로직을 담음.
- Repository를 의존성 주입하여 main에서 Repository와 직접 상호작용하지 않도록 함.


# Sprint Mission 3
## `JavaApplication`과 `DiscodeitApplication`에서 Service를 초기화하는 방식의 차이:

`IoC Container`:
`JavaApplication(이하 Java)`은 개발자가 직접 new 키워드를 통해 구현체를 생성해서 넣어줬다.
`DiscodeitApplication(이하 Discodeit)`은 컨테이너가 시작할 때 Bean을 만들어두고, `getBean(...)`에 인터페이스만 넣어도 알아서 만들어 둔 객체를 꺼내서 쓴다.

`DI`: `Java`와 `Discodeit`은 둘다 `Repository` 의존성을 주입하는 `DI`를 구현했지만, `Java`는 내가 직접 넣었고, `Discodeit`은 컨테이너가 알아서 넣어주는 차이이다.

`Bean`: `@Repository`, `@Service` 어노테이션을 사용하여 구현체를 Bean으로 만들라고 컨테이너에게 알려주면, 컨테이너는 해당 어노테이션을 읽어서 해당 구현체들을 Bean으로 만든다. `ctx.getBean(...)`으로 꺼내서 쓸 수 있다.


# Sprint Mission 4
- SpringApplication은 아래처럼 간략하게 작성하는 게 보통이다.
```java
@SpringBootApplication
public class DiscodeitApplication {
	public static void main(String[] args) {
		SpringApplication.run(DiscodeitApplication.class, args);
    }
}
```
- 필요한 bean은 getBean이 아닌 생성자 주입으로
- 컨트롤러는 보통 Entity단위로 생성
- URL은 복수형 명사로 (`/api/users`, `api/channels` 등)
- 특정 하나를 가리킬 땐 **경로 변수** (`/api/users/{userId}`)
- 목록을 걸러낼 땐 **쿼리 파라미터** (`/api/messages?channelId=...`)
- `/api/`를 붙이는 이유: 없어도 동작은 하지만, 데이터용 주소라는 것을 명시적으로 표기하기 위한 관례.
- `@RequestMapping(...)`: 메소드 위에 붙이며, '이 메소드가 이 요청을 처리한다' 를 표시
- `@RequestBody`:  메소드 파라미터 앞에 붙이며, 클라이언트가 바디에 `JSON`을 바디에 담아 보내면 스프링이 해당 `DTO`객체로 자동으로 바꿈. 특별한 처리를 하지 않으면 `DTO`의 필드명과 `JSON`의 key가 완벽하게 동일해야 정상적으로 파싱됨. 메소드당 하나만 사용 가능함.
- `@ResponseBody`: "이 메소드의 반환값을 HTTP 응답 바디에 그대로 써라" 라는 표식. 
- `ResponseEntity<T>`: 상태 코드, 헤더, 바디를 모두 담을 수 있는 객체
- `@PathVariable`:  **경로 변수**. 메소드 파라미터 앞에 붙이며, `/api/users/{userId}`의 `{userId}`를 지정할 수 있음. (`@PathVariable String userId`)
- `@RequestParam`:  **쿼리 파라미터**. 메소드 파라미터 앞에 붙이며, `/api/messages?channelId=...`에서 `?`의 뒷부분을 지정.(`(@RequestParam UUID channelId)`)
- 메소드 이름은 임의로 지정 가능.
- `@Controller` 대신 `@RestController` 를 사용하면 모든 메서드에 `@ResponseBody`가 붙은 것으로 취급
- 