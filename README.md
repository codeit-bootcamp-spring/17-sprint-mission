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
