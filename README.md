# Discodeit

디스코드의 사용자, 채널, 메시지 관리를 구현하는 SpringBoot 웹 API 프로젝트입니다.

## 주요 기능

- 사용자: 등록, 수정, 삭제, 전체조회, 온라인 상태 업데이트, 로그인
- 채널: 공개/비공개 채널 생성, 공개 채널 수정, 삭제, 특정 사용자가 볼 수 있는 채널 목록 조회
- 메시지: 전송, 수정, 삭제, 특정 채널의 메세지 목록
- 메시지 수신 정보: 생성, 수정, 특정 사용자의 수신 정보 조회
- 바이너리 파일: 1개 또는 여러개 조회
- 웹 API 예외 전역 처리
- 정적 리소스 서빙: 사용자 목록 화면
- 저장 방식 선택: 메모리 또는 파일(객체 직렬화)

## 개발 환경

- Java 21
- Gradle (Groovy DSL)
- IntelliJ IDEA
- Spring Web
- Spring Boot
- Lombok
- Postman

## 실행 방법

1. IntelliJ에서 프로젝트를 엽니다.
2. `DiscodeitApplication`의 `main` 메서드를 실행합니다.
3. 서버가 뜨면 https://localhost:8080 으로 API를 호출합니다.

## 패키지 구조

```
17-sprint-mission
└─ src/main
   ├─ resources
   │  ├─ application.yaml
   │  └─ static/                          (심화: 사용자 목록 화면)
   └─ java/com/sprint/mission/discodeit
      ├─ DiscodeitApplication.java        (테스트 로직 삭제)
      ├─ controller/                      (생성)
      │  ├─ UserController, AuthController, ChannelController
      │  ├─ MessageController, ReadStatusController, BinaryContentController
      │  └─ BinaryContentRequestConverter   (파일 변환)
      ├─ exception/                       (생성)
      │  └─ GlobalExceptionHandler
      ├─ dto/         (그대로)
      ├─ entity/      (그대로)
      ├─ repository/  (그대로)
      └─ service/     (그대로)
```

## 저장 방식 비교

| 구분 | JCF (메모리) | File (직렬화) |
|---|---|---|
| 저장 위치 | `Map`, `List` | `.discodeit`의 `.ser` 파일 |
| 조회 | 메모리에서 조회 | 파일을 불러와 조회 |
| 생성, 수정, 삭제 | 메모리에 반영 | 파일을 불러와 반영한 뒤 저장 |
| 프로그램 종료 후 | 데이터가 사라짐 | 데이터가 남음 |
