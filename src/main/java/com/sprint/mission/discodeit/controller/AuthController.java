package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.LoginRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.AuthService;
import com.sprint.mission.discodeit.service.UserService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@ResponseBody
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final UserService userService;

    //POST /api/auth/login
    @RequestMapping(path = "/login", method =  RequestMethod.POST)
    public ResponseEntity<UserDto> login(@RequestBody LoginRequest loginRequest) {
        User user = authService.login(loginRequest);

        UserDto userDto = userService.find(user.getId());

        return ResponseEntity.ok(userDto);
    }
}
