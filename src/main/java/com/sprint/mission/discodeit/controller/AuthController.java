package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.controller.api.AuthApi;
import com.sprint.mission.discodeit.dto.LoginRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController implements AuthApi {

    private final AuthService authService;

    // ---  POST    /api/auth/login : 로그인 ---
    @PostMapping(path = "/login")
    public ResponseEntity<UserDto> login(
            @Valid @RequestBody LoginRequest request
    ) {
        UserDto userDto = authService.login(request);
        return ResponseEntity.ok(userDto);
    }
}
