package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.UserCreateRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.dto.UserStatusUpdateRequest;
import com.sprint.mission.discodeit.dto.UserUpdateRequest;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.UserStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/// TODO:
/// 등록 POST
/// 수정 PATCH
/// 삭제 DELETE
/// 조회 GET
/// 온라인 상태 업데이트 PATCH

@Controller
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final UserStatusService userStatusService;

    @RequestMapping(path = "/api/users", method = RequestMethod.POST)
    @ResponseBody
    public ResponseEntity<UserDto> createUser(@RequestBody UserCreateRequest req) {
        UserDto user = userService.create(req, null);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @RequestMapping(path = "/api/users", method = RequestMethod.PATCH)
    @ResponseBody
    public ResponseEntity<UserDto> updateUser(@RequestBody UserUpdateRequest req) {
        userService.update(req,null);
        UserDto user = userService.find(req.id());
        userStatusService.updateByUserId(req.id());
        return ResponseEntity.ok(user);
    }

    @RequestMapping(path = "/api/users/status", method = RequestMethod.PATCH)
    @ResponseBody
    public ResponseEntity<UserDto> updateUser(@RequestBody UserStatusUpdateRequest req) {
        userStatusService.updateByUserId(req.id());
        UserDto user = userService.find(req.id());
        return ResponseEntity.ok(user);
    }

    @RequestMapping(path = "/api/users/{userId}", method = RequestMethod.DELETE)
    @ResponseBody
    public ResponseEntity<Void> deleteUser(@PathVariable UUID userId) {
        userService.delete(userId);
        return ResponseEntity.noContent().build();
    }

    @RequestMapping(path = "/api/users", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<List<UserDto>> getUser() {
        List<UserDto> users = userService.findAll();
        return ResponseEntity.ok(users);
    }
}
