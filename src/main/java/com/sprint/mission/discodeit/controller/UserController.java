package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.UserCreateRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.dto.UserUpdateRequest;
import com.sprint.mission.discodeit.service.UserService;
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
public class UserController {


    private final UserService userService;

    public UserController(UserService userService){
        this.userService = userService;
    }

    @RequestMapping(method = RequestMethod.POST)
    @ResponseBody
    public UserDto create(@RequestBody UserCreateRequest request){
        return userService.create(request);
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


    @RequestMapping(method = RequestMethod.GET)
    @ResponseBody
    public List<UserDto> findAll(){
        return userService.findByAll();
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
