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

    @Operation(summary = "Login")
    @ApiResponse(responseCode = "200", description = "Login 성공함")
    @ApiResponse(responseCode = "404", description = "User 또는 UserStatus 찾을 수 없음",
    content = @Content(mediaType = "*/*", examples = {
            @ExampleObject(name = "User not found", value = "User with id {userId} not found"),
            @ExampleObject(name = "UserStatus not found", value = "UserStatus not found")
    }))
    @ApiResponse(responseCode = "400", description = "비밀번호가 일치하지 않음",
    content = @Content(examples = @ExampleObject(value = "password not match")))
    ResponseEntity<UserDto> login(@Parameter(description = "Login 정보")LoginRequest request);

}
