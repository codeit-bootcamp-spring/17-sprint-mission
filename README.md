# 17-sprint-mission
Spring 백엔드 트랙 17기 스프린트 미션 제출 리포지토리입니다.

---

# Spring Mission 2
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


# Spring Mission 3
## `JavaApplication`과 `DiscodeitApplication`에서 Service를 초기화하는 방식의 차이:

`IoC Container`:
`JavaApplication(이하 Java)`은 개발자가 직접 new 키워드를 통해 구현체를 생성해서 넣어줬다.
`DiscodeitApplication(이하 Discodeit)`은 컨테이너가 시작할 때 Bean을 만들어두고, `getBean(...)`에 인터페이스만 넣어도 알아서 만들어 둔 객체를 꺼내서 쓴다.

`DI`: `Java`와 `Discodeit`은 둘다 `Repository` 의존성을 주입하는 `DI`를 구현했지만, `Java`는 내가 직접 넣었고, `Discodeit`은 컨테이너가 알아서 넣어주는 차이이다.

`Bean`: `@Repository`, `@Service` 어노테이션을 사용하여 구현체를 Bean으로 만들라고 컨테이너에게 알려주면, 컨테이너는 해당 어노테이션을 읽어서 해당 구현체들을 Bean으로 만든다. `ctx.getBean(...)`으로 꺼내서 쓸 수 있다.