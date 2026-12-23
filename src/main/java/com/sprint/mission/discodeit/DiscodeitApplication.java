package com.sprint.mission.discodeit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// 이 클래스가 있는 패키지와 그 아래에서 @Controller, @Service, @Repository를 찾아 Bean으로 등록합니다.
@SpringBootApplication
public class DiscodeitApplication {

	public static void main(String[] args) {
		// Spring을 시작합니다. 내장 Tomcat이 8080 포트에서 요청을 기다리기 시작합니다.
		// 미션 3에서 이 줄 아래에 있던 getBean과 테스트 코드는 모두 지웁니다.
		SpringApplication.run(DiscodeitApplication.class, args);
	}
}