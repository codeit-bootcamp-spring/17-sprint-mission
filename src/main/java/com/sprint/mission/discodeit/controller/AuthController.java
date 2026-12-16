package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.*;
import com.sprint.mission.discodeit.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

// 요청받는 클래스
@Controller
//반환한 객체 이름을 json으로 변경
@ResponseBody
//이 클래스의 모든 주소 앞 설정
@RequestMapping("/api/auth")
// final 필드 -> lombok 생성자 생성 -> lombok 생성자로 spring이 service를 현재 클래스 안에 넣어줌
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @RequestMapping(path = "/login", method = RequestMethod.POST)
    public ResponseEntity<UserDto> login(@RequestBody LoginRequest request){
        UserDto user = authService.login(request);
        return ResponseEntity.ok(user);
    }
}
