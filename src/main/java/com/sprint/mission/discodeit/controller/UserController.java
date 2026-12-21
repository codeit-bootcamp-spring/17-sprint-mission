package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.*;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.AuthService;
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
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {


    private final UserService userService;
    private final UserStatusService userStatusService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<UserDto> create(@RequestPart("userCreateRequest") UserCreateRequest request,
                                       @RequestPart(value = "profile", required = false)MultipartFile profile){
        Optional<BinaryContentCreateRequest> profileRequest = Optional.ofNullable(profile)
                .flatMap(this::resolveProfileRequest);

        UserDto createUser = userService.create(request, profileRequest);


        return ResponseEntity.status(HttpStatus.CREATED).body(createUser);
    }

    @PatchMapping(path = "/{userId}",
    consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<UserDto> update(
            @PathVariable UUID userId,
            @RequestPart("userUpdateRequest") UserUpdateRequest request,
            @RequestPart(value = "profile", required = false)MultipartFile profile){

        Optional<BinaryContentCreateRequest> profileRequest = Optional.ofNullable(profile).flatMap(this::resolveProfileRequest);

        UserDto updateUser = userService.update(userId, request, profileRequest);


        return ResponseEntity.ok(updateUser);

    }

    @DeleteMapping(path = "/{userId}")
    public ResponseEntity<Void> delete(@PathVariable UUID userId){

        userService.delete(userId);

        return ResponseEntity.noContent().build();
    }


    @GetMapping
    public ResponseEntity<List<UserDto>> findAll(){
        List<UserDto> userList = userService.findByAll();

        return ResponseEntity.ok(userList);
    }

    @PatchMapping(path = "/{userId}/userStatus")
    public ResponseEntity<UserStatusDto> updateUserStatus(
            @PathVariable UUID userId,
            @RequestBody UserStatusUpdateRequest request
    ) {
        UserStatusDto updateUserStatus = userStatusService.updateByUserId(userId, request);

        return ResponseEntity.ok(updateUserStatus);
    }


    private Optional<BinaryContentCreateRequest> resolveProfileRequest(MultipartFile file){

        if (file.isEmpty()){
            return Optional.empty();
        }

        try {
            return Optional.of(new BinaryContentCreateRequest(
                    file.getOriginalFilename(),
                    file.getContentType(),
                    file.getBytes()
            ));

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
