package com.sprint.mission.discodeit.controller.api;

import com.sprint.mission.discodeit.dto.LoginRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "Auth", description = "Auth Api")
public interface AuthApi {
    @Operation(summary = "로그인")
    @ApiResponse(responseCode = "200", description = "로그인이 성공적으로 실행됨")
    @ApiResponse(responseCode = "404", description = "아이디나 비밀번호가 틀림",
            content = @Content(examples = @ExampleObject(value = "Wrong password")))
    ResponseEntity<UserDto> login(
            @Parameter(description = "로그인 정보") LoginRequest request
    );

}
