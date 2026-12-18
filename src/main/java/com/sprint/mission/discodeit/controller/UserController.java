package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.*;
import com.sprint.mission.discodeit.service.AuthService;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.UserStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {


    private final UserService userService;
    private final UserStatusService userStatusService;

    @RequestMapping(method = RequestMethod.POST)
    @ResponseStatus(HttpStatus.CREATED)
    @ResponseBody
    public UserDto create(@RequestPart("userCreateRequest") UserCreateRequest request,
                          @RequestPart(value = "profile", required = false)MultipartFile profile){
        Optional<BinaryContentCreateRequest> profileRequest = Optional.ofNullable(profile)
                .flatMap(this::resolveProfileRequest);


        return userService.create(request, profileRequest);
    }

    @RequestMapping(path = "/{userId}",
            method = RequestMethod.PUT,
    consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @ResponseBody
    public UserDto update(
            @PathVariable UUID userId,
            @RequestPart("userUpdateRequest") UserUpdateRequest request,
            @RequestPart(value = "profile", required = false)MultipartFile profile){

        Optional<BinaryContentCreateRequest> profileRequest = Optional.ofNullable(profile).flatMap(this::resolveProfileRequest);
        return userService.update(userId, request, profileRequest);
    }

    @RequestMapping(path = "/{userId}", method = RequestMethod.DELETE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @ResponseBody
    public void delete(@PathVariable UUID userId){

        userService.delete(userId);
    }


    @RequestMapping(method = RequestMethod.GET)
    @ResponseBody
    public List<UserDto> findAll(){
        return userService.findByAll();
    }

    @RequestMapping(path = "/{userId}/userStatus", method = RequestMethod.PUT)
    @ResponseBody
    public UserStatusDto updateUserStatus(
            @PathVariable UUID userId,
            @RequestBody UserStatusUpdateRequest request
    ) {
        return userStatusService.updateByUserId(userId, request);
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
