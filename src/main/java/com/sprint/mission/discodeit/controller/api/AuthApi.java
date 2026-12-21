package com.sprint.mission.discodeit.controller.api;

import com.sprint.mission.discodeit.dto.LoginRequest;
import com.sprint.mission.discodeit.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name= "Auth", description = "Auth API")
public interface AuthApi {

    @Operation(summary = "User 로그인")
    @ApiResponse(responseCode = "201", description = "User가 성공적으로 로그인함")
    @ApiResponse(responseCode = "400", description = "User의 비밀번호가 일치하지 않음",
            content = @Content(examples = @ExampleObject(value = "Password does not match")))
    @ApiResponse(responseCode = "404", description = "User를 찾을수 없음",
            content = @Content(examples = @ExampleObject(value = "User with id {userId} not found")))
    ResponseEntity<User> login(
            @Parameter(description = "User 이름과 비밀번호")LoginRequest loginRequest
            );

}
