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

@Tag(name = "Auth", description = "인증 API")
public interface AuthApi {

  @Operation(summary = "로그인")
  @ApiResponse(responseCode = "200", description = "성공적으로 로그인됨")
  @ApiResponse(
      responseCode = "400",
      description = "같은 username 과 password 를 사용하는 User가 없음",
      content = @Content(examples = @ExampleObject(value = "사용자를 찾을 수 없습니다.")))
  ResponseEntity<UserDto> login(@Parameter(description = "로그인 정보") LoginRequest request);
}
