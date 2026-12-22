# Discodeit

디스코드의 사용자, 채널, 메시지 관리를 구현하는 SpringBoot 웹 API 프로젝트입니다.

## 주요 기능

- 사용자: 등록, 수정, 삭제, 전체조회, 온라인 상태 업데이트, 로그인
- 채널: 공개/비공개 채널 생성, 공개 채널 수정, 삭제, 특정 사용자가 볼 수 있는 채널 목록 조회
- 메시지: 전송, 수정, 삭제, 특정 채널의 메세지 목록
- 메시지 수신 정보: 생성, 수정, 특정 사용자의 수신 정보 조회
- 바이너리 파일: 1개 또는 여러개 조회
- 웹 API 예외 전역 처리
- 정적 리소스 서빙: 프론트 엔드 연동
- 저장 방식 선택: 파일(객체 직렬화)

## 개발 환경

- Java 21
- Gradle (Groovy DSL)
- IntelliJ IDEA
- Spring Web
- Spring Boot
- Lombok
- Postman
- springdoc-openapi (Swagger)
- google-java-format
- Railway 배포

## 실행 방법

1. IntelliJ에서 프로젝트를 엽니다.
2. `DiscodeitApplication`의 `main` 메서드를 실행합니다.
3. 서버가 뜨면 http://localhost:8080 으로 API를 호출합니다.
4. Swagger UI http://localhost:8080/swagger-ui/index.html

## 배포 
- Railway 도메인 [17-sprint-mission-production-ff8dad76.up.railway.app](https://17-sprint-mission-production-ff8dad76.up.railway.app/)

## API 목록
- 배포된 Swagger UI
- https://17-sprint-mission-production-ff8dad76.up.railway.app/swagger-ui/index.html
- 
- ![스크린샷 2026-12-22 오후 4.36.47.png](../Desktop/%EC%8A%A4%ED%81%AC%EB%A6%B0%EC%83%B7%202026-12-22%20%EC%98%A4%ED%9B%84%204.36.47.png)
- PostMan json 파일
- [스프린트 미션 5.postman_collection.json](../Postman/files/%EC%8A%A4%ED%94%84%EB%A6%B0%ED%8A%B8%20%EB%AF%B8%EC%85%98%205.postman_collection.json)


## 저장 방식 비교

| 구분 | JCF (메모리) | File (직렬화) |
|---|---|---|
| 저장 위치 | `Map`, `List` | `.discodeit`의 `.ser` 파일 |
| 조회 | 메모리에서 조회 | 파일을 불러와 조회 |
| 생성, 수정, 삭제 | 메모리에 반영 | 파일을 불러와 반영한 뒤 저장 |
| 프로그램 종료 후 | 데이터가 사라짐 | 데이터가 남음 |
