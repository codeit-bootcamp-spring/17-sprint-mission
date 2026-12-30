package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.controller.api.UserApi;
import com.sprint.mission.discodeit.dto.*;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.UserStatusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping(path = "/api/users")
@RequiredArgsConstructor
public class UserController implements UserApi {
    private final UserService userService;
    private final UserStatusService userStatusService;

    // ---  POST    /api/users : User 등록 ---
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Override
    public ResponseEntity<UserDto> create(
            @RequestPart("userCreateRequest") @Valid UserCreateRequest request,
            @RequestPart(value = "profile", required = false) MultipartFile profile
    ) {
        Optional<BinaryContentCreateRequest> profileRequest = BinaryContentRequestConverter.toRequest(profile);
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.create(request, profileRequest));
    }

    // ---  PATCH   /api/users : User 정보 수정 ---
    @PatchMapping(path = "/{userId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Override
    public ResponseEntity<UserDto> update(
            @PathVariable("userId") UUID userId,
            @RequestPart("userUpdateRequest") @Valid UserUpdateRequest userUpdateRequest,
            @RequestPart(value = "profile", required = false) MultipartFile profile
    ) {
        Optional<BinaryContentCreateRequest> profileRequest = BinaryContentRequestConverter.toRequest(profile);
        return ResponseEntity.ok(userService.update(userId, userUpdateRequest, profileRequest));
    }

    // ---  GET     /api/users : 전체 User 목록 조회 ---
    @GetMapping
    @Override
    public ResponseEntity<List<UserDto>> findAll() {
        return ResponseEntity.ok(userService.findAll());
    }

    // ---  DELETE  /api/users/{userId} : User 삭제 ---
    @DeleteMapping(path = "/{userId}")
    @Override
    public ResponseEntity<Void> delete(
            @PathVariable("userId") UUID userId
    ) {
        userService.delete(userId);
        return ResponseEntity.noContent().build();
    }

    // ---  PATCH  /api/users/{userId}/userStatus : User 온라인 상태 업데이트 ---
    @PatchMapping(path = "/{userId}/userStatus")
    @Override
    public ResponseEntity<UserStatusDto> updateUserStatusByUserId(
            @PathVariable("userId") UUID userId,
            @RequestBody @Valid UserStatusUpdateRequest request
    ) {
        return ResponseEntity.ok(userStatusService.updateByUserId(userId, request));
    }
}
