package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.LoginRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @RequestMapping(path = "/api/auth/login", method = RequestMethod.POST)
    @ResponseBody
    public ResponseEntity<UserDto> loginUser(@RequestBody LoginRequest req) {
        UserDto user = authService.login(req);
        return ResponseEntity.ok(user);
    }
}
