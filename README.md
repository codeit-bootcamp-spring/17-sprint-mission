# Discodeit

디스코드의 사용자, 채널, 메시지 관리를 구현하는 Java 콘솔 프로젝트입니다.

## 주요 기능

- User, Channel, Message의 생성, 단건 조회, 전체 조회, 수정, 삭제
- Message 생성 시 연관된 도메인 데이터 검증
- 저장 방식 선택: 메모리(JCF) 또는 파일(객체 직렬화)

## 개발 환경

- Java 21
- Gradle (Groovy DSL)
- IntelliJ IDEA
- Spring Web
- Lombok

## 실행 방법

1. IntelliJ에서 프로젝트를 엽니다.
2. `DiscodeitApplication`의 `main` 메서드를 실행합니다.

## 패키지 구조

```
com.sprint.mission.discodeit
├── entity              # 도메인 모델
├── service             # 서비스 인터페이스
│   ├── jcf             # 메모리 기반 구현
│   ├── file            # 파일 기반 구현
│   └── basic           # 비즈니스 로직 (저장은 Repository에 위임)
└── repository          # 저장소 인터페이스
    ├── jcf             # 메모리 저장
    └── file            # 파일 저장
```

## 저장 방식 비교

| 구분 | JCF (메모리) | File (직렬화) |
|---|---|---|
| 저장 위치 | `Map`, `List` | `.discodeit`의 `.ser` 파일 |
| 조회 | 메모리에서 조회 | 파일을 불러와 조회 |
| 생성, 수정, 삭제 | 메모리에 반영 | 파일을 불러와 반영한 뒤 저장 |
| 프로그램 종료 후 | 데이터가 사라짐 | 데이터가 남음 |
