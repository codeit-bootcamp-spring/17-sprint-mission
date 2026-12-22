package com.sprint.mission.discodeit.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

// API 문서의 제목, 설명, 서버 주소를 정하는 설정 클래스 입니다.
@Configuration
public class SwaggerConfig {

    // springdoc-> OpenAPI 타입의 Bean 이 있다면 그 내용을 문서의 맨 위 정보로 쓴다.
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                // 문서의 제목과 설명 Swagger UI 화면 맨위 출력
                .info(new Info()
                        .title("Discodeit API 문서")
                        .description("Discodeit 프로젝트의 Swagger API 문서입니다."))
                // Swagger UI 의 Server 목록. Try it out 의 요청이 이 주소로 갑니다.
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("로컬 서버")
                ));

    }
}