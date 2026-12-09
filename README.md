# 17-sprint-mission
Spring 백엔드 트랙 17기 스프린트 미션 제출 리포지토리입니다.

## 스프린트 미션 2 - JCF vs File 비교

- 비즈니스 로직 (둘 다 같음): User 만들기, 없으면 예외, update로 값 바꾸기
- 저장 로직 (서로 다름): JCF는 Map에 저장, File은 load()로 읽고 save()로 파일에 저장

## 알게 된 점
- JCF는 프로그램을 끄면 데이터가 사라지는데 File은 남아 있다.
- File은 update 하고 save()를 꼭 해야 파일에 반영된다.
- Compare Files로 보니 색칠된 줄은 저장 로직, 색 없는 줄은 비즈니스 로직이었다.