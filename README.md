# 17-sprint-mission
Spring 백엔드 트랙 17기 스프린트 미션 제출 리포지토리입니다.

## 1차 미션
- Java Collections Framework(JCF)를 활용한 데이터 관리
- User, Channel, Message 도메인 모델 구현
- Service 인터페이스 및 JCFService 구현
- CRUD 기능 구현

## 2차 미션
- File I/O와 객체 직렬화를 통한 데이터 영속화
- FileService 구현
- Repository 인터페이스 설계
- JCFRepository 및 FileRepository 구현
- BasicService와 Repository의 관심사 분리
- 생성자를 통한 의존성 주입

## JCFService와 FileService 비교

### 공통점
- 두 구현체 모두 동일한 Service 인터페이스를 구현하며 사용자, 채널, 메세지의 CRUD 기능 제공
- 객체 생성·수정 및 데이터의 존재 여부 검증과 같은 비즈니스 로직을 포함함

### 차이점


| 구분 |JCFService |FileService |
| --- | --- | --- |
| 저장 방식 | HashMap 기반 | File I/O 및 객체 직렬화 |
| 조회 | Map에서 직접 조회|파일 역직렬화 후 조회|
| 수정| 메모리의 객체 수정|객체 수정 후 파일에 저장 |
| 영속성|프로그램 종료 시 데이터 소멸  |프로그램 종료 후에도 데이터 유지 |
| 비즈니스 로직|Service 내부에 구현|Service 내부에 구현  |
| 저장 로직|Service 내부에 구현|Service 내부에 구현 |

저장 방식만 다를 뿐 비즈니스 로직은 유사함

Repository 전 구조
- JCFService = 비즈니스 로직 + 메모리 저장
- FileService = 비즈니스 로직 + 파일 저장

Repository 후 구조
- BasicService : 비즈니스 로직 담당
- Repository 인터페이스 : 저장 기능 추상화
- JCFRepository : HashMap 기반 저장 로직 담당
- FileRepository : File I/O 기반 저장 로직 담당

의존성 주입
- BasicService가 Repository 인터페이스를 필드로 선언하고 생성자를 통해 주입받음.
- JCFRepository와 FileRepository를 교체하더라도 BasicService의 비즈니스 로직을 수정할 필요가 없음.

# 3차 미션
- Spring Boot 프로젝트로 마이그레이션
- Spring IoC Container를 활용한 객체 생성 및 의존성 관리
- @Repository, @Service 조회 및 기준 CRUD 테스트 실행

## Spring 핵심 개념 이해하기
### 1. IoC Container
IoC는 객체의 생성과 의존 관계를 관리하는 제어권을 개발자 코드에서 프레임워크로 넘기는 개념이다.
Spring의 IoC Container는 Bean을 생성하고, 필요한 의존성을 연결하며, 객체의 생명주기를 관리함
- JavaApplication : 개발자가 new를 사용해 Repository와 Service 객체를 직접 생성하고 연결.
- DiscodeitApplication : Spring IoC Container가 @Repository, @Servicer가 선언된 클래스를 탐색하여 객체를 생성하고 관리함.

애플리케이션의 진입점에서 Repository와 Service를 직접 생성할 필요가 없어진다.
### 2. Dependency Injection (의존성 주입)
DI는 객체가 필요로 하는 의존 객체를 외부에서 전달받는 방식
2차 미션에서 BasicService가 Repository 인터페이스를 생성자로 전달받도록 구현했으므로 의존성 주입을 사용중임
#### JavaApplication - 수동 의존성 주입
```UserRepository userRepository = new FileUserRepository();
UserService userService = new FileUserRepository();
UserService userService = new(userRepository);
```
- 개발자가 Repository 구현체를 선택.
- new로 Repository와 Service 객체를 생성.
- Service 생성자에 Repository 객체를 직접 전달.

#### DiscodeitApplication - Spring을 통한 의존성 주입
```
ConfigurableApplicationContext context = 
        SpringApplication.run(DiscodeitApplication.calss, args);
UserService userService = context.getBean(UserService.class);
```
- Spring이 등록된 FileUserRepository Bean을 생성.
- Spring이 BasicUserService의 생성자를 통해 Repository Bean을 주입.
- context.getBean()으로 이미 생성된 Service Bean을 조회.

Spring의 생성자 주입을 사용하면 Service에서 필요한 의존성을 명시하면서도 객체를 조립하는 코드를 애플리케이션 진입점에서 제거할 수 있다.

### 3.Bean
Bean은 Spring IoC Container가 생성하고 관리하는 객체이다.
3차 미션에서는 @Repository와 @Service 어노테이션을 사용하여 Bean을 등록함.
- @Repository : 데이터 저장을 담당하는 Repository Bean 등록
- @Service : 비즈니스 로직을 담당하는 Service Bean 등록

실행하면 컴포넌트 스캔을 통해 Bean들이 등록됨.

### 4. 정리
|질문|JavaApplication|DiscodeitApplication|
|-|-|-|
Repository와 Service 객체는 누가 만드는가?|개발자가 new를 사용하여 직접 생성|Spring IoC Container가 선언된 클래스를 Bean으로 생성
|Service에 어떤 Repository를 넣을지 누가 정하는가?|개발자가 FilePepository 구현체를 직접 선택하고 Service 생성자에 전달|개발자가 Bean으로 등록한 Repository 구현체를 Spring IoC container가 찾아 Service에 주입한다.
|Service에 Repository가 들어가는 통로는 무엇인가?|개발자가 Service의 생성자에 Repository 객체를 직접 전달한다.|Spring IoC Container가 Service의 생성자를 호출하면서 Repository Bean을 주입한다.
|만들어진 객체는 어디에 보관되고 어떻게 꺼내는가?|main() 에서 생성한 객체를 지역 변수에 저장하고 해당 변수를 통해 사용한다.| Spring IoC Container가 Bean을 관리하며, context.getBean와 같은 메서드로 조회한다.