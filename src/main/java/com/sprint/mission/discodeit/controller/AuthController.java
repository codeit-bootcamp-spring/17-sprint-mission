package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.request.LoginRequest;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@ResponseBody
@RequestMapping("api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    @RequestMapping(path = "login", method = RequestMethod.POST)
    public ResponseEntity<User> login(
            @RequestBody LoginRequest loginRequest)
    {
        User loginedUser = authService.login(loginRequest);
        return ResponseEntity.ok(loginedUser);
    }

}
