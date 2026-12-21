package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.*;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.UserStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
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

    @RequestMapping(path = "/api/users", method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseBody
    public ResponseEntity<UserDto> createUser(
            @RequestPart("user") UserCreateRequest req,
            @RequestPart(value="profile", required = false) MultipartFile profile) throws IOException {
        BinaryContentRequest profileRequest = null;
        if(profile != null && !profile.isEmpty()){
            profileRequest = new BinaryContentRequest(profile.getOriginalFilename(),profile.getContentType(),profile.getBytes());
        }
        UserDto user = userService.create(req, profileRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @RequestMapping(path = "/api/users", method = RequestMethod.PATCH, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseBody
    public ResponseEntity<UserDto> updateUser(
            @RequestPart("user") UserUpdateRequest req,
            @RequestPart(value = "profile", required = false) MultipartFile profile) throws IOException {
        BinaryContentRequest profileRequest = null;
        if(profile != null && !profile.isEmpty()){
            profileRequest = new BinaryContentRequest(profile.getOriginalFilename(),profile.getContentType(),profile.getBytes());
        }
        userService.update(req,profileRequest);
        UserDto user = userService.find(req.id());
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

    @RequestMapping(path = "/api/user/findAll", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<List<UserDto>> getUserMission() {
        List<UserDto> users = userService.findAll();
        return ResponseEntity.ok(users);
    }
}
