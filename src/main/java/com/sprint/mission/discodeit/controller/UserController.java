package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.UserCreateRequest;
import com.sprint.mission.discodeit.dto.UserStatusUpdateRequest;
import com.sprint.mission.discodeit.dto.UserUpdateRequest;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.UserStatusService;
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
@RequestMapping("/api/user")
// final 필드 -> lombok 생성자 생성 -> lombok 생성자로 spring이 service를 현재 클래스 안에 넣어줌
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final UserStatusService userStatusService;

    //POST /api/user/create
    // cunsumes: 본문이 multipart/form-data인 요청만 받음. 다른형식 -> 415
    @RequestMapping(path = "/create", method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserDto> create(
            //multipart: 본문에 userCreateRequest인 json을 꺼내 DTO로 변경
            @RequestPart("userCreateRequest") UserCreateRequest userCreateRequest,
            @RequestPart(value = "profile", required = false) MultipartFile profile
    ){
        Optional<BinaryContentCreateRequest> profileRequest = BinaryContentRequestConverter.toRequest(profile);
        UserDto createUser = userService.create(userCreateRequest, profileRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(createUser);
    }

    //GET /api/user/findAll
    @RequestMapping(path = "/findAll", method = RequestMethod.GET)
    public ResponseEntity<List<UserDto>> findAll(){
        List<UserDto> users = userService.findAll();
        return ResponseEntity.ok(users);
    }

    //PUT /api/user/update?userId=...
    @RequestMapping(path = "/update", method = RequestMethod.PUT, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserDto> update(
            // ?userId=값을 UUID로 변환, UUID -> X -> 404에러
            @RequestParam("userId") UUID userId,
            @RequestPart("userUpdateRequest") UserUpdateRequest userUpdateRequest,
            @RequestPart(value = "profile", required = false) MultipartFile profile
    ){
        Optional<BinaryContentCreateRequest> profilRequest = BinaryContentRequestConverter.toRequest(profile);
        UserDto updateUser = userService.update(userId, userUpdateRequest, profilRequest);
        return ResponseEntity.ok(updateUser);

    }

    //Delete /api/user/delete?userId=
    @RequestMapping(path = "/delete", method = RequestMethod.DELETE)
    public ResponseEntity<Void> delete(@RequestParam("userId") UUID userId){
        userService.delete(userId);
        return ResponseEntity.noContent().build();
    }

    //PUT /api/user/updateUserStatusByUserId?userId=...
    @RequestMapping(path = "/updateUserStatusByUserId", method = RequestMethod.PUT)
    public ResponseEntity<UserStatus> updateUserStatusByUserId(
            @RequestParam("userId") UUID userId,
            @RequestBody UserStatusUpdateRequest request
    ) {
        UserStatus updatedUserStatus = userStatusService.updateByUserId(userId, request);
        return ResponseEntity.ok(updatedUserStatus);
    }
}
