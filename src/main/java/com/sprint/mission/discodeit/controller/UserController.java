package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.*;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.UserStatusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Controller
@ResponseBody
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final UserStatusService userStatusService;

    @RequestMapping(path = "/create", method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserDto> create(
            @RequestPart("userCreateRequest") @Valid UserCreateRequest request,
            @RequestPart(value = "profile", required = false) MultipartFile profile
    ) {
        Optional<BinaryContentCreateRequest> profileRequest = BinaryContentRequestConverter.toRequest(profile);
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.create(request, profileRequest));
    }

    @RequestMapping(path = "/update", method = RequestMethod.PUT, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserDto> update(
            @RequestParam("userId") UUID userId,
            @RequestPart("userUpdateRequest") @Valid UserUpdateRequest userUpdateRequest,
            @RequestParam(value = "profile", required = false) MultipartFile profile
    ) {
        Optional<BinaryContentCreateRequest> profileRequest = BinaryContentRequestConverter.toRequest(profile);
        return ResponseEntity.ok(userService.update(userId, userUpdateRequest, profileRequest));
    }

    @RequestMapping(path = "/delete", method = RequestMethod.DELETE)
    public ResponseEntity<Void> delete(
            @RequestParam("userId") UUID userId
    ) {
        userService.delete(userId);
        return ResponseEntity.noContent().build();
    }

    @RequestMapping(path = "/findAll", method = RequestMethod.GET)
    public ResponseEntity<List<UserDto>> findAll() {
        return ResponseEntity.ok(userService.findAll());
    }

    @RequestMapping(path = "/updateUserStatusByUserId", method = RequestMethod.PUT)
    public ResponseEntity<UserStatus> updateUserStatusByUserId(
            @RequestParam("userId") UUID userId,
            @RequestBody @Valid UserStatusUpdateRequest request
    ) {
        return ResponseEntity.ok(userStatusService.updateByUserId(userId, request));
    }
}
