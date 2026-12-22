package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.controller.api.UserApi;
import com.sprint.mission.discodeit.dto.*;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.UserStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.UUID;

/// 요구 스펙에는 User를 그대로 반환하라고 되어 있지만
/// Dto를 반환하는 편이 보안상 좋고, 작동에도 문제가 없는 것으로 보여 해당 부분을 제외하고 스펙대로 변경함.
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/users")
public class UserController implements UserApi {
    private final UserService userService;
    private final UserStatusService userStatusService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Override
    public ResponseEntity<UserDto> create(
            @RequestPart("userCreateRequest") UserCreateRequest req,
            @RequestPart(value="profile", required = false) MultipartFile profile) {
        BinaryContentRequest profileRequest = toProfileRequest(profile);
        UserDto user = userService.create(req, profileRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @PatchMapping(path = "/{userId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Override
    public ResponseEntity<UserDto> update(
            @PathVariable("userId") UUID userId,
            @RequestPart("userUpdateRequest") UserUpdateRequest req,
            @RequestPart(value = "profile", required = false) MultipartFile profile) {
        BinaryContentRequest profileRequest = toProfileRequest(profile);
        userService.update(userId, req,profileRequest);
        UserDto user = userService.find(userId);
        return ResponseEntity.ok(user);
    }

    @PatchMapping(path = "/{userId}/userStatus")
    @Override
    public ResponseEntity<UserStatus> updateUserStatusByUserId(@PathVariable("userId") UUID userId, @RequestBody UserStatusUpdateRequest req) {
        userStatusService.updateByUserId(req, userId);
        UserStatus status = userStatusService.findByUserId(userId);
        return ResponseEntity.ok(status);
    }

    @DeleteMapping(path = "/{userId}")
    @Override
    public ResponseEntity<Void> delete(@PathVariable("userId") UUID userId) {
        userService.delete(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Override
    public ResponseEntity<List<UserDto>> findAll() {
        List<UserDto> users = userService.findAll();
        return ResponseEntity.ok(users);
    }

    private BinaryContentRequest toProfileRequest(MultipartFile profile){
        if(profile == null || profile.isEmpty()){
            return null;
        }
        try{
            return new BinaryContentRequest(profile.getOriginalFilename(), profile.getContentType(), profile.getBytes());
        }catch (IOException e){
            throw new UncheckedIOException(e);
        }
    }
}
