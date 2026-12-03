# 17-sprint-mission
Spring 백엔드 트랙 17기 스프린트 미션 제출 리포지토리입니다.

1. 비즈니스로직 - 저장로직 분리

create():
    비즈니스 로직
    - User user = new User(username, email, password)
      -> 새로운 사용자 생성

    저장 로직
    - Map<UUID, User> data = load()
      -> 파일에서 기존 사용자 데이터 읽어오기
    - data.put(user.getId(), user)
      -> 새로운 사용자 정보를 Map에 추가
    - save(data)
      -> 변경된 Map을 파일에 덮어쓰기

find():
    비즈니스 로직
    - if (user == null) {
          throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + userId);
      }
      -> 사용자가 존재하지 않으면 예외 발생

    저장 로직
    - User user = load().get(userId)
      -> 파일에서 사용자 데이터를 읽고 ID로 조회

findAll():
    저장 로직
    - return new ArrayList<>(load().values())
      -> 파일에서 전체 사용자 데이터를 읽어 List로 반환

update():
    비즈니스 로직
    - if (user == null) {
          throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + userId);
      }
      -> 사용자가 존재하지 않으면 예외 발생

    - user.update(username, email, password)
      -> 사용자 정보를 새로운 정보로 수정

    저장 로직
    - Map<UUID, User> data = load()
      -> 파일에서 기존 사용자 데이터 읽어오기
    - User user = data.get(userId)
      -> Map에서 수정할 사용자 조회
    - save(data)
      -> 수정된 Map을 파일에 덮어쓰기

delete():
    비즈니스 로직
    - if (data.remove(userId) == null) {
          throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + userId);
      }
      -> 사용자가 존재하지 않으면 예외 발생

    저장 로직
    - Map<UUID, User> data = load()
      -> 파일에서 기존 사용자 데이터 읽어오기
    - data.remove(userId)
      -> Map에서 해당 사용자 삭제 (위 if문에서 실행)
    - save(data)
      -> 변경된 Map을 파일에 덮어쓰기

2. 기존 코드와 새로운 코드의 차이점 정리하기

기존 구조: JCFService / FileService

비즈니스로직과 데이터 저장로직이 같이 있어 하나의 서비스가 사용자생성 및 예외 처리 and Map관리 또는 파일 읽기쓰기를 모두 한다.

새로운 구조: Basic*Service + Repository

Basic*Service에서 비즈니스 로직을 담당하고 데이터 저장 조회는 R 데이터 저장 및 조회는 Repository 인터페이스를 통해 요청한다.Repository 인터페이스는 저장 및 조회 메서드를 정의하고, 실제 저장 작업은 구현체가 담당한다. 메모리에 저장한다면 JCFRepository가 Map을 이용해 저장하고, 파일에 저장한다면 FileRepository가 파일 읽기·쓰기를 담당하게 되어 역할이 분리 되어 있다.
따라서 기존과 달리 비즈니스 로직과 데이터 저장 로직의 역할이 분리되어 있으며, 저장 방식을 변경하더라도 Basic*Service의 코드를 수정하지 않고 Repository 구현체만 교체할 수 있다.

