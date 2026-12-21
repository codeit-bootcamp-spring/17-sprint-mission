package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.*;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.UserStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/users")
public class UserController {
    private final UserService userService;
    private final UserStatusService userStatusService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserDto> createUser(
            @RequestPart("userCreateRequest") UserCreateRequest req,
            @RequestPart(value="profile", required = false) MultipartFile profile) throws IOException {
        BinaryContentRequest profileRequest = null;
        if(profile != null && !profile.isEmpty()){
            profileRequest = new BinaryContentRequest(profile.getOriginalFilename(),profile.getContentType(),profile.getBytes());
        }
        UserDto user = userService.create(req, profileRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @PatchMapping(path = "/{userId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserDto> updateUser(
            @PathVariable("userId") UUID userId,
            @RequestPart("userUpdateRequest") UserUpdateRequest req,
            @RequestPart(value = "profile", required = false) MultipartFile profile) throws IOException {
        BinaryContentRequest profileRequest = null;
        if(profile != null && !profile.isEmpty()){
            profileRequest = new BinaryContentRequest(profile.getOriginalFilename(),profile.getContentType(),profile.getBytes());
        }
        userService.update(userId, req,profileRequest);
        UserDto user = userService.find(userId);
        return ResponseEntity.ok(user);
    }

    @PatchMapping(path = "/{userId}/userStatus")
    public ResponseEntity<UserDto> updateUser(@RequestBody UserStatusUpdateRequest req, @PathVariable("userId") UUID userId) {
        userStatusService.updateByUserId(req, userId);
        UserDto user = userService.find(userId);
        return ResponseEntity.ok(user);
    }

    @DeleteMapping(path = "/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable("userId") UUID userId) {
        userService.delete(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<UserDto>> getUser() {
        List<UserDto> users = userService.findAll();
        return ResponseEntity.ok(users);
    }
}
